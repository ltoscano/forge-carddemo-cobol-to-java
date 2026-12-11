package org.carddemo.authorizations.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.api.Customers;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.PsbScheduler;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.online.CardDemoCommarea;
import org.carddemo.sharedcore.online.CcdaCommonMessages;
import org.carddemo.sharedcore.online.CcdaScreenTitle;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhbmsca;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.online.SymbolicMap;
import org.carddemo.sharedcore.online.WsDateTime;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * COPAUS0C, "Summary View of Authorization Messages" ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl},
 * 1032 lines), transaction CPVS, map COPAU0A of map set COPAU00. One task of the pseudo-conversation: for the account
 * typed (or passed by the caller) it reads the card cross-reference through the alternate index CXACAIX, the account
 * and the customer, and the authorization summary of the account in the IMS database DBPAUTP0; it shows the totals and
 * up to five pending authorizations (GNP of PAUTDTL1 under the summary), pages forward (PF8) and backward (PF7) by the
 * keys it keeps in the commarea, and transfers to COPAUS1C when a row is selected with S. Paragraph and working-storage
 * names are those of the source, in its order.
 *
 * <p>Copybooks: COCOM01Y is {@link CardDemoCommarea}, extended by CDEMO-CPVS-INFO ({@code :117-126}); COPAU00 is the
 * {@link SymbolicMap} of COPAU0A; COTTL01Y {@link CcdaScreenTitle}; CSDAT01Y {@link WsDateTime}; CSMSG01Y
 * {@link CcdaCommonMessages}; CVACT03Y is {@link CardCrossReference} through {@link CardCrossReferences} (context cards),
 * CVACT01Y {@link Account} through {@link Accounts} and CVCUS01Y {@link Customer} through {@link Customers} (context
 * accounts), as fields of {@link Run} holding the fields the program reads; CIPAUSMY and CIPAUDTY are the I/O areas
 * PENDING-AUTH-SUMMARY and PENDING-AUTH-DETAILS, laid out by {@link RecordLayout} ({@code COPAUS0C:PENDING-AUTH-SUMMARY},
 * {@code COPAUS0C:PENDING-AUTH-DETAILS}) and read through the context's data access {@link Dbpautp0#onlineCommands};
 * DFHAID is {@link Aid}, DFHBMSCA {@link Dfhbmsca}. <b>Excluded</b>: CSMSG02Y (ABEND-DATA: copied, never referenced, the
 * program has no ABEND-ROUTINE), CVACT02Y (CARD-RECORD: copied, never referenced), the names never read
 * (WS-CARDFILENAME, WS-CCXREF-FILE, WS-REC-COUNT, WS-PAGE-NUM, WS-ACCT-MASTER-READ-FLG and the other read flags of
 * WS-SWITCHES but WS-PAUT-SMRY-SEG-FLG, WS-ERR-FLG, WS-AUTHS-EOF, WS-SEND-ERASE-FLG).
 *
 * <p>Oddities of the source kept as they are (see the pull request):
 * <ul>
 *   <li>A read of CXACAIX, ACCTDAT or CUSTDAT that answers NOTFND sends the screen with the message and goes on, with
 *       the error flag off; any other answer sets it and goes on too: the next reads and the summary are still done
 *       ({@code :828-861}, {@code :879-911}, {@code :930-962}).</li>
 *   <li>Every error path sends the screen at once (SEND-PAULST-SCREEN inside the paragraph) and MAIN-PARA sends it again
 *       at the end, so the task makes two or more SENDs; a STRING into WS-MESSAGE keeps the tail of a longer earlier
 *       message.</li>
 *   <li>A failed SCHD does not stop GU and the GNP that follow ({@code :969-976}); TERM's status is not looked at
 *       ({@code :1008}).</li>
 *   <li>An invalid selection leaves the error flag off: the rows are read again and shown with the message
 *       ({@code :326-331}). A selection whose saved key is blank skips the check of the selection ({@code :310-312}).</li>
 *   <li>PF7 decrements the page number and PROCESS-PAGE-FORWARD increments it again when it shows the second row
 *       ({@code :366}, {@code :436-441}); PF8 uses the incoming next-page flag, which it never resets before testing it
 *       ({@code :404}).</li>
 *   <li>The amounts of a missing summary are MOVE ZERO to alphanumeric fields: character zeros, not an edited 0.00
 *       ({@code :801-806}).</li>
 * </ul>
 */
public final class COPAUS0C implements OnlineProgram {

    // WS-VARIABLES, COPAUS0C.cbl:32-42
    static final String WS_PGM_AUTH_SMRY = "COPAUS0C";
    static final String WS_PGM_AUTH_DTL = "COPAUS1C";
    static final String WS_PGM_MENU = "COMEN01C";
    static final String WS_CICS_TRANID = "CPVS";
    static final String WS_ACCTFILENAME = "ACCTDAT ";
    static final String WS_CUSTFILENAME = "CUSTDAT ";
    static final String WS_CARDXREFNAME_ACCT_PATH = "CXACAIX ";
    /** PSB-NAME ({@code :75}). */
    static final String PSB_NAME = "PSBPAUTB";

    static final String MAPSET = "COPAU00";
    static final String MAP = "COPAU0A";

    static final RecordLayout SUMMARY = RecordLayout.of("COPAUS0C:PENDING-AUTH-SUMMARY");
    static final RecordLayout DETAILS = RecordLayout.of("COPAUS0C:PENDING-AUTH-DETAILS");

    // CDEMO-CPVS-INFO, COPAUS0C.cbl:117-126
    static final String CDEMO_CPVS_PAU_SEL_FLG = "CDEMO-CPVS-PAU-SEL-FLG";
    static final String CDEMO_CPVS_PAU_SELECTED = "CDEMO-CPVS-PAU-SELECTED";
    static final String CDEMO_CPVS_PAUKEY_PREV_PG = "CDEMO-CPVS-PAUKEY-PREV-PG";
    static final String CDEMO_CPVS_PAUKEY_LAST = "CDEMO-CPVS-PAUKEY-LAST";
    static final String CDEMO_CPVS_PAGE_NUM = "CDEMO-CPVS-PAGE-NUM";
    static final String CDEMO_CPVS_NEXT_PAGE_FLG = "CDEMO-CPVS-NEXT-PAGE-FLG";
    static final String CDEMO_CPVS_AUTH_KEYS = "CDEMO-CPVS-AUTH-KEYS";
    /** OCCURS 20 TIMES of CDEMO-CPVS-PAUKEY-PREV-PG ({@code :120}). */
    static final int PREV_PG_OCCURS = 20;

    /** CARDDEMO-COMMAREA: COPY COCOM01Y and CDEMO-CPVS-INFO after it, 160 + 216 bytes. */
    static final Commarea.Layout CARDDEMO_COMMAREA = CardDemoCommarea.LAYOUT
            .with(Commarea.Field.alphanumeric(CDEMO_CPVS_PAU_SEL_FLG, 1),                       // :118
                    Commarea.Field.alphanumeric(CDEMO_CPVS_PAU_SELECTED, 8))                     // :119
            .with(Commarea.Field.alphanumeric(CDEMO_CPVS_PAUKEY_PREV_PG, 8).occurs(PREV_PG_OCCURS))   // :120
            .with(Commarea.Field.alphanumeric(CDEMO_CPVS_PAUKEY_LAST, 8),                       // :121
                    Commarea.Field.of(CDEMO_CPVS_PAGE_NUM, "S9(04)", Usage.COMP),                // :122
                    Commarea.Field.alphanumeric(CDEMO_CPVS_NEXT_PAGE_FLG, 1).withValue("N"))      // :123 VALUE 'N'
            .with(Commarea.Field.alphanumeric(CDEMO_CPVS_AUTH_KEYS, 8).occurs(5));              // :126

    @Override
    public String name() {
        return WS_PGM_AUTH_SMRY;
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.mainPara();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (Abend a) {
            // a DL/I status the command interface does not return (CommandInterface): what was sent stays sent
            throw new Abend(a.code(), a.timing(), run.reply());
        }
        return run.reply();
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task ({@code COPAUS0C.cbl:30-169}) and what the task sends. */
    static final class Run {
        // WS-VARIABLES, :32-60. A field without VALUE starts at LOW-VALUES (decision RA3, the model of the translations)
        String wsMessage = Text.spaces(80);                     // X(80) VALUE SPACES
        String wsAcctId = Text.lowValues(11);                   // X(11)
        String wsAuthKeySave = Text.lowValues(8);               // X(08)
        String wsAuthAprvStat = Text.lowValues(1);              // X(01)
        int wsRespCd;                                           // S9(09) COMP VALUE ZEROS
        int wsReasCd;
        int wsIdx;                                              // S9(04) COMP VALUE ZEROS
        String wsAuthAmt = Text.lowValues(12);                  // -zzzzzzz9.99
        String wsDisplayAmt12 = Text.lowValues(12);             // -zzzzzzz9.99
        String wsDisplayAmt9 = Text.lowValues(9);               // -zzzz9.99
        String wsDisplayCount = Text.lowValues(3);              // 9(03)
        String wsAuthDate = "00/00/00";                         // X(08) VALUE '00/00/00'
        String wsAuthTime = "00:00:00";                         // X(08) VALUE '00:00:00'
        // WS-XREF-RID, :65-72: WS-CARD-RID-CUST-ID 9(09) and WS-CARD-RID-ACCT-ID 9(11) with their X REDEFINES
        String wsCardRidCustIdX = Text.lowValues(9);
        String wsCardRidAcctIdX = Text.lowValues(11);

        // WS-IMS-VARIABLES, :74-90
        String imsReturnCode = Text.lowValues(2);
        String wsImsPsbSchdFlg = Text.lowValues(1);             // Y scheduled, N not

        // WS-SWITCHES, :93-114
        String wsPautSmryReadFlg = Text.lowValues(1);           // WS-PAUT-SMRY-SEG-FLG: Y found, N not found
        String wsErrFlg = "N";                                  // VALUE 'N'
        String wsAuthsEof = "N";                                // VALUE 'N'
        String wsSendEraseFlg = "Y";                            // VALUE 'Y'

        final Commarea carddemoCommarea = CARDDEMO_COMMAREA.newArea();     // COPY COCOM01Y + CDEMO-CPVS-INFO
        final SymbolicMap copau0a = SymbolicMap.of(MAP);                  // COPY COPAU00
        final WsDateTime wsDateTime = new WsDateTime();                    // COPY CSDAT01Y

        // ACCOUNT-RECORD (CVACT01Y): the two limits the program shows. Working storage without VALUE: a READ that fails
        // leaves LOW-VALUES there, read here as zero (decision of the pull request; only the scenarios that cannot be set
        // up reach it)
        BigDecimal acctCreditLimit = BigDecimal.ZERO.setScale(2);
        BigDecimal acctCashCreditLimit = BigDecimal.ZERO.setScale(2);
        // CUSTOMER-RECORD (CVCUS01Y): the fields the program shows, LOW-VALUES before a READ
        String custId = Text.lowValues(9);                      // 9(09), as its characters
        String custFirstName = Text.lowValues(25);
        String custMiddleName = Text.lowValues(25);
        String custLastName = Text.lowValues(25);
        String custAddrLine1 = Text.lowValues(50);
        String custAddrLine2 = Text.lowValues(50);
        String custAddrLine3 = Text.lowValues(50);
        String custAddrStateCd = Text.lowValues(2);
        String custAddrZip = Text.lowValues(10);
        String custPhoneNum1 = Text.lowValues(15);
        // CARD-XREF-RECORD (CVACT03Y): numbers read as zero before a READ (as above)
        String xrefCardNum = Text.lowValues(16);
        long xrefCustId;
        long xrefAcctId;

        // the I/O areas of the segments, :160-165: LOW-VALUES
        byte[] pendingAuthSummary = new byte[SUMMARY.length()];
        byte[] pendingAuthDetails = new byte[DETAILS.length()];

        final Task task;
        final PsbScheduler psb;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            this.psb = Dbpautp0.onlineCommands(task.database(), task.unitOfWork(), task.responses());
        }

        Reply reply() {
            return new Reply(List.copyOf(sends), Optional.ofNullable(transfer), transferCommarea, List.of(), 0);
        }

        /** EIBAID: the key of the stimulus; a task started by a transfer has none of this map. */
        Optional<Aid> eibaid() {
            return task.stimulus() instanceof Task.KeyPressed k ? Optional.of(k.aid()) : Optional.empty();
        }

        // ------------------------------------------------------------ MAIN-PARA, :178-257
        void mainPara() {
            wsErrFlg = "N";                                     // SET ERR-FLG-OFF TO TRUE
            wsAuthsEof = "N";                                   // SET AUTHS-NOT-EOF TO TRUE
            carddemoCommarea.move(CDEMO_CPVS_NEXT_PAGE_FLG, "N");   // SET NEXT-PAGE-NO TO TRUE
            wsSendEraseFlg = "Y";                               // SET SEND-ERASE-YES TO TRUE

            wsMessage = Text.spaces(80);                        // MOVE SPACES TO WS-MESSAGE ERRMSGO OF COPAU0AO
            copau0a.move("ERRMSG", Text.spaces(78));

            copau0a.setLength("ACCTID", -1);

            if (task.commarea().isEmpty()) {                    // IF EIBCALEN = 0
                carddemoCommarea.initialize();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, WS_PGM_AUTH_SMRY);

                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);  // SET CDEMO-PGM-REENTER
                copau0a.lowValues();                            // MOVE LOW-VALUES TO COPAU0AO
                copau0a.setLength("ACCTID", -1);

                sendPaulstScreen();
            } else {
                carddemoCommarea.receive(task.commarea().get());   // MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA

                if (!pgmReenter()) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);

                    copau0a.lowValues();                        // MOVE LOW-VALUES TO COPAU0AO

                    if (carddemoCommarea.isNumeric(CardDemoCommarea.CDEMO_ACCT_ID)) {
                        wsAcctId = carddemoCommarea.moveToAlphanumeric(CardDemoCommarea.CDEMO_ACCT_ID, 11);
                        copau0a.move("ACCTID", wsAcctId);
                    } else {
                        copau0a.move("ACCTID", " ");            // MOVE SPACE TO ACCTIDO
                        wsAcctId = Text.lowValues(11);
                    }

                    gatherDetails();

                    wsSendEraseFlg = "Y";

                    sendPaulstScreen();
                } else {
                    receivePaulstScreen();

                    Aid aid = eibaid().orElse(null);
                    if (aid == Aid.ENTER) {
                        processEnterKey();

                        if (wsAcctId.equals(Text.lowValues(11))) {
                            copau0a.move("ACCTID", " ");
                        } else {
                            copau0a.move("ACCTID", wsAcctId);
                        }

                        sendPaulstScreen();
                    } else if (aid == Aid.PF3) {
                        carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, WS_PGM_MENU);
                        returnToPrevScreen();
                        sendPaulstScreen();
                    } else if (aid == Aid.PF7) {
                        processPf7Key();
                        sendPaulstScreen();
                    } else if (aid == Aid.PF8) {
                        processPf8Key();
                        sendPaulstScreen();
                    } else {
                        wsErrFlg = "Y";
                        copau0a.setLength("ACCTID", -1);
                        wsMessage = Text.move(CcdaCommonMessages.CCDA_MSG_INVALID_KEY, 80);
                        sendPaulstScreen();
                    }
                }
            }

            // EXEC CICS RETURN TRANSID(WS-CICS-TRANID) COMMAREA(CARDDEMO-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(WS_CICS_TRANID));
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ PROCESS-ENTER-KEY, :261-338
        void processEnterKey() {
            String acctidi = copau0a.get("ACCTID");
            if (Text.isSpaces(acctidi) || Text.isLowValues(acctidi)) {
                wsAcctId = Text.lowValues(11);

                wsErrFlg = "Y";
                wsMessage = Text.move("Please enter Acct Id...", 80);

                copau0a.setLength("ACCTID", -1);
            } else {
                if (!isNumeric(acctidi)) {
                    wsAcctId = Text.lowValues(11);

                    wsErrFlg = "Y";
                    wsMessage = Text.move("Acct Id must be Numeric ...", 80);

                    copau0a.setLength("ACCTID", -1);
                } else {
                    wsAcctId = acctidi;                         // MOVE ACCTIDI TO WS-ACCT-ID CDEMO-ACCT-ID
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, acctidi);
                    String selected = null;
                    for (int n = 1; n <= 5 && selected == null; n++) {
                        String sel = copau0a.get(selField(n));
                        if (!Text.isSpaces(sel) && !Text.isLowValues(sel)) {
                            selected = sel;
                            carddemoCommarea.move(CDEMO_CPVS_PAU_SEL_FLG, sel);
                            carddemoCommarea.move(CDEMO_CPVS_PAU_SELECTED, carddemoCommarea.get(authKeys(n)));
                        }
                    }
                    if (selected == null) {                     // WHEN OTHER
                        carddemoCommarea.move(CDEMO_CPVS_PAU_SEL_FLG, " ");
                        carddemoCommarea.move(CDEMO_CPVS_PAU_SELECTED, " ");
                    }
                    String selFlg = carddemoCommarea.get(CDEMO_CPVS_PAU_SEL_FLG);
                    String paSelected = carddemoCommarea.get(CDEMO_CPVS_PAU_SELECTED);
                    if (!Text.isSpaces(selFlg) && !Text.isLowValues(selFlg)
                            && !Text.isSpaces(paSelected) && !Text.isLowValues(paSelected)) {
                        if (selFlg.equals("S") || selFlg.equals("s")) {
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, WS_PGM_AUTH_DTL);
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_CICS_TRANID);
                            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGM_AUTH_SMRY);
                            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);  // MOVE 0
                            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);  // SET CDEMO-PGM-ENTER (the same field)

                            // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                            xctl();
                        } else {
                            wsMessage = Text.move("Invalid selection. Valid value is S", 80);
                            copau0a.setLength("ACCTID", -1);
                        }
                    }
                }
            }

            gatherDetails();
        }

        // ------------------------------------------------------------ GATHER-DETAILS, :342-358
        void gatherDetails() {
            copau0a.setLength("ACCTID", -1);

            carddemoCommarea.setNumber(CDEMO_CPVS_PAGE_NUM, BigDecimal.ZERO);

            if (!wsAcctId.equals(Text.lowValues(11))) {
                gatherAccountDetails();

                initializeAuthData();

                if (wsPautSmryReadFlg.equals("Y")) {            // FOUND-PAUT-SMRY-SEG
                    processPageForward();
                }
            }
        }

        // ------------------------------------------------------------ PROCESS-PF7-KEY, :362-385
        void processPf7Key() {
            if (pageNum() > 1) {
                setPageNum(pageNum() - 1);

                wsAuthKeySave = carddemoCommarea.get(prevPg(pageNum()));
                getAuthSummary();

                wsSendEraseFlg = "N";

                carddemoCommarea.move(CDEMO_CPVS_NEXT_PAGE_FLG, "Y");    // SET NEXT-PAGE-YES TO TRUE
                copau0a.setLength("ACCTID", -1);

                initializeAuthData();

                processPageForward();
            } else {
                wsMessage = Text.move("You are already at the top of the page...", 80);
                wsSendEraseFlg = "N";
            }
        }

        // ------------------------------------------------------------ PROCESS-PF8-KEY, :388-412
        void processPf8Key() {
            String last = carddemoCommarea.get(CDEMO_CPVS_PAUKEY_LAST);
            if (Text.isSpaces(last) || Text.isLowValues(last)) {
                wsAuthKeySave = Text.lowValues(8);
            } else {
                wsAuthKeySave = last;

                getAuthSummary();
                repositionAuthorizations();
            }

            copau0a.setLength("ACCTID", -1);

            wsSendEraseFlg = "N";

            if (carddemoCommarea.get(CDEMO_CPVS_NEXT_PAGE_FLG).equals("Y")) {    // NEXT-PAGE-YES
                initializeAuthData();

                processPageForward();
            } else {
                wsMessage = Text.move("You are already at the bottom of the page...", 80);
            }
        }

        // ------------------------------------------------------------ PROCESS-PAGE-FORWARD, :415-454
        void processPageForward() {
            if (errFlgOff()) {

                wsIdx = 1;

                carddemoCommarea.move(CDEMO_CPVS_PAUKEY_LAST, Text.lowValues(8));

                while (!(wsIdx > 5 || authsEof() || !errFlgOff())) {
                    if (eibaid().orElse(null) == Aid.PF7 && wsIdx == 1) {
                        repositionAuthorizations();
                    } else {
                        getAuthorizations();
                    }
                    if (!authsEof() && errFlgOff()) {
                        populateAuthList();
                        wsIdx = wsIdx + 1;

                        carddemoCommarea.move(CDEMO_CPVS_PAUKEY_LAST, paAuthorizationKey());
                        if (wsIdx == 2) {
                            setPageNum(pageNum() + 1);
                            carddemoCommarea.move(prevPg(pageNum()), paAuthorizationKey());
                        }
                    }
                }

                if (!authsEof() && errFlgOff()) {
                    getAuthorizations();
                    if (!authsEof() && errFlgOff()) {
                        carddemoCommarea.move(CDEMO_CPVS_NEXT_PAGE_FLG, "Y");
                    } else {
                        carddemoCommarea.move(CDEMO_CPVS_NEXT_PAGE_FLG, "N");
                    }
                }

            }
        }

        // ------------------------------------------------------------ GET-AUTHORIZATIONS, :458-486
        void getAuthorizations() {
            // EXEC DLI GNP USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) INTO(PENDING-AUTH-DETAILS)
            DliResult r = psb.pcb().getNextWithinParent(Segment.PAUTDTL1);
            r.segment().ifPresent(s -> pendingAuthDetails = s);

            imsReturnCode = r.status();                         // MOVE DIBSTAT TO IMS-RETURN-CODE
            if (statusOk()) {
                wsAuthsEof = "N";
            } else if (imsReturnCode.equals("GE") || imsReturnCode.equals("GB")) {   // SEGMENT-NOT-FOUND, END-OF-DB
                wsAuthsEof = "Y";
            } else {
                wsErrFlg = "Y";

                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while reading AUTH Details: Code:", imsReturnCode)
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ REPOSITION-AUTHORIZATIONS, :488-519
        void repositionAuthorizations() {
            // MOVE WS-AUTH-KEY-SAVE TO PA-AUTHORIZATION-KEY: the eight characters, as bytes, into the group
            byte[] key = CodePage.CP037.encode(wsAuthKeySave);
            System.arraycopy(key, 0, pendingAuthDetails, 0, Segment.PAUTDTL1.keyLength());

            // EXEC DLI GNP USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) INTO(PENDING-AUTH-DETAILS)
            //      WHERE(PAUT9CTS = PA-AUTHORIZATION-KEY)
            DliResult r = psb.pcb().getNextWithinParent(Segment.PAUTDTL1, Segment.PAUTDTL1.keyOf(pendingAuthDetails));
            r.segment().ifPresent(s -> pendingAuthDetails = s);

            imsReturnCode = r.status();
            if (statusOk()) {
                wsAuthsEof = "N";
            } else if (imsReturnCode.equals("GE") || imsReturnCode.equals("GB")) {
                wsAuthsEof = "Y";
            } else {
                wsErrFlg = "Y";

                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while repos. AUTH Details: Code:", imsReturnCode)
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ POPULATE-AUTH-LIST, :522-605
        void populateAuthList() {
            wsAuthAmt = NumericEdit.format(detailNumber("PA-APPROVED-AMT"), "-zzzzzzz9.99");

            String origTime = detailText("PA-AUTH-ORIG-TIME");
            wsAuthTime = origTime.substring(0, 2) + wsAuthTime.charAt(2) + origTime.substring(2, 4) + wsAuthTime.charAt(5)
                    + origTime.substring(4, 6);

            String origDate = detailText("PA-AUTH-ORIG-DATE");
            wsDateTime.move("WS-CURDATE-YY", origDate.substring(0, 2));
            wsDateTime.move("WS-CURDATE-MM", origDate.substring(2, 4));
            wsDateTime.move("WS-CURDATE-DD", origDate.substring(4, 6));
            wsAuthDate = wsDateTime.get("WS-CURDATE-MM-DD-YY");

            if (detailText("PA-AUTH-RESP-CODE").equals("00")) {
                wsAuthAprvStat = "A";
            } else {
                wsAuthAprvStat = "D";
            }

            if (wsIdx >= 1 && wsIdx <= 5) {                     // WHEN 1 ... WHEN 5; WHEN OTHER CONTINUE
                int n = wsIdx;
                carddemoCommarea.move(authKeys(n), paAuthorizationKey());

                copau0a.move(row("TRNID", n), detailText("PA-TRANSACTION-ID"));
                copau0a.move(row("PDATE", n), wsAuthDate);
                copau0a.move(row("PTIME", n), wsAuthTime);
                copau0a.move(row("PTYPE", n), detailText("PA-AUTH-TYPE"));
                copau0a.move(row("PAPRV", n), wsAuthAprvStat);
                copau0a.move(row("PSTAT", n), detailText("PA-MATCH-STATUS"));
                copau0a.move(amountField(n), wsAuthAmt);
                copau0a.setAttribute(selField(n), SymbolicMap.Attribute.A, Dfhbmsca.DFHBMUNP);
            }
        }

        // ------------------------------------------------------------ INITIALIZE-AUTH-DATA, :608-662
        void initializeAuthData() {
            for (wsIdx = 1; wsIdx <= 5; wsIdx++) {
                int n = wsIdx;
                copau0a.setAttribute(selField(n), SymbolicMap.Attribute.A, Dfhbmsca.DFHBMPRO);
                copau0a.move(row("TRNID", n), " ");
                copau0a.move(row("PDATE", n), " ");
                copau0a.move(row("PTIME", n), " ");
                copau0a.move(row("PTYPE", n), " ");
                copau0a.move(row("PAPRV", n), " ");
                copau0a.move(row("PSTAT", n), " ");
                copau0a.move(amountField(n), " ");
            }
        }

        // ------------------------------------------------------------ RETURN-TO-PREV-SCREEN, :665-677
        void returnToPrevScreen() {
            String to = carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM);
            if (Text.isLowValues(to) || Text.isSpaces(to)) {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, "COSGN00C");
            }
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, WS_CICS_TRANID);
            carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, WS_PGM_AUTH_SMRY);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);
            xctl();
        }

        /** EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA): the task ends here. */
        void xctl() {
            transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                    Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
            transferCommarea = carddemoCommarea.asMap();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ SEND-PAULST-SCREEN, :681-709
        void sendPaulstScreen() {
            if (wsImsPsbSchdFlg.equals("Y")) {                  // IF IMS-PSB-SCHD
                wsImsPsbSchdFlg = "N";
                task.unitOfWork().commit();                     // EXEC CICS SYNCPOINT
                psb.syncpointTaken();                           // the syncpoint releases the PSB
            }

            populateHeaderInfo();

            copau0a.move("ERRMSG", wsMessage);

            // EXEC CICS SEND MAP('COPAU0A') MAPSET('COPAU00') FROM(COPAU0AO) [ERASE] CURSOR
            if (wsSendEraseFlg.equals("Y")) {
                sends.add(copau0a.send("ERASE", "CURSOR"));
            } else {
                sends.add(copau0a.send("CURSOR"));
            }
        }

        // ------------------------------------------------------------ RECEIVE-PAULST-SCREEN, :712-722
        void receivePaulstScreen() {
            // EXEC CICS RECEIVE MAP('COPAU0A') MAPSET('COPAU00') INTO(COPAU0AI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = task.responses().at("RECEIVE", MAP);
            if (performed(forced)) {
                copau0a.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                copau0a.setInput(Cics.area(forced, "fields"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (:715-721)
        }

        // ------------------------------------------------------------ POPULATE-HEADER-INFO, :726-747
        void populateHeaderInfo() {
            wsDateTime.moveCurrentDate(task.clock());           // MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA

            copau0a.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            copau0a.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            copau0a.move("TRNNAME", WS_CICS_TRANID);
            copau0a.move("PGMNAME", WS_PGM_AUTH_SMRY);

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));

            copau0a.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));

            copau0a.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ GATHER-ACCOUNT-DETAILS, :750-808
        void gatherAccountDetails() {
            getcardxrefByacct();
            getacctdataByacct();
            getcustdataBycust();

            copau0a.move("CUSTID", custId);                     // MOVE CUST-ID TO CUSTIDO, 9(09) to X(9)
            copau0a.move("CNAME", StringStatement.string()
                    .delimitedBySpace(custFirstName)
                    .delimitedBySize(" ", custMiddleName.substring(0, 1), " ")
                    .delimitedBySpace(custLastName)
                    .into(copau0a.get("CNAME")));

            copau0a.move("ADDR001", StringStatement.string()
                    .delimitedBy("  ", custAddrLine1)
                    .delimitedBySize(",")
                    .delimitedBy("  ", custAddrLine2)
                    .into(copau0a.get("ADDR001")));
            copau0a.move("ADDR002", StringStatement.string()
                    .delimitedBy("  ", custAddrLine3)
                    .delimitedBySize(",", custAddrStateCd, ",", custAddrZip.substring(0, 5))
                    .into(copau0a.get("ADDR002")));

            copau0a.move("PHONE1", custPhoneNum1);
            wsDisplayAmt12 = NumericEdit.format(acctCreditLimit, "-zzzzzzz9.99");
            copau0a.move("CREDLIM", wsDisplayAmt12);
            wsDisplayAmt9 = NumericEdit.format(acctCashCreditLimit, "-zzzz9.99");
            copau0a.move("CASHLIM", wsDisplayAmt9);

            getAuthSummary();

            if (wsPautSmryReadFlg.equals("Y")) {                // FOUND-PAUT-SMRY-SEG
                wsDisplayCount = displayCount(summaryNumber("PA-APPROVED-AUTH-CNT"));
                copau0a.move("APPRCNT", wsDisplayCount);
                wsDisplayCount = displayCount(summaryNumber("PA-DECLINED-AUTH-CNT"));
                copau0a.move("DECLCNT", wsDisplayCount);
                wsDisplayAmt12 = NumericEdit.format(summaryNumber("PA-CREDIT-BALANCE"), "-zzzzzzz9.99");
                copau0a.move("CREDBAL", wsDisplayAmt12);
                wsDisplayAmt9 = NumericEdit.format(summaryNumber("PA-CASH-BALANCE"), "-zzzz9.99");
                copau0a.move("CASHBAL", wsDisplayAmt9);
                wsDisplayAmt9 = NumericEdit.format(summaryNumber("PA-APPROVED-AUTH-AMT"), "-zzzz9.99");
                copau0a.move("APPRAMT", wsDisplayAmt9);
                wsDisplayAmt9 = NumericEdit.format(summaryNumber("PA-DECLINED-AUTH-AMT"), "-zzzz9.99");
                copau0a.move("DECLAMT", wsDisplayAmt9);
            } else {
                // MOVE ZERO TO APPRCNTO DECLCNTO CREDBALO CASHBALO APPRAMTO DECLAMTO: alphanumeric fields, all zeros
                for (String f : List.of("APPRCNT", "DECLCNT", "CREDBAL", "CASHBAL", "APPRAMT", "DECLAMT")) {
                    copau0a.move(f, "0".repeat(copau0a.layout().field(f).orElseThrow().length()));
                }
            }
        }

        // ------------------------------------------------------------ GETCARDXREF-BYACCT, :812-862
        void getcardxrefByacct() {
            // Read the Card file. Access via alternate index ACCTID
            wsCardRidAcctIdX = wsAcctId;                        // MOVE WS-ACCT-ID TO WS-CARD-RID-ACCT-ID-X
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CARDXREFNAME_ACCT_PATH);
            if (performed(forced)) {
                FileResult<CardCrossReference> r = CardCrossReferences.online(task.database(), task.files())
                        .readFirstByAccountId(Long.parseLong(wsCardRidAcctIdX));
                // NORMAL, or DUPKEY with the first record of the key in the INTO area
                r.record().ifPresent(x -> {
                    xrefCardNum = Text.move(x.cardNumber(), 16);
                    xrefCustId = x.customerId();
                    xrefAcctId = x.accountId();
                });
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CUST_ID, BigDecimal.valueOf(xrefCustId));
                carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, xrefCardNum);     // X(16) into 9(16)
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsMessage = StringStatement.string()
                        .delimitedBySize("Account:", wsAcctId, " not found in XREF file. Resp:", respDis(wsRespCd),
                                " Reas:", respDis(wsReasCd))
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            } else {
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize("Account:", wsCardRidAcctIdX, " System error while reading XREF file. Resp:",
                                respDis(wsRespCd), " Reas:", respDis(wsReasCd))
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ GETACCTDATA-BYACCT, :865-912
        void getacctdataByacct() {
            // MOVE XREF-ACCT-ID TO WS-CARD-RID-ACCT-ID
            wsCardRidAcctIdX = NumericDisplay.unsigned(xrefAcctId, 11);
            Optional<Responses.Forced> forced = task.responses().at("READ", WS_ACCTFILENAME);
            if (performed(forced)) {
                FileResult<Account> r = Accounts.online(task.database(), task.files()).readByAccountId(xrefAcctId);
                r.record().ifPresent(a -> {
                    acctCreditLimit = a.creditLimit();
                    acctCashCreditLimit = a.cashCreditLimit();
                });
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // continue
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsMessage = StringStatement.string()
                        .delimitedBySize("Account:", wsCardRidAcctIdX, " not found in ACCT file. Resp:", respDis(wsRespCd),
                                " Reas:", respDis(wsReasCd))
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            } else {
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize("Account:", wsCardRidAcctIdX, " System error while reading ACCT file. Resp:",
                                respDis(wsRespCd), " Reas:", respDis(wsReasCd))
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ GETCUSTDATA-BYCUST, :915-963
        void getcustdataBycust() {
            // MOVE XREF-CUST-ID TO WS-CARD-RID-CUST-ID
            wsCardRidCustIdX = NumericDisplay.unsigned(xrefCustId, 9);

            Optional<Responses.Forced> forced = task.responses().at("READ", WS_CUSTFILENAME);
            if (performed(forced)) {
                FileResult<Customer> r = Customers.online(task.database(), task.files()).readByCustomerId(xrefCustId);
                r.record().ifPresent(c -> {
                    custId = NumericDisplay.unsigned(c.customerId(), 9);
                    custFirstName = Text.move(c.firstName(), 25);
                    custMiddleName = Text.move(c.middleName(), 25);
                    custLastName = Text.move(c.lastName(), 25);
                    custAddrLine1 = Text.move(c.addressLine1(), 50);
                    custAddrLine2 = Text.move(c.addressLine2(), 50);
                    custAddrLine3 = Text.move(c.addressLine3(), 50);
                    custAddrStateCd = Text.move(c.stateCode(), 2);
                    custAddrZip = Text.move(c.addressZip(), 10);
                    custPhoneNum1 = Text.move(c.phoneNumber1(), 15);
                });
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                // CONTINUE
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsMessage = StringStatement.string()
                        .delimitedBySize("Customer:", wsCardRidCustIdX, " not found in CUST file. Resp:", respDis(wsRespCd),
                                " Reas:", respDis(wsReasCd))
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            } else {
                wsErrFlg = "Y";
                wsMessage = StringStatement.string()
                        .delimitedBySize("Customer:", wsCardRidCustIdX, " System error while reading CUST file. Resp:",
                                respDis(wsRespCd), " Reas:", respDis(wsReasCd))
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ GET-AUTH-SUMMARY, :966-997
        void getAuthSummary() {
            schedulePsb();

            // MOVE CDEMO-ACCT-ID TO PA-ACCT-ID, 9(11) to S9(11) COMP-3
            pendingAuthSummary = SUMMARY.bytes(pendingAuthSummary,
                    Map.of("PA-ACCT-ID", carddemoCommarea.moveToPacked(CardDemoCommarea.CDEMO_ACCT_ID, 11)));
            // EXEC DLI GU USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) INTO(PENDING-AUTH-SUMMARY) WHERE(ACCNTID = PA-ACCT-ID)
            DliResult r = psb.pcb().getUnique(Segment.PAUTSUM0, Segment.PAUTSUM0.keyOf(pendingAuthSummary));
            r.segment().ifPresent(s -> pendingAuthSummary = s);

            imsReturnCode = r.status();
            if (statusOk()) {
                wsPautSmryReadFlg = "Y";                        // SET FOUND-PAUT-SMRY-SEG TO TRUE
            } else if (imsReturnCode.equals("GE")) {            // SEGMENT-NOT-FOUND
                wsPautSmryReadFlg = "N";
            } else {
                wsErrFlg = "Y";

                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while reading AUTH Summary: Code:", imsReturnCode)
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ SCHEDULE-PSB, :1001-1031
        void schedulePsb() {
            imsReturnCode = psb.schedule(PSB_NAME);             // EXEC DLI SCHD PSB((PSB-NAME)) NODHABEND; MOVE DIBSTAT
            if (imsReturnCode.equals("TC")) {                   // PSB-SCHEDULED-MORE-THAN-ONCE
                psb.terminate();                                // EXEC DLI TERM: its status is not moved

                imsReturnCode = psb.schedule(PSB_NAME);
            }
            if (statusOk()) {
                wsImsPsbSchdFlg = "Y";                          // SET IMS-PSB-SCHD TO TRUE
            } else {
                wsErrFlg = "Y";

                wsMessage = StringStatement.string()
                        .delimitedBySize(" System error while scheduling PSB: Code:", imsReturnCode)
                        .into(wsMessage);
                copau0a.setLength("ACCTID", -1);
                sendPaulstScreen();
            }
        }

        // ------------------------------------------------------------ conditions, fields and moves

        /** 88 STATUS-OK VALUE '  ', 'FW' ({@code :79}). */
        boolean statusOk() {
            return imsReturnCode.equals("  ") || imsReturnCode.equals("FW");
        }

        boolean errFlgOff() {
            return wsErrFlg.equals("N");
        }

        boolean authsEof() {
            return wsAuthsEof.equals("Y");
        }

        boolean pgmReenter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER);
        }

        /**
         * CDEMO-CPVS-PAGE-NUM, S9(04) COMP. A commarea that did not carry it holds LOW-VALUES there: two bytes X'0000',
         * which a binary field reads as zero (as TLI5 for COTRTLIC).
         */
        int pageNum() {
            String v = carddemoCommarea.get(CDEMO_CPVS_PAGE_NUM);
            if (Text.isLowValues(v)) {
                return 0;
            }
            return carddemoCommarea.number(CDEMO_CPVS_PAGE_NUM).intValueExact();
        }

        void setPageNum(int n) {
            carddemoCommarea.setNumber(CDEMO_CPVS_PAGE_NUM, BigDecimal.valueOf(n));
        }

        /**
         * CDEMO-CPVS-PAUKEY-PREV-PG(i). The source does not check the subscript; one outside 1 to 20 addresses storage
         * outside the table, which is refused here rather than guessed (no scenario reaches it).
         */
        String prevPg(int i) {
            if (i < 1 || i > PREV_PG_OCCURS) {
                throw new IllegalStateException("CDEMO-CPVS-PAUKEY-PREV-PG(" + i + "): subscript outside the table (1 to 20)");
            }
            return CDEMO_CPVS_PAUKEY_PREV_PG + "(" + i + ")";
        }

        static String authKeys(int n) {
            return CDEMO_CPVS_AUTH_KEYS + "(" + n + ")";
        }

        /** PA-AUTHORIZATION-KEY, the group of the first eight bytes, as the characters a MOVE to an X(08) field gives. */
        String paAuthorizationKey() {
            return CodePage.CP037.decode(Arrays.copyOf(pendingAuthDetails, Segment.PAUTDTL1.keyLength()));
        }

        BigDecimal summaryNumber(String field) {
            return COPAUA0C.number(SUMMARY, pendingAuthSummary, field);
        }

        BigDecimal detailNumber(String field) {
            return COPAUA0C.number(DETAILS, pendingAuthDetails, field);
        }

        /** The characters of an alphanumeric field of PENDING-AUTH-DETAILS. */
        String detailText(String field) {
            RecordLayout.Element e = DETAILS.element(field);
            return CodePage.CP037.decode(Arrays.copyOfRange(pendingAuthDetails, e.offset(), e.offset() + e.length()));
        }
    }

    // ---------------------------------------------------------------- helpers of this program

    /** SEL000n of the map ({@code SEL0001} to {@code SEL0005}). */
    static String selField(int n) {
        return "SEL000" + n;
    }

    /** TRNID0n, PDATE0n, PTIME0n, PTYPE0n, PAPRV0n, PSTAT0n of the map. */
    static String row(String prefix, int n) {
        return prefix + "0" + n;
    }

    /** PAMT00n of the map. */
    static String amountField(int n) {
        return "PAMT00" + n;
    }

    /** {@code IF ACCTIDI OF COPAU0AI IS NOT NUMERIC}, X(11): numeric when every character is a digit. */
    static boolean isNumeric(String field) {
        return !field.isEmpty() && field.chars().allMatch(c -> c >= '0' && c <= '9');
    }

    /** WS-RESP-CD-DIS / WS-REAS-CD-DIS PIC 9(09) after MOVE of an S9(09) COMP: the sign dropped, nine digits. */
    static String respDis(int code) {
        return COPAUA0C.codeDisplay(code);
    }

    /** MOVE an S9(04) COMP count TO WS-DISPLAY-COUNT PIC 9(03): the sign dropped, the high-order digit lost. */
    static String displayCount(BigDecimal count) {
        return NumericDisplay.unsigned(count.toBigInteger().abs().longValue() % 1000, 3);
    }

    /** A command with RESP is performed when no answer is forced or the forced answer is NORMAL (decision PC1). */
    static boolean performed(Optional<Responses.Forced> forced) {
        return COPAUA0C.performed(forced);
    }
}
