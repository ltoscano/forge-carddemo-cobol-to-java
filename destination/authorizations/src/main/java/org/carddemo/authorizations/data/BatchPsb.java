package org.carddemo.authorizations.data;

import java.util.Optional;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.carddemo.sharedcore.uow.UnitOfWork;

/**
 * The PSB of a batch step on DBPAUTP0 ({@link Dbpautp0#batch}): scheduled by the region controller for the whole
 * step, with its database PCB and the checkpoint call.
 */
public final class BatchPsb {

    /** The length of a checkpoint id: WK-CHKPT-ID, 'RMAD' and PIC 9(04) ({@code cbl/CBPAUP0C.cbl:75-77}). */
    static final int CHECKPOINT_ID_LENGTH = 8;

    private final DliPcb pcb;
    private final UnitOfWork unitOfWork;

    BatchPsb(DliPcb pcb, UnitOfWork unitOfWork) {
        this.pcb = pcb;
        this.unitOfWork = unitOfWork;
    }

    /** The database PCB, PAUTBPCB (PCB 1: {@code PAUT-PCB-NUM VALUE +1}, {@code cbl/CBPAUP0C.cbl:80-82}). */
    public DliPcb pcb() {
        return pcb;
    }

    /**
     * {@code EXEC DLI CHKP ID(...)} ({@code cbl/CBPAUP0C.cbl:355-356}), a basic checkpoint, announced as (CHKP, the
     * checkpoint id) before it takes effect: the work so far becomes durable (commit of the step's unit of work, F9),
     * and, as IMS documents for a full-function database at a commit point, the position of the PCB is lost: the next
     * GN starts from the first root, and a GNP has no parentage until a GU or GN. Decision A3 of the pull request; not
     * verified by execution. Answers {@link DliStatus#OK}; the checkpoint id is only logged by IMS, so it is not kept
     * here. A forced status other than spaces is not performed (no commit, the position kept) and is the status; a
     * forced status of spaces is performed (rules 1 and 2 of {@link Dbpautp0}). From {@link Dbpautp0#batchCommands},
     * a status the command interface does not return ends the step ({@link CommandInterface}).
     */
    public String checkpoint(String checkpointId) {
        return pcb.returned(answeredCheckpoint(checkpointId));
    }

    private String answeredCheckpoint(String checkpointId) {
        Optional<Forced> forced = pcb.announce("CHKP", checkpointId);
        if (!DliPcb.performed(forced)) {
            return pcb.answered(DliPcb.forcedStatus(forced.get()));
        }
        unitOfWork.commit();
        pcb.positionLost();
        return pcb.answered(forced.isPresent() ? DliPcb.forcedStatus(forced.get()) : DliStatus.OK);
    }

    /** {@link #checkpoint(String)} with an id of spaces, for a caller that names none. */
    public String checkpoint() {
        return checkpoint(" ".repeat(CHECKPOINT_ID_LENGTH));
    }
}
