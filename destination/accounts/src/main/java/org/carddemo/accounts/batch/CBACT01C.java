package org.carddemo.accounts.batch;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.BatchParagraphs;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.table.TableLayout.WithFiller;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;

/**
 * CBACT01C, "Read the account file and write into files" ({@code legacy/app/cbl/CBACT01C.cbl}): reads the account
 * master ACCTFILE in key order from the first record (ACCESS SEQUENTIAL, no START, {@code CBACT01C.cbl:29-33}) and, for
 * every account, DISPLAYs its fields one per line, writes one record to each of three sequential files and DISPLAYs the
 * whole ACCOUNT-RECORD:
 *
 * <ul>
 *   <li>OUTFILE, OUT-ACCT-REC of 107 bytes ({@code :57-69}): the account with the reissue date reformatted by the
 *       assembler routine COBDATFT (YYYY-MM-DD to YYYYMMDD, {@link COBDATFT}), and the current cycle debit as COMP-3,
 *       set to 2525.00 when the account's is zero and otherwise <b>left as the record area held it</b> (no MOVE,
 *       {@code :236-238});</li>
 *   <li>ARRYFILE, ARR-ARRAY-REC of 110 bytes ({@code :72-78}): the account id and five (balance, debit) pairs, of
 *       which the first three are set with constants and the account's balance and the last two keep what INITIALIZE
 *       gave them ({@code :253-261});</li>
 *   <li>VBRCFILE, variable-length records of 10 to 80 bytes ({@code :80-85}): two records per account, VBRC-REC1 (12
 *       bytes) and VBRC-REC2 (39 bytes) ({@code :287-315}), written with their RDW (decision P5).</li>
 * </ul>
 *
 * Only ACCTFILE is closed: the program has no CLOSE for the three output files ({@code :388-404}); they are not closed
 * here either (see {@link Run#procedure}). An OPEN, READ, WRITE or CLOSE that does not answer as expected displays
 * the FILE STATUS and calls CEE3ABD with code 999. Started by job READACCT, step STEP05.
 *
 * <p>Paragraph names are the COBOL ones. ACCTFILE is an {@link IndexedFile} of the shared core on the account master
 * of this context ({@link AccountFiles#acctData}), the three outputs are {@link SequentialFile}s; each answers the two
 * characters the program tests and announces each statement to {@link JobStep#responses()}. The records written are
 * built from their layouts ({@link RecordLayout}, decision D2: the FD records). 9910-DISPLAY-IO-STATUS and
 * 9999-ABEND-PROGRAM are those of {@link BatchParagraphs}.
 */
public final class CBACT01C implements BatchProgram {

    private static final String ACCTFILE = "ACCTFILE";   // decision A7: the batch name of the account master
    private static final String OUTFILE = "OUTFILE";
    private static final String ARRYFILE = "ARRYFILE";
    private static final String VBRCFILE = "VBRCFILE";

    /** ACCOUNT-RECORD of CVACT01Y ({@code legacy/app/cpy/CVACT01Y.cpy:4-17}), 300 bytes. */
    private static final RecordLayout ACCOUNT_RECORD = RecordLayout.of("CVACT01Y:ACCOUNT-RECORD");
    /** OUT-ACCT-REC, the FD record of OUT-FILE ({@code CBACT01C.cbl:57-69}), 107 bytes. */
    private static final RecordLayout OUT_ACCT_REC = RecordLayout.of("CBACT01C:OUT-ACCT-REC");
    /** ARR-ARRAY-REC, the FD record of ARRY-FILE ({@code CBACT01C.cbl:72-78}), 110 bytes. */
    private static final RecordLayout ARR_ARRAY_REC = RecordLayout.of("CBACT01C:ARR-ARRAY-REC");
    /** VBRC-REC1 of WORKING-STORAGE ({@code CBACT01C.cbl:121-123}), 12 bytes. */
    private static final RecordLayout VBRC_REC1 = RecordLayout.of("CBACT01C:VBRC-REC1");
    /** VBRC-REC2 of WORKING-STORAGE ({@code CBACT01C.cbl:124-128}), 39 bytes. */
    private static final RecordLayout VBRC_REC2 = RecordLayout.of("CBACT01C:VBRC-REC2");

    /** VBR-REC PIC X(80), the FD record of VBRC-FILE ({@code CBACT01C.cbl:85}). */
    private static final int VBR_REC_LENGTH = 80;

    private static final BigDecimal ZERO = BigDecimal.ZERO;   // before INITIALIZED_ARR_ARRAY_REC, which uses it

    /** INITIALIZE ARR-ARRAY-REC ({@code CBACT01C.cbl:169}): the image it leaves, see {@link #initializedArrArrayRec}. */
    private static final byte[] INITIALIZED_ARR_ARRAY_REC = initializedArrArrayRec();

    @Override
    public String name() {
        return "CBACT01C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The FILE SECTION and WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final IndexedFile<Long, WithFiller<Account>> acctfileFile;   // ACCTFILE-FILE (SELECT, CBACT01C.cbl:29-33)
        private final SequentialFile outFile;                    // OUT-FILE (CBACT01C.cbl:35-38)
        private final SequentialFile arryFile;                   // ARRY-FILE (CBACT01C.cbl:40-43)
        private final SequentialFile vbrcFile;                   // VBRC-FILE (CBACT01C.cbl:45-48)

        // FILE SECTION record areas. Working storage and record areas without a VALUE clause hold LOW-VALUES until
        // written, the model of the translations (Text.lowValues); see the decisions in the pull request.
        private byte[] outAcctRec = new byte[OUT_ACCT_REC.length()];       // OUT-ACCT-REC
        private byte[] arrArrayRec = new byte[ARR_ARRAY_REC.length()];     // ARR-ARRAY-REC
        private final byte[] vbrRec = new byte[VBR_REC_LENGTH];            // VBR-REC X(80)

        // WORKING-STORAGE (CBACT01C.cbl:89-137)
        private Account accountRecord;                 // ACCOUNT-RECORD (CVACT01Y), filled by READ ... INTO
        private byte[] accountFiller;                  // its FILLER X(178) (CVACT01Y.cpy:17), as the record read holds it
        private final char[] codatecnRec = Text.lowValues(COBDATFT.LENGTH).toCharArray();   // CODATECN-REC (CODATECN)
        private String acctfileStatus = "  ";          // ACCTFILE-STATUS X(2)
        private String outfileStatus = "  ";           // OUTFILE-STATUS X(2)
        private String arryfileStatus = "  ";          // ARRYFILE-STATUS X(2)
        private String vbrcfileStatus = "  ";          // VBRCFILE-STATUS X(2)
        private String ioStatus = "  ";                // IO-STATUS X(2)
        private int applResult;                        // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";                // END-OF-FILE X(01) VALUE 'N'
        private int wsRecdLen;                         // WS-RECD-LEN 9(04)
        private byte[] vbrcRec1 = new byte[VBRC_REC1.length()];   // VBRC-REC1
        private byte[] vbrcRec2 = new byte[VBRC_REC2.length()];   // VBRC-REC2
        private String wsAcctReissueDate = Text.lowValues(10);    // WS-ACCT-REISSUE-DATE, REDEFINED by WS-REISSUE-DATE X(10)

        Run(JobStep step) {
            this.step = step;
            this.acctfileFile = IndexedFile.of(step, AccountFiles.acctDataWithFiller(step.database(), ACCTFILE),
                    AccessMode.SEQUENTIAL, a -> a.record().accountId());
            this.outFile = SequentialFile.fixed(step, OUTFILE, OUT_ACCT_REC.length());
            this.arryFile = SequentialFile.fixed(step, ARRYFILE, ARR_ARRAY_REC.length());
            this.vbrcFile = SequentialFile.variable(step, VBRCFILE, 10, VBR_REC_LENGTH);   // FROM 10 TO 80 (CBACT01C.cbl:83)
        }

        private boolean applAok() {                    // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                    // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /**
         * PROCEDURE DIVISION, {@code CBACT01C.cbl:140-160}. OUT-FILE, ARRY-FILE and VBRC-FILE are never closed by the
         * program: the reference runtime closes them implicitly at the end of the run unit ({@code result.json} of
         * the case readacct-step05, "implicit CLOSE"); every record is on its file once written
         * ({@link SequentialFile#write}), so nothing depends on that close, and no CLOSE is issued here that the
         * source does not issue.
         */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBACT01C");
            acctfileOpen0000();
            outfileOpen2000();
            arrfileOpen3000();
            vbrfileOpen4000();

            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    acctfileGetNext1000();
                    if (endOfFile.equals("N")) {
                        display(accountRecord(accountRecord, accountFiller));   // DISPLAY ACCOUNT-RECORD (CBACT01C.cbl:151)
                    }
                }
            }

            acctfileClose9000();

            display("END OF EXECUTION OF PROGRAM CBACT01C");

            return 0;                                  // GOBACK; RETURN-CODE is never set
        }

        /** 1000-ACCTFILE-GET-NEXT, {@code CBACT01C.cbl:165-198}. */
        private void acctfileGetNext1000() {
            acctfileStatus = acctfileFile.read();      // READ ACCTFILE-FILE INTO ACCOUNT-RECORD
            acctfileFile.recordRead().ifPresent(a -> {
                accountRecord = a.record();
                accountFiller = a.filler();
            });
            if (acctfileStatus.equals("00")) {
                applResult = 0;
                arrArrayRec = INITIALIZED_ARR_ARRAY_REC.clone();   // INITIALIZE ARR-ARRAY-REC
                displayAcctRecord1100();
                populAcctRecord1300();
                writeAcctRecord1350();
                populArrayRecord1400();
                writeArryRecord1450();
                vbrcRec1 = VBRC_REC1.bytes(Map.of("VB1-ACCT-ID", 0L, "VB1-ACCT-ACTIVE-STATUS", " "));   // INITIALIZE VBRC-REC1
                populVbrcRecord1500();
                writeVb1Record1550();
                writeVb2Record1575();
            } else {
                if (acctfileStatus.equals("10")) {
                    applResult = 16;
                } else {
                    applResult = 12;
                }
            }
            if (applAok()) {
                // CONTINUE
            } else {
                if (applEof()) {
                    endOfFile = "Y";
                } else {
                    display("ERROR READING ACCOUNT FILE");
                    ioStatus = acctfileStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /** 1100-DISPLAY-ACCT-RECORD, {@code CBACT01C.cbl:200-213}. */
        private void displayAcctRecord1100() {
            Account a = accountRecord;
            display(Display.line("ACCT-ID                 :", Display.numeric(a.accountId(), "9(11)", Usage.DISPLAY)));
            display("ACCT-ACTIVE-STATUS      :" + Text.move(a.activeStatus(), 1));
            display(Display.line("ACCT-CURR-BAL           :", amount(a.currentBalance())));
            display(Display.line("ACCT-CREDIT-LIMIT       :", amount(a.creditLimit())));
            display(Display.line("ACCT-CASH-CREDIT-LIMIT  :", amount(a.cashCreditLimit())));
            display("ACCT-OPEN-DATE          :" + Text.move(a.openDate(), 10));
            display("ACCT-EXPIRAION-DATE     :" + Text.move(a.expirationDate(), 10));
            display("ACCT-REISSUE-DATE       :" + Text.move(a.reissueDate(), 10));
            display(Display.line("ACCT-CURR-CYC-CREDIT    :", amount(a.currentCycleCredit())));
            display(Display.line("ACCT-CURR-CYC-DEBIT     :", amount(a.currentCycleDebit())));
            display("ACCT-GROUP-ID           :" + Text.move(a.groupId(), 10));
            display("-------------------------------------------------");
        }

        /** 1300-POPUL-ACCT-RECORD, {@code CBACT01C.cbl:215-240}. */
        private void populAcctRecord1300() {
            Account a = accountRecord;
            Map<String, Object> out = new HashMap<>();
            out.put("OUT-ACCT-ID", a.accountId());
            out.put("OUT-ACCT-ACTIVE-STATUS", a.activeStatus());
            out.put("OUT-ACCT-CURR-BAL", a.currentBalance());
            out.put("OUT-ACCT-CREDIT-LIMIT", a.creditLimit());
            out.put("OUT-ACCT-CASH-CREDIT-LIMIT", a.cashCreditLimit());
            out.put("OUT-ACCT-OPEN-DATE", a.openDate());
            out.put("OUT-ACCT-EXPIRAION-DATE", a.expirationDate());
            // MOVE ACCT-REISSUE-DATE TO CODATECN-INP-DATE WS-REISSUE-DATE
            Text.move(a.reissueDate(), 20).getChars(0, 20, codatecnRec, 1);
            wsAcctReissueDate = Text.move(a.reissueDate(), 10);
            codatecnRec[0] = '2';                      // MOVE '2' TO CODATECN-TYPE
            codatecnRec[21] = '2';                     // MOVE '2' TO CODATECN-OUTTYPE

            COBDATFT.call(codatecnRec);                // CALL 'COBDATFT' USING CODATECN-REC

            // MOVE CODATECN-0UT-DATE (X(20), at 22) TO OUT-ACCT-REISSUE-DATE (X(10)): its first 10 characters
            out.put("OUT-ACCT-REISSUE-DATE", new String(codatecnRec, 22, 10));

            out.put("OUT-ACCT-CURR-CYC-CREDIT", a.currentCycleCredit());
            if (a.currentCycleDebit().compareTo(ZERO) == 0) {
                out.put("OUT-ACCT-CURR-CYC-DEBIT", new BigDecimal("2525.00"));
            }                                          // otherwise OUT-ACCT-CURR-CYC-DEBIT keeps what the record area held
            out.put("OUT-ACCT-GROUP-ID", a.groupId());
            outAcctRec = OUT_ACCT_REC.bytes(outAcctRec, out);
        }

        /** 1350-WRITE-ACCT-RECORD, {@code CBACT01C.cbl:242-251}. */
        private void writeAcctRecord1350() {
            outfileStatus = outFile.write(outAcctRec); // WRITE OUT-ACCT-REC
            if (!outfileStatus.equals("00") && !outfileStatus.equals("10")) {
                display("ACCOUNT FILE WRITE STATUS IS:" + outfileStatus);
                ioStatus = outfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1400-POPUL-ARRAY-RECORD, {@code CBACT01C.cbl:253-261}. */
        private void populArrayRecord1400() {
            Account a = accountRecord;
            Map<String, Object> arr = new HashMap<>();
            arr.put("ARR-ACCT-ID", a.accountId());
            arr.put("ARR-ACCT-CURR-BAL-1", a.currentBalance());
            arr.put("ARR-ACCT-CURR-CYC-DEBIT-1", new BigDecimal("1005.00"));
            arr.put("ARR-ACCT-CURR-BAL-2", a.currentBalance());
            arr.put("ARR-ACCT-CURR-CYC-DEBIT-2", new BigDecimal("1525.00"));
            arr.put("ARR-ACCT-CURR-BAL-3", new BigDecimal("-1025.00"));
            arr.put("ARR-ACCT-CURR-CYC-DEBIT-3", new BigDecimal("-2500.00"));
            arrArrayRec = ARR_ARRAY_REC.bytes(arrArrayRec, arr);
        }

        /** 1450-WRITE-ARRY-RECORD, {@code CBACT01C.cbl:263-274}. */
        private void writeArryRecord1450() {
            arryfileStatus = arryFile.write(arrArrayRec);   // WRITE ARR-ARRAY-REC
            if (!arryfileStatus.equals("00") && !arryfileStatus.equals("10")) {
                display("ACCOUNT FILE WRITE STATUS IS:" + arryfileStatus);
                ioStatus = arryfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1500-POPUL-VBRC-RECORD, {@code CBACT01C.cbl:276-285}. */
        private void populVbrcRecord1500() {
            Account a = accountRecord;
            vbrcRec1 = VBRC_REC1.bytes(vbrcRec1, Map.of(
                    "VB1-ACCT-ID", a.accountId(),
                    "VB1-ACCT-ACTIVE-STATUS", a.activeStatus()));
            vbrcRec2 = VBRC_REC2.bytes(vbrcRec2, Map.of(
                    "VB2-ACCT-ID", a.accountId(),
                    "VB2-ACCT-CURR-BAL", a.currentBalance(),
                    "VB2-ACCT-CREDIT-LIMIT", a.creditLimit(),
                    "VB2-ACCT-REISSUE-YYYY", wsAcctReissueDate.substring(0, 4)));   // WS-ACCT-REISSUE-YYYY X(04)
            display("VBRC-REC1:" + CodePage.CP037.decode(vbrcRec1));
            display("VBRC-REC2:" + CodePage.CP037.decode(vbrcRec2));
        }

        /** 1550-WRITE-VB1-RECORD, {@code CBACT01C.cbl:287-300}. */
        private void writeVb1Record1550() {
            wsRecdLen = 12;
            System.arraycopy(vbrcRec1, 0, vbrRec, 0, wsRecdLen);   // MOVE VBRC-REC1 TO VBR-REC(1:WS-RECD-LEN)
            vbrcfileStatus = vbrcFile.write(Arrays.copyOf(vbrRec, wsRecdLen));   // WRITE VBR-REC, WS-RECD-LEN bytes
            if (!vbrcfileStatus.equals("00") && !vbrcfileStatus.equals("10")) {
                display("ACCOUNT FILE WRITE STATUS IS:" + vbrcfileStatus);
                ioStatus = vbrcfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1575-WRITE-VB2-RECORD, {@code CBACT01C.cbl:302-315}. */
        private void writeVb2Record1575() {
            wsRecdLen = 39;
            System.arraycopy(vbrcRec2, 0, vbrRec, 0, wsRecdLen);   // MOVE VBRC-REC2 TO VBR-REC(1:WS-RECD-LEN)
            vbrcfileStatus = vbrcFile.write(Arrays.copyOf(vbrRec, wsRecdLen));   // WRITE VBR-REC, WS-RECD-LEN bytes
            if (!vbrcfileStatus.equals("00") && !vbrcfileStatus.equals("10")) {
                display("ACCOUNT FILE WRITE STATUS IS:" + vbrcfileStatus);
                ioStatus = vbrcfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 0000-ACCTFILE-OPEN, {@code CBACT01C.cbl:317-333}. */
        private void acctfileOpen0000() {
            applResult = 8;
            acctfileStatus = acctfileFile.open(OpenMode.INPUT);   // OPEN INPUT ACCTFILE-FILE
            if (acctfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING ACCTFILE");
                ioStatus = acctfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 2000-OUTFILE-OPEN, {@code CBACT01C.cbl:334-350}. */
        private void outfileOpen2000() {
            applResult = 8;
            outfileStatus = outFile.open(OpenMode.OUTPUT);   // OPEN OUTPUT OUT-FILE
            if (outfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING OUTFILE" + outfileStatus);
                ioStatus = outfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 3000-ARRFILE-OPEN, {@code CBACT01C.cbl:352-368}. */
        private void arrfileOpen3000() {
            applResult = 8;
            arryfileStatus = arryFile.open(OpenMode.OUTPUT);   // OPEN OUTPUT ARRY-FILE
            if (arryfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING ARRAYFILE" + arryfileStatus);
                ioStatus = arryfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 4000-VBRFILE-OPEN, {@code CBACT01C.cbl:370-386}. */
        private void vbrfileOpen4000() {
            applResult = 8;
            vbrcfileStatus = vbrcFile.open(OpenMode.OUTPUT);   // OPEN OUTPUT VBRC-FILE
            if (vbrcfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING VBRC FILE" + vbrcfileStatus);
                ioStatus = vbrcfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9000-ACCTFILE-CLOSE, {@code CBACT01C.cbl:388-404}. */
        private void acctfileClose9000() {
            applResult = 8;                            // ADD 8 TO ZERO GIVING APPL-RESULT
            acctfileStatus = acctfileFile.close();     // CLOSE ACCTFILE-FILE
            if (acctfileStatus.equals("00")) {
                applResult = applResult - applResult;  // SUBTRACT APPL-RESULT FROM APPL-RESULT
            } else {
                applResult = 12;                       // ADD 12 TO ZERO GIVING APPL-RESULT
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR CLOSING ACCOUNT FILE");
                ioStatus = acctfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9999-ABEND-PROGRAM, {@code CBACT01C.cbl:406-410}. */
        private void abendProgram9999() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** 9910-DISPLAY-IO-STATUS, {@code CBACT01C.cbl:413-426}. */
        private void displayIoStatus9910() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    /** An amount of ACCOUNT-RECORD, PIC S9(10)V99 USAGE DISPLAY, as DISPLAY shows it. */
    private static Display.Numeric amount(BigDecimal value) {
        return Display.numeric(value, "S9(10)V99", Usage.DISPLAY);
    }

    /**
     * ACCOUNT-RECORD as DISPLAY shows it, 300 characters ({@code legacy/app/cpy/CVACT01Y.cpy:4-17}): the fields of the
     * account in the layout of the copybook, numbers as their zoned digits (the sign as the overpunch of the last one),
     * and the FILLER X(178) ({@code CVACT01Y.cpy:17}) as the bytes the record holds there ({@code filler}, the column
     * {@code filler_bytes} of decision D16): DISPLAY of the group shows every byte of it, FILLER included.
     */
    static String accountRecord(Account a, byte[] filler) {
        return ACCOUNT_RECORD.characters(fields(a), filler);
    }

    /**
     * ACCOUNT-RECORD with the FILLER X(178) as spaces: {@link Account} does not carry it. Used by CBSTM03B, which
     * returns the record it read to CBSTM03A; not used by this program.
     */
    static String accountRecord(Account a) {
        return ACCOUNT_RECORD.characters(fields(a));
    }

    private static Map<String, Object> fields(Account a) {
        return Map.ofEntries(
                Map.entry("ACCT-ID", a.accountId()),
                Map.entry("ACCT-ACTIVE-STATUS", a.activeStatus()),
                Map.entry("ACCT-CURR-BAL", a.currentBalance()),
                Map.entry("ACCT-CREDIT-LIMIT", a.creditLimit()),
                Map.entry("ACCT-CASH-CREDIT-LIMIT", a.cashCreditLimit()),
                Map.entry("ACCT-OPEN-DATE", a.openDate()),
                Map.entry("ACCT-EXPIRAION-DATE", a.expirationDate()),
                Map.entry("ACCT-REISSUE-DATE", a.reissueDate()),
                Map.entry("ACCT-CURR-CYC-CREDIT", a.currentCycleCredit()),
                Map.entry("ACCT-CURR-CYC-DEBIT", a.currentCycleDebit()),
                Map.entry("ACCT-ADDR-ZIP", a.addressZip()),
                Map.entry("ACCT-GROUP-ID", a.groupId()));
    }

    /**
     * The image INITIALIZE ARR-ARRAY-REC leaves ({@code CBACT01C.cbl:169}): every numeric field zero, ARR-FILLER X(04)
     * spaces. The signed zoned balances ARR-ACCT-CURR-BAL PIC S9(10)V99 are twelve X'F0', the zone F in the last byte,
     * not the C a MOVE of zero writes: so the reference runtime wrote them, in the fourth and fifth pairs that nothing
     * else sets ({@code references/cases/CBACT01C/readacct-step05/outputs/ARRYFILE}, bytes 68-79 and 87-98 of every
     * record), while the COMP-3 debits are X'000000000000 0C'. Enterprise COBOL would write X'C0' there (not verified by
     * execution); a reader of the field gets zero either way.
     */
    static byte[] initializedArrArrayRec() {
        Map<String, Object> zero = new HashMap<>();
        zero.put("ARR-ACCT-ID", 0L);
        for (int i = 1; i <= 5; i++) {
            zero.put("ARR-ACCT-CURR-BAL-" + i, ZERO);
            zero.put("ARR-ACCT-CURR-CYC-DEBIT-" + i, ZERO);
        }
        zero.put("ARR-FILLER", Text.spaces(4));
        byte[] b = ARR_ARRAY_REC.bytes(zero);
        for (RecordLayout.Element e : ARR_ARRAY_REC.elements()) {
            if (e.name().startsWith("ARR-ACCT-CURR-BAL-")) {
                b[e.offset() + e.length() - 1] = (byte) 0xF0;   // the zone of the last digit: F, as INITIALIZE left it
            }
        }
        return b;
    }
}
