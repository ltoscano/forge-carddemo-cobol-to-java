package org.carddemo.authorizations.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.ForcedIoArea;
import org.carddemo.authorizations.data.PsbScheduler;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.online.AbendRoutine;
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
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * COPAUS1C, "Detail View of an Authorization Message" ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl},
 * 604 lines), transaction CPVD, map COPAU1A of map set COPAU01. COPAUS0C transfers to it with the account and the key
 * of the authorization selected in the commarea; it reads the summary of the account (GU PAUTSUM0) and the selected
 * detail under it (GNP PAUTDTL1 qualified by its key) in the IMS database DBPAUTP0 and shows the detail. PF8 shows the
 * next detail under the same summary (an unqualified GNP), PF5 marks the authorization as fraud or removes the mark:
 * it LINKs to COPAUS2C, which records it in the DB2 table AUTHFRDS, then replaces the detail with the record COPAUS2C
 * gave back (REPL) and takes a syncpoint, or rolls back. PF3 returns to COPAUS0C. One task of the pseudo-conversation:
 * paragraph and working-storage names are those of the source.
 *
 * <p>Copybooks: COCOM01Y is {@link CardDemoCommarea}, extended by CDEMO-CPVD-INFO ({@code :110-120}) in
 * {@link #COMMAREA}; COPAU01 is {@link SymbolicMap} {@code COPAU1A}; COTTL01Y {@link CcdaScreenTitle}; CSDAT01Y
 * {@link WsDateTime}; CSMSG01Y {@link CcdaCommonMessages}; CIPAUSMY and CIPAUDTY (PENDING-AUTH-SUMMARY,
 * PENDING-AUTH-DETAILS) are the I/O areas of the segments, laid out by {@link RecordLayout}
 * ({@code COPAUS1C:PENDING-AUTH-SUMMARY}, {@code COPAUS1C:PENDING-AUTH-DETAILS}) and read and written through the
 * context's data access {@link Dbpautp0#onlineCommands}; WS-FRAUD-DATA ({@code :93-104}) is laid out by
 * {@code COPAUS1C:WS-FRAUD-DATA}; the LINK is {@link Cics#link}. <b>Excluded</b>: CSMSG02Y (ABEND-DATA, never referenced
 * by this program), DFHAID and DFHBMSCA beyond the keys and the two colours used, WS-RESP-CD and WS-REAS-CD (never set:
 * the RECEIVE and the LINK say NOHANDLE), WS-PGM-AUTH-SMRY's twin names, the summary fields (the program reads none of
 * them: it only positions on the summary).
 *
 * <p>Oddities of the source kept as they are (see the pull request): an error on SCHD, GU or GNP sends the map at once
 * and the program goes on, so the task may send twice ({@code :461, :487, :601}); a read error leaves AUTHS-EOF as it
 * was, so after a failed GU the GNP is still issued ({@code :446-464}); the STRING of an error message does not clear
 * WS-MESSAGE ({@code :455-460}); PF5 and PF8 read with no check of the commarea ({@code :231-234, :270-273}); PF8 at
 * the end leaves the map as received and sends it without ERASE ({@code :281-284}); PF5 that fails shows the detail
 * with the fraud flag toggled in storage, not as the database holds it ({@code :236-242, :264-265}).
 */
public final class COPAUS1C implements OnlineProgram {

    /** WS-PGM-AUTH-DTL, WS-PGM-AUTH-SMRY, WS-PGM-AUTH-FRAUD, WS-CICS-TRANID ({@code :33-36}). */
    static final String WS_PGM_AUTH_DTL = "COPAUS1C";
    static final String WS_PGM_AUTH_SMRY = "COPAUS0C";
    static final String WS_PGM_AUTH_FRAUD = "COPAUS2C";
    static final String WS_CICS_TRANID = "CPVD";
    /** PSB-NAME ({@code :76}). */
    static final String PSB_NAME = "PSBPAUTB";
    /** The map ({@code :382-383}). */
    static final String COPAU1A = "COPAU1A";

    static final String CDEMO_CPVD_PAU_SELECTED = "CDEMO-CPVD-PAU-SELECTED";
    static final String CDEMO_CPVD_FRAUD_DATA = "CDEMO-CPVD-FRAUD-DATA";

    /** CARDDEMO-COMMAREA as this program extends it: {@code COPY COCOM01Y} followed by CDEMO-CPVD-INFO ({@code :109-120}). */
    static final Commarea.Layout COMMAREA = CardDemoCommarea.LAYOUT
            .with(Commarea.Field.alphanumeric("CDEMO-CPVD-PAU-SEL-FLG", 1))                                    // :111
            .with(Commarea.Field.alphanumeric(CDEMO_CPVD_PAU_SELECTED, 8))                                     // :112
            .with(Commarea.Field.alphanumeric("CDEMO-CPVD-PAUKEY-PREV-PG", 8).occurs(20))                      // :113
            .with(Commarea.Field.alphanumeric("CDEMO-CPVD-PAUKEY-LAST", 8))                                    // :114
            .with(Commarea.Field.of("CDEMO-CPVD-PAGE-NUM", "S9(04)", Usage.COMP))                               // :115
            .with(Commarea.Field.alphanumeric("CDEMO-CPVD-NEXT-PAGE-FLG", 1).withValue("N"))                   // :116
            .with(Commarea.Field.alphanumeric("CDEMO-CPVD-AUTH-KEYS", 8).occurs(5))                            // :119
            .with(Commarea.Field.alphanumeric(CDEMO_CPVD_FRAUD_DATA, 100));                                    // :120

    static final RecordLayout SUMMARY = RecordLayout.of("COPAUS1C:PENDING-AUTH-SUMMARY");
    static final RecordLayout DETAILS = RecordLayout.of("COPAUS1C:PENDING-AUTH-DETAILS");
    static final RecordLayout FRAUD_DATA = RecordLayout.of("COPAUS1C:WS-FRAUD-DATA");

    /** WS-DECLINE-REASON-TABLE ({@code :57-73}): DECL-CODE X(4), DECL-DESC X(16), ascending on the code. */
    static final Map<String, String> WS_DECLINE_REASON_TAB = declineReasons();

    /** The picture of WS-AUTH-AMT ({@code :52}). */
    static final String WS_AUTH_AMT_PICTURE = "-zzzzzzz9.99";

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    @Override
    public String name() {
        return WS_PGM_AUTH_DTL;
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.mainPara();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (Abend a) {
            // a DL/I status the command interface does not return (CommandInterface): what was sent stays sent (PC8)
            throw new Abend(a.code(), a.timing(), new Reply(List.copyOf(run.sends), Optional.empty(), Map.of(), List.of(), 0));
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task ({@code COPAUS1C.cbl:30-150}) and what the task sends. */
    private static final class Run {
        // WS-VARIABLES, :32-54. A field without VALUE starts at LOW-VALUES (decision RA3, the model of the translations)
        String wsMessage = Text.spaces(80);                     // X(80) VALUE SPACES
        String wsErrFlg = "N";                                  // 88 ERR-FLG-ON 'Y', ERR-FLG-OFF 'N'
        String wsAuthsEof = "N";                                // 88 AUTHS-EOF 'Y', AUTHS-NOT-EOF 'N'
        String wsSendEraseFlg = "Y";                            // 88 SEND-ERASE-YES 'Y', SEND-ERASE-NO 'N'
        /** WS-ACCT-ID 9(11): the bytes of CDEMO-ACCT-ID (a MOVE of 9(11) to 9(11)), and the value its MOVE to PA-ACCT-ID gives. */
        String wsAcctId = Text.lowValues(11);
        BigDecimal wsAcctIdPacked = BigDecimal.ZERO;
        String wsAuthKey = Text.lowValues(8);                   // X(08)
        String wsAuthAmt = Text.lowValues(WS_AUTH_AMT_PICTURE.length());
        String wsAuthDate = "00/00/00";                         // X(08) VALUE '00/00/00'
        String wsAuthTime = "00:00:00";                         // X(08) VALUE '00:00:00'

        // WS-IMS-VARIABLES, :75-91
        String imsReturnCode = Text.lowValues(2);
        String wsImsPsbSchdFlg = Text.lowValues(1);             // 88 IMS-PSB-SCHD 'Y', IMS-PSB-NOT-SCHD 'N'

        // WS-FRAUD-DATA, :93-104: the area passed to COPAUS2C
        byte[] wsFraudData = new byte[FRAUD_DATA.length()];

        // PENDING-AUTH-SUMMARY, PENDING-AUTH-DETAILS (:141-146): the I/O areas of the segments
        byte[] pendingAuthSummary = new byte[SUMMARY.length()];
        byte[] pendingAuthDetails = new byte[DETAILS.length()];

        final Commarea carddemoCommarea = COMMAREA.newArea();
        final SymbolicMap copau1a = SymbolicMap.of(COPAU1A);
        final WsDateTime wsDateTime = new WsDateTime();

        final Task task;
        final PsbScheduler psb;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            this.psb = Dbpautp0.onlineCommands(task.database(), task.unitOfWork(), task.responses());
        }

        boolean errFlgOff() {
            return wsErrFlg.equals("N");
        }

        boolean authsEof() {
            return wsAuthsEof.equals("Y");
        }

        boolean authsNotEof() {
            return wsAuthsEof.equals("N");
        }

        /** 88 STATUS-OK VALUE '  ', 'FW' ({@code :80}). */
        boolean statusOk() {
            return imsReturnCode.equals("  ") || imsReturnCode.equals("FW");
        }

        /** 88 SEGMENT-NOT-FOUND 'GE', 88 END-OF-DB 'GB' ({@code :81, :84}). */
        boolean notFoundOrEndOfDb() {
            return imsReturnCode.equals("GE") || imsReturnCode.equals("GB");
        }

        // ------------------------------------------------------------ MAIN-PARA, :157-206
        void mainPara() {
            wsErrFlg = "N";                                     // SET ERR-FLG-OFF TO TRUE
            wsSendEraseFlg = "Y";                               // SET SEND-ERASE-YES TO TRUE

            wsMessage = Text.spaces(80);                        // MOVE SPACES TO WS-MESSAGE
            copau1a.move("ERRMSG", "");                         //                ERRMSGO OF COPAU1AO

            if (task.commarea().isEmpty()) {                    // IF EIBCALEN = 0
                carddemoCommarea.initialize();                  // INITIALIZE CARDDEMO-COMMAREA
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, WS_PGM_AUTH_SMRY);
                returnToPrevScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get()); // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
                carddemoCommarea.move(CDEMO_CPVD_FRAUD_DATA, "");                 // MOVE SPACES TO CDEMO-CPVD-FRAUD-DATA
                if (!carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER)) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);   // SET CDEMO-PGM-REENTER
                    processEnterKey();
                    sendAuthviewScreen();
                } else {
                    receiveAuthviewScreen();
                    switch (aid()) {
                        case "ENTER" -> {
                            processEnterKey();
                            sendAuthviewScreen();
                        }
                        case "PF3" -> {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, WS_PGM_AUTH_SMRY);
                            returnToPrevScreen();
                        }
                        case "PF5" -> {
                            markAuthFraud();
                            sendAuthviewScreen();
                        }
                        case "PF8" -> {
                            processPf8Key();
                            sendAuthviewScreen();
                        }
                        default -> {
                            processEnterKey();
                            wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                            sendAuthviewScreen();
                        }
                    }
                }
            }

            // EXEC CICS RETURN TRANSID(WS-CICS-TRANID) COMMAREA(CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_CICS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        /** EIBAID; a task started without a key matches no WHEN but OTHER. */
        private String aid() {
            return task.stimulus() instanceof Task.KeyPressed k ? k.aid().name() : "";
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, :208-228
        void processEnterKey() {
            copau1a.lowValues();                                // MOVE LOW-VALUES TO COPAU1AO
            String selected = carddemoCommarea.get(CDEMO_CPVD_PAU_SELECTED);
            // IF CDEMO-ACCT-ID IS NUMERIC AND CDEMO-CPVD-PAU-SELECTED NOT = SPACES AND LOW-VALUES
            if (carddemoCommarea.isNumeric(CardDemoCommarea.CDEMO_ACCT_ID) && !Text.isSpaces(selected) && !Text.isLowValues(selected)) {
                moveCdemoAcctIdToWsAcctId();
                wsAuthKey = selected;                           // MOVE CDEMO-CPVD-PAU-SELECTED TO WS-AUTH-KEY
                readAuthRecord();
                if (wsImsPsbSchdFlg.equals("Y")) {              // IF IMS-PSB-SCHD
                    wsImsPsbSchdFlg = "N";                      // SET IMS-PSB-NOT-SCHD TO TRUE
                    takeSyncpoint();
                }
            } else {
                wsErrFlg = "Y";                                 // SET ERR-FLG-ON TO TRUE
            }
            populateAuthDetails();
        }

        /** MOVE CDEMO-ACCT-ID TO WS-ACCT-ID, 9(11) to 9(11) ({@code :213, :231, :270}). */
        private void moveCdemoAcctIdToWsAcctId() {
            wsAcctId = carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_ACCT_ID, 11);
            // what the later MOVE WS-ACCT-ID TO PA-ACCT-ID (9(11) to S9(11) COMP-3, :436) gives from those same bytes
            wsAcctIdPacked = carddemoCommarea.moveToPacked(CardDemoCommarea.CDEMO_ACCT_ID, 11);
        }

        // ------------------------------------------------------------ MARK-AUTH-FRAUD, :230-266
        void markAuthFraud() {
            moveCdemoAcctIdToWsAcctId();                        // MOVE CDEMO-ACCT-ID TO WS-ACCT-ID
            wsAuthKey = carddemoCommarea.get(CDEMO_CPVD_PAU_SELECTED);    // MOVE CDEMO-CPVD-PAU-SELECTED TO WS-AUTH-KEY

            readAuthRecord();

            if (detailText("PA-AUTH-FRAUD").equals("F")) {      // IF PA-FRAUD-CONFIRMED
                detailText("PA-AUTH-FRAUD", "R");               // SET PA-FRAUD-REMOVED TO TRUE
                fraudText("WS-FRD-ACTION", "R");                // SET WS-REMOVE-FRAUD TO TRUE
            } else {
                detailText("PA-AUTH-FRAUD", "F");               // SET PA-FRAUD-CONFIRMED TO TRUE
                fraudText("WS-FRD-ACTION", "F");                // SET WS-REPORT-FRAUD TO TRUE
            }

            // MOVE PENDING-AUTH-DETAILS TO WS-FRAUD-AUTH-RECORD (X(200), the same length)
            System.arraycopy(pendingAuthDetails, 0, wsFraudData, FRAUD_DATA.element("WS-FRAUD-AUTH-RECORD").offset(), DETAILS.length());
            // MOVE CDEMO-ACCT-ID TO WS-FRD-ACCT-ID (9(11) to 9(11)); MOVE CDEMO-CUST-ID TO WS-FRD-CUST-ID (9(9) to 9(9))
            fraudText("WS-FRD-ACCT-ID", carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_ACCT_ID, 11));
            fraudText("WS-FRD-CUST-ID", carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_CUST_ID, 9));

            // EXEC CICS LINK PROGRAM(WS-PGM-AUTH-FRAUD) COMMAREA(WS-FRAUD-DATA) NOHANDLE
            Cics.Linked linked = Cics.link(task, WS_PGM_AUTH_FRAUD, LinkArea.passed(wsFraudData));
            linked.commarea().ifPresent(back -> wsFraudData = LinkArea.returned(wsFraudData, back));
            if (linked.forced().isPresent() && linked.resp() == Dfhresp.NORMAL) {
                wsFraudData = LinkArea.forced(wsFraudData, linked.forced().get());
            }
            if (linked.resp() == Dfhresp.NORMAL) {              // IF EIBRESP = DFHRESP(NORMAL)
                if (fraudText("WS-FRD-UPDATE-STATUS").equals("S")) {      // IF WS-FRD-UPDT-SUCCESS
                    updateAuthDetails();
                } else {
                    wsMessage = Text.move(fraudText("WS-FRD-ACT-MSG"), 80);   // MOVE WS-FRD-ACT-MSG TO WS-MESSAGE
                    rollBack();
                }
            } else {
                rollBack();
            }

            // MOVE PA-AUTHORIZATION-KEY TO CDEMO-CPVD-PAU-SELECTED
            carddemoCommarea.move(CDEMO_CPVD_PAU_SELECTED, paAuthorizationKey());
            populateAuthDetails();
        }

        // ------------------------------------------------------------ PROCESS-PF8-KEY, :268-289
        void processPf8Key() {
            moveCdemoAcctIdToWsAcctId();                        // MOVE CDEMO-ACCT-ID TO WS-ACCT-ID
            wsAuthKey = carddemoCommarea.get(CDEMO_CPVD_PAU_SELECTED);    // MOVE CDEMO-CPVD-PAU-SELECTED TO WS-AUTH-KEY

            readAuthRecord();
            readNextAuthRecord();

            if (wsImsPsbSchdFlg.equals("Y")) {                  // IF IMS-PSB-SCHD
                wsImsPsbSchdFlg = "N";
                takeSyncpoint();
            }

            if (authsEof()) {
                wsSendEraseFlg = "N";                           // SET SEND-ERASE-NO TO TRUE
                wsMessage = Text.move("Already at the last Authorization...", 80);
            } else {
                carddemoCommarea.move(CDEMO_CPVD_PAU_SELECTED, paAuthorizationKey());
                populateAuthDetails();
            }
        }

        // ------------------------------------------------------------ POPULATE-AUTH-DETAILS, :291-358
        void populateAuthDetails() {
            if (!errFlgOff()) {
                return;
            }
            copau1a.move("CARDNUM", detailText("PA-CARD-NUM"));

            String origDate = detailText("PA-AUTH-ORIG-DATE");
            wsDateTime.move("WS-CURDATE-YY", origDate.substring(0, 2));     // PA-AUTH-ORIG-DATE(1:2)
            wsDateTime.move("WS-CURDATE-MM", origDate.substring(2, 4));     // (3:2)
            wsDateTime.move("WS-CURDATE-DD", origDate.substring(4, 6));     // (5:2)
            wsAuthDate = Text.move(wsDateTime.get("WS-CURDATE-MM-DD-YY"), 8);
            copau1a.move("AUTHDT", wsAuthDate);

            String origTime = detailText("PA-AUTH-ORIG-TIME");
            wsAuthTime = origTime.substring(0, 2) + wsAuthTime.substring(2, 3)      // WS-AUTH-TIME(1:2)
                    + origTime.substring(2, 4) + wsAuthTime.substring(5, 6)         // (4:2)
                    + origTime.substring(4, 6);                                     // (7:2)
            copau1a.move("AUTHTM", wsAuthTime);

            wsAuthAmt = NumericEdit.format(approvedAmt(), WS_AUTH_AMT_PICTURE);   // MOVE PA-APPROVED-AMT TO WS-AUTH-AMT
            copau1a.move("AUTHAMT", wsAuthAmt);

            if (detailText("PA-AUTH-RESP-CODE").equals("00")) {
                copau1a.move("AUTHRSP", "A");
                copau1a.setAttribute("AUTHRSP", SymbolicMap.Attribute.C, Dfhbmsca.DFHGREEN);
            } else {
                copau1a.move("AUTHRSP", "D");
                copau1a.setAttribute("AUTHRSP", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }

            // SEARCH ALL WS-DECLINE-REASON-TAB ... WHEN DECL-CODE(WS-DECL-RSN-IDX) = PA-AUTH-RESP-REASON: the codes are
            // unique and in ascending order, so the binary search finds a code exactly when it is in the table
            String reason = detailText("PA-AUTH-RESP-REASON");
            String desc = WS_DECLINE_REASON_TAB.get(reason);
            if (desc == null) {                                 // AT END
                copau1a.move("AUTHRSN", "9999");
                moveAt("AUTHRSN", 5, 1, "-");
                moveAt("AUTHRSN", 6, -1, "ERROR");
            } else {
                copau1a.move("AUTHRSN", reason);
                moveAt("AUTHRSN", 5, 1, "-");
                moveAt("AUTHRSN", 6, -1, desc);
            }

            copau1a.move("AUTHCD", detailText("PA-PROCESSING-CODE"));       // 9(06) to X: its bytes
            copau1a.move("POSEMD", detailText("PA-POS-ENTRY-MODE"));        // 9(02) to X: its bytes
            copau1a.move("AUTHSRC", detailText("PA-MESSAGE-SOURCE"));
            copau1a.move("MCCCD", detailText("PA-MERCHANT-CATAGORY-CODE"));

            String expiry = detailText("PA-CARD-EXPIRY-DATE");
            moveAt("CRDEXP", 1, 2, expiry.substring(0, 2));
            moveAt("CRDEXP", 3, 1, "/");
            moveAt("CRDEXP", 4, 2, expiry.substring(2, 4));

            copau1a.move("AUTHTYP", detailText("PA-AUTH-TYPE"));
            copau1a.move("TRNID", detailText("PA-TRANSACTION-ID"));
            copau1a.move("AUTHMTC", detailText("PA-MATCH-STATUS"));

            String fraud = detailText("PA-AUTH-FRAUD");
            if (fraud.equals("F") || fraud.equals("R")) {       // IF PA-FRAUD-CONFIRMED OR PA-FRAUD-REMOVED
                moveAt("AUTHFRD", 1, 1, fraud);
                moveAt("AUTHFRD", 2, 1, "-");
                moveAt("AUTHFRD", 3, -1, detailText("PA-FRAUD-RPT-DATE"));
            } else {
                copau1a.move("AUTHFRD", "-");
            }

            copau1a.move("MERNAME", detailText("PA-MERCHANT-NAME"));
            copau1a.move("MERID", detailText("PA-MERCHANT-ID"));
            copau1a.move("MERCITY", detailText("PA-MERCHANT-CITY"));
            copau1a.move("MERST", detailText("PA-MERCHANT-STATE"));
            copau1a.move("MERZIP", detailText("PA-MERCHANT-ZIP"));
        }

        /**
         * PA-APPROVED-AMT (S9(10)V99 COMP-3) as its MOVE to WS-AUTH-AMT reads it ({@code :308}). When no detail was read
         * the field holds what was there before: LOW-VALUES, whose last half-byte is not a sign. The MOVE then reads the
         * digits and takes the sign as positive, as the reference runtime does (GnuCOBOL 3.2, {@code -std=ibm}, probe in
         * the pull request: X'00000000000000' shows {@code "        0.00"}); not verified on z/OS. A digit half-byte that
         * is not a digit is refused.
         */
        private BigDecimal approvedAmt() {
            RecordLayout.Element e = DETAILS.element("PA-APPROVED-AMT");
            byte[] b = Arrays.copyOfRange(pendingAuthDetails, e.offset(), e.offset() + e.length());
            Decoded d = CODEC.decode(e.type(), b);
            if (d instanceof Decoded.Invalid && (b[b.length - 1] & 0x0F) < 0x0A) {
                b[b.length - 1] = (byte) ((b[b.length - 1] & 0xF0) | 0x0C);
                d = CODEC.decode(e.type(), b);
            }
            return d.orThrow();
        }

        /** MOVE value TO field(from:length) of the map, positions from 1; length -1: to the end of the field. */
        private void moveAt(String field, int from, int length, String value) {
            String old = copau1a.get(field);
            int start = from - 1;
            int n = length < 0 ? old.length() - start : length;
            copau1a.move(field, old.substring(0, start) + Text.move(value, n) + old.substring(start + n));
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, :360-370
        void returnToPrevScreen() {
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_CICS_TRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGM_AUTH_DTL);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);   // MOVE ZEROS; SET CDEMO-PGM-ENTER (0)
            // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                    Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ SEND-AUTHVIEW-SCREEN, :373-396
        void sendAuthviewScreen() {
            populateHeaderInfo();
            copau1a.move("ERRMSG", wsMessage);                  // MOVE WS-MESSAGE TO ERRMSGO OF COPAU1AO
            copau1a.setLength("CARDNUM", -1);                   // MOVE -1 TO CARDNUML
            if (wsSendEraseFlg.equals("Y")) {
                sends.add(copau1a.send("ERASE", "CURSOR"));     // SEND MAP('COPAU1A') MAPSET('COPAU01') FROM(COPAU1AO) ERASE CURSOR
            } else {
                sends.add(copau1a.send("CURSOR"));              // SEND MAP('COPAU1A') MAPSET('COPAU01') FROM(COPAU1AO) CURSOR
            }
        }

        // ------------------------------------------------------------ RECEIVE-AUTHVIEW-SCREEN, :398-406
        void receiveAuthviewScreen() {
            // EXEC CICS RECEIVE MAP('COPAU1A') MAPSET('COPAU01') INTO(COPAU1AI) NOHANDLE
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", COPAU1A);
            if (forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL) {
                copau1a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
            }
            // a failed RECEIVE moves nothing into the map; what a test states the area holds, whatever the answer
            copau1a.setInput(Cics.area(forced, "COPAU1AI"));
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, :409-429
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());           // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            copau1a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            copau1a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            copau1a.move("TRNNAME", WS_CICS_TRANID);
            copau1a.move("PGMNAME", WS_PGM_AUTH_DTL);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            copau1a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            copau1a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ READ-AUTH-RECORD, :431-491
        void readAuthRecord() {
            schedulePsb();

            // MOVE WS-ACCT-ID TO PA-ACCT-ID; MOVE WS-AUTH-KEY TO PA-AUTHORIZATION-KEY
            pendingAuthSummary = SUMMARY.bytes(pendingAuthSummary, Map.of("PA-ACCT-ID", wsAcctIdPacked));
            System.arraycopy(CodePage.CP037.encode(wsAuthKey), 0, pendingAuthDetails, 0, Segment.PAUTDTL1.keyLength());

            // EXEC DLI GU USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) INTO(PENDING-AUTH-SUMMARY) WHERE(ACCNTID = PA-ACCT-ID)
            DliResult r = psb.pcb().getUnique(Segment.PAUTSUM0, Arrays.copyOf(pendingAuthSummary, Segment.PAUTSUM0.keyLength()));
            r.segment().ifPresent(s -> pendingAuthSummary = s);
            imsReturnCode = r.status();                         // MOVE DIBSTAT TO IMS-RETURN-CODE
            if (statusOk()) {
                wsAuthsEof = "N";
            } else if (notFoundOrEndOfDb()) {
                wsAuthsEof = "Y";
            } else {
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while reading Auth Summary: Code:", imsReturnCode).into(wsMessage);
                sendAuthviewScreen();
            }

            if (authsNotEof()) {
                // EXEC DLI GNP USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) INTO(PENDING-AUTH-DETAILS)
                //      WHERE(PAUT9CTS = PA-AUTHORIZATION-KEY)
                DliResult d = psb.pcb().getNextWithinParent(Segment.PAUTDTL1,
                        Arrays.copyOf(pendingAuthDetails, Segment.PAUTDTL1.keyLength()));
                d.segment().ifPresent(s -> pendingAuthDetails = s);
                imsReturnCode = d.status();
                if (statusOk()) {
                    wsAuthsEof = "N";
                } else if (notFoundOrEndOfDb()) {
                    wsAuthsEof = "Y";
                } else {
                    wsErrFlg = "Y";
                    wsMessage = StringStatement.string()
                            .delimitedBySize(" System error while reading Auth Details: Code:", imsReturnCode).into(wsMessage);
                    sendAuthviewScreen();
                }
            }
        }

        // ------------------------------------------------------------ READ-NEXT-AUTH-RECORD, :493-518
        void readNextAuthRecord() {
            // EXEC DLI GNP USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) INTO(PENDING-AUTH-DETAILS)
            DliResult d = psb.pcb().getNextWithinParent(Segment.PAUTDTL1);
            d.segment().ifPresent(s -> pendingAuthDetails = s);
            imsReturnCode = d.status();
            if (statusOk()) {
                wsAuthsEof = "N";
            } else if (notFoundOrEndOfDb()) {
                wsAuthsEof = "Y";
            } else {
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while reading next Auth: Code:", imsReturnCode).into(wsMessage);
                sendAuthviewScreen();
            }
        }

        // ------------------------------------------------------------ UPDATE-AUTH-DETAILS, :520-552
        void updateAuthDetails() {
            // MOVE WS-FRAUD-AUTH-RECORD TO PENDING-AUTH-DETAILS
            int at = FRAUD_DATA.element("WS-FRAUD-AUTH-RECORD").offset();
            pendingAuthDetails = Arrays.copyOfRange(wsFraudData, at, at + DETAILS.length());
            Display.display("RPT DT: ", detailText("PA-FRAUD-RPT-DATE"));     // DISPLAY 'RPT DT: ' PA-FRAUD-RPT-DATE

            // EXEC DLI REPL USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) FROM(PENDING-AUTH-DETAILS)
            imsReturnCode = psb.pcb().replace(Segment.PAUTDTL1, pendingAuthDetails.clone());
            if (statusOk()) {
                takeSyncpoint();
                if (detailText("PA-AUTH-FRAUD").equals("R")) {  // IF PA-FRAUD-REMOVED
                    wsMessage = Text.move("AUTH FRAUD REMOVED...", 80);
                } else {
                    wsMessage = Text.move("AUTH MARKED FRAUD...", 80);
                }
            } else {
                rollBack();
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while FRAUD Tagging, ROLLBACK||", imsReturnCode).into(wsMessage);
                sendAuthviewScreen();
            }
        }

        // ------------------------------------------------------------ TAKE-SYNCPOINT, :557-560
        void takeSyncpoint() {
            AbendRoutine.at(task.responses(), "SYNCPOINT", "");  // EXEC CICS SYNCPOINT
            task.unitOfWork().commit();
            psb.syncpointTaken();                               // the syncpoint releases the PSB (AU4)
        }

        // ------------------------------------------------------------ ROLL-BACK, :565-569
        void rollBack() {
            AbendRoutine.at(task.responses(), "SYNCPOINT", "ROLLBACK");   // EXEC CICS SYNCPOINT ROLLBACK
            task.unitOfWork().rollback();
            psb.syncpointTaken();
        }

        // ------------------------------------------------------------ SCHEDULE-PSB, :574-603
        void schedulePsb() {
            imsReturnCode = psb.schedule(PSB_NAME);             // EXEC DLI SCHD PSB((PSB-NAME)) NODHABEND; MOVE DIBSTAT
            if (imsReturnCode.equals("TC")) {                   // IF PSB-SCHEDULED-MORE-THAN-ONCE
                psb.terminate();                                // EXEC DLI TERM
                imsReturnCode = psb.schedule(PSB_NAME);
            }
            if (statusOk()) {
                wsImsPsbSchdFlg = "Y";                          // SET IMS-PSB-SCHD TO TRUE
            } else {
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while scheduling PSB: Code:", imsReturnCode).into(wsMessage);
                sendAuthviewScreen();
            }
        }

        // ------------------------------------------------------------ the I/O areas

        /** The characters of an alphanumeric (or unsigned DISPLAY) field of PENDING-AUTH-DETAILS, one per byte. */
        String detailText(String field) {
            RecordLayout.Element e = DETAILS.element(field);
            return CodePage.CP037.decode(Arrays.copyOfRange(pendingAuthDetails, e.offset(), e.offset() + e.length()));
        }

        /** MOVE of characters into an alphanumeric field of PENDING-AUTH-DETAILS (a SET of its 88). */
        void detailText(String field, String chars) {
            RecordLayout.Element e = DETAILS.element(field);
            System.arraycopy(CodePage.CP037.encode(Text.move(chars, e.length())), 0, pendingAuthDetails, e.offset(), e.length());
        }

        /** PA-AUTHORIZATION-KEY, the first 8 bytes of PENDING-AUTH-DETAILS, one cp037 character per byte. */
        String paAuthorizationKey() {
            return CodePage.CP037.decode(Arrays.copyOf(pendingAuthDetails, Segment.PAUTDTL1.keyLength()));
        }

        String fraudText(String field) {
            RecordLayout.Element e = FRAUD_DATA.element(field);
            return CodePage.CP037.decode(Arrays.copyOfRange(wsFraudData, e.offset(), e.offset() + e.length()));
        }

        void fraudText(String field, String chars) {
            RecordLayout.Element e = FRAUD_DATA.element(field);
            System.arraycopy(CodePage.CP037.encode(Text.move(chars, e.length())), 0, wsFraudData, e.offset(), e.length());
        }
    }

    /**
     * WS-FRAUD-DATA as COPAUS2C receives it ({@link Cics#link}: the caller's area by the called program's field names,
     * mapped by position). COPAUS2C's DFHCOMMAREA ({@code COPAUS2C.cbl:74-86}) lays the same 272 bytes out as WS-ACCT-ID
     * 9(11), WS-CUST-ID 9(9), the fields of CIPAUDTY, then WS-FRD-ACTION, WS-FRD-UPDATE-STATUS, WS-FRD-ACT-MSG; here
     * they are WS-FRD-ACCT-ID, WS-FRD-CUST-ID, WS-FRAUD-AUTH-RECORD X(200) (which holds PENDING-AUTH-DETAILS, also
     * CIPAUDTY, {@code :244}) and the same three names ({@code COPAUS1C.cbl:93-104}). The FILLER X(17) of CIPAUDTY has no
     * name in COPAUS2C's area: its bytes are not passed by name, and stay as they are.
     */
    static final class LinkArea {

        /** One field of COPAUS2C's area: its place in WS-FRAUD-DATA. */
        record Slot(String name, FieldType type, int offset) {
        }

        static final List<Slot> SLOTS = slots();

        private LinkArea() {
        }

        private static List<Slot> slots() {
            List<Slot> out = new ArrayList<>();
            int record = FRAUD_DATA.element("WS-FRAUD-AUTH-RECORD").offset();
            for (Commarea.Field f : COPAUS2C.DFHCOMMAREA.fields()) {
                RecordLayout.Element here = switch (f.name()) {
                    case "WS-ACCT-ID" -> FRAUD_DATA.element("WS-FRD-ACCT-ID");
                    case "WS-CUST-ID" -> FRAUD_DATA.element("WS-FRD-CUST-ID");
                    case "WS-FRD-ACTION", "WS-FRD-UPDATE-STATUS", "WS-FRD-ACT-MSG" -> FRAUD_DATA.element(f.name());
                    default -> null;
                };
                int offset = here != null ? here.offset() : record + DETAILS.element(f.name()).offset();
                int length = here != null ? here.length() : DETAILS.element(f.name()).length();
                if (length != f.type().byteLength()) {
                    throw new IllegalStateException(f.name() + ": " + length + " bytes here, " + f.type().byteLength() + " in COPAUS2C");
                }
                out.add(new Slot(f.name(), f.type(), offset));
            }
            return List.copyOf(out);
        }

        /**
         * The area passed, field by field in the text form of {@link Commarea}: a PIC X or unsigned DISPLAY field its
         * bytes, one cp037 character each; a packed field its value. A packed field that does not hold a number is
         * refused: the called program computes with it ({@code COPAUS2C.cbl:107}), and no run covers it.
         */
        static Map<String, String> passed(byte[] area) {
            Map<String, String> out = new LinkedHashMap<>();
            for (Slot s : SLOTS) {
                byte[] b = Arrays.copyOfRange(area, s.offset(), s.offset() + s.type().byteLength());
                if (s.type().usage() == Usage.COMP_3) {
                    out.put(s.name(), CODEC.decode(s.type(), b).orThrow().toPlainString());
                } else {
                    out.put(s.name(), CodePage.CP037.decode(b));
                }
            }
            return out;
        }

        /** The area as the called program left it, laid back over the bytes passed. */
        static byte[] returned(byte[] area, Map<String, String> back) {
            byte[] out = area.clone();
            for (Slot s : SLOTS) {
                String v = back.get(s.name());
                if (v == null) {
                    continue;
                }
                byte[] b;
                if (s.type().usage() == Usage.COMP_3) {
                    b = CODEC.encode(s.type(), new BigDecimal(v).setScale(s.type().picture().scale()));
                } else {
                    b = CodePage.CP037.encode(Text.move(v, s.type().byteLength()));
                }
                System.arraycopy(b, 0, out, s.offset(), b.length);
            }
            return out;
        }

        /**
         * A forced NORMAL answer to the LINK (decision PS1R1): the fields its {@code detail.commarea} names, by the names
         * of WS-FRAUD-DATA, set over the area passed. A value is text (moved into the field), {@code {"hex": ...}} (its
         * bytes), null (left as passed), or, for WS-FRAUD-AUTH-RECORD, an object of the fields of CIPAUDTY
         * ({@link ForcedIoArea#overSegment}). Another form is refused.
         */
        static byte[] forced(byte[] area, Responses.Forced forced) {
            byte[] out = area.clone();
            for (Map.Entry<String, Object> f : ForcedIoArea.linkArea(forced.detail()).entrySet()) {
                RecordLayout.Element e = FRAUD_DATA.element(f.getKey());
                Object v = f.getValue();
                byte[] b;
                if (v == null) {
                    continue;
                } else if (v instanceof Map<?, ?> m && m.size() == 1 && m.containsKey("hex")) {
                    b = HexFormat.of().parseHex(String.valueOf(m.get("hex")));
                } else if (v instanceof Map<?, ?> m && e.name().equals("WS-FRAUD-AUTH-RECORD")) {
                    b = ForcedIoArea.overSegment(Segment.PAUTDTL1, m, Arrays.copyOfRange(out, e.offset(), e.offset() + e.length()));
                } else if (v instanceof String s && (!e.numeric() || e.kind().equals("zoned") && !e.signed() && s.length() == e.length())) {
                    b = CodePage.CP037.encode(Text.move(s, e.length()));
                } else {
                    throw new IllegalArgumentException("detail.commarea." + f.getKey() + ": " + v + " is not a form of this area");
                }
                if (b.length != e.length()) {
                    throw new IllegalArgumentException("detail.commarea." + f.getKey() + " has " + e.length() + " bytes, the detail gives " + b.length);
                }
                System.arraycopy(b, 0, out, e.offset(), e.length());
            }
            return out;
        }
    }

    private static Map<String, String> declineReasons() {
        Map<String, String> t = new LinkedHashMap<>();
        for (String row : List.of("0000APPROVED", "3100INVALID CARD", "4100INSUFFICNT FUND", "4200CARD NOT ACTIVE",
                "4300ACCOUNT CLOSED", "4400EXCED DAILY LMT", "5100CARD FRAUD", "5200MERCHANT FRAUD", "5300LOST CARD",
                "9000UNKNOWN")) {
            String r = Text.move(row, 20);
            t.put(r.substring(0, 4), r.substring(4));           // DECL-CODE X(4), DECL-DESC X(16)
        }
        return Map.copyOf(t);
    }
}
