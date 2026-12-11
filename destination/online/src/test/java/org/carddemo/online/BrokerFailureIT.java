package org.carddemo.online;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.jms.ConnectionFactory;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.UncategorizedJmsException;
import org.springframework.jms.core.JmsTemplate;
import org.testcontainers.activemq.ArtemisContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * A task that committed and whose messages the broker refuses still ends as committed (unit online-broker-failure,
 * decisions G8, GR3, CR-R2, NW12-2). The messages of a task are put on their queues only after its unit of work has
 * committed (S13, G8); with no XA manager and no outbox they are then lost (G8), but the task ends as on a successful
 * run: its sends, its RETURN, the next transaction and commarea of the terminal (GR3).
 *
 * <p>The task: a program written here for the purpose, installed as COSGN00C (the program the CSD gives CC00), writes
 * one USRSEC record and XCTLs, in the same task, to the translated CORPT00C with a commarea that says "re-enter"; the
 * key of the task asks for the monthly report, confirmed. CORPT00C then writes the JCL of the report job to the
 * transient-data queue JOBS ({@code legacy/app/cbl/CORPT00C.cbl:462-535}) and ends with RETURN TRANSID(CR00). Every
 * expected value comes from that source or from the decisions named, never from what the region answers.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
@Import(BrokerFailureIT.TestDatabase.class)
@ExtendWith(OutputCaptureExtension.class)
class BrokerFailureIT {

    /** The clock of the task: 10 June 2022, as the scenarios of CORPT00C give it ({@code given.clock}). */
    static final Clock CLOCK = Clock.fixed(Instant.parse("2022-06-10T10:00:00Z"), ZoneOffset.UTC);

    /** The user the program written here writes, and the user of its commarea; no USRSEC record of the sample data has it. */
    static final String USER = "BRKUSR01";

    @Container
    @ServiceConnection
    static ArtemisContainer artemis = new ArtemisContainer(ServiceImages.artemis());

    @TestConfiguration(proxyBeanMethods = false)
    static class TestDatabase {
        @Bean
        @Primary
        DataSource productDatabase() {
            return ProductDatabase.dataSource();
        }
    }

    @Autowired
    Region.Queues brokerQueues;

    @Autowired
    ConnectionFactory connectionFactory;

    /**
     * The 17 records of JOB-DATA-1 ({@code CORPT00C.cbl:81-125}), each PIC X(80), that SUBMIT-JOB-TO-INTRDR writes one
     * by one to JOBS up to and including '/*EOF' ({@code :496-508}: the record is written after END-LOOP-YES is set).
     * The dates of a monthly report on 10 June 2022: from the first of the month ({@code :217-221}) to the day before
     * the first of the next month ({@code :223-236}), 2022-06-30, placed in FILLER-1, FILLER-2 and FILLER-3
     * ({@code :104-121}).
     */
    static final List<String> JOB_RECORDS = List.of(
            "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,",       // :84
            "// NOTIFY=&SYSUID",                                    // :86
            "//*",                                                  // :88
            "//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')",        // :90
            "//*",                                                  // :92
            "//STEP10 EXEC PROC=TRANREPT",                          // :94
            "//*",                                                  // :96
            "//STEP05R.SYMNAMES DD *",                              // :98
            "TRAN-CARD-NUM,263,16,ZD",                              // :100
            "TRAN-PROC-DT,305,10,CH",                               // :102
            "PARM-START-DATE,C'2022-06-01'",                        // :103-107
            "PARM-END-DATE,C'2022-06-30'",                          // :108-112
            "/*",                                                   // :114
            "//STEP10R.DATEPARM DD *",                              // :116
            "2022-06-01 2022-06-30",                                // :117-121
            "/*",                                                   // :123
            "/*EOF").stream()                                       // :125
            .map(r -> r + " ".repeat(80 - r.length())).toList();

    @BeforeEach
    @AfterEach
    void noUser() {
        ProductDatabase.jdbc().update("DELETE FROM users.usrsec WHERE sec_usr_id = ?", USER);
    }

    /** Writes the USRSEC record of {@link #USER} in the unit of work of the task, then XCTLs to CORPT00C (re-enter). */
    static OnlineProgram writesAUserThenTransfersToCorpt00c() {
        return new OnlineProgram() {
            @Override
            public String name() {
                return "COSGN00C";
            }

            @Override
            public Reply handle(Task task) {
                new JdbcTemplate(task.database()).update("INSERT INTO users.usrsec (sec_usr_id, sec_usr_fname, "
                        + "sec_usr_lname, sec_usr_pwd, sec_usr_type, sec_usr_filler) VALUES (?, ?, ?, ?, ?, ?)",
                        USER, " ".repeat(20), " ".repeat(20), "PASSWORD", "U", " ".repeat(23));
                // CARDDEMO-COMMAREA (COCOM01Y.cpy:19-44) as COMEN01C would pass it, with CDEMO-PGM-REENTER set (:31)
                return new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of("CORPT00C"), Optional.empty())),
                        Map.of("CDEMO-FROM-TRANID", "CM00", "CDEMO-FROM-PROGRAM", "COMEN01C", "CDEMO-TO-TRANID", "CR00",
                                "CDEMO-TO-PROGRAM", "CORPT00C", "CDEMO-USER-ID", USER, "CDEMO-USER-TYPE", "U", "CDEMO-PGM-CONTEXT", "1"),
                        List.of(), 0);
            }
        };
    }

    Terminals terminalsOver(Region.Queues queues) {
        Map<String, OnlineProgram> installed = Map.of("COSGN00C", writesAUserThenTransfersToCorpt00c(),
                "CORPT00C", Programs.online("CORPT00C").orElseThrow());
        return new Terminals(new Region(Csd.installed(), n -> Optional.ofNullable(installed.get(n)), ProductDatabase.dataSource(),
                new FileStates(Csd.installed()), queues, CLOCK));
    }

    /** ENTER on CORPT0A with the monthly report selected and confirmed ({@code CORPT00C.cbl:213}, {@code :478}). */
    static final Map<String, String> MONTHLY_CONFIRMED = Map.of("MONTHLY", "X", "CONFIRM", "Y");

    static Reply.Screen lastScreen(Region.Outcome o) {
        return (Reply.Screen) o.sends().getLast();
    }

    int usrsecRows() {
        return ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM users.usrsec WHERE sec_usr_id = ?", Integer.class, USER);
    }

    /** The end of the submitting task, as CORPT00C.cbl:445-456 and :585-591 give it; the same with or without a broker. */
    static void endsAsASubmittedReport(Region.Outcome o) {
        assertThat(o.transactionId()).isEqualTo("CC00");
        assertThat(o.programs()).extracting(Region.ProgramRun::program).containsExactly("COSGN00C", "CORPT00C");
        assertThat(o.programs()).allMatch(Region.ProgramRun::installed);
        // one SEND MAP, the screen of PROCESS-ENTER-KEY after the job was written (:445-454, :556-580)
        assertThat(o.sends()).hasSize(1);
        Reply.Screen screen = lastScreen(o);
        assertThat(screen.map()).isEqualTo("CORPT0A");
        assertThat(screen.mapset()).isEqualTo("CORPT00");
        assertThat(screen.fields().get("ERRMSG").stripTrailing()).isEqualTo("Monthly report submitted for printing ...");   // :449-452
        assertThat(screen.cursor()).contains("MONTHLY");                                                                   // :453
        // EXEC CICS RETURN TRANSID (WS-TRANID 'CR00') COMMAREA (CARDDEMO-COMMAREA) (:585-591, :38)
        assertThat(o.end().kind()).isEqualTo(Region.EndKind.RETURN);
        assertThat(o.end().nextTransactionId()).contains("CR00");
        Map<String, String> commarea = o.end().nextCommarea().orElseThrow();
        assertThat(commarea.get("CDEMO-PGM-CONTEXT")).isEqualTo("1");   // CDEMO-PGM-REENTER, kept by CORPT00C (:177)
        assertThat(commarea.get("CDEMO-USER-ID")).isEqualTo(USER);      // as the first program passed it
    }

    @Test
    void a_task_whose_messages_the_broker_refuses_after_the_commit_ends_as_committed_and_the_terminal_goes_on(CapturedOutput log) {
        List<List<Reply.Message>> refused = new ArrayList<>();
        Region.Queues refusing = messages -> {
            refused.add(messages);
            throw new UncategorizedJmsException("the broker refuses the messages (test)");
        };
        Terminals terminals = terminalsOver(refusing);
        String terminal = terminals.open();

        Region.Outcome submitted = terminals.press(terminal, Aid.ENTER, Optional.of("CC00"), Optional.of("CORPT0A"), MONTHLY_CONFIRMED);

        // GR3: the task ends as on a successful run
        endsAsASubmittedReport(submitted);
        // S13, G8: the put came after the commit, so the database change of the task stays
        assertThat(usrsecRows()).isEqualTo(1);
        // the region did offer the broker the messages of the task, once, in the order they were written (G8: no retry)
        assertThat(refused).hasSize(1);
        assertThat(refused.getFirst()).extracting(Reply.Message::queue).containsOnly("JOBS");   // QUEUE ('JOBS'), :517-518
        assertThat(refused.getFirst()).extracting(Reply.Message::body).containsExactlyElementsOf(JOB_RECORDS);
        // GR3: the failure is logged with the transaction and the queue
        assertThat(log.getOut() + log.getErr()).containsPattern("transaction CC00.*JOBS");

        // the next key of the same terminal runs CR00 with the commarea of that RETURN: CORPT00C sees EIBCALEN > 0 and
        // CDEMO-PGM-REENTER (:172-183), so ENTER with no report selected answers WHEN OTHER of PROCESS-ENTER-KEY
        // (:436-441). With no commarea it would XCTL to COSGN00C (:172-174); without REENTER it would show the empty
        // screen (:177-181).
        Map<String, String> nothingSelected = Map.of("MONTHLY", " ", "YEARLY", " ", "CUSTOM", " ");
        Region.Outcome next = terminals.press(terminal, Aid.ENTER, Optional.empty(), Optional.of("CORPT0A"), nothingSelected);
        assertThat(next.transactionId()).isEqualTo("CR00");
        assertThat(next.programs()).extracting(Region.ProgramRun::program).containsExactly("CORPT00C");
        assertThat(lastScreen(next).fields().get("ERRMSG").stripTrailing()).isEqualTo("Select a report type to print report...");
        assertThat(next.end().nextTransactionId()).contains("CR00");
        assertThat(refused).hasSize(1);   // that task wrote nothing to JOBS
    }

    @Test
    void the_same_task_with_a_broker_that_accepts_puts_exactly_the_records_corpt00c_writes() {
        JmsTemplate jms = new JmsTemplate(connectionFactory);
        jms.setReceiveTimeout(500);
        while (jms.receive("JOBS") != null) {
            // empties the queue of what another test left
        }
        Terminals terminals = terminalsOver(brokerQueues);
        String terminal = terminals.open();

        Region.Outcome submitted = terminals.press(terminal, Aid.ENTER, Optional.of("CC00"), Optional.of("CORPT0A"), MONTHLY_CONFIRMED);

        endsAsASubmittedReport(submitted);
        assertThat(usrsecRows()).isEqualTo(1);
        jms.setReceiveTimeout(10_000);
        List<String> got = new ArrayList<>();
        for (Object m = jms.receiveAndConvert("JOBS"); m != null; m = jms.receiveAndConvert("JOBS")) {
            got.add((String) m);
            jms.setReceiveTimeout(2_000);
        }
        assertThat(got).containsExactlyElementsOf(JOB_RECORDS);
    }
}
