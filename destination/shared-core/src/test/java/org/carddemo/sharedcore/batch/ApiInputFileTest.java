package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.program.Dataset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * A file of another context declared INPUT from what its {@code api} offers (issue #119, unit
 * {@code shared-batch-api-input}): {@link IndexedFile#sequentialInput} over a browse, {@link IndexedFile#randomInput}
 * over a read by key. Expected statuses come from the legacy sources and the probe of the reference runtime
 * ({@code src/test/resources/batch/file-status-probe/output.txt}, line quoted), the same evidence as {@code
 * file/IndexedFileTest}; the browse and the reader are in memory, as an {@code api} would give them.
 */
class ApiInputFileTest {

    record Xref(String cardNum, long acctId) {
    }

    /** A browse over a list, in the order given, as {@code CardCrossReferences.browseByCardNumber()} gives one. */
    static final class ListBrowse implements Browse<Xref> {
        private final List<Xref> records;
        private int next;
        boolean closed;

        ListBrowse(List<Xref> records) {
            this.records = records;
        }

        @Override
        public FileResult<Xref> next() {
            return next < records.size() ? FileResult.of(FileCondition.NORMAL, records.get(next++)) : FileResult.none(FileCondition.END_OF_FILE);
        }

        @Override
        public FileResult<Xref> previous() {
            throw new AssertionError("no READ PREVIOUS in batch");
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    static final Xref A = new Xref("0500024453765740", 50);
    static final Xref B = new Xref("0683586198171516", 27);
    static final Xref C = new Xref("0923877193247330", 27);

    TestSteps steps;
    List<ListBrowse> opened;
    Supplier<Browse<Xref>> browseByCardNumber;
    Function<String, FileResult<Xref>> readByCardNumber;
    Function<Long, FileResult<Xref>> readFirstByAccountId;

    @BeforeEach
    void setUp() {
        steps = new TestSteps()
                .dataset(Dataset.table("XREFFILE", "cards.card_xref", true))
                .dataset(Dataset.table("CUSTFILE", "accounts.customer", true))
                .dataset(Dataset.table("NOFILE", "cards.none", false))
                .dataset(Dataset.table("EMPTY", "cards.empty", true));
        opened = new ArrayList<>();
        browseByCardNumber = () -> {
            ListBrowse b = new ListBrowse(List.of(A, B, C));
            opened.add(b);
            return b;
        };
        Map<String, Xref> byCard = Map.of(A.cardNum(), A, B.cardNum(), B, C.cardNum(), C);
        readByCardNumber = card -> byCard.containsKey(card)
                ? FileResult.of(FileCondition.NORMAL, byCard.get(card)) : FileResult.none(FileCondition.NOT_FOUND);
        readFirstByAccountId = acct -> acct == 27 ? FileResult.of(FileCondition.DUPLICATE_ALTERNATE_KEY, B)
                : acct == 50 ? FileResult.of(FileCondition.NORMAL, A) : FileResult.none(FileCondition.NOT_FOUND);
    }

    /**
     * CBSTM03B.CBL:159-179 (OPEN INPUT, READ, CLOSE of XREFFILE, ACCESS SEQUENTIAL): 00 for each record in the order of
     * the browse, 10 at the end (CBACT02C.cbl:93-98), then 46 ("KS READ AFTER END 46"); CLOSE 00. The browse is asked
     * for at OPEN, closed at the end of file; each statement announced as "VERB DD" (BatchFile).
     */
    @Test
    void sequential_open_read_to_the_end_then_46_and_close() {
        IndexedFile<Void, Xref> f = IndexedFile.sequentialInput(steps.step(), "XREFFILE", browseByCardNumber);
        assertThat(opened).isEmpty();

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(opened).hasSize(1);
        assertThat(f.isOpen()).isTrue();
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(A);
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(B);
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(C);
        assertThat(f.read()).isEqualTo("10");
        assertThat(f.recordRead()).isEmpty();
        assertThat(opened.get(0).closed).isTrue();
        assertThat(f.read()).isEqualTo("46");
        assertThat(f.close()).isEqualTo("00");
        assertThat(f.status()).isEqualTo("00");
        assertThat(f.isOpen()).isFalse();
        assertThat(f.ddName()).isEqualTo("XREFFILE");
        assertThat(steps.announced).containsExactly("OPEN XREFFILE", "READ XREFFILE", "READ XREFFILE", "READ XREFFILE",
                "READ XREFFILE", "READ XREFFILE", "CLOSE XREFFILE");
    }

    /** An empty file: the first READ is 10 (KeyedFile.browseFromTheFirst, decision K6), the next 46 ("PS READ AFTER END 46"). */
    @Test
    void sequential_read_of_an_empty_file_is_10_at_once() {
        IndexedFile<Void, Xref> f = IndexedFile.sequentialInput(steps.step(), "EMPTY", () -> new ListBrowse(List.of()));

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.read()).isEqualTo("10");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read()).isEqualTo("46");
        assertThat(f.close()).isEqualTo("00");
    }

    /** A CLOSE ends the position: OPEN INPUT again asks the api for a new browse and READ starts from the first record. */
    @Test
    void sequential_open_after_close_reads_from_the_first_again() {
        IndexedFile<Void, Xref> f = IndexedFile.sequentialInput(steps.step(), "XREFFILE", browseByCardNumber);
        f.open(OpenMode.INPUT);
        f.read();
        f.read();

        assertThat(f.close()).isEqualTo("00");
        assertThat(opened.get(0).closed).isTrue();
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(opened).hasSize(2);
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(A);
    }

    /**
     * OPEN INPUT of a dataset that is not there: 35 (references/cases/CBACT02C/no-cardfile; "KS OPEN INPUT MISSING 35"),
     * the api is not asked; then READ 47 ("PS READ NOT OPEN 47"), READ by key 47, CLOSE 42 ("PS CLOSE NOT OPEN 42").
     */
    @Test
    void open_of_a_dataset_that_is_not_there_is_35() {
        IndexedFile<Void, Xref> f = IndexedFile.sequentialInput(steps.step(), "NOFILE", browseByCardNumber);
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("35");
        assertThat(f.isOpen()).isFalse();
        assertThat(opened).isEmpty();
        assertThat(f.read()).isEqualTo("47");
        assertThat(f.close()).isEqualTo("42");

        IndexedFile<String, Xref> g = IndexedFile.randomInput(steps.step(), "NOFILE", readByCardNumber);
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("35");
        assertThat(g.read(A.cardNum())).isEqualTo("47");
        assertThat(g.recordRead()).isEmpty();

        IndexedFile<Long, Xref> h = IndexedFile.randomInput(steps.step(), "NOFILE");
        assertThat(h.open(OpenMode.INPUT)).isEqualTo("35");
    }

    /** "PS READ NOT OPEN 47", "PS CLOSE NOT OPEN 42", "PS OPEN WHEN OPEN 41", as IndexedFile answers them. */
    @Test
    void statuses_41_42_47() {
        IndexedFile<Void, Xref> f = IndexedFile.sequentialInput(steps.step(), "XREFFILE", browseByCardNumber);
        assertThat(f.read()).isEqualTo("47");
        assertThat(f.close()).isEqualTo("42");
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("41");
        assertThat(opened).hasSize(1);
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(A);

        IndexedFile<String, Xref> g = IndexedFile.randomInput(steps.step(), "XREFFILE", readByCardNumber);
        assertThat(g.read(A.cardNum())).isEqualTo("47");
        assertThat(g.close()).isEqualTo("42");
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("41");
    }

    /**
     * CBTRN01C.cbl:229-243 and CBACT04C.cbl:373-378 (READ by key, INVALID KEY): 00 with the record, 23 when the key is
     * not there ("KR READ NOT FOUND 23"), with no record for the INTO.
     */
    @Test
    void random_read_by_key_00_or_23() {
        IndexedFile<String, Xref> f = IndexedFile.randomInput(steps.step(), "XREFFILE", readByCardNumber);
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");

        assertThat(f.read("9999999999999999")).isEqualTo("23");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read(C.cardNum())).isEqualTo("00");
        assertThat(f.recordRead()).contains(C);
        assertThat(f.read("0000000000000000")).isEqualTo("23");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.close()).isEqualTo("00");
        assertThat(steps.announced).containsExactly("OPEN XREFFILE", "READ XREFFILE", "READ XREFFILE", "READ XREFFILE", "CLOSE XREFFILE");
    }

    /**
     * CBACT04C.cbl:394 (READ XREF-FILE KEY IS FD-XREF-ACCT-ID, a non-unique alternate path): 02 when the account has more
     * records (FileStatus.DUPLICATE_ALTERNATE_KEY, FileCondition.DUPLICATE_ALTERNATE_KEY), with the record; 00 when it
     * has one; 23 when it has none.
     */
    @Test
    void random_read_on_an_alternate_path_is_02_with_more_records_of_the_key() {
        IndexedFile<Long, Xref> f = IndexedFile.randomInput(steps.step(), "XREFFILE", readFirstByAccountId);
        f.open(OpenMode.INPUT);

        assertThat(f.read(27L)).isEqualTo("02");
        assertThat(f.recordRead()).contains(B);
        assertThat(f.read(50L)).isEqualTo("00");
        assertThat(f.recordRead()).contains(A);
        assertThat(f.read(99L)).isEqualTo("23");
        assertThat(f.recordRead()).isEmpty();
    }

    /** CBTRN01C.cbl:273, 381 (CUSTFILE) and 309, 417 (CARDFILE): opened INPUT and closed, never read. */
    @Test
    void random_file_only_opened_and_closed() {
        IndexedFile<Long, Xref> f = IndexedFile.randomInput(steps.step(), "CUSTFILE");

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.close()).isEqualTo("00");
        assertThat(f.close()).isEqualTo("42");
        assertThat(steps.announced).containsExactly("OPEN CUSTFILE", "CLOSE CUSTFILE", "CLOSE CUSTFILE");

        f.open(OpenMode.INPUT);
        assertThatThrownBy(() -> f.read(1L)).isInstanceOf(IllegalStateException.class).hasMessageContaining("CUSTFILE");
        assertThat(steps.announced).hasSize(4);   // the refused READ was not announced
        assertThat(f.status()).isEqualTo("00");
    }

    /**
     * Issue #119, (3): no legacy program writes, rewrites, deletes or starts on a file of another context, nor opens it
     * other than INPUT; each is a programming error naming the DD, thrown before it is announced, the status unchanged.
     * READ without a key on a RANDOM file and READ by key on a SEQUENTIAL one are refused as IndexedFile refuses them.
     */
    @Test
    void any_other_statement_is_refused() {
        IndexedFile<Void, Xref> seq = IndexedFile.sequentialInput(steps.step(), "XREFFILE", browseByCardNumber);
        for (OpenMode m : List.of(OpenMode.OUTPUT, OpenMode.I_O, OpenMode.EXTEND)) {
            assertThatThrownBy(() -> seq.open(m)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        }
        assertThat(seq.isOpen()).isFalse();
        assertThat(seq.open(OpenMode.INPUT)).isEqualTo("00");
        assertThatThrownBy(() -> seq.start(null, StartMode.GREATER_OR_EQUAL)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(() -> seq.write(A)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(() -> seq.rewrite(A)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(seq::delete).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(() -> seq.read(null)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");

        IndexedFile<String, Xref> rnd = IndexedFile.randomInput(steps.step(), "XREFFILE", readByCardNumber);
        assertThatThrownBy(() -> rnd.open(OpenMode.I_O)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThat(rnd.open(OpenMode.INPUT)).isEqualTo("00");
        assertThatThrownBy(() -> rnd.write(A)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(() -> rnd.rewrite(A)).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(() -> rnd.delete(A.cardNum())).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");
        assertThatThrownBy(rnd::read).isInstanceOf(IllegalStateException.class).hasMessageContaining("XREFFILE");

        assertThat(seq.status()).isEqualTo("00");
        assertThat(rnd.status()).isEqualTo("00");
        assertThat(steps.announced).containsExactly("OPEN XREFFILE", "OPEN XREFFILE");
    }

    /**
     * Decision PC1 (BatchFile): a forced answer of another class than 0 is the status and is not performed (a forced 46
     * reads nothing, the next READ returns the first record; a forced 93 on OPEN leaves the file closed and the api not
     * asked; a forced 23 on READ by key returns no record); a forced answer of class 0 is performed with its effects
     * (OPEN forced 00 of a dataset that is not there opens it and asks the api for its browse; READ by key forced 00 reads).
     */
    @Test
    void forced_answers() {
        steps.force("READ", "XREFFILE", "46");
        IndexedFile<Void, Xref> f = IndexedFile.sequentialInput(steps.step(), "XREFFILE", browseByCardNumber);
        f.open(OpenMode.INPUT);
        assertThat(f.read()).isEqualTo("46");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(A);

        steps.force("OPEN", "NOFILE", "93");
        IndexedFile<Void, Xref> g = IndexedFile.sequentialInput(steps.step(), "NOFILE", browseByCardNumber);
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("93");
        assertThat(g.isOpen()).isFalse();
        assertThat(opened).hasSize(1);

        steps.force("OPEN", "NOFILE", "00");
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(g.isOpen()).isTrue();
        assertThat(opened).hasSize(2);
        assertThat(g.read()).isEqualTo("00");
        assertThat(g.recordRead()).contains(A);

        steps.force("READ", "CUSTFILE", "23");
        IndexedFile<String, Xref> h = IndexedFile.randomInput(steps.step(), "CUSTFILE", readByCardNumber);
        h.open(OpenMode.INPUT);
        assertThat(h.read(A.cardNum())).isEqualTo("23");
        assertThat(h.recordRead()).isEmpty();
        steps.force("READ", "CUSTFILE", "00");
        assertThat(h.read(B.cardNum())).isEqualTo("00");
        assertThat(h.recordRead()).contains(B);
    }
}
