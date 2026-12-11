package org.carddemo.transactions.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.AccountBalancePostings;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.file.table.TableBrowse;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.CicsTime;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhbmsca;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.online.SymbolicMap;
import org.carddemo.sharedcore.online.WsDateTime;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * COBIL00C, the bill payment screen of CardDemo ({@code legacy/app/cbl/COBIL00C.cbl}), transaction CB00, map COBIL0A
 * of map set COBIL00: pays the whole current balance of an account, by writing a transaction to TRANSACT and
 * subtracting its amount from the balance of ACCTDAT. One task of the pseudo-conversation: paragraphs and
 * working-storage names are those of the source.
 *
 * <p>What the source does and this class keeps (each one stated by a scenario of {@code tests/scenarios/COBIL00C}):
 * <ul>
 *   <li>The error paragraphs SEND and set WS-ERR-FLG, but PROCESS-ENTER-KEY tests the flag only before the payment
 *       block ({@code :208}): a failed READ of CXACAIX or STARTBR of TRANSACT sends its error and the payment goes on
 *       ({@code :210-235}); a failed WRITE of TRANSACT still rewrites the account ({@code :233-235}).</li>
 *   <li>The SEND at {@code :242} follows the SEND of the paragraph that ran last: a success, or an error after the
 *       transaction, is sent twice.</li>
 *   <li>TRAN-AMT S9(09)V99 receives ACCT-CURR-BAL S9(10)V99 ({@code :224}): the tenth integer digit is lost, and the
 *       balance keeps it ({@code :234}).</li>
 *   <li>WS-TRAN-ID-NUM 9(16) + 1 has no ON SIZE ERROR ({@code :217}): 9999999999999999 becomes 0000000000000000.</li>
 *   <li>INITIALIZE TRAN-RECORD does not touch FILLER ({@code :218}): the transaction written carries the FILLER of the
 *       record READPREV read (decision TX1).</li>
 * </ul>
 */
public final class Cobil00c implements OnlineProgram {

    /**
     * CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CB00-INFO
     * ({@code COBIL00C.cbl:63-72}).
     */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CB00-TRNID-FIRST", 16),                // COBIL00C.cbl:65
            Commarea.Field.alphanumeric("CDEMO-CB00-TRNID-LAST", 16),                 // :66
            Commarea.Field.of("CDEMO-CB00-PAGE-NUM", "9(08)", Usage.DISPLAY),         // :67
            Commarea.Field.alphanumeric("CDEMO-CB00-NEXT-PAGE-FLG", 1).withValue("N"), // :68
            Commarea.Field.alphanumeric("CDEMO-CB00-TRN-SEL-FLG", 1),                 // :71
            Commarea.Field.alphanumeric("CDEMO-CB00-TRN-SELECTED", 16));              // :72

    static final String CDEMO_CB00_TRN_SELECTED = "CDEMO-CB00-TRN-SELECTED";

    /** ACCT-CURR-BAL PIC S9(10)V99 ({@code legacy/app/cpy/CVACT01Y.cpy:7}). */
    static final FieldType ACCT_CURR_BAL = FieldType.of("S9(10)V99", Usage.DISPLAY);
    /** TRAN-AMT PIC S9(09)V99 ({@code legacy/app/cpy/CVTRA05Y.cpy:10}). */
    static final FieldType TRAN_AMT = FieldType.of("S9(09)V99", Usage.DISPLAY);
    /** WS-TRAN-ID-NUM PIC 9(16) ({@code COBIL00C.cbl:57}). */
    static final FieldType WS_TRAN_ID_NUM = FieldType.of("9(16)", Usage.DISPLAY);
    static final CompilerProfile PROFILE = CompilerProfile.PROVISIONAL;

    @Override
    public String name() {
        return "COBIL00C";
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

    /** The working storage of one task (COBIL00C.cbl:34-85) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COBIL00C.cbl:36-61
        static final String WS_PGMNAME = "COBIL00C";
        static final String WS_TRANID = "CB00";
        static final String WS_TRANSACT_FILE = "TRANSACT";
        static final String WS_ACCTDAT_FILE = "ACCTDAT ";
        static final String WS_CXACAIX_FILE = "CXACAIX ";
        // WS-TRAN-AMT PIC +99999999.99 (:55) is declared and never used by the procedure division.
        /** WS-CURR-BAL PIC +9999999999.99 ({@code :56}). */
        static final String WS_CURR_BAL_PICTURE = "+9999999999.99";
        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        String wsUsrModified = "N";
        String wsConfPayFlg = "N";
        String wsCurrBal = Text.lowValues(WS_CURR_BAL_PICTURE.length());
        BigDecimal wsTranIdNum = BigDecimal.ZERO;                       // PIC 9(16) VALUE ZEROS
        long wsAbsTime;                                                 // PIC S9(15) COMP-3 VALUE 0
        String wsCurDateX10 = Text.spaces(10);
        String wsCurTimeX08 = Text.spaces(8);
        /**
         * WS-TIMESTAMP of CSDAT01Y as GET-CURRENT-TIMESTAMP leaves it: the reference-modified MOVEs of {@code :264-265}
         * write over the elementary items and the FILLERs between them, which {@link WsDateTime} does not model.
         */
        String wsTimestamp;

        final Commarea carddemoCommarea = COMMAREA.newArea();                // COPY COCOM01Y + CB00
        final SymbolicMap cobil0a = SymbolicMap.of("COBIL0A");              // COPY COBIL00
        final WsDateTime wsDateTime = new WsDateTime();                     // COPY CSDAT01Y

        // COPY CVACT01Y: ACCOUNT-RECORD, working storage without VALUE. ACCT-ID is moved from the screen before the
        // READ; the READ INTO fills the rest on NORMAL only. Before a READ that answered NORMAL, ACCT-CURR-BAL is made
        // of LOW-VALUES, read as zero (decision AV1, as COACTVWC holds it).
        String acctId = Text.lowValues(11);
        BigDecimal acctCurrBal = BigDecimal.ZERO.setScale(2);

        // COPY CVACT03Y: CARD-XREF-RECORD, working storage without VALUE (LOW-VALUES, decision RA3). XREF-ACCT-ID is
        // moved from the screen; the READ fills XREF-CARD-NUM on NORMAL (and DUPKEY: CICS gives the first record).
        String xrefAcctId = Text.lowValues(11);
        String xrefCardNum = Text.lowValues(16);

        // COPY CVTRA05Y: TRAN-RECORD, working storage without VALUE (LOW-VALUES, decision TL5). Only TRAN-ID and FILLER
        // survive to the WRITE: INITIALIZE (:218) resets every other field and the program moves each one.
        String tranId = Text.lowValues(16);
        String tranFiller = Text.lowValues(Transaction.FILLER_LENGTH);
        Transaction tranRecord;

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();
        /** The browse STARTBR opened, until ENDBR; null when none is open (a STARTBR that failed opens none). */
        private Browse<Transaction> browse;
        private KeyedFile<String, Transaction> transact;

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        boolean confPayYes() {
            return wsConfPayFlg.equals("Y");
        }

        KeyedFile<String, Transaction> transact() {
            if (transact == null) {
                transact = TransactionFiles.transact(task.database(), TransactionFiles.TRANSACT, task.files());
            }
            return transact;
        }

        // ------------------------------------------------------------ MAIN-PARA, COBIL00C.cbl:99-149
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsUsrModified = "N";                                    // SET USR-MODIFIED-NO TO TRUE

            wsMessage = Text.spaces(80);                            // MOVE SPACES TO WS-MESSAGE
            cobil0a.move("ERRMSG", "");                             //                ERRMSGO OF COBIL0AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cobil0a.lowValues();                            // MOVE LOW-VALUES TO COBIL0AO
                    cobil0a.setLength("ACTIDIN", -1);               // MOVE -1 TO ACTIDINL OF COBIL0AI
                    if (!empty(carddemoCommarea.get(CDEMO_CB00_TRN_SELECTED))) {   // NOT = SPACES AND LOW-VALUES
                        // MOVE CDEMO-CB00-TRN-SELECTED (X(16)) TO ACTIDINI (X(11)): its first 11 characters
                        cobil0a.move("ACTIDIN", carddemoCommarea.get(CDEMO_CB00_TRN_SELECTED));
                        processEnterKey();
                    }
                    sendBillpayScreen();
                } else {
                    receiveBillpayScreen();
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
                        default -> {
                            wsErrFlg = "Y";
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendBillpayScreen();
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

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COBIL00C.cbl:154-244
        void processEnterKey() {
            wsConfPayFlg = "N";                                     // SET CONF-PAY-NO TO TRUE

            if (empty(cobil0a.get("ACTIDIN"))) {                    // WHEN ACTIDINI = SPACES OR LOW-VALUES
                wsErrFlg = "Y";
                wsMessage = Text.move("Acct ID can NOT be empty...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }                                                       // WHEN OTHER: CONTINUE

            if (!errFlgOn()) {
                acctId = Text.move(cobil0a.get("ACTIDIN"), 11);     // MOVE ACTIDINI TO ACCT-ID
                xrefAcctId = Text.move(cobil0a.get("ACTIDIN"), 11); //                     XREF-ACCT-ID

                String confirm = cobil0a.get("CONFIRM");            // EVALUATE CONFIRMI OF COBIL0AI
                switch (confirm) {
                    case "Y", "y" -> {
                        wsConfPayFlg = "Y";                         // SET CONF-PAY-YES TO TRUE
                        readAcctdatFile();
                    }
                    case "N", "n" -> {
                        clearCurrentScreen();
                        wsErrFlg = "Y";
                    }
                    default -> {
                        if (Text.isSpaces(confirm) || Text.isLowValues(confirm)) {     // WHEN SPACES, WHEN LOW-VALUES
                            readAcctdatFile();
                        } else {                                    // WHEN OTHER
                            wsErrFlg = "Y";
                            wsMessage = Text.move("Invalid value. Valid values are (Y/N)...", 80);
                            cobil0a.setLength("CONFIRM", -1);
                            sendBillpayScreen();
                        }
                    }
                }

                wsCurrBal = NumericEdit.format(acctCurrBal, WS_CURR_BAL_PICTURE);  // MOVE ACCT-CURR-BAL TO WS-CURR-BAL
                cobil0a.move("CURBAL", wsCurrBal);                  // MOVE WS-CURR-BAL TO CURBALI OF COBIL0AI
            }

            if (!errFlgOn()) {
                // IF ACCT-CURR-BAL <= ZEROS AND ACTIDINI NOT = SPACES AND LOW-VALUES
                if (acctCurrBal.signum() <= 0 && !empty(cobil0a.get("ACTIDIN"))) {
                    wsErrFlg = "Y";
                    wsMessage = Text.move("You have nothing to pay...", 80);
                    cobil0a.setLength("ACTIDIN", -1);
                    sendBillpayScreen();
                }
            }

            if (!errFlgOn()) {
                if (confPayYes()) {
                    readCxacaixFile();
                    tranId = Text.highValues(16);                   // MOVE HIGH-VALUES TO TRAN-ID
                    startbrTransactFile();
                    readprevTransactFile();
                    endbrTransactFile();
                    wsTranIdNum = tranIdAsNumber();                 // MOVE TRAN-ID TO WS-TRAN-ID-NUM
                    // ADD 1 TO WS-TRAN-ID-NUM, no ON SIZE ERROR: the high-order digit that does not fit is lost
                    wsTranIdNum = Store.move(wsTranIdNum.add(BigDecimal.ONE), WS_TRAN_ID_NUM, PROFILE);
                    // INITIALIZE TRAN-RECORD: every field but FILLER, which keeps what READPREV left (decision TX1)
                    tranId = String.format("%016d", wsTranIdNum.longValueExact());      // MOVE WS-TRAN-ID-NUM TO TRAN-ID
                    BigDecimal tranAmt = Store.move(acctCurrBal, TRAN_AMT, PROFILE);    // MOVE ACCT-CURR-BAL TO TRAN-AMT
                    getCurrentTimestamp();
                    tranRecord = new Transaction(
                            tranId,
                            "02",                                   // MOVE '02' TO TRAN-TYPE-CD
                            2,                                      // MOVE 2 TO TRAN-CAT-CD
                            Text.move("POS TERM", 10),              // TRAN-SOURCE
                            Text.move("BILL PAYMENT - ONLINE", 100),             // TRAN-DESC
                            tranAmt,
                            999999999L,                             // MOVE 999999999 TO TRAN-MERCHANT-ID
                            Text.move("BILL PAYMENT", 50),          // TRAN-MERCHANT-NAME
                            Text.move("N/A", 50),                   // TRAN-MERCHANT-CITY
                            Text.move("N/A", 10),                   // TRAN-MERCHANT-ZIP
                            xrefCardNum,                            // MOVE XREF-CARD-NUM TO TRAN-CARD-NUM
                            wsTimestamp,                            // MOVE WS-TIMESTAMP TO TRAN-ORIG-TS
                            wsTimestamp,                            //                      TRAN-PROC-TS
                            tranFiller);
                    writeTransactFile();
                    // COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT: no ROUNDED, no ON SIZE ERROR
                    acctCurrBal = Store.move(acctCurrBal.subtract(tranAmt), ACCT_CURR_BAL, PROFILE);
                    updateAcctdatFile(tranAmt);
                } else {
                    wsMessage = Text.move("Confirm to make a bill payment...", 80);
                    cobil0a.setLength("CONFIRM", -1);
                }

                sendBillpayScreen();
            }
        }

        /**
         * MOVE TRAN-ID (X(16)) TO WS-TRAN-ID-NUM (9(16)): the 16 digits of the key READPREV gave back, or the zeros
         * ENDFILE moved. A TRAN-ID that is not 16 digits (the HIGH-VALUES of {@code :212} left by a failed READPREV,
         * the LOW-VALUES record of decision D15 when it is the only record) is taken as zero: what GnuCOBOL 3.2 gives
         * for HIGH-VALUES, LOW-VALUES and {@code 00000000000000A1} (probe in the pull request; z/OS would raise a data
         * exception on the ADD; not verified by execution there).
         */
        private BigDecimal tranIdAsNumber() {
            return tranId.chars().allMatch(c -> c >= '0' && c <= '9') ? new BigDecimal(tranId) : BigDecimal.ZERO;
        }

        // ------------------------------------------------------------ GET-CURRENT-TIMESTAMP, COBIL00C.cbl:249-267
        void getCurrentTimestamp() {
            wsAbsTime = CicsTime.askTime(task.clock());             // EXEC CICS ASKTIME ABSTIME(WS-ABS-TIME)
            // EXEC CICS FORMATTIME ABSTIME YYYYMMDD(WS-CUR-DATE-X10) DATESEP('-') TIME(WS-CUR-TIME-X08) TIMESEP(':')
            CicsTime.FormatTime formatted = CicsTime.formatTime(wsAbsTime).dateSep('-').timeSep(':');
            wsCurDateX10 = Text.move(formatted.yyyymmdd(), 10);
            wsCurTimeX08 = Text.move(formatted.time(), 8);

            // INITIALIZE WS-TIMESTAMP: its numeric items to zero, its FILLERs ('-', ' ', ':', '.') as they are
            for (String item : List.of("WS-TIMESTAMP-DT-YYYY", "WS-TIMESTAMP-DT-MM", "WS-TIMESTAMP-DT-DD",
                    "WS-TIMESTAMP-TM-HH", "WS-TIMESTAMP-TM-MM", "WS-TIMESTAMP-TM-SS", "WS-TIMESTAMP-TM-MS6")) {
                wsDateTime.move(item, "0");
            }
            String ts = wsDateTime.get("WS-TIMESTAMP");
            ts = wsCurDateX10 + ts.substring(10);                   // MOVE WS-CUR-DATE-X10 TO WS-TIMESTAMP(01:10)
            ts = ts.substring(0, 11) + wsCurTimeX08 + ts.substring(19);  // MOVE WS-CUR-TIME-X08 TO WS-TIMESTAMP(12:08)
            ts = ts.substring(0, 20) + "000000";                    // MOVE ZEROS TO WS-TIMESTAMP-TM-MS6
            wsTimestamp = ts;
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COBIL00C.cbl:273-284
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

        // ------------------------------------------------------------ SEND-BILLPAY-SCREEN, COBIL00C.cbl:289-301
        void sendBillpayScreen() {
            populateHeaderInfo();
            cobil0a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COBIL0AO
            // EXEC CICS SEND MAP('COBIL0A') MAPSET('COBIL00') FROM(COBIL0AO) ERASE CURSOR
            sends.add(cobil0a.send("ERASE", "CURSOR"));
        }

        // ------------------------------------------------------------ RECEIVE-BILLPAY-SCREEN, COBIL00C.cbl:306-314
        void receiveBillpayScreen() {
            // EXEC CICS RECEIVE MAP('COBIL0A') MAPSET('COBIL00') INTO(COBIL0AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COBIL0A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cobil0a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map
                wsRespCd = Cics.resp(forced.get());
            }
            // what a test states the area holds after the command, whatever its answer (as in COTRN01C)
            cobil0a.setInput(Cics.area(forced, "COBIL0AI"));
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COBIL00C.cbl:124-142)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COBIL00C.cbl:319-338
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cobil0a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cobil0a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cobil0a.move("TRNNAME", WS_TRANID);
            cobil0a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cobil0a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cobil0a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ READ-ACCTDAT-FILE, COBIL00C.cbl:343-372
        void readAcctdatFile() {
            // EXEC CICS READ DATASET(WS-ACCTDAT-FILE) INTO(ACCOUNT-RECORD) LENGTH(300) RIDFLD(ACCT-ID) KEYLENGTH(11)
            //      UPDATE RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            // ACCTDAT belongs to context accounts: read through its api (decision C3). The UPDATE is carried by the
            // posting of UPDATE-ACCTDAT-FILE, which reads for update and rewrites in the unit of work of the task (F14, A2).
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_ACCTDAT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<Account> r = accountKey(acctId)
                        .map(key -> Accounts.online(task.database(), task.files()).readByAccountId(key))
                        .orElseGet(() -> FileResult.none(notNumericKey(WS_ACCTDAT_FILE)));
                r.record().ifPresent(rec -> acctCurrBal = rec.currentBalance());
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Account ID NOT found...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Account...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }
        }

        // ------------------------------------------------------------ UPDATE-ACCTDAT-FILE, COBIL00C.cbl:377-403
        void updateAcctdatFile(BigDecimal tranAmt) {
            // EXEC CICS REWRITE DATASET(WS-ACCTDAT-FILE) FROM(ACCOUNT-RECORD) LENGTH(300) RESP RESP2. The record
            // rewritten differs from the one read only by ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT (:234): the posting
            // of accounts for COBIL00C (AccountBalancePostings.postPayment, decision F14).
            Optional<Responses.Forced> forced = task.responses().at("REWRITE", WS_ACCTDAT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileCondition c = accountKey(acctId)
                        .map(key -> AccountBalancePostings.online(task.database(), task.files()).postPayment(key, tranAmt))
                        .orElseGet(() -> notNumericKey(WS_ACCTDAT_FILE));
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Account ID NOT found...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Update Account...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }
        }

        // ------------------------------------------------------------ READ-CXACAIX-FILE, COBIL00C.cbl:408-436
        void readCxacaixFile() {
            // EXEC CICS READ DATASET(WS-CXACAIX-FILE) INTO(CARD-XREF-RECORD) LENGTH(50) RIDFLD(XREF-ACCT-ID)
            //      KEYLENGTH(11) RESP RESP2: the path CXACAIX of the cross-reference of context cards, through its api
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CXACAIX_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<CardCrossReference> r = accountKey(xrefAcctId)
                        .map(key -> CardCrossReferences.online(task.database(), task.files()).readFirstByAccountId(key))
                        .orElseGet(() -> FileResult.none(notNumericKey(WS_CXACAIX_FILE)));
                // NORMAL, or DUPKEY with the first record of the account (decision S11): INTO is filled either way
                r.record().ifPresent(rec -> xrefCardNum = Text.move(rec.cardNumber(), 16));
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Account ID NOT found...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup XREF AIX file...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }
        }

        /**
         * ACCT-ID and XREF-ACCT-ID are PIC 9(11) and receive ACTIDINI, PIC X(11), with no NUMERIC test before
         * ({@code :170-171}): the key is the 11 characters typed. The files hold 11 digits in that key (a numeric column),
         * so a key that is not 11 digits matches no record: the READ answers NOTFND, or NOTOPEN while the batch window
         * has closed the file (decision S5). Empty when the key is not 11 digits.
         */
        private static Optional<Long> accountKey(String key) {
            return key.length() == 11 && key.chars().allMatch(c -> c >= '0' && c <= '9')
                    ? Optional.of(Long.parseLong(key)) : Optional.empty();
        }

        /** What a READ answers for a key that is not 11 digits (see {@link #accountKey}). */
        private FileCondition notNumericKey(String fileName) {
            return task.files().isOpenForOnline(fileName.strip()) ? FileCondition.NOT_FOUND : FileCondition.NOT_OPEN;
        }

        // ------------------------------------------------------------ STARTBR-TRANSACT-FILE, COBIL00C.cbl:441-467
        void startbrTransactFile() {
            // EXEC CICS STARTBR DATASET(WS-TRANSACT-FILE) RIDFLD(TRAN-ID) KEYLENGTH(16) RESP RESP2, without GTEQ or
            // EQUAL: GTEQ, the default of STARTBR on a KSDS (decision M17); TRAN-ID is HIGH-VALUES, so the browse is
            // positioned at the end of the file, for READPREV (decisions KG1, KG3)
            Optional<Responses.Forced> forced = task.responses().at("STARTBR", WS_TRANSACT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                Browse<Transaction> b = transact().startBrowse(tranId, StartMode.GREATER_OR_EQUAL);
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
                wsErrFlg = "Y";
                wsMessage = Text.move("Transaction ID NOT found...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Transaction...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }
        }

        // ------------------------------------------------------------ READPREV-TRANSACT-FILE, COBIL00C.cbl:472-496
        void readprevTransactFile() {
            // EXEC CICS READPREV DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      RESP RESP2. A forced NORMAL is performed (decision PC1); a read without a browse (STARTBR failed)
            // answers INVREQ, as CICS answers a READPREV outside a browse; a read that brings no record leaves TRAN-RECORD
            // as it was; the key a forced answer states it returned (detail.TRAN-ID) is the RIDFLD the command gives back.
            Optional<Responses.Forced> forced = task.responses().at("READPREV", WS_TRANSACT_FILE);
            Integer forcedResp = forced.map(Cics::resp).orElse(null);
            if (forcedResp == null || forcedResp == Dfhresp.NORMAL) {
                FileResult<Transaction> r = browse == null ? FileResult.none(FileCondition.INVALID_REQUEST) : browse.previous();
                r.record().ifPresent(rec -> {
                    tranId = Text.move(rec.transactionId(), 16);
                    tranFiller = rec.filler();
                });
                wsRespCd = forcedResp != null ? forcedResp : Cics.resp(r.condition());
                String ridfld = forced.map(f -> f.detail().get("TRAN-ID")).orElse(null);
                if (ridfld != null) {
                    tranId = Text.move(ridfld, 16);
                }
            } else {
                wsRespCd = forcedResp;
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.ENDFILE) {
                tranId = "0".repeat(16);                            // MOVE ZEROS TO TRAN-ID
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Transaction...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }
        }

        // ------------------------------------------------------------ ENDBR-TRANSACT-FILE, COBIL00C.cbl:501-505
        void endbrTransactFile() {
            // EXEC CICS ENDBR DATASET(WS-TRANSACT-FILE), without RESP. With no browse open (a STARTBR that failed) CICS
            // would raise INVREQ; nothing is done, as decided for COCRDLIC (decision LC3) and done in COUSR00C
            task.responses().at("ENDBR", WS_TRANSACT_FILE);
            if (browse != null) {
                browse.close();
                browse = null;
            }
        }

        // ------------------------------------------------------------ WRITE-TRANSACT-FILE, COBIL00C.cbl:510-547
        void writeTransactFile() {
            // EXEC CICS WRITE DATASET(WS-TRANSACT-FILE) FROM(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      RESP RESP2
            Optional<Responses.Forced> forced = task.responses().at("WRITE", WS_TRANSACT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileCondition c = transact().write(tranRecord);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                initializeAllFields();
                wsMessage = Text.spaces(80);
                cobil0a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);   // MOVE DFHGREEN TO ERRMSGC
                // STRING 'Payment successful. ' ' Your Transaction ID is ' DELIMITED BY SIZE TRAN-ID DELIMITED BY SPACE
                //        '.' DELIMITED BY SIZE INTO WS-MESSAGE
                wsMessage = StringStatement.string()
                        .delimitedBySize("Payment successful. ", " Your Transaction ID is ")
                        .delimitedBySpace(tranId)
                        .delimitedBySize(".")
                        .into(wsMessage);
                sendBillpayScreen();
            } else if (wsRespCd == Dfhresp.DUPKEY || wsRespCd == Dfhresp.DUPREC) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Tran ID already exist...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Add Bill pay Transaction...", 80);
                cobil0a.setLength("ACTIDIN", -1);
                sendBillpayScreen();
            }
        }

        // ------------------------------------------------------------ CLEAR-CURRENT-SCREEN, COBIL00C.cbl:552-555
        void clearCurrentScreen() {
            initializeAllFields();
            sendBillpayScreen();
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, COBIL00C.cbl:560-566
        void initializeAllFields() {
            cobil0a.setLength("ACTIDIN", -1);
            cobil0a.move("ACTIDIN", "");                            // MOVE SPACES TO ACTIDINI, CURBALI, CONFIRMI,
            cobil0a.move("CURBAL", "");                             //                WS-MESSAGE
            cobil0a.move("CONFIRM", "");
            wsMessage = Text.spaces(80);
        }

        /** {@code DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD}, both PIC S9(09) COMP (COBIL00C.cbl:46-47). */
        private void displayRespReas() {
            Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                    "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
        }

        /** {@code field = SPACES OR LOW-VALUES}: a figurative constant compares with every character of the field. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }
    }
}
