package org.carddemo.cards.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.data.CardFiles;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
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
 * COCRDUPC, the credit card update screen of CardDemo ({@code legacy/app/cbl/COCRDUPC.cbl}), transaction CCUP, map
 * CCRDUPA of map set COCRDUP. One task of the pseudo-conversation: paragraphs and working-storage names are those of the
 * source, in its order.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The test at {@code :388-390} reads CDEMO-FROM-PROGRAM and CDEMO-PGM-CONTEXT of working storage before anything is
 *       moved into them: only EIBCALEN = 0 initializes the commarea (as in COCRDSLC).</li>
 *   <li>The card is read by card number only ({@code :1380-1390}): the account typed is never compared with the card's,
 *       and the REWRITE stores the account typed ({@code :1463}), so a save can move a card to another account.</li>
 *   <li>CCUP-NEW-CVV-CD is set to spaces by every RECEIVE ({@code :586}) and never filled: the REWRITE stores a CVV made
 *       of those bytes ({@code :1464-1465}).</li>
 *   <li>Once the changes are validated (state N), ENTER and PF5 take what is received without editing it again
 *       ({@code :685-692}); a save rewrites even when nothing changed; a message already in WS-RETURN-MSG hides the
 *       lock failure of the READ UPDATE, which is then reported as a success ({@code :1445-1447}, {@code :992-1001}).</li>
 *   <li>The expiry day is never edited, never shown from the new values, and written as received ({@code :621},
 *       {@code :1122-1123}, {@code :1471}).</li>
 * </ul>
 *
 * Not translated, because nothing reads them: WS-UCTRANS, WS-RETURN-FLAG, WS-LONG-MSG, WS-CARD-RID-ACCT-ID, the edit
 * fields of CICS-OUTPUT-EDIT-VARS other than CARD-CVV-CD-X and the expiry date, the literals of COCRDSLC and of the path
 * CARDAIX. Copied and never used: CSMSG01Y, CSUSR01Y, CVCUS01Y.
 */
public final class COCRDUPC implements OnlineProgram {

    // WS-LITERALS, COCRDUPC.cbl:218-263
    static final String LIT_THISPGM = "COCRDUPC";
    static final String LIT_THISTRANID = "CCUP";
    static final String LIT_THISMAPSET = "COCRDUP ";
    static final String LIT_THISMAP = "CCRDUPA";
    static final String LIT_CCLISTPGM = "COCRDLIC";
    static final String LIT_CCLISTMAPSET = "COCRDLI";
    static final String LIT_MENUPGM = "COMEN01C";
    static final String LIT_MENUTRANID = "CM00";
    static final String LIT_CARDFILENAME = "CARDDAT ";
    static final String LIT_ALL_ALPHA_FROM = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    // the 88 levels of WS-INFO-MSG X(40), COCRDUPC.cbl:157-171
    static final String FOUND_CARDS_FOR_ACCOUNT = Text.move("Details of selected card shown above", 40);
    static final String PROMPT_FOR_SEARCH_KEYS = Text.move("Please enter Account and Card Number", 40);
    static final String PROMPT_FOR_CHANGES = Text.move("Update card details presented above.", 40);
    static final String PROMPT_FOR_CONFIRMATION = Text.move("Changes validated.Press F5 to save", 40);
    static final String CONFIRM_UPDATE_SUCCESS = Text.move("Changes committed to database", 40);
    static final String INFORM_FAILURE = Text.move("Changes unsuccessful. Please try again", 40);

    // the 88 levels of WS-RETURN-MSG X(75) the program sets, COCRDUPC.cbl:173-214
    static final String WS_PROMPT_FOR_ACCT = Text.move("Account number not provided", 75);
    static final String WS_PROMPT_FOR_CARD = Text.move("Card number not provided", 75);
    static final String WS_PROMPT_FOR_NAME = Text.move("Card name not provided", 75);
    static final String WS_NAME_MUST_BE_ALPHA = Text.move("Card name can only contain alphabets and spaces", 75);
    static final String NO_SEARCH_CRITERIA_RECEIVED = Text.move("No input received", 75);
    static final String NO_CHANGES_DETECTED = Text.move("No change detected with respect to values fetched.", 75);
    static final String CARD_STATUS_MUST_BE_YES_NO = Text.move("Card Active Status must be Y or N", 75);
    static final String CARD_EXPIRY_MONTH_NOT_VALID = Text.move("Card expiry month must be between 1 and 12", 75);
    static final String CARD_EXPIRY_YEAR_NOT_VALID = Text.move("Invalid card expiry year", 75);
    static final String DID_NOT_FIND_ACCTCARD_COMBO = Text.move("Did not find cards for this search condition", 75);
    static final String COULD_NOT_LOCK_FOR_UPDATE = Text.move("Could not lock record for update", 75);
    static final String DATA_WAS_CHANGED_BEFORE_UPDATE = Text.move("Record changed by some one else. Please review", 75);
    static final String LOCKED_BUT_UPDATE_FAILED = Text.move("Update of record failed", 75);

    // CCUP-CHANGE-ACTION and its 88 levels, COCRDUPC.cbl:276-290
    static final String CCUP_CHANGE_ACTION = "CCUP-CHANGE-ACTION";
    static final String CCUP_SHOW_DETAILS = "S";
    static final String CCUP_CHANGES_NOT_OK = "E";
    static final String CCUP_CHANGES_OK_NOT_CONFIRMED = "N";
    static final String CCUP_CHANGES_OKAYED_AND_DONE = "C";
    static final String CCUP_CHANGES_OKAYED_LOCK_ERROR = "L";
    static final String CCUP_CHANGES_OKAYED_BUT_FAILED = "F";

    static final String CCUP_OLD_ACCTID = "CCUP-OLD-ACCTID";
    static final String CCUP_OLD_CARDID = "CCUP-OLD-CARDID";
    static final String CCUP_OLD_CVV_CD = "CCUP-OLD-CVV-CD";
    static final String CCUP_OLD_CRDNAME = "CCUP-OLD-CRDNAME";
    static final String CCUP_OLD_EXPYEAR = "CCUP-OLD-EXPYEAR";
    static final String CCUP_OLD_EXPMON = "CCUP-OLD-EXPMON";
    static final String CCUP_OLD_EXPDAY = "CCUP-OLD-EXPDAY";
    static final String CCUP_OLD_CRDSTCD = "CCUP-OLD-CRDSTCD";
    static final String CCUP_NEW_ACCTID = "CCUP-NEW-ACCTID";
    static final String CCUP_NEW_CARDID = "CCUP-NEW-CARDID";
    static final String CCUP_NEW_CVV_CD = "CCUP-NEW-CVV-CD";
    static final String CCUP_NEW_CRDNAME = "CCUP-NEW-CRDNAME";
    static final String CCUP_NEW_EXPYEAR = "CCUP-NEW-EXPYEAR";
    static final String CCUP_NEW_EXPMON = "CCUP-NEW-EXPMON";
    static final String CCUP_NEW_EXPDAY = "CCUP-NEW-EXPDAY";
    static final String CCUP_NEW_CRDSTCD = "CCUP-NEW-CRDSTCD";
    static final String CARD_UPDATE_NUM = "CARD-UPDATE-NUM";
    static final String CARD_UPDATE_ACCT_ID = "CARD-UPDATE-ACCT-ID";
    static final String CARD_UPDATE_CVV_CD = "CARD-UPDATE-CVV-CD";
    static final String CARD_UPDATE_EMBOSSED_NAME = "CARD-UPDATE-EMBOSSED-NAME";
    static final String CARD_UPDATE_EXPIRAION_DATE = "CARD-UPDATE-EXPIRAION-DATE";
    static final String CARD_UPDATE_ACTIVE_STATUS = "CARD-UPDATE-ACTIVE-STATUS";
    static final String CARD_UPDATE_FILLER = "FILLER";

    /** The commarea after CARDDEMO-COMMAREA: WS-THIS-PROGCOMMAREA, COCRDUPC.cbl:274-321, by elementary field. */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = new Commarea.Layout(List.of(
            Commarea.Field.alphanumeric(CCUP_CHANGE_ACTION, 1).withValue(Text.lowValues(1)),     // VALUE LOW-VALUES
            Commarea.Field.alphanumeric(CCUP_OLD_ACCTID, 11),
            Commarea.Field.alphanumeric(CCUP_OLD_CARDID, 16),
            Commarea.Field.alphanumeric(CCUP_OLD_CVV_CD, 3),
            Commarea.Field.alphanumeric(CCUP_OLD_CRDNAME, 50),
            Commarea.Field.alphanumeric(CCUP_OLD_EXPYEAR, 4),
            Commarea.Field.alphanumeric(CCUP_OLD_EXPMON, 2),
            Commarea.Field.alphanumeric(CCUP_OLD_EXPDAY, 2),
            Commarea.Field.alphanumeric(CCUP_OLD_CRDSTCD, 1),
            Commarea.Field.alphanumeric(CCUP_NEW_ACCTID, 11),
            Commarea.Field.alphanumeric(CCUP_NEW_CARDID, 16),
            Commarea.Field.alphanumeric(CCUP_NEW_CVV_CD, 3),
            Commarea.Field.alphanumeric(CCUP_NEW_CRDNAME, 50),
            Commarea.Field.alphanumeric(CCUP_NEW_EXPYEAR, 4),
            Commarea.Field.alphanumeric(CCUP_NEW_EXPMON, 2),
            Commarea.Field.alphanumeric(CCUP_NEW_EXPDAY, 2),
            Commarea.Field.alphanumeric(CCUP_NEW_CRDSTCD, 1),
            Commarea.Field.alphanumeric(CARD_UPDATE_NUM, 16),
            Commarea.Field.of(CARD_UPDATE_ACCT_ID, "9(11)", Usage.DISPLAY),
            Commarea.Field.of(CARD_UPDATE_CVV_CD, "9(03)", Usage.DISPLAY),
            Commarea.Field.alphanumeric(CARD_UPDATE_EMBOSSED_NAME, 50),
            Commarea.Field.alphanumeric(CARD_UPDATE_EXPIRAION_DATE, 10),
            Commarea.Field.alphanumeric(CARD_UPDATE_ACTIVE_STATUS, 1),
            Commarea.Field.alphanumeric(CARD_UPDATE_FILLER, 59)));

    /**
     * The groups of WS-THIS-PROGCOMMAREA ({@code :275-321}), by their elementary fields in order: the scenarios state
     * the area by group as well as by field (CCUP-OLD-CARDDATA, CCUP-OLD-DETAILS), so a group received is laid over its
     * fields and every group is passed on, as the bytes of the commarea hold both.
     */
    static final Map<String, List<String>> GROUPS = groups();

    private static Map<String, List<String>> groups() {
        Map<String, List<String>> g = new LinkedHashMap<>();
        g.put("CARD-UPDATE-SCREEN-DATA", List.of(CCUP_CHANGE_ACTION));
        for (String age : List.of("OLD", "NEW")) {
            String p = "CCUP-" + age + "-";
            List<String> date = List.of(p + "EXPYEAR", p + "EXPMON", p + "EXPDAY");
            List<String> cardData = new ArrayList<>();
            cardData.add(p + "CRDNAME");
            cardData.addAll(date);
            cardData.add(p + "CRDSTCD");
            List<String> details = new ArrayList<>(List.of(p + "ACCTID", p + "CARDID", p + "CVV-CD"));
            details.addAll(cardData);
            g.put(p + "DETAILS", List.copyOf(details));
            g.put(p + "CARDDATA", List.copyOf(cardData));
            g.put(p + "EXPIRAION-DATE", date);
        }
        g.put("CARD-UPDATE-RECORD", List.of(CARD_UPDATE_NUM, CARD_UPDATE_ACCT_ID, CARD_UPDATE_CVV_CD, CARD_UPDATE_EMBOSSED_NAME,
                CARD_UPDATE_EXPIRAION_DATE, CARD_UPDATE_ACTIVE_STATUS, CARD_UPDATE_FILLER));
        return g;
    }

    /**
     * The two REDEFINES the 88 levels VALID-MONTH and VALID-YEAR are tested on ({@code :92-99}), held as DISPLAY fields so
     * that the shared reading of a DISPLAY field holding bytes that are not digits applies (decision S12).
     */
    static final Commarea.Layout NUMERIC_CHECKS = new Commarea.Layout(List.of(
            Commarea.Field.of("CARD-MONTH-CHECK-N", "9(02)", Usage.DISPLAY),
            Commarea.Field.of("CARD-YEAR-CHECK-N", "9(04)", Usage.DISPLAY)));

    @Override
    public String name() {
        return "COCRDUPC";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.main();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (AbendRoutine.Raised abend) {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE), COCRDUPC.cbl:370-372; the routine, :1531-1553
            throw AbendRoutine.run(run.abendData, LIT_THISPGM, AbendRoutine.Form.SEND_ERASE, task.responses(), run.sends);
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (COCRDUPC.cbl:35-359) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, COCRDUPC.cbl:36-214; set as INITIALIZE leaves it by initializeWsMiscStorage()
        int wsRespCd;
        int wsReasCd;
        String wsTranid;
        String wsInputFlag;                // 88 INPUT-OK '0', INPUT-ERROR '1'
        String wsEditAcctFlag;             // 88 FLG-ACCTFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsEditCardFlag;             // 88 FLG-CARDFILTER-...
        String wsEditCardnameFlag;         // 88 FLG-CARDNAME-...
        String wsEditCardstatusFlag;       // 88 FLG-CARDSTATUS-...
        String wsEditCardexpmonFlag;       // 88 FLG-CARDEXPMON-...
        String wsEditCardexpyearFlag;      // 88 FLG-CARDEXPYEAR-...
        String wsPfkFlag;                  // 88 PFK-VALID '0', PFK-INVALID '1'
        String cardNameCheck;              // X(50)
        String flgYesNoCheck;              // X(1), 88 FLG-YES-NO-VALID 'Y', 'N'
        String cardCvvCdX;                 // CARD-CVV-CD-X X(03), redefined by CARD-CVV-CD-N 9(03)
        String cardExpiraionDateX;         // X(10): CARD-EXPIRY-YEAR (1:4), -MONTH (6:2), -DAY (9:2)
        String wsCardRidCardnum;           // X(16)
        String errorOpname;
        String errorFile;
        String errorResp;
        String errorResp2;
        String wsInfoMsg;                  // X(40)
        String wsReturnMsg;                // X(75)

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();
        final Commarea numericChecks = NUMERIC_CHECKS.newArea();
        final SymbolicMap ccrdupa = SymbolicMap.of("CCRDUPA");                            // COPY COCRDUP
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y
        final AbendData abendData = new AbendData();                                      // COPY CSMSG02Y
        // COPY CVACT02Y, CARD-RECORD: working storage without VALUE
        String cardNum = Text.lowValues(16);
        String cardAcctId = Text.lowValues(11);
        String cardCvvCd = Text.lowValues(3);
        String cardEmbossedName = Text.lowValues(50);
        String cardExpiraionDate = Text.lowValues(10);
        String cardActiveStatus = Text.lowValues(1);

        final Task task;
        KeyedFile<String, Card> cardFile;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            initializeWsMiscStorage();
        }

        /** INITIALIZE WS-MISC-STORAGE: PIC X to spaces, numeric to zero; the FILLERs keep their VALUE. */
        void initializeWsMiscStorage() {
            wsRespCd = 0;
            wsReasCd = 0;
            wsTranid = Text.spaces(4);
            wsInputFlag = " ";
            wsEditAcctFlag = " ";
            wsEditCardFlag = " ";
            wsEditCardnameFlag = " ";
            wsEditCardstatusFlag = " ";
            wsEditCardexpmonFlag = " ";
            wsEditCardexpyearFlag = " ";
            wsPfkFlag = " ";
            cardNameCheck = Text.spaces(50);
            flgYesNoCheck = " ";
            numericChecks.move("CARD-MONTH-CHECK-N", Text.spaces(2));
            numericChecks.move("CARD-YEAR-CHECK-N", Text.spaces(4));
            cardCvvCdX = Text.spaces(3);
            cardExpiraionDateX = Text.spaces(10);
            wsCardRidCardnum = Text.spaces(16);
            errorOpname = Text.spaces(8);
            errorFile = Text.spaces(9);
            errorResp = Text.spaces(10);
            errorResp2 = Text.spaces(10);
            wsInfoMsg = Text.spaces(40);
            wsReturnMsg = Text.spaces(75);
        }

        // ------------------------------------------------------------ 0000-MAIN, COCRDUPC.cbl:367-544
        void main() {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE): COCRDUPC.handle catches AbendRoutine.Raised
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA
            initializeWsMiscStorage();
            wsTranid = LIT_THISTRANID;
            wsReturnMsg = Text.spaces(75);                   // SET WS-RETURN-MSG-OFF TO TRUE

            // the second condition reads working storage before the MOVE below: LOW-VALUES in a new task
            if (task.commarea().isEmpty() || (carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_MENUPGM) && !pgmReenter())) {
                carddemoCommarea.initialize();
                initializeThisProgcommarea();
                setPgmEnter();
                setChangeAction(Text.lowValues(1));          // SET CCUP-DETAILS-NOT-FETCHED TO TRUE
            } else {
                carddemoCommarea.receive(task.commarea().get());   // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                receiveThisProgcommarea(task.commarea().get());    // the bytes after it
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            if (aid(CcWorkArea.CCARD_AID_ENTER) || aid(CcWorkArea.CCARD_AID_PFK03)
                    || (aid(CcWorkArea.CCARD_AID_PFK05) && changeActionIs(CCUP_CHANGES_OK_NOT_CONFIRMED))
                    || (aid(CcWorkArea.CCARD_AID_PFK12) && !detailsNotFetched())) {
                wsPfkFlag = "0";
            }
            if (wsPfkFlag.equals("1")) {
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
            }

            if (aid(CcWorkArea.CCARD_AID_PFK03)
                    || (changeActionIs(CCUP_CHANGES_OKAYED_AND_DONE) && lastMapsetIsList())
                    || (changesFailed() && lastMapsetIsList())) {
                // USER PRESSES PF03 TO EXIT OR USER IS DONE WITH UPDATE: XCTL TO CALLING PROGRAM OR MAIN MENU
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_PFK03);
                String fromTranid = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, empty(fromTranid) ? LIT_MENUTRANID : fromTranid);
                String fromProgram = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, empty(fromProgram) ? LIT_MENUPGM : fromProgram);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);

                if (lastMapsetIsList()) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
                }

                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);

                task.unitOfWork().commit();                  // EXEC CICS SYNCPOINT
                // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                        Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
                transferCommarea = carddemoCommarea.asMap();
                throw new TaskEnd();
            } else if ((pgmEnter() && carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_CCLISTPGM))
                    || (aid(CcWorkArea.CCARD_AID_PFK12) && carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_CCLISTPGM))) {
                // USER CAME FROM CREDIT CARD LIST SCREEN: FETCH THE ASSOCIATED CARD DETAILS FOR UPDATE
                setPgmReenter();
                wsInputFlag = "0";
                wsEditAcctFlag = "1";
                wsEditCardFlag = "1";
                ccWorkArea.moveToCcAcctIdN(carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_ACCT_ID, CcWorkArea.CC_ACCT_ID_LENGTH));
                ccWorkArea.moveToCcCardNumN(carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_CARD_NUM, CcWorkArea.CC_CARD_NUM_LENGTH));
                readData();
                setChangeAction(CCUP_SHOW_DETAILS);
                sendMap();
                commonReturn();
            } else if ((detailsNotFetched() && pgmEnter())
                    || (carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_MENUPGM) && !pgmReenter())) {
                // FRESH ENTRY INTO PROGRAM: ASK THE USER FOR THE KEYS TO FETCH CARD TO BE UPDATED
                initializeThisProgcommarea();
                sendMap();
                setPgmReenter();
                setChangeAction(Text.lowValues(1));
                commonReturn();
            } else if (changeActionIs(CCUP_CHANGES_OKAYED_AND_DONE) || changesFailed()) {
                // CARD DATA CHANGES REVIEWED, OKAYED AND DONE (OR FAILED): ASK THE USER FOR FRESH SEARCH CRITERIA
                initializeThisProgcommarea();
                initializeWsMiscStorage();
                carddemoCommarea.initialize(CardDemoCommarea.CDEMO_ACCT_ID, CardDemoCommarea.CDEMO_CARD_NUM);
                setPgmEnter();
                sendMap();
                setPgmReenter();
                setChangeAction(Text.lowValues(1));
                commonReturn();
            } else {
                // CARD DATA HAS BEEN PRESENTED TO USER: CHECK THE USER INPUTS, DECIDE WHAT TO DO
                processInputs();
                decideAction();
                sendMap();
                commonReturn();
            }
        }

        // ------------------------------------------------------------ COMMON-RETURN, COCRDUPC.cbl:546-559
        void commonReturn() {
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            // MOVE CARDDEMO-COMMAREA TO WS-COMMAREA, then WS-THIS-PROGCOMMAREA after it
            Map<String, String> wsCommarea = new LinkedHashMap<>(carddemoCommarea.asMap());
            wsCommarea.putAll(wsThisProgcommarea.asMap());
            GROUPS.keySet().forEach(g -> wsCommarea.put(g, group(g)));
            // EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) LENGTH(LENGTH OF WS-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(LIT_THISTRANID));
            transferCommarea = wsCommarea;
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ 1000-PROCESS-INPUTS, COCRDUPC.cbl:564-577
        void processInputs() {
            receiveMap();
            editMapInputs();
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
        }

        // ------------------------------------------------------------ 1100-RECEIVE-MAP, COCRDUPC.cbl:578-640
        void receiveMap() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CCRDUPAI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "RECEIVE", LIT_THISMAP);
            if (performed(forced)) {
                ccrdupa.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                ccrdupa.setInput(Cics.area(forced, "post_command_fields"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE

            initializeGroup("CCUP-NEW-DETAILS");

            // REPLACE * WITH LOW-VALUES
            String acctsid = ccrdupa.get("ACCTSID");
            if (starOrSpaces(acctsid)) {
                ccWorkArea.ccAcctId = Text.lowValues(CcWorkArea.CC_ACCT_ID_LENGTH);
                move(CCUP_NEW_ACCTID, Text.lowValues(11));
            } else {
                ccWorkArea.ccAcctId = Text.move(acctsid, CcWorkArea.CC_ACCT_ID_LENGTH);
                move(CCUP_NEW_ACCTID, acctsid);
            }

            String cardsid = ccrdupa.get("CARDSID");
            if (starOrSpaces(cardsid)) {
                ccWorkArea.ccCardNum = Text.lowValues(CcWorkArea.CC_CARD_NUM_LENGTH);
                move(CCUP_NEW_CARDID, Text.lowValues(16));
            } else {
                ccWorkArea.ccCardNum = Text.move(cardsid, CcWorkArea.CC_CARD_NUM_LENGTH);
                move(CCUP_NEW_CARDID, cardsid);
            }

            receiveOrLowValues("CRDNAME", CCUP_NEW_CRDNAME, 50);
            receiveOrLowValues("CRDSTCD", CCUP_NEW_CRDSTCD, 1);
            move(CCUP_NEW_EXPDAY, ccrdupa.get("EXPDAY"));
            receiveOrLowValues("EXPMON", CCUP_NEW_EXPMON, 2);
            receiveOrLowValues("EXPYEAR", CCUP_NEW_EXPYEAR, 4);
        }

        /** {@code IF <field>I = '*' OR <field>I = SPACES MOVE LOW-VALUES TO target ELSE MOVE <field>I TO target}. */
        private void receiveOrLowValues(String mapField, String target, int length) {
            String v = ccrdupa.get(mapField);
            move(target, starOrSpaces(v) ? Text.lowValues(length) : v);
        }

        // ------------------------------------------------------------ 1200-EDIT-MAP-INPUTS, COCRDUPC.cbl:641-719
        void editMapInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK

            if (detailsNotFetched()) {
                // VALIDATE THE SEARCH KEYS
                editAccount();
                editCard();
                moveGroup("CCUP-NEW-CARDDATA", Text.lowValues(groupLength("CCUP-NEW-CARDDATA")));
                // IF THE SEARCH CONDITIONS HAVE PROBLEMS SKIP OTHER EDITS
                if (wsEditAcctFlag.equals(" ") && wsEditCardFlag.equals(" ")) {
                    wsReturnMsg = NO_SEARCH_CRITERIA_RECEIVED;
                }
                return;                                       // GO TO 1200-EDIT-MAP-INPUTS-EXIT
            }

            // SEARCH KEYS ALREADY VALIDATED AND DATA FETCHED
            wsInfoMsg = FOUND_CARDS_FOR_ACCOUNT;
            wsEditAcctFlag = "1";
            wsEditCardFlag = "1";
            carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, get(CCUP_OLD_ACCTID));
            carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, get(CCUP_OLD_CARDID));
            cardEmbossedName = get(CCUP_OLD_CRDNAME);
            cardActiveStatus = get(CCUP_OLD_CRDSTCD);
            cardExpiraionDateX = cardExpiraionDateX.substring(0, 8) + get(CCUP_OLD_EXPDAY);                       // CARD-EXPIRY-DAY
            cardExpiraionDateX = cardExpiraionDateX.substring(0, 5) + get(CCUP_OLD_EXPMON) + cardExpiraionDateX.substring(7);   // -MONTH
            cardExpiraionDateX = get(CCUP_OLD_EXPYEAR) + cardExpiraionDateX.substring(4);                         // -YEAR

            // NEW DATA IS SAME AS OLD DATA
            if (Functions.upperCase(group("CCUP-NEW-CARDDATA")).equals(Functions.upperCase(group("CCUP-OLD-CARDDATA")))) {
                wsReturnMsg = NO_CHANGES_DETECTED;
            }

            if (wsReturnMsg.equals(NO_CHANGES_DETECTED) || changeActionIs(CCUP_CHANGES_OK_NOT_CONFIRMED)
                    || changeActionIs(CCUP_CHANGES_OKAYED_AND_DONE)) {
                wsEditCardnameFlag = "1";
                wsEditCardstatusFlag = "1";
                wsEditCardexpmonFlag = "1";
                wsEditCardexpyearFlag = "1";
                return;                                       // GO TO 1200-EDIT-MAP-INPUTS-EXIT
            }

            setChangeAction(CCUP_CHANGES_NOT_OK);
            editName();
            editCardstatus();
            editExpiryMon();
            editExpiryYear();
            if (!inputError()) {
                setChangeAction(CCUP_CHANGES_OK_NOT_CONFIRMED);
            }
        }

        // ------------------------------------------------------------ 1210-EDIT-ACCOUNT, COCRDUPC.cbl:721-760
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
                move(CCUP_NEW_ACCTID, Text.lowValues(11));
                return;                                       // GO TO 1210-EDIT-ACCOUNT-EXIT
            }
            // Not numeric, not 11 characters
            if (!ccWorkArea.ccAcctIdIsNumeric()) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = Text.move("ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER", 75);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                move(CCUP_NEW_ACCTID, Text.lowValues(11));
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, ccWorkArea.ccAcctId);   // 11 digits
                move(CCUP_NEW_ACCTID, ccWorkArea.ccAcctId);
                wsEditAcctFlag = "1";
            }
        }

        // ------------------------------------------------------------ 1220-EDIT-CARD, COCRDUPC.cbl:762-804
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
                move(CCUP_NEW_CARDID, "0".repeat(16));        // MOVE ZEROES TO CCUP-NEW-CARDID X(16)
                return;                                       // GO TO 1220-EDIT-CARD-EXIT
            }
            // Not numeric, not 16 characters
            if (!ccWorkArea.ccCardNumIsNumeric()) {
                wsInputFlag = "1";
                wsEditCardFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = Text.move("CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER", 75);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
                move(CCUP_NEW_CARDID, Text.lowValues(16));
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, ccWorkArea.ccCardNum);  // MOVE CC-CARD-NUM-N
                move(CCUP_NEW_CARDID, ccWorkArea.ccCardNum);
                wsEditCardFlag = "1";
            }
        }

        // ------------------------------------------------------------ 1230-EDIT-NAME, COCRDUPC.cbl:806-843
        void editName() {
            wsEditCardnameFlag = "0";                         // SET FLG-CARDNAME-NOT-OK

            // Not supplied
            String name = get(CCUP_NEW_CRDNAME);
            if (Text.isLowValues(name) || Text.isSpaces(name) || name.equals("0".repeat(50))) {
                wsInputFlag = "1";
                wsEditCardnameFlag = " ";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_PROMPT_FOR_NAME;
                }
                return;
            }

            // Only Alphabets and space allowed: INSPECT CARD-NAME-CHECK CONVERTING LIT-ALL-ALPHA-FROM TO LIT-ALL-SPACES-TO
            cardNameCheck = name;
            StringBuilder converted = new StringBuilder(cardNameCheck.length());
            for (char c : cardNameCheck.toCharArray()) {
                converted.append(LIT_ALL_ALPHA_FROM.indexOf(c) >= 0 ? ' ' : c);
            }
            cardNameCheck = converted.toString();

            if (Functions.length(Functions.trim(cardNameCheck)) != 0) {
                wsInputFlag = "1";
                wsEditCardnameFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_NAME_MUST_BE_ALPHA;
                }
                return;
            }
            wsEditCardnameFlag = "1";
        }

        // ------------------------------------------------------------ 1240-EDIT-CARDSTATUS, COCRDUPC.cbl:845-876
        void editCardstatus() {
            wsEditCardstatusFlag = "0";

            // Not supplied
            String status = get(CCUP_NEW_CRDSTCD);
            if (Text.isLowValues(status) || Text.isSpaces(status) || status.equals("0")) {
                wsInputFlag = "1";
                wsEditCardstatusFlag = " ";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = CARD_STATUS_MUST_BE_YES_NO;
                }
                return;
            }

            flgYesNoCheck = status;
            if (flgYesNoCheck.equals("Y") || flgYesNoCheck.equals("N")) {       // 88 FLG-YES-NO-VALID
                wsEditCardstatusFlag = "1";
            } else {
                wsInputFlag = "1";
                wsEditCardstatusFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = CARD_STATUS_MUST_BE_YES_NO;
                }
            }
        }

        // ------------------------------------------------------------ 1250-EDIT-EXPIRY-MON, COCRDUPC.cbl:877-912
        void editExpiryMon() {
            wsEditCardexpmonFlag = "0";

            // Not supplied
            String month = get(CCUP_NEW_EXPMON);
            if (Text.isLowValues(month) || Text.isSpaces(month) || month.equals("00")) {
                wsInputFlag = "1";
                wsEditCardexpmonFlag = " ";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = CARD_EXPIRY_MONTH_NOT_VALID;
                }
                return;
            }

            // Must be numeric, must be 1 to 12
            numericChecks.move("CARD-MONTH-CHECK-N", month);
            if (within("CARD-MONTH-CHECK-N", 1, 12)) {                           // 88 VALID-MONTH VALUES 1 THRU 12
                wsEditCardexpmonFlag = "1";
            } else {
                wsInputFlag = "1";
                wsEditCardexpmonFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = CARD_EXPIRY_MONTH_NOT_VALID;
                }
            }
        }

        // ------------------------------------------------------------ 1260-EDIT-EXPIRY-YEAR, COCRDUPC.cbl:913-947
        void editExpiryYear() {
            // Not supplied
            String year = get(CCUP_NEW_EXPYEAR);
            if (Text.isLowValues(year) || Text.isSpaces(year) || year.equals("0000")) {
                wsInputFlag = "1";
                wsEditCardexpyearFlag = " ";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = CARD_EXPIRY_YEAR_NOT_VALID;
                }
                return;
            }

            wsEditCardexpyearFlag = "0";
            numericChecks.move("CARD-YEAR-CHECK-N", year);
            if (within("CARD-YEAR-CHECK-N", 1950, 2099)) {                       // 88 VALID-YEAR VALUES 1950 THRU 2099
                wsEditCardexpyearFlag = "1";
            } else {
                wsInputFlag = "1";
                wsEditCardexpyearFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = CARD_EXPIRY_YEAR_NOT_VALID;
                }
            }
        }

        // ------------------------------------------------------------ 2000-DECIDE-ACTION, COCRDUPC.cbl:948-1031
        void decideAction() {
            if (detailsNotFetched() || aid(CcWorkArea.CCARD_AID_PFK12)) {
                // NO DETAILS SHOWN, OR CHANGES MADE BUT USER CANCELS: GET THEM
                if (wsEditAcctFlag.equals("1") && wsEditCardFlag.equals("1")) {
                    readData();
                    if (wsInfoMsg.equals(FOUND_CARDS_FOR_ACCOUNT)) {
                        setChangeAction(CCUP_SHOW_DETAILS);
                    }
                }
            } else if (changeActionIs(CCUP_SHOW_DETAILS)) {
                // DETAILS SHOWN: CHECK CHANGES AND ASK CONFIRMATION IF GOOD
                if (!(inputError() || wsReturnMsg.equals(NO_CHANGES_DETECTED))) {
                    setChangeAction(CCUP_CHANGES_OK_NOT_CONFIRMED);
                }
            } else if (changeActionIs(CCUP_CHANGES_NOT_OK)) {
                // DETAILS SHOWN BUT INPUT EDIT ERRORS FOUND
            } else if (changeActionIs(CCUP_CHANGES_OK_NOT_CONFIRMED) && aid(CcWorkArea.CCARD_AID_PFK05)) {
                // CONFIRMATION GIVEN: SAVE THE CHANGES
                writeProcessing();
                if (wsReturnMsg.equals(COULD_NOT_LOCK_FOR_UPDATE)) {
                    setChangeAction(CCUP_CHANGES_OKAYED_LOCK_ERROR);
                } else if (wsReturnMsg.equals(LOCKED_BUT_UPDATE_FAILED)) {
                    setChangeAction(CCUP_CHANGES_OKAYED_BUT_FAILED);
                } else if (wsReturnMsg.equals(DATA_WAS_CHANGED_BEFORE_UPDATE)) {
                    setChangeAction(CCUP_SHOW_DETAILS);
                } else {
                    setChangeAction(CCUP_CHANGES_OKAYED_AND_DONE);
                }
            } else if (changeActionIs(CCUP_CHANGES_OK_NOT_CONFIRMED)) {
                // CONFIRMATION NOT GIVEN: SHOW DETAILS AGAIN
            } else if (changeActionIs(CCUP_CHANGES_OKAYED_AND_DONE)) {
                // SHOW CONFIRMATION. GO BACK TO SQUARE 1 (no path reaches it: 0000-MAIN handles state C before)
                setChangeAction(CCUP_SHOW_DETAILS);
                if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID))) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_STATUS, Text.lowValues(1));
                }
            } else {
                abendData.moveAbendCulprit(LIT_THISPGM);
                abendData.moveAbendCode("0001");
                abendData.moveAbendReason("");
                abendData.moveAbendMsg("UNEXPECTED DATA SCENARIO");
                // PERFORM ABEND-ROUTINE THRU ABEND-ROUTINE-EXIT
                throw AbendRoutine.run(abendData, LIT_THISPGM, AbendRoutine.Form.SEND_ERASE, task.responses(), sends);
            }
        }

        // ------------------------------------------------------------ 3000-SEND-MAP, COCRDUPC.cbl:1035-1050
        void sendMap() {
            screenInit();
            setupScreenVars();
            setupInfomsg();
            setupScreenAttrs();
            sendScreen();
        }

        // ------------------------------------------------------------ 3100-SCREEN-INIT, COCRDUPC.cbl:1052-1080
        void screenInit() {
            ccrdupa.lowValues();                                         // MOVE LOW-VALUES TO CCRDUPAO
            wsDateTime.moveCurrentDate(task.clock());

            ccrdupa.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            ccrdupa.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            ccrdupa.move("TRNNAME", LIT_THISTRANID);
            ccrdupa.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            ccrdupa.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            ccrdupa.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ 3200-SETUP-SCREEN-VARS, COCRDUPC.cbl:1082-1137
        void setupScreenVars() {
            if (pgmEnter()) {
                return;                                                  // INITIALIZE SEARCH CRITERIA: CONTINUE
            }
            ccrdupa.move("ACCTSID", ccWorkArea.ccAcctIdNEqualsZeros() ? Text.lowValues(11) : ccWorkArea.ccAcctId);
            ccrdupa.move("CARDSID", ccWorkArea.ccCardNumNEqualsZeros() ? Text.lowValues(16) : ccWorkArea.ccCardNum);

            if (detailsNotFetched()) {
                for (String f : List.of("CRDNAME", "CRDSTCD", "EXPDAY", "EXPMON", "EXPYEAR")) {
                    ccrdupa.move(f, Text.lowValues(ccrdupa.get(f).length()));
                }
            } else if (changeActionIs(CCUP_SHOW_DETAILS)) {
                showOldValues();
            } else if (changesMade()) {
                ccrdupa.move("CRDNAME", get(CCUP_NEW_CRDNAME));
                ccrdupa.move("CRDSTCD", get(CCUP_NEW_CRDSTCD));
                ccrdupa.move("EXPMON", get(CCUP_NEW_EXPMON));
                ccrdupa.move("EXPYEAR", get(CCUP_NEW_EXPYEAR));
                // MOVE OLD VALUES TO NON-DISPLAY FIELDS THAT WE ARE NOT ALLOWING USER TO CHANGE (FOR NOW)
                ccrdupa.move("EXPDAY", get(CCUP_OLD_EXPDAY));
            } else {
                showOldValues();
            }
        }

        private void showOldValues() {
            ccrdupa.move("CRDNAME", get(CCUP_OLD_CRDNAME));
            ccrdupa.move("CRDSTCD", get(CCUP_OLD_CRDSTCD));
            ccrdupa.move("EXPDAY", get(CCUP_OLD_EXPDAY));
            ccrdupa.move("EXPMON", get(CCUP_OLD_EXPMON));
            ccrdupa.move("EXPYEAR", get(CCUP_OLD_EXPYEAR));
        }

        // ------------------------------------------------------------ 3250-SETUP-INFOMSG, COCRDUPC.cbl:1138-1167
        void setupInfomsg() {
            if (pgmEnter()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (detailsNotFetched()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (changeActionIs(CCUP_SHOW_DETAILS)) {
                wsInfoMsg = FOUND_CARDS_FOR_ACCOUNT;
            } else if (changeActionIs(CCUP_CHANGES_NOT_OK)) {
                wsInfoMsg = PROMPT_FOR_CHANGES;
            } else if (changeActionIs(CCUP_CHANGES_OK_NOT_CONFIRMED)) {
                wsInfoMsg = PROMPT_FOR_CONFIRMATION;
            } else if (changeActionIs(CCUP_CHANGES_OKAYED_AND_DONE)) {
                wsInfoMsg = CONFIRM_UPDATE_SUCCESS;
            } else if (changeActionIs(CCUP_CHANGES_OKAYED_LOCK_ERROR)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (changeActionIs(CCUP_CHANGES_OKAYED_BUT_FAILED)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (wsNoInfoMessage()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            }
            ccrdupa.move("INFOMSG", wsInfoMsg);
            ccrdupa.move("ERRMSG", wsReturnMsg);
        }

        // ------------------------------------------------------------ 3300-SETUP-SCREEN-ATTRS, COCRDUPC.cbl:1168-1321
        void setupScreenAttrs() {
            // PROTECT OR UNPROTECT BASED ON CONTEXT (EXPDAYA is commented out in every branch)
            if (detailsNotFetched()) {
                attribute(Dfhbmsca.DFHBMFSE, "ACCTSID", "CARDSID");
                attribute(Dfhbmsca.DFHBMPRF, "CRDNAME", "CRDSTCD", "EXPMON", "EXPYEAR");
            } else if (changeActionIs(CCUP_SHOW_DETAILS) || changeActionIs(CCUP_CHANGES_NOT_OK)) {
                attribute(Dfhbmsca.DFHBMPRF, "ACCTSID", "CARDSID");
                attribute(Dfhbmsca.DFHBMFSE, "CRDNAME", "CRDSTCD", "EXPMON", "EXPYEAR");
            } else if (changeActionIs(CCUP_CHANGES_OK_NOT_CONFIRMED) || changeActionIs(CCUP_CHANGES_OKAYED_AND_DONE)) {
                attribute(Dfhbmsca.DFHBMPRF, "ACCTSID", "CARDSID", "CRDNAME", "CRDSTCD", "EXPMON", "EXPYEAR");
            } else {
                attribute(Dfhbmsca.DFHBMFSE, "ACCTSID", "CARDSID");
                attribute(Dfhbmsca.DFHBMPRF, "CRDNAME", "CRDSTCD", "EXPMON", "EXPYEAR");
            }

            // POSITION CURSOR
            if (wsInfoMsg.equals(FOUND_CARDS_FOR_ACCOUNT) || wsReturnMsg.equals(NO_CHANGES_DETECTED)) {
                ccrdupa.setLength("CRDNAME", -1);
            } else if (notOkOrBlank(wsEditAcctFlag)) {
                ccrdupa.setLength("ACCTSID", -1);
            } else if (notOkOrBlank(wsEditCardFlag)) {
                ccrdupa.setLength("CARDSID", -1);
            } else if (notOkOrBlank(wsEditCardnameFlag)) {
                ccrdupa.setLength("CRDNAME", -1);
            } else if (notOkOrBlank(wsEditCardstatusFlag)) {
                ccrdupa.setLength("CRDSTCD", -1);
            } else if (notOkOrBlank(wsEditCardexpmonFlag)) {
                ccrdupa.setLength("EXPMON", -1);
            } else if (notOkOrBlank(wsEditCardexpyearFlag)) {
                ccrdupa.setLength("EXPYEAR", -1);
            } else {
                ccrdupa.setLength("ACCTSID", -1);
            }

            // SETUP COLOR
            if (lastMapsetIsList()) {
                ccrdupa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHDFCOL);
                ccrdupa.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHDFCOL);
            }
            if (wsEditAcctFlag.equals("0")) {
                ccrdupa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditAcctFlag.equals(" ") && pgmReenter()) {
                ccrdupa.move("ACCTSID", "*");
                ccrdupa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditCardFlag.equals("0")) {
                ccrdupa.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditCardFlag.equals(" ") && pgmReenter()) {
                ccrdupa.move("CARDSID", "*");
                ccrdupa.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            boolean changesNotOk = changeActionIs(CCUP_CHANGES_NOT_OK);
            detailColour("CRDNAME", wsEditCardnameFlag, changesNotOk);
            detailColour("CRDSTCD", wsEditCardstatusFlag, changesNotOk);
            ccrdupa.setAttribute("EXPDAY", SymbolicMap.Attribute.C, Dfhbmsca.DFHBMDAR);
            detailColour("EXPMON", wsEditCardexpmonFlag, changesNotOk);
            detailColour("EXPYEAR", wsEditCardexpyearFlag, changesNotOk);

            if (wsNoInfoMessage()) {
                ccrdupa.setAttribute("INFOMSG", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMDAR);
            } else {
                ccrdupa.setAttribute("INFOMSG", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMBRY);
            }
            if (wsInfoMsg.equals(PROMPT_FOR_CONFIRMATION)) {
                ccrdupa.setAttribute("FKEYSC", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMBRY);
            }
        }

        private void attribute(String value, String... fields) {
            for (String f : fields) {
                ccrdupa.setAttribute(f, SymbolicMap.Attribute.A, value);
            }
        }

        /** {@code IF FLG-x-NOT-OK AND CCUP-CHANGES-NOT-OK} red; {@code IF FLG-x-BLANK AND CCUP-CHANGES-NOT-OK} '*' and red. */
        private void detailColour(String field, String flag, boolean changesNotOk) {
            if (flag.equals("0") && changesNotOk) {
                ccrdupa.setAttribute(field, SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (flag.equals(" ") && changesNotOk) {
                ccrdupa.move(field, "*");
                ccrdupa.setAttribute(field, SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
        }

        // ------------------------------------------------------------ 3400-SEND-SCREEN, COCRDUPC.cbl:1324-1340
        void sendScreen() {
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);

            // EXEC CICS SEND MAP(CCARD-NEXT-MAP) MAPSET(CCARD-NEXT-MAPSET) FROM(CCRDUPAO) CURSOR ERASE FREEKB
            //      RESP(WS-RESP-CD); the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "SEND", ccWorkArea.ccardNextMap);
            if (performed(forced)) {
                sends.add(ccrdupa.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 9000-READ-DATA, COCRDUPC.cbl:1343-1374
        void readData() {
            initializeGroup("CCUP-OLD-DETAILS");
            move(CCUP_OLD_ACCTID, ccWorkArea.ccAcctId);
            move(CCUP_OLD_CARDID, ccWorkArea.ccCardNum);

            getcardByacctcard();

            if (wsInfoMsg.equals(FOUND_CARDS_FOR_ACCOUNT)) {
                move(CCUP_OLD_CVV_CD, cardCvvCd);
                cardEmbossedName = Functions.upperCase(cardEmbossedName);   // INSPECT ... CONVERTING LIT-LOWER TO LIT-UPPER
                move(CCUP_OLD_CRDNAME, cardEmbossedName);
                move(CCUP_OLD_EXPYEAR, cardExpiraionDate.substring(0, 4));
                move(CCUP_OLD_EXPMON, cardExpiraionDate.substring(5, 7));
                move(CCUP_OLD_EXPDAY, cardExpiraionDate.substring(8, 10));
                move(CCUP_OLD_CRDSTCD, cardActiveStatus);
            }
        }

        // ------------------------------------------------------------ 9100-GETCARD-BYACCTCARD, COCRDUPC.cbl:1376-1417
        void getcardByacctcard() {
            wsCardRidCardnum = Text.move(ccWorkArea.ccCardNum, 16);

            // EXEC CICS READ FILE(LIT-CARDFILENAME) RIDFLD(WS-CARD-RID-CARDNUM) KEYLENGTH(16) INTO(CARD-RECORD)
            //      LENGTH(LENGTH OF CARD-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CARDFILENAME);
            if (performed(forced)) {
                FileResult<Card> r = cardFile().read(wsCardRidCardnum);
                r.record().ifPresent(this::intoCardRecord);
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

        // ------------------------------------------------------------ 9200-WRITE-PROCESSING, COCRDUPC.cbl:1420-1496
        void writeProcessing() {
            wsCardRidCardnum = Text.move(ccWorkArea.ccCardNum, 16);

            // EXEC CICS READ FILE(LIT-CARDFILENAME) UPDATE RIDFLD(WS-CARD-RID-CARDNUM) KEYLENGTH(16) INTO(CARD-RECORD)
            //      LENGTH(LENGTH OF CARD-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CARDFILENAME);
            if (performed(forced)) {
                FileResult<Card> r = cardFile().readForUpdate(wsCardRidCardnum);
                r.record().ifPresent(this::intoCardRecord);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            // Could we lock the record ?
            if (wsRespCd != Dfhresp.NORMAL) {
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = COULD_NOT_LOCK_FOR_UPDATE;
                }
                return;                                       // GO TO 9200-WRITE-PROCESSING-EXIT
            }
            // Did someone change the record while we were out ?
            checkChangeInRec();
            if (wsReturnMsg.equals(DATA_WAS_CHANGED_BEFORE_UPDATE)) {
                return;
            }
            // Prepare the update: INITIALIZE CARD-UPDATE-RECORD (its FILLER is not initialized)
            for (String f : GROUPS.get("CARD-UPDATE-RECORD")) {
                if (!f.equals(CARD_UPDATE_FILLER)) {
                    wsThisProgcommarea.initialize(f);
                }
            }
            move(CARD_UPDATE_NUM, get(CCUP_NEW_CARDID));
            // MOVE CC-ACCT-ID-N TO CARD-UPDATE-ACCT-ID, 9(11) to 9(11): the bytes, digits or not (Commarea.moveToDisplay)
            wsThisProgcommarea.move(CARD_UPDATE_ACCT_ID, ccWorkArea.ccAcctId);
            cardCvvCdX = get(CCUP_NEW_CVV_CD);
            // MOVE CARD-CVV-CD-N TO CARD-UPDATE-CVV-CD, 9(03) to 9(03): the same
            wsThisProgcommarea.move(CARD_UPDATE_CVV_CD, cardCvvCdX);
            move(CARD_UPDATE_EMBOSSED_NAME, get(CCUP_NEW_CRDNAME));
            // STRING CCUP-NEW-EXPYEAR '-' CCUP-NEW-EXPMON '-' CCUP-NEW-EXPDAY DELIMITED BY SIZE
            //   INTO CARD-UPDATE-EXPIRAION-DATE (COCRDUPC.cbl:1467-1474): exactly its 10 characters
            move(CARD_UPDATE_EXPIRAION_DATE, StringStatement.string()
                    .delimitedBySize(get(CCUP_NEW_EXPYEAR), "-", get(CCUP_NEW_EXPMON), "-", get(CCUP_NEW_EXPDAY))
                    .into(get(CARD_UPDATE_EXPIRAION_DATE)));
            move(CARD_UPDATE_ACTIVE_STATUS, get(CCUP_NEW_CRDSTCD));

            // EXEC CICS REWRITE FILE(LIT-CARDFILENAME) FROM(CARD-UPDATE-RECORD) LENGTH(LENGTH OF CARD-UPDATE-RECORD)
            //      RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> rewrite = AbendRoutine.at(task.responses(), "REWRITE", LIT_CARDFILENAME);
            if (performed(rewrite)) {
                FileCondition c = cardFile().rewrite(cardUpdateRecord());
                wsRespCd = rewrite.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(rewrite.get());
            }
            wsReasCd = Cics.resp2(rewrite);

            // Did the update succeed ?
            if (wsRespCd != Dfhresp.NORMAL) {
                wsReturnMsg = LOCKED_BUT_UPDATE_FAILED;
            }
        }

        /**
         * CARD-UPDATE-RECORD as the record REWRITE stores. Its two numeric fields are stored by their value, read as a
         * numeric comparison reads a DISPLAY field ({@link Commarea#comparisonValue}, decision S12): spaces and LOW-VALUES
         * are 0, so the CVV that CCUP-NEW-CVV-CD leaves at spaces is stored as 0. The FILLER stays as stored (K4).
         */
        Card cardUpdateRecord() {
            return new Card(get(CARD_UPDATE_NUM),
                    wsThisProgcommarea.comparisonValue(CARD_UPDATE_ACCT_ID).longValueExact(),
                    wsThisProgcommarea.comparisonValue(CARD_UPDATE_CVV_CD).intValueExact(),
                    get(CARD_UPDATE_EMBOSSED_NAME), get(CARD_UPDATE_EXPIRAION_DATE), get(CARD_UPDATE_ACTIVE_STATUS));
        }

        // ------------------------------------------------------------ 9300-CHECK-CHANGE-IN-REC, COCRDUPC.cbl:1498-1523
        void checkChangeInRec() {
            cardEmbossedName = Functions.upperCase(cardEmbossedName);       // INSPECT ... CONVERTING LIT-LOWER TO LIT-UPPER

            // CARD-CVV-CD 9(03) EQUAL CCUP-OLD-CVV-CD X(3): compared as the characters of the number
            if (cardCvvCd.equals(get(CCUP_OLD_CVV_CD))
                    && cardEmbossedName.equals(get(CCUP_OLD_CRDNAME))
                    && cardExpiraionDate.substring(0, 4).equals(get(CCUP_OLD_EXPYEAR))
                    && cardExpiraionDate.substring(5, 7).equals(get(CCUP_OLD_EXPMON))
                    && cardExpiraionDate.substring(8, 10).equals(get(CCUP_OLD_EXPDAY))
                    && cardActiveStatus.equals(get(CCUP_OLD_CRDSTCD))) {
                return;
            }
            wsReturnMsg = DATA_WAS_CHANGED_BEFORE_UPDATE;
            move(CCUP_OLD_CVV_CD, cardCvvCd);
            move(CCUP_OLD_CRDNAME, cardEmbossedName);
            move(CCUP_OLD_EXPYEAR, cardExpiraionDate.substring(0, 4));
            move(CCUP_OLD_EXPMON, cardExpiraionDate.substring(5, 7));
            move(CCUP_OLD_EXPDAY, cardExpiraionDate.substring(8, 10));
            move(CCUP_OLD_CRDSTCD, cardActiveStatus);
            // GO TO 9200-WRITE-PROCESSING-EXIT: the caller tests DATA-WAS-CHANGED-BEFORE-UPDATE and returns
        }

        /** INTO(CARD-RECORD): the fields of the record read, as CVACT02Y holds them. */
        private void intoCardRecord(Card card) {
            cardNum = Text.move(card.cardNumber(), 16);
            cardAcctId = NumericEdit.format(BigDecimal.valueOf(card.accountId()), "9(11)");
            cardCvvCd = NumericEdit.format(BigDecimal.valueOf(card.cvvCode()), "9(03)");
            cardEmbossedName = Text.move(card.embossedName(), 50);
            cardExpiraionDate = Text.move(card.expirationDate(), 10);
            cardActiveStatus = Text.move(card.activeStatus(), 1);
        }

        /** The card master, CARDDAT, one per task: the record READ UPDATE holds is held by it. */
        private KeyedFile<String, Card> cardFile() {
            if (cardFile == null) {
                cardFile = CardFiles.cardData(task.database(), LIT_CARDFILENAME.strip(), task.files());
            }
            return cardFile;
        }

        // ------------------------------------------------------------ WS-THIS-PROGCOMMAREA

        /** INITIALIZE WS-THIS-PROGCOMMAREA: PIC X to spaces, numeric to zero; the FILLER of CARD-UPDATE-RECORD is skipped. */
        void initializeThisProgcommarea() {
            for (Commarea.Field f : WS_THIS_PROGCOMMAREA.fields()) {
                if (!f.name().equals(CARD_UPDATE_FILLER)) {
                    wsThisProgcommarea.initialize(f.name());
                }
            }
        }

        /** MOVE DFHCOMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:...) TO WS-THIS-PROGCOMMAREA, the fields and groups received. */
        void receiveThisProgcommarea(Map<String, String> received) {
            received.forEach((name, v) -> {
                if (v == null) {
                    return;
                }
                if (GROUPS.containsKey(name)) {
                    moveGroup(name, v);
                } else if (WS_THIS_PROGCOMMAREA.fields().stream().anyMatch(f -> f.name().equals(name))) {
                    wsThisProgcommarea.move(name, v);
                }
            });
        }

        String get(String field) {
            return wsThisProgcommarea.get(field);
        }

        void move(String field, String value) {
            wsThisProgcommarea.move(field, value);
        }

        /** A group of WS-THIS-PROGCOMMAREA as it is held: its fields one after the other. */
        String group(String name) {
            StringBuilder b = new StringBuilder();
            GROUPS.get(name).forEach(f -> b.append(get(f)));
            return b.toString();
        }

        int groupLength(String name) {
            return group(name).length();
        }

        /** A group MOVE: the characters laid over the fields of the group in order, padded with spaces or truncated. */
        void moveGroup(String name, String value) {
            int length = 0;
            for (String f : GROUPS.get(name)) {
                length += get(f).length();
            }
            String all = Text.move(value, length);
            int at = 0;
            for (String f : GROUPS.get(name)) {
                int n = get(f).length();
                move(f, all.substring(at, at + n));
                at += n;
            }
        }

        /** INITIALIZE of a group: each field to spaces or zero. */
        void initializeGroup(String name) {
            GROUPS.get(name).forEach(wsThisProgcommarea::initialize);
        }

        void setChangeAction(String value) {
            move(CCUP_CHANGE_ACTION, value);
        }

        boolean changeActionIs(String value) {
            return get(CCUP_CHANGE_ACTION).equals(value);
        }

        /** 88 CCUP-DETAILS-NOT-FETCHED VALUES LOW-VALUES, SPACES. */
        boolean detailsNotFetched() {
            String a = get(CCUP_CHANGE_ACTION);
            return Text.isLowValues(a) || Text.isSpaces(a);
        }

        /** 88 CCUP-CHANGES-MADE VALUES 'E', 'N', 'C', 'L', 'F'. */
        boolean changesMade() {
            return List.of("E", "N", "C", "L", "F").contains(get(CCUP_CHANGE_ACTION));
        }

        /** 88 CCUP-CHANGES-FAILED VALUES 'L', 'F'. */
        boolean changesFailed() {
            return changeActionIs(CCUP_CHANGES_OKAYED_LOCK_ERROR) || changeActionIs(CCUP_CHANGES_OKAYED_BUT_FAILED);
        }

        // ------------------------------------------------------------ conditions and moves

        /** WS-FILE-ERROR-MESSAGE (:133-152): its FILLERs keep their VALUE, 80 characters. */
        String wsFileErrorMessage() {
            return "File Error: " + errorOpname + " on " + errorFile + " returned RESP " + errorResp + ",RESP2 " + errorResp2
                    + Text.spaces(5);
        }

        /**
         * An 88 level with VALUES low THRU high on a 9(n) REDEFINES of what the user typed: the value a numeric comparison
         * reads ({@link Commarea#comparisonValue}: digits, with a space or LOW-VALUE as 0, decision S12). A field holding
         * any other character has no value that reading defines: the condition is false (decision recorded in the pull
         * request of issue #6).
         */
        boolean within(String field, int low, int high) {
            BigDecimal v;
            try {
                v = numericChecks.comparisonValue(field);
            } catch (IllegalStateException notReadable) {
                return false;
            }
            return v.compareTo(BigDecimal.valueOf(low)) >= 0 && v.compareTo(BigDecimal.valueOf(high)) <= 0;
        }

        boolean aid(String value) {
            return ccWorkArea.ccardAidIs(value);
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

        void setPgmEnter() {
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);
        }

        void setPgmReenter() {
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);
        }

        /** CDEMO-LAST-MAPSET EQUAL LIT-CCLISTMAPSET. */
        boolean lastMapsetIsList() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_CCLISTMAPSET);
        }

        /** FLG-x-NOT-OK ('0') or FLG-x-BLANK (' '). */
        private static boolean notOkOrBlank(String flag) {
            return flag.equals("0") || flag.equals(" ");
        }

        /** {@code field = '*' OR field = SPACES}. */
        private static boolean starOrSpaces(String field) {
            return field.equals(Text.move("*", field.length())) || Text.isSpaces(field);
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
