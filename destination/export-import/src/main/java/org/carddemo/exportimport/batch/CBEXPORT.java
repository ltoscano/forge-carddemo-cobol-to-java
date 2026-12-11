package org.carddemo.exportimport.batch;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.api.Customers;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.cards.api.Cards;
import org.carddemo.exportimport.data.ExportFiles;
import org.carddemo.exportimport.data.ExportRecord;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.api.Transactions;

/**
 * CBEXPORT, "Export Customer Data for Branch Migration" ({@code legacy/app/cbl/CBEXPORT.cbl}): reads five indexed files
 * of other contexts in key order, one after the other (CUSTFILE, ACCTFILE, XREFFILE, TRANSACT, CARDFILE, all
 * ORGANIZATION INDEXED, ACCESS SEQUENTIAL, {@code :35-63}), and for every record read writes one 500-byte EXPORT-RECORD
 * ({@code legacy/app/cpy/CVEXPORT.cpy}) to the export file EXPFILE (INDEXED, ACCESS SEQUENTIAL, RECORD KEY
 * EXPORT-SEQUENCE-NUM, {@code :65-69}): type C, A, X, T or D, the 26-character timestamp built once at the start, a
 * sequence number that grows by one over the whole run, branch '0001', region 'NORTH', and the fields of the record read
 * moved to the reading of EXPORT-RECORD-DATA its type names ({@link ExportRecordData}). Nothing is validated or
 * filtered. At the end every file is closed, with no status tested ({@code :556-561}), and six counters are DISPLAYed.
 *
 * <p>An OPEN, READ or WRITE that does not answer '00' (a READ also '10') DISPLAYs the FILE STATUS and PERFORMs
 * 9999-ABEND-PROGRAM: DISPLAY 'CBEXPORT: ABENDING PROGRAM' and CALL 'CEE3ABD' with no arguments ({@code :576-579}). A
 * record already written stays written. Started by job CBEXPORT.
 *
 * <p>Paragraph names are the COBOL ones. The five input files belong to contexts accounts, cards and transactions and are
 * declared from their {@code api} browses ({@link IndexedFile#sequentialInput}, decision AIR1); EXPFILE is an
 * {@link IndexedFile} on the export file of this context ({@link ExportFiles#exportData}), written through
 * {@link ExportRecord} (decision X2).
 */
public final class CBEXPORT implements BatchProgram {

    private static final String CUSTFILE = "CUSTFILE";
    private static final String ACCTFILE = "ACCTFILE";
    private static final String XREFFILE = "XREFFILE";
    private static final String TRANSACT = "TRANSACT";
    private static final String CARDFILE = "CARDFILE";
    private static final String EXPFILE = "EXPFILE";

    /** EXPORT-RECORD of CVEXPORT ({@code legacy/app/cpy/CVEXPORT.cpy:9-19}), 500 bytes, and its header fields. */
    static final int EXPORT_RECORD_LENGTH = 500;
    static final int EXPORT_REC_TYPE_OFFSET = 0;             // X(1)
    static final int EXPORT_TIMESTAMP_OFFSET = 1;            // X(26)
    static final int EXPORT_TIMESTAMP_LENGTH = 26;
    static final int EXPORT_SEQUENCE_NUM_OFFSET = 27;        // 9(9) COMP
    static final int EXPORT_BRANCH_ID_OFFSET = 31;           // X(4)
    static final int EXPORT_REGION_CODE_OFFSET = 35;         // X(5)
    static final int EXPORT_RECORD_DATA_OFFSET = 40;         // X(460)
    private static final FieldType EXPORT_SEQUENCE_NUM = FieldType.of("9(9)", Usage.COMP);

    /** WS-EXPORT-DATE X(10), WS-EXPORT-TIME X(08), WS-FORMATTED-TIMESTAMP X(26) ({@code CBEXPORT.cbl:120-122}). */
    private static final int WS_EXPORT_DATE_LENGTH = 10;
    private static final int WS_EXPORT_TIME_LENGTH = 8;
    private static final int WS_FORMATTED_TIMESTAMP_LENGTH = 26;

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final byte EBCDIC_SPACE = 0x40;

    @Override
    public String name() {
        return "CBEXPORT";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).mainProcessing0000();
    }

    /** The FILE SECTION and WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final IndexedFile<Void, Customer> customerInput;              // CUSTOMER-INPUT (CBEXPORT.cbl:35-39)
        private final IndexedFile<Void, Account> accountInput;                // ACCOUNT-INPUT (:41-45)
        private final IndexedFile<Void, CardCrossReference> xrefInput;        // XREF-INPUT (:47-51)
        private final IndexedFile<Void, Transaction> transactionInput;        // TRANSACTION-INPUT (:53-57)
        private final IndexedFile<Void, Card> cardInput;                      // CARD-INPUT (:59-63)
        private final IndexedFile<Long, ExportRecord> exportOutput;           // EXPORT-OUTPUT (:65-69)

        // FILE SECTION record areas of the inputs (:74-87): the record the last READ returned
        private Customer customerRecord;          // CUSTOMER-RECORD (COPY CVCUS01Y)
        private Account accountRecord;            // ACCOUNT-RECORD (COPY CVACT01Y)
        private CardCrossReference cardXrefRecord; // CARD-XREF-RECORD (COPY CVACT03Y)
        private Transaction tranRecord;           // TRAN-RECORD (COPY CVTRA05Y)
        private Card cardRecord;                  // CARD-RECORD (COPY CVACT02Y)

        // WORKING-STORAGE (:96-144). Fields with no VALUE clause hold LOW-VALUES until written (RA3).
        private final byte[] exportRecord = new byte[EXPORT_RECORD_LENGTH];   // EXPORT-RECORD (COPY CVEXPORT)
        private String wsCustomerStatus = "  ";      // WS-CUSTOMER-STATUS X(02)
        private String wsAccountStatus = "  ";       // WS-ACCOUNT-STATUS X(02)
        private String wsXrefStatus = "  ";          // WS-XREF-STATUS X(02)
        private String wsTransactionStatus = "  ";   // WS-TRANSACTION-STATUS X(02)
        private String wsCardStatus = "  ";          // WS-CARD-STATUS X(02)
        private String wsExportStatus = "  ";        // WS-EXPORT-STATUS X(02)
        private String wsExportDate = Text.lowValues(WS_EXPORT_DATE_LENGTH);                    // WS-EXPORT-DATE X(10)
        private String wsExportTime = Text.lowValues(WS_EXPORT_TIME_LENGTH);                    // WS-EXPORT-TIME X(08)
        private String wsFormattedTimestamp = Text.lowValues(WS_FORMATTED_TIMESTAMP_LENGTH);    // WS-FORMATTED-TIMESTAMP X(26)
        private long wsSequenceCounter;              // WS-SEQUENCE-COUNTER 9(09) VALUE 0
        private String wsCurrentDate;                // WS-CURRENT-DATE: WS-CURR-YEAR 9(04), -MONTH 9(02), -DAY 9(02)
        private String wsCurrentTime;                // WS-CURRENT-TIME: WS-CURR-HOUR, -MINUTE, -SECOND, -HUNDREDTH 9(02)
        private long wsCustomerRecordsExported;      // WS-CUSTOMER-RECORDS-EXPORTED 9(09) VALUE 0
        private long wsAccountRecordsExported;       // WS-ACCOUNT-RECORDS-EXPORTED 9(09) VALUE 0
        private long wsXrefRecordsExported;          // WS-XREF-RECORDS-EXPORTED 9(09) VALUE 0
        private long wsTranRecordsExported;          // WS-TRAN-RECORDS-EXPORTED 9(09) VALUE 0
        private long wsCardRecordsExported;          // WS-CARD-RECORDS-EXPORTED 9(09) VALUE 0
        private long wsTotalRecordsExported;         // WS-TOTAL-RECORDS-EXPORTED 9(09) VALUE 0

        Run(JobStep step) {
            this.step = step;
            this.customerInput = IndexedFile.sequentialInput(step, CUSTFILE,
                    Customers.inBatch(step.database())::browseByCustomerId);
            this.accountInput = IndexedFile.sequentialInput(step, ACCTFILE,
                    Accounts.inBatch(step.database())::browseByAccountId);
            this.xrefInput = IndexedFile.sequentialInput(step, XREFFILE,
                    CardCrossReferences.inBatch(step.database())::browseByCardNumber);
            this.transactionInput = IndexedFile.sequentialInput(step, TRANSACT,
                    Transactions.inBatch(step.database())::browseByTransactionId);
            this.cardInput = IndexedFile.sequentialInput(step, CARDFILE,
                    Cards.inBatch(step.database())::browseByCardNumber);
            this.exportOutput = IndexedFile.of(step, ExportFiles.exportData(step.database(), EXPFILE),
                    AccessMode.SEQUENTIAL, ExportRecord::sequenceNum);
        }

        /** 0000-MAIN-PROCESSING, {@code CBEXPORT.cbl:149-158}. */
        int mainProcessing0000() {
            initialize1000();
            exportCustomers2000();
            exportAccounts3000();
            exportXrefs4000();
            exportTransactions5000();
            exportCards5500();
            finalize6000();
            return 0;                                // GOBACK; RETURN-CODE is never set
        }

        /** 1000-INITIALIZE, {@code CBEXPORT.cbl:161-169}. */
        private void initialize1000() {
            display("CBEXPORT: Starting Customer Data Export");

            generateTimestamp1050();
            openFiles1100();

            display("CBEXPORT: Export Date: " + wsExportDate);
            display("CBEXPORT: Export Time: " + wsExportTime);
        }

        /**
         * 1050-GENERATE-TIMESTAMP, {@code CBEXPORT.cbl:172-195}. ACCEPT ... FROM DATE YYYYMMDD and FROM TIME
         * (hhmmsshh) read the clock of the step, each once. The third STRING writes 22 characters into the X(26)
         * field and STRING does not pad: positions 23-26 keep what the field held, LOW-VALUES (RA3).
         */
        private void generateTimestamp1050() {
            wsCurrentDate = Functions.currentDate(step.clock()).substring(0, 8);     // ACCEPT WS-CURRENT-DATE FROM DATE YYYYMMDD
            wsCurrentTime = Functions.currentDate(step.clock()).substring(8, 16);    // ACCEPT WS-CURRENT-TIME FROM TIME

            wsExportDate = StringStatement.string()
                    .delimitedBySize(wsCurrYear(), "-", wsCurrMonth(), "-", wsCurrDay())
                    .into(wsExportDate);

            wsExportTime = StringStatement.string()
                    .delimitedBySize(wsCurrHour(), ":", wsCurrMinute(), ":", wsCurrSecond())
                    .into(wsExportTime);

            wsFormattedTimestamp = StringStatement.string()
                    .delimitedBySize(wsExportDate, " ", wsExportTime, ".00")
                    .into(wsFormattedTimestamp);
        }

        /** 1100-OPEN-FILES, {@code CBEXPORT.cbl:198-240}. */
        private void openFiles1100() {
            wsCustomerStatus = customerInput.open(OpenMode.INPUT);
            if (!wsCustomerStatus.equals("00")) {
                display("ERROR: Cannot open CUSTOMER-INPUT, Status: " + wsCustomerStatus);
                abendProgram9999();
            }

            wsAccountStatus = accountInput.open(OpenMode.INPUT);
            if (!wsAccountStatus.equals("00")) {
                display("ERROR: Cannot open ACCOUNT-INPUT, Status: " + wsAccountStatus);
                abendProgram9999();
            }

            wsXrefStatus = xrefInput.open(OpenMode.INPUT);
            if (!wsXrefStatus.equals("00")) {
                display("ERROR: Cannot open XREF-INPUT, Status: " + wsXrefStatus);
                abendProgram9999();
            }

            wsTransactionStatus = transactionInput.open(OpenMode.INPUT);
            if (!wsTransactionStatus.equals("00")) {
                display("ERROR: Cannot open TRANSACTION-INPUT, Status: " + wsTransactionStatus);
                abendProgram9999();
            }

            wsCardStatus = cardInput.open(OpenMode.INPUT);
            if (!wsCardStatus.equals("00")) {
                display("ERROR: Cannot open CARD-INPUT, Status: " + wsCardStatus);
                abendProgram9999();
            }

            wsExportStatus = exportOutput.open(OpenMode.OUTPUT);
            if (!wsExportStatus.equals("00")) {
                display("ERROR: Cannot open EXPORT-OUTPUT, Status: " + wsExportStatus);
                abendProgram9999();
            }
        }

        // ------------------------------------------------------------------ customers

        /** 2000-EXPORT-CUSTOMERS, {@code CBEXPORT.cbl:243-255}. */
        private void exportCustomers2000() {
            display("CBEXPORT: Processing customer records");

            readCustomerRecord2100();

            while (!wsCustomerStatus.equals("10")) {     // PERFORM UNTIL WS-CUSTOMER-EOF
                createCustomerExpRec2200();
                readCustomerRecord2100();
            }

            display(Display.line("CBEXPORT: Customers exported: ", counter(wsCustomerRecordsExported)));
        }

        /** 2100-READ-CUSTOMER-RECORD, {@code CBEXPORT.cbl:258-266}. */
        private void readCustomerRecord2100() {
            wsCustomerStatus = customerInput.read();
            customerInput.recordRead().ifPresent(r -> customerRecord = r);

            if (!wsCustomerStatus.equals("00") && !wsCustomerStatus.equals("10")) {
                display("ERROR: Reading CUSTOMER-INPUT, Status: " + wsCustomerStatus);
                abendProgram9999();
            }
        }

        /** 2200-CREATE-CUSTOMER-EXP-REC, {@code CBEXPORT.cbl:269-310}. */
        private void createCustomerExpRec2200() {
            initializeExportRecord(exportRecord);
            setCommonFields("C");
            moveCustomerFields(exportRecord, customerRecord);
            writeExportRecord();
            wsCustomerRecordsExported = add1(wsCustomerRecordsExported);
            wsTotalRecordsExported = add1(wsTotalRecordsExported);
        }

        // ------------------------------------------------------------------ accounts

        /** 3000-EXPORT-ACCOUNTS, {@code CBEXPORT.cbl:312-324}. */
        private void exportAccounts3000() {
            display("CBEXPORT: Processing account records");

            readAccountRecord3100();

            while (!wsAccountStatus.equals("10")) {      // PERFORM UNTIL WS-ACCOUNT-EOF
                createAccountExpRec3200();
                readAccountRecord3100();
            }

            display(Display.line("CBEXPORT: Accounts exported: ", counter(wsAccountRecordsExported)));
        }

        /** 3100-READ-ACCOUNT-RECORD, {@code CBEXPORT.cbl:327-335}. */
        private void readAccountRecord3100() {
            wsAccountStatus = accountInput.read();
            accountInput.recordRead().ifPresent(r -> accountRecord = r);

            if (!wsAccountStatus.equals("00") && !wsAccountStatus.equals("10")) {
                display("ERROR: Reading ACCOUNT-INPUT, Status: " + wsAccountStatus);
                abendProgram9999();
            }
        }

        /** 3200-CREATE-ACCOUNT-EXP-REC, {@code CBEXPORT.cbl:338-373}. */
        private void createAccountExpRec3200() {
            initializeExportRecord(exportRecord);
            setCommonFields("A");
            moveAccountFields(exportRecord, accountRecord);
            writeExportRecord();
            wsAccountRecordsExported = add1(wsAccountRecordsExported);
            wsTotalRecordsExported = add1(wsTotalRecordsExported);
        }

        // ------------------------------------------------------------------ cross-references

        /** 4000-EXPORT-XREFS, {@code CBEXPORT.cbl:376-388}. */
        private void exportXrefs4000() {
            display("CBEXPORT: Processing cross-reference records");

            readXrefRecord4100();

            while (!wsXrefStatus.equals("10")) {         // PERFORM UNTIL WS-XREF-EOF
                createXrefExportRecord4200();
                readXrefRecord4100();
            }

            display(Display.line("CBEXPORT: Cross-references exported: ", counter(wsXrefRecordsExported)));
        }

        /** 4100-READ-XREF-RECORD, {@code CBEXPORT.cbl:391-399}. */
        private void readXrefRecord4100() {
            wsXrefStatus = xrefInput.read();
            xrefInput.recordRead().ifPresent(r -> cardXrefRecord = r);

            if (!wsXrefStatus.equals("00") && !wsXrefStatus.equals("10")) {
                display("ERROR: Reading XREF-INPUT, Status: " + wsXrefStatus);
                abendProgram9999();
            }
        }

        /** 4200-CREATE-XREF-EXPORT-RECORD, {@code CBEXPORT.cbl:402-428}. */
        private void createXrefExportRecord4200() {
            initializeExportRecord(exportRecord);
            setCommonFields("X");
            moveXrefFields(exportRecord, cardXrefRecord);
            writeExportRecord();
            wsXrefRecordsExported = add1(wsXrefRecordsExported);
            wsTotalRecordsExported = add1(wsTotalRecordsExported);
        }

        // ------------------------------------------------------------------ transactions

        /** 5000-EXPORT-TRANSACTIONS, {@code CBEXPORT.cbl:431-443}. */
        private void exportTransactions5000() {
            display("CBEXPORT: Processing transaction records");

            readTransactionRecord5100();

            while (!wsTransactionStatus.equals("10")) {  // PERFORM UNTIL WS-TRANSACTION-EOF
                createTranExpRec5200();
                readTransactionRecord5100();
            }

            display(Display.line("CBEXPORT: Transactions exported: ", counter(wsTranRecordsExported)));
        }

        /** 5100-READ-TRANSACTION-RECORD, {@code CBEXPORT.cbl:446-454}. */
        private void readTransactionRecord5100() {
            wsTransactionStatus = transactionInput.read();
            transactionInput.recordRead().ifPresent(r -> tranRecord = r);

            if (!wsTransactionStatus.equals("00") && !wsTransactionStatus.equals("10")) {
                display("ERROR: Reading TRANSACTION-INPUT, Status: " + wsTransactionStatus);
                abendProgram9999();
            }
        }

        /** 5200-CREATE-TRAN-EXP-REC, {@code CBEXPORT.cbl:457-493}. */
        private void createTranExpRec5200() {
            initializeExportRecord(exportRecord);
            setCommonFields("T");
            moveTransactionFields(exportRecord, tranRecord);
            writeExportRecord();
            wsTranRecordsExported = add1(wsTranRecordsExported);
            wsTotalRecordsExported = add1(wsTotalRecordsExported);
        }

        // ------------------------------------------------------------------ cards

        /** 5500-EXPORT-CARDS, {@code CBEXPORT.cbl:496-508}. */
        private void exportCards5500() {
            display("CBEXPORT: Processing card records");

            readCardRecord5600();

            while (!wsCardStatus.equals("10")) {         // PERFORM UNTIL WS-CARD-EOF
                createCardExportRecord5700();
                readCardRecord5600();
            }

            display(Display.line("CBEXPORT: Cards exported: ", counter(wsCardRecordsExported)));
        }

        /** 5600-READ-CARD-RECORD, {@code CBEXPORT.cbl:511-519}. */
        private void readCardRecord5600() {
            wsCardStatus = cardInput.read();
            cardInput.recordRead().ifPresent(r -> cardRecord = r);

            if (!wsCardStatus.equals("00") && !wsCardStatus.equals("10")) {
                display("ERROR: Reading CARD-INPUT, Status: " + wsCardStatus);
                abendProgram9999();
            }
        }

        /** 5700-CREATE-CARD-EXPORT-RECORD, {@code CBEXPORT.cbl:522-551}. */
        private void createCardExportRecord5700() {
            initializeExportRecord(exportRecord);
            setCommonFields("D");
            moveCardFields(exportRecord, cardRecord);
            writeExportRecord();
            wsCardRecordsExported = add1(wsCardRecordsExported);
            wsTotalRecordsExported = add1(wsTotalRecordsExported);
        }

        // ------------------------------------------------------------------ end

        /** 6000-FINALIZE, {@code CBEXPORT.cbl:554-573}: no CLOSE status is tested. */
        private void finalize6000() {
            customerInput.close();
            accountInput.close();
            xrefInput.close();
            transactionInput.close();
            cardInput.close();
            exportOutput.close();

            display("CBEXPORT: Export completed");
            display(Display.line("CBEXPORT: Customers Exported: ", counter(wsCustomerRecordsExported)));
            display(Display.line("CBEXPORT: Accounts Exported: ", counter(wsAccountRecordsExported)));
            display(Display.line("CBEXPORT: XRefs Exported: ", counter(wsXrefRecordsExported)));
            display(Display.line("CBEXPORT: Transactions Exported: ", counter(wsTranRecordsExported)));
            display(Display.line("CBEXPORT: Cards Exported: ", counter(wsCardRecordsExported)));
            display(Display.line("CBEXPORT: Total Records Exported: ", counter(wsTotalRecordsExported)));
        }

        /**
         * 9999-ABEND-PROGRAM, {@code CBEXPORT.cbl:576-579}: its own text, and CALL 'CEE3ABD' with no USING. The platform
         * offers the call with its two arguments only ({@code Platform#abend}); the program passes 0 and 0, which are not
         * in the source, as CBIMPORT does (decision CBI1).
         */
        private void abendProgram9999() {
            display("CBEXPORT: ABENDING PROGRAM");
            throw step.platform().abend(0, 0);
        }

        /**
         * The statements every create paragraph opens with after INITIALIZE ({@code CBEXPORT.cbl:274-279}, and the same
         * six lines at {@code :343-348, :407-412, :462-467, :527-532}): MOVE the type, MOVE WS-FORMATTED-TIMESTAMP TO
         * EXPORT-TIMESTAMP, ADD 1 TO WS-SEQUENCE-COUNTER (9(09), no ON SIZE ERROR), MOVE it TO EXPORT-SEQUENCE-NUM,
         * MOVE '0001' TO EXPORT-BRANCH-ID, MOVE 'NORTH' TO EXPORT-REGION-CODE.
         */
        private void setCommonFields(String recType) {
            putText(exportRecord, EXPORT_REC_TYPE_OFFSET, recType, 1);
            putText(exportRecord, EXPORT_TIMESTAMP_OFFSET, wsFormattedTimestamp, EXPORT_TIMESTAMP_LENGTH);
            wsSequenceCounter = add1(wsSequenceCounter);
            put(exportRecord, EXPORT_SEQUENCE_NUM_OFFSET,
                    CODEC.encode(EXPORT_SEQUENCE_NUM, BigDecimal.valueOf(wsSequenceCounter)));
            putText(exportRecord, EXPORT_BRANCH_ID_OFFSET, "0001", 4);
            putText(exportRecord, EXPORT_REGION_CODE_OFFSET, "NORTH", 5);
        }

        /**
         * WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD, and the status test that follows it in every create paragraph
         * ({@code CBEXPORT.cbl:301-307}, {@code :364-370}, {@code :419-425}, {@code :484-490}, {@code :542-548}).
         */
        private void writeExportRecord() {
            wsExportStatus = exportOutput.write(ExportRecord.of(exportRecord));

            if (!wsExportStatus.equals("00")) {
                display("ERROR: Writing export record, Status: " + wsExportStatus);
                abendProgram9999();
            }
        }

        private String wsCurrYear() {
            return wsCurrentDate.substring(0, 4);
        }

        private String wsCurrMonth() {
            return wsCurrentDate.substring(4, 6);
        }

        private String wsCurrDay() {
            return wsCurrentDate.substring(6, 8);
        }

        private String wsCurrHour() {
            return wsCurrentTime.substring(0, 2);
        }

        private String wsCurrMinute() {
            return wsCurrentTime.substring(2, 4);
        }

        private String wsCurrSecond() {
            return wsCurrentTime.substring(4, 6);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    // ---------------------------------------------------------------------- EXPORT-RECORD

    /**
     * INITIALIZE EXPORT-RECORD ({@code CBEXPORT.cbl:271}): every elementary item of the first definition gets SPACES
     * (alphanumeric) or ZERO (numeric); items under a REDEFINES are left out, so EXPORT-TIMESTAMP is X(26) of spaces and
     * EXPORT-RECORD-DATA X(460) of spaces ({@code CVEXPORT.cpy:10-19}): the FILLERs of the five readings hold spaces.
     */
    static void initializeExportRecord(byte[] exportRecord) {
        Arrays.fill(exportRecord, EBCDIC_SPACE);
        put(exportRecord, EXPORT_SEQUENCE_NUM_OFFSET, CODEC.encode(EXPORT_SEQUENCE_NUM, BigDecimal.ZERO));
    }

    /** The MOVEs of 2200-CREATE-CUSTOMER-EXP-REC ({@code CBEXPORT.cbl:282-299}) into EXPORT-CUSTOMER-DATA. */
    static void moveCustomerFields(byte[] exportRecord, Customer c) {
        Map<String, ExportRecordData.Field> r = ExportRecordData.CUSTOMER;
        moveNumber(exportRecord, r, "EXP-CUST-ID", c.customerId());                         // CUST-ID 9(09)
        moveText(exportRecord, r, "EXP-CUST-FIRST-NAME", c.firstName());
        moveText(exportRecord, r, "EXP-CUST-MIDDLE-NAME", c.middleName());
        moveText(exportRecord, r, "EXP-CUST-LAST-NAME", c.lastName());
        moveText(exportRecord, r, "EXP-CUST-ADDR-LINE(1)", c.addressLine1());
        moveText(exportRecord, r, "EXP-CUST-ADDR-LINE(2)", c.addressLine2());
        moveText(exportRecord, r, "EXP-CUST-ADDR-LINE(3)", c.addressLine3());
        moveText(exportRecord, r, "EXP-CUST-ADDR-STATE-CD", c.stateCode());
        moveText(exportRecord, r, "EXP-CUST-ADDR-COUNTRY-CD", c.countryCode());
        moveText(exportRecord, r, "EXP-CUST-ADDR-ZIP", c.addressZip());
        moveText(exportRecord, r, "EXP-CUST-PHONE-NUM(1)", c.phoneNumber1());
        moveText(exportRecord, r, "EXP-CUST-PHONE-NUM(2)", c.phoneNumber2());
        moveNumber(exportRecord, r, "EXP-CUST-SSN", c.ssn());                               // CUST-SSN 9(09)
        moveText(exportRecord, r, "EXP-CUST-GOVT-ISSUED-ID", c.governmentIssuedId());
        moveText(exportRecord, r, "EXP-CUST-DOB-YYYY-MM-DD", c.dateOfBirth());
        moveText(exportRecord, r, "EXP-CUST-EFT-ACCOUNT-ID", c.eftAccountId());
        moveText(exportRecord, r, "EXP-CUST-PRI-CARD-HOLDER-IND", c.primaryCardHolderIndicator());
        moveNumber(exportRecord, r, "EXP-CUST-FICO-CREDIT-SCORE", c.ficoCreditScore());     // 9(03) to 9(03) COMP-3
    }

    /** The MOVEs of 3200-CREATE-ACCOUNT-EXP-REC ({@code CBEXPORT.cbl:351-362}) into EXPORT-ACCOUNT-DATA. */
    static void moveAccountFields(byte[] exportRecord, Account a) {
        Map<String, ExportRecordData.Field> r = ExportRecordData.ACCOUNT;
        moveNumber(exportRecord, r, "EXP-ACCT-ID", a.accountId());
        moveText(exportRecord, r, "EXP-ACCT-ACTIVE-STATUS", a.activeStatus());
        moveNumber(exportRecord, r, "EXP-ACCT-CURR-BAL", a.currentBalance());                // S9(10)V99 to COMP-3
        moveNumber(exportRecord, r, "EXP-ACCT-CREDIT-LIMIT", a.creditLimit());               // to zoned
        moveNumber(exportRecord, r, "EXP-ACCT-CASH-CREDIT-LIMIT", a.cashCreditLimit());      // to COMP-3
        moveText(exportRecord, r, "EXP-ACCT-OPEN-DATE", a.openDate());
        moveText(exportRecord, r, "EXP-ACCT-EXPIRAION-DATE", a.expirationDate());
        moveText(exportRecord, r, "EXP-ACCT-REISSUE-DATE", a.reissueDate());
        moveNumber(exportRecord, r, "EXP-ACCT-CURR-CYC-CREDIT", a.currentCycleCredit());     // to zoned
        moveNumber(exportRecord, r, "EXP-ACCT-CURR-CYC-DEBIT", a.currentCycleDebit());       // to COMP
        moveText(exportRecord, r, "EXP-ACCT-ADDR-ZIP", a.addressZip());
        moveText(exportRecord, r, "EXP-ACCT-GROUP-ID", a.groupId());
    }

    /** The MOVEs of 4200-CREATE-XREF-EXPORT-RECORD ({@code CBEXPORT.cbl:415-417}) into EXPORT-CARD-XREF-DATA. */
    static void moveXrefFields(byte[] exportRecord, CardCrossReference x) {
        Map<String, ExportRecordData.Field> r = ExportRecordData.CARD_XREF;
        moveText(exportRecord, r, "EXP-XREF-CARD-NUM", x.cardNumber());
        moveNumber(exportRecord, r, "EXP-XREF-CUST-ID", x.customerId());
        moveNumber(exportRecord, r, "EXP-XREF-ACCT-ID", x.accountId());                      // 9(11) to 9(11) COMP
    }

    /**
     * The MOVEs of 5200-CREATE-TRAN-EXP-REC ({@code CBEXPORT.cbl:470-482}) into EXPORT-TRANSACTION-DATA. TRAN-CAT-CD,
     * TRAN-AMT and TRAN-MERCHANT-ID are null when the record holds LOW-VALUES there (decision D15): see
     * {@link #moveNumber(byte[], Map, String, Number)}.
     */
    static void moveTransactionFields(byte[] exportRecord, Transaction t) {
        Map<String, ExportRecordData.Field> r = ExportRecordData.TRANSACTION;
        moveText(exportRecord, r, "EXP-TRAN-ID", t.transactionId());
        moveText(exportRecord, r, "EXP-TRAN-TYPE-CD", t.typeCode());
        moveNumber(exportRecord, r, "EXP-TRAN-CAT-CD", t.categoryCode());                    // 9(04) to 9(04)
        moveText(exportRecord, r, "EXP-TRAN-SOURCE", t.source());
        moveText(exportRecord, r, "EXP-TRAN-DESC", t.description());
        moveNumber(exportRecord, r, "EXP-TRAN-AMT", t.amount());                             // S9(09)V99 to COMP-3
        moveNumber(exportRecord, r, "EXP-TRAN-MERCHANT-ID", t.merchantId());                 // 9(09) to 9(09) COMP
        moveText(exportRecord, r, "EXP-TRAN-MERCHANT-NAME", t.merchantName());
        moveText(exportRecord, r, "EXP-TRAN-MERCHANT-CITY", t.merchantCity());
        moveText(exportRecord, r, "EXP-TRAN-MERCHANT-ZIP", t.merchantZip());
        moveText(exportRecord, r, "EXP-TRAN-CARD-NUM", t.cardNumber());
        moveText(exportRecord, r, "EXP-TRAN-ORIG-TS", t.originTimestamp());
        moveText(exportRecord, r, "EXP-TRAN-PROC-TS", t.processingTimestamp());
    }

    /** The MOVEs of 5700-CREATE-CARD-EXPORT-RECORD ({@code CBEXPORT.cbl:535-540}) into EXPORT-CARD-DATA. */
    static void moveCardFields(byte[] exportRecord, Card d) {
        Map<String, ExportRecordData.Field> r = ExportRecordData.CARD;
        moveText(exportRecord, r, "EXP-CARD-NUM", d.cardNumber());
        moveNumber(exportRecord, r, "EXP-CARD-ACCT-ID", d.accountId());                      // 9(11) to 9(11) COMP
        moveNumber(exportRecord, r, "EXP-CARD-CVV-CD", d.cvvCode());                         // 9(03) to 9(03) COMP
        moveText(exportRecord, r, "EXP-CARD-EMBOSSED-NAME", d.embossedName());
        moveText(exportRecord, r, "EXP-CARD-EXPIRAION-DATE", d.expirationDate());
        moveText(exportRecord, r, "EXP-CARD-ACTIVE-STATUS", d.activeStatus());
    }

    // ---------------------------------------------------------------------- MOVE into a reading

    /**
     * MOVE of an alphanumeric field of the record read to an alphanumeric field of the reading: padded with spaces or cut
     * on the right ({@link Text#move(String, int)}); every such pair in CBEXPORT has the same length on both sides.
     */
    private static void moveText(byte[] exportRecord, Map<String, ExportRecordData.Field> reading, String to, String value) {
        ExportRecordData.Field f = reading.get(to);
        putText(exportRecord, EXPORT_RECORD_DATA_OFFSET + f.offset(), value, f.length());
    }

    /**
     * MOVE of a numeric field of the record read (zoned, as the input copybooks declare every one) to a numeric field of
     * the reading (zoned, packed or binary): the value stored as {@link Store#move} leaves it, in the bytes of the target's
     * usage. Every such pair in CBEXPORT has the same digits and scale on both sides, so no digit is lost.
     *
     * <p>{@code null} is a field of the transaction master that holds LOW-VALUES (decision D15; the one such record of the
     * sample). Its X'00' bytes hold no number, and the MOVE leaves X'00' in every byte of the target, whatever its usage:
     * zoned to zoned of the same length moves the bytes as they are (as CBIMPORT does, TLR3); zoned to packed takes the
     * digit half-byte of each byte (0) and the zone of the last as the sign (0), as PACK does; zoned to binary packs the
     * same way, NUMPROC(NOPFD) forces the sign of an unsigned source, and the value is 0. Not verified by execution.
     */
    private static void moveNumber(byte[] exportRecord, Map<String, ExportRecordData.Field> reading, String to, Number value) {
        ExportRecordData.Field f = reading.get(to);
        int at = EXPORT_RECORD_DATA_OFFSET + f.offset();
        if (value == null) {
            Arrays.fill(exportRecord, at, at + f.length(), (byte) 0);
            return;
        }
        BigDecimal v = value instanceof BigDecimal b ? b : BigDecimal.valueOf(value.longValue());
        put(exportRecord, at, CODEC.encode(f.type(), Store.move(v, f.type(), CompilerProfile.PROVISIONAL)));
    }

    private static void putText(byte[] record, int offset, String value, int length) {
        put(record, offset, CodePage.CP037.encode(Text.move(value, length)));
    }

    private static void put(byte[] record, int offset, byte[] bytes) {
        System.arraycopy(bytes, 0, record, offset, bytes.length);
    }

    /** A counter PIC 9(09), as DISPLAY shows it. */
    private static Display.Numeric counter(long value) {
        return Display.numeric(value, "9(09)", Usage.DISPLAY);
    }

    /** ADD 1 TO a PIC 9(09) counter: no ON SIZE ERROR, so a tenth digit is lost. */
    private static long add1(long counter) {
        return (counter + 1) % 1_000_000_000L;
    }
}
