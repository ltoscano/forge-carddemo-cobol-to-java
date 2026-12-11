package org.carddemo.sharedcore.mq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.junit.jupiter.api.Test;

/**
 * The MQ calls of the three queue-started programs. Expected values: the completion and reason codes of the IBM MQ
 * constants reference (cited in {@link MqConstants}); the calls and their parameters as the sources make them
 * ({@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl}, {@code COACCT01.cbl},
 * {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl}, lines cited per test); the two spellings in which
 * the frozen scenarios force a call ({@code tests/scenarios/CODATE01/scenarios.json}: {@code command: MQGET} on the
 * queue; {@code tests/scenarios/COPAUA0C/scenarios.json}: {@code command: CALL} on {@code MQOPEN}).
 */
class MqCallsTest {

    /** A test's forced answers, counted per command and resource as the scenario harness counts them (PC1). */
    static final class Scripted implements Responses {
        record Entry(String command, String resource, int occurrence, Forced forced) {
        }

        final List<Entry> entries = new ArrayList<>();
        final List<Entry> used = new ArrayList<>();
        final List<String> asked = new ArrayList<>();
        final Map<String, Integer> count = new LinkedHashMap<>();

        Scripted force(String command, String resource, int occurrence, String response, Map<String, String> detail) {
            entries.add(new Entry(command, resource, occurrence, new Forced(response, detail)));
            return this;
        }

        @Override
        public Optional<Forced> at(String command, String resource) {
            asked.add(command + " " + resource);
            int n = count.merge(command + " " + resource, 1, Integer::sum);
            for (Entry e : entries) {
                if (!used.contains(e) && e.command().equals(command) && e.resource().equals(resource) && e.occurrence() == n) {
                    used.add(e);
                    return Optional.of(e.forced());
                }
            }
            return Optional.empty();
        }
    }

    static Task task(Task.Stimulus stimulus, Responses responses) {
        return new Task("CDRD", Optional.empty(), stimulus, Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC),
                null, FileBarrier.ALWAYS_OPEN, null, responses, Map.of());
    }

    static Mqod od(String queue) {
        Mqod od = new Mqod();
        od.objectName = Text.move(queue, 48);
        return od;
    }

    @Test
    void the_constants_the_programs_test_have_the_values_of_the_mq_reference() {
        // WebSphere MQ Constants V7.0.1.4: MQCC_* p. 55, MQRC_* p. 152-153, MQOO_* p. 130, MQGMO_* p. 96, MQPMO_* p. 135,
        // MQMT_* p. 126, MQPER_* p. 134, MQOT_* p. 132, MQFMT_* p. 94, MQMI_NONE p. 125
        assertThat(List.of(MqConstants.MQCC_OK, MqConstants.MQCC_WARNING, MqConstants.MQCC_FAILED)).containsExactly(0, 1, 2);
        assertThat(List.of(MqConstants.MQRC_HOBJ_ERROR, MqConstants.MQRC_NO_MSG_AVAILABLE, MqConstants.MQRC_TRUNCATED_MSG_FAILED))
                .containsExactly(2019, 2033, 2080);
        assertThat(MqConstants.MQOO_INPUT_SHARED + MqConstants.MQOO_SAVE_ALL_CONTEXT + MqConstants.MQOO_FAIL_IF_QUIESCING).isEqualTo(8322);
        assertThat(MqConstants.MQOO_OUTPUT + MqConstants.MQOO_PASS_ALL_CONTEXT + MqConstants.MQOO_FAIL_IF_QUIESCING).isEqualTo(8720);
        assertThat(MqConstants.MQGMO_NO_SYNCPOINT + MqConstants.MQGMO_WAIT + MqConstants.MQGMO_CONVERT
                + MqConstants.MQGMO_FAIL_IF_QUIESCING).isEqualTo(24581);                 // COPAUA0C.cbl:389-391
        assertThat(MqConstants.MQGMO_SYNCPOINT).isEqualTo(2);
        assertThat(MqConstants.MQPMO_NO_SYNCPOINT + MqConstants.MQPMO_DEFAULT_CONTEXT).isEqualTo(36);   // COPAUA0C.cbl:753-754
        assertThat(MqConstants.MQPMO_SYNCPOINT + MqConstants.MQPMO_FAIL_IF_QUIESCING).isEqualTo(8194);
        assertThat(List.of(MqConstants.MQMT_REPLY, MqConstants.MQMT_DATAGRAM, MqConstants.MQPER_NOT_PERSISTENT,
                MqConstants.MQPER_PERSISTENCE_AS_Q_DEF, MqConstants.MQOT_Q, MqConstants.MQEI_UNLIMITED, MqConstants.MQHO_UNUSABLE_HOBJ))
                .containsExactly(2, 8, 0, 2, 1, -1, -1);
        assertThat(MqConstants.MQFMT_STRING).isEqualTo("MQSTR   ");
        assertThat(MqConstants.MQMI_NONE).hasSize(24).matches("\u0000+");
    }

    @Test
    void unforced_the_task_gets_its_message_once_puts_and_closes() {
        // CODATE01.cbl:171-337: open input, open reply, get, put the reply, get again: no more messages, close twice
        Task t = task(new Task.MessageArrived("CARD.DEMO.REQUEST.DATE", "REQUEST",
                Map.of(Mqmd.MQMD_MSGID, "ID1", Mqmd.MQMD_REPLYTOQ, "R.Q")), Responses.NONE);
        MqCalls mq = new MqCalls(t, "MQ-REASON-CODE");
        MqCalls.Handled in = mq.mqopen(0, od("CARD.DEMO.REQUEST.DATE"), MqConstants.MQOO_INPUT_SHARED);
        MqCalls.Handled out = mq.mqopen(0, od("CARD.DEMO.REPLY.DATE"), MqConstants.MQOO_OUTPUT);
        assertThat(in.answer().compCode()).isEqualTo(MqConstants.MQCC_OK);
        assertThat(in.hobj()).isNotEqualTo(out.hobj());
        Mqmd md = new Mqmd();
        MqCalls.Got got = mq.mqget(0, in.hobj(), md, new Mqgmo(), 1000);
        assertThat(got.answer().compCode()).isEqualTo(0);
        assertThat(got.data()).isEqualTo("REQUEST");
        assertThat(got.dataLength()).isEqualTo(7);
        assertThat(md.msgId).startsWith("ID1").hasSize(24);
        assertThat(md.correlId).isEqualTo(MqConstants.MQCI_NONE);            // not carried: as CMQMDV leaves it
        assertThat(md.replyToQ.strip()).isEqualTo("R.Q");
        MqCalls.Got again = mq.mqget(0, in.hobj(), md, new Mqgmo(), 1000);
        assertThat(again.answer().compCode()).isEqualTo(MqConstants.MQCC_FAILED);
        assertThat(again.answer().reason()).isEqualTo(MqConstants.MQRC_NO_MSG_AVAILABLE);     // CODATE01.cbl:327
        md.format = MqConstants.MQFMT_STRING;
        assertThat(mq.mqput(0, out.hobj(), md, new Mqpmo(), 5, "SYSTEM DATE").compCode()).isEqualTo(0);
        assertThat(mq.messages()).hasSize(1);
        assertThat(mq.messages().get(0).queue()).isEqualTo("CARD.DEMO.REPLY.DATE");
        assertThat(mq.messages().get(0).body()).isEqualTo("SYSTE");                         // buffer-length characters
        assertThat(mq.messages().get(0).descriptor()).containsEntry(Mqmd.MQMD_FORMAT, "MQSTR   ");
        assertThat(mq.mqclose(0, in.hobj(), MqConstants.MQCO_NONE).hobj()).isEqualTo(MqConstants.MQHO_UNUSABLE_HOBJ);
        assertThat(mq.mqclose(0, in.hobj(), MqConstants.MQCO_NONE).answer().compCode()).isEqualTo(0);   // CD4
        assertThat(mq.mqput(0, 99, md, new Mqpmo(), 5, "X").reason()).isEqualTo(MqConstants.MQRC_HOBJ_ERROR);
    }

    @Test
    void a_message_longer_than_the_buffer_is_truncated_failed_and_stays() {
        // COPAUA0C.cbl:103, 398: W01-GET-BUFFER PIC X(500), its length as the buffer length
        Task t = task(new Task.MessageArrived("AUTH.REQ", "x".repeat(501)), Responses.NONE);
        MqCalls mq = new MqCalls(t, "WS-REASON");
        int h = mq.mqopen(0, od("AUTH.REQ"), MqConstants.MQOO_INPUT_SHARED).hobj();
        MqCalls.Got got = mq.mqget(0, h, new Mqmd(), new Mqgmo(), 500);
        assertThat(got.answer().compCode()).isEqualTo(MqConstants.MQCC_WARNING);
        assertThat(got.answer().reason()).isEqualTo(MqConstants.MQRC_TRUNCATED_MSG_FAILED);
        assertThat(got.data()).hasSize(500);
        assertThat(mq.mqget(0, h, new Mqmd(), new Mqgmo(), 1000).answer().compCode()).isEqualTo(MqConstants.MQCC_OK);
    }

    @Test
    void a_call_is_forced_as_the_verb_on_the_queue() {
        // tests/scenarios/CODATE01/scenarios.json: command MQGET, resource CARD.DEMO.REQUEST.DATE, response 2,
        // detail MQ-REASON-CODE: the reason parameter of CODATE01.cbl:297
        Scripted s = new Scripted().force("MQGET", "CARD.DEMO.REQUEST.DATE", 1, "2", Map.of("MQ-REASON-CODE", "2009"));
        Task t = task(new Task.MessageArrived("CARD.DEMO.REQUEST.DATE", "REQ"), s);
        MqCalls mq = new MqCalls(t, "MQ-REASON-CODE");
        int h = mq.mqopen(0, od("CARD.DEMO.REQUEST.DATE"), 0).hobj();
        MqCalls.Got got = mq.mqget(0, h, new Mqmd(), new Mqgmo(), 1000);
        assertThat(got.answer().compCode()).isEqualTo(2);
        assertThat(got.answer().reason()).isEqualTo(2009);
        assertThat(got.data()).isNull();                                      // a forced failure is not performed
        assertThat(s.used).hasSize(1);
        assertThat(s.asked).contains("MQOPEN CARD.DEMO.REQUEST.DATE", "CALL MQOPEN", "MQGET CARD.DEMO.REQUEST.DATE", "CALL MQGET");
    }

    @Test
    void a_call_is_forced_as_call_on_the_verb_with_the_reason_named_by_the_caller() {
        // tests/scenarios/COPAUA0C/scenarios.json, retrieve-failure-does-not-stop-queue-open: CALL MQOPEN, response 2,
        // detail WS-REASON 2085 (COPAUA0C.cbl:262-267: the reason parameter is WS-REASON)
        Scripted s = new Scripted().force("CALL", "MQOPEN", 1, "2", Map.of("WS-REASON", "2085"));
        MqCalls mq = new MqCalls(task(new Task.MessageArrived(null, null), s), "WS-REASON");
        MqCalls.Handled h = mq.mqopen(0, new Mqod(), MqConstants.MQOO_INPUT_SHARED);
        assertThat(h.answer().compCode()).isEqualTo(2);
        assertThat(h.answer().reason()).isEqualTo(2085);
        assertThat(h.hobj()).isEqualTo(MqConstants.MQHO_UNUSABLE_HOBJ);
        assertThat(s.used).hasSize(1);
    }

    @Test
    void a_reason_code_forced_by_its_mqrc_name_is_the_value_of_the_constant() {
        // tests/scenarios/COACCT01/scenarios.json:21-26: MQGET on TEST.ACCT.REQUEST, response 2,
        // "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE", the name COACCT01.cbl:377 tests; MQRC_NO_MSG_AVAILABLE is 2033
        // (WebSphere MQ Constants V7.0.1.4, p. 152)
        Scripted s = new Scripted().force("MQGET", "TEST.ACCT.REQUEST", 1, "2", Map.of("MQ-REASON-CODE", "MQRC-NO-MSG-AVAILABLE"));
        MqCalls mq = new MqCalls(task(new Task.MessageArrived("TEST.ACCT.REQUEST", "REQ"), s), "MQ-REASON-CODE");
        int h = mq.mqopen(0, od("TEST.ACCT.REQUEST"), MqConstants.MQOO_INPUT_SHARED).hobj();
        MqCalls.Got got = mq.mqget(0, h, new Mqmd(), new Mqgmo(), 1000);
        assertThat(got.answer().compCode()).isEqualTo(2);
        assertThat(got.answer().reason()).isEqualTo(2033);
        assertThat(got.data()).isNull();
        assertThat(s.used).hasSize(1);
    }

    @Test
    void a_reason_code_forced_by_number_still_reads_as_the_number() {
        // tests/scenarios/CODATE01/scenarios.json:26 and COPAUA0C/scenarios.json:32 give 2033 as a number
        Scripted s = new Scripted().force("MQGET", "CARD.DEMO.REQUEST.DATE", 1, "2", Map.of("MQ-REASON-CODE", "2033"));
        MqCalls mq = new MqCalls(task(new Task.MessageArrived("CARD.DEMO.REQUEST.DATE", "REQ"), s), "MQ-REASON-CODE");
        int h = mq.mqopen(0, od("CARD.DEMO.REQUEST.DATE"), 0).hobj();
        assertThat(mq.mqget(0, h, new Mqmd(), new Mqgmo(), 1000).answer().reason()).isEqualTo(2033);
    }

    @Test
    void an_unknown_mqrc_name_is_refused_naming_the_field_and_the_value() {
        Scripted s = new Scripted().force("CALL", "MQOPEN", 1, "2", Map.of("WS-REASON", "MQRC-NO-SUCH-REASON"));
        MqCalls mq = new MqCalls(task(new Task.MessageArrived(null, null), s), "WS-REASON");
        assertThatThrownBy(() -> mq.mqopen(0, new Mqod(), MqConstants.MQOO_INPUT_SHARED))
                .isInstanceOf(IllegalArgumentException.class)
                .isNotInstanceOf(NumberFormatException.class)
                .hasMessageContaining("WS-REASON")
                .hasMessageContaining("MQRC-NO-SUCH-REASON");
    }

    @Test
    void every_call_counts_in_both_spellings_and_the_verb_on_the_queue_wins() {
        Scripted s = new Scripted()
                .force("CALL", "MQCLOSE", 2, "2", Map.of("WS-REASON", "2019"))
                .force("MQCLOSE", "B", 1, "0", Map.of())
                .force("CALL", "MQCLOSE", 1, "2", Map.of("WS-REASON", "2195"));
        MqCalls mq = new MqCalls(task(new Task.Called(), s), "WS-REASON");
        int a = mq.mqopen(0, od("A"), 0).hobj();
        int b = mq.mqopen(0, od("B"), 0).hobj();
        // first close, on B: both spellings forced; the verb on the queue (0) wins, both entries are used
        assertThat(mq.mqclose(0, b, 0).answer().compCode()).isEqualTo(0);
        // second close, on A: CALL MQCLOSE occurrence 2
        MqCalls.Handled second = mq.mqclose(0, a, 0);
        assertThat(second.answer().compCode()).isEqualTo(2);
        assertThat(second.answer().reason()).isEqualTo(2019);
        assertThat(second.hobj()).isEqualTo(a);                               // a failed close leaves the handle
        assertThat(s.used).hasSize(3);
    }

    @Test
    void mqput1_puts_one_message_on_the_queue_of_mqod_with_the_descriptor_set_and_a_failed_put1_puts_nothing() {
        // COPAUA0C.cbl:741-766, 7100-SEND-RESPONSE
        Mqod od = od("AUTH.REPLY");
        Mqmd md = new Mqmd();
        md.msgType = MqConstants.MQMT_REPLY;
        md.correlId = Text.move("CORR", 24);
        md.msgId = MqConstants.MQMI_NONE;
        md.replyToQ = Text.spaces(48);
        md.replyToQMgr = Text.spaces(48);
        md.persistence = MqConstants.MQPER_NOT_PERSISTENT;
        md.expiry = 50;
        md.format = MqConstants.MQFMT_STRING;
        Scripted s = new Scripted().force("CALL", "MQPUT1", 2, "2", Map.of("WS-REASON", "2085"));
        MqCalls mq = new MqCalls(task(new Task.MessageArrived("AUTH.REQ", "R"), s), "WS-REASON");
        MqCalls.Answer ok = mq.mqput1(0, od, md, new Mqpmo(), 3, "A,B" + " ".repeat(197));
        assertThat(ok.compCode()).isEqualTo(0);
        Reply.Message m = mq.messages().get(0);
        assertThat(m.queue()).isEqualTo("AUTH.REPLY");
        assertThat(m.body()).isEqualTo("A,B");
        assertThat(m.descriptor()).containsEntry(Mqmd.MQMD_MSGTYPE, "2").containsEntry(Mqmd.MQMD_PERSISTENCE, "0")
                .containsEntry(Mqmd.MQMD_EXPIRY, "50").containsEntry(Mqmd.MQMD_CORRELID, Text.move("CORR", 24));
        MqCalls.Answer failed = mq.mqput1(0, od, md, new Mqpmo(), 3, "A,B");
        assertThat(failed.compCode()).isEqualTo(2);
        assertThat(failed.reason()).isEqualTo(2085);
        assertThat(mq.messages()).hasSize(1);                                   // CD1: a failed put is not a message put
    }

    @Test
    void a_forced_get_leaves_in_the_descriptor_the_fields_the_test_gives() {
        // tests/scenarios/COPAUA0C/scenarios.json: CALL MQGET response 0 with MQMD-CORRELID and MQMD-REPLYTOQ, read at
        // COPAUA0C.cbl:411-414
        Scripted s = new Scripted().force("CALL", "MQGET", 1, "0", Map.of("MQMD-CORRELID", "C1", "MQMD-REPLYTOQ", "AUTH.REPLY"));
        MqCalls mq = new MqCalls(task(new Task.MessageArrived("AUTH.REQ", "BODY"), s), "WS-REASON");
        int h = mq.mqopen(0, od("AUTH.REQ"), 0).hobj();
        Mqmd md = new Mqmd();
        MqCalls.Got got = mq.mqget(0, h, md, new Mqgmo(), 500);
        assertThat(got.answer().compCode()).isEqualTo(0);
        assertThat(got.data()).isEqualTo("BODY");
        assertThat(md.correlId).isEqualTo(Text.move("C1", 24));
        assertThat(md.replyToQ).isEqualTo(Text.move("AUTH.REPLY", 48));
    }

    @Test
    void the_structures_start_with_the_initial_values_of_the_copybooks() {
        // MQMD, MQOD initial values (IBM MQ reference): MQMT-DATAGRAM, MQPER-PERSISTENCE-AS-Q-DEF, MQEI-UNLIMITED,
        // MQFMT-NONE, MQCCSI-Q-MGR, MQOT-Q, names blank
        Mqmd md = new Mqmd();
        assertThat(md.descriptor()).containsEntry(Mqmd.MQMD_MSGTYPE, "8").containsEntry(Mqmd.MQMD_PERSISTENCE, "2")
                .containsEntry(Mqmd.MQMD_EXPIRY, "-1").containsEntry(Mqmd.MQMD_FORMAT, "        ")
                .containsEntry(Mqmd.MQMD_CODEDCHARSETID, "0").containsEntry(Mqmd.MQMD_REPLYTOQMGR, Text.spaces(48));
        md.set(Map.of(Mqmd.MQMD_EXPIRY, "+50", "MQ-BUFFER", "ignored"));
        assertThat(md.expiry).isEqualTo(50);
        Mqod od = new Mqod();
        assertThat(od.objectType).isEqualTo(1);
        assertThat(od.objectName).isEqualTo(Text.spaces(48));
    }

    @Test
    void retrieve_gives_the_trigger_of_the_queue_of_the_message() {
        // CODATE01.cbl:140-147, COACCT01.cbl:191-198, COPAUA0C.cbl:233-240
        Mqtm tm = new Mqtm();
        Mqtm.Retrieved r = tm.retrieve(task(new Task.MessageArrived("CARD.DEMO.REQUEST.DATE", "x"), Responses.NONE));
        assertThat(r.resp()).isEqualTo(Dfhresp.NORMAL);
        assertThat(tm.qName).isEqualTo(Text.move("CARD.DEMO.REQUEST.DATE", 48));
        assertThat(tm.triggerData).isEqualTo(Text.spaces(64));
        // tests/scenarios/COPAUA0C/scenarios.json: RETRIEVE MQTM NORMAL with MQTM-QNAME
        Mqtm forced = new Mqtm();
        Scripted s = new Scripted().force("RETRIEVE", "MQTM", 1, "NORMAL", Map.of("MQTM-QNAME", "AUTH.REQ", "MQTM-TRIGGERDATA", "TD"));
        assertThat(forced.retrieve(task(new Task.MessageArrived(null, null), s)).resp()).isEqualTo(Dfhresp.NORMAL);
        assertThat(forced.qName).isEqualTo(Text.move("AUTH.REQ", 48));
        assertThat(forced.triggerData).isEqualTo(Text.move("TD", 64));
        // a forced INVREQ leaves the area as it was (COPAUA0C.cbl:237 tests EIBRESP after NOHANDLE)
        Mqtm failed = new Mqtm();
        Scripted f = new Scripted().force("RETRIEVE", "MQTM", 1, "INVREQ", Map.of());
        assertThat(failed.retrieve(task(new Task.MessageArrived("Q", "x"), f)).resp()).isEqualTo(Dfhresp.INVREQ);
        assertThat(failed.qName).isEqualTo(Text.spaces(48));
        assertThat(new Mqtm().retrieve(task(new Task.Called(), Responses.NONE)).resp()).isEqualTo(Dfhresp.INVREQ);
    }
}
