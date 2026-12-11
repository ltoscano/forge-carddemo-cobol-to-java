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
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.StartMode;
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
 * COCRDLIC, the credit card list screen of CardDemo ({@code legacy/app/cbl/COCRDLIC.cbl}), transaction CCLI, map
 * CCRDLIA of map set COCRDLI. One task of the pseudo-conversation: paragraphs and working-storage names are those of the
 * source, in its order. The list of the previous task (its first and last keys, its page number and the seven rows it
 * showed) travels in WS-THIS-PROGCOMMAREA, after CARDDEMO-COMMAREA in the 2000-byte commarea of the RETURN.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The filters typed are validated, but the list is not restricted to the user's account: any user sees every card
 *       ({@code :9500}); the header comment ({@code :4-7}) says otherwise.</li>
 *   <li>The responses of STARTBR are never tested ({@code :1129-1136}, {@code :1273-1280}); the first READPREV after it
 *       is read and thrown away ({@code :1294-1318}); ENDFILE in the backward loop is reported as a file error
 *       ({@code :1361-1369}).</li>
 *   <li>A selection (S or U) transfers the row saved by the previous task, not what the current filters would show, and
 *       an S on an empty row transfers its LOW-VALUES ({@code :531-534}).</li>
 *   <li>PF3 from another program lists the cards again instead of leaving ({@code :458-482}); the message 'PF03
 *       PRESSED.EXITING' set before the XCTL to the menu is never shown ({@code :396}).</li>
 *   <li>The one-digit page number wraps from 9 to 0 ({@code :492}).</li>
 *   <li>{@code :789-790} reads {@code MOVE DFHBMPRO TO CRDSEL4A OF CCRDLIAI I}: the subscript I is a second receiver of
 *       the MOVE. Nothing reads I after it in the task, so it has no effect that can be seen; not translated.</li>
 * </ul>
 *
 * Not translated, because nothing performs them: {@code SEND-PLAIN-TEXT} and {@code SEND-LONG-TEXT}
 * ({@code :1422-1454}). Copied and never used: CSMSG01Y, CSUSR01Y, WS-LONG-MSG, WS-CONTEXT-FLAG, CARD-CVV-CD-X,
 * CARD-ACCT-ID-X, WS-CARD-RID-ACCT-ID, the LIT- names of the menu map and of LIT-CARD-FILE-ACCT-PATH.
 */
public final class COCRDLIC implements OnlineProgram {

    // WS-CONSTANTS, COCRDLIC.cbl:176-217
    static final int WS_MAX_SCREEN_LINES = 7;
    static final String LIT_THISPGM = "COCRDLIC";
    static final String LIT_THISTRANID = "CCLI";
    static final String LIT_THISMAPSET = "COCRDLI";
    static final String LIT_THISMAP = "CCRDLIA";
    static final String LIT_MENUPGM = "COMEN01C";
    static final String LIT_MENUMAPSET = "COMEN01";
    static final String LIT_CARDDTLPGM = "COCRDSLC";
    static final String LIT_CARDDTLMAPSET = "COCRDSL";
    static final String LIT_CARDDTLMAP = "CCRDSLA";
    static final String LIT_CARDUPDPGM = "COCRDUPC";
    static final String LIT_CARDUPDMAPSET = "COCRDUP";
    static final String LIT_CARDUPDMAP = "CCRDUPA";
    static final String LIT_CARD_FILE = "CARDDAT ";

    // the 88 levels of WS-INFO-MSG X(45) and WS-ERROR-MSG X(75), COCRDLIC.cbl:112-126
    static final String WS_INFORM_REC_ACTIONS = Text.move("TYPE S FOR DETAIL, U TO UPDATE ANY RECORD", 45);
    static final String WS_EXIT_MESSAGE = Text.move("PF03 PRESSED.EXITING", 75);
    static final String WS_NO_RECORDS_FOUND = Text.move("NO RECORDS FOUND FOR THIS SEARCH CONDITION.", 75);
    static final String WS_MORE_THAN_1_ACTION = Text.move("PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE", 75);
    static final String WS_INVALID_ACTION_CODE = Text.move("INVALID ACTION CODE", 75);

    // WS-THIS-PROGCOMMAREA, COCRDLIC.cbl:229-260
    static final String WS_CA_LAST_CARD_NUM = "WS-CA-LAST-CARD-NUM";
    static final String WS_CA_LAST_CARD_ACCT_ID = "WS-CA-LAST-CARD-ACCT-ID";
    static final String WS_CA_FIRST_CARD_NUM = "WS-CA-FIRST-CARD-NUM";
    static final String WS_CA_FIRST_CARD_ACCT_ID = "WS-CA-FIRST-CARD-ACCT-ID";
    static final String WS_CA_SCREEN_NUM = "WS-CA-SCREEN-NUM";
    static final String WS_CA_LAST_PAGE_DISPLAYED = "WS-CA-LAST-PAGE-DISPLAYED";
    static final String WS_CA_NEXT_PAGE_IND = "WS-CA-NEXT-PAGE-IND";
    static final String WS_RETURN_FLAG = "WS-RETURN-FLAG";

    /**
     * The commarea after CARDDEMO-COMMAREA, 254 bytes: WS-THIS-PROGCOMMAREA, whose last item WS-SCREEN-DATA is written at
     * level 05 after the level-10 items and so belongs to it ({@code :252-260}). Its rows are named as the OCCURS
     * elements, {@code WS-ROW-ACCTNO(1)} to {@code (7)}, interleaved as WS-EACH-CARD lays them out.
     */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = buildLayout();

    private static Commarea.Layout buildLayout() {
        List<Commarea.Field> f = new ArrayList<>(List.of(
                Commarea.Field.alphanumeric(WS_CA_LAST_CARD_NUM, 16),
                Commarea.Field.of(WS_CA_LAST_CARD_ACCT_ID, "9(11)", Usage.DISPLAY),
                Commarea.Field.alphanumeric(WS_CA_FIRST_CARD_NUM, 16),
                Commarea.Field.of(WS_CA_FIRST_CARD_ACCT_ID, "9(11)", Usage.DISPLAY),
                Commarea.Field.of(WS_CA_SCREEN_NUM, "9(1)", Usage.DISPLAY),
                Commarea.Field.of(WS_CA_LAST_PAGE_DISPLAYED, "9(1)", Usage.DISPLAY),
                Commarea.Field.alphanumeric(WS_CA_NEXT_PAGE_IND, 1),
                Commarea.Field.alphanumeric(WS_RETURN_FLAG, 1)));
        for (int i = 1; i <= WS_MAX_SCREEN_LINES; i++) {
            f.add(Commarea.Field.alphanumeric(rowAcctno(i), 11));
            f.add(Commarea.Field.alphanumeric(rowCardNum(i), 16));
            f.add(Commarea.Field.alphanumeric(rowCardStatus(i), 1));
        }
        return new Commarea.Layout(f);
    }

    static String rowAcctno(int i) {
        return "WS-ROW-ACCTNO(" + i + ")";
    }

    static String rowCardNum(int i) {
        return "WS-ROW-CARD-NUM(" + i + ")";
    }

    static String rowCardStatus(int i) {
        return "WS-ROW-CARD-STATUS(" + i + ")";
    }

    @Override
    public String name() {
        return "COCRDLIC";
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

    /** The working storage of one task (COCRDLIC.cbl:41-290) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, COCRDLIC.cbl:41-171, as INITIALIZE (:300-302) leaves it: PIC X to spaces, numbers to zero,
        // the FILLERs of WS-FILE-ERROR-MESSAGE keep their VALUE
        int wsRespCd;
        int wsReasCd;
        String wsTranid = Text.spaces(4);
        String wsInputFlag = " ";              // 88 INPUT-OK '0' ' ' LOW-VALUES, INPUT-ERROR '1'
        String wsEditAcctFlag = " ";           // 88 FLG-ACCTFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsEditCardFlag = " ";           // 88 FLG-CARDFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        final char[] wsEditSelectFlags = Text.spaces(7).toCharArray();       // WS-EDIT-SELECT(1:7)
        final char[] wsEditSelectErrorFlags = Text.spaces(7).toCharArray();  // WS-ROW-CRDSELECT-ERROR(1:7)
        int i;
        int iSelected;
        String flgProtectSelectRows = " ";     // 88 FLG-PROTECT-SELECT-ROWS-NO '0', -YES '1'
        String wsInfoMsg = Text.spaces(45);
        String wsErrorMsg = Text.spaces(75);
        String wsPfkFlag = " ";                // 88 PFK-VALID '0', PFK-INVALID '1'
        String wsCardRidCardnum = Text.spaces(16);
        int wsScrnCounter;
        String wsFilterRecordFlag = " ";       // 88 WS-EXCLUDE-THIS-RECORD '0', WS-DONOT-EXCLUDE-THIS-RECORD '1'
        String wsRecordsToProcessFlag = " ";   // 88 READ-LOOP-EXIT '0', MORE-RECORDS-TO-READ '1'
        String errorOpname = Text.spaces(8);
        String errorFile = Text.spaces(9);
        String errorResp = Text.spaces(10);
        String errorResp2 = Text.spaces(10);

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();
        final SymbolicMap ccrdlia = SymbolicMap.of("CCRDLIA");                            // COPY COCRDLI
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y
        // COPY CVACT02Y, CARD-RECORD: working storage without VALUE; the fields the program reads
        String cardNum = Text.lowValues(16);
        String cardAcctId = Text.lowValues(11);
        String cardActiveStatus = Text.lowValues(1);

        final Task task;
        boolean eibcalenZero;
        Browse<Card> browse;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
        }

        // ------------------------------------------------------------ 0000-MAIN, COCRDLIC.cbl:298-602
        void main() {
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA

            wsTranid = LIT_THISTRANID;
            wsErrorMsg = Text.spaces(75);                    // SET WS-ERROR-MSG-OFF TO TRUE

            eibcalenZero = task.commarea().isEmpty();
            if (eibcalenZero) {
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                wsThisProgcommarea.setNumber(WS_CA_SCREEN_NUM, BigDecimal.ONE);           // SET CA-FIRST-PAGE
                wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.valueOf(9)); // CA-LAST-PAGE-NOT-SHOWN
            } else {
                carddemoCommarea.receive(task.commarea().get());       // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                wsThisProgcommarea.receive(task.commarea().get());     // the 254 bytes after it
            }

            // If coming in from menu. Lets forget the past and start afresh
            if (pgmEnter() && !fromProgramIs(LIT_THISPGM)) {
                wsThisProgcommarea.initialize();
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                wsThisProgcommarea.setNumber(WS_CA_SCREEN_NUM, BigDecimal.ONE);
                wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.valueOf(9));
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            if (!eibcalenZero && fromProgramIs(LIT_THISPGM)) {
                receiveMap();                                // PERFORM 2000-RECEIVE-MAP
            }

            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            if (aid(CcWorkArea.CCARD_AID_ENTER) || aid(CcWorkArea.CCARD_AID_PFK03) || aid(CcWorkArea.CCARD_AID_PFK07)
                    || aid(CcWorkArea.CCARD_AID_PFK08)) {
                wsPfkFlag = "0";
            }
            if (wsPfkFlag.equals("1")) {
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
            }

            // If the user pressed PF3 go back to main menu
            if (aid(CcWorkArea.CCARD_AID_PFK03) && fromProgramIs(LIT_THISPGM)) {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, LIT_MENUPGM);

                ccWorkArea.ccardNextMapset = Text.move(LIT_MENUMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
                ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
                wsErrorMsg = WS_EXIT_MESSAGE;                // SET WS-EXIT-MESSAGE: neither shown nor passed

                setPgmEnter();
                // EXEC CICS XCTL PROGRAM(LIT-MENUPGM) COMMAREA(CARDDEMO-COMMAREA)
                xctl(LIT_MENUPGM);
            }

            // If the user did not press PF8, lets reset the last page flag
            if (!aid(CcWorkArea.CCARD_AID_PFK08)) {
                wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.valueOf(9));  // CA-LAST-PAGE-NOT-SHOWN
            }

            // Now we decide what to do
            if (inputError()) {
                // ASK FOR CORRECTIONS TO INPUTS
                ccWorkArea.ccardErrorMsg = wsErrorMsg;
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);

                ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
                ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
                ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
                if (!wsEditAcctFlag.equals("0") && !wsEditCardFlag.equals("0")) {
                    readForward();
                }
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK07) && caFirstPage()) {
                // PAGE UP - PF7 - BUT ALREADY ON FIRST PAGE (the WHEN is written twice, :439-445: one branch)
                wsCardRidCardnum = wsThisProgcommarea.get(WS_CA_FIRST_CARD_NUM);
                readForward();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK03) || (pgmReenter() && !fromProgramIs(LIT_THISPGM))) {
                // BACK - PF3 IF WE CAME FROM SOME OTHER PROGRAM
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                wsThisProgcommarea.setNumber(WS_CA_SCREEN_NUM, BigDecimal.ONE);
                wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.valueOf(9));

                wsCardRidCardnum = wsThisProgcommarea.get(WS_CA_FIRST_CARD_NUM);
                readForward();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK08) && caNextPageExists()) {
                // PAGE DOWN
                wsCardRidCardnum = wsThisProgcommarea.get(WS_CA_LAST_CARD_NUM);
                addToScreenNum(1);                           // ADD +1 TO WS-CA-SCREEN-NUM
                readForward();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_PFK07) && !caFirstPage()) {
                // PAGE UP
                wsCardRidCardnum = wsThisProgcommarea.get(WS_CA_FIRST_CARD_NUM);
                addToScreenNum(-1);                          // SUBTRACT 1 FROM WS-CA-SCREEN-NUM
                readBackwards();
                sendMap();
                commonReturn();
            } else if (aid(CcWorkArea.CCARD_AID_ENTER) && editSelect(iSelected) == 'S' && fromProgramIs(LIT_THISPGM)) {
                // TRANSFER TO CARD DETAIL VIEW
                transferToSelected(LIT_CARDDTLPGM, LIT_CARDDTLMAPSET, LIT_CARDDTLMAP);
            } else if (aid(CcWorkArea.CCARD_AID_ENTER) && editSelect(iSelected) == 'U' && fromProgramIs(LIT_THISPGM)) {
                // TRANSFER TO CARD UPDATED PROGRAM
                transferToSelected(LIT_CARDUPDPGM, LIT_CARDUPDMAPSET, LIT_CARDUPDMAP);
            } else {
                wsCardRidCardnum = wsThisProgcommarea.get(WS_CA_FIRST_CARD_NUM);
                readForward();
                sendMap();
                commonReturn();
            }

            // :586-601, reached by no branch above (each ends the task); kept as the source has it
            if (inputError()) {
                ccWorkArea.ccardErrorMsg = wsErrorMsg;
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

        /** The two WHENs that transfer the selected row (:517-569): the same statements but for the program and map. */
        void transferToSelected(String program, String mapset, String map) {
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
            setPgmEnter();
            carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
            ccWorkArea.ccardNextProg = Text.move(program, CcWorkArea.CCARD_NEXT_PROG_LENGTH);

            ccWorkArea.ccardNextMapset = Text.move(mapset, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(map, CcWorkArea.CCARD_NEXT_MAP_LENGTH);

            // MOVE WS-ROW-ACCTNO (I-SELECTED) TO CDEMO-ACCT-ID: X(11) to 9(11), the bytes as they are
            carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, wsThisProgcommarea.get(rowAcctno(iSelected)));
            carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, wsThisProgcommarea.get(rowCardNum(iSelected)));

            // EXEC CICS XCTL PROGRAM(CCARD-NEXT-PROG) COMMAREA(CARDDEMO-COMMAREA)
            xctl(ccWorkArea.ccardNextProg);
        }

        void xctl(String program) {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of(program.stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ COMMON-RETURN, COCRDLIC.cbl:604-620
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

        // ------------------------------------------------------------ 1000-SEND-MAP, COCRDLIC.cbl:624-637
        void sendMap() {
            screenInit();
            screenArrayInit();
            setupArrayAttribs();
            setupScreenAttrs();
            setupMessage();
            sendScreen();
        }

        // ------------------------------------------------------------ 1100-SCREEN-INIT, COCRDLIC.cbl:642-672
        void screenInit() {
            ccrdlia.lowValues();                                         // MOVE LOW-VALUES TO CCRDLIAO

            wsDateTime.moveCurrentDate(task.clock());

            ccrdlia.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            ccrdlia.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            ccrdlia.move("TRNNAME", LIT_THISTRANID);
            ccrdlia.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            ccrdlia.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            ccrdlia.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));

            // PAGE NUMBER: MOVE WS-CA-SCREEN-NUM (9(1)) TO PAGENOO (X(3)), the digit left-justified
            ccrdlia.move("PAGENO", wsThisProgcommarea.get(WS_CA_SCREEN_NUM));

            wsInfoMsg = Text.spaces(45);                                 // SET WS-NO-INFO-MESSAGE TO TRUE
            ccrdlia.move("INFOMSG", wsInfoMsg);
            ccrdlia.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHBMDAR);
        }

        // ------------------------------------------------------------ 1200-SCREEN-ARRAY-INIT, COCRDLIC.cbl:678-743
        void screenArrayInit() {
            for (int r = 1; r <= WS_MAX_SCREEN_LINES; r++) {
                if (!wsEachCardIsLowValues(r)) {
                    ccrdlia.move("CRDSEL" + r, String.valueOf(wsEditSelectFlags[r - 1]));
                    ccrdlia.move("ACCTNO" + r, wsThisProgcommarea.get(rowAcctno(r)));
                    ccrdlia.move("CRDNUM" + r, wsThisProgcommarea.get(rowCardNum(r)));
                    ccrdlia.move("CRDSTS" + r, wsThisProgcommarea.get(rowCardStatus(r)));
                }
            }
        }

        // ------------------------------------------------------------ 1250-SETUP-ARRAY-ATTRIBS, COCRDLIC.cbl:748-832
        void setupArrayAttribs() {
            // row 1 differs from the others: DFHBMPRF, no cursor, '*' on a blank selector in error (:751-762)
            if (wsEachCardIsLowValues(1) || flgProtectSelectRows.equals("1")) {
                ccrdlia.setAttribute("CRDSEL1", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRF);
            } else {
                if (wsEditSelectErrorFlags[0] == '1') {
                    ccrdlia.setAttribute("CRDSEL1", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                    if (wsEditSelectFlags[0] == ' ' || wsEditSelectFlags[0] == '\u0000') {
                        ccrdlia.move("CRDSEL1", "*");
                    }
                }
                ccrdlia.setAttribute("CRDSEL1", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
            }
            // rows 2 to 7 (:764-831)
            for (int r = 2; r <= WS_MAX_SCREEN_LINES; r++) {
                String sel = "CRDSEL" + r;
                if (wsEachCardIsLowValues(r) || flgProtectSelectRows.equals("1")) {
                    ccrdlia.setAttribute(sel, SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRO);
                } else {
                    if (wsEditSelectErrorFlags[r - 1] == '1') {
                        ccrdlia.setAttribute(sel, SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                        ccrdlia.setLength(sel, -1);
                    }
                    ccrdlia.setAttribute(sel, SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                }
            }
        }

        // ------------------------------------------------------------ 1300-SETUP-SCREEN-ATTRS, COCRDLIC.cbl:837-889
        void setupScreenAttrs() {
            // INITIALIZE SEARCH CRITERIA
            if (eibcalenZero || (pgmEnter() && fromProgramIs(LIT_MENUPGM))) {
                // CONTINUE
            } else {
                if (wsEditAcctFlag.equals("1") || wsEditAcctFlag.equals("0")) {
                    ccrdlia.move("ACCTSID", ccWorkArea.ccAcctId);
                    ccrdlia.setAttribute("ACCTSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                } else if (carddemoCommarea.equalsNumber(CardDemoCommarea.CDEMO_ACCT_ID, 0)) {
                    ccrdlia.move("ACCTSID", Text.lowValues(11));
                } else {
                    ccrdlia.move("ACCTSID", carddemoCommarea.moveToAlphanumeric(CardDemoCommarea.CDEMO_ACCT_ID, 11));   // ACCTSIDO X(11)
                    ccrdlia.setAttribute("ACCTSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                }

                if (wsEditCardFlag.equals("1") || wsEditCardFlag.equals("0")) {
                    ccrdlia.move("CARDSID", ccWorkArea.ccCardNum);
                    ccrdlia.setAttribute("CARDSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                } else if (carddemoCommarea.equalsNumber(CardDemoCommarea.CDEMO_CARD_NUM, 0)) {
                    ccrdlia.move("CARDSID", Text.lowValues(16));
                } else {
                    ccrdlia.move("CARDSID", carddemoCommarea.moveToAlphanumeric(CardDemoCommarea.CDEMO_CARD_NUM, 16));  // CARDSIDO X(16)
                    ccrdlia.setAttribute("CARDSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);
                }
            }

            // POSITION CURSOR
            if (wsEditAcctFlag.equals("0")) {
                ccrdlia.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                ccrdlia.setLength("ACCTSID", -1);
            }
            if (wsEditCardFlag.equals("0")) {
                ccrdlia.setAttribute("CARDSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
                ccrdlia.setLength("CARDSID", -1);
            }

            // IF NO ERRORS POSITION CURSOR AT ACCTID
            if (inputOk()) {
                ccrdlia.setLength("ACCTSID", -1);
            }
        }

        // ------------------------------------------------------------ 1400-SETUP-MESSAGE, COCRDLIC.cbl:895-932
        void setupMessage() {
            if (wsEditAcctFlag.equals("0") || wsEditCardFlag.equals("0")) {
                // CONTINUE
            } else if (aid(CcWorkArea.CCARD_AID_PFK07) && caFirstPage()) {
                wsErrorMsg = Text.move("NO PREVIOUS PAGES TO DISPLAY", 75);
            } else if (aid(CcWorkArea.CCARD_AID_PFK08) && caNextPageNotExists() && caLastPageShown()) {
                wsErrorMsg = Text.move("NO MORE PAGES TO DISPLAY", 75);
            } else if (aid(CcWorkArea.CCARD_AID_PFK08) && caNextPageNotExists()) {
                wsInfoMsg = WS_INFORM_REC_ACTIONS;
                if (caLastPageNotShown() && caNextPageNotExists()) {
                    wsThisProgcommarea.setNumber(WS_CA_LAST_PAGE_DISPLAYED, BigDecimal.ZERO);   // SET CA-LAST-PAGE-SHOWN
                }
            } else if (wsNoInfoMessage() || caNextPageExists()) {
                wsInfoMsg = WS_INFORM_REC_ACTIONS;
            } else {
                wsInfoMsg = Text.spaces(45);                // SET WS-NO-INFO-MESSAGE TO TRUE
            }

            ccrdlia.move("ERRMSG", wsErrorMsg);

            if (!wsNoInfoMessage() && !wsErrorMsg.equals(WS_NO_RECORDS_FOUND)) {
                ccrdlia.move("INFOMSG", wsInfoMsg);
                ccrdlia.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
            }
        }

        // ------------------------------------------------------------ 1500-SEND-SCREEN, COCRDLIC.cbl:938-947
        void sendScreen() {
            // EXEC CICS SEND MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) FROM(CCRDLIAO) CURSOR ERASE RESP(WS-RESP-CD) FREEKB;
            // the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = task.responses().at("SEND", LIT_THISMAP);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                sends.add(ccrdlia.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 2000-RECEIVE-MAP, COCRDLIC.cbl:951-957
        void receiveMap() {
            receiveScreen();
            editInputs();
        }

        // ------------------------------------------------------------ 2100-RECEIVE-SCREEN, COCRDLIC.cbl:962-979
        void receiveScreen() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CCRDLIAI) RESP(WS-RESP-CD); never tested
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", LIT_THISMAP);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                ccrdlia.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                ccrdlia.setInput(Cics.area(forced, "map_fields_after_command"));
                wsRespCd = Cics.resp(forced.get());
            }

            ccWorkArea.ccAcctId = Text.move(ccrdlia.get("ACCTSID"), CcWorkArea.CC_ACCT_ID_LENGTH);
            ccWorkArea.ccCardNum = Text.move(ccrdlia.get("CARDSID"), CcWorkArea.CC_CARD_NUM_LENGTH);

            for (int r = 1; r <= WS_MAX_SCREEN_LINES; r++) {
                wsEditSelectFlags[r - 1] = ccrdlia.get("CRDSEL" + r).charAt(0);
            }
        }

        // ------------------------------------------------------------ 2200-EDIT-INPUTS, COCRDLIC.cbl:985-997
        void editInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK
            flgProtectSelectRows = "0";                       // SET FLG-PROTECT-SELECT-ROWS-NO
            editAccount();
            editCard();
            editArray();
        }

        // ------------------------------------------------------------ 2210-EDIT-ACCOUNT, COCRDLIC.cbl:1003-1030
        void editAccount() {
            wsEditAcctFlag = " ";                             // SET FLG-ACCTFILTER-BLANK

            // Not supplied
            if (Text.isLowValues(ccWorkArea.ccAcctId) || Text.isSpaces(ccWorkArea.ccAcctId) || ccWorkArea.ccAcctIdNEqualsZeros()) {
                wsEditAcctFlag = " ";
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                return;                                       // GO TO 2210-EDIT-ACCOUNT-EXIT
            }
            // Not numeric, not 11 characters
            if (!ccWorkArea.ccAcctIdIsNumeric()) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                flgProtectSelectRows = "1";
                wsErrorMsg = Text.move("ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER", 75);
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, ccWorkArea.ccAcctId);   // 11 digits
                wsEditAcctFlag = "1";
            }
        }

        // ------------------------------------------------------------ 2220-EDIT-CARD, COCRDLIC.cbl:1036-1067
        void editCard() {
            wsEditCardFlag = " ";                             // SET FLG-CARDFILTER-BLANK

            // Not supplied
            if (Text.isLowValues(ccWorkArea.ccCardNum) || Text.isSpaces(ccWorkArea.ccCardNum) || ccWorkArea.ccCardNumNEqualsZeros()) {
                wsEditCardFlag = " ";
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
                return;                                       // GO TO 2220-EDIT-CARD-EXIT
            }
            // Not numeric, not 16 characters
            if (!ccWorkArea.ccCardNumIsNumeric()) {
                wsInputFlag = "1";
                wsEditCardFlag = "0";
                flgProtectSelectRows = "1";
                if (wsErrorMsgOff()) {
                    wsErrorMsg = Text.move("CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER", 75);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, ccWorkArea.ccCardNum);  // MOVE CC-CARD-NUM-N
                wsEditCardFlag = "1";
            }
        }

        // ------------------------------------------------------------ 2250-EDIT-ARRAY, COCRDLIC.cbl:1073-1117
        void editArray() {
            if (inputError()) {
                return;                                       // GO TO 2250-EDIT-ARRAY-EXIT
            }

            // INSPECT WS-EDIT-SELECT-FLAGS TALLYING I FOR ALL 'S' ALL 'U': I adds to what it holds (zero after INITIALIZE)
            for (char c : wsEditSelectFlags) {
                if (c == 'S' || c == 'U') {
                    i++;
                }
            }

            if (i > 1) {
                wsInputFlag = "1";
                wsErrorMsg = WS_MORE_THAN_1_ACTION;
                // MOVE WS-EDIT-SELECT-FLAGS TO WS-EDIT-SELECT-ERROR-FLAGS, then INSPECT ... REPLACING ALL 'S' BY '1'
                // ALL 'U' BY '1' CHARACTERS BY '0'
                for (int r = 0; r < 7; r++) {
                    char c = wsEditSelectFlags[r];
                    wsEditSelectErrorFlags[r] = c == 'S' || c == 'U' ? '1' : '0';
                }
            }

            iSelected = 0;

            for (i = 1; i <= 7; i++) {
                char c = wsEditSelectFlags[i - 1];
                if (c == 'S' || c == 'U') {                   // SELECT-OK(I)
                    iSelected = i;
                    if (wsErrorMsg.equals(WS_MORE_THAN_1_ACTION)) {
                        wsEditSelectErrorFlags[i - 1] = '1';
                    }
                } else if (c == ' ' || c == '\u0000') {       // SELECT-BLANK(I)
                    // CONTINUE
                } else {
                    wsInputFlag = "1";
                    wsEditSelectErrorFlags[i - 1] = '1';
                    if (wsErrorMsgOff()) {
                        wsErrorMsg = WS_INVALID_ACTION_CODE;
                    }
                }
            }
        }

        // ------------------------------------------------------------ 9000-READ-FORWARD, COCRDLIC.cbl:1123-1260
        void readForward() {
            lowValuesToAllRows();

            startBrowse();

            wsScrnCounter = 0;
            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, "Y");          // SET CA-NEXT-PAGE-EXISTS
            wsRecordsToProcessFlag = "1";                                 // SET MORE-RECORDS-TO-READ

            while (!wsRecordsToProcessFlag.equals("0")) {
                readNext();

                if (wsRespCd == Dfhresp.NORMAL || wsRespCd == Dfhresp.DUPREC) {
                    filterRecords();

                    if (wsFilterRecordFlag.equals("1")) {
                        wsScrnCounter++;

                        setRow(wsScrnCounter);

                        if (wsScrnCounter == 1) {
                            wsThisProgcommarea.move(WS_CA_FIRST_CARD_ACCT_ID, cardAcctId);
                            wsThisProgcommarea.move(WS_CA_FIRST_CARD_NUM, cardNum);
                            if (screenNum() == 0) {
                                addToScreenNum(1);
                            }
                        }
                    }
                    // Max Screen size
                    if (wsScrnCounter == WS_MAX_SCREEN_LINES) {
                        wsRecordsToProcessFlag = "0";                     // SET READ-LOOP-EXIT

                        wsThisProgcommarea.move(WS_CA_LAST_CARD_ACCT_ID, cardAcctId);
                        wsThisProgcommarea.move(WS_CA_LAST_CARD_NUM, cardNum);

                        readNext();

                        if (wsRespCd == Dfhresp.NORMAL || wsRespCd == Dfhresp.DUPREC) {
                            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, "Y");
                            wsThisProgcommarea.move(WS_CA_LAST_CARD_ACCT_ID, cardAcctId);
                            wsThisProgcommarea.move(WS_CA_LAST_CARD_NUM, cardNum);
                        } else if (wsRespCd == Dfhresp.ENDFILE) {
                            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, Text.lowValues(1));   // CA-NEXT-PAGE-NOT-EXISTS
                            if (wsErrorMsgOff()) {
                                wsErrorMsg = Text.move("NO MORE RECORDS TO SHOW", 75);
                            }
                        } else {
                            // This is some kind of error. Change to END BR And exit
                            wsRecordsToProcessFlag = "0";
                            fileError();
                        }
                    }
                } else if (wsRespCd == Dfhresp.ENDFILE) {
                    wsRecordsToProcessFlag = "0";
                    wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, Text.lowValues(1));       // CA-NEXT-PAGE-NOT-EXISTS
                    // CARD-RECORD holds what the last successful read left in it (LOW-VALUES if none)
                    wsThisProgcommarea.move(WS_CA_LAST_CARD_ACCT_ID, cardAcctId);
                    wsThisProgcommarea.move(WS_CA_LAST_CARD_NUM, cardNum);
                    if (wsErrorMsgOff()) {
                        wsErrorMsg = Text.move("NO MORE RECORDS TO SHOW", 75);
                    }
                    if (screenNum() == 1 && wsScrnCounter == 0) {
                        wsErrorMsg = WS_NO_RECORDS_FOUND;                  // SET WS-NO-RECORDS-FOUND
                    }
                } else {
                    // This is some kind of error. Change to END BR And exit
                    wsRecordsToProcessFlag = "0";
                    fileError();
                }
            }

            endBrowse();                                                  // EXEC CICS ENDBR FILE(LIT-CARD-FILE)
        }

        // ------------------------------------------------------------ 9100-READ-BACKWARDS, COCRDLIC.cbl:1264-1380
        void readBackwards() {
            lowValuesToAllRows();

            // MOVE WS-CA-FIRST-CARDKEY TO WS-CA-LAST-CARDKEY
            wsThisProgcommarea.move(WS_CA_LAST_CARD_NUM, wsThisProgcommarea.get(WS_CA_FIRST_CARD_NUM));
            wsThisProgcommarea.move(WS_CA_LAST_CARD_ACCT_ID, wsThisProgcommarea.get(WS_CA_FIRST_CARD_ACCT_ID));

            startBrowse();

            wsScrnCounter = WS_MAX_SCREEN_LINES + 1;
            wsThisProgcommarea.move(WS_CA_NEXT_PAGE_IND, "Y");          // SET CA-NEXT-PAGE-EXISTS
            wsRecordsToProcessFlag = "1";                                 // SET MORE-RECORDS-TO-READ

            // Now we show the records from previous set: the first READPREV is read and dropped
            readPrev();

            if (wsRespCd == Dfhresp.NORMAL || wsRespCd == Dfhresp.DUPREC) {
                wsScrnCounter--;
            } else {
                wsRecordsToProcessFlag = "0";
                fileError();
                endBrowse();                                              // GO TO 9100-READ-BACKWARDS-EXIT: ENDBR
                return;
            }

            while (!wsRecordsToProcessFlag.equals("0")) {
                readPrev();

                if (wsRespCd == Dfhresp.NORMAL || wsRespCd == Dfhresp.DUPREC) {
                    filterRecords();
                    if (wsFilterRecordFlag.equals("1")) {
                        setRow(wsScrnCounter);

                        wsScrnCounter--;
                        if (wsScrnCounter == 0) {
                            wsRecordsToProcessFlag = "0";

                            wsThisProgcommarea.move(WS_CA_FIRST_CARD_ACCT_ID, cardAcctId);
                            wsThisProgcommarea.move(WS_CA_FIRST_CARD_NUM, cardNum);
                        }
                    }
                } else {
                    // This is some kind of error. Change to END BR And exit (ENDFILE included)
                    wsRecordsToProcessFlag = "0";
                    fileError();
                }
            }

            endBrowse();                                                  // 9100-READ-BACKWARDS-EXIT: ENDBR
        }

        // ------------------------------------------------------------ 9500-FILTER-RECORDS, COCRDLIC.cbl:1382-1407
        void filterRecords() {
            wsFilterRecordFlag = "1";                         // SET WS-DONOT-EXCLUDE-THIS-RECORD

            // CARD-ACCT-ID (9(11)) = CC-ACCT-ID (X(11)): compared as text, the validated filter holds 11 digits
            if (wsEditAcctFlag.equals("1") && !cardAcctId.equals(ccWorkArea.ccAcctId)) {
                wsFilterRecordFlag = "0";
                return;                                       // GO TO 9500-FILTER-RECORDS-EXIT
            }
            // CARD-NUM (X(16)) = CC-CARD-NUM-N (9(16)): compared as text
            if (wsEditCardFlag.equals("1") && !cardNum.equals(ccWorkArea.ccCardNum)) {
                wsFilterRecordFlag = "0";
            }
        }

        // ------------------------------------------------------------ the commands on CARDDAT

        /** EXEC CICS STARTBR DATASET(LIT-CARD-FILE) RIDFLD(WS-CARD-RID-CARDNUM) KEYLENGTH(16) GTEQ RESP RESP2: never tested. */
        void startBrowse() {
            Optional<Responses.Forced> forced = task.responses().at("STARTBR", LIT_CARD_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                browse = CardFiles.cardData(task.database(), LIT_CARD_FILE.strip(), task.files())
                        .startBrowse(wsCardRidCardnum, StartMode.GREATER_OR_EQUAL);
                // the answer of STARTBR is not tested and the next read overwrites WS-RESP-CD; a browse that found nothing
                // answers its condition to every read (TableBrowse)
                wsRespCd = Dfhresp.NORMAL;
            } else {
                browse = null;                                // a STARTBR that failed opens no browse
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
        }

        /** EXEC CICS READNEXT DATASET(LIT-CARD-FILE) INTO(CARD-RECORD) RIDFLD(WS-CARD-RID-CARDNUM) RESP RESP2. */
        void readNext() {
            read("READNEXT", true);
        }

        /** EXEC CICS READPREV DATASET(LIT-CARD-FILE) INTO(CARD-RECORD) RIDFLD(WS-CARD-RID-CARDNUM) RESP RESP2. */
        void readPrev() {
            read("READPREV", false);
        }

        /**
         * A read of the browse. A forced answer that the program handles as a record read (NORMAL, and DUPREC, which it
         * tests with NORMAL at {@code :1157-1158}, {@code :1305-1306}, {@code :1333-1334}) is performed: the record is read
         * and the browse moves; any other forced answer is not (decision PC1). A read without a browse (STARTBR failed)
         * answers INVREQ, as CICS answers a READNEXT outside a browse. A read that brings no record leaves CARD-RECORD as
         * it was.
         */
        void read(String command, boolean next) {
            Optional<Responses.Forced> forced = task.responses().at(command, LIT_CARD_FILE);
            Integer forcedResp = forced.map(Cics::resp).orElse(null);
            if (forcedResp == null || forcedResp == Dfhresp.NORMAL || forcedResp == Dfhresp.DUPREC) {
                FileResult<Card> r = browse == null ? FileResult.none(FileCondition.INVALID_REQUEST)
                        : next ? browse.next() : browse.previous();
                r.record().ifPresent(card -> {
                    cardNum = Text.move(card.cardNumber(), 16);
                    cardAcctId = elevenDigits(card.accountId());
                    cardActiveStatus = Text.move(card.activeStatus(), 1);
                    wsCardRidCardnum = cardNum;               // RIDFLD receives the key of the record read
                });
                wsRespCd = forcedResp != null ? forcedResp : Cics.resp(r.condition());
            } else {
                wsRespCd = forcedResp;
            }
            wsReasCd = Cics.resp2(forced);
        }

        /** EXEC CICS ENDBR FILE(LIT-CARD-FILE), without RESP: closes the browse STARTBR opened. */
        void endBrowse() {
            if (browse != null) {
                browse.close();
                browse = null;
            }
        }

        /** The WHEN OTHER of the reads (:1222-1230, :1246-1254, :1308-1316, :1361-1369). */
        void fileError() {
            errorOpname = Text.move("READ", 8);
            errorFile = Text.move(LIT_CARD_FILE, 9);
            errorResp = Text.move(unsignedDigits(wsRespCd), 10);         // MOVE S9(09) COMP TO X(10)
            errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
            wsErrorMsg = Text.move(wsFileErrorMessage(), 75);
        }

        /** The row n of WS-SCREEN-ROWS from CARD-RECORD (:1165-1171, :1338-1344). */
        void setRow(int n) {
            wsThisProgcommarea.move(rowCardNum(n), cardNum);
            wsThisProgcommarea.move(rowAcctno(n), cardAcctId);
            wsThisProgcommarea.move(rowCardStatus(n), cardActiveStatus);
        }

        /** MOVE LOW-VALUES TO WS-ALL-ROWS. */
        void lowValuesToAllRows() {
            for (int r = 1; r <= WS_MAX_SCREEN_LINES; r++) {
                wsThisProgcommarea.move(rowAcctno(r), Text.lowValues(11));
                wsThisProgcommarea.move(rowCardNum(r), Text.lowValues(16));
                wsThisProgcommarea.move(rowCardStatus(r), Text.lowValues(1));
            }
        }

        /** {@code WS-EACH-CARD(r) EQUAL LOW-VALUES}: the 28 bytes of the row. */
        boolean wsEachCardIsLowValues(int r) {
            return Text.isLowValues(wsThisProgcommarea.get(rowAcctno(r)))
                    && Text.isLowValues(wsThisProgcommarea.get(rowCardNum(r)))
                    && Text.isLowValues(wsThisProgcommarea.get(rowCardStatus(r)));
        }

        // ------------------------------------------------------------ conditions and moves

        /** WS-FILE-ERROR-MESSAGE (:153-171): its FILLERs keep their VALUE, 80 characters (the last FILLER has none). */
        String wsFileErrorMessage() {
            return "File Error: " + errorOpname + " on " + errorFile + " returned RESP " + errorResp + ",RESP2 " + errorResp2
                    + Text.spaces(5);
        }

        /**
         * {@code WS-EDIT-SELECT(I-SELECTED)}. I-SELECTED is 0 when no row was selected or the selection was not edited;
         * WS-EDIT-SELECT(0) is then the byte before the array, the last byte of WS-EDIT-SELECT-COUNTER (S9(04) COMP-3,
         * zero after INITIALIZE: X'0C'), which is neither 'S' nor 'U' (subscripts are not checked, as compiled for CICS).
         */
        char editSelect(int index) {
            return index >= 1 && index <= 7 ? wsEditSelectFlags[index - 1] : '\u000C';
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

        boolean wsErrorMsgOff() {
            return Text.isSpaces(wsErrorMsg);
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

        int screenNum() {
            return wsThisProgcommarea.comparisonValue(WS_CA_SCREEN_NUM).intValueExact();
        }

        /** ADD n TO WS-CA-SCREEN-NUM (9(1)): the result keeps its last digit, without sign (9 + 1 is 0, 0 - 1 is 1). */
        void addToScreenNum(int n) {
            wsThisProgcommarea.setNumber(WS_CA_SCREEN_NUM, BigDecimal.valueOf(screenNum() + n));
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

        /** MOVE of CARD-ACCT-ID 9(11) from the record: its eleven digits. */
        private static String elevenDigits(long value) {
            String d = Long.toString(value);
            return "0".repeat(Math.max(0, 11 - d.length())) + d;
        }

        /** A numeric MOVE of an S9(09) COMP integer to an alphanumeric field: its nine digits, without the sign. */
        private static String unsignedDigits(int value) {
            return NumericEdit.format(BigDecimal.valueOf(value), "9(09)");
        }
    }
}
