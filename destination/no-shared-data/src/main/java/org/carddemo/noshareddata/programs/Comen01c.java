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
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * COMEN01C, the main menu for the regular users of CardDemo ({@code legacy/app/cbl/COMEN01C.cbl}), transaction CM00,
 * map COMEN1A of map set COMEN01. One task of the pseudo-conversation: paragraphs and working-storage names are those
 * of the source.
 *
 * <p>The copybooks of the source: COCOM01Y is {@link CardDemoCommarea}; COMEN02Y is {@link #CDEMO_MENU_OPT} (only this
 * program copies it); COMEN01 is the {@link SymbolicMap} of COMEN1A; COTTL01Y is {@link CcdaScreenTitle}; CSDAT01Y is
 * {@link WsDateTime}; CSMSG01Y is {@link CcdaCommonMessages}; DFHAID is {@link org.carddemo.sharedcore.program.Aid};
 * DFHBMSCA is {@link Dfhbmsca}. <b>Excluded</b>: CSUSR01Y (SEC-USER-DATA) and WS-USRSEC-FILE ({@code COMEN01C.cbl:39},
 * {@code :58}) are declared and never referenced by the procedure division (the only use of SEC-USR-TYPE is commented
 * out, {@code :182}), so nothing of them is translated.
 */
public final class Comen01c implements OnlineProgram {

    /** One entry of CDEMO-MENU-OPT (COMEN02Y.cpy:94-98): option number, name, program, user type. */
    record MenuOpt(String num, String name, String pgmname, String usrtype) {
    }

    /** CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11 (COMEN02Y.cpy:21), as its two characters of storage. */
    static final String CDEMO_MENU_OPT_COUNT_X = "11";

    /** CDEMO-MENU-OPT-COUNT as a number. */
    static final int CDEMO_MENU_OPT_COUNT = Integer.parseInt(CDEMO_MENU_OPT_COUNT_X);

    /**
     * CDEMO-MENU-OPTIONS-DATA (COMEN02Y.cpy:23-90), read through the REDEFINES CDEMO-MENU-OPTIONS. The REDEFINES declares
     * OCCURS 12 (COMEN02Y.cpy:94); the data gives eleven entries, and nothing gives a twelfth.
     */
    static final List<MenuOpt> CDEMO_MENU_OPT = List.of(
            new MenuOpt("01", "Account View                       ", "COACTVWC", "U"),   // COMEN02Y.cpy:25-29
            new MenuOpt("02", "Account Update                     ", "COACTUPC", "U"),   // :31-35
            new MenuOpt("03", "Credit Card List                   ", "COCRDLIC", "U"),   // :37-41
            new MenuOpt("04", "Credit Card View                   ", "COCRDSLC", "U"),   // :43-47
            new MenuOpt("05", "Credit Card Update                 ", "COCRDUPC", "U"),   // :49-53
            new MenuOpt("06", "Transaction List                   ", "COTRN00C", "U"),   // :55-59
            new MenuOpt("07", "Transaction View                   ", "COTRN01C", "U"),   // :61-65
            new MenuOpt("08", "Transaction Add                    ", "COTRN02C", "U"),   // :67-72 (the Admin Only name is commented out)
            new MenuOpt("09", "Transaction Reports                ", "CORPT00C", "U"),   // :74-78
            new MenuOpt("10", "Bill Payment                       ", "COBIL00C", "U"),   // :80-84
            new MenuOpt("11", "Pending Authorization View         ", "COPAUS0C", "U")); // :86-90

    /**
     * CDEMO-MENU-OPT-USRTYPE(WS-OPTION) as COMEN01C.cbl:137 reads it, after an invalid option too (the IF of :136 is not
     * guarded by the error flag). Occurrences 1 to 11 are the data. Occurrence 0 is outside the table but inside the
     * storage of CARDDEMO-MAIN-MENU-OPTIONS: an occurrence is 46 bytes (2+35+8+1, COMEN02Y.cpy:95-98) starting at offset
     * 2 (after CDEMO-MENU-OPT-COUNT), so the USRTYPE byte of occurrence 0 is at offset 2 - 46 + 45 = 1, the second
     * character of CDEMO-MENU-OPT-COUNT. Any other subscript (12 to 99, or a WS-OPTION that is not numeric) reads storage
     * that no VALUE of the source defines; without subscript checking it does not fail, and it is taken as not 'A'
     * (see the decisions of the pull request).
     */
    static String cdemoMenuOptUsrtype(String wsOption) {
        if (!isNumeric(wsOption)) {
            return " ";
        }
        int i = Integer.parseInt(wsOption);
        if (i == 0) {
            return CDEMO_MENU_OPT_COUNT_X.substring(1, 2);
        }
        return i <= CDEMO_MENU_OPT.size() ? CDEMO_MENU_OPT.get(i - 1).usrtype() : " ";
    }

    static boolean isNumeric(String digits) {
        return digits.chars().allMatch(c -> c >= '0' && c <= '9');
    }

    @Override
    public String name() {
        return "COMEN01C";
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

    /** The working storage of one task (COMEN01C.cbl:35-61) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COMEN01C.cbl:35-48
        static final String WS_PGMNAME = "COMEN01C";
        static final String WS_TRANID = "CM00";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        static final FieldType WS_OPTION_X_TYPE = FieldType.alphanumeric(2, true);     // PIC X(02) JUST RIGHT
        String wsOptionX = Text.lowValues(2);
        String wsOption = "00";                                                        // PIC 9(02) VALUE 0
        int wsIdx;
        String wsMenuOptTxt = Text.spaces(40);

        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                // COPY COCOM01Y
        final SymbolicMap comen1a = SymbolicMap.of("COMEN1A");                       // COPY COMEN01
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

        // ------------------------------------------------------------ MAIN-PARA, COMEN01C.cbl:75-110
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            comen1a.move("ERRMSG", "");                             //                ERRMSGO OF COMEN1AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, "COSGN00C");
                returnToSignonScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());    // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER);
                    comen1a.lowValues();                            // MOVE LOW-VALUES TO COMEN1AO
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

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COMEN01C.cbl:115-191
        void processEnterKey() {
            // PERFORM VARYING WS-IDX FROM LENGTH OF OPTIONI BY -1
            //         UNTIL OPTIONI(WS-IDX:1) NOT = SPACES OR WS-IDX = 1 (test before each iteration)
            String optioni = comen1a.get("OPTION");
            wsIdx = optioni.length();
            while (!(optioni.charAt(wsIdx - 1) != ' ' || wsIdx == 1)) {
                wsIdx--;
            }
            wsOptionX = Text.move(optioni.substring(0, wsIdx), WS_OPTION_X_TYPE);   // MOVE OPTIONI(1:WS-IDX) TO WS-OPTION-X
            wsOptionX = wsOptionX.replace(' ', '0');                // INSPECT WS-OPTION-X REPLACING ALL ' ' BY '0'
            // MOVE WS-OPTION-X TO WS-OPTION: an alphanumeric sender moves as an unsigned integer of its own length; two
            // characters into PIC 9(02) are copied as they are, digits or not (the IS NUMERIC test below sees them)
            wsOption = wsOptionX;
            comen1a.move("OPTION", wsOption);                       // MOVE WS-OPTION TO OPTIONO OF COMEN1AO

            if (!isNumeric(wsOption)
                    || Integer.parseInt(wsOption) > CDEMO_MENU_OPT_COUNT
                    || Integer.parseInt(wsOption) == 0) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Please enter a valid option number...", 80);
                sendMenuScreen();
            }

            // IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A': evaluated after an invalid option too
            if (carddemoCommarea.is(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER)
                    && cdemoMenuOptUsrtype(wsOption).equals("A")) {
                wsErrFlg = "Y";                                     // SET ERR-FLG-ON TO TRUE
                wsMessage = Text.spaces(80);
                wsMessage = Text.move("No access - Admin Only option... ", 80);
                sendMenuScreen();
            }

            if (!errFlgOn()) {
                MenuOpt opt = CDEMO_MENU_OPT.get(Integer.parseInt(wsOption) - 1);
                if (opt.pgmname().equals("COPAUS0C")) {
                    // EXEC CICS INQUIRE PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) NOHANDLE
                    if (inquireProgram(opt.pgmname()) == Dfhresp.NORMAL) {      // IF EIBRESP = DFHRESP(NORMAL)
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
                        carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);   // MOVE ZEROS
                        // EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) COMMAREA(CARDDEMO-COMMAREA)
                        xctl(opt.pgmname(), true);
                    } else {
                        wsMessage = Text.spaces(80);
                        comen1a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                        // STRING 'This option ' DELIMITED BY SIZE CDEMO-MENU-OPT-NAME(WS-OPTION) DELIMITED BY '  '
                        //        ' is not installed...' DELIMITED BY SIZE INTO WS-MESSAGE (COMEN01C.cbl:163-167)
                        wsMessage = StringStatement.string().delimitedBySize("This option ").delimitedBy("  ", opt.name())
                                .delimitedBySize(" is not installed...").into(wsMessage);
                    }
                } else if (opt.pgmname().substring(0, 5).equals("DUMMY")) {
                    wsMessage = Text.spaces(80);
                    comen1a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
                    // STRING 'This option ' DELIMITED BY SIZE CDEMO-MENU-OPT-NAME(WS-OPTION) DELIMITED BY SPACE
                    //        'is coming soon ...' DELIMITED BY SIZE INTO WS-MESSAGE (COMEN01C.cbl:172-176)
                    wsMessage = StringStatement.string().delimitedBySize("This option ").delimitedBySpace(opt.name())
                            .delimitedBySize("is coming soon ...").into(wsMessage);
                } else {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);   // moved twice, :179-180
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);   // MOVE ZEROS
                    // EXEC CICS XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) COMMAREA(CARDDEMO-COMMAREA)
                    xctl(opt.pgmname(), true);
                }

                sendMenuScreen();
            }
        }

        /**
         * EXEC CICS INQUIRE PROGRAM(...) NOHANDLE (COMEN01C.cbl:148-151): the EIBRESP it leaves. A forced answer is that
         * answer; otherwise the region answers NORMAL when the program is installed, that is when the destination has
         * an implementation of it, and PGMIDERR when it has none.
         */
        private int inquireProgram(String program) {
            Optional<Responses.Forced> forced = task.responses().at("INQUIRE", program);
            if (forced.isPresent()) {
                return Cics.resp(forced.get());
            }
            return Programs.online(program.strip()).isPresent() ? Dfhresp.NORMAL : Dfhresp.PGMIDERR;
        }

        // ------------------------------------------------------------ RETURN-TO-SIGNON-SCREEN, COMEN01C.cbl:196-203
        void returnToSignonScreen() {
            String to = carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM);
            if (Text.isLowValues(to) || Text.isSpaces(to)) {        // IF CDEMO-TO-PROGRAM = LOW-VALUES OR SPACES
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
            }
            // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM): no COMMAREA
            xctl(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM), false);
        }

        /**
         * EXEC CICS XCTL. The source handles no condition of XCTL (no HANDLE CONDITION, no RESP, no NOHANDLE) and no test
         * forces one: such an answer (CICS would take its default action) is refused. A normal answer transfers control.
         */
        private void xctl(String program, boolean withCommarea) {
            Optional<Responses.Forced> forced = task.responses().at("XCTL", program);
            if (forced.isPresent() && Cics.resp(forced.get()) != Dfhresp.NORMAL) {
                throw new IllegalStateException("XCTL " + program + " answered " + forced.get().response()
                        + ": COMEN01C handles no condition of XCTL; the CICS default action is not modelled");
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

        // ------------------------------------------------------------ SEND-MENU-SCREEN, COMEN01C.cbl:208-220
        void sendMenuScreen() {
            populateHeaderInfo();
            buildMenuOptions();
            comen1a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COMEN1AO
            // EXEC CICS SEND MAP('COMEN1A') MAPSET('COMEN01') FROM(COMEN1AO) ERASE
            sends.add(comen1a.send("ERASE"));
        }

        // ------------------------------------------------------------ RECEIVE-MENU-SCREEN, COMEN01C.cbl:225-233
        void receiveMenuScreen() {
            // EXEC CICS RECEIVE MAP('COMEN1A') MAPSET('COMEN01') INTO(COMEN1AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COMEN1A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                comen1a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map
                wsRespCd = Cics.resp(forced.get());
            }
            // what a test states the area holds after the command (detail "fields", as in the scenarios of COADM01C)
            comen1a.setInput(Cics.area(forced, "fields"));
            wsReasCd = Cics.resp2(forced);
            // WS-RESP-CD and WS-REAS-CD are not tested afterwards by the source
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COMEN01C.cbl:238-257
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            comen1a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            comen1a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            comen1a.move("TRNNAME", WS_TRANID);
            comen1a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            comen1a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            comen1a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ BUILD-MENU-OPTIONS, COMEN01C.cbl:262-303
        void buildMenuOptions() {
            for (wsIdx = 1; wsIdx <= CDEMO_MENU_OPT_COUNT; wsIdx++) {
                MenuOpt opt = CDEMO_MENU_OPT.get(wsIdx - 1);
                wsMenuOptTxt = Text.spaces(40);
                // STRING CDEMO-MENU-OPT-NUM '. ' CDEMO-MENU-OPT-NAME DELIMITED BY SIZE INTO WS-MENU-OPT-TXT
                wsMenuOptTxt = StringStatement.string().delimitedBySize(opt.num(), ". ", opt.name()).into(wsMenuOptTxt);
                // EVALUATE WS-IDX WHEN 1 ... WHEN 12: OPTN001O to OPTN012O; WHEN OTHER CONTINUE
                if (wsIdx <= 12) {
                    comen1a.move(String.format("OPTN%03d", wsIdx), wsMenuOptTxt);
                }
            }
        }
    }
}
