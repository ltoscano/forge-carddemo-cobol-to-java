package org.carddemo.sharedcore.uow;

import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;

/**
 * The unit of work a translated program runs in, given to it by the runtime. A program calls these where its COBOL
 * issued EXEC CICS SYNCPOINT [ROLLBACK], an IMS checkpoint or a DB2 COMMIT/ROLLBACK, and nowhere else.
 */
public interface UnitOfWork {

    UnitOfWorkPolicy policy();

    /** SYNCPOINT, CHKP, COMMIT: make the work so far durable. */
    void commit();

    /** SYNCPOINT ROLLBACK, ROLLBACK: undo the work since the last commit, as far as the policy says. */
    void rollback();

    /**
     * A message the task has just put (MQPUT, MQPUT1), handed over by {@link org.carddemo.sharedcore.mq.MqCalls} as the
     * call is made (decision QER1): under syncpoint it belongs to this unit of work, outside it it is final at once. The
     * default does nothing: the message is given back in {@link Reply#messages()} only, as before QER1 (the parity
     * harness, batch, a test).
     */
    default void put(Reply.Message message, boolean underSyncpoint) {
    }

    /** The message that started the task, just got (MQGET), handed over as {@link #put} (decision QER1). Default: nothing. */
    default void got(Task.MessageArrived message, boolean underSyncpoint) {
    }
}
