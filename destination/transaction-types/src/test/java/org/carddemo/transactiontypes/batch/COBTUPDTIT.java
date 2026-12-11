package org.carddemo.transactiontypes.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobLog;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * COBTUPDT on the real database, with INPFILE as a file of 53-byte cp037 records (decision TT7): the paths the
 * scenarios of {@code tests/scenarios/COBTUPDT} describe but the harness cannot set up (INPFILE has no field layout,
 * decision D8). Expected values come from the source, {@code legacy/app/app-transaction-type-db2/cbl/COBTUPDT.cbl},
 * with the lines cited; the rows are the sample of {@code legacy/app/app-transaction-type-db2/ctl/DB2LTTYP.ctl:17-23}
 * and {@code DB2LTCAT.ctl:20-21}; the SQLCODEs are DB2's as the shared core answers them (-803 duplicate key, +100 no
 * row, -532 delete refused by a foreign key, -911 with the unit of work undone). Not verified by execution on DB2.
 */
@Timeout(60)
class COBTUPDTIT {

    private static final String X = "transaction_types.transaction_type";
    private static final String DESC_A = "A".repeat(50);
    private static final String DESC_B = "B".repeat(50);

    @TempDir
    Path work;

    private final JdbcTemplate jdbc = ProductDatabase.jdbc();
    private final List<String> log = new ArrayList<>();

    @BeforeEach
    void sample() {
        jdbc.execute("TRUNCATE transaction_types.transaction_type_category, " + X);
        String[][] types = {{"01", "PURCHASE"}, {"02", "PAYMENT"}, {"03", "CREDIT"}, {"04", "AUTHORIZATION"},
            {"05", "REFUND"}, {"06", "REVERAL"}, {"07", "ADJUSTMENT"}};
        for (String[] t : types) {
            jdbc.update("INSERT INTO " + X + " (tr_type, tr_description) VALUES (?, ?)", t[0], t[1]);
        }
        jdbc.update("INSERT INTO transaction_types.transaction_type_category VALUES ('01', '0001', 'REGULAR SALES DRAFT')");
    }

    /** Cards of 53 characters (INPUT-TYPE X(1), INPUT-TR-NUMBER X(2), INPUT-TR-DESC X(50), :39-46), in cp037. */
    private Path cards(String... cards) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (String c : cards) {
            String padded = (c + " ".repeat(53)).substring(0, 53);
            out.writeBytes(CodePage.CP037.encode(padded));
        }
        Path p = work.resolve("INPFILE");
        Files.write(p, out.toByteArray());
        return p;
    }

    private JobStep step(Path inpfile, Responses responses, JobLog jobLog) {
        Platform platform = new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                throw new AssertionError("COBTUPDT calls no abend routine");
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
                throw new AssertionError("COBTUPDT does not wait");
            }
        };
        return new JobStep("COBTUPDT", Optional.empty(), Clock.systemUTC(), new BufferedReader(new StringReader("")),
                Map.of("INPFILE", Dataset.file("INPFILE", inpfile)), jobLog, platform, ProductDatabase.dataSource(), responses);
    }

    private int run(Path inpfile, Responses responses) {
        return new COBTUPDT().run(step(inpfile, responses, log::add));
    }

    private String description(String type) {
        List<String> d = jdbc.queryForList("SELECT tr_description FROM " + X + " WHERE tr_type = ?", String.class, type);
        return d.isEmpty() ? null : d.get(0);
    }

    private static String msg(String text) {
        return (text + " ".repeat(80)).substring(0, 80);                 // WS-RETURN-MSG X(80), DISPLAYed whole (:231)
    }

    /** One forced answer for the n-th execution of a verb on a resource. */
    private static Responses force(String verb, String resource, int occurrence, String response) {
        int[] seen = {0};
        return (command, res) -> {
            if (command.equals(verb) && res.equals(resource) && ++seen[0] == occurrence) {
                return Optional.of(new Responses.Forced(response, Map.of()));
            }
            return Optional.empty();
        };
    }

    /** Thrown by the job log to cut a run that does not end. */
    private static final class Cut extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    @Test
    void the_program_is_registered() {
        assertThat(Programs.batch("COBTUPDT")).get().isInstanceOf(COBTUPDT.class);
    }

    /** OPEN OK (:83-85), the first READ is AT END (:101-102), CLOSE (:235), STOP RUN; RETURN-CODE never set. */
    @Test
    void an_empty_input_opens_and_stops() throws IOException {
        assertThat(run(cards(), Responses.NONE)).isZero();
        assertThat(log).containsExactly("OPEN FILE OK");
    }

    /**
     * A, U, D and * (:110-121): the row inserted with its 50 characters, trailing blanks included (the X(50)
     * INPUT-REC-DESC, :146; decision TT2); the description of 02 replaced (:172-174); 03 deleted (:202-203); the
     * comment line displayed and ignored. Every card is DISPLAYed after 'PROCESSING   ' (:105). Committed at the end.
     */
    @Test
    void adds_updates_deletes_and_ignores_comments() throws IOException {
        int rc = run(cards("A10SHORT", "U02" + DESC_B, "D03IGNORED", "*!?" + DESC_A), Responses.NONE);

        assertThat(rc).isZero();
        assertThat(log).containsExactly(
                "OPEN FILE OK",
                "PROCESSING   A10SHORT" + " ".repeat(45),
                "ADDING RECORD",
                "RECORD INSERTED SUCCESSFULLY",
                "PROCESSING   U02" + DESC_B,
                "UPDATING RECORD",
                "RECORD UPDATED SUCCESSFULLY",
                "PROCESSING   D03IGNORED" + " ".repeat(43),
                "DELETING RECORD",
                "RECORD DELETED SUCCESSFULLY",
                "PROCESSING   *!?" + DESC_A,
                "IGNORING COMMENTED LINE");
        assertThat(description("10")).isEqualTo("SHORT" + " ".repeat(45));
        assertThat(description("02")).isEqualTo(DESC_B);
        assertThat(description("03")).isNull();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM " + X, Integer.class)).isEqualTo(7);
    }

    /**
     * A duplicate key: -803, edited by ----9 as ' -803' (:65, :149), in the message of :155-161, DISPLAYed by 9999-ABEND
     * with RETURN-CODE 4 (:230-232), and the program goes on with the next card; a later success does not reset
     * RETURN-CODE.
     */
    @Test
    void a_duplicate_insert_reports_803_and_goes_on() throws IOException {
        int rc = run(cards("A01" + DESC_A, "U04" + DESC_B), Responses.NONE);

        assertThat(rc).isEqualTo(4);
        assertThat(log).containsExactly(
                "OPEN FILE OK",
                "PROCESSING   A01" + DESC_A,
                "ADDING RECORD",
                msg("Error accessing: TRANSACTION_TYPE table. SQLCODE: -803"),
                "PROCESSING   U04" + DESC_B,
                "UPDATING RECORD",
                "RECORD UPDATED SUCCESSFULLY");
        assertThat(description("01")).isEqualTo("PURCHASE");
        assertThat(description("04")).isEqualTo(DESC_B);
    }

    /**
     * WS-RETURN-MSG is never cleared and STRING does not pad: 'ERROR: TYPE NOT VALID' (21 characters, :123-127)
     * overwrites only the start of the -803 message, then 'No records found.' (17, :181-183 and :211-213) only the
     * start of that. UPDATE and DELETE of a type that is not there answer +100.
     */
    @Test
    void shorter_messages_keep_the_tail_of_the_earlier_ones() throws IOException {
        int rc = run(cards("A01" + DESC_A, "X02" + DESC_B, "U99" + DESC_B, "D99" + DESC_A), Responses.NONE);

        assertThat(rc).isEqualTo(4);
        assertThat(log).containsExactly(
                "OPEN FILE OK",
                "PROCESSING   A01" + DESC_A,
                "ADDING RECORD",
                msg("Error accessing: TRANSACTION_TYPE table. SQLCODE: -803"),
                "PROCESSING   X02" + DESC_B,
                msg("ERROR: TYPE NOT VALIDSACTION_TYPE table. SQLCODE: -803"),
                "PROCESSING   U99" + DESC_B,
                "UPDATING RECORD",
                msg("No records found.ALIDSACTION_TYPE table. SQLCODE: -803"),
                "PROCESSING   D99" + DESC_A,
                "DELETING RECORD",
                msg("No records found.ALIDSACTION_TYPE table. SQLCODE: -803"));
    }

    /** A lowercase type is not one of the WHEN of :110-121: WHEN OTHER, RETURN-CODE 4, nothing written. */
    @Test
    void an_unknown_type_is_reported_with_return_code_4() throws IOException {
        assertThat(run(cards("a01" + DESC_A), Responses.NONE)).isEqualTo(4);
        assertThat(log).containsExactly("OPEN FILE OK", "PROCESSING   a01" + DESC_A, msg("ERROR: TYPE NOT VALID"));
        assertThat(description("01")).isEqualTo("PURCHASE");
    }

    /** DELETE of 01, which TRANSACTION_TYPE_CATEGORY refers to (ON DELETE RESTRICT, decision D14): -532, the row kept. */
    @Test
    void a_delete_refused_by_the_categories_reports_532() throws IOException {
        assertThat(run(cards("D01"), Responses.NONE)).isEqualTo(4);
        assertThat(log).containsExactly("OPEN FILE OK", "PROCESSING   D01" + " ".repeat(50), "DELETING RECORD",
                msg("Error accessing: TRANSACTION_TYPE table. SQLCODE: -532"));
        assertThat(description("01")).isEqualTo("PURCHASE");
    }

    /**
     * -911 on the UPDATE: DB2 rolls the unit of work back to the last commit, and COBTUPDT never commits (:132-233), so
     * the insert of the first card is undone too; the program goes on and the step ends normally.
     */
    @Test
    void a_911_undoes_the_work_of_the_step_so_far() throws IOException {
        int rc = run(cards("A10NEW", "U02" + DESC_B, "A11LATER"), force("UPDATE", "CARDDEMO.TRANSACTION_TYPE", 1, "-911"));

        assertThat(rc).isEqualTo(4);
        assertThat(log).containsExactly(
                "OPEN FILE OK",
                "PROCESSING   A10NEW" + " ".repeat(47),
                "ADDING RECORD",
                "RECORD INSERTED SUCCESSFULLY",
                "PROCESSING   U02" + DESC_B,
                "UPDATING RECORD",
                msg("Error accessing: TRANSACTION_TYPE table. SQLCODE: -911"),
                "PROCESSING   A11LATER" + " ".repeat(45),
                "ADDING RECORD",
                "RECORD INSERTED SUCCESSFULLY");
        assertThat(description("10")).isNull();
        assertThat(description("02")).isEqualTo("PAYMENT");
        assertThat(description("11")).isEqualTo("LATER" + " ".repeat(45));
    }

    /** A positive SQLCODE other than +100 matches no WHEN (:151-163): nothing displayed, RETURN-CODE unchanged. */
    @Test
    void a_positive_warning_displays_nothing() throws IOException {
        assertThat(run(cards("A10NEW"), force("INSERT", "CARDDEMO.TRANSACTION_TYPE", 1, "+1"))).isZero();
        assertThat(log).containsExactly("OPEN FILE OK", "PROCESSING   A10NEW" + " ".repeat(47), "ADDING RECORD");
    }

    /**
     * A READ that fails without the AT END condition (status 30) leaves WS-INPUT-REC as it was (READ ... INTO,
     * :101-103), and the status is not tested: the previous card is processed again.
     */
    @Test
    void a_failed_read_processes_the_previous_card_again() throws IOException {
        int rc = run(cards("*!?" + DESC_A), force("READ", "INPFILE", 2, "30"));

        assertThat(rc).isZero();
        assertThat(log).containsExactly("OPEN FILE OK",
                "PROCESSING   *!?" + DESC_A, "IGNORING COMMENTED LINE",
                "PROCESSING   *!?" + DESC_A, "IGNORING COMMENTED LINE");
    }

    /** The status of CLOSE is not tested (:234-236): RETURN-CODE 0. */
    @Test
    void a_failed_close_is_not_reported() throws IOException {
        assertThat(run(cards(), force("CLOSE", "INPFILE", 1, "30"))).isZero();
        assertThat(log).containsExactly("OPEN FILE OK");
    }

    /**
     * An OPEN that fails is only displayed (:86-87); every READ of the file that is not open answers 47, never the AT
     * END condition, so WS-INPUT-REC stays spaces (:71-77), the blank type goes to WHEN OTHER, and the loop of :93-96
     * never ends. The run is cut here by the job log after ten lines (the legacy's would run until the system cancels
     * it).
     */
    @Test
    void after_a_failed_open_the_loop_never_ends() {
        List<String> lines = new ArrayList<>();
        JobLog bounded = line -> {
            lines.add(line);
            if (lines.size() == 10) {
                throw new Cut();
            }
        };
        assertThatThrownBy(() -> new COBTUPDT().run(step(work.resolve("MISSING"), Responses.NONE, bounded)))
                .isInstanceOf(Cut.class);
        assertThat(lines.get(0)).isEqualTo("OPEN FILE NOT OK");
        for (int i = 1; i < 10; i += 2) {
            assertThat(lines.get(i)).isEqualTo("PROCESSING   " + " ".repeat(53));
        }
        for (int i = 2; i < 10; i += 2) {
            assertThat(lines.get(i)).isEqualTo(msg("ERROR: TYPE NOT VALID"));
        }
    }
}
