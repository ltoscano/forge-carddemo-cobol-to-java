package org.carddemo.accounts.online;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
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
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.subprogram.Csutldtc;

/**
 * COACTUPC, the account update screen of CardDemo ({@code legacy/app/cbl/COACTUPC.cbl}), transaction CAUP, map CACTUPA
 * of map set COACTUP, with the date edits of the procedure copybook CSUTLDPY ({@code legacy/app/cpy/CSUTLDPY.cpy}) and
 * the lookups of CSLKPCDY ({@link CsLkpCdy}). One task of the pseudo-conversation: paragraphs and working-storage names
 * are those of the source, in its order.
 *
 * <p>What the source does and the translation keeps (the legacy behaviour is the specification):
 * <ul>
 *   <li>The test at {@code :880-882} reads CDEMO-FROM-PROGRAM and CDEMO-PGM-CONTEXT of working storage before anything is
 *       moved into them: only EIBCALEN = 0 initializes the commarea (as in COACTVWC and COCRDUPC).</li>
 *   <li>The amounts typed are kept in the X(15) fields of ALPHA-VARS-FOR-DATA-EDITING, which live one task; the commarea
 *       gets only what NUMVAL-C made of a valid one ({@code :1072-1140}).</li>
 *   <li>The date edits run paragraph after paragraph ({@code PERFORM EDIT-DATE-CCYYMMDD THRU EDIT-DATE-CCYYMMDD-EXIT}):
 *       a year in error does not stop the month and day edits; an error answered by CSUTLDTC sets the message, and the
 *       sentence after {@code EDIT-DATE-LE-EXIT} then sets the three date flags valid ({@code CSUTLDPY.cpy:284-330}).</li>
 *   <li>The SSN parts 2 and 3 are edited only when part 1 is valid: the two END-IF of {@code :2463-2464} close the inner
 *       IFs, and the IF of {@code :2448} ends at the period of {@code :2488}.</li>
 *   <li>Phone numbers are optional when area code, prefix and the area code again (not the line number) are blank or
 *       LOW-VALUES and the line number is LOW-VALUES ({@code :2234-2239}).</li>
 *   <li>ACCT-UPDATE-RECORD has no ACCT-ADDR-ZIP ({@code :418-433}): the REWRITE stores the group typed where the record
 *       has its zip, and the first ten bytes of its FILLER where the record has its group.</li>
 *   <li>A customer that cannot be locked leaves the message, rewrites nothing, and the change is reported as committed
 *       ({@code :3934-3942}, {@code :2606-2615}).</li>
 *   <li>A READ of ACCTDAT answered NOTFND does not stop the read of CUSTDAT: DID-NOT-FIND-ACCT-IN-ACCTDAT is never set
 *       (the SET is commented out, {@code :3719}); neither is DID-NOT-FIND-CUST-IN-CUSTDAT ({@code :3769}).</li>
 * </ul>
 *
 * Not translated, because nothing performs them: 1230-EDIT-ALPHANUM-REQD, 1240-EDIT-ALPHANUM-OPT. Copied and never
 * used: WS-LONG-MSG, WS-UCTRANS, WS-RETURN-FLAG, WS-DATACHANGED-FLAG beyond 1205, the literals of the other programs,
 * CVCRD01Y's CC-CARD-NUM and CC-CUST-ID, CSMSG01Y, CSUSR01Y.
 */
public final class COACTUPC implements OnlineProgram {

    // WS-LITERALS, COACTUPC.cbl:532-582
    static final String LIT_THISPGM = "COACTUPC";
    static final String LIT_THISTRANID = "CAUP";
    static final String LIT_THISMAPSET = "COACTUP ";
    static final String LIT_THISMAP = "CACTUPA";
    static final String LIT_CCLISTMAPSET = "COCRDLI";
    static final String LIT_MENUPGM = "COMEN01C";
    static final String LIT_MENUTRANID = "CM00";
    static final String LIT_ACCTFILENAME = "ACCTDAT ";
    static final String LIT_CUSTFILENAME = "CUSTDAT ";
    static final String LIT_CARDXREFNAME_ACCT_PATH = "CXACAIX ";

    // the 88 levels of WS-INFO-MSG X(40), COACTUPC.cbl:463-477
    static final String FOUND_ACCOUNT_DATA = Text.move("Details of selected account shown above", 40);
    static final String PROMPT_FOR_SEARCH_KEYS = Text.move("Enter or update id of account to update", 40);
    static final String PROMPT_FOR_CHANGES = Text.move("Update account details presented above.", 40);
    static final String PROMPT_FOR_CONFIRMATION = Text.move("Changes validated.Press F5 to save", 40);
    static final String CONFIRM_UPDATE_SUCCESS = Text.move("Changes committed to database", 40);
    static final String INFORM_FAILURE = Text.move("Changes unsuccessful. Please try again", 40);

    // the 88 levels of WS-RETURN-MSG X(75) the program sets or tests, COACTUPC.cbl:479-528
    static final String WS_PROMPT_FOR_ACCT = Text.move("Account number not provided", 75);
    static final String NO_SEARCH_CRITERIA_RECEIVED = Text.move("No input received", 75);
    static final String NO_CHANGES_DETECTED = Text.move("No change detected with respect to values fetched.", 75);
    static final String DID_NOT_FIND_ACCT_IN_ACCTDAT = Text.move("Did not find this account in account master file", 75);
    static final String DID_NOT_FIND_CUST_IN_CUSTDAT = Text.move("Did not find associated customer in master file", 75);
    static final String COULD_NOT_LOCK_ACCT_FOR_UPDATE = Text.move("Could not lock account record for update", 75);
    static final String COULD_NOT_LOCK_CUST_FOR_UPDATE = Text.move("Could not lock customer record for update", 75);
    static final String DATA_WAS_CHANGED_BEFORE_UPDATE = Text.move("Record changed by some one else. Please review", 75);
    static final String LOCKED_BUT_UPDATE_FAILED = Text.move("Update of record failed", 75);

    // ACUP-CHANGE-ACTION and its 88 levels, COACTUPC.cbl:654-668
    static final String ACUP_CHANGE_ACTION = "ACUP-CHANGE-ACTION";
    static final String ACUP_SHOW_DETAILS = "S";
    static final String ACUP_CHANGES_NOT_OK = "E";
    static final String ACUP_CHANGES_OK_NOT_CONFIRMED = "N";
    static final String ACUP_CHANGES_OKAYED_AND_DONE = "C";
    static final String ACUP_CHANGES_OKAYED_LOCK_ERROR = "L";
    static final String ACUP_CHANGES_OKAYED_BUT_FAILED = "F";

    /** A one-character flag of WS-MISC-STORAGE: the values of its 88 levels. */
    static final String LOW = "\u0000";
    static final String NOT_OK = "0";
    static final String BLANK = "B";
    static final String LOW3 = "\u0000\u0000\u0000";

    /**
     * The elementary fields of ACUP-OLD-DETAILS and ACUP-NEW-DETAILS after their prefix ({@code :669-849}), with their
     * lengths. The REDEFINES are not fields of their own: they are read from these and passed in the reply as views
     * (see {@link #views}). ACUP-NEW-CUST-SSN-X is a group of three X fields in the source ({@code :830-833}), held here
     * as its nine characters, as ACUP-OLD-CUST-SSN-X is.
     */
    static final List<Map.Entry<String, Integer>> DETAILS = List.of(
            Map.entry("ACCT-ID-X", 11), Map.entry("ACTIVE-STATUS", 1), Map.entry("CURR-BAL", 12),
            Map.entry("CREDIT-LIMIT", 12), Map.entry("CASH-CREDIT-LIMIT", 12), Map.entry("OPEN-DATE", 8),
            Map.entry("EXPIRAION-DATE", 8), Map.entry("REISSUE-DATE", 8), Map.entry("CURR-CYC-CREDIT", 12),
            Map.entry("CURR-CYC-DEBIT", 12), Map.entry("GROUP-ID", 10),
            Map.entry("CUST-ID-X", 9), Map.entry("CUST-FIRST-NAME", 25), Map.entry("CUST-MIDDLE-NAME", 25),
            Map.entry("CUST-LAST-NAME", 25), Map.entry("CUST-ADDR-LINE-1", 50), Map.entry("CUST-ADDR-LINE-2", 50),
            Map.entry("CUST-ADDR-LINE-3", 50), Map.entry("CUST-ADDR-STATE-CD", 2), Map.entry("CUST-ADDR-COUNTRY-CD", 3),
            Map.entry("CUST-ADDR-ZIP", 10), Map.entry("CUST-PHONE-NUM-1", 15), Map.entry("CUST-PHONE-NUM-2", 15),
            Map.entry("CUST-SSN-X", 9), Map.entry("CUST-GOVT-ISSUED-ID", 20), Map.entry("CUST-DOB-YYYY-MM-DD", 8),
            Map.entry("CUST-EFT-ACCOUNT-ID", 10), Map.entry("CUST-PRI-HOLDER-IND", 1), Map.entry("CUST-FICO-SCORE-X", 3));

    /** The commarea after CARDDEMO-COMMAREA: WS-THIS-PROGCOMMAREA, COACTUPC.cbl:652-849, by elementary field. */
    static final Commarea.Layout WS_THIS_PROGCOMMAREA = layout();

    private static Commarea.Layout layout() {
        List<Commarea.Field> fields = new ArrayList<>();
        fields.add(Commarea.Field.alphanumeric(ACUP_CHANGE_ACTION, 1).withValue(Text.lowValues(1)));   // VALUE LOW-VALUES
        for (String age : List.of("OLD", "NEW")) {
            DETAILS.forEach(d -> fields.add(Commarea.Field.alphanumeric("ACUP-" + age + "-" + d.getKey(), d.getValue())));
        }
        return new Commarea.Layout(fields);
    }

    /** The five amounts of the details, S9(10)V99 REDEFINES of an X(12) field. */
    static final List<String> AMOUNTS = List.of("CURR-BAL", "CREDIT-LIMIT", "CASH-CREDIT-LIMIT", "CURR-CYC-CREDIT", "CURR-CYC-DEBIT");

    /**
     * The unsigned numeric REDEFINES the program tests as numbers (88 levels, {@code = 0}), held as DISPLAY fields so
     * that the shared reading of a DISPLAY field that holds bytes that are not digits applies (decision S12): a space or
     * a LOW-VALUE reads as the digit 0; a field holding any other character has no value that reading defines.
     */
    static final Commarea.Layout NUMERIC_CHECKS = new Commarea.Layout(List.of(
            Commarea.Field.of("WS-EDIT-DATE-CC-N", "9(02)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-DATE-YY-N", "9(02)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-DATE-CCYY-N", "9(04)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-DATE-MM-N", "9(02)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-DATE-DD-N", "9(02)", Usage.DISPLAY),
            Commarea.Field.of("WS-SEVERITY-N", "9(04)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-US-SSN-PART1-N", "9(03)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-US-PHONE-NUMA-N", "9(03)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-US-PHONE-NUMB-N", "9(03)", Usage.DISPLAY),
            Commarea.Field.of("WS-EDIT-US-PHONE-NUMC-N", "9(04)", Usage.DISPLAY),
            Commarea.Field.of("ACUP-NEW-CUST-FICO-SCORE", "9(03)", Usage.DISPLAY),
            Commarea.Field.of("CC-ACCT-ID-N", "9(11)", Usage.DISPLAY),
            Commarea.Field.of("NUMBER-9-11", "9(11)", Usage.DISPLAY),
            Commarea.Field.of("NUMBER-9-09", "9(09)", Usage.DISPLAY)));

    private static final CompilerProfile PROFILE = CompilerProfile.PROVISIONAL;
    /** The zoned decimal of an S9(10)V99 field, as the characters of its bytes in the code page of the legacy (CP037). */
    private static final FieldCodec ZONED = new FieldCodec(CodePage.CP037, PROFILE);
    private static final FieldType S9_10V99 = FieldType.of("S9(10)V99", Usage.DISPLAY);
    private static final FieldType NINE_2 = FieldType.of("9(02)", Usage.DISPLAY);
    /** WS-EDIT-CURRENCY-9-2-F, COACTUPC.cbl:371. */
    private static final String WS_EDIT_CURRENCY_9_2_F = "+ZZZ,ZZZ,ZZZ.99";

    @Override
    public String name() {
        return "COACTUPC";
    }

    @Override
    public Reply handle(Task task) {
        Run run = new Run(task);
        try {
            run.main();
        } catch (TaskEnd end) {
            // EXEC CICS RETURN or XCTL: control does not come back to the program
        } catch (AbendRoutine.Raised abend) {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE), COACTUPC.cbl:862-864; the routine, :4203-4228
            throw AbendRoutine.run(run.abendData, LIT_THISPGM, AbendRoutine.Form.SEND_ERASE, task.responses(), run.sends);
        }
        return new Reply(List.copyOf(run.sends), Optional.of(run.transfer), run.transferCommarea, List.of(), 0);
    }

    /** RETURN and XCTL end the task where they are issued. */
    private static final class TaskEnd extends RuntimeException {
        TaskEnd() {
            super(null, null, false, false);
        }
    }

    /**
     * The commarea of a reply: the elementary fields, then the REDEFINES the scenarios name (the same bytes read another
     * way). A view is never read back by {@link Run#receiveThisProgcommarea}: only the elementary fields are.
     */
    static Map<String, String> views(Commarea area) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String age : List.of("OLD", "NEW")) {
            String p = "ACUP-" + age + "-";
            out.put(p + "ACCT-ID", area.get(p + "ACCT-ID-X"));
            for (String amount : AMOUNTS) {
                out.put(p + amount + "-N", amountView(area.get(p + amount)));
            }
            for (String[] date : new String[][] {{"OPEN-DATE", "OPEN"}, {"EXPIRAION-DATE", "EXP"}, {"REISSUE-DATE", "REISSUE"},
                    {"CUST-DOB-YYYY-MM-DD", "CUST-DOB"}}) {
                String d = area.get(p + date[0]);
                out.put(p + date[1] + "-YEAR", d.substring(0, 4));
                out.put(p + date[1] + "-MON", d.substring(4, 6));
                out.put(p + date[1] + "-DAY", d.substring(6, 8));
            }
            out.put(p + "CUST-ID", area.get(p + "CUST-ID-X"));
            for (String n : List.of("1", "2")) {
                String phone = area.get(p + "CUST-PHONE-NUM-" + n);
                out.put(p + "CUST-PHONE-NUM-" + n + "A", phone.substring(1, 4));
                out.put(p + "CUST-PHONE-NUM-" + n + "B", phone.substring(5, 8));
                out.put(p + "CUST-PHONE-NUM-" + n + "C", phone.substring(9, 13));
            }
            out.put(p + "CUST-SSN", area.get(p + "CUST-SSN-X"));
            out.put(p + "CUST-FICO-SCORE", area.get(p + "CUST-FICO-SCORE-X"));
        }
        String ssn = area.get("ACUP-NEW-CUST-SSN-X");
        out.put("ACUP-NEW-CUST-SSN-1", ssn.substring(0, 3));
        out.put("ACUP-NEW-CUST-SSN-2", ssn.substring(3, 5));
        out.put("ACUP-NEW-CUST-SSN-3", ssn.substring(5, 9));
        return out;
    }

    /** An S9(10)V99 REDEFINES as the scenarios write a signed number: sign, ten digits, point, two digits. */
    static String amountView(String x12) {
        Optional<BigDecimal> v = zonedValue(x12);
        if (v.isEmpty()) {
            return x12;                                  // bytes that are not a zoned number: shown as they are
        }
        String digits = String.format("%012d", v.get().unscaledValue().abs());
        return (v.get().signum() < 0 ? "-" : "+") + digits.substring(0, 10) + "." + digits.substring(10);
    }

    /** The characters an S9(10)V99 DISPLAY field holds for a value (zoned decimal, sign in the zone of the last digit). */
    static String zoned(BigDecimal value) {
        return CodePage.CP037.decode(ZONED.encode(S9_10V99, Store.move(value, S9_10V99, PROFILE)));
    }

    /** The value of an S9(10)V99 DISPLAY field from its characters; empty when they are not a zoned number. */
    static Optional<BigDecimal> zonedValue(String x12) {
        if (x12.length() != 12 || x12.chars().anyMatch(c -> c > 0xFF)) {
            return Optional.empty();
        }
        Decoded d = ZONED.decode(S9_10V99, CodePage.CP037.encode(x12));
        return d instanceof Decoded.Valid v ? Optional.of(v.value()) : Optional.empty();
    }

    /** The working storage of one task (COACTUPC.cbl:34-850) and what the task sends. */
    private static final class Run {
        // WS-MISC-STORAGE, COACTUPC.cbl:35-528; set as INITIALIZE leaves it by initializeWsMiscStorage()
        int wsRespCd;
        int wsReasCd;
        String wsTranid;
        // WS-GENERIC-EDITS, :52-146
        String wsEditVariableName;              // X(25)
        String wsEditSignedNumber9v2X;          // X(15)
        String wsFlgSignedNumberEdit;           // X(1)
        String wsEditAlphanumOnly;              // X(256)
        int wsEditAlphanumLength;               // S9(4) COMP-3
        String wsEditAlphaOnlyFlags;            // X(1)
        String wsEditAlphanumOnlyFlags;         // X(1)
        String wsEditMandatoryFlags;            // X(1)
        String wsEditYesNo;                     // X(1)
        String wsEditUsPhoneNum;                // X(15): NUMA (2:3), NUMB (6:3), NUMC (10:4)
        String wsEditUsPhoneNumFlgs;            // 3 x X(1): A, B, C
        String wsEditUsSsnPart1;                // X(3)
        String wsEditUsSsnFlgs;                 // 3 x X(1)
        // WS-CALCULATION-VARS, :151-160
        int wsDivBy;
        int wsDividend;
        int wsRemainder;
        // CSUTLDWY, :166
        String wsEditDateCcyymmdd;              // X(8): CC, YY, MM, DD
        int wsEditDateBinary;
        String wsCurrentDateYyyymmdd;           // X(8)
        int wsCurrentDateBinary;
        String wsEditDateFlgs;                  // 3 x X(1): year, month, day
        String wsDateFormat;                    // X(8)
        String wsDateValidationResult;          // X(80), CSUTLDWY.cpy:64-89
        // flags, :168-352
        String wsDatachangedFlag;
        String wsInputFlag;                     // 88 INPUT-OK '0', INPUT-ERROR '1'
        String wsPfkFlag;                       // 88 PFK-VALID '0', PFK-INVALID '1'
        String wsEditAcctFlag;                  // 88 FLG-ACCTFILTER-ISVALID '1', -NOT-OK '0', -BLANK ' '
        String wsEditCustFlag;
        // WS-NON-KEY-FLAGS, :191-352
        String wsEditAcctStatus;
        String wsEditCreditLimit;
        String wsEditCashCreditLimit;
        String wsEditCurrBal;
        String wsEditCurrCycCredit;
        String wsEditCurrCycDebit;
        String wsEditDtOfBirthFlgs;             // 3
        String wsEditFicoScoreFlgs;
        String wsEditOpenDateFlgs;              // 3
        String wsExpiryDateFlgs;                // 3
        String wsEditReissueDateFlgs;           // 3
        String wsEditFirstNameFlgs;
        String wsEditMiddleNameFlgs;
        String wsEditLastNameFlgs;
        String wsEditAddressLine1Flgs;
        String wsEditAddressLine2Flgs;
        String wsEditCityFlgs;
        String wsEditStateFlgs;
        String wsEditZipcodeFlgs;
        String wsEditCountryFlgs;
        String wsEditPhoneNum1Flgs;             // 3
        String wsEditPhoneNum2Flgs;             // 3
        String wsEftAccountIdFlgs;
        String wsEditPriCardholder;
        // WS-XREF-RID and WS-FILE-READ-FLAGS, :376-388
        String wsCardRidCustId;                 // 9(09), held as its characters (WS-CARD-RID-CUST-ID-X)
        String wsCardRidAcctId;                 // 9(11), held as its characters (WS-CARD-RID-ACCT-ID-X)
        String wsAccountMasterReadFlag;         // 88 FOUND-ACCT-IN-MASTER '1'
        String wsCustMasterReadFlag;            // 88 FOUND-CUST-IN-MASTER '1'
        // WS-FILE-ERROR-MESSAGE, :389-408
        String errorOpname;
        String errorFile;
        String errorResp;
        String errorResp2;
        // ALPHA-VARS-FOR-DATA-EDITING, :411-416
        String acupNewCreditLimitX;
        String acupNewCashCreditLimitX;
        String acupNewCurrBalX;
        String acupNewCurrCycCreditX;
        String acupNewCurrCycDebitX;
        String wsInfoMsg;                       // X(40)
        String wsReturnMsg;                     // X(75)

        final CcWorkArea ccWorkArea = new CcWorkArea();                                  // COPY CVCRD01Y
        final Commarea carddemoCommarea = CardDemoCommarea.newArea();                     // COPY COCOM01Y
        final Commarea wsThisProgcommarea = WS_THIS_PROGCOMMAREA.newArea();
        final Commarea numericChecks = NUMERIC_CHECKS.newArea();
        final SymbolicMap cactupa = SymbolicMap.of("CACTUPA");                            // COPY COACTUP
        final WsDateTime wsDateTime = new WsDateTime();                                   // COPY CSDAT01Y
        final AbendData abendData = new AbendData();                                      // COPY CSMSG02Y
        /** The subprogram CSUTLDTC, loaded once for the run unit of the task. */
        final Csutldtc csutldtc = new Csutldtc();

        // COPY CVACT01Y, ACCOUNT-RECORD: working storage without VALUE, LOW-VALUES in a new task; a signed zoned field of
        // LOW-VALUES is read as zero, as COACTVWC reads it
        Account accountRecord = new Account(0, Text.lowValues(1), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                Text.lowValues(10), Text.lowValues(10), Text.lowValues(10), BigDecimal.ZERO, BigDecimal.ZERO,
                Text.lowValues(10), Text.lowValues(10));
        // COPY CVCUS01Y, CUSTOMER-RECORD, the same way
        Customer customerRecord = new Customer(0, Text.lowValues(25), Text.lowValues(25), Text.lowValues(25),
                Text.lowValues(50), Text.lowValues(50), Text.lowValues(50), Text.lowValues(2), Text.lowValues(3), Text.lowValues(10),
                Text.lowValues(15), Text.lowValues(15), 0, Text.lowValues(20), Text.lowValues(10), Text.lowValues(10),
                Text.lowValues(1), 0);
        // COPY CVACT03Y, CARD-XREF-RECORD: the fields the program moves
        String xrefCardNum = Text.lowValues(16);
        long xrefCustId;

        final Task task;
        KeyedFile<Long, Account> acctFile;
        KeyedFile<Long, Customer> custFile;
        final List<Reply.Send> sends = new ArrayList<>();
        Reply.Transfer transfer;
        Map<String, String> transferCommarea = Map.of();

        Run(Task task) {
            this.task = task;
            initializeWsMiscStorage();
        }

        /** INITIALIZE WS-MISC-STORAGE: PIC X to spaces, numeric to zero; the FILLERs keep their VALUE. */
        void initializeWsMiscStorage() {
            wsRespCd = 0;
            wsReasCd = 0;
            wsTranid = Text.spaces(4);
            wsEditVariableName = Text.spaces(25);
            wsEditSignedNumber9v2X = Text.spaces(15);
            wsFlgSignedNumberEdit = " ";
            wsEditAlphanumOnly = Text.spaces(256);
            wsEditAlphanumLength = 0;
            wsEditAlphaOnlyFlags = " ";
            wsEditAlphanumOnlyFlags = " ";
            wsEditMandatoryFlags = " ";
            wsEditYesNo = " ";
            wsEditUsPhoneNum = Text.spaces(15);
            wsEditUsPhoneNumFlgs = Text.spaces(3);
            wsEditUsSsnPart1 = Text.spaces(3);
            wsEditUsSsnFlgs = Text.spaces(3);
            wsDivBy = 0;
            wsDividend = 0;
            wsRemainder = 0;
            wsEditDateCcyymmdd = Text.spaces(8);
            wsEditDateBinary = 0;
            wsCurrentDateYyyymmdd = Text.spaces(8);
            wsCurrentDateBinary = 0;
            wsEditDateFlgs = Text.spaces(3);
            wsDateFormat = Text.spaces(8);
            wsDateValidationResult = dateValidationResult(Text.spaces(4), Text.spaces(4), Text.spaces(15), Text.spaces(10),
                    Text.spaces(10));
            wsDatachangedFlag = " ";
            wsInputFlag = " ";
            wsPfkFlag = " ";
            wsEditAcctFlag = " ";
            wsEditCustFlag = " ";
            setNonKeyFlags(" ");
            wsCardRidCustId = "0".repeat(9);
            wsCardRidAcctId = "0".repeat(11);
            wsAccountMasterReadFlag = " ";
            wsCustMasterReadFlag = " ";
            errorOpname = Text.spaces(8);
            errorFile = Text.spaces(9);
            errorResp = Text.spaces(10);
            errorResp2 = Text.spaces(10);
            acupNewCreditLimitX = Text.spaces(15);
            acupNewCashCreditLimitX = Text.spaces(15);
            acupNewCurrBalX = Text.spaces(15);
            acupNewCurrCycCreditX = Text.spaces(15);
            acupNewCurrCycDebitX = Text.spaces(15);
            wsInfoMsg = Text.spaces(40);
            wsReturnMsg = Text.spaces(75);
        }

        /** MOVE c TO WS-NON-KEY-FLAGS: every flag byte of the group (LOW-VALUES at :1466 and :2789; spaces by INITIALIZE). */
        void setNonKeyFlags(String c) {
            wsEditAcctStatus = c;
            wsEditCreditLimit = c;
            wsEditCashCreditLimit = c;
            wsEditCurrBal = c;
            wsEditCurrCycCredit = c;
            wsEditCurrCycDebit = c;
            wsEditDtOfBirthFlgs = c.repeat(3);
            wsEditFicoScoreFlgs = c;
            wsEditOpenDateFlgs = c.repeat(3);
            wsExpiryDateFlgs = c.repeat(3);
            wsEditReissueDateFlgs = c.repeat(3);
            wsEditFirstNameFlgs = c;
            wsEditMiddleNameFlgs = c;
            wsEditLastNameFlgs = c;
            wsEditAddressLine1Flgs = c;
            wsEditAddressLine2Flgs = c;
            wsEditCityFlgs = c;
            wsEditStateFlgs = c;
            wsEditZipcodeFlgs = c;
            wsEditCountryFlgs = c;
            wsEditPhoneNum1Flgs = c.repeat(3);
            wsEditPhoneNum2Flgs = c.repeat(3);
            wsEftAccountIdFlgs = c;
            wsEditPriCardholder = c;
        }

        // ------------------------------------------------------------ 0000-MAIN, COACTUPC.cbl:859-1005
        void main() {
            // EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE): COACTUPC.handle catches AbendRoutine.Raised
            ccWorkArea.initialize();                         // INITIALIZE CC-WORK-AREA WS-MISC-STORAGE WS-COMMAREA
            initializeWsMiscStorage();
            wsTranid = LIT_THISTRANID;
            wsReturnMsg = Text.spaces(75);                   // SET WS-RETURN-MSG-OFF TO TRUE

            // the second condition reads working storage before the MOVE below: LOW-VALUES in a new task
            if (task.commarea().isEmpty() || (carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_MENUPGM) && !pgmReenter())) {
                carddemoCommarea.initialize();
                initializeThisProgcommarea();
                setPgmEnter();
                setChangeAction(Text.lowValues(1));          // SET ACUP-DETAILS-NOT-FETCHED TO TRUE
            } else {
                carddemoCommarea.receive(task.commarea().get());   // DFHCOMMAREA(1:LENGTH OF CARDDEMO-COMMAREA)
                receiveThisProgcommarea(task.commarea().get());    // the bytes after it
            }

            ccWorkArea.storePfKey(task.stimulus());          // PERFORM YYYY-STORE-PFKEY

            wsPfkFlag = "1";                                 // SET PFK-INVALID TO TRUE
            if (aid(CcWorkArea.CCARD_AID_ENTER) || aid(CcWorkArea.CCARD_AID_PFK03)
                    || (aid(CcWorkArea.CCARD_AID_PFK05) && changeActionIs(ACUP_CHANGES_OK_NOT_CONFIRMED))
                    || (aid(CcWorkArea.CCARD_AID_PFK12) && !detailsNotFetched())) {
                wsPfkFlag = "0";
            }
            if (wsPfkFlag.equals("1")) {
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_ENTER);
            }

            if (aid(CcWorkArea.CCARD_AID_PFK03)) {
                // USER PRESSES PF03 TO EXIT: XCTL TO CALLING PROGRAM OR MAIN MENU
                ccWorkArea.setCcardAid(CcWorkArea.CCARD_AID_PFK03);
                String fromTranid = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_TRANID, empty(fromTranid) ? LIT_MENUTRANID : fromTranid);
                String fromProgram = carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_PROGRAM);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_TO_PROGRAM, empty(fromProgram) ? LIT_MENUPGM : fromProgram);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_TRANID, LIT_THISTRANID);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_THISPGM);

                carddemoCommarea.move(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_USER);
                setPgmEnter();
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_THISMAPSET);
                carddemoCommarea.move(CardDemoCommarea.CDEMO_LAST_MAP, LIT_THISMAP);

                syncpoint();                                 // EXEC CICS SYNCPOINT
                // EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA(CARDDEMO-COMMAREA)
                transfer = new Reply.Transfer(Reply.Transfer.Kind.XCTL,
                        Optional.of(carddemoCommarea.get(CardDemoCommarea.CDEMO_TO_PROGRAM).stripTrailing()), Optional.empty());
                transferCommarea = carddemoCommarea.asMap();
                throw new TaskEnd();
            } else if ((detailsNotFetched() && pgmEnter())
                    || (carddemoCommarea.is(CardDemoCommarea.CDEMO_FROM_PROGRAM, LIT_MENUPGM) && !pgmReenter())) {
                // FRESH ENTRY INTO PROGRAM: ASK THE USER FOR THE KEYS TO FETCH THE ACCOUNT TO BE UPDATED
                initializeThisProgcommarea();
                sendMap();
                setPgmReenter();
                setChangeAction(Text.lowValues(1));
                commonReturn();
            } else if (changeActionIs(ACUP_CHANGES_OKAYED_AND_DONE) || changesFailed()) {
                // ACCT DATA CHANGES REVIEWED, OKAYED AND DONE (OR FAILED): ASK THE USER FOR FRESH SEARCH CRITERIA
                initializeThisProgcommarea();
                initializeWsMiscStorage();
                carddemoCommarea.initialize(CardDemoCommarea.CDEMO_ACCT_ID);
                setPgmEnter();
                sendMap();
                setPgmReenter();
                setChangeAction(Text.lowValues(1));
                commonReturn();
            } else {
                // ACCT DATA HAS BEEN PRESENTED TO USER: CHECK THE USER INPUTS, DECIDE WHAT TO DO
                processInputs();
                decideAction();
                sendMap();
                commonReturn();
            }
        }

        /** EXEC CICS SYNCPOINT (:952-954), announced to the test hook (a forced ABEND abends the task there). */
        void syncpoint() {
            AbendRoutine.at(task.responses(), "SYNCPOINT", "");
            task.unitOfWork().commit();
        }

        // ------------------------------------------------------------ COMMON-RETURN, COACTUPC.cbl:1007-1020
        void commonReturn() {
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            // MOVE CARDDEMO-COMMAREA TO WS-COMMAREA, then WS-THIS-PROGCOMMAREA after it
            Map<String, String> wsCommarea = new LinkedHashMap<>(carddemoCommarea.asMap());
            wsCommarea.putAll(wsThisProgcommarea.asMap());
            wsCommarea.putAll(views(wsThisProgcommarea));
            // EXEC CICS RETURN TRANSID(LIT-THISTRANID) COMMAREA(WS-COMMAREA) LENGTH(LENGTH OF WS-COMMAREA)
            transfer = new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of(LIT_THISTRANID));
            transferCommarea = wsCommarea;
            throw new TaskEnd();
        }

        // ------------------------------------------------------------ 1000-PROCESS-INPUTS, COACTUPC.cbl:1025-1038
        void processInputs() {
            receiveMap();
            editMapInputs();
            ccWorkArea.ccardErrorMsg = Text.move(wsReturnMsg, CcWorkArea.CCARD_ERROR_MSG_LENGTH);
            ccWorkArea.ccardNextProg = Text.move(LIT_THISPGM, CcWorkArea.CCARD_NEXT_PROG_LENGTH);
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);
        }

        // ------------------------------------------------------------ 1100-RECEIVE-MAP, COACTUPC.cbl:1039-1428
        void receiveMap() {
            // EXEC CICS RECEIVE MAP(LIT-THISMAP) MAPSET(LIT-THISMAPSET) INTO(CACTUPAI) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "RECEIVE", LIT_THISMAP);
            if (performed(forced)) {
                cactupa.receive(task.stimulus() instanceof Task.KeyPressed k ? k.fields() : Map.of());
                wsRespCd = Dfhresp.NORMAL;
            } else {
                // a failed RECEIVE moves nothing into the map, except what the test states the area holds after it
                cactupa.setInput(Cics.area(forced, "INTO"));
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
            // the program never tests WS-RESP-CD after the RECEIVE

            initializeDetails("NEW");                        // INITIALIZE ACUP-NEW-DETAILS

            // Account Master data
            String acctsid = cactupa.get("ACCTSID");
            if (starOrSpaces(acctsid)) {
                ccWorkArea.ccAcctId = Text.lowValues(CcWorkArea.CC_ACCT_ID_LENGTH);
                nw("ACCT-ID-X", Text.lowValues(11));
            } else {
                ccWorkArea.ccAcctId = Text.move(acctsid, CcWorkArea.CC_ACCT_ID_LENGTH);
                nw("ACCT-ID-X", acctsid);
            }

            if (detailsNotFetched()) {
                return;                                      // GO TO 1100-RECEIVE-MAP-EXIT
            }

            receiveOrLowValues("ACSTTUS", "ACTIVE-STATUS");

            // Credit Limit, Cash Limit, Current Balance, Current Cycle Credit, Current Cycle Debit: the -X field takes what
            // was typed, and the commarea field the value of NUMVAL-C when TEST-NUMVAL-C finds it valid
            acupNewCreditLimitX = receiveAmount("ACRDLIM", "CREDIT-LIMIT");
            acupNewCashCreditLimitX = receiveAmount("ACSHLIM", "CASH-CREDIT-LIMIT");
            acupNewCurrBalX = receiveAmount("ACURBAL", "CURR-BAL");
            acupNewCurrCycCreditX = receiveAmount("ACRCYCR", "CURR-CYC-CREDIT");
            acupNewCurrCycDebitX = receiveAmount("ACRCYDB", "CURR-CYC-DEBIT");

            // Open date, Expiry date, Reissue date
            receivePart("OPNYEAR", "OPEN-DATE", 0, 4);
            receivePart("OPNMON", "OPEN-DATE", 4, 2);
            receivePart("OPNDAY", "OPEN-DATE", 6, 2);
            receivePart("EXPYEAR", "EXPIRAION-DATE", 0, 4);
            receivePart("EXPMON", "EXPIRAION-DATE", 4, 2);
            receivePart("EXPDAY", "EXPIRAION-DATE", 6, 2);
            receivePart("RISYEAR", "REISSUE-DATE", 0, 4);
            receivePart("RISMON", "REISSUE-DATE", 4, 2);
            receivePart("RISDAY", "REISSUE-DATE", 6, 2);

            // Account Group
            receiveOrLowValues("AADDGRP", "GROUP-ID");

            // Customer Master data: Customer Id (actually not editable), Social Security Number
            receiveOrLowValues("ACSTNUM", "CUST-ID-X");
            receivePart("ACTSSN1", "CUST-SSN-X", 0, 3);
            receivePart("ACTSSN2", "CUST-SSN-X", 3, 2);
            receivePart("ACTSSN3", "CUST-SSN-X", 5, 4);

            // Date of birth
            receivePart("DOBYEAR", "CUST-DOB-YYYY-MM-DD", 0, 4);
            receivePart("DOBMON", "CUST-DOB-YYYY-MM-DD", 4, 2);
            receivePart("DOBDAY", "CUST-DOB-YYYY-MM-DD", 6, 2);

            // FICO, First Name, Middle Name, Last Name, Address
            receiveOrLowValues("ACSTFCO", "CUST-FICO-SCORE-X");
            receiveOrLowValues("ACSFNAM", "CUST-FIRST-NAME");
            receiveOrLowValues("ACSMNAM", "CUST-MIDDLE-NAME");
            receiveOrLowValues("ACSLNAM", "CUST-LAST-NAME");
            receiveOrLowValues("ACSADL1", "CUST-ADDR-LINE-1");
            receiveOrLowValues("ACSADL2", "CUST-ADDR-LINE-2");
            receiveOrLowValues("ACSCITY", "CUST-ADDR-LINE-3");
            receiveOrLowValues("ACSSTTE", "CUST-ADDR-STATE-CD");
            receiveOrLowValues("ACSCTRY", "CUST-ADDR-COUNTRY-CD");
            receiveOrLowValues("ACSZIPC", "CUST-ADDR-ZIP");

            // Phone numbers: the parts of the X(15) field, (2:3), (6:3), (10:4)
            receivePart("ACSPH1A", "CUST-PHONE-NUM-1", 1, 3);
            receivePart("ACSPH1B", "CUST-PHONE-NUM-1", 5, 3);
            receivePart("ACSPH1C", "CUST-PHONE-NUM-1", 9, 4);
            receivePart("ACSPH2A", "CUST-PHONE-NUM-2", 1, 3);
            receivePart("ACSPH2B", "CUST-PHONE-NUM-2", 5, 3);
            receivePart("ACSPH2C", "CUST-PHONE-NUM-2", 9, 4);

            // Government Id, EFT Code, Primary Holder Indicator
            receiveOrLowValues("ACSGOVT", "CUST-GOVT-ISSUED-ID");
            receiveOrLowValues("ACSEFTC", "CUST-EFT-ACCOUNT-ID");
            receiveOrLowValues("ACSPFLG", "CUST-PRI-HOLDER-IND");
        }

        /** {@code IF <field>I = '*' OR <field>I = SPACES MOVE LOW-VALUES TO target ELSE MOVE <field>I TO target}. */
        private void receiveOrLowValues(String mapField, String suffix) {
            String v = cactupa.get(mapField);
            String target = "ACUP-NEW-" + suffix;
            move(target, starOrSpaces(v) ? Text.lowValues(get(target).length()) : v);
        }

        /** The same into a REDEFINES part of a field: {@code length} characters at {@code offset}. */
        private void receivePart(String mapField, String suffix, int offset, int length) {
            String v = cactupa.get(mapField);
            String target = "ACUP-NEW-" + suffix;
            String whole = get(target);
            String part = starOrSpaces(v) ? Text.lowValues(length) : Text.move(v, length);
            move(target, whole.substring(0, offset) + part + whole.substring(offset + length));
        }

        /**
         * An amount ({@code :1072-1140}): LOW-VALUES to the -X field when '*' or spaces, else what was typed; when
         * TEST-NUMVAL-C of the -X field is 0, COMPUTE the -N REDEFINES of the commarea field = NUMVAL-C of the map field
         * (the same characters). Returns the -X field.
         */
        private String receiveAmount(String mapField, String suffix) {
            String v = cactupa.get(mapField);
            if (starOrSpaces(v)) {
                return Text.lowValues(15);
            }
            String x = Text.move(v, 15);
            if (LocalFunctions.testNumvalC(x) == 0) {
                nw(suffix, zoned(Functions.numvalC(v)));      // COMPUTE ... = FUNCTION NUMVAL-C(...), no ROUNDED
            }
            return x;
        }

        // ------------------------------------------------------------ 1200-EDIT-MAP-INPUTS, COACTUPC.cbl:1429-1680
        void editMapInputs() {
            wsInputFlag = "0";                                // SET INPUT-OK

            if (detailsNotFetched()) {
                // VALIDATE THE SEARCH KEYS
                editAccount();
                for (int i = 0; i < 11; i++) {                // MOVE LOW-VALUES TO ACUP-OLD-ACCT-DATA
                    String f = "ACUP-OLD-" + DETAILS.get(i).getKey();
                    move(f, Text.lowValues(get(f).length()));
                }
                if (wsEditAcctFlag.equals(" ")) {             // FLG-ACCTFILTER-BLANK
                    wsReturnMsg = NO_SEARCH_CRITERIA_RECEIVED;
                }
                return;                                       // GO TO 1200-EDIT-MAP-INPUTS-EXIT
            }

            // SEARCH KEYS ALREADY VALIDATED AND DATA FETCHED
            wsInfoMsg = FOUND_ACCOUNT_DATA;
            wsAccountMasterReadFlag = "1";
            wsEditAcctFlag = "1";
            wsCustMasterReadFlag = "1";
            wsEditCustFlag = "1";

            compareOldNew();

            if (wsDatachangedFlag.equals("0") || changeActionIs(ACUP_CHANGES_OK_NOT_CONFIRMED)
                    || changeActionIs(ACUP_CHANGES_OKAYED_AND_DONE)) {
                setNonKeyFlags(LOW);
                return;                                       // GO TO 1200-EDIT-MAP-INPUTS-EXIT
            }

            setChangeAction(ACUP_CHANGES_NOT_OK);

            variable("Account Status");
            wsEditYesNo = nw("ACTIVE-STATUS");
            editYesNo();
            wsEditAcctStatus = wsEditYesNo;

            variable("Open Date");
            wsEditDateCcyymmdd = nw("OPEN-DATE");
            editDateCcyymmdd();
            wsEditOpenDateFlgs = wsEditDateFlgs;

            variable("Credit Limit");
            wsEditSignedNumber9v2X = acupNewCreditLimitX;
            editSigned9v2();
            wsEditCreditLimit = wsFlgSignedNumberEdit;

            variable("Expiry Date");
            wsEditDateCcyymmdd = nw("EXPIRAION-DATE");
            editDateCcyymmdd();
            wsExpiryDateFlgs = wsEditDateFlgs;

            variable("Cash Credit Limit");
            wsEditSignedNumber9v2X = acupNewCashCreditLimitX;
            editSigned9v2();
            wsEditCashCreditLimit = wsFlgSignedNumberEdit;

            variable("Reissue Date");
            wsEditDateCcyymmdd = nw("REISSUE-DATE");
            editDateCcyymmdd();
            wsEditReissueDateFlgs = wsEditDateFlgs;

            variable("Current Balance");
            wsEditSignedNumber9v2X = acupNewCurrBalX;
            editSigned9v2();
            wsEditCurrBal = wsFlgSignedNumberEdit;

            variable("Current Cycle Credit Limit");          // 26 characters into X(25)
            wsEditSignedNumber9v2X = acupNewCurrCycCreditX;
            editSigned9v2();
            wsEditCurrCycCredit = wsFlgSignedNumberEdit;

            variable("Current Cycle Debit Limit");
            wsEditSignedNumber9v2X = acupNewCurrCycDebitX;
            editSigned9v2();
            wsEditCurrCycDebit = wsFlgSignedNumberEdit;

            variable("SSN");
            editUsSsn();

            variable("Date of Birth");
            wsEditDateCcyymmdd = nw("CUST-DOB-YYYY-MM-DD");
            editDateCcyymmdd();
            wsEditDtOfBirthFlgs = wsEditDateFlgs;
            if (wsEditDtOfBirthFlgs.equals(LOW3)) {           // WS-EDIT-DT-OF-BIRTH-ISVALID
                editDateOfBirth();
                wsEditDtOfBirthFlgs = wsEditDateFlgs;
            }

            variable("FICO Score");
            alphanum(nw("CUST-FICO-SCORE-X"), 3);
            editNumReqd();
            wsEditFicoScoreFlgs = wsEditAlphanumOnlyFlags;
            if (wsEditFicoScoreFlgs.equals(LOW)) {
                editFicoScore();
            }

            // Edit names
            variable("First Name");
            alphanum(nw("CUST-FIRST-NAME"), 25);
            editAlphaReqd();
            wsEditFirstNameFlgs = wsEditAlphaOnlyFlags;

            variable("Middle Name");
            alphanum(nw("CUST-MIDDLE-NAME"), 25);
            editAlphaOpt();
            wsEditMiddleNameFlgs = wsEditAlphaOnlyFlags;

            variable("Last Name");
            alphanum(nw("CUST-LAST-NAME"), 25);
            editAlphaReqd();
            wsEditLastNameFlgs = wsEditAlphaOnlyFlags;

            variable("Address Line 1");
            alphanum(nw("CUST-ADDR-LINE-1"), 50);
            editMandatory();
            wsEditAddressLine1Flgs = wsEditMandatoryFlags;

            variable("State");
            alphanum(nw("CUST-ADDR-STATE-CD"), 2);
            editAlphaReqd();
            wsEditStateFlgs = wsEditAlphaOnlyFlags;
            if (wsEditAlphaOnlyFlags.equals(LOW)) {          // FLG-ALPHA-ISVALID
                editUsStateCd();
            }

            variable("Zip");
            alphanum(nw("CUST-ADDR-ZIP"), 5);
            editNumReqd();
            wsEditZipcodeFlgs = wsEditAlphanumOnlyFlags;

            // Address Line 2 is optional
            variable("City");
            alphanum(nw("CUST-ADDR-LINE-3"), 50);
            editAlphaReqd();
            wsEditCityFlgs = wsEditAlphaOnlyFlags;

            variable("Country");
            alphanum(nw("CUST-ADDR-COUNTRY-CD"), 3);
            editAlphaReqd();
            wsEditCountryFlgs = wsEditAlphaOnlyFlags;

            variable("Phone Number 1");
            wsEditUsPhoneNum = nw("CUST-PHONE-NUM-1");
            editUsPhoneNum();
            wsEditPhoneNum1Flgs = wsEditUsPhoneNumFlgs;

            variable("Phone Number 2");
            wsEditUsPhoneNum = nw("CUST-PHONE-NUM-2");
            editUsPhoneNum();
            wsEditPhoneNum2Flgs = wsEditUsPhoneNumFlgs;

            variable("EFT Account Id");
            alphanum(nw("CUST-EFT-ACCOUNT-ID"), 10);
            editNumReqd();
            wsEftAccountIdFlgs = wsEditAlphanumOnlyFlags;

            variable("Primary Card Holder");
            wsEditYesNo = nw("CUST-PRI-HOLDER-IND");
            editYesNo();
            wsEditPriCardholder = wsEditYesNo;

            // Cross field edits begin here
            if (wsEditStateFlgs.equals(LOW) && wsEditZipcodeFlgs.equals(LOW)) {
                editUsStateZipCd();
            }

            if (!inputError()) {
                setChangeAction(ACUP_CHANGES_OK_NOT_CONFIRMED);
            }
        }

        private void variable(String name) {
            wsEditVariableName = Text.move(name, 25);       // MOVE '...' TO WS-EDIT-VARIABLE-NAME
        }

        /** MOVE field TO WS-EDIT-ALPHANUM-ONLY, MOVE length TO WS-EDIT-ALPHANUM-LENGTH. */
        private void alphanum(String field, int length) {
            wsEditAlphanumOnly = Text.move(field, 256);
            wsEditAlphanumLength = length;
        }

        /** WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH). */
        private String alphanumRef() {
            return wsEditAlphanumOnly.substring(0, wsEditAlphanumLength);
        }

        // ------------------------------------------------------------ 1205-COMPARE-OLD-NEW, COACTUPC.cbl:1681-1779
        void compareOldNew() {
            wsDatachangedFlag = "0";                          // SET NO-CHANGES-FOUND

            if (nw("ACCT-ID-X").equals(old("ACCT-ID-X"))
                    && Functions.upperCase(nw("ACTIVE-STATUS")).equals(Functions.upperCase(old("ACTIVE-STATUS")))
                    && nw("CURR-BAL").equals(old("CURR-BAL"))
                    && nw("CREDIT-LIMIT").equals(old("CREDIT-LIMIT"))
                    && nw("CASH-CREDIT-LIMIT").equals(old("CASH-CREDIT-LIMIT"))
                    && nw("OPEN-DATE").equals(old("OPEN-DATE"))
                    && nw("EXPIRAION-DATE").equals(old("EXPIRAION-DATE"))
                    && nw("REISSUE-DATE").equals(old("REISSUE-DATE"))
                    && nw("CURR-CYC-CREDIT").equals(old("CURR-CYC-CREDIT"))
                    && nw("CURR-CYC-DEBIT").equals(old("CURR-CYC-DEBIT"))
                    && sameUpperTrim("GROUP-ID")) {
                // CONTINUE
            } else {
                wsDatachangedFlag = "1";                      // SET CHANGE-HAS-OCCURRED
                return;                                       // GO TO 1205-COMPARE-OLD-NEW-EXIT
            }

            if (sameUpperTrim("CUST-ID-X")
                    && sameUpperTrim("CUST-FIRST-NAME")
                    && sameUpperTrim("CUST-MIDDLE-NAME")
                    && sameUpperTrim("CUST-LAST-NAME")
                    && sameUpperTrim("CUST-ADDR-LINE-1")
                    && sameUpperTrim("CUST-ADDR-LINE-2")
                    && sameUpperTrim("CUST-ADDR-LINE-3")
                    && sameUpperTrim("CUST-ADDR-STATE-CD")
                    && sameUpperTrim("CUST-ADDR-COUNTRY-CD")
                    && sameUpperTrim("CUST-ADDR-ZIP")
                    && nw("CUST-PHONE-NUM-1").substring(1, 4).equals(old("CUST-PHONE-NUM-1").substring(1, 4))
                    && nw("CUST-PHONE-NUM-1").substring(5, 8).equals(old("CUST-PHONE-NUM-1").substring(5, 8))
                    && nw("CUST-PHONE-NUM-1").substring(9, 13).equals(old("CUST-PHONE-NUM-1").substring(9, 13))
                    && nw("CUST-PHONE-NUM-2").substring(1, 4).equals(old("CUST-PHONE-NUM-2").substring(1, 4))
                    && nw("CUST-PHONE-NUM-2").substring(5, 8).equals(old("CUST-PHONE-NUM-2").substring(5, 8))
                    && nw("CUST-PHONE-NUM-2").substring(9, 13).equals(old("CUST-PHONE-NUM-2").substring(9, 13))
                    && nw("CUST-SSN-X").equals(old("CUST-SSN-X"))
                    && sameUpperTrim("CUST-GOVT-ISSUED-ID")
                    && nw("CUST-DOB-YYYY-MM-DD").equals(old("CUST-DOB-YYYY-MM-DD"))
                    && nw("CUST-EFT-ACCOUNT-ID").equals(old("CUST-EFT-ACCOUNT-ID"))
                    && sameUpperTrim("CUST-PRI-HOLDER-IND")
                    && nw("CUST-FICO-SCORE-X").equals(old("CUST-FICO-SCORE-X"))) {
                wsReturnMsg = NO_CHANGES_DETECTED;
            } else {
                wsDatachangedFlag = "1";
            }
        }

        /**
         * {@code FUNCTION UPPER-CASE(FUNCTION TRIM(new)) = FUNCTION UPPER-CASE(FUNCTION TRIM(old))}: an alphanumeric
         * comparison, the shorter operand padded with spaces.
         */
        private boolean sameUpperTrim(String suffix) {
            return padded(Functions.upperCase(Functions.trim(nw(suffix))), Functions.upperCase(Functions.trim(old(suffix))));
        }

        // ------------------------------------------------------------ 1210-EDIT-ACCOUNT, COACTUPC.cbl:1783-1822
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
                nw("ACCT-ID-X", "0".repeat(11));              // MOVE ZEROES TO ACUP-NEW-ACCT-ID
                return;                                       // GO TO 1210-EDIT-ACCOUNT-EXIT
            }

            // Not numeric, not 11 characters
            nw("ACCT-ID-X", ccWorkArea.ccAcctId);             // MOVE CC-ACCT-ID TO ACUP-NEW-ACCT-ID, 11 to 11 characters
            if (!ccWorkArea.ccAcctIdIsNumeric() || ccWorkArea.ccAcctIdNEqualsZeros()) {
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize("Account Number if supplied must be a 11 digit", " Non-Zero Number")
                            .into(wsReturnMsg);
                }
                carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
            } else {
                carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_ID, ccWorkArea.ccAcctId);   // 11 digits
                wsEditAcctFlag = "1";                         // SET FLG-ACCTFILTER-ISVALID
            }
        }

        // ------------------------------------------------------------ 1215-EDIT-MANDATORY, COACTUPC.cbl:1824-1854
        void editMandatory() {
            wsEditMandatoryFlags = NOT_OK;
            if (notSupplied(alphanumRef())) {
                wsInputFlag = "1";
                wsEditMandatoryFlags = BLANK;
                message(" must be supplied.");
                return;
            }
            wsEditMandatoryFlags = LOW;
        }

        // ------------------------------------------------------------ 1220-EDIT-YESNO, COACTUPC.cbl:1856-1896
        void editYesNo() {
            // Not supplied
            if (wsEditYesNo.equals(LOW) || wsEditYesNo.equals(" ") || wsEditYesNo.equals("0")) {
                wsInputFlag = "1";
                wsEditYesNo = BLANK;                          // SET FLG-YES-NO-BLANK
                message(" must be supplied.");
                return;
            }
            if (!(wsEditYesNo.equals("Y") || wsEditYesNo.equals("N"))) {   // FLG-YES-NO-ISVALID
                wsInputFlag = "1";
                wsEditYesNo = NOT_OK;                         // SET FLG-YES-NO-NOT-OK
                message(" must be Y or N.");
            }
        }

        // ------------------------------------------------------------ 1225-EDIT-ALPHA-REQD, COACTUPC.cbl:1898-1953
        void editAlphaReqd() {
            wsEditAlphaOnlyFlags = NOT_OK;
            if (notSupplied(alphanumRef())) {
                wsInputFlag = "1";
                wsEditAlphaOnlyFlags = BLANK;
                message(" must be supplied.");
                return;
            }
            if (!onlyAlphabetsAndSpaces()) {
                wsInputFlag = "1";
                wsEditAlphaOnlyFlags = NOT_OK;
                message(" can have alphabets only.");
                return;
            }
            wsEditAlphaOnlyFlags = LOW;
        }

        // ------------------------------------------------------------ 1235-EDIT-ALPHA-OPT, COACTUPC.cbl:2012-2059
        void editAlphaOpt() {
            wsEditAlphaOnlyFlags = NOT_OK;
            if (notSupplied(alphanumRef())) {
                wsEditAlphaOnlyFlags = LOW;                   // optional: valid
                return;
            }
            if (!onlyAlphabetsAndSpaces()) {
                wsInputFlag = "1";
                wsEditAlphaOnlyFlags = NOT_OK;
                message(" can have alphabets only.");
                return;
            }
            wsEditAlphaOnlyFlags = LOW;
        }

        /**
         * {@code INSPECT WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH) CONVERTING LIT-ALL-ALPHA-FROM TO
         * LIT-ALPHA-SPACES-TO} (the 52 letters to spaces, {@code :1925-1928}, {@code :2031-2034}), then
         * {@code FUNCTION LENGTH(FUNCTION TRIM(...)) = 0}.
         */
        private boolean onlyAlphabetsAndSpaces() {
            String converted = alphanumRef().replaceAll("[A-Za-z]", " ");
            wsEditAlphanumOnly = converted + wsEditAlphanumOnly.substring(wsEditAlphanumLength);
            return Functions.length(Functions.trim(converted)) == 0;
        }

        /** {@code = LOW-VALUES OR = SPACES OR FUNCTION LENGTH(FUNCTION TRIM(...)) = 0}. */
        private static boolean notSupplied(String ref) {
            return Text.isLowValues(ref) || Text.isSpaces(ref) || Functions.length(Functions.trim(ref)) == 0;
        }

        // ------------------------------------------------------------ 1245-EDIT-NUM-REQD, COACTUPC.cbl:2109-2178
        void editNumReqd() {
            wsEditAlphanumOnlyFlags = NOT_OK;
            String ref = alphanumRef();
            if (notSupplied(ref)) {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = BLANK;
                message(" must be supplied.");
                return;
            }
            // Only all numeric allowed
            if (!CcWorkArea.isNumeric(ref)) {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = NOT_OK;
                message(" must be all numeric.");
                return;
            }
            // Must not be zero
            if (Functions.numval(ref).signum() == 0) {
                wsInputFlag = "1";
                wsEditAlphanumOnlyFlags = NOT_OK;
                message(" must not be zero.");
                return;
            }
            wsEditAlphanumOnlyFlags = LOW;
        }

        // ------------------------------------------------------------ 1250-EDIT-SIGNED-9V2, COACTUPC.cbl:2180-2223
        void editSigned9v2() {
            wsFlgSignedNumberEdit = NOT_OK;
            if (Text.isLowValues(wsEditSignedNumber9v2X) || Text.isSpaces(wsEditSignedNumber9v2X)) {
                wsInputFlag = "1";
                wsFlgSignedNumberEdit = BLANK;
                message(" must be supplied.");
                return;
            }
            if (LocalFunctions.testNumvalC(wsEditSignedNumber9v2X) != 0) {
                wsInputFlag = "1";
                wsFlgSignedNumberEdit = NOT_OK;
                message(" is not valid");
                return;
            }
            wsFlgSignedNumberEdit = LOW;
        }

        // ------------------------------------------------------------ 1260-EDIT-US-PHONE-NUM, COACTUPC.cbl:2225-2429
        void editUsPhoneNum() {
            String a = wsEditUsPhoneNum.substring(1, 4);      // WS-EDIT-US-PHONE-NUMA
            String b = wsEditUsPhoneNum.substring(5, 8);      // WS-EDIT-US-PHONE-NUMB
            String c = wsEditUsPhoneNum.substring(9, 13);     // WS-EDIT-US-PHONE-NUMC
            wsEditUsPhoneNumFlgs = "000";                     // SET WS-EDIT-US-PHONE-IS-INVALID
            // Not mandatory to enter a phone number; the third test is NUMA = SPACES OR NUMC = LOW-VALUES (:2238-2239)
            if ((Text.isSpaces(a) || Text.isLowValues(a)) && (Text.isSpaces(b) || Text.isLowValues(b))
                    && (Text.isSpaces(a) || Text.isLowValues(c))) {
                wsEditUsPhoneNumFlgs = LOW3;                  // SET WS-EDIT-US-PHONE-IS-VALID
                return;                                       // GO TO EDIT-US-PHONE-EXIT
            }
            editAreaCode(a);
            editUsPhonePrefix(b);
            editUsPhoneLinenum(c);
        }

        // EDIT-AREA-CODE, COACTUPC.cbl:2246-2315
        private void editAreaCode(String a) {
            if (Text.isSpaces(a) || Text.isLowValues(a)) {
                wsInputFlag = "1";
                phoneFlag(0, BLANK);
                message(": Area code must be supplied.");
                return;                                       // GO TO EDIT-US-PHONE-PREFIX
            }
            if (!CcWorkArea.isNumeric(a)) {
                wsInputFlag = "1";
                phoneFlag(0, NOT_OK);
                message(": Area code must be A 3 digit number.");
                return;
            }
            if (equalsNumber("WS-EDIT-US-PHONE-NUMA-N", a, 0)) {
                wsInputFlag = "1";
                phoneFlag(0, NOT_OK);
                message(": Area code cannot be zero");
                return;
            }
            // MOVE FUNCTION TRIM (WS-EDIT-US-PHONE-NUMA) TO WS-US-PHONE-AREA-CODE-TO-EDIT
            if (!CsLkpCdy.validGeneralPurpCode(Text.move(Functions.trim(a), 3))) {
                wsInputFlag = "1";
                phoneFlag(0, NOT_OK);
                message(": Not valid North America general purpose area code");
                return;
            }
            phoneFlag(0, LOW);
        }

        // EDIT-US-PHONE-PREFIX, COACTUPC.cbl:2316-2368
        private void editUsPhonePrefix(String b) {
            if (Text.isSpaces(b) || Text.isLowValues(b)) {
                wsInputFlag = "1";
                phoneFlag(1, BLANK);
                message(": Prefix code must be supplied.");
                return;                                       // GO TO EDIT-US-PHONE-LINENUM
            }
            if (!CcWorkArea.isNumeric(b)) {
                wsInputFlag = "1";
                phoneFlag(1, NOT_OK);
                message(": Prefix code must be A 3 digit number.");
                return;
            }
            if (equalsNumber("WS-EDIT-US-PHONE-NUMB-N", b, 0)) {
                wsInputFlag = "1";
                phoneFlag(1, NOT_OK);
                message(": Prefix code cannot be zero");
                return;
            }
            phoneFlag(1, LOW);
        }

        // EDIT-US-PHONE-LINENUM, COACTUPC.cbl:2370-2422
        private void editUsPhoneLinenum(String c) {
            if (Text.isSpaces(c) || Text.isLowValues(c)) {
                wsInputFlag = "1";
                phoneFlag(2, BLANK);
                message(": Line number code must be supplied.");
                return;                                       // GO TO EDIT-US-PHONE-EXIT
            }
            if (!CcWorkArea.isNumeric(c)) {
                wsInputFlag = "1";
                phoneFlag(2, NOT_OK);
                message(": Line number code must be A 4 digit number.");
                return;
            }
            if (equalsNumber("WS-EDIT-US-PHONE-NUMC-N", c, 0)) {
                wsInputFlag = "1";
                phoneFlag(2, NOT_OK);
                message(": Line number code cannot be zero");
                return;
            }
            phoneFlag(2, LOW);
        }

        private void phoneFlag(int i, String value) {
            wsEditUsPhoneNumFlgs = wsEditUsPhoneNumFlgs.substring(0, i) + value + wsEditUsPhoneNumFlgs.substring(i + 1);
        }

        // ------------------------------------------------------------ 1265-EDIT-US-SSN, COACTUPC.cbl:2431-2491
        void editUsSsn() {
            String ssn = nw("CUST-SSN-X");
            // Edit SSN Part 1
            variable("SSN: First 3 chars");
            alphanum(ssn.substring(0, 3), 3);
            editNumReqd();
            ssnFlag(0, wsEditAlphanumOnlyFlags);

            // the IF below ends at the period of :2488: parts 2 and 3 are edited only when part 1 is valid
            if (wsEditUsSsnFlgs.substring(0, 1).equals(LOW)) {
                wsEditUsSsnPart1 = ssn.substring(0, 3);
                if (invalidSsnPart1()) {
                    wsInputFlag = "1";
                    ssnFlag(0, NOT_OK);
                    message(": should not be 000, 666, or between 900 and 999");
                }

                // Edit SSN Part 2
                variable("SSN 4th & 5th chars");
                alphanum(ssn.substring(3, 5), 2);
                editNumReqd();
                ssnFlag(1, wsEditAlphanumOnlyFlags);

                // Edit SSN Part 3
                variable("SSN Last 4 chars");
                alphanum(ssn.substring(5, 9), 4);
                editNumReqd();
                ssnFlag(2, wsEditAlphanumOnlyFlags);
            }
        }

        /** 88 INVALID-SSN-PART1 VALUES 0, 666, 900 THRU 999 of WS-EDIT-US-SSN-PART1-N (:121-123). */
        private boolean invalidSsnPart1() {
            Optional<BigDecimal> v = numericValue("WS-EDIT-US-SSN-PART1-N", wsEditUsSsnPart1);
            return v.isPresent() && (v.get().signum() == 0 || v.get().intValue() == 666
                    || (v.get().intValue() >= 900 && v.get().intValue() <= 999));
        }

        private void ssnFlag(int i, String value) {
            wsEditUsSsnFlgs = wsEditUsSsnFlgs.substring(0, i) + value + wsEditUsSsnFlgs.substring(i + 1);
        }

        // ------------------------------------------------------------ 1270-EDIT-US-STATE-CD, COACTUPC.cbl:2493-2513
        void editUsStateCd() {
            if (!CsLkpCdy.validUsStateCode(Text.move(nw("CUST-ADDR-STATE-CD"), 2))) {
                wsInputFlag = "1";
                wsEditStateFlgs = NOT_OK;
                message(": is not a valid state code");
            }
        }

        // ------------------------------------------------------------ 1275-EDIT-FICO-SCORE, COACTUPC.cbl:2514-2533
        void editFicoScore() {
            if (!within("ACUP-NEW-CUST-FICO-SCORE", nw("CUST-FICO-SCORE-X"), 300, 850)) {   // FICO-RANGE-IS-VALID
                wsInputFlag = "1";
                wsEditFicoScoreFlgs = NOT_OK;
                message(": should be between 300 and 850");
            }
        }

        // ------------------------------------------------------------ 1280-EDIT-US-STATE-ZIP-CD, COACTUPC.cbl:2536-2560
        void editUsStateZipCd() {
            // STRING ACUP-NEW-CUST-ADDR-STATE-CD ACUP-NEW-CUST-ADDR-ZIP(1:2) DELIMITED BY SIZE INTO US-STATE-AND-FIRST-ZIP2
            String combo = StringStatement.string().delimitedBySize(nw("CUST-ADDR-STATE-CD"), nw("CUST-ADDR-ZIP").substring(0, 2))
                    .into(Text.spaces(4));
            if (!CsLkpCdy.validUsStateZipCd2Combo(combo)) {
                wsInputFlag = "1";
                wsEditStateFlgs = NOT_OK;
                wsEditZipcodeFlgs = NOT_OK;
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string().delimitedBySize("Invalid zip code for state").into(wsReturnMsg);
                }
            }
        }

        // ------------------------------------------------------------ CSUTLDPY.cpy: EDIT-DATE-CCYYMMDD THRU -EXIT

        /**
         * {@code PERFORM EDIT-DATE-CCYYMMDD THRU EDIT-DATE-CCYYMMDD-EXIT} ({@code CSUTLDPY.cpy:18-330}): the paragraphs run
         * one after the other; a GO TO to a paragraph's own exit ends that paragraph only, a GO TO to
         * EDIT-DATE-CCYYMMDD-EXIT ends the range.
         */
        void editDateCcyymmdd() {
            wsEditDateFlgs = "000";                           // SET WS-EDIT-DATE-IS-INVALID
            editYearCcyy();
            editMonth();
            editDay();
            if (!editDayMonthYear()) {
                return;                                       // GO TO EDIT-DATE-CCYYMMDD-EXIT
            }
            editDateLe();
            // EDIT-DATE-LE-EXIT, then the sentence after its EXIT (CSUTLDPY.cpy:324-327)
            wsEditDateFlgs = LOW3;                            // SET WS-EDIT-DATE-IS-VALID
        }

        // EDIT-YEAR-CCYY, CSUTLDPY.cpy:25-89
        private void editYearCcyy() {
            dateFlag(0, NOT_OK);
            String ccyy = wsEditDateCcyymmdd.substring(0, 4);
            // Not supplied
            if (Text.isLowValues(ccyy) || Text.isSpaces(ccyy)) {
                wsInputFlag = "1";
                dateFlag(0, BLANK);
                message(" : Year must be supplied.");
                return;                                       // GO TO EDIT-YEAR-CCYY-EXIT
            }
            // Not numeric
            if (!CcWorkArea.isNumeric(ccyy)) {
                wsInputFlag = "1";
                dateFlag(0, NOT_OK);
                message(" must be 4 digit number.");
                return;
            }
            // Century not reasonable: only 19 and 20
            String cc = ccyy.substring(0, 2);
            if (!(equalsNumber("WS-EDIT-DATE-CC-N", cc, 20) || equalsNumber("WS-EDIT-DATE-CC-N", cc, 19))) {
                wsInputFlag = "1";
                dateFlag(0, NOT_OK);
                message(" : Century is not valid.");
                return;
            }
            dateFlag(0, LOW);
        }

        // EDIT-MONTH, CSUTLDPY.cpy:90-137
        private void editMonth() {
            dateFlag(1, NOT_OK);
            String mm = wsEditDateCcyymmdd.substring(4, 6);
            if (Text.isLowValues(mm) || Text.isSpaces(mm)) {
                wsInputFlag = "1";
                dateFlag(1, BLANK);
                message(" : Month must be supplied.");
                return;
            }
            // Month not reasonable: 88 WS-VALID-MONTH VALUES 1 THROUGH 12 of WS-EDIT-DATE-MM-N
            if (!within("WS-EDIT-DATE-MM-N", mm, 1, 12)) {
                wsInputFlag = "1";
                dateFlag(1, NOT_OK);
                message(": Month must be a number between 1 and 12.");
                return;
            }
            if (Functions.testNumval(mm) == 0) {
                // COMPUTE WS-EDIT-DATE-MM-N = FUNCTION NUMVAL (WS-EDIT-DATE-MM)
                setDatePart(4, ninetwo(Functions.numval(mm)));
            } else {
                wsInputFlag = "1";
                dateFlag(1, NOT_OK);
                message(": Month must be a number between 1 and 12.");
                return;
            }
            dateFlag(1, LOW);
        }

        // EDIT-DAY, CSUTLDPY.cpy:140-189
        private void editDay() {
            dateFlag(2, LOW);                                 // SET FLG-DAY-ISVALID
            String dd = wsEditDateCcyymmdd.substring(6, 8);
            if (Text.isLowValues(dd) || Text.isSpaces(dd)) {
                wsInputFlag = "1";
                dateFlag(2, BLANK);
                message(" : Day must be supplied.");
                return;
            }
            if (Functions.testNumval(dd) == 0) {
                // COMPUTE WS-EDIT-DATE-DD-N = FUNCTION NUMVAL (WS-EDIT-DATE-DD)
                setDatePart(6, ninetwo(Functions.numval(dd)));
            } else {
                wsInputFlag = "1";
                dateFlag(2, NOT_OK);
                message(":day must be a number between 1 and 31.");
                return;
            }
            // 88 WS-VALID-DAY VALUES 1 THROUGH 31
            if (!within("WS-EDIT-DATE-DD-N", wsEditDateCcyymmdd.substring(6, 8), 1, 31)) {
                wsInputFlag = "1";
                dateFlag(2, NOT_OK);
                message(":day must be a number between 1 and 31.");
                return;
            }
            dateFlag(2, LOW);
        }

        /** EDIT-DAY-MONTH-YEAR, CSUTLDPY.cpy:192-268: false when it goes to EDIT-DATE-CCYYMMDD-EXIT. */
        private boolean editDayMonthYear() {
            String mm = wsEditDateCcyymmdd.substring(4, 6);
            String dd = wsEditDateCcyymmdd.substring(6, 8);
            boolean day31 = equalsNumber("WS-EDIT-DATE-DD-N", dd, 31);
            boolean thirtyOneDayMonth = in("WS-EDIT-DATE-MM-N", mm, 1, 3, 5, 7, 8, 10, 12);
            if (!thirtyOneDayMonth && day31) {
                dateError(true, true, false, ":Cannot have 31 days in this month.");
                return false;
            }
            boolean february = equalsNumber("WS-EDIT-DATE-MM-N", mm, 2);
            if (february && equalsNumber("WS-EDIT-DATE-DD-N", dd, 30)) {
                dateError(true, true, false, ":Cannot have 30 days in this month.");
                return false;
            }
            if (february && equalsNumber("WS-EDIT-DATE-DD-N", dd, 29)) {
                wsDivBy = equalsNumber("WS-EDIT-DATE-YY-N", wsEditDateCcyymmdd.substring(2, 4), 0) ? 400 : 4;
                // DIVIDE WS-EDIT-DATE-CCYY-N BY WS-DIV-BY GIVING WS-DIVIDEND REMAINDER WS-REMAINDER: a year that cannot
                // be read as a number (its flag is already in error) is taken as not divisible
                Optional<BigDecimal> ccyy = numericValue("WS-EDIT-DATE-CCYY-N", wsEditDateCcyymmdd.substring(0, 4));
                wsDividend = ccyy.map(v -> v.intValue() / wsDivBy).orElse(0);
                wsRemainder = ccyy.map(v -> v.intValue() % wsDivBy).orElse(1);
                if (wsRemainder != 0) {
                    dateError(true, true, true, ":Not a leap year.Cannot have 29 days in this month.");
                    return false;
                }
            }
            return wsEditDateFlgs.equals(LOW3);              // IF WS-EDIT-DATE-IS-VALID ... ELSE GO TO -EXIT
        }

        private void dateError(boolean day, boolean month, boolean year, String text) {
            wsInputFlag = "1";
            if (day) {
                dateFlag(2, NOT_OK);
            }
            if (month) {
                dateFlag(1, NOT_OK);
            }
            if (year) {
                dateFlag(0, NOT_OK);
            }
            message(text);
        }

        // EDIT-DATE-LE, CSUTLDPY.cpy:284-323
        private void editDateLe() {
            // INITIALIZE WS-DATE-VALIDATION-RESULT: the named fields to spaces, the FILLERs keep their VALUE
            wsDateValidationResult = dateValidationResult(Text.spaces(4), Text.spaces(4), Text.spaces(15), Text.spaces(10),
                    Text.spaces(10));
            wsDateFormat = "YYYYMMDD";
            callCsutldtc();
            if (equalsNumber("WS-SEVERITY-N", wsSeverity(), 0)) {
                // CONTINUE
            } else {
                wsInputFlag = "1";
                dateFlag(2, NOT_OK);
                dateFlag(1, NOT_OK);
                dateFlag(0, NOT_OK);
                if (wsReturnMsgOff()) {
                    wsReturnMsg = StringStatement.string().delimitedBySize(Functions.trim(wsEditVariableName),
                            " validation error Sev code: ", wsSeverity(), " Message code: ", wsMsgNo()).into(wsReturnMsg);
                }
                return;                                       // GO TO EDIT-DATE-LE-EXIT
            }
            if (!inputError()) {
                dateFlag(2, LOW);
            }
        }

        /**
         * CALL 'CSUTLDTC' USING WS-EDIT-DATE-CCYYMMDD, WS-DATE-FORMAT, WS-DATE-VALIDATION-RESULT ({@code CSUTLDPY.cpy:293-296}),
         * announced to the test hook as CALL CSUTLDTC before it takes effect (decision PC1). The two first arguments are
         * passed as the eight characters of the caller's fields (see the pull request of issue #28: CSUTLDTC declares
         * them X(10)). A forced answer of severity 0 is performed, any other is not; the detail of a forced answer
         * (WS-SEVERITY, else the answer itself, and WS-MSG-NO) replaces what the program reads back.
         */
        private void callCsutldtc() {
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "CALL", "CSUTLDTC");
            if (forced.isEmpty() || forced.get().response().strip().matches("0+")) {
                Map<String, String> using = new LinkedHashMap<>();
                using.put("LS-DATE", wsEditDateCcyymmdd);
                using.put("LS-DATE-FORMAT", wsDateFormat);
                using.put("LS-RESULT", wsDateValidationResult);
                Task call = new Task(task.transactionId(), Optional.of(using), new Task.Called(), task.clock(), task.database(),
                        task.files(), task.unitOfWork(), task.responses(), Map.of());
                Map<String, String> back = csutldtc.handle(call).commarea();
                wsDateValidationResult = Text.move(back.getOrDefault("LS-RESULT", wsDateValidationResult), 80);
            }
            if (forced.isPresent()) {
                Map<String, String> detail = forced.get().detail();
                String severity = detail.getOrDefault("WS-SEVERITY", forced.get().response().strip());
                String msgNo = detail.getOrDefault("WS-MSG-NO", wsMsgNo());
                wsDateValidationResult = Text.move(severity, 4) + wsDateValidationResult.substring(4, 15) + Text.move(msgNo, 4)
                        + wsDateValidationResult.substring(19);
            }
        }

        private String wsSeverity() {
            return wsDateValidationResult.substring(0, 4);
        }

        private String wsMsgNo() {
            return wsDateValidationResult.substring(15, 19);
        }

        /** WS-DATE-VALIDATION-RESULT, CSUTLDWY.cpy:64-89: the named fields and the FILLERs with their VALUE, 80 characters. */
        private static String dateValidationResult(String severity, String msgNo, String result, String date, String dateFmt) {
            return severity + Text.move("Mesg Code:", 11) + msgNo + " " + result + " " + Text.move("TstDate:", 9) + date + " "
                    + Text.move("Mask used:", 10) + dateFmt + " " + Text.spaces(3);
        }

        // EDIT-DATE-OF-BIRTH, CSUTLDPY.cpy:341-372
        void editDateOfBirth() {
            wsCurrentDateYyyymmdd = Functions.currentDate(task.clock()).substring(0, 8);   // MOVE FUNCTION CURRENT-DATE TO
            wsEditDateBinary = Functions.integerOfDate(Integer.parseInt(wsEditDateCcyymmdd));
            wsCurrentDateBinary = Functions.integerOfDate(Integer.parseInt(wsCurrentDateYyyymmdd));
            if (wsCurrentDateBinary > wsEditDateBinary) {
                return;                                       // CONTINUE
            }
            wsInputFlag = "1";
            dateFlag(2, NOT_OK);
            dateFlag(1, NOT_OK);
            dateFlag(0, NOT_OK);
            message(":cannot be in the future ");
        }

        private void dateFlag(int i, String value) {
            wsEditDateFlgs = wsEditDateFlgs.substring(0, i) + value + wsEditDateFlgs.substring(i + 1);
        }

        private void setDatePart(int offset, String twoDigits) {
            wsEditDateCcyymmdd = wsEditDateCcyymmdd.substring(0, offset) + twoDigits + wsEditDateCcyymmdd.substring(offset + 2);
        }

        /** COMPUTE of a value into a PIC 9(2) field, no ROUNDED: decimals and high-order digits dropped, sign lost. */
        private static String ninetwo(BigDecimal value) {
            return String.format("%02d", Store.move(value, NINE_2, PROFILE).intValueExact());
        }

        // ------------------------------------------------------------ 2000-DECIDE-ACTION, COACTUPC.cbl:2562-2645
        void decideAction() {
            if (detailsNotFetched() || aid(CcWorkArea.CCARD_AID_PFK12)) {
                // NO DETAILS SHOWN, OR CHANGES MADE BUT USER CANCELS: GET THEM
                if (wsEditAcctFlag.equals("1")) {
                    wsReturnMsg = Text.spaces(75);            // SET WS-RETURN-MSG-OFF
                    readAcct();
                    if (foundCustInMaster()) {
                        setChangeAction(ACUP_SHOW_DETAILS);
                    }
                }
            } else if (changeActionIs(ACUP_SHOW_DETAILS)) {
                // DETAILS SHOWN: CHECK CHANGES AND ASK CONFIRMATION IF GOOD
                if (!(inputError() || wsReturnMsg.equals(NO_CHANGES_DETECTED))) {
                    setChangeAction(ACUP_CHANGES_OK_NOT_CONFIRMED);
                }
            } else if (changeActionIs(ACUP_CHANGES_NOT_OK)) {
                // DETAILS SHOWN BUT INPUT EDIT ERRORS FOUND
            } else if (changeActionIs(ACUP_CHANGES_OK_NOT_CONFIRMED) && aid(CcWorkArea.CCARD_AID_PFK05)) {
                // CONFIRMATION GIVEN: SAVE THE CHANGES
                writeProcessing();
                if (wsReturnMsg.equals(COULD_NOT_LOCK_ACCT_FOR_UPDATE)) {
                    setChangeAction(ACUP_CHANGES_OKAYED_LOCK_ERROR);
                } else if (wsReturnMsg.equals(LOCKED_BUT_UPDATE_FAILED)) {
                    setChangeAction(ACUP_CHANGES_OKAYED_BUT_FAILED);
                } else if (wsReturnMsg.equals(DATA_WAS_CHANGED_BEFORE_UPDATE)) {
                    setChangeAction(ACUP_SHOW_DETAILS);
                } else {
                    setChangeAction(ACUP_CHANGES_OKAYED_AND_DONE);
                }
            } else if (changeActionIs(ACUP_CHANGES_OK_NOT_CONFIRMED)) {
                // CONFIRMATION NOT GIVEN: SHOW DETAILS AGAIN
            } else if (changeActionIs(ACUP_CHANGES_OKAYED_AND_DONE)) {
                // SHOW CONFIRMATION. GO BACK TO SQUARE 1 (no path reaches it: 0000-MAIN handles state C before)
                setChangeAction(ACUP_SHOW_DETAILS);
                if (empty(carddemoCommarea.get(CardDemoCommarea.CDEMO_FROM_TRANID))) {
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.ZERO);
                    carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CARD_NUM, BigDecimal.ZERO);
                    carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_STATUS, Text.lowValues(1));
                }
            } else {
                abendData.moveAbendCulprit(LIT_THISPGM);
                abendData.moveAbendCode("0001");
                abendData.moveAbendReason("");
                abendData.moveAbendMsg("UNEXPECTED DATA SCENARIO");
                // PERFORM ABEND-ROUTINE THRU ABEND-ROUTINE-EXIT
                throw AbendRoutine.run(abendData, LIT_THISPGM, AbendRoutine.Form.SEND_ERASE, task.responses(), sends);
            }
        }

        // ------------------------------------------------------------ 3000-SEND-MAP, COACTUPC.cbl:2649-2666
        void sendMap() {
            screenInit();
            setupScreenVars();
            setupInfomsg();
            setupScreenAttrs();
            setupInfomsgAttrs();
            sendScreen();
        }

        // ------------------------------------------------------------ 3100-SCREEN-INIT, COACTUPC.cbl:2668-2696
        void screenInit() {
            cactupa.lowValues();                                         // MOVE LOW-VALUES TO CACTUPAO
            wsDateTime.moveCurrentDate(task.clock());

            cactupa.move("TITLE01", CcdaScreenTitle.CCDA_TITLE01);
            cactupa.move("TITLE02", CcdaScreenTitle.CCDA_TITLE02);
            cactupa.move("TRNNAME", LIT_THISTRANID);
            cactupa.move("PGMNAME", LIT_THISPGM);

            wsDateTime.moveCurrentDate(task.clock());                   // twice, as the source does

            wsDateTime.move("WS-CURDATE-MM", wsDateTime.get("WS-CURDATE-MONTH"));
            wsDateTime.move("WS-CURDATE-DD", wsDateTime.get("WS-CURDATE-DAY"));
            wsDateTime.move("WS-CURDATE-YY", wsDateTime.get("WS-CURDATE-YEAR").substring(2, 4));   // WS-CURDATE-YEAR(3:2)
            cactupa.move("CURDATE", wsDateTime.get("WS-CURDATE-MM-DD-YY"));

            wsDateTime.move("WS-CURTIME-HH", wsDateTime.get("WS-CURTIME-HOURS"));
            wsDateTime.move("WS-CURTIME-MM", wsDateTime.get("WS-CURTIME-MINUTE"));
            wsDateTime.move("WS-CURTIME-SS", wsDateTime.get("WS-CURTIME-SECOND"));
            cactupa.move("CURTIME", wsDateTime.get("WS-CURTIME-HH-MM-SS"));
        }

        // ------------------------------------------------------------ 3200-SETUP-SCREEN-VARS, COACTUPC.cbl:2698-2729
        void setupScreenVars() {
            if (pgmEnter()) {
                return;                                                  // INITIALIZE SEARCH CRITERIA: CONTINUE
            }
            boolean ccAcctIdNZero = equalsNumber("CC-ACCT-ID-N", ccWorkArea.ccAcctId, 0);
            if (ccAcctIdNZero && wsEditAcctFlag.equals("1")) {
                cactupa.move("ACCTSID", Text.lowValues(11));
            } else {
                cactupa.move("ACCTSID", ccWorkArea.ccAcctId);
            }

            if (detailsNotFetched() || ccAcctIdNZero) {
                showInitialValues();
            } else if (changeActionIs(ACUP_SHOW_DETAILS)) {
                showOriginalValues();
            } else if (changesMade()) {
                showUpdatedValues();
            } else {
                showOriginalValues();
            }
        }

        /** The output fields of the details, in the order of 3201-SHOW-INITIAL-VALUES (:2731-2781). */
        static final List<String> DETAIL_FIELDS = List.of("ACSTTUS", "ACRDLIM", "ACURBAL", "ACSHLIM", "ACRCYCR", "ACRCYDB",
                "OPNYEAR", "OPNMON", "OPNDAY", "EXPYEAR", "EXPMON", "EXPDAY", "RISYEAR", "RISMON", "RISDAY", "AADDGRP",
                "ACSTNUM", "ACTSSN1", "ACTSSN2", "ACTSSN3", "ACSTFCO", "DOBYEAR", "DOBMON", "DOBDAY", "ACSFNAM", "ACSMNAM",
                "ACSLNAM", "ACSADL1", "ACSADL2", "ACSCITY", "ACSSTTE", "ACSZIPC", "ACSCTRY", "ACSPH1A", "ACSPH1B", "ACSPH1C",
                "ACSPH2A", "ACSPH2B", "ACSPH2C", "ACSGOVT", "ACSEFTC", "ACSPFLG");

        // 3201-SHOW-INITIAL-VALUES, COACTUPC.cbl:2731-2785
        private void showInitialValues() {
            for (String f : DETAIL_FIELDS) {
                cactupa.move(f, Text.lowValues(cactupa.get(f).length()));
            }
        }

        // 3202-SHOW-ORIGINAL-VALUES, COACTUPC.cbl:2787-2869
        private void showOriginalValues() {
            setNonKeyFlags(LOW);
            wsInfoMsg = PROMPT_FOR_CHANGES;

            if (wsAccountMasterReadFlag.equals("1") || foundCustInMaster()) {
                cactupa.move("ACSTTUS", old("ACTIVE-STATUS"));
                cactupa.move("ACURBAL", edited(old("CURR-BAL")));
                cactupa.move("ACRDLIM", edited(old("CREDIT-LIMIT")));
                cactupa.move("ACSHLIM", edited(old("CASH-CREDIT-LIMIT")));
                cactupa.move("ACRCYCR", edited(old("CURR-CYC-CREDIT")));
                cactupa.move("ACRCYDB", edited(old("CURR-CYC-DEBIT")));
                datesOut("OPNYEAR", "OPNMON", "OPNDAY", old("OPEN-DATE"));
                datesOut("EXPYEAR", "EXPMON", "EXPDAY", old("EXPIRAION-DATE"));
                datesOut("RISYEAR", "RISMON", "RISDAY", old("REISSUE-DATE"));
                cactupa.move("AADDGRP", old("GROUP-ID"));
            }

            if (foundCustInMaster()) {
                cactupa.move("ACSTNUM", old("CUST-ID-X"));
                String ssn = old("CUST-SSN-X");
                cactupa.move("ACTSSN1", ssn.substring(0, 3));
                cactupa.move("ACTSSN2", ssn.substring(3, 5));
                cactupa.move("ACTSSN3", ssn.substring(5, 9));
                cactupa.move("ACSTFCO", old("CUST-FICO-SCORE-X"));
                datesOut("DOBYEAR", "DOBMON", "DOBDAY", old("CUST-DOB-YYYY-MM-DD"));
                cactupa.move("ACSFNAM", old("CUST-FIRST-NAME"));
                cactupa.move("ACSMNAM", old("CUST-MIDDLE-NAME"));
                cactupa.move("ACSLNAM", old("CUST-LAST-NAME"));
                cactupa.move("ACSADL1", old("CUST-ADDR-LINE-1"));
                cactupa.move("ACSADL2", old("CUST-ADDR-LINE-2"));
                cactupa.move("ACSCITY", old("CUST-ADDR-LINE-3"));
                cactupa.move("ACSSTTE", old("CUST-ADDR-STATE-CD"));
                cactupa.move("ACSZIPC", old("CUST-ADDR-ZIP"));
                cactupa.move("ACSCTRY", old("CUST-ADDR-COUNTRY-CD"));
                phonesOut("ACSPH1", old("CUST-PHONE-NUM-1"));
                phonesOut("ACSPH2", old("CUST-PHONE-NUM-2"));
                cactupa.move("ACSGOVT", old("CUST-GOVT-ISSUED-ID"));
                cactupa.move("ACSEFTC", old("CUST-EFT-ACCOUNT-ID"));
                cactupa.move("ACSPFLG", old("CUST-PRI-HOLDER-IND"));
            }
        }

        // 3203-SHOW-UPDATED-VALUES, COACTUPC.cbl:2870-2953
        private void showUpdatedValues() {
            cactupa.move("ACSTTUS", nw("ACTIVE-STATUS"));
            cactupa.move("ACRDLIM", wsEditCreditLimit.equals(LOW) ? edited(nw("CREDIT-LIMIT")) : acupNewCreditLimitX);
            cactupa.move("ACSHLIM", wsEditCashCreditLimit.equals(LOW) ? edited(nw("CASH-CREDIT-LIMIT")) : acupNewCashCreditLimitX);
            cactupa.move("ACURBAL", wsEditCurrBal.equals(LOW) ? edited(nw("CURR-BAL")) : acupNewCurrBalX);
            cactupa.move("ACRCYCR", wsEditCurrCycCredit.equals(LOW) ? edited(nw("CURR-CYC-CREDIT")) : acupNewCurrCycCreditX);
            cactupa.move("ACRCYDB", wsEditCurrCycDebit.equals(LOW) ? edited(nw("CURR-CYC-DEBIT")) : acupNewCurrCycDebitX);
            datesOut("OPNYEAR", "OPNMON", "OPNDAY", nw("OPEN-DATE"));
            datesOut("EXPYEAR", "EXPMON", "EXPDAY", nw("EXPIRAION-DATE"));
            datesOut("RISYEAR", "RISMON", "RISDAY", nw("REISSUE-DATE"));
            cactupa.move("AADDGRP", nw("GROUP-ID"));
            cactupa.move("ACSTNUM", nw("CUST-ID-X"));
            String ssn = nw("CUST-SSN-X");
            cactupa.move("ACTSSN1", ssn.substring(0, 3));
            cactupa.move("ACTSSN2", ssn.substring(3, 5));
            cactupa.move("ACTSSN3", ssn.substring(5, 9));
            cactupa.move("ACSTFCO", nw("CUST-FICO-SCORE-X"));
            datesOut("DOBYEAR", "DOBMON", "DOBDAY", nw("CUST-DOB-YYYY-MM-DD"));
            cactupa.move("ACSFNAM", nw("CUST-FIRST-NAME"));
            cactupa.move("ACSMNAM", nw("CUST-MIDDLE-NAME"));
            cactupa.move("ACSLNAM", nw("CUST-LAST-NAME"));
            cactupa.move("ACSADL1", nw("CUST-ADDR-LINE-1"));
            cactupa.move("ACSADL2", nw("CUST-ADDR-LINE-2"));
            cactupa.move("ACSCITY", nw("CUST-ADDR-LINE-3"));
            cactupa.move("ACSSTTE", nw("CUST-ADDR-STATE-CD"));
            cactupa.move("ACSZIPC", nw("CUST-ADDR-ZIP"));
            cactupa.move("ACSCTRY", nw("CUST-ADDR-COUNTRY-CD"));
            phonesOut("ACSPH1", nw("CUST-PHONE-NUM-1"));
            phonesOut("ACSPH2", nw("CUST-PHONE-NUM-2"));
            cactupa.move("ACSGOVT", nw("CUST-GOVT-ISSUED-ID"));
            cactupa.move("ACSEFTC", nw("CUST-EFT-ACCOUNT-ID"));
            cactupa.move("ACSPFLG", nw("CUST-PRI-HOLDER-IND"));
        }

        private void datesOut(String year, String month, String day, String date8) {
            cactupa.move(year, date8.substring(0, 4));
            cactupa.move(month, date8.substring(4, 6));
            cactupa.move(day, date8.substring(6, 8));
        }

        /** The parts (2:3), (6:3), (10:4) of a phone number X(15) into the three fields of the map. */
        private void phonesOut(String prefix, String phone15) {
            cactupa.move(prefix + "A", phone15.substring(1, 4));
            cactupa.move(prefix + "B", phone15.substring(5, 8));
            cactupa.move(prefix + "C", phone15.substring(9, 13));
        }

        /** MOVE an S9(10)V99 REDEFINES TO WS-EDIT-CURRENCY-9-2-F, then that to the map. */
        private static String edited(String x12) {
            return NumericEdit.format(amountOf(x12), WS_EDIT_CURRENCY_9_2_F);
        }

        // ------------------------------------------------------------ 3250-SETUP-INFOMSG, COACTUPC.cbl:2955-2985
        void setupInfomsg() {
            if (pgmEnter()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (detailsNotFetched()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            } else if (changeActionIs(ACUP_SHOW_DETAILS)) {
                wsInfoMsg = PROMPT_FOR_CHANGES;
            } else if (changeActionIs(ACUP_CHANGES_NOT_OK)) {
                wsInfoMsg = PROMPT_FOR_CHANGES;
            } else if (changeActionIs(ACUP_CHANGES_OK_NOT_CONFIRMED)) {
                wsInfoMsg = PROMPT_FOR_CONFIRMATION;
            } else if (changeActionIs(ACUP_CHANGES_OKAYED_AND_DONE)) {
                wsInfoMsg = CONFIRM_UPDATE_SUCCESS;
            } else if (changeActionIs(ACUP_CHANGES_OKAYED_LOCK_ERROR)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (changeActionIs(ACUP_CHANGES_OKAYED_BUT_FAILED)) {
                wsInfoMsg = INFORM_FAILURE;
            } else if (wsNoInfoMessage()) {
                wsInfoMsg = PROMPT_FOR_SEARCH_KEYS;
            }
            cactupa.move("INFOMSG", wsInfoMsg);
            cactupa.move("ERRMSG", wsReturnMsg);
        }

        /** The input fields of the map, in the order of 3310-PROTECT-ALL-ATTRS (:3441-3498), INFOMSG last. */
        static final List<String> PROTECTED_BY_3310 = List.of("ACCTSID", "ACSTTUS", "ACRDLIM", "ACSHLIM", "ACURBAL", "ACRCYCR",
                "ACRCYDB", "OPNYEAR", "OPNMON", "OPNDAY", "EXPYEAR", "EXPMON", "EXPDAY", "RISYEAR", "RISMON", "RISDAY", "AADDGRP",
                "ACSTNUM", "ACTSSN1", "ACTSSN2", "ACTSSN3", "ACSTFCO", "DOBYEAR", "DOBMON", "DOBDAY", "ACSFNAM", "ACSMNAM",
                "ACSLNAM", "ACSADL1", "ACSADL2", "ACSCITY", "ACSSTTE", "ACSZIPC", "ACSCTRY", "ACSPH1A", "ACSPH1B", "ACSPH1C",
                "ACSPH2A", "ACSPH2B", "ACSPH2C", "ACSGOVT", "ACSEFTC", "ACSPFLG", "INFOMSG");

        // ------------------------------------------------------------ 3300-SETUP-SCREEN-ATTRS, COACTUPC.cbl:2986-3439
        void setupScreenAttrs() {
            // PROTECT ALL FIELDS (3310-PROTECT-ALL-ATTRS)
            PROTECTED_BY_3310.forEach(f -> attribute(f, Dfhbmsca.DFHBMPRF));

            // UNPROTECT BASED ON CONTEXT
            if (detailsNotFetched()) {
                attribute("ACCTSID", Dfhbmsca.DFHBMFSE);      // Make Account Id editable
            } else if (changeActionIs(ACUP_SHOW_DETAILS) || changeActionIs(ACUP_CHANGES_NOT_OK)) {
                unprotectFewAttrs();
            } else if (changeActionIs(ACUP_CHANGES_OK_NOT_CONFIRMED) || changeActionIs(ACUP_CHANGES_OKAYED_AND_DONE)) {
                // CONTINUE
            } else {
                attribute("ACCTSID", Dfhbmsca.DFHBMFSE);
            }

            // POSITION CURSOR - ORDER BASED ON SCREEN LOCATION
            cactupa.setLength(cursorField(), -1);

            // SETUP COLOR
            if (carddemoCommarea.is(CardDemoCommarea.CDEMO_LAST_MAPSET, LIT_CCLISTMAPSET)) {
                cactupa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHDFCOL);
            }
            // Account Filter
            if (wsEditAcctFlag.equals("0")) {
                cactupa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }
            if (wsEditAcctFlag.equals(" ") && pgmReenter()) {
                cactupa.move("ACCTSID", "*");
                cactupa.setAttribute("ACCTSID", SymbolicMap.Attribute.C, Dfhbmsca.DFHRED);
            }

            if (detailsNotFetched() || wsEditAcctFlag.equals(" ") || wsEditAcctFlag.equals("0")) {
                return;                                       // GO TO 3300-SETUP-SCREEN-ATTRS-EXIT
            }

            // COPY CSSETATY REPLACING, once per field, in the order of :3208-3435
            setAty(wsEditAcctStatus, "ACSTTUS");
            setAty(flag(wsEditOpenDateFlgs, 0), "OPNYEAR");
            setAty(flag(wsEditOpenDateFlgs, 1), "OPNMON");
            setAty(flag(wsEditOpenDateFlgs, 2), "OPNDAY");
            setAty(wsEditCreditLimit, "ACRDLIM");
            setAty(flag(wsExpiryDateFlgs, 0), "EXPYEAR");
            setAty(flag(wsExpiryDateFlgs, 1), "EXPMON");
            setAty(flag(wsExpiryDateFlgs, 2), "EXPDAY");
            setAty(wsEditCashCreditLimit, "ACSHLIM");
            setAty(flag(wsEditReissueDateFlgs, 0), "RISYEAR");
            setAty(flag(wsEditReissueDateFlgs, 1), "RISMON");
            setAty(flag(wsEditReissueDateFlgs, 2), "RISDAY");
            setAty(wsEditCurrBal, "ACURBAL");
            setAty(wsEditCurrCycCredit, "ACRCYCR");
            setAty(wsEditCurrCycDebit, "ACRCYDB");
            setAty(flag(wsEditUsSsnFlgs, 0), "ACTSSN1");
            setAty(flag(wsEditUsSsnFlgs, 1), "ACTSSN2");
            setAty(flag(wsEditUsSsnFlgs, 2), "ACTSSN3");
            setAty(flag(wsEditDtOfBirthFlgs, 0), "DOBYEAR");
            setAty(flag(wsEditDtOfBirthFlgs, 1), "DOBMON");
            setAty(flag(wsEditDtOfBirthFlgs, 2), "DOBDAY");
            setAty(wsEditFicoScoreFlgs, "ACSTFCO");
            setAty(wsEditFirstNameFlgs, "ACSFNAM");
            setAty(wsEditMiddleNameFlgs, "ACSMNAM");
            setAty(wsEditLastNameFlgs, "ACSLNAM");
            setAty(wsEditAddressLine1Flgs, "ACSADL1");
            setAty(wsEditStateFlgs, "ACSSTTE");
            setAty(wsEditAddressLine2Flgs, "ACSADL2");
            setAty(wsEditZipcodeFlgs, "ACSZIPC");
            setAty(wsEditCityFlgs, "ACSCITY");
            setAty(wsEditCountryFlgs, "ACSCTRY");
            setAty(flag(wsEditPhoneNum1Flgs, 0), "ACSPH1A");
            setAty(flag(wsEditPhoneNum1Flgs, 1), "ACSPH1B");
            setAty(flag(wsEditPhoneNum1Flgs, 2), "ACSPH1C");
            setAty(flag(wsEditPhoneNum2Flgs, 0), "ACSPH2A");
            setAty(flag(wsEditPhoneNum2Flgs, 1), "ACSPH2B");
            setAty(flag(wsEditPhoneNum2Flgs, 2), "ACSPH2C");
            setAty(wsEditPriCardholder, "ACSPFLG");
            setAty(wsEftAccountIdFlgs, "ACSEFTC");
        }

        /** The EVALUATE that positions the cursor, COACTUPC.cbl:3009-3167: the first WHEN that holds. */
        private String cursorField() {
            if (wsInfoMsg.equals(FOUND_ACCOUNT_DATA) || wsReturnMsg.equals(NO_CHANGES_DETECTED)) {
                return "ACSTTUS";
            }
            if (wsEditAcctFlag.equals("0") || wsEditAcctFlag.equals(" ")) {
                return "ACCTSID";
            }
            String[][] order = {
                {wsEditAcctStatus, "ACSTTUS"},
                {flag(wsEditOpenDateFlgs, 0), "OPNYEAR"}, {flag(wsEditOpenDateFlgs, 1), "OPNMON"}, {flag(wsEditOpenDateFlgs, 2), "OPNDAY"},
                {wsEditCreditLimit, "ACRDLIM"},
                {flag(wsExpiryDateFlgs, 0), "EXPYEAR"}, {flag(wsExpiryDateFlgs, 1), "EXPMON"}, {flag(wsExpiryDateFlgs, 2), "EXPDAY"},
                {wsEditCashCreditLimit, "ACSHLIM"},
                {flag(wsEditReissueDateFlgs, 0), "RISYEAR"}, {flag(wsEditReissueDateFlgs, 1), "RISMON"},
                {flag(wsEditReissueDateFlgs, 2), "RISDAY"},
                {wsEditCurrBal, "ACURBAL"}, {wsEditCurrCycCredit, "ACRCYCR"}, {wsEditCurrCycDebit, "ACRCYDB"},
                {flag(wsEditUsSsnFlgs, 0), "ACTSSN1"}, {flag(wsEditUsSsnFlgs, 1), "ACTSSN2"}, {flag(wsEditUsSsnFlgs, 2), "ACTSSN3"},
                {flag(wsEditDtOfBirthFlgs, 0), "DOBYEAR"}, {flag(wsEditDtOfBirthFlgs, 1), "DOBMON"},
                {flag(wsEditDtOfBirthFlgs, 2), "DOBDAY"},
                {wsEditFicoScoreFlgs, "ACSTFCO"},
                {wsEditFirstNameFlgs, "ACSFNAM"},
            };
            for (String[] o : order) {
                if (notOkOrBlank(o[0])) {
                    return o[1];
                }
            }
            if (wsEditMiddleNameFlgs.equals(NOT_OK)) {        // Middle Name: NOT-OK only
                return "ACSMNAM";
            }
            String[][] rest = {
                {wsEditLastNameFlgs, "ACSLNAM"}, {wsEditAddressLine1Flgs, "ACSADL1"}, {wsEditStateFlgs, "ACSSTTE"},
                {wsEditZipcodeFlgs, "ACSZIPC"}, {wsEditCityFlgs, "ACSCITY"}, {wsEditCountryFlgs, "ACSCTRY"},
                {flag(wsEditPhoneNum1Flgs, 0), "ACSPH1A"}, {flag(wsEditPhoneNum1Flgs, 1), "ACSPH1B"},
                {flag(wsEditPhoneNum1Flgs, 2), "ACSPH1C"},
                {flag(wsEditPhoneNum2Flgs, 0), "ACSPH2A"}, {flag(wsEditPhoneNum2Flgs, 1), "ACSPH2B"},
                {flag(wsEditPhoneNum2Flgs, 2), "ACSPH2C"},
                {wsEftAccountIdFlgs, "ACSEFTC"}, {wsEditPriCardholder, "ACSPFLG"},
            };
            for (String[] o : rest) {
                if (notOkOrBlank(o[0])) {
                    return o[1];
                }
            }
            return "ACCTSID";                                 // WHEN OTHER
        }

        // 3320-UNPROTECT-FEW-ATTRS, COACTUPC.cbl:3500-3564
        private void unprotectFewAttrs() {
            for (String f : List.of("ACSTTUS", "ACRDLIM", "ACSHLIM", "ACURBAL", "ACRCYCR", "ACRCYDB", "OPNYEAR", "OPNMON", "OPNDAY",
                    "EXPYEAR", "EXPMON", "EXPDAY", "RISYEAR", "RISMON", "RISDAY", "DOBYEAR", "DOBMON", "DOBDAY", "AADDGRP")) {
                attribute(f, Dfhbmsca.DFHBMFSE);
            }
            attribute("ACSTNUM", Dfhbmsca.DFHBMPRF);
            for (String f : List.of("ACTSSN1", "ACTSSN2", "ACTSSN3", "ACSTFCO", "ACSFNAM", "ACSMNAM", "ACSLNAM", "ACSADL1",
                    "ACSADL2", "ACSCITY", "ACSSTTE", "ACSZIPC")) {
                attribute(f, Dfhbmsca.DFHBMFSE);
            }
            attribute("ACSCTRY", Dfhbmsca.DFHBMPRF);          // Since most of the edits are USA specific protected country
            for (String f : List.of("ACSPH1A", "ACSPH1B", "ACSPH1C", "ACSPH2A", "ACSPH2B", "ACSPH2C", "ACSGOVT", "ACSEFTC",
                    "ACSPFLG")) {
                attribute(f, Dfhbmsca.DFHBMFSE);
            }
            attribute("INFOMSG", Dfhbmsca.DFHBMPRF);
        }

        /** COPY CSSETATY REPLACING ==(TESTVAR1)== BY flag ==(SCRNVAR2)== BY field ==(MAPNAME3)== BY ==CACTUPA==. */
        private void setAty(String flag, String field) {
            cactupa.csSetAty(field, flag.equals(NOT_OK), flag.equals(BLANK), pgmReenter());
        }

        // ------------------------------------------------------------ 3390-SETUP-INFOMSG-ATTRS, COACTUPC.cbl:3566-3586
        void setupInfomsgAttrs() {
            attribute("INFOMSG", wsNoInfoMessage() ? Dfhbmsca.DFHBMDAR : Dfhbmsca.DFHBMASB);
            if (changesMade() && !changeActionIs(ACUP_CHANGES_OKAYED_AND_DONE)) {
                attribute("FKEY12", Dfhbmsca.DFHBMASB);
            }
            if (wsInfoMsg.equals(PROMPT_FOR_CONFIRMATION)) {
                attribute("FKEY05", Dfhbmsca.DFHBMASB);
                attribute("FKEY12", Dfhbmsca.DFHBMASB);
            }
        }

        private void attribute(String field, String value) {
            cactupa.setAttribute(field, SymbolicMap.Attribute.A, value);
        }

        // ------------------------------------------------------------ 3400-SEND-SCREEN, COACTUPC.cbl:3589-3605
        void sendScreen() {
            ccWorkArea.ccardNextMapset = Text.move(LIT_THISMAPSET, CcWorkArea.CCARD_NEXT_MAPSET_LENGTH);
            ccWorkArea.ccardNextMap = Text.move(LIT_THISMAP, CcWorkArea.CCARD_NEXT_MAP_LENGTH);

            // EXEC CICS SEND MAP(CCARD-NEXT-MAP) MAPSET(CCARD-NEXT-MAPSET) FROM(CACTUPAO) CURSOR ERASE FREEKB
            //      RESP(WS-RESP-CD); the program never tests WS-RESP-CD after it
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "SEND", ccWorkArea.ccardNextMap);
            if (performed(forced)) {
                sends.add(cactupa.send("CURSOR", "ERASE", "FREEKB"));
                wsRespCd = Dfhresp.NORMAL;
            } else {
                wsRespCd = Cics.resp(forced.get());
            }
        }

        // ------------------------------------------------------------ 9000-READ-ACCT, COACTUPC.cbl:3608-3649
        void readAcct() {
            initializeDetails("OLD");                         // INITIALIZE ACUP-OLD-DETAILS
            wsInfoMsg = Text.spaces(40);                      // SET WS-NO-INFO-MESSAGE TO TRUE

            old("ACCT-ID-X", ccWorkArea.ccAcctId);            // MOVE CC-ACCT-ID TO ACUP-OLD-ACCT-ID
            wsCardRidAcctId = ccWorkArea.ccAcctId;            //                    WS-CARD-RID-ACCT-ID

            getcardxrefByacct();

            if (wsEditAcctFlag.equals("0")) {                 // FLG-ACCTFILTER-NOT-OK
                return;
            }

            getacctdataByacct();

            if (wsReturnMsg.equals(DID_NOT_FIND_ACCT_IN_ACCTDAT)) {     // never set: see the class description
                return;
            }

            wsCardRidCustId = carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_CUST_ID, 9);

            getcustdataBycust();

            if (wsReturnMsg.equals(DID_NOT_FIND_CUST_IN_CUSTDAT)) {     // never set either
                return;
            }

            storeFetchedData();
        }

        // ------------------------------------------------------------ 9200-GETCARDXREF-BYACCT, COACTUPC.cbl:3650-3700
        void getcardxrefByacct() {
            // EXEC CICS READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) RIDFLD(WS-CARD-RID-ACCT-ID-X) KEYLENGTH(11)
            //      INTO(CARD-XREF-RECORD) LENGTH(LENGTH OF CARD-XREF-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CARDXREFNAME_ACCT_PATH);
            if (performed(forced)) {
                FileResult<CardCrossReference> r = keyOf(wsCardRidAcctId)
                        .map(k -> CardCrossReferences.online(task.database(), task.files()).readFirstByAccountId(k))
                        .orElse(FileResult.none(FileCondition.NOT_FOUND));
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

        // ------------------------------------------------------------ 9300-GETACCTDATA-BYACCT, COACTUPC.cbl:3701-3750
        void getacctdataByacct() {
            // EXEC CICS READ DATASET(LIT-ACCTFILENAME) RIDFLD(WS-CARD-RID-ACCT-ID-X) KEYLENGTH(11) INTO(ACCOUNT-RECORD)
            //      LENGTH(LENGTH OF ACCOUNT-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_ACCTFILENAME);
            readAccount(forced, false);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsAccountMasterReadFlag = "1";                // SET FOUND-ACCT-IN-MASTER
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsInputFlag = "1";
                wsEditAcctFlag = "0";
                // SET DID-NOT-FIND-ACCT-IN-ACCTDAT TO TRUE is commented out in the source (:3719)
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

        // ------------------------------------------------------------ 9400-GETCUSTDATA-BYCUST, COACTUPC.cbl:3752-3799
        void getcustdataBycust() {
            // EXEC CICS READ DATASET(LIT-CUSTFILENAME) RIDFLD(WS-CARD-RID-CUST-ID-X) KEYLENGTH(9) INTO(CUSTOMER-RECORD)
            //      LENGTH(LENGTH OF CUSTOMER-RECORD) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_CUSTFILENAME);
            readCustomer(forced, false);

            if (wsRespCd == Dfhresp.NORMAL) {
                wsCustMasterReadFlag = "1";                   // SET FOUND-CUST-IN-MASTER
            } else if (wsRespCd == Dfhresp.NOTFND) {
                wsInputFlag = "1";
                wsEditCustFlag = "0";                         // SET FLG-CUSTFILTER-NOT-OK
                // SET DID-NOT-FIND-CUST-IN-CUSTDAT TO TRUE is commented out in the source (:3769)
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

        /**
         * READ [UPDATE] of ACCTDAT INTO ACCOUNT-RECORD, its answer in WS-RESP-CD and WS-REAS-CD. A forced answer that is
         * not NORMAL is not performed; what the test states the INTO area holds after it ({@code detail.INTO}) is moved
         * into ACCOUNT-RECORD. A key that is not eleven digits cannot be in the file: NOTFND, nothing read (T11).
         */
        private void readAccount(Optional<Responses.Forced> forced, boolean update) {
            if (performed(forced)) {
                FileResult<Account> r = keyOf(wsCardRidAcctId)
                        .map(k -> update ? acctFile().readForUpdate(k) : acctFile().read(k))
                        .orElse(FileResult.none(FileCondition.NOT_FOUND));
                r.record().ifPresent(a -> accountRecord = a);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                Map<String, String> into = Cics.area(forced, "INTO");
                if (!into.isEmpty()) {
                    accountRecord = intoAccount(into, accountRecord);
                }
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
        }

        /** READ [UPDATE] of CUSTDAT INTO CUSTOMER-RECORD, as {@link #readAccount}. */
        private void readCustomer(Optional<Responses.Forced> forced, boolean update) {
            if (performed(forced)) {
                FileResult<Customer> r = keyOf(wsCardRidCustId)
                        .map(k -> update ? custFile().readForUpdate(k) : custFile().read(k))
                        .orElse(FileResult.none(FileCondition.NOT_FOUND));
                r.record().ifPresent(c -> customerRecord = c);
                wsRespCd = forced.isPresent() ? Dfhresp.NORMAL : Cics.resp(r.condition());
            } else {
                Map<String, String> into = Cics.area(forced, "INTO");
                if (!into.isEmpty()) {
                    customerRecord = intoCustomer(into, customerRecord);
                }
                wsRespCd = Cics.resp(forced.get());
            }
            wsReasCd = Cics.resp2(forced);
        }

        // ------------------------------------------------------------ 9500-STORE-FETCHED-DATA, COACTUPC.cbl:3801-3887
        void storeFetchedData() {
            Account a = accountRecord;
            Customer c = customerRecord;
            // Store Context in Commarea
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, BigDecimal.valueOf(a.accountId()));
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_CUST_ID, BigDecimal.valueOf(c.customerId()));
            carddemoCommarea.move(CardDemoCommarea.CDEMO_CUST_FNAME, c.firstName());
            carddemoCommarea.move(CardDemoCommarea.CDEMO_CUST_MNAME, c.middleName());
            carddemoCommarea.move(CardDemoCommarea.CDEMO_CUST_LNAME, c.lastName());
            carddemoCommarea.move(CardDemoCommarea.CDEMO_ACCT_STATUS, a.activeStatus());
            carddemoCommarea.move(CardDemoCommarea.CDEMO_CARD_NUM, xrefCardNum);

            initializeDetails("OLD");                         // INITIALIZE ACUP-OLD-DETAILS
            // Account Master data
            old("ACCT-ID-X", NumericDisplay.unsigned(a.accountId(), 11));
            old("ACTIVE-STATUS", a.activeStatus());
            old("CURR-BAL", zoned(a.currentBalance()));
            old("CREDIT-LIMIT", zoned(a.creditLimit()));
            old("CASH-CREDIT-LIMIT", zoned(a.cashCreditLimit()));
            old("CURR-CYC-CREDIT", zoned(a.currentCycleCredit()));
            old("CURR-CYC-DEBIT", zoned(a.currentCycleDebit()));
            old("OPEN-DATE", dateParts(a.openDate()));       // (1:4), (6:2), (9:2) into YEAR, MON, DAY
            old("EXPIRAION-DATE", dateParts(a.expirationDate()));
            old("REISSUE-DATE", dateParts(a.reissueDate()));
            old("GROUP-ID", a.groupId());
            // Customer Master data
            old("CUST-ID-X", NumericDisplay.unsigned(c.customerId(), 9));
            old("CUST-SSN-X", NumericDisplay.unsigned(c.ssn(), 9));
            old("CUST-DOB-YYYY-MM-DD", dateParts(c.dateOfBirth()));
            old("CUST-FICO-SCORE-X", NumericDisplay.unsigned(c.ficoCreditScore(), 3));
            old("CUST-FIRST-NAME", c.firstName());
            old("CUST-MIDDLE-NAME", c.middleName());
            old("CUST-LAST-NAME", c.lastName());
            old("CUST-ADDR-LINE-1", c.addressLine1());
            old("CUST-ADDR-LINE-2", c.addressLine2());
            old("CUST-ADDR-LINE-3", c.addressLine3());
            old("CUST-ADDR-STATE-CD", c.stateCode());
            old("CUST-ADDR-COUNTRY-CD", c.countryCode());
            old("CUST-ADDR-ZIP", c.addressZip());
            old("CUST-PHONE-NUM-1", c.phoneNumber1());
            old("CUST-PHONE-NUM-2", c.phoneNumber2());
            old("CUST-GOVT-ISSUED-ID", c.governmentIssuedId());
            old("CUST-EFT-ACCOUNT-ID", c.eftAccountId());
            old("CUST-PRI-HOLDER-IND", c.primaryCardHolderIndicator());
        }

        /** A date X(10) {@code YYYY-MM-DD} moved by its parts (1:4), (6:2), (9:2) into an X(8) {@code YYYYMMDD}. */
        private static String dateParts(String date) {
            String d = Text.move(date, 10);
            return d.substring(0, 4) + d.substring(5, 7) + d.substring(8, 10);
        }

        // ------------------------------------------------------------ 9600-WRITE-PROCESSING, COACTUPC.cbl:3888-4107
        void writeProcessing() {
            // Read the account file for update
            wsCardRidAcctId = Text.move(ccWorkArea.ccAcctId, 11);   // MOVE CC-ACCT-ID TO WS-CARD-RID-ACCT-ID
            Optional<Responses.Forced> forced = AbendRoutine.at(task.responses(), "READ", LIT_ACCTFILENAME);
            readAccount(forced, true);
            // Could we lock the account record ?
            if (wsRespCd != Dfhresp.NORMAL) {
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = COULD_NOT_LOCK_ACCT_FOR_UPDATE;
                }
                return;                                       // GO TO 9600-WRITE-PROCESSING-EXIT
            }

            // Read the customer file for update
            wsCardRidCustId = carddemoCommarea.moveToDisplay(CardDemoCommarea.CDEMO_CUST_ID, 9);
            Optional<Responses.Forced> custForced = AbendRoutine.at(task.responses(), "READ", LIT_CUSTFILENAME);
            readCustomer(custForced, true);
            // Could we lock the customer record ?
            if (wsRespCd != Dfhresp.NORMAL) {
                wsInputFlag = "1";
                if (wsReturnMsgOff()) {
                    wsReturnMsg = COULD_NOT_LOCK_CUST_FOR_UPDATE;
                }
                return;
            }

            // Did someone change the record while we were out ?
            checkChangeInRec();
            if (wsReturnMsg.equals(DATA_WAS_CHANGED_BEFORE_UPDATE)) {
                return;
            }

            // Prepare the update: INITIALIZE ACCT-UPDATE-RECORD, then the moves of :3960-4002. The record has no zip: its
            // ten bytes after CURR-CYC-DEBIT are ACCT-UPDATE-GROUP-ID, stored where ACCOUNT-RECORD has ACCT-ADDR-ZIP, and
            // the next ten are the first of its FILLER X(188), which no statement sets (LOW-VALUES, as working storage
            // without VALUE is taken), stored where ACCOUNT-RECORD has ACCT-GROUP-ID
            String acctUpdateOpenDate = StringStatement.string()
                    .delimitedBySize(nw("OPEN-DATE").substring(0, 4), "-", nw("OPEN-DATE").substring(4, 6), "-",
                            nw("OPEN-DATE").substring(6, 8))
                    .into(Text.spaces(10));
            String acctUpdateExpiraionDate = StringStatement.string()
                    .delimitedBySize(nw("EXPIRAION-DATE").substring(0, 4), "-", nw("EXPIRAION-DATE").substring(4, 6), "-",
                            nw("EXPIRAION-DATE").substring(6, 8))
                    .into(Text.spaces(10));
            String acctUpdateReissueDate = StringStatement.string()   // after MOVE ACCT-REISSUE-DATE TO it, :3993
                    .delimitedBySize(nw("REISSUE-DATE").substring(0, 4), "-", nw("REISSUE-DATE").substring(4, 6), "-",
                            nw("REISSUE-DATE").substring(6, 8))
                    .into(Text.move(accountRecord.reissueDate(), 10));
            Account acctUpdateRecord = new Account(
                    numberOf("NUMBER-9-11", nw("ACCT-ID-X")).longValueExact(),             // MOVE ACUP-NEW-ACCT-ID
                    nw("ACTIVE-STATUS"),
                    amountOf(nw("CURR-BAL")),
                    amountOf(nw("CREDIT-LIMIT")),
                    amountOf(nw("CASH-CREDIT-LIMIT")),
                    acctUpdateOpenDate,
                    acctUpdateExpiraionDate,
                    acctUpdateReissueDate,
                    amountOf(nw("CURR-CYC-CREDIT")),
                    amountOf(nw("CURR-CYC-DEBIT")),
                    nw("GROUP-ID"),                                   // ACCT-UPDATE-GROUP-ID, in the place of ACCT-ADDR-ZIP
                    Text.lowValues(10));                              // FILLER(1:10), in the place of ACCT-GROUP-ID

            // Customer data: INITIALIZE CUST-UPDATE-RECORD, then the moves of :4009-4059
            String phone1 = StringStatement.string().delimitedBySize("(", nw("CUST-PHONE-NUM-1").substring(1, 4), ")",
                    nw("CUST-PHONE-NUM-1").substring(5, 8), "-", nw("CUST-PHONE-NUM-1").substring(9, 13)).into(Text.spaces(15));
            String phone2 = StringStatement.string().delimitedBySize("(", nw("CUST-PHONE-NUM-2").substring(1, 4), ")",
                    nw("CUST-PHONE-NUM-2").substring(5, 8), "-", nw("CUST-PHONE-NUM-2").substring(9, 13)).into(Text.spaces(15));
            String dob = nw("CUST-DOB-YYYY-MM-DD");
            String custUpdateDob = StringStatement.string()
                    .delimitedBySize(dob.substring(0, 4), "-", dob.substring(4, 6), "-", dob.substring(6, 8)).into(Text.spaces(10));
            Customer custUpdateRecord = new Customer(
                    numberOf("NUMBER-9-09", nw("CUST-ID-X")).longValueExact(),             // MOVE ACUP-NEW-CUST-ID
                    nw("CUST-FIRST-NAME"), nw("CUST-MIDDLE-NAME"), nw("CUST-LAST-NAME"),
                    nw("CUST-ADDR-LINE-1"), nw("CUST-ADDR-LINE-2"), nw("CUST-ADDR-LINE-3"),
                    nw("CUST-ADDR-STATE-CD"), nw("CUST-ADDR-COUNTRY-CD"), nw("CUST-ADDR-ZIP"),
                    phone1, phone2,
                    numberOf("NUMBER-9-09", nw("CUST-SSN-X")).longValueExact(),            // MOVE ACUP-NEW-CUST-SSN
                    nw("CUST-GOVT-ISSUED-ID"), custUpdateDob, nw("CUST-EFT-ACCOUNT-ID"), nw("CUST-PRI-HOLDER-IND"),
                    numberOf("ACUP-NEW-CUST-FICO-SCORE", nw("CUST-FICO-SCORE-X")).intValueExact());

            // Update account: EXEC CICS REWRITE FILE(LIT-ACCTFILENAME) FROM(ACCT-UPDATE-RECORD) RESP RESP2
            Optional<Responses.Forced> rewrite = AbendRoutine.at(task.responses(), "REWRITE", LIT_ACCTFILENAME);
            if (performed(rewrite)) {
                FileCondition c = acctFile().rewrite(acctUpdateRecord);
                wsRespCd = rewrite.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(rewrite.get());
            }
            wsReasCd = Cics.resp2(rewrite);
            // Did account update succeed ?
            if (wsRespCd != Dfhresp.NORMAL) {
                wsReturnMsg = LOCKED_BUT_UPDATE_FAILED;
                return;
            }

            // Update customer: EXEC CICS REWRITE FILE(LIT-CUSTFILENAME) FROM(CUST-UPDATE-RECORD) RESP RESP2
            Optional<Responses.Forced> rewriteCust = AbendRoutine.at(task.responses(), "REWRITE", LIT_CUSTFILENAME);
            if (performed(rewriteCust)) {
                FileCondition c = custFile().rewrite(custUpdateRecord);
                wsRespCd = rewriteCust.isPresent() ? Dfhresp.NORMAL : Cics.resp(c);
            } else {
                wsRespCd = Cics.resp(rewriteCust.get());
            }
            wsReasCd = Cics.resp2(rewriteCust);
            // Did customer update succeed ?
            if (wsRespCd != Dfhresp.NORMAL) {
                wsReturnMsg = LOCKED_BUT_UPDATE_FAILED;
                // EXEC CICS SYNCPOINT ROLLBACK
                AbendRoutine.at(task.responses(), "SYNCPOINT", "ROLLBACK");
                task.unitOfWork().rollback();
            }
        }

        // ------------------------------------------------------------ 9700-CHECK-CHANGE-IN-REC, COACTUPC.cbl:4109-4195
        void checkChangeInRec() {
            Account a = accountRecord;
            if (Text.move(a.activeStatus(), 1).equals(old("ACTIVE-STATUS"))
                    && sameAmount(a.currentBalance(), old("CURR-BAL"))
                    && sameAmount(a.creditLimit(), old("CREDIT-LIMIT"))
                    && sameAmount(a.cashCreditLimit(), old("CASH-CREDIT-LIMIT"))
                    && sameAmount(a.currentCycleCredit(), old("CURR-CYC-CREDIT"))
                    && sameAmount(a.currentCycleDebit(), old("CURR-CYC-DEBIT"))
                    && dateParts(a.openDate()).equals(old("OPEN-DATE"))
                    && dateParts(a.expirationDate()).equals(old("EXPIRAION-DATE"))
                    && dateParts(a.reissueDate()).equals(old("REISSUE-DATE"))
                    && LocalFunctions.lowerCase(Text.move(a.groupId(), 10)).equals(LocalFunctions.lowerCase(old("GROUP-ID")))) {
                // CONTINUE
            } else {
                wsReturnMsg = DATA_WAS_CHANGED_BEFORE_UPDATE;
                return;                                       // GO TO 9600-WRITE-PROCESSING-EXIT
            }

            Customer c = customerRecord;
            String oldDob = old("CUST-DOB-YYYY-MM-DD");
            String dob = Text.move(c.dateOfBirth(), 10);
            if (sameUpper(c.firstName(), "CUST-FIRST-NAME")
                    && sameUpper(c.middleName(), "CUST-MIDDLE-NAME")
                    && sameUpper(c.lastName(), "CUST-LAST-NAME")
                    && sameUpper(c.addressLine1(), "CUST-ADDR-LINE-1")
                    && sameUpper(c.addressLine2(), "CUST-ADDR-LINE-2")
                    && sameUpper(c.addressLine3(), "CUST-ADDR-LINE-3")
                    && sameUpper(c.stateCode(), "CUST-ADDR-STATE-CD")
                    && sameUpper(c.countryCode(), "CUST-ADDR-COUNTRY-CD")
                    && Text.move(c.addressZip(), 10).equals(old("CUST-ADDR-ZIP"))
                    && Text.move(c.phoneNumber1(), 15).equals(old("CUST-PHONE-NUM-1"))
                    && Text.move(c.phoneNumber2(), 15).equals(old("CUST-PHONE-NUM-2"))
                    && sameNumber(c.ssn(), "NUMBER-9-09", old("CUST-SSN-X"))
                    && sameUpper(c.governmentIssuedId(), "CUST-GOVT-ISSUED-ID")
                    && dob.substring(0, 4).equals(oldDob.substring(0, 4))
                    && dob.substring(5, 7).equals(oldDob.substring(4, 6))
                    && dob.substring(8, 10).equals(oldDob.substring(6, 8))
                    && Text.move(c.eftAccountId(), 10).equals(old("CUST-EFT-ACCOUNT-ID"))
                    && Text.move(c.primaryCardHolderIndicator(), 1).equals(old("CUST-PRI-HOLDER-IND"))
                    && sameNumber(c.ficoCreditScore(), "ACUP-NEW-CUST-FICO-SCORE", old("CUST-FICO-SCORE-X"))) {
                // CONTINUE
            } else {
                wsReturnMsg = DATA_WAS_CHANGED_BEFORE_UPDATE;
            }
        }

        /** {@code FUNCTION UPPER-CASE(record field) EQUAL FUNCTION UPPER-CASE(ACUP-OLD-...)}, fields of the same length. */
        private boolean sameUpper(String recordField, String suffix) {
            String o = old(suffix);
            return Functions.upperCase(Text.move(recordField, o.length())).equals(Functions.upperCase(o));
        }

        /** A numeric comparison of an S9(10)V99 field of the record with an S9(10)V99 REDEFINES of the commarea. */
        private static boolean sameAmount(BigDecimal recordField, String x12) {
            return recordField.compareTo(amountOf(x12)) == 0;
        }

        /** A numeric comparison of an unsigned field of the record with a 9(n) REDEFINES of the commarea. */
        private boolean sameNumber(long recordField, String check, String text) {
            Optional<BigDecimal> v = numericValue(check, text);
            return v.isPresent() && v.get().compareTo(BigDecimal.valueOf(recordField)) == 0;
        }

        // ------------------------------------------------------------ files

        /** The account master, ACCTDAT, one per task: the record READ UPDATE holds is held by it. */
        private KeyedFile<Long, Account> acctFile() {
            if (acctFile == null) {
                acctFile = AccountFiles.acctData(task.database(), LIT_ACCTFILENAME.strip(), task.files());
            }
            return acctFile;
        }

        /** The customer master, CUSTDAT, one per task. */
        private KeyedFile<Long, Customer> custFile() {
            if (custFile == null) {
                custFile = AccountFiles.custData(task.database(), LIT_CUSTFILENAME.strip(), task.files());
            }
            return custFile;
        }

        /** RIDFLD of a numeric key the program holds as characters: its value, or none when it is not all digits (T11). */
        private static Optional<Long> keyOf(String digits) {
            return CcWorkArea.isNumeric(digits) ? Optional.of(Long.parseLong(digits)) : Optional.empty();
        }

        /** What a test states ACCOUNT-RECORD holds after a READ that failed: the fields it names, the others as they were. */
        private static Account intoAccount(Map<String, String> f, Account a) {
            return new Account(
                    longOr(f.get("ACCT-ID"), a.accountId()),
                    f.getOrDefault("ACCT-ACTIVE-STATUS", a.activeStatus()),
                    amountOr(f.get("ACCT-CURR-BAL"), a.currentBalance()),
                    amountOr(f.get("ACCT-CREDIT-LIMIT"), a.creditLimit()),
                    amountOr(f.get("ACCT-CASH-CREDIT-LIMIT"), a.cashCreditLimit()),
                    f.getOrDefault("ACCT-OPEN-DATE", a.openDate()),
                    f.getOrDefault("ACCT-EXPIRAION-DATE", a.expirationDate()),
                    f.getOrDefault("ACCT-REISSUE-DATE", a.reissueDate()),
                    amountOr(f.get("ACCT-CURR-CYC-CREDIT"), a.currentCycleCredit()),
                    amountOr(f.get("ACCT-CURR-CYC-DEBIT"), a.currentCycleDebit()),
                    f.getOrDefault("ACCT-ADDR-ZIP", a.addressZip()),
                    f.getOrDefault("ACCT-GROUP-ID", a.groupId()));
        }

        /** What a test states CUSTOMER-RECORD holds after a READ that failed, as {@link #intoAccount}. */
        private static Customer intoCustomer(Map<String, String> f, Customer c) {
            return new Customer(
                    longOr(f.get("CUST-ID"), c.customerId()),
                    f.getOrDefault("CUST-FIRST-NAME", c.firstName()),
                    f.getOrDefault("CUST-MIDDLE-NAME", c.middleName()),
                    f.getOrDefault("CUST-LAST-NAME", c.lastName()),
                    f.getOrDefault("CUST-ADDR-LINE-1", c.addressLine1()),
                    f.getOrDefault("CUST-ADDR-LINE-2", c.addressLine2()),
                    f.getOrDefault("CUST-ADDR-LINE-3", c.addressLine3()),
                    f.getOrDefault("CUST-ADDR-STATE-CD", c.stateCode()),
                    f.getOrDefault("CUST-ADDR-COUNTRY-CD", c.countryCode()),
                    f.getOrDefault("CUST-ADDR-ZIP", c.addressZip()),
                    f.getOrDefault("CUST-PHONE-NUM-1", c.phoneNumber1()),
                    f.getOrDefault("CUST-PHONE-NUM-2", c.phoneNumber2()),
                    longOr(f.get("CUST-SSN"), c.ssn()),
                    f.getOrDefault("CUST-GOVT-ISSUED-ID", c.governmentIssuedId()),
                    f.getOrDefault("CUST-DOB-YYYY-MM-DD", c.dateOfBirth()),
                    f.getOrDefault("CUST-EFT-ACCOUNT-ID", c.eftAccountId()),
                    f.getOrDefault("CUST-PRI-CARD-HOLDER-IND", c.primaryCardHolderIndicator()),
                    (int) longOr(f.get("CUST-FICO-CREDIT-SCORE"), c.ficoCreditScore()));
        }

        private static long longOr(String v, long otherwise) {
            return v == null ? otherwise : Long.parseLong(v.strip());
        }

        private static BigDecimal amountOr(String v, BigDecimal otherwise) {
            return v == null ? otherwise : new BigDecimal(v.strip());
        }

        // ------------------------------------------------------------ WS-THIS-PROGCOMMAREA

        /** INITIALIZE WS-THIS-PROGCOMMAREA: every elementary field to spaces (the REDEFINES are not initialized). */
        void initializeThisProgcommarea() {
            WS_THIS_PROGCOMMAREA.fields().forEach(f -> wsThisProgcommarea.initialize(f.name()));
        }

        /** INITIALIZE ACUP-OLD-DETAILS or ACUP-NEW-DETAILS. */
        void initializeDetails(String age) {
            DETAILS.forEach(d -> wsThisProgcommarea.initialize("ACUP-" + age + "-" + d.getKey()));
        }

        /** MOVE DFHCOMMAREA(LENGTH OF CARDDEMO-COMMAREA + 1:...) TO WS-THIS-PROGCOMMAREA: its elementary fields received. */
        void receiveThisProgcommarea(Map<String, String> received) {
            wsThisProgcommarea.receive(received);
        }

        String get(String field) {
            return wsThisProgcommarea.get(field);
        }

        void move(String field, String value) {
            wsThisProgcommarea.move(field, value);
        }

        String old(String suffix) {
            return get("ACUP-OLD-" + suffix);
        }

        void old(String suffix, String value) {
            move("ACUP-OLD-" + suffix, value);
        }

        String nw(String suffix) {
            return get("ACUP-NEW-" + suffix);
        }

        void nw(String suffix, String value) {
            move("ACUP-NEW-" + suffix, value);
        }

        void setChangeAction(String value) {
            move(ACUP_CHANGE_ACTION, value);
        }

        boolean changeActionIs(String value) {
            return get(ACUP_CHANGE_ACTION).equals(value);
        }

        /** 88 ACUP-DETAILS-NOT-FETCHED VALUES LOW-VALUES, SPACES. */
        boolean detailsNotFetched() {
            String a = get(ACUP_CHANGE_ACTION);
            return Text.isLowValues(a) || Text.isSpaces(a);
        }

        /** 88 ACUP-CHANGES-MADE VALUES 'E', 'N', 'C', 'L', 'F'. */
        boolean changesMade() {
            return List.of("E", "N", "C", "L", "F").contains(get(ACUP_CHANGE_ACTION));
        }

        /** 88 ACUP-CHANGES-FAILED VALUES 'L', 'F'. */
        boolean changesFailed() {
            return changeActionIs(ACUP_CHANGES_OKAYED_LOCK_ERROR) || changeActionIs(ACUP_CHANGES_OKAYED_BUT_FAILED);
        }

        // ------------------------------------------------------------ conditions and moves

        /**
         * {@code IF WS-RETURN-MSG-OFF STRING FUNCTION TRIM(WS-EDIT-VARIABLE-NAME) text DELIMITED BY SIZE INTO
         * WS-RETURN-MSG}: the form of every edit message of the program and of CSUTLDPY.
         */
        private void message(String text) {
            if (wsReturnMsgOff()) {
                wsReturnMsg = StringStatement.string().delimitedBySize(Functions.trim(wsEditVariableName), text).into(wsReturnMsg);
            }
        }

        /** WS-FILE-ERROR-MESSAGE (:389-408): its FILLERs keep their VALUE, 80 characters. */
        String wsFileErrorMessage() {
            return "File Error: " + errorOpname + " on " + errorFile + " returned RESP " + errorResp + ",RESP2 " + errorResp2
                    + Text.spaces(5);
        }

        /** The value of a numeric REDEFINES read as S12 reads a DISPLAY field; empty when no value can be read. */
        Optional<BigDecimal> numericValue(String check, String text) {
            numericChecks.move(check, text);
            try {
                return Optional.of(numericChecks.comparisonValue(check));
            } catch (IllegalStateException notReadable) {
                return Optional.empty();
            }
        }

        /** A numeric MOVE from a 9(n) REDEFINES: its value; refused when it holds characters no reading defines. */
        BigDecimal numberOf(String check, String text) {
            return numericValue(check, text).orElseThrow(() -> new IllegalStateException(check + " holds \"" + text
                    + "\": no number can be read from it"));
        }

        /** {@code IF field = value} on a numeric REDEFINES; false when no value can be read. */
        boolean equalsNumber(String check, String text, long value) {
            return numericValue(check, text).map(v -> v.compareTo(BigDecimal.valueOf(value)) == 0).orElse(false);
        }

        /** An 88 level with VALUES low THRU high on a numeric REDEFINES; false when no value can be read. */
        boolean within(String check, String text, long low, long high) {
            return numericValue(check, text)
                    .map(v -> v.compareTo(BigDecimal.valueOf(low)) >= 0 && v.compareTo(BigDecimal.valueOf(high)) <= 0).orElse(false);
        }

        /** An 88 level with a list of VALUES on a numeric REDEFINES; false when no value can be read. */
        boolean in(String check, String text, long... values) {
            Optional<BigDecimal> v = numericValue(check, text);
            if (v.isEmpty()) {
                return false;
            }
            for (long x : values) {
                if (v.get().compareTo(BigDecimal.valueOf(x)) == 0) {
                    return true;
                }
            }
            return false;
        }

        boolean aid(String value) {
            return ccWorkArea.ccardAidIs(value);
        }

        boolean inputError() {
            return wsInputFlag.equals("1");
        }

        boolean foundCustInMaster() {
            return wsCustMasterReadFlag.equals("1");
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

        void setPgmEnter() {
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);
        }

        void setPgmReenter() {
            carddemoCommarea.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ONE);
        }

        /** One flag byte of a group of three. */
        private static String flag(String group, int i) {
            return group.substring(i, i + 1);
        }

        /** FLG-x-NOT-OK ('0') or FLG-x-BLANK ('B'). */
        private static boolean notOkOrBlank(String flag) {
            return flag.equals(NOT_OK) || flag.equals(BLANK);
        }

        /** {@code field = '*' OR field = SPACES}. */
        private static boolean starOrSpaces(String field) {
            return field.equals(Text.move("*", field.length())) || Text.isSpaces(field);
        }

        /** {@code field = SPACES OR LOW-VALUES}. */
        private static boolean empty(String field) {
            return Text.isSpaces(field) || Text.isLowValues(field);
        }

        /** An alphanumeric comparison of two operands of different lengths: the shorter one padded with spaces. */
        private static boolean padded(String a, String b) {
            int n = Math.max(a.length(), b.length());
            return Text.move(a, n).equals(Text.move(b, n));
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

    /**
     * The value of an S9(10)V99 REDEFINES of an X(12) field, for a MOVE or a comparison: the zoned number it holds; a field
     * of spaces or LOW-VALUES (INITIALIZE, or never set) is read as zero, as decision S12 reads them in an unsigned
     * field; any other content is refused.
     */
    static BigDecimal amountOf(String x12) {
        Optional<BigDecimal> v = zonedValue(x12);
        if (v.isPresent()) {
            return v.get();
        }
        if (x12.chars().allMatch(c -> c == ' ' || c == 0)) {
            return BigDecimal.ZERO.setScale(2);
        }
        throw new IllegalStateException("an S9(10)V99 field holds \"" + x12 + "\": no number can be read from it");
    }
}
