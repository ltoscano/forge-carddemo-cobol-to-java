package org.carddemo.transactions.batch;

import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.accounts.api.Customer;
import org.carddemo.cards.api.Card;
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
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * CBTRN01C, "Post the records from daily transaction file" ({@code legacy/app/cbl/CBTRN01C.cbl}). Despite its
 * title it posts nothing: it reads the daily transaction file DALYTRAN to its end and, for every record, DISPLAYs the
 * record, looks its card number up in the card cross-reference XREFFILE and, when found, reads the account ACCTFILE,
 * DISPLAYing the outcome of each read. CUSTFILE, CARDFILE and TRANFILE are only opened and closed. No job of the legacy
 * runs it: the DD names are bound by the launch contract of decision S6 (an assumption).
 *
 * <p>Oddities kept, as the source has them:
 * <ul>
 *   <li>The main loop ({@code CBTRN01C.cbl:164-187}) does the lookups even after the READ that reached the end of
 *       DALYTRAN: the READ ... INTO moved nothing, so the card number of the last record is looked up a second time
 *       (the last six lines of {@code references/cases/CBTRN01C/s6-contract/sysout.txt}).</li>
 *   <li>9000-DALYTRAN-CLOSE, on a CLOSE that fails, DISPLAYs 'ERROR CLOSING CUSTOMER FILE' and shows CUSTFILE-STATUS,
 *       not DALYTRAN-STATUS ({@code CBTRN01C.cbl:372-373}).</li>
 * </ul>
 *
 * <p>Paragraph names are the COBOL ones. DALYTRAN is a {@link SequentialFile} of the shared core; TRANFILE, the
 * transaction master of this context, an {@link IndexedFile} over {@link TransactionFiles#transact}; XREFFILE,
 * CARDFILE (context cards) and ACCTFILE, CUSTFILE (context accounts) are files of another context, declared from their
 * {@code api} ({@link IndexedFile#randomInput}). Z-DISPLAY-IO-STATUS and Z-ABEND-PROGRAM are those of
 * {@link BatchParagraphs}.
 */
public final class CBTRN01C implements BatchProgram {

    /** DALYTRAN-RECORD of CVTRA06Y ({@code legacy/app/cpy/CVTRA06Y.cpy:4-18}), 350 bytes. */
    private static final RecordLayout DALYTRAN_RECORD = RecordLayout.of("CVTRA06Y:DALYTRAN-RECORD");
    private static final RecordLayout.Element DALYTRAN_ID = DALYTRAN_RECORD.element("DALYTRAN-ID");
    private static final RecordLayout.Element DALYTRAN_CARD_NUM = DALYTRAN_RECORD.element("DALYTRAN-CARD-NUM");

    /** FD-TRAN-RECORD of DALYTRAN-FILE: FD-TRAN-ID X(16) and FD-CUST-DATA X(334) ({@code CBTRN01C.cbl:67-69}). */
    private static final int FD_TRAN_RECORD_LENGTH = 16 + 334;

    @Override
    public String name() {
        return "CBTRN01C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE of one execution ({@code CBTRN01C.cbl:96-151}). */
    private static final class Run {

        private final JobStep step;
        // FILE-CONTROL, CBTRN01C.cbl:29-62
        private final SequentialFile dalytranFile;                          // DALYTRAN-FILE, SEQUENTIAL
        private final IndexedFile<Long, Customer> customerFile;             // CUSTOMER-FILE, RANDOM, only opened
        private final IndexedFile<String, CardCrossReference> xrefFile;     // XREF-FILE, RANDOM by FD-XREF-CARD-NUM
        private final IndexedFile<String, Card> cardFile;                   // CARD-FILE, RANDOM, only opened
        private final IndexedFile<Long, Account> accountFile;               // ACCOUNT-FILE, RANDOM by FD-ACCT-ID
        private final IndexedFile<String, Transaction> transactFile;        // TRANSACT-FILE, RANDOM, only opened

        // DALYTRAN-RECORD (CVTRA06Y): the 350 characters a DISPLAY shows; no VALUE, so spaces as the reference
        // runtime initialises an alphanumeric group (DALYTRAN-CAT-CD and the numbers are never shown before a READ)
        private String dalytranRecord = Text.spaces(DALYTRAN_RECORD.length());
        private String dalytranStatus = "  ";      // DALYTRAN-STATUS X(2)
        private String custfileStatus = "  ";      // CUSTFILE-STATUS X(2)
        // CARD-XREF-RECORD (CVACT03Y)
        private String xrefCardNum = Text.spaces(16);   // XREF-CARD-NUM X(16)
        private long xrefCustId;                   // XREF-CUST-ID 9(09)
        private long xrefAcctId;                   // XREF-ACCT-ID 9(11)
        private String xreffileStatus = "  ";      // XREFFILE-STATUS X(2)
        private String cardfileStatus = "  ";      // CARDFILE-STATUS X(2)
        // ACCOUNT-RECORD (CVACT01Y): only ACCT-ID is used
        private long acctId;                       // ACCT-ID 9(11)
        private Account accountRecord;             // the rest of ACCOUNT-RECORD, filled by READ ... INTO, never used
        private String acctfileStatus = "  ";      // ACCTFILE-STATUS X(2)
        private String tranfileStatus = "  ";      // TRANFILE-STATUS X(2)
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private int applResult;                    // APPL-RESULT S9(9) COMP
        private String endOfDailyTransFile = "N";  // END-OF-DAILY-TRANS-FILE X(01) VALUE 'N'
        private int wsXrefReadStatus;              // WS-XREF-READ-STATUS 9(04)
        private int wsAcctReadStatus;              // WS-ACCT-READ-STATUS 9(04)

        Run(JobStep step) {
            this.step = step;
            this.dalytranFile = SequentialFile.fixed(step, "DALYTRAN", FD_TRAN_RECORD_LENGTH);
            this.customerFile = IndexedFile.randomInput(step, "CUSTFILE");
            this.xrefFile = IndexedFile.randomInput(step, "XREFFILE",
                    CardCrossReferences.inBatch(step.database())::readByCardNumber);
            this.cardFile = IndexedFile.randomInput(step, "CARDFILE");
            this.accountFile = IndexedFile.randomInput(step, "ACCTFILE",
                    Accounts.inBatch(step.database())::readByAccountId);
            this.transactFile = IndexedFile.of(step, TransactionFiles.transact(step.database(), "TRANFILE"),
                    AccessMode.RANDOM, Transaction::transactionId);
        }

        private boolean applAok() {                // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** MAIN-PARA, {@code CBTRN01C.cbl:155-197}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBTRN01C");
            dalytranOpen0000();
            custfileOpen0100();
            xreffileOpen0200();
            cardfileOpen0300();
            acctfileOpen0400();
            tranfileOpen0500();

            while (!endOfDailyTransFile.equals("Y")) {
                if (endOfDailyTransFile.equals("N")) {
                    dalytranGetNext1000();
                    if (endOfDailyTransFile.equals("N")) {
                        display(dalytranRecord);   // DISPLAY DALYTRAN-RECORD
                    }
                    // from here on, also after the READ that reached the end (CBTRN01C.cbl:170-185)
                    wsXrefReadStatus = 0;
                    xrefCardNum = dalytranCardNum();   // MOVE DALYTRAN-CARD-NUM TO XREF-CARD-NUM
                    lookupXref2000();
                    if (wsXrefReadStatus == 0) {
                        wsAcctReadStatus = 0;
                        acctId = xrefAcctId;       // MOVE XREF-ACCT-ID TO ACCT-ID
                        readAccount3000();
                        if (wsAcctReadStatus != 0) {
                            display("ACCOUNT " + NumericDisplay.unsigned(acctId, 11) + " NOT FOUND");
                        }
                    } else {
                        display("CARD NUMBER " + dalytranCardNum()
                                + " COULD NOT BE VERIFIED. SKIPPING TRANSACTION ID-" + dalytranId());
                    }
                }
            }

            dalytranClose9000();
            custfileClose9100();
            xreffileClose9200();
            cardfileClose9300();
            acctfileClose9400();
            tranfileClose9500();

            display("END OF EXECUTION OF PROGRAM CBTRN01C");

            return 0;                              // GOBACK; RETURN-CODE is never set
        }

        /** 1000-DALYTRAN-GET-NEXT, {@code CBTRN01C.cbl:202-225}. */
        private void dalytranGetNext1000() {
            dalytranStatus = dalytranFile.read();  // READ DALYTRAN-FILE INTO DALYTRAN-RECORD
            dalytranFile.recordRead().ifPresent(r -> dalytranRecord = CodePage.CP037.decode(r));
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
                    endOfDailyTransFile = "Y";
                } else {
                    display("ERROR READING DAILY TRANSACTION FILE");
                    ioStatus = dalytranStatus;
                    zDisplayIoStatus();
                    zAbendProgram();
                }
            }
        }

        /** 2000-LOOKUP-XREF, {@code CBTRN01C.cbl:227-239}. */
        private void lookupXref2000() {
            // MOVE XREF-CARD-NUM TO FD-XREF-CARD-NUM; READ XREF-FILE RECORD INTO CARD-XREF-RECORD KEY IS FD-XREF-CARD-NUM
            xreffileStatus = xrefFile.read(xrefCardNum);
            if (FileStatus.invalidKey(xreffileStatus)) {      // INVALID KEY: nothing moved INTO the record
                display("INVALID CARD NUMBER FOR XREF");
                wsXrefReadStatus = 4;
            } else if (FileStatus.notInvalidKey(xreffileStatus)) {   // NOT INVALID KEY
                xrefFile.recordRead().ifPresent(x -> {     // the INTO; nothing when a forced answer read nothing
                    xrefCardNum = x.cardNumber();
                    xrefCustId = x.customerId();
                    xrefAcctId = x.accountId();
                });
                display("SUCCESSFUL READ OF XREF");
                display("CARD NUMBER: " + xrefCardNum);
                display("ACCOUNT ID : " + NumericDisplay.unsigned(xrefAcctId, 11));
                display("CUSTOMER ID: " + NumericDisplay.unsigned(xrefCustId, 9));
            }
        }

        /** 3000-READ-ACCOUNT, {@code CBTRN01C.cbl:241-250}. */
        private void readAccount3000() {
            // MOVE ACCT-ID TO FD-ACCT-ID; READ ACCOUNT-FILE RECORD INTO ACCOUNT-RECORD KEY IS FD-ACCT-ID
            acctfileStatus = accountFile.read(acctId);
            if (FileStatus.invalidKey(acctfileStatus)) {      // INVALID KEY
                display("INVALID ACCOUNT NUMBER FOUND");
                wsAcctReadStatus = 4;
            } else if (FileStatus.notInvalidKey(acctfileStatus)) {   // NOT INVALID KEY
                accountFile.recordRead().ifPresent(a -> accountRecord = a);
                display("SUCCESSFUL READ OF ACCOUNT FILE");
            }
        }

        /** 0000-DALYTRAN-OPEN, {@code CBTRN01C.cbl:252-268}. */
        private void dalytranOpen0000() {
            applResult = 8;
            dalytranStatus = dalytranFile.open(OpenMode.INPUT);
            openOutcome(dalytranStatus, "ERROR OPENING DAILY TRANSACTION FILE");
        }

        /** 0100-CUSTFILE-OPEN, {@code CBTRN01C.cbl:271-287}. */
        private void custfileOpen0100() {
            applResult = 8;
            custfileStatus = customerFile.open(OpenMode.INPUT);
            openOutcome(custfileStatus, "ERROR OPENING CUSTOMER FILE");
        }

        /** 0200-XREFFILE-OPEN, {@code CBTRN01C.cbl:289-305}. */
        private void xreffileOpen0200() {
            applResult = 8;
            xreffileStatus = xrefFile.open(OpenMode.INPUT);
            openOutcome(xreffileStatus, "ERROR OPENING CROSS REF FILE");
        }

        /** 0300-CARDFILE-OPEN, {@code CBTRN01C.cbl:307-323}. */
        private void cardfileOpen0300() {
            applResult = 8;
            cardfileStatus = cardFile.open(OpenMode.INPUT);
            openOutcome(cardfileStatus, "ERROR OPENING CARD FILE");
        }

        /** 0400-ACCTFILE-OPEN, {@code CBTRN01C.cbl:325-341}. */
        private void acctfileOpen0400() {
            applResult = 8;
            acctfileStatus = accountFile.open(OpenMode.INPUT);
            openOutcome(acctfileStatus, "ERROR OPENING ACCOUNT FILE");
        }

        /** 0500-TRANFILE-OPEN, {@code CBTRN01C.cbl:343-359}. */
        private void tranfileOpen0500() {
            applResult = 8;
            tranfileStatus = transactFile.open(OpenMode.INPUT);
            openOutcome(tranfileStatus, "ERROR OPENING TRANSACTION FILE");
        }

        /**
         * The body every OPEN paragraph repeats after its OPEN ({@code CBTRN01C.cbl:256-267}): APPL-RESULT 0 on '00',
         * 12 otherwise; unless APPL-AOK, the message, the file's own status into IO-STATUS, Z-DISPLAY-IO-STATUS and
         * Z-ABEND-PROGRAM.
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
                zDisplayIoStatus();
                zAbendProgram();
            }
        }

        /**
         * 9000-DALYTRAN-CLOSE, {@code CBTRN01C.cbl:361-377}: on a failed CLOSE of DALYTRAN it shows the message of the
         * customer file and CUSTFILE-STATUS, as the source does (a copy-paste in the legacy, kept).
         */
        private void dalytranClose9000() {
            applResult = 8;                        // ADD 8 TO ZERO GIVING APPL-RESULT
            dalytranStatus = dalytranFile.close();
            closeOutcome(dalytranStatus, "ERROR CLOSING CUSTOMER FILE", custfileStatus);
        }

        /** 9100-CUSTFILE-CLOSE, {@code CBTRN01C.cbl:379-395}. */
        private void custfileClose9100() {
            applResult = 8;
            custfileStatus = customerFile.close();
            closeOutcome(custfileStatus, "ERROR CLOSING CUSTOMER FILE", custfileStatus);
        }

        /** 9200-XREFFILE-CLOSE, {@code CBTRN01C.cbl:397-413}. */
        private void xreffileClose9200() {
            applResult = 8;
            xreffileStatus = xrefFile.close();
            closeOutcome(xreffileStatus, "ERROR CLOSING CROSS REF FILE", xreffileStatus);
        }

        /** 9300-CARDFILE-CLOSE, {@code CBTRN01C.cbl:415-431}. */
        private void cardfileClose9300() {
            applResult = 8;
            cardfileStatus = cardFile.close();
            closeOutcome(cardfileStatus, "ERROR CLOSING CARD FILE", cardfileStatus);
        }

        /** 9400-ACCTFILE-CLOSE, {@code CBTRN01C.cbl:433-449}. */
        private void acctfileClose9400() {
            applResult = 8;
            acctfileStatus = accountFile.close();
            closeOutcome(acctfileStatus, "ERROR CLOSING ACCOUNT FILE", acctfileStatus);
        }

        /** 9500-TRANFILE-CLOSE, {@code CBTRN01C.cbl:451-467}. */
        private void tranfileClose9500() {
            applResult = 8;
            tranfileStatus = transactFile.close();
            closeOutcome(tranfileStatus, "ERROR CLOSING TRANSACTION FILE", tranfileStatus);
        }

        /**
         * The body every CLOSE paragraph repeats after its CLOSE: APPL-RESULT 0 on the closed file's '00', 12
         * otherwise; unless APPL-AOK, the message, {@code shownStatus} into IO-STATUS, Z-DISPLAY-IO-STATUS and
         * Z-ABEND-PROGRAM.
         */
        private void closeOutcome(String fileStatus, String message, String shownStatus) {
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
                zDisplayIoStatus();
                zAbendProgram();
            }
        }

        /** Z-ABEND-PROGRAM, {@code CBTRN01C.cbl:469-473}. */
        private void zAbendProgram() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** Z-DISPLAY-IO-STATUS, {@code CBTRN01C.cbl:476-489}. */
        private void zDisplayIoStatus() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        /** DALYTRAN-ID X(16) of DALYTRAN-RECORD. */
        private String dalytranId() {
            return DALYTRAN_RECORD.field(dalytranRecord, DALYTRAN_ID);
        }

        /** DALYTRAN-CARD-NUM X(16) of DALYTRAN-RECORD. */
        private String dalytranCardNum() {
            return DALYTRAN_RECORD.field(dalytranRecord, DALYTRAN_CARD_NUM);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }
}
