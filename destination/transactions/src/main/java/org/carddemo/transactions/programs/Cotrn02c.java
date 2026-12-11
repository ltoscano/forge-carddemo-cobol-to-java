package org.carddemo.transactions.programs;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.NumericDisplay;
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
import org.carddemo.sharedcore.subprogram.Csutldtc;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * COTRN02C, the "add a transaction" screen of CardDemo ({@code legacy/app/cbl/COTRN02C.cbl}), transaction CT02, map
 * COTRN2A of map set COTRN02. One task of the pseudo-conversation: paragraphs and working-storage names are those of
 * the source, in its order.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>SEND-TRNADD-SCREEN ends with {@code EXEC CICS RETURN TRANSID COMMAREA} ({@code :530-534}): the first error
 *       found sends the screen and ends the task, so every later check, and the RETURN of MAIN-PARA, is skipped. The
 *       test {@code IF ERR-FLG-ON} at the top of VALIDATE-INPUT-DATA-FIELDS ({@code :237}) and {@code IF NOT ERR-FLG-ON}
 *       of COPY-LAST-TRAN-DATA ({@code :480}) can therefore never find the flag on; they are kept.</li>
 *   <li>A non-blank account id wins over the card number, which is then replaced by the card of the account
 *       ({@code :195-209}); on first entry CDEMO-CT02-TRN-SELECTED is taken as a card number ({@code :124-128}).</li>
 *   <li>All the "can NOT be empty" checks come before the numeric ones ({@code :251-337}); the two CSUTLDTC calls
 *       accept message 2513 whatever its severity ({@code :397-407}, {@code :417-427}).</li>
 *   <li>The new TRAN-ID is the last key of the file plus one ({@code :444-451}), in PIC 9(16) without ON SIZE ERROR:
 *       9999999999999999 plus one is 0000000000000000. INITIALIZE TRAN-RECORD leaves its FILLER as the last READPREV
 *       left it, and the WRITE stores it ({@code :450}, {@code :713-716}).</li>
 *   <li>PF5 copies the last transaction of the whole file, whatever its card ({@code :471-495}), cut to the widths of
 *       the map, then validates it as ENTER does: with Y in CONFIRM it is added at once.</li>
 * </ul>
 *
 * Copied and never used: CVACT01Y (ACCOUNT-RECORD; WS-ACCTDAT-FILE names it, no command reads it), XREF-CUST-ID of
 * CVACT03Y, WS-TRAN-AMT, WS-TRAN-DATE, CSMSG01Y but for CCDA-MSG-INVALID-KEY, DFHBMSCA but for DFHGREEN; CDEMO-CT02-INFO
 * but TRN-SELECTED travels untouched in the commarea.
 */
public final class Cotrn02c implements OnlineProgram {

    /**
     * CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CT02-INFO
     * ({@code COTRN02C.cbl:71-80}).
     */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT.with(
            Commarea.Field.alphanumeric("CDEMO-CT02-TRNID-FIRST", 16),                // COTRN02C.cbl:73
            Commarea.Field.alphanumeric("CDEMO-CT02-TRNID-LAST", 16),                 // :74
            Commarea.Field.of("CDEMO-CT02-PAGE-NUM", "9(08)", Usage.DISPLAY),         // :75
            Commarea.Field.alphanumeric("CDEMO-CT02-NEXT-PAGE-FLG", 1).withValue("N"), // :76
            Commarea.Field.alphanumeric("CDEMO-CT02-TRN-SEL-FLG", 1),                 // :79
            Commarea.Field.alphanumeric("CDEMO-CT02-TRN-SELECTED", 16));              // :80

    static final String CDEMO_CT02_TRN_SELECTED = "CDEMO-CT02-TRN-SELECTED";

    @Override
    public String name() {
        return "COTRN02C";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.mainPara();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } finally {
            run.endbrTransactFile();                                // a browse still open ends with the task
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (COTRN02C.cbl:33-93) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, COTRN02C.cbl:35-60
        static final String WS_PGMNAME = "COTRN02C";
        static final String WS_TRANID = "CT02";
        static final String WS_TRANSACT_FILE = "TRANSACT";
        static final String WS_CCXREF_FILE = "CCXREF";
        static final String WS_CXACAIX_FILE = "CXACAIX";
        static final String WS_DATE_FORMAT = "YYYY-MM-DD";
        /** WS-TRAN-AMT-E PIC +99999999.99 (COTRN02C.cbl:59): eight integer digits where TRAN-AMT has nine. */
        static final String WS_TRAN_AMT_E_PICTURE = "+99999999.99";
        static final FieldType WS_ACCT_ID_N = FieldType.of("9(11)", Usage.DISPLAY);
        static final FieldType WS_CARD_NUM_N = FieldType.of("9(16)", Usage.DISPLAY);
        static final FieldType WS_TRAN_ID_N = FieldType.of("9(16)", Usage.DISPLAY);
        static final FieldType WS_TRAN_AMT_N = FieldType.of("S9(9)V99", Usage.DISPLAY);

        String wsMessage = Text.spaces(80);
        String wsErrFlg = "N";
        int wsRespCd;
        int wsReasCd;
        String wsUsrModified = "N";
        BigDecimal wsAcctIdN = BigDecimal.ZERO;
        BigDecimal wsCardNumN = BigDecimal.ZERO;
        BigDecimal wsTranIdN = BigDecimal.ZERO;
        BigDecimal wsTranAmtN = BigDecimal.ZERO.setScale(2);
        String wsTranAmtE = NumericEdit.format(BigDecimal.ZERO.setScale(2), WS_TRAN_AMT_E_PICTURE);   // VALUE ZEROS

        // CSUTLDTC-PARM, COTRN02C.cbl:62-69 (no VALUE)
        String csutldtcDate = Text.lowValues(10);
        String csutldtcDateFormat = Text.lowValues(10);
        String csutldtcResult = Text.lowValues(80);

        final Commarea carddemoCommarea = COMMAREA.newArea();                                 // COPY COCOM01Y + CT02
        final SymbolicMap cotrn2a = SymbolicMap.of("COTRN2A");                               // COPY COTRN02
        final WsDateTime wsDateTime = new WsDateTime();                                      // COPY CSDAT01Y
        /** The subprogram CSUTLDTC, loaded once for the run unit of the task. */
        final Csutldtc csutldtc = new Csutldtc();

        // COPY CVTRA05Y: TRAN-RECORD, working storage without VALUE (LOW-VALUES, the model of the other translations).
        // READPREV INTO(TRAN-RECORD) fills it on a record read only; TRAN-ID is also the key of STARTBR and READPREV.
        String tranId = Text.lowValues(16);
        String tranTypeCd = Text.lowValues(2);
        /** TRAN-CAT-CD 9(04); null while it holds LOW-VALUES. */
        Integer tranCatCd;
        String tranSource = Text.lowValues(10);
        String tranDesc = Text.lowValues(100);
        /** TRAN-AMT S9(09)V99; null while it holds LOW-VALUES. */
        BigDecimal tranAmt;
        /** TRAN-MERCHANT-ID 9(09); null while it holds LOW-VALUES. */
        Long tranMerchantId;
        String tranMerchantName = Text.lowValues(50);
        String tranMerchantCity = Text.lowValues(50);
        String tranMerchantZip = Text.lowValues(10);
        String tranCardNum = Text.lowValues(16);
        String tranOrigTs = Text.lowValues(26);
        String tranProcTs = Text.lowValues(26);
        String tranFiller = Text.lowValues(Transaction.FILLER_LENGTH);

        // COPY CVACT03Y: CARD-XREF-RECORD, the two fields the program uses
        String xrefCardNum = Text.lowValues(16);
        long xrefAcctId;

        final Task task;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();
        private KeyedFile<String, Transaction> transact;
        private CardCrossReferences xrefs;
        /** The browse STARTBR opened, until ENDBR; null when none is open (a STARTBR that failed opens none). */
        private Browse<Transaction> browse;

        Run(Task task) {
            this.task = task;
        }

        boolean errFlgOn() {
            return wsErrFlg.equals("Y");
        }

        KeyedFile<String, Transaction> transact() {
            if (transact == null) {
                transact = TransactionFiles.transact(task.database(), WS_TRANSACT_FILE, task.files());
            }
            return transact;
        }

        CardCrossReferences xrefs() {
            if (xrefs == null) {
                xrefs = CardCrossReferences.online(task.database(), task.files());
            }
            return xrefs;
        }

        // ------------------------------------------------------------ MAIN-PARA, COTRN02C.cbl:107-159
        void mainPara() {
            wsErrFlg = "N";                                         // SET ERR-FLG-OFF TO TRUE
            wsUsrModified = "N";                                    // SET USR-MODIFIED-NO TO TRUE

            wsMessage = Text.spaces(80);                            // MOVE SPACES TO WS-MESSAGE
            cotrn2a.move("ERRMSG", "");                             //                ERRMSGO OF COTRN2AO

            if (task.commarea().isEmpty()) {                        // IF EIBCALEN = 0
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                    cotrn2a.lowValues();                            // MOVE LOW-VALUES TO COTRN2AO
                    cotrn2a.setLength("ACTIDIN", -1);               // MOVE -1 TO ACTIDINL OF COTRN2AI
                    if (!Text.isSpacesOrLowValues(carddemoCommarea.get(CDEMO_CT02_TRN_SELECTED))) {
                        cotrn2a.move("CARDNIN", carddemoCommarea.get(CDEMO_CT02_TRN_SELECTED));
                        processEnterKey();
                    }
                    sendTrnaddScreen();
                } else {
                    receiveTrnaddScreen();
                    switch (aid()) {
                        case "ENTER" -> processEnterKey();
                        case "PF3" -> {
                            if (Text.isSpacesOrLowValues(carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM))) {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COMEN01C");
                            } else {
                                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM,
                                        carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM));
                            }
                            returnToPrevScreen();
                        }
                        case "PF4" -> clearCurrentScreen();
                        case "PF5" -> copyLastTranData();
                        default -> {
                            wsErrFlg = "Y";
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendTrnaddScreen();
                        }
                    }
                }
            }

            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            returnTransid();
        }

        /** EIBAID; a task started without a key matches no WHEN but OTHER. */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        /** EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA): the task ends here. */
        private void returnTransid() {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, COTRN02C.cbl:164-188
        void processEnterKey() {
            validateInputKeyFields();
            validateInputDataFields();

            switch (cotrn2a.get("CONFIRM")) {                       // EVALUATE CONFIRMI OF COTRN2AI
                case "Y", "y" -> addTransaction();
                case "N", "n", " ", "\u0000" -> {                   // 'N', 'n', SPACES, LOW-VALUES
                    wsErrFlg = "Y";
                    wsMessage = Text.move("Confirm to add this transaction...", 80);
                    cotrn2a.setLength("CONFIRM", -1);
                    sendTrnaddScreen();
                }
                default -> {
                    wsErrFlg = "Y";
                    wsMessage = Text.move("Invalid value. Valid values are (Y/N)...", 80);
                    cotrn2a.setLength("CONFIRM", -1);
                    sendTrnaddScreen();
                }
            }
        }

        // ------------------------------------------------------------ VALIDATE-INPUT-KEY-FIELDS, COTRN02C.cbl:193-230
        void validateInputKeyFields() {
            if (!Text.isSpacesOrLowValues(cotrn2a.get("ACTIDIN"))) {          // NOT = SPACES AND LOW-VALUES
                if (!isNumeric(cotrn2a.get("ACTIDIN"))) {
                    wsErrFlg = "Y";
                    wsMessage = Text.move("Account ID must be Numeric...", 80);
                    cotrn2a.setLength("ACTIDIN", -1);
                    sendTrnaddScreen();
                }
                // COMPUTE WS-ACCT-ID-N = FUNCTION NUMVAL(ACTIDINI OF COTRN2AI)
                wsAcctIdN = Store.move(Functions.numval(cotrn2a.get("ACTIDIN")), WS_ACCT_ID_N, CompilerProfile.PROVISIONAL);
                xrefAcctId = wsAcctIdN.longValueExact();                      // MOVE WS-ACCT-ID-N TO XREF-ACCT-ID
                cotrn2a.move("ACTIDIN", NumericDisplay.unsigned(xrefAcctId, 11));   //          ACTIDINI OF COTRN2AI
                readCxacaixFile();
                cotrn2a.move("CARDNIN", xrefCardNum);                         // MOVE XREF-CARD-NUM TO CARDNINI
            } else if (!Text.isSpacesOrLowValues(cotrn2a.get("CARDNIN"))) {
                if (!isNumeric(cotrn2a.get("CARDNIN"))) {
                    wsErrFlg = "Y";
                    wsMessage = Text.move("Card Number must be Numeric...", 80);
                    cotrn2a.setLength("CARDNIN", -1);
                    sendTrnaddScreen();
                }
                // COMPUTE WS-CARD-NUM-N = FUNCTION NUMVAL(CARDNINI OF COTRN2AI)
                wsCardNumN = Store.move(Functions.numval(cotrn2a.get("CARDNIN")), WS_CARD_NUM_N, CompilerProfile.PROVISIONAL);
                // MOVE WS-CARD-NUM-N TO XREF-CARD-NUM, CARDNINI OF COTRN2AI: a 9(16) into two X(16), its 16 digits
                xrefCardNum = NumericDisplay.unsigned(wsCardNumN.longValueExact(), 16);
                cotrn2a.move("CARDNIN", xrefCardNum);
                readCcxrefFile();
                cotrn2a.move("ACTIDIN", NumericDisplay.unsigned(xrefAcctId, 11));   // MOVE XREF-ACCT-ID TO ACTIDINI
            } else {
                wsErrFlg = "Y";
                wsMessage = Text.move("Account or Card Number must be entered...", 80);
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            }
        }

        // ------------------------------------------------------------ VALIDATE-INPUT-DATA-FIELDS, COTRN02C.cbl:235-437
        void validateInputDataFields() {
            if (errFlgOn()) {                                       // never on here: every error ended the task
                for (String field : DATA_FIELDS) {
                    cotrn2a.move(field, "");
                }
            }

            if (empty("TTYPCD")) {
                dataFieldError("Type CD can NOT be empty...", "TTYPCD");
            } else if (empty("TCATCD")) {
                dataFieldError("Category CD can NOT be empty...", "TCATCD");
            } else if (empty("TRNSRC")) {
                dataFieldError("Source can NOT be empty...", "TRNSRC");
            } else if (empty("TDESC")) {
                dataFieldError("Description can NOT be empty...", "TDESC");
            } else if (empty("TRNAMT")) {
                dataFieldError("Amount can NOT be empty...", "TRNAMT");
            } else if (empty("TORIGDT")) {
                dataFieldError("Orig Date can NOT be empty...", "TORIGDT");
            } else if (empty("TPROCDT")) {
                dataFieldError("Proc Date can NOT be empty...", "TPROCDT");
            } else if (empty("MID")) {
                dataFieldError("Merchant ID can NOT be empty...", "MID");
            } else if (empty("MNAME")) {
                dataFieldError("Merchant Name can NOT be empty...", "MNAME");
            } else if (empty("MCITY")) {
                dataFieldError("Merchant City can NOT be empty...", "MCITY");
            } else if (empty("MZIP")) {
                dataFieldError("Merchant Zip can NOT be empty...", "MZIP");
            }

            if (!isNumeric(cotrn2a.get("TTYPCD"))) {
                dataFieldError("Type CD must be Numeric...", "TTYPCD");
            } else if (!isNumeric(cotrn2a.get("TCATCD"))) {
                dataFieldError("Category CD must be Numeric...", "TCATCD");
            }

            String trnamt = cotrn2a.get("TRNAMT");
            char sign = trnamt.charAt(0);
            if ((sign != '-' && sign != '+')                         // TRNAMTI(1:1) NOT EQUAL '-' AND '+'
                    || !isNumeric(trnamt.substring(1, 9))            // TRNAMTI(2:8) NOT NUMERIC
                    || trnamt.charAt(9) != '.'                       // TRNAMTI(10:1) NOT = '.'
                    || !isNumeric(trnamt.substring(10, 12))) {       // TRNAMTI(11:2) IS NOT NUMERIC
                dataFieldError("Amount should be in format -99999999.99", "TRNAMT");
            }

            if (!isDateShape(cotrn2a.get("TORIGDT"))) {
                dataFieldError("Orig Date should be in format YYYY-MM-DD", "TORIGDT");
            }

            if (!isDateShape(cotrn2a.get("TPROCDT"))) {
                dataFieldError("Proc Date should be in format YYYY-MM-DD", "TPROCDT");
            }

            // COMPUTE WS-TRAN-AMT-N = FUNCTION NUMVAL-C(TRNAMTI OF COTRN2AI)
            wsTranAmtN = Store.move(Functions.numvalC(cotrn2a.get("TRNAMT")), WS_TRAN_AMT_N, CompilerProfile.PROVISIONAL);
            wsTranAmtE = NumericEdit.format(wsTranAmtN, WS_TRAN_AMT_E_PICTURE);   // MOVE WS-TRAN-AMT-N TO WS-TRAN-AMT-E
            cotrn2a.move("TRNAMT", wsTranAmtE);                     // MOVE WS-TRAN-AMT-E TO TRNAMTI OF COTRN2AI

            csutldtcDate = Text.move(cotrn2a.get("TORIGDT"), 10);   // MOVE TORIGDTI OF COTRN2AI TO CSUTLDTC-DATE
            csutldtcDateFormat = Text.move(WS_DATE_FORMAT, 10);
            csutldtcResult = Text.spaces(80);
            callCsutldtc();
            if (!csutldtcResultSevCd().equals("0000")) {
                if (!csutldtcResultMsgNum().equals("2513")) {
                    wsMessage = Text.move("Orig Date - Not a valid date...", 80);
                    wsErrFlg = "Y";
                    cotrn2a.setLength("TORIGDT", -1);
                    sendTrnaddScreen();
                }
            }

            csutldtcDate = Text.move(cotrn2a.get("TPROCDT"), 10);   // MOVE TPROCDTI OF COTRN2AI TO CSUTLDTC-DATE
            csutldtcDateFormat = Text.move(WS_DATE_FORMAT, 10);
            csutldtcResult = Text.spaces(80);
            callCsutldtc();
            if (!csutldtcResultSevCd().equals("0000")) {
                if (!csutldtcResultMsgNum().equals("2513")) {
                    wsMessage = Text.move("Proc Date - Not a valid date...", 80);
                    wsErrFlg = "Y";
                    cotrn2a.setLength("TPROCDT", -1);
                    sendTrnaddScreen();
                }
            }

            if (!isNumeric(cotrn2a.get("MID"))) {
                dataFieldError("Merchant ID must be Numeric...", "MID");
            }
        }

        /** The four statements of each failed check: flag, message, cursor, SEND (which ends the task). */
        private void dataFieldError(String message, String field) {
            wsErrFlg = "Y";
            wsMessage = Text.move(message, 80);
            cotrn2a.setLength(field, -1);
            sendTrnaddScreen();
        }

        /** {@code <field>I OF COTRN2AI = SPACES OR LOW-VALUES}. */
        private boolean empty(String field) {
            return Text.isSpacesOrLowValues(cotrn2a.get(field));
        }

        /**
         * The shape the source asks of a date ({@code :354-358}, {@code :369-373}): (1:4) NUMERIC, (5:1) '-', (6:2)
         * NUMERIC, (8:1) '-', (9:2) NUMERIC.
         */
        private static boolean isDateShape(String d) {
            return isNumeric(d.substring(0, 4)) && d.charAt(4) == '-' && isNumeric(d.substring(5, 7))
                    && d.charAt(7) == '-' && isNumeric(d.substring(8, 10));
        }

        private String csutldtcResultSevCd() {
            return csutldtcResult.substring(0, 4);                  // CSUTLDTC-RESULT-SEV-CD, COTRN02C.cbl:66
        }

        private String csutldtcResultMsgNum() {
            return csutldtcResult.substring(15, 19);                // CSUTLDTC-RESULT-MSG-NUM, after FILLER X(11), :68
        }

        /**
         * CALL 'CSUTLDTC' USING CSUTLDTC-DATE CSUTLDTC-DATE-FORMAT CSUTLDTC-RESULT (COTRN02C.cbl:393-395, 413-415),
         * announced to the test hook as CALL CSUTLDTC before it takes effect (decision PC1), as CORPT00C does it
         * ({@code Corpt00c}). A forced answer of severity 0 ({@code 0000}) is performed; any other is not. Either way
         * the detail of a forced answer replaces what the program reads back: CSUTLDTC-RESULT-SEV-CD (else the forced
         * answer itself) and CSUTLDTC-RESULT-MSG-NUM.
         */
        private void callCsutldtc() {
            Optional<Responses.Forced> forced = task.responses().at("CALL", "CSUTLDTC");
            if (forced.isEmpty() || forced.get().response().strip().matches("0+")) {
                Map<String, String> using = new LinkedHashMap<>();
                using.put("LS-DATE", csutldtcDate);
                using.put("LS-DATE-FORMAT", csutldtcDateFormat);
                using.put("LS-RESULT", csutldtcResult);
                Task call = new Task(task.transactionId(), Optional.of(using), new Task.Called(), task.clock(), task.database(),
                        task.files(), task.unitOfWork(), task.responses(), Map.of());
                Map<String, String> back = csutldtc.handle(call).commarea();
                csutldtcDate = Text.move(back.getOrDefault("LS-DATE", csutldtcDate), 10);
                csutldtcDateFormat = Text.move(back.getOrDefault("LS-DATE-FORMAT", csutldtcDateFormat), 10);
                csutldtcResult = Text.move(back.getOrDefault("LS-RESULT", csutldtcResult), 80);
            }
            if (forced.isPresent()) {
                Map<String, String> detail = forced.get().detail();
                String sevCd = detail.getOrDefault("CSUTLDTC-RESULT-SEV-CD", forced.get().response().strip());
                String msgNum = detail.getOrDefault("CSUTLDTC-RESULT-MSG-NUM", csutldtcResultMsgNum());
                csutldtcResult = Text.move(sevCd, 4) + csutldtcResult.substring(4, 15) + Text.move(msgNum, 4)
                        + csutldtcResult.substring(19);
            }
        }

        // ------------------------------------------------------------ ADD-TRANSACTION, COTRN02C.cbl:442-466
        void addTransaction() {
            tranId = Text.highValues(16);                           // MOVE HIGH-VALUES TO TRAN-ID
            startbrTransactFile();
            readprevTransactFile();
            endbrTransactFile();
            wsTranIdN = tranIdAsNumber();                           // MOVE TRAN-ID TO WS-TRAN-ID-N
            // ADD 1 TO WS-TRAN-ID-N: no ON SIZE ERROR, the digit that does not fit is lost
            wsTranIdN = Store.move(wsTranIdN.add(BigDecimal.ONE), WS_TRAN_ID_N, CompilerProfile.PROVISIONAL);
            initializeTranRecord();                                 // INITIALIZE TRAN-RECORD
            tranId = NumericDisplay.unsigned(wsTranIdN.longValueExact(), 16);    // MOVE WS-TRAN-ID-N TO TRAN-ID
            tranTypeCd = Text.move(cotrn2a.get("TTYPCD"), 2);
            tranCatCd = Integer.valueOf(cotrn2a.get("TCATCD"));     // X(4) into 9(4): validated NUMERIC (:329)
            tranSource = Text.move(cotrn2a.get("TRNSRC"), 10);
            tranDesc = Text.move(cotrn2a.get("TDESC"), 100);
            // COMPUTE WS-TRAN-AMT-N = FUNCTION NUMVAL-C(TRNAMTI OF COTRN2AI)
            wsTranAmtN = Store.move(Functions.numvalC(cotrn2a.get("TRNAMT")), WS_TRAN_AMT_N, CompilerProfile.PROVISIONAL);
            tranAmt = wsTranAmtN;                                   // MOVE WS-TRAN-AMT-N TO TRAN-AMT, both S9(9)V99
            tranCardNum = Text.move(cotrn2a.get("CARDNIN"), 16);
            tranMerchantId = Long.valueOf(cotrn2a.get("MID"));      // X(9) into 9(9): validated NUMERIC (:430)
            tranMerchantName = Text.move(cotrn2a.get("MNAME"), 50);
            tranMerchantCity = Text.move(cotrn2a.get("MCITY"), 50);
            tranMerchantZip = Text.move(cotrn2a.get("MZIP"), 10);
            tranOrigTs = Text.move(cotrn2a.get("TORIGDT"), 26);
            tranProcTs = Text.move(cotrn2a.get("TPROCDT"), 26);
            writeTransactFile();
        }

        /**
         * MOVE TRAN-ID (X(16)) TO WS-TRAN-ID-N (9(16)): the characters of the key read last (or the zeros ENDFILE moved)
         * become the digits of the number. A key that is not 16 digits would make the ADD that follows act on invalid
         * zoned data (a data exception on z/OS); no key of the legacy data is such a key, and it is refused here.
         */
        private BigDecimal tranIdAsNumber() {
            if (!isNumeric(tranId)) {
                throw new IllegalStateException("TRAN-ID '" + tranId + "' is not numeric: ADD 1 TO WS-TRAN-ID-N on it is not modelled");
            }
            return new BigDecimal(tranId);
        }

        /** INITIALIZE TRAN-RECORD: alphanumeric fields to spaces, numeric fields to zero, FILLER left as it is. */
        private void initializeTranRecord() {
            tranId = Text.spaces(16);
            tranTypeCd = Text.spaces(2);
            tranCatCd = 0;
            tranSource = Text.spaces(10);
            tranDesc = Text.spaces(100);
            tranAmt = BigDecimal.ZERO.setScale(2);
            tranMerchantId = 0L;
            tranMerchantName = Text.spaces(50);
            tranMerchantCity = Text.spaces(50);
            tranMerchantZip = Text.spaces(10);
            tranCardNum = Text.spaces(16);
            tranOrigTs = Text.spaces(26);
            tranProcTs = Text.spaces(26);
        }

        // ------------------------------------------------------------ COPY-LAST-TRAN-DATA, COTRN02C.cbl:471-495
        void copyLastTranData() {
            validateInputKeyFields();

            tranId = Text.highValues(16);                           // MOVE HIGH-VALUES TO TRAN-ID
            startbrTransactFile();
            readprevTransactFile();
            endbrTransactFile();

            if (!errFlgOn()) {
                wsTranAmtE = tranAmtToWsTranAmtE();                 // MOVE TRAN-AMT TO WS-TRAN-AMT-E
                cotrn2a.move("TTYPCD", tranTypeCd);
                cotrn2a.move("TCATCD", displayDigits(tranCatCd, 4));
                cotrn2a.move("TRNSRC", tranSource);
                cotrn2a.move("TRNAMT", wsTranAmtE);
                cotrn2a.move("TDESC", tranDesc);
                cotrn2a.move("TORIGDT", tranOrigTs);
                cotrn2a.move("TPROCDT", tranProcTs);
                cotrn2a.move("MID", displayDigits(tranMerchantId, 9));
                cotrn2a.move("MNAME", tranMerchantName);
                cotrn2a.move("MCITY", tranMerchantCity);
                cotrn2a.move("MZIP", tranMerchantZip);
            }

            processEnterKey();
        }

        /**
         * MOVE TRAN-AMT (S9(09)V99) TO WS-TRAN-AMT-E (+99999999.99): the ninth integer digit is lost (COTRN02C.cbl:59,
         * 481). TRAN-AMT holds LOW-VALUES only for the record of decision D15 (whose TRAN-ID is LOW-VALUES too, so never
         * the last of the file) or before any record was read (READPREV ENDFILE on an empty file); it is moved as the
         * digits X'00' stand for, zero, as COTRN01C does (not verified by execution).
         */
        private String tranAmtToWsTranAmtE() {
            BigDecimal amount = tranAmt == null ? BigDecimal.ZERO.setScale(2) : tranAmt;
            return NumericEdit.format(amount, WS_TRAN_AMT_E_PICTURE);
        }

        /**
         * An unsigned DISPLAY number moved to a PIC X field of the map: an alphanumeric MOVE of its digits; LOW-VALUES
         * when the record holds LOW-VALUES there (NULL, decision D15).
         */
        private static String displayDigits(Number value, int digits) {
            return value == null ? Text.lowValues(digits) : NumericDisplay.unsigned(value.longValue(), digits);
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, COTRN02C.cbl:500-511
        void returnToPrevScreen() {
            if (Text.isSpacesOrLowValues(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM))) {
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

        // ------------------------------------------------------------ SEND-TRNADD-SCREEN, COTRN02C.cbl:516-534
        void sendTrnaddScreen() {
            populateHeaderInfo();
            cotrn2a.move("ERRMSG", wsMessage);                      // MOVE WS-MESSAGE TO ERRMSGO OF COTRN2AO
            // EXEC CICS SEND MAP('COTRN2A') MAPSET('COTRN02') FROM(COTRN2AO) ERASE CURSOR
            sends.add(cotrn2a.send("ERASE", "CURSOR"));
            // EXEC CICS RETURN TRANSID (WS-TRANID) COMMAREA (CARDDEMO-COMMAREA)
            returnTransid();
        }

        // ------------------------------------------------------------ RECEIVE-TRNADD-SCREEN, COTRN02C.cbl:539-547
        void receiveTrnaddScreen() {
            // EXEC CICS RECEIVE MAP('COTRN2A') MAPSET('COTRN02') INTO(COTRN2AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", "COTRN2A");
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                cotrn2a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map
                wsRespCd = Cics.resp(forced.get());
            }
            // what a test states the area holds after the command, whatever its answer (as in COTRN01C)
            cotrn2a.setInput(Cics.area(forced, "COTRN2AI"));
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (COTRN02C.cbl:132-152)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, COTRN02C.cbl:552-571
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());              // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            cotrn2a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cotrn2a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cotrn2a.move("TRNNAME", WS_TRANID);
            cotrn2a.move("PGMNAME", WS_PGMNAME);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cotrn2a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cotrn2a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ READ-CXACAIX-FILE, COTRN02C.cbl:576-604
        void readCxacaixFile() {
            // EXEC CICS READ DATASET(WS-CXACAIX-FILE) INTO(CARD-XREF-RECORD) LENGTH(50) RIDFLD(XREF-ACCT-ID) KEYLENGTH(11)
            //      RESP(WS-RESP-CD) RESP2(WS-REAS-CD): the path CXACAIX, non-unique; DUPKEY when the account has more
            //      cards, which the source does not name and so reports as WHEN OTHER
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CXACAIX_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<CardCrossReference> r = xrefs().readFirstByAccountId(xrefAcctId);
                r.record().ifPresent(this::intoCardXrefRecord);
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
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Acct in XREF AIX file...", 80);
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            }
        }

        // ------------------------------------------------------------ READ-CCXREF-FILE, COTRN02C.cbl:609-637
        void readCcxrefFile() {
            // EXEC CICS READ DATASET(WS-CCXREF-FILE) INTO(CARD-XREF-RECORD) LENGTH(50) RIDFLD(XREF-CARD-NUM) KEYLENGTH(16)
            //      RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CCXREF_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileResult<CardCrossReference> r = xrefs().readByCardNumber(xrefCardNum);
                r.record().ifPresent(this::intoCardXrefRecord);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Card Number NOT found...", 80);
                cotrn2a.setLength("CARDNIN", -1);
                sendTrnaddScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Card # in XREF file...", 80);
                cotrn2a.setLength("CARDNIN", -1);
                sendTrnaddScreen();
            }
        }

        private void intoCardXrefRecord(CardCrossReference x) {
            xrefCardNum = Text.move(x.cardNumber(), 16);
            xrefAcctId = x.accountId();
        }

        // ------------------------------------------------------------ STARTBR-TRANSACT-FILE, COTRN02C.cbl:642-668
        void startbrTransactFile() {
            // EXEC CICS STARTBR DATASET(WS-TRANSACT-FILE) RIDFLD(TRAN-ID) KEYLENGTH(16) RESP RESP2, without GTEQ or
            // EQUAL: GTEQ, the default of STARTBR; TRAN-ID is HIGH-VALUES, which positions at the end (decision KG1)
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
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to lookup Transaction...", 80);
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            }
        }

        // ------------------------------------------------------------ READPREV-TRANSACT-FILE, COTRN02C.cbl:673-697
        void readprevTransactFile() {
            // EXEC CICS READPREV DATASET(WS-TRANSACT-FILE) INTO(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      RESP RESP2. A forced NORMAL is performed: the record is read and the browse moves (decision PC1); any
            //      other forced answer is not. A read that brings no record leaves TRAN-RECORD as it was; the key a
            //      forced answer states it returned is the RIDFLD the command gives back.
            Optional<Responses.Forced> forced = task.responses().at("READPREV", WS_TRANSACT_FILE);
            Integer forcedResp = forced.map(Cics::resp).orElse(null);
            if (forcedResp == null || forcedResp == Dfhresp.NORMAL) {
                FileResult<Transaction> r = browse == null ? FileResult.none(FileCondition.INVALID_REQUEST) : browse.previous();
                r.record().ifPresent(this::intoTranRecord);
                wsRespCd = forcedResp != null ? forcedResp : Cics.resp(r.condition());
                String ridfld = forced.map(f -> f.detail().getOrDefault("TRAN-ID", f.detail().get("key"))).orElse(null);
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
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            }
        }

        /** READPREV ... INTO(TRAN-RECORD): the whole record, FILLER included. */
        private void intoTranRecord(Transaction t) {
            tranId = Text.move(t.transactionId(), 16);
            tranTypeCd = Text.move(t.typeCode(), 2);
            tranCatCd = t.categoryCode();
            tranSource = Text.move(t.source(), 10);
            tranDesc = Text.move(t.description(), 100);
            tranAmt = t.amount();
            tranMerchantId = t.merchantId();
            tranMerchantName = Text.move(t.merchantName(), 50);
            tranMerchantCity = Text.move(t.merchantCity(), 50);
            tranMerchantZip = Text.move(t.merchantZip(), 10);
            tranCardNum = Text.move(t.cardNumber(), 16);
            tranOrigTs = Text.move(t.originTimestamp(), 26);
            tranProcTs = Text.move(t.processingTimestamp(), 26);
            tranFiller = t.filler();
        }

        // ------------------------------------------------------------ ENDBR-TRANSACT-FILE, COTRN02C.cbl:702-706
        void endbrTransactFile() {
            // EXEC CICS ENDBR DATASET(WS-TRANSACT-FILE), without RESP. With no browse open (a STARTBR that failed) CICS
            // would raise INVREQ; nothing is done, as decided for COCRDLIC (decision LC3).
            if (browse != null) {
                browse.close();
                browse = null;
            }
        }

        // ------------------------------------------------------------ WRITE-TRANSACT-FILE, COTRN02C.cbl:711-749
        void writeTransactFile() {
            // EXEC CICS WRITE DATASET(WS-TRANSACT-FILE) FROM(TRAN-RECORD) LENGTH(350) RIDFLD(TRAN-ID) KEYLENGTH(16)
            //      RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("WRITE", WS_TRANSACT_FILE);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                FileCondition c = transact().write(new Transaction(tranId, tranTypeCd, tranCatCd, tranSource, tranDesc,
                        tranAmt, tranMerchantId, tranMerchantName, tranMerchantCity, tranMerchantZip, tranCardNum, tranOrigTs,
                        tranProcTs, tranFiller));
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                initializeAllFields();
                wsMessage = Text.spaces(80);                        // MOVE SPACES TO WS-MESSAGE
                cotrn2a.setAttribute("ERRMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
                // STRING 'Transaction added successfully. ' DELIMITED BY SIZE ' Your Tran ID is ' DELIMITED BY SIZE
                //        TRAN-ID DELIMITED BY SPACE '.' DELIMITED BY SIZE INTO WS-MESSAGE (COTRN02C.cbl:728-733)
                wsMessage = StringStatement.string()
                        .delimitedBySize("Transaction added successfully. ", " Your Tran ID is ")
                        .delimitedBySpace(tranId)
                        .delimitedBySize(".")
                        .into(wsMessage);
                sendTrnaddScreen();
            } else if (wsRespCd == Dfhresp.DUPKEY || wsRespCd == Dfhresp.DUPREC) {
                wsErrFlg = "Y";
                wsMessage = Text.move("Tran ID already exist...", 80);
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            } else {
                displayRespReas();
                wsErrFlg = "Y";
                wsMessage = Text.move("Unable to Add Transaction...", 80);
                cotrn2a.setLength("ACTIDIN", -1);
                sendTrnaddScreen();
            }
        }

        // ------------------------------------------------------------ CLEAR-CURRENT-SCREEN, COTRN02C.cbl:754-757
        void clearCurrentScreen() {
            initializeAllFields();
            sendTrnaddScreen();
        }

        // ------------------------------------------------------------ INITIALIZE-ALL-FIELDS, COTRN02C.cbl:762-779
        void initializeAllFields() {
            cotrn2a.setLength("ACTIDIN", -1);
            cotrn2a.move("ACTIDIN", "");                            // MOVE SPACES TO ACTIDINI ... CONFIRMI, WS-MESSAGE
            cotrn2a.move("CARDNIN", "");
            for (String field : DATA_FIELDS) {
                cotrn2a.move(field, "");
            }
            cotrn2a.move("CONFIRM", "");
            wsMessage = Text.spaces(80);
        }

        /** {@code DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD}, both PIC S9(09) COMP (COTRN02C.cbl:47-48). */
        private void displayRespReas() {
            Display.display("RESP:", Display.numeric(wsRespCd, "S9(09)", Usage.COMP),
                    "REAS:", Display.numeric(wsReasCd, "S9(09)", Usage.COMP));
        }

        /** {@code IS NUMERIC} on a PIC X field: every character a digit. */
        private static boolean isNumeric(String field) {
            return !field.isEmpty() && field.chars().allMatch(c -> c >= '0' && c <= '9');
        }
    }

    /** The data fields of the map, in the order the source clears them (COTRN02C.cbl:238-248, 767-777). */
    private static final List<String> DATA_FIELDS = List.of("TTYPCD", "TCATCD", "TRNSRC", "TRNAMT", "TDESC", "TORIGDT",
            "TPROCDT", "MID", "MNAME", "MCITY", "MZIP");
}
