package org.carddemo.authorizations.data;

import java.util.Arrays;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.uow.UnitOfWork;

/**
 * The hierarchical (IMS) database DBPAUTP0 of context authorizations, the pending authorizations, as the eight
 * programs of the context call it, on the segment tables of the loader (migration
 * {@code V6__ims_database_dbpautp0.sql}, {@code destination/loader/IMS.md}; decisions S2, I2). Sources under
 * {@code legacy/app/app-authorization-ims-db2-mq/}.
 *
 * <ul>
 *   <li>Root PAUTSUM0, 100 bytes, sequence field ACCNTID (bytes 1-6, packed, unique), layout CIPAUSMY, table
 *       {@code authorizations.pautsum0} ({@code ims/DBPAUTP0.dbd:28-32}).</li>
 *   <li>PAUTDTL1, child of PAUTSUM0, 200 bytes, sequence field PAUT9CTS (bytes 1-8, unique under its root), layout
 *       CIPAUDTY, table {@code authorizations.pautdtl1} ({@code ims/DBPAUTP0.dbd:36-37}).</li>
 * </ul>
 *
 * A batch step gets its PSB scheduled by the region controller ({@code DFSRRC00 PARM='BMP,CBPAUP0C,PSBPAUTB'},
 * {@code jcl/CBPAUP0J.jcl:3-4}): {@link #batch}. An online task schedules it itself with EXEC DLI SCHD
 * ({@code cbl/COPAUS0C.cbl:1002-1014}): {@link #online}. Either way the program calls the PCB of the PSB
 * ({@link DliPcb}); the PSBs here have one database PCB on DBPAUTP0, PAUTBPCB, which sees both segments
 * ({@code ims/PSBPAUTB.psb:17-20}, {@code ims/PAUTBUNL.PSB:18-21}, {@code ims/DLIGSAMP.PSB:18-23}). The two GSAM
 * PCBs of DLIGSAMP belong to unit {@code batch-jobs-ims-db2} (decision I2), not here.
 *
 * <p><b>Forced answers</b> (decision PC1; the rule of decision ADRR1, which amends DB4 for get calls). The data access
 * announces every DL/I call to the {@link Responses} of the step or task ({@link #batch(DataSource, Psb, UnitOfWork,
 * Responses)}, {@link #online(DataSource, UnitOfWork, Responses)}), so that the program does not: GU, GN, GNP, REPL,
 * DLET, ISRT with the name of the segment the call names last ({@code PAUTSUM0}, {@code PAUTDTL1}; ISRT under a
 * qualified parent is ISRT PAUTDTL1), SCHD with the PSB name, TERM with the name of the PSB the task last named in a
 * SCHD (TERM names none, {@code cbl/COPAUS0C.cbl:1008}), CHKP with the checkpoint id ({@code cbl/CBPAUP0C.cbl:355}).
 * (1) A call is announced before it takes effect. A forced status other than spaces is not performed: the database,
 * the position and the parentage stay as they were, the hold ends (a REPL or DLET then answers DJ), the status is the
 * forced one, and {@code PAUT-KEYFB} in the detail fills the key feedback area ({@link DliPcb#keyFeedbackArea()};
 * {@code PAUT-PCB-STATUS} in the detail is the status, the response itself). (2) A forced status of spaces is
 * performed on the database, which keeps the position and hold that call leaves; the status the program sees is
 * spaces whatever the database answered, and {@code PAUT-KEYFB} is applied as in (1). (3) Get calls only (GU, GN,
 * GNP): when the detail of a forced status of spaces states the I/O area, the program receives that area
 * ({@link ForcedIoArea}: {@code fields} over the segment the database returned or an initialized one, or the whole
 * area in hex under {@link Segment#ioArea()}); the other keys ({@code where}, {@code ACCNTID}, {@code PAUT9CTS}: the
 * qualification the program is expected to use) are not applied. (4) A REPL or DLET after a get answered by (3) with
 * a segment the database does not hold acts on what the database holds: the hold is the one the database left.
 * Outside tests the hook is {@link Responses#NONE} and every call answers what the database gives.
 *
 * <p><b>EXEC DLI commands or CALL 'CBLTDLI'</b> (decisions AUR3, NW9-2). The programs that CALL 'CBLTDLI' (DBUNLDGS,
 * PAUDBLOD, PAUDBUNL) take {@link #batch}: every status reaches them. The programs that use EXEC DLI commands
 * (CBPAUP0C in batch; COPAUA0C, COPAUS0C, COPAUS1C online) take {@link #batchCommands} and {@link #onlineCommands}: a
 * status the command interface does not return ends the program, after a rollback, as {@link CommandInterface} says
 * (U1041 in batch, DH and the status online). Not verified by execution: there is no IMS here.
 */
public final class Dbpautp0 {

    /** DBDNAME of the PCB ({@code ims/DBPAUTP0.dbd}). */
    public static final String DBD_NAME = "DBPAUTP0";

    private Dbpautp0() {
    }

    /** The two segment types, as the programs name them in SEGMENT(...) or in their SSAs. */
    public enum Segment {
        PAUTSUM0(1, "authorizations.pautsum0", "CIPAUSMY:CIPAUSMY", 6, "PA-ACCT-ID", "PENDING-AUTH-SUMMARY"),
        PAUTDTL1(2, "authorizations.pautdtl1", "CIPAUDTY:CIPAUDTY", 8, "PA-AUTHORIZATION-KEY", "PENDING-AUTH-DETAILS");

        private final int level;
        private final int keyLength;
        private final SegmentTable table;
        private final String sequenceField;
        private final String ioArea;

        Segment(int level, String table, String layout, int keyLength, String sequenceField, String ioArea) {
            this.level = level;
            this.keyLength = keyLength;
            this.table = new SegmentTable(table, layout);
            this.sequenceField = sequenceField;
            this.ioArea = ioArea;
        }

        /**
         * The COBOL name of the sequence field, the first {@link #keyLength()} bytes: PA-ACCT-ID
         * ({@code cpy/CIPAUSMY.cpy:19}), the group PA-AUTHORIZATION-KEY ({@code cpy/CIPAUDTY.cpy:19-21}).
         */
        public String sequenceField() {
            return sequenceField;
        }

        /**
         * The name of the I/O area every program of the context reads this segment INTO and writes it FROM:
         * {@code 01 PENDING-AUTH-SUMMARY. COPY CIPAUSMY.}, {@code 01 PENDING-AUTH-DETAILS. COPY CIPAUDTY.}
         * ({@code cbl/CBPAUP0C.cbl:116-121}, {@code COPAUS0C.cbl:160-165}, {@code COPAUS1C.cbl:141-146},
         * {@code COPAUA0C.cbl:192-197}, {@code PAUDBUNL.CBL:138-143}, {@code DBUNLDGS.CBL:142-147},
         * {@code PAUDBLOD.CBL:148-153}).
         */
        public String ioArea() {
            return ioArea;
        }

        /** The level in the hierarchy: 1 for the root, 2 for its child. */
        public int level() {
            return level;
        }

        /** The length of the sequence field: ACCNTID 6, PAUT9CTS 8. */
        public int keyLength() {
            return keyLength;
        }

        /** The length of the segment: 100, 200. */
        public int length() {
            return table.length();
        }

        /** The sequence field of a segment: its first {@link #keyLength()} bytes ({@code START=1}). */
        public byte[] keyOf(byte[] segment) {
            table.requireLength(segment);
            return Arrays.copyOf(segment, keyLength);
        }

        SegmentTable table() {
            return table;
        }
    }

    /**
     * The PSBs that name DBPAUTP0, with the processing option of their database PCB (destination/loader/IMS.md, PSBs).
     * PSBPAUTL (PROCOPT L, initial load) is left out: no program or job names it.
     */
    public enum Psb {
        /** PROCOPT AP: PAUDBLOD, CBPAUP0C, COPAUA0C, COPAUS0C, COPAUS1C ({@code ims/PSBPAUTB.psb:17-20}). */
        PSBPAUTB("AP"),
        /** PROCOPT GOTP: PAUDBUNL ({@code ims/PAUTBUNL.PSB:18-21}). */
        PAUTBUNL("GOTP"),
        /** PROCOPT GOTP on its database PCB: DBUNLDGS ({@code ims/DLIGSAMP.PSB:18-23}). */
        DLIGSAMP("GOTP");

        private final String procopt;

        Psb(String procopt) {
            this.procopt = procopt;
        }

        /** The PROCOPT of the database PCB, PAUTBPCB. */
        public String procopt() {
            return procopt;
        }

        /** The PSB of this name, if DBPAUTP0 has one. */
        public static Optional<Psb> named(String name) {
            return Arrays.stream(values()).filter(p -> p.name().equals(name == null ? null : name.strip())).findFirst();
        }
    }

    /**
     * The PSB of a batch step (BMP or DLI region), scheduled for the whole step.
     *
     * @param unitOfWork the unit of work of the step ({@code StepUnitOfWork}, policy BATCH_STEP_RECOVERABLE, F9):
     *                   {@link BatchPsb#checkpoint()} commits it
     */
    public static BatchPsb batch(DataSource database, Psb psb, UnitOfWork unitOfWork) {
        return batch(database, psb, unitOfWork, Responses.NONE);
    }

    /**
     * The PSB of a batch step whose DL/I calls are announced to {@code responses}, the step's
     * ({@code JobStep.responses()}): see "Forced answers" above.
     */
    public static BatchPsb batch(DataSource database, Psb psb, UnitOfWork unitOfWork, Responses responses) {
        return new BatchPsb(new DliPcb(database, psb, responses), unitOfWork);
    }

    /**
     * The PSB of a batch step whose program uses EXEC DLI commands (CBPAUP0C): as {@link #batch(DataSource, Psb,
     * UnitOfWork, Responses)}, and a status the command interface does not return rolls {@code unitOfWork} back to the
     * last checkpoint and ends the step with abend U1041 ({@link CommandInterface}).
     */
    public static BatchPsb batchCommands(DataSource database, Psb psb, UnitOfWork unitOfWork, Responses responses) {
        return new BatchPsb(new DliPcb(database, psb, responses, CommandInterface.batch(unitOfWork)), unitOfWork);
    }

    /**
     * The scheduling of PSBs by one online task whose program uses EXEC DLI commands (COPAUA0C, COPAUS0C, COPAUS1C):
     * as {@link #online(DataSource, UnitOfWork, Responses)}, and a status the command interface does not return rolls
     * {@code unitOfWork} back, releases the PSB and ends the task with abend DH and the status
     * ({@link CommandInterface}); SCHD, which these programs issue with NODHABEND, returns every status.
     */
    public static PsbScheduler onlineCommands(DataSource database, UnitOfWork unitOfWork, Responses responses) {
        return new PsbScheduler(database, unitOfWork, responses, CommandInterface.online(unitOfWork));
    }

    /** The scheduling of PSBs by one online task (EXEC DLI SCHD and TERM), in the unit of work of the task (S13). */
    public static PsbScheduler online(DataSource database, UnitOfWork unitOfWork) {
        return online(database, unitOfWork, Responses.NONE);
    }

    /**
     * The scheduling of PSBs by one online task, whose DL/I calls (SCHD, TERM and the calls on the PCB) are announced
     * to {@code responses}, the task's ({@code Task.responses()}): see "Forced answers" above.
     */
    public static PsbScheduler online(DataSource database, UnitOfWork unitOfWork, Responses responses) {
        return new PsbScheduler(database, unitOfWork, responses);
    }
}
