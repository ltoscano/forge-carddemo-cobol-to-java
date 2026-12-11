package org.carddemo.transactions.batch;

import java.math.BigDecimal;
import java.util.Arrays;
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
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.data.TranCatBalRecord;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * CBTRN02C, "Post the records from daily transaction file" ({@code legacy/app/cbl/CBTRN02C.cbl}), step STEP15 of
 * job POSTTRAN. It reads the daily transactions DALYTRAN to the end and validates each one: its card must be in the
 * cross-reference XREFFILE (else reason 100), its account in ACCTFILE (101), the cycle credit minus the cycle debit
 * plus the amount must not exceed the credit limit (102), and the account's expiration date must not precede the
 * day of the transaction (103; tested after 102, so it wins). A rejected transaction is written to DALYREJS with a
 * trailer of reason and description; an accepted one updates the category balance in TCATBALF (creating it when
 * missing), posts the amount to the account and writes the transaction to the master TRANFILE with the time of
 * processing. The step ends with RETURN-CODE 4 when anything was rejected.
 *
 * <p>Oddities kept, as the source has them:
 * <ul>
 *   <li>The three updates of a posting are made one after the other, each durable when made (decision F9): a WRITE
 *       of TRANFILE that fails (a duplicate transaction id, status 22) abends after the category balance and the
 *       account were already updated ({@code CBTRN02C.cbl:440-442}, {@code references/cases/CBTRN02C/duplicate-tran-id}).</li>
 *   <li>The REWRITE of ACCOUNT-FILE moves 109 and a reason to the validation trailer on INVALID KEY
 *       ({@code :555-558}); nothing reads them after, and no other status of the REWRITE is tested.</li>
 *   <li>2700-A-CREATE-TCATBAL-REC INITIALIZEs TRAN-CAT-BAL-RECORD, which leaves its FILLER as it was: the FILLER of
 *       the last record read INTO it, or of the last one created ({@code :504}).</li>
 *   <li>9300-DALYREJS-CLOSE shows XREFFILE-STATUS, not DALYREJS-STATUS, on a failed CLOSE ({@code :649}).</li>
 *   <li>TRAN-RECORD has no VALUE and is never initialised: its FILLER keeps the initial bytes, X'00' on the runtime
 *       of the recordings (as the recorded TRANFILE shows).</li>
 * </ul>
 *
 * <p>Paragraph names are the COBOL ones. DALYTRAN and DALYREJS are {@link SequentialFile}s; TRANFILE and TCATBALF,
 * files of this context, {@link IndexedFile}s over {@link TransactionFiles}; XREFFILE (context cards) and ACCTFILE
 * (context accounts) are declared from their {@code api} ({@link IndexedFile#randomInput}), and the REWRITE of
 * ACCOUNT-FILE is {@link AccountBalancePostings#postTransaction} (decisions C3, F14). 9910-DISPLAY-IO-STATUS,
 * 9999-ABEND-PROGRAM and Z-GET-DB2-FORMAT-TIMESTAMP are those of {@link BatchParagraphs}.
 */
public final class CBTRN02C implements BatchProgram {

    /** DALYTRAN-RECORD of CVTRA06Y ({@code legacy/app/cpy/CVTRA06Y.cpy:4-18}), 350 bytes. */
    private static final RecordLayout DALYTRAN_RECORD = RecordLayout.of("CVTRA06Y:DALYTRAN-RECORD");
    private static final RecordLayout.Element DALYTRAN_ID = DALYTRAN_RECORD.element("DALYTRAN-ID");
    private static final RecordLayout.Element DALYTRAN_TYPE_CD = DALYTRAN_RECORD.element("DALYTRAN-TYPE-CD");
    private static final RecordLayout.Element DALYTRAN_CAT_CD = DALYTRAN_RECORD.element("DALYTRAN-CAT-CD");
    private static final RecordLayout.Element DALYTRAN_SOURCE = DALYTRAN_RECORD.element("DALYTRAN-SOURCE");
    private static final RecordLayout.Element DALYTRAN_DESC = DALYTRAN_RECORD.element("DALYTRAN-DESC");
    private static final RecordLayout.Element DALYTRAN_AMT = DALYTRAN_RECORD.element("DALYTRAN-AMT");
    private static final RecordLayout.Element DALYTRAN_MERCHANT_ID = DALYTRAN_RECORD.element("DALYTRAN-MERCHANT-ID");
    private static final RecordLayout.Element DALYTRAN_MERCHANT_NAME = DALYTRAN_RECORD.element("DALYTRAN-MERCHANT-NAME");
    private static final RecordLayout.Element DALYTRAN_MERCHANT_CITY = DALYTRAN_RECORD.element("DALYTRAN-MERCHANT-CITY");
    private static final RecordLayout.Element DALYTRAN_MERCHANT_ZIP = DALYTRAN_RECORD.element("DALYTRAN-MERCHANT-ZIP");
    private static final RecordLayout.Element DALYTRAN_CARD_NUM = DALYTRAN_RECORD.element("DALYTRAN-CARD-NUM");
    private static final RecordLayout.Element DALYTRAN_ORIG_TS = DALYTRAN_RECORD.element("DALYTRAN-ORIG-TS");

    /** FD-TRAN-RECORD of DALYTRAN-FILE: FD-TRAN-ID X(16) and FD-CUST-DATA X(334) ({@code CBTRN02C.cbl:67-69}). */
    private static final int FD_TRAN_RECORD_LENGTH = 16 + 334;
    /** FD-REJS-RECORD: FD-REJECT-RECORD X(350) and FD-VALIDATION-TRAILER X(80) ({@code CBTRN02C.cbl:82-84}). */
    private static final int FD_REJS_RECORD_LENGTH = 350 + 80;

    /** WS-TEMP-BAL PIC S9(09)V99 ({@code CBTRN02C.cbl:187}). */
    private static final FieldType WS_TEMP_BAL_TYPE = FieldType.of("S9(09)V99", Usage.DISPLAY);
    /** TRAN-CAT-BAL PIC S9(09)V99 ({@code legacy/app/cpy/CVTRA01Y.cpy:9}). */
    private static final FieldType TRAN_CAT_BAL_TYPE = FieldType.of("S9(09)V99", Usage.DISPLAY);
    /** WS-VALIDATION-FAIL-REASON-DESC X(76) ({@code CBTRN02C.cbl:182}). */
    private static final int FAIL_REASON_DESC_LENGTH = 76;
    /** The value 10 ** 9: WS-TRANSACTION-COUNT and WS-REJECT-COUNT PIC 9(09) keep nine digits ({@code :185-186}). */
    private static final long COUNT_MODULUS = 1_000_000_000L;

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    @Override
    public String name() {
        return "CBTRN02C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE of one execution ({@code CBTRN02C.cbl:99-190}). */
    private static final class Run {

        private final JobStep step;
        // FILE-CONTROL, CBTRN02C.cbl:28-61
        private final SequentialFile dalytranFile;                                     // DALYTRAN-FILE, SEQUENTIAL
        private final IndexedFile<String, Transaction> transactFile;                   // TRANSACT-FILE, RANDOM, OUTPUT
        private final IndexedFile<String, CardCrossReference> xrefFile;                // XREF-FILE, RANDOM by card number
        private final SequentialFile dalyrejsFile;                                     // DALYREJS-FILE, SEQUENTIAL
        private final IndexedFile<Long, Account> accountFile;                          // ACCOUNT-FILE, RANDOM, I-O (see 0400)
        private final AccountBalancePostings accountPostings;                          // the REWRITE of ACCOUNT-FILE (2800)
        private final IndexedFile<TranCatBalRecord.Key, TranCatBalRecord> tcatbalFile; // TCATBAL-FILE, RANDOM, I-O

        // DALYTRAN-RECORD (CVTRA06Y), filled by READ DALYTRAN-FILE INTO: its bytes
        private byte[] dalytranRecord = new byte[DALYTRAN_RECORD.length()];
        private String dalytranStatus = "  ";      // DALYTRAN-STATUS X(2)
        private String tranfileStatus = "  ";      // TRANFILE-STATUS X(2)
        // CARD-XREF-RECORD (CVACT03Y): only XREF-ACCT-ID is used
        private long xrefAcctId;                   // XREF-ACCT-ID 9(11)
        private String xreffileStatus = "  ";      // XREFFILE-STATUS X(2)
        private String dalyrejsStatus = "  ";      // DALYREJS-STATUS X(2)
        // ACCOUNT-RECORD (CVACT01Y): the fields 1500-B-LOOKUP-ACCT tests
        private BigDecimal acctCreditLimit = BigDecimal.ZERO.setScale(2);      // ACCT-CREDIT-LIMIT S9(10)V99
        private String acctExpiraionDate = Text.spaces(10);                    // ACCT-EXPIRAION-DATE X(10)
        private BigDecimal acctCurrCycCredit = BigDecimal.ZERO.setScale(2);    // ACCT-CURR-CYC-CREDIT S9(10)V99
        private BigDecimal acctCurrCycDebit = BigDecimal.ZERO.setScale(2);     // ACCT-CURR-CYC-DEBIT S9(10)V99
        private String acctfileStatus = "  ";      // ACCTFILE-STATUS X(2)
        // TRAN-CAT-BAL-RECORD (CVTRA01Y), filled by READ TCATBAL-FILE INTO
        private long trancatAcctId;                // TRANCAT-ACCT-ID 9(11)
        private String trancatTypeCd = "  ";       // TRANCAT-TYPE-CD X(02)
        private int trancatCd;                     // TRANCAT-CD 9(04)
        private BigDecimal tranCatBal = BigDecimal.ZERO.setScale(2);   // TRAN-CAT-BAL S9(09)V99
        // FILLER X(22): no VALUE, X'00' on the runtime of the recordings until a READ INTO fills it
        private String tranCatBalFiller = Text.lowValues(TranCatBalRecord.FILLER_LENGTH);
        private String tcatbalfStatus = "  ";      // TCATBALF-STATUS X(2)
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private int applResult;                    // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";            // END-OF-FILE X(01) VALUE 'N'
        // WS-VALIDATION-TRAILER
        private int wsValidationFailReason;        // WS-VALIDATION-FAIL-REASON 9(04)
        private String wsValidationFailReasonDesc = Text.spaces(FAIL_REASON_DESC_LENGTH);   // X(76)
        // WS-COUNTERS
        private long wsTransactionCount = 0;       // WS-TRANSACTION-COUNT 9(09) VALUE 0
        private long wsRejectCount = 0;            // WS-REJECT-COUNT 9(09) VALUE 0
        private BigDecimal wsTempBal = BigDecimal.ZERO.setScale(2);   // WS-TEMP-BAL S9(09)V99
        // WS-FLAGS
        private String wsCreateTrancatRec = "N";   // WS-CREATE-TRANCAT-REC X(01) VALUE 'N'
        // the key of TCATBAL-FILE, moved before its READ
        private long fdTrancatAcctId;              // FD-TRANCAT-ACCT-ID 9(11)
        private String fdTrancatTypeCd = "  ";     // FD-TRANCAT-TYPE-CD X(02)
        private int fdTrancatCd;                   // FD-TRANCAT-CD 9(04)
        // TRAN-RECORD (CVTRA05Y), built by 2000-POST-TRANSACTION
        private Transaction tranRecord;

        Run(JobStep step) {
            this.step = step;
            this.dalytranFile = SequentialFile.fixed(step, "DALYTRAN", FD_TRAN_RECORD_LENGTH);
            this.transactFile = IndexedFile.of(step, TransactionFiles.transact(step.database(), "TRANFILE"),
                    AccessMode.RANDOM, Transaction::transactionId);
            this.xrefFile = IndexedFile.randomInput(step, "XREFFILE",
                    CardCrossReferences.inBatch(step.database())::readByCardNumber);
            this.dalyrejsFile = SequentialFile.fixed(step, "DALYREJS", FD_REJS_RECORD_LENGTH);
            this.accountFile = IndexedFile.randomInput(step, "ACCTFILE",
                    Accounts.inBatch(step.database())::readByAccountId);
            this.accountPostings = AccountBalancePostings.inBatch(step.database());
            this.tcatbalFile = IndexedFile.of(step, TransactionFiles.tranCatBal(step.database(), "TCATBALF"),
                    AccessMode.RANDOM, TranCatBalRecord::key);
        }

        private boolean applAok() {                // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** The PROCEDURE DIVISION up to GOBACK, {@code CBTRN02C.cbl:193-234}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBTRN02C");
            dalytranOpen0000();
            tranfileOpen0100();
            xreffileOpen0200();
            dalyrejsOpen0300();
            acctfileOpen0400();
            tcatbalfOpen0500();

            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    dalytranGetNext1000();
                    if (endOfFile.equals("N")) {
                        wsTransactionCount = (wsTransactionCount + 1) % COUNT_MODULUS;   // ADD 1, 9(09)
                        wsValidationFailReason = 0;
                        wsValidationFailReasonDesc = Text.spaces(FAIL_REASON_DESC_LENGTH);
                        validateTran1500();
                        if (wsValidationFailReason == 0) {
                            postTransaction2000();
                        } else {
                            wsRejectCount = (wsRejectCount + 1) % COUNT_MODULUS;        // ADD 1, 9(09)
                            writeRejectRec2500();
                        }
                    }
                }
            }

            dalytranClose9000();
            tranfileClose9100();
            xreffileClose9200();
            dalyrejsClose9300();
            acctfileClose9400();
            tcatbalfClose9500();
            display("TRANSACTIONS PROCESSED :" + NumericDisplay.unsigned(wsTransactionCount, 9));
            display("TRANSACTIONS REJECTED  :" + NumericDisplay.unsigned(wsRejectCount, 9));
            int returnCode = 0;
            if (wsRejectCount > 0) {
                returnCode = 4;                    // MOVE 4 TO RETURN-CODE
            }
            display("END OF EXECUTION OF PROGRAM CBTRN02C");

            return returnCode;                     // GOBACK
        }

        /** 0000-DALYTRAN-OPEN, {@code CBTRN02C.cbl:236-252}. */
        private void dalytranOpen0000() {
            applResult = 8;
            dalytranStatus = dalytranFile.open(OpenMode.INPUT);
            outcome(dalytranStatus, "ERROR OPENING DALYTRAN", dalytranStatus);
        }

        /** 0100-TRANFILE-OPEN, {@code CBTRN02C.cbl:254-270}: OPEN OUTPUT TRANSACT-FILE. */
        private void tranfileOpen0100() {
            applResult = 8;
            tranfileStatus = transactFile.open(OpenMode.OUTPUT);
            outcome(tranfileStatus, "ERROR OPENING TRANSACTION FILE", tranfileStatus);
        }

        /** 0200-XREFFILE-OPEN, {@code CBTRN02C.cbl:273-289}. */
        private void xreffileOpen0200() {
            applResult = 8;
            xreffileStatus = xrefFile.open(OpenMode.INPUT);
            outcome(xreffileStatus, "ERROR OPENING CROSS REF FILE", xreffileStatus);
        }

        /** 0300-DALYREJS-OPEN, {@code CBTRN02C.cbl:291-307}. */
        private void dalyrejsOpen0300() {
            applResult = 8;
            dalyrejsStatus = dalyrejsFile.open(OpenMode.OUTPUT);
            outcome(dalyrejsStatus, "ERROR OPENING DALY REJECTS FILE", dalyrejsStatus);
        }

        /**
         * 0400-ACCTFILE-OPEN, {@code CBTRN02C.cbl:309-325}: OPEN I-O ACCOUNT-FILE. The account master belongs to
         * context accounts; its {@code api} offers the read by key and the posting that replaces the REWRITE, not a file
         * open I-O. The OPEN is that of a file declared from the {@code api} (INPUT), which answers as OPEN I-O does for
         * this program: 35 when the dataset is not there ({@code references/cases/CBTRN02C/no-acctfile}), 00 otherwise
         * (as CBACT04C does, {@code CBACT04C.java}).
         */
        private void acctfileOpen0400() {
            applResult = 8;
            acctfileStatus = accountFile.open(OpenMode.INPUT);
            outcome(acctfileStatus, "ERROR OPENING ACCOUNT MASTER FILE", acctfileStatus);
        }

        /** 0500-TCATBALF-OPEN, {@code CBTRN02C.cbl:327-343}. */
        private void tcatbalfOpen0500() {
            applResult = 8;
            tcatbalfStatus = tcatbalFile.open(OpenMode.I_O);
            outcome(tcatbalfStatus, "ERROR OPENING TRANSACTION BALANCE FILE", tcatbalfStatus);
        }

        /**
         * The body every OPEN, WRITE and CLOSE paragraph repeats after its statement ({@code CBTRN02C.cbl:239-251}):
         * APPL-RESULT 0 on '00', 12 otherwise; unless APPL-AOK, the message, {@code shownStatus} into IO-STATUS,
         * 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM.
         */
        private void outcome(String fileStatus, String message, String shownStatus) {
            if (fileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display(message);
                ioStatus = shownStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1000-DALYTRAN-GET-NEXT, {@code CBTRN02C.cbl:345-369}. */
        private void dalytranGetNext1000() {
            dalytranStatus = dalytranFile.read();  // READ DALYTRAN-FILE INTO DALYTRAN-RECORD
            dalytranFile.recordRead().ifPresent(r -> dalytranRecord = r.clone());
            if (dalytranStatus.equals("00")) {
                applResult = 0;
            } else {
                if (dalytranStatus.equals("10")) {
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
                    display("ERROR READING DALYTRAN FILE");
                    ioStatus = dalytranStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /** 1500-VALIDATE-TRAN, {@code CBTRN02C.cbl:370-378}. */
        private void validateTran1500() {
            lookupXref1500A();
            if (wsValidationFailReason == 0) {
                lookupAcct1500B();
            } else {
                // CONTINUE
            }
        }

        /** 1500-A-LOOKUP-XREF, {@code CBTRN02C.cbl:380-392}: READ XREF-FILE by FD-XREF-CARD-NUM. */
        private void lookupXref1500A() {
            xreffileStatus = xrefFile.read(text(DALYTRAN_CARD_NUM));   // MOVE DALYTRAN-CARD-NUM TO FD-XREF-CARD-NUM
            if (FileStatus.invalidKey(xreffileStatus)) {
                wsValidationFailReason = 100;
                wsValidationFailReasonDesc = Text.move("INVALID CARD NUMBER FOUND", FAIL_REASON_DESC_LENGTH);
            } else if (FileStatus.notInvalidKey(xreffileStatus)) {
                // the INTO; NOT INVALID KEY: CONTINUE
                xrefFile.recordRead().ifPresent(x -> xrefAcctId = x.accountId());
            }
        }

        /** 1500-B-LOOKUP-ACCT, {@code CBTRN02C.cbl:393-422}: READ ACCOUNT-FILE by FD-ACCT-ID. */
        private void lookupAcct1500B() {
            acctfileStatus = accountFile.read(xrefAcctId);   // MOVE XREF-ACCT-ID TO FD-ACCT-ID
            if (FileStatus.invalidKey(acctfileStatus)) {
                wsValidationFailReason = 101;
                wsValidationFailReasonDesc = Text.move("ACCOUNT RECORD NOT FOUND", FAIL_REASON_DESC_LENGTH);
            } else if (FileStatus.notInvalidKey(acctfileStatus)) {
                accountFile.recordRead().ifPresent(a -> {   // the INTO ACCOUNT-RECORD
                    acctCreditLimit = a.creditLimit();
                    acctExpiraionDate = Text.move(a.expirationDate(), 10);
                    acctCurrCycCredit = a.currentCycleCredit();
                    acctCurrCycDebit = a.currentCycleDebit();
                });
                // COMPUTE WS-TEMP-BAL = ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT: exact, then stored in
                // S9(09)V99 (no ROUNDED, no ON SIZE ERROR: high-order digits beyond nine are lost)
                wsTempBal = Store.move(acctCurrCycCredit.subtract(acctCurrCycDebit).add(dalytranAmt()),
                        WS_TEMP_BAL_TYPE, CompilerProfile.PROVISIONAL);
                if (Comparators.numeric().compare(acctCreditLimit, wsTempBal) >= 0) {
                    // CONTINUE
                } else {
                    wsValidationFailReason = 102;
                    wsValidationFailReasonDesc = Text.move("OVERLIMIT TRANSACTION", FAIL_REASON_DESC_LENGTH);
                }
                // IF ACCT-EXPIRAION-DATE >= DALYTRAN-ORIG-TS (1:10): two X(10), compared in the collating sequence
                if (Comparators.characters().compare(acctExpiraionDate, text(DALYTRAN_ORIG_TS).substring(0, 10)) >= 0) {
                    // CONTINUE
                } else {
                    wsValidationFailReason = 103;
                    wsValidationFailReasonDesc = Text.move("TRANSACTION RECEIVED AFTER ACCT EXPIRATION",
                            FAIL_REASON_DESC_LENGTH);
                }
            }
        }

        /** 2000-POST-TRANSACTION, {@code CBTRN02C.cbl:424-444}. */
        private void postTransaction2000() {
            String db2FormatTs = BatchParagraphs.db2FormatTimestamp(step);   // PERFORM Z-GET-DB2-FORMAT-TIMESTAMP
            tranRecord = new Transaction(
                    text(DALYTRAN_ID),                                // MOVE DALYTRAN-ID TO TRAN-ID
                    text(DALYTRAN_TYPE_CD),                           // TRAN-TYPE-CD
                    decode(DALYTRAN_CAT_CD).intValueExact(),          // TRAN-CAT-CD 9(04), same picture
                    text(DALYTRAN_SOURCE),                            // TRAN-SOURCE
                    text(DALYTRAN_DESC),                              // TRAN-DESC
                    dalytranAmt(),                                    // TRAN-AMT S9(09)V99, same picture
                    decode(DALYTRAN_MERCHANT_ID).longValueExact(),    // TRAN-MERCHANT-ID 9(09), same picture
                    text(DALYTRAN_MERCHANT_NAME),                     // TRAN-MERCHANT-NAME
                    text(DALYTRAN_MERCHANT_CITY),                     // TRAN-MERCHANT-CITY
                    text(DALYTRAN_MERCHANT_ZIP),                      // TRAN-MERCHANT-ZIP
                    text(DALYTRAN_CARD_NUM),                          // TRAN-CARD-NUM
                    text(DALYTRAN_ORIG_TS),                           // TRAN-ORIG-TS
                    db2FormatTs,                                      // MOVE DB2-FORMAT-TS TO TRAN-PROC-TS
                    Text.lowValues(Transaction.FILLER_LENGTH));       // FILLER: never moved, X'00' as initialised

            updateTcatbal2700();
            updateAccountRec2800();
            writeTransactionFile2900();
        }

        /** 2500-WRITE-REJECT-REC, {@code CBTRN02C.cbl:446-465}. */
        private void writeRejectRec2500() {
            // MOVE DALYTRAN-RECORD TO REJECT-TRAN-DATA; MOVE WS-VALIDATION-TRAILER TO VALIDATION-TRAILER
            byte[] trailer = CodePage.CP037.encode(NumericDisplay.unsigned(wsValidationFailReason, 4)
                    + Text.move(wsValidationFailReasonDesc, FAIL_REASON_DESC_LENGTH));
            byte[] rejectRecord = new byte[FD_REJS_RECORD_LENGTH];
            System.arraycopy(dalytranRecord, 0, rejectRecord, 0, dalytranRecord.length);
            System.arraycopy(trailer, 0, rejectRecord, dalytranRecord.length, trailer.length);
            applResult = 8;
            dalyrejsStatus = dalyrejsFile.write(rejectRecord);   // WRITE FD-REJS-RECORD FROM REJECT-RECORD
            outcome(dalyrejsStatus, "ERROR WRITING TO REJECTS FILE", dalyrejsStatus);
        }

        /** 2700-UPDATE-TCATBAL, {@code CBTRN02C.cbl:467-501}. */
        private void updateTcatbal2700() {
            fdTrancatAcctId = xrefAcctId;                          // MOVE XREF-ACCT-ID TO FD-TRANCAT-ACCT-ID
            fdTrancatTypeCd = text(DALYTRAN_TYPE_CD);              // MOVE DALYTRAN-TYPE-CD TO FD-TRANCAT-TYPE-CD
            fdTrancatCd = decode(DALYTRAN_CAT_CD).intValueExact(); // MOVE DALYTRAN-CAT-CD TO FD-TRANCAT-CD

            wsCreateTrancatRec = "N";
            // READ TCATBAL-FILE INTO TRAN-CAT-BAL-RECORD
            tcatbalfStatus = tcatbalFile.read(new TranCatBalRecord.Key(fdTrancatAcctId, fdTrancatTypeCd, fdTrancatCd));
            if (FileStatus.invalidKey(tcatbalfStatus)) {
                display("TCATBAL record not found for key : " + fdTranCatKey() + ".. Creating.");
                wsCreateTrancatRec = "Y";
            }
            tcatbalFile.recordRead().ifPresent(r -> {   // the INTO; nothing when the READ read nothing
                trancatAcctId = r.key().trancatAcctId();
                trancatTypeCd = Text.move(r.key().trancatTypeCd(), 2);
                trancatCd = r.key().trancatCd();
                tranCatBal = r.tranCatBal();
                tranCatBalFiller = r.filler();
            });

            if (tcatbalfStatus.equals("00") || tcatbalfStatus.equals("23")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR READING TRANSACTION BALANCE FILE");
                ioStatus = tcatbalfStatus;
                displayIoStatus9910();
                abendProgram9999();
            }

            if (wsCreateTrancatRec.equals("Y")) {
                createTcatbalRec2700A();
            } else {
                updateTcatbalRec2700B();
            }
        }

        /** 2700-A-CREATE-TCATBAL-REC, {@code CBTRN02C.cbl:503-524}. */
        private void createTcatbalRec2700A() {
            // INITIALIZE TRAN-CAT-BAL-RECORD: numeric fields to zero, alphanumeric to spaces, FILLER left as it is
            trancatAcctId = 0;
            trancatTypeCd = Text.spaces(2);
            trancatCd = 0;
            tranCatBal = BigDecimal.ZERO.setScale(2);
            trancatAcctId = xrefAcctId;                            // MOVE XREF-ACCT-ID TO TRANCAT-ACCT-ID
            trancatTypeCd = text(DALYTRAN_TYPE_CD);                // MOVE DALYTRAN-TYPE-CD TO TRANCAT-TYPE-CD
            trancatCd = decode(DALYTRAN_CAT_CD).intValueExact();   // MOVE DALYTRAN-CAT-CD TO TRANCAT-CD
            addAmountToTranCatBal();                               // ADD DALYTRAN-AMT TO TRAN-CAT-BAL

            tcatbalfStatus = tcatbalFile.write(tranCatBalRecord());   // WRITE FD-TRAN-CAT-BAL-RECORD FROM ...
            if (tcatbalfStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR WRITING TRANSACTION BALANCE FILE");
                ioStatus = tcatbalfStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 2700-B-UPDATE-TCATBAL-REC, {@code CBTRN02C.cbl:526-542}. */
        private void updateTcatbalRec2700B() {
            addAmountToTranCatBal();                               // ADD DALYTRAN-AMT TO TRAN-CAT-BAL
            tcatbalfStatus = tcatbalFile.rewrite(tranCatBalRecord());   // REWRITE FD-TRAN-CAT-BAL-RECORD FROM ...
            if (tcatbalfStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR REWRITING TRANSACTION BALANCE FILE");
                ioStatus = tcatbalfStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** ADD DALYTRAN-AMT TO TRAN-CAT-BAL: no ROUNDED, no ON SIZE ERROR, so stored in S9(09)V99 as a MOVE would. */
        private void addAmountToTranCatBal() {
            tranCatBal = Store.move(tranCatBal.add(dalytranAmt()), TRAN_CAT_BAL_TYPE, CompilerProfile.PROVISIONAL);
        }

        /**
         * 2800-UPDATE-ACCOUNT-REC, {@code CBTRN02C.cbl:545-560}: the amount added to ACCT-CURR-BAL, and to the cycle
         * credit when it is zero or positive, otherwise to the cycle debit; REWRITE FD-ACCTFILE-REC FROM ACCOUNT-RECORD.
         * The account is the one ACCOUNT-RECORD holds, read by 1500-B-LOOKUP-ACCT for this transaction (RANDOM access
         * rewrites by the key of the record); the change is the posting the {@code api} of accounts offers for this
         * paragraph (decision F14), on the stored account, which is the one read: nothing writes it in between.
         */
        private void updateAccountRec2800() {
            FileCondition c = accountPostings.postTransaction(xrefAcctId, dalytranAmt());
            if (c == FileCondition.NOT_FOUND) {    // INVALID KEY
                wsValidationFailReason = 109;
                wsValidationFailReasonDesc = Text.move("ACCOUNT RECORD NOT FOUND", FAIL_REASON_DESC_LENGTH);
            }
        }

        /** 2900-WRITE-TRANSACTION-FILE, {@code CBTRN02C.cbl:562-579}. */
        private void writeTransactionFile2900() {
            applResult = 8;
            tranfileStatus = transactFile.write(tranRecord);   // WRITE FD-TRANFILE-REC FROM TRAN-RECORD
            outcome(tranfileStatus, "ERROR WRITING TO TRANSACTION FILE", tranfileStatus);
        }

        /** 9000-DALYTRAN-CLOSE, {@code CBTRN02C.cbl:582-598}. */
        private void dalytranClose9000() {
            applResult = 8;
            dalytranStatus = dalytranFile.close();
            outcome(dalytranStatus, "ERROR CLOSING DALYTRAN FILE", dalytranStatus);
        }

        /** 9100-TRANFILE-CLOSE, {@code CBTRN02C.cbl:600-616}. */
        private void tranfileClose9100() {
            applResult = 8;
            tranfileStatus = transactFile.close();
            outcome(tranfileStatus, "ERROR CLOSING TRANSACTION FILE", tranfileStatus);
        }

        /** 9200-XREFFILE-CLOSE, {@code CBTRN02C.cbl:619-635}. */
        private void xreffileClose9200() {
            applResult = 8;
            xreffileStatus = xrefFile.close();
            outcome(xreffileStatus, "ERROR CLOSING CROSS REF FILE", xreffileStatus);
        }

        /** 9300-DALYREJS-CLOSE, {@code CBTRN02C.cbl:637-653}: on a failed CLOSE it shows XREFFILE-STATUS, as the source does. */
        private void dalyrejsClose9300() {
            applResult = 8;
            dalyrejsStatus = dalyrejsFile.close();
            outcome(dalyrejsStatus, "ERROR CLOSING DAILY REJECTS FILE", xreffileStatus);
        }

        /** 9400-ACCTFILE-CLOSE, {@code CBTRN02C.cbl:655-671}. */
        private void acctfileClose9400() {
            applResult = 8;
            acctfileStatus = accountFile.close();
            outcome(acctfileStatus, "ERROR CLOSING ACCOUNT FILE", acctfileStatus);
        }

        /** 9500-TCATBALF-CLOSE, {@code CBTRN02C.cbl:674-690}. */
        private void tcatbalfClose9500() {
            applResult = 8;
            tcatbalfStatus = tcatbalFile.close();
            outcome(tcatbalfStatus, "ERROR CLOSING TRANSACTION BALANCE FILE", tcatbalfStatus);
        }

        /** 9999-ABEND-PROGRAM, {@code CBTRN02C.cbl:707-711}. */
        private void abendProgram9999() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** 9910-DISPLAY-IO-STATUS, {@code CBTRN02C.cbl:714-727}. */
        private void displayIoStatus9910() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        /** TRAN-CAT-BAL-RECORD as held, for its WRITE and REWRITE: the key, the balance and the FILLER. */
        private TranCatBalRecord tranCatBalRecord() {
            return new TranCatBalRecord(new TranCatBalRecord.Key(trancatAcctId, trancatTypeCd, trancatCd), tranCatBal,
                    tranCatBalFiller);
        }

        /** What DISPLAY of FD-TRAN-CAT-KEY shows: 9(11), X(02), 9(04), as characters ({@code CBTRN02C.cbl:93-96}). */
        private String fdTranCatKey() {
            return NumericDisplay.unsigned(fdTrancatAcctId, 11) + Text.move(fdTrancatTypeCd, 2)
                    + NumericDisplay.unsigned(fdTrancatCd, 4);
        }

        /** DALYTRAN-AMT S9(09)V99 of DALYTRAN-RECORD. */
        private BigDecimal dalytranAmt() {
            return decode(DALYTRAN_AMT);
        }

        /** The bytes of a field of DALYTRAN-RECORD. */
        private byte[] field(RecordLayout.Element e) {
            return Arrays.copyOfRange(dalytranRecord, e.offset(), e.offset() + e.length());
        }

        /** An alphanumeric field of DALYTRAN-RECORD, as its characters. */
        private String text(RecordLayout.Element e) {
            return CodePage.CP037.decode(field(e));
        }

        /** A numeric field of DALYTRAN-RECORD, with the scale of its picture. */
        private BigDecimal decode(RecordLayout.Element e) {
            return CODEC.decode(e.type(), field(e)).orThrow();
        }

        private void display(String line) {
            step.log().line(line);
        }
    }
}
