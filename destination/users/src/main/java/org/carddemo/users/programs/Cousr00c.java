package org.carddemo.users.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.online.SymbolicMap;
import org.carddemo.sharedcore.online.WsDateTime;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.users.data.SecUserData;
import org.carddemo.users.data.UserSecurityFile;

/**
 * COUSR00C, the "list users" screen of CardDemo ({@code legacy/app/cbl/COUSR00C.cbl}), transaction CU00, map COUSR0A of
 * map set COUSR00. One task of the pseudo-conversation: it browses USRSEC ten records at a time (STARTBR, READNEXT or
 * READPREV, ENDBR within the task), keeps the first and last key of the page in the commarea, and passes a selected user
 * to COUSR02C (U) or COUSR03C (D). Paragraphs and working-storage names are those of the source.
 *
 * <p>The ten numbered rows of the map, written out one WHEN per row in the source (PROCESS-ENTER-KEY,
 * POPULATE-USER-DATA, INITIALIZE-USER-DATA), are reached here by building the field name from the row number.
 */
public final class Cousr00c implements OnlineProgram {

    /**
     * CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CU00-INFO
     * ({@code COUSR00C.cbl:66-75}).
     */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CU00-USRID-FIRST", 8),                 // COUSR00C.cbl:68
            Commarea.Field.alphanumeric("CDEMO-CU00-USRID-LAST", 8),                  // :69
            Commarea.Field.of("CDEMO-CU00-PAGE-NUM", "9(08)", Usage.DISPLAY),         // :70
            Commarea.Field.alphanumeric("CDEMO-CU00-NEXT-PAGE-FLG", 1).withValue("N"), // :71-73
            Commarea.Field.alphanumeric("CDEMO-CU00-USR-SEL-FLG", 1),                 // :74
            Commarea.Field.alphanumeric("CDEMO-CU00-USR-SELECTED", 8));               // :75

    static final String CDEMO_CU00_USRID_FIRST = "CDEMO-CU00-USRID-FIRST";
    static final String CDEMO_CU00_USRID_LAST = "CDEMO-CU00-USRID-LAST";
    static final String CDEMO_CU00_PAGE_NUM = "CDEMO-CU00-PAGE-NUM";
    static final String CDEMO_CU00_NEXT_PAGE_FLG = "CDEMO-CU00-NEXT-PAGE-FLG";
    static final String CDEMO_CU00_USR_SEL_FLG = "CDEMO-CU00-USR-SEL-FLG";
    static final String CDEMO_CU00_USR_SELECTED = "CDEMO-CU00-USR-SELECTED";

    @Override
    public String name() {
        return "COUSR00C";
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

    /** The working storage of one task (COUSR00C.cbl:33-84) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COUSR00C.cbl:35-54
        static final String WS_PGMNAME = "COUSR00C";
        static final String WS_TRANID = "CU00";
        static final String WS_USRSEC_FILE = "USRSEC  ";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        String wsUserSecEof = "N";
        String wsSendEraseFlg = "Y";
        int wsRespCd;
        int wsReasCd;
        int wsIdx;
        // WS-USER-DATA (:56-64) and WS-REC-COUNT, WS-PAGE-NUM (:52, :54) are never used by the procedure division.

        final Commarea carddemoCommarea = COMMAREA.newArea();                                  // COPY COCOM01Y + CU00
        final SymbolicMap cousr0a = SymbolicMap.of("COUSR0A");                                // COPY COUSR00
        final WsDateTime wsDateTime = new WsDateTime();                                       // COPY CSDAT01Y
        // COPY CSUSR01Y: working storage without VALUE. READNEXT / READPREV INTO(SEC-USER-DATA) fill it on NORMAL only.
        String secUsrId = Text.lowValues(SecUserData.SEC_USR_ID_LENGTH);
        String secUsrFname = Text.lowValues(SecUserData.SEC_USR_FNAME_LENGTH);
        String secUsrLname = Text.lowValues(SecUserData.SEC_USR_LNAME_LENGTH);
        String secUsrType = Text.lowValues(SecUserData.SEC_USR_TYPE_LENGTH);

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();
        /** The browse of USRSEC STARTBR opened, until ENDBR; null when none is open (a STARTBR that failed opens none). */
        private UserSecurityFile.UserBrowse browse;

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        boolean userSecEof() {
            return wsUserSecEof.equals("Y");
        }

        boolean nextPageYes() {
            return carddemoCommarea.get(CDEMO_CU00_NEXT_PAGE_FLG).equals("Y");
        }

        // ------------------------------------------------------------ MAIN-PARA, COUSR00C.cbl:98-144
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsUserSecEof = "N";                                     // SET USER-SEC-NOT-EOF TO TRUE
            carddemoCommarea.move(CDEMO_CU00_NEXT_PAGE_FLG, "N");  // SET NEXT-PAGE-NO TO TRUE
            wsSendEraseFlg = "Y";                                   // SET SEND-ERASE-YES TO TRUE

            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            cousr0a.move("ERRMSG", "");                             //                ERRMSGO OF COUSR0AO

            cousr0a.setLength("USRIDIN", -1);                       // MOVE -1 TO USRIDINL OF COUSR0AI

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cousr0a.lowValues();                            // MOVE LOW-VALUES TO COUSR0AO
                    processEnterKey();
                    sendUsrlstScreen();
                } else {
                    receiveUsrlstScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COADM01C");
                            returnToPrevScreen();
                        }
                        case "PF7" -> processPf7Key();
                        case "PF8" -> processPf8Key();
                        default -> {
                            wsErrFlg = "Y";
                            cousr0a.setLength("USRIDIN", -1);
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendUsrlstScreen();
                        }
                    }
                }
            }

            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        /** EIBAID; a task started without a key matches no WHEN but OTHER. */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COUSR00C.cbl:149-232
        void processEnterKey() {
            // EVALUATE TRUE, WHEN SEL0001I NOT = SPACES AND LOW-VALUES ... WHEN SEL0010I (:151-185): the first row whose
            // selection is not blank wins, whatever its user id holds
            boolean selected = false;
            for (int row = 1; row <= 10 && !selected; row++) {
                if (!empty(cousr0a.get(sel(row)))) {
                    carddemoCommarea.move(CDEMO_CU00_USR_SEL_FLG, cousr0a.get(sel(row)));
                    carddemoCommarea.move(CDEMO_CU00_USR_SELECTED, cousr0a.get(usrid(row)));
                    selected = true;
                }
            }
            if (!selected) {                                        // WHEN OTHER
                carddemoCommarea.move(CDEMO_CU00_USR_SEL_FLG, " ");
                carddemoCommarea.move(CDEMO_CU00_USR_SELECTED, " ");
            }

            if (!empty(carddemoCommarea.get(CDEMO_CU00_USR_SEL_FLG))
                    && !empty(carddemoCommarea.get(CDEMO_CU00_USR_SELECTED))) {
                switch (carddemoCommarea.get(CDEMO_CU00_USR_SEL_FLG)) {
                    case "U", "u" -> {
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COUSR02C");
                        xctlToProgram();
                    }
                    case "D", "d" -> {
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COUSR03C");
                        xctlToProgram();
                    }
                    default -> {
                        wsMessage = Text.move("Invalid selection. Valid values are U and D", 80);
                        cousr0a.setLength("USRIDIN", -1);
                    }
                }
            }

            if (empty(cousr0a.get("USRIDIN"))) {                     // USRIDINI = SPACES OR LOW-VALUES
                secUsrId = Text.lowValues(SecUserData.SEC_USR_ID_LENGTH);
            } else {
                secUsrId = Text.move(cousr0a.get("USRIDIN"), SecUserData.SEC_USR_ID_LENGTH);
            }

            cousr0a.setLength("USRIDIN", -1);

            carddemoCommarea.setNumber(CDEMO_CU00_PAGE_NUM, BigDecimal.ZERO);   // MOVE 0 TO CDEMO-CU00-PAGE-NUM
            processPageForward();

            if (!errFlgOn()) {
                cousr0a.move("USRIDIN", " ");                       // MOVE SPACE TO USRIDINO OF COUSR0AO
            }
        }

        /**
         * The XCTL of a selection (:192-199, :202-209): from-tranid, from-program and context 0, then XCTL to
         * CDEMO-TO-PROGRAM with the commarea.
         */
        private void xctlToProgram() {
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);      // MOVE 0
            xctl();
        }

        // ------------------------------------------------------------ PROCESS-PF7-KEY, COUSR00C.cbl:237-255
        void processPf7Key() {
            if (empty(carddemoCommarea.get(CDEMO_CU00_USRID_FIRST))) {
                secUsrId = Text.lowValues(SecUserData.SEC_USR_ID_LENGTH);
            } else {
                secUsrId = carddemoCommarea.get(CDEMO_CU00_USRID_FIRST);
            }

            carddemoCommarea.move(CDEMO_CU00_NEXT_PAGE_FLG, "Y");  // SET NEXT-PAGE-YES TO TRUE
            cousr0a.setLength("USRIDIN", -1);

            if (pageNum().compareTo(BigDecimal.ONE) > 0) {          // IF CDEMO-CU00-PAGE-NUM > 1
                processPageBackward();
            } else {
                wsMessage = Text.move("You are already at the top of the page...", 80);
                wsSendEraseFlg = "N";                               // SET SEND-ERASE-NO TO TRUE
                sendUsrlstScreen();
            }
        }

        // ------------------------------------------------------------ PROCESS-PF8-KEY, COUSR00C.cbl:260-277
        void processPf8Key() {
            if (empty(carddemoCommarea.get(CDEMO_CU00_USRID_LAST))) {
                secUsrId = Text.highValues(SecUserData.SEC_USR_ID_LENGTH);
            } else {
                secUsrId = carddemoCommarea.get(CDEMO_CU00_USRID_LAST);
            }

            cousr0a.setLength("USRIDIN", -1);

            if (nextPageYes()) {
                processPageForward();
            } else {
                wsMessage = Text.move("You are already at the bottom of the page...", 80);
                wsSendEraseFlg = "N";                               // SET SEND-ERASE-NO TO TRUE
                sendUsrlstScreen();
            }
        }

        // ------------------------------------------------------------ PROCESS-PAGE-FORWARD, COUSR00C.cbl:282-331
        void processPageForward() {
            startbrUserSecFile();

            if (!errFlgOn()) {

                // IF EIBAID NOT = DFHENTER AND DFHPF7 AND DFHPF3 (abbreviated: not ENTER, not PF7, not PF3)
                String aid = aid();
                if (!aid.equals("ENTER") && !aid.equals("PF7") && !aid.equals("PF3")) {
                    readnextUserSecFile();
                }

                if (!userSecEof() && !errFlgOn()) {
                    for (wsIdx = 1; wsIdx <= 10; wsIdx++) {
                        initializeUserData();
                    }
                }

                wsIdx = 1;

                while (!(wsIdx >= 11 || userSecEof() || errFlgOn())) {
                    readnextUserSecFile();
                    if (!userSecEof() && !errFlgOn()) {
                        populateUserData();
                        wsIdx = wsIdx + 1;
                    }
                }

                if (!userSecEof() && !errFlgOn()) {
                    setPageNum(pageNum().add(BigDecimal.ONE));     // COMPUTE CDEMO-CU00-PAGE-NUM = ... + 1
                    readnextUserSecFile();
                    if (!userSecEof() && !errFlgOn()) {
                        carddemoCommarea.move(CDEMO_CU00_NEXT_PAGE_FLG, "Y");
                    } else {
                        carddemoCommarea.move(CDEMO_CU00_NEXT_PAGE_FLG, "N");
                    }
                } else {
                    carddemoCommarea.move(CDEMO_CU00_NEXT_PAGE_FLG, "N");
                    if (wsIdx > 1) {
                        setPageNum(pageNum().add(BigDecimal.ONE));
                    }
                }

                endbrUserSecFile();

                // MOVE CDEMO-CU00-PAGE-NUM TO PAGENUMI OF COUSR0AI: 9(08) DISPLAY to X(08)
                cousr0a.move("PAGENUM", carddemoCommarea.moveToAlphanumeric(CDEMO_CU00_PAGE_NUM, 8));
                cousr0a.move("USRIDIN", " ");                       // MOVE SPACE TO USRIDINO OF COUSR0AO
                sendUsrlstScreen();

            }
        }

        // ------------------------------------------------------------ PROCESS-PAGE-BACKWARD, COUSR00C.cbl:336-379
        void processPageBackward() {
            startbrUserSecFile();

            if (!errFlgOn()) {

                // IF EIBAID NOT = DFHENTER AND DFHPF8 (abbreviated: not ENTER, not PF8)
                String aid = aid();
                if (!aid.equals("ENTER") && !aid.equals("PF8")) {
                    readprevUserSecFile();
                }

                if (!userSecEof() && !errFlgOn()) {
                    for (wsIdx = 1; wsIdx <= 10; wsIdx++) {
                        initializeUserData();
                    }
                }

                wsIdx = 10;

                while (!(wsIdx <= 0 || userSecEof() || errFlgOn())) {
                    readprevUserSecFile();
                    if (!userSecEof() && !errFlgOn()) {
                        populateUserData();
                        wsIdx = wsIdx - 1;
                    }
                }

                if (!userSecEof() && !errFlgOn()) {
                    readprevUserSecFile();
                    if (nextPageYes()) {
                        if (!userSecEof() && !errFlgOn() && pageNum().compareTo(BigDecimal.ONE) > 0) {
                            setPageNum(pageNum().subtract(BigDecimal.ONE));     // SUBTRACT 1 FROM CDEMO-CU00-PAGE-NUM
                        } else {
                            setPageNum(BigDecimal.ONE);                         // MOVE 1 TO CDEMO-CU00-PAGE-NUM
                        }
                    }
                }

                endbrUserSecFile();

                cousr0a.move("PAGENUM", carddemoCommarea.moveToAlphanumeric(CDEMO_CU00_PAGE_NUM, 8));
                sendUsrlstScreen();

            }
        }

        /**
         * CDEMO-CU00-PAGE-NUM as a comparison or an arithmetic statement reads it. It holds a number on every path of the
         * legacy (PROCESS-ENTER-KEY moves 0 to it before the first page); a commarea that never set it reads as the
         * shared core reads such bytes ({@link Commarea#comparisonValue}).
         */
        private BigDecimal pageNum() {
            return carddemoCommarea.comparisonValue(CDEMO_CU00_PAGE_NUM);
        }

        private void setPageNum(BigDecimal value) {
            carddemoCommarea.setNumber(CDEMO_CU00_PAGE_NUM, value);
        }

        // ------------------------------------------------------------ POPULATE-USER-DATA, COUSR00C.cbl:384-441
        void populateUserData() {
            if (wsIdx < 1 || wsIdx > 10) {
                return;                                             // WHEN OTHER: CONTINUE
            }
            cousr0a.move(usrid(wsIdx), secUsrId);
            if (wsIdx == 1) {
                carddemoCommarea.move(CDEMO_CU00_USRID_FIRST, secUsrId);               // :389
            }
            if (wsIdx == 10) {
                carddemoCommarea.move(CDEMO_CU00_USRID_LAST, secUsrId);                // :435
            }
            cousr0a.move(fname(wsIdx), secUsrFname);
            cousr0a.move(lname(wsIdx), secUsrLname);
            cousr0a.move(utype(wsIdx), secUsrType);
        }

        // ------------------------------------------------------------ INITIALIZE-USER-DATA, COUSR00C.cbl:446-501
        void initializeUserData() {
            if (wsIdx < 1 || wsIdx > 10) {
                return;                                             // WHEN OTHER: CONTINUE
            }
            cousr0a.move(usrid(wsIdx), " ");
            cousr0a.move(fname(wsIdx), " ");
            cousr0a.move(lname(wsIdx), " ");
            cousr0a.move(utype(wsIdx), " ");
        }

        private static String sel(int row) {
            return String.format("SEL%04d", row);                   // SEL0001 ... SEL0010
        }

        private static String usrid(int row) {
            return String.format("USRID%02d", row);                 // USRID01 ... USRID10
        }

        private static String fname(int row) {
            return String.format("FNAME%02d", row);
        }

        private static String lname(int row) {
            return String.format("LNAME%02d", row);
        }

        private static String utype(int row) {
            return String.format("UTYPE%02d", row);
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COUSR00C.cbl:506-517
        void returnToPrevScreen() {
            if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM))) {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
            }
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);      // MOVE ZEROS
            xctl();
        }

        /** EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA). */
        private void xctl() {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                    Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ SEND-USRLST-SCREEN, COUSR00C.cbl:522-544
        void sendUsrlstScreen() {
            populateHeaderInfo();
            cousr0a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COUSR0AO
            if (wsSendEraseFlg.equals("Y")) {
                // EXEC CICS SEND MAP('COUSR0A') MAPSET('COUSR00') FROM(COUSR0AO) ERASE CURSOR
                sends.add(cousr0a.send("ERASE", "CURSOR"));
            } else {
                // EXEC CICS SEND MAP('COUSR0A') MAPSET('COUSR00') FROM(COUSR0AO) CURSOR (ERASE commented out, :541)
                sends.add(cousr0a.send("CURSOR"));
            }
        }

        // ------------------------------------------------------------ RECEIVE-USRLST-SCREEN, COUSR00C.cbl:549-557
        void receiveUsrlstScreen() {
            // EXEC CICS RECEIVE MAP('COUSR0A') MAPSET('COUSR00') INTO(COUSR0AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COUSR0A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cousr0a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it:
                // under COUSR0AI, or as fields of the map named in the detail itself (PAGENUMI, USRIDINI, ...)
                Map<String, String> area = new LinkedHashMap<>(Cics.area(forced, "COUSR0AI"));
                forced.get().detail().forEach((name, value) -> {
                    String field = name.endsWith("I") ? name.substring(0, name.length() - 1) : name;
                    if (cousr0a.layout().field(field).isPresent()) {
                        area.put(field, value);
                    }
                });
                cousr0a.setInput(area);
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COUSR00C.cbl:121-137)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COUSR00C.cbl:562-581
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cousr0a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cousr0a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cousr0a.move("TRNNAME", WS_TRANID);
            cousr0a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cousr0a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cousr0a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ STARTBR-USER-SEC-FILE, COUSR00C.cbl:586-614
        void startbrUserSecFile() {
            // EXEC CICS STARTBR DATASET(WS-USRSEC-FILE) RIDFLD(SEC-USR-ID) KEYLENGTH(8) RESP RESP2; GTEQ is commented
            // out (:592) and is the default of STARTBR on a KSDS (decision M17)
            Optional<Responses.Forced> forced = task.responses().at("STARTBR", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                UserSecurityFile.UserBrowse b = new UserSecurityFile(task.database(), task.files())
                        .startBrowse(secUsrId, StartMode.GREATER_OR_EQUAL);
                FileCondition started = b.started();
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(started);
                // a STARTBR that did not answer NORMAL opens no browse: the reads after it answer INVREQ, as CICS answers
                // a READNEXT or READPREV outside a browse
                browse = wsRespCd == Dfhresp.NORMAL ? b : null;
            } else {
                browse = null;
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                // CONTINUE, then the statements after it are still executed (:601-606)
                wsUserSecEof = "Y";                                 // SET USER-SEC-EOF TO TRUE
                wsMessage = Text.move("You are at the top of the page...", 80);
                cousr0a.setLength("USRIDIN", -1);
                sendUsrlstScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup User...", 80);
                cousr0a.setLength("USRIDIN", -1);
                sendUsrlstScreen();
            }
        }

        // ------------------------------------------------------------ READNEXT-USER-SEC-FILE, COUSR00C.cbl:619-648
        void readnextUserSecFile() {
            // EXEC CICS READNEXT DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) LENGTH(80) RIDFLD(SEC-USR-ID) KEYLENGTH(8)
            //      RESP RESP2
            read("READNEXT", true);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.ENDFILE) {
                // CONTINUE, then the statements after it are still executed (:635-640)
                wsUserSecEof = "Y";
                wsMessage = Text.move("You have reached the bottom of the page...", 80);
                cousr0a.setLength("USRIDIN", -1);
                sendUsrlstScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup User...", 80);
                cousr0a.setLength("USRIDIN", -1);
                sendUsrlstScreen();
            }
        }

        // ------------------------------------------------------------ READPREV-USER-SEC-FILE, COUSR00C.cbl:653-682
        void readprevUserSecFile() {
            // EXEC CICS READPREV DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) LENGTH(80) RIDFLD(SEC-USR-ID) KEYLENGTH(8)
            //      RESP RESP2
            read("READPREV", false);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.ENDFILE) {
                // CONTINUE, then the statements after it are still executed (:669-674)
                wsUserSecEof = "Y";
                wsMessage = Text.move("You have reached the top of the page...", 80);
                cousr0a.setLength("USRIDIN", -1);
                sendUsrlstScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup User...", 80);
                cousr0a.setLength("USRIDIN", -1);
                sendUsrlstScreen();
            }
        }

        /**
         * A read of the browse. A forced NORMAL is performed (the record is read and the browse moves), any other forced
         * answer is not (decision PC1). Without a browse open the read answers INVREQ. A read that brings no record
         * leaves SEC-USER-DATA as it was; one that brings a record fills it, and RIDFLD (SEC-USR-ID, part of it) with it.
         */
        private void read(String command, boolean next) {
            Optional<Responses.Forced> forced = task.responses().at(command, WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<SecUserData> r = browse == null ? FileResult.none(FileCondition.INVALID_REQUEST)
                        : next ? browse.next() : browse.previous();
                r.record().ifPresent(this::intoSecUserData);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
        }

        private void intoSecUserData(SecUserData rec) {
            secUsrId = rec.secUsrId();
            secUsrFname = rec.secUsrFname();
            secUsrLname = rec.secUsrLname();
            secUsrType = rec.secUsrType();
        }

        // ------------------------------------------------------------ ENDBR-USER-SEC-FILE, COUSR00C.cbl:687-691
        void endbrUserSecFile() {
            // EXEC CICS ENDBR DATASET(WS-USRSEC-FILE), without RESP. After a STARTBR that opened no browse CICS would
            // raise INVREQ; nothing is done, as decided for COCRDLIC (decision LC3)
            task.responses().at("ENDBR", WS_USRSEC_FILE);
            if (browse != null) {
                browse.close();
                browse = null;
            }
        }

        /** {@code DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD}, both PIC S9(09) COMP (COUSR00C.cbl:50-51). */
        private void displayRespReas() {
            Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                    "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
        }
    }
}
