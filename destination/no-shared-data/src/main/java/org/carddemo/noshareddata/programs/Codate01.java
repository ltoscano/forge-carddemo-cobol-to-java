package org.carddemo.noshareddata.programs;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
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
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;

/**
 * CODATE01 ({@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl}), transaction CDRD, started by the trigger of a request
 * queue: it gets every request on that queue and answers each with the system date and time on
 * {@code CARD.DEMO.REPLY.DATE}, whatever the request says; any failure is put on {@code CARD.DEMO.ERROR}. One task:
 * paragraphs and working-storage names are those of the source.
 *
 * <p>The copybooks of the source are the MQ structures of the shared core, package {@code org.carddemo.sharedcore.mq}:
 * CMQGMOV is {@link Mqgmo}, CMQPMOV {@link Mqpmo}, CMQMDV {@link Mqmd}, CMQODV {@link Mqod}, CMQV {@link MqConstants},
 * CMQTML {@link Mqtm}; the calls are {@link MqCalls}; ASKTIME and FORMATTIME are {@link CicsTime}, DISPLAY is
 * {@link Display}. <b>Excluded</b>: WS-VARIABLES (LIT-ACCTFILENAME, WS-RESP-CD, WS-REAS-CD,
 * {@code CODATE01.cbl:114-120}) and QUEUE-MESSAGE beyond its MOVE SPACES are declared and never read by the procedure
 * division.
 *
 * <p>Oddities of the source kept as they are: the input queue sets REPLY-QUEUE-OPEN and the reply queue
 * RESP-QUEUE-OPEN ({@code :194}, {@code :228}); RESP2 is moved to itself, so the error text shows RESP2 as zeros
 * ({@code :151}); a failing close performs 8000-TERMINATION again, which closes again from the first queue still flagged
 * open ({@code :476}, {@code :498}, {@code :522}); 5100 reports the input queue's name ({@code :496}); a failure to put
 * on the error queue DISPLAYs and terminates ({@code :438-439}).
 */
public final class Codate01 implements OnlineProgram {

    @Override
    public String name() {
        return "CODATE01";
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

    /** The working storage of one task ({@code CODATE01.cbl:11-120}; IS INITIAL: fresh at every call). */
    private static final class Run {
        // CODATE01.cbl:13-23
        String wsMqMsgFlag = "N";                       // 88 NO-MORE-MSGS VALUE 'Y'
        String wsRespQueueSts = "N";                    // 88 RESP-QUEUE-OPEN VALUE 'Y'
        String wsErrQueueSts = "N";                     // 88 ERR-QUEUE-OPEN VALUE 'Y'
        String wsReplyQueueSts = "N";                   // 88 REPLY-QUEUE-OPEN VALUE 'Y'
        // WS-CICS-RESP-CDS, :26-30
        int wsCicsResp1Cd;
        int wsCicsResp2Cd;
        String wsCicsResp1CdD = "00000000";             // PIC 9(08) VALUE ZERO
        String wsCicsResp2CdD = "00000000";
        // WS-DATE-TIME, :35-38
        long wsAbsTime;
        String wsMmddyyyy = Text.spaces(10);
        String wsTime = Text.spaces(8);
        // MQ fields, :42-67. Fields without VALUE: what IS INITIAL leaves in them is not stated by the source; each is
        // written before it is read, except MQ-MSG-COUNT (below)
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
        /** MQ-MSG-COUNT PIC 9(09), no VALUE: taken as zero, as the scenarios state it (given.platform); it is never read. */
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
        // the MQ structures, :70-90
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

        // ------------------------------------------------------------ 1000-CONTROL, CODATE01.cbl:127-169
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
                replyQueueName = Text.move("CARD.DEMO.REPLY.DATE", 48);
            } else {
                mqErrorPara = Text.move("CICS RETRIEVE", 25);
                wsCicsResp1CdD = unsigned(wsCicsResp1Cd, 8);       // MOVE WS-CICS-RESP1-CD TO WS-CICS-RESP1-CD-D
                // MOVE WS-CICS-RESP2-CD TO WS-CICS-RESP2-CD (:151): to itself, WS-CICS-RESP2-CD-D keeps its zeros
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

        // ------------------------------------------------------------ 2300-OPEN-INPUT-QUEUE, :171-202
        void openInputQueue2300() {
            mqObjectDescriptor.objectQMgrName = Text.spaces(48);
            mqObjectDescriptor.objectName = inputQueueName;
            mqOptions = MqConstants.MQOO_INPUT_SHARED + MqConstants.MQOO_SAVE_ALL_CONTEXT + MqConstants.MQOO_FAIL_IF_QUIESCING;
            mqopen();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
                inputQueueHandle = mqHobj;
                wsReplyQueueSts = "Y";                              // SET REPLY-QUEUE-OPEN TO TRUE (sic)
            } else {
                moveCodes();
                mqApplQueueName = inputQueueName;
                mqApplReturnMessage = Text.move("INP MQOPEN ERR", 25);
                error9000();
                termination8000();
            }
        }

        // ------------------------------------------------------------ 2400-OPEN-OUTPUT-QUEUE, :204-236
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

        // ------------------------------------------------------------ 2100-OPEN-ERROR-QUEUE, :238-271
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

        // ------------------------------------------------------------ 4000-MAIN-PROCESS, :274-280
        void mainProcess4000() {
            task.unitOfWork().commit();                             // EXEC CICS SYNCPOINT
            getRequest3000();
        }

        // ------------------------------------------------------------ 3000-GET-REQUEST, :283-337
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

        // ------------------------------------------------------------ 4000-PROCESS-REQUEST-REPLY, :339-364
        void processRequestReply4000() {
            replyMessage = Text.spaces(1000);
            wsAbsTime = 0;                                         // INITIALIZE WS-DATE-TIME REPLACING NUMERIC BY ZEROES
            wsMmddyyyy = Text.spaces(10);
            wsTime = Text.spaces(8);

            // EXEC CICS ASKTIME ABSTIME(WS-ABS-TIME): milliseconds since 1 January 1900, local time of the region
            wsAbsTime = CicsTime.askTime(task.clock());
            // EXEC CICS FORMATTIME ABSTIME(WS-ABS-TIME) MMDDYYYY(WS-MMDDYYYY) DATESEP('-') TIME(WS-TIME) TIMESEP
            CicsTime.FormatTime t = CicsTime.formatTime(wsAbsTime).dateSep('-').timeSep();
            wsMmddyyyy = Text.move(t.mmddyyyy(), 10);              // WS-MMDDYYYY PIC X(10)
            wsTime = Text.move(t.time(), 8);                       // WS-TIME PIC X(8); TIMESEP without a value: ':'

            // STRING 'SYSTEM DATE : ' WS-MMDDYYYY 'SYSTEM TIME : ' WS-TIME DELIMITED BY SIZE INTO REPLY-MESSAGE
            replyMessage = StringStatement.string().delimitedBySize("SYSTEM DATE : ", wsMmddyyyy, "SYSTEM TIME : ", wsTime)
                    .into(replyMessage);
            putReply4100();
        }

        // ------------------------------------------------------------ 4100-PUT-REPLY, :366-403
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

        // ------------------------------------------------------------ 9000-ERROR, :405-441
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

        // ------------------------------------------------------------ 8000-TERMINATION, :442-454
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

        // ------------------------------------------------------------ 5000-CLOSE-INPUT-QUEUE, :456-477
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

        // ------------------------------------------------------------ 5100-CLOSE-OUTPUT-QUEUE, :478-499
        void closeOutputQueue5100() {
            mqQueue = replyQueueName;
            mqHobj = outputQueueHandle;
            mqOptions = MqConstants.MQCO_NONE;
            mqclose();
            if (mqConditionCode == MqConstants.MQCC_OK) {
                moveCodes();
            } else {
                moveCodes();
                mqApplQueueName = inputQueueName;                   // the input queue's name (sic, :496)
                mqApplReturnMessage = Text.move("MQCLOSE ERR", 25);
                termination8000();
            }
        }

        // ------------------------------------------------------------ 5200-CLOSE-ERROR-QUEUE, :501-523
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
    }

    /** MOVE of a binary number to an unsigned PIC 9(n) DISPLAY: the sign dropped, the low-order n digits. */
    static String unsigned(long value, int digits) {
        return NumericEdit.format(BigDecimal.valueOf(Math.abs(value) % BigDecimal.TEN.pow(digits).longValueExact()), "9(" + digits + ")");
    }
}
