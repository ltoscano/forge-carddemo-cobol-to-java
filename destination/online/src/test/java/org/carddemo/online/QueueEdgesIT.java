package org.carddemo.online;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.jms.BytesMessage;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import java.nio.charset.Charset;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.UnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWorkPolicy;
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
import org.springframework.jms.core.JmsTemplate;
import org.testcontainers.activemq.ArtemisContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * The queues that start CODATE01, COACCT01 and COPAUA0C (unit online-queue-edges, decisions I7, I16, QER1), on the real
 * broker and the real database, with the translated programs: a message put on a request queue starts the transaction
 * of that queue, and what the program puts reaches its queue, with the identity, the unit of work, the conversion and
 * the order the program asks. Every expected value comes from the sources of the three programs (cited at each
 * assertion), from S1 or from a decision of the log named there, never from what the region answers. This test is not
 * independent of the region's author (I16): the pull request lists every assertion and its source.
 *
 * <p>The request queues are a decision of the unit (no queue is defined under {@code legacy/}; {@code queue-triggers.tsv}).
 * The clock of the tasks is 10 June 2022, 10:00:00 UTC.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
@Import(QueueEdgesIT.TestRegion.class)
@ExtendWith(OutputCaptureExtension.class)
class QueueEdgesIT {

    static final Instant NOW = Instant.parse("2022-06-10T10:00:00Z");

    static final String DATE_REQUEST = "CARD.DEMO.REQUEST.DATE";
    static final String DATE_REPLY = "CARD.DEMO.REPLY.DATE";        // CODATE01.cbl:147
    static final String ACCT_REQUEST = "CARD.DEMO.REQUEST.ACCT";
    static final String ACCT_REPLY = "CARD.DEMO.REPLY.ACCT";        // COACCT01.cbl:198
    static final String ERROR_QUEUE = "CARD.DEMO.ERROR";            // CODATE01.cbl:243, COACCT01.cbl:294
    static final String PAUTH_REQUEST = "AWS.M2.CARDDEMO.PAUTH.REQUEST";
    /** The reply queue the requester of an authorization names (COPAUA0C replies where the request asks: :413, :737). */
    static final String PAUTH_REPLY = "QUEUE.EDGES.PAUTH.REPLY";

    /** Programs the test puts in place of an installed one, by name (empty: the translated programs). */
    static final Map<String, OnlineProgram> REPLACED = new ConcurrentHashMap<>();

    @Container
    @ServiceConnection
    static ArtemisContainer artemis = new ArtemisContainer(ServiceImages.artemis());

    @TestConfiguration(proxyBeanMethods = false)
    static class TestRegion {
        @Bean
        @Primary
        DataSource productDatabase() {
            return ProductDatabase.dataSource();
        }

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }

        /** The region of the application, with the programs of {@link #REPLACED} in place of the installed ones. */
        @Bean
        @Primary
        Region testRegion(Csd csd, FileStates fileStates, Region.Queues queues, Clock fixedClock) {
            return new Region(csd, n -> Optional.ofNullable(REPLACED.get(n)).or(() -> Programs.online(n)), ProductDatabase.dataSource(),
                    fileStates, queues, fixedClock);
        }
    }

    @Autowired
    ConnectionFactory connectionFactory;

    @Autowired
    QueueListeners listeners;

    JmsTemplate jms;

    @BeforeEach
    void emptyQueues() {
        jms = new JmsTemplate(connectionFactory);
        jms.setReceiveTimeout(300);
        for (String q : List.of(DATE_REPLY, ACCT_REPLY, ERROR_QUEUE, PAUTH_REPLY)) {
            while (jms.receive(q) != null) {
                // what an earlier test left
            }
        }
        REPLACED.clear();
    }

    @AfterEach
    void installedPrograms() {
        REPLACED.clear();
        listeners.start();
    }

    // ------------------------------------------------------------------------------------------------- helpers

    void sendText(String queue, String body, Map<String, String> properties, String correlationId, String replyTo) {
        jms.send(queue, session -> {
            TextMessage m = session.createTextMessage(body);
            for (Map.Entry<String, String> p : properties.entrySet()) {
                m.setStringProperty(p.getKey(), p.getValue());
            }
            if (correlationId != null) {
                m.setJMSCorrelationID(correlationId);
            }
            if (replyTo != null) {
                m.setJMSReplyTo(session.createQueue(replyTo));
            }
            return m;
        });
    }

    Message receive(String queue, long millis) {
        jms.setReceiveTimeout(millis);
        return jms.receive(queue);
    }

    static String text(Message m) throws JMSException {
        assertThat(m).isInstanceOf(TextMessage.class);
        return ((TextMessage) m).getText();
    }

    int requestsLeft(String queue) {
        return jms.browse(queue, (session, browser) -> Collections.list(browser.getEnumeration()).size());
    }

    static String id(String prefix, int n) {
        String s = prefix + n;
        return s + "0".repeat(24 - s.length());
    }

    /** "SYSTEM DATE : " WS-MMDDYYYY "SYSTEM TIME : " WS-TIME into REPLY-MESSAGE, PIC X(1000) after MOVE SPACES. */
    static final String DATE_REPLY_BODY = "SYSTEM DATE : 06-10-2022SYSTEM TIME : 10:00:00";

    // ------------------------------------------------------------------------------------------------- CDRD

    @Test
    void a_date_request_starts_codate01_whose_reply_keeps_the_identity_of_the_request() throws Exception {
        String msgId = id("QEDATEMSG", 1);
        String correlId = id("QEDATECOR", 1);
        sendText(DATE_REQUEST, "DATE00000001", Map.of("MQMD_MSGID", msgId, "MQMD_CORRELID", correlId), null, null);

        Message reply = receive(DATE_REPLY, 20_000);
        assertThat(reply).as("the reply of CODATE01 on its reply queue (CODATE01.cbl:147, :383)").isNotNull();
        String body = text(reply);
        // STRING 'SYSTEM DATE : ' WS-MMDDYYYY 'SYSTEM TIME : ' WS-TIME (:355-360); FORMATTIME MMDDYYYY DATESEP('-'),
        // TIME TIMESEP (:347-353); REPLY-MESSAGE after MOVE SPACES (:340), put with MQ-BUFFER-LENGTH 1000 (:371-372)
        assertThat(body).hasSize(1000);
        assertThat(body).startsWith(DATE_REPLY_BODY);
        assertThat(body.substring(DATE_REPLY_BODY.length())).isBlank();
        // MOVE SAVE-MSGID TO MQMD-MSGID (:373), put with MQPMO-DEFAULT-CONTEXT (:380): the id of the request (S1)
        assertThat(reply.getStringProperty("MQMD_MSGID")).isEqualTo(msgId);
        // MOVE SAVE-CORELID TO MQMD-CORRELID (:374)
        assertThat(reply.getStringProperty("MQMD_CORRELID")).isEqualTo(correlId);
        assertThat(reply.getJMSCorrelationID()).isEqualTo(correlId);
        // MOVE MQFMT-STRING TO MQMD-FORMAT (:375): 'MQSTR   ' (IBM MQ constants)
        assertThat(reply.getStringProperty("MQMD_FORMAT")).isEqualTo("MQSTR   ");
        // one request, one reply: the next MQGET finds no message and the loop ends (:326-327), nothing on the error queue
        assertThat(receive(DATE_REPLY, 2_000)).isNull();
        assertThat(receive(ERROR_QUEUE, 1_000)).isNull();
        // the get was committed by the SYNCPOINT that follows the reply (:276, :296): the request is gone
        assertThat(requestsLeft(DATE_REQUEST)).isZero();
    }

    @Test
    void requests_waiting_on_the_queue_are_answered_one_after_the_other_in_the_order_of_the_queue() throws Exception {
        listeners.stop();
        for (int n = 1; n <= 3; n++) {
            sendText(DATE_REQUEST, "DATE0000000" + n, Map.of("MQMD_MSGID", id("QEORDMSG", n), "MQMD_CORRELID", id("QEORDCOR", n)), null, null);
        }
        listeners.start();
        // PERFORM 4000-MAIN-PROCESS UNTIL NO-MORE-MSGS (:164-165): one reply per request, in the order they were got
        List<String> correlIds = new ArrayList<>();
        for (int n = 1; n <= 3; n++) {
            Message reply = receive(DATE_REPLY, 20_000);
            assertThat(reply).isNotNull();
            assertThat(text(reply)).startsWith(DATE_REPLY_BODY);
            correlIds.add(reply.getStringProperty("MQMD_CORRELID"));
        }
        assertThat(correlIds).containsExactly(id("QEORDCOR", 1), id("QEORDCOR", 2), id("QEORDCOR", 3));
        assertThat(receive(DATE_REPLY, 2_000)).isNull();
    }

    /**
     * A task of CDRD fails at its SYNCPOINT (the unit of work refuses the commit once), after the MQGET and the MQPUT,
     * both under syncpoint ({@code CODATE01.cbl:296}, {@code :379}): its reply is never put, its request goes back on the
     * queue, and the next task gets it and replies. The failure is the test's (a program written here wraps CODATE01 and
     * fails its first SYNCPOINT); what follows from it is the source's and CICS's.
     */
    @Test
    void a_codate01_task_that_fails_before_its_syncpoint_puts_nothing_and_its_request_is_got_again() throws Exception {
        AtomicInteger tasks = new AtomicInteger();
        OnlineProgram codate01 = Programs.online("CODATE01").orElseThrow();
        REPLACED.put("CODATE01", new OnlineProgram() {
            @Override
            public String name() {
                return "CODATE01";
            }

            @Override
            public Reply handle(Task t) {
                boolean fail = tasks.incrementAndGet() == 1;
                return codate01.handle(new Task(t.transactionId(), t.commarea(), t.stimulus(), t.clock(), t.database(), t.files(),
                        fail ? new FailingAtSyncpoint(t.unitOfWork()) : t.unitOfWork(), t.responses(), t.state()));
            }
        });
        String msgId = id("QEFAILMSG", 1);
        sendText(DATE_REQUEST, "DATE00000009", Map.of("MQMD_MSGID", msgId, "MQMD_CORRELID", id("QEFAILCOR", 1)), null, null);

        Message reply = receive(DATE_REPLY, 20_000);
        assertThat(reply).isNotNull();
        assertThat(text(reply)).startsWith(DATE_REPLY_BODY);
        assertThat(reply.getStringProperty("MQMD_MSGID")).isEqualTo(msgId);
        // exactly one reply: the put of the failed task was under syncpoint (:379) and was backed out with it
        assertThat(receive(DATE_REPLY, 3_000)).isNull();
        // the request was got twice: the get of the failed task was under syncpoint (:296) and was backed out
        assertThat(tasks.get()).isEqualTo(2);
        assertThat(requestsLeft(DATE_REQUEST)).isZero();
    }

    /** The unit of work of a task whose first SYNCPOINT fails (the test's failure, a program check at the SYNCPOINT). */
    static final class FailingAtSyncpoint implements UnitOfWork {
        private final UnitOfWork task;

        FailingAtSyncpoint(UnitOfWork task) {
            this.task = task;
        }

        @Override
        public UnitOfWorkPolicy policy() {
            return task.policy();
        }

        @Override
        public void commit() {
            throw new IllegalStateException("the SYNCPOINT fails (test)");
        }

        @Override
        public void rollback() {
            task.rollback();
        }

        @Override
        public void put(Reply.Message message, boolean underSyncpoint) {
            task.put(message, underSyncpoint);
        }

        @Override
        public void got(Task.MessageArrived message, boolean underSyncpoint) {
            task.got(message, underSyncpoint);
        }
    }

    // ------------------------------------------------------------------------------------------------- CDRA

    static final long ACCOUNT = 4_200_000_042L;

    @BeforeEach
    @AfterEach
    void noTestRows() {
        JdbcTemplate db = ProductDatabase.jdbc();
        db.update("DELETE FROM authorizations.pautdtl1 WHERE pa_card_num = ?", CARD);
        db.update("DELETE FROM authorizations.pautsum0 WHERE pa_acct_id = ?", AUTH_ACCOUNT);
        db.update("DELETE FROM cards.cardxref WHERE xref_card_num = ?", CARD);
        db.update("DELETE FROM accounts.custdata WHERE cust_id = ?", AUTH_CUSTOMER);
        db.update("DELETE FROM accounts.acctdata WHERE acct_id IN (?, ?)", ACCOUNT, AUTH_ACCOUNT);
    }

    static void account(long id, String status, String balance, String creditLimit) {
        ProductDatabase.jdbc().update("INSERT INTO accounts.acctdata (acct_id, acct_active_status, acct_curr_bal, acct_credit_limit, "
                + "acct_cash_credit_limit, acct_open_date, acct_expiraion_date, acct_reissue_date, acct_curr_cyc_credit, "
                + "acct_curr_cyc_debit, acct_addr_zip, acct_group_id, filler_bytes) VALUES (?, ?, ?, ?, 200.00, '2020-01-02', '2030-03-04', "
                + "'2024-05-06', 0, 0, '99999     ', 'G1        ', decode(repeat('20', 178), 'hex'))", id, status, new java.math.BigDecimal(balance), new java.math.BigDecimal(creditLimit));
    }

    /**
     * An account request in EBCDIC (CCSID 37), as a bytes message: MQGMO-CONVERT (COACCT01.cbl:349) gives the program the
     * request in its own character set, so it reads the function 'INQA' and the key, and answers with the account.
     */
    @Test
    void an_account_request_in_ebcdic_is_converted_and_coacct01_answers_with_the_account() throws Exception {
        account(ACCOUNT, "Y", "123.45", "10000.00");
        String msgId = id("QEACCTMSG", 1);
        String correlId = id("QEACCTCOR", 1);
        byte[] ebcdic = ("INQA" + String.format("%011d", ACCOUNT)).getBytes(Charset.forName("IBM037"));
        jms.send(ACCT_REQUEST, session -> {
            BytesMessage m = session.createBytesMessage();
            m.writeBytes(ebcdic);
            m.setStringProperty("MQMD_CODEDCHARSETID", "37");
            m.setStringProperty("MQMD_FORMAT", "MQSTR   ");
            m.setStringProperty("MQMD_MSGID", msgId);
            m.setStringProperty("MQMD_CORRELID", correlId);
            return m;
        });

        Message reply = receive(ACCT_REPLY, 20_000);
        assertThat(reply).as("the reply of COACCT01 on its reply queue (COACCT01.cbl:198)").isNotNull();
        String body = text(reply);
        // IF WS-FUNC = 'INQA' AND WS-KEY > ZEROES, READ ACCTDAT, NORMAL: MOVE WS-ACCT-RESPONSE TO REPLY-MESSAGE
        // (:393-426); WS-ACCT-LBL 'ACCOUNT ID : ', WS-ACCT-ID 9(11), WS-STATUS-LBL 'ACCOUNT STATUS : ',
        // WS-ACCT-ACTIVE-STATUS X(1) (:130-137); MQ-BUFFER-LENGTH 1000 (:467-468)
        assertThat(body).startsWith("ACCOUNT ID : " + String.format("%011d", ACCOUNT) + "ACCOUNT STATUS : Y");
        assertThat(body).hasSize(1000);
        // MOVE SAVE-MSGID / SAVE-CORELID TO MQMD-MSGID / MQMD-CORRELID (:469-470)
        assertThat(reply.getStringProperty("MQMD_MSGID")).isEqualTo(msgId);
        assertThat(reply.getJMSCorrelationID()).isEqualTo(correlId);
        assertThat(receive(ACCT_REPLY, 2_000)).isNull();
        assertThat(receive(ERROR_QUEUE, 1_000)).isNull();
        assertThat(requestsLeft(ACCT_REQUEST)).isZero();
    }

    // ------------------------------------------------------------------------------------------------- CP00

    static final String CARD = "4000000000000043";
    static final long AUTH_ACCOUNT = 4_300_000_043L;
    static final long AUTH_CUSTOMER = 430_000_043L;

    /**
     * An authorization the account cannot cover: COPAUA0C declines it and puts its reply outside syncpoint
     * ({@code COPAUA0C.cbl:753}), then fails when it adds the amount of a detail segment it never read ({@code :821}, a
     * program check in the first request of a task, decision AAD3). The reply has reached the requester anyway, and the
     * request, got outside syncpoint ({@code :389}), is not got again.
     */
    @Test
    void a_declined_authorization_is_answered_even_though_its_task_then_fails_and_its_request_is_not_got_again(CapturedOutput log)
            throws Exception {
        account(AUTH_ACCOUNT, "Y", "950.00", "1000.00");
        JdbcTemplate db = ProductDatabase.jdbc();
        db.update("INSERT INTO cards.cardxref (xref_card_num, xref_cust_id, xref_acct_id, filler_bytes) VALUES (?, ?, ?, "
                + "decode(repeat('20', 14), 'hex'))", CARD, AUTH_CUSTOMER, AUTH_ACCOUNT);
        db.update("INSERT INTO accounts.custdata (cust_id, cust_first_name, cust_middle_name, cust_last_name, cust_addr_line_1, "
                + "cust_addr_line_2, cust_addr_line_3, cust_addr_state_cd, cust_addr_country_cd, cust_addr_zip, cust_phone_num_1, "
                + "cust_phone_num_2, cust_ssn, cust_govt_issued_id, cust_dob_yyyy_mm_dd, cust_eft_account_id, "
                + "cust_pri_card_holder_ind, cust_fico_credit_score, filler_bytes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?, "
                + "'Y', 700, decode(repeat('20', 168), 'hex'))",
                AUTH_CUSTOMER, " ".repeat(25), " ".repeat(25), " ".repeat(25), " ".repeat(50), " ".repeat(50), " ".repeat(50),
                "  ", "   ", " ".repeat(10), " ".repeat(15), " ".repeat(15), " ".repeat(20), "1990-01-01", " ".repeat(10));
        String correlId = id("QEAUTHCOR", 1);
        String request = "220610,100000," + CARD + ",AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000043";
        sendText(PAUTH_REQUEST, request, Map.of(), correlId, PAUTH_REPLY);

        Message reply = receive(PAUTH_REPLY, 20_000);
        assertThat(reply).as("the reply of COPAUA0C on the reply-to queue of the request (:413, :742)").isNotNull();
        String body = text(reply);
        // PA-RL-CARD-NUM, PA-RL-TRANSACTION-ID, PA-RL-AUTH-ID-CODE (= PA-RQ-AUTH-TIME) (:660-662); no summary, account
        // found: available 1000.00 - 950.00 < 100.00, DECLINE-AUTH, INSUFFICIENT-FUND (:673-678); '05', approved 0
        // (:686-690); reason '4100' (:706); WS-APPROVED-AMT-DIS PIC -zzzzzzzzz9.99 (:66); STRING ... ','
        // DELIMITED BY SIZE WITH POINTER WS-RESP-LENGTH (:722-730), which starts at 1 (:46); W02-BUFFLEN = WS-RESP-LENGTH
        // (:756): the 63 characters written and the next one
        String written = CARD + ",TX0000000000043,100000,05,4100,          0.00,";
        assertThat(body).startsWith(written);
        assertThat(body).hasSize(written.length() + 1);
        // MOVE WS-SAVE-CORRELID TO MQMD-CORRELID (:745): the correlation id of the request (:411-412)
        assertThat(reply.getJMSCorrelationID()).isEqualTo(correlId);
        // MOVE MQMT-REPLY TO MQMD-MSGTYPE (:744): 2 (IBM MQ constants)
        assertThat(reply.getStringProperty("MQMD_MSGTYPE")).isEqualTo("2");
        // MOVE MQMI-NONE TO MQMD-MSGID (:746): the queue manager gives the reply an id of its own
        assertThat(reply.getStringProperty("MQMD_MSGID")).hasSize(24).doesNotContain("\u0000");
        // MOVE SPACES TO MQMD-REPLYTOQ (:747)
        assertThat(reply.getJMSReplyTo()).isNull();
        // MOVE MQPER-NOT-PERSISTENT TO MQMD-PERSISTENCE (:749)
        assertThat(reply.getJMSDeliveryMode()).isEqualTo(DeliveryMode.NON_PERSISTENT);
        // MOVE 50 TO MQMD-EXPIRY (:750): tenths of a second, 5 seconds after the put
        assertThat(reply.getJMSExpiration()).isPositive();
        assertThat(reply.getJMSExpiration() - reply.getJMSTimestamp()).isEqualTo(5_000L);
        // the request was got outside syncpoint (:389): the failure of the task does not give it back, no second reply
        assertThat(receive(PAUTH_REPLY, 3_000)).isNull();
        assertThat(requestsLeft(PAUTH_REQUEST)).isZero();
        // the task ended with a program check (AAD3), before 8500-INSERT-AUTH (:461-464, :821): no detail written
        assertThat(log.getOut() + log.getErr()).containsPattern("transaction CP00 ended ABEND ASRA");
        assertThat(db.queryForObject("SELECT count(*) FROM authorizations.pautdtl1 WHERE pa_card_num = ?", Integer.class, CARD)).isZero();
    }
}
