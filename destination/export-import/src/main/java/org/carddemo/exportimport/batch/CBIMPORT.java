package org.carddemo.exportimport.batch;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.carddemo.exportimport.data.ExportFiles;
import org.carddemo.exportimport.data.ExportRecord;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;

/**
 * CBIMPORT, "Import Customer Data from Branch Migration Export" ({@code legacy/app/cbl/CBIMPORT.cbl}): reads the export
 * file EXPFILE in key order from the first record (ORGANIZATION INDEXED, ACCESS SEQUENTIAL, RECORD KEY
 * EXPORT-SEQUENCE-NUM, {@code :37-41}) and, by EXPORT-REC-TYPE ({@code :272-285}), writes one record to one of five
 * sequential files: C to CUSTOUT (CUSTOMER-RECORD), A to ACCTOUT (ACCOUNT-RECORD), X to XREFOUT (CARD-XREF-RECORD), T to
 * TRNXOUT (TRAN-RECORD), D to CARDOUT (CARD-RECORD), each field moved from the reading of EXPORT-RECORD-DATA the type
 * names ({@link ExportRecordData}). Any other type is counted and written to ERROUT as a 132-character text line
 * ({@code :427-446}). Nothing is validated: 3000-VALIDATE-IMPORT only DISPLAYs that validation completed with no errors
 * ({@code :449-452}). At the end every file is closed, with no status tested ({@code :457-463}), and eight counters are
 * DISPLAYed.
 *
 * <p>An OPEN, READ or WRITE that does not answer '00' (a READ also '10') DISPLAYs the FILE STATUS and PERFORMs
 * 9999-ABEND-PROGRAM, its own paragraph: DISPLAY 'CBIMPORT: ABENDING PROGRAM' and CALL 'CEE3ABD' with no arguments
 * ({@code :481-484}). A WRITE to ERROUT that fails is DISPLAYed, counted as written all the same, and the run goes on
 * ({@code :439-446}). Started by job CBIMPORT.
 *
 * <p>Paragraph names are the COBOL ones. EXPFILE is an {@link IndexedFile} on the export file of this context
 * ({@link ExportFiles#exportData}); the six outputs are {@link SequentialFile}s (decisions X3, P5), whose records are
 * built from the layouts of the FD copybooks (decision D6) through {@link RecordLayout}.
 */
public final class CBIMPORT implements BatchProgram {

    private static final String EXPFILE = "EXPFILE";
    private static final String CUSTOUT = "CUSTOUT";
    private static final String ACCTOUT = "ACCTOUT";
    private static final String XREFOUT = "XREFOUT";
    private static final String TRNXOUT = "TRNXOUT";
    private static final String CARDOUT = "CARDOUT";
    private static final String ERROUT = "ERROUT";

    /** CUSTOMER-RECORD of CVCUS01Y ({@code legacy/app/cpy/CVCUS01Y.cpy:4-23}), the FD record of CUSTOMER-OUTPUT, 500 bytes. */
    private static final RecordLayout CUSTOMER_RECORD = RecordLayout.of("CVCUS01Y:CUSTOMER-RECORD");
    /** ACCOUNT-RECORD of CVACT01Y ({@code legacy/app/cpy/CVACT01Y.cpy:4-17}), the FD record of ACCOUNT-OUTPUT, 300 bytes. */
    private static final RecordLayout ACCOUNT_RECORD = RecordLayout.of("CVACT01Y:ACCOUNT-RECORD");
    /** CARD-XREF-RECORD of CVACT03Y ({@code legacy/app/cpy/CVACT03Y.cpy:4-8}), the FD record of XREF-OUTPUT, 50 bytes. */
    private static final RecordLayout CARD_XREF_RECORD = RecordLayout.of("CVACT03Y:CARD-XREF-RECORD");
    /** TRAN-RECORD of CVTRA05Y ({@code legacy/app/cpy/CVTRA05Y.cpy:4-18}), the FD record of TRANSACTION-OUTPUT, 350 bytes. */
    private static final RecordLayout TRAN_RECORD = RecordLayout.of("CVTRA05Y:TRAN-RECORD");
    /** CARD-RECORD of CVACT02Y ({@code legacy/app/cpy/CVACT02Y.cpy:4-11}), the FD record of CARD-OUTPUT, 150 bytes. */
    private static final RecordLayout CARD_RECORD = RecordLayout.of("CVACT02Y:CARD-RECORD");
    /** WS-ERROR-RECORD ({@code CBIMPORT.cbl:152-160}), 130 bytes. */
    private static final RecordLayout WS_ERROR_RECORD = RecordLayout.of("CBIMPORT:WS-ERROR-RECORD");
    /** ERROR-OUTPUT-RECORD PIC X(132) ({@code CBIMPORT.cbl:109}). */
    private static final int ERROR_OUTPUT_RECORD_LENGTH = 132;
    /** EXPORT-RECORD of CVEXPORT ({@code legacy/app/cpy/CVEXPORT.cpy:9-19}), 500 bytes. */
    private static final int EXPORT_RECORD_LENGTH = 500;
    private static final int EXPORT_RECORD_DATA_OFFSET = 40;

    /** EXPORT-SEQUENCE-NUM PIC 9(9) COMP at offset 27 of EXPORT-RECORD ({@code CVEXPORT.cpy:16}). */
    private static final FieldType EXPORT_SEQUENCE_NUM = FieldType.of("9(9)", Usage.COMP);
    private static final int EXPORT_SEQUENCE_NUM_OFFSET = 27;
    /** ERR-SEQUENCE PIC 9(07) ({@code CBIMPORT.cbl:157}). */
    private static final FieldType ERR_SEQUENCE = FieldType.of("9(07)", Usage.DISPLAY);

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final byte EBCDIC_SPACE = 0x40;

    @Override
    public String name() {
        return "CBIMPORT";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).mainProcessing0000();
    }

    /** The FILE SECTION and WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final IndexedFile<Long, ExportRecord> exportInput;   // EXPORT-INPUT (CBIMPORT.cbl:37-41)
        private final SequentialFile customerOutput;                 // CUSTOMER-OUTPUT (:43-46)
        private final SequentialFile accountOutput;                  // ACCOUNT-OUTPUT (:48-51)
        private final SequentialFile xrefOutput;                     // XREF-OUTPUT (:53-56)
        private final SequentialFile transactionOutput;              // TRANSACTION-OUTPUT (:58-61)
        private final SequentialFile cardOutput;                     // CARD-OUTPUT (:63-66)
        private final SequentialFile errorOutput;                    // ERROR-OUTPUT (:68-71)

        // FILE SECTION record areas (:81-104). Areas without a VALUE clause hold LOW-VALUES until written, the model of
        // the translations (Text.lowValues, RA3); every field but FILLER is moved before each WRITE, so their FILLER
        // keeps LOW-VALUES and the area is carried from one WRITE to the next (RA4).
        private byte[] customerRecord = new byte[CUSTOMER_RECORD.length()];      // CUSTOMER-RECORD (COPY CVCUS01Y)
        private byte[] accountRecord = new byte[ACCOUNT_RECORD.length()];        // ACCOUNT-RECORD (COPY CVACT01Y)
        private byte[] cardXrefRecord = new byte[CARD_XREF_RECORD.length()];     // CARD-XREF-RECORD (COPY CVACT03Y)
        private byte[] tranRecord = new byte[TRAN_RECORD.length()];              // TRAN-RECORD (COPY CVTRA05Y)
        private byte[] cardRecord = new byte[CARD_RECORD.length()];              // CARD-RECORD (COPY CVACT02Y)

        // WORKING-STORAGE (:111-160)
        private byte[] exportRecord = new byte[EXPORT_RECORD_LENGTH];  // EXPORT-RECORD (COPY CVEXPORT), filled by READ ... INTO
        private String wsExportStatus = "  ";        // WS-EXPORT-STATUS X(02)
        private String wsCustomerStatus = "  ";      // WS-CUSTOMER-STATUS X(02)
        private String wsAccountStatus = "  ";       // WS-ACCOUNT-STATUS X(02)
        private String wsXrefStatus = "  ";          // WS-XREF-STATUS X(02)
        private String wsTransactionStatus = "  ";   // WS-TRANSACTION-STATUS X(02)
        private String wsCardStatus = "  ";          // WS-CARD-STATUS X(02)
        private String wsErrorStatus = "  ";         // WS-ERROR-STATUS X(02)
        private final char[] wsImportDate = Text.lowValues(10).toCharArray();   // WS-IMPORT-DATE X(10)
        private final char[] wsImportTime = Text.lowValues(8).toCharArray();    // WS-IMPORT-TIME X(08)
        private long wsTotalRecordsRead;             // WS-TOTAL-RECORDS-READ 9(09) VALUE 0
        private long wsCustomerRecordsImported;      // WS-CUSTOMER-RECORDS-IMPORTED 9(09) VALUE 0
        private long wsAccountRecordsImported;       // WS-ACCOUNT-RECORDS-IMPORTED 9(09) VALUE 0
        private long wsXrefRecordsImported;          // WS-XREF-RECORDS-IMPORTED 9(09) VALUE 0
        private long wsTranRecordsImported;          // WS-TRAN-RECORDS-IMPORTED 9(09) VALUE 0
        private long wsCardRecordsImported;          // WS-CARD-RECORDS-IMPORTED 9(09) VALUE 0
        private long wsErrorRecordsWritten;          // WS-ERROR-RECORDS-WRITTEN 9(09) VALUE 0
        private long wsUnknownRecordTypeCount;       // WS-UNKNOWN-RECORD-TYPE-COUNT 9(09) VALUE 0
        private byte[] wsErrorRecord = initialErrorRecord();   // WS-ERROR-RECORD, its FILLERs with their VALUEs

        Run(JobStep step) {
            this.step = step;
            this.exportInput = IndexedFile.of(step, ExportFiles.exportData(step.database(), EXPFILE), AccessMode.SEQUENTIAL,
                    ExportRecord::sequenceNum);
            this.customerOutput = SequentialFile.fixed(step, CUSTOUT, CUSTOMER_RECORD.length());    // RECORD CONTAINS 500
            this.accountOutput = SequentialFile.fixed(step, ACCTOUT, ACCOUNT_RECORD.length());      // RECORD CONTAINS 300
            this.xrefOutput = SequentialFile.fixed(step, XREFOUT, CARD_XREF_RECORD.length());       // RECORD CONTAINS 50
            this.transactionOutput = SequentialFile.fixed(step, TRNXOUT, TRAN_RECORD.length());     // RECORD CONTAINS 350
            this.cardOutput = SequentialFile.fixed(step, CARDOUT, CARD_RECORD.length());            // RECORD CONTAINS 150
            this.errorOutput = SequentialFile.fixed(step, ERROUT, ERROR_OUTPUT_RECORD_LENGTH);      // RECORD CONTAINS 132
        }

        /** 0000-MAIN-PROCESSING, {@code CBIMPORT.cbl:165-171}. */
        int mainProcessing0000() {
            initialize1000();
            processExportFile2000();
            validateImport3000();
            finalize4000();
            return 0;                                // GOBACK; RETURN-CODE is never set
        }

        /** 1000-INITIALIZE, {@code CBIMPORT.cbl:174-193}: each MOVE reads FUNCTION CURRENT-DATE again, as the source does. */
        private void initialize1000() {
            display("CBIMPORT: Starting Customer Data Import");

            currentDate(0, 4).getChars(0, 4, wsImportDate, 0);      // MOVE FUNCTION CURRENT-DATE(1:4) TO WS-IMPORT-DATE(1:4)
            wsImportDate[4] = '-';
            currentDate(4, 2).getChars(0, 2, wsImportDate, 5);      // CURRENT-DATE(5:2) TO WS-IMPORT-DATE(6:2)
            wsImportDate[7] = '-';
            currentDate(6, 2).getChars(0, 2, wsImportDate, 8);      // CURRENT-DATE(7:2) TO WS-IMPORT-DATE(9:2)

            currentDate(8, 2).getChars(0, 2, wsImportTime, 0);      // CURRENT-DATE(9:2) TO WS-IMPORT-TIME(1:2)
            wsImportTime[2] = ':';
            currentDate(10, 2).getChars(0, 2, wsImportTime, 3);     // CURRENT-DATE(11:2) TO WS-IMPORT-TIME(4:2)
            wsImportTime[5] = ':';
            currentDate(12, 2).getChars(0, 2, wsImportTime, 6);     // CURRENT-DATE(13:2) TO WS-IMPORT-TIME(7:2)

            openFiles1100();

            display("CBIMPORT: Import Date: " + new String(wsImportDate));
            display("CBIMPORT: Import Time: " + new String(wsImportTime));
        }

        /** 1100-OPEN-FILES, {@code CBIMPORT.cbl:196-245}. */
        private void openFiles1100() {
            wsExportStatus = exportInput.open(OpenMode.INPUT);
            if (!wsExportStatus.equals("00")) {
                display("ERROR: Cannot open EXPORT-INPUT, Status: " + wsExportStatus);
                abendProgram9999();
            }

            wsCustomerStatus = customerOutput.open(OpenMode.OUTPUT);
            if (!wsCustomerStatus.equals("00")) {
                display("ERROR: Cannot open CUSTOMER-OUTPUT, Status: " + wsCustomerStatus);
                abendProgram9999();
            }

            wsAccountStatus = accountOutput.open(OpenMode.OUTPUT);
            if (!wsAccountStatus.equals("00")) {
                display("ERROR: Cannot open ACCOUNT-OUTPUT, Status: " + wsAccountStatus);
                abendProgram9999();
            }

            wsXrefStatus = xrefOutput.open(OpenMode.OUTPUT);
            if (!wsXrefStatus.equals("00")) {
                display("ERROR: Cannot open XREF-OUTPUT, Status: " + wsXrefStatus);
                abendProgram9999();
            }

            wsTransactionStatus = transactionOutput.open(OpenMode.OUTPUT);
            if (!wsTransactionStatus.equals("00")) {
                display("ERROR: Cannot open TRANSACTION-OUTPUT, Status: " + wsTransactionStatus);
                abendProgram9999();
            }

            wsCardStatus = cardOutput.open(OpenMode.OUTPUT);
            if (!wsCardStatus.equals("00")) {
                display("ERROR: Cannot open CARD-OUTPUT, Status: " + wsCardStatus);
                abendProgram9999();
            }

            wsErrorStatus = errorOutput.open(OpenMode.OUTPUT);
            if (!wsErrorStatus.equals("00")) {
                display("ERROR: Cannot open ERROR-OUTPUT, Status: " + wsErrorStatus);
                abendProgram9999();
            }
        }

        /** 2000-PROCESS-EXPORT-FILE, {@code CBIMPORT.cbl:248-256}. */
        private void processExportFile2000() {
            readExportRecord2100();

            while (!wsExportStatus.equals("10")) {   // PERFORM UNTIL WS-EXPORT-EOF
                wsTotalRecordsRead = add1(wsTotalRecordsRead);
                processRecordByType2200();
                readExportRecord2100();
            }
        }

        /** 2100-READ-EXPORT-RECORD, {@code CBIMPORT.cbl:259-267}. */
        private void readExportRecord2100() {
            wsExportStatus = exportInput.read();     // READ EXPORT-INPUT INTO EXPORT-RECORD
            exportInput.recordRead().ifPresent(r -> exportRecord = r.image());

            if (!wsExportStatus.equals("00") && !wsExportStatus.equals("10")) {
                display("ERROR: Reading EXPORT-INPUT, Status: " + wsExportStatus);
                abendProgram9999();
            }
        }

        /** 2200-PROCESS-RECORD-BY-TYPE, {@code CBIMPORT.cbl:270-285}. */
        private void processRecordByType2200() {
            switch (exportRecType()) {
                case "C" -> processCustomerRecord2300();
                case "A" -> processAccountRecord2400();
                case "X" -> processXrefRecord2500();
                case "T" -> processTranRecord2600();
                case "D" -> processCardRecord2650();
                default -> processUnknownRecord2700();
            }
        }

        /**
         * 2300-PROCESS-CUSTOMER-RECORD, {@code CBIMPORT.cbl:288-320}. INITIALIZE CUSTOMER-RECORD (spaces and zeros in
         * the named fields, FILLER untouched) is not written out: every named field is moved right after it.
         */
        private void processCustomerRecord2300() {
            Map<String, ExportRecordData.Field> c = ExportRecordData.CUSTOMER;
            byte[] r = customerRecord;
            move(c, "EXP-CUST-ID", CUSTOMER_RECORD, r, "CUST-ID");
            move(c, "EXP-CUST-FIRST-NAME", CUSTOMER_RECORD, r, "CUST-FIRST-NAME");
            move(c, "EXP-CUST-MIDDLE-NAME", CUSTOMER_RECORD, r, "CUST-MIDDLE-NAME");
            move(c, "EXP-CUST-LAST-NAME", CUSTOMER_RECORD, r, "CUST-LAST-NAME");
            move(c, "EXP-CUST-ADDR-LINE(1)", CUSTOMER_RECORD, r, "CUST-ADDR-LINE-1");
            move(c, "EXP-CUST-ADDR-LINE(2)", CUSTOMER_RECORD, r, "CUST-ADDR-LINE-2");
            move(c, "EXP-CUST-ADDR-LINE(3)", CUSTOMER_RECORD, r, "CUST-ADDR-LINE-3");
            move(c, "EXP-CUST-ADDR-STATE-CD", CUSTOMER_RECORD, r, "CUST-ADDR-STATE-CD");
            move(c, "EXP-CUST-ADDR-COUNTRY-CD", CUSTOMER_RECORD, r, "CUST-ADDR-COUNTRY-CD");
            move(c, "EXP-CUST-ADDR-ZIP", CUSTOMER_RECORD, r, "CUST-ADDR-ZIP");
            move(c, "EXP-CUST-PHONE-NUM(1)", CUSTOMER_RECORD, r, "CUST-PHONE-NUM-1");
            move(c, "EXP-CUST-PHONE-NUM(2)", CUSTOMER_RECORD, r, "CUST-PHONE-NUM-2");
            move(c, "EXP-CUST-SSN", CUSTOMER_RECORD, r, "CUST-SSN");
            move(c, "EXP-CUST-GOVT-ISSUED-ID", CUSTOMER_RECORD, r, "CUST-GOVT-ISSUED-ID");
            move(c, "EXP-CUST-DOB-YYYY-MM-DD", CUSTOMER_RECORD, r, "CUST-DOB-YYYY-MM-DD");
            move(c, "EXP-CUST-EFT-ACCOUNT-ID", CUSTOMER_RECORD, r, "CUST-EFT-ACCOUNT-ID");
            move(c, "EXP-CUST-PRI-CARD-HOLDER-IND", CUSTOMER_RECORD, r, "CUST-PRI-CARD-HOLDER-IND");
            move(c, "EXP-CUST-FICO-CREDIT-SCORE", CUSTOMER_RECORD, r, "CUST-FICO-CREDIT-SCORE");

            wsCustomerStatus = customerOutput.write(customerRecord);   // WRITE CUSTOMER-RECORD

            if (!wsCustomerStatus.equals("00")) {
                display("ERROR: Writing customer record, Status: " + wsCustomerStatus);
                abendProgram9999();
            }

            wsCustomerRecordsImported = add1(wsCustomerRecordsImported);
        }

        /** 2400-PROCESS-ACCOUNT-RECORD, {@code CBIMPORT.cbl:323-349}; INITIALIZE as in 2300. */
        private void processAccountRecord2400() {
            Map<String, ExportRecordData.Field> a = ExportRecordData.ACCOUNT;
            byte[] r = accountRecord;
            move(a, "EXP-ACCT-ID", ACCOUNT_RECORD, r, "ACCT-ID");
            move(a, "EXP-ACCT-ACTIVE-STATUS", ACCOUNT_RECORD, r, "ACCT-ACTIVE-STATUS");
            move(a, "EXP-ACCT-CURR-BAL", ACCOUNT_RECORD, r, "ACCT-CURR-BAL");
            move(a, "EXP-ACCT-CREDIT-LIMIT", ACCOUNT_RECORD, r, "ACCT-CREDIT-LIMIT");
            move(a, "EXP-ACCT-CASH-CREDIT-LIMIT", ACCOUNT_RECORD, r, "ACCT-CASH-CREDIT-LIMIT");
            move(a, "EXP-ACCT-OPEN-DATE", ACCOUNT_RECORD, r, "ACCT-OPEN-DATE");
            move(a, "EXP-ACCT-EXPIRAION-DATE", ACCOUNT_RECORD, r, "ACCT-EXPIRAION-DATE");
            move(a, "EXP-ACCT-REISSUE-DATE", ACCOUNT_RECORD, r, "ACCT-REISSUE-DATE");
            move(a, "EXP-ACCT-CURR-CYC-CREDIT", ACCOUNT_RECORD, r, "ACCT-CURR-CYC-CREDIT");
            move(a, "EXP-ACCT-CURR-CYC-DEBIT", ACCOUNT_RECORD, r, "ACCT-CURR-CYC-DEBIT");
            move(a, "EXP-ACCT-ADDR-ZIP", ACCOUNT_RECORD, r, "ACCT-ADDR-ZIP");
            move(a, "EXP-ACCT-GROUP-ID", ACCOUNT_RECORD, r, "ACCT-GROUP-ID");

            wsAccountStatus = accountOutput.write(accountRecord);      // WRITE ACCOUNT-RECORD

            if (!wsAccountStatus.equals("00")) {
                display("ERROR: Writing account record, Status: " + wsAccountStatus);
                abendProgram9999();
            }

            wsAccountRecordsImported = add1(wsAccountRecordsImported);
        }

        /** 2500-PROCESS-XREF-RECORD, {@code CBIMPORT.cbl:352-369}; INITIALIZE as in 2300. */
        private void processXrefRecord2500() {
            Map<String, ExportRecordData.Field> x = ExportRecordData.CARD_XREF;
            byte[] r = cardXrefRecord;
            move(x, "EXP-XREF-CARD-NUM", CARD_XREF_RECORD, r, "XREF-CARD-NUM");
            move(x, "EXP-XREF-CUST-ID", CARD_XREF_RECORD, r, "XREF-CUST-ID");
            move(x, "EXP-XREF-ACCT-ID", CARD_XREF_RECORD, r, "XREF-ACCT-ID");

            wsXrefStatus = xrefOutput.write(cardXrefRecord);           // WRITE CARD-XREF-RECORD

            if (!wsXrefStatus.equals("00")) {
                display("ERROR: Writing xref record, Status: " + wsXrefStatus);
                abendProgram9999();
            }

            wsXrefRecordsImported = add1(wsXrefRecordsImported);
        }

        /** 2600-PROCESS-TRAN-RECORD, {@code CBIMPORT.cbl:372-399}; INITIALIZE as in 2300. */
        private void processTranRecord2600() {
            Map<String, ExportRecordData.Field> t = ExportRecordData.TRANSACTION;
            byte[] r = tranRecord;
            move(t, "EXP-TRAN-ID", TRAN_RECORD, r, "TRAN-ID");
            move(t, "EXP-TRAN-TYPE-CD", TRAN_RECORD, r, "TRAN-TYPE-CD");
            move(t, "EXP-TRAN-CAT-CD", TRAN_RECORD, r, "TRAN-CAT-CD");
            move(t, "EXP-TRAN-SOURCE", TRAN_RECORD, r, "TRAN-SOURCE");
            move(t, "EXP-TRAN-DESC", TRAN_RECORD, r, "TRAN-DESC");
            move(t, "EXP-TRAN-AMT", TRAN_RECORD, r, "TRAN-AMT");
            move(t, "EXP-TRAN-MERCHANT-ID", TRAN_RECORD, r, "TRAN-MERCHANT-ID");
            move(t, "EXP-TRAN-MERCHANT-NAME", TRAN_RECORD, r, "TRAN-MERCHANT-NAME");
            move(t, "EXP-TRAN-MERCHANT-CITY", TRAN_RECORD, r, "TRAN-MERCHANT-CITY");
            move(t, "EXP-TRAN-MERCHANT-ZIP", TRAN_RECORD, r, "TRAN-MERCHANT-ZIP");
            move(t, "EXP-TRAN-CARD-NUM", TRAN_RECORD, r, "TRAN-CARD-NUM");
            move(t, "EXP-TRAN-ORIG-TS", TRAN_RECORD, r, "TRAN-ORIG-TS");
            move(t, "EXP-TRAN-PROC-TS", TRAN_RECORD, r, "TRAN-PROC-TS");

            wsTransactionStatus = transactionOutput.write(tranRecord);  // WRITE TRAN-RECORD

            if (!wsTransactionStatus.equals("00")) {
                display("ERROR: Writing transaction record, Status: " + wsTransactionStatus);
                abendProgram9999();
            }

            wsTranRecordsImported = add1(wsTranRecordsImported);
        }

        /** 2650-PROCESS-CARD-RECORD, {@code CBIMPORT.cbl:402-422}; INITIALIZE as in 2300. */
        private void processCardRecord2650() {
            Map<String, ExportRecordData.Field> d = ExportRecordData.CARD;
            byte[] r = cardRecord;
            move(d, "EXP-CARD-NUM", CARD_RECORD, r, "CARD-NUM");
            move(d, "EXP-CARD-ACCT-ID", CARD_RECORD, r, "CARD-ACCT-ID");
            move(d, "EXP-CARD-CVV-CD", CARD_RECORD, r, "CARD-CVV-CD");
            move(d, "EXP-CARD-EMBOSSED-NAME", CARD_RECORD, r, "CARD-EMBOSSED-NAME");
            move(d, "EXP-CARD-EXPIRAION-DATE", CARD_RECORD, r, "CARD-EXPIRAION-DATE");
            move(d, "EXP-CARD-ACTIVE-STATUS", CARD_RECORD, r, "CARD-ACTIVE-STATUS");

            wsCardStatus = cardOutput.write(cardRecord);                // WRITE CARD-RECORD

            if (!wsCardStatus.equals("00")) {
                display("ERROR: Writing card record, Status: " + wsCardStatus);
                abendProgram9999();
            }

            wsCardRecordsImported = add1(wsCardRecordsImported);
        }

        /** 2700-PROCESS-UNKNOWN-RECORD, {@code CBIMPORT.cbl:425-434}. */
        private void processUnknownRecord2700() {
            wsUnknownRecordTypeCount = add1(wsUnknownRecordTypeCount);

            Map<String, Object> err = new HashMap<>();
            err.put("ERR-TIMESTAMP", Functions.currentDate(step.clock()));    // 21 characters into X(26): padded with spaces
            err.put("ERR-RECORD-TYPE", exportRecType());
            err.put("ERR-SEQUENCE", Store.move(exportSequenceNum(), ERR_SEQUENCE, CompilerProfile.PROVISIONAL));   // 9(9) COMP to 9(07)
            err.put("ERR-MESSAGE", "Unknown record type encountered");
            wsErrorRecord = WS_ERROR_RECORD.bytes(wsErrorRecord, err);

            writeError2750();
        }

        /** 2750-WRITE-ERROR, {@code CBIMPORT.cbl:437-446}: a failed WRITE is DISPLAYed, counted all the same, and the run goes on. */
        private void writeError2750() {
            // WRITE ERROR-OUTPUT-RECORD FROM WS-ERROR-RECORD: the 130 bytes moved to the X(132) record, two spaces after them
            byte[] errorOutputRecord = Arrays.copyOf(wsErrorRecord, ERROR_OUTPUT_RECORD_LENGTH);
            Arrays.fill(errorOutputRecord, WS_ERROR_RECORD.length(), ERROR_OUTPUT_RECORD_LENGTH, EBCDIC_SPACE);
            wsErrorStatus = errorOutput.write(errorOutputRecord);

            if (!wsErrorStatus.equals("00")) {
                display("ERROR: Writing error record, Status: " + wsErrorStatus);
            }

            wsErrorRecordsWritten = add1(wsErrorRecordsWritten);
        }

        /** 3000-VALIDATE-IMPORT, {@code CBIMPORT.cbl:449-452}. */
        private void validateImport3000() {
            display("CBIMPORT: Import validation completed");
            display("CBIMPORT: No validation errors detected");
        }

        /** 4000-FINALIZE, {@code CBIMPORT.cbl:455-478}: no CLOSE status is tested. */
        private void finalize4000() {
            exportInput.close();
            customerOutput.close();
            accountOutput.close();
            xrefOutput.close();
            transactionOutput.close();
            cardOutput.close();
            errorOutput.close();

            display("CBIMPORT: Import completed");
            display(Display.line("CBIMPORT: Total Records Read: ", counter(wsTotalRecordsRead)));
            display(Display.line("CBIMPORT: Customers Imported: ", counter(wsCustomerRecordsImported)));
            display(Display.line("CBIMPORT: Accounts Imported: ", counter(wsAccountRecordsImported)));
            display(Display.line("CBIMPORT: XRefs Imported: ", counter(wsXrefRecordsImported)));
            display(Display.line("CBIMPORT: Transactions Imported: ", counter(wsTranRecordsImported)));
            display(Display.line("CBIMPORT: Cards Imported: ", counter(wsCardRecordsImported)));
            display(Display.line("CBIMPORT: Errors Written: ", counter(wsErrorRecordsWritten)));
            display(Display.line("CBIMPORT: Unknown Record Types: ", counter(wsUnknownRecordTypeCount)));
        }

        /**
         * 9999-ABEND-PROGRAM, {@code CBIMPORT.cbl:481-484}: its own text, and CALL 'CEE3ABD' with no USING. The platform
         * offers the call with its two arguments only ({@code Platform#abend}); the program passes 0 and 0, which are
         * not in the source (see the pull request).
         */
        private void abendProgram9999() {
            display("CBIMPORT: ABENDING PROGRAM");
            throw step.platform().abend(0, 0);
        }

        // ------------------------------------------------------------------ fields of EXPORT-RECORD

        /** EXPORT-REC-TYPE X(1), the first byte of EXPORT-RECORD ({@code CVEXPORT.cpy:10}). */
        private String exportRecType() {
            return CodePage.CP037.decode(Arrays.copyOfRange(exportRecord, 0, 1));
        }

        /** EXPORT-SEQUENCE-NUM 9(9) COMP ({@code CVEXPORT.cpy:16}): a binary field always holds a number. */
        private BigDecimal exportSequenceNum() {
            return CODEC.decode(EXPORT_SEQUENCE_NUM, Arrays.copyOfRange(exportRecord, EXPORT_SEQUENCE_NUM_OFFSET,
                    EXPORT_SEQUENCE_NUM_OFFSET + EXPORT_SEQUENCE_NUM.byteLength())).orThrow();
        }

        /** MOVE {@code from} (a field of the reading of EXPORT-RECORD-DATA) TO {@code to} (a field of an FD record). */
        private void move(Map<String, ExportRecordData.Field> reading, String from, RecordLayout layout, byte[] record, String to) {
            ExportRecordData.Field source = reading.get(from);
            byte[] recordData = Arrays.copyOfRange(exportRecord, EXPORT_RECORD_DATA_OFFSET, EXPORT_RECORD_LENGTH);
            RecordLayout.Element target = layout.element(to);
            byte[] value = source.numeric()
                    ? moveNumeric(source.bytes(recordData), source.type(), target.type())
                    : moveAlphanumeric(source.bytes(recordData), target.length());
            System.arraycopy(value, 0, record, target.offset(), target.length());
        }

        private String currentDate(int from, int length) {
            return Functions.currentDate(step.clock()).substring(from, from + length);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    // ---------------------------------------------------------------------- MOVE between the readings and the records

    /**
     * MOVE of an alphanumeric field to an alphanumeric field: its bytes, padded with spaces or cut on the right. Every
     * such pair in CBIMPORT has the same length on both sides.
     */
    static byte[] moveAlphanumeric(byte[] source, int targetLength) {
        byte[] out = Arrays.copyOf(source, targetLength);
        if (targetLength > source.length) {
            Arrays.fill(out, source.length, targetLength, EBCDIC_SPACE);
        }
        return out;
    }

    /**
     * MOVE of a numeric field of the export record (zoned, packed or binary) to a zoned field of an output record. A
     * value the source holds is stored as {@link Store#move} leaves it (high-order digits that do not fit are lost: a
     * 9(9) COMP may hold up to ten digits, a 9(11) COMP up to twenty; an unsigned target drops the sign). A source that
     * holds no number (an export record whose bytes are not those of its type: nothing in CBIMPORT checks them) is moved
     * without stopping the run, as neither runtime stops on it:
     * <ul>
     *   <li>zoned to zoned of the same length: the bytes as they are, as the reference runtime moves a numeric item to
     *       a numeric item (observed in the review of #37, decision TLR3);</li>
     *   <li>packed to zoned: each digit half-byte as a digit with zone F, the rightmost digits of the target kept, and
     *       the sign of the last byte from the sign half-byte (D or B negative, otherwise positive; F for an unsigned
     *       target), as the UNPK instruction lays out packed digits. Not verified by execution.</li>
     * </ul>
     */
    static byte[] moveNumeric(byte[] source, FieldType from, FieldType to) {
        Decoded d = CODEC.decode(from, source);
        if (d instanceof Decoded.Valid v) {
            return CODEC.encode(to, Store.move(v.value(), to, CompilerProfile.PROVISIONAL));
        }
        if (from.usage() == to.usage() && source.length == to.byteLength()) {
            return source.clone();
        }
        if (from.usage() == Usage.COMP_3 && to.usage() == Usage.DISPLAY) {
            return unpacked(source, to);
        }
        throw new IllegalStateException("a MOVE of " + from.usage() + " to " + to.usage() + " that holds no number: not a MOVE of CBIMPORT");
    }

    private static byte[] unpacked(byte[] packed, FieldType to) {
        int nibbles = packed.length * 2 - 1;                     // the last half-byte is the sign
        int[] digits = new int[nibbles];
        for (int i = 0; i < nibbles; i++) {
            int b = packed[i / 2] & 0xFF;
            digits[i] = i % 2 == 0 ? b >> 4 : b & 0x0F;
        }
        int sign = packed[packed.length - 1] & 0x0F;
        int n = to.picture().digits();
        byte[] out = new byte[n];
        for (int i = 0; i < n; i++) {
            int k = nibbles - n + i;
            out[i] = (byte) (0xF0 | (k >= 0 ? digits[k] : 0));
        }
        int zone = !to.picture().signed() ? 0xF0 : sign == 0xD || sign == 0xB ? 0xD0 : 0xC0;
        out[n - 1] = (byte) (zone | (out[n - 1] & 0x0F));
        return out;
    }

    /** WS-ERROR-RECORD as WORKING-STORAGE starts it: its FILLERs with their VALUE clauses, the named fields LOW-VALUES. */
    private static byte[] initialErrorRecord() {
        byte[] r = new byte[WS_ERROR_RECORD.length()];
        byte bar = CodePage.CP037.encode("|")[0];
        for (RecordLayout.Element e : WS_ERROR_RECORD.elements()) {
            if (e.name().equals("FILLER")) {
                Arrays.fill(r, e.offset(), e.offset() + e.length(), e.length() == 1 ? bar : EBCDIC_SPACE);   // VALUE '|', VALUE SPACES
            }
        }
        return r;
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
