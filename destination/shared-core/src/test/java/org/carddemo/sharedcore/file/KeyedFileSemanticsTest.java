package org.carddemo.sharedcore.file;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import org.carddemo.sharedcore.compare.Comparators;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The semantics the record-file adapter promises, shown on the in-memory double. Expectations: the conditions the
 * legacy programs test (FileCondition cites them), decisions S5 and S11, and IBM CICS documentation for browsing;
 * none of this is verified by execution (no CICS or VSAM runs here). The implementation on the real database must
 * show the same behaviour against PostgreSQL.
 */
class KeyedFileSemanticsTest {

    record Card(String number, String account) {
    }

    final AtomicBoolean open = new AtomicBoolean(true);
    InMemoryKeyedFile<String, Card> cards;

    @BeforeEach
    void setUp() {
        cards = new InMemoryKeyedFile<>("CARDDAT", Card::number, Comparators.characters(), open::get);
        cards.definePath("CARDAIX", Card::account);
        for (String[] c : new String[][] {{"A1", "002"}, {"1A", "001"}, {"B7", "001"}, {"Z9", "003"}}) {
            assertThat(cards.write(new Card(c[0], c[1]))).isEqualTo(FileCondition.NORMAL);
        }
    }

    @Test
    void read_and_write_conditions_not_verified_by_execution() {
        assertThat(cards.read("A1").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(cards.read("XX").condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(cards.write(new Card("A1", "999"))).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(cards.read("A1").record()).contains(new Card("A1", "002"));
        assertThat(cards.delete("XX")).isEqualTo(FileCondition.NOT_FOUND);
    }

    @Test
    void rewrite_needs_a_read_for_update_not_verified_by_execution() {
        assertThat(cards.rewrite(new Card("A1", "007"))).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(cards.readForUpdate("A1").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(cards.rewrite(new Card("A1", "007"))).isEqualTo(FileCondition.NORMAL);
        assertThat(cards.rewrite(new Card("A1", "008"))).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(cards.deleteHeld()).isEqualTo(FileCondition.INVALID_REQUEST);
    }

    @Test
    void browse_follows_ebcdic_key_order_letters_before_digits_not_verified_by_execution() {
        try (Browse<Card> b = cards.startBrowse(" ", StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.next().record().orElseThrow().number()).isEqualTo("A1");
            assertThat(b.next().record().orElseThrow().number()).isEqualTo("B7");
            assertThat(b.next().record().orElseThrow().number()).isEqualTo("Z9");
            assertThat(b.next().record().orElseThrow().number()).isEqualTo("1A");
            assertThat(b.next().condition()).isEqualTo(FileCondition.END_OF_FILE);
        }
    }

    @Test
    void start_equal_on_a_missing_key_is_not_found_and_gteq_positions_after_it_not_verified_by_execution() {
        assertThat(cards.startBrowse("B0", StartMode.EQUAL).next().condition()).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(cards.startBrowse("B0", StartMode.GREATER_OR_EQUAL).next().record().orElseThrow().number()).isEqualTo("B7");
    }

    /** CICS: a READPREV after READNEXT returns the same record (IBM CICS documentation; COCRDLIC.cbl:1294-1322 pages back this way). */
    @Test
    void changing_direction_returns_the_last_record_again_not_verified_by_execution() {
        Browse<Card> b = cards.startBrowse("A1", StartMode.GREATER_OR_EQUAL);
        assertThat(b.next().record().orElseThrow().number()).isEqualTo("A1");
        assertThat(b.next().record().orElseThrow().number()).isEqualTo("B7");
        assertThat(b.previous().record().orElseThrow().number()).isEqualTo("B7");
        assertThat(b.previous().record().orElseThrow().number()).isEqualTo("A1");
        assertThat(b.previous().condition()).isEqualTo(FileCondition.END_OF_FILE);
    }

    /** Decision S11: duplicates of a non-unique alternate key in insertion order since the last rebuild (BLDINDEX). */
    @Test
    void alternate_duplicates_in_insertion_order_since_the_last_rebuild_not_verified_by_execution() {
        KeyedFile<String, Card> byAccount = cards.alternatePath("CARDAIX", String.class);
        assertThat(byAccount.read("001").condition()).isEqualTo(FileCondition.DUPLICATE_ALTERNATE_KEY);
        assertThat(byAccount.read("001").record().orElseThrow().number()).isEqualTo("1A");
        assertThat(byAccount.read("003").condition()).isEqualTo(FileCondition.NORMAL);
        cards.rebuildIndexes();
        assertThat(byAccount.read("001").record().orElseThrow().number()).as("after BLDINDEX: primary-key order, B7 before 1A in EBCDIC").isEqualTo("B7");
        cards.write(new Card("C0", "001"));
        Browse<Card> b = byAccount.startBrowse("001", StartMode.EQUAL);
        assertThat(b.next().record().orElseThrow().number()).isEqualTo("B7");
        assertThat(b.next().record().orElseThrow().number()).isEqualTo("1A");
        assertThat(b.next().record().orElseThrow().number()).as("added after the rebuild: last").isEqualTo("C0");
    }

    /** Decision S5: while the batch window has closed the file, online access answers NOT_OPEN. */
    @Test
    void a_closed_file_answers_not_open_not_verified_by_execution() {
        open.set(false);
        assertThat(cards.read("A1").condition()).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(cards.write(new Card("Q1", "001"))).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(cards.startBrowse("A1", StartMode.EQUAL).next().condition()).isEqualTo(FileCondition.NOT_OPEN);
        open.set(true);
        assertThat(cards.read("A1").condition()).isEqualTo(FileCondition.NORMAL);
    }
}
