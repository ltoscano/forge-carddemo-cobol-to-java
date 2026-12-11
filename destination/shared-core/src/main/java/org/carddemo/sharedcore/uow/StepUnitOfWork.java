package org.carddemo.sharedcore.uow;

import java.util.function.ToIntFunction;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * The unit of work of a batch step on recoverable data ({@link UnitOfWorkPolicy#BATCH_STEP_RECOVERABLE}, decision
 * F9): the DB2 tables and the IMS database of the optional modules. It begins with the step; the program calls
 * {@link #commit()} where its COBOL issues EXEC SQL COMMIT or an IMS checkpoint, and {@link #rollback()} where it
 * issues EXEC SQL ROLLBACK; the step's normal end commits ({@link #end()}), an abend undoes the work since the last
 * commit ({@link #abandon()}; {@code legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355}). COBTUPDT never
 * commits, so its whole step is one unit of work ({@code legacy/app/app-transaction-type-db2/cbl/COBTUPDT.cbl:149-233}).
 *
 * <p>{@link org.carddemo.sharedcore.program.JobStep} does not carry a unit of work: a batch program on DB2 data runs
 * its step through {@link #run}, which begins one over the step's database and ends it as the policy says. Everything
 * the program does through {@code JdbcTemplate} or {@link org.carddemo.sharedcore.sql.ExecSql} on that
 * {@code DataSource}, on the thread of the step, takes part. Same shape as {@link TaskUnitOfWork}, for the other policy.
 */
public final class StepUnitOfWork implements UnitOfWork {

    private final PlatformTransactionManager transactions;
    private TransactionStatus current;

    public StepUnitOfWork(PlatformTransactionManager transactions) {
        this.transactions = transactions;
        this.current = begin();
    }

    /** A unit of work of the step over its database ({@link org.carddemo.sharedcore.program.JobStep#database()}). */
    public static StepUnitOfWork over(DataSource database) {
        return new StepUnitOfWork(new DataSourceTransactionManager(database));
    }

    /**
     * Runs a step body in a unit of work of this policy: committed when the body returns (END_OF_STEP), undone when
     * it throws (an abend), the exception passed on. Returns what the body returns (the RETURN-CODE).
     */
    public static int run(DataSource database, ToIntFunction<StepUnitOfWork> body) {
        StepUnitOfWork unitOfWork = over(database);
        int rc;
        try {
            rc = body.applyAsInt(unitOfWork);
        } catch (RuntimeException | Error e) {
            unitOfWork.abandon();
            throw e;
        }
        unitOfWork.end();
        return rc;
    }

    private TransactionStatus begin() {
        return transactions.getTransaction(new DefaultTransactionDefinition());
    }

    private TransactionStatus open() {
        if (current == null) {
            throw new IllegalStateException("the step has ended: its unit of work is closed");
        }
        return current;
    }

    @Override
    public UnitOfWorkPolicy policy() {
        return UnitOfWorkPolicy.BATCH_STEP_RECOVERABLE;
    }

    /** EXEC SQL COMMIT, CHKP: what was done so far is durable; the step goes on in a new unit of work. */
    @Override
    public void commit() {
        transactions.commit(open());
        current = begin();
    }

    /** EXEC SQL ROLLBACK: what was done since the last commit is undone; the step goes on. */
    @Override
    public void rollback() {
        transactions.rollback(open());
        current = begin();
    }

    /** The step ended normally: commit. */
    public void end() {
        TransactionStatus last = open();
        current = null;
        transactions.commit(last);
    }

    /** The step abended: undo the work since the last commit. Does nothing if the step has ended. */
    public void abandon() {
        if (current != null) {
            TransactionStatus last = current;
            current = null;
            transactions.rollback(last);
        }
    }
}
