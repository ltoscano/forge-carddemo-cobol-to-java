package org.carddemo.sharedcore.mq;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

/**
 * MQ work joins the task's unit of work (decision QER1). Expected behaviour: in CICS a get or put under syncpoint is
 * part of the task's unit of work and one outside it is not; CODATE01 and COACCT01 get and put under syncpoint
 * ({@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:296-299, 379-381}; {@code COACCT01.cbl:347-350, 475-477}) and issue
 * EXEC CICS SYNCPOINT inside their loop ({@code CODATE01.cbl:276}, {@code COACCT01.cbl:327}); COPAUA0C gets and puts
 * outside it ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:389-391, 753-754}). The task is run as
 * the region runs it: {@code end()} when the program returns, {@code abandon()} when it throws.
 */
class MqUnitOfWorkTest {

    static final String REQUEST = "CARDDEMO.REQUEST.QUEUE";
    static final String REPLY = "CARDDEMO.REPLY.QUEUE";
    static final int PUT_SYNCPOINT = MqConstants.MQPMO_SYNCPOINT + MqConstants.MQPMO_DEFAULT_CONTEXT + MqConstants.MQPMO_FAIL_IF_QUIESCING;
    static final int PUT_NO_SYNCPOINT = MqConstants.MQPMO_NO_SYNCPOINT + MqConstants.MQPMO_DEFAULT_CONTEXT;
    static final int GET_SYNCPOINT = MqConstants.MQGMO_SYNCPOINT + MqConstants.MQGMO_FAIL_IF_QUIESCING + MqConstants.MQGMO_CONVERT
            + MqConstants.MQGMO_WAIT;
    static final int GET_NO_SYNCPOINT = MqConstants.MQGMO_NO_SYNCPOINT + MqConstants.MQGMO_WAIT + MqConstants.MQGMO_CONVERT
            + MqConstants.MQGMO_FAIL_IF_QUIESCING;

    /** What whoever delivers was told, in order. */
    static final class Recorded implements TaskUnitOfWork.Delivery {
        final List<String> told = new ArrayList<>();

        @Override
        public void put(Reply.Message message) {
            told.add("put " + message.queue() + " " + message.body());
        }

        @Override
        public void consumed(Task.MessageArrived message) {
            told.add("consumed " + message.queue() + " " + message.body());
        }

        @Override
        public void backedOut(Task.MessageArrived message) {
            told.add("backed out " + message.queue() + " " + message.body());
        }
    }

    /** A transaction manager with no database behind it: the MQ side of the unit of work is what is tested here. */
    static final class NoDatabase implements PlatformTransactionManager {
        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            return new SimpleTransactionStatus();
        }

        @Override
        public void commit(TransactionStatus status) {
        }

        @Override
        public void rollback(TransactionStatus status) {
        }
    }

    /** One program run: its MQ calls, then what it does next (SYNCPOINT, a failure, nothing). */
    interface Body {
        void run(MqCalls mq, TaskUnitOfWork unitOfWork);
    }

    final Recorded delivery = new Recorded();

    /** Runs a task as the region does: end() when the program returns, abandon() when it throws. */
    MqCalls task(Body body) {
        TaskUnitOfWork unitOfWork = new TaskUnitOfWork(new NoDatabase(), delivery);
        Task task = new Task("CDRD", Optional.empty(), new Task.MessageArrived(REQUEST, "REQ"),
                Clock.fixed(Instant.parse("2026-12-02T10:00:00Z"), ZoneOffset.UTC), null, FileBarrier.ALWAYS_OPEN, unitOfWork,
                Responses.NONE, Map.of());
        MqCalls mq = new MqCalls(task, "MQ-REASON-CODE");
        try {
            body.run(mq, unitOfWork);
            unitOfWork.end();
        } catch (RuntimeException programCheck) {
            unitOfWork.abandon();
        }
        return mq;
    }

    static Mqod od(String queue) {
        Mqod od = new Mqod();
        od.objectName = Text.move(queue, 48);
        return od;
    }

    static void get(MqCalls mq, int options) {
        Mqgmo gmo = new Mqgmo();
        gmo.options = options;
        int h = mq.mqopen(0, od(REQUEST), MqConstants.MQOO_INPUT_SHARED).hobj();
        assertThat(mq.mqget(0, h, new Mqmd(), gmo, 1000).answer().compCode()).isEqualTo(MqConstants.MQCC_OK);
    }

    static void put(MqCalls mq, int options) {
        Mqpmo pmo = new Mqpmo();
        pmo.options = options;
        int h = mq.mqopen(0, od(REPLY), MqConstants.MQOO_OUTPUT).hobj();
        assertThat(mq.mqput(0, h, new Mqmd(), pmo, 5, "REPLY").compCode()).isEqualTo(MqConstants.MQCC_OK);
    }

    static void put1(MqCalls mq, int options) {
        Mqpmo pmo = new Mqpmo();
        pmo.options = options;
        assertThat(mq.mqput1(0, od(REPLY), new Mqmd(), pmo, 5, "REPLY").compCode()).isEqualTo(MqConstants.MQCC_OK);
    }

    static RuntimeException programCheck() {
        return new IllegalStateException("program check after the put (COPAUA0C.cbl:821, AAD3)");
    }

    @Test
    void a_put_outside_syncpoint_reaches_the_queue_even_if_the_task_then_fails() {
        // COPAUA0C: MQPUT1 with MQPMO-NO-SYNCPOINT (:753-766), then 8000 fails (:462-464, :821)
        task((mq, uow) -> {
            put1(mq, PUT_NO_SYNCPOINT);
            throw programCheck();
        });
        assertThat(delivery.told).as("a NO-SYNCPOINT put is final when it is made").containsExactly("put " + REPLY + " REPLY");
    }

    @Test
    void a_put_under_syncpoint_not_committed_is_dropped_when_the_task_fails() {
        task((mq, uow) -> {
            put(mq, PUT_SYNCPOINT);
            throw programCheck();
        });
        assertThat(delivery.told).as("a SYNCPOINT put not committed is backed out with the task").isEmpty();
    }

    @Test
    void a_put_under_syncpoint_committed_mid_task_stays_when_the_task_then_fails() {
        // CODATE01: the put of one pass (:379-381) is committed by the SYNCPOINT of the next pass (:276)
        task((mq, uow) -> {
            put(mq, PUT_SYNCPOINT);
            List<String> beforeCommit = List.copyOf(delivery.told);
            uow.commit();
            assertThat(beforeCommit).as("held until the SYNCPOINT").isEmpty();
            throw programCheck();
        });
        assertThat(delivery.told).as("committed by EXEC CICS SYNCPOINT before the failure").containsExactly("put " + REPLY + " REPLY");
    }

    @Test
    void a_get_under_syncpoint_is_backed_out_when_the_task_fails() {
        task((mq, uow) -> {
            get(mq, GET_SYNCPOINT);
            throw programCheck();
        });
        assertThat(delivery.told).as("the request goes back on its queue").containsExactly("backed out " + REQUEST + " REQ");
    }

    @Test
    void a_get_under_syncpoint_committed_mid_task_is_consumed_even_if_the_task_then_fails() {
        task((mq, uow) -> {
            get(mq, GET_SYNCPOINT);
            uow.commit();
            throw programCheck();
        });
        assertThat(delivery.told).containsExactly("consumed " + REQUEST + " REQ");
    }

    @Test
    void a_get_outside_syncpoint_is_consumed_whether_the_task_fails_or_ends() {
        // COPAUA0C: MQGET with MQGMO-NO-SYNCPOINT (:389-391)
        task((mq, uow) -> {
            get(mq, GET_NO_SYNCPOINT);
            throw programCheck();
        });
        assertThat(delivery.told).as("failed task").containsExactly("consumed " + REQUEST + " REQ");
        delivery.told.clear();
        task((mq, uow) -> get(mq, GET_NO_SYNCPOINT));
        assertThat(delivery.told).as("normal end").containsExactly("consumed " + REQUEST + " REQ");
    }

    @Test
    void at_the_normal_end_the_get_is_consumed_and_the_puts_delivered_in_order() {
        MqCalls mq = task((m, uow) -> {
            get(m, GET_SYNCPOINT);
            put(m, PUT_SYNCPOINT);
            put1(m, PUT_SYNCPOINT);
        });
        assertThat(delivery.told).containsExactly("consumed " + REQUEST + " REQ", "put " + REPLY + " REPLY", "put " + REPLY + " REPLY");
        assertThat(mq.messages()).as("Reply.messages() unchanged").hasSize(2);
    }

    @Test
    void a_syncpoint_rollback_drops_the_puts_and_backs_out_the_get_and_the_task_goes_on() {
        task((mq, uow) -> {
            get(mq, GET_SYNCPOINT);
            put(mq, PUT_SYNCPOINT);
            uow.rollback();
        });
        assertThat(delivery.told).containsExactly("backed out " + REQUEST + " REQ");
    }

    @Test
    void without_a_delivery_the_messages_are_given_back_as_before() {
        TaskUnitOfWork unitOfWork = new TaskUnitOfWork(new NoDatabase());
        Task task = new Task("CDRD", Optional.empty(), new Task.MessageArrived(REQUEST, "REQ"), Clock.systemUTC(), null,
                FileBarrier.ALWAYS_OPEN, unitOfWork, Responses.NONE, Map.of());
        MqCalls mq = new MqCalls(task, "MQ-REASON-CODE");
        get(mq, GET_SYNCPOINT);
        put(mq, PUT_NO_SYNCPOINT);
        put(mq, PUT_SYNCPOINT);
        unitOfWork.abandon();
        assertThat(mq.messages()).extracting(Reply.Message::queue).containsExactly(REPLY, REPLY);
    }

    @Test
    void options_with_neither_syncpoint_nor_no_syncpoint_are_under_syncpoint_as_on_z_os() {
        // IBM MQ: when neither MQPMO_SYNCPOINT nor MQPMO_NO_SYNCPOINT is set, z/OS puts (and gets) within the unit of work
        task((mq, uow) -> {
            get(mq, MqConstants.MQGMO_WAIT);
            put(mq, MqConstants.MQPMO_DEFAULT_CONTEXT);
            throw programCheck();
        });
        assertThat(delivery.told).containsExactly("backed out " + REQUEST + " REQ");
    }
}
