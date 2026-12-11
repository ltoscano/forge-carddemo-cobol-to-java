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
 * COUSR02C, the "update a user" screen of CardDemo ({@code legacy/app/cbl/COUSR02C.cbl}), transaction CU02, map COUSR2A
 * of map set COUSR02. One task of the pseudo-conversation: paragraphs and working-storage names are those of the source.
 */
public final class Cousr02c implements OnlineProgram {

    /** CDEMO-CU02-INFO, the fields this program writes after {@code COPY COCOM01Y} (COUSR02C.cbl:50-58): 194 bytes in all. */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CU02-USRID-FIRST", 8),                      // :51
            Commarea.Field.alphanumeric("CDEMO-CU02-USRID-LAST", 8),                       // :52
            Commarea.Field.of("CDEMO-CU02-PAGE-NUM", "9(08)", Usage.DISPLAY),              // :53
            Commarea.Field.alphanumeric("CDEMO-CU02-NEXT-PAGE-FLG", 1).withValue("N"),     // :54 VALUE 'N'
            Commarea.Field.alphanumeric("CDEMO-CU02-USR-SEL-FLG", 1),                      // :57
            Commarea.Field.alphanumeric("CDEMO-CU02-USR-SELECTED", 8));                    // :58

    static final String CDEMO_CU02_USR_SELECTED = "CDEMO-CU02-USR-SELECTED";

    @Override
    public String name() {
        return "COUSR02C";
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

    /** The working storage of one task (COUSR02C.cbl:35-65) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COUSR02C.cbl:35-47
        static final String WS_PGMNAME = "COUSR02C";
        static final String WS_TRANID = "CU02";
        static final String WS_USRSEC_FILE = "USRSEC  ";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        String wsUsrModified = "N";

        final Commarea carddemoCommarea = COMMAREA.newArea();                                 // COPY COCOM01Y + CU02-INFO
        final SymbolicMap cousr2a = SymbolicMap.of("COUSR2A");                                // COPY COUSR02
        final WsDateTime wsDateTime = new WsDateTime();                                       // COPY CSDAT01Y
        // COPY CSUSR01Y: working storage without VALUE. A READ that does not answer NORMAL leaves SEC-USER-DATA as it was
        // (only SEC-USR-ID moved before it), and UPDATE-USER-INFO compares and may REWRITE it all the same (:215-237).
        String secUsrId = Text.lowValues(SecUserData.SEC_USR_ID_LENGTH);
        String secUsrFname = Text.lowValues(SecUserData.SEC_USR_FNAME_LENGTH);
        String secUsrLname = Text.lowValues(SecUserData.SEC_USR_LNAME_LENGTH);
        String secUsrPwd = Text.lowValues(SecUserData.SEC_USR_PWD_LENGTH);
        String secUsrType = Text.lowValues(SecUserData.SEC_USR_TYPE_LENGTH);
        String secUsrFiller = Text.lowValues(SecUserData.SEC_USR_FILLER_LENGTH);

        final Task task;
        /** USRSEC for the whole task: the record READ UPDATE holds is the one REWRITE replaces (decision U6). */
        final UserSecurityFile usrsec;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            this.usrsec = new UserSecurityFile(task.database(), task.files());
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        // ------------------------------------------------------------ MAIN-PARA, COUSR02C.cbl:82-138
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsUsrModified = "N";                                    // SET USR-MODIFIED-NO TO TRUE
            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            cousr2a.move("ERRMSG", "");                             //                ERRMSGO OF COUSR2AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cousr2a.lowValues();                            // MOVE LOW-VALUES TO COUSR2AO
                    cousr2a.setLength("USRIDIN", -1);               // MOVE -1 TO USRIDINL OF COUSR2AI
                    if (!empty(carddemoCommarea.get(CDEMO_CU02_USR_SELECTED))) {
                        cousr2a.move("USRIDIN", carddemoCommarea.get(CDEMO_CU02_USR_SELECTED));
                        processEnterKey();
                    }
                    sendUsrupdScreen();
                } else {
                    receiveUsrupdScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            updateUserInfo();
                            if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM))) {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COADM01C");
                            } else {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM,
                                        carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM));
                            }
                            returnToPrevScreen();
                        }
                        case "PF4" -> clearCurrentScreen();
                        case "PF5" -> updateUserInfo();
                        case "PF12" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COADM01C");
                            returnToPrevScreen();
                        }
                        default -> {
                            wsErrFlg = "Y";
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendUsrupdScreen();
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

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COUSR02C.cbl:143-172
        void processEnterKey() {
            if (empty(cousr2a.get("USRIDIN"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID can NOT be empty...", 80);
                cousr2a.setLength("USRIDIN", -1);
                sendUsrupdScreen();
            } else {
                cousr2a.setLength("USRIDIN", -1);                   // WHEN OTHER: MOVE -1 TO USRIDINL, CONTINUE
            }

            if (!errFlgOn()) {
                cousr2a.move("FNAME", "");                          // MOVE SPACES TO FNAMEI LNAMEI PASSWDI USRTYPEI
                cousr2a.move("LNAME", "");
                cousr2a.move("PASSWD", "");
                cousr2a.move("USRTYPE", "");
                secUsrId = Text.move(cousr2a.get("USRIDIN"), SecUserData.SEC_USR_ID_LENGTH);
                readUserSecFile();
            }

            if (!errFlgOn()) {
                cousr2a.move("FNAME", secUsrFname);
                cousr2a.move("LNAME", secUsrLname);
                cousr2a.move("PASSWD", secUsrPwd);
                cousr2a.move("USRTYPE", secUsrType);
                sendUsrupdScreen();
            }
        }

        // ------------------------------------------------------------ UPDATE-USER-INFO, COUSR02C.cbl:177-245
        void updateUserInfo() {
            if (empty(cousr2a.get("USRIDIN"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID can NOT be empty...", 80);
                cousr2a.setLength("USRIDIN", -1);
                sendUsrupdScreen();
            } else if (empty(cousr2a.get("FNAME"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("First Name can NOT be empty...", 80);
                cousr2a.setLength("FNAME", -1);
                sendUsrupdScreen();
            } else if (empty(cousr2a.get("LNAME"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Last Name can NOT be empty...", 80);
                cousr2a.setLength("LNAME", -1);
                sendUsrupdScreen();
            } else if (empty(cousr2a.get("PASSWD"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Password can NOT be empty...", 80);
                cousr2a.setLength("PASSWD", -1);
                sendUsrupdScreen();
            } else if (empty(cousr2a.get("USRTYPE"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User Type can NOT be empty...", 80);
                cousr2a.setLength("USRTYPE", -1);
                sendUsrupdScreen();
            } else {
                cousr2a.setLength("FNAME", -1);                     // WHEN OTHER: MOVE -1 TO FNAMEL, CONTINUE
            }

            if (!errFlgOn()) {
                secUsrId = Text.move(cousr2a.get("USRIDIN"), SecUserData.SEC_USR_ID_LENGTH);
                readUserSecFile();
                // the source does not test WS-ERR-FLG again here: whatever the READ answered, it compares (:219-234)

                if (!cousr2a.get("FNAME").equals(secUsrFname)) {
                    secUsrFname = Text.move(cousr2a.get("FNAME"), SecUserData.SEC_USR_FNAME_LENGTH);
                    wsUsrModified = "Y";
                }
                if (!cousr2a.get("LNAME").equals(secUsrLname)) {
                    secUsrLname = Text.move(cousr2a.get("LNAME"), SecUserData.SEC_USR_LNAME_LENGTH);
                    wsUsrModified = "Y";
                }
                if (!cousr2a.get("PASSWD").equals(secUsrPwd)) {
                    secUsrPwd = Text.move(cousr2a.get("PASSWD"), SecUserData.SEC_USR_PWD_LENGTH);
                    wsUsrModified = "Y";
                }
                if (!cousr2a.get("USRTYPE").equals(secUsrType)) {
                    secUsrType = Text.move(cousr2a.get("USRTYPE"), SecUserData.SEC_USR_TYPE_LENGTH);
                    wsUsrModified = "Y";
                }

                if (wsUsrModified.equals("Y")) {
                    updateUserSecFile();
                } else {
                    wsMessage = Text.move("Please modify to update ...", 80);
                    cousr2a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                    sendUsrupdScreen();
                }
            }
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COUSR02C.cbl:250-261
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

        // ------------------------------------------------------------ SEND-USRUPD-SCREEN, COUSR02C.cbl:266-278
        void sendUsrupdScreen() {
            populateHeaderInfo();
            cousr2a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COUSR2AO
            // EXEC CICS SEND MAP('COUSR2A') MAPSET('COUSR02') FROM(COUSR2AO) ERASE CURSOR
            sends.add(cousr2a.send("ERASE", "CURSOR"));
        }

        // ------------------------------------------------------------ RECEIVE-USRUPD-SCREEN, COUSR02C.cbl:283-291
        void receiveUsrupdScreen() {
            // EXEC CICS RECEIVE MAP('COUSR2A') MAPSET('COUSR02') INTO(COUSR2AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COUSR2A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cousr2a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cousr2a.setInput(Cics.area(forced, "COUSR2AI"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COUSR02C.cbl:107-131)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COUSR02C.cbl:296-315
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cousr2a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cousr2a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cousr2a.move("TRNNAME", WS_TRANID);
            cousr2a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cousr2a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cousr2a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ READ-USER-SEC-FILE, COUSR02C.cbl:320-353
        void readUserSecFile() {
            // EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) LENGTH(80) RIDFLD(SEC-USR-ID) KEYLENGTH(8)
            //      UPDATE RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<SecUserData> r = usrsec.readForUpdate(secUsrId);
                r.record().ifPresent(this::intoSecUserData);        // INTO is filled only when a record is read
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                // a failed READ moves nothing INTO SEC-USER-DATA, except what the test states the area holds after it
                intoSecUserData(Cics.area(forced, "into_after"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = forced.isPresent() ? Cics.resp2(forced) : 0;

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE, then the "Press PF5" screen is sent at once, before the caller moves the record to the map
                wsMessage = Text.move("Press PF5 key to save your updates ...", 80);
                cousr2a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
                sendUsrupdScreen();
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID NOT found...", 80);
                cousr2a.setLength("USRIDIN", -1);
                sendUsrupdScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup User...", 80);
                cousr2a.setLength("FNAME", -1);
                sendUsrupdScreen();
            }
        }

        // ------------------------------------------------------------ UPDATE-USER-SEC-FILE, COUSR02C.cbl:358-390
        void updateUserSecFile() {
            // EXEC CICS REWRITE DATASET(WS-USRSEC-FILE) FROM(SEC-USER-DATA) LENGTH(80) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("REWRITE", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileCondition c = usrsec.rewrite(
                        new SecUserData(secUsrId, secUsrFname, secUsrLname, secUsrPwd, secUsrType, secUsrFiller));
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = forced.isPresent() ? Cics.resp2(forced) : 0;

            if (wsRespCd == Dfhresp.NORMAL) {
                wsMessage = Text.spaces(80);                       // MOVE SPACES TO WS-MESSAGE
                cousr2a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
                // STRING 'User ' DELIMITED BY SIZE, SEC-USR-ID DELIMITED BY SPACE, ' has been updated ...' DELIMITED BY
                // SIZE INTO WS-MESSAGE (COUSR02C.cbl:372-375)
                wsMessage = StringStatement.string().delimitedBySize("User ").delimitedBySpace(secUsrId)
                        .delimitedBySize(" has been updated ...").into(wsMessage);
                sendUsrupdScreen();
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID NOT found...", 80);
                cousr2a.setLength("USRIDIN", -1);
                sendUsrupdScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Update User...", 80);
                cousr2a.setLength("FNAME", -1);
                sendUsrupdScreen();
            }
        }

        /** DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD (COUSR02C.cbl:347, :384), two PIC S9(09) COMP items. */
        private void displayRespReas() {
            Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                    "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
        }

        /** READ ... INTO(SEC-USER-DATA): the record read. */
        private void intoSecUserData(SecUserData r) {
            secUsrId = r.secUsrId();
            secUsrFname = r.secUsrFname();
            secUsrLname = r.secUsrLname();
            secUsrPwd = r.secUsrPwd();
            secUsrType = r.secUsrType();
            secUsrFiller = r.secUsrFiller();
        }

        /** The fields of SEC-USER-DATA a test states the INTO area holds after a READ that failed; the others kept. */
        private void intoSecUserData(Map<String, String> area) {
            area.forEach((name, v) -> {
                switch (name) {
                    case "SEC-USR-ID" -> secUsrId = field(v, SecUserData.SEC_USR_ID_LENGTH);
                    case "SEC-USR-FNAME" -> secUsrFname = field(v, SecUserData.SEC_USR_FNAME_LENGTH);
                    case "SEC-USR-LNAME" -> secUsrLname = field(v, SecUserData.SEC_USR_LNAME_LENGTH);
                    case "SEC-USR-PWD" -> secUsrPwd = field(v, SecUserData.SEC_USR_PWD_LENGTH);
                    case "SEC-USR-TYPE" -> secUsrType = field(v, SecUserData.SEC_USR_TYPE_LENGTH);
                    case "SEC-USR-FILLER" -> secUsrFiller = field(v, SecUserData.SEC_USR_FILLER_LENGTH);
                    default -> throw new IllegalArgumentException(name + " is not a field of SEC-USER-DATA");
                }
            });
        }

        private static String field(String v, int length) {
            return v == null ? Text.lowValues(length) : Text.move(v, length);
        }

        // ------------------------------------------------------------ CLEAR-CURRENT-SCREEN, COUSR02C.cbl:395-398
        void clearCurrentScreen() {
            initializeAllFields();
            sendUsrupdScreen();
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, COUSR02C.cbl:403-411
        void initializeAllFields() {
            cousr2a.setLength("USRIDIN", -1);
            cousr2a.move("USRIDIN", "");                            // MOVE SPACES TO USRIDINI ... WS-MESSAGE
            cousr2a.move("FNAME", "");
            cousr2a.move("LNAME", "");
            cousr2a.move("PASSWD", "");
            cousr2a.move("USRTYPE", "");
            wsMessage = Text.spaces(80);
        }
    }
}
