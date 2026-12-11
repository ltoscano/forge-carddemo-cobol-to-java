package org.carddemo.transactions.batch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.AccountBalancePostings;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.BatchParagraphs;
import org.carddemo.sharedcore.batch.FileStatus;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.transactions.data.DisGroupRecord;
import org.carddemo.transactions.data.TranCatBalRecord;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * CBACT04C, "a interest calculator program" ({@code legacy/app/cbl/CBACT04C.cbl}), step STEP15 of job INTCALC with
 * the PARM of the job (the date that starts every transaction id). It reads the transaction category balances TCATBALF
 * in key order and, for every balance, DISPLAYs the record, looks up the interest rate of the account's disclosure
 * group for the balance's type and category in DISCGRP (falling back to the group DEFAULT), and when the rate is not
 * zero computes the monthly interest, adds it to the account's total and writes an interest transaction to TRANSACT.
 * On a change of account it posts the total interest of the previous account to the account master (balance plus
 * interest, cycle credit and debit to zero), reads the new account in ACCTFILE and its first card in XREFFILE.
 *
 * <p>Oddities kept, as the source has them:
 * <ul>
 *   <li>{@code PERFORM 1050-UPDATE-ACCOUNT} in the ELSE of the main loop ({@code CBACT04C.cbl:219-220}) can never
 *       run: the loop is entered only while END-OF-FILE is 'N', and the inner IF fails after the READ that reached the
 *       end. So the account of the last group of balances is never rewritten (decision M28).</li>
 *   <li>0200-DISCGRP-OPEN shows 'ERROR OPENING DALY REJECTS FILE' ({@code :281}); 0100-XREFFILE-OPEN shows the status
 *       right after its message ({@code :263}).</li>
 *   <li>A READ of XREFFILE by its alternate key that finds more cards of the account answers 02, which is not '00':
 *       the program abends ({@code :400-412}). The shipped cross-reference has one card per account.</li>
 *   <li>1200-A-GET-DEFAULT-INT-RATE reads without INVALID KEY ({@code :444}): a missing DEFAULT group abends.</li>
 *   <li>1400-COMPUTE-FEES is empty ("To be implemented", {@code :518-520}).</li>
 *   <li>TRAN-RECORD has no VALUE: the 76 characters of TRAN-DESC after what the STRING writes, and FILLER, keep the
 *       initial bytes, X'00' on the runtime of the recordings.</li>
 * </ul>
 *
 * <p>Paragraph names are the COBOL ones. TCATBALF and DISCGRP, files of this context, are {@link IndexedFile}s over
 * {@link TransactionFiles}; TRANSACT (the SYSTRAN generation) a {@link SequentialFile}. XREFFILE (context cards) is
 * declared from its {@code api} ({@link IndexedFile#randomInput}, read by account id); ACCTFILE (context accounts) is
 * opened and read from its {@code api} the same way, and its REWRITE is {@link
 * AccountBalancePostings#postInterestAndCloseCycle} (decisions C3, F14). 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM
 * are those of {@link BatchParagraphs}.
 */
public final class CBACT04C implements BatchProgram {

    /** TRAN-CAT-BAL-RECORD of CVTRA01Y ({@code legacy/app/cpy/CVTRA01Y.cpy:4-10}), 50 bytes. */
    private static final RecordLayout TRAN_CAT_BAL_RECORD = RecordLayout.of("CVTRA01Y:TRAN-CAT-BAL-RECORD");
    /** TRAN-RECORD of CVTRA05Y ({@code legacy/app/cpy/CVTRA05Y.cpy:4-19}), 350 bytes. */
    private static final RecordLayout TRAN_RECORD = RecordLayout.of("CVTRA05Y:TRAN-RECORD");
    private static final RecordLayout.Element TRAN_ID = TRAN_RECORD.element("TRAN-ID");
    private static final RecordLayout.Element TRAN_DESC = TRAN_RECORD.element("TRAN-DESC");

    /** FD-TRANFILE-REC: FD-TRANS-ID X(16) and FD-ACCT-DATA X(334) ({@code CBACT04C.cbl:90-92}). */
    private static final int FD_TRANFILE_REC_LENGTH = 16 + 334;

    /** WS-MONTHLY-INT, WS-TOTAL-INT PIC S9(09)V99 ({@code CBACT04C.cbl:168-169}). */
    private static final FieldType WS_INT_TYPE = FieldType.of("S9(09)V99", Usage.DISPLAY);
    /** PARM-DATE X(10) ({@code CBACT04C.cbl:178}). */
    private static final int PARM_DATE_LENGTH = 10;
    /** The value 10 ** 6: WS-TRANID-SUFFIX PIC 9(06) keeps six digits ({@code CBACT04C.cbl:173}). */
    private static final int TRANID_SUFFIX_MODULUS = 1_000_000;

    @Override
    public String name() {
        return "CBACT04C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE and LINKAGE of one execution ({@code CBACT04C.cbl:94-178}). */
    private static final class Run {

        private final JobStep step;
        // FILE-CONTROL, CBACT04C.cbl:27-56
        private final IndexedFile<TranCatBalRecord.Key, TranCatBalRecord> tcatbalFile;   // TCATBAL-FILE, SEQUENTIAL
        private final IndexedFile<Long, CardCrossReference> xrefFile;     // XREF-FILE, RANDOM, read by FD-XREF-ACCT-ID
        private final IndexedFile<Long, Account> accountFile;             // ACCOUNT-FILE, RANDOM, I-O (see acctfileOpen0300)
        private final AccountBalancePostings accountPostings;             // the REWRITE of ACCOUNT-FILE (1050-UPDATE-ACCOUNT)
        private final IndexedFile<DisGroupRecord.Key, DisGroupRecord> discgrpFile;       // DISCGRP-FILE, RANDOM
        private final SequentialFile transactFile;                        // TRANSACT-FILE, SEQUENTIAL

        // TRAN-CAT-BAL-RECORD (CVTRA01Y), filled by READ TCATBAL-FILE INTO
        private long trancatAcctId;                // TRANCAT-ACCT-ID 9(11)
        private String trancatTypeCd = "  ";       // TRANCAT-TYPE-CD X(02)
        private int trancatCd;                     // TRANCAT-CD 9(04)
        private BigDecimal tranCatBal = BigDecimal.ZERO.setScale(2);   // TRAN-CAT-BAL S9(09)V99
        private String tranCatBalFiller = Text.spaces(TranCatBalRecord.FILLER_LENGTH);   // FILLER X(22)
        private String tcatbalfStatus = "  ";      // TCATBALF-STATUS X(2)
        // CARD-XREF-RECORD (CVACT03Y): only XREF-CARD-NUM is used
        private String xrefCardNum = Text.spaces(16);   // XREF-CARD-NUM X(16)
        private String xreffileStatus = "  ";      // XREFFILE-STATUS X(2)
        // DIS-GROUP-RECORD (CVTRA02Y): only DIS-INT-RATE is used
        private BigDecimal disIntRate = BigDecimal.ZERO.setScale(2);   // DIS-INT-RATE S9(04)V99
        private String discgrpStatus = "  ";       // DISCGRP-STATUS X(2)
        // ACCOUNT-RECORD (CVACT01Y): ACCT-ID and ACCT-GROUP-ID are used; the rewrite goes through the posting
        private long acctId;                       // ACCT-ID 9(11)
        private String acctGroupId = Text.spaces(10);   // ACCT-GROUP-ID X(10)
        private String acctfileStatus = "  ";      // ACCTFILE-STATUS X(2)
        // TRAN-RECORD (CVTRA05Y): its bytes, no VALUE: X'00' on the runtime of the recordings
        private byte[] tranRecord = new byte[TRAN_RECORD.length()];
        private String tranfileStatus = "  ";      // TRANFILE-STATUS X(2)
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private int applResult;                    // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";            // END-OF-FILE X(01) VALUE 'N'
        // WS-MISC-VARS
        private String wsLastAcctNum = Text.spaces(11);   // WS-LAST-ACCT-NUM X(11) VALUE SPACES
        private BigDecimal wsMonthlyInt = BigDecimal.ZERO.setScale(2);   // WS-MONTHLY-INT S9(09)V99
        private BigDecimal wsTotalInt = BigDecimal.ZERO.setScale(2);     // WS-TOTAL-INT S9(09)V99
        private String wsFirstTime = "Y";          // WS-FIRST-TIME X(01) VALUE 'Y'
        // WS-COUNTERS
        private long wsRecordCount = 0;            // WS-RECORD-COUNT 9(09) VALUE 0
        private int wsTranidSuffix = 0;            // WS-TRANID-SUFFIX 9(06) VALUE 0
        // the keys of the FDs, moved before each READ by key
        private long fdAcctId;                     // FD-ACCT-ID 9(11)
        private long fdXrefAcctId;                 // FD-XREF-ACCT-ID 9(11)
        private String fdDisAcctGroupId = Text.spaces(10);   // FD-DIS-ACCT-GROUP-ID X(10)
        private String fdDisTranTypeCd = "  ";     // FD-DIS-TRAN-TYPE-CD X(02)
        private int fdDisTranCatCd;                // FD-DIS-TRAN-CAT-CD 9(04)
        // LINKAGE SECTION, EXTERNAL-PARMS: PARM-DATE X(10)
        private final String parmDate;

        Run(JobStep step) {
            this.step = step;
            this.tcatbalFile = IndexedFile.of(step, TransactionFiles.tranCatBal(step.database(), "TCATBALF"),
                    AccessMode.SEQUENTIAL, TranCatBalRecord::key);
            this.xrefFile = IndexedFile.randomInput(step, "XREFFILE",
                    CardCrossReferences.inBatch(step.database())::readFirstByAccountId);
            this.accountFile = IndexedFile.randomInput(step, "ACCTFILE",
                    Accounts.inBatch(step.database())::readByAccountId);
            this.accountPostings = AccountBalancePostings.inBatch(step.database());
            this.discgrpFile = IndexedFile.of(step, TransactionFiles.disGroup(step.database(), "DISCGRP"),
                    AccessMode.RANDOM, DisGroupRecord::key);
            this.transactFile = SequentialFile.fixed(step, "TRANSACT", FD_TRANFILE_REC_LENGTH);
            // PROCEDURE DIVISION USING EXTERNAL-PARMS: the text of the PARM in PARM-DATE X(10)
            this.parmDate = Text.move(step.parm().orElse(""), PARM_DATE_LENGTH);
        }

        private boolean applAok() {                // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** The PROCEDURE DIVISION up to GOBACK, {@code CBACT04C.cbl:180-232}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBACT04C");
            tcatbalfOpen0000();
            xreffileOpen0100();
            discgrpOpen0200();
            acctfileOpen0300();
            tranfileOpen0400();

            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    tcatbalfGetNext1000();
                    if (endOfFile.equals("N")) {
                        wsRecordCount = (wsRecordCount + 1) % 1_000_000_000L;   // ADD 1 TO WS-RECORD-COUNT, 9(09)
                        display(tranCatBalRecordCharacters());                 // DISPLAY TRAN-CAT-BAL-RECORD
                        // IF TRANCAT-ACCT-ID NOT= WS-LAST-ACCT-NUM: 9(11) against X(11), compared as characters
                        if (!NumericDisplay.unsigned(trancatAcctId, 11).equals(wsLastAcctNum)) {
                            if (!wsFirstTime.equals("Y")) {
                                updateAccount1050();
                            } else {
                                wsFirstTime = "N";
                            }
                            wsTotalInt = BigDecimal.ZERO.setScale(2);           // MOVE 0 TO WS-TOTAL-INT
                            wsLastAcctNum = NumericDisplay.unsigned(trancatAcctId, 11);
                            fdAcctId = trancatAcctId;
                            getAcctData1100();
                            fdXrefAcctId = trancatAcctId;
                            getXrefData1110();
                        }
                        fdDisAcctGroupId = Text.move(acctGroupId, 10);         // MOVE ACCT-GROUP-ID TO FD-DIS-ACCT-GROUP-ID
                        fdDisTranCatCd = trancatCd;                            // MOVE TRANCAT-CD TO FD-DIS-TRAN-CAT-CD
                        fdDisTranTypeCd = trancatTypeCd;                       // MOVE TRANCAT-TYPE-CD TO FD-DIS-TRAN-TYPE-CD
                        getInterestRate1200();
                        if (disIntRate.compareTo(BigDecimal.ZERO) != 0) {      // IF DIS-INT-RATE NOT = 0
                            computeInterest1300();
                            computeFees1400();
                        }
                    }
                } else {
                    updateAccount1050();       // never reached: see the class comment (CBACT04C.cbl:219-220)
                }
            }

            tcatbalfClose9000();
            xreffileClose9100();
            discgrpClose9200();
            acctfileClose9300();
            tranfileClose9400();

            display("END OF EXECUTION OF PROGRAM CBACT04C");

            return 0;                          // GOBACK; RETURN-CODE is never set
        }

        /** 0000-TCATBALF-OPEN, {@code CBACT04C.cbl:234-250}. */
        private void tcatbalfOpen0000() {
            applResult = 8;
            tcatbalfStatus = tcatbalFile.open(OpenMode.INPUT);
            openOutcome(tcatbalfStatus, "ERROR OPENING TRANSACTION CATEGORY BALANCE");
        }

        /** 0100-XREFFILE-OPEN, {@code CBACT04C.cbl:252-268}: the message is followed by XREFFILE-STATUS. */
        private void xreffileOpen0100() {
            applResult = 8;
            xreffileStatus = xrefFile.open(OpenMode.INPUT);
            openOutcome(xreffileStatus, "ERROR OPENING CROSS REF FILE" + xreffileStatus);
        }

        /** 0200-DISCGRP-OPEN, {@code CBACT04C.cbl:270-286}, with the message of another file, as the source has it. */
        private void discgrpOpen0200() {
            applResult = 8;
            discgrpStatus = discgrpFile.open(OpenMode.INPUT);
            openOutcome(discgrpStatus, "ERROR OPENING DALY REJECTS FILE");
        }

        /**
         * 0300-ACCTFILE-OPEN, {@code CBACT04C.cbl:289-305}: OPEN I-O ACCOUNT-FILE. The account master belongs to context
         * accounts; its {@code api} offers the read by key and the posting that replaces the REWRITE, not a file open
         * I-O. The OPEN is that of a file declared from the {@code api} (INPUT), which answers as OPEN I-O does for this
         * program: 35 when the dataset is not there ({@code references/cases/CBACT04C/no-acctfile}), 00 otherwise.
         */
        private void acctfileOpen0300() {
            applResult = 8;
            acctfileStatus = accountFile.open(OpenMode.INPUT);
            openOutcome(acctfileStatus, "ERROR OPENING ACCOUNT MASTER FILE");
        }

        /** 0400-TRANFILE-OPEN, {@code CBACT04C.cbl:307-323}. */
        private void tranfileOpen0400() {
            applResult = 8;
            tranfileStatus = transactFile.open(OpenMode.OUTPUT);
            openOutcome(tranfileStatus, "ERROR OPENING TRANSACTION FILE");
        }

        /**
         * The body every OPEN paragraph repeats after its OPEN ({@code CBACT04C.cbl:237-249}): APPL-RESULT 0 on '00',
         * 12 otherwise; unless APPL-AOK, the message, the file's status into IO-STATUS, 9910 and 9999.
         */
        private void openOutcome(String fileStatus, String message) {
            if (fileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display(message);
                ioStatus = fileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1000-TCATBALF-GET-NEXT, {@code CBACT04C.cbl:325-348}. */
        private void tcatbalfGetNext1000() {
            tcatbalfStatus = tcatbalFile.read();   // READ TCATBAL-FILE INTO TRAN-CAT-BAL-RECORD
            tcatbalFile.recordRead().ifPresent(r -> {
                trancatAcctId = r.key().trancatAcctId();
                trancatTypeCd = Text.move(r.key().trancatTypeCd(), 2);
                trancatCd = r.key().trancatCd();
                tranCatBal = r.tranCatBal();
                tranCatBalFiller = r.filler();
            });
            if (tcatbalfStatus.equals("00")) {
                applResult = 0;
            } else {
                if (tcatbalfStatus.equals("10")) {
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
                    display("ERROR READING TRANSACTION CATEGORY FILE");
                    ioStatus = tcatbalfStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /**
         * 1050-UPDATE-ACCOUNT, {@code CBACT04C.cbl:350-370}: ADD WS-TOTAL-INT TO ACCT-CURR-BAL, cycle credit and debit to
         * zero, REWRITE FD-ACCTFILE-REC FROM ACCOUNT-RECORD. The account is that of ACCOUNT-RECORD, the last one read
         * (RANDOM access rewrites by the key of the record); the change is the posting the {@code api} of accounts
         * offers for this paragraph, on the stored account, which is the one read: nothing else writes it in between.
         */
        private void updateAccount1050() {
            acctfileStatus = FileStatus.of(accountPostings.postInterestAndCloseCycle(acctId, wsTotalInt));
            if (acctfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR RE-WRITING ACCOUNT FILE");
                ioStatus = acctfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1100-GET-ACCT-DATA, {@code CBACT04C.cbl:372-391}. */
        private void getAcctData1100() {
            acctfileStatus = accountFile.read(fdAcctId);   // READ ACCOUNT-FILE INTO ACCOUNT-RECORD
            if (FileStatus.invalidKey(acctfileStatus)) {
                display("ACCOUNT NOT FOUND: " + NumericDisplay.unsigned(fdAcctId, 11));
            }
            accountFile.recordRead().ifPresent(a -> {      // the INTO; nothing when the READ read nothing
                acctId = a.accountId();
                acctGroupId = Text.move(a.groupId(), 10);
            });
            if (acctfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR READING ACCOUNT FILE");
                ioStatus = acctfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1110-GET-XREF-DATA, {@code CBACT04C.cbl:393-413}: READ XREF-FILE ... KEY IS FD-XREF-ACCT-ID. */
        private void getXrefData1110() {
            xreffileStatus = xrefFile.read(fdXrefAcctId);  // READ XREF-FILE INTO CARD-XREF-RECORD
            if (FileStatus.invalidKey(xreffileStatus)) {
                display("ACCOUNT NOT FOUND: " + NumericDisplay.unsigned(fdXrefAcctId, 11));
            }
            xrefFile.recordRead().ifPresent(x -> xrefCardNum = Text.move(x.cardNumber(), 16));
            if (xreffileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR READING XREF FILE");
                ioStatus = xreffileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1200-GET-INTEREST-RATE, {@code CBACT04C.cbl:415-440}. */
        private void getInterestRate1200() {
            discgrpStatus = readDiscgrp();         // READ DISCGRP-FILE INTO DIS-GROUP-RECORD
            if (FileStatus.invalidKey(discgrpStatus)) {
                display("DISCLOSURE GROUP RECORD MISSING");
                display("TRY WITH DEFAULT GROUP CODE");
            }
            if (discgrpStatus.equals("00") || discgrpStatus.equals("23")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR READING DISCLOSURE GROUP FILE");
                ioStatus = discgrpStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
            if (discgrpStatus.equals("23")) {
                fdDisAcctGroupId = Text.move("DEFAULT", 10);
                getDefaultIntRate1200A();
            }
        }

        /** 1200-A-GET-DEFAULT-INT-RATE, {@code CBACT04C.cbl:443-460}: a READ without INVALID KEY. */
        private void getDefaultIntRate1200A() {
            discgrpStatus = readDiscgrp();         // READ DISCGRP-FILE INTO DIS-GROUP-RECORD
            if (discgrpStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR READING DEFAULT DISCLOSURE GROUP");
                ioStatus = discgrpStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** READ DISCGRP-FILE INTO DIS-GROUP-RECORD by FD-DISCGRP-KEY; the INTO moves only when a record was read. */
        private String readDiscgrp() {
            String status = discgrpFile.read(new DisGroupRecord.Key(fdDisAcctGroupId, fdDisTranTypeCd, fdDisTranCatCd));
            discgrpFile.recordRead().ifPresent(d -> disIntRate = d.disIntRate());
            return status;
        }

        /**
         * 1300-COMPUTE-INTEREST, {@code CBACT04C.cbl:462-470}: COMPUTE WS-MONTHLY-INT = (TRAN-CAT-BAL * DIS-INT-RATE) /
         * 1200, no ROUNDED, no ON SIZE ERROR: the exact quotient, its decimals beyond the second dropped (decision F10:
         * exact arithmetic, then truncation, as the reference vectors show), high-order digits beyond S9(09) lost.
         */
        private void computeInterest1300() {
            BigDecimal product = tranCatBal.multiply(disIntRate);
            // the exact quotient truncated at a scale beyond the picture's, so that the store's truncation is the same
            BigDecimal quotient = product.divide(BigDecimal.valueOf(1200), product.scale() + 8, RoundingMode.DOWN);
            wsMonthlyInt = Store.move(quotient, WS_INT_TYPE, CompilerProfile.PROVISIONAL);
            wsTotalInt = Store.move(wsTotalInt.add(wsMonthlyInt), WS_INT_TYPE, CompilerProfile.PROVISIONAL);
            writeTx1300B();
        }

        /** 1300-B-WRITE-TX, {@code CBACT04C.cbl:473-515}. */
        private void writeTx1300B() {
            wsTranidSuffix = (wsTranidSuffix + 1) % TRANID_SUFFIX_MODULUS;   // ADD 1 TO WS-TRANID-SUFFIX, 9(06)

            String tranId = StringStatement.string()
                    .delimitedBySize(parmDate, NumericDisplay.unsigned(wsTranidSuffix, 6))
                    .into(field(TRAN_ID));
            String tranDesc = StringStatement.string()
                    .delimitedBySize("Int. for a/c ", NumericDisplay.unsigned(acctId, 11))
                    .into(field(TRAN_DESC));
            String timestamp = BatchParagraphs.db2FormatTimestamp(step);   // PERFORM Z-GET-DB2-FORMAT-TIMESTAMP

            Map<String, Object> values = new LinkedHashMap<>();
            values.put("TRAN-ID", tranId);
            values.put("TRAN-TYPE-CD", "01");                    // MOVE '01' TO TRAN-TYPE-CD
            values.put("TRAN-CAT-CD", 5);                        // MOVE '05' TO TRAN-CAT-CD, 9(04): 0005
            values.put("TRAN-SOURCE", "System");                 // MOVE 'System' TO TRAN-SOURCE
            values.put("TRAN-DESC", tranDesc);
            values.put("TRAN-AMT", wsMonthlyInt);                // MOVE WS-MONTHLY-INT TO TRAN-AMT, same picture
            values.put("TRAN-MERCHANT-ID", 0);
            values.put("TRAN-MERCHANT-NAME", "");                // MOVE SPACES
            values.put("TRAN-MERCHANT-CITY", "");
            values.put("TRAN-MERCHANT-ZIP", "");
            values.put("TRAN-CARD-NUM", xrefCardNum);            // MOVE XREF-CARD-NUM TO TRAN-CARD-NUM
            values.put("TRAN-ORIG-TS", timestamp);               // MOVE DB2-FORMAT-TS TO TRAN-ORIG-TS
            values.put("TRAN-PROC-TS", timestamp);               // MOVE DB2-FORMAT-TS TO TRAN-PROC-TS
            tranRecord = TRAN_RECORD.bytes(tranRecord, values);

            tranfileStatus = transactFile.write(tranRecord);     // WRITE FD-TRANFILE-REC FROM TRAN-RECORD
            if (tranfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR WRITING TRANSACTION RECORD");
                ioStatus = tranfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1400-COMPUTE-FEES, {@code CBACT04C.cbl:518-520}: "To be implemented". */
        private void computeFees1400() {
            // EXIT
        }

        /** 9000-TCATBALF-CLOSE, {@code CBACT04C.cbl:522-538}. */
        private void tcatbalfClose9000() {
            applResult = 8;
            tcatbalfStatus = tcatbalFile.close();
            openOutcome(tcatbalfStatus, "ERROR CLOSING TRANSACTION BALANCE FILE");
        }

        /** 9100-XREFFILE-CLOSE, {@code CBACT04C.cbl:541-557}. */
        private void xreffileClose9100() {
            applResult = 8;
            xreffileStatus = xrefFile.close();
            openOutcome(xreffileStatus, "ERROR CLOSING CROSS REF FILE");
        }

        /** 9200-DISCGRP-CLOSE, {@code CBACT04C.cbl:559-575}. */
        private void discgrpClose9200() {
            applResult = 8;
            discgrpStatus = discgrpFile.close();
            openOutcome(discgrpStatus, "ERROR CLOSING DISCLOSURE GROUP FILE");
        }

        /** 9300-ACCTFILE-CLOSE, {@code CBACT04C.cbl:577-593}. */
        private void acctfileClose9300() {
            applResult = 8;
            acctfileStatus = accountFile.close();
            openOutcome(acctfileStatus, "ERROR CLOSING ACCOUNT FILE");
        }

        /** 9400-TRANFILE-CLOSE, {@code CBACT04C.cbl:595-611}. */
        private void tranfileClose9400() {
            applResult = 8;
            tranfileStatus = transactFile.close();
            openOutcome(tranfileStatus, "ERROR CLOSING TRANSACTION FILE");
        }

        /** 9999-ABEND-PROGRAM, {@code CBACT04C.cbl:628-632}. */
        private void abendProgram9999() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** 9910-DISPLAY-IO-STATUS, {@code CBACT04C.cbl:635-648}. */
        private void displayIoStatus9910() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        /** What DISPLAY TRAN-CAT-BAL-RECORD shows: the 50 characters of the record held, FILLER as read. */
        private String tranCatBalRecordCharacters() {
            Map<String, Object> values = new LinkedHashMap<>();
            values.put("TRANCAT-ACCT-ID", trancatAcctId);
            values.put("TRANCAT-TYPE-CD", trancatTypeCd);
            values.put("TRANCAT-CD", trancatCd);
            values.put("TRAN-CAT-BAL", tranCatBal);
            byte[] base = new byte[TRAN_CAT_BAL_RECORD.length()];
            byte[] filler = CodePage.CP037.encode(tranCatBalFiller);
            System.arraycopy(filler, 0, base, base.length - filler.length, filler.length);   // FILLER X(22), the last field
            return CodePage.CP037.decode(TRAN_CAT_BAL_RECORD.bytes(base, values));
        }

        /** The characters of a field of TRAN-RECORD as held, one per byte. */
        private String field(RecordLayout.Element e) {
            return TRAN_RECORD.field(CodePage.CP037.decode(tranRecord), e);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }
}
