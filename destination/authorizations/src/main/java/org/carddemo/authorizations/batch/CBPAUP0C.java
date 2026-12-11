package org.carddemo.authorizations.batch;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import org.carddemo.authorizations.data.BatchPsb;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliPcb;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.DliStatus;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.uow.StepUnitOfWork;

/**
 * CBPAUP0C ({@code legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl}): deletes the expired pending
 * authorizations of the IMS database DBPAUTP0. It reads its control card from SYSIN ({@code :189}; job CBPAUP0J,
 * {@code //SYSIN DD *}, {@code jcl/CBPAUP0J.jcl:36-37}), then walks every root PAUTSUM0 (GN, {@code :223}) and every
 * child PAUTDTL1 under it (GNP, {@code :255}); a child whose age in days, {@code CURRENT-YYDDD - (99999 -
 * PA-AUTH-DATE-9C)}, reaches the expiry days is deleted (DLET, {@code :310}) after its amount and count are subtracted
 * from the summary in the I/O area; a summary whose approved count is not positive is deleted (DLET, {@code :335}).
 * A checkpoint is taken when the summaries processed since the last one exceed P-CHKP-FREQ ({@code :160-164}) and at
 * the end ({@code :169}); then the totals are displayed. Started by job CBPAUP0J under
 * {@code DFSRRC00 PARM='BMP,CBPAUP0C,PSBPAUTB'} ({@code jcl/CBPAUP0J.jcl:24-25}): the region controller schedules PSB
 * PSBPAUTB for the whole step.
 *
 * <p>The program uses EXEC DLI commands: it gets its data access from {@link Dbpautp0#batchCommands}, which announces
 * every command to the step's responses and ends the program with abend U1041, after backing out the work since the
 * last checkpoint, on a status the command interface does not return ({@code CommandInterface}, decisions AUR3, DCS5).
 * So a DLET of the summary after the GNP loop ended with GE (the summary is no longer held: DJ, decision AU2) ends the
 * step with U1041, and a checkpoint loses the database position, so the next GN starts again from the first root
 * (decision AU3).
 *
 * <p>Paragraph names are the COBOL ones. Oddities of the source kept as they are: CURRENT-DATE is accepted and never
 * read; the day difference subtracts two YYDDD values, so it is wrong across a year boundary ({@code :280-282});
 * {@code PA-APPROVED-AUTH-CNT <= 0} is tested twice ({@code :156}), so the declined count plays no part; the summary
 * is never rewritten, its counts and amounts change only in the I/O area; the checkpoint frequencies are alphanumeric
 * and are compared with the numeric counters as characters ({@code :160}, {@code :360}); defaults are moved into
 * them as {@code '5    '} and {@code '10   '}; ERR-FLG is never set; WK-CHKPT-ID-CTR is never incremented, so every
 * checkpoint id is {@code RMAD0000}; the IMS return-code conditions (STATUS-OK with FW, RETRY-CONDITION) are never
 * tested; 9999-ABEND sets RETURN-CODE 16 and returns, it does not abend; RETURN-CODE is not set on the normal path.
 */
public final class CBPAUP0C implements BatchProgram {

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final CompilerProfile PROFILE = CompilerProfile.PROVISIONAL;

    // PENDING-AUTH-SUMMARY (CIPAUSMY) and PENDING-AUTH-DETAILS (CIPAUDTY), the fields the program names
    private static final RecordLayout SUMMARY = RecordLayout.of("CIPAUSMY:CIPAUSMY");
    private static final RecordLayout DETAILS = RecordLayout.of("CIPAUDTY:CIPAUDTY");
    private static final RecordLayout.Element PA_ACCT_ID = SUMMARY.element("PA-ACCT-ID");
    private static final RecordLayout.Element PA_APPROVED_AUTH_CNT = SUMMARY.element("PA-APPROVED-AUTH-CNT");
    private static final RecordLayout.Element PA_DECLINED_AUTH_CNT = SUMMARY.element("PA-DECLINED-AUTH-CNT");
    private static final RecordLayout.Element PA_APPROVED_AUTH_AMT = SUMMARY.element("PA-APPROVED-AUTH-AMT");
    private static final RecordLayout.Element PA_DECLINED_AUTH_AMT = SUMMARY.element("PA-DECLINED-AUTH-AMT");
    private static final RecordLayout.Element PA_AUTH_DATE_9C = DETAILS.element("PA-AUTH-DATE-9C");
    private static final RecordLayout.Element PA_AUTH_RESP_CODE = DETAILS.element("PA-AUTH-RESP-CODE");
    private static final RecordLayout.Element PA_TRANSACTION_AMT = DETAILS.element("PA-TRANSACTION-AMT");
    private static final RecordLayout.Element PA_APPROVED_AMT = DETAILS.element("PA-APPROVED-AMT");

    // WORKING-STORAGE items whose PICTURE decides what a statement stores (CBPAUP0C.cbl:44-52)
    private static final FieldType WS_AUTH_DATE = FieldType.of("9(05)", Usage.DISPLAY);
    private static final FieldType WS_DAY_DIFF = FieldType.of("S9(4)", Usage.COMP);
    private static final FieldType WS_CURR_APP_ID = FieldType.of("9(11)", Usage.DISPLAY);
    private static final FieldType WS_COUNTER_8 = FieldType.of("9(8)", Usage.DISPLAY);
    private static final FieldType WS_COMP_COUNTER = FieldType.of("S9(8)", Usage.COMP);
    private static final FieldType P_EXPIRY_DAYS = FieldType.of("9(02)", Usage.DISPLAY);

    /** PRM-INFO, 17 characters ({@code CBPAUP0C.cbl:98-108}). */
    private static final int PRM_INFO_LENGTH = 17;
    /** WK-CHKPT-ID: 'RMAD' and WK-CHKPT-ID-CTR PIC 9(04) VALUE ZEROES, never changed ({@code :75-77}). */
    private static final String WK_CHKPT_ID = "RMAD" + "0000";

    @Override
    public String name() {
        return "CBPAUP0C";
    }

    @Override
    public int run(JobStep step) {
        // the step's unit of work over DBPAUTP0 (F9): CHKP commits it, the end of the step commits, an abend backs out
        return StepUnitOfWork.run(step.database(), unitOfWork ->
                new Run(step, Dbpautp0.batchCommands(step.database(), Psb.PSBPAUTB, unitOfWork, step.responses())).mainPara());
    }

    /** The WORKING-STORAGE of one execution, and PSBPAUTB, whose database PCB is PCB(PAUT-PCB-NUM). */
    private static final class Run {

        private final JobStep step;
        private final BatchPsb psb;
        private final DliPcb pcb;

        private int currentYyddd;                       // CURRENT-YYDDD 9(05)
        private BigDecimal wsExpiryDays;                // WS-EXPIRY-DAYS S9(4) COMP
        private BigDecimal wsDayDiff;                   // WS-DAY-DIFF S9(4) COMP
        private BigDecimal wsCurrAppId = BigDecimal.ZERO;       // WS-CURR-APP-ID 9(11), no VALUE: zero until the first GN
        private long wsNoChkp;                          // WS-NO-CHKP 9(8) VALUE 0
        private long wsAuthSmryProcCnt;                 // WS-AUTH-SMRY-PROC-CNT 9(8) VALUE 0
        private long wsNoSumryRead;                     // WS-NO-SUMRY-READ S9(8) COMP VALUE 0
        private long wsNoSumryDeleted;                  // WS-NO-SUMRY-DELETED S9(8) COMP VALUE 0
        private long wsNoDtlRead;                       // WS-NO-DTL-READ S9(8) COMP VALUE 0
        private long wsNoDtlDeleted;                    // WS-NO-DTL-DELETED S9(8) COMP VALUE 0

        private boolean errFlgOn;                       // WS-ERR-FLG VALUE 'N': never set to 'Y'
        private boolean endOfAuthdb;                    // WS-END-OF-AUTHDB-FLAG VALUE 'N'
        private boolean moreAuths;                      // WS-MORE-AUTHS-FLAG VALUE 'N'
        private boolean qualifiedForDelete;             // WS-QUALIFY-DELETE-FLAG VALUE 'N'

        // PRM-INFO (CBPAUP0C.cbl:98-108)
        private String pExpiryDays;                     // P-EXPIRY-DAYS 9(02)
        private String pChkpFreq;                       // P-CHKP-FREQ X(05)
        private String pChkpDisFreq;                    // P-CHKP-DIS-FREQ X(05)
        private String pDebugFlag;                      // P-DEBUG-FLAG X(01)

        // the I/O areas, PENDING-AUTH-SUMMARY (100 bytes) and PENDING-AUTH-DETAILS (200 bytes), no VALUE
        private byte[] pendingAuthSummary = new byte[Segment.PAUTSUM0.length()];
        private byte[] pendingAuthDetails = new byte[Segment.PAUTDTL1.length()];

        Run(JobStep step, BatchPsb psb) {
            this.step = step;
            this.psb = psb;
            this.pcb = psb.pcb();
        }

        /** MAIN-PARA, {@code CBPAUP0C.cbl:136-180}; the RETURN-CODE at GOBACK. */
        int mainPara() {
            initialize1000();
            Integer rc = findNextAuthSummary2000();
            if (rc != null) {
                return rc;
            }
            while (!(errFlgOn || endOfAuthdb)) {
                rc = findNextAuthDtl3000();
                if (rc != null) {
                    return rc;
                }
                while (moreAuths) {
                    checkIfExpired4000();
                    if (qualifiedForDelete) {
                        rc = deleteAuthDtl5000();
                        if (rc != null) {
                            return rc;
                        }
                    }
                    rc = findNextAuthDtl3000();
                    if (rc != null) {
                        return rc;
                    }
                }
                // IF PA-APPROVED-AUTH-CNT <= 0 AND PA-APPROVED-AUTH-CNT <= 0 (:156): the same test twice, as written
                if (summary(PA_APPROVED_AUTH_CNT).signum() <= 0 && summary(PA_APPROVED_AUTH_CNT).signum() <= 0) {
                    rc = deleteAuthSummary6000();
                    if (rc != null) {
                        return rc;
                    }
                }
                // IF WS-AUTH-SMRY-PROC-CNT > P-CHKP-FREQ (:160): a numeric DISPLAY integer against an alphanumeric
                // item compares as characters, the eight digits against the five characters padded with spaces
                if (Comparators.characters().compare(NumericDisplay.unsigned(wsAuthSmryProcCnt, 8), pChkpFreq) > 0) {
                    rc = takeCheckpoint9000();
                    if (rc != null) {
                        return rc;
                    }
                    wsAuthSmryProcCnt = 0;
                }
                rc = findNextAuthSummary2000();
                if (rc != null) {
                    return rc;
                }
            }
            rc = takeCheckpoint9000();
            if (rc != null) {
                return rc;
            }
            display(" ");
            display("*-------------------------------------*");
            display(Display.line("# TOTAL SUMMARY READ  :", counter(wsNoSumryRead)));
            display(Display.line("# SUMMARY REC DELETED :", counter(wsNoSumryDeleted)));
            display(Display.line("# TOTAL DETAILS READ  :", counter(wsNoDtlRead)));
            display(Display.line("# DETAILS REC DELETED :", counter(wsNoDtlDeleted)));
            display("*-------------------------------------*");
            display(" ");
            return 0;                                   // GOBACK; RETURN-CODE is never set on this path
        }

        /** 1000-INITIALIZE, {@code CBPAUP0C.cbl:183-210}. */
        private void initialize1000() {
            LocalDate today = LocalDate.now(step.clock());
            // ACCEPT CURRENT-DATE FROM DATE (:186): YYMMDD, read by no statement, so not kept
            // ACCEPT CURRENT-YYDDD FROM DAY (:187): YYDDD, the year in two digits and the day of the year
            currentYyddd = (today.getYear() % 100) * 1000 + today.getDayOfYear();

            String prmInfo = step.acceptFromSysin(PRM_INFO_LENGTH);                 // ACCEPT PRM-INFO FROM SYSIN
            pExpiryDays = prmInfo.substring(0, 2);
            pChkpFreq = prmInfo.substring(3, 8);
            pChkpDisFreq = prmInfo.substring(9, 14);
            pDebugFlag = prmInfo.substring(15, 16);
            display("STARTING PROGRAM CBPAUP0C::");
            display("*-------------------------------------*");
            display("CBPAUP0C PARM RECEIVED :" + prmInfo);
            display("TODAYS DATE            :" + NumericDisplay.unsigned(currentYyddd, 5));
            display(" ");

            // IF P-EXPIRY-DAYS IS NUMERIC: two digits of an unsigned zoned item
            Decoded expiry = CODEC.decode(P_EXPIRY_DAYS, CodePage.CP037.encode(pExpiryDays));
            wsExpiryDays = expiry instanceof Decoded.Valid v ? v.value() : BigDecimal.valueOf(5);
            // IF P-CHKP-FREQ = SPACES OR 0 OR LOW-VALUES: the literal 0 compares as the character '0' padded with
            // spaces, so '0    ' is equal to it and '00000' is not; MOVE 5 to an alphanumeric item gives '5    '
            if (Text.isSpaces(pChkpFreq) || Comparators.characters().compare(pChkpFreq, "0") == 0 || Text.isLowValues(pChkpFreq)) {
                pChkpFreq = Text.move("5", 5);
            }
            if (Text.isSpaces(pChkpDisFreq) || Comparators.characters().compare(pChkpDisFreq, "0") == 0
                    || Text.isLowValues(pChkpDisFreq)) {
                pChkpDisFreq = Text.move("10", 5);
            }
            if (!pDebugFlag.equals("Y")) {
                pDebugFlag = "N";
            }
        }

        /** 2000-FIND-NEXT-AUTH-SUMMARY, {@code CBPAUP0C.cbl:216-242}; the RETURN-CODE if it ends the program. */
        private Integer findNextAuthSummary2000() {
            if (debugOn()) {
                display(Display.line("DEBUG: AUTH SMRY READ : ", counter(wsNoSumryRead)));
            }
            DliResult root = pcb.getNext(Segment.PAUTSUM0);                         // EXEC DLI GN SEGMENT(PAUTSUM0)
            root.segment().ifPresent(s -> pendingAuthSummary = s);                  //   INTO(PENDING-AUTH-SUMMARY)
            String dibstat = root.status();
            if (dibstat.equals(DliStatus.OK)) {
                endOfAuthdb = false;
                wsNoSumryRead = add1(wsNoSumryRead, WS_COMP_COUNTER);
                wsAuthSmryProcCnt = add1(wsAuthSmryProcCnt, WS_COUNTER_8);
                wsCurrAppId = Store.move(summary(PA_ACCT_ID), WS_CURR_APP_ID, PROFILE);    // MOVE PA-ACCT-ID TO WS-CURR-APP-ID
            } else if (dibstat.equals(DliStatus.END_OF_DATABASE)) {
                endOfAuthdb = true;
            } else {
                display("AUTH SUMMARY READ FAILED  :" + dibstat);
                display(Display.line("SUMMARY READ BEFORE ABEND :", counter(wsNoSumryRead)));
                return abend9999();
            }
            return null;
        }

        /** 3000-FIND-NEXT-AUTH-DTL, {@code CBPAUP0C.cbl:248-274}; the RETURN-CODE if it ends the program. */
        private Integer findNextAuthDtl3000() {
            if (debugOn()) {
                display(Display.line("DEBUG: AUTH DTL READ : ", counter(wsNoDtlRead)));
            }
            DliResult child = pcb.getNextWithinParent(Segment.PAUTDTL1);           // EXEC DLI GNP SEGMENT(PAUTDTL1)
            child.segment().ifPresent(s -> pendingAuthDetails = s);                 //   INTO(PENDING-AUTH-DETAILS)
            String dibstat = child.status();
            if (dibstat.equals(DliStatus.OK)) {
                moreAuths = true;
                wsNoDtlRead = add1(wsNoDtlRead, WS_COMP_COUNTER);
            } else if (dibstat.equals(DliStatus.NOT_FOUND) || dibstat.equals(DliStatus.END_OF_DATABASE)) {
                moreAuths = false;
            } else {
                display("AUTH DETAIL READ FAILED  :" + dibstat);
                display(Display.line("SUMMARY AUTH APP ID      :", accountId()));
                display(Display.line("DETAIL READ BEFORE ABEND :", counter(wsNoDtlRead)));
                return abend9999();
            }
            return null;
        }

        /** 4000-CHECK-IF-EXPIRED, {@code CBPAUP0C.cbl:277-300}. */
        private void checkIfExpired4000() {
            // COMPUTE WS-AUTH-DATE = 99999 - PA-AUTH-DATE-9C: an unsigned 9(05) keeps the absolute value
            BigDecimal wsAuthDate = Store.move(BigDecimal.valueOf(99999).subtract(details(PA_AUTH_DATE_9C)), WS_AUTH_DATE, PROFILE);
            // COMPUTE WS-DAY-DIFF = CURRENT-YYDDD - WS-AUTH-DATE: S9(4) COMP, TRUNC(STD) keeps four digits
            wsDayDiff = Store.move(BigDecimal.valueOf(currentYyddd).subtract(wsAuthDate), WS_DAY_DIFF, PROFILE);
            if (wsDayDiff.compareTo(wsExpiryDays) >= 0) {
                qualifiedForDelete = true;
                if (Text.decode(field(pendingAuthDetails, PA_AUTH_RESP_CODE), CodePage.CP037).equals("00")) {
                    setSummary(PA_APPROVED_AUTH_CNT, summary(PA_APPROVED_AUTH_CNT).subtract(BigDecimal.ONE));
                    setSummary(PA_APPROVED_AUTH_AMT, summary(PA_APPROVED_AUTH_AMT).subtract(details(PA_APPROVED_AMT)));
                } else {
                    setSummary(PA_DECLINED_AUTH_CNT, summary(PA_DECLINED_AUTH_CNT).subtract(BigDecimal.ONE));
                    setSummary(PA_DECLINED_AUTH_AMT, summary(PA_DECLINED_AUTH_AMT).subtract(details(PA_TRANSACTION_AMT)));
                }
            } else {
                qualifiedForDelete = false;
            }
        }

        /** 5000-DELETE-AUTH-DTL, {@code CBPAUP0C.cbl:303-325}; the RETURN-CODE if it ends the program. */
        private Integer deleteAuthDtl5000() {
            if (debugOn()) {
                display(Display.line("DEBUG: AUTH DTL DLET : ", accountId()));
            }
            String dibstat = pcb.delete(Segment.PAUTDTL1, pendingAuthDetails);      // EXEC DLI DLET FROM(PENDING-AUTH-DETAILS)
            if (Text.isSpaces(dibstat)) {
                wsNoDtlDeleted = add1(wsNoDtlDeleted, WS_COMP_COUNTER);
            } else {
                display("AUTH DETAIL DELETE FAILED :" + dibstat);
                display(Display.line("AUTH APP ID               :", accountId()));
                return abend9999();
            }
            return null;
        }

        /** 6000-DELETE-AUTH-SUMMARY, {@code CBPAUP0C.cbl:328-349}; the RETURN-CODE if it ends the program. */
        private Integer deleteAuthSummary6000() {
            if (debugOn()) {
                display(Display.line("DEBUG: AUTH SMRY DLET : ", accountId()));
            }
            String dibstat = pcb.delete(Segment.PAUTSUM0, pendingAuthSummary);      // EXEC DLI DLET FROM(PENDING-AUTH-SUMMARY)
            if (Text.isSpaces(dibstat)) {
                wsNoSumryDeleted = add1(wsNoSumryDeleted, WS_COMP_COUNTER);
            } else {
                display("AUTH SUMMARY DELETE FAILED :" + dibstat);
                display(Display.line("AUTH APP ID                :", accountId()));
                return abend9999();
            }
            return null;
        }

        /** 9000-TAKE-CHECKPOINT, {@code CBPAUP0C.cbl:352-374}; the RETURN-CODE if it ends the program. */
        private Integer takeCheckpoint9000() {
            String dibstat = psb.checkpoint(WK_CHKPT_ID);                          // EXEC DLI CHKP ID(WK-CHKPT-ID)
            if (Text.isSpaces(dibstat)) {
                wsNoChkp = add1(wsNoChkp, WS_COUNTER_8);
                // IF WS-NO-CHKP >= P-CHKP-DIS-FREQ (:360): compared as characters, as at :160
                if (Comparators.characters().compare(NumericDisplay.unsigned(wsNoChkp, 8), pChkpDisFreq) >= 0) {
                    wsNoChkp = 0;
                    display(Display.line("CHKP SUCCESS: AUTH COUNT - ", counter(wsNoSumryRead),
                            ", APP ID - ", NumericDisplay.unsigned(wsCurrAppId.longValueExact(), 11)));
                }
            } else {
                display(Display.line("CHKP FAILED: DIBSTAT - ", dibstat, ", REC COUNT - ", counter(wsNoSumryRead),
                        ", APP ID - ", NumericDisplay.unsigned(wsCurrAppId.longValueExact(), 11)));
                return abend9999();
            }
            return null;
        }

        /** 9999-ABEND, {@code CBPAUP0C.cbl:377-383}: MOVE 16 TO RETURN-CODE, GOBACK. */
        private int abend9999() {
            display("CBPAUP0C ABENDING ...");
            return 16;
        }

        private boolean debugOn() {
            return pDebugFlag.equals("Y");                                          // 88 DEBUG-ON VALUE 'Y'
        }

        /** A field of PENDING-AUTH-SUMMARY; data that is not a number of its picture stops the step, as a data exception would. */
        private BigDecimal summary(RecordLayout.Element e) {
            return CODEC.decode(e.type(), field(pendingAuthSummary, e)).orThrow();
        }

        /** A SUBTRACT into a field of PENDING-AUTH-SUMMARY, stored as its picture holds it (no ON SIZE ERROR). */
        private void setSummary(RecordLayout.Element e, BigDecimal value) {
            byte[] bytes = CODEC.encode(e.type(), Store.move(value, e.type(), PROFILE));
            System.arraycopy(bytes, 0, pendingAuthSummary, e.offset(), e.length());
        }

        /** A field of PENDING-AUTH-DETAILS, as {@link #summary}. */
        private BigDecimal details(RecordLayout.Element e) {
            return CODEC.decode(e.type(), field(pendingAuthDetails, e)).orThrow();
        }

        /** PA-ACCT-ID PIC S9(11) COMP-3 as DISPLAY shows it. */
        private Display.Numeric accountId() {
            return Display.numeric(summary(PA_ACCT_ID), "S9(11)", Usage.COMP_3);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    /** A PIC S9(8) COMP counter as DISPLAY shows it (the shared form of the reference runtime, decision SMT4). */
    private static Display.Numeric counter(long value) {
        return Display.numeric(value, "S9(8)", Usage.COMP);
    }

    /** ADD 1 TO a counter of that picture, no ON SIZE ERROR: the digits that do not fit are lost. */
    private static long add1(long value, FieldType type) {
        return Store.move(BigDecimal.valueOf(value + 1), type, CompilerProfile.PROVISIONAL).longValueExact();
    }

    private static byte[] field(byte[] record, RecordLayout.Element e) {
        return Arrays.copyOfRange(record, e.offset(), e.offset() + e.length());
    }
}
