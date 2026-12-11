package org.carddemo.cards.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.carddemo.cards.api.Card;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The card master (AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS) on the real database. Expected values come from the sample
 * data ({@code legacy/app/data/ASCII/carddata.txt}, the same 50 records as the EBCDIC file the tests load), from
 * the layout {@code legacy/app/cpy/CVACT02Y.cpy}, and from the decisions cited; where no execution of the legacy can
 * show the behaviour (VSAM and CICS do not run here), the test name says {@code not_verified_by_execution}.
 */
class CardDataFileIT {

    /** carddata.txt:1 */
    static final Card FIRST = new Card("0500024453765740", 50, 747, pad("Aniya Von", 50), "2023-03-09", "Y");
    /** carddata.txt:2 */
    static final String SECOND = "0683586198171516";
    /** carddata.txt:50 */
    static final String LAST = "9805583408996588";
    static final String LOW_VALUES = "\u0000".repeat(16);

    final TestDatabase.Barrier barrier = new TestDatabase.Barrier();
    KeyedFile<String, Card> batch;
    KeyedFile<String, Card> online;

    @BeforeEach
    void load() {
        TestDatabase.empty();
        TestDatabase.loadCardData();
        batch = CardFiles.cardData(TestDatabase.dataSource(), "CARDFILE");
        online = CardFiles.cardData(TestDatabase.dataSource(), "CARDDAT", barrier);
    }

    static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }

    static List<String> keys(Browse<Card> b) {
        List<String> out = new ArrayList<>();
        for (FileResult<Card> r = b.next(); r.condition() == FileCondition.NORMAL; r = b.next()) {
            out.add(r.record().orElseThrow().cardNumber());
        }
        return out;
    }

    static List<String> sampleKeys() {
        return TestDatabase.records("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDDATA.PS", 150).stream().map(r -> TestDatabase.text(r, 0, 16)).toList();
    }

    String filler(String key) {
        return TestDatabase.jdbc().queryForObject("SELECT encode(filler_bytes, 'hex') FROM cards.carddata WHERE card_num = ?", String.class, key);
    }

    // ---- read

    @Test
    void read_by_card_number_gives_the_record_of_the_sample() {
        assertThat(online.read(FIRST.cardNumber())).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
    }

    /** COCRDSLC.cbl:752-760 tests NORMAL and NOTFND; 16 zeros is the unknown card of the cases of CBTRN03C (decision R15). */
    @Test
    void read_of_a_card_that_is_not_there_is_not_found() {
        assertThat(online.read("0000000000000000")).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    // ---- write

    @Test
    void write_of_an_existing_key_is_duplicate_and_changes_nothing() {
        Card other = new Card(FIRST.cardNumber(), 99, 1, pad("SOMEONE ELSE", 50), "2030-01-01", "N");
        assertThat(online.write(other)).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(online.read(FIRST.cardNumber()).record()).contains(FIRST);
    }

    /** A new record: NORMAL, read back; its FILLER holds EBCDIC spaces, as every record of the sample (D16). */
    @Test
    void write_of_a_new_key_is_read_back_with_spaces_in_its_filler() {
        Card card = new Card("1111222233334444", 7, 123, pad("NEW CARD", 50), "2031-12-31", "Y");
        assertThat(online.write(card)).isEqualTo(FileCondition.NORMAL);
        assertThat(online.read("1111222233334444").record()).contains(card);
        assertThat(filler("1111222233334444")).isEqualTo("40".repeat(59)).isEqualTo(filler(FIRST.cardNumber()));
    }

    // ---- browse

    /** COCRDLIC starts its first page at LOW-VALUES with GTEQ (COCRDLIC.cbl:1129-1135): every card, in the order of the sample (sorted by key). */
    @Test
    void browse_from_low_values_gives_every_card_in_key_order() {
        try (Browse<Card> b = online.startBrowse(LOW_VALUES, StartMode.GREATER_OR_EQUAL)) {
            List<String> keys = keys(b);
            assertThat(keys).hasSize(50).containsExactlyElementsOf(sampleKeys());
            assertThat(keys.get(0)).isEqualTo(FIRST.cardNumber());
            assertThat(keys.get(49)).isEqualTo(LAST);
            assertThat(b.next().condition()).isEqualTo(FileCondition.END_OF_FILE);
        }
    }

    /** A sequential READ (CBACT02C.cbl:29-32, ACCESS SEQUENTIAL) reads from the first record; on an empty file the first READ is end of file (FILE STATUS 10). */
    @Test
    void reading_from_the_first_record_ends_with_end_of_file_and_an_empty_file_is_end_of_file_at_once() {
        assertThat(keys(CardFiles.fromTheFirst(batch))).containsExactlyElementsOf(sampleKeys());
        TestDatabase.empty();
        assertThat(CardFiles.fromTheFirst(batch).next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }

    /** Decision S3: character keys in EBCDIC order, letters before digits, lower case before upper case (not ASCII, where digits come first). */
    @Test
    void browse_is_in_ebcdic_order_letters_before_digits_not_verified_by_execution() {
        TestDatabase.empty();
        for (String k : List.of("1000000000000000", "A000000000000000", "a000000000000000", "Z999999999999999")) {
            assertThat(batch.write(new Card(k, 1, 1, pad("", 50), "2030-01-01", "Y"))).isEqualTo(FileCondition.NORMAL);
        }
        assertThat(keys(batch.startBrowse(LOW_VALUES, StartMode.GREATER_OR_EQUAL)))
                .containsExactly("a000000000000000", "A000000000000000", "Z999999999999999", "1000000000000000");
    }

    /**
     * The order of the database is the order of the comparator of the core (whose expected order comes from COBOL
     * executed with an EBCDIC collating sequence, vectors/collation.txt) for a key holding each of the 256 bytes,
     * LOW-VALUES and HIGH-VALUES included, and for a key that ends in spaces (a char(n) column loses them as text).
     */
    @Test
    void the_order_of_the_database_is_the_order_of_the_core_comparator_on_every_byte() {
        TestDatabase.empty();
        List<String> written = new ArrayList<>();
        for (int b = 0; b < 256; b++) {
            written.add("K" + Comparators.EBCDIC.decode(new byte[] {(byte) b}) + "00000000000000");
        }
        written.add("K" + " ".repeat(15));
        for (String k : written) {
            assertThat(batch.write(new Card(k, 1, 1, pad("", 50), "2030-01-01", "Y"))).as(k).isEqualTo(FileCondition.NORMAL);
        }
        List<String> expected = new ArrayList<>(written);
        expected.sort(Comparators.characters());
        assertThat(keys(batch.startBrowse(LOW_VALUES, StartMode.GREATER_OR_EQUAL))).containsExactlyElementsOf(expected);
    }

    @Test
    void start_equal_on_a_missing_key_is_not_found_and_gteq_positions_on_the_next_key_not_verified_by_execution() {
        String between = "0500024453765741"; // after carddata.txt:1, before carddata.txt:2
        assertThat(online.startBrowse(between, StartMode.EQUAL).next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(online.startBrowse(between, StartMode.GREATER_OR_EQUAL).next().record().orElseThrow().cardNumber()).isEqualTo(SECOND);
        assertThat(online.startBrowse("9999999999999999", StartMode.GREATER_OR_EQUAL).next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(online.startBrowse(SECOND, StartMode.EQUAL).next().record().orElseThrow().cardNumber()).isEqualTo(SECOND);
    }

    /** COCRDLIC pages back with STARTBR GTEQ then READPREV (COCRDLIC.cbl:1273-1322): a change of direction returns the last record again. */
    @Test
    void changing_direction_returns_the_last_record_again_not_verified_by_execution() {
        String third = sampleKeys().get(2);
        try (Browse<Card> b = online.startBrowse(SECOND, StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.next().record().orElseThrow().cardNumber()).isEqualTo(SECOND);
            assertThat(b.next().record().orElseThrow().cardNumber()).isEqualTo(third);
            assertThat(b.previous().record().orElseThrow().cardNumber()).isEqualTo(third);
            assertThat(b.previous().record().orElseThrow().cardNumber()).isEqualTo(SECOND);
            assertThat(b.previous().record().orElseThrow().cardNumber()).isEqualTo(FIRST.cardNumber());
            assertThat(b.previous().condition()).isEqualTo(FileCondition.END_OF_FILE);
            assertThat(b.next().record().orElseThrow().cardNumber()).isEqualTo(FIRST.cardNumber());
        }
    }

    /** A browse sees a record written after it started, as a VSAM browse does: it keeps a position, not a copy. */
    @Test
    void a_browse_sees_a_record_written_after_it_started_not_verified_by_execution() {
        try (Browse<Card> b = online.startBrowse(FIRST.cardNumber(), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.next().record().orElseThrow().cardNumber()).isEqualTo(FIRST.cardNumber());
            online.write(new Card("0500024453765741", 1, 1, pad("", 50), "2030-01-01", "Y"));
            assertThat(b.next().record().orElseThrow().cardNumber()).isEqualTo("0500024453765741");
            assertThat(b.next().record().orElseThrow().cardNumber()).isEqualTo(SECOND);
        }
    }

    // ---- update

    /** COCRDUPC.cbl:1427-1484: READ UPDATE, then REWRITE; the FILLER of the stored record stays (decision D16). */
    @Test
    void rewrite_needs_a_read_for_update_and_keeps_the_filler() {
        Card changed = new Card(FIRST.cardNumber(), 50, 111, pad("ANIYA VON", 50), "2024-04-30", "N");
        assertThat(online.rewrite(changed)).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(online.readForUpdate(FIRST.cardNumber())).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
        assertThat(online.rewrite(new Card(SECOND, 50, 111, pad("", 50), "2024-04-30", "N"))).as("another key").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(online.readForUpdate(FIRST.cardNumber()).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(online.rewrite(changed)).isEqualTo(FileCondition.NORMAL);
        assertThat(online.read(FIRST.cardNumber()).record()).contains(changed);
        assertThat(filler(FIRST.cardNumber())).isEqualTo("40".repeat(59));
        assertThat(online.rewrite(changed)).as("nothing held any more").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(online.readForUpdate("0000000000000000").condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(online.rewrite(changed)).as("a read for update that found nothing holds nothing").isEqualTo(FileCondition.INVALID_REQUEST);
    }

    @Test
    void delete_by_key_and_delete_of_the_record_held() {
        assertThat(online.delete("0000000000000000")).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(online.deleteHeld()).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(online.delete(FIRST.cardNumber())).isEqualTo(FileCondition.NORMAL);
        assertThat(online.read(FIRST.cardNumber()).condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(online.readForUpdate(SECOND).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(online.deleteHeld()).isEqualTo(FileCondition.NORMAL);
        assertThat(online.read(SECOND).condition()).isEqualTo(FileCondition.NOT_FOUND);
    }

    // ---- alternate index CARDAIX (COCRDSLC.cbl:783-790, READ by account)

    /**
     * Decision S11: duplicates of the alternate key in insertion order (here the reverse of the key order), not in
     * key order; DUPKEY while more records of the key follow.
     */
    @Test
    void alternate_duplicates_come_in_insertion_order_not_key_order_not_verified_by_execution() {
        TestDatabase.empty();
        for (String k : List.of("3000000000000000", "1000000000000000", "2000000000000000")) {
            batch.write(new Card(k, 7, 1, pad("", 50), "2030-01-01", "Y"));
        }
        batch.write(new Card("0000000000000001", 8, 1, pad("", 50), "2030-01-01", "Y"));
        KeyedFile<Long, Card> byAccount = online.alternatePath("CARDAIX", Long.class);

        FileResult<Card> first = byAccount.read(7L);
        assertThat(first.condition()).isEqualTo(FileCondition.DUPLICATE_ALTERNATE_KEY);
        assertThat(first.record().orElseThrow().cardNumber()).isEqualTo("3000000000000000");
        assertThat(byAccount.read(8L).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(byAccount.read(9L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));

        try (Browse<Card> b = byAccount.startBrowse(7L, StartMode.EQUAL)) {
            List<String> seen = new ArrayList<>();
            for (FileResult<Card> r = b.next(); r.record().isPresent(); r = b.next()) {
                seen.add(r.condition() + " " + r.record().get().cardNumber());
            }
            assertThat(seen).containsExactly("DUPLICATE_ALTERNATE_KEY 3000000000000000", "DUPLICATE_ALTERNATE_KEY 1000000000000000",
                    "NORMAL 2000000000000000", "NORMAL 0000000000000001");
        }
    }

    /**
     * The alternate index is upgraded on REWRITE: a record whose account changes goes to the end of the duplicates of
     * its new account; one whose account stays keeps its place.
     */
    @Test
    void rewrite_that_changes_the_alternate_key_puts_the_record_last_of_its_new_key_not_verified_by_execution() {
        TestDatabase.empty();
        for (String[] c : new String[][] {{"1000000000000000", "7"}, {"2000000000000000", "7"}, {"3000000000000000", "8"}}) {
            batch.write(new Card(c[0], Long.parseLong(c[1]), 1, pad("", 50), "2030-01-01", "Y"));
        }
        KeyedFile<Long, Card> byAccount = batch.alternatePath("CARDFILE", Long.class);
        batch.readForUpdate("1000000000000000");
        batch.rewrite(new Card("1000000000000000", 7, 2, pad("SAME ACCOUNT", 50), "2030-01-01", "Y"));
        assertThat(byAccount.read(7L).record().orElseThrow().cardNumber()).isEqualTo("1000000000000000");

        batch.readForUpdate("1000000000000000");
        batch.rewrite(new Card("1000000000000000", 8, 2, pad("MOVED", 50), "2030-01-01", "Y"));
        assertThat(byAccount.read(7L)).isEqualTo(FileResult.of(FileCondition.NORMAL, batch.read("2000000000000000").record().orElseThrow()));
        FileResult<Card> eight = byAccount.read(8L);
        assertThat(eight.condition()).isEqualTo(FileCondition.DUPLICATE_ALTERNATE_KEY);
        assertThat(eight.record().orElseThrow().cardNumber()).isEqualTo("3000000000000000");
    }

    // ---- the batch window (decision S5)

    @Test
    void a_file_closed_by_the_batch_window_answers_not_open_online_only() {
        barrier.close("CARDDAT");
        assertThat(online.read(FIRST.cardNumber())).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(online.write(new Card("1111222233334444", 7, 1, pad("", 50), "2030-01-01", "Y"))).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(online.startBrowse(LOW_VALUES, StartMode.GREATER_OR_EQUAL).next()).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(online.alternatePath("CARDAIX", Long.class).read(50L).condition()).as("the path has its own name").isEqualTo(FileCondition.NORMAL);
        assertThat(batch.read(FIRST.cardNumber()).condition()).as("batch does not see the barrier").isEqualTo(FileCondition.NORMAL);
        barrier.open("CARDDAT");
        assertThat(online.read(FIRST.cardNumber()).condition()).isEqualTo(FileCondition.NORMAL);
    }

    /** X'00' cannot be stored as text: the column holds U+2400 (decision D15) and the program sees LOW-VALUES again. */
    @Test
    void a_key_of_low_values_is_stored_and_read_back() {
        Card low = new Card(LOW_VALUES, 1, 1, pad("", 50), "2030-01-01", "Y");
        assertThat(batch.write(low)).isEqualTo(FileCondition.NORMAL);
        assertThat(batch.read(LOW_VALUES).record()).contains(low);
        assertThat(TestDatabase.jdbc().queryForObject("SELECT count(*) FROM cards.carddata WHERE card_num = ?", Long.class,
                String.valueOf(ColumnText.NUL_IN_COLUMN).repeat(16))).isEqualTo(1L);
        assertThat(keys(batch.startBrowse(LOW_VALUES, StartMode.GREATER_OR_EQUAL)).get(0)).isEqualTo(LOW_VALUES);
    }
}
