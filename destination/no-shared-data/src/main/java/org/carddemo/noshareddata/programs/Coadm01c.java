package org.carddemo.noshareddata.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhbmsca;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.online.SymbolicMap;
import org.carddemo.sharedcore.online.WsDateTime;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * COADM01C, the admin menu of CardDemo ({@code legacy/app/cbl/COADM01C.cbl}), transaction CA00, map COADM1A of map set
 * COADM01. One task of the pseudo-conversation: paragraphs and working-storage names are those of the source.
 *
 * <p>The copybooks of the source: COCOM01Y is {@link CardDemoCommarea}; COADM02Y is {@link #CDEMO_ADMIN_OPT} (only this
 * program copies it); COADM01 is the {@link SymbolicMap} of COADM1A; COTTL01Y is {@link CcdaScreenTitle}; CSDAT01Y is
 * {@link WsDateTime}; CSMSG01Y is {@link CcdaCommonMessages}; DFHAID is {@link org.carddemo.sharedcore.program.Aid};
 * DFHBMSCA is {@link Dfhbmsca}. <b>Excluded</b>: CSUSR01Y (SEC-USER-DATA) and WS-USRSEC-FILE ({@code COADM01C.cbl:39},
 * {@code :58}) are declared and never referenced by the procedure division, so nothing of them is translated.
 */
public final class Coadm01c implements OnlineProgram {

    /** One entry of CDEMO-ADMIN-OPT (COADM02Y.cpy:56-59): option number, name, program. */
    record AdminOpt(String num, String name, String pgmname) {
    }

    /** CDEMO-ADMIN-OPT-COUNT PIC 9(02) VALUE 6 (COADM02Y.cpy:22). */
    static final int CDEMO_ADMIN_OPT_COUNT = 6;

    /** CDEMO-ADMIN-OPTIONS-DATA (COADM02Y.cpy:24-53), read through the REDEFINES CDEMO-ADMIN-OPTIONS. */
    static final List<AdminOpt> CDEMO_ADMIN_OPT = List.of(
            new AdminOpt("01", "User List (Security)               ", "COUSR00C"),     // COADM02Y.cpy:26-29
            new AdminOpt("02", "User Add (Security)                ", "COUSR01C"),     // :31-34
            new AdminOpt("03", "User Update (Security)             ", "COUSR02C"),     // :36-39
            new AdminOpt("04", "User Delete (Security)             ", "COUSR03C"),     // :41-44
            new AdminOpt("05", "Transaction Type List/Update (Db2) ", "COTRTLIC"),     // :46-49
            new AdminOpt("06", "Transaction Type Maintenance (Db2) ", "COTRTUPC"));    // :50-53

    @Override
    public String name() {
        return "COADM01C";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.mainPara();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (COADM01C.cbl:34-60) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COADM01C.cbl:34-47
        static final String WS_PGMNAME = "COADM01C";
        static final String WS_TRANID = "CA00";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        static final FieldType WS_OPTION_X_TYPE = FieldType.alphanumeric(2, true);     // PIC X(02) JUST RIGHT
        String wsOptionX = Text.lowValues(2);
        String wsOption = "00";                                                        // PIC 9(02) VALUE 0
        int wsIdx;
        String wsAdminOptTxt = Text.spaces(40);

        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                // COPY COCOM01Y
        final SymbolicMap coadm1a = SymbolicMap.of("COADM1A");                       // COPY COADM01
        final WsDateTime wsDateTime = new WsDateTime();                              // COPY CSDAT01Y

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        // ------------------------------------------------------------ MAIN-PARA, COADM01C.cbl:75-117
        void mainPara() {
            // EXEC CICS HANDLE CONDITION PGMIDERR(PGMIDERR-ERR-PARA): see xctl()
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            coadm1a.move("ERRMSG", "");                             //                ERRMSGO OF COADM1AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, "COSGN00C");
                returnToSignonScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());    // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER);
                    coadm1a.lowValues();                            // MOVE LOW-VALUES TO COADM1AO
                    sendMenuScreen();
                } else {
                    receiveMenuScreen();
                    switch (aid()) {                                // EVALUATE EIBAID
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                            returnToSignonScreen();
                        }
                        default -> {
                            wsErrFlg = "Y";
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendMenuScreen();
                        }
                    }
                }
            }

            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            returnTransid();
        }

        /** EIBAID; a task with a commarea started with no key matches no WHEN but OTHER. */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COADM01C.cbl:119-158
        void processEnterKey() {
            // PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI BY -1
            //         UNTIL OPTIONI(WS-IDX:1) NOT = SPACES OR WS-IDX = 1 (test before each iteration)
            String optioni = coadm1a.get("OPTION");
            wsIdx = optioni.length();
            while (!(optioni.charAt(wsIdx - 1) != ' ' || wsIdx == 1)) {
                wsIdx--;
            }
            wsOptionX = Text.move(optioni.substring(0, wsIdx), WS_OPTION_X_TYPE);   // MOVE OPTIONI(1:WS-IDX) TO WS-OPTION-X
            wsOptionX = wsOptionX.replace(' ', '0');                // INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'
            // MOVE WS-OPTION-X TO WS-OPTION: an alphanumeric sender moves as an unsigned integer of its own length; two
            // characters into PIC 9(02) are copied as they are, digits or not (the IS NUMERIC test below sees them)
            wsOption = wsOptionX;
            coadm1a.move("OPTION", wsOption);                       // MOVE WS-OPTION TO OPTIONO OF COADM1AO

            if (!isNumeric(wsOption)
                    || Integer.parseInt(wsOption) > CDEMO_ADMIN_OPT_COUNT
                    || Integer.parseInt(wsOption) == 0) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Please enter a valid option number...", 80);
                sendMenuScreen();
            }

            if (!errFlgOn()) {
                AdminOpt opt = CDEMO_ADMIN_OPT.get(Integer.parseInt(wsOption) - 1);
                if (!opt.pgmname().substring(0, 5).equals("DUMMY")) {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);   // MOVE ZEROS
                    // EXEC CICS XCTL PROGRAM(CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)) COMMAREA(CARDDEMO-COMMAREA)
                    xctl(opt.pgmname(), true);
                }
                wsMessage = Text.spaces(80);
                coadm1a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
                // STRING 'This option ' 'is not installed ...' DELIMITED BY SIZE INTO WS-MESSAGE
                // (the option name between them is commented out in the source, COADM01C.cbl:153-154)
                wsMessage = StringStatement.string().delimitedBySize("This option ", "is not installed ...").into(wsMessage);
                sendMenuScreen();
            }
        }

        private static boolean isNumeric(String digits) {
            return digits.chars().allMatch(c -> c >= '0' && c <= '9');
        }

        // ------------------------------------------------------------ RETURN-TO-SIGNON-SCREEN, COADM01C.cbl:163-170
        void returnToSignonScreen() {
            String to = carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM);
            if (Text.isLowValues(to) || Text.isSpaces(to)) {        // IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
            }
            // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM): no COMMAREA
            xctl(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM), false);
        }

        /**
         * EXEC CICS XCTL, under the HANDLE CONDITION PGMIDERR of MAIN-PARA (COADM01C.cbl:77-79): PGMIDERR goes to
         * PGMIDERR-ERR-PARA, which ends the task; a normal answer transfers control. The source handles no other
         * condition of XCTL and no test forces one: such an answer (CICS would take its default action) is refused.
         */
        private void xctl(String program, boolean withCommarea) {
            Optional<Responses.Forced> forced = task.responses().at("XCTL", program);
            if (forced.isPresent() && Cics.resp(forced.get()) != Dfhresp.NORMAL) {
                if (Cics.resp(forced.get()) == Dfhresp.PGMIDERR) {
                    pgmiderrErrPara();
                }
                throw new IllegalStateException("XCTL " + program + " answered " + forced.get().response()
                        + ": COADM01C handles only PGMIDERR (COADM01C.cbl:77-79); the CICS default action is not modelled");
            }
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of(program.strip()), Optional.empty());
            transferCommarea = withCommarea ? carddemoCommarea.asMap() : Map.of();
            throw new TaskEnd();
        }

        /** EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA). */
        private void returnTransid() {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ SEND-MENU-SCREEN, COADM01C.cbl:175-187
        void sendMenuScreen() {
            populateHeaderInfo();
            buildMenuOptions();
            coadm1a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COADM1AO
            // EXEC CICS SEND MAP('COADM1A') MAPSET('COADM01') FROM(COADM1AO) ERASE
            sends.add(coadm1a.send("ERASE"));
        }

        // ------------------------------------------------------------ RECEIVE-MENU-SCREEN, COADM01C.cbl:192-200
        void receiveMenuScreen() {
            // EXEC CICS RECEIVE MAP('COADM1A') MAPSET('COADM01') INTO(COADM1AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COADM1A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                coadm1a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map
                wsRespCd = Cics.resp(forced.get());
            }
            // what a test states the area holds after the command (detail "fields", tests/scenarios/COADM01C)
            coadm1a.setInput(Cics.area(forced, "fields"));
            wsReasCd = Cics.resp2(forced);
            // WS-RESP-CD and WS-REAS-CD are not tested afterwards by the source
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COADM01C.cbl:205-227
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            coadm1a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            coadm1a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            coadm1a.move("TRNNAME", WS_TRANID);
            coadm1a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            coadm1a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            coadm1a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ BUILD-MENU-OPTIONS, COADM01C.cbl:229-266
        void buildMenuOptions() {
            for (wsIdx = 1; wsIdx <= CDEMO_ADMIN_OPT_COUNT; wsIdx++) {
                AdminOpt opt = CDEMO_ADMIN_OPT.get(wsIdx - 1);
                wsAdminOptTxt = Text.spaces(40);
                // STRING CDEMO-ADMIN-OPT-NUM '. ' CDEMO-ADMIN-OPT-NAME DELIMITED BY SIZE INTO WS-ADMIN-OPT-TXT
                wsAdminOptTxt = StringStatement.string().delimitedBySize(opt.num(), ". ", opt.name()).into(wsAdminOptTxt);
                // EVALUATE WS-IDX WHEN 1 ... WHEN 10: OPTN001O to OPTN010O; WHEN OTHER CONTINUE
                if (wsIdx <= 10) {
                    coadm1a.move(String.format("OPTN%03d", wsIdx), wsAdminOptTxt);
                }
            }
        }

        // ------------------------------------------------------------ PGMIDERR-ERR-PARA, COADM01C.cbl:270-284
        void pgmiderrErrPara() {
            wsMessage = Text.spaces(80);
            coadm1a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
            // STRING 'This option ' 'is not installed ...' DELIMITED BY SIZE INTO WS-MESSAGE (name commented out, :274-275)
            wsMessage = StringStatement.string().delimitedBySize("This option ", "is not installed ...").into(wsMessage);
            sendMenuScreen();
            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            returnTransid();
        }
    }
}
