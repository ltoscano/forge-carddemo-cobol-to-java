package org.carddemo.transactions.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcWorkArea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhbmsca;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.online.SymbolicMap;
import org.carddemo.sharedcore.online.WsDateTime;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.subprogram.Csutldtc;

/**
 * CORPT00C, the "transaction reports" screen of CardDemo ({@code legacy/app/cbl/CORPT00C.cbl}), transaction CR00, map
 * CORPT0A of map set CORPT00: it asks for a monthly, yearly or custom report and submits the report job TRNRPT00 by
 * writing its JCL, one 80-character record at a time, to the transient-data queue JOBS (decisions I1, I9). One task of
 * the pseudo-conversation: paragraphs and working-storage names are those of the source.
 *
 * <p>Copybooks: COCOM01Y is {@link CardDemoCommarea}; CORPT00 is the {@link SymbolicMap} CORPT0A; COTTL01Y is
 * {@link CcdaScreenTitle}; CSDAT01Y is {@link WsDateTime}; CSMSG01Y is {@link CcdaCommonMessages}; DFHAID and DFHBMSCA
 * are {@link org.carddemo.sharedcore.program.Aid} and {@link Dfhbmsca}. CVTRA05Y (TRAN-RECORD, {@code :146}) is copied
 * but no statement of the program names any of its fields: it has no counterpart here.
 *
 * <p>Oddities of the source kept as they are: SEND-TRNRPT-SCREEN ends with GO TO RETURN-TO-CICS ({@code :580}), so the
 * first SEND of a task ends it and every later check is never reached; a non-blank MONTHLY wins over YEARLY and CUSTOM,
 * and the custom dates are submitted without comparing them; a helper answer with message 2513 is ignored
 * ({@code :399}, {@code :419}); the date components are normalised by NUMVAL-C before they are checked
 * ({@code :305-327}), so the IS NOT NUMERIC tests can never be true.
 */
public final class Corpt00c implements OnlineProgram {

    private static final CompilerProfile PROFILE = CompilerProfile.PROVISIONAL;
    private static final FieldType WS_NUM_99 = FieldType.of("99", Usage.DISPLAY);       // CORPT00C.cbl:74
    private static final FieldType WS_NUM_9999 = FieldType.of("9999", Usage.DISPLAY);   // :75

    /** JOB-DATA-1, CORPT00C.cbl:82-125: the JCL of the report job; the dates are placed by {@link Run#jobLines}. */
    private static final String JOB_CARD = "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,";

    @Override
    public String name() {
        return "CORPT00C";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.mainPara();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.copyOf(run.messages), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (CORPT00C.cbl:36-149) and what the task sends and writes. */
    private static final class Run {
        // WS-VARIABLES, CORPT00C.cbl:36-79
        static final String WS_PGMNAME = "CORPT00C";
        static final String WS_TRANID = "CR00";
        static final String WS_DATE_FORMAT = "YYYY-MM-DD";
        static final String JOBS = "JOBS";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        String wsTransactEof = "N";
        String wsSendEraseFlg = "Y";
        String wsEndLoop = "N";
        int wsRespCd;
        int wsReasCd;
        int wsIdx;
        String wsReportName = Text.spaces(10);
        // WS-START-DATE and WS-END-DATE, CORPT00C.cbl:60-71: YYYY '-' MM '-' DD, the FILLERs hold '-'
        String wsStartDateYyyy = Text.spaces(4);
        String wsStartDateMm = Text.spaces(2);
        String wsStartDateDd = Text.spaces(2);
        String wsEndDateYyyy = Text.spaces(4);
        String wsEndDateMm = Text.spaces(2);
        String wsEndDateDd = Text.spaces(2);
        String jclRecord = Text.spaces(80);
        // the dates placed in JOB-DATA-1, CORPT00C.cbl:106, 111, 118, 120
        String parmStartDate1 = Text.spaces(10);
        String parmEndDate1 = Text.spaces(10);
        String parmStartDate2 = Text.spaces(10);
        String parmEndDate2 = Text.spaces(10);
        // CSUTLDTC-PARM, CORPT00C.cbl:129-136 (no VALUE)
        String csutldtcDate = Text.lowValues(10);
        String csutldtcDateFormat = Text.lowValues(10);
        String csutldtcResult = Text.lowValues(80);

        final Commarea carddemoCommarea = CardDemoCommarea.LAYOUT.newArea();               // COPY COCOM01Y
        final SymbolicMap corpt0a = SymbolicMap.of("CORPT0A");                             // COPY CORPT00
        final WsDateTime wsDateTime = new WsDateTime();                                    // COPY CSDAT01Y
        /** The subprogram CSUTLDTC, loaded once for the run unit of the task. */
        final Csutldtc csutldtc = new Csutldtc();

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        final List<Reply.Message> messages = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        String wsStartDate() {
            return wsStartDateYyyy + "-" + wsStartDateMm + "-" + wsStartDateDd;
        }

        String wsEndDate() {
            return wsEndDateYyyy + "-" + wsEndDateMm + "-" + wsEndDateDd;
        }

        // ------------------------------------------------------------ MAIN-PARA, CORPT00C.cbl:163-202
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsTransactEof = "N";                                    // SET TRANSACT-NOT-EOF TO TRUE
            wsSendEraseFlg = "Y";                                   // SET SEND-ERASE-YES TO TRUE

            wsMessage = Text.spaces(80);                            // MOVE SPACES TO WS-MESSAGE
            corpt0a.move("ERRMSG", "");                             //                ERRMSGO OF CORPT0AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    corpt0a.lowValues();                            // MOVE LOW-VALUES TO CORPT0AO
                    corpt0a.setLength("MONTHLY", -1);               // MOVE -1 TO MONTHLYL OF CORPT0AI
                    sendTrnrptScreen();
                } else {
                    receiveTrnrptScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COMEN01C");
                            returnToPrevScreen();
                        }
                        default -> {
                            wsErrFlg = "Y";
                            corpt0a.setLength("MONTHLY", -1);
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendTrnrptScreen();
                        }
                    }
                }
            }

            returnToCics();                                         // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA
        }

        /** EIBAID; a task started without a key matches no WHEN but OTHER. */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, CORPT00C.cbl:208-456
        void processEnterKey() {
            Display.display("PROCESS ENTER KEY");

            if (notEmpty(corpt0a.get("MONTHLY"))) {
                wsReportName = Text.move("Monthly", 10);
                wsDateTime.moveCurrentDate(task.clock());           // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

                wsStartDateYyyy = wsDateTime.get("WS-CURDATE-YEAR");
                wsStartDateMm = wsDateTime.get("WS-CURDATE-MONTH");
                wsStartDateDd = "01";
                parmStartDate1 = wsStartDate();
                parmStartDate2 = wsStartDate();

                wsDateTime.move("WS-CURDATE-DAY", "1");             // MOVE 1 TO WS-CURDATE-DAY
                addOne("WS-CURDATE-MONTH");                         // ADD 1 TO WS-CURDATE-MONTH
                if (Integer.parseInt(wsDateTime.get("WS-CURDATE-MONTH")) > 12) {
                    addOne("WS-CURDATE-YEAR");
                    wsDateTime.move("WS-CURDATE-MONTH", "1");
                }
                // COMPUTE WS-CURDATE-N = FUNCTION DATE-OF-INTEGER(FUNCTION INTEGER-OF-DATE(WS-CURDATE-N) - 1)
                int wsCurdateN = Functions.dateOfInteger(
                        Functions.integerOfDate(Integer.parseInt(wsDateTime.get("WS-CURDATE-N"))) - 1);
                moveWsCurdateN(wsCurdateN);

                wsEndDateYyyy = wsDateTime.get("WS-CURDATE-YEAR");
                wsEndDateMm = wsDateTime.get("WS-CURDATE-MONTH");
                wsEndDateDd = wsDateTime.get("WS-CURDATE-DAY");
                parmEndDate1 = wsEndDate();
                parmEndDate2 = wsEndDate();

                submitJobToIntrdr();
            } else if (notEmpty(corpt0a.get("YEARLY"))) {
                wsReportName = Text.move("Yearly", 10);
                wsDateTime.moveCurrentDate(task.clock());

                wsStartDateYyyy = wsDateTime.get("WS-CURDATE-YEAR");
                wsEndDateYyyy = wsDateTime.get("WS-CURDATE-YEAR");
                wsStartDateMm = "01";
                wsStartDateDd = "01";
                parmStartDate1 = wsStartDate();
                parmStartDate2 = wsStartDate();

                wsEndDateMm = "12";
                wsEndDateDd = "31";
                parmEndDate1 = wsEndDate();
                parmEndDate2 = wsEndDate();

                submitJobToIntrdr();
            } else if (notEmpty(corpt0a.get("CUSTOM"))) {
                processCustom();
            } else {
                wsMessage = Text.move("Select a report type to print report...", 80);
                wsErrFlg = "Y";
                corpt0a.setLength("MONTHLY", -1);
                sendTrnrptScreen();
            }

            if (!errFlgOn()) {
                initializeAllFields();
                corpt0a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);   // MOVE DFHGREEN TO ERRMSGC
                // STRING WS-REPORT-NAME DELIMITED BY SPACE ' report submitted for printing ...' DELIMITED BY SIZE
                wsMessage = StringStatement.string()
                        .delimitedBySpace(wsReportName)
                        .delimitedBySize(" report submitted for printing ...")
                        .into(wsMessage);
                corpt0a.setLength("MONTHLY", -1);
                sendTrnrptScreen();
            }
        }

        /** WHEN CUSTOMI OF CORPT0AI NOT = SPACES AND LOW-VALUES, CORPT00C.cbl:256-436. */
        private void processCustom() {
            // the first empty component is reported; SEND-TRNRPT-SCREEN ends the task (CORPT00C.cbl:258-303)
            if (empty(corpt0a.get("SDTMM"))) {
                fieldError("Start Date - Month can NOT be empty...", "SDTMM");
            } else if (empty(corpt0a.get("SDTDD"))) {
                fieldError("Start Date - Day can NOT be empty...", "SDTDD");
            } else if (empty(corpt0a.get("SDTYYYY"))) {
                fieldError("Start Date - Year can NOT be empty...", "SDTYYYY");
            } else if (empty(corpt0a.get("EDTMM"))) {
                fieldError("End Date - Month can NOT be empty...", "EDTMM");
            } else if (empty(corpt0a.get("EDTDD"))) {
                fieldError("End Date - Day can NOT be empty...", "EDTDD");
            } else if (empty(corpt0a.get("EDTYYYY"))) {
                fieldError("End Date - Year can NOT be empty...", "EDTYYYY");
            }

            // COMPUTE WS-NUM-99 = FUNCTION NUMVAL-C(...), MOVE WS-NUM-99 TO ... (CORPT00C.cbl:305-327)
            corpt0a.move("SDTMM", numvalC(corpt0a.get("SDTMM"), WS_NUM_99));
            corpt0a.move("SDTDD", numvalC(corpt0a.get("SDTDD"), WS_NUM_99));
            corpt0a.move("SDTYYYY", numvalC(corpt0a.get("SDTYYYY"), WS_NUM_9999));
            corpt0a.move("EDTMM", numvalC(corpt0a.get("EDTMM"), WS_NUM_99));
            corpt0a.move("EDTDD", numvalC(corpt0a.get("EDTDD"), WS_NUM_99));
            corpt0a.move("EDTYYYY", numvalC(corpt0a.get("EDTYYYY"), WS_NUM_9999));

            // CORPT00C.cbl:329-379: an alphanumeric comparison with '12' and '31'
            if (!CcWorkArea.isNumeric(corpt0a.get("SDTMM")) || greaterThan(corpt0a.get("SDTMM"), "12")) {
                fieldError("Start Date - Not a valid Month...", "SDTMM");
            }
            if (!CcWorkArea.isNumeric(corpt0a.get("SDTDD")) || greaterThan(corpt0a.get("SDTDD"), "31")) {
                fieldError("Start Date - Not a valid Day...", "SDTDD");
            }
            if (!CcWorkArea.isNumeric(corpt0a.get("SDTYYYY"))) {
                fieldError("Start Date - Not a valid Year...", "SDTYYYY");
            }
            if (!CcWorkArea.isNumeric(corpt0a.get("EDTMM")) || greaterThan(corpt0a.get("EDTMM"), "12")) {
                fieldError("End Date - Not a valid Month...", "EDTMM");
            }
            if (!CcWorkArea.isNumeric(corpt0a.get("EDTDD")) || greaterThan(corpt0a.get("EDTDD"), "31")) {
                fieldError("End Date - Not a valid Day...", "EDTDD");
            }
            if (!CcWorkArea.isNumeric(corpt0a.get("EDTYYYY"))) {
                fieldError("End Date - Not a valid Year...", "EDTYYYY");
            }

            wsStartDateYyyy = Text.move(corpt0a.get("SDTYYYY"), 4);
            wsStartDateMm = Text.move(corpt0a.get("SDTMM"), 2);
            wsStartDateDd = Text.move(corpt0a.get("SDTDD"), 2);
            wsEndDateYyyy = Text.move(corpt0a.get("EDTYYYY"), 4);
            wsEndDateMm = Text.move(corpt0a.get("EDTMM"), 2);
            wsEndDateDd = Text.move(corpt0a.get("EDTDD"), 2);

            csutldtcDate = wsStartDate();                           // MOVE WS-START-DATE TO CSUTLDTC-DATE
            csutldtcDateFormat = WS_DATE_FORMAT;
            csutldtcResult = Text.spaces(80);
            callCsutldtc();
            if (!csutldtcResultSevCd().equals("0000")) {
                if (!csutldtcResultMsgNum().equals("2513")) {
                    wsMessage = Text.move("Start Date - Not a valid date...", 80);
                    wsErrFlg = "Y";
                    corpt0a.setLength("SDTMM", -1);
                    sendTrnrptScreen();
                }
            }

            csutldtcDate = wsEndDate();                             // MOVE WS-END-DATE TO CSUTLDTC-DATE
            csutldtcDateFormat = WS_DATE_FORMAT;
            csutldtcResult = Text.spaces(80);
            callCsutldtc();
            if (!csutldtcResultSevCd().equals("0000")) {
                if (!csutldtcResultMsgNum().equals("2513")) {
                    wsMessage = Text.move("End Date - Not a valid date...", 80);
                    wsErrFlg = "Y";
                    corpt0a.setLength("EDTMM", -1);
                    sendTrnrptScreen();
                }
            }

            parmStartDate1 = wsStartDate();
            parmStartDate2 = wsStartDate();
            parmEndDate1 = wsEndDate();
            parmEndDate2 = wsEndDate();
            wsReportName = Text.move("Custom", 10);
            if (!errFlgOn()) {
                submitJobToIntrdr();
            }
        }

        private void fieldError(String message, String field) {
            wsMessage = Text.move(message, 80);
            wsErrFlg = "Y";
            corpt0a.setLength(field, -1);
            sendTrnrptScreen();
        }

        /**
         * COMPUTE WS-NUM-99 (or WS-NUM-9999) = FUNCTION NUMVAL-C(field), then MOVE of that unsigned DISPLAY number to the
         * PIC X field of the map: its digits. The value is stored as COMPUTE without ROUNDED stores it (decimals and
         * high-order digits dropped, sign dropped); NUMVAL-C on text that is not a number reads as decision SA2 says.
         */
        private static String numvalC(String field, FieldType target) {
            BigDecimal stored = Store.move(Functions.numvalC(field), target, PROFILE);
            int digits = target.picture().digits();
            return String.format("%0" + digits + "d", stored.abs().intValueExact());
        }

        /** ADD 1 TO a PIC 9 field of CSDAT01Y, without ON SIZE ERROR: the high-order digit that does not fit is lost. */
        private void addOne(String field) {
            wsDateTime.move(field, Integer.toString(Integer.parseInt(wsDateTime.get(field)) + 1));
        }

        /** A value stored in WS-CURDATE-N, PIC 9(08) REDEFINES WS-CURDATE (CSDAT01Y): YEAR, MONTH and DAY. */
        private void moveWsCurdateN(int yyyymmdd) {
            String n = String.format("%08d", yyyymmdd);
            wsDateTime.move("WS-CURDATE-YEAR", n.substring(0, 4));
            wsDateTime.move("WS-CURDATE-MONTH", n.substring(4, 6));
            wsDateTime.move("WS-CURDATE-DAY", n.substring(6, 8));
        }

        private String csutldtcResultSevCd() {
            return csutldtcResult.substring(0, 4);                  // CSUTLDTC-RESULT-SEV-CD, CORPT00C.cbl:133
        }

        private String csutldtcResultMsgNum() {
            return csutldtcResult.substring(15, 19);                // CSUTLDTC-RESULT-MSG-NUM, after FILLER X(11), :135
        }

        /**
         * CALL 'CSUTLDTC' USING CSUTLDTC-DATE CSUTLDTC-DATE-FORMAT CSUTLDTC-RESULT (CORPT00C.cbl:392-394, 412-414),
         * announced to the test hook as CALL CSUTLDTC before it takes effect (decision PC1). A forced answer of severity
         * 0 ({@code 0000}) is performed; any other is not. Either way the detail of a forced answer replaces what the
         * program reads back: CSUTLDTC-RESULT-SEV-CD (else the forced answer itself) and CSUTLDTC-RESULT-MSG-NUM.
         */
        private void callCsutldtc() {
            Optional<Responses.Forced> forced = task.responses().at("CALL", "CSUTLDTC");
            if (forced.isEmpty() || forced.get().response().strip().matches("0+")) {
                Map<String, String> using = new LinkedHashMap<>();
                using.put("LS-DATE", csutldtcDate);
                using.put("LS-DATE-FORMAT", csutldtcDateFormat);
                using.put("LS-RESULT", csutldtcResult);
                Task call = new Task(task.transactionId(), Optional.of(using), new Task.Called(), task.clock(), task.database(),
                        task.files(), task.unitOfWork(), task.responses(), Map.of());
                Map<String, String> back = csutldtc.handle(call).commarea();
                csutldtcDate = Text.move(back.getOrDefault("LS-DATE", csutldtcDate), 10);
                csutldtcDateFormat = Text.move(back.getOrDefault("LS-DATE-FORMAT", csutldtcDateFormat), 10);
                csutldtcResult = Text.move(back.getOrDefault("LS-RESULT", csutldtcResult), 80);
            }
            if (forced.isPresent()) {
                Map<String, String> detail = forced.get().detail();
                String sevCd = detail.getOrDefault("CSUTLDTC-RESULT-SEV-CD", forced.get().response().strip());
                String msgNum = detail.getOrDefault("CSUTLDTC-RESULT-MSG-NUM", csutldtcResultMsgNum());
                csutldtcResult = Text.move(sevCd, 4) + csutldtcResult.substring(4, 15) + Text.move(msgNum, 4)
                        + csutldtcResult.substring(19);
            }
        }

        // ------------------------------------------------------------ SUBMIT-JOB-TO-INTRDR, CORPT00C.cbl:462-510
        void submitJobToIntrdr() {
            if (empty(corpt0a.get("CONFIRM"))) {
                wsMessage = StringStatement.string()
                        .delimitedBySize("Please confirm to print the ")
                        .delimitedBySpace(wsReportName)
                        .delimitedBySize(" report...")
                        .into(wsMessage);
                wsErrFlg = "Y";
                corpt0a.setLength("CONFIRM", -1);
                sendTrnrptScreen();
            }

            if (!errFlgOn()) {
                String confirm = corpt0a.get("CONFIRM");
                if (confirm.equals("Y") || confirm.equals("y")) {
                    // CONTINUE
                } else if (confirm.equals("N") || confirm.equals("n")) {
                    initializeAllFields();
                    wsErrFlg = "Y";
                    sendTrnrptScreen();
                } else {
                    wsMessage = StringStatement.string()
                            .delimitedBySize("\"")
                            .delimitedBySpace(confirm)
                            .delimitedBySize("\" is not a valid value to confirm...")
                            .into(wsMessage);
                    wsErrFlg = "Y";
                    corpt0a.setLength("CONFIRM", -1);
                    sendTrnrptScreen();
                }

                wsEndLoop = "N";                                    // SET END-LOOP-NO TO TRUE

                // PERFORM VARYING WS-IDX FROM 1 BY 1 UNTIL WS-IDX > 1000 OR END-LOOP-YES OR ERR-FLG-ON
                List<String> jobLines = jobLines();
                for (wsIdx = 1; !(wsIdx > 1000 || wsEndLoop.equals("Y") || errFlgOn()); wsIdx++) {
                    jclRecord = jobLines.get(wsIdx - 1);            // MOVE JOB-LINES(WS-IDX) TO JCL-RECORD
                    if (jclRecord.equals(Text.move("/*EOF", 80)) || Text.isSpaces(jclRecord) || Text.isLowValues(jclRecord)) {
                        wsEndLoop = "Y";
                    }
                    wirteJobsubTdq();
                }
            }
        }

        /**
         * JOB-LINES of JOB-DATA-2, which REDEFINES JOB-DATA-1 (CORPT00C.cbl:81-127), as it stands now: 17 lines of 80
         * characters, the last {@code /*EOF}. The loop stops at it, so the occurrences beyond JOB-DATA-1 are never read.
         */
        List<String> jobLines() {
            return List.of(
                    Text.move(JOB_CARD, 80),
                    Text.move("// NOTIFY=&SYSUID", 80),
                    Text.move("//*", 80),
                    Text.move("//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')", 80),
                    Text.move("//*", 80),
                    Text.move("//STEP10 EXEC PROC=TRANREPT", 80),
                    Text.move("//*", 80),
                    Text.move("//STEP05R.SYMNAMES DD *", 80),
                    Text.move("TRAN-CARD-NUM,263,16,ZD", 80),
                    Text.move("TRAN-PROC-DT,305,10,CH", 80),
                    Text.move("PARM-START-DATE,C'", 18) + parmStartDate1 + Text.move("'", 52),   // FILLER-1, :103-107
                    Text.move("PARM-END-DATE,C'", 16) + parmEndDate1 + Text.move("'", 54),       // FILLER-2, :108-112
                    Text.move("/*", 80),
                    Text.move("//STEP10R.DATEPARM DD *", 80),
                    parmStartDate2 + " " + parmEndDate2 + Text.spaces(59),                       // FILLER-3, :117-121
                    Text.move("/*", 80),
                    Text.move("/*EOF", 80));
        }

        // ------------------------------------------------------------ WIRTE-JOBSUB-TDQ, CORPT00C.cbl:515-535
        void wirteJobsubTdq() {
            // EXEC CICS WRITEQ TD QUEUE('JOBS') FROM(JCL-RECORD) LENGTH(LENGTH OF JCL-RECORD) RESP RESP2
            Optional<Responses.Forced> forced = task.responses().at("WRITEQ", JOBS);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                messages.add(new Reply.Message(JOBS, jclRecord));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else {
                // DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD, both PIC S9(09) COMP (CORPT00C.cbl:54-55)
                Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                        "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Write TDQ (JOBS)...", 80);
                corpt0a.setLength("MONTHLY", -1);
                sendTrnrptScreen();
            }
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, CORPT00C.cbl:540-551
        void returnToPrevScreen() {
            if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM))) {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
            }
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);      // MOVE ZEROS
            // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                    Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ SEND-TRNRPT-SCREEN, CORPT00C.cbl:556-580
        void sendTrnrptScreen() {
            populateHeaderInfo();
            corpt0a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF CORPT0AO
            if (wsSendEraseFlg.equals("Y")) {
                // EXEC CICS SEND MAP('CORPT0A') MAPSET('CORPT00') FROM(CORPT0AO) ERASE CURSOR
                sends.add(corpt0a.send("ERASE", "CURSOR"));
            } else {
                sends.add(corpt0a.send("CURSOR"));
            }
            returnToCics();                                         // GO TO RETURN-TO-CICS
        }

        // ------------------------------------------------------------ RETURN-TO-CICS, CORPT00C.cbl:585-591
        void returnToCics() {
            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ RECEIVE-TRNRPT-SCREEN, CORPT00C.cbl:596-604
        void receiveTrnrptScreen() {
            // EXEC CICS RECEIVE MAP('CORPT0A') MAPSET('CORPT00') INTO(CORPT0AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "CORPT0A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                corpt0a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map
                wsRespCd = Cics.resp(forced.get());
            }
            // what a test states the area holds after the command, whatever its answer (as in COTRN01C)
            corpt0a.setInput(Cics.area(forced, "CORPT0AI"));
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (CORPT00C.cbl:183-195)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, CORPT00C.cbl:609-628
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            corpt0a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            corpt0a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            corpt0a.move("TRNNAME", WS_TRANID);
            corpt0a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            corpt0a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            corpt0a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, CORPT00C.cbl:633-646
        void initializeAllFields() {
            corpt0a.setLength("MONTHLY", -1);
            // INITIALIZE of PIC X fields: spaces
            for (String field : List.of("MONTHLY", "YEARLY", "CUSTOM", "SDTMM", "SDTDD", "SDTYYYY", "EDTMM", "EDTDD",
                    "EDTYYYY", "CONFIRM")) {
                corpt0a.move(field, "");
            }
            wsMessage = Text.spaces(80);
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        /** {@code field > 'literal'}: an alphanumeric comparison, in the collating sequence of the shared core (S3). */
        private static boolean greaterThan(String field, String literal) {
            return Comparators.characters().compare(field, literal) > 0;
        }

        /** {@code field NOT = SPACES AND LOW-VALUES}: neither all spaces nor all LOW-VALUES. */
        private static boolean notEmpty(String field) {
            return !empty(field);
        }
    }
}
