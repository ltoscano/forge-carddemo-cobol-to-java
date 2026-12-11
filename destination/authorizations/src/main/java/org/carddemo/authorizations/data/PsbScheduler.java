package org.carddemo.authorizations.data;

import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.carddemo.sharedcore.uow.UnitOfWork;

/**
 * EXEC DLI SCHD and TERM of one online task on DBPAUTP0 ({@link Dbpautp0#online}). The three online programs that
 * call DL/I schedule PSBPAUTB, and if it is scheduled already (TC) terminate and schedule again
 * ({@code cbl/COPAUS0C.cbl:1002-1014}, {@code COPAUS1C.cbl:575-587}, {@code COPAUA0C.cbl:293-305}).
 *
 * <p>From IBM's documentation of DL/I under CICS, not verified by execution (decision A4 of the pull request): a PSB
 * stays scheduled until TERM or a syncpoint of the task; TERM is itself a syncpoint, so it commits the unit of work
 * of the task; a syncpoint (EXEC CICS SYNCPOINT, with or without ROLLBACK) releases the PSB and its position, and a
 * DL/I call made then answers {@link DliStatus#NOT_SCHEDULED}. The program tells this class of its syncpoints with
 * {@link #syncpointTaken()}, right after it commits or rolls back the task's unit of work. One instance per task, as
 * the task has one scheduled PSB at most.
 *
 * <p>SCHD is announced to the task's {@link Responses} as (SCHD, the PSB name), TERM as (TERM, the name of the PSB the
 * task last named in a SCHD, whether or not that SCHD was performed: TERM names none, {@code cbl/COPAUS0C.cbl:1008}),
 * before they take effect; a forced answer is taken as {@link Dbpautp0} says ("Forced answers").
 */
public final class PsbScheduler {

    private final DataSource database;
    private final UnitOfWork unitOfWork;
    private final Responses responses;
    private final CommandInterface commands;    // null: CALL 'CBLTDLI'
    private DliPcb pcb;
    private String psbName = "";    // the PSB named by the last SCHD, the resource of TERM

    PsbScheduler(DataSource database, UnitOfWork unitOfWork, Responses responses) {
        this(database, unitOfWork, responses, null);
    }

    /** The scheduling of a task that uses EXEC DLI commands when {@code commands} is not null ({@link CommandInterface}). */
    PsbScheduler(DataSource database, UnitOfWork unitOfWork, Responses responses, CommandInterface commands) {
        this.database = database;
        this.unitOfWork = unitOfWork;
        this.responses = responses;
        this.commands = commands;
        this.pcb = DliPcb.unscheduled(database, responses, commands);
    }

    /**
     * {@code EXEC DLI SCHD PSB(name) NODHABEND}: {@link DliStatus#OK} and a new PCB with no position;
     * {@link DliStatus#ALREADY_SCHEDULED} if a PSB is scheduled in the task (it stays scheduled, with its position);
     * {@link DliStatus#CANNOT_SCHEDULE} for a name that is not a PSB of DBPAUTP0. With NODHABEND every status reaches
     * the program, from {@link Dbpautp0#onlineCommands} too ({@link CommandInterface}).
     */
    public String schedule(String psbName) {
        this.psbName = psbName == null ? "" : psbName;
        Optional<Forced> forced = responses.at("SCHD", this.psbName);
        if (!DliPcb.performed(forced)) {
            return DliPcb.forcedStatus(forced.get());
        }
        String status = performSchedule(psbName);
        return forced.isPresent() ? DliPcb.forcedStatus(forced.get()) : status;
    }

    private String performSchedule(String psbName) {
        if (pcb.scheduled()) {
            return DliStatus.ALREADY_SCHEDULED;
        }
        Optional<Dbpautp0.Psb> psb = Dbpautp0.Psb.named(psbName);
        if (psb.isEmpty()) {
            return DliStatus.CANNOT_SCHEDULE;
        }
        pcb = new DliPcb(database, psb.get(), responses, commands);
        return DliStatus.OK;
    }

    /**
     * {@code EXEC DLI TERM}: a syncpoint (the unit of work of the task is committed) that releases the PSB. From
     * {@link Dbpautp0#onlineCommands}, a status the command interface does not return ends the task
     * ({@link CommandInterface}).
     */
    public String terminate() {
        return pcb.returned(answeredTerminate());
    }

    private String answeredTerminate() {
        Optional<Forced> forced = responses.at("TERM", psbName);
        if (!DliPcb.performed(forced)) {
            return DliPcb.forcedStatus(forced.get());
        }
        if (pcb.scheduled()) {
            unitOfWork.commit();
            pcb.release();
        }
        return forced.isPresent() ? DliPcb.forcedStatus(forced.get()) : DliStatus.OK;
    }

    /** The program took a syncpoint (EXEC CICS SYNCPOINT [ROLLBACK]): the PSB is released, its position lost. */
    public void syncpointTaken() {
        pcb.release();
    }

    /** Whether a PSB is scheduled now. */
    public boolean scheduled() {
        return pcb.scheduled();
    }

    /**
     * The database PCB of the PSB scheduled ({@code USING PCB(PAUT-PCB-NUM)}, PCB 1), or, when none is, a PCB whose
     * calls answer {@link DliStatus#NOT_SCHEDULED}.
     */
    public DliPcb pcb() {
        return pcb;
    }
}
