package org.carddemo.transactions.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.file.table.TableBrowse;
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
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * COTRN00C, the "list transactions" screen of CardDemo ({@code legacy/app/cbl/COTRN00C.cbl}), transaction CT00, map
 * COTRN0A of map set COTRN00. One task of the pseudo-conversation: paragraphs and working-storage names are those of the
 * source, in its order. Ten transactions a page, browsed on TRANSACT by TRAN-ID; the first and last keys of the page and
 * its number travel in CDEMO-CT00-INFO, after CARDDEMO-COMMAREA.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The STARTBR has no GTEQ or EQUAL ({@code :596}, GTEQ commented out): CICS takes GTEQ, its default for STARTBR.</li>
 *   <li>The paragraphs that read the file send the screen themselves on ENDFILE, NOTFND and errors, and the caller sends
 *       it again: a task may send two or three times ({@code :606-619}, {@code :640-652}, {@code :674-686}).</li>
 *   <li>STARTBR NOTFND sets the end of file but not the error flag, so the browse goes on to its ENDBR and, backwards,
 *       to a READPREV ({@code :604-610}).</li>
 *   <li>An invalid selection sets its message but does not stop the search; its SEND is commented out
 *       ({@code :210-216}). A search key that is not NUMERIC sends its error and still runs the STARTBR, but nothing
 *       after it ({@code :226-232}, {@code :280-283}).</li>
 *   <li>The page number is incremented after a partial forward page even when a read failed ({@code :316-321}); a
 *       backward page that reached the top forces page 1 ({@code :366-374}); the first-key and last-key markers keep the
 *       value of an earlier page when a page is short ({@code :391-393}, {@code :436-438}).</li>
 *   <li>A PF7 at page 1 sets the next-page flag to Y without browsing ({@code :244}).</li>
 * </ul>
 *
 * Copied and never used: CSMSG01Y but for CCDA-MSG-INVALID-KEY, WS-REC-COUNT, WS-PAGE-NUM, the fields of TRAN-RECORD
 * other than TRAN-ID, TRAN-DESC, TRAN-AMT and TRAN-ORIG-TS.
 */
public final class Cotrn00c implements OnlineProgram {

    /**
     * CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CT00-INFO
     * ({@code COTRN00C.cbl:60-70}).
     */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CT00-TRNID-FIRST", 16),                 // COTRN00C.cbl:62
            Commarea.Field.alphanumeric("CDEMO-CT00-TRNID-LAST", 16),                  // :63
            Commarea.Field.of("CDEMO-CT00-PAGE-NUM", "9(08)", Usage.DISPLAY),          // :64
            Commarea.Field.alphanumeric("CDEMO-CT00-NEXT-PAGE-FLG", 1).withValue("N"), // :65
            Commarea.Field.alphanumeric("CDEMO-CT00-TRN-SEL-FLG", 1),                  // :68
            Commarea.Field.alphanumeric("CDEMO-CT00-TRN-SELECTED", 16));               // :69

    static final String CDEMO_CT00_TRNID_FIRST = "CDEMO-CT00-TRNID-FIRST";
    static final String CDEMO_CT00_TRNID_LAST = "CDEMO-CT00-TRNID-LAST";
    static final String CDEMO_CT00_PAGE_NUM = "CDEMO-CT00-PAGE-NUM";
    static final String CDEMO_CT00_NEXT_PAGE_FLG = "CDEMO-CT00-NEXT-PAGE-FLG";
    static final String CDEMO_CT00_TRN_SEL_FLG = "CDEMO-CT00-TRN-SEL-FLG";
    static final String CDEMO_CT00_TRN_SELECTED = "CDEMO-CT00-TRN-SELECTED";

    /** Rows of the map (SEL0001 .. SEL0010, TRNID01 .. TRNID10, ...): {@code legacy/app/cpy-bms/COTRN00.CPY}. */
    static final int ROWS = 10;

    @Override
    public String name() {
        return "COTRN00C";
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

    /** The working storage of one task (COTRN00C.cbl:33-81) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COTRN00C.cbl:35-57
        static final String WS_PGMNAME = "COTRN00C";
        static final String WS_TRANID = "CT00";
        static final String WS_TRANSACT_FILE = "TRANSACT";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        String wsTransactEof = "N";
        String wsSendEraseFlg = "Y";
        int wsRespCd;
        int wsReasCd;
        int wsIdx;
        String wsTranAmt;                                       // PIC +99999999.99
        String wsTranDate = "00/00/00";                         // PIC X(08) VALUE '00/00/00'

        final Commarea carddemoCommarea = COMMAREA.newArea();   // COPY COCOM01Y + CDEMO-CT00-INFO
        final SymbolicMap cotrn0a = SymbolicMap.of("COTRN0A");  // COPY COTRN00
        final WsDateTime wsDateTime = new WsDateTime();         // COPY CSDAT01Y
        // COPY CVTRA05Y: TRAN-RECORD, working storage without VALUE (LOW-VALUES). READNEXT and READPREV INTO(TRAN-RECORD)
        // fill it on a record read only; TRAN-ID is also their RIDFLD and the key of STARTBR.
        String tranId = Text.lowValues(16);
        String tranDesc = Text.lowValues(100);
        /** TRAN-AMT S9(09)V99; null while it holds LOW-VALUES (the record of decision D15, or before any read). */
        BigDecimal tranAmt;
        String tranOrigTs = Text.lowValues(26);

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();
        /** The browse STARTBR opened, until ENDBR; null when none is open (a STARTBR that failed opens none). */
        private Browse<Transaction> browse;

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        boolean transactEof() {
            return wsTransactEof.equals("Y");
        }

        boolean nextPageYes() {
            return carddemoCommarea.is(CDEMO_CT00_NEXT_PAGE_FLG, "Y");
        }

        void setNextPage(boolean yes) {
            carddemoCommarea.move(CDEMO_CT00_NEXT_PAGE_FLG, yes ? "Y" : "N");
        }

        // ------------------------------------------------------------ MAIN-PARA, COTRN00C.cbl:95-139
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsTransactEof = "N";                                    // SET TRANSACT-NOT-EOF TO TRUE
            setNextPage(false);                                     // SET NEXT-PAGE-NO TO TRUE
            wsSendEraseFlg = "Y";                                   // SET SEND-ERASE-YES TO TRUE

            wsMessage = Text.spaces(80);                            // MOVE SPACES TO WS-MESSAGE
            cotrn0a.move("ERRMSG", "");                             //                ERRMSGO OF COTRN0AO

            cotrn0a.setLength("TRNIDIN", -1);                       // MOVE -1 TO TRNIDINL OF COTRN0AI

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cotrn0a.lowValues();                            // MOVE LOW-VALUES TO COTRN0AO
                    processEnterKey();
                    sendTrnlstScreen();
                } else {
                    receiveTrnlstScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COMEN01C");
                            returnToPrevScreen();
                        }
                        case "PF7" -> processPf7Key();
                        case "PF8" -> processPf8Key();
                        default -> {
                            wsErrFlg = "Y";
                            cotrn0a.setLength("TRNIDIN", -1);
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendTrnlstScreen();
                        }
                    }
                }
            }

            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        /**
         * EIBAID: the key of the stimulus. A task started by an XCTL keeps the key that started it (the region carries
         * the stimulus along); a task started without a key matches no WHEN but OTHER.
         */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COTRN00C.cbl:144-239
        void processEnterKey() {
            // EVALUATE TRUE: the first SELnnnnI NOT = SPACES AND LOW-VALUES wins (:146-180)
            int selected = 0;
            for (int i = 1; i <= ROWS && selected == 0; i++) {
                if (!empty(cotrn0a.get(sel(i)))) {
                    selected = i;
                }
            }
            if (selected > 0) {
                carddemoCommarea.move(CDEMO_CT00_TRN_SEL_FLG, cotrn0a.get(sel(selected)));
                carddemoCommarea.move(CDEMO_CT00_TRN_SELECTED, cotrn0a.get(trnid(selected)));
            } else {
                carddemoCommarea.move(CDEMO_CT00_TRN_SEL_FLG, "");     // WHEN OTHER: MOVE SPACES
                carddemoCommarea.move(CDEMO_CT00_TRN_SELECTED, "");
            }
            if (!empty(carddemoCommarea.get(CDEMO_CT00_TRN_SEL_FLG))
                    && !empty(carddemoCommarea.get(CDEMO_CT00_TRN_SELECTED))) {
                switch (carddemoCommarea.get(CDEMO_CT00_TRN_SEL_FLG)) {
                    case "S", "s" -> {
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COTRN01C");
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
                        carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);
                        xctl();                                     // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(...)
                    }
                    default -> {
                        // SET TRANSACT-EOF TO TRUE and PERFORM SEND-TRNLST-SCREEN are commented out (:211, :216)
                        wsMessage = Text.move("Invalid selection. Valid value is S", 80);
                        cotrn0a.setLength("TRNIDIN", -1);
                    }
                }
            }

            if (empty(cotrn0a.get("TRNIDIN"))) {                    // TRNIDINI = SPACES OR LOW-VALUES
                tranId = Text.lowValues(16);                        // MOVE LOW-VALUES TO TRAN-ID
            } else if (isNumeric(cotrn0a.get("TRNIDIN"))) {         // TRNIDINI IS NUMERIC
                tranId = Text.move(cotrn0a.get("TRNIDIN"), 16);
            } else {
                wsErrFlg = "Y";
                wsMessage = Text.move("Tran ID must be Numeric ...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            }

            cotrn0a.setLength("TRNIDIN", -1);

            carddemoCommarea.setNumber(CDEMO_CT00_PAGE_NUM, BigDecimal.ZERO);   // MOVE 0 TO CDEMO-CT00-PAGE-NUM
            processPageForward();

            if (!errFlgOn()) {
                cotrn0a.move("TRNIDIN", " ");                       // MOVE SPACE TO TRNIDINO OF COTRN0AO
            }
        }

        // ------------------------------------------------------------ PROCESS-PF7-KEY, COTRN00C.cbl:244-262
        void processPf7Key() {
            if (empty(carddemoCommarea.get(CDEMO_CT00_TRNID_FIRST))) {
                tranId = Text.lowValues(16);
            } else {
                tranId = carddemoCommarea.get(CDEMO_CT00_TRNID_FIRST);
            }

            setNextPage(true);                                      // SET NEXT-PAGE-YES TO TRUE
            cotrn0a.setLength("TRNIDIN", -1);

            if (carddemoCommarea.comparisonValue(CDEMO_CT00_PAGE_NUM).compareTo(BigDecimal.ONE) > 0) {
                processPageBackward();
            } else {
                wsMessage = Text.move("You are already at the top of the page...", 80);
                wsSendEraseFlg = "N";                               // SET SEND-ERASE-NO TO TRUE
                sendTrnlstScreen();
            }
        }

        // ------------------------------------------------------------ PROCESS-PF8-KEY, COTRN00C.cbl:267-284
        void processPf8Key() {
            if (empty(carddemoCommarea.get(CDEMO_CT00_TRNID_LAST))) {
                tranId = Text.highValues(16);                       // MOVE HIGH-VALUES TO TRAN-ID
            } else {
                tranId = carddemoCommarea.get(CDEMO_CT00_TRNID_LAST);
            }

            cotrn0a.setLength("TRNIDIN", -1);

            if (nextPageYes()) {
                processPageForward();
            } else {
                wsMessage = Text.move("You are already at the bottom of the page...", 80);
                wsSendEraseFlg = "N";
                sendTrnlstScreen();
            }
        }

        // ------------------------------------------------------------ PROCESS-PAGE-FORWARD, COTRN00C.cbl:289-334
        void processPageForward() {
            startbrTransactFile();

            if (!errFlgOn()) {

                if (!aid().equals("ENTER") && !aid().equals("PF7") && !aid().equals("PF3")) {
                    readnextTransactFile();                         // the record of the key itself, read and dropped
                }

                if (!transactEof() && !errFlgOn()) {
                    for (wsIdx = 1; wsIdx <= ROWS; wsIdx++) {
                        initializeTranData();
                    }
                }

                wsIdx = 1;

                while (!(wsIdx >= 11 || transactEof() || errFlgOn())) {
                    readnextTransactFile();
                    if (!transactEof() && !errFlgOn()) {
                        populateTranData();
                        wsIdx = wsIdx + 1;
                    }
                }

                if (!transactEof() && !errFlgOn()) {
                    addToPageNum(1);
                    readnextTransactFile();
                    setNextPage(!transactEof() && !errFlgOn());
                } else {
                    setNextPage(false);
                    if (wsIdx > 1) {
                        addToPageNum(1);
                    }
                }

                endbrTransactFile();

                cotrn0a.move("PAGENUM", carddemoCommarea.get(CDEMO_CT00_PAGE_NUM));  // MOVE ... TO PAGENUMI
                cotrn0a.move("TRNIDIN", " ");                       // MOVE SPACE TO TRNIDINO OF COTRN0AO
                sendTrnlstScreen();
            }
        }

        // ------------------------------------------------------------ PROCESS-PAGE-BACKWARD, COTRN00C.cbl:339-380
        void processPageBackward() {
            startbrTransactFile();

            if (!errFlgOn()) {

                if (!aid().equals("ENTER") && !aid().equals("PF8")) {
                    readprevTransactFile();                         // the record of the key itself, read and dropped
                }

                if (!transactEof() && !errFlgOn()) {
                    for (wsIdx = 1; wsIdx <= ROWS; wsIdx++) {
                        initializeTranData();
                    }
                }

                wsIdx = 10;

                while (!(wsIdx <= 0 || transactEof() || errFlgOn())) {
                    readprevTransactFile();
                    if (!transactEof() && !errFlgOn()) {
                        populateTranData();
                        wsIdx = wsIdx - 1;
                    }
                }

                if (!transactEof() && !errFlgOn()) {
                    readprevTransactFile();
                    if (nextPageYes()) {
                        if (!transactEof() && !errFlgOn()
                                && carddemoCommarea.comparisonValue(CDEMO_CT00_PAGE_NUM).compareTo(BigDecimal.ONE) > 0) {
                            addToPageNum(-1);                       // SUBTRACT 1 FROM CDEMO-CT00-PAGE-NUM
                        } else {
                            carddemoCommarea.setNumber(CDEMO_CT00_PAGE_NUM, BigDecimal.ONE);
                        }
                    }
                }

                endbrTransactFile();

                cotrn0a.move("PAGENUM", carddemoCommarea.get(CDEMO_CT00_PAGE_NUM));
                sendTrnlstScreen();
            }
        }

        /**
         * {@code COMPUTE CDEMO-CT00-PAGE-NUM = CDEMO-CT00-PAGE-NUM + 1} (or SUBTRACT 1), PIC 9(08): the numeric value of
         * the field, which must hold digits (arithmetic on bytes that are not digits is a data exception on z/OS, an
         * abend of the task here).
         */
        private void addToPageNum(int n) {
            carddemoCommarea.setNumber(CDEMO_CT00_PAGE_NUM, carddemoCommarea.number(CDEMO_CT00_PAGE_NUM).add(BigDecimal.valueOf(n)));
        }

        // ------------------------------------------------------------ POPULATE-TRAN-DATA, COTRN00C.cbl:385-445
        void populateTranData() {
            // MOVE TRAN-AMT TO WS-TRAN-AMT: TRAN-AMT S9(09)V99 to +99999999.99, the high-order digit cut. LOW-VALUES in
            // TRAN-AMT (the record of decision D15) read as zero: each byte gives the digit of its low half (S12).
            wsTranAmt = NumericEdit.format(tranAmt == null ? BigDecimal.ZERO.setScale(2) : tranAmt, "+99999999.99");
            // MOVE TRAN-ORIG-TS TO WS-TIMESTAMP: X(26) laid over the group of 26 characters, field by field (the FILLERs
            // between them, which nothing reads, keep their VALUE here)
            moveTimestamp(tranOrigTs);
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-TIMESTAMP-DT-YYYY").substring(2, 4));  // (3:2)
            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-TIMESTAMP-DT-MM"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-TIMESTAMP-DT-DD"));
            wsTranDate = Text.move(wsDateTime.get("WS-CURDATE-MM-DD-YY"), 8);

            if (wsIdx >= 1 && wsIdx <= ROWS) {                      // WHEN OTHER: CONTINUE
                cotrn0a.move(trnid(wsIdx), tranId);
                if (wsIdx == 1) {
                    carddemoCommarea.move(CDEMO_CT00_TRNID_FIRST, tranId);
                }
                if (wsIdx == ROWS) {
                    carddemoCommarea.move(CDEMO_CT00_TRNID_LAST, tranId);
                }
                cotrn0a.move(tdate(wsIdx), wsTranDate);
                cotrn0a.move(tdesc(wsIdx), tranDesc);
                cotrn0a.move(tamt(wsIdx), wsTranAmt);
            }
        }

        /** The elementary fields of WS-TIMESTAMP ({@code CSDAT01Y.cpy:42-55}) from the 26 characters moved to the group. */
        private void moveTimestamp(String ts) {
            String v = Text.move(ts, 26);
            wsDateTime.move("WS-TIMESTAMP-DT-YYYY", v.substring(0, 4));
            wsDateTime.move("WS-TIMESTAMP-DT-MM", v.substring(5, 7));
            wsDateTime.move("WS-TIMESTAMP-DT-DD", v.substring(8, 10));
            wsDateTime.move("WS-TIMESTAMP-TM-HH", v.substring(11, 13));
            wsDateTime.move("WS-TIMESTAMP-TM-MM", v.substring(14, 16));
            wsDateTime.move("WS-TIMESTAMP-TM-SS", v.substring(17, 19));
            wsDateTime.move("WS-TIMESTAMP-TM-MS6", v.substring(20, 26));
        }

        // ------------------------------------------------------------ INITIALIZE-TRAN-DATA, COTRN00C.cbl:450-505
        void initializeTranData() {
            if (wsIdx >= 1 && wsIdx <= ROWS) {                      // WHEN OTHER: CONTINUE
                cotrn0a.move(trnid(wsIdx), "");                     // MOVE SPACES
                cotrn0a.move(tdate(wsIdx), "");
                cotrn0a.move(tdesc(wsIdx), "");
                cotrn0a.move(tamt(wsIdx), "");
            }
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COTRN00C.cbl:510-521
        void returnToPrevScreen() {
            if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM))) {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
            }
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_TRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGMNAME);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);      // MOVE ZEROS
            xctl();
        }

        /** EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA) (:197-200, :518-520). */
        private void xctl() {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                    Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ SEND-TRNLST-SCREEN, COTRN00C.cbl:527-549
        void sendTrnlstScreen() {
            populateHeaderInfo();
            cotrn0a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COTRN0AO
            if (wsSendEraseFlg.equals("Y")) {
                // EXEC CICS SEND MAP('COTRN0A') MAPSET('COTRN00') FROM(COTRN0AO) ERASE CURSOR
                sends.add(cotrn0a.send("ERASE", "CURSOR"));
            } else {
                // the same, ERASE commented out (:545)
                sends.add(cotrn0a.send("CURSOR"));
            }
        }

        // ------------------------------------------------------------ RECEIVE-TRNLST-SCREEN, COTRN00C.cbl:554-562
        void receiveTrnlstScreen() {
            // EXEC CICS RECEIVE MAP('COTRN0A') MAPSET('COTRN00') INTO(COTRN0AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COTRN0A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cotrn0a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cotrn0a.setInput(Cics.area(forced, "COTRN0AI"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (:119-137)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COTRN00C.cbl:567-586
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cotrn0a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cotrn0a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cotrn0a.move("TRNNAME", WS_TRANID);
            cotrn0a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cotrn0a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cotrn0a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ STARTBR-TRANSACT-FILE, COTRN00C.cbl:591-619
        void startbrTransactFile() {
            // EXEC CICS STARTBR DATASET(WS-TRANSACT-FILE) RIDFLD(TRAN-ID) KEYLENGTH(16) RESP RESP2, without GTEQ or
            // EQUAL (GTEQ commented out, :596): GTEQ, the default of STARTBR
            Optional<Responses.Forced> forced = task.responses().at("STARTBR", WS_TRANSACT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                Browse<Transaction> b = TransactionFiles.transact(task.database(), WS_TRANSACT_FILE, task.files())
                        .startBrowse(tranId, StartMode.GREATER_OR_EQUAL);
                // the file of the transactions is a keyed table: its browse gives the answer of STARTBR itself
                FileCondition started = ((TableBrowse<Transaction>) b).started();
                if (forced.isPresent()) {
                    browse = b;                                     // forced NORMAL: performed, with what it finds
                    wsRespCd = Dfhresp.NORMAL;
                } else {
                    browse = started == FileCondition.NORMAL ? b : null;    // a STARTBR that fails opens no browse
                    wsRespCd = Cics.resp(started);
                }
            } else {
                browse = null;                                      // a STARTBR that fails opens no browse
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsTransactEof = "Y";                                // CONTINUE, then SET TRANSACT-EOF TO TRUE
                wsMessage = Text.move("You are at the top of the page...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup transaction...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            }
        }

        // ------------------------------------------------------------ READNEXT-TRANSACT-FILE, COTRN00C.cbl:624-652
        void readnextTransactFile() {
            // EXEC CICS READNEXT DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      RESP RESP2
            read("READNEXT", true);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.ENDFILE) {
                wsTransactEof = "Y";
                wsMessage = Text.move("You have reached the bottom of the page...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup transaction...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            }
        }

        // ------------------------------------------------------------ READPREV-TRANSACT-FILE, COTRN00C.cbl:657-686
        void readprevTransactFile() {
            // EXEC CICS READPREV DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      RESP RESP2
            read("READPREV", false);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.ENDFILE) {
                wsTransactEof = "Y";
                wsMessage = Text.move("You have reached the top of the page...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup transaction...", 80);
                cotrn0a.setLength("TRNIDIN", -1);
                sendTrnlstScreen();
            }
        }

        /**
         * A read of the browse. A forced NORMAL is performed: the record is read and the browse moves (decision PC1); any
         * other forced answer is not. A read without a browse (STARTBR failed, or after ENDBR) answers INVREQ, as CICS
         * answers a READNEXT outside a browse. A read that brings no record leaves TRAN-RECORD as it was; the key a forced
         * answer states it returned ({@code detail.TRAN-ID}) is the RIDFLD the command gives back.
         */
        private void read(String command, boolean next) {
            Optional<Responses.Forced> forced = task.responses().at(command, WS_TRANSACT_FILE);
            Integer forcedResp = forced.map(Cics::resp).orElse(null);
            if (forcedResp == null || forcedResp == Dfhresp.NORMAL) {
                FileResult<Transaction> r = browse == null ? FileResult.none(FileCondition.INVALID_REQUEST)
                        : next ? browse.next() : browse.previous();
                r.record().ifPresent(this::intoTranRecord);
                wsRespCd = forcedResp != null ? forcedResp : Cics.resp(r.condition());
                String ridfld = forced.map(f -> f.detail().get("TRAN-ID")).orElse(null);
                if (ridfld != null) {
                    tranId = Text.move(ridfld, 16);
                }
            } else {
                wsRespCd = forcedResp;
            }
            wsReasCd = Cics.resp2(forced);
        }

        private void intoTranRecord(Transaction t) {
            tranId = Text.move(t.transactionId(), 16);
            tranDesc = Text.move(t.description(), 100);
            tranAmt = t.amount();
            tranOrigTs = Text.move(t.originTimestamp(), 26);
        }

        // ------------------------------------------------------------ ENDBR-TRANSACT-FILE, COTRN00C.cbl:691-695
        void endbrTransactFile() {
            // EXEC CICS ENDBR DATASET(WS-TRANSACT-FILE), without RESP. With no browse open (a STARTBR that failed) CICS
            // would raise INVREQ; nothing is done, as decided for COCRDLIC (decision LC3).
            if (browse != null) {
                browse.close();
                browse = null;
            }
        }

        /** {@code DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD}, both PIC S9(09) COMP (COTRN00C.cbl:50-51). */
        private void displayRespReas() {
            Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                    "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        /** {@code IS NUMERIC} on a PIC X field: every character a digit. */
        private static boolean isNumeric(String field) {
            return !field.isEmpty() && field.chars().allMatch(c -> c >= '0' && c <= '9');
        }

        private static String sel(int i) {
            return String.format("SEL%04d", i);
        }

        private static String trnid(int i) {
            return String.format("TRNID%02d", i);
        }

        private static String tdate(int i) {
            return String.format("TDATE%02d", i);
        }

        private static String tdesc(int i) {
            return String.format("TDESC%02d", i);
        }

        private static String tamt(int i) {
            return String.format("TAMT%03d", i);
        }
    }
}
