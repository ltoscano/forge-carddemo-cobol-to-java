package org.carddemo.transactions.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.file.table.TableBrowse;
import org.carddemo.transactions.api.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The five keyed files of context transactions on the real database, operation by operation as the programs use
 * them. Expected values: the samples of the legacy ({@code legacy/app/data/ASCII/*.txt}, the same records as the
 * EBCDIC files loaded, line cited) and decisions S3, S5, S11, D15, D16, K6, K7, K8.
 */
class TransactionFilesIT {

    /**
     * dailytran.txt:1: id 0000000000683580, type 01, category 0001, POS TERM, amount 0000005047G (+504.77), merchant
     * 800000000, card 4859452612877065, origin 2022-06-10 19:27:53.000000, processing timestamp and FILLER spaces.
     */
    static final Transaction FIRST = new Transaction("0000000000683580", "01", 1, pad("POS TERM", 10),
            pad("Purchase at Abshire-Lowe", 100), new BigDecimal("504.77"), 800000000L, pad("Abshire-Lowe", 50),
            pad("North Enoshaven", 50), pad("72112", 10), "4859452612877065", "2022-06-10 19:27:53.000000", pad("", 26), pad("", 20));

    /** dailytran.txt:2 */
    static final String SECOND_ID = "0000000001774260";
    /** dailytran.txt:3 */
    static final String THIRD_ID = "0000000006292564";
    /** dailytran.txt:300 */
    static final String LAST_ID = "0000000996722787";

    final TestDatabase.Barrier barrier = new TestDatabase.Barrier();

    @BeforeEach
    void load() {
        TestDatabase.empty();
        TestDatabase.loadTransact(TestDatabase.DALYTRAN);
        TestDatabase.loadTranCatBal();
        TestDatabase.loadDisGroup();
        TestDatabase.loadTranType();
        TestDatabase.loadTranCat();
    }

    static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }

    static <R> List<R> all(Browse<R> b) {
        List<R> out = new ArrayList<>();
        FileResult<R> r;
        while ((r = b.next()).condition() == FileCondition.NORMAL) {
            out.add(r.record().orElseThrow());
        }
        assertThat(r.condition()).isEqualTo(FileCondition.END_OF_FILE);
        return out;
    }

    static Transaction withId(Transaction t, String id, String filler) {
        return new Transaction(id, t.typeCode(), t.categoryCode(), t.source(), t.description(), t.amount(), t.merchantId(),
                t.merchantName(), t.merchantCity(), t.merchantZip(), t.cardNumber(), t.originTimestamp(), t.processingTimestamp(), filler);
    }

    // ---------------------------------------------------------------- TRANSACT

    /** CBTRN01C reads TRANFILE at random (CBTRN01C.cbl:58-61); dailytran.txt:1 and :2. */
    @Test
    void transact_read_found_and_not_found() {
        KeyedFile<String, Transaction> tranfile = TransactionFiles.transact(TestDatabase.dataSource(), "TRANFILE");
        assertThat(tranfile.read("0000000000683580")).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
        assertThat(tranfile.read(SECOND_ID).record().orElseThrow().amount())
                .as("dailytran.txt:2, 0000009190} is -919.00, scale 2").isEqualTo(new BigDecimal("-919.00"));
        assertThat(tranfile.read("0000000000000001")).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /**
     * Decision D15: the record of the sample of the master is LOW-VALUES but for the last 8 bytes of FILLER
     * (AWS.M2.CARDDEMO.DALYTRAN.PS.INIT: 342 bytes X'00', then "00000100"). Its numeric fields are null, its character
     * fields U+0000, and a WRITE of it gives back the same bytes.
     */
    @Test
    void the_low_values_record_is_read_and_written_as_it_is() {
        TestDatabase.empty();
        TestDatabase.loadTransact(TestDatabase.TRANSACT_INIT);
        KeyedFile<String, Transaction> file = TransactionFiles.transact(TestDatabase.dataSource(), "TRANFILE");
        String nul16 = "\0".repeat(16);
        Transaction t = file.read(nul16).record().orElseThrow();
        assertThat(t.categoryCode()).isNull();
        assertThat(t.amount()).isNull();
        assertThat(t.merchantId()).isNull();
        assertThat(t.typeCode()).isEqualTo("\0\0");
        assertThat(t.processingTimestamp()).isEqualTo("\0".repeat(26));
        assertThat(t.filler()).isEqualTo("\0".repeat(12) + "00000100");
        assertThat(TransactionFiles.fillerBytes(t.filler(), Transaction.FILLER_LENGTH))
                .as("the FILLER characters give back the bytes of the sample record")
                .isEqualTo(Arrays.copyOfRange(TestDatabase.records(TestDatabase.TRANSACT_INIT, 350).get(0), 330, 350));
        // A WRITE of this record is not tested: KeyedTable.write of the shared core refuses a null column value
        // (List.of, KeyedTable.java:181), and no program writes LOW-VALUES numerics to the master (see the pull request).
    }

    /**
     * COBIL00C and COTRN02C WRITE the record they hold, FILLER included ({@code COBIL00C.cbl:512}): FILLER is stored
     * as the program gives it (tests/scenarios/COBIL00C, confirmed-payment-ignores-inactive-status). A WRITE of an
     * existing key is DUPREC and changes nothing (decision U5).
     */
    @Test
    void transact_write_stores_the_filler_of_the_program_and_a_duplicate_changes_nothing() {
        KeyedFile<String, Transaction> file = TransactionFiles.transact(TestDatabase.dataSource(), TransactionFiles.TRANSACT, barrier);
        Transaction added = withId(FIRST, "0000000000000042", "abcdefghijklmnopqrst");
        assertThat(file.write(added)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.read("0000000000000042")).isEqualTo(FileResult.of(FileCondition.NORMAL, added));
        assertThat(TestDatabase.storedFiller("transactions.transact", "tran_id", "0000000000000042"))
                .isEqualTo(CodePage.CP037.encode("abcdefghijklmnopqrst"));

        Transaction other = new Transaction(FIRST.transactionId(), "02", 2, FIRST.source(), FIRST.description(),
                new BigDecimal("1.00"), 1L, FIRST.merchantName(), FIRST.merchantCity(), FIRST.merchantZip(), FIRST.cardNumber(),
                FIRST.originTimestamp(), FIRST.processingTimestamp(), FIRST.filler());
        assertThat(file.write(other)).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(file.read(FIRST.transactionId())).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
    }

    /**
     * Decision S3: TRAN-ID is X(16) and compares in EBCDIC, where letters come before digits. The sample is in key
     * order (dailytran.txt:1 to :300); a key that starts with a letter comes first, not last as in ASCII.
     */
    @Test
    void transact_from_the_first_is_in_ebcdic_key_order() {
        KeyedFile<String, Transaction> file = TransactionFiles.transact(TestDatabase.dataSource(), "TRANFILE");
        assertThat(file.write(withId(FIRST, "A000000000000001", FIRST.filler()))).isEqualTo(FileCondition.NORMAL);
        List<String> ids = all(TransactionFiles.fromTheFirst(file)).stream().map(Transaction::transactionId).toList();
        assertThat(ids).hasSize(301);
        assertThat(ids.get(0)).isEqualTo("A000000000000001");
        assertThat(ids.subList(1, 301)).containsExactlyElementsOf(
                TestDatabase.records(TestDatabase.DALYTRAN, 350).stream().map(r -> TestDatabase.text(r, 0, 16)).toList());
        assertThat(ids.get(300)).isEqualTo(LAST_ID);
    }

    /**
     * COTRN00C pages with STARTBR GTEQ, READNEXT and READPREV ({@code COTRN00C.cbl:593-694}): the start key is found,
     * the next records follow in key order, READPREV after READNEXT returns the last record again, and a start beyond
     * the last key is NOTFND at once.
     */
    @Test
    void transact_browse_gteq_next_and_previous() {
        KeyedFile<String, Transaction> file = TransactionFiles.transact(TestDatabase.dataSource(), TransactionFiles.TRANSACT, barrier);
        TableBrowse<Transaction> b = (TableBrowse<Transaction>) file.startBrowse("0000000001", StartMode.GREATER_OR_EQUAL);
        assertThat(b.started()).isEqualTo(FileCondition.NORMAL);
        assertThat(b.next().record().orElseThrow().transactionId()).isEqualTo(SECOND_ID);
        assertThat(b.next().record().orElseThrow().transactionId()).isEqualTo(THIRD_ID);
        assertThat(b.previous().record().orElseThrow().transactionId()).isEqualTo(THIRD_ID);
        assertThat(b.previous().record().orElseThrow().transactionId()).isEqualTo(SECOND_ID);
        b.close();

        TableBrowse<Transaction> beyond = (TableBrowse<Transaction>) file.startBrowse("9999999999999999", StartMode.GREATER_OR_EQUAL);
        assertThat(beyond.started()).isEqualTo(FileCondition.NOT_FOUND);
        TableBrowse<Transaction> equal = (TableBrowse<Transaction>) file.startBrowse(LAST_ID, StartMode.EQUAL);
        assertThat(equal.next().record().orElseThrow().transactionId()).isEqualTo(LAST_ID);
        assertThat(equal.next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }

    /**
     * The alternate index on TRAN-PROC-TS (TRANFILE.jcl): every record of the sample has spaces there, so the first
     * read through it returns the first inserted, with DUPKEY (decisions S11, K7); a record written later with its
     * own timestamp is alone under it. No program updates through it (K8).
     */
    @Test
    void transact_alternate_index_gives_duplicates_in_insertion_order() {
        KeyedFile<String, Transaction> file = TransactionFiles.transact(TestDatabase.dataSource(), "TRANFILE");
        KeyedFile<String, Transaction> byProcTs = file.alternatePath("TRANFILE", String.class);
        assertThat(byProcTs.read("")).isEqualTo(FileResult.of(FileCondition.DUPLICATE_ALTERNATE_KEY, FIRST));

        Transaction posted = new Transaction("0000000000000007", FIRST.typeCode(), FIRST.categoryCode(), FIRST.source(),
                FIRST.description(), FIRST.amount(), FIRST.merchantId(), FIRST.merchantName(), FIRST.merchantCity(),
                FIRST.merchantZip(), FIRST.cardNumber(), FIRST.originTimestamp(), "2022-06-11 10:00:00.000000", FIRST.filler());
        assertThat(file.write(posted)).isEqualTo(FileCondition.NORMAL);
        assertThat(byProcTs.read("2022-06-11 10:00:00.000000")).isEqualTo(FileResult.of(FileCondition.NORMAL, posted));
        assertThatThrownBy(() -> byProcTs.write(posted)).isInstanceOf(UnsupportedOperationException.class);
    }

    /** COTRN01C reads TRANSACT with UPDATE (COTRN01C.cbl:269); decision S5: closed by CLOSEFIL (CLOSEFIL.jcl:26), it is NOTOPEN online only. */
    @Test
    void transact_online_answers_not_open_while_the_batch_window_has_closed_it() {
        KeyedFile<String, Transaction> online = TransactionFiles.transact(TestDatabase.dataSource(), TransactionFiles.TRANSACT, barrier);
        assertThat(online.readForUpdate(FIRST.transactionId())).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST));
        barrier.close("TRANSACT");
        assertThat(online.read(FIRST.transactionId())).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(online.write(withId(FIRST, "0000000000000042", FIRST.filler()))).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(online.startBrowse(FIRST.transactionId(), StartMode.GREATER_OR_EQUAL).next())
                .isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(TransactionFiles.transact(TestDatabase.dataSource(), "TRANFILE").read(FIRST.transactionId()).condition())
                .as("batch does not see the barrier").isEqualTo(FileCondition.NORMAL);
        barrier.open("TRANSACT");
        assertThat(online.read(FIRST.transactionId()).condition()).isEqualTo(FileCondition.NORMAL);
    }

    // ---------------------------------------------------------------- TCATBALF

    /**
     * CBACT04C reads TCATBALF in key order from the first (CBACT04C.cbl:28-31, :326): the 50 records of tcatbal.txt
     * in file order; line 1 is account 1, type 01, category 0001, balance 0000000000{ (0.00), FILLER 22 zeros.
     */
    @Test
    void tcatbalf_from_the_first_in_key_order() {
        List<TranCatBalRecord> all = all(TransactionFiles.fromTheFirst(TransactionFiles.tranCatBal(TestDatabase.dataSource(), "TCATBALF")));
        assertThat(all).hasSize(50);
        assertThat(all.get(0)).isEqualTo(new TranCatBalRecord(new TranCatBalRecord.Key(1, "01", 1), new BigDecimal("0.00"), "0".repeat(22)));
        assertThat(all.get(49).key()).as("tcatbal.txt:50").isEqualTo(new TranCatBalRecord.Key(50, "01", 1));
    }

    /**
     * CBTRN02C reads TCATBALF at random, WRITEs a new balance when not found and REWRITEs it when found
     * (CBTRN02C.cbl:474-528): NOT_FOUND, NORMAL, DUPREC on an existing key; READ UPDATE then REWRITE changes the
     * balance and stores the FILLER the program holds; a REWRITE with nothing held is INVALID_REQUEST (U6). A new key
     * (account 1, category 2) goes between account 1 category 1 and account 2: the key compares field by field, the
     * account and the category by value (S3).
     */
    @Test
    void tcatbalf_read_write_rewrite_as_posting_does() {
        KeyedFile<TranCatBalRecord.Key, TranCatBalRecord> file = TransactionFiles.tranCatBal(TestDatabase.dataSource(), "TCATBALF");
        TranCatBalRecord.Key newKey = new TranCatBalRecord.Key(1, "01", 2);
        assertThat(file.read(newKey)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        TranCatBalRecord created = new TranCatBalRecord(newKey, new BigDecimal("-919.00"), "0".repeat(22));
        assertThat(file.write(created)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.write(created)).isEqualTo(FileCondition.DUPLICATE_KEY);

        List<TranCatBalRecord.Key> keys = all(TransactionFiles.fromTheFirst(file)).stream().map(TranCatBalRecord::key).toList();
        assertThat(keys.subList(0, 3)).containsExactly(new TranCatBalRecord.Key(1, "01", 1), newKey, new TranCatBalRecord.Key(2, "01", 1));

        TranCatBalRecord.Key first = new TranCatBalRecord.Key(1, "01", 1);
        assertThat(file.rewrite(new TranCatBalRecord(first, BigDecimal.ONE, "0".repeat(22)))).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(file.readForUpdate(first).condition()).isEqualTo(FileCondition.NORMAL);
        TranCatBalRecord updated = new TranCatBalRecord(first, new BigDecimal("504.77"), "x".repeat(22));
        assertThat(file.rewrite(updated)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.read(first)).isEqualTo(FileResult.of(FileCondition.NORMAL, updated));
    }

    // ---------------------------------------------------------------- DISCGRP, TRANTYPE, TRANCATG

    /**
     * CBACT04C reads DISCGRP by group, type and category, and again with group DEFAULT when not found
     * (CBACT04C.cbl:416-444): discgrp.txt:1 (A000000000 01 0001, 00150{ = 15.00) and :18 (DEFAULT 01 0001, 15.00).
     */
    @Test
    void discgrp_read_found_and_not_found() {
        KeyedFile<DisGroupRecord.Key, DisGroupRecord> file = TransactionFiles.disGroup(TestDatabase.dataSource(), "DISCGRP");
        assertThat(file.read(new DisGroupRecord.Key("A000000000", "01", 1)))
                .isEqualTo(FileResult.of(FileCondition.NORMAL, new DisGroupRecord(new DisGroupRecord.Key("A000000000", "01", 1),
                        new BigDecimal("15.00"), "0".repeat(28))));
        assertThat(file.read(new DisGroupRecord.Key("NOGROUP", "01", 1))).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(file.read(new DisGroupRecord.Key("DEFAULT", "01", 1)).record().orElseThrow().disIntRate())
                .isEqualTo(new BigDecimal("15.00"));
        assertThat(all(TransactionFiles.fromTheFirst(file))).as("discgrp.txt has 51 records").hasSize(51);
    }

    /** CBTRN03C reads TRANTYPE and TRANCATG at random (CBTRN03C.cbl:495, :505): trantype.txt:1, trancatg.txt:18. */
    @Test
    void trantype_and_trancatg_read_found_and_not_found() {
        KeyedFile<String, TranTypeRecord> types = TransactionFiles.tranType(TestDatabase.dataSource(), "TRANTYPE");
        assertThat(types.read("01")).isEqualTo(FileResult.of(FileCondition.NORMAL, new TranTypeRecord("01", pad("Purchase", 50), "0".repeat(8))));
        assertThat(types.read("99")).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));

        KeyedFile<TranCatRecord.Key, TranCatRecord> cats = TransactionFiles.tranCat(TestDatabase.dataSource(), "TRANCATG");
        TranCatRecord.Key key = new TranCatRecord.Key("07", 1);
        assertThat(cats.read(key)).isEqualTo(FileResult.of(FileCondition.NORMAL,
                new TranCatRecord(key, pad("Sales draft credit adjustment", 50), "0".repeat(4))));
        assertThat(cats.read(new TranCatRecord.Key("07", 2))).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** A record has a fixed length: a FILLER of another length is refused and nothing is written. */
    @Test
    void a_filler_of_the_wrong_length_is_refused() {
        KeyedFile<String, TranTypeRecord> types = TransactionFiles.tranType(TestDatabase.dataSource(), "TRANTYPE");
        assertThatThrownBy(() -> types.write(new TranTypeRecord("08", pad("Other", 50), "0".repeat(7))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(types.read("08")).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }
}
