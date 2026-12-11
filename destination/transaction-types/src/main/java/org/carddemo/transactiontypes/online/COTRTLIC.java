package org.carddemo.transactiontypes.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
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
 * COTRTLIC, the list of transaction types for update and delete ({@code legacy/app/app-transaction-type-db2/cbl/COTRTLIC.cbl}),
 * transaction CTLI, map CTRTLIA of map set COTRTLI. One task of the pseudo-conversation: paragraphs and working-storage
 * names are those of the source, in its order. The page of the previous task (its first and last keys, its page number,
 * the seven rows it showed, the row selected and the pending delete or update) travels in WS-THIS-PROGCOMMAREA, after
 * CARDDEMO-COMMAREA in the 2000-byte commarea of the RETURN. The table is read and changed through
 * {@link TransactionTypeTable} of this module, on the {@link ExecSql} of the task.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>1210-EDIT-ARRAY runs before the filter edits that set WS-TYPEFILTER-CHANGED and WS-DESCFILTER-CHANGED
 *       ({@code :965-972}), so its test of them ({@code :991-994}) always reads the spaces of INITIALIZE.</li>
 *   <li>The PF7 WHEN is written twice ({@code :721-734}): one branch. PF3 never reaches its WHEN ({@code :738}): it has left
 *       by XCTL or been turned into ENTER before.</li>
 *   <li>The UPDATE branch of PF10 ({@code :854-868}) does not GO TO COMMON-RETURN: it falls out of the EVALUATE to the
 *       tail of 0000-MAIN, which returns the same way.</li>
 *   <li>The backward read treats +100 as an error ({@code :1777-1789}) and fetches after an OPEN that failed
 *       ({@code :1746-1749}); the forward read's main FETCH error is labelled "close" ({@code :1712}).</li>
 *   <li>A DELETE answered +100 takes the generic failure branch ({@code :1926-1934}); an UPDATE answered with a positive
 *       warning other than +100 matches no WHEN ({@code :1854-1889}).</li>
 *   <li>INITIALIZE WS-MISC-STORAGE ({@code :500-502}) sets WS-DSNTIAC-MESG-LEN, the length of DSNTIAC's message area
 *       ({@code CSDB2RWY.cpy:37300}), to zero: see {@link #dsntiac}.</li>
 * </ul>
 *
 * Not translated, because nothing performs it: {@code SEND-PLAIN-TEXT} ({@code :2066-2079}). Copied and never used:
 * CSDAT01Y's timestamp, CSMSG01Y, CSUSR01Y, CVACT02Y, WS-ROW-RECORDS-CHANGED, WS-TYPE-CD-DELETE-FILTER, WS-EDIT-SELECT-COUNTER,
 * TRAN-TYPE-CD-X, the LIT- names of the update map, LIT-TRANTYPE-TABLE.
 */
public final class COTRTLIC implements OnlineProgram {

    // WS-CONSTANTS, COTRTLIC.cbl:42-60
    static final String LIT_THISPGM = "COTRTLIC";
    static final String LIT_THISTRANID = "CTLI";
    static final String LIT_THISMAPSET = "COTRTLI";
    static final String LIT_THISMAP = "CTRTLIA";
    static final String LIT_ADMINPGM = "COADM01C";
    static final String LIT_ADMINTRANID = "CA00";
    static final String LIT_ADDTPGM = "COTRTUPC";
    static final String LIT_ADDTTRANID = "CTTU";
    static final String LIT_ADDTMAPSET = "COTRTUP";
    static final String LIT_ADDTMAP = "CTRTUPA";
    static final String LIT_DSNTIAC = "DSNTIAC";
    /** LIT-ASTERISK PIC X(7) VALUE '*'. */
    static final String LIT_ASTERISK = Text.move("*", 7);
    static final int WS_MAX_SCREEN_LINES = 7;
    /** LIT-ALL-ALPHANUM-FROM-X: LIT-UPPER, LIT-LOWER, LIT-NUMBERS (:65-72). */
    static final String LIT_ALL_ALPHANUM_FROM_X = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    // the 88 levels of WS-INFO-MSG X(45), :236-248
    static final int WS_INFO_MSG_LENGTH = 45;
    static final String WS_INFORM_REC_ACTIONS = Text.move("Type U to update, D to delete any record", 45);
    static final String WS_INFORM_DELETE = Text.move("Delete HIGHLIGHTED row ? Press F10 to confirm", 45);
    static final String WS_INFORM_UPDATE = Text.move("Update HIGHLIGHTED row. Press F10 to save", 45);
    static final String WS_INFORM_DELETE_SUCCESS = Text.move("HIGHLIGHTED row deleted.Hit Enter to continue", 45);
    static final String WS_INFORM_UPDATE_SUCCESS = Text.move("HIGHLIGHTED row was updated", 45);
    // the 88 levels of WS-RETURN-MSG X(75), :249-262
    static final int WS_RETURN_MSG_LENGTH = 75;
    static final String WS_EXIT_MESSAGE = Text.move("PF03 pressed. Exiting", 75);
    static final String WS_MESG_NO_RECORDS_FOUND = Text.move("No records found for this search condition.", 75);
    static final String WS_MESG_NO_MORE_RECORDS = Text.move("No more pages for these search conditions", 75);
    static final String WS_MESG_MORE_THAN_1_ACTION = Text.move("Please select only 1 action", 75);
    static final String WS_MESG_INVALID_ACTION_CODE = Text.move("Action code selected is invalid", 75);
    static final String WS_MESG_NO_CHANGES_DETECTED = Text.move("No change detected with respect to database values.", 75);
    /** WS-LONG-MSG PIC X(800) (:235). */
    static final int WS_LONG_MSG_LENGTH = 800;

    // WS-THIS-PROGCOMMAREA, COTRTLIC.cbl:377-418
    static final String WS_CA_TYPE_CD = "WS-CA-TYPE-CD";
    static final String WS_CA_TYPE_DESC = "WS-CA-TYPE-DESC";
    static final String WS_CA_ROW_SELECTED = "WS-CA-ROW-SELECTED";
    static final String WS_CA_LAST_TR_CODE = "WS-CA-LAST-TR-CODE";
    static final String WS_CA_FIRST_TR_CODE = "WS-CA-FIRST-TR-CODE";
    static final String WS_CA_SCREEN_NUM = "WS-CA-SCREEN-NUM";
    static final String WS_CA_LAST_PAGE_DISPLAYED = "WS-CA-LAST-PAGE-DISPLAYED";
    static final String WS_CA_NEXT_PAGE_IND = "WS-CA-NEXT-PAGE-IND";
    static final String WS_CA_DELETE_FLAG = "WS-CA-DELETE-FLAG";
    static final String WS_CA_UPDATE_FLAG = "WS-CA-UPDATE-FLAG";
    /** The elementary items of WS-CA-PAGING-VARIABLES (:397-410), for INITIALIZE. */
    static final String[] WS_CA_PAGING_VARIABLES = {WS_CA_LAST_TR_CODE, WS_CA_FIRST_TR_CODE, WS_CA_SCREEN_NUM,
        WS_CA_LAST_PAGE_DISPLAYED, WS_CA_NEXT_PAGE_IND};

    /**
     * The commarea after CARDDEMO-COMMAREA: WS-THIS-PROGCOMMAREA (:377-418). Its rows are named as the OCCURS elements,
     * {@code WS-CA-ROW-TR-CODE-OUT(1)} to {@code (7)} and {@code WS-CA-ROW-TR-DESC-OUT(i)}, interleaved as
     * WS-CA-EACH-ROW-OUT lays them out.
     */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = buildLayout();

    private static Commarea.Layout buildLayout() {
        List<Commarea.Field> f = new ArrayList<>(List.of(
                Commarea.Field.alphanumeric(WS_CA_TYPE_CD, 2).withValue("  "),         // :378-379 VALUE SPACES
                Commarea.Field.alphanumeric(WS_CA_TYPE_DESC, 50)));                    // :381
        for (int i = 1; i <= WS_MAX_SCREEN_LINES; i++) {
            f.add(Commarea.Field.alphanumeric(rowTrCodeOut(i), 2));                   // :391
            f.add(Commarea.Field.alphanumeric(rowTrDescOut(i), 50));                  // :392
        }
        f.addAll(List.of(
                Commarea.Field.of(WS_CA_ROW_SELECTED, "S9(4)", Usage.COMP).withValue("0"),  // :395-396
                Commarea.Field.alphanumeric(WS_CA_LAST_TR_CODE, 2),
                Commarea.Field.alphanumeric(WS_CA_FIRST_TR_CODE, 2),
                Commarea.Field.of(WS_CA_SCREEN_NUM, "9(1)", Usage.DISPLAY),
                Commarea.Field.of(WS_CA_LAST_PAGE_DISPLAYED, "9(1)", Usage.DISPLAY),
                Commarea.Field.alphanumeric(WS_CA_NEXT_PAGE_IND, 1),
                Commarea.Field.alphanumeric(WS_CA_DELETE_FLAG, 1),
                Commarea.Field.alphanumeric(WS_CA_UPDATE_FLAG, 1)));
        return new Commarea.Layout(f);
    }

    static String rowTrCodeOut(int i) {
        return "WS-CA-ROW-TR-CODE-OUT(" + i + ")";
    }

    static String rowTrDescOut(int i) {
        return "WS-CA-ROW-TR-DESC-OUT(" + i + ")";
    }

    @Override
    public String name() {
        return "COTRTLIC";
    }

    @Override
    public Reply handle(Task task) {
        // no HANDLE ABEND in this program: an abend of the platform is not caught
        Run run = new Run(task);
        try {
            run.main();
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

    /**
     * {@code CALL 'DSNTIAC' USING DFHEIBLK, DFHCOMMAREA, SQLCA, WS-DSNTIAC-FORMATTED, WS-DSNTIAC-LRECL}
     * ({@code CSDB2RPY.cpy:59-64}): DB2's routine that formats the message of the SQLCA into the message area, a halfword
     * length (WS-DSNTIAC-MESG-LEN) followed by the area, in lines of LRECL characters; its answer is RETURN-CODE. Its
     * documented contract (DSNTIAR and DSNTIAC; third-party documentation of the routine, IBM's page not retrieved, not
     * verified by execution): the message area is at least 240 bytes, the LRECL 72 to 240; return code 8 when the LRECL
     * is out of range, 12 when the message area is too small. COTRTLIC sets the LRECL to 72 before each call
     * ({@code CSDB2RPY.cpy:58}) but INITIALIZE WS-MISC-STORAGE has set the length of the message area to zero, so every
     * call answers 12 and formats nothing: the program then shows its own fallback text, {@code DSNTIAC CD12}
     * ({@code CSDB2RPY.cpy:206410-206450}). A call with a message area of 240 bytes or more never happens in this
     * program, so formatting is not written here: it is refused (decision recorded in the pull request).
     *
     * @return the RETURN-CODE of the call
     */
    static int dsntiac(int mesgLen, int lrecl) {
        if (lrecl < 72 || lrecl > 240) {
            return 8;
        }
        if (mesgLen < 240) {
            return 12;
        }
        throw new IllegalStateException("DSNTIAC with a message area of " + mesgLen
                + " bytes: formatting DB2's message text is not answered here (COTRTLIC never passes one)");
    }

    /** The working storage of one task (COTRTLIC.cbl:37-490) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, :84-322, as INITIALIZE (:500-502) leaves it: PIC X to spaces, numbers to zero
        int wsRespCd;
        String wsTranid;
        String wsInputFlag;                // 88 INPUT-OK '0' ' ' LOW-VALUES, INPUT-ERROR '1'
        String wsEditTypeFlag;             // 88 FLG-TYPEFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsEditDescFlag;             // 88 FLG-DESCFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsTypefilterChanged;        // 88 FLG-TYPEFILTER-CHANGED-NO LOW-VALUES, -YES 'Y'
        String wsDescfilterChanged;        // 88 FLG-DESCFILTER-CHANGED-NO LOW-VALUES, -YES 'Y'
        String wsDeleteStatus;             // 88 FLG-DELETED-NO LOW-VALUES, FLG-DELETED-YES 'Y'
        String wsUpdateStatus;             // 88 FLG-UPDATED-NO LOW-VALUES, FLG-UPDATE-COMPLETED 'Y'
        String wsRowSelectionChanged;      // 88 FLG-ROW-SELECTION-CHANGED-NO LOW-VALUES, -YES 'Y'
        String wsBadSelectionAction;       // 88 FLG-BAD-ACTIONS-SELECTED-NO LOW-VALUES, -YES 'Y'
        String wsArrayDescriptionFlgs;     // 88 FLG-ROW-DESCRIPTION-ISVALID LOW-VALUES SPACES, -NOT-OK '0', -BLANK 'B'
        String wsDatachangedFlag;          // 88 NO-CHANGES-FOUND '0', CHANGES-HAVE-OCCURRED '1'
        String wsEditVariableName;         // X(25)
        String wsEditAlphanumOnly;         // X(256)
        int wsEditAlphanumLength;
        String wsEditAlphanumOnlyFlags;    // 88 FLG-ALPHNANUM-ISVALID LOW-VALUES, -NOT-OK '0', -BLANK 'B'
        int wsRecordsCount;                // S9(4) COMP-3
        final String[] wsRowTrCodeIn = new String[WS_MAX_SCREEN_LINES + 1];   // WS-ROW-TR-CODE-IN(1:7) X(2)
        final String[] wsRowTrDescIn = new String[WS_MAX_SCREEN_LINES + 1];   // WS-ROW-TR-DESC-IN(1:7) X(50)
        char[] wsEditSelectFlags;          // WS-EDIT-SELECT(1:7)
        char[] wsEditSelectErrorFlags;     // WS-ROW-TRTSELECT-ERROR(1:7)
        int i;
        int iSelected;
        int wsActionsRequested;            // 88 WS-ONLY-1-ACTION 1, WS-MORETHAN1ACTION 2 THRU 7
        int wsDeletesRequested;
        int wsUpdatesRequested;
        int wsNoActionsSelected;
        int wsValidActionsSelected;        // 88 WS-ONLY-1-VALID-ACTION 1
        String flgProtectSelectRows;       // 88 FLG-PROTECT-SELECT-ROWS-NO '0', -YES '1'
        String wsLongMsg;                  // X(800)
        String wsInfoMsg;                  // X(45)
        String wsReturnMsg;                // X(75)
        String wsPfkFlag;                  // 88 PFK-VALID '0', PFK-INVALID '1'
        int wsStringMid;
        int wsStringLen;
        String wsStringOut;                // X(45)
        String wsStartKey;                 // X(02)
        String wsTypeCdFilter;             // X(02)
        String wsTypeDescFilter;           // X(52)
        // EXEC SQL INCLUDE CSDB2RWY (:304), inside WS-MISC-STORAGE
        String wsDispSqlcode;              // PIC ----9
        int wsDummyDb2Int;
        String wsDb2ProcessingFlag;        // 88 WS-DB2-OK '0', WS-DB2-ERROR '1'
        String wsDb2CurrentAction;         // X(72)
        int wsDsntiacMesgLen;              // S9(4) COMP VALUE +720, zero after INITIALIZE
        String wsDsntiacFmtdText;          // 10 x X(72)
        int wsDsntiacLrecl;                // S9(4) COMP VALUE +72
        String wsDsntiacErrMsg;            // X(10)
        String wsDsntiacErrCdX;            // X(02), redefined by WS-DSNTIAC-ERR-CD 9(02)
        String wsInTypeCd;                 // X(02)
        String wsInTypeDesc;               // X(50)
        int wsRowNumber;
        String wsRecordsToProcessFlag;     // 88 READ-LOOP-EXIT '0', MORE-RECORDS-TO-READ '1'

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final DclTransactionType dclTransactionType = new DclTransactionType();          // EXEC SQL INCLUDE DCLTRTYP
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();
        final SymbolicMap ctrtlia = SymbolicMap.of(LIT_THISMAP);                          // COPY COTRTLI
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y

        final Task task;
        final ExecSql sql;
        final TransactionTypeTable table;
        final TransactionTypeTable.TypeCursor cTrTypeForward;
        final TransactionTypeTable.TypeCursor cTrTypeBackward;
        boolean eibcalenZero;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            this.sql = ExecSql.of(task);
            this.table = new TransactionTypeTable(sql);
            this.cTrTypeForward = table.forwardCursor();                // DECLARE C-TR-TYPE-FORWARD, :338-352
            this.cTrTypeBackward = table.backwardCursor();              // DECLARE C-TR-TYPE-BACKWARD, :354-368
            initializeWsMiscStorage();
        }

        /** INITIALIZE WS-MISC-STORAGE: PIC X to spaces, numbers to zero, FILLERs and REDEFINES untouched. */
        void initializeWsMiscStorage() {
            wsRespCd = 0;
            wsTranid = Text.spaces(4);
            wsInputFlag = " ";
            wsEditTypeFlag = " ";
            wsEditDescFlag = " ";
            wsTypefilterChanged = " ";
            wsDescfilterChanged = " ";
            wsDeleteStatus = " ";
            wsUpdateStatus = " ";
            wsRowSelectionChanged = " ";
            wsBadSelectionAction = " ";
            wsArrayDescriptionFlgs = " ";
            wsDatachangedFlag = " ";
            wsEditVariableName = Text.spaces(25);
            wsEditAlphanumOnly = Text.spaces(256);
            wsEditAlphanumLength = 0;
            wsEditAlphanumOnlyFlags = " ";
            wsRecordsCount = 0;
            for (int r = 1; r <= WS_MAX_SCREEN_LINES; r++) {
                wsRowTrCodeIn[r] = Text.spaces(2);
                wsRowTrDescIn[r] = Text.spaces(50);
            }
            wsEditSelectFlags = Text.spaces(7).toCharArray();
            wsEditSelectErrorFlags = Text.spaces(7).toCharArray();
            i = 0;
            iSelected = 0;
            wsActionsRequested = 0;
            wsDeletesRequested = 0;
            wsUpdatesRequested = 0;
            wsNoActionsSelected = 0;
            wsValidActionsSelected = 0;
            flgProtectSelectRows = " ";
            wsLongMsg = Text.spaces(WS_LONG_MSG_LENGTH);
            wsInfoMsg = Text.spaces(WS_INFO_MSG_LENGTH);
            wsReturnMsg = Text.spaces(WS_RETURN_MSG_LENGTH);
            wsPfkFlag = " ";
            wsStringMid = 0;
            wsStringLen = 0;
            wsStringOut = Text.spaces(45);
            wsStartKey = Text.spaces(2);
            wsTypeCdFilter = Text.spaces(2);
            wsTypeDescFilter = Text.spaces(52);
            wsDispSqlcode = NumericEdit.format(BigDecimal.ZERO, "----9");
            wsDummyDb2Int = 0;
            wsDb2ProcessingFlag = " ";
            wsDb2CurrentAction = Text.spaces(72);
            wsDsntiacMesgLen = 0;
            wsDsntiacFmtdText = Text.spaces(720);
            wsDsntiacLrecl = 0;
            wsDsntiacErrMsg = Text.spaces(10);
            wsDsntiacErrCdX = Text.spaces(2);
            wsInTypeCd = Text.spaces(2);
            wsInTypeDesc = Text.spaces(50);
            wsRowNumber = 0;
            wsRecordsToProcessFlag = " ";
        }

        // ------------------------------------------------------------ 0000-MAIN, COTRTLIC.cbl:498-897
        void main() {
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA
            // (WS-MISC-STORAGE: done by the constructor; WS-COMMAREA is built at COMMON-RETURN)

            wsTranid = LIT_THISTRANID;
            wsReturnMsg = Text.spaces(WS_RETURN_MSG_LENGTH);  // SET WS-RETURN-MSG-OFF TO TRUE

            eibcalenZero = task.commarea().isEmpty();
            if (eibcalenZero) {
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_ADMIN);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                setCaFirstPage();
                setCaLastPageNotShown();
            } else {
                carddemoCommarea.receive(task.commarea().get());       // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                wsThisProgcommarea.receive(task.commarea().get());     // the bytes after it
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            // If coming in from menu. Lets forget the past and start afresh
            if ((pgmEnter() && !fromProgramIs(LIT_THISPGM))
                    || (aid(CcWorkArea.CCARD_AID_PFK03) && fromTranidIs(LIT_ADDTTRANID))) {
                wsThisProgcommarea.initialize();
                setPgmEnter();
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                setCaFirstPage();
                setCaLastPageNotShown();
            }

            // If something is present in commarea and the from program is this program itself, read and edit the inputs
            if (!eibcalenZero && fromProgramIs(LIT_THISPGM)) {
                receiveMap();                                // PERFORM 1000-RECEIVE-MAP
            }

            // Check the mapped key to see if its valid at this point
            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            if (aid(CcWorkArea.CCARD_AID_ENTER) || aid(CcWorkArea.CCARD_AID_PFK02) || aid(CcWorkArea.CCARD_AID_PFK03)
                    || aid(CcWorkArea.CCARD_AID_PFK07) || aid(CcWorkArea.CCARD_AID_PFK08)
                    || (aid(CcWorkArea.CCARD_AID_PFK10) && caDeleteRequested())
                    || (aid(CcWorkArea.CCARD_AID_PFK10) && caUpdateRequested())) {
                wsPfkFlag = "0";
            }
            if (wsPfkFlag.equals("1")) {
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
            }

            // If the user pressed PF3 go back to main menu
            if (aid(CcWorkArea.CCARD_AID_PFK03)) {
                String fromTranid = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID);
                if (Text.isLowValues(fromTranid) || Text.isSpaces(fromTranid) || fromTranidIs(LIT_THISTRANID)) {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, LIT_ADMINTRANID);
                } else {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, fromTranid);
                }

                String fromProgram = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM);
                if (Text.isLowValues(fromProgram) || Text.isSpaces(fromProgram) || fromProgramIs(LIT_THISPGM)) {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, LIT_ADMINPGM);
                } else {
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, fromProgram);
                }

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_ADMIN);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);

                task.unitOfWork().commit();                  // EXEC CICS SYNCPOINT
                // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                xctl(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM));
            }

            // If the user pressed PF2 transfer to add screen
            if (aid(CcWorkArea.CCARD_AID_PFK02) && fromProgramIs(LIT_THISPGM)) {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, LIT_ADDTPGM);

                ccWorkArea.ccardNextMapset = Text.move(LIT_ADDTMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
                ccWorkArea.ccardNextMap = Text.move(LIT_ADDTMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
                wsReturnMsg = WS_EXIT_MESSAGE;               // SET WS-EXIT-MESSAGE: neither shown nor passed

                setPgmEnter();
                // EXEC CICS XCTL PROGRAM(LIT-ADDTPGM) COMMAREA(CARDDEMO-COMMAREA)
                xctl(LIT_ADDTPGM);
            }

            // If the user did not press PF8, lets reset the last page flag
            if (!aid(CcWorkArea.CCARD_AID_PFK08)) {
                setCaLastPageNotShown();
            }

            // If the user pressed F10 to confirm delete but changed some criteria on screen, treat it as ENTER
            if (aid(CcWorkArea.CCARD_AID_PFK10)) {
                if ((caDeleteRequested() || caUpdateRequested())
                        && Text.isLowValues(wsTypefilterChanged)
                        && Text.isLowValues(wsDescfilterChanged)
                        && Text.isLowValues(wsRowSelectionChanged)) {
                    // CONTINUE
                } else {
                    ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
                }
            }

            // Check Db2 connectivity. Quit if no Access.
            primingQuery();
            if (wsDb2Error()) {
                sendLongText();                              // ends the task with EXEC CICS RETURN
            }

            // Now we decide what to do
            if (inputError()) {
                // ASK FOR CORRECTIONS TO INPUTS
                ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);

                ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
                ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
                ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                if (!wsEditTypeFlag.equals("0") && !wsEditDescFlag.equals("0")) {
                    readForward();
                }
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK07) && caFirstPage()) {
                // PAGE UP - PF7 - BUT ALREADY ON FIRST PAGE (the WHEN is written twice, :721-727: one branch)
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                readForward();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK03) || (pgmReenter() && !fromProgramIs(LIT_THISPGM))) {
                // BACK - PF3 IF WE CAME FROM SOME OTHER PROGRAM
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
                initializeWsMiscStorage();

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_ADMIN);
                setPgmEnter();
                setCaFirstPage();
                setCaLastPageNotShown();

                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);

                readForward();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK08) && caNextPageExists()) {
                // PAGE DOWN
                wsStartKey = wsThisProgcommarea.get(WS_CA_LAST_TR_CODE);
                addToScreenNum(1);                           // ADD +1 TO WS-CA-SCREEN-NUM
                readForward();
                wsEditSelectFlags = Text.spaces(7).toCharArray();           // INITIALIZE WS-EDIT-SELECT-FLAGS
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK07) && !caFirstPage()) {
                // PAGE UP
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                addToScreenNum(-1);                          // SUBTRACT 1 FROM WS-CA-SCREEN-NUM
                readBackwards();
                wsEditSelectFlags = Text.spaces(7).toCharArray();           // INITIALIZE WS-EDIT-SELECT-FLAGS
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_ENTER) && wsDeletesRequested > 0 && fromProgramIs(LIT_THISPGM)) {
                // ENTER AND DELETE REQUESTED
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                if (!wsEditTypeFlag.equals("0") && !wsEditDescFlag.equals("0")) {
                    readForward();
                }
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK10) && wsDeletesRequested > 0 && fromProgramIs(LIT_THISPGM)) {
                // F10 AFTER DELETE CONFIRM REQUESTED
                deleteRecord();

                if (caDeleteSucceeded()) {
                    wsDeleteStatus = "Y";                    // SET FLG-DELETED-YES
                } else {
                    wsDeleteStatus = Text.lowValues(1);      // SET FLG-DELETED-NO
                }

                sendMap();

                if (wsDeleteStatus.equals("Y")) {
                    carddemoCommarea.initialize();
                    wsThisProgcommarea.initialize();
                    initializeWsMiscStorage();
                    setPgmEnter();
                    setCaFirstPage();
                    setCaLastPageNotShown();
                }
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_ENTER) && wsUpdatesRequested > 0 && fromProgramIs(LIT_THISPGM)) {
                // ENTER AND UPDATE REQUESTED
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                if (!wsEditTypeFlag.equals("0") && !wsEditDescFlag.equals("0")) {
                    readForward();
                }
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK10) && wsUpdatesRequested > 0 && fromProgramIs(LIT_THISPGM)) {
                // F10 AFTER UPDATE CONFIRM REQUESTED: no GO TO COMMON-RETURN, falls out of the EVALUATE
                updateRecord();
                if (caUpdateSucceeded()) {
                    wsUpdateStatus = "Y";                    // SET FLG-UPDATE-COMPLETED
                }
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                readForward();
                sendMap();
            } else {
                wsStartKey = wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE);
                readForward();
                sendMap();
                commonReturn();
            }

            // If we had an error setup error message to display and return (:882-893)
            if (inputError()) {
                ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
                ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
                ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
                commonReturn();
            }
            ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
            commonReturn();
        }

        void xctl(String program) {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of(program.stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ COMMON-RETURN, COTRTLIC.cbl:899-915
        void commonReturn() {
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
            // MOVE CARDDEMO-COMMAREA TO WS-COMMAREA, then WS-THIS-PROGCOMMAREA after it; the rest of the 2000 bytes holds
            // the spaces of INITIALIZE WS-COMMAREA
            Map<String, String> wsCommarea = new LinkedHashMap<>(carddemoCommarea.asMap());
            wsCommarea.putAll(wsThisProgcommarea.asMap());
            // EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) LENGTH(LENGTH OF WS-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(LIT_THISTRANID));
            transferCommarea = wsCommarea;
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ 1000-RECEIVE-MAP, COTRTLIC.cbl:919-928
        void receiveMap() {
            receiveScreen();
            editInputs();
        }

        // ------------------------------------------------------------ 1100-RECEIVE-SCREEN, COTRTLIC.cbl:930-958
        void receiveScreen() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CTRTLIAI) RESP(WS-RESP-CD); never tested
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", LIT_THISMAP);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                ctrtlia.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                ctrtlia.setInput(Cics.area(forced, "map_fields_after_command"));
                wsRespCd = Cics.resp(forced.get());
            }

            wsInTypeCd = Text.move(ctrtlia.get("TRTYPE"), 2);
            wsInTypeDesc = Text.move(ctrtlia.get("TRDESC"), 50);

            for (i = 1; i <= WS_MAX_SCREEN_LINES; i++) {
                wsEditSelectFlags[i - 1] = ctrtlia.get("TRTSEL" + i).charAt(0);
                wsRowTrCodeIn[i] = Text.move(ctrtlia.get("TRTTYP" + i), 2);

                wsRowTrDescIn[i] = Text.lowValues(50);
                String trtypdi = ctrtlia.get("TRTYPD" + i);
                if (trtypdi.equals(Text.move(LIT_ASTERISK, 50)) || Text.isSpaces(trtypdi)) {
                    // CONTINUE
                } else {
                    wsRowTrDescIn[i] = Text.move(Functions.trim(trtypdi), 50);
                }
            }
        }

        // ------------------------------------------------------------ 1200-EDIT-INPUTS, COTRTLIC.cbl:960-980
        void editInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK
            flgProtectSelectRows = "0";                       // SET FLG-PROTECT-SELECT-ROWS-NO
            editArray();
            editDesc();
            editTypecd();
            crossEdits();
        }

        // ------------------------------------------------------------ 1210-EDIT-ARRAY, COTRTLIC.cbl:982-1057
        void editArray() {
            wsActionsRequested = 0;
            wsNoActionsSelected = 0;
            wsDeletesRequested = 0;
            wsUpdatesRequested = 0;
            wsValidActionsSelected = 0;

            if (wsTypefilterChanged.equals("Y") || wsDescfilterChanged.equals("Y")) {
                wsEditSelectFlags = Text.spaces(7).toCharArray();           // INITIALIZE WS-EDIT-SELECT-FLAGS
                return;                                                     // GO TO 1210-EDIT-ARRAY-EXIT
            }

            // INSPECT WS-EDIT-SELECT-FLAGS TALLYING WS-NO-ACTIONS-SELECTED FOR ALL SPACES LOW-VALUES
            //   WS-DELETES-REQUESTED FOR ALL LIT-DELETE-FLAG WS-UPDATES-REQUESTED FOR ALL LIT-UPDATE-FLAG
            for (char c : wsEditSelectFlags) {
                if (c == ' ' || c == '\u0000') {
                    wsNoActionsSelected++;
                } else if (c == 'D') {
                    wsDeletesRequested++;
                } else if (c == 'U') {
                    wsUpdatesRequested++;
                }
            }

            wsActionsRequested = WS_MAX_SCREEN_LINES - wsNoActionsSelected;

            wsValidActionsSelected = wsDeletesRequested + wsUpdatesRequested;

            iSelected = 0;
            wsBadSelectionAction = Text.lowValues(1);         // SET FLG-BAD-ACTIONS-SELECTED-NO

            for (i = WS_MAX_SCREEN_LINES; i != 0; i--) {
                char c = wsEditSelectFlags[i - 1];
                if (c == 'D' || c == 'U') {                   // SELECT-OK(I)
                    iSelected = i;
                    if (wsMorethan1action()) {
                        wsEditSelectErrorFlags[i - 1] = '1';
                        wsBadSelectionAction = "Y";
                    }
                    if (c == 'U') {
                        editArrayDesc();
                    }
                } else if (c == ' ' || c == '\u0000') {       // SELECT-BLANK(I)
                    // CONTINUE
                } else {
                    wsInputFlag = "1";
                    wsEditSelectErrorFlags[i - 1] = '1';
                    wsBadSelectionAction = "Y";
                    wsReturnMsg = WS_MESG_INVALID_ACTION_CODE;
                }
            }

            if (iSelected == caRowSelected()) {
                wsRowSelectionChanged = Text.lowValues(1);   // SET FLG-ROW-SELECTION-CHANGED-NO
            } else {
                wsRowSelectionChanged = "Y";
                wsThisProgcommarea.setNumber(WS_CA_ROW_SELECTED, BigDecimal.valueOf(iSelected));
            }

            if (wsMorethan1action()) {
                wsInputFlag = "1";
                wsReturnMsg = WS_MESG_MORE_THAN_1_ACTION;
            }
        }

        // ------------------------------------------------------------ 1211-EDIT-ARRAY-DESC, COTRTLIC.cbl:1060-1094
        void editArrayDesc() {
            wsDatachangedFlag = "0";                          // SET NO-CHANGES-FOUND

            String in = Functions.trim(wsRowTrDescIn[i]);
            String out = Functions.trim(wsThisProgcommarea.get(rowTrDescOut(i)));
            if (sameText(Functions.upperCase(in), Functions.upperCase(out)) && Functions.length(in) == Functions.length(out)) {
                wsReturnMsg = WS_MESG_NO_CHANGES_DETECTED;
                return;                                       // GO TO 1211-EDIT-ARRAY-DESC-EXIT
            } else {
                wsDatachangedFlag = "1";                      // SET CHANGES-HAVE-OCCURRED
            }

            wsArrayDescriptionFlgs = "0";                     // SET FLG-ROW-DESCRIPTION-NOT-OK

            // Edit Description
            wsEditVariableName = Text.move("Transaction Desc", 25);
            wsEditAlphanumOnly = Text.move(wsRowTrDescIn[i], 256);
            wsEditAlphanumLength = 50;
            editAlphanumReqd();
            wsArrayDescriptionFlgs = wsEditAlphanumOnlyFlags;
        }

        // ------------------------------------------------------------ 1220-EDIT-TYPECD, COTRTLIC.cbl:1096-1140
        void editTypecd() {
            wsEditTypeFlag = " ";                             // SET FLG-TYPEFILTER-BLANK

            if (Text.isLowValues(wsInTypeCd) || Text.isSpaces(wsInTypeCd) || wsInTypeCd.equals("00")) {
                // Not supplied
                wsEditTypeFlag = " ";
                wsTypeCdFilter = "00";                        // MOVE ZEROES TO WS-TYPE-CD-FILTER
            } else if (!CcWorkArea.isNumeric(wsInTypeCd)) {
                // Not numeric, not 2 characters
                wsInputFlag = "1";
                wsEditTypeFlag = "0";
                flgProtectSelectRows = "1";
                wsReturnMsg = Text.move("TYPE CODE FILTER,IF SUPPLIED MUST BE A 2 DIGIT NUMBER", WS_RETURN_MSG_LENGTH);
            } else {
                wsTypeCdFilter = wsInTypeCd;
                wsEditTypeFlag = "1";
            }

            // 1220-EDIT-TYPECD-EXIT, reached by both GO TOs and by the end of the paragraph
            String caTypeCd = wsThisProgcommarea.get(WS_CA_TYPE_CD);
            if (wsInTypeCd.equals(caTypeCd)
                    || (wsEditTypeFlag.equals(" ")
                        && (caTypeCd.equals("00") || Text.isLowValues(caTypeCd) || Text.isSpaces(caTypeCd)))) {
                wsTypefilterChanged = Text.lowValues(1);     // SET FLG-TYPEFILTER-CHANGED-NO
            } else {
                wsThisProgcommarea.initialize(WS_CA_PAGING_VARIABLES);
                wsThisProgcommarea.move(WS_CA_TYPE_CD, wsInTypeCd);
                wsTypefilterChanged = "Y";
            }
        }

        // ------------------------------------------------------------ 1230-EDIT-DESC, COTRTLIC.cbl:1142-1178
        void editDesc() {
            wsEditDescFlag = " ";                             // SET FLG-DESCFILTER-BLANK

            if (Text.isLowValues(wsInTypeDesc) || Text.isSpaces(wsInTypeDesc)) {
                // Not supplied: GO TO 1230-EDIT-DESC-EXIT
                wsEditDescFlag = " ";
            } else {
                wsEditDescFlag = "1";                         // SET FLG-DESCFILTER-ISVALID

                // STRING '%' FUNCTION TRIM(WS-IN-TYPE-DESC) '%' DELIMITED BY SIZE INTO WS-TYPE-DESC-FILTER
                wsTypeDescFilter = StringStatement.string()
                        .delimitedBySize("%", Functions.trim(wsInTypeDesc), "%")
                        .into(wsTypeDescFilter);
            }

            // 1230-EDIT-DESC-EXIT
            String caTypeDesc = wsThisProgcommarea.get(WS_CA_TYPE_DESC);
            if (wsInTypeDesc.equals(caTypeDesc)
                    || (wsEditDescFlag.equals(" ") && (Text.isLowValues(caTypeDesc) || Text.isSpaces(caTypeDesc)))) {
                wsDescfilterChanged = Text.lowValues(1);     // SET FLG-DESCFILTER-CHANGED-NO
            } else {
                wsThisProgcommarea.initialize(WS_CA_PAGING_VARIABLES);
                wsThisProgcommarea.move(WS_CA_TYPE_DESC, wsInTypeDesc);
                wsDescfilterChanged = "Y";
            }
        }

        // ------------------------------------------------------------ 1240-EDIT-ALPHANUM-REQD, COTRTLIC.cbl:1181-1237
        void editAlphanumReqd() {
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
                return;                                       // GO TO 1240-EDIT-ALPHANUM-REQD-EXIT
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
                return;                                       // GO TO 1240-EDIT-ALPHANUM-REQD-EXIT
            }

            wsEditAlphanumOnlyFlags = Text.lowValues(1);     // SET FLG-ALPHNANUM-ISVALID
        }

        // ------------------------------------------------------------ 1290-CROSS-EDITS, COTRTLIC.cbl:1239-1271
        void crossEdits() {
            if (wsEditTypeFlag.equals("1") || wsEditDescFlag.equals("1")) {
                // CONTINUE
            } else {
                return;                                       // GO TO 1290-CROSS-EDITS-EXIT
            }

            checkFilters();

            if (wsRecordsCount == 0) {
                wsInputFlag = "1";
                if (wsEditTypeFlag.equals("1")) {
                    wsEditTypeFlag = "0";                     // SET FLG-TYPEFILTER-NOT-OK
                }

                if (wsEditDescFlag.equals("1")) {
                    wsEditDescFlag = "0";                     // SET FLG-DESCFILTER-NOT-OK
                }

                flgProtectSelectRows = "1";
                wsReturnMsg = Text.move("No Records found for these filter conditions", WS_RETURN_MSG_LENGTH);
            }
        }

        // ------------------------------------------------------------ 2000-SEND-MAP, COTRTLIC.cbl:1274-1292
        void sendMap() {
            screenInit();
            setupArrayAttribs();
            screenArrayInit();
            setupScreenAttrs();
            setupMessage();
            sendScreen();
        }

        // ------------------------------------------------------------ 2100-SCREEN-INIT, COTRTLIC.cbl:1293-1327
        void screenInit() {
            ctrtlia.lowValues();                                         // MOVE LOW-VALUES TO CTRTLIAO

            wsDateTime.moveCurrentDate(task.clock());

            ctrtlia.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            ctrtlia.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            ctrtlia.move("TRNNAME", LIT_THISTRANID);
            ctrtlia.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)

            ctrtlia.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));

            ctrtlia.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
            // PAGE NUMBER: MOVE WS-CA-SCREEN-NUM (9(1)) TO PAGENOO (X(3)), the digit left-justified
            ctrtlia.move("PAGENO", wsThisProgcommarea.moveToAlphanumeric(WS_CA_SCREEN_NUM, 3));

            wsInfoMsg = Text.spaces(WS_INFO_MSG_LENGTH);                 // SET WS-NO-INFO-MESSAGE TO TRUE
            ctrtlia.move("INFOMSG", wsInfoMsg);
            ctrtlia.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHBMDAR);
        }

        // ------------------------------------------------------------ 2200-SETUP-ARRAY-ATTRIBS, COTRTLIC.cbl:1329-1379
        void setupArrayAttribs() {
            for (i = WS_MAX_SCREEN_LINES; i != 0; i--) {
                String sel = "TRTSEL" + i;
                String typ = "TRTTYP" + i;
                String ypd = "TRTYPD" + i;
                ctrtlia.setAttribute(ypd, SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);

                if (caEachRowOutIsLowValues(i) || flgProtectSelectRows.equals("1")) {
                    ctrtlia.setAttribute(sel, SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRO);
                } else {
                    if (wsEditSelectErrorFlags[i - 1] == '1') {
                        ctrtlia.setAttribute(sel, SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                        ctrtlia.setLength(sel, -1);
                    }

                    if (deleteRequestedOn(i) && wsOnly1ValidAction() && flgBadActionsSelectedNo()) {
                        ctrtlia.setAttribute(typ, SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
                        ctrtlia.setAttribute(ypd, SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
                        ctrtlia.setLength(sel, -1);
                    }

                    if (updateRequestedOn(i) && wsOnly1ValidAction() && flgBadActionsSelectedNo()) {
                        ctrtlia.setAttribute(typ, SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
                        if (wsUpdateStatus.equals("Y")) {
                            ctrtlia.setLength(sel, -1);
                            ctrtlia.setAttribute(ypd, SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
                        } else {
                            ctrtlia.setLength(ypd, -1);
                            ctrtlia.setAttribute(ypd, SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                            if (!flgRowDescriptionIsvalid()) {
                                ctrtlia.setAttribute(ypd, SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                            }
                        }
                    }
                    ctrtlia.setAttribute(sel, SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                }
            }
        }

        // ------------------------------------------------------------ 2300-SCREEN-ARRAY-INIT, COTRTLIC.cbl:1383-1435
        void screenArrayInit() {
            for (i = 1; i <= WS_MAX_SCREEN_LINES; i++) {
                if (caEachRowOutIsLowValues(i)) {
                    continue;
                }
                if (deleteRequestedOn(i) && wsOnly1ValidAction() && flgBadActionsSelectedNo()) {
                    if (wsDeleteStatus.equals("Y")) {
                        wsEditSelectFlags[i - 1] = ' ';      // SET SELECT-BLANK(I) TO TRUE
                    } else {
                        wsThisProgcommarea.move(WS_CA_DELETE_FLAG, "Y");          // SET CA-DELETE-REQUESTED
                    }
                }

                // Type code
                ctrtlia.move("TRTTYP" + i, wsThisProgcommarea.get(rowTrCodeOut(i)));
                // Type Description
                if (updateRequestedOn(i) && wsOnly1ValidAction() && flgBadActionsSelectedNo()) {
                    if (wsUpdateStatus.equals("Y")) {
                        wsEditSelectFlags[i - 1] = ' ';      // SET SELECT-BLANK(I) TO TRUE
                    } else {
                        wsThisProgcommarea.move(WS_CA_UPDATE_FLAG, "Y");          // SET CA-UPDATE-REQUESTED
                    }
                    if (wsDatachangedFlag.equals("1")) {
                        if (wsArrayDescriptionFlgs.equals("B")) {
                            ctrtlia.move("TRTYPD" + i, LIT_ASTERISK);
                        } else {
                            ctrtlia.move("TRTYPD" + i, wsRowTrDescIn[i]);
                        }
                    } else {
                        ctrtlia.move("TRTYPD" + i, wsThisProgcommarea.get(rowTrDescOut(i)));
                    }
                } else {
                    ctrtlia.move("TRTYPD" + i, wsThisProgcommarea.get(rowTrDescOut(i)));
                }

                // Select flag because we may update it above
                ctrtlia.move("TRTSEL" + i, String.valueOf(wsEditSelectFlags[i - 1]));
            }
        }

        // ------------------------------------------------------------ 2400-SETUP-SCREEN-ATTRS, COTRTLIC.cbl:1438-1501
        void setupScreenAttrs() {
            // INITIALIZE SEARCH CRITERIA
            if (eibcalenZero || (pgmEnter() && fromProgramIs(LIT_ADMINPGM))) {
                // CONTINUE
            } else {
                if (wsActionsRequested > 0) {
                    ctrtlia.move("TRTYPE", wsInTypeCd);
                    ctrtlia.setAttribute("TRTYPE", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASF);
                    ctrtlia.setAttribute("TRTYPE", SymbolicMap.Attribute.C, Dfhbmsca.DFHBLUE);
                } else if (wsEditTypeFlag.equals("1") || wsEditTypeFlag.equals("0")) {
                    ctrtlia.move("TRTYPE", wsInTypeCd);
                    ctrtlia.setAttribute("TRTYPE", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                } else if (wsInTypeCd.equals(Text.move("0", 2))) {
                    // WS-IN-TYPE-CD = 0: an alphanumeric field compared with the numeric literal 0, as the
                    // alphanumeric "0" padded with spaces (decision recorded in the pull request)
                    ctrtlia.move("TRTYPE", Text.lowValues(2));
                } else {
                    ctrtlia.move("TRTYPE", Text.lowValues(2));
                    ctrtlia.setAttribute("TRTYPE", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                }

                if (wsActionsRequested > 0) {
                    ctrtlia.move("TRDESC", wsInTypeDesc);
                    ctrtlia.setAttribute("TRDESC", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMASF);
                    ctrtlia.setAttribute("TRDESC", SymbolicMap.Attribute.C, Dfhbmsca.DFHBLUE);
                } else if (wsEditDescFlag.equals("1") || wsEditDescFlag.equals("0")) {
                    ctrtlia.move("TRDESC", wsInTypeDesc);
                    ctrtlia.setAttribute("TRDESC", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                } else {
                    ctrtlia.setAttribute("TRDESC", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                }
            }

            // POSITION CURSOR
            if (wsEditTypeFlag.equals("0")) {
                ctrtlia.setAttribute("TRTYPE", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                ctrtlia.setLength("TRTYPE", -1);
            }

            if (wsEditDescFlag.equals("0")) {
                ctrtlia.setAttribute("TRDESC", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                ctrtlia.setLength("TRDESC", -1);
            }

            // IF NO ERRORS POSITION CURSOR
            if (inputOk()) {
                if (wsActionsRequested > 0 && !aid(CcWorkArea.CCARD_AID_PFK07) && !aid(CcWorkArea.CCARD_AID_PFK08)) {
                    // CONTINUE
                } else {
                    ctrtlia.setLength("TRTYPE", -1);
                }
            }
        }

        // ------------------------------------------------------------ 2500-SETUP-MESSAGE, COTRTLIC.cbl:1504-1584
        void setupMessage() {
            if (wsDeleteStatus.equals("Y")) {
                wsInfoMsg = WS_INFORM_DELETE_SUCCESS;
            } else if (wsUpdateStatus.equals("Y")) {
                wsInfoMsg = WS_INFORM_UPDATE_SUCCESS;
            } else if (wsEditTypeFlag.equals("0") || wsEditDescFlag.equals("0")) {
                // CONTINUE
            } else if (aid(CcWorkArea.CCARD_AID_ENTER) && wsDeletesRequested > 0 && wsActionsRequested == 1
                    && wsOnly1ValidAction()) {
                if (wsNoInfoMessage() && Text.isLowValues(wsTypefilterChanged) && Text.isLowValues(wsDescfilterChanged)) {
                    wsInfoMsg = WS_INFORM_DELETE;
                }
            } else if (aid(CcWorkArea.CCARD_AID_ENTER) && wsUpdatesRequested > 0 && wsActionsRequested == 1
                    && wsOnly1ValidAction()) {
                if (wsNoInfoMessage() && Text.isLowValues(wsTypefilterChanged) && Text.isLowValues(wsDescfilterChanged)) {
                    wsInfoMsg = WS_INFORM_UPDATE;
                }
            } else if (aid(CcWorkArea.CCARD_AID_PFK07) && caFirstPage()) {
                wsReturnMsg = Text.move("No previous pages to display", WS_RETURN_MSG_LENGTH);
            } else if (aid(CcWorkArea.CCARD_AID_PFK08) && caNextPageNotExists() && caLastPageShown()) {
                wsReturnMsg = Text.move("No more pages to display", WS_RETURN_MSG_LENGTH);
            } else if (aid(CcWorkArea.CCARD_AID_PFK08) && caNextPageNotExists()) {
                if (wsNoInfoMessage()) {
                    wsInfoMsg = WS_INFORM_REC_ACTIONS;
                }
                if (caLastPageNotShown() && caNextPageNotExists()) {
                    wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.ZERO);   // SET CA-LAST-PAGE-SHOWN
                }
            } else if (wsNoInfoMessage() || caNextPageExists()) {
                wsInfoMsg = WS_INFORM_REC_ACTIONS;
            } else {
                wsInfoMsg = Text.spaces(WS_INFO_MSG_LENGTH);            // SET WS-NO-INFO-MESSAGE TO TRUE
            }

            ctrtlia.move("ERRMSG", wsReturnMsg);

            // Center justify the text
            wsStringLen = Functions.length(Functions.trim(wsInfoMsg));
            // COMPUTE WS-STRING-MID = (LENGTH(WS-INFO-MSG) - WS-STRING-LEN) / 2 + 1, stored in 9(3): the fraction is lost
            wsStringMid = (Functions.length(wsInfoMsg) - wsStringLen) / 2 + 1;
            // MOVE WS-INFO-MSG(1:WS-STRING-LEN) TO WS-STRING-OUT(WS-STRING-MID:WS-STRING-LEN); a length of 0 moves nothing
            if (wsStringLen > 0) {
                wsStringOut = wsStringOut.substring(0, wsStringMid - 1) + wsInfoMsg.substring(0, wsStringLen)
                        + wsStringOut.substring(wsStringMid - 1 + wsStringLen);
            }

            if (!wsNoInfoMessage() && !wsReturnMsg.equals(WS_MESG_NO_RECORDS_FOUND)) {
                ctrtlia.move("INFOMSG", wsStringOut);
                ctrtlia.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
            }
        }

        // ------------------------------------------------------------ 2600-SEND-SCREEN, COTRTLIC.cbl:1587-1599
        void sendScreen() {
            // EXEC CICS SEND MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) FROM(CTRTLIAO) CURSOR ERASE RESP(WS-RESP-CD) FREEKB;
            // the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = task.responses().at("SEND", LIT_THISMAP);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                sends.add(ctrtlia.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 8000-READ-FORWARD, COTRTLIC.cbl:1603-1726
        void readForward() {
            lowValuesToAllRows();                            // MOVE LOW-VALUES TO WS-CA-ALL-ROWS-OUT

            // Start Reading
            openForwardCursor();

            if (wsDb2Error()) {
                return;                                      // GO TO 8000-READ-FORWARD-EXIT
            }

            // Loop through records and fetch max screen records
            wsRowNumber = 0;
            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, "Y");          // SET CA-NEXT-PAGE-EXISTS
            wsRecordsToProcessFlag = "1";                                 // SET MORE-RECORDS-TO-READ

            while (!wsRecordsToProcessFlag.equals("0")) {
                dclTransactionType.initialize();                          // INITIALIZE DCLTRANSACTION-TYPE

                Sqlca r = cTrTypeForward.fetch(dclTransactionType);       // FETCH C-TR-TYPE-FORWARD
                moveSqlcodeToDisp(r);

                if (r.sqlcode() == 0) {
                    wsRowNumber++;

                    wsThisProgcommarea.move(rowTrCodeOut(wsRowNumber), dclTransactionType.trType());
                    wsThisProgcommarea.move(rowTrDescOut(wsRowNumber), dclTransactionType.trDescriptionText());
                    if (wsRowNumber == 1) {
                        wsThisProgcommarea.move(WS_CA_FIRST_TR_CODE, dclTransactionType.trType());
                        if (screenNum() == 0) {
                            addToScreenNum(1);
                        }
                    }
                    // Max Screen size
                    if (wsRowNumber == WS_MAX_SCREEN_LINES) {
                        wsRecordsToProcessFlag = "0";                     // SET READ-LOOP-EXIT
                        wsThisProgcommarea.move(WS_CA_LAST_TR_CODE, dclTransactionType.trType());

                        Sqlca next = cTrTypeForward.fetch(dclTransactionType);
                        moveSqlcodeToDisp(next);

                        if (next.sqlcode() == 0) {
                            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, "Y");
                            wsThisProgcommarea.move(WS_CA_LAST_TR_CODE, dclTransactionType.trType());
                        } else if (next.notFound()) {
                            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, Text.lowValues(1));   // CA-NEXT-PAGE-NOT-EXISTS

                            if (wsReturnMsgOff() && aid(CcWorkArea.CCARD_AID_PFK08)) {
                                wsReturnMsg = WS_MESG_NO_MORE_RECORDS;
                            }
                        } else {
                            // This is some kind of error. Close Cursor And exit
                            wsRecordsToProcessFlag = "0";
                            if (wsReturnMsgOff()) {
                                wsDb2CurrentAction = Text.move("C-TR-TYPE-FORWARD fetch", 72);
                                formatDb2Message();
                            }
                        }
                    }
                } else if (r.notFound()) {
                    wsRecordsToProcessFlag = "0";
                    wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, Text.lowValues(1));       // CA-NEXT-PAGE-NOT-EXISTS
                    // DCL-TR-TYPE holds the spaces of INITIALIZE DCLTRANSACTION-TYPE: a FETCH at +100 writes nothing
                    wsThisProgcommarea.move(WS_CA_LAST_TR_CODE, dclTransactionType.trType());
                    if (wsReturnMsgOff() && aid(CcWorkArea.CCARD_AID_PFK08)) {
                        wsReturnMsg = WS_MESG_NO_MORE_RECORDS;
                    }
                    if (screenNum() == 1 && wsRowNumber == 0) {
                        wsReturnMsg = WS_MESG_NO_RECORDS_FOUND;
                    }
                } else {
                    // This is some kind of error. Change to END BR And exit
                    wsRecordsToProcessFlag = "0";
                    wsDb2ProcessingFlag = "1";                               // SET WS-DB2-ERROR
                    if (wsReturnMsgOff()) {
                        wsDb2CurrentAction = Text.move("C-TR-TYPE-FORWARD close", 72);
                        formatDb2Message();
                    }
                }
            }

            closeForwardCursor();
        }

        // ------------------------------------------------------------ 8100-READ-BACKWARDS, COTRTLIC.cbl:1727-1799
        void readBackwards() {
            lowValuesToAllRows();                            // MOVE LOW-VALUES TO WS-CA-ALL-ROWS-OUT

            // MOVE WS-CA-FIRST-TTYPEKEY TO WS-CA-LAST-TTYPEKEY
            wsThisProgcommarea.move(WS_CA_LAST_TR_CODE, wsThisProgcommarea.get(WS_CA_FIRST_TR_CODE));

            // Loop through records and fetch max screen records
            wsRowNumber = WS_MAX_SCREEN_LINES;
            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, "Y");          // SET CA-NEXT-PAGE-EXISTS
            wsRecordsToProcessFlag = "1";                                 // SET MORE-RECORDS-TO-READ

            // Start Reading Backwards: an OPEN that fails does not stop the FETCH
            openBackwardCursor();

            while (!wsRecordsToProcessFlag.equals("0")) {
                dclTransactionType.initialize();                          // INITIALIZE DCLTRANSACTION-TYPE

                Sqlca r = cTrTypeBackward.fetch(dclTransactionType);      // FETCH C-TR-TYPE-BACKWARD
                moveSqlcodeToDisp(r);

                if (r.sqlcode() == 0) {
                    wsThisProgcommarea.move(rowTrCodeOut(wsRowNumber), dclTransactionType.trType());
                    wsThisProgcommarea.move(rowTrDescOut(wsRowNumber), dclTransactionType.trDescriptionText());

                    wsRowNumber--;
                    if (wsRowNumber == 0) {
                        wsRecordsToProcessFlag = "0";                     // SET READ-LOOP-EXIT
                        wsThisProgcommarea.move(WS_CA_FIRST_TR_CODE, dclTransactionType.trType());
                    }
                } else {
                    // This is some kind of error. Change to END BR And exit (+100 included)
                    wsRecordsToProcessFlag = "0";
                    wsDb2ProcessingFlag = "1";                               // SET WS-DB2-ERROR

                    if (wsReturnMsgOff()) {
                        wsDb2CurrentAction = Text.move("Error on fetch Cursor C-TR-TYPE-BACKWARD", 72);
                        formatDb2Message();
                    }
                }
            }

            // 8100-READ-BACKWARDS-EXIT
            closeBackCursor();
        }

        // ------------------------------------------------------------ 9100-CHECK-FILTERS, COTRTLIC.cbl:1801-1836
        void checkFilters() {
            // SELECT COUNT(1) INTO :WS-RECORDS-COUNT FROM CARDDEMO.TRANSACTION_TYPE WHERE <filters>; S9(4) COMP-3 keeps
            // the last four digits of the count
            Sqlca r = table.count(filters(), n -> wsRecordsCount = (int) (n % 10_000));
            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                // CONTINUE
            } else {
                wsInputFlag = "1";

                if (wsReturnMsgOff()) {
                    wsDb2CurrentAction = Text.move("Error reading TRANSACTION_TYPE table ", 72);
                    formatDb2Message();
                }
            }
        }

        // ------------------------------------------------------------ 9200-UPDATE-RECORD, COTRTLIC.cbl:1837-1894
        void updateRecord() {
            dclTransactionType.trType(wsRowTrCodeIn[iSelected]);
            dclTransactionType.trDescriptionText(Functions.trim(wsRowTrDescIn[iSelected]));
            dclTransactionType.trDescriptionLen(Functions.length(wsRowTrDescIn[iSelected]));

            // UPDATE CARDDEMO.TRANSACTION_TYPE SET TR_DESCRIPTION = :DCL-TR-DESCRIPTION WHERE TR_TYPE = :DCL-TR-TYPE
            Sqlca r = table.update(dclTransactionType.trType(), dclTransactionType.trDescription());
            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                task.unitOfWork().commit();                  // EXEC CICS SYNCPOINT
                wsThisProgcommarea.move(WS_CA_UPDATE_FLAG, Text.lowValues(1));            // SET CA-UPDATE-SUCCEEDED
                if (wsNoInfoMessage()) {
                    wsInfoMsg = WS_INFORM_UPDATE_SUCCESS;
                }
            } else if (r.notFound()) {
                wsThisProgcommarea.move(WS_CA_UPDATE_FLAG, "Y");                         // SET CA-UPDATE-REQUESTED
                if (wsReturnMsgOff()) {
                    wsDb2CurrentAction = Text.move("Record not found. Deleted by others ? ", 72);
                    formatDb2Message();
                }
            } else if (r.sqlcode() == -911) {
                wsThisProgcommarea.move(WS_CA_UPDATE_FLAG, "Y");
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsDb2CurrentAction = Text.move("Deadlock. Someone else updating ?", 72);
                    formatDb2Message();
                }
            } else if (r.sqlcode() < 0) {
                wsThisProgcommarea.move(WS_CA_UPDATE_FLAG, "Y");
                if (wsReturnMsgOff()) {
                    wsDb2CurrentAction = Text.move("Update failed with", 72);
                    formatDb2Message();
                }
            }
            // a positive warning other than +100 matches no WHEN
        }

        // ------------------------------------------------------------ 9300-DELETE-RECORD, COTRTLIC.cbl:1896-1940
        void deleteRecord() {
            dclTransactionType.trType(wsRowTrCodeIn[iSelected]);

            // DELETE FROM CARDDEMO.TRANSACTION_TYPE WHERE TR_TYPE = :DCL-TR-TYPE
            Sqlca r = table.delete(dclTransactionType.trType());
            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                task.unitOfWork().commit();                  // EXEC CICS SYNCPOINT
                wsThisProgcommarea.move(WS_CA_DELETE_FLAG, Text.lowValues(1));            // SET CA-DELETE-SUCCEEDED
                if (wsNoInfoMessage()) {
                    wsInfoMsg = WS_INFORM_DELETE_SUCCESS;
                }
            } else if (r.sqlcode() == -532) {
                wsThisProgcommarea.move(WS_CA_DELETE_FLAG, "Y");                         // SET CA-DELETE-REQUESTED

                if (wsReturnMsgOff()) {
                    wsDb2CurrentAction = Text.move("Please delete associated child records first:", 72);
                    formatDb2Message();
                }
            } else {
                if (wsReturnMsgOff()) {
                    wsDb2CurrentAction = Text.move("Delete failed with message:", 72);
                    formatDb2Message();
                }
            }
        }

        // ------------------------------------------------------------ 9400 to 9550, the cursors, COTRTLIC.cbl:1942-2051
        void openForwardCursor() {
            Sqlca r = cTrTypeForward.open(wsStartKey, filters());
            moveSqlcodeToDisp(r);
            cursorError(r, "C-TR-TYPE-FORWARD Open");
        }

        void closeForwardCursor() {
            Sqlca r = cTrTypeForward.close();
            moveSqlcodeToDisp(r);
            cursorError(r, "C-TR-TYPE-FORWARD close");
        }

        void openBackwardCursor() {
            Sqlca r = cTrTypeBackward.open(wsStartKey, filters());
            moveSqlcodeToDisp(r);
            cursorError(r, "C-TR-TYPE-BACKWARD Open");
        }

        void closeBackCursor() {
            Sqlca r = cTrTypeBackward.close();
            moveSqlcodeToDisp(r);
            cursorError(r, "C-TR-TYPE-BACKWARD close");
        }

        /** The EVALUATE of 9400, 9450, 9500 and 9550: any SQLCODE but zero sets WS-DB2-ERROR and formats a message. */
        void cursorError(Sqlca r, String action) {
            if (r.sqlcode() == 0) {
                return;                                      // CONTINUE
            }
            wsDb2ProcessingFlag = "1";                       // SET WS-DB2-ERROR
            if (wsReturnMsgOff()) {
                wsDb2CurrentAction = Text.move(action, 72);
                formatDb2Message();
            }
        }

        /** The host variables of the filters, as WORKING-STORAGE holds them (:103, :107, :276-278). */
        TransactionTypeTable.Filters filters() {
            return new TransactionTypeTable.Filters(wsEditTypeFlag, wsTypeCdFilter, wsEditDescFlag, wsTypeDescFilter);
        }

        // ------------------------------------------------------------ 9998-PRIMING-QUERY, CSDB2RPY.cpy:177100-180000
        void primingQuery() {
            // SELECT 1 INTO :WS-DUMMY-DB2-INT FROM SYSIBM.SYSDUMMY1 FETCH FIRST 1 ROW ONLY: no table, one row
            Sqlca r = sql.selectInto("SYSIBM.SYSDUMMY1", "SELECT 1", rs -> wsDummyDb2Int = rs.getInt(1));
            moveSqlcodeToDisp(r);

            if (r.sqlcode() == 0) {
                // CONTINUE
            } else {
                // This is some kind of error. Format message and exit
                wsDb2ProcessingFlag = "1";                   // SET WS-DB2-ERROR

                wsDb2CurrentAction = Text.move("Db2 access failure. ", 72);
                formatDb2Message();
            }
        }

        // ------------------------------------------------------------ 9999-FORMAT-DB2-MESSAGE, CSDB2RPY.cpy:205700-208100
        void formatDb2Message() {
            wsDsntiacLrecl = 72;                             // MOVE +72 TO WS-DSNTIAC-LRECL

            // CALL LIT-DSNTIAC USING DFHEIBLK, DFHCOMMAREA, SQLCA, WS-DSNTIAC-FORMATTED, WS-DSNTIAC-LRECL
            Optional<Responses.Forced> forced = task.responses().at("CALL", LIT_DSNTIAC);
            int returnCode;
            if (forced.isPresent()) {
                returnCode = Integer.parseInt(forced.get().response().strip().replaceFirst("^\\+", ""));
            } else {
                returnCode = dsntiac(wsDsntiacMesgLen, wsDsntiacLrecl);
            }

            // COMPUTE WS-DSNTIAC-ERR-CD = RETURN-CODE: 9(02), unsigned, the last two digits
            String errCd = String.format("%02d", Math.abs(returnCode) % 100);
            wsDsntiacErrCdX = errCd;

            if (errCd.equals("00")) {
                // CONTINUE
            } else {
                wsDsntiacErrMsg = Text.move("DSNTIAC CD: ", 10);
                // MOVE WS-DSNTIAC-ERROR (X(10) and X(02)) TO WS-DSNTIAC-FMTD-TEXT (X(720))
                wsDsntiacFmtdText = Text.move(wsDsntiacErrMsg + wsDsntiacErrCdX, 720);
            }

            wsLongMsg = StringStatement.string()
                    .delimitedBySize(Functions.trim(wsDb2CurrentAction), " SQLCODE:", wsDispSqlcode, " ", wsDsntiacFmtdText)
                    .into(wsLongMsg);
            wsReturnMsg = Text.move(wsLongMsg, WS_RETURN_MSG_LENGTH);
        }

        /** MOVE SQLCODE TO WS-DISP-SQLCODE (PIC ----9). */
        void moveSqlcodeToDisp(Sqlca r) {
            wsDispSqlcode = NumericEdit.format(BigDecimal.valueOf(r.sqlcode()), "----9");
        }

        // ------------------------------------------------------------ SEND-LONG-TEXT, COTRTLIC.cbl:2085-2098
        void sendLongText() {
            // EXEC CICS SEND TEXT FROM(WS-LONG-MSG) LENGTH(LENGTH OF WS-LONG-MSG) ERASE FREEKB
            sends.add(new Reply.Text(wsLongMsg, Set.of("ERASE", "FREEKB")));
            // EXEC CICS RETURN: no transaction, no commarea
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty());
            transferCommarea = Map.of();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ rows, conditions and moves

        /** MOVE LOW-VALUES TO WS-CA-ALL-ROWS-OUT. */
        void lowValuesToAllRows() {
            for (int r = 1; r <= WS_MAX_SCREEN_LINES; r++) {
                wsThisProgcommarea.move(rowTrCodeOut(r), Text.lowValues(2));
                wsThisProgcommarea.move(rowTrDescOut(r), Text.lowValues(50));
            }
        }

        /** {@code WS-CA-EACH-ROW-OUT(r) EQUAL LOW-VALUES}: the 52 bytes of the row. */
        boolean caEachRowOutIsLowValues(int r) {
            return Text.isLowValues(wsThisProgcommarea.get(rowTrCodeOut(r)))
                    && Text.isLowValues(wsThisProgcommarea.get(rowTrDescOut(r)));
        }

        /** 88 DELETE-REQUESTED-ON of WS-EDIT-SELECT(r). */
        boolean deleteRequestedOn(int r) {
            return wsEditSelectFlags[r - 1] == 'D';
        }

        /** 88 UPDATE-REQUESTED-ON of WS-EDIT-SELECT(r). */
        boolean updateRequestedOn(int r) {
            return wsEditSelectFlags[r - 1] == 'U';
        }

        /** 88 WS-MORETHAN1ACTION VALUES 2 THRU 7 of WS-ACTIONS-REQUESTED. */
        boolean wsMorethan1action() {
            return wsActionsRequested >= 2 && wsActionsRequested <= 7;
        }

        /** 88 WS-ONLY-1-VALID-ACTION VALUE 1 of WS-VALID-ACTIONS-SELECTED. */
        boolean wsOnly1ValidAction() {
            return wsValidActionsSelected == 1;
        }

        /** 88 FLG-BAD-ACTIONS-SELECTED-NO VALUE LOW-VALUES. */
        boolean flgBadActionsSelectedNo() {
            return Text.isLowValues(wsBadSelectionAction);
        }

        /** 88 FLG-ROW-DESCRIPTION-ISVALID VALUE LOW-VALUES SPACES. */
        boolean flgRowDescriptionIsvalid() {
            return Text.isSpacesOrLowValues(wsArrayDescriptionFlgs);
        }

        boolean aid(String value) {
            return ccWorkArea.ccardAidIs(value);
        }

        boolean inputError() {
            return wsInputFlag.equals("1");
        }

        /** 88 INPUT-OK VALUES '0' ' ' LOW-VALUES. */
        boolean inputOk() {
            return wsInputFlag.equals("0") || wsInputFlag.equals(" ") || wsInputFlag.equals("\u0000");
        }

        boolean wsDb2Error() {
            return wsDb2ProcessingFlag.equals("1");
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

        boolean fromTranidIs(String tranid) {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_TRANID, tranid);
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

        /**
         * WS-CA-ROW-SELECTED, S9(4) COMP. A commarea that did not carry it leaves it at LOW-VALUES, a binary zero.
         */
        int caRowSelected() {
            String v = wsThisProgcommarea.get(WS_CA_ROW_SELECTED);
            if (Text.isLowValues(v)) {
                return 0;
            }
            return wsThisProgcommarea.number(WS_CA_ROW_SELECTED).intValueExact();
        }

        int screenNum() {
            return wsThisProgcommarea.comparisonValue(WS_CA_SCREEN_NUM).intValueExact();
        }

        /** ADD n TO WS-CA-SCREEN-NUM (9(1)): the result keeps its last digit, without sign (9 + 1 is 0, 0 - 1 is 1). */
        void addToScreenNum(int n) {
            wsThisProgcommarea.setNumber(WS_CA_SCREEN_NUM, BigDecimal.valueOf(screenNum() + n));
        }

        /** SET CA-FIRST-PAGE TO TRUE: VALUE 1. */
        void setCaFirstPage() {
            wsThisProgcommarea.setNumber(WS_CA_SCREEN_NUM, BigDecimal.ONE);
        }

        /** SET CA-LAST-PAGE-NOT-SHOWN TO TRUE: VALUE 9. */
        void setCaLastPageNotShown() {
            wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.valueOf(9));
        }

        /** 88 CA-FIRST-PAGE VALUE 1. */
        boolean caFirstPage() {
            return screenNum() == 1;
        }

        /** 88 CA-LAST-PAGE-SHOWN VALUE 0. */
        boolean caLastPageShown() {
            return wsThisProgcommarea.equalsNumber(WS_CA_LAST_PAGE_DISPLAYED, 0);
        }

        /** 88 CA-LAST-PAGE-NOT-SHOWN VALUE 9. */
        boolean caLastPageNotShown() {
            return wsThisProgcommarea.equalsNumber(WS_CA_LAST_PAGE_DISPLAYED, 9);
        }

        /** 88 CA-NEXT-PAGE-NOT-EXISTS VALUE LOW-VALUES. */
        boolean caNextPageNotExists() {
            return Text.isLowValues(wsThisProgcommarea.get(WS_CA_NEXT_PAGE_IND));
        }

        /** 88 CA-NEXT-PAGE-EXISTS VALUE 'Y'. */
        boolean caNextPageExists() {
            return wsThisProgcommarea.is(WS_CA_NEXT_PAGE_IND, "Y");
        }

        /** 88 CA-DELETE-REQUESTED VALUE 'Y'. */
        boolean caDeleteRequested() {
            return wsThisProgcommarea.is(WS_CA_DELETE_FLAG, "Y");
        }

        /** 88 CA-DELETE-SUCCEEDED VALUE LOW-VALUES. */
        boolean caDeleteSucceeded() {
            return Text.isLowValues(wsThisProgcommarea.get(WS_CA_DELETE_FLAG));
        }

        /** 88 CA-UPDATE-REQUESTED VALUE 'Y'. */
        boolean caUpdateRequested() {
            return wsThisProgcommarea.is(WS_CA_UPDATE_FLAG, "Y");
        }

        /** 88 CA-UPDATE-SUCCEEDED VALUE LOW-VALUES. */
        boolean caUpdateSucceeded() {
            return Text.isLowValues(wsThisProgcommarea.get(WS_CA_UPDATE_FLAG));
        }

        /**
         * An alphanumeric comparison of two values of any length, as COBOL compares them: the shorter padded with spaces.
         */
        static boolean sameText(String a, String b) {
            int n = Math.max(a.length(), b.length());
            return Text.move(a, n).equals(Text.move(b, n));
        }
    }
}
