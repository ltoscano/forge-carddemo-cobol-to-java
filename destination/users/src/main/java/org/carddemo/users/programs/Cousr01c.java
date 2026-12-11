package org.carddemo.users.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileCondition;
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
import org.carddemo.users.data.SecUserData;
import org.carddemo.users.data.UserSecurityFile;

/**
 * COUSR01C, the "add a user" screen of CardDemo ({@code legacy/app/cbl/COUSR01C.cbl}), transaction CU01, map COUSR1A
 * of map set COUSR01. One task of the pseudo-conversation: paragraphs and working-storage names are those of the source.
 */
public final class Cousr01c implements OnlineProgram {

    @Override
    public String name() {
        return "COUSR01C";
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

    /** The working storage of one task (COUSR01C.cbl:35-56) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COUSR01C.cbl:35-44
        static final String WS_PGMNAME = "COUSR01C";
        static final String WS_TRANID = "CU01";
        static final String WS_USRSEC_FILE = "USRSEC  ";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;

        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                         // COPY COCOM01Y
        final SymbolicMap cousr1a = SymbolicMap.of("COUSR1A");                                // COPY COUSR01
        final WsDateTime wsDateTime = new WsDateTime();                                       // COPY CSDAT01Y
        // COPY CSUSR01Y: working storage without VALUE. SEC-USR-FILLER is never assigned by this program, so the record
        // written keeps it at LOW-VALUES (COUSR01C.cbl:154-158 move the other five fields only).
        String secUsrId = Text.lowValues(SecUserData.SEC_USR_ID_LENGTH);
        String secUsrFname = Text.lowValues(SecUserData.SEC_USR_FNAME_LENGTH);
        String secUsrLname = Text.lowValues(SecUserData.SEC_USR_LNAME_LENGTH);
        String secUsrPwd = Text.lowValues(SecUserData.SEC_USR_PWD_LENGTH);
        String secUsrType = Text.lowValues(SecUserData.SEC_USR_TYPE_LENGTH);
        String secUsrFiller = Text.lowValues(SecUserData.SEC_USR_FILLER_LENGTH);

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

        // ------------------------------------------------------------ MAIN-PARA, COUSR01C.cbl:71-110
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            cousr1a.move("ERRMSG", "");                             //                ERRMSGO OF COUSR1AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cousr1a.lowValues();                            // MOVE LOW-VALUES TO COUSR1AO
                    cousr1a.setLength("FNAME", -1);                 // MOVE -1 TO FNAMEL OF COUSR1AI
                    sendUsraddScreen();
                } else {
                    receiveUsraddScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COADM01C");
                            returnToPrevScreen();
                        }
                        case "PF4" -> clearCurrentScreen();
                        default -> {
                            wsErrFlg = "Y";
                            cousr1a.setLength("FNAME", -1);
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendUsraddScreen();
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

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COUSR01C.cbl:115-160
        void processEnterKey() {
            if (empty(cousr1a.get("FNAME"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("First Name can NOT be empty...", 80);
                cousr1a.setLength("FNAME", -1);
                sendUsraddScreen();
            } else if (empty(cousr1a.get("LNAME"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Last Name can NOT be empty...", 80);
                cousr1a.setLength("LNAME", -1);
                sendUsraddScreen();
            } else if (empty(cousr1a.get("USERID"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID can NOT be empty...", 80);
                cousr1a.setLength("USERID", -1);
                sendUsraddScreen();
            } else if (empty(cousr1a.get("PASSWD"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Password can NOT be empty...", 80);
                cousr1a.setLength("PASSWD", -1);
                sendUsraddScreen();
            } else if (empty(cousr1a.get("USRTYPE"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User Type can NOT be empty...", 80);
                cousr1a.setLength("USRTYPE", -1);
                sendUsraddScreen();
            } else {
                cousr1a.setLength("FNAME", -1);                     // WHEN OTHER: MOVE -1 TO FNAMEL, CONTINUE
            }

            if (!errFlgOn()) {
                secUsrId = Text.move(cousr1a.get("USERID"), SecUserData.SEC_USR_ID_LENGTH);
                secUsrFname = Text.move(cousr1a.get("FNAME"), SecUserData.SEC_USR_FNAME_LENGTH);
                secUsrLname = Text.move(cousr1a.get("LNAME"), SecUserData.SEC_USR_LNAME_LENGTH);
                secUsrPwd = Text.move(cousr1a.get("PASSWD"), SecUserData.SEC_USR_PWD_LENGTH);
                secUsrType = Text.move(cousr1a.get("USRTYPE"), SecUserData.SEC_USR_TYPE_LENGTH);
                writeUserSecFile();
            }
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COUSR01C.cbl:165-178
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

        // ------------------------------------------------------------ SEND-USRADD-SCREEN, COUSR01C.cbl:184-196
        void sendUsraddScreen() {
            populateHeaderInfo();
            cousr1a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COUSR1AO
            // EXEC CICS SEND MAP('COUSR1A') MAPSET('COUSR01') FROM(COUSR1AO) ERASE CURSOR
            sends.add(cousr1a.send("ERASE", "CURSOR"));
        }

        // ------------------------------------------------------------ RECEIVE-USRADD-SCREEN, COUSR01C.cbl:201-209
        void receiveUsraddScreen() {
            // EXEC CICS RECEIVE MAP('COUSR1A') MAPSET('COUSR01') INTO(COUSR1AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COUSR1A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cousr1a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cousr1a.setInput(Cics.area(forced, "COUSR1AI"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COUSR01C.cbl:89-103)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COUSR01C.cbl:214-233
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cousr1a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cousr1a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cousr1a.move("TRNNAME", WS_TRANID);
            cousr1a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cousr1a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cousr1a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ WRITE-USER-SEC-FILE, COUSR01C.cbl:238-274
        void writeUserSecFile() {
            // EXEC CICS WRITE DATASET(WS-USRSEC-FILE) FROM(SEC-USER-DATA) LENGTH(80) RIDFLD(SEC-USR-ID) KEYLENGTH(8)
            //      RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("WRITE", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileCondition c = new UserSecurityFile(task.database(), task.files()).write(
                        new SecUserData(secUsrId, secUsrFname, secUsrLname, secUsrPwd, secUsrType, secUsrFiller));
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = forced.isPresent() ? Cics.resp2(forced) : 0;

            if (wsRespCd == Dfhresp.NORMAL) {
                initializeAllFields();
                wsMessage = Text.spaces(80);                       // MOVE SPACES TO WS-MESSAGE
                cousr1a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
                // STRING 'User ' DELIMITED BY SIZE, SEC-USR-ID DELIMITED BY SPACE, ' has been added ...' DELIMITED BY
                // SIZE INTO WS-MESSAGE (COUSR01C.cbl:255-258)
                wsMessage = StringStatement.string().delimitedBySize("User ").delimitedBySpace(secUsrId)
                        .delimitedBySize(" has been added ...").into(wsMessage);
                sendUsraddScreen();
            } else if (wsRespCd == Dfhresp.DUPKEY || wsRespCd == Dfhresp.DUPREC) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User ID already exist...", 80);
                cousr1a.setLength("USERID", -1);
                sendUsraddScreen();
            } else {
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Add User...", 80);
                cousr1a.setLength("FNAME", -1);
                sendUsraddScreen();
            }
        }

        // ------------------------------------------------------------ CLEAR-CURRENT-SCREEN, COUSR01C.cbl:279-282
        void clearCurrentScreen() {
            initializeAllFields();
            sendUsraddScreen();
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, COUSR01C.cbl:287-295
        void initializeAllFields() {
            cousr1a.setLength("FNAME", -1);
            cousr1a.move("USERID", "");                             // MOVE SPACES TO USERIDI ... WS-MESSAGE
            cousr1a.move("FNAME", "");
            cousr1a.move("LNAME", "");
            cousr1a.move("PASSWD", "");
            cousr1a.move("USRTYPE", "");
            wsMessage = Text.spaces(80);
        }
    }
}
