package org.carddemo.sharedcore.file;

import static org.assertj.core.api.Assertions.assertThat;

import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.TestSteps;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The FILE STATUS of each statement on an indexed file, on the in-memory keyed file (the keyed file on a table is
 * tested against the database by KeyedTableIT; the statuses do not depend on it). Expected values: the statuses the
 * programs test, line cited; the others as the reference runtime answered them (probe
 * {@code src/test/resources/batch/file-status-probe/output.txt}, line quoted), except two that follow IBM, said so.
 * This lives in the package of the in-memory double, which is not public.
 */
class IndexedFileTest {

    record Rec(String key, String data) {
    }

    TestSteps steps;
    InMemoryKeyedFile<String, Rec> table;

    @BeforeEach
    void setUp() {
        steps = new TestSteps().dataset(Dataset.table("KSFILE", "test.ks", true)).dataset(Dataset.table("NOFILE", "test.none", false));
        table = new InMemoryKeyedFile<>("KSFILE", Rec::key, Comparators.characters(), () -> true);
        table.write(new Rec("BBBB", "000002"));
        table.write(new Rec("AAAA", "000001"));
        table.write(new Rec("CCCC", "000003"));
    }

    private IndexedFile<String, Rec> file(AccessMode access) {
        return IndexedFile.of(steps.step(), table, access, Rec::key);
    }

    /** CBACT02C.cbl:93-98: READ in key order, '00' for each record, '10' at the end; "KS READ AFTER END 46". */
    @Test
    void sequential_read_in_key_order_then_end_of_file_then_46() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(new Rec("AAAA", "000001"));
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(new Rec("CCCC", "000003"));
        assertThat(f.read()).isEqualTo("10");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read()).isEqualTo("46");
        assertThat(f.close()).isEqualTo("00");
        assertThat(steps.announced).containsExactly("OPEN KSFILE", "READ KSFILE", "READ KSFILE", "READ KSFILE", "READ KSFILE",
                "READ KSFILE", "CLOSE KSFILE");
    }

    /** references/cases/CBACT02C/no-cardfile: OPEN INPUT of a dataset that is not there answers 35 ("KS OPEN INPUT MISSING 35"). */
    @Test
    void open_of_a_dataset_that_is_not_there_is_35() {
        IndexedFile<String, Rec> f = IndexedFile.of(steps.step(), new InMemoryKeyedFile<>("NOFILE", Rec::key, Comparators.characters(), () -> true),
                AccessMode.SEQUENTIAL, Rec::key);

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("35");
        assertThat(f.open(OpenMode.I_O)).isEqualTo("35");
        assertThat(f.status()).isEqualTo("35");
        assertThat(f.read()).isEqualTo("47");
    }

    /** "PS READ NOT OPEN 47", "PS CLOSE NOT OPEN 42", "PS WRITE NOT OPEN 48", "PS OPEN WHEN OPEN 41", "KS REWRITE WHEN INPUT 49", "KS WRITE WHEN INPUT 48". */
    @Test
    void statements_the_open_mode_does_not_allow() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);

        assertThat(f.read()).isEqualTo("47");
        assertThat(f.close()).isEqualTo("42");
        assertThat(f.write(new Rec("DDDD", "x"))).isEqualTo("48");
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("41");
        assertThat(f.rewrite(new Rec("AAAA", "x"))).isEqualTo("49");
        assertThat(f.write(new Rec("DDDD", "x"))).isEqualTo("48");
        assertThat(f.delete()).isEqualTo("49");
    }

    /**
     * "KS REWRITE NO READ 43", "KS REWRITE SAME KEY 00", "KS DELETE AFTER REWRITE 43", "KS DELETE AFTER READ"; a REWRITE whose
     * key is not the key of the record read is 21 (IBM: sequence error; the reference runtime answers 22, "KS REWRITE
     * OTHER KEY 22").
     */
    @Test
    void sequential_rewrite_and_delete_need_the_record_read() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);
        f.open(OpenMode.I_O);

        assertThat(f.rewrite(new Rec("AAAA", "999999"))).isEqualTo("43");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.rewrite(new Rec("BBBB", "999999"))).isEqualTo("21");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.rewrite(new Rec("BBBB", "777777"))).isEqualTo("00");
        assertThat(table.peek("BBBB")).contains(new Rec("BBBB", "777777"));
        assertThat(f.delete()).isEqualTo("43");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.delete()).isEqualTo("00");
        assertThat(table.peek("CCCC")).isEmpty();
    }

    /** CBACT04C.cbl:373-378 and 436: READ by key '00' or '23'; "KR WRITE DUPLICATE 22", "KR DELETE MISSING 23", "KR DELETE 00", "KR REWRITE OTHER NO READ 00". */
    @Test
    void random_access_by_key() {
        IndexedFile<String, Rec> f = file(AccessMode.RANDOM);
        f.open(OpenMode.I_O);

        assertThat(f.read("QQQQ")).isEqualTo("23");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read("BBBB")).isEqualTo("00");
        assertThat(f.recordRead()).contains(new Rec("BBBB", "000002"));
        assertThat(f.write(new Rec("AAAA", "x"))).isEqualTo("22");
        assertThat(f.write(new Rec("DDDD", "000004"))).isEqualTo("00");
        assertThat(f.rewrite(new Rec("AAAA", "555555"))).isEqualTo("00");
        assertThat(table.peek("AAAA")).contains(new Rec("AAAA", "555555"));
        assertThat(f.delete("QQQQ")).isEqualTo("23");
        assertThat(f.delete("DDDD")).isEqualTo("00");
        assertThat(f.close()).isEqualTo("00");
    }

    /** REWRITE by a key that is not there: 23 (IBM: record not found; the reference runtime answers 21, "KR REWRITE MISSING 21"). "KR DELETE WHEN INPUT 49". */
    @Test
    void random_rewrite_of_a_missing_key_is_23() {
        IndexedFile<String, Rec> f = file(AccessMode.RANDOM);
        f.open(OpenMode.I_O);
        assertThat(f.rewrite(new Rec("QQQQ", "555555"))).isEqualTo("23");
        f.close();
        f.open(OpenMode.INPUT);
        assertThat(f.delete("AAAA")).isEqualTo("49");
    }

    /** "KD READ NEXT AFTER OPEN 00 AAAA", "KD READ KEY 00 CCCC", "KD READ NEXT AFTER KEY 10", "KD NEXT AFTER KEY AAAA 00 BBBB". */
    @Test
    void dynamic_read_by_key_positions_read_next() {
        IndexedFile<String, Rec> f = file(AccessMode.DYNAMIC);
        f.open(OpenMode.INPUT);

        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead().orElseThrow().key()).isEqualTo("AAAA");
        assertThat(f.read("CCCC")).isEqualTo("00");
        assertThat(f.read()).isEqualTo("10");
        assertThat(f.read("AAAA")).isEqualTo("00");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead().orElseThrow().key()).isEqualTo("BBBB");
    }

    /** "KS START GE 00", "KS READ AFTER START 00 BBBB...", "KS START EQ NOT FOUND 23", "KS READ AFTER FAILED STA 46". */
    @Test
    void start_positions_the_next_read() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);
        f.open(OpenMode.INPUT);

        assertThat(f.start("B", StartMode.GREATER_OR_EQUAL)).isEqualTo("00");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead().orElseThrow().key()).isEqualTo("BBBB");
        assertThat(f.start("ZZZZ", StartMode.EQUAL)).isEqualTo("23");
        assertThat(f.read()).isEqualTo("46");
    }

    /** OPEN OUTPUT, WRITE 00 and 22 for a key that exists ("KR WRITE DUPLICATE 22"); "PS READ WHEN OUTPUT 47". */
    @Test
    void output_writes() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);
        f.open(OpenMode.OUTPUT);

        assertThat(f.write(new Rec("DDDD", "000004"))).isEqualTo("00");
        assertThat(f.write(new Rec("DDDD", "000005"))).isEqualTo("22");
        assertThat(f.read()).isEqualTo("47");
        assertThat(table.peek("DDDD")).contains(new Rec("DDDD", "000004"));
    }

    /**
     * Decision T2R2 (BF12 overturned): OPEN OUTPUT of an indexed file removes every record of its table. CBTRN02C opens
     * the INDEXED TRANFILE OUTPUT ({@code legacy/app/cbl/CBTRN02C.cbl:34-38, 254-256}) after {@code TRANFILE.jcl} STEP15
     * loaded the INIT record into it, and the recordings show the file holding only what the program wrote (T2R1:
     * {@code references/cases/CBTRN02C/posttran-step15}). So after OPEN OUTPUT ('00') and CLOSE, an OPEN INPUT reads
     * '10' at once, as on an empty file (decision K6).
     */
    @Test
    void open_output_empties_the_table_of_every_record() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);

        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("00");
        assertThat(table.peek("AAAA")).isEmpty();
        assertThat(table.peek("BBBB")).isEmpty();
        assertThat(table.peek("CCCC")).isEmpty();
        assertThat(f.close()).isEqualTo("00");
        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.read()).isEqualTo("10");
        assertThat(f.recordRead()).isEmpty();
    }

    /**
     * T2R2: what the program writes after OPEN OUTPUT is all the file holds (posttran-step15: TRANFILE holds only the 262
     * records CBTRN02C wrote, the INIT record gone). In RANDOM access, as CBTRN02C declares TRANFILE ({@code
     * CBTRN02C.cbl:36}); a key that was in the table before is no longer a duplicate ('00', not '22').
     */
    @Test
    void open_output_empties_then_holds_only_what_is_written() {
        IndexedFile<String, Rec> f = file(AccessMode.RANDOM);

        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("00");
        assertThat(f.write(new Rec("DDDD", "000004"))).isEqualTo("00");
        assertThat(f.write(new Rec("AAAA", "000009"))).isEqualTo("00");
        assertThat(f.close()).isEqualTo("00");

        IndexedFile<String, Rec> g = file(AccessMode.SEQUENTIAL);
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(g.read()).isEqualTo("00");
        assertThat(g.recordRead()).contains(new Rec("AAAA", "000009"));
        assertThat(g.read()).isEqualTo("00");
        assertThat(g.recordRead()).contains(new Rec("DDDD", "000004"));
        assertThat(g.read()).isEqualTo("10");
    }

    /**
     * The emptying is part of performing the OPEN (issue #166, decision PC1): an OPEN OUTPUT forced to a failure is not
     * performed and leaves every record; one forced to success is performed with its effects and empties the table.
     */
    @Test
    void open_output_empties_nothing_when_forced_to_fail_and_empties_when_forced_to_succeed() {
        steps.force("OPEN", "KSFILE", "93");
        JobStep step = steps.step();
        IndexedFile<String, Rec> f = IndexedFile.of(step, table, AccessMode.SEQUENTIAL, Rec::key);

        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("93");
        assertThat(f.isOpen()).isFalse();
        assertThat(table.peek("AAAA")).contains(new Rec("AAAA", "000001"));
        assertThat(table.peek("BBBB")).contains(new Rec("BBBB", "000002"));
        assertThat(table.peek("CCCC")).contains(new Rec("CCCC", "000003"));

        steps.force("OPEN", "KSFILE", "00");
        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("00");
        assertThat(table.peek("AAAA")).isEmpty();
        assertThat(table.peek("BBBB")).isEmpty();
        assertThat(table.peek("CCCC")).isEmpty();
    }

    /** "PS OPEN WHEN OPEN 41": an OPEN OUTPUT of a file already open is not performed, and leaves every record. */
    @Test
    void open_output_empties_nothing_on_a_file_already_open() {
        IndexedFile<String, Rec> f = file(AccessMode.SEQUENTIAL);

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("41");
        assertThat(table.peek("AAAA")).contains(new Rec("AAAA", "000001"));
        assertThat(table.peek("BBBB")).contains(new Rec("BBBB", "000002"));
        assertThat(table.peek("CCCC")).contains(new Rec("CCCC", "000003"));
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).contains(new Rec("AAAA", "000001"));
    }

    /**
     * Decision PC1: a forced failure is the status and is not performed (CBACT02CTest forces OPEN 93 and READ 46); a
     * forced success is performed with its effects: OPEN forced 00 opens a dataset that is not there, READ forced 00
     * returns the record and moves on.
     */
    @Test
    void forced_answers() {
        steps.force("READ", "KSFILE", "46");
        JobStep step = steps.step();
        IndexedFile<String, Rec> f = IndexedFile.of(step, table, AccessMode.SEQUENTIAL, Rec::key);
        f.open(OpenMode.INPUT);

        assertThat(f.read()).isEqualTo("46");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead().orElseThrow().key()).isEqualTo("AAAA");   // the forced 46 read nothing

        steps.force("OPEN", "NOFILE", "00").force("READ", "NOFILE", "00");
        InMemoryKeyedFile<String, Rec> none = new InMemoryKeyedFile<>("NOFILE", Rec::key, Comparators.characters(), () -> true);
        none.write(new Rec("EEEE", "1"));
        IndexedFile<String, Rec> g = IndexedFile.of(step, none, AccessMode.SEQUENTIAL, Rec::key);
        assertThat(g.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(g.read()).isEqualTo("00");
        assertThat(g.recordRead()).contains(new Rec("EEEE", "1"));
        assertThat(g.read()).isEqualTo("10");

        steps.force("OPEN", "NOFILE", "93");
        IndexedFile<String, Rec> h = IndexedFile.of(step, none, AccessMode.SEQUENTIAL, Rec::key);
        assertThat(h.open(OpenMode.INPUT)).isEqualTo("93");
        assertThat(h.isOpen()).isFalse();
    }
}
