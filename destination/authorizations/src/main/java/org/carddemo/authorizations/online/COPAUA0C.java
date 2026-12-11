package org.carddemo.authorizations.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.accounts.api.Customers;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.PsbScheduler;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.mq.MqCalls;
import org.carddemo.sharedcore.mq.MqConstants;
import org.carddemo.sharedcore.mq.Mqgmo;
import org.carddemo.sharedcore.mq.Mqmd;
import org.carddemo.sharedcore.mq.Mqod;
import org.carddemo.sharedcore.mq.Mqpmo;
import org.carddemo.sharedcore.mq.Mqtm;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.CicsTime;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * COPAUA0C, "Card Authorization Decision Program" ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl},
 * 1026 lines), transaction CP00, started by the trigger of the request queue. It gets every request on that queue (at
 * most 501 in one task): a comma-separated text, which it cuts into PENDING-AUTH-REQUEST (UNSTRING); it reads the card
 * cross-reference, the account and the customer, and the authorization summary of the account in the IMS database
 * DBPAUTP0; it approves when the amount does not exceed the credit available (summary first, account otherwise) and
 * declines otherwise; it puts the answer on the reply queue the request names (MQPUT1), then updates or inserts the
 * summary and inserts the detail under it; one SYNCPOINT per request. Errors are written to the transient data queue
 * CSSL; a critical one ends the task. Paragraph and working-storage names are those of the source.
 *
 * <p>Copybooks: CCPAURQY (PENDING-AUTH-REQUEST), CCPAURLY (PENDING-AUTH-RESPONSE) and CCPAUERY (ERROR-LOG-RECORD) are
 * fields of {@link Run}; CIPAUSMY and CIPAUDTY (PENDING-AUTH-SUMMARY, PENDING-AUTH-DETAILS) are the I/O areas of the
 * segments, laid out by {@link RecordLayout} ({@code COPAUA0C:PENDING-AUTH-SUMMARY}, {@code COPAUA0C:PENDING-AUTH-DETAILS})
 * and read and written through the context's data access {@link Dbpautp0#onlineCommands}; CVACT03Y is
 * {@link CardCrossReference} through {@link CardCrossReferences} (context cards), CVACT01Y {@link Account} through
 * {@link Accounts}, CVCUS01Y through {@link Customers} (context accounts; the program tests only that the record is
 * there). The MQ copybooks are the shared core's: CMQODV {@link Mqod}, CMQMDV {@link Mqmd}, CMQV {@link MqConstants},
 * CMQTML {@link Mqtm}, CMQPMOV {@link Mqpmo}, CMQGMOV {@link Mqgmo}; the calls are {@link MqCalls}; ASKTIME and
 * FORMATTIME {@link CicsTime}; the STRING statement {@link StringStatement}; NUMVAL {@link Functions#numval}.
 * <b>Excluded</b>: the names never read (WS-CARDFILENAME, WS-CARDFILENAME-ACCT-PATH, {@code :37-38}),
 * WS-TRIGGER-DATA beyond its MOVE ({@code :239}), W02-DATALEN, WS-OPTIONS beyond MQOPEN, the CUSTOMER-RECORD fields
 * (only the condition of the READ is tested, {@code :583-609}), DFHCOMMAREA (never referenced).
 *
 * <p>Oddities of the source kept as they are (see the pull request): an MQGET error is logged as subsystem CICS
 * ({@code :421}); WS-RESP-LENGTH, the POINTER of the reply STRING, starts at 1 and is never reset ({@code :46, :722-731}),
 * so each reply carries the earlier ones and the length put is the pointer, one past the last character written;
 * WS-DECLINE-REASON-FLG, WS-CUST-MASTER-READ-FLG and WS-PAUT-SMRY-SEG-FLG are never reset between requests
 * ({@code :441-446}); a decline adds PA-TRANSACTION-AMT of the detail area, the amount of the previous request, to the
 * declined total ({@code :821}, before 8500 moves the new one, {@code :885}); INITIALIZE REPLACING NUMERIC DATA leaves the
 * alphanumeric fields of the summary as they were ({@code :802-803}); a missing account still updates the summary with
 * the account limits the area holds ({@code :810-811}); 9990-END-ROUTINE performs 9000-TERMINATE, which may log again
 * ({@code :1019}, {@code :966-975}).
 */
public final class COPAUA0C implements OnlineProgram {

    /** WS-PGM-AUTH ({@code :33}). */
    static final String WS_PGM_AUTH = "COPAUA0C";
    /** WS-CICS-TRANID ({@code :34}). */
    static final String WS_CICS_TRANID = "CP00";
    /** WS-ACCTFILENAME, WS-CUSTFILENAME, WS-CCXREF-FILE ({@code :35-39}). */
    static final String WS_ACCTFILENAME = "ACCTDAT ";
    static final String WS_CUSTFILENAME = "CUSTDAT ";
    static final String WS_CCXREF_FILE = "CCXREF  ";
    /** WS-REQSTS-PROCESS-LIMIT PIC S9(4) COMP VALUE 500 ({@code :40}). */
    static final int WS_REQSTS_PROCESS_LIMIT = 500;
    /** PSB-NAME ({@code :82}). */
    static final String PSB_NAME = "PSBPAUTB";
    /** The transient data queue of 9500-LOG-ERROR ({@code :1002}). */
    static final String CSSL = "CSSL";

    static final RecordLayout SUMMARY = RecordLayout.of("COPAUA0C:PENDING-AUTH-SUMMARY");
    static final RecordLayout DETAILS = RecordLayout.of("COPAUA0C:PENDING-AUTH-DETAILS");

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final FieldType S9_10_V99 = FieldType.of("S9(10)V99", Usage.DISPLAY);           // WS-TRANSACTION-AMT, WS-APPROVED-AMT
    private static final FieldType S9_09_V99_COMP3 = FieldType.of("S9(09)V99", Usage.COMP_3);      // WS-AVAILABLE-AMT
    private static final FieldType S9_4_COMP = FieldType.of("S9(4)", Usage.COMP);                  // WS-MSG-PROCESSED
    private static final FieldType S9_09_COMP3 = FieldType.of("S9(09)", Usage.COMP_3);             // WS-TIME-WITH-MS

    @Override
    public String name() {
        return WS_PGM_AUTH;
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.mainPara();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN: control does not come back to the program
        } catch (Abend a) {
            // a DL/I status the command interface does not return (CommandInterface): what was put stays put
            throw new Abend(a.code(), a.timing(), run.reply());
        }
        return run.reply();
    }

    /** EXEC CICS RETURN ends the task where it is issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task ({@code COPAUA0C.cbl:30-209}): a new copy for every task. */
    static final class Run {
        // WS-VARIABLES, :32-67. A field without VALUE starts at LOW-VALUES (decision RA3, the model of the translations)
        int wsMsgProcessed;                                     // S9(4) COMP VALUE ZERO
        String wsRequestQname = Text.lowValues(48);
        String wsReplyQname = Text.lowValues(48);
        String wsSaveCorrelid = Text.lowValues(24);
        int wsRespLength = 1;                                   // S9(4) VALUE 1: the POINTER of the reply STRING
        int wsRespCd;
        int wsReasCd;
        int wsWaitInterval;
        int wsCompcode;
        int wsReason;
        String wsTransactionAmtAn = Text.lowValues(13);
        BigDecimal wsTransactionAmt = BigDecimal.ZERO.setScale(2);
        BigDecimal wsApprovedAmt = BigDecimal.ZERO.setScale(2);
        String wsTriggerData = Text.lowValues(64);
        // WS-XREF-RID, :72-79
        long wsCardRidCustId;
        long wsCardRidAcctId;

        // WS-IMS-VARIABLES, :81-97
        String imsReturnCode = Text.lowValues(2);
        String wsImsPsbSchdFlg = Text.lowValues(1);

        // MQ, :99-108
        int w01HconnRequest;
        int w01HobjRequest;
        int w01Datalen;
        String w01GetBuffer = Text.lowValues(500);
        int w02HconnReply;
        String w02PutBuffer = Text.lowValues(200);

        // WS-SWITCHES, :110-145
        String wsAuthRespFlg = Text.lowValues(1);               // A approved, D declined
        String wsMsgLoopFlg = "N";                              // E end
        String wsMsgAvailableFlg = "M";                         // N no more, M more
        String wsRequestMqFlg = "C";                            // O open, C closed
        String wsXrefReadFlg = Text.lowValues(1);               // N not found, Y found
        String wsAcctMasterReadFlg = Text.lowValues(1);
        String wsCustMasterReadFlg = Text.lowValues(1);
        String wsPautSmryReadFlg = Text.lowValues(1);           // WS-PAUT-SMRY-SEG-FLG
        String wsDeclineFlg = Text.lowValues(1);                // A approve, D decline
        String wsDeclineReasonFlg = Text.lowValues(1);          // I, A, C, F, M

        // the MQ structures, :148-170
        final Mqod mqmOdRequest = new Mqod();
        final Mqmd mqmMdRequest = new Mqmd();
        final Mqod mqmOdReply = new Mqod();
        final Mqmd mqmMdReply = new Mqmd();
        final Mqtm mqmTriggerData = new Mqtm();
        final Mqpmo mqmPutMessageOptions = new Mqpmo();
        final Mqgmo mqmGetMessageOptions = new Mqgmo();

        // PENDING-AUTH-REQUEST (CCPAURQY), :177-178
        String paRqAuthDate = Text.lowValues(6);
        String paRqAuthTime = Text.lowValues(6);
        String paRqCardNum = Text.lowValues(16);
        String paRqAuthType = Text.lowValues(4);
        String paRqCardExpiryDate = Text.lowValues(4);
        String paRqMessageType = Text.lowValues(6);
        String paRqMessageSource = Text.lowValues(6);
        String paRqProcessingCode = Text.lowValues(6);          // PIC 9(06)
        String paRqTransactionAmt = Text.lowValues(14);         // PIC +9(10).99
        String paRqMerchantCatagoryCode = Text.lowValues(4);
        String paRqAcqrCountryCode = Text.lowValues(3);
        String paRqPosEntryMode = Text.lowValues(2);            // PIC 9(02)
        String paRqMerchantId = Text.lowValues(15);
        String paRqMerchantName = Text.lowValues(22);
        String paRqMerchantCity = Text.lowValues(13);
        String paRqMerchantState = Text.lowValues(2);
        String paRqMerchantZip = Text.lowValues(9);
        String paRqTransactionId = Text.lowValues(15);

        // PENDING-AUTH-RESPONSE (CCPAURLY), :181-182
        String paRlCardNum = Text.lowValues(16);
        String paRlTransactionId = Text.lowValues(15);
        String paRlAuthIdCode = Text.lowValues(6);
        String paRlAuthRespCode = Text.lowValues(2);
        String paRlAuthRespReason = Text.lowValues(4);
        String paRlApprovedAmt = Text.lowValues(14);            // PIC +9(10).99

        // ERROR-LOG-RECORD (CCPAUERY), :185
        String errDate = Text.lowValues(6);
        String errTime = Text.lowValues(6);
        String errApplication = Text.lowValues(8);
        String errProgram = Text.lowValues(8);
        String errLocation = Text.lowValues(4);
        String errLevel = Text.lowValues(1);                    // L, I, W warning, C critical
        String errSubsystem = Text.lowValues(1);                // A app, C CICS, I IMS, D DB2, M MQ, F file
        String errCode1 = Text.lowValues(9);
        String errCode2 = Text.lowValues(9);
        String errMessage = Text.lowValues(50);
        String errEventKey = Text.lowValues(20);

        // the I/O areas of the segments, :192-197
        byte[] pendingAuthSummary = new byte[SUMMARY.length()];
        byte[] pendingAuthDetails = new byte[DETAILS.length()];

        // CARD-XREF-RECORD (CVACT03Y), :203
        String xrefCardNum = Text.lowValues(16);
        long xrefCustId;
        long xrefAcctId;
        // ACCOUNT-RECORD (CVACT01Y), :206: the amounts the program reads; zero before any READ (decision AV1)
        BigDecimal acctCurrBal = BigDecimal.ZERO.setScale(2);
        BigDecimal acctCreditLimit = BigDecimal.ZERO.setScale(2);
        BigDecimal acctCashCreditLimit = BigDecimal.ZERO.setScale(2);

        final Task task;
        final MqCalls mq;
        final PsbScheduler psb;
        final List<Reply.Message> messages = new ArrayList<>();

        Run(Task task) {
            this.task = task;
            this.mq = new MqCalls(task, "WS-REASON");
            this.psb = Dbpautp0.onlineCommands(task.database(), task.unitOfWork(), task.responses());
        }

        Reply reply() {
            return new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty())),
                    Map.of(), List.copyOf(messages), 0);
        }

        // ------------------------------------------------------------ MAIN-PARA, :220-227
        void mainPara() {
            initialize1000();
            mainProcess2000();
            terminate9000();
            throw new TaskEnd();                                // EXEC CICS RETURN
        }

        // ------------------------------------------------------------ 1000-INITIALIZE, :230-247
        void initialize1000() {
            // EXEC CICS RETRIEVE INTO(MQTM) NOHANDLE
            Mqtm.Retrieved retrieved = mqmTriggerData.retrieve(task);
            if (retrieved.resp() == Dfhresp.NORMAL) {           // IF EIBRESP = DFHRESP(NORMAL)
                wsRequestQname = mqmTriggerData.qName;
                wsTriggerData = mqmTriggerData.triggerData;
            }
            wsWaitInterval = 5000;
            openRequestQueue1100();
            readRequestMq3100();
        }

        // ------------------------------------------------------------ 1100-OPEN-REQUEST-QUEUE, :255-284
        void openRequestQueue1100() {
            mqmOdRequest.objectType = MqConstants.MQOT_Q;
            mqmOdRequest.objectName = wsRequestQname;
            int wsOptions = MqConstants.MQOO_INPUT_SHARED;
            MqCalls.Handled h = mq.mqopen(w01HconnRequest, mqmOdRequest, wsOptions);
            w01HobjRequest = h.hobj();
            wsCompcode = h.answer().compCode();
            wsReason = h.answer().reason();
            if (wsCompcode == MqConstants.MQCC_OK) {
                wsRequestMqFlg = "O";                           // SET WS-REQUEST-MQ-OPEN TO TRUE
            } else {
                errLocation = "M001";
                errLevel = "C";                                 // ERR-CRITICAL
                errSubsystem = "M";                             // ERR-MQ
                errCode1 = codeDisplay(wsCompcode);
                errCode2 = codeDisplay(wsReason);
                errMessage = Text.move("REQ MQ OPEN ERROR", 50);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 1200-SCHEDULE-PSB, :292-321
        void schedulePsb1200() {
            imsReturnCode = psb.schedule(PSB_NAME);             // EXEC DLI SCHD PSB((PSB-NAME)) NODHABEND; MOVE DIBSTAT
            if (imsReturnCode.equals("TC")) {                   // PSB-SCHEDULED-MORE-THAN-ONCE
                psb.terminate();                                // EXEC DLI TERM
                imsReturnCode = psb.schedule(PSB_NAME);
            }
            if (statusOk()) {
                wsImsPsbSchdFlg = "Y";                          // SET IMS-PSB-SCHD TO TRUE
            } else {
                errLocation = "I001";
                errLevel = "C";
                errSubsystem = "I";                             // ERR-IMS
                errCode1 = Text.move(imsReturnCode, 9);
                errMessage = Text.move("IMS SCHD FAILED", 50);
                logError9500();
            }
        }

        /** 88 STATUS-OK VALUE '  ', 'FW' ({@code :86}). */
        boolean statusOk() {
            return imsReturnCode.equals("  ") || imsReturnCode.equals("FW");
        }

        // ------------------------------------------------------------ 2000-MAIN-PROCESS, :323-348
        void mainProcess2000() {
            while (!wsMsgAvailableFlg.equals("N") && !wsMsgLoopFlg.equals("E")) {
                extractRequestMsg2100();
                processAuth5000();
                wsMsgProcessed = Store.move(BigDecimal.valueOf(wsMsgProcessed + 1L), S9_4_COMP, CompilerProfile.PROVISIONAL).intValueExact();
                task.unitOfWork().commit();                     // EXEC CICS SYNCPOINT
                psb.syncpointTaken();                           // the syncpoint releases the PSB
                wsImsPsbSchdFlg = "N";                          // SET IMS-PSB-NOT-SCHD TO TRUE
                if (wsMsgProcessed > WS_REQSTS_PROCESS_LIMIT) {
                    wsMsgLoopFlg = "E";                         // SET WS-LOOP-END TO TRUE
                } else {
                    readRequestMq3100();
                }
            }
        }

        // ------------------------------------------------------------ 2100-EXTRACT-REQUEST-MSG, :351-383
        void extractRequestMsg2100() {
            // UNSTRING W01-GET-BUFFER(1:W01-DATALEN) DELIMITED BY ',' INTO ... END-UNSTRING
            List<String> parts = unstring(w01GetBuffer.substring(0, w01Datalen), ',', 18);
            int i = 0;
            if (i < parts.size()) paRqAuthDate = Text.move(parts.get(i++), 6);
            if (i < parts.size()) paRqAuthTime = Text.move(parts.get(i++), 6);
            if (i < parts.size()) paRqCardNum = Text.move(parts.get(i++), 16);
            if (i < parts.size()) paRqAuthType = Text.move(parts.get(i++), 4);
            if (i < parts.size()) paRqCardExpiryDate = Text.move(parts.get(i++), 4);
            if (i < parts.size()) paRqMessageType = Text.move(parts.get(i++), 6);
            if (i < parts.size()) paRqMessageSource = Text.move(parts.get(i++), 6);
            if (i < parts.size()) paRqProcessingCode = toUnsignedDisplay(parts.get(i++), 6);
            if (i < parts.size()) wsTransactionAmtAn = Text.move(parts.get(i++), 13);
            if (i < parts.size()) paRqMerchantCatagoryCode = Text.move(parts.get(i++), 4);
            if (i < parts.size()) paRqAcqrCountryCode = Text.move(parts.get(i++), 3);
            if (i < parts.size()) paRqPosEntryMode = toUnsignedDisplay(parts.get(i++), 2);
            if (i < parts.size()) paRqMerchantId = Text.move(parts.get(i++), 15);
            if (i < parts.size()) paRqMerchantName = Text.move(parts.get(i++), 22);
            if (i < parts.size()) paRqMerchantCity = Text.move(parts.get(i++), 13);
            if (i < parts.size()) paRqMerchantState = Text.move(parts.get(i++), 2);
            if (i < parts.size()) paRqMerchantZip = Text.move(parts.get(i++), 9);
            if (i < parts.size()) paRqTransactionId = Text.move(parts.get(i++), 15);

            // COMPUTE PA-RQ-TRANSACTION-AMT = FUNCTION NUMVAL(WS-TRANSACTION-AMT-AN): no ROUNDED, into +9(10).99
            BigDecimal amount = Store.move(Functions.numval(wsTransactionAmtAn), S9_10_V99, CompilerProfile.PROVISIONAL);
            paRqTransactionAmt = NumericEdit.format(amount, "+9(10).99");
            wsTransactionAmt = deEdit(paRqTransactionAmt);      // MOVE PA-RQ-TRANSACTION-AMT TO WS-TRANSACTION-AMT
        }

        // ------------------------------------------------------------ 3100-READ-REQUEST-MQ, :386-435
        void readRequestMq3100() {
            mqmGetMessageOptions.options = MqConstants.MQGMO_NO_SYNCPOINT + MqConstants.MQGMO_WAIT
                    + MqConstants.MQGMO_CONVERT + MqConstants.MQGMO_FAIL_IF_QUIESCING;
            mqmGetMessageOptions.waitInterval = wsWaitInterval;
            mqmMdRequest.msgId = MqConstants.MQMI_NONE;
            mqmMdRequest.correlId = MqConstants.MQCI_NONE;
            mqmMdRequest.format = MqConstants.MQFMT_STRING;
            int w01Bufflen = w01GetBuffer.length();             // MOVE LENGTH OF W01-GET-BUFFER TO W01-BUFFLEN

            MqCalls.Got got = mq.mqget(w01HconnRequest, w01HobjRequest, mqmMdRequest, mqmGetMessageOptions, w01Bufflen);
            wsCompcode = got.answer().compCode();
            wsReason = got.answer().reason();
            String data = Optional.ofNullable(got.answer().detail().get("W01-GET-BUFFER")).orElse(got.data());
            if (data != null) {                                 // the get writes the message at the start of the buffer
                w01GetBuffer = data.length() >= 500 ? data.substring(0, 500) : data + w01GetBuffer.substring(data.length());
            }
            String length = got.answer().detail().get("W01-DATALEN");
            w01Datalen = length != null ? Integer.parseInt(length.strip()) : data != null ? got.dataLength() : w01Datalen;

            if (wsCompcode == MqConstants.MQCC_OK) {
                wsSaveCorrelid = mqmMdRequest.correlId;
                wsReplyQname = Text.move(mqmMdRequest.replyToQ, 48);
            } else if (wsReason == MqConstants.MQRC_NO_MSG_AVAILABLE) {
                wsMsgAvailableFlg = "N";                        // SET NO-MORE-MSG-AVAILABLE TO TRUE
            } else {
                errLocation = "M003";
                errLevel = "C";
                errSubsystem = "C";                             // ERR-CICS (sic, :421)
                errCode1 = codeDisplay(wsCompcode);
                errCode2 = codeDisplay(wsReason);
                errMessage = Text.move("FAILED TO READ REQUEST MQ", 50);
                errEventKey = Text.move(detailText("PA-CARD-NUM"), 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 5000-PROCESS-AUTH, :438-469
        void processAuth5000() {
            wsDeclineFlg = "A";                                 // SET APPROVE-AUTH TO TRUE
            schedulePsb1200();
            wsXrefReadFlg = "Y";                                // SET CARD-FOUND-XREF TO TRUE
            wsAcctMasterReadFlg = "Y";                          // SET FOUND-ACCT-IN-MSTR TO TRUE
            readXrefRecord5100();
            if (wsXrefReadFlg.equals("Y")) {
                readAcctRecord5200();
                readCustRecord5300();
                readAuthSummry5500();
                // 5600-READ-PROFILE-DATA: CONTINUE (:647-654)
            }
            makeDecision6000();
            sendResponse7100();
            if (wsXrefReadFlg.equals("Y")) {
                writeAuthToDb8000();
            }
        }

        // ------------------------------------------------------------ 5100-READ-XREF-RECORD, :472-517
        void readXrefRecord5100() {
            xrefCardNum = paRqCardNum;                          // MOVE PA-RQ-CARD-NUM TO XREF-CARD-NUM
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CCXREF_FILE);
            if (performed(forced)) {
                FileResult<CardCrossReference> r = CardCrossReferences.online(task.database(), task.files()).readByCardNumber(xrefCardNum);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
                if (wsRespCd == Dfhresp.NORMAL) {
                    CardCrossReference x = r.record().orElseThrow(() -> new IllegalStateException(
                            "READ " + WS_CCXREF_FILE.strip() + " answered NORMAL without a record for " + xrefCardNum));
                    xrefCardNum = Text.move(x.cardNumber(), 16);
                    xrefCustId = x.customerId();
                    xrefAcctId = x.accountId();
                }
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsXrefReadFlg = "Y";
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsXrefReadFlg = "N";                            // SET CARD-NFOUND-XREF TO TRUE
                wsAcctMasterReadFlg = "N";                      // SET NFOUND-ACCT-IN-MSTR TO TRUE
                errLocation = "A001";
                errLevel = "W";                                 // ERR-WARNING
                errSubsystem = "A";                             // ERR-APP
                errMessage = Text.move("CARD NOT FOUND IN XREF", 50);
                errEventKey = Text.move(xrefCardNum, 20);
                logError9500();
            } else {
                errLocation = "C001";
                errLevel = "C";
                errSubsystem = "C";
                errCode1 = codeDisplay(wsRespCd);
                errCode2 = codeDisplay(wsReasCd);
                errMessage = Text.move("FAILED TO READ XREF FILE", 50);
                errEventKey = Text.move(xrefCardNum, 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 5200-READ-ACCT-RECORD, :520-565
        void readAcctRecord5200() {
            wsCardRidAcctId = xrefAcctId;                       // MOVE XREF-ACCT-ID TO WS-CARD-RID-ACCT-ID
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_ACCTFILENAME);
            if (performed(forced)) {
                FileResult<Account> r = Accounts.online(task.database(), task.files()).readByAccountId(wsCardRidAcctId);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
                if (wsRespCd == Dfhresp.NORMAL) {
                    Account a = r.record().orElseThrow(() -> new IllegalStateException(
                            "READ " + WS_ACCTFILENAME.strip() + " answered NORMAL without a record for " + wsCardRidAcctIdX()));
                    acctCurrBal = a.currentBalance();
                    acctCreditLimit = a.creditLimit();
                    acctCashCreditLimit = a.cashCreditLimit();
                }
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsAcctMasterReadFlg = "Y";
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsAcctMasterReadFlg = "N";
                errLocation = "A002";
                errLevel = "W";
                errSubsystem = "A";
                errMessage = Text.move("ACCT NOT FOUND IN XREF", 50);
                errEventKey = Text.move(wsCardRidAcctIdX(), 20);
                logError9500();
            } else {
                errLocation = "C002";
                errLevel = "C";
                errSubsystem = "C";
                errCode1 = codeDisplay(wsRespCd);
                errCode2 = codeDisplay(wsReasCd);
                errMessage = Text.move("FAILED TO READ ACCT FILE", 50);
                errEventKey = Text.move(wsCardRidAcctIdX(), 20);
                logError9500();
            }
        }

        /** WS-CARD-RID-ACCT-ID-X, the REDEFINES of WS-CARD-RID-ACCT-ID PIC 9(11) ({@code :77-79}). */
        String wsCardRidAcctIdX() {
            return NumericEdit.format(BigDecimal.valueOf(wsCardRidAcctId), "9(11)");
        }

        // ------------------------------------------------------------ 5300-READ-CUST-RECORD, :568-613
        void readCustRecord5300() {
            wsCardRidCustId = xrefCustId;                       // MOVE XREF-CUST-ID TO WS-CARD-RID-CUST-ID
            String wsCardRidCustIdX = NumericEdit.format(BigDecimal.valueOf(wsCardRidCustId), "9(09)");
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CUSTFILENAME);
            if (performed(forced)) {
                FileResult<?> r = Customers.online(task.database(), task.files()).readByCustomerId(wsCardRidCustId);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsCustMasterReadFlg = "Y";
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsCustMasterReadFlg = "N";
                errLocation = "A003";
                errLevel = "W";
                errSubsystem = "A";
                errMessage = Text.move("CUST NOT FOUND IN XREF", 50);
                errEventKey = Text.move(wsCardRidCustIdX, 20);   // MOVE WS-CARD-RID-CUST-ID TO ERR-EVENT-KEY
                logError9500();
            } else {
                errLocation = "C003";
                errLevel = "C";
                errSubsystem = "C";
                errCode1 = codeDisplay(wsRespCd);
                errCode2 = codeDisplay(wsReasCd);
                errMessage = Text.move("FAILED TO READ CUST FILE", 50);
                errEventKey = Text.move(wsCardRidCustIdX, 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 5500-READ-AUTH-SUMMRY, :616-644
        void readAuthSummry5500() {
            summaryPut("PA-ACCT-ID", BigDecimal.valueOf(xrefAcctId));     // MOVE XREF-ACCT-ID TO PA-ACCT-ID
            // EXEC DLI GU USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) INTO(PENDING-AUTH-SUMMARY) WHERE(ACCNTID = PA-ACCT-ID)
            DliResult r = psb.pcb().getUnique(Segment.PAUTSUM0, paAcctIdKey());
            r.segment().ifPresent(s -> pendingAuthSummary = s);
            imsReturnCode = r.status();                         // MOVE DIBSTAT TO IMS-RETURN-CODE
            if (statusOk()) {
                wsPautSmryReadFlg = "Y";                        // SET FOUND-PAUT-SMRY-SEG TO TRUE
            } else if (imsReturnCode.equals("GE")) {            // SEGMENT-NOT-FOUND
                wsPautSmryReadFlg = "N";
            } else {
                errLocation = "I002";
                errLevel = "C";
                errSubsystem = "I";
                errCode1 = Text.move(imsReturnCode, 9);
                errMessage = Text.move("IMS GET SUMMARY FAILED", 50);
                errEventKey = Text.move(detailText("PA-CARD-NUM"), 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 6000-MAKE-DECISION, :657-735
        void makeDecision6000() {
            paRlCardNum = paRqCardNum;
            paRlTransactionId = paRqTransactionId;
            paRlAuthIdCode = paRqAuthTime;

            BigDecimal wsAvailableAmt;
            if (wsPautSmryReadFlg.equals("Y")) {                // IF FOUND-PAUT-SMRY-SEG
                wsAvailableAmt = Store.move(summaryNumber("PA-CREDIT-LIMIT").subtract(summaryNumber("PA-CREDIT-BALANCE")),
                        S9_09_V99_COMP3, CompilerProfile.PROVISIONAL);
                if (wsTransactionAmt.compareTo(wsAvailableAmt) > 0) {
                    wsDeclineFlg = "D";                         // SET DECLINE-AUTH TO TRUE
                    wsDeclineReasonFlg = "I";                   // SET INSUFFICIENT-FUND TO TRUE
                }
            } else if (wsAcctMasterReadFlg.equals("Y")) {       // IF FOUND-ACCT-IN-MSTR
                wsAvailableAmt = Store.move(acctCreditLimit.subtract(acctCurrBal), S9_09_V99_COMP3, CompilerProfile.PROVISIONAL);
                if (wsTransactionAmt.compareTo(wsAvailableAmt) > 0) {
                    wsDeclineFlg = "D";
                    wsDeclineReasonFlg = "I";
                }
            } else {
                wsDeclineFlg = "D";
            }

            if (wsDeclineFlg.equals("D")) {
                wsAuthRespFlg = "D";                            // SET AUTH-RESP-DECLINED TO TRUE
                paRlAuthRespCode = "05";
                paRlApprovedAmt = NumericEdit.format(BigDecimal.ZERO, "+9(10).99");   // MOVE 0 TO PA-RL-APPROVED-AMT
                wsApprovedAmt = BigDecimal.ZERO.setScale(2);                           //                WS-APPROVED-AMT
            } else {
                wsAuthRespFlg = "A";                            // SET AUTH-RESP-APPROVED TO TRUE
                paRlAuthRespCode = "00";
                paRlApprovedAmt = paRqTransactionAmt;           // MOVE PA-RQ-TRANSACTION-AMT TO PA-RL-APPROVED-AMT (same picture)
                wsApprovedAmt = deEdit(paRqTransactionAmt);     //                             WS-APPROVED-AMT
            }

            paRlAuthRespReason = "0000";
            if (wsAuthRespFlg.equals("D")) {
                if (wsXrefReadFlg.equals("N") || wsAcctMasterReadFlg.equals("N") || wsCustMasterReadFlg.equals("N")) {
                    paRlAuthRespReason = "3100";
                } else if (wsDeclineReasonFlg.equals("I")) {
                    paRlAuthRespReason = "4100";
                } else if (wsDeclineReasonFlg.equals("A")) {
                    paRlAuthRespReason = "4200";
                } else if (wsDeclineReasonFlg.equals("C")) {
                    paRlAuthRespReason = "4300";
                } else if (wsDeclineReasonFlg.equals("F")) {
                    paRlAuthRespReason = "5100";
                } else if (wsDeclineReasonFlg.equals("M")) {
                    paRlAuthRespReason = "5200";
                } else {
                    paRlAuthRespReason = "9000";
                }
            }

            String wsApprovedAmtDis = NumericEdit.format(wsApprovedAmt, "-ZZZZZZZZZ9.99");
            // STRING ... ',' DELIMITED BY SIZE INTO W02-PUT-BUFFER WITH POINTER WS-RESP-LENGTH
            StringStatement.Result s = StringStatement.string()
                    .delimitedBySize(paRlCardNum, ",", paRlTransactionId, ",", paRlAuthIdCode, ",", paRlAuthRespCode, ",",
                            paRlAuthRespReason, ",", wsApprovedAmtDis, ",")
                    .intoWithPointer(w02PutBuffer, wsRespLength);
            w02PutBuffer = s.receiving();
            wsRespLength = s.pointer();
        }

        // ------------------------------------------------------------ 7100-SEND-RESPONSE, :738-783
        void sendResponse7100() {
            mqmOdReply.objectType = MqConstants.MQOT_Q;
            mqmOdReply.objectName = wsReplyQname;
            mqmMdReply.msgType = MqConstants.MQMT_REPLY;
            mqmMdReply.correlId = wsSaveCorrelid;
            mqmMdReply.msgId = MqConstants.MQMI_NONE;
            mqmMdReply.replyToQ = Text.spaces(48);
            mqmMdReply.replyToQMgr = Text.spaces(48);
            mqmMdReply.persistence = MqConstants.MQPER_NOT_PERSISTENT;
            mqmMdReply.expiry = 50;
            mqmMdReply.format = MqConstants.MQFMT_STRING;
            mqmPutMessageOptions.options = MqConstants.MQPMO_NO_SYNCPOINT + MqConstants.MQPMO_DEFAULT_CONTEXT;
            int w02Bufflen = wsRespLength;                      // MOVE WS-RESP-LENGTH TO W02-BUFFLEN

            int before = mq.messages().size();
            MqCalls.Answer a = mq.mqput1(w02HconnReply, mqmOdReply, mqmMdReply, mqmPutMessageOptions, w02Bufflen, w02PutBuffer);
            messages.addAll(mq.messages().subList(before, mq.messages().size()));
            wsCompcode = a.compCode();
            wsReason = a.reason();
            if (wsCompcode != MqConstants.MQCC_OK) {
                errLocation = "M004";
                errLevel = "C";
                errSubsystem = "M";
                errCode1 = codeDisplay(wsCompcode);
                errCode2 = codeDisplay(wsReason);
                errMessage = Text.move("FAILED TO PUT ON REPLY MQ", 50);
                errEventKey = Text.move(detailText("PA-CARD-NUM"), 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 8000-WRITE-AUTH-TO-DB, :786-795
        void writeAuthToDb8000() {
            updateSummary8400();
            insertAuth8500();
        }

        // ------------------------------------------------------------ 8400-UPDATE-SUMMARY, :798-851
        void updateSummary8400() {
            if (wsPautSmryReadFlg.equals("N")) {                // IF NFOUND-PAUT-SMRY-SEG
                // INITIALIZE PENDING-AUTH-SUMMARY REPLACING NUMERIC DATA BY ZERO: the numeric fields only
                for (RecordLayout.Element e : SUMMARY.elements()) {
                    if (e.numeric()) {
                        summaryPut(e.name(), BigDecimal.ZERO);
                    }
                }
                summaryPut("PA-ACCT-ID", BigDecimal.valueOf(xrefAcctId));
                summaryPut("PA-CUST-ID", BigDecimal.valueOf(xrefCustId));
            }
            summaryPut("PA-CREDIT-LIMIT", acctCreditLimit);    // MOVE ACCT-CREDIT-LIMIT TO PA-CREDIT-LIMIT
            summaryPut("PA-CASH-LIMIT", acctCashCreditLimit);  // MOVE ACCT-CASH-CREDIT-LIMIT TO PA-CASH-LIMIT

            if (wsAuthRespFlg.equals("A")) {                    // IF AUTH-RESP-APPROVED
                summaryPut("PA-APPROVED-AUTH-CNT", summaryNumber("PA-APPROVED-AUTH-CNT").add(BigDecimal.ONE));
                summaryPut("PA-APPROVED-AUTH-AMT", summaryNumber("PA-APPROVED-AUTH-AMT").add(wsApprovedAmt));
                summaryPut("PA-CREDIT-BALANCE", summaryNumber("PA-CREDIT-BALANCE").add(wsApprovedAmt));
                summaryPut("PA-CASH-BALANCE", BigDecimal.ZERO);
            } else {
                summaryPut("PA-DECLINED-AUTH-CNT", summaryNumber("PA-DECLINED-AUTH-CNT").add(BigDecimal.ONE));
                // ADD PA-TRANSACTION-AMT TO PA-DECLINED-AUTH-AMT: the amount the detail area holds, of the request before
                summaryPut("PA-DECLINED-AUTH-AMT", summaryNumber("PA-DECLINED-AUTH-AMT").add(detailNumber("PA-TRANSACTION-AMT")));
            }

            if (wsPautSmryReadFlg.equals("Y")) {
                // EXEC DLI REPL USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) FROM(PENDING-AUTH-SUMMARY)
                imsReturnCode = psb.pcb().replace(Segment.PAUTSUM0, pendingAuthSummary.clone());
            } else {
                // EXEC DLI ISRT USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) FROM(PENDING-AUTH-SUMMARY)
                imsReturnCode = psb.pcb().insert(Segment.PAUTSUM0, pendingAuthSummary.clone());
            }
            if (!statusOk()) {
                errLocation = "I003";
                errLevel = "C";
                errSubsystem = "I";
                errCode1 = Text.move(imsReturnCode, 9);
                errMessage = Text.move("IMS UPDATE SUMRY FAILED", 50);
                errEventKey = Text.move(detailText("PA-CARD-NUM"), 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 8500-INSERT-AUTH, :854-936
        void insertAuth8500() {
            long wsAbsTime = CicsTime.askTime(task.clock());   // EXEC CICS ASKTIME NOHANDLE ABSTIME(WS-ABS-TIME)
            CicsTime.FormatTime t = CicsTime.formatTime(wsAbsTime);
            String wsCurDateX6 = Text.move(t.yyddd(), 6);       // YYDDD(WS-CUR-DATE-X6)
            String wsCurTimeX6 = Text.move(t.time(), 6);        // TIME(WS-CUR-TIME-X6)
            int wsCurTimeMs = t.milliseconds();                 // MILLISECONDS(WS-CUR-TIME-MS)

            BigDecimal wsYyddd = new BigDecimal(wsCurDateX6.substring(0, 5));     // MOVE WS-CUR-DATE-X6(1:5) TO WS-YYDDD
            BigDecimal wsCurTimeN6 = new BigDecimal(wsCurTimeX6);                // MOVE WS-CUR-TIME-X6 TO WS-CUR-TIME-N6
            BigDecimal wsTimeWithMs = Store.move(wsCurTimeN6.multiply(BigDecimal.valueOf(1000)).add(BigDecimal.valueOf(wsCurTimeMs)),
                    S9_09_COMP3, CompilerProfile.PROVISIONAL);

            detailPut("PA-AUTH-DATE-9C", BigDecimal.valueOf(99999).subtract(wsYyddd));
            detailPut("PA-AUTH-TIME-9C", BigDecimal.valueOf(999999999).subtract(wsTimeWithMs));

            detailText("PA-AUTH-ORIG-DATE", paRqAuthDate);
            detailText("PA-AUTH-ORIG-TIME", paRqAuthTime);
            detailText("PA-CARD-NUM", paRqCardNum);
            detailText("PA-AUTH-TYPE", paRqAuthType);
            detailText("PA-CARD-EXPIRY-DATE", paRqCardExpiryDate);
            detailText("PA-MESSAGE-TYPE", paRqMessageType);
            detailText("PA-MESSAGE-SOURCE", paRqMessageSource);
            detailText("PA-PROCESSING-CODE", paRqProcessingCode);          // 9(06) to 9(06): the digits as they are
            detailPut("PA-TRANSACTION-AMT", deEdit(paRqTransactionAmt));
            detailText("PA-MERCHANT-CATAGORY-CODE", paRqMerchantCatagoryCode);
            detailText("PA-ACQR-COUNTRY-CODE", paRqAcqrCountryCode);
            detailText("PA-POS-ENTRY-MODE", paRqPosEntryMode);              // 9(02) to 9(02)
            detailText("PA-MERCHANT-ID", paRqMerchantId);
            detailText("PA-MERCHANT-NAME", paRqMerchantName);
            detailText("PA-MERCHANT-CITY", paRqMerchantCity);
            detailText("PA-MERCHANT-STATE", paRqMerchantState);
            detailText("PA-MERCHANT-ZIP", paRqMerchantZip);
            detailText("PA-TRANSACTION-ID", paRqTransactionId);

            detailText("PA-AUTH-ID-CODE", paRlAuthIdCode);
            detailText("PA-AUTH-RESP-CODE", paRlAuthRespCode);
            detailText("PA-AUTH-RESP-REASON", paRlAuthRespReason);
            detailPut("PA-APPROVED-AMT", deEdit(paRlApprovedAmt));

            detailText("PA-MATCH-STATUS", wsAuthRespFlg.equals("A") ? "P" : "D");   // PA-MATCH-PENDING / PA-MATCH-AUTH-DECLINED
            detailText("PA-AUTH-FRAUD", " ");                   // MOVE SPACE TO PA-AUTH-FRAUD PA-FRAUD-RPT-DATE
            detailText("PA-FRAUD-RPT-DATE", " ");

            summaryPut("PA-ACCT-ID", BigDecimal.valueOf(xrefAcctId));     // MOVE XREF-ACCT-ID TO PA-ACCT-ID
            // EXEC DLI ISRT USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) WHERE(ACCNTID = PA-ACCT-ID)
            //      SEGMENT(PAUTDTL1) FROM(PENDING-AUTH-DETAILS) SEGLENGTH(LENGTH OF PENDING-AUTH-DETAILS)
            imsReturnCode = psb.pcb().insert(paAcctIdKey(), Segment.PAUTDTL1, pendingAuthDetails.clone());
            if (!statusOk()) {
                errLocation = "I004";
                errLevel = "C";
                errSubsystem = "I";
                errCode1 = Text.move(imsReturnCode, 9);
                errMessage = Text.move("IMS INSERT DETL FAILED", 50);
                errEventKey = Text.move(detailText("PA-CARD-NUM"), 20);
                logError9500();
            }
        }

        // ------------------------------------------------------------ 9000-TERMINATE, :940-951
        void terminate9000() {
            if (wsImsPsbSchdFlg.equals("Y")) {                  // IF IMS-PSB-SCHD
                psb.terminate();                                // EXEC DLI TERM
            }
            closeRequestQueue9100();
        }

        // ------------------------------------------------------------ 9100-CLOSE-REQUEST-QUEUE, :953-980
        void closeRequestQueue9100() {
            if (wsRequestMqFlg.equals("O")) {                   // IF WS-REQUEST-MQ-OPEN
                MqCalls.Handled h = mq.mqclose(w01HconnRequest, w01HobjRequest, MqConstants.MQCO_NONE);
                w01HobjRequest = h.hobj();
                wsCompcode = h.answer().compCode();
                wsReason = h.answer().reason();
                if (wsCompcode == MqConstants.MQCC_OK) {
                    wsRequestMqFlg = "C";                       // SET WS-REQUEST-MQ-CLSE TO TRUE
                } else {
                    errLocation = "M005";
                    errLevel = "W";
                    errSubsystem = "M";
                    errCode1 = codeDisplay(wsCompcode);
                    errCode2 = codeDisplay(wsReason);
                    errMessage = Text.move("FAILED TO CLOSE REQUEST MQ", 50);
                    logError9500();
                }
            }
        }

        // ------------------------------------------------------------ 9500-LOG-ERROR, :983-1013
        void logError9500() {
            long wsAbsTime = CicsTime.askTime(task.clock());   // EXEC CICS ASKTIME NOHANDLE ABSTIME(WS-ABS-TIME)
            CicsTime.FormatTime t = CicsTime.formatTime(wsAbsTime);
            String wsCurDateX6 = Text.move(t.yymmdd(), 6);      // YYMMDD(WS-CUR-DATE-X6)
            String wsCurTimeX6 = Text.move(t.time(), 6);        // TIME(WS-CUR-TIME-X6)

            errApplication = Text.move(WS_CICS_TRANID, 8);
            errProgram = Text.move(WS_PGM_AUTH, 8);
            errDate = wsCurDateX6;
            errTime = wsCurTimeX6;

            // EXEC CICS WRITEQ TD QUEUE('CSSL') FROM(ERROR-LOG-RECORD) LENGTH(LENGTH OF ERROR-LOG-RECORD) NOHANDLE
            Optional<Responses.Forced> forced = task.responses().at("WRITEQ", CSSL);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                messages.add(new Reply.Message(CSSL, errorLogRecord()));
            }

            if (errLevel.equals("C")) {                         // IF ERR-CRITICAL
                endRoutine9990();
            }
        }

        /** ERROR-LOG-RECORD, 122 characters ({@code CCPAUERY.cpy:19-40}). */
        String errorLogRecord() {
            return errDate + errTime + errApplication + errProgram + errLocation + errLevel + errSubsystem + errCode1 + errCode2
                    + errMessage + errEventKey;
        }

        // ------------------------------------------------------------ 9990-END-ROUTINE, :1016-1025
        void endRoutine9990() {
            terminate9000();
            throw new TaskEnd();                                // EXEC CICS RETURN
        }

        // ------------------------------------------------------------ the I/O areas of the segments

        /** The first six bytes of PENDING-AUTH-SUMMARY, PA-ACCT-ID S9(11) COMP-3: the ACCNTID of a WHERE. */
        byte[] paAcctIdKey() {
            return Arrays.copyOf(pendingAuthSummary, Segment.PAUTSUM0.keyLength());
        }

        /** A numeric MOVE (or the result of an ADD or COMPUTE without ROUNDED) into a field of PENDING-AUTH-SUMMARY. */
        void summaryPut(String field, BigDecimal value) {
            pendingAuthSummary = SUMMARY.bytes(pendingAuthSummary, Map.of(field, stored(SUMMARY, field, value)));
        }

        BigDecimal summaryNumber(String field) {
            return number(SUMMARY, pendingAuthSummary, field);
        }

        void detailPut(String field, BigDecimal value) {
            pendingAuthDetails = DETAILS.bytes(pendingAuthDetails, Map.of(field, stored(DETAILS, field, value)));
        }

        BigDecimal detailNumber(String field) {
            return number(DETAILS, pendingAuthDetails, field);
        }

        /** A MOVE of characters into a field of PENDING-AUTH-DETAILS (alphanumeric, or numeric DISPLAY of the same picture). */
        void detailText(String field, String chars) {
            RecordLayout.Element e = DETAILS.element(field);
            byte[] b = CodePage.CP037.encode(Text.move(chars, e.length()));
            System.arraycopy(b, 0, pendingAuthDetails, e.offset(), e.length());
        }

        /** The characters of a field of PENDING-AUTH-DETAILS, as a MOVE of it to an alphanumeric field reads them. */
        String detailText(String field) {
            RecordLayout.Element e = DETAILS.element(field);
            return CodePage.CP037.decode(Arrays.copyOfRange(pendingAuthDetails, e.offset(), e.offset() + e.length()));
        }
    }

    // ---------------------------------------------------------------- helpers of this program

    /**
     * UNSTRING sending DELIMITED BY delimiter INTO n receivers: the text of each receiver in order, from the start of the
     * sending field up to the next delimiter (the delimiter is not moved); two delimiters in a row give an empty text.
     * The statement ends when the sending field is used up: the receivers after it are not changed, so the list may be
     * shorter than {@code receivers}. Only COPAUA0C uses UNSTRING ({@code :354-374}).
     */
    static List<String> unstring(String sending, char delimiter, int receivers) {
        List<String> out = new ArrayList<>();
        int p = 0;
        while (out.size() < receivers && p < sending.length()) {
            int at = sending.indexOf(delimiter, p);
            if (at < 0) {
                out.add(sending.substring(p));
                p = sending.length();
            } else {
                out.add(sending.substring(p, at));
                p = at + 1;
            }
        }
        return out;
    }

    /**
     * The delimited text of an UNSTRING moved to an unsigned numeric DISPLAY receiver (PA-RQ-PROCESSING-CODE 9(06),
     * PA-RQ-POS-ENTRY-MODE 9(02)): treated as an unsigned integer, right-aligned, zeros on the left, the high-order
     * characters beyond the receiver lost; the characters are not checked (z/OS moves them as they are).
     */
    static String toUnsignedDisplay(String text, int digits) {
        return text.length() >= digits ? text.substring(text.length() - digits) : "0".repeat(digits - text.length()) + text;
    }

    /** The value of a numeric-edited field of picture +9(10).99 (a de-editing MOVE). */
    static BigDecimal deEdit(String edited) {
        return new BigDecimal(edited.strip().replaceFirst("^\\+", "")).setScale(2);
    }

    /** WS-CODE-DISPLAY PIC 9(9) after MOVE of a binary code ({@code :61}): the sign dropped, nine digits. */
    static String codeDisplay(long code) {
        return NumericEdit.format(BigDecimal.valueOf(Math.abs(code) % 1_000_000_000L), "9(9)");
    }

    /** RESP2 of a forced answer, under the name the program gives it (WS-REAS-CD) or RESP2; 0 otherwise. */
    static int resp2(Optional<Responses.Forced> forced) {
        String v = forced.map(f -> f.detail().get("WS-REAS-CD")).orElse(null);
        return v != null ? Integer.parseInt(v.strip().replaceFirst("^\\+", "")) : Cics.resp2(forced);
    }

    /** A command with RESP is performed when no answer is forced or the forced answer is NORMAL (decision PC1). */
    static boolean performed(Optional<Responses.Forced> forced) {
        return forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL;
    }

    /** The value a numeric field of a segment holds: invalid data (a field never written) is a program check (ASRA). */
    static BigDecimal number(RecordLayout layout, byte[] area, String field) {
        RecordLayout.Element e = layout.element(field);
        return CODEC.decode(e.type(), Arrays.copyOfRange(area, e.offset(), e.offset() + e.length())).orThrow();
    }

    /** A value as the numeric field of a segment stores it: decimals truncated, high-order digits lost. */
    static BigDecimal stored(RecordLayout layout, String field, BigDecimal value) {
        return Store.move(value, layout.element(field).type(), CompilerProfile.PROVISIONAL);
    }
}
