package org.carddemo.cards.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.data.CardFiles;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.online.AbendData;
import org.carddemo.sharedcore.online.AbendRoutine;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcWorkArea;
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
 * COCRDSLC, the credit card detail screen of CardDemo ({@code legacy/app/cbl/COCRDSLC.cbl}), transaction CCDL, map
 * CCRDSLA of map set COCRDSL. One task of the pseudo-conversation: paragraphs and working-storage names are those of the
 * source, in its order.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The test at {@code :268-270} reads CDEMO-FROM-PROGRAM and CDEMO-PGM-CONTEXT of working storage before anything is
 *       moved into them. Working storage is new for every task (it holds LOW-VALUES there), so only EIBCALEN = 0 makes
 *       the program start from an initialized commarea.</li>
 *   <li>The card is read by card number only ({@code :740}): the account typed is validated but never compared with the
 *       card's.</li>
 *   <li>Arriving from the menu with an account and a card in the commarea, the screen shows CC-ACCT-ID and CC-CARD-NUM,
 *       which INITIALIZE has just set to spaces ({@code :465}, {@code :471}).</li>
 *   <li>PF3 sets the user type to 'U' whatever it was ({@code :326}).</li>
 * </ul>
 *
 * Not translated, because nothing performs them: {@code 9150-GETCARD-BYACCT} ({@code :779-812}, the read through the
 * alternate path CARDAIX) and {@code SEND-LONG-TEXT} ({@code :820-833}). Copied and never used: CSUSR01Y, CVCUS01Y, the
 * edit fields of CICS-OUTPUT-EDIT-VARS other than the expiry date, WS-CARD-RID-ACCT-ID, WS-LONG-MSG, WS-RETURN-FLAG.
 */
public final class COCRDSLC implements OnlineProgram {

    // WS-LITERALS, COCRDSLC.cbl:162-190
    static final String LIT_THISPGM = "COCRDSLC";
    static final String LIT_THISTRANID = "CCDL";
    static final String LIT_THISMAPSET = "COCRDSL ";
    static final String LIT_THISMAP = "CCRDSLA";
    static final String LIT_CCLISTPGM = "COCRDLIC";
    static final String LIT_CCLISTMAPSET = "COCRDLI";
    static final String LIT_MENUPGM = "COMEN01C";
    static final String LIT_MENUTRANID = "CM00";
    static final String LIT_CARDFILENAME = "CARDDAT ";

    // the 88 levels of WS-INFO-MSG X(40) and WS-RETURN-MSG X(75), COCRDSLC.cbl:126-158
    static final String FOUND_CARDS_FOR_ACCOUNT = Text.move("   Displaying requested details", 40);
    static final String WS_PROMPT_FOR_INPUT = Text.move("Please enter Account and Card Number", 40);
    static final String WS_PROMPT_FOR_ACCT = Text.move("Account number not provided", 75);
    static final String WS_PROMPT_FOR_CARD = Text.move("Card number not provided", 75);
    static final String NO_SEARCH_CRITERIA_RECEIVED = Text.move("No input received", 75);
    static final String DID_NOT_FIND_ACCTCARD_COMBO = Text.move("Did not find cards for this search condition", 75);

    /** The commarea after CARDDEMO-COMMAREA: WS-THIS-PROGCOMMAREA, COCRDSLC.cbl:200-203. */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = new Commarea.Layout(List.of(
            Commarea.Field.alphanumeric("CA-FROM-PROGRAM", 8),
            Commarea.Field.alphanumeric("CA-FROM-TRANID", 4)));

    @Override
    public String name() {
        return "COCRDSLC";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.main();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (AbendRoutine.Raised abend) {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE), COCRDSLC.cbl:250-252; the routine, :857-878
            throw AbendRoutine.run(run.abendData, LIT_THISPGM, AbendRoutine.Form.SEND, task.responses(), run.sends);
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (COCRDSLC.cbl:35-240) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, COCRDSLC.cbl:36-158, as INITIALIZE (:254-256) leaves it: the FILLERs keep their VALUE
        int wsRespCd;
        int wsReasCd;
        String wsTranid = Text.spaces(4);
        String wsInputFlag = " ";              // 88 INPUT-OK '0', INPUT-ERROR '1'
        String wsEditAcctFlag = " ";           // 88 FLG-ACCTFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsEditCardFlag = " ";           // 88 FLG-CARDFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsPfkFlag = " ";                // 88 PFK-VALID '0', PFK-INVALID '1'
        String cardExpiraionDateX = Text.spaces(10);   // with CARD-EXPIRY-YEAR (1:4), -MONTH (6:2), -DAY (9:2)
        String wsCardRidCardnum = Text.spaces(16);
        String errorOpname = Text.spaces(8);
        String errorFile = Text.spaces(9);
        String errorResp = Text.spaces(10);
        String errorResp2 = Text.spaces(10);
        String wsInfoMsg = Text.spaces(40);
        String wsReturnMsg = Text.spaces(75);

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();
        final SymbolicMap ccrdsla = SymbolicMap.of("CCRDSLA");                            // COPY COCRDSL
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y
        final AbendData abendData = new AbendData();                                      // COPY CSMSG02Y
        // COPY CVACT02Y, CARD-RECORD: working storage without VALUE; the fields the program shows
        String cardEmbossedName = Text.lowValues(50);
        String cardExpiraionDate = Text.lowValues(10);
        String cardActiveStatus = Text.lowValues(1);

        final Task task;
        boolean eibcalenZero;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
        }

        // ------------------------------------------------------------ 0000-MAIN, COCRDSLC.cbl:248-392
        void main() {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE): COCRDSLC.handle catches AbendRoutine.Raised
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA
            wsTranid = LIT_THISTRANID;
            wsReturnMsg = Text.spaces(75);                   // SET WS-RETURN-MSG-OFF TO TRUE

            eibcalenZero = task.commarea().isEmpty();
            // the second condition reads working storage before the MOVE below: LOW-VALUES in a new task
            if (eibcalenZero || (carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_MENUPGM)
                    && !carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER))) {
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
            } else {
                carddemoCommarea.receive(task.commarea().get());       // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                wsThisProgcommarea.receive(task.commarea().get());     // the 12 bytes after it
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            if (ccWorkArea.ccardAidIs(CcWorkArea.CCARD_AID_ENTER) || ccWorkArea.ccardAidIs(CcWorkArea.CCARD_AID_PFK03)) {
                wsPfkFlag = "0";
            }
            if (wsPfkFlag.equals("1")) {
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
            }

            if (ccWorkArea.ccardAidIs(CcWorkArea.CCARD_AID_PFK03)) {
                // XCTL TO CALLING PROGRAM OR MAIN MENU
                String fromTranid = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, empty(fromTranid) ? LIT_MENUTRANID : fromTranid);
                String fromProgram = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, empty(fromProgram) ? LIT_MENUPGM : fromProgram);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);  // SET CDEMO-PGM-ENTER
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                        Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
                transferCommarea = carddemoCommarea.asMap();
                throw new TaskEnd();
            } else if (pgmEnter() && carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_CCLISTPGM)) {
                // COMING FROM CREDIT CARD LIST SCREEN, SELECTION CRITERIA ALREADY VALIDATED
                wsInputFlag = "0";
                ccWorkArea.moveToCcAcctIdN(carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_ACCT_ID, CcWorkArea.CC_ACCT_ID_LENGTH));
                ccWorkArea.moveToCcCardNumN(carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_CARD_NUM, CcWorkArea.CC_CARD_NUM_LENGTH));
                readData();
                sendMap();
                commonReturn();
            } else if (pgmEnter()) {
                // COMING FROM SOME OTHER CONTEXT, SELECTION CRITERIA TO BE GATHERED
                sendMap();
                commonReturn();
            } else if (pgmReenter()) {
                processInputs();
                if (inputError()) {
                    sendMap();
                    commonReturn();
                } else {
                    readData();
                    sendMap();
                    commonReturn();
                }
            } else {
                abendData.moveAbendCulprit(LIT_THISPGM);
                abendData.moveAbendCode("0001");
                abendData.moveAbendReason("");
                wsReturnMsg = Text.move("UNEXPECTED DATA SCENARIO", 75);
                sendPlainText();
            }

            // :384-391, reached by no branch above (each ends the task); kept as the source has it
            if (inputError()) {
                ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
                sendMap();
                commonReturn();
            }
            commonReturn();
        }

        // ------------------------------------------------------------ COMMON-RETURN, COCRDSLC.cbl:394-407
        void commonReturn() {
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            // MOVE CARDDEMO-COMMAREA TO WS-COMMAREA, then WS-THIS-PROGCOMMAREA after it; the rest of the 2000 bytes holds
            // the spaces of INITIALIZE WS-COMMAREA
            Map<String, String> wsCommarea = new LinkedHashMap<>(carddemoCommarea.asMap());
            wsCommarea.putAll(wsThisProgcommarea.asMap());
            // EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) LENGTH(LENGTH OF WS-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(LIT_THISTRANID));
            transferCommarea = wsCommarea;
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ 1000-SEND-MAP, COCRDSLC.cbl:412-425
        void sendMap() {
            screenInit();
            setupScreenVars();
            setupScreenAttrs();
            sendScreen();
        }

        // ------------------------------------------------------------ 1100-SCREEN-INIT, COCRDSLC.cbl:427-455
        void screenInit() {
            ccrdsla.lowValues();                                         // MOVE LOW-VALUES TO CCRDSLAO
            wsDateTime.moveCurrentDate(task.clock());

            ccrdsla.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            ccrdsla.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            ccrdsla.move("TRNNAME", LIT_THISTRANID);
            ccrdsla.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            ccrdsla.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            ccrdsla.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ 1200-SETUP-SCREEN-VARS, COCRDSLC.cbl:457-501
        void setupScreenVars() {
            if (eibcalenZero) {
                wsInfoMsg = WS_PROMPT_FOR_INPUT;
            } else {
                if (carddemoCommarea.equalsNumber(CardDemoCommarea.CDEMO_ACCT_ID, 0)) {
                    ccrdsla.move("ACCTSID", Text.lowValues(11));
                } else {
                    ccrdsla.move("ACCTSID", ccWorkArea.ccAcctId);
                }

                if (carddemoCommarea.equalsNumber(CardDemoCommarea.CDEMO_CARD_NUM, 0)) {
                    ccrdsla.move("CARDSID", Text.lowValues(16));
                } else {
                    ccrdsla.move("CARDSID", ccWorkArea.ccCardNum);
                }

                if (wsInfoMsg.equals(FOUND_CARDS_FOR_ACCOUNT)) {
                    ccrdsla.move("CRDNAME", cardEmbossedName);
                    cardExpiraionDateX = cardExpiraionDate;
                    ccrdsla.move("EXPMON", cardExpiraionDateX.substring(5, 7));      // CARD-EXPIRY-MONTH
                    ccrdsla.move("EXPYEAR", cardExpiraionDateX.substring(0, 4));     // CARD-EXPIRY-YEAR
                    ccrdsla.move("CRDSTCD", cardActiveStatus);
                }
            }

            if (wsNoInfoMessage()) {
                wsInfoMsg = WS_PROMPT_FOR_INPUT;
            }
            ccrdsla.move("ERRMSG", wsReturnMsg);
            ccrdsla.move("INFOMSG", wsInfoMsg);
        }

        // ------------------------------------------------------------ 1300-SETUP-SCREEN-ATTRS, COCRDSLC.cbl:502-560
        void setupScreenAttrs() {
            // PROTECT OR UNPROTECT BASED ON CONTEXT
            if (fromTheList()) {
                ccrdsla.setAttribute("ACCTSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
                ccrdsla.setAttribute("CARDSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
            } else {
                ccrdsla.setAttribute("ACCTSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                ccrdsla.setAttribute("CARDSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
            }

            // POSITION CURSOR
            if (wsEditAcctFlag.equals("0") || wsEditAcctFlag.equals(" ")) {
                ccrdsla.setLength("ACCTSID", -1);
            } else if (wsEditCardFlag.equals("0") || wsEditCardFlag.equals(" ")) {
                ccrdsla.setLength("CARDSID", -1);
            } else {
                ccrdsla.setLength("ACCTSID", -1);
            }

            // SETUP COLOR
            if (fromTheList()) {
                ccrdsla.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHDFCOL);
                ccrdsla.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHDFCOL);
            }
            if (wsEditAcctFlag.equals("0")) {
                ccrdsla.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditCardFlag.equals("0")) {
                ccrdsla.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditAcctFlag.equals(" ") && pgmReenter()) {
                ccrdsla.move("ACCTSID", "*");
                ccrdsla.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditCardFlag.equals(" ") && pgmReenter()) {
                ccrdsla.move("CARDSID", "*");
                ccrdsla.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsNoInfoMessage()) {
                ccrdsla.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHBMDAR);
            } else {
                ccrdsla.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
            }
        }

        // ------------------------------------------------------------ 1400-SEND-SCREEN, COCRDSLC.cbl:563-580
        void sendScreen() {
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);   // SET CDEMO-PGM-REENTER

            // EXEC CICS SEND MAP(CCARD-NEXT-MAP) MAPSET(CCARD-NEXT-MAPSET) FROM(CCRDSLAO) CURSOR ERASE FREEKB
            //      RESP(WS-RESP-CD); the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "SEND", ccWorkArea.ccardNextMap);
            if (performed(forced)) {
                sends.add(ccrdsla.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 2000-PROCESS-INPUTS, COCRDSLC.cbl:582-595
        void processInputs() {
            receiveMap();
            editMapInputs();
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
        }

        // ------------------------------------------------------------ 2100-RECEIVE-MAP, COCRDSLC.cbl:596-607
        void receiveMap() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CCRDSLAI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "RECEIVE", LIT_THISMAP);
            if (performed(forced)) {
                ccrdsla.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                ccrdsla.setInput(Cics.area(forced, "buffer_fields"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (:583-586)
        }

        // ------------------------------------------------------------ 2200-EDIT-MAP-INPUTS, COCRDSLC.cbl:608-645
        void editMapInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK
            wsEditCardFlag = "1";                             // SET FLG-CARDFILTER-ISVALID
            wsEditAcctFlag = "1";                             // SET FLG-ACCTFILTER-ISVALID

            // REPLACE * WITH LOW-VALUES
            String acctsid = ccrdsla.get("ACCTSID");
            if (acctsid.equals(Text.move("*", acctsid.length())) || Text.isSpaces(acctsid)) {
                ccWorkArea.ccAcctId = Text.lowValues(CcWorkArea.CC_ACCT_ID_LENGTH);
            } else {
                ccWorkArea.ccAcctId = Text.move(acctsid, CcWorkArea.CC_ACCT_ID_LENGTH);
            }
            String cardsid = ccrdsla.get("CARDSID");
            if (cardsid.equals(Text.move("*", cardsid.length())) || Text.isSpaces(cardsid)) {
                ccWorkArea.ccCardNum = Text.lowValues(CcWorkArea.CC_CARD_NUM_LENGTH);
            } else {
                ccWorkArea.ccCardNum = Text.move(cardsid, CcWorkArea.CC_CARD_NUM_LENGTH);
            }

            // INDIVIDUAL FIELD EDITS
            editAccount();
            editCard();

            // CROSS FIELD EDITS
            if (wsEditAcctFlag.equals(" ") && wsEditCardFlag.equals(" ")) {
                wsReturnMsg = NO_SEARCH_CRITERIA_RECEIVED;
            }
        }

        // ------------------------------------------------------------ 2210-EDIT-ACCOUNT, COCRDSLC.cbl:647-683
        void editAccount() {
            wsEditAcctFlag = "0";                             // SET FLG-ACCTFILTER-NOT-OK

            // Not supplied
            if (Text.isLowValues(ccWorkArea.ccAcctId) || Text.isSpaces(ccWorkArea.ccAcctId) || ccWorkArea.ccAcctIdNEqualsZeros()) {
                wsInputFlag = "1";
                wsEditAcctFlag = " ";                         // SET FLG-ACCTFILTER-BLANK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_PROMPT_FOR_ACCT;
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                return;                                       // GO TO 2210-EDIT-ACCOUNT-EXIT
            }
            // Not numeric, not 11 characters
            if (!ccWorkArea.ccAcctIdIsNumeric()) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = Text.move("ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER", 75);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, ccWorkArea.ccAcctId);   // 11 digits
                wsEditAcctFlag = "1";
            }
        }

        // ------------------------------------------------------------ 2220-EDIT-CARD, COCRDSLC.cbl:685-724
        void editCard() {
            wsEditCardFlag = "0";                             // SET FLG-CARDFILTER-NOT-OK

            // Not supplied
            if (Text.isLowValues(ccWorkArea.ccCardNum) || Text.isSpaces(ccWorkArea.ccCardNum) || ccWorkArea.ccCardNumNEqualsZeros()) {
                wsInputFlag = "1";
                wsEditCardFlag = " ";                         // SET FLG-CARDFILTER-BLANK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_PROMPT_FOR_CARD;
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
                return;                                       // GO TO 2220-EDIT-CARD-EXIT
            }
            // Not numeric, not 16 characters
            if (!ccWorkArea.ccCardNumIsNumeric()) {
                wsInputFlag = "1";
                wsEditCardFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = Text.move("CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER", 75);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, ccWorkArea.ccCardNum);  // MOVE CC-CARD-NUM-N
                wsEditCardFlag = "1";
            }
        }

        // ------------------------------------------------------------ 9000-READ-DATA, COCRDSLC.cbl:726-734
        void readData() {
            getcardByacctcard();
        }

        // ------------------------------------------------------------ 9100-GETCARD-BYACCTCARD, COCRDSLC.cbl:736-777
        void getcardByacctcard() {
            wsCardRidCardnum = Text.move(ccWorkArea.ccCardNum, 16);

            // EXEC CICS READ FILE(LIT-CARDFILENAME) RIDFLD(WS-CARD-RID-CARDNUM) KEYLENGTH(16) INTO(CARD-RECORD)
            //      LENGTH(LENGTH OF CARD-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CARDFILENAME);
            if (performed(forced)) {
                FileResult<Card> r = CardFiles.cardData(task.database(), LIT_CARDFILENAME.strip(), task.files()).read(wsCardRidCardnum);
                r.record().ifPresent(card -> {
                    cardEmbossedName = Text.move(card.embossedName(), 50);
                    cardExpiraionDate = Text.move(card.expirationDate(), 10);
                    cardActiveStatus = Text.move(card.activeStatus(), 1);
                });
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsInfoMsg = FOUND_CARDS_FOR_ACCOUNT;
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                wsEditCardFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = DID_NOT_FIND_ACCTCARD_COMBO;
                }
            } else {
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsEditAcctFlag = "0";
                }
                errorOpname = Text.move("READ", 8);
                errorFile = Text.move(LIT_CARDFILENAME, 9);
                errorResp = Text.move(unsignedDigits(wsRespCd), 10);     // MOVE S9(09) COMP TO X(10)
                errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                wsReturnMsg = Text.move(wsFileErrorMessage(), 75);
            }
        }

        // ------------------------------------------------------------ SEND-PLAIN-TEXT, COCRDSLC.cbl:838-851
        void sendPlainText() {
            // EXEC CICS SEND TEXT FROM(WS-RETURN-MSG) LENGTH(LENGTH OF WS-RETURN-MSG) ERASE FREEKB
            sends.add(new Reply.Text(wsReturnMsg, Set.of("ERASE", "FREEKB")));
            // EXEC CICS RETURN
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty());
            transferCommarea = Map.of();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ conditions and moves

        /** WS-FILE-ERROR-MESSAGE (:102-121): its FILLERs keep their VALUE, 80 characters. */
        String wsFileErrorMessage() {
            return "File Error: " + errorOpname + " on " + errorFile + " returned RESP " + errorResp + ",RESP2 " + errorResp2
                    + Text.spaces(5);
        }

        boolean inputError() {
            return wsInputFlag.equals("1");
        }

        boolean wsReturnMsgOff() {
            return Text.isSpaces(wsReturnMsg);
        }

        /** 88 WS-NO-INFO-MESSAGE VALUES SPACES LOW-VALUES. */
        boolean wsNoInfoMessage() {
            return Text.isSpaces(wsInfoMsg) || Text.isLowValues(wsInfoMsg);
        }

        boolean pgmEnter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_ENTER);
        }

        boolean pgmReenter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER);
        }

        /** CDEMO-LAST-MAPSET EQUAL LIT-CCLISTMAPSET AND CDEMO-FROM-PROGRAM EQUAL LIT-CCLISTPGM (:505-506, :527-528). */
        boolean fromTheList() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_CCLISTMAPSET)
                    && carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_CCLISTPGM);
        }

        /** {@code field = SPACES OR LOW-VALUES}. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        /** A numeric MOVE of an S9(09) COMP integer to an alphanumeric field: its nine digits, without the sign. */
        private static String unsignedDigits(int value) {
            return NumericEdit.format(BigDecimal.valueOf(value), "9(09)");
        }

        /** A command with RESP is performed when no answer is forced or the forced answer is NORMAL (decision PC1). */
        private static boolean performed(Optional<Responses.Forced> forced) {
            return forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL;
        }
    }
}
