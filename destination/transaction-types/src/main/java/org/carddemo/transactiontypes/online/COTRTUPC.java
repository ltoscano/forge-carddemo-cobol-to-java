package org.carddemo.transactiontypes.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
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
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.sql.Sqlca;
import org.carddemo.transactiontypes.data.DclTransactionType;
import org.carddemo.transactiontypes.data.TransactionTypeTable;

/**
 * COTRTUPC, the add, update and delete screen of one transaction type
 * ({@code legacy/app/app-transaction-type-db2/cbl/COTRTUPC.cbl}), transaction CTTU, map CTRTUPA of map set COTRTUP. One
 * task of the pseudo-conversation: paragraphs and working-storage names are those of the source, in its order. The
 * state of the conversation (TTUP-CHANGE-ACTION, the old and the new values) travels in WS-THIS-PROGCOMMAREA, after
 * CARDDEMO-COMMAREA in the 2000-byte commarea of the RETURN. The table is read and changed through
 * {@link TransactionTypeTable} of this module, on the {@link ExecSql} of the task.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The first test of 0000-MAIN ({@code :366-370}) reads CDEMO-FROM-PROGRAM and CDEMO-PGM-CONTEXT of working storage
 *       before the commarea is moved into them: only EIBCALEN = 0 takes that branch (as in COCRDUPC).</li>
 *   <li>1200-EDIT-MAP-INPUTS sets TTUP-INVALID-SEARCH-KEYS and then TTUP-DETAILS-NOT-FETCHED ({@code :729-730}): state K
 *       never survives the paragraph.</li>
 *   <li>1150-STORE-MAP-IN-NEW stores the key typed before 1200 compares it with TTUP-NEW-TTYP-TYPE ({@code :671, :698-700}):
 *       in state X a changed key is taken as "the same key" and is read without being edited.</li>
 *   <li>1205-COMPARE-OLD-NEW flags a change only when WS-RETURN-MSG is still empty ({@code :805-809}).</li>
 *   <li>A failed UPDATE, INSERT or DELETE STRINGs its own text over the 88-level message it has just set
 *       ({@code :1568-1577, :1608-1617}); the text overflows the 75 characters, the 88 no longer holds, and the save is
 *       then reported as done. 9700-INSERT-RECORD reports the SQLCODE of the UPDATE, not its own ({@code :1612}).</li>
 *   <li>A positive SQLCODE other than +100 matches no WHEN of 9100 and 9600 ({@code :1486-1509}, {@code :1555-1578}).</li>
 * </ul>
 *
 * Not translated, because nothing reads them: WS-UCTRANS, WS-RETURN-FLAG, the date fields of CSUTLDWY, the edit fields of
 * CICS-OUTPUT-EDIT-VARS other than WS-EDIT-NUMERIC-2 and WS-EDIT-ALPHANUMERIC-2, TTYP-UPDATE-RECORD, LIT-ALL-ALPHA-FROM,
 * LIT-ALL-NUM-FROM and their TO fields, the literals of COADM01 and COTRTLI other than the program and transaction names.
 * Copied and never used: CSMSG01Y, CSUSR01Y, the DCLGEN DCLTRCAT.
 */
public final class COTRTUPC implements OnlineProgram {

    // WS-LITERALS, COTRTUPC.cbl:200-224
    static final String LIT_THISPGM = "COTRTUPC";
    static final String LIT_THISTRANID = "CTTU";
    static final String LIT_THISMAPSET = "COTRTUP ";
    static final String LIT_THISMAP = "CTRTUPA";
    static final String LIT_ADMINPGM = "COADM01C";
    static final String LIT_ADMINTRANID = "CA00";
    static final String LIT_LISTTPGM = "COTRTLIC";
    /** LIT-ALL-ALPHANUM-FROM-X: LIT-UPPER, LIT-LOWER, LIT-NUMBERS (:230-237). */
    static final String LIT_ALL_ALPHANUM_FROM_X = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    // the 88 levels of WS-INFO-MSG X(40), COTRTUPC.cbl:142-165
    static final int WS_INFO_MSG_LENGTH = 40;
    static final String PROMPT_FOR_SEARCH_KEYS = Text.move("Enter transaction type to be maintained", 40);
    static final String PROMPT_CREATE_NEW_RECORD = Text.move("Press F05 to add. F12 to cancel", 40);
    static final String PROMPT_DELETE_CONFIRM = Text.move("Delete this record ? Press F4 to confirm", 40);
    static final String CONFIRM_DELETE_SUCCESS = Text.move("Delete successful.", 40);
    static final String PROMPT_FOR_CHANGES = Text.move("Update transaction type details shown.", 40);
    static final String PROMPT_FOR_NEWDATA = Text.move("Enter new transaction type details.", 40);
    static final String PROMPT_FOR_CONFIRMATION = Text.move("Changes validated.Press F5 to save", 40);
    static final String CONFIRM_UPDATE_SUCCESS = Text.move("Changes committed to database", 40);
    static final String INFORM_FAILURE = Text.move("Changes unsuccessful", 40);

    // the 88 levels of WS-RETURN-MSG X(75) the program sets or tests, COTRTUPC.cbl:167-196
    static final int WS_RETURN_MSG_LENGTH = 75;
    static final String WS_INVALID_KEY = Text.move("Invalid Key pressed. ", 75);
    static final String WS_RECORD_NOT_FOUND = Text.move("No record found for this key in database", 75);
    static final String NO_SEARCH_CRITERIA_RECEIVED = Text.move("No input received", 75);
    static final String NO_CHANGES_DETECTED = Text.move("No change detected with respect to values fetched.", 75);
    static final String COULD_NOT_LOCK_REC_FOR_UPDATE = Text.move("Could not lock record for update", 75);
    static final String DATA_WAS_CHANGED_BEFORE_UPDATE = Text.move("Record changed by some one else. Please review", 75);
    static final String WS_UPDATE_WAS_CANCELLED = Text.move("Update was cancelled", 75);
    static final String TABLE_UPDATE_FAILED = Text.move("Update of record failed", 75);
    static final String RECORD_DELETE_FAILED = Text.move("Delete of record failed", 75);
    static final String WS_DELETE_WAS_CANCELLED = Text.move("Delete was cancelled", 75);
    static final String WS_INVALID_KEY_PRESSED = Text.move("Invalid key pressed", 75);

    // WS-THIS-PROGCOMMAREA, COTRTUPC.cbl:294-335
    static final String TTUP_CHANGE_ACTION = "TTUP-CHANGE-ACTION";
    static final String TTUP_OLD_TTYP_TYPE = "TTUP-OLD-TTYP-TYPE";
    static final String TTUP_OLD_TTYP_TYPE_DESC = "TTUP-OLD-TTYP-TYPE-DESC";
    static final String TTUP_NEW_TTYP_TYPE = "TTUP-NEW-TTYP-TYPE";
    static final String TTUP_NEW_TTYP_TYPE_DESC = "TTUP-NEW-TTYP-TYPE-DESC";

    // the values of the 88 levels of TTUP-CHANGE-ACTION, :298-327
    static final String TTUP_DETAILS_NOT_FETCHED = Text.lowValues(1);     // VALUES LOW-VALUES, SPACES: SET takes the first
    static final String TTUP_INVALID_SEARCH_KEYS = "K";
    static final String TTUP_DETAILS_NOT_FOUND = "X";
    static final String TTUP_SHOW_DETAILS = "S";
    static final String TTUP_CREATE_NEW_RECORD = "R";
    static final String TTUP_CONFIRM_DELETE = "9";
    static final String TTUP_START_DELETE = "8";
    static final String TTUP_DELETE_DONE = "7";
    static final String TTUP_DELETE_FAILED = "6";
    static final String TTUP_CHANGES_NOT_OK = "E";
    static final String TTUP_CHANGES_OK_NOT_CONFIRMED = "N";
    static final String TTUP_CHANGES_OKAYED_LOCK_ERROR = "L";
    static final String TTUP_CHANGES_OKAYED_BUT_FAILED = "F";
    static final String TTUP_CHANGES_OKAYED_AND_DONE = "C";
    static final String TTUP_CHANGES_BACKED_OUT = "B";

    /** The commarea after CARDDEMO-COMMAREA: WS-THIS-PROGCOMMAREA (:294-335), by elementary field. */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = new Commarea.Layout(List.of(
            Commarea.Field.alphanumeric(TTUP_CHANGE_ACTION, 1).withValue(Text.lowValues(1)),     // VALUE LOW-VALUES
            Commarea.Field.alphanumeric(TTUP_OLD_TTYP_TYPE, 2),
            Commarea.Field.alphanumeric(TTUP_OLD_TTYP_TYPE_DESC, 50),
            Commarea.Field.alphanumeric(TTUP_NEW_TTYP_TYPE, 2),
            Commarea.Field.alphanumeric(TTUP_NEW_TTYP_TYPE_DESC, 50)));

    @Override
    public String name() {
        return "COTRTUPC";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.main();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (AbendRoutine.Raised abend) {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE), COTRTUPC.cbl:348-350; the routine, :1675-1698
            throw AbendRoutine.run(run.abendData, LIT_THISPGM, AbendRoutine.Form.MOVE_CODE_SEND_ERASE, task.responses(), run.sends);
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (COTRTUPC.cbl:34-336) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, :35-196, as INITIALIZE leaves it (initializeWsMiscStorage): PIC X to spaces, numbers to zero
        int wsRespCd;
        int wsReasCd;
        String wsTranid;
        String wsEditVariableName;         // X(25)
        String wsEditAlphanumOnly;         // X(256)
        int wsEditAlphanumLength;          // S9(4) COMP-3
        String wsEditAlphanumOnlyFlags;    // 88 FLG-ALPHNANUM-ISVALID LOW-VALUES, -NOT-OK '0', -BLANK 'B'
        String wsDispSqlcode;              // PIC ----9
        int wsStringMid;                   // 9(3)
        int wsStringLen;                   // 9(3)
        String wsStringOut;                // X(40)
        String wsDatachangedFlag;          // 88 NO-CHANGES-FOUND '0', CHANGE-HAS-OCCURRED '1'
        String wsInputFlag;                // 88 INPUT-OK '0', INPUT-ERROR '1', INPUT-PENDING LOW-VALUES
        String wsPfkFlag;                  // 88 PFK-VALID '0', PFK-INVALID '1'
        String wsEditTtypFlag;             // 88 FLG-TRANFILTER-ISVALID LOW-VALUES, -NOT-OK '0', -BLANK 'B'
        String wsEditDescFlags;            // WS-NON-KEY-FLAGS; 88 FLG-DESCRIPTION-ISVALID LOW-VALUES, -NOT-OK '0', -BLANK 'B'
        String wsEditNumeric2;             // 9(02)
        String wsEditAlphanumeric2;        // X(02)
        String wsTrantypeMasterReadFlag;   // 88 FOUND-TRANTYPE-IN-TABLE '1'
        String wsInfoMsg;                  // X(40)
        String wsReturnMsg;                // X(75)

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final SymbolicMap ctrtupa = SymbolicMap.of(LIT_THISMAP);                          // COPY COTRTUP
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y
        final AbendData abendData = new AbendData();                                      // COPY CSMSG02Y
        final DclTransactionType dclTransactionType = new DclTransactionType();          // EXEC SQL INCLUDE DCLTRTYP
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();

        final Task task;
        final ExecSql sql;
        final TransactionTypeTable table;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            this.sql = ExecSql.of(task);
            this.table = new TransactionTypeTable(sql);
            initializeWsMiscStorage();
        }

        /** INITIALIZE WS-MISC-STORAGE: PIC X to spaces, numeric and numeric-edited to zero. */
        void initializeWsMiscStorage() {
            wsRespCd = 0;
            wsReasCd = 0;
            wsTranid = Text.spaces(4);
            wsEditVariableName = Text.spaces(25);
            wsEditAlphanumOnly = Text.spaces(256);
            wsEditAlphanumLength = 0;
            wsEditAlphanumOnlyFlags = " ";
            wsDispSqlcode = NumericEdit.format(BigDecimal.ZERO, "----9");
            wsStringMid = 0;
            wsStringLen = 0;
            wsStringOut = Text.spaces(40);
            wsDatachangedFlag = " ";
            wsInputFlag = " ";
            wsPfkFlag = " ";
            wsEditTtypFlag = " ";
            wsEditDescFlags = " ";
            wsEditNumeric2 = "00";
            wsEditAlphanumeric2 = Text.spaces(2);
            wsTrantypeMasterReadFlag = " ";
            wsInfoMsg = Text.spaces(WS_INFO_MSG_LENGTH);
            wsReturnMsg = Text.spaces(WS_RETURN_MSG_LENGTH);
        }

        // ------------------------------------------------------------ 0000-MAIN, COTRTUPC.cbl:345-557
        void main() {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE): COTRTUPC.handle catches AbendRoutine.Raised
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA
            initializeWsMiscStorage();                       // (WS-COMMAREA is built at COMMON-RETURN)

            wsTranid = LIT_THISTRANID;
            wsReturnMsg = Text.spaces(WS_RETURN_MSG_LENGTH);  // SET WS-RETURN-MSG-OFF TO TRUE

            // the second and third conditions read working storage before the MOVE below: LOW-VALUES in a new task
            if (task.commarea().isEmpty()
                    || (fromProgramIs(LIT_ADMINPGM) && !pgmReenter())
                    || (fromProgramIs(LIT_LISTTPGM) && !pgmReenter())) {
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
                setPgmEnter();
                setChangeAction(TTUP_DETAILS_NOT_FETCHED);
            } else {
                carddemoCommarea.receive(task.commarea().get());       // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                wsThisProgcommarea.receive(task.commarea().get());     // the bytes after it
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            checkPfkeys();

            // Simulate initial entry if the following flags are set
            if ((aid(CcWorkArea.CCARD_AID_PFK12) && (is(TTUP_SHOW_DETAILS) || is(TTUP_CREATE_NEW_RECORD)
                        || is(TTUP_DETAILS_NOT_FOUND)))
                    || is(TTUP_CHANGES_OKAYED_AND_DONE)
                    || changesFailed()
                    || (is(TTUP_CHANGES_BACKED_OUT) && oldDetailsLowValuesOrSpaces())
                    || is(TTUP_DELETE_DONE)
                    || is(TTUP_DELETE_FAILED)) {
                setPgmEnter();
                setChangeAction(TTUP_DETAILS_NOT_FETCHED);
            }

            // Decide what to do based on PF KEY PRESSED AND CONTEXT
            if (aid(CcWorkArea.CCARD_AID_PFK03)) {
                // USER PRESSES PF03 TO EXIT: XCTL TO CALLING PROGRAM OR MAIN MENU
                String fromTranid = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, empty(fromTranid) ? LIT_ADMINTRANID : fromTranid);
                String fromProgram = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, empty(fromProgram) ? LIT_ADMINPGM : fromProgram);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_ADMIN);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);

                task.unitOfWork().commit();                  // EXEC CICS SYNCPOINT
                // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                        Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
                transferCommarea = carddemoCommarea.asMap();
                throw new TaskEnd();
            } else if ((!pgmReenter() && fromProgramIs(LIT_ADMINPGM))
                    || (!pgmReenter() && fromProgramIs(LIT_LISTTPGM))
                    || (pgmEnter() && is(TTUP_DETAILS_NOT_FETCHED))) {
                // CLEAR SCREEN, CLEAR SAVED CONTEXT, ASK USER FOR SEARCH KEYS
                wsThisProgcommarea.initialize();
                initializeWsMiscStorage();
                carddemoCommarea.initialize(CardDemoCommarea.CDEMO_ACCT_ID);
                sendMap();
                setPgmReenter();
                setChangeAction(TTUP_DETAILS_NOT_FETCHED);
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK04) && is(TTUP_CONFIRM_DELETE)) {
                // USER PRESSED F04 AFTER BEING ASKED TO VERIFY DELETE
                setChangeAction(TTUP_START_DELETE);
                deleteProcessing();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK04) && is(TTUP_SHOW_DETAILS)) {
                // USER PRESSED F04. ASK FOR DELETE CONFIRMATION
                setChangeAction(TTUP_CONFIRM_DELETE);
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK05) && is(TTUP_DETAILS_NOT_FOUND)) {
                // USER PRESSED F05 WHEN NO RECORD WAS FOUND: ASK TO CONFIRM NEW RECORD CREATION
                setChangeAction(TTUP_CREATE_NEW_RECORD);
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK05) && is(TTUP_CHANGES_OK_NOT_CONFIRMED)) {
                // USER PRESSED F05 AND CONFIRMED THAT CHANGES CAN BE SAVED
                writeProcessing();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK12)
                    && (is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_CONFIRM_DELETE) || is(TTUP_SHOW_DETAILS))) {
                // USER PRESSED F12. CANCEL THE ACTION
                wsTrantypeMasterReadFlag = "1";              // SET FOUND-TRANTYPE-IN-TABLE TO TRUE
                decideAction();
                sendMap();
                commonReturn();
            } else if (wsReturnMsg.equals(WS_INVALID_KEY_PRESSED)) {
                sendMap();
                commonReturn();
            } else {
                // CHECK THE USER INPUTS, DECIDE WHAT TO DO, PRESENT NEXT STEPS TO USER
                processInputs();
                decideAction();
                sendMap();
                commonReturn();
            }
        }

        // ------------------------------------------------------------ COMMON-RETURN, COTRTUPC.cbl:559-572
        void commonReturn() {
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            // MOVE CARDDEMO-COMMAREA TO WS-COMMAREA, then WS-THIS-PROGCOMMAREA after it
            Map<String, String> wsCommarea = new LinkedHashMap<>(carddemoCommarea.asMap());
            wsCommarea.putAll(wsThisProgcommarea.asMap());
            // EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) LENGTH(LENGTH OF WS-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(LIT_THISTRANID));
            transferCommarea = wsCommarea;
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ 0001-CHECK-PFKEYS, COTRTUPC.cbl:577-618
        void checkPfkeys() {
            if (aid(CcWorkArea.CCARD_AID_PFK03)
                    || (aid(CcWorkArea.CCARD_AID_ENTER) && !is(TTUP_CONFIRM_DELETE))
                    || (aid(CcWorkArea.CCARD_AID_PFK04) && (is(TTUP_SHOW_DETAILS) || is(TTUP_CONFIRM_DELETE)))
                    || (aid(CcWorkArea.CCARD_AID_PFK05) && (is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_DETAILS_NOT_FOUND)
                        || deleteInProgress()))
                    || (aid(CcWorkArea.CCARD_AID_PFK12) && (is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_SHOW_DETAILS)
                        || is(TTUP_DETAILS_NOT_FOUND) || is(TTUP_CONFIRM_DELETE) || is(TTUP_CREATE_NEW_RECORD)))) {
                wsPfkFlag = "0";                             // SET PFK-VALID TO TRUE
            } else {
                wsPfkFlag = "1";                             // SET PFK-INVALID TO TRUE
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_INVALID_KEY_PRESSED;
                }
            }
        }

        // ------------------------------------------------------------ 1000-PROCESS-INPUTS, COTRTUPC.cbl:625-636
        void processInputs() {
            receiveMap();
            storeMapInNew();
            editMapInputs();
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
        }

        // ------------------------------------------------------------ 1100-RECEIVE-MAP, COTRTUPC.cbl:641-648
        void receiveMap() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CTRTUPAI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "RECEIVE", LIT_THISMAP);
            if (performed(forced)) {
                ctrtupa.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                ctrtupa.setInput(Cics.area(forced, "buffer"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE
        }

        // ------------------------------------------------------------ 1150-STORE-MAP-IN-NEW, COTRTUPC.cbl:652-685
        void storeMapInNew() {
            String trtypcdi = ctrtupa.get("TRTYPCD");
            if (is(TTUP_DETAILS_NOT_FOUND) && !aid(CcWorkArea.CCARD_AID_PFK05)
                    && sameText(Functions.trim(trtypcdi), get(TTUP_NEW_TTYP_TYPE))) {
                return;                                       // GO TO 1150-STORE-MAP-IN-NEW-EXIT
            }

            wsThisProgcommarea.initialize(TTUP_NEW_TTYP_TYPE, TTUP_NEW_TTYP_TYPE_DESC);     // INITIALIZE TTUP-NEW-DETAILS

            // Transaction Type
            if (starOrSpaces(trtypcdi)) {
                move(TTUP_NEW_TTYP_TYPE, Text.lowValues(2));
            } else {
                move(TTUP_NEW_TTYP_TYPE, Functions.trim(trtypcdi));
            }

            // Transaction Desc
            String trtydsci = ctrtupa.get("TRTYDSC");
            if (starOrSpaces(trtydsci)) {
                move(TTUP_NEW_TTYP_TYPE_DESC, Text.lowValues(50));
            } else {
                move(TTUP_NEW_TTYP_TYPE_DESC, Functions.trim(trtydsci));
            }
        }

        // ------------------------------------------------------------ 1200-EDIT-MAP-INPUTS, COTRTUPC.cbl:689-777
        void editMapInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK

            // The key was not in database. User sent the same key. So dont edit again.
            if (is(TTUP_DETAILS_NOT_FOUND) && sameText(Functions.trim(ctrtupa.get("TRTYPCD")), get(TTUP_NEW_TTYP_TYPE))) {
                if (aid(CcWorkArea.CCARD_AID_PFK05)) {
                    // CONTINUE
                } else {
                    setChangeAction(TTUP_DETAILS_NOT_FETCHED);
                }
                wsEditTtypFlag = Text.lowValues(1);          // SET FLG-TRANFILTER-ISVALID
                return;                                       // GO TO 1200-EDIT-MAP-INPUTS-EXIT
            }

            if (is(TTUP_CREATE_NEW_RECORD) || is(TTUP_CHANGES_OK_NOT_CONFIRMED)) {
                // CONTINUE
            } else {
                editTrantype();

                // IF THE SEARCH CONDITIONS HAVE PROBLEMS FLAG THEM
                if (wsEditTtypFlag.equals("B")) {
                    if (wsReturnMsgOff()) {
                        wsReturnMsg = NO_SEARCH_CRITERIA_RECEIVED;
                    }
                    setChangeAction(TTUP_DETAILS_NOT_FETCHED);
                    return;
                }

                if (wsEditTtypFlag.equals("0")) {
                    setChangeAction(TTUP_INVALID_SEARCH_KEYS);
                    setChangeAction(TTUP_DETAILS_NOT_FETCHED);   // the next statement: K does not survive
                    return;
                }

                if (detailsNotFetched()) {
                    return;
                }
            }

            // SEARCH KEYS ALREADY VALIDATED. CHECK OTHER INPUTS
            wsEditTtypFlag = Text.lowValues(1);              // SET FLG-TRANFILTER-ISVALID

            compareOldNew();

            if (wsDatachangedFlag.equals("0") || is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_CHANGES_OKAYED_AND_DONE)) {
                wsEditDescFlags = Text.lowValues(1);         // MOVE LOW-VALUES TO WS-NON-KEY-FLAGS
                return;
            }

            setChangeAction(TTUP_CHANGES_NOT_OK);

            // Edit Description
            wsEditVariableName = Text.move("Transaction Desc", 25);
            wsEditAlphanumOnly = Text.move(get(TTUP_NEW_TTYP_TYPE_DESC), 256);
            wsEditAlphanumLength = 50;
            editAlphanumReqd();
            wsEditDescFlags = wsEditAlphanumOnlyFlags;

            // Set green light for confirmation if no errors found
            if (inputError()) {
                // CONTINUE
            } else {
                setChangeAction(TTUP_CHANGES_OK_NOT_CONFIRMED);
            }
        }

        // ------------------------------------------------------------ 1205-COMPARE-OLD-NEW, COTRTUPC.cbl:783-812
        void compareOldNew() {
            wsDatachangedFlag = "0";                          // SET NO-CHANGES-FOUND

            String newDesc = Functions.trim(get(TTUP_NEW_TTYP_TYPE_DESC));
            String oldDesc = Functions.trim(get(TTUP_OLD_TTYP_TYPE_DESC));
            if (Functions.upperCase(get(TTUP_NEW_TTYP_TYPE)).equals(Functions.upperCase(get(TTUP_OLD_TTYP_TYPE)))
                    && sameText(Functions.upperCase(newDesc), Functions.upperCase(oldDesc))
                    && Functions.length(newDesc) == Functions.length(oldDesc)) {
                if (wsReturnMsgOff()) {
                    wsReturnMsg = NO_CHANGES_DETECTED;
                }
            } else {
                if (wsReturnMsgOff()) {
                    wsDatachangedFlag = "1";                  // SET CHANGE-HAS-OCCURRED
                }
                // GO TO 1205-COMPARE-OLD-NEW-EXIT
            }
        }

        // ------------------------------------------------------------ 1210-EDIT-TRANTYPE, COTRTUPC.cbl:820-843
        void editTrantype() {
            wsEditTtypFlag = "0";                             // SET FLG-TRANFILTER-NOT-OK

            // Edit Tran Type code
            wsEditVariableName = Text.move("Tran Type code", 25);
            wsEditAlphanumOnly = Text.move(get(TTUP_NEW_TTYP_TYPE), 256);
            wsEditAlphanumLength = 2;
            editNumReqd();
            wsEditTtypFlag = wsEditAlphanumOnlyFlags;

            if (Text.isLowValues(wsEditTtypFlag)) {           // FLG-TRANFILTER-ISVALID
                // COMPUTE WS-EDIT-NUMERIC-2 = FUNCTION NUMVAL(TTUP-NEW-TTYP-TYPE): 9(02), unsigned, no ROUNDED
                wsEditNumeric2 = NumericEdit.format(Functions.numval(get(TTUP_NEW_TTYP_TYPE)), "9(02)");
                wsEditAlphanumeric2 = wsEditNumeric2;         // MOVE WS-EDIT-NUMERIC-2 TO WS-EDIT-ALPHANUMERIC-2
                wsEditAlphanumeric2 = wsEditAlphanumeric2.replace(' ', '0');   // INSPECT ... REPLACING ALL SPACES BY ZEROS
                move(TTUP_NEW_TTYP_TYPE, wsEditAlphanumeric2);
            }
        }

        // ------------------------------------------------------------ 1230-EDIT-ALPHANUM-REQD, COTRTUPC.cbl:849-902
        void editAlphanumReqd() {
            wsEditAlphanumOnlyFlags = "0";                    // SET FLG-ALPHNANUM-NOT-OK

            String field = wsEditAlphanumOnly.substring(0, wsEditAlphanumLength);
            // Not supplied
            if (Text.isLowValues(field) || Text.isSpaces(field) || Functions.length(Functions.trim(field)) == 0) {
                wsInputFlag = "1";                            // SET INPUT-ERROR
                wsEditAlphanumOnlyFlags = "B";                // SET FLG-ALPHNANUM-BLANK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize(Functions.trim(wsEditVariableName), " must be supplied.")
                            .into(wsReturnMsg);
                }
                return;                                       // GO TO 1230-EDIT-ALPHANUM-REQD-EXIT
            }

            // Only Alphabets,numbers and space allowed: INSPECT ... CONVERTING LIT-ALL-ALPHANUM-FROM TO LIT-ALPHANUM-SPACES-TO
            char[] converted = field.toCharArray();
            for (int k = 0; k < converted.length; k++) {
                if (LIT_ALL_ALPHANUM_FROM_X.indexOf(converted[k]) >= 0) {
                    converted[k] = ' ';
                }
            }
            field = new String(converted);
            wsEditAlphanumOnly = field + wsEditAlphanumOnly.substring(wsEditAlphanumLength);

            if (Functions.length(Functions.trim(field)) == 0) {
                // CONTINUE
            } else {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = "0";                // SET FLG-ALPHNANUM-NOT-OK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize(Functions.trim(wsEditVariableName), " can have numbers or alphabets only.")
                            .into(wsReturnMsg);
                }
                return;                                       // GO TO 1230-EDIT-ALPHANUM-REQD-EXIT
            }

            wsEditAlphanumOnlyFlags = Text.lowValues(1);     // SET FLG-ALPHNANUM-ISVALID
        }

        // ------------------------------------------------------------ 1245-EDIT-NUM-REQD, COTRTUPC.cbl:907-973
        void editNumReqd() {
            wsEditAlphanumOnlyFlags = "0";                    // SET FLG-ALPHNANUM-NOT-OK

            String field = wsEditAlphanumOnly.substring(0, wsEditAlphanumLength);
            // Not supplied
            if (Text.isLowValues(field) || Text.isSpaces(field) || Functions.length(Functions.trim(field)) == 0) {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = "B";                // SET FLG-ALPHNANUM-BLANK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize(Functions.trim(wsEditVariableName), " must be supplied.")
                            .into(wsReturnMsg);
                }
                return;                                       // GO TO 1245-EDIT-NUM-REQD-EXIT
            }

            // Only all numeric allowed
            if (Functions.testNumval(field) == 0) {
                // CONTINUE
            } else {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize(Functions.trim(wsEditVariableName), " must be numeric.")
                            .into(wsReturnMsg);
                }
                return;
            }

            // Must not be zero
            if (Functions.numval(field).signum() == 0) {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize(Functions.trim(wsEditVariableName), " must not be zero.")
                            .into(wsReturnMsg);
                }
                return;
            }

            wsEditAlphanumOnlyFlags = Text.lowValues(1);     // SET FLG-ALPHNANUM-ISVALID
        }

        // ------------------------------------------------------------ 2000-DECIDE-ACTION, COTRTUPC.cbl:978-1082
        void decideAction() {
            if (detailsNotFetched() || aid(CcWorkArea.CCARD_AID_PFK12)) {
                // NO DETAILS SHOWN: GET THEM; OR CHANGES MADE BUT USER CANCELS
                if (Text.isLowValues(wsEditTtypFlag)) {      // FLG-TRANFILTER-ISVALID
                    wsReturnMsg = Text.spaces(WS_RETURN_MSG_LENGTH);    // SET WS-RETURN-MSG-OFF
                    readTrantype();
                    if (wsTrantypeMasterReadFlag.equals("1")) {
                        setChangeAction(TTUP_SHOW_DETAILS);
                    } else {
                        setChangeAction(TTUP_DETAILS_NOT_FOUND);
                    }
                } else {
                    if (is(TTUP_CONFIRM_DELETE)) {
                        wsReturnMsg = WS_DELETE_WAS_CANCELLED;
                        setChangeAction(TTUP_DETAILS_NOT_FETCHED);
                    } else if (is(TTUP_CHANGES_OK_NOT_CONFIRMED)) {
                        wsReturnMsg = WS_UPDATE_WAS_CANCELLED;
                        setChangeAction(TTUP_CHANGES_BACKED_OUT);
                    } else {
                        setChangeAction(TTUP_DETAILS_NOT_FETCHED);
                    }
                }
            } else if (is(TTUP_CONFIRM_DELETE) && aid(CcWorkArea.CCARD_AID_PFK12)) {
                // DETAILS SHOWN BUT USER PRESSES F4 FOR DELETE (PF12 is taken by the first WHEN: never reached)
                setChangeAction(TTUP_CONFIRM_DELETE);
            } else if (is(TTUP_SHOW_DETAILS)) {
                // DETAILS SHOWN: CHECK CHANGES AND ASK CONFIRMATION IF GOOD
                if (inputError() || wsReturnMsg.equals(NO_CHANGES_DETECTED) || wsReturnMsg.equals(WS_INVALID_KEY)) {
                    // CONTINUE
                } else {
                    setChangeAction(TTUP_CHANGES_OK_NOT_CONFIRMED);
                }
            } else if (is(TTUP_CHANGES_NOT_OK)) {
                // DETAILS SHOWN BUT INPUT EDIT ERRORS FOUND
            } else if (is(TTUP_CHANGES_BACKED_OUT)) {
                // CHANGES BACKED OUT: GO BACK TO CHANGES NOT OK STATE
                setChangeAction(TTUP_CHANGES_NOT_OK);
            } else if (is(TTUP_INVALID_SEARCH_KEYS)) {
                // PROBLEMS FOUND IN SEARCH KEYS
            } else if (aid(CcWorkArea.CCARD_AID_PFK05) && is(TTUP_DETAILS_NOT_FOUND)) {
                // SEARCH KEY WAS VALID BUT DATA WAS NOT FOUND IN TABLE: CUSTOMER DECIDES TO ADD RECORD
                setChangeAction(TTUP_CREATE_NEW_RECORD);
            } else if (is(TTUP_CHANGES_OK_NOT_CONFIRMED)) {
                // DETAILS EDITED, FOUND OK, CONFIRMATION NOT GIVEN: SHOW DETAILS AGAIN
            } else if (is(TTUP_CHANGES_OKAYED_AND_DONE)) {
                // SHOW CONFIRMATION. GO BACK TO SQUARE 1
                setChangeAction(TTUP_SHOW_DETAILS);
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
                // PERFORM ABEND-ROUTINE THRU ABEND-ROUTINE-EXIT: it ends with EXEC CICS ABEND
                throw AbendRoutine.run(abendData, LIT_THISPGM, AbendRoutine.Form.MOVE_CODE_SEND_ERASE, task.responses(), sends);
            }
        }

        // ------------------------------------------------------------ 3000-SEND-MAP, COTRTUPC.cbl:1089-1104
        void sendMap() {
            screenInit();
            setupScreenVars();
            setupInfomsg();
            setupScreenAttrs();
            setupInfomsgAttrs();
            setupPfkeyAttrs();
            sendScreen();
        }

        // ------------------------------------------------------------ 3100-SCREEN-INIT, COTRTUPC.cbl:1110-1134
        void screenInit() {
            ctrtupa.lowValues();                                         // MOVE LOW-VALUES TO CTRTUPAO

            wsDateTime.moveCurrentDate(task.clock());

            ctrtupa.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            ctrtupa.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            ctrtupa.move("TRNNAME", LIT_THISTRANID);
            ctrtupa.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)

            ctrtupa.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));

            ctrtupa.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ 3200-SETUP-SCREEN-VARS, COTRTUPC.cbl:1140-1171
        void setupScreenVars() {
            if (pgmEnter()) {
                return;                                                  // INITIALIZE SEARCH CRITERIA: CONTINUE
            }
            if (detailsNotFetched()) {
                showInitialValues();
            } else if (is(TTUP_SHOW_DETAILS) || is(TTUP_CONFIRM_DELETE) || is(TTUP_DELETE_FAILED) || is(TTUP_DELETE_DONE)
                    || is(TTUP_CHANGES_BACKED_OUT)) {
                wsThisProgcommarea.initialize(TTUP_NEW_TTYP_TYPE, TTUP_NEW_TTYP_TYPE_DESC);     // INITIALIZE TTUP-NEW-DETAILS
                showOriginalValues();
            } else if (changesMade() || is(TTUP_CHANGES_NOT_OK) || is(TTUP_DETAILS_NOT_FOUND) || is(TTUP_INVALID_SEARCH_KEYS)
                    || is(TTUP_CREATE_NEW_RECORD) || is(TTUP_CHANGES_OKAYED_AND_DONE)) {
                showUpdatedValues();
            } else {
                wsThisProgcommarea.initialize(TTUP_NEW_TTYP_TYPE, TTUP_NEW_TTYP_TYPE_DESC);
                showOriginalValues();
            }
        }

        // ------------------------------------------------------------ 3201-SHOW-INITIAL-VALUES, COTRTUPC.cbl:1176-1179
        void showInitialValues() {
            ctrtupa.move("TRTYPCD", Text.lowValues(2));                 // written twice to TRTYPCDO, as the source does
        }

        // ------------------------------------------------------------ 3202-SHOW-ORIGINAL-VALUES, COTRTUPC.cbl:1185-1192
        void showOriginalValues() {
            wsEditDescFlags = Text.lowValues(1);                         // MOVE LOW-VALUES TO WS-NON-KEY-FLAGS
            ctrtupa.move("TRTYPCD", get(TTUP_OLD_TTYP_TYPE));
            ctrtupa.move("TRTYDSC", get(TTUP_OLD_TTYP_TYPE_DESC));
        }

        // ------------------------------------------------------------ 3203-SHOW-UPDATED-VALUES, COTRTUPC.cbl:1197-1201
        void showUpdatedValues() {
            ctrtupa.move("TRTYPCD", get(TTUP_NEW_TTYP_TYPE));
            ctrtupa.move("TRTYDSC", get(TTUP_NEW_TTYP_TYPE_DESC));
        }

        // ------------------------------------------------------------ 3250-SETUP-INFOMSG, COTRTUPC.cbl:1210-1265
        void setupInfomsg() {
            if (pgmEnter()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (detailsNotFetched() || is(TTUP_INVALID_SEARCH_KEYS)) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (is(TTUP_DETAILS_NOT_FOUND)) {
                wsInfoMsg = PROMPT_CREATE_NEW_RECORD;
            } else if (is(TTUP_SHOW_DETAILS) || (is(TTUP_CHANGES_BACKED_OUT) && oldTypeLowValuesOrSpaces())) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (is(TTUP_CHANGES_BACKED_OUT) || is(TTUP_CHANGES_NOT_OK)) {
                wsInfoMsg = PROMPT_FOR_CHANGES;
            } else if (is(TTUP_CONFIRM_DELETE)) {
                wsInfoMsg = PROMPT_DELETE_CONFIRM;
            } else if (is(TTUP_DELETE_FAILED)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (is(TTUP_DELETE_DONE)) {
                wsInfoMsg = CONFIRM_DELETE_SUCCESS;
            } else if (is(TTUP_CREATE_NEW_RECORD)) {
                wsInfoMsg = PROMPT_FOR_NEWDATA;
            } else if (is(TTUP_CHANGES_OK_NOT_CONFIRMED)) {
                wsInfoMsg = PROMPT_FOR_CONFIRMATION;
            } else if (is(TTUP_CHANGES_OKAYED_AND_DONE)) {
                wsInfoMsg = CONFIRM_UPDATE_SUCCESS;
            } else if (is(TTUP_CHANGES_OKAYED_LOCK_ERROR)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (is(TTUP_CHANGES_OKAYED_BUT_FAILED)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (wsNoInfoMessage()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            }

            // Center justify the text
            wsStringLen = Functions.length(Functions.trim(wsInfoMsg));
            // COMPUTE WS-STRING-MID = (LENGTH(WS-INFO-MSG) - WS-STRING-LEN) / 2 + 1, stored in 9(3): the fraction is lost
            wsStringMid = (Functions.length(wsInfoMsg) - wsStringLen) / 2 + 1;
            // MOVE WS-INFO-MSG(1:WS-STRING-LEN) TO WS-STRING-OUT(WS-STRING-MID:WS-STRING-LEN); a length of 0 moves nothing
            if (wsStringLen > 0) {
                wsStringOut = wsStringOut.substring(0, wsStringMid - 1) + wsInfoMsg.substring(0, wsStringLen)
                        + wsStringOut.substring(wsStringMid - 1 + wsStringLen);
            }

            ctrtupa.move("INFOMSG", wsStringOut);
            ctrtupa.move("ERRMSG", wsReturnMsg);
        }

        // ------------------------------------------------------------ 3300-SETUP-SCREEN-ATTRS, COTRTUPC.cbl:1269-1363
        void setupScreenAttrs() {
            // PROTECT ALL FIELDS
            protectAllAttrs();

            // UNPROTECT BASED ON CONTEXT
            if (detailsNotFetched() || is(TTUP_INVALID_SEARCH_KEYS) || is(TTUP_DETAILS_NOT_FOUND)
                    || (is(TTUP_CHANGES_BACKED_OUT) && oldTypeLowValuesOrSpaces())) {
                // Make Search Keys editable
                ctrtupa.setAttribute("TRTYPCD", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
            } else if (is(TTUP_SHOW_DETAILS) || is(TTUP_CHANGES_NOT_OK) || is(TTUP_CREATE_NEW_RECORD)
                    || is(TTUP_CHANGES_BACKED_OUT)) {
                unprotectFewAttrs();
            } else if (is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_CHANGES_OKAYED_AND_DONE) || deleteInProgress()) {
                // Keep all fields protected
            } else {
                ctrtupa.setAttribute("TRTYPCD", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
            }

            // POSITION CURSOR - ORDER BASED ON SCREEN LOCATION
            if (detailsNotFetched() || is(TTUP_DETAILS_NOT_FOUND) || is(TTUP_INVALID_SEARCH_KEYS)
                    || wsEditTtypFlag.equals("0") || wsEditTtypFlag.equals("B") || is(TTUP_CHANGES_OKAYED_AND_DONE)
                    || (is(TTUP_CHANGES_BACKED_OUT) && oldTypeLowValuesOrSpaces())) {
                ctrtupa.setLength("TRTYPCD", -1);
            } else if (is(TTUP_CREATE_NEW_RECORD) || wsReturnMsg.equals(NO_CHANGES_DETECTED)
                    || wsEditDescFlags.equals("0") || wsEditDescFlags.equals("B") || changesMade()
                    || is(TTUP_CHANGES_BACKED_OUT) || is(TTUP_SHOW_DETAILS)) {
                // Description
                ctrtupa.setLength("TRTYDSC", -1);
            } else {
                ctrtupa.setLength("TRTYPCD", -1);
            }

            // SETUP COLOR: Transaction Type code filter
            if (wsEditTtypFlag.equals("0") || is(TTUP_DELETE_FAILED)) {
                ctrtupa.setAttribute("TRTYPCD", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }

            if (wsEditTtypFlag.equals("B") && pgmReenter()) {
                ctrtupa.move("TRTYPCD", "*");
                ctrtupa.setAttribute("TRTYPCD", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }

            if (detailsNotFetched() || is(TTUP_DETAILS_NOT_FOUND) || is(TTUP_INVALID_SEARCH_KEYS)
                    || wsEditTtypFlag.equals("B") || wsEditTtypFlag.equals("0")) {
                return;                                                  // GO TO 3300-SETUP-SCREEN-ATTRS-EXIT
            }

            // Transaction Description Status: COPY CSSETATY REPLACING (TESTVAR1) BY DESCRIPTION, (SCRNVAR2) BY TRTYDSC
            ctrtupa.csSetAty("TRTYDSC", wsEditDescFlags.equals("0"), wsEditDescFlags.equals("B"), pgmReenter());
        }

        // ------------------------------------------------------------ 3310-PROTECT-ALL-ATTRS, COTRTUPC.cbl:1368-1372
        void protectAllAttrs() {
            ctrtupa.setAttribute("TRTYPCD", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
            ctrtupa.setAttribute("TRTYDSC", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
            ctrtupa.setAttribute("INFOMSG", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
        }

        // ------------------------------------------------------------ 3320-UNPROTECT-FEW-ATTRS, COTRTUPC.cbl:1377-1381
        void unprotectFewAttrs() {
            ctrtupa.setAttribute("TRTYDSC", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
            ctrtupa.setAttribute("INFOMSG", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
        }

        // ------------------------------------------------------------ 3390-SETUP-INFOMSG-ATTRS, COTRTUPC.cbl:1386-1392
        void setupInfomsgAttrs() {
            if (wsNoInfoMessage()) {
                ctrtupa.setAttribute("INFOMSG", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMDAR);
            } else {
                ctrtupa.setAttribute("INFOMSG", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASB);
            }
        }

        // ------------------------------------------------------------ 3391-SETUP-PFKEY-ATTRS, COTRTUPC.cbl:1397-1423
        void setupPfkeyAttrs() {
            // Enter key
            if (is(TTUP_CONFIRM_DELETE)) {
                ctrtupa.setAttribute("FKEYS", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMDAR);
            } else {
                ctrtupa.setAttribute("FKEYS", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASB);
            }
            // F4
            if (is(TTUP_SHOW_DETAILS) || is(TTUP_CONFIRM_DELETE)) {
                ctrtupa.setAttribute("FKEY04", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASB);
            }
            // F5
            if (is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_DETAILS_NOT_FOUND)) {
                ctrtupa.setAttribute("FKEY05", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASB);
            }
            // F12
            if (is(TTUP_CHANGES_OK_NOT_CONFIRMED) || is(TTUP_SHOW_DETAILS) || is(TTUP_DETAILS_NOT_FOUND)
                    || is(TTUP_CONFIRM_DELETE) || is(TTUP_CREATE_NEW_RECORD)) {
                ctrtupa.setAttribute("FKEY12", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASB);
            }
        }

        // ------------------------------------------------------------ 3400-SEND-SCREEN, COTRTUPC.cbl:1428-1441
        void sendScreen() {
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);

            // EXEC CICS SEND MAP(CCARD-NEXT-MAP) MAPSET(CCARD-NEXT-MAPSET) FROM(CTRTUPAO) CURSOR ERASE FREEKB
            //      RESP(WS-RESP-CD); the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "SEND", ccWorkArea.ccardNextMap);
            if (performed(forced)) {
                sends.add(ctrtupa.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 9000-READ-TRANTYPE, COTRTUPC.cbl:1447-1463
        void readTrantype() {
            wsThisProgcommarea.initialize(TTUP_OLD_TTYP_TYPE, TTUP_OLD_TTYP_TYPE_DESC);     // INITIALIZE TTUP-OLD-DETAILS

            wsInfoMsg = Text.spaces(WS_INFO_MSG_LENGTH);                 // SET WS-NO-INFO-MESSAGE TO TRUE

            getTransactionType();

            if (wsEditTtypFlag.equals("0")) {                           // FLG-TRANFILTER-NOT-OK
                return;                                                  // GO TO 9000-READ-TRANTYPE-EXIT
            }

            storeFetchedData();
        }

        // ------------------------------------------------------------ 9100-GET-TRANSACTION-TYPE, COTRTUPC.cbl:1469-1511
        void getTransactionType() {
            dclTransactionType.trType(get(TTUP_NEW_TTYP_TYPE));

            // SELECT TR_TYPE, TR_DESCRIPTION INTO :DCL-TR-TYPE, :DCL-TR-DESCRIPTION FROM CARDDEMO.TRANSACTION_TYPE
            //   WHERE TR_TYPE = :DCL-TR-TYPE
            Sqlca r = table.selectInto(dclTransactionType);
            hostFieldsOfForcedAnswer(r);

            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                wsTrantypeMasterReadFlag = "1";                          // SET FOUND-TRANTYPE-IN-TABLE
            } else if (r.notFound()) {
                wsInputFlag = "1";
                wsEditTtypFlag = "0";                                    // SET FLG-TRANFILTER-NOT-OK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_RECORD_NOT_FOUND;
                }
            } else if (r.sqlcode() < 0) {
                wsInputFlag = "1";
                wsEditTtypFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize("Error accessing:", " TRANSACTION_TYPE table. SQLCODE:", wsDispSqlcode, ":",
                                    r.sqlerrm())
                            .into(wsReturnMsg);
                }
            }
            // a positive warning other than +100 matches no WHEN
        }

        /**
         * A test that forces the SQLCODE of a statement that is performed (0 or a positive warning) may state what the
         * statement put in the host variables ({@code detail.host_fields}): DB2 has filled them, so the program finds them
         * there. Without such a detail the host variables hold what the statement itself fetched.
         */
        void hostFieldsOfForcedAnswer(Sqlca r) {
            Optional<Responses.Forced> forced = sql.forced();
            if (forced.isEmpty() || r.sqlcode() < 0 || r.notFound()) {
                return;
            }
            Map<String, String> host = Cics.area(forced, "host_fields");
            if (host.containsKey("DCL-TR-TYPE")) {
                dclTransactionType.trType(host.get("DCL-TR-TYPE"));
            }
            if (host.containsKey("DCL-TR-DESCRIPTION-TEXT")) {
                dclTransactionType.trDescriptionText(host.get("DCL-TR-DESCRIPTION-TEXT"));
            }
            if (host.containsKey("DCL-TR-DESCRIPTION-LEN")) {
                dclTransactionType.trDescriptionLen(Integer.parseInt(host.get("DCL-TR-DESCRIPTION-LEN").strip()));
            }
        }

        // ------------------------------------------------------------ 9500-STORE-FETCHED-DATA, COTRTUPC.cbl:1517-1527
        void storeFetchedData() {
            wsThisProgcommarea.initialize(TTUP_OLD_TTYP_TYPE, TTUP_OLD_TTYP_TYPE_DESC);     // INITIALIZE TTUP-OLD-DETAILS
            // Transaction Type data
            move(TTUP_OLD_TTYP_TYPE, dclTransactionType.trType());
            // MOVE DCL-TR-DESCRIPTION-TEXT(1:DCL-TR-DESCRIPTION-LEN) TO TTUP-OLD-TTYP-TYPE-DESC
            move(TTUP_OLD_TTYP_TYPE_DESC, dclTransactionType.trDescriptionText().substring(0, dclTransactionType.trDescriptionLen()));
        }

        // ------------------------------------------------------------ 9600-WRITE-PROCESSING, COTRTUPC.cbl:1531-1592
        void writeProcessing() {
            // Update Transaction Type
            dclTransactionType.trType(get(TTUP_NEW_TTYP_TYPE));
            dclTransactionType.trDescriptionText(Functions.trim(get(TTUP_NEW_TTYP_TYPE_DESC)));
            dclTransactionType.trDescriptionLen(Functions.length(get(TTUP_NEW_TTYP_TYPE_DESC)));

            // UPDATE CARDDEMO.TRANSACTION_TYPE SET TR_DESCRIPTION = :DCL-TR-DESCRIPTION WHERE TR_TYPE = :DCL-TR-TYPE
            Sqlca r = table.update(dclTransactionType.trType(), dclTransactionType.trDescription());

            // Did Transaction Type update succeed ?
            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                task.unitOfWork().commit();                              // EXEC CICS SYNCPOINT
            } else if (r.notFound()) {
                insertRecord();
            } else if (r.sqlcode() == -911) {
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = COULD_NOT_LOCK_REC_FOR_UPDATE;
                }
            } else if (r.sqlcode() < 0) {
                wsReturnMsg = TABLE_UPDATE_FAILED;
                // STRING writes over the message just set (no WITH POINTER: from the first character)
                wsReturnMsg = StringStatement.string()
                        .delimitedBySize("Error updating:", " TRANSACTION_TYPE Table. SQLCODE:", wsDispSqlcode, ":", r.sqlerrm())
                        .into(wsReturnMsg);
            }
            // a positive warning other than +100 matches no WHEN

            if (wsReturnMsg.equals(COULD_NOT_LOCK_REC_FOR_UPDATE)) {
                setChangeAction(TTUP_CHANGES_OKAYED_LOCK_ERROR);
            } else if (wsReturnMsg.equals(TABLE_UPDATE_FAILED)) {
                setChangeAction(TTUP_CHANGES_OKAYED_BUT_FAILED);
            } else if (wsReturnMsg.equals(DATA_WAS_CHANGED_BEFORE_UPDATE)) {
                setChangeAction(TTUP_SHOW_DETAILS);
            } else {
                setChangeAction(TTUP_CHANGES_OKAYED_AND_DONE);
            }
        }

        // ------------------------------------------------------------ 9700-INSERT-RECORD, COTRTUPC.cbl:1596-1620
        void insertRecord() {
            // INSERT INTO CARDDEMO.TRANSACTION_TYPE (TR_TYPE, TR_DESCRIPTION) VALUES (:DCL-TR-TYPE, :DCL-TR-DESCRIPTION)
            Sqlca r = table.insert(dclTransactionType.trType(), dclTransactionType.trDescription());

            // no MOVE SQLCODE TO WS-DISP-SQLCODE here: the message shows the SQLCODE of the UPDATE
            if (r.sqlcode() == 0) {
                task.unitOfWork().commit();                              // EXEC CICS SYNCPOINT
            } else {
                wsReturnMsg = TABLE_UPDATE_FAILED;
                wsReturnMsg = StringStatement.string()
                        .delimitedBySize("Error inserting record into:", " TRANSACTION_TYPE Table. SQLCODE:", wsDispSqlcode, ":",
                                r.sqlerrm())
                        .into(wsReturnMsg);
                // GO TO 9700-INSERT-RECORD-EXIT
            }
        }

        // ------------------------------------------------------------ 9800-DELETE-PROCESSING, COTRTUPC.cbl:1624-1663
        void deleteProcessing() {
            dclTransactionType.trType(get(TTUP_OLD_TTYP_TYPE));

            // DELETE FROM CARDDEMO.TRANSACTION_TYPE WHERE TR_TYPE = :DCL-TR-TYPE
            Sqlca r = table.delete(dclTransactionType.trType());

            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                setChangeAction(TTUP_DELETE_DONE);
                task.unitOfWork().commit();                              // EXEC CICS SYNCPOINT
            } else if (r.sqlcode() == -532) {
                wsReturnMsg = RECORD_DELETE_FAILED;
                wsReturnMsg = StringStatement.string()
                        .delimitedBySize("Please delete associated child records first:", "SQLCODE :", wsDispSqlcode, ":",
                                r.sqlerrm(), r.sqlerrm())
                        .into(wsReturnMsg);
            } else {
                wsReturnMsg = RECORD_DELETE_FAILED;
                setChangeAction(TTUP_DELETE_FAILED);
                wsReturnMsg = StringStatement.string()
                        .delimitedBySize("Delete failed with message:", "SQLCODE :", wsDispSqlcode, ":", r.sqlerrm())
                        .into(wsReturnMsg);
            }
        }

        /** MOVE SQLCODE TO WS-DISP-SQLCODE (PIC ----9). */
        void moveSqlcodeToDisp(Sqlca r) {
            wsDispSqlcode = NumericEdit.format(BigDecimal.valueOf(r.sqlcode()), "----9");
        }

        // ------------------------------------------------------------ WS-THIS-PROGCOMMAREA and conditions

        String get(String field) {
            return wsThisProgcommarea.get(field);
        }

        void move(String field, String value) {
            wsThisProgcommarea.move(field, value);
        }

        void setChangeAction(String value) {
            move(TTUP_CHANGE_ACTION, value);
        }

        /** TTUP-CHANGE-ACTION holds the value of one of its single-valued 88 levels. */
        boolean is(String changeAction) {
            return get(TTUP_CHANGE_ACTION).equals(changeAction);
        }

        /** 88 TTUP-DETAILS-NOT-FETCHED VALUES LOW-VALUES, SPACES. */
        boolean detailsNotFetched() {
            String a = get(TTUP_CHANGE_ACTION);
            return Text.isLowValues(a) || Text.isSpaces(a);
        }

        /** 88 TTUP-DELETE-IN-PROGRESS VALUES '9', '8', '7', '6'. */
        boolean deleteInProgress() {
            return List.of("9", "8", "7", "6").contains(get(TTUP_CHANGE_ACTION));
        }

        /** 88 TTUP-CHANGES-MADE VALUES 'E', 'N', 'L', 'F'. */
        boolean changesMade() {
            return List.of("E", "N", "L", "F").contains(get(TTUP_CHANGE_ACTION));
        }

        /** 88 TTUP-CHANGES-FAILED VALUES 'L', 'F'. */
        boolean changesFailed() {
            return is(TTUP_CHANGES_OKAYED_LOCK_ERROR) || is(TTUP_CHANGES_OKAYED_BUT_FAILED);
        }

        /** {@code TTUP-OLD-DETAILS EQUAL LOW-VALUES OR TTUP-OLD-DETAILS EQUAL SPACES}: the group of 52 characters. */
        boolean oldDetailsLowValuesOrSpaces() {
            String g = get(TTUP_OLD_TTYP_TYPE) + get(TTUP_OLD_TTYP_TYPE_DESC);
            return Text.isLowValues(g) || Text.isSpaces(g);
        }

        /** {@code TTUP-OLD-TTYP-TYPE = LOW-VALUES OR TTUP-OLD-TTYP-TYPE = SPACES}. */
        boolean oldTypeLowValuesOrSpaces() {
            return empty(get(TTUP_OLD_TTYP_TYPE));
        }

        boolean aid(String value) {
            return ccWorkArea.ccardAidIs(value);
        }

        boolean inputError() {
            return wsInputFlag.equals("1");
        }

        /** 88 WS-RETURN-MSG-OFF VALUE SPACES. */
        boolean wsReturnMsgOff() {
            return Text.isSpaces(wsReturnMsg);
        }

        /** 88 WS-NO-INFO-MESSAGE VALUES SPACES LOW-VALUES. */
        boolean wsNoInfoMessage() {
            return Text.isSpaces(wsInfoMsg) || Text.isLowValues(wsInfoMsg);
        }

        boolean fromProgramIs(String program) {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, program);
        }

        /** 88 CDEMO-PGM-ENTER VALUE 0 of CDEMO-PGM-CONTEXT 9(01). */
        boolean pgmEnter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_ENTER);
        }

        /** 88 CDEMO-PGM-REENTER VALUE 1. */
        boolean pgmReenter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER);
        }

        void setPgmEnter() {
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);
        }

        void setPgmReenter() {
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);
        }

        /** {@code field = SPACES OR field = LOW-VALUES}. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        /** {@code field = '*' OR field = SPACES}. */
        private static boolean starOrSpaces(String field) {
            return field.equals(Text.move("*", field.length())) || Text.isSpaces(field);
        }

        /** An alphanumeric comparison of two values of any length, as COBOL compares them: the shorter padded with spaces. */
        static boolean sameText(String a, String b) {
            int n = Math.max(a.length(), b.length());
            return Text.move(a, n).equals(Text.move(b, n));
        }

        /** A command with RESP is performed when no answer is forced or the forced answer is NORMAL (decision PC1). */
        private static boolean performed(Optional<Responses.Forced> forced) {
            return forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL;
        }
    }
}
