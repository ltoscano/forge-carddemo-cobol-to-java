package org.carddemo.accounts.online;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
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
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * COACCT01 ({@code legacy/app/app-vsam-mq/cbl/COACCT01.cbl}), transaction CDRA, started by the trigger of a request
 * queue: it gets every request on that queue and answers each on {@code CARD.DEMO.REPLY.ACCT}: for function
 * {@code INQA} with a key above zero, the account record of ACCTDAT as WS-ACCT-RESPONSE, or a text naming the key when
 * the account is not there; for anything else, a text naming key and function. Any other failure is put on
 * {@code CARD.DEMO.ERROR}. One task: paragraphs and working-storage names are those of the source.
 *
 * <p>The copybooks of the source: CVACT01Y (ACCOUNT-RECORD) is {@link Account}, read through {@link AccountFiles}; the
 * MQ copybooks are the structures of the shared core, package {@code org.carddemo.sharedcore.mq}: CMQGMOV is
 * {@link Mqgmo}, CMQPMOV {@link Mqpmo}, CMQMDV {@link Mqmd}, CMQODV {@link Mqod}, CMQV {@link MqConstants}, CMQTML
 * {@link Mqtm}; the calls are {@link MqCalls}; DISPLAY is {@link Display}. <b>Excluded</b>: WS-CARD-RID-CARDNUM and
 * WS-CARD-RID-CUST-ID of WS-XREF-RID ({@code COACCT01.cbl:119-123}), WS-ABS-TIME, WS-MMDDYYYY and WS-TIME beyond their
 * INITIALIZE ({@code :35-38}), and QUEUE-MESSAGE beyond its MOVE SPACES are never read by the procedure division.
 *
 * <p>Oddities of the source kept as they are: the paragraph is named 'CICS RETREIVE' ({@code :200}); RESP2 is moved to
 * itself, so the error text shows RESP2 as zeros ({@code :202}); the input queue sets REPLY-QUEUE-OPEN and the reply
 * queue RESP-QUEUE-OPEN ({@code :245}, {@code :279}); a READ error reports the input queue's name ({@code :441}) and the
 * EIBRESP and RESP2 as condition and reason codes ({@code :438-439}); a failing close performs 8000-TERMINATION again,
 * which closes again from the first queue still flagged open ({@code :572}, {@code :594}, {@code :617}); 5100 reports
 * the input queue's name ({@code :592}); a failure to put on the error queue DISPLAYs and terminates ({@code :534}).
 */
public final class COACCT01 implements OnlineProgram {

    /** LIT-ACCTFILENAME PIC X(8) VALUE 'ACCTDAT ' ({@code COACCT01.cbl:115-116}). */
    static final String LIT_ACCTFILENAME = "ACCTDAT ";

    /** The amounts of WS-ACCT-RESPONSE, PIC S9(10)V99 DISPLAY ({@code :138-163}). */
    private static final FieldType S9_10_V99 = FieldType.of("S9(10)V99", Usage.DISPLAY);

    /** WS-KEY PIC 9(11) DISPLAY ({@code :111}), as the sending field of a numeric comparison. */
    private static final FieldType WS_KEY = FieldType.of("9(11)", Usage.DISPLAY);

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    @Override
    public String name() {
        return "COACCT01";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.control1000();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN: control does not come back to the program
        }
        return new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty())),
                Map.of(), run.mq.messages(), 0);
    }

    /** EXEC CICS RETURN ends the task where it is issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task ({@code COACCT01.cbl:11-171}; IS INITIAL: fresh at every call). */
    private static final class Run {
        // :18-28
        String wsMqMsgFlag = "N";                       // 88 NO-MORE-MSGS VALUE 'Y'
        String wsRespQueueSts = "N";                    // 88 RESP-QUEUE-OPEN VALUE 'Y'
        String wsErrQueueSts = "N";                     // 88 ERR-QUEUE-OPEN VALUE 'Y'
        String wsReplyQueueSts = "N";                   // 88 REPLY-QUEUE-OPEN VALUE 'Y'
        // WS-CICS-RESP-CDS, :29-33
        int wsCicsResp1Cd;
        int wsCicsResp2Cd;
        String wsCicsResp1CdD = "00000000";             // PIC 9(08) VALUE ZERO
        String wsCicsResp2CdD = "00000000";
        // MQ fields, :42-57. Fields without VALUE: each is written before it is read, except MQ-MSG-COUNT (below)
        String mqQueue = Text.spaces(48);
        String mqQueueReply = Text.spaces(48);
        int mqHconn;
        int mqConditionCode;
        int mqReasonCode;
        int mqHobj;
        int mqOptions;
        int mqBufferLength;
        String mqBuffer = Text.spaces(1000);
        int mqDataLength;
        String mqCorrelid = Text.spaces(24);
        String mqMsgId = Text.spaces(24);
        /** MQ-MSG-COUNT PIC 9(09), no VALUE: taken as zero, as for CODATE01; it is never read. */
        long mqMsgCount;
        String saveCorelid = Text.spaces(24);
        String saveMsgid = Text.spaces(24);
        String saveReply2q = Text.spaces(48);
        // MQ-ERR-DISPLAY, :58-67 (FILLERs of two spaces between the fields)
        String mqErrorPara = Text.spaces(25);
        String mqApplReturnMessage = Text.spaces(25);
        String mqApplConditionCode = "00";              // PIC 9(02)
        String mqApplReasonCode = "00000";              // PIC 9(05)
        String mqApplQueueName = Text.spaces(48);
        // the MQ structures, :68-91
        final Mqgmo mqGetMessageOptions = new Mqgmo();                    // COPY CMQGMOV
        final Mqpmo mqPutMessageOptions = new Mqpmo();                    // COPY CMQPMOV
        final Mqmd mqMessageDescriptor = new Mqmd();                      // COPY CMQMDV
        final Mqod mqObjectDescriptor = new Mqod();                       // COPY CMQODV
        final Mqtm mqGetQueueMessage = new Mqtm();                        // COPY CMQTML
        // QUEUE-INFO, :92-96
        String qmgrName = Text.spaces(48);
        String inputQueueName = Text.spaces(48);
        String replyQueueName = Text.spaces(48);
        String errorQueueName = Text.spaces(48);
        // :98-108
        int inputQueueHandle;
        int outputQueueHandle;
        int errorQueueHandle;
        int qmgrHandleConn;
        String queueMessage = Text.spaces(1000);
        String requestMessage = Text.spaces(1000);
        String replyMessage = Text.spaces(1000);
        String errorMessage = Text.spaces(1000);
        /** REQUEST-MSG-COPY (:109-112): WS-FUNC X(04), WS-KEY 9(11), WS-FILLER X(985), as one 1000-character group. */
        String requestMsgCopy = Text.spaces(4) + "0".repeat(11) + Text.spaces(985);
        // WS-VARIABLES, :114-128
        int wsRespCd;
        int wsReasCd;
        /** WS-CARD-RID-ACCT-ID PIC 9(11) and its REDEFINES WS-CARD-RID-ACCT-ID-X X(11) (:124-127): the eleven digits. */
        String wsCardRidAcctId = "0".repeat(11);
        // WS-ACCT-RESPONSE, :130-169: the labels keep their VALUE, the data fields start at ZEROES or SPACES
        String wsAcctId = "0".repeat(11);
        String wsAcctActiveStatus = Text.spaces(1);
        String wsAcctCurrBal = zoned(BigDecimal.ZERO);
        String wsAcctCreditLimit = zoned(BigDecimal.ZERO);
        String wsAcctCashCreditLimit = zoned(BigDecimal.ZERO);
        String wsAcctOpenDate = Text.spaces(10);
        String wsAcctExpiraionDate = Text.spaces(10);
        String wsAcctReissueDate = Text.spaces(10);
        String wsAcctCurrCycCredit = zoned(BigDecimal.ZERO);
        String wsAcctCurrCycDebit = zoned(BigDecimal.ZERO);
        String wsAcctGroupId = Text.spaces(10);

        final Task task;
        final MqCalls mq;

        Run(Task task) {
            this.task = task;
            this.mq = new MqCalls(task, "MQ-REASON-CODE");
        }

        boolean noMoreMsgs() {
            return wsMqMsgFlag.equals("Y");
        }

        String mqErrDisplay() {
            return mqErrorPara + "  " + mqApplReturnMessage + "  " + mqApplConditionCode + "  " + mqApplReasonCode + "  " + mqApplQueueName;
        }

        String wsFunc() {
            return requestMsgCopy.substring(0, 4);
        }

        String wsKey() {
            return requestMsgCopy.substring(4, 15);
        }

        /** WS-ACCT-RESPONSE (:130-169), 252 characters. */
        String wsAcctResponse() {
            return "ACCOUNT ID : " + wsAcctId
                    + "ACCOUNT STATUS : " + wsAcctActiveStatus
                    + "BALANCE : " + wsAcctCurrBal
                    + "CREDIT LIMIT : " + wsAcctCreditLimit
                    + "CASH LIMIT : " + wsAcctCashCreditLimit
                    + "OPEN DATE : " + wsAcctOpenDate
                    + "EXPR DATE : " + wsAcctExpiraionDate
                    + "REIS DATE : " + wsAcctReissueDate
                    + "CREDIT BAL : " + wsAcctCurrCycCredit
                    + "DEBIT BAL : " + wsAcctCurrCycDebit
                    + "GROUP ID : " + wsAcctGroupId;
        }

        // ------------------------------------------------------------ 1000-CONTROL, COACCT01.cbl:178-220
        void control1000() {
            inputQueueName = Text.spaces(48);                       // MOVE SPACES TO INPUT-QUEUE-NAME
            qmgrName = Text.spaces(48);                             //                QMGR-NAME
            queueMessage = Text.spaces(1000);                       //                QUEUE-MESSAGE

            // INITIALIZE MQ-ERR-DISPLAY: alphanumeric to spaces, numeric to zeros, FILLERs untouched
            mqErrorPara = Text.spaces(25);
            mqApplReturnMessage = Text.spaces(25);
            mqApplConditionCode = "00";
            mqApplReasonCode = "00000";
            mqApplQueueName = Text.spaces(48);

            openErrorQueue2100();
            // EXEC CICS RETRIEVE INTO(MQTM) RESP(WS-CICS-RESP1-CD) RESP2(WS-CICS-RESP2-CD)
            Mqtm.Retrieved retrieved = mqGetQueueMessage.retrieve(task);
            wsCicsResp1Cd = retrieved.resp();
            wsCicsResp2Cd = retrieved.forced().map(f -> f.detail().get("WS-CICS-RESP2-CD"))
                    .map(v -> Integer.parseInt(v.strip().replaceFirst("^\\+", ""))).orElse(Cics.resp2(retrieved.forced()));
            if (wsCicsResp1Cd == Dfhresp.NORMAL) {
                inputQueueName = mqGetQueueMessage.qName;          // MOVE MQTM-QNAME TO INPUT-QUEUE-NAME
                replyQueueName = Text.move("CARD.DEMO.REPLY.ACCT", 48);
            } else {
                mqErrorPara = Text.move("CICS RETREIVE", 25);      // sic, :200
                wsCicsResp1CdD = unsigned(wsCicsResp1Cd, 8);       // MOVE WS-CICS-RESP1-CD TO WS-CICS-RESP1-CD-D
                // MOVE WS-CICS-RESP2-CD TO WS-CICS-RESP2-CD (:202): to itself, WS-CICS-RESP2-CD-D keeps its zeros
                // STRING 'RESP: ', WS-CICS-RESP1-CD-D, WS-CICS-RESP2-CD-D, 'END' DELIMITED BY SIZE INTO MQ-APPL-RETURN-MESSAGE
                mqApplReturnMessage = StringStatement.string().delimitedBySize("RESP: ", wsCicsResp1CdD, wsCicsResp2CdD, "END")
                        .into(mqApplReturnMessage);
                error9000();
                termination8000();
            }

            openInputQueue2300();
            openOutputQueue2400();
            getRequest3000();
            while (!noMoreMsgs()) {                                // PERFORM 4000-MAIN-PROCESS UNTIL NO-MORE-MSGS
                mainProcess4000();
            }
            termination8000();
        }

        // ------------------------------------------------------------ 2300-OPEN-INPUT-QUEUE, :222-253
        void openInputQueue2300() {
            mqObjectDescriptor.objectQMgrName = Text.spaces(48);
            mqObjectDescriptor.objectName = inputQueueName;
            mqOptions = MqConstants.MQOO_INPUT_SHARED + MqConstants.MQOO_SAVE_ALL_CONTEXT + MqConstants.MQOO_FAIL_IF_QUIESCING;
            mqopen();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
                inputQueueHandle = mqHobj;
                wsReplyQueueSts = "Y";                              // SET REPLY-QUEUE-OPEN TO TRUE (sic, :245)
            } else {
                moveCodes();
                mqApplQueueName = inputQueueName;
                mqApplReturnMessage = Text.move("INP MQOPEN ERR", 25);
                error9000();
                termination8000();
            }
        }

        // ------------------------------------------------------------ 2400-OPEN-OUTPUT-QUEUE, :255-287
        void openOutputQueue2400() {
            mqObjectDescriptor.objectQMgrName = Text.spaces(48);
            mqObjectDescriptor.objectName = replyQueueName;
            mqOptions = MqConstants.MQOO_OUTPUT + MqConstants.MQOO_PASS_ALL_CONTEXT + MqConstants.MQOO_FAIL_IF_QUIESCING;
            mqopen();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
                outputQueueHandle = mqHobj;
                wsRespQueueSts = "Y";                               // SET RESP-QUEUE-OPEN TO TRUE
            } else {
                moveCodes();
                mqApplQueueName = replyQueueName;
                mqApplReturnMessage = Text.move("OUT MQOPEN ERR", 25);
                error9000();
                termination8000();
            }
        }

        // ------------------------------------------------------------ 2100-OPEN-ERROR-QUEUE, :289-323
        void openErrorQueue2100() {
            errorQueueName = Text.move("CARD.DEMO.ERROR", 48);
            mqObjectDescriptor.objectQMgrName = Text.spaces(48);
            mqObjectDescriptor.objectName = errorQueueName;
            mqOptions = MqConstants.MQOO_OUTPUT + MqConstants.MQOO_PASS_ALL_CONTEXT + MqConstants.MQOO_FAIL_IF_QUIESCING;
            mqopen();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
                errorQueueHandle = mqHobj;
                wsErrQueueSts = "Y";                                // SET ERR-QUEUE-OPEN TO TRUE
            } else {
                moveCodes();
                mqApplQueueName = errorQueueName;
                mqApplReturnMessage = Text.move("ERR MQOPEN ERR", 25);
                Display.display(mqErrDisplay());                    // DISPLAY MQ-ERR-DISPLAY
                termination8000();
            }
        }

        /** CALL 'MQOPEN' USING QMGR-HANDLE-CONN MQ-OBJECT-DESCRIPTOR MQ-OPTIONS MQ-HOBJ MQ-CONDITION-CODE MQ-REASON-CODE. */
        void mqopen() {
            MqCalls.Handled h = mq.mqopen(qmgrHandleConn, mqObjectDescriptor, mqOptions);
            mqHobj = h.hobj();
            mqConditionCode = h.answer().compCode();
            mqReasonCode = h.answer().reason();
        }

        // ------------------------------------------------------------ 4000-MAIN-PROCESS, :325-332
        void mainProcess4000() {
            task.unitOfWork().commit();                             // EXEC CICS SYNCPOINT
            getRequest3000();
        }

        // ------------------------------------------------------------ 3000-GET-REQUEST, :334-388
        void getRequest3000() {
            mqGetMessageOptions.waitInterval = 5000;
            mqCorrelid = Text.spaces(24);
            mqMsgId = Text.spaces(24);
            mqQueue = inputQueueName;
            mqHobj = inputQueueHandle;
            mqBufferLength = 1000;
            mqMessageDescriptor.msgId = MqConstants.MQMI_NONE;
            mqMessageDescriptor.correlId = MqConstants.MQCI_NONE;
            requestMsgCopy = Text.spaces(4) + "0".repeat(11) + Text.spaces(985);   // INITIALIZE ... REPLACING NUMERIC BY ZEROES
            mqGetMessageOptions.options = MqConstants.MQGMO_SYNCPOINT + MqConstants.MQGMO_FAIL_IF_QUIESCING
                    + MqConstants.MQGMO_CONVERT + MqConstants.MQGMO_WAIT;

            // CALL 'MQGET' USING MQ-HCONN MQ-HOBJ MQ-MESSAGE-DESCRIPTOR MQ-GET-MESSAGE-OPTIONS MQ-BUFFER-LENGTH MQ-BUFFER
            //                    MQ-DATA-LENGTH MQ-CONDITION-CODE MQ-REASON-CODE
            MqCalls.Got got = mq.mqget(mqHconn, mqHobj, mqMessageDescriptor, mqGetMessageOptions, mqBufferLength);
            mqConditionCode = got.answer().compCode();
            mqReasonCode = got.answer().reason();
            String data = Optional.ofNullable(got.answer().detail().get("MQ-BUFFER")).orElse(got.data());
            if (data != null) {                                    // the get writes the message at the start of the buffer
                mqBuffer = data.length() >= 1000 ? data.substring(0, 1000) : data + mqBuffer.substring(data.length());
            }
            String length = got.answer().detail().get("MQ-DATA-LENGTH");
            mqDataLength = length != null ? Integer.parseInt(length.strip()) : data != null ? got.dataLength() : mqDataLength;

            if (mqConditionCode == MqConstants.MQCC_OK) {
                mqMsgId = mqMessageDescriptor.msgId;
                mqCorrelid = mqMessageDescriptor.correlId;
                mqQueueReply = mqMessageDescriptor.replyToQ;
                moveCodes();
                requestMessage = mqBuffer;
                saveCorelid = mqCorrelid;
                saveReply2q = mqQueueReply;
                saveMsgid = mqMsgId;
                requestMsgCopy = requestMessage;
                processRequestReply4000();
                mqMsgCount = (mqMsgCount + 1) % 1_000_000_000L;   // ADD 1 TO MQ-MSG-COUNT, PIC 9(09)
            } else {
                if (mqReasonCode == MqConstants.MQRC_NO_MSG_AVAILABLE) {
                    wsMqMsgFlag = "Y";                              // SET NO-MORE-MSGS TO TRUE
                } else {
                    moveCodes();
                    mqApplQueueName = inputQueueName;
                    mqApplReturnMessage = Text.move("INP MQGET ERR:", 25);
                    error9000();
                    termination8000();
                }
            }
        }

        // ------------------------------------------------------------ 4000-PROCESS-REQUEST-REPLY, :390-460
        void processRequestReply4000() {
            replyMessage = Text.spaces(1000);
            // INITIALIZE WS-DATE-TIME REPLACING NUMERIC BY ZEROES: the date fields are never read afterwards

            if (wsFunc().equals("INQA") && wsKeyAboveZero()) {
                wsCardRidAcctId = wsKeyDigits();                    // MOVE WS-KEY TO WS-CARD-RID-ACCT-ID
                // EXEC CICS READ DATASET(LIT-ACCTFILENAME) RIDFLD(WS-CARD-RID-ACCT-ID-X) KEYLENGTH(11) INTO(ACCOUNT-RECORD)
                //      LENGTH(300) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
                Optional<Responses.Forced> forced = task.responses().at("READ", LIT_ACCTFILENAME);
                Optional<Account> accountRecord = Optional.empty();
                if (performed(forced)) {
                    FileResult<Account> r = AccountFiles.acctData(task.database(), LIT_ACCTFILENAME.strip(), task.files())
                            .read(Long.parseLong(wsCardRidAcctId));
                    accountRecord = r.record();
                    wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
                } else {
                    wsRespCd = Cics.resp(forced.get());
                }
                wsReasCd = Cics.resp2(forced);

                if (wsRespCd == Dfhresp.NORMAL) {
                    Account a = accountRecord.orElseThrow(() -> new IllegalStateException(
                            "READ " + LIT_ACCTFILENAME.strip() + " answered NORMAL without a record for " + wsCardRidAcctId));
                    wsAcctId = NumericEdit.format(BigDecimal.valueOf(a.accountId()), "9(11)");   // MOVE ACCT-ID
                    wsAcctActiveStatus = Text.move(a.activeStatus(), 1);
                    wsAcctCurrBal = zoned(a.currentBalance());
                    wsAcctCreditLimit = zoned(a.creditLimit());
                    wsAcctCashCreditLimit = zoned(a.cashCreditLimit());
                    wsAcctOpenDate = Text.move(a.openDate(), 10);
                    wsAcctExpiraionDate = Text.move(a.expirationDate(), 10);
                    wsAcctReissueDate = Text.move(a.reissueDate(), 10);
                    wsAcctCurrCycCredit = zoned(a.currentCycleCredit());
                    wsAcctCurrCycDebit = zoned(a.currentCycleDebit());
                    wsAcctGroupId = Text.move(a.groupId(), 10);
                    replyMessage = Text.move(wsAcctResponse(), 1000);      // MOVE WS-ACCT-RESPONSE TO REPLY-MESSAGE
                    putReply4100();
                } else if (wsRespCd == Dfhresp.NOTFND) {
                    // STRING 'INVALID REQUEST PARAMETERS ' 'ACCT ID : ' WS-KEY DELIMITED BY SIZE INTO REPLY-MESSAGE
                    replyMessage = StringStatement.string().delimitedBySize("INVALID REQUEST PARAMETERS ", "ACCT ID : ", wsKey())
                            .into(replyMessage);
                    putReply4100();
                } else {
                    mqApplConditionCode = unsigned(wsRespCd, 2);   // MOVE WS-RESP-CD TO MQ-APPL-CONDITION-CODE
                    mqApplReasonCode = unsigned(wsReasCd, 5);      // MOVE WS-REAS-CD TO MQ-APPL-REASON-CODE
                    mqApplQueueName = inputQueueName;               // the input queue's name (:441)
                    mqApplReturnMessage = Text.move("ERROR WHILE READING ACCTFILE", 25);
                    error9000();
                    termination8000();
                }
            } else {
                // STRING 'INVALID REQUEST PARAMETERS ' 'ACCT ID : ' WS-KEY 'FUNCTION : ' WS-FUNC DELIMITED BY SIZE
                //        INTO REPLY-MESSAGE
                replyMessage = StringStatement.string()
                        .delimitedBySize("INVALID REQUEST PARAMETERS ", "ACCT ID : ", wsKey(), "FUNCTION : ", wsFunc())
                        .into(replyMessage);
                putReply4100();
            }
        }

        /**
         * {@code WS-KEY > ZEROES} (:393): a numeric comparison of the PIC 9(11) DISPLAY field, which holds the characters
         * of the request. A key that is not zoned digits is invalid data for the comparison: the task stops there
         * (decision of the pull request; on z/OS a data exception, not verified by execution).
         */
        boolean wsKeyAboveZero() {
            return keyValue().signum() > 0;
        }

        /** MOVE WS-KEY TO WS-CARD-RID-ACCT-ID: unsigned to unsigned, the eleven digits of the value. */
        String wsKeyDigits() {
            return NumericEdit.format(keyValue(), "9(11)");
        }

        private BigDecimal keyValue() {
            return CODEC.decode(WS_KEY, CodePage.CP037.encode(wsKey())).orThrow().abs();
        }

        // ------------------------------------------------------------ 4100-PUT-REPLY, :462-499
        void putReply4100() {
            mqBuffer = replyMessage;
            mqBufferLength = 1000;
            mqMessageDescriptor.msgId = saveMsgid;
            mqMessageDescriptor.correlId = saveCorelid;
            mqMessageDescriptor.format = MqConstants.MQFMT_STRING;
            mqMessageDescriptor.codedCharSetId = MqConstants.MQCCSI_Q_MGR;
            mqPutMessageOptions.options = MqConstants.MQPMO_SYNCPOINT + MqConstants.MQPMO_DEFAULT_CONTEXT + MqConstants.MQPMO_FAIL_IF_QUIESCING;

            MqCalls.Answer a = mq.mqput(mqHconn, outputQueueHandle, mqMessageDescriptor, mqPutMessageOptions, mqBufferLength, mqBuffer);
            mqConditionCode = a.compCode();
            mqReasonCode = a.reason();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
            } else {
                moveCodes();
                mqApplQueueName = replyQueueName;
                mqApplReturnMessage = Text.move("MQPUT ERR", 25);
                error9000();
                termination8000();
            }
        }

        // ------------------------------------------------------------ 9000-ERROR, :501-537
        void error9000() {
            errorMessage = Text.move(mqErrDisplay(), 1000);         // MOVE MQ-ERR-DISPLAY TO ERROR-MESSAGE
            mqBuffer = errorMessage;
            mqBufferLength = 1000;
            mqMessageDescriptor.format = MqConstants.MQFMT_STRING;
            mqMessageDescriptor.codedCharSetId = MqConstants.MQCCSI_Q_MGR;
            mqPutMessageOptions.options = MqConstants.MQPMO_SYNCPOINT + MqConstants.MQPMO_DEFAULT_CONTEXT + MqConstants.MQPMO_FAIL_IF_QUIESCING;

            MqCalls.Answer a = mq.mqput(mqHconn, errorQueueHandle, mqMessageDescriptor, mqPutMessageOptions, mqBufferLength, mqBuffer);
            mqConditionCode = a.compCode();
            mqReasonCode = a.reason();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
            } else {
                moveCodes();
                mqApplQueueName = errorQueueName;
                mqApplReturnMessage = Text.move("MQPUT ERR", 25);
                Display.display(mqErrDisplay());                    // DISPLAY MQ-ERR-DISPLAY
                termination8000();
            }
        }

        // ------------------------------------------------------------ 8000-TERMINATION, :538-550
        void termination8000() {
            if (wsReplyQueueSts.equals("Y")) {                     // IF REPLY-QUEUE-OPEN
                closeInputQueue5000();
            }
            if (wsRespQueueSts.equals("Y")) {                      // IF RESP-QUEUE-OPEN
                closeOutputQueue5100();
            }
            if (wsErrQueueSts.equals("Y")) {                       // IF ERR-QUEUE-OPEN
                closeErrorQueue5200();
            }
            throw new TaskEnd();                                    // EXEC CICS RETURN; GOBACK is never reached
        }

        // ------------------------------------------------------------ 5000-CLOSE-INPUT-QUEUE, :552-572
        void closeInputQueue5000() {
            mqQueue = inputQueueName;
            mqHobj = inputQueueHandle;
            mqOptions = MqConstants.MQCO_NONE;
            mqclose();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
            } else {
                moveCodes();
                mqApplQueueName = inputQueueName;
                mqApplReturnMessage = Text.move("MQCLOSE ERR", 25);
                termination8000();                                  // the queue stays flagged open: closed again first
            }
        }

        // ------------------------------------------------------------ 5100-CLOSE-OUTPUT-QUEUE, :574-595
        void closeOutputQueue5100() {
            mqQueue = replyQueueName;
            mqHobj = outputQueueHandle;
            mqOptions = MqConstants.MQCO_NONE;
            mqclose();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
            } else {
                moveCodes();
                mqApplQueueName = inputQueueName;                   // the input queue's name (sic, :592)
                mqApplReturnMessage = Text.move("MQCLOSE ERR", 25);
                termination8000();
            }
        }

        // ------------------------------------------------------------ 5200-CLOSE-ERROR-QUEUE, :597-619
        void closeErrorQueue5200() {
            mqQueue = errorQueueName;
            mqHobj = errorQueueHandle;
            mqOptions = MqConstants.MQCO_NONE;
            mqclose();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
            } else {
                moveCodes();
                mqApplQueueName = errorQueueName;
                mqApplReturnMessage = Text.move("MQCLOSE ERR", 25);
                error9000();
                termination8000();
            }
        }

        /** CALL 'MQCLOSE' USING MQ-HCONN MQ-HOBJ MQ-OPTIONS MQ-CONDITION-CODE MQ-REASON-CODE. */
        void mqclose() {
            MqCalls.Handled h = mq.mqclose(mqHconn, mqHobj, mqOptions);
            mqHobj = h.hobj();
            mqConditionCode = h.answer().compCode();
            mqReasonCode = h.answer().reason();
        }

        /** MOVE MQ-CONDITION-CODE TO MQ-APPL-CONDITION-CODE, MOVE MQ-REASON-CODE TO MQ-APPL-REASON-CODE. */
        void moveCodes() {
            mqApplConditionCode = unsigned(mqConditionCode, 2);
            mqApplReasonCode = unsigned(mqReasonCode, 5);
        }

        /** A command with RESP is performed when no answer is forced or the forced answer is NORMAL (decision PC1). */
        private static boolean performed(Optional<Responses.Forced> forced) {
            return forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL;
        }
    }

    /**
     * MOVE of an amount S9(10)V99 of ACCOUNT-RECORD to the S9(10)V99 DISPLAY field of WS-ACCT-RESPONSE: twelve zoned
     * digits, the sign carried in the zone of the last one, as the characters the reply message holds (code page 037).
     */
    static String zoned(BigDecimal amount) {
        BigDecimal stored = Store.move(amount, S9_10_V99, CompilerProfile.PROVISIONAL);
        return CodePage.CP037.decode(CODEC.encode(S9_10_V99, stored));
    }

    /** MOVE of a binary number to an unsigned PIC 9(n) DISPLAY: the sign dropped, the low-order n digits. */
    static String unsigned(long value, int digits) {
        return NumericEdit.format(BigDecimal.valueOf(Math.abs(value) % BigDecimal.TEN.pow(digits).longValueExact()), "9(" + digits + ")");
    }
}
