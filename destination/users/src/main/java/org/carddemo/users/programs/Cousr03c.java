package org.carddemo.users.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhbmsca;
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
 * COUSR03C, the "delete a user" screen of CardDemo ({@code legacy/app/cbl/COUSR03C.cbl}), transaction CU03, map COUSR3A
 * of map set COUSR03. One task of the pseudo-conversation: paragraphs and working-storage names are those of the source.
 */
public final class Cousr03c implements OnlineProgram {

    /**
     * CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CU03-INFO
     * ({@code COUSR03C.cbl:48-58}).
     */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CU03-USRID-FIRST", 8),                 // COUSR03C.cbl:51
            Commarea.Field.alphanumeric("CDEMO-CU03-USRID-LAST", 8),                  // :52
            Commarea.Field.of("CDEMO-CU03-PAGE-NUM", "9(08)", Usage.DISPLAY),         // :53
            Commarea.Field.alphanumeric("CDEMO-CU03-NEXT-PAGE-FLG", 1).withValue("N"), // :54
            Commarea.Field.alphanumeric("CDEMO-CU03-USR-SEL-FLG", 1),                 // :57
            Commarea.Field.alphanumeric("CDEMO-CU03-USR-SELECTED", 8));               // :58

    static final String CDEMO_CU03_USR_SELECTED = "CDEMO-CU03-USR-SELECTED";

    @Override
    public String name() {
        return "COUSR03C";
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

    /** The working storage of one task (COUSR03C.cbl:33-67) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COUSR03C.cbl:35-47
        static final String WS_PGMNAME = "COUSR03C";
        static final String WS_TRANID = "CU03";
        static final String WS_USRSEC_FILE = "USRSEC  ";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        String wsUsrModified = "N";

        final Commarea carddemoCommarea = COMMAREA.newArea();                                  // COPY COCOM01Y + CU03
        final SymbolicMap cousr3a = SymbolicMap.of("COUSR3A");                                // COPY COUSR03
        final WsDateTime wsDateTime = new WsDateTime();                                       // COPY CSDAT01Y
        // COPY CSUSR01Y: working storage without VALUE. READ ... INTO(SEC-USER-DATA) fills it on NORMAL only.
        String secUsrId = Text.lowValues(SecUserData.SEC_USR_ID_LENGTH);
        String secUsrFname = Text.lowValues(SecUserData.SEC_USR_FNAME_LENGTH);
        String secUsrLname = Text.lowValues(SecUserData.SEC_USR_LNAME_LENGTH);
        String secUsrType = Text.lowValues(SecUserData.SEC_USR_TYPE_LENGTH);

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();
        /** The file USRSEC for the task: READ UPDATE holds a record that the DELETE without RIDFLD then deletes. */
        private UserSecurityFile usrsec;

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        UserSecurityFile usrsec() {
            if (usrsec == null) {
                usrsec = new UserSecurityFile(task.database(), task.files());
            }
            return usrsec;
        }

        // ------------------------------------------------------------ MAIN-PARA, COUSR03C.cbl:82-137
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsUsrModified = "N";                                    // SET USR-MODIFIED-NO TO TRUE

            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            cousr3a.move("ERRMSG", "");                             //                ERRMSGO OF COUSR3AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cousr3a.lowValues();                            // MOVE LOW-VALUES TO COUSR3AO
                    cousr3a.setLength("USRIDIN", -1);               // MOVE -1 TO USRIDINL OF COUSR3AI
                    if (!empty(carddemoCommarea.get(CDEMO_CU03_USR_SELECTED))) {   // NOT = SPACES AND LOW-VALUES
                        cousr3a.move("USRIDIN", carddemoCommarea.get(CDEMO_CU03_USR_SELECTED));
                        processEnterKey();
                    }
                    sendUsrdelScreen();
                } else {
                    receiveUsrdelScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM))) {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COADM01C");
                            } else {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM,
                                        carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM));
                            }
                            returnToPrevScreen();
                        }
                        case "PF4" -> clearCurrentScreen();
                        case "PF5" -> deleteUserInfo();
                        case "PF12" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COADM01C");
                            returnToPrevScreen();
                        }
                        default -> {
                            wsErrFlg = "Y";
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendUsrdelScreen();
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

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COUSR03C.cbl:142-169
        void processEnterKey() {
            if (empty(cousr3a.get("USRIDIN"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID can NOT be empty...", 80);
                cousr3a.setLength("USRIDIN", -1);
                sendUsrdelScreen();
            } else {
                cousr3a.setLength("USRIDIN", -1);                   // WHEN OTHER: MOVE -1 TO USRIDINL, CONTINUE
            }

            if (!errFlgOn()) {
                cousr3a.move("FNAME", "");                          // MOVE SPACES TO FNAMEI LNAMEI USRTYPEI
                cousr3a.move("LNAME", "");
                cousr3a.move("USRTYPE", "");
                secUsrId = Text.move(cousr3a.get("USRIDIN"), SecUserData.SEC_USR_ID_LENGTH);
                readUserSecFile();
            }

            if (!errFlgOn()) {
                cousr3a.move("FNAME", secUsrFname);
                cousr3a.move("LNAME", secUsrLname);
                cousr3a.move("USRTYPE", secUsrType);
                sendUsrdelScreen();
            }
        }

        // ------------------------------------------------------------ DELETE-USER-INFO, COUSR03C.cbl:174-192
        void deleteUserInfo() {
            if (empty(cousr3a.get("USRIDIN"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID can NOT be empty...", 80);
                cousr3a.setLength("USRIDIN", -1);
                sendUsrdelScreen();
            } else {
                cousr3a.setLength("USRIDIN", -1);                   // WHEN OTHER: MOVE -1 TO USRIDINL, CONTINUE
            }

            if (!errFlgOn()) {
                secUsrId = Text.move(cousr3a.get("USRIDIN"), SecUserData.SEC_USR_ID_LENGTH);
                readUserSecFile();
                // the DELETE is attempted whatever the READ answered (COUSR03C.cbl:189-191): no test of WS-ERR-FLG between
                deleteUserSecFile();
            }
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COUSR03C.cbl:197-208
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

        // ------------------------------------------------------------ SEND-USRDEL-SCREEN, COUSR03C.cbl:213-225
        void sendUsrdelScreen() {
            populateHeaderInfo();
            cousr3a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COUSR3AO
            // EXEC CICS SEND MAP('COUSR3A') MAPSET('COUSR03') FROM(COUSR3AO) ERASE CURSOR
            sends.add(cousr3a.send("ERASE", "CURSOR"));
        }

        // ------------------------------------------------------------ RECEIVE-USRDEL-SCREEN, COUSR03C.cbl:230-238
        void receiveUsrdelScreen() {
            // EXEC CICS RECEIVE MAP('COUSR3A') MAPSET('COUSR03') INTO(COUSR3AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COUSR3A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cousr3a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cousr3a.setInput(Cics.area(forced, "COUSR3AI"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COUSR03C.cbl:107-127)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COUSR03C.cbl:243-262
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cousr3a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cousr3a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cousr3a.move("TRNNAME", WS_TRANID);
            cousr3a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cousr3a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cousr3a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ READ-USER-SEC-FILE, COUSR03C.cbl:267-300
        void readUserSecFile() {
            // EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) LENGTH(80) RIDFLD(SEC-USR-ID) KEYLENGTH(8)
            //      UPDATE RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<SecUserData> r = usrsec().readForUpdate(secUsrId);
                r.record().ifPresent(this::intoSecUserData);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE, then the statements after it are still executed (COUSR03C.cbl:282-285)
                wsMessage = Text.move("Press PF5 key to delete this user ...", 80);
                cousr3a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
                sendUsrdelScreen();
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID NOT found...", 80);
                cousr3a.setLength("USRIDIN", -1);
                sendUsrdelScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup User...", 80);
                cousr3a.setLength("FNAME", -1);
                sendUsrdelScreen();
            }
        }

        private void intoSecUserData(SecUserData rec) {
            secUsrId = rec.secUsrId();
            secUsrFname = rec.secUsrFname();
            secUsrLname = rec.secUsrLname();
            secUsrType = rec.secUsrType();
        }

        /** {@code DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD}, both PIC S9(09) COMP (COUSR03C.cbl:43-44). */
        private void displayRespReas() {
            Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                    "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
        }

        // ------------------------------------------------------------ DELETE-USER-SEC-FILE, COUSR03C.cbl:305-336
        void deleteUserSecFile() {
            // EXEC CICS DELETE DATASET(WS-USRSEC-FILE) RESP(WS-RESP-CD) RESP2(WS-REAS-CD): no RIDFLD, so the record
            // held by the READ UPDATE before it; without one held, INVREQ
            Optional<Responses.Forced> forced = task.responses().at("DELETE", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileCondition c = usrsec().deleteHeld();
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                initializeAllFields();
                wsMessage = Text.spaces(80);                       // MOVE SPACES TO WS-MESSAGE
                cousr3a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
                // STRING 'User ' DELIMITED BY SIZE, SEC-USR-ID DELIMITED BY SPACE, ' has been deleted ...' DELIMITED BY
                // SIZE INTO WS-MESSAGE (COUSR03C.cbl:318-321)
                wsMessage = StringStatement.string().delimitedBySize("User ").delimitedBySpace(secUsrId)
                        .delimitedBySize(" has been deleted ...").into(wsMessage);
                sendUsrdelScreen();
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID NOT found...", 80);
                cousr3a.setLength("USRIDIN", -1);
                sendUsrdelScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Update User...", 80);
                cousr3a.setLength("FNAME", -1);
                sendUsrdelScreen();
            }
        }

        // ------------------------------------------------------------ CLEAR-CURRENT-SCREEN, COUSR03C.cbl:341-344
        void clearCurrentScreen() {
            initializeAllFields();
            sendUsrdelScreen();
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, COUSR03C.cbl:349-356
        void initializeAllFields() {
            cousr3a.setLength("USRIDIN", -1);
            cousr3a.move("USRIDIN", "");                            // MOVE SPACES TO USRIDINI ... WS-MESSAGE
            cousr3a.move("FNAME", "");
            cousr3a.move("LNAME", "");
            cousr3a.move("USRTYPE", "");
            wsMessage = Text.spaces(80);
        }
    }
}
