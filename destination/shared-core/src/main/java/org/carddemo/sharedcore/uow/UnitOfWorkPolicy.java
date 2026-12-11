package org.carddemo.sharedcore.uow;

import java.util.Set;

/**
 * Where a unit of work begins and ends, and what a rollback undoes, in one place. Programs do not open or commit
 * transactions themselves: the runtime of the online and batch applications applies the policy of the scope they
 * run in, through {@link UnitOfWork}.
 */
public enum UnitOfWorkPolicy {

    /**
     * One online interaction (a CICS task: from the request until RETURN). Commits at the end of the interaction
     * and at every SYNCPOINT; SYNCPOINT ROLLBACK undoes everything since the last commit. Recorded deviation (S13):
     * the legacy files are RECOVERY(NONE) ({@code legacy/app/csd/CARDDEMO.CSD:9}), so there a rollback undid
     * nothing already rewritten ({@code COACTUPC.cbl:4065-4099}), and READINTEG(UNCOMMITTED) let readers see
     * changes not yet committed ({@code CARDDEMO.CSD:3}); here both are atomic and read committed.
     */
    ONLINE_INTERACTION(Set.of(CommitPoint.END_OF_INTERACTION, CommitPoint.SYNCPOINT), true, "S13"),

    /**
     * A batch step on what were VSAM files: every write is durable when it is made, as on the non-recoverable files
     * of the legacy, so that an abend leaves the same effects behind (CBTRN02C updates three files in sequence,
     * {@code CBTRN02C.cbl:440-442}). No chunk commit may change which effects survive a failure.
     */
    BATCH_STEP_FILES(Set.of(CommitPoint.EACH_WRITE), false, "F9"),

    /**
     * A batch step on recoverable data (the IMS database and DB2 tables of the optional modules): commits at every
     * checkpoint or COMMIT and at the normal end of the step; an abend undoes the work since the last commit
     * ({@code legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355}).
     */
    BATCH_STEP_RECOVERABLE(Set.of(CommitPoint.CHECKPOINT, CommitPoint.END_OF_STEP), true, "F9");

    /** When work becomes durable. */
    public enum CommitPoint { END_OF_INTERACTION, SYNCPOINT, EACH_WRITE, CHECKPOINT, END_OF_STEP }

    private final Set<CommitPoint> commitPoints;
    private final boolean rollbackUndoesSinceLastCommit;
    private final String decision;

    UnitOfWorkPolicy(Set<CommitPoint> commitPoints, boolean rollbackUndoesSinceLastCommit, String decision) {
        this.commitPoints = commitPoints;
        this.rollbackUndoesSinceLastCommit = rollbackUndoesSinceLastCommit;
        this.decision = decision;
    }

    public Set<CommitPoint> commitPoints() {
        return commitPoints;
    }

    /** False where every write is already durable: a failure leaves the writes made before it. */
    public boolean rollbackUndoesSinceLastCommit() {
        return rollbackUndoesSinceLastCommit;
    }

    /** The row of decision-log.md that decided it. */
    public String decision() {
        return decision;
    }
}
