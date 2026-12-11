package org.carddemo.users.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Commarea;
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
 * COSGN00C, the sign-on screen of CardDemo ({@code legacy/app/cbl/COSGN00C.cbl}), transaction CC00, map COSGN0A of
 * map set COSGN00. One task of the pseudo-conversation: paragraphs and working-storage names are those of the source.
 */
public final class Cosgn00c implements OnlineProgram {

    @Override
    public String name() {
        return "COSGN00C";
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

    /** The working storage of one task (COSGN00C.cbl:35-58) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COSGN00C.cbl:35-46
        static final String WS_PGMNAME = "COSGN00C";
        static final String WS_TRANID = "CC00";
        static final String WS_USRSEC_FILE = "USRSEC  ";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        String wsUserId = Text.lowValues(8);
        String wsUserPwd = Text.lowValues(8);

        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                         // COPY COCOM01Y
        final SymbolicMap cosgn0a = SymbolicMap.of("COSGN0A");                                // COPY COSGN00
        final WsDateTime wsDateTime = new WsDateTime();                                       // COPY CSDAT01Y
        SecUserData secUserData = new SecUserData(Text.lowValues(8), Text.lowValues(20), Text.lowValues(20),
                Text.lowValues(8), Text.lowValues(1), Text.lowValues(23));               // COPY CSUSR01Y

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

        // ------------------------------------------------------------ MAIN-PARA, COSGN00C.cbl:73-102
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            cosgn0a.move("ERRMSG", "");                             //                ERRMSGO OF COSGN0AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                cosgn0a.lowValues();                                // MOVE LOW-VALUES TO COSGN0AO
                cosgn0a.setLength("USERID", -1);                    // MOVE -1 TO USERIDL OF COSGN0AI
                sendSignonScreen();
            } else {
                switch (aid()) {
                    case "ENTER" -> processEnterKey();
                    case "PF3" -> {
                        wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_THANK_YOU, 80);
                        sendPlainText();
                    }
                    default -> {
                        wsErrFlg = "Y";
                        wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                        sendSignonScreen();
                    }
                }
            }

            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA) LENGTH(160)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        /** EIBAID; a task started with no key (not possible for CC00 with a commarea) matches no WHEN but OTHER. */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COSGN00C.cbl:108-140
        void processEnterKey() {
            // EXEC CICS RECEIVE MAP('COSGN0A') MAPSET('COSGN00') RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COSGN0A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cosgn0a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cosgn0a.setInput(Cics.area(forced, "COSGN0AI"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            String useridi = cosgn0a.get("USERID");
            String passwdi = cosgn0a.get("PASSWD");
            if (Text.isSpaces(useridi) || Text.isLowValues(useridi)) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Please enter User ID ...", 80);
                cosgn0a.setLength("USERID", -1);
                sendSignonScreen();
            } else if (Text.isSpaces(passwdi) || Text.isLowValues(passwdi)) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Please enter Password ...", 80);
                cosgn0a.setLength("PASSWD", -1);
                sendSignonScreen();
            }

            // MOVE FUNCTION UPPER-CASE(USERIDI OF COSGN0AI) TO WS-USER-ID CDEMO-USER-ID
            String upper = Functions.upperCase(cosgn0a.get("USERID"));
            wsUserId = Text.move(upper, 8);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_ID, upper);
            // MOVE FUNCTION UPPER-CASE(PASSWDI OF COSGN0AI) TO WS-USER-PWD
            wsUserPwd = Text.move(Functions.upperCase(cosgn0a.get("PASSWD")), 8);

            if (!errFlgOn()) {
                readUserSecFile();
            }
        }

        // ------------------------------------------------------------ SEND-SIGNON-SCREEN, COSGN00C.cbl:145-157
        void sendSignonScreen() {
            populateHeaderInfo();
            cosgn0a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COSGN0AO
            // EXEC CICS SEND MAP('COSGN0A') MAPSET('COSGN00') FROM(COSGN0AO) ERASE CURSOR
            sends.add(cosgn0a.send("ERASE", "CURSOR"));
        }

        // ------------------------------------------------------------ SEND-PLAIN-TEXT, COSGN00C.cbl:162-172
        void sendPlainText() {
            // EXEC CICS SEND TEXT FROM(WS-MESSAGE) LENGTH(LENGTH OF WS-MESSAGE) ERASE FREEKB
            sends.add(new Reply.Text(wsMessage, Set.of("ERASE", "FREEKB")));
            // EXEC CICS RETURN: no transaction, no commarea
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty());
            transferCommarea = Map.of();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COSGN00C.cbl:177-204
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cosgn0a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cosgn0a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cosgn0a.move("TRNNAME", WS_TRANID);
            cosgn0a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cosgn0a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cosgn0a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));

            // EXEC CICS ASSIGN APPLID(APPLIDO OF COSGN0AO): 8 characters
            cosgn0a.move("APPLID", Cics.APPLID);
            // EXEC CICS ASSIGN SYSID(SYSIDO OF COSGN0AO): CICS writes 4 characters, the other 4 of SYSIDO stay as they were
            cosgn0a.overlay("SYSID", Cics.SYSID);
        }

        // ------------------------------------------------------------ READ-USER-SEC-FILE, COSGN00C.cbl:209-257
        void readUserSecFile() {
            // EXEC CICS READ DATASET(WS-USRSEC-FILE) INTO(SEC-USER-DATA) RIDFLD(WS-USER-ID) KEYLENGTH(8) RESP RESP2
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_USRSEC_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<SecUserData> r = new UserSecurityFile(task.database(), task.files()).read(wsUserId);
                r.record().ifPresent(rec -> secUserData = rec);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = forced.isPresent() ? Cics.resp2(forced) : 0;

            if (wsRespCd == Dfhresp.NORMAL) {
                if (secUserData.secUsrPwd().equals(wsUserPwd)) {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_ID, wsUserId);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, secUserData.secUsrType());
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);   // MOVE ZEROS

                    String program = carddemoCommarea.get(CardDemoCommarea.CDEMO_USER_TYPE).equals(CardDemoCommarea.CDEMO_USRTYP_ADMIN)
                            ? "COADM01C" : "COMEN01C";
                    // EXEC CICS XCTL PROGRAM(...) COMMAREA(CARDDEMO-COMMAREA)
                    transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of(program), Optional.empty());
                    transferCommarea = carddemoCommarea.asMap();
                    throw new TaskEnd();
                } else {
                    wsMessage = Text.move("Wrong Password. Try again ...", 80);
                    cosgn0a.setLength("PASSWD", -1);
                    sendSignonScreen();
                }
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("User not found. Try again ...", 80);
                cosgn0a.setLength("USERID", -1);
                sendSignonScreen();
            } else {
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to verify the User ...", 80);
                cosgn0a.setLength("USERID", -1);
                sendSignonScreen();
            }
        }
    }
}
