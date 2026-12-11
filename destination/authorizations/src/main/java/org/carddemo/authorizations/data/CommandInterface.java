package org.carddemo.authorizations.data;

import java.util.Set;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.uow.UnitOfWork;

/**
 * What the EXEC DLI command interface does with a DL/I status, for the programs of the context that use EXEC DLI
 * commands: CBPAUP0C (a batch BMP, 5 commands: GN, GNP, DLET twice, CHKP), COPAUA0C (8: SCHD twice, TERM twice, GU,
 * REPL, ISRT twice), COPAUS0C (6: SCHD twice, TERM, GU, GNP twice), COPAUS1C (7: SCHD twice, TERM, GU, GNP twice,
 * REPL), all under {@code legacy/app/app-authorization-ims-db2-mq/cbl/}. They get their data access from
 * {@link Dbpautp0#batchCommands} and {@link Dbpautp0#onlineCommands}. The programs that CALL 'CBLTDLI' (DBUNLDGS,
 * PAUDBLOD, PAUDBUNL) keep {@link Dbpautp0#batch}: their PCB receives every status (decisions AUR3, NW9-2).
 *
 * <p>The rule, from IBM's IMS documentation, topic <i>Specifying the DL/I interface block (DIB)</i> (IMS Application
 * Programming, https://www.ibm.com/docs/en/ims/15.5.0?topic=elements-specifying-dli-interface-block-dib, read on
 * 2026-12-02; it says what the council of AUR3 quoted, {@code tests/scenarios/CBPAUP0C/council-aur2/codex-answer.md:27-31}):
 * <blockquote>"The listed status codes (DIBSTAT) indicate exceptional conditions, and are the only status codes
 * returned to your program." "All other status codes indicate error conditions and cause your transaction or batch
 * program to abnormally terminate." "If you want to pass control to an error routine from your CICS program, you can
 * use the CICS HANDLE ABEND command; the last 2 bytes of the abend code are the IMS status code that caused the
 * abnormal termination." "Batch BMP programs abend with abend 1041."</blockquote>
 * So, after every command on the PCB (GU, GN, GNP, REPL, DLET, ISRT), after CHKP and after TERM: a status in
 * {@link #RETURNABLE} reaches the program as {@link DliPcb} answers it; any other status, whether the database answered
 * it or a test forced it ({@link Dbpautp0}, "Forced answers"), ends the program:
 * <ul>
 *   <li>in batch, the unit of work of the step is rolled back to the last checkpoint ({@link BatchPsb#checkpoint()}),
 *       as IBM documents for a BMP ("If your program terminates abnormally, the changes the program has made since
 *       the last commit point are backed out", topic <i>Backing out database changes</i>, quoted by the council),
 *       then {@link Abend} {@value #BATCH_ABEND} is thrown;</li>
 *   <li>online, the unit of work of the task is rolled back and the PSB released (a rollback is a syncpoint,
 *       {@link PsbScheduler}), then {@link Abend} DH followed by the status is thrown ({@link #onlineAbend}): the
 *       last two bytes are the status, by the sentence above; the first two, DH, are those IBM names in topic
 *       <i>SCHD command</i>, option NODHABEND ("Specifies that a CICS transaction does not fail with a DHxx
 *       abend"; https://www.ibm.com/docs/en/ims/15.5.0?topic=commands-schd-command).</li>
 * </ul>
 * SCHD is not checked: every SCHD of the three online programs says NODHABEND ({@code COPAUA0C.cbl:295,304},
 * {@code COPAUS0C.cbl:1004,1013}, {@code COPAUS1C.cbl:577,586}), and for it IBM says "Following an unsuccessful SCHD
 * command, the control, as well as the status code in the DIB are passed back to the application program" (same
 * topic): TC and TE reach the program, as the programs expect.
 *
 * <p>IBM's list says for which commands DL/I gives each status (GB "For GN commands", for instance). The rule here
 * takes the list as one set, as the sentence "are the only status codes returned to your program" does: DL/I itself
 * never gives a listed status to another command, so the two readings differ only for a status a test forces where
 * IMS could not give it, and that is a question for the scenario, not something to end the program on. Nor is
 * NI's exception for "a CICS program that does not log to disk" applied: DBPAUTP0 has no secondary index (its index
 * DBPAUTX0 is the primary index of HIDAM on ACCNTID, {@code ims/DBPAUTP0.dbd:30-32}), so NI can only be forced. Decisions C1 and C2 of the pull request.
 *
 * <p>Not verified by execution, on either side: there is no IMS here.
 */
public final class CommandInterface {

    /**
     * The statuses returned in DIBSTAT, as IBM's topic lists them, in its order: bb (blanks, "The command was
     * completely successful"), BA, BC, FH, FW, GA, GB, GD, GE, GG, GK, II, LB, NI, TG.
     */
    public static final Set<String> RETURNABLE = Set.of(
            DliStatus.OK,
            DliStatus.DATA_UNAVAILABLE,
            DliStatus.DEADLOCK,
            DliStatus.DEDB_INACCESSIBLE,
            DliStatus.MORE_BUFFER_SPACE,
            DliStatus.HIGHER_LEVEL,
            DliStatus.END_OF_DATABASE,
            DliStatus.NO_PATH_FOR_INSERT,
            DliStatus.NOT_FOUND,
            DliStatus.INVALID_POINTER,
            DliStatus.OTHER_SEGMENT_TYPE,
            DliStatus.DUPLICATE,
            DliStatus.LOAD_DUPLICATE,
            DliStatus.DUPLICATE_INDEX_ENTRY,
            DliStatus.TERM_NOT_SCHEDULED);

    /** The abend of a batch BMP program on a status not returned: "Batch BMP programs abend with abend 1041." */
    public static final String BATCH_ABEND = "U1041";

    private final UnitOfWork unitOfWork;
    private final boolean online;

    private CommandInterface(UnitOfWork unitOfWork, boolean online) {
        this.unitOfWork = unitOfWork;
        this.online = online;
    }

    static CommandInterface batch(UnitOfWork unitOfWork) {
        return new CommandInterface(unitOfWork, false);
    }

    static CommandInterface online(UnitOfWork unitOfWork) {
        return new CommandInterface(unitOfWork, true);
    }

    /** The abend of a CICS program on a status not returned: DH, then the status (DJ gives DHDJ). */
    public static String onlineAbend(String status) {
        return "DH" + status;
    }

    /**
     * The status a command gives the program: {@code status} if it is returned; otherwise the unit of work is rolled
     * back, the position of {@code pcb} lost (online: its PSB released) and the program ended with {@link Abend}.
     */
    String returned(String status, DliPcb pcb) {
        if (RETURNABLE.contains(status)) {
            return status;
        }
        unitOfWork.rollback();
        if (online) {
            pcb.release();
            throw new Abend(onlineAbend(status), 0);
        }
        pcb.positionLost();
        throw new Abend(BATCH_ABEND, 0);
    }
}
