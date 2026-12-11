package org.carddemo.transactions.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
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
 * COTRN01C, the "view a transaction" screen of CardDemo ({@code legacy/app/cbl/COTRN01C.cbl}), transaction CT01, map
 * COTRN1A of map set COTRN01. One task of the pseudo-conversation: paragraphs and working-storage names are those of
 * the source.
 */
public final class Cotrn01c implements OnlineProgram {

    /**
     * CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CT01-INFO
     * ({@code COTRN01C.cbl:52-61}).
     */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CT01-TRNID-FIRST", 16),                // COTRN01C.cbl:54
            Commarea.Field.alphanumeric("CDEMO-CT01-TRNID-LAST", 16),                 // :55
            Commarea.Field.of("CDEMO-CT01-PAGE-NUM", "9(08)", Usage.DISPLAY),         // :56
            Commarea.Field.alphanumeric("CDEMO-CT01-NEXT-PAGE-FLG", 1).withValue("N"), // :57
            Commarea.Field.alphanumeric("CDEMO-CT01-TRN-SEL-FLG", 1),                 // :60
            Commarea.Field.alphanumeric("CDEMO-CT01-TRN-SELECTED", 16));              // :61

    static final String CDEMO_CT01_TRN_SELECTED = "CDEMO-CT01-TRN-SELECTED";

    @Override
    public String name() {
        return "COTRN01C";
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

    /** The working storage of one task (COTRN01C.cbl:33-73) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COTRN01C.cbl:35-50
        static final String WS_PGMNAME = "COTRN01C";
        static final String WS_TRANID = "CT01";
        static final String WS_TRANSACT_FILE = "TRANSACT";
        /** WS-TRAN-AMT PIC +99999999.99 (COTRN01C.cbl:49): eight integer digits where TRAN-AMT has nine. */
        static final String WS_TRAN_AMT_PICTURE = "+99999999.99";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        String wsUsrModified = "N";
        String wsTranAmt = Text.lowValues(WS_TRAN_AMT_PICTURE.length());

        final Commarea carddemoCommarea = COMMAREA.newArea();                                 // COPY COCOM01Y + CT01
        final SymbolicMap cotrn1a = SymbolicMap.of("COTRN1A");                               // COPY COTRN01
        final WsDateTime wsDateTime = new WsDateTime();                                      // COPY CSDAT01Y
        // COPY CVTRA05Y: working storage without VALUE. TRAN-ID is moved from the screen before the READ; the READ ...
        // INTO(TRAN-RECORD) fills the rest on NORMAL only, and the rest is used on NORMAL only.
        String tranId = Text.lowValues(16);
        Transaction tranRecord;

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();
        private KeyedFile<String, Transaction> transact;

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        KeyedFile<String, Transaction> transact() {
            if (transact == null) {
                transact = TransactionFiles.transact(task.database(), TransactionFiles.TRANSACT, task.files());
            }
            return transact;
        }

        // ------------------------------------------------------------ MAIN-PARA, COTRN01C.cbl:86-139
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsUsrModified = "N";                                    // SET USR-MODIFIED-NO TO TRUE

            wsMessage = Text.spaces(80);                           // MOVE SPACES TO WS-MESSAGE
            cotrn1a.move("ERRMSG", "");                             //                ERRMSGO OF COTRN1AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cotrn1a.lowValues();                            // MOVE LOW-VALUES TO COTRN1AO
                    cotrn1a.setLength("TRNIDIN", -1);               // MOVE -1 TO TRNIDINL OF COTRN1AI
                    if (!empty(carddemoCommarea.get(CDEMO_CT01_TRN_SELECTED))) {   // NOT = SPACES AND LOW-VALUES
                        cotrn1a.move("TRNIDIN", carddemoCommarea.get(CDEMO_CT01_TRN_SELECTED));
                        processEnterKey();
                    }
                    sendTrnviewScreen();
                } else {
                    receiveTrnviewScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM))) {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COMEN01C");
                            } else {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM,
                                        carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM));
                            }
                            returnToPrevScreen();
                        }
                        case "PF4" -> clearCurrentScreen();
                        case "PF5" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COTRN00C");
                            returnToPrevScreen();
                        }
                        default -> {
                            wsErrFlg = "Y";
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendTrnviewScreen();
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

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COTRN01C.cbl:144-192
        void processEnterKey() {
            if (empty(cotrn1a.get("TRNIDIN"))) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Tran ID can NOT be empty...", 80);
                cotrn1a.setLength("TRNIDIN", -1);
                sendTrnviewScreen();
            } else {
                cotrn1a.setLength("TRNIDIN", -1);                   // WHEN OTHER: MOVE -1 TO TRNIDINL, CONTINUE
            }

            if (!errFlgOn()) {
                for (String field : DETAIL_FIELDS) {                // MOVE SPACES TO TRNIDI ... MZIPI OF COTRN1AI
                    cotrn1a.move(field, "");
                }
                tranId = Text.move(cotrn1a.get("TRNIDIN"), 16);     // MOVE TRNIDINI OF COTRN1AI TO TRAN-ID
                readTransactFile();
            }

            if (!errFlgOn()) {
                wsTranAmt = tranAmtToWsTranAmt();                   // MOVE TRAN-AMT TO WS-TRAN-AMT
                cotrn1a.move("TRNID", tranRecord.transactionId());
                cotrn1a.move("CARDNUM", tranRecord.cardNumber());
                cotrn1a.move("TTYPCD", tranRecord.typeCode());
                cotrn1a.move("TCATCD", displayDigits(tranRecord.categoryCode(), 4));
                cotrn1a.move("TRNSRC", tranRecord.source());
                cotrn1a.move("TRNAMT", wsTranAmt);
                cotrn1a.move("TDESC", tranRecord.description());
                cotrn1a.move("TORIGDT", tranRecord.originTimestamp());
                cotrn1a.move("TPROCDT", tranRecord.processingTimestamp());
                cotrn1a.move("MID", displayDigits(tranRecord.merchantId(), 9));
                cotrn1a.move("MNAME", tranRecord.merchantName());
                cotrn1a.move("MCITY", tranRecord.merchantCity());
                cotrn1a.move("MZIP", tranRecord.merchantZip());
                sendTrnviewScreen();
            }
        }

        /**
         * MOVE TRAN-AMT (S9(09)V99) TO WS-TRAN-AMT (+99999999.99): the ninth integer digit is lost (COTRN01C.cbl:49,177).
         * The only record whose TRAN-AMT is LOW-VALUES (NULL, decision D15) also has a LOW-VALUES TRAN-ID, which
         * PROCESS-ENTER-KEY refuses before any READ; it is moved as the digits X'00' stand for, zero (see the pull
         * request: not verified by execution).
         */
        private String tranAmtToWsTranAmt() {
            BigDecimal amount = tranRecord.amount() == null ? BigDecimal.ZERO.setScale(2) : tranRecord.amount();
            return NumericEdit.format(amount, WS_TRAN_AMT_PICTURE);
        }

        /**
         * An unsigned DISPLAY number moved to a PIC X field of the map: an alphanumeric MOVE of its digits; LOW-VALUES
         * when the record holds LOW-VALUES there (NULL, decision D15).
         */
        private static String displayDigits(Number value, int digits) {
            return value == null ? Text.lowValues(digits) : String.format("%0" + digits + "d", value.longValue());
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COTRN01C.cbl:197-208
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

        // ------------------------------------------------------------ SEND-TRNVIEW-SCREEN, COTRN01C.cbl:213-225
        void sendTrnviewScreen() {
            populateHeaderInfo();
            cotrn1a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COTRN1AO
            // EXEC CICS SEND MAP('COTRN1A') MAPSET('COTRN01') FROM(COTRN1AO) ERASE CURSOR
            sends.add(cotrn1a.send("ERASE", "CURSOR"));
        }

        // ------------------------------------------------------------ RECEIVE-TRNVIEW-SCREEN, COTRN01C.cbl:230-238
        void receiveTrnviewScreen() {
            // EXEC CICS RECEIVE MAP('COTRN1A') MAPSET('COTRN01') INTO(COTRN1AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COTRN1A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cotrn1a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map
                wsRespCd = Cics.resp(forced.get());
            }
            // what a test states the area holds after the command, whatever its answer (as in COMEN01C)
            cotrn1a.setInput(Cics.area(forced, "COTRN1AI"));
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COTRN01C.cbl:111-133)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COTRN01C.cbl:243-262
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cotrn1a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cotrn1a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cotrn1a.move("TRNNAME", WS_TRANID);
            cotrn1a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cotrn1a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cotrn1a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ READ-TRANSACT-FILE, COTRN01C.cbl:267-296
        void readTransactFile() {
            // EXEC CICS READ DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      UPDATE RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_TRANSACT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<Transaction> r = transact().readForUpdate(tranId);
                r.record().ifPresent(rec -> tranRecord = rec);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Transaction ID NOT found...", 80);
                cotrn1a.setLength("TRNIDIN", -1);
                sendTrnviewScreen();
            } else {
                // DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD, both PIC S9(09) COMP (COTRN01C.cbl:43-44)
                Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                        "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Transaction...", 80);
                cotrn1a.setLength("TRNIDIN", -1);
                sendTrnviewScreen();
            }
        }

        // ------------------------------------------------------------ CLEAR-CURRENT-SCREEN, COTRN01C.cbl:301-304
        void clearCurrentScreen() {
            initializeAllFields();
            sendTrnviewScreen();
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, COTRN01C.cbl:309-325
        void initializeAllFields() {
            cotrn1a.setLength("TRNIDIN", -1);
            cotrn1a.move("TRNIDIN", "");                            // MOVE SPACES TO TRNIDINI ... MZIPI, WS-MESSAGE
            for (String field : DETAIL_FIELDS) {
                cotrn1a.move(field, "");
            }
            wsMessage = Text.spaces(80);
        }
    }

    /** The fields of the transaction shown, in the order the source clears them (COTRN01C.cbl:159-171, 311-324). */
    private static final List<String> DETAIL_FIELDS = List.of("TRNID", "CARDNUM", "TTYPCD", "TCATCD", "TRNSRC", "TRNAMT",
            "TDESC", "TORIGDT", "TPROCDT", "MID", "MNAME", "MCITY", "MZIP");
}
