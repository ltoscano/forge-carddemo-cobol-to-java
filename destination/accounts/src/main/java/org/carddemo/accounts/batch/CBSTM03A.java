package org.carddemo.accounts.batch;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.batch.FileStatus;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * CBSTM03A, "Print Account Statements from Transaction data in two formats: 1/plain text and 2/HTML"
 * ({@code legacy/app/cbl/CBSTM03A.CBL}), step STEP040 of job CREASTMT. It does no file handling of its own except for
 * its two outputs: every OPEN, READ and CLOSE of the transaction work file, the card cross-reference, the customers
 * and the accounts is a {@code CALL 'CBSTM03B' USING WS-M03B-AREA} ({@link CBSTM03B}), whose return code the program
 * tests.
 *
 * <ol>
 *   <li>It shows the job, the step and the DD names of the step, walking the z/OS control blocks PSA, TCB and TIOT
 *       ({@code CBSTM03A.CBL:266-291}; see {@link Run#tiot}).</li>
 *   <li>It opens STMTFILE (80-byte lines) and HTMLFILE (100-byte lines) for output and loads the whole transaction file
 *       into a table of 51 cards of 10 transactions each, in the order of the file (key: card number, transaction id;
 *       {@code :226-233, 730-761, 818-853}).</li>
 *   <li>It opens the other three files and, for every record of the cross-reference, reads the customer and the
 *       account by key and writes one statement, in text and in HTML, with the transactions the table holds for that
 *       card and their total ({@code :316-339, 416-723}).</li>
 * </ol>
 *
 * The control flow of the source (ALTER and GO TO between 0000-START and the 8x00 paragraphs, {@code :296-314,
 * 726-853}) is a loop on WS-FL-DD here: each 8x00 paragraph moves the name of the next one to WS-FL-DD and goes back
 * to 0000-START, as the COBOL does. Oddities kept: the first transaction is stored twice in a row only in counting
 * (8500 counts the record read by 8100 as the first of its card); WS-TOTAL-AMT and the per-card count are reset per
 * card of the cross-reference, the table never; a card of the cross-reference with no transactions still gets a
 * statement with a zero total; a STRING that does not fit stops where the field ends; the HTML name is cut to 50
 * characters before it is written.
 *
 * <p>Paragraph names are the COBOL ones. Working storage that the program reads with a picture is held as the
 * characters of its record (CARD-XREF-RECORD, CUSTOMER-RECORD, ACCOUNT-RECORD, TRNX-RECORD; offsets from the copybooks,
 * cited), so that a group MOVE of WS-M03B-FLDT is the move of its characters.
 */
public final class CBSTM03A implements BatchProgram {

    // DD names of the SELECTs, CBSTM03A.CBL:39-40
    private static final String STMTFILE = "STMTFILE";
    private static final String HTMLFILE = "HTMLFILE";
    /** FD-STMTFILE-REC PIC X(80), FD-HTMLFILE-REC PIC X(100), CBSTM03A.CBL:44-47. */
    private static final int STMT_REC_LENGTH = 80;
    private static final int HTML_REC_LENGTH = 100;

    // WS-TRNX-TABLE, CBSTM03A.CBL:225-230: 51 cards of X(16) and 10 transactions of X(16) + X(318)
    private static final int CARDS = 51;
    private static final int TRANS_PER_CARD = 10;
    private static final int WS_CARD_NUM_LENGTH = 16;
    private static final int WS_TRAN_NUM_LENGTH = 16;
    private static final int WS_TRAN_REST_LENGTH = 318;
    private static final int WS_TRAN_TBL_LENGTH = WS_TRAN_NUM_LENGTH + WS_TRAN_REST_LENGTH;
    private static final int WS_CARD_TBL_LENGTH = WS_CARD_NUM_LENGTH + TRANS_PER_CARD * WS_TRAN_TBL_LENGTH;
    private static final int WS_TRNX_TABLE_LENGTH = CARDS * WS_CARD_TBL_LENGTH;

    // Records of the copybooks, by their offsets (0-based) and lengths
    /** TRNX-RECORD, COSTM01.CPY:20-36, 350 characters. */
    private static final int TRNX_RECORD_LENGTH = 350;
    private static final int TRNX_CARD_NUM = 0;           // X(16)
    private static final int TRNX_ID = 16;                // X(16)
    private static final int TRNX_REST = 32;              // group of 318
    private static final int TRNX_DESC = 48;              // X(100)
    private static final int TRNX_AMT = 148;              // S9(09)V99, 11 characters
    private static final int TRNX_AMT_LENGTH = 11;
    /** CARD-XREF-RECORD, CVACT03Y.cpy:4-8, 50 characters. */
    private static final int CARD_XREF_RECORD_LENGTH = 50;
    private static final int XREF_CARD_NUM = 0;           // X(16)
    private static final int XREF_CUST_ID = 16;           // 9(09)
    private static final int XREF_CUST_ID_LENGTH = 9;
    private static final int XREF_ACCT_ID = 25;           // 9(11)
    private static final int XREF_ACCT_ID_LENGTH = 11;
    /**
     * CUSTOMER-RECORD, CUSTREC.cpy:4-23, 500 characters: with the tabs of the copybook as 4 columns it is
     * CVCUS01Y:CUSTOMER-RECORD field for field (decision D1); the offsets are those of its layout.
     */
    private static final int CUSTOMER_RECORD_LENGTH = 500;
    private static final int CUST_FIRST_NAME = 9;         // X(25)
    private static final int CUST_MIDDLE_NAME = 34;       // X(25)
    private static final int CUST_LAST_NAME = 59;         // X(25)
    private static final int CUST_NAME_LENGTH = 25;
    private static final int CUST_ADDR_LINE_1 = 84;       // X(50)
    private static final int CUST_ADDR_LINE_2 = 134;      // X(50)
    private static final int CUST_ADDR_LINE_3 = 184;      // X(50)
    private static final int CUST_ADDR_LINE_LENGTH = 50;
    private static final int CUST_ADDR_STATE_CD = 234;    // X(02)
    private static final int CUST_ADDR_COUNTRY_CD = 236;  // X(03)
    private static final int CUST_ADDR_ZIP = 239;         // X(10)
    private static final int CUST_FICO_CREDIT_SCORE = 329;  // 9(03)
    /** ACCOUNT-RECORD, CVACT01Y.cpy:4-17, 300 characters. */
    private static final int ACCOUNT_RECORD_LENGTH = 300;
    private static final int ACCT_ID = 0;                 // 9(11)
    private static final int ACCT_ID_LENGTH = 11;
    private static final int ACCT_CURR_BAL = 12;          // S9(10)V99, 12 characters
    private static final int ACCT_CURR_BAL_LENGTH = 12;

    // Pictures the program computes with
    private static final FieldType TRNX_AMT_TYPE = FieldType.of("S9(09)V99", Usage.DISPLAY);         // COSTM01.CPY:29
    private static final FieldType ACCT_CURR_BAL_TYPE = FieldType.of("S9(10)V99", Usage.DISPLAY);    // CVACT01Y.cpy:7
    private static final FieldType WS_TOTAL_AMT_TYPE = FieldType.of("S9(9)V99", Usage.COMP_3);       // CBSTM03A.CBL:65
    private static final FieldType WS_TRN_AMT_TYPE = FieldType.of("S9(9)V99", Usage.DISPLAY);        // CBSTM03A.CBL:68
    private static final String ST_CURR_BAL_PICTURE = "9(9).99-";                                   // CBSTM03A.CBL:113
    private static final String ST_AMOUNT_PICTURE = "Z(9).99-";                                      // CBSTM03A.CBL:137, 142
    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    // STATEMENT-LINES, CBSTM03A.CBL:85-146: the FILLERs with a VALUE, as they are
    private static final String ST_LINE0 = "*".repeat(31) + "START OF STATEMENT" + "*".repeat(31);
    private static final String DASHES = "-".repeat(80);                                   // ST-LINE5, 10, 12
    private static final String ST_LINE6 = Text.spaces(33) + Text.move("Basic Details", 14) + Text.spaces(33);
    private static final String ST_LINE11 = Text.spaces(30) + "TRANSACTION SUMMARY " + Text.spaces(30);
    private static final String ST_LINE13 = "Tran ID         " + Text.move("Tran Details    ", 51) + "  Tran Amount";
    private static final String ST_LINE15 = "*".repeat(32) + "END OF STATEMENT" + "*".repeat(32);

    // 88-levels of HTML-FIXED-LN, CBSTM03A.CBL:149-211 (the continued literals joined at column 72)
    private static final String HTML_L01 = "<!DOCTYPE html>";
    private static final String HTML_L02 = "<html lang=\"en\">";
    private static final String HTML_L03 = "<head>";
    private static final String HTML_L04 = "<meta charset=\"utf-8\">";
    private static final String HTML_L05 = "<title>HTML Table Layout</title>";
    private static final String HTML_L06 = "</head>";
    private static final String HTML_L07 = "<body style=\"margin:0px;\">";
    private static final String HTML_L08 = "<table  align=\"center\" frame=\"box\" style=\"width:70%; font:12px Segoe UI,sans-serif;\">";
    private static final String HTML_LTRS = "<tr>";
    private static final String HTML_LTRE = "</tr>";
    private static final String HTML_LTDE = "</td>";
    private static final String HTML_L10 = "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#1d1d96b3;\">";
    private static final String HTML_L15 = "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#FFAF33;\">";
    private static final String HTML_L16 = "<p style=\"font-size:16px\">Bank of XYZ</p>";
    private static final String HTML_L17 = "<p>410 Terry Ave N</p>";
    private static final String HTML_L18 = "<p>Seattle WA 99999</p>";
    private static final String HTML_L22_35 = "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#f2f2f2;\">";
    private static final String HTML_L30_42 = "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#33FFD1; text-align:center;\">";
    private static final String HTML_L31 = "<p style=\"font-size:16px\">Basic Details</p>";
    private static final String HTML_L43 = "<p style=\"font-size:16px\">Transaction Summary</p>";
    private static final String HTML_L47 = "<td style=\"width:25%; padding:0px 5px; background-color:#33FF5E; text-align:left;\">";
    private static final String HTML_L48 = "<p style=\"font-size:16px\">Tran ID</p>";
    private static final String HTML_L50 = "<td style=\"width:55%; padding:0px 5px; background-color:#33FF5E; text-align:left;\">";
    private static final String HTML_L51 = "<p style=\"font-size:16px\">Tran Details</p>";
    private static final String HTML_L53 = "<td style=\"width:20%; padding:0px 5px; background-color:#33FF5E; text-align:right;\">";
    private static final String HTML_L54 = "<p style=\"font-size:16px\">Amount</p>";
    private static final String HTML_L58 = "<td style=\"width:25%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">";
    private static final String HTML_L61 = "<td style=\"width:55%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">";
    private static final String HTML_L64 = "<td style=\"width:20%; padding:0px 5px; background-color:#f2f2f2; text-align:right;\">";
    private static final String HTML_L75 = "<h3>End of Statement</h3>";
    private static final String HTML_L78 = "</table>";
    private static final String HTML_L79 = "</body>";
    private static final String HTML_L80 = "</html>";
    /** HTML-L11, CBSTM03A.CBL:212-216: X(34) literal, L11-ACCT X(20), X(05) literal. */
    private static final String HTML_L11_HEAD = "<h3>Statement for Account Number: ";
    private static final String HTML_L11_TAIL = "</h3>";
    private static final int L11_ACCT_LENGTH = 20;
    /** L23-NAME X(50), CBSTM03A.CBL:220. */
    private static final int L23_NAME_LENGTH = 50;

    // LK-M03B-AREA of CBSTM03B, the names under which it receives WS-M03B-AREA (CBSTM03B.CBL:100-112)
    private static final String LK_M03B_DD = "LK-M03B-DD";
    private static final String LK_M03B_OPER = "LK-M03B-OPER";
    private static final String LK_M03B_RC = "LK-M03B-RC";
    private static final String LK_M03B_KEY = "LK-M03B-KEY";
    private static final String LK_M03B_KEY_LN = "LK-M03B-KEY-LN";
    private static final String LK_M03B_FLDT = "LK-M03B-FLDT";
    private static final int WS_M03B_KEY_LENGTH = 25;      // PIC X(25), CBSTM03A.CBL:81
    private static final int WS_M03B_FLDT_LENGTH = 1000;   // PIC X(1000), CBSTM03A.CBL:83

    @Override
    public String name() {
        return "CBSTM03A";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The FILE SECTION, the WORKING-STORAGE and the called subprogram of one execution (one run unit). */
    private static final class Run {

        private final JobStep step;
        private final SequentialFile stmtFile;     // STMT-FILE, CBSTM03A.CBL:39, 44-45
        private final SequentialFile htmlFile;     // HTML-FILE, CBSTM03A.CBL:40, 46-47
        /** CBSTM03B stays loaded for the run unit: its files stay open and positioned from one CALL to the next. */
        private final CBSTM03B cbstm03b = new CBSTM03B();

        // WORKING-STORAGE: the copybooks (CBSTM03A.CBL:51-57), no VALUE clause: LOW-VALUES until moved
        private String trnxRecord = Text.lowValues(TRNX_RECORD_LENGTH);           // COSTM01
        private String cardXrefRecord = Text.lowValues(CARD_XREF_RECORD_LENGTH);  // CVACT03Y
        private String customerRecord = Text.lowValues(CUSTOMER_RECORD_LENGTH);   // CUSTREC
        private String accountRecord = Text.lowValues(ACCOUNT_RECORD_LENGTH);     // CVACT01Y

        // COMP-VARIABLES, CBSTM03A.CBL:59-63
        private int crCnt;                         // CR-CNT S9(4) COMP VALUE 0
        private int trCnt;                         // TR-CNT
        private int crJmp;                         // CR-JMP
        private int trJmp;                         // TR-JMP
        // COMP3-VARIABLES, CBSTM03A.CBL:64-65
        private BigDecimal wsTotalAmt = BigDecimal.ZERO.setScale(2);   // WS-TOTAL-AMT S9(9)V99 COMP-3 VALUE 0
        // MISC-VARIABLES, CBSTM03A.CBL:66-70
        private String wsFlDd = "TRNXFILE";        // WS-FL-DD X(8) VALUE 'TRNXFILE'
        private BigDecimal wsTrnAmt = BigDecimal.ZERO.setScale(2);     // WS-TRN-AMT S9(9)V99 VALUE 0
        private String wsSaveCard = Text.spaces(16);                   // WS-SAVE-CARD X(16) VALUE SPACES
        private String endOfFile = "N";            // END-OF-FILE X(01) VALUE 'N'
        // WS-M03B-AREA, CBSTM03A.CBL:71-83: no VALUE clause
        private String wsM03bDd = Text.lowValues(8);
        private String wsM03bOper = Text.lowValues(1);
        private String wsM03bRc = Text.lowValues(2);
        private String wsM03bKey = Text.lowValues(WS_M03B_KEY_LENGTH);
        private String wsM03bKeyLn = Text.lowValues(4);
        private String wsM03bFldt = Text.lowValues(WS_M03B_FLDT_LENGTH);

        // STATEMENT-LINES, CBSTM03A.CBL:85-146: the named fields (no VALUE clause)
        private String stName = Text.lowValues(75);
        private String stAdd1 = Text.lowValues(50);
        private String stAdd2 = Text.lowValues(50);
        private String stAdd3 = Text.lowValues(80);
        private String stAcctId = Text.lowValues(20);
        private String stCurrBal = Text.lowValues(13);     // 9(9).99-
        private String stFicoScore = Text.lowValues(20);
        private String stTranid = Text.lowValues(16);
        private String stTrandt = Text.lowValues(49);
        private String stTranamt = Text.lowValues(13);     // Z(9).99-
        private String stTotalTramt = Text.lowValues(13);  // Z(9).99-

        // HTML-LINES, CBSTM03A.CBL:148-223 (HTML-FIXED-LN is set by its 88-levels and written at once)
        private String l11Acct = Text.lowValues(L11_ACCT_LENGTH);
        private String l23Name = Text.lowValues(L23_NAME_LENGTH);
        private String htmlAddrLn = Text.lowValues(HTML_REC_LENGTH);
        private String htmlBsicLn = Text.lowValues(HTML_REC_LENGTH);
        private String htmlTranLn = Text.lowValues(HTML_REC_LENGTH);
        private String fdHtmlfileRec = Text.lowValues(HTML_REC_LENGTH);

        // WS-TRNX-TABLE and WS-TRN-TBL-CNTR, CBSTM03A.CBL:225-233; set by the INITIALIZE of :294
        private final char[] wsTrnxTable = new char[WS_TRNX_TABLE_LENGTH];
        private final int[] wsTrct = new int[CARDS];

        Run(JobStep step) {
            this.step = step;
            this.stmtFile = SequentialFile.fixed(step, STMTFILE, STMT_REC_LENGTH);
            this.htmlFile = SequentialFile.fixed(step, HTMLFILE, HTML_REC_LENGTH);
            Arrays.fill(wsTrnxTable, '\0');
        }

        /** PROCEDURE DIVISION, CBSTM03A.CBL:262-342. */
        int procedure() {
            tiot();
            // OPEN OUTPUT STMT-FILE HTML-FILE (:293): no FILE STATUS clause, see noFileStatus
            noFileStatus(stmtFile.open(OpenMode.OUTPUT));
            noFileStatus(htmlFile.open(OpenMode.OUTPUT));
            // INITIALIZE WS-TRNX-TABLE WS-TRN-TBL-CNTR (:294): alphanumeric items to spaces, WS-TRCT to zero
            Arrays.fill(wsTrnxTable, ' ');
            Arrays.fill(wsTrct, 0);

            // 0000-START (:296-314) and the paragraphs that come back to it with GO TO; ALTER 8100-FILE-OPEN TO
            // PROCEED TO x followed by GO TO 8100-FILE-OPEN is GO TO x
            while (true) {
                switch (wsFlDd) {
                    case "TRNXFILE" -> trnxfileOpen8100();
                    case "XREFFILE" -> xreffileOpen8200();
                    case "CUSTFILE" -> custfileOpen8300();
                    case "ACCTFILE" -> {
                        acctfileOpen8400();
                        mainline1000();            // GO TO 1000-MAINLINE (:815), which falls through to 9999-GOBACK
                        return 0;
                    }
                    case "READTRNX" -> readtrnxRead8500();
                    default -> {
                        return 0;                  // WHEN OTHER: GO TO 9999-GOBACK
                    }
                }
            }
        }

        /**
         * CBSTM03A.CBL:266-291. On z/OS the program follows PSA (address 0) to the TCB and to the TIOT of the step,
         * displays the job and step names (TIOTNJOB, TIOTJSTP) and then one line per DD entry of the TIOT, "valid UCB"
         * when the entry has a unit control block, "null UCB" otherwise (a DD with no device: DUMMY, SYSOUT, ...);
         * the loop stops on the entry that ends the TIOT, which is displayed once more after the loop, with a
         * different spacing (" -- null  UCB"). The destination has no control blocks and its {@link JobStep} carries
         * neither the job nor the step name: they are shown as spaces. The DD entries are those of the step as the
         * destination binds them ({@link JobStep#datasets()}, in their order), "valid UCB" for a dataset that is
         * allocated, "null UCB" otherwise. The entry that ends the TIOT has nothing in it: it is shown with a blank
         * DD name and a null UCB, through the IF of :287-291. See the decisions of the pull request.
         */
        private void tiot() {
            String tiotnjob = Text.spaces(8);
            String tiotjstp = Text.spaces(8);
            step.log().line("Running JCL : " + tiotnjob + " Step " + tiotjstp);
            step.log().line("DD Names from TIOT: ");
            for (Dataset d : step.datasets().values()) {
                String tiocddnm = Text.move(d.ddName(), 8);
                if (d.allocated()) {                                    // IF NOT NULL-UCB
                    step.log().line(": " + tiocddnm + " -- valid UCB");
                } else {
                    step.log().line(": " + tiocddnm + " --  null UCB");
                }
            }
            // the entry that ends the TIOT: no DD name, NULL-UCB (:290)
            step.log().line(": " + Text.spaces(8) + " -- null  UCB");
        }

        // ------------------------------------------------------------ 1000-MAINLINE, CBSTM03A.CBL:316-339
        private void mainline1000() {
            while (!endOfFile.equals("Y")) {                           // PERFORM UNTIL END-OF-FILE = 'Y'
                if (endOfFile.equals("N")) {
                    xreffileGetNext1000();
                    if (endOfFile.equals("N")) {
                        custfileGet2000();
                        acctfileGet3000();
                        createStatement5000();
                        crJmp = 1;                                     // MOVE 1 TO CR-JMP
                        wsTotalAmt = BigDecimal.ZERO.setScale(2);      // MOVE ZERO TO WS-TOTAL-AMT
                        trnxfileGet4000();
                    }
                }
            }
            trnxfileClose9100();
            xreffileClose9200();
            custfileClose9300();
            acctfileClose9400();
            noFileStatus(stmtFile.close());         // CLOSE STMT-FILE HTML-FILE (:339)
            noFileStatus(htmlFile.close());
        }

        // ------------------------------------------------------------ 1000-XREFFILE-GET-NEXT, CBSTM03A.CBL:345-366
        private void xreffileGetNext1000() {
            wsM03bDd = "XREFFILE";
            wsM03bOper = "R";                                          // SET M03B-READ TO TRUE
            wsM03bRc = "00";                                           // MOVE ZERO TO WS-M03B-RC
            wsM03bFldt = Text.spaces(WS_M03B_FLDT_LENGTH);
            callCbstm03b();
            switch (wsM03bRc) {
                case "00" -> { }
                case "10" -> endOfFile = "Y";
                default -> {
                    step.log().line("ERROR READING XREFFILE");
                    step.log().line("RETURN CODE: " + wsM03bRc);
                    throw abendProgram9999();
                }
            }
            cardXrefRecord = Text.move(wsM03bFldt, CARD_XREF_RECORD_LENGTH);   // MOVE WS-M03B-FLDT TO CARD-XREF-RECORD
        }

        // ------------------------------------------------------------ 2000-CUSTFILE-GET, CBSTM03A.CBL:368-390
        private void custfileGet2000() {
            wsM03bDd = "CUSTFILE";
            wsM03bOper = "K";                                          // SET M03B-READ-K TO TRUE
            wsM03bKey = Text.move(xrefCustId(), WS_M03B_KEY_LENGTH);   // MOVE XREF-CUST-ID TO WS-M03B-KEY
            wsM03bKeyLn = Integer.toString(XREF_CUST_ID_LENGTH);       // LENGTH OF XREF-CUST-ID
            wsM03bRc = "00";
            wsM03bFldt = Text.spaces(WS_M03B_FLDT_LENGTH);
            callCbstm03b();
            if (!wsM03bRc.equals("00")) {
                step.log().line("ERROR READING CUSTFILE");
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }
            customerRecord = Text.move(wsM03bFldt, CUSTOMER_RECORD_LENGTH);    // MOVE WS-M03B-FLDT TO CUSTOMER-RECORD
        }

        // ------------------------------------------------------------ 3000-ACCTFILE-GET, CBSTM03A.CBL:392-414
        private void acctfileGet3000() {
            wsM03bDd = "ACCTFILE";
            wsM03bOper = "K";
            wsM03bKey = Text.move(xrefAcctId(), WS_M03B_KEY_LENGTH);   // MOVE XREF-ACCT-ID TO WS-M03B-KEY
            wsM03bKeyLn = Integer.toString(XREF_ACCT_ID_LENGTH);       // LENGTH OF XREF-ACCT-ID
            wsM03bRc = "00";
            wsM03bFldt = Text.spaces(WS_M03B_FLDT_LENGTH);
            callCbstm03b();
            if (!wsM03bRc.equals("00")) {
                step.log().line("ERROR READING ACCTFILE");
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }
            accountRecord = Text.move(wsM03bFldt, ACCOUNT_RECORD_LENGTH);      // MOVE WS-M03B-FLDT TO ACCOUNT-RECORD
        }

        // ------------------------------------------------------------ 4000-TRNXFILE-GET, CBSTM03A.CBL:416-456
        private void trnxfileGet4000() {
            String xrefCardNum = xrefCardNum();
            // PERFORM VARYING CR-JMP FROM 1 BY 1 UNTIL CR-JMP > CR-CNT OR (WS-CARD-NUM (CR-JMP) > XREF-CARD-NUM)
            for (crJmp = 1; !(crJmp > crCnt || Comparators.characters().compare(wsCardNum(crJmp), xrefCardNum) > 0); crJmp++) {
                if (Comparators.characters().compare(xrefCardNum, wsCardNum(crJmp)) == 0) {
                    trnxRecord = wsCardNum(crJmp) + trnxRecord.substring(TRNX_ID);             // MOVE ... TO TRNX-CARD-NUM
                    for (trJmp = 1; !(trJmp > wsTrct(crJmp)); trJmp++) {
                        trnxRecord = trnxRecord.substring(0, TRNX_ID) + wsTranNum(crJmp, trJmp)
                                + wsTranRest(crJmp, trJmp) + trnxRecord.substring(TRNX_RECORD_LENGTH);   // TRNX-ID, TRNX-REST
                        writeTrans6000();
                        // ADD TRNX-AMT TO WS-TOTAL-AMT: no ON SIZE ERROR, the sum is stored in S9(9)V99 COMP-3
                        wsTotalAmt = Store.move(wsTotalAmt.add(trnxAmt()), WS_TOTAL_AMT_TYPE, CompilerProfile.PROVISIONAL);
                    }
                }
            }
            wsTrnAmt = Store.move(wsTotalAmt, WS_TRN_AMT_TYPE, CompilerProfile.PROVISIONAL);   // MOVE WS-TOTAL-AMT TO WS-TRN-AMT
            stTotalTramt = NumericEdit.format(wsTrnAmt, ST_AMOUNT_PICTURE);                   // MOVE WS-TRN-AMT TO ST-TOTAL-TRAMT
            writeStmt(DASHES);                                                                 // ST-LINE12
            writeStmt("Total EXP:" + Text.spaces(56) + "$" + stTotalTramt);                    // ST-LINE14A
            writeStmt(ST_LINE15);

            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L10);
            writeHtmlFixed(HTML_L75);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_L78);
            writeHtmlFixed(HTML_L79);
            writeHtmlFixed(HTML_L80);
        }

        // ------------------------------------------------------------ 5000-CREATE-STATEMENT, CBSTM03A.CBL:458-504
        private void createStatement5000() {
            initializeStatementLines();
            writeStmt(ST_LINE0);
            writeHtmlHeader5100();
            stName = StringStatement.string()
                    .delimitedBySpace(customer(CUST_FIRST_NAME, CUST_NAME_LENGTH)).delimitedBySize(" ")
                    .delimitedBySpace(customer(CUST_MIDDLE_NAME, CUST_NAME_LENGTH)).delimitedBySize(" ")
                    .delimitedBySpace(customer(CUST_LAST_NAME, CUST_NAME_LENGTH)).delimitedBySize(" ")
                    .into(stName);
            stAdd1 = customer(CUST_ADDR_LINE_1, CUST_ADDR_LINE_LENGTH);                     // MOVE X(50) TO X(50)
            stAdd2 = customer(CUST_ADDR_LINE_2, CUST_ADDR_LINE_LENGTH);
            stAdd3 = StringStatement.string()
                    .delimitedBySpace(customer(CUST_ADDR_LINE_3, CUST_ADDR_LINE_LENGTH)).delimitedBySize(" ")
                    .delimitedBySpace(customer(CUST_ADDR_STATE_CD, 2)).delimitedBySize(" ")
                    .delimitedBySpace(customer(CUST_ADDR_COUNTRY_CD, 3)).delimitedBySize(" ")
                    .delimitedBySpace(customer(CUST_ADDR_ZIP, 10)).delimitedBySize(" ")
                    .into(stAdd3);

            stAcctId = Text.move(acctId(), 20);                       // MOVE ACCT-ID 9(11) TO ST-ACCT-ID X(20)
            stCurrBal = NumericEdit.format(acctCurrBal(), ST_CURR_BAL_PICTURE);   // MOVE ACCT-CURR-BAL TO ST-CURR-BAL
            stFicoScore = Text.move(customer(CUST_FICO_CREDIT_SCORE, 3), 20);     // MOVE 9(03) TO X(20)
            writeHtmlNmadbs5200();

            writeStmt(stName + Text.spaces(5));                       // ST-LINE1
            writeStmt(stAdd1 + Text.spaces(30));                      // ST-LINE2
            writeStmt(stAdd2 + Text.spaces(30));                      // ST-LINE3
            writeStmt(stAdd3);                                        // ST-LINE4
            writeStmt(DASHES);                                        // ST-LINE5
            writeStmt(ST_LINE6);
            writeStmt(DASHES);                                        // ST-LINE5
            writeStmt("Account ID         :" + stAcctId + Text.spaces(40));                       // ST-LINE7
            writeStmt("Current Balance    :" + stCurrBal + Text.spaces(7) + Text.spaces(40));     // ST-LINE8
            writeStmt("FICO Score         :" + stFicoScore + Text.spaces(40));                    // ST-LINE9
            writeStmt(DASHES);                                        // ST-LINE10
            writeStmt(ST_LINE11);
            writeStmt(DASHES);                                        // ST-LINE12
            writeStmt(ST_LINE13);
            writeStmt(DASHES);                                        // ST-LINE12
        }

        /**
         * INITIALIZE STATEMENT-LINES (:459): the named alphanumeric fields to spaces, the numeric-edited ones to zero
         * (as edited); the FILLERs keep their VALUEs.
         */
        private void initializeStatementLines() {
            stName = Text.spaces(75);
            stAdd1 = Text.spaces(50);
            stAdd2 = Text.spaces(50);
            stAdd3 = Text.spaces(80);
            stAcctId = Text.spaces(20);
            stCurrBal = NumericEdit.format(BigDecimal.ZERO, ST_CURR_BAL_PICTURE);
            stFicoScore = Text.spaces(20);
            stTranid = Text.spaces(16);
            stTrandt = Text.spaces(49);
            stTranamt = NumericEdit.format(BigDecimal.ZERO, ST_AMOUNT_PICTURE);
            stTotalTramt = NumericEdit.format(BigDecimal.ZERO, ST_AMOUNT_PICTURE);
        }

        // ------------------------------------------------------------ 5100-WRITE-HTML-HEADER, CBSTM03A.CBL:506-555
        private void writeHtmlHeader5100() {
            writeHtmlFixed(HTML_L01);
            writeHtmlFixed(HTML_L02);
            writeHtmlFixed(HTML_L03);
            writeHtmlFixed(HTML_L04);
            writeHtmlFixed(HTML_L05);
            writeHtmlFixed(HTML_L06);
            writeHtmlFixed(HTML_L07);
            writeHtmlFixed(HTML_L08);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L10);

            l11Acct = Text.move(acctId(), L11_ACCT_LENGTH);           // MOVE ACCT-ID TO L11-ACCT
            writeHtml(HTML_L11_HEAD + l11Acct + HTML_L11_TAIL);       // WRITE FD-HTMLFILE-REC FROM HTML-L11
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L15);
            writeHtmlFixed(HTML_L16);
            writeHtmlFixed(HTML_L17);
            writeHtmlFixed(HTML_L18);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L22_35);
        }

        // ------------------------------------------------------------ 5200-WRITE-HTML-NMADBS, CBSTM03A.CBL:558-672
        private void writeHtmlNmadbs5200() {
            l23Name = Text.move(stName, L23_NAME_LENGTH);             // MOVE ST-NAME TO L23-NAME: X(75) cut to X(50)
            fdHtmlfileRec = Text.spaces(HTML_REC_LENGTH);
            fdHtmlfileRec = StringStatement.string()
                    .delimitedBy("*", "<p style=\"font-size:16px\">")
                    .delimitedBy("  ", l23Name)
                    .delimitedBySize("  ")
                    .delimitedBy("*", "</p>")
                    .into(fdHtmlfileRec);
            writeHtml(fdHtmlfileRec);                                 // WRITE FD-HTMLFILE-REC
            htmlAddrLn = paragraphOf(stAdd1, htmlAddrLn);
            writeHtml(htmlAddrLn);
            htmlAddrLn = paragraphOf(stAdd2, htmlAddrLn);
            writeHtml(htmlAddrLn);
            htmlAddrLn = paragraphOf(stAdd3, htmlAddrLn);
            writeHtml(htmlAddrLn);

            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L30_42);
            writeHtmlFixed(HTML_L31);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L22_35);

            htmlBsicLn = basicDetailOf("<p>Account ID         : ", stAcctId);
            writeHtml(htmlBsicLn);
            htmlBsicLn = basicDetailOf("<p>Current Balance    : ", stCurrBal);
            writeHtml(htmlBsicLn);
            htmlBsicLn = basicDetailOf("<p>FICO Score         : ", stFicoScore);
            writeHtml(htmlBsicLn);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L30_42);
            writeHtmlFixed(HTML_L43);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
            writeHtmlFixed(HTML_LTRS);
            writeHtmlFixed(HTML_L47);
            writeHtmlFixed(HTML_L48);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_L50);
            writeHtmlFixed(HTML_L51);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_L53);
            writeHtmlFixed(HTML_L54);
            writeHtmlFixed(HTML_LTDE);
            writeHtmlFixed(HTML_LTRE);
        }

        /**
         * MOVE SPACES TO HTML-ADDR-LN, then STRING '<p>' DELIMITED BY '*' field DELIMITED BY '  ' '  ' DELIMITED BY SIZE
         * '</p>' DELIMITED BY '*' INTO HTML-ADDR-LN ({@code :569-591}, three times with ST-ADD1, ST-ADD2, ST-ADD3).
         */
        private static String paragraphOf(String field, String htmlAddrLn) {
            return StringStatement.string()
                    .delimitedBy("*", "<p>")
                    .delimitedBy("  ", field)
                    .delimitedBySize("  ")
                    .delimitedBy("*", "</p>")
                    .into(Text.spaces(htmlAddrLn.length()));
        }

        /**
         * MOVE SPACES TO HTML-BSIC-LN, then STRING literal DELIMITED BY '*' field DELIMITED BY '*' '</p>' DELIMITED BY
         * '*' INTO HTML-BSIC-LN ({@code :613-632}).
         */
        private static String basicDetailOf(String literal, String field) {
            return StringStatement.string()
                    .delimitedBy("*", literal)
                    .delimitedBy("*", field)
                    .delimitedBy("*", "</p>")
                    .into(Text.spaces(HTML_REC_LENGTH));
        }

        // ------------------------------------------------------------ 6000-WRITE-TRANS, CBSTM03A.CBL:675-723
        private void writeTrans6000() {
            stTranid = trnx(TRNX_ID, 16);                                       // MOVE TRNX-ID TO ST-TRANID
            stTrandt = Text.move(trnx(TRNX_DESC, 100), 49);                     // MOVE TRNX-DESC X(100) TO ST-TRANDT X(49)
            stTranamt = NumericEdit.format(trnxAmt(), ST_AMOUNT_PICTURE);       // MOVE TRNX-AMT TO ST-TRANAMT
            writeStmt(stTranid + " " + stTrandt + "$" + stTranamt);             // ST-LINE14

            writeHtmlFixed(HTML_LTRS);

            writeHtmlFixed(HTML_L58);
            htmlTranLn = basicDetailOf("<p>", stTranid);
            writeHtml(htmlTranLn);
            writeHtmlFixed(HTML_LTDE);

            writeHtmlFixed(HTML_L61);
            htmlTranLn = basicDetailOf("<p>", stTrandt);
            writeHtml(htmlTranLn);
            writeHtmlFixed(HTML_LTDE);

            writeHtmlFixed(HTML_L64);
            htmlTranLn = basicDetailOf("<p>", stTranamt);
            writeHtml(htmlTranLn);
            writeHtmlFixed(HTML_LTDE);

            writeHtmlFixed(HTML_LTRE);
        }

        // ------------------------------------------------------------ 8100-TRNXFILE-OPEN, CBSTM03A.CBL:730-762
        private void trnxfileOpen8100() {
            wsM03bDd = "TRNXFILE";
            wsM03bOper = "O";
            wsM03bRc = "00";
            callCbstm03b();
            if (!(wsM03bRc.equals("00") || wsM03bRc.equals("04"))) {
                step.log().line("ERROR OPENING TRNXFILE");
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }

            wsM03bOper = "R";                                          // SET M03B-READ TO TRUE; WS-M03B-RC is not reset
            wsM03bFldt = Text.spaces(WS_M03B_FLDT_LENGTH);
            callCbstm03b();
            if (!(wsM03bRc.equals("00") || wsM03bRc.equals("04"))) {
                step.log().line("ERROR READING TRNXFILE");
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }

            trnxRecord = Text.move(wsM03bFldt, TRNX_RECORD_LENGTH);    // MOVE WS-M03B-FLDT TO TRNX-RECORD
            wsSaveCard = trnx(TRNX_CARD_NUM, 16);                      // MOVE TRNX-CARD-NUM TO WS-SAVE-CARD
            crCnt = 1;
            trCnt = 0;
            wsFlDd = "READTRNX";                                       // GO TO 0000-START
        }

        // ------------------------------------------------------------ 8200-XREFFILE-OPEN, CBSTM03A.CBL:765-781
        private void xreffileOpen8200() {
            openFile("XREFFILE");
            wsFlDd = "CUSTFILE";
        }

        // ------------------------------------------------------------ 8300-CUSTFILE-OPEN, CBSTM03A.CBL:783-799
        private void custfileOpen8300() {
            openFile("CUSTFILE");
            wsFlDd = "ACCTFILE";
        }

        // ------------------------------------------------------------ 8400-ACCTFILE-OPEN, CBSTM03A.CBL:801-816
        private void acctfileOpen8400() {
            openFile("ACCTFILE");
        }

        /** The body of 8200, 8300 and 8400, identical but for the DD name. */
        private void openFile(String dd) {
            wsM03bDd = dd;
            wsM03bOper = "O";
            wsM03bRc = "00";
            callCbstm03b();
            if (!(wsM03bRc.equals("00") || wsM03bRc.equals("04"))) {
                step.log().line("ERROR OPENING " + dd);
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }
        }

        // ------------------------------------------------------------ 8500-READTRNX-READ, CBSTM03A.CBL:818-853
        private void readtrnxRead8500() {
            while (true) {
                if (wsSaveCard.equals(trnx(TRNX_CARD_NUM, 16))) {
                    trCnt++;                                           // ADD 1 TO TR-CNT
                } else {
                    setWsTrct(crCnt, trCnt);                           // MOVE TR-CNT TO WS-TRCT (CR-CNT)
                    crCnt++;
                    trCnt = 1;
                }
                setWsCardNum(crCnt, trnx(TRNX_CARD_NUM, 16));
                setWsTranNum(crCnt, trCnt, trnx(TRNX_ID, 16));
                setWsTranRest(crCnt, trCnt, trnx(TRNX_REST, WS_TRAN_REST_LENGTH));
                wsSaveCard = trnx(TRNX_CARD_NUM, 16);

                wsM03bDd = "TRNXFILE";
                wsM03bOper = "R";
                wsM03bFldt = Text.spaces(WS_M03B_FLDT_LENGTH);
                callCbstm03b();
                if (wsM03bRc.equals("00")) {
                    trnxRecord = Text.move(wsM03bFldt, TRNX_RECORD_LENGTH);
                    continue;                                          // GO TO 8500-READTRNX-READ
                }
                if (wsM03bRc.equals("10")) {
                    break;                                             // GO TO 8599-EXIT
                }
                step.log().line("ERROR READING TRNXFILE");
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }
            // 8599-EXIT
            setWsTrct(crCnt, trCnt);
            wsFlDd = "XREFFILE";                                       // GO TO 0000-START
        }

        // ------------------------------------------------------------ 9100 to 9400, CBSTM03A.CBL:856-919
        private void trnxfileClose9100() {
            closeFile("TRNXFILE");
        }

        private void xreffileClose9200() {
            closeFile("XREFFILE");
        }

        private void custfileClose9300() {
            closeFile("CUSTFILE");
        }

        private void acctfileClose9400() {
            closeFile("ACCTFILE");
        }

        /** The body of 9100 to 9400, identical but for the DD name. */
        private void closeFile(String dd) {
            wsM03bDd = dd;
            wsM03bOper = "C";                                          // SET M03B-CLOSE TO TRUE
            wsM03bRc = "00";
            callCbstm03b();
            if (!(wsM03bRc.equals("00") || wsM03bRc.equals("04"))) {
                step.log().line("ERROR CLOSING " + dd);
                step.log().line("RETURN CODE: " + wsM03bRc);
                throw abendProgram9999();
            }
        }

        /**
         * 9999-ABEND-PROGRAM, CBSTM03A.CBL:921-923: DISPLAY 'ABENDING PROGRAM', then CALL 'CEE3ABD' with no USING (not
         * the paragraph of {@link org.carddemo.sharedcore.batch.BatchParagraphs}, which passes 999 and 0). The source
         * passes no abend code and no timing: the platform is called with 0 and 0 (see the decisions of the pull
         * request). The caller writes {@code throw abendProgram9999();}.
         */
        private Abend abendProgram9999() {
            step.log().line("ABENDING PROGRAM");
            return step.platform().abend(0, 0);
        }

        // ------------------------------------------------------------ CALL 'CBSTM03B' USING WS-M03B-AREA

        /**
         * One CALL of the subroutine, announced to the test hook of the step as CALL CBSTM03B before it takes effect
         * (decision PC1). A forced answer is the return code the subroutine gives back in WS-M03B-RC: of class 0
         * ({@link FileStatus#successful}, decision BF2) the call is performed and the forced code replaces what it
         * returned; any other code, the call is not performed and WS-M03B-RC is that code, the rest of the area as the
         * program left it. The area is passed by reference: what the subroutine changes in LK-M03B-AREA is changed in
         * WS-M03B-AREA.
         */
        private void callCbstm03b() {
            Optional<Responses.Forced> forced = step.responses().at("CALL", "CBSTM03B");
            if (forced.isPresent()) {
                String rc = FileStatus.of(forced.get());
                if (FileStatus.successful(rc)) {
                    performCall();
                }
                wsM03bRc = rc;
                return;
            }
            performCall();
        }

        private void performCall() {
            Map<String, String> area = new LinkedHashMap<>();
            area.put(LK_M03B_DD, wsM03bDd);
            area.put(LK_M03B_OPER, wsM03bOper);
            area.put(LK_M03B_RC, wsM03bRc);
            area.put(LK_M03B_KEY, wsM03bKey);
            area.put(LK_M03B_KEY_LN, wsM03bKeyLn);
            area.put(LK_M03B_FLDT, wsM03bFldt);
            Task task = new Task(step.program(), Optional.of(area), new Task.Called(), step.clock(), step.database(),
                    FileBarrier.ALWAYS_OPEN, null, step.responses(), Map.of());
            Map<String, String> back = cbstm03b.handle(task).commarea();
            wsM03bDd = back.getOrDefault(LK_M03B_DD, wsM03bDd);
            wsM03bOper = back.getOrDefault(LK_M03B_OPER, wsM03bOper);
            wsM03bRc = back.getOrDefault(LK_M03B_RC, wsM03bRc);
            wsM03bKey = back.getOrDefault(LK_M03B_KEY, wsM03bKey);
            wsM03bKeyLn = back.getOrDefault(LK_M03B_KEY_LN, wsM03bKeyLn);
            wsM03bFldt = back.getOrDefault(LK_M03B_FLDT, wsM03bFldt);
        }

        // ------------------------------------------------------------ the two output files

        private void writeStmt(String line) {
            noFileStatus(stmtFile.write(CodePage.CP037.encode(Text.move(line, STMT_REC_LENGTH))));
        }

        /** SET HTML-xxx TO TRUE, then WRITE FD-HTMLFILE-REC FROM HTML-FIXED-LN: the literal padded to X(100). */
        private void writeHtmlFixed(String literal) {
            writeHtml(literal);
        }

        private void writeHtml(String line) {
            noFileStatus(htmlFile.write(CodePage.CP037.encode(Text.move(line, HTML_REC_LENGTH))));
        }

        /**
         * STMT-FILE and HTML-FILE have no FILE STATUS clause and the program no USE declarative (CBSTM03A.CBL:39-40): a
         * statement that fails ends the run unit there, as Language Environment does on z/OS (message IGZ0035S for an
         * OPEN, user abend 4038). Nothing of the program runs after it.
         */
        private void noFileStatus(String status) {
            if (!FileStatus.successful(status)) {
                throw step.platform().abend(4038, 0);
            }
        }

        // ------------------------------------------------------------ fields of the records and the table

        private String trnx(int offset, int length) {
            return trnxRecord.substring(offset, offset + length);
        }

        /** TRNX-AMT S9(09)V99 (COSTM01.CPY:29), zoned with the sign in the last character. */
        private BigDecimal trnxAmt() {
            return CODEC.decode(TRNX_AMT_TYPE, CodePage.CP037.encode(trnx(TRNX_AMT, TRNX_AMT_LENGTH))).orThrow();
        }

        private String xrefCardNum() {
            return cardXrefRecord.substring(XREF_CARD_NUM, XREF_CARD_NUM + 16);
        }

        private String xrefCustId() {
            return cardXrefRecord.substring(XREF_CUST_ID, XREF_CUST_ID + XREF_CUST_ID_LENGTH);
        }

        private String xrefAcctId() {
            return cardXrefRecord.substring(XREF_ACCT_ID, XREF_ACCT_ID + XREF_ACCT_ID_LENGTH);
        }

        private String customer(int offset, int length) {
            return customerRecord.substring(offset, offset + length);
        }

        private String acctId() {
            return accountRecord.substring(ACCT_ID, ACCT_ID + ACCT_ID_LENGTH);
        }

        /** ACCT-CURR-BAL S9(10)V99 (CVACT01Y.cpy:7), zoned with the sign in the last character. */
        private BigDecimal acctCurrBal() {
            return CODEC.decode(ACCT_CURR_BAL_TYPE,
                    CodePage.CP037.encode(accountRecord.substring(ACCT_CURR_BAL, ACCT_CURR_BAL + ACCT_CURR_BAL_LENGTH))).orThrow();
        }

        /**
         * The offset of an item of WS-TRNX-TABLE, computed as COBOL addresses it: (card - 1) times the 3356 characters
         * of WS-CARD-TBL, plus the offset of the item in its card. The source checks no subscript: an 11th transaction
         * of a card lands in the area of the next card, as on the platform (no SSRANGE). A subscript that leaves the
         * table altogether reaches storage the program does not own, which no platform defines: refused.
         */
        private static int tableOffset(int card, int offsetInCard, int length) {
            int at = (card - 1) * WS_CARD_TBL_LENGTH + offsetInCard;
            if (card < 1 || offsetInCard < 0 || at < 0 || at + length > WS_TRNX_TABLE_LENGTH) {
                throw new IllegalStateException("CBSTM03A: WS-TRNX-TABLE (" + CARDS + " cards of " + TRANS_PER_CARD
                        + " transactions) addressed outside its storage: card " + card + ", offset " + offsetInCard);
            }
            return at;
        }

        private static int tranOffset(int tran) {
            return WS_CARD_NUM_LENGTH + (tran - 1) * WS_TRAN_TBL_LENGTH;
        }

        private String wsCardNum(int card) {
            return new String(wsTrnxTable, tableOffset(card, 0, WS_CARD_NUM_LENGTH), WS_CARD_NUM_LENGTH);
        }

        private String wsTranNum(int card, int tran) {
            return new String(wsTrnxTable, tableOffset(card, tranOffset(tran), WS_TRAN_NUM_LENGTH), WS_TRAN_NUM_LENGTH);
        }

        private String wsTranRest(int card, int tran) {
            return new String(wsTrnxTable, tableOffset(card, tranOffset(tran) + WS_TRAN_NUM_LENGTH, WS_TRAN_REST_LENGTH),
                    WS_TRAN_REST_LENGTH);
        }

        private void setWsCardNum(int card, String value) {
            put(tableOffset(card, 0, WS_CARD_NUM_LENGTH), value, WS_CARD_NUM_LENGTH);
        }

        private void setWsTranNum(int card, int tran, String value) {
            put(tableOffset(card, tranOffset(tran), WS_TRAN_NUM_LENGTH), value, WS_TRAN_NUM_LENGTH);
        }

        private void setWsTranRest(int card, int tran, String value) {
            put(tableOffset(card, tranOffset(tran) + WS_TRAN_NUM_LENGTH, WS_TRAN_REST_LENGTH), value, WS_TRAN_REST_LENGTH);
        }

        private void put(int at, String value, int length) {
            Text.move(value, length).getChars(0, length, wsTrnxTable, at);
        }

        /** WS-TRCT (card), PIC S9(4) COMP, CBSTM03A.CBL:231-233: subscripts outside the 51 entries refused, as above. */
        private int wsTrct(int card) {
            return wsTrct[trctIndex(card)];
        }

        private void setWsTrct(int card, int value) {
            wsTrct[trctIndex(card)] = value;
        }

        private static int trctIndex(int card) {
            if (card < 1 || card > CARDS) {
                throw new IllegalStateException("CBSTM03A: WS-TRCT addressed outside its " + CARDS + " entries: " + card);
            }
            return card - 1;
        }
    }
}
