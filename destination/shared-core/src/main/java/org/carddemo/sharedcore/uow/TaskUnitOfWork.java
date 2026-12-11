package org.carddemo.sharedcore.uow;

import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * The unit of work of one online task ({@link UnitOfWorkPolicy#ONLINE_INTERACTION}, decision S13), over the
 * transaction manager of the database the task writes to. Whoever runs the task (the region, the parity harness)
 * creates it before the program is called, which begins the unit of work, gives it to the program in its
 * {@link org.carddemo.sharedcore.program.Task}, and ends it: {@link #end()} when the program returned (RETURN, XCTL:
 * the work becomes durable), {@link #abandon()} when it abended (the work since the last commit is undone). The
 * program calls {@link #commit()} where its COBOL issues EXEC CICS SYNCPOINT and {@link #rollback()} where it issues
 * SYNCPOINT ROLLBACK ({@code legacy/app/cbl/COACTUPC.cbl:953,4100}); after either a new unit of work is open, as in CICS.
 *
 * <p>Everything the program does through {@code JdbcTemplate} on the same {@code DataSource}, on the thread of the
 * task, takes part. One instance serves one task and one thread.
 *
 * <p><b>MQ work (decision QER1).</b> In CICS a get or put under syncpoint is part of the task's unit of work
 * ({@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:296, 379}, and the EXEC CICS SYNCPOINT of its loop, {@code :276});
 * one outside it is not ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:389, 753}). The MQ calls hand
 * each put and the get to this unit of work as they are made ({@link #put}, {@link #got}), and it tells its
 * {@link Delivery}: outside syncpoint at once; under syncpoint after the database commit of {@link #commit()} or
 * {@link #end()} (the get consumed, then the puts in the order they were made), and on {@link #rollback()} or
 * {@link #abandon()} the puts are dropped and the get is backed out (the message goes back on its queue). Without a
 * delivery ({@link Delivery#NONE}) nothing changes: the messages are in {@link Reply#messages()} only.
 */
public final class TaskUnitOfWork implements UnitOfWork {

    /**
     * Whoever delivers the messages of the task (the region): told what is final, when it becomes final. Whoever gives
     * a delivery takes the messages from here, not from {@link Reply#messages()}, or each would be put twice.
     */
    public interface Delivery {

        /** No delivery: the messages are given back in {@link Reply#messages()} only (the parity harness, a test). */
        Delivery NONE = new Delivery() {
            @Override
            public void put(Reply.Message message) {
            }

            @Override
            public void consumed(Task.MessageArrived message) {
            }

            @Override
            public void backedOut(Task.MessageArrived message) {
            }
        };

        /** The message is put on its queue: it is final. */
        void put(Reply.Message message);

        /** The message got is removed from its queue for good. */
        void consumed(Task.MessageArrived message);

        /** The get is undone: the message goes back on its queue. */
        void backedOut(Task.MessageArrived message);
    }

    private final PlatformTransactionManager transactions;
    private final Delivery delivery;
    private final List<Reply.Message> heldPuts = new ArrayList<>();
    private final List<Task.MessageArrived> heldGets = new ArrayList<>();
    private TransactionStatus current;

    public TaskUnitOfWork(PlatformTransactionManager transactions) {
        this(transactions, Delivery.NONE);
    }

    /** A unit of work whose MQ work is delivered by {@code delivery} (QER1). */
    public TaskUnitOfWork(PlatformTransactionManager transactions, Delivery delivery) {
        this.transactions = transactions;
        this.delivery = delivery;
        this.current = begin();
    }

    /** A unit of work over a database that has no transaction manager of its own (the parity harness, a test). */
    public static TaskUnitOfWork over(DataSource database) {
        return new TaskUnitOfWork(new DataSourceTransactionManager(database));
    }

    private TransactionStatus begin() {
        return transactions.getTransaction(new DefaultTransactionDefinition());
    }

    private TransactionStatus open() {
        if (current == null) {
            throw new IllegalStateException("the task has ended: its unit of work is closed");
        }
        return current;
    }

    @Override
    public UnitOfWorkPolicy policy() {
        return UnitOfWorkPolicy.ONLINE_INTERACTION;
    }

    /** EXEC CICS SYNCPOINT: what was done so far is durable; the task goes on in a new unit of work. */
    @Override
    public void commit() {
        transactions.commit(open());
        current = begin();
        settle(true);
    }

    /** EXEC CICS SYNCPOINT ROLLBACK: what was done since the last commit is undone; the task goes on. */
    @Override
    public void rollback() {
        transactions.rollback(open());
        current = begin();
        settle(false);
    }

    /** MQPUT, MQPUT1 (QER1): under syncpoint held until the next commit; outside it delivered at once. */
    @Override
    public void put(Reply.Message message, boolean underSyncpoint) {
        open();
        if (underSyncpoint) {
            heldPuts.add(message);
        } else {
            delivery.put(message);
        }
    }

    /** MQGET (QER1): under syncpoint consumed at the next commit, backed out on a rollback; outside it consumed at once. */
    @Override
    public void got(Task.MessageArrived message, boolean underSyncpoint) {
        open();
        if (underSyncpoint) {
            heldGets.add(message);
        } else {
            delivery.consumed(message);
        }
    }

    /** The task ended normally: commit. Called once, by whoever runs the task. */
    public void end() {
        TransactionStatus last = open();
        current = null;
        transactions.commit(last);
        settle(true);
    }

    /** The task abended or failed: undo the work since the last commit. Does nothing if the task has ended. */
    public void abandon() {
        if (current != null) {
            TransactionStatus last = current;
            current = null;
            try {
                transactions.rollback(last);
            } finally {
                settle(false);
            }
        }
    }

    /** The MQ work held under syncpoint, at a commit (the get consumed, the puts delivered) or a rollback (the get backed out). */
    private void settle(boolean committed) {
        List<Task.MessageArrived> gets = List.copyOf(heldGets);
        List<Reply.Message> puts = List.copyOf(heldPuts);
        heldGets.clear();
        heldPuts.clear();
        if (committed) {
            gets.forEach(delivery::consumed);
            puts.forEach(delivery::put);
        } else {
            gets.forEach(delivery::backedOut);
        }
    }
}
