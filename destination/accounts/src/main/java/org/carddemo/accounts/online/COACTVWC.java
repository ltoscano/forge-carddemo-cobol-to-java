package org.carddemo.accounts.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.online.AbendData;
import org.carddemo.sharedcore.online.AbendRoutine;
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
 * COACTVWC, the account view screen of CardDemo ({@code legacy/app/cbl/COACTVWC.cbl}), transaction CAVW, map CACTVWA of
 * map set COACTVW. One task of the pseudo-conversation: paragraphs and working-storage names are those of the source, in
 * its order.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The test at {@code :282-284} reads CDEMO-FROM-PROGRAM and CDEMO-PGM-CONTEXT of working storage before anything is
 *       moved into them. Working storage is new for every task (it holds LOW-VALUES there), so only EIBCALEN = 0 makes
 *       the program start from an initialized commarea.</li>
 *   <li>After a READ of ACCTDAT that is not NORMAL, {@code :704} tests DID-NOT-FIND-ACCT-IN-ACCTDAT, a value of
 *       WS-RETURN-MSG that nothing sets (the SET is commented out, {@code :792}): CUSTDAT is read anyway, with the customer
 *       of the cross-reference.</li>
 *   <li>A CUSTDAT error other than NOTFND replaces the message unconditionally ({@code :865}); NOTFND keeps the first
 *       one ({@code :845}).</li>
 *   <li>The account details are shown when the account <em>or</em> the customer was found ({@code :471-472}): with the
 *       account not found and the customer found, ACCOUNT-RECORD shows what working storage holds.</li>
 *   <li>The info message is never anything but the prompt: 9000-READ-ACCT clears it ({@code :689}) and 1200 sets the
 *       prompt when it is empty ({@code :528-530}); WS-INFORM-OUTPUT is never set.</li>
 *   <li>The SSN is built by STRING into the 12-character ACSTSSNO ({@code :496-504}): 11 characters written, the 12th
 *       keeps the LOW-VALUE of 1100-SCREEN-INIT.</li>
 *   <li>PF3 sets the user type to 'U' whatever it was ({@code :344}).</li>
 * </ul>
 *
 * Not translated, because nothing performs it: {@code SEND-LONG-TEXT} ({@code :896-909}). Copied and never used: the
 * card record of CVACT02Y, CSUSR01Y, CSMSG01Y, WS-LONG-MSG, WS-THIS-PROGCOMMAREA beyond its passing through, the
 * literals of the other programs.
 */
public final class COACTVWC implements OnlineProgram {

    // WS-LITERALS, COACTVWC.cbl:142-202
    static final String LIT_THISPGM = "COACTVWC";
    static final String LIT_THISTRANID = "CAVW";
    static final String LIT_THISMAPSET = "COACTVW ";
    static final String LIT_THISMAP = "CACTVWA";
    static final String LIT_MENUPGM = "COMEN01C";
    static final String LIT_MENUTRANID = "CM00";
    static final String LIT_ACCTFILENAME = "ACCTDAT ";
    static final String LIT_CUSTFILENAME = "CUSTDAT ";
    static final String LIT_CARDXREFNAME_ACCT_PATH = "CXACAIX ";

    // the 88 levels of WS-INFO-MSG X(40) and WS-RETURN-MSG X(75), COACTVWC.cbl:110-138
    static final String WS_PROMPT_FOR_INPUT = Text.move("Enter or update id of account to display", 40);
    static final String WS_PROMPT_FOR_ACCT = Text.move("Account number not provided", 75);
    static final String NO_SEARCH_CRITERIA_RECEIVED = Text.move("No input received", 75);
    static final String DID_NOT_FIND_ACCT_IN_ACCTDAT = Text.move("Did not find this account in account master file", 75);
    static final String DID_NOT_FIND_CUST_IN_CUSTDAT = Text.move("Did not find associated customer in master file", 75);

    /** The commarea after CARDDEMO-COMMAREA: WS-THIS-PROGCOMMAREA, COACTVWC.cbl:213-216. */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = new Commarea.Layout(List.of(
            Commarea.Field.alphanumeric("CA-FROM-PROGRAM", 8),
            Commarea.Field.alphanumeric("CA-FROM-TRANID", 4)));

    @Override
    public String name() {
        return "COACTVWC";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.main();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (AbendRoutine.Raised abend) {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE), COACTVWC.cbl:264-266; the routine, :916-937
            throw AbendRoutine.run(run.abendData, LIT_THISPGM, AbendRoutine.Form.SEND, task.responses(), run.sends);
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /** The working storage of one task (COACTVWC.cbl:34-254) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, COACTVWC.cbl:35-138, as INITIALIZE (:268-270) leaves it: the FILLERs keep their VALUE
        int wsRespCd;
        int wsReasCd;
        String wsTranid = Text.spaces(4);
        String wsInputFlag = " ";              // 88 INPUT-OK '0', INPUT-ERROR '1'
        String wsPfkFlag = " ";                // 88 PFK-VALID '0', PFK-INVALID '1'
        String wsEditAcctFlag = " ";           // 88 FLG-ACCTFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsEditCustFlag = " ";           // 88 FLG-CUSTFILTER-NOT-OK '0', -ISVALID '1', -BLANK ' '
        String wsCardRidAcctId = "0".repeat(11);   // WS-CARD-RID-ACCT-ID 9(11), the same characters as -ACCT-ID-X
        String wsCardRidCustId = "0".repeat(9);    // WS-CARD-RID-CUST-ID 9(09), the same characters as -CUST-ID-X
        String wsAccountMasterReadFlag = " ";  // 88 FOUND-ACCT-IN-MASTER '1'
        String wsCustMasterReadFlag = " ";     // 88 FOUND-CUST-IN-MASTER '1'
        String errorOpname = Text.spaces(8);
        String errorFile = Text.spaces(9);
        String errorResp = Text.spaces(10);
        String errorResp2 = Text.spaces(10);
        String wsInfoMsg = Text.spaces(40);
        String wsReturnMsg = Text.spaces(75);

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();
        final SymbolicMap cactvwa = SymbolicMap.of("CACTVWA");                            // COPY COACTVW
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y
        final AbendData abendData = new AbendData();                                      // COPY CSMSG02Y

        // COPY CVACT01Y, ACCOUNT-RECORD: working storage without VALUE, LOW-VALUES in a new task; the fields the program
        // shows. A signed zoned field of LOW-VALUES has digits 0 and no valid sign: read here as zero (decision in the
        // pull request, not verified by execution; shown only when ACCTDAT was not read and CUSTDAT was)
        String acctActiveStatus = Text.lowValues(1);
        BigDecimal acctCurrBal = BigDecimal.ZERO;
        BigDecimal acctCreditLimit = BigDecimal.ZERO;
        BigDecimal acctCashCreditLimit = BigDecimal.ZERO;
        String acctOpenDate = Text.lowValues(10);
        String acctExpiraionDate = Text.lowValues(10);
        String acctReissueDate = Text.lowValues(10);
        BigDecimal acctCurrCycCredit = BigDecimal.ZERO;
        BigDecimal acctCurrCycDebit = BigDecimal.ZERO;
        String acctGroupId = Text.lowValues(10);

        // COPY CVCUS01Y, CUSTOMER-RECORD: working storage without VALUE, LOW-VALUES in a new task (numbers read as zero,
        // as above); shown only when FOUND-CUST-IN-MASTER, which a READ answered NORMAL sets
        Customer customerRecord = new Customer(0, Text.lowValues(25), Text.lowValues(25), Text.lowValues(25),
                Text.lowValues(50), Text.lowValues(50), Text.lowValues(50), Text.lowValues(2), Text.lowValues(3), Text.lowValues(10),
                Text.lowValues(15), Text.lowValues(15), 0, Text.lowValues(20), Text.lowValues(10), Text.lowValues(10),
                Text.lowValues(1), 0);

        // COPY CVACT03Y, CARD-XREF-RECORD: the fields the program moves
        String xrefCardNum = Text.lowValues(16);
        long xrefCustId;

        final Task task;
        boolean eibcalenZero;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
        }

        // ------------------------------------------------------------ 0000-MAIN, COACTVWC.cbl:262-393
        void main() {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE): COACTVWC.handle catches AbendRoutine.Raised
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA
            wsTranid = LIT_THISTRANID;
            wsReturnMsg = Text.spaces(75);                   // SET WS-RETURN-MSG-OFF TO TRUE

            eibcalenZero = task.commarea().isEmpty();
            // the second condition reads working storage before the MOVE below: LOW-VALUES in a new task
            if (eibcalenZero || (carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_MENUPGM)
                    && !carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER))) {
                carddemoCommarea.initialize();
                wsThisProgcommarea.initialize();
            } else {
                carddemoCommarea.receive(task.commarea().get());       // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                wsThisProgcommarea.receive(task.commarea().get());     // the 12 bytes after it
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            if (ccWorkArea.ccardAidIs(CcWorkArea.CCARD_AID_ENTER) || ccWorkArea.ccardAidIs(CcWorkArea.CCARD_AID_PFK03)) {
                wsPfkFlag = "0";
            }
            if (wsPfkFlag.equals("1")) {
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
            }

            if (ccWorkArea.ccardAidIs(CcWorkArea.CCARD_AID_PFK03)) {
                // XCTL TO CALLING PROGRAM OR MAIN MENU
                String fromTranid = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, empty(fromTranid) ? LIT_MENUTRANID : fromTranid);
                String fromProgram = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, empty(fromProgram) ? LIT_MENUPGM : fromProgram);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);  // SET CDEMO-PGM-ENTER
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);
                // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                        Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
                transferCommarea = carddemoCommarea.asMap();
                throw new TaskEnd();
            } else if (pgmEnter()) {
                // COMING FROM SOME OTHER CONTEXT, SELECTION CRITERIA TO BE GATHERED
                sendMap();
                commonReturn();
            } else if (pgmReenter()) {
                processInputs();
                if (inputError()) {
                    sendMap();
                    commonReturn();
                } else {
                    readAcct();
                    sendMap();
                    commonReturn();
                }
            } else {
                abendData.moveAbendCulprit(LIT_THISPGM);
                abendData.moveAbendCode("0001");
                abendData.moveAbendReason("");
                wsReturnMsg = Text.move("UNEXPECTED DATA SCENARIO", 75);
                sendPlainText();
            }

            // :387-392, reached by no branch above (each ends the task); kept as the source has it
            if (inputError()) {
                ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
                sendMap();
                commonReturn();
            }
            commonReturn();
        }

        // ------------------------------------------------------------ COMMON-RETURN, COACTVWC.cbl:394-407
        void commonReturn() {
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            // MOVE CARDDEMO-COMMAREA TO WS-COMMAREA, then WS-THIS-PROGCOMMAREA after it; the rest of the 2000 bytes holds
            // the spaces of INITIALIZE WS-COMMAREA
            Map<String, String> wsCommarea = new LinkedHashMap<>(carddemoCommarea.asMap());
            wsCommarea.putAll(wsThisProgcommarea.asMap());
            // EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) LENGTH(LENGTH OF WS-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(LIT_THISTRANID));
            transferCommarea = wsCommarea;
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ 1000-SEND-MAP, COACTVWC.cbl:416-429
        void sendMap() {
            screenInit();
            setupScreenVars();
            setupScreenAttrs();
            sendScreen();
        }

        // ------------------------------------------------------------ 1100-SCREEN-INIT, COACTVWC.cbl:431-459
        void screenInit() {
            cactvwa.lowValues();                                         // MOVE LOW-VALUES TO CACTVWAO
            wsDateTime.moveCurrentDate(task.clock());

            cactvwa.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cactvwa.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cactvwa.move("TRNNAME", LIT_THISTRANID);
            cactvwa.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cactvwa.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cactvwa.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ 1200-SETUP-SCREEN-VARS, COACTVWC.cbl:460-539
        void setupScreenVars() {
            // INITIALIZE SEARCH CRITERIA
            if (eibcalenZero) {
                wsInfoMsg = WS_PROMPT_FOR_INPUT;
            } else {
                if (wsEditAcctFlag.equals(" ")) {                       // FLG-ACCTFILTER-BLANK
                    cactvwa.move("ACCTSID", Text.lowValues(11));
                } else {
                    cactvwa.move("ACCTSID", ccWorkArea.ccAcctId);
                }

                if (wsAccountMasterReadFlag.equals("1") || wsCustMasterReadFlag.equals("1")) {
                    cactvwa.move("ACSTTUS", acctActiveStatus);
                    cactvwa.moveEdited("ACURBAL", acctCurrBal);
                    cactvwa.moveEdited("ACRDLIM", acctCreditLimit);
                    cactvwa.moveEdited("ACSHLIM", acctCashCreditLimit);
                    cactvwa.moveEdited("ACRCYCR", acctCurrCycCredit);
                    cactvwa.moveEdited("ACRCYDB", acctCurrCycDebit);
                    cactvwa.move("ADTOPEN", acctOpenDate);
                    cactvwa.move("AEXPDT", acctExpiraionDate);
                    cactvwa.move("AREISDT", acctReissueDate);
                    cactvwa.move("AADDGRP", acctGroupId);
                }

                if (wsCustMasterReadFlag.equals("1")) {
                    Customer c = customerRecord;
                    cactvwa.move("ACSTNUM", NumericDisplay.unsigned(c.customerId(), 9));       // CUST-ID 9(09)
                    // STRING CUST-SSN(1:3) '-' CUST-SSN(4:2) '-' CUST-SSN(6:4) DELIMITED BY SIZE INTO ACSTSSNO
                    String custSsn = NumericDisplay.unsigned(c.ssn(), 9);                        // CUST-SSN 9(09)
                    cactvwa.move("ACSTSSN", StringStatement.string()
                            .delimitedBySize(custSsn.substring(0, 3), "-", custSsn.substring(3, 5), "-", custSsn.substring(5, 9))
                            .into(cactvwa.get("ACSTSSN")));
                    cactvwa.move("ACSTFCO", NumericDisplay.unsigned(c.ficoCreditScore(), 3));  // CUST-FICO-CREDIT-SCORE 9(03)
                    cactvwa.move("ACSTDOB", c.dateOfBirth());
                    cactvwa.move("ACSFNAM", c.firstName());
                    cactvwa.move("ACSMNAM", c.middleName());
                    cactvwa.move("ACSLNAM", c.lastName());
                    cactvwa.move("ACSADL1", c.addressLine1());
                    cactvwa.move("ACSADL2", c.addressLine2());
                    cactvwa.move("ACSCITY", c.addressLine3());
                    cactvwa.move("ACSSTTE", c.stateCode());
                    cactvwa.move("ACSZIPC", c.addressZip());                 // X(10) into X(5)
                    cactvwa.move("ACSCTRY", c.countryCode());
                    cactvwa.move("ACSPHN1", c.phoneNumber1());               // X(15) into X(13)
                    cactvwa.move("ACSPHN2", c.phoneNumber2());
                    cactvwa.move("ACSGOVT", c.governmentIssuedId());
                    cactvwa.move("ACSEFTC", c.eftAccountId());
                    cactvwa.move("ACSPFLG", c.primaryCardHolderIndicator());
                }
            }

            // SETUP MESSAGE
            if (wsNoInfoMessage()) {
                wsInfoMsg = WS_PROMPT_FOR_INPUT;
            }
            cactvwa.move("ERRMSG", wsReturnMsg);
            cactvwa.move("INFOMSG", wsInfoMsg);
        }

        // ------------------------------------------------------------ 1300-SETUP-SCREEN-ATTRS, COACTVWC.cbl:541-576
        void setupScreenAttrs() {
            // PROTECT OR UNPROTECT BASED ON CONTEXT
            cactvwa.setAttribute("ACCTSID", SymbolicMap.Attribute.A, Dfhbmsca.DFHBMFSE);

            // POSITION CURSOR: every branch of the EVALUATE moves -1 to ACCTSIDL
            cactvwa.setLength("ACCTSID", -1);

            // SETUP COLOR
            cactvwa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHDFCOL);
            if (wsEditAcctFlag.equals("0")) {
                cactvwa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditAcctFlag.equals(" ") && pgmReenter()) {
                cactvwa.move("ACCTSID", "*");
                cactvwa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsNoInfoMessage()) {
                cactvwa.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHBMDAR);
            } else {
                cactvwa.setAttribute("INFOMSG", SymbolicMap.Attribute.C, Dfhbmsca.DFHNEUTR);
            }
        }

        // ------------------------------------------------------------ 1400-SEND-SCREEN, COACTVWC.cbl:577-594
        void sendScreen() {
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);   // SET CDEMO-PGM-REENTER

            // EXEC CICS SEND MAP(CCARD-NEXT-MAP) MAPSET(CCARD-NEXT-MAPSET) FROM(CACTVWAO) CURSOR ERASE FREEKB
            //      RESP(WS-RESP-CD); the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "SEND", ccWorkArea.ccardNextMap);
            if (performed(forced)) {
                sends.add(cactvwa.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 2000-PROCESS-INPUTS, COACTVWC.cbl:596-609
        void processInputs() {
            receiveMap();
            editMapInputs();
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
        }

        // ------------------------------------------------------------ 2100-RECEIVE-MAP, COACTVWC.cbl:610-621
        void receiveMap() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CACTVWAI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "RECEIVE", LIT_THISMAP);
            if (performed(forced)) {
                cactvwa.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cactvwa.setInput(Cics.area(forced, "buffer_fields"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE (:611-616)
        }

        // ------------------------------------------------------------ 2200-EDIT-MAP-INPUTS, COACTVWC.cbl:622-647
        void editMapInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK
            wsEditAcctFlag = "1";                             // SET FLG-ACCTFILTER-ISVALID

            // REPLACE * WITH LOW-VALUES
            String acctsid = cactvwa.get("ACCTSID");
            if (acctsid.equals(Text.move("*", acctsid.length())) || Text.isSpaces(acctsid)) {
                ccWorkArea.ccAcctId = Text.lowValues(CcWorkArea.CC_ACCT_ID_LENGTH);
            } else {
                ccWorkArea.ccAcctId = Text.move(acctsid, CcWorkArea.CC_ACCT_ID_LENGTH);
            }

            // INDIVIDUAL FIELD EDITS
            editAccount();

            // CROSS FIELD EDITS
            if (wsEditAcctFlag.equals(" ")) {
                wsReturnMsg = NO_SEARCH_CRITERIA_RECEIVED;
            }
        }

        // ------------------------------------------------------------ 2210-EDIT-ACCOUNT, COACTVWC.cbl:649-685
        void editAccount() {
            wsEditAcctFlag = "0";                             // SET FLG-ACCTFILTER-NOT-OK

            // Not supplied
            if (Text.isLowValues(ccWorkArea.ccAcctId) || Text.isSpaces(ccWorkArea.ccAcctId)) {
                wsInputFlag = "1";
                wsEditAcctFlag = " ";                         // SET FLG-ACCTFILTER-BLANK
                if (wsReturnMsgOff()) {
                    wsReturnMsg = WS_PROMPT_FOR_ACCT;
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                return;                                       // GO TO 2210-EDIT-ACCOUNT-EXIT
            }
            // Not numeric, not 11 characters
            if (!ccWorkArea.ccAcctIdIsNumeric() || CcWorkArea.displayEqualsZeros(ccWorkArea.ccAcctId)) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = Text.move("Account Filter must  be a non-zero 11 digit number", 75);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, ccWorkArea.ccAcctId);   // 11 digits
                wsEditAcctFlag = "1";
            }
        }

        // ------------------------------------------------------------ 9000-READ-ACCT, COACTVWC.cbl:687-722
        void readAcct() {
            wsInfoMsg = Text.spaces(40);                      // SET WS-NO-INFO-MESSAGE TO TRUE

            wsCardRidAcctId = carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_ACCT_ID, 11);

            getcardxrefByacct();

            // IF DID-NOT-FIND-ACCT-IN-CARDXREF
            if (wsEditAcctFlag.equals("0")) {                 // FLG-ACCTFILTER-NOT-OK
                return;
            }

            getacctdataByacct();

            if (wsReturnMsg.equals(DID_NOT_FIND_ACCT_IN_ACCTDAT)) {     // never set: see the class description
                return;
            }

            wsCardRidCustId = carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_CUST_ID, 9);

            getcustdataBycust();

            if (wsReturnMsg.equals(DID_NOT_FIND_CUST_IN_CUSTDAT)) {
                return;
            }
        }

        // ------------------------------------------------------------ 9200-GETCARDXREF-BYACCT, COACTVWC.cbl:723-773
        void getcardxrefByacct() {
            // Read the Card file. Access via alternate index ACCTID
            // EXEC CICS READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) RIDFLD(WS-CARD-RID-ACCT-ID-X) KEYLENGTH(11)
            //      INTO(CARD-XREF-RECORD) LENGTH(LENGTH OF CARD-XREF-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CARDXREFNAME_ACCT_PATH);
            if (performed(forced)) {
                FileResult<CardCrossReference> r = CardCrossReferences.online(task.database(), task.files())
                        .readFirstByAccountId(Long.parseLong(wsCardRidAcctId));
                r.record().ifPresent(x -> {
                    xrefCardNum = Text.move(x.cardNumber(), 16);
                    xrefCustId = x.customerId();
                });
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CUST_ID, BigDecimal.valueOf(xrefCustId));
                carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, xrefCardNum);       // X(16) into 9(16)
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                if (wsReturnMsgOff()) {
                    errorResp = Text.move(unsignedDigits(wsRespCd), 10);     // MOVE S9(09) COMP TO X(10)
                    errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize("Account:", wsCardRidAcctId, " not found in", " Cross ref file.  Resp:", errorResp,
                                    " Reas:", errorResp2)
                            .into(wsReturnMsg);
                }
            } else {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                errorOpname = Text.move("READ", 8);
                errorFile = Text.move(LIT_CARDXREFNAME_ACCT_PATH, 9);
                errorResp = Text.move(unsignedDigits(wsRespCd), 10);
                errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                wsReturnMsg = Text.move(wsFileErrorMessage(), 75);
            }
        }

        // ------------------------------------------------------------ 9300-GETACCTDATA-BYACCT, COACTVWC.cbl:774-823
        void getacctdataByacct() {
            // EXEC CICS READ DATASET(LIT-ACCTFILENAME) RIDFLD(WS-CARD-RID-ACCT-ID-X) KEYLENGTH(11) INTO(ACCOUNT-RECORD)
            //      LENGTH(LENGTH OF ACCOUNT-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_ACCTFILENAME);
            if (performed(forced)) {
                FileResult<Account> r = AccountFiles.acctData(task.database(), LIT_ACCTFILENAME.strip(), task.files())
                        .read(Long.parseLong(wsCardRidAcctId));
                r.record().ifPresent(a -> {
                    acctActiveStatus = Text.move(a.activeStatus(), 1);
                    acctCurrBal = a.currentBalance();
                    acctCreditLimit = a.creditLimit();
                    acctCashCreditLimit = a.cashCreditLimit();
                    acctOpenDate = Text.move(a.openDate(), 10);
                    acctExpiraionDate = Text.move(a.expirationDate(), 10);
                    acctReissueDate = Text.move(a.reissueDate(), 10);
                    acctCurrCycCredit = a.currentCycleCredit();
                    acctCurrCycDebit = a.currentCycleDebit();
                    acctGroupId = Text.move(a.groupId(), 10);
                });
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsAccountMasterReadFlag = "1";                // SET FOUND-ACCT-IN-MASTER
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                // SET DID-NOT-FIND-ACCT-IN-ACCTDAT TO TRUE is commented out in the source (:792)
                if (wsReturnMsgOff()) {
                    errorResp = Text.move(unsignedDigits(wsRespCd), 10);
                    errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize("Account:", wsCardRidAcctId, " not found in", " Acct Master file.Resp:", errorResp,
                                    " Reas:", errorResp2)
                            .into(wsReturnMsg);
                }
            } else {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                errorOpname = Text.move("READ", 8);
                errorFile = Text.move(LIT_ACCTFILENAME, 9);
                errorResp = Text.move(unsignedDigits(wsRespCd), 10);
                errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                wsReturnMsg = Text.move(wsFileErrorMessage(), 75);
            }
        }

        // ------------------------------------------------------------ 9400-GETCUSTDATA-BYCUST, COACTVWC.cbl:825-872
        void getcustdataBycust() {
            // EXEC CICS READ DATASET(LIT-CUSTFILENAME) RIDFLD(WS-CARD-RID-CUST-ID-X) KEYLENGTH(9) INTO(CUSTOMER-RECORD)
            //      LENGTH(LENGTH OF CUSTOMER-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CUSTFILENAME);
            if (performed(forced)) {
                FileResult<Customer> r = AccountFiles.custData(task.database(), LIT_CUSTFILENAME.strip(), task.files())
                        .read(Long.parseLong(wsCardRidCustId));
                r.record().ifPresent(c -> customerRecord = c);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsCustMasterReadFlag = "1";                   // SET FOUND-CUST-IN-MASTER
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsInputFlag = "1";
                wsEditCustFlag = "0";                         // SET FLG-CUSTFILTER-NOT-OK
                // SET DID-NOT-FIND-CUST-IN-CUSTDAT TO TRUE is commented out in the source (:842)
                errorResp = Text.move(unsignedDigits(wsRespCd), 10);
                errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize("CustId:", wsCardRidCustId, " not found", " in customer master.Resp: ", errorResp,
                                    " REAS:", errorResp2)
                            .into(wsReturnMsg);
                }
            } else {
                wsInputFlag = "1";
                wsEditCustFlag = "0";
                errorOpname = Text.move("READ", 8);
                errorFile = Text.move(LIT_CUSTFILENAME, 9);
                errorResp = Text.move(unsignedDigits(wsRespCd), 10);
                errorResp2 = Text.move(unsignedDigits(wsReasCd), 10);
                wsReturnMsg = Text.move(wsFileErrorMessage(), 75);
            }
        }

        // ------------------------------------------------------------ SEND-PLAIN-TEXT, COACTVWC.cbl:877-890
        void sendPlainText() {
            // EXEC CICS SEND TEXT FROM(WS-RETURN-MSG) LENGTH(LENGTH OF WS-RETURN-MSG) ERASE FREEKB
            sends.add(new Reply.Text(wsReturnMsg, Set.of("ERASE", "FREEKB")));
            // EXEC CICS RETURN
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty());
            transferCommarea = Map.of();
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ conditions and moves

        /** WS-FILE-ERROR-MESSAGE (:86-105): its FILLERs keep their VALUE, 80 characters. */
        String wsFileErrorMessage() {
            return "File Error: " + errorOpname + " on " + errorFile + " returned RESP " + errorResp + ",RESP2 " + errorResp2
                    + Text.spaces(5);
        }

        boolean inputError() {
            return wsInputFlag.equals("1");
        }

        boolean wsReturnMsgOff() {
            return Text.isSpaces(wsReturnMsg);
        }

        /** 88 WS-NO-INFO-MESSAGE VALUES SPACES LOW-VALUES. */
        boolean wsNoInfoMessage() {
            return Text.isSpaces(wsInfoMsg) || Text.isLowValues(wsInfoMsg);
        }

        boolean pgmEnter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_ENTER);
        }

        boolean pgmReenter() {
            return carddemoCommarea.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER);
        }

        /** {@code field = SPACES OR LOW-VALUES}. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        /** A numeric MOVE of an S9(09) COMP integer to an alphanumeric field: its nine digits, without the sign. */
        private static String unsignedDigits(int value) {
            return NumericEdit.format(BigDecimal.valueOf(value), "9(09)");
        }

        /** A command with RESP is performed when no answer is forced or the forced answer is NORMAL (decision PC1). */
        private static boolean performed(Optional<Responses.Forced> forced) {
            return forced.isEmpty() || Cics.resp(forced.get()) == Dfhresp.NORMAL;
        }
    }
}
