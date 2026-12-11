package org.carddemo.accounts.batch;

import java.util.Map;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.BatchParagraphs;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.file.table.TableLayout.WithFiller;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;

/**
 * CBCUS01C, "Read and print customer data file" ({@code legacy/app/cbl/CBCUS01C.cbl}): reads the customer master
 * CUSTFILE in key order from the first record (ACCESS SEQUENTIAL, no START, {@code CBCUS01C.cbl:29-33}) and DISPLAYs
 * every record, the 500 characters of {@code CVCUS01Y:CUSTOMER-RECORD}, <b>twice</b>: once in 1000-CUSTFILE-GET-NEXT
 * ({@code CBCUS01C.cbl:96}) and once in the main loop ({@code CBCUS01C.cbl:78}). An OPEN, READ or CLOSE that does not
 * answer as expected displays the FILE STATUS and calls CEE3ABD with code 999. Started by job READCUST, step STEP05.
 *
 * <p>Paragraph names are the COBOL ones. The file is an {@link IndexedFile} of the shared core: it answers the two
 * characters the program tests ({@code CUSTFILE-STATUS}, {@code CBCUS01C.cbl:46-48}) and announces each OPEN, READ and
 * CLOSE to {@link JobStep#responses()}. Z-DISPLAY-IO-STATUS and Z-ABEND-PROGRAM are those of {@link BatchParagraphs},
 * whose text is the same as 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM of the other batch programs.
 */
public final class CBCUS01C implements BatchProgram {

    private static final String DD = "CUSTFILE";     // decision A7: the batch name of the customer master

    /** CUSTOMER-RECORD of CVCUS01Y ({@code legacy/app/cpy/CVCUS01Y.cpy:4-23}). */
    private static final RecordLayout CUSTOMER_RECORD = RecordLayout.of("CVCUS01Y:CUSTOMER-RECORD");

    @Override
    public String name() {
        return "CBCUS01C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final IndexedFile<Long, WithFiller<Customer>> custfileFile;   // CUSTFILE-FILE (SELECT, CBCUS01C.cbl:29-33)
        private String custfileStatus = "  ";      // CUSTFILE-STATUS X(2)
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private String customerRecord;             // CUSTOMER-RECORD (CVCUS01Y), 500 characters
        private int applResult;                    // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";            // END-OF-FILE X(01) VALUE 'N'

        Run(JobStep step) {
            this.step = step;
            this.custfileFile = IndexedFile.of(step, AccountFiles.custDataWithFiller(step.database(), DD),
                    AccessMode.SEQUENTIAL, c -> c.record().customerId());
        }

        private boolean applAok() {                // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** PROCEDURE DIVISION, {@code CBCUS01C.cbl:70-87}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBCUS01C");
            custfileOpen0000();

            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    custfileGetNext1000();
                    if (endOfFile.equals("N")) {
                        display(customerRecord);   // DISPLAY CUSTOMER-RECORD (CBCUS01C.cbl:78)
                    }
                }
            }

            custfileClose9000();

            display("END OF EXECUTION OF PROGRAM CBCUS01C");

            return 0;                              // GOBACK; RETURN-CODE is never set
        }

        /** 1000-CUSTFILE-GET-NEXT, {@code CBCUS01C.cbl:92-116}. */
        private void custfileGetNext1000() {
            custfileStatus = custfileFile.read();  // READ CUSTFILE-FILE INTO CUSTOMER-RECORD
            custfileFile.recordRead().ifPresent(c -> customerRecord = customerRecord(c.record(), c.filler()));
            if (custfileStatus.equals("00")) {
                applResult = 0;
                display(customerRecord);           // DISPLAY CUSTOMER-RECORD (CBCUS01C.cbl:96)
            } else {
                if (custfileStatus.equals("10")) {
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
                    display("ERROR READING CUSTOMER FILE");
                    ioStatus = custfileStatus;
                    zDisplayIoStatus();
                    zAbendProgram();
                }
            }
        }

        /** 0000-CUSTFILE-OPEN, {@code CBCUS01C.cbl:118-134}. */
        private void custfileOpen0000() {
            applResult = 8;
            custfileStatus = custfileFile.open(OpenMode.INPUT);   // OPEN INPUT CUSTFILE-FILE
            if (custfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING CUSTFILE");
                ioStatus = custfileStatus;
                zDisplayIoStatus();
                zAbendProgram();
            }
        }

        /** 9000-CUSTFILE-CLOSE, {@code CBCUS01C.cbl:136-152}. */
        private void custfileClose9000() {
            applResult = 8;                        // ADD 8 TO ZERO GIVING APPL-RESULT
            custfileStatus = custfileFile.close(); // CLOSE CUSTFILE-FILE
            if (custfileStatus.equals("00")) {
                applResult = applResult - applResult;   // SUBTRACT APPL-RESULT FROM APPL-RESULT
            } else {
                applResult = 12;                   // ADD 12 TO ZERO GIVING APPL-RESULT
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR CLOSING CUSTOMER FILE");
                ioStatus = custfileStatus;
                zDisplayIoStatus();
                zAbendProgram();
            }
        }

        /** Z-ABEND-PROGRAM, {@code CBCUS01C.cbl:154-158}. */
        private void zAbendProgram() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** Z-DISPLAY-IO-STATUS, {@code CBCUS01C.cbl:161-174}. */
        private void zDisplayIoStatus() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    /**
     * CUSTOMER-RECORD as DISPLAY shows it, 500 characters ({@code legacy/app/cpy/CVCUS01Y.cpy:4-23}): the fields of the
     * customer in the layout of the copybook, numbers as their digits, and the FILLER X(168) ({@code CVCUS01Y.cpy:23})
     * as the bytes the record holds there ({@code filler}, the column {@code filler_bytes} of decision D16): DISPLAY of
     * the group shows every byte of it, FILLER included.
     */
    static String customerRecord(Customer c, byte[] filler) {
        return CUSTOMER_RECORD.characters(fields(c), filler);
    }

    /**
     * CUSTOMER-RECORD with the FILLER X(168) as spaces: {@link Customer} does not carry it. Used by CBSTM03B, which
     * returns the record it read to CBSTM03A; not used by this program.
     */
    static String customerRecord(Customer c) {
        return CUSTOMER_RECORD.characters(fields(c));
    }

    private static Map<String, Object> fields(Customer c) {
        return Map.ofEntries(
                Map.entry("CUST-ID", c.customerId()),
                Map.entry("CUST-FIRST-NAME", c.firstName()),
                Map.entry("CUST-MIDDLE-NAME", c.middleName()),
                Map.entry("CUST-LAST-NAME", c.lastName()),
                Map.entry("CUST-ADDR-LINE-1", c.addressLine1()),
                Map.entry("CUST-ADDR-LINE-2", c.addressLine2()),
                Map.entry("CUST-ADDR-LINE-3", c.addressLine3()),
                Map.entry("CUST-ADDR-STATE-CD", c.stateCode()),
                Map.entry("CUST-ADDR-COUNTRY-CD", c.countryCode()),
                Map.entry("CUST-ADDR-ZIP", c.addressZip()),
                Map.entry("CUST-PHONE-NUM-1", c.phoneNumber1()),
                Map.entry("CUST-PHONE-NUM-2", c.phoneNumber2()),
                Map.entry("CUST-SSN", c.ssn()),
                Map.entry("CUST-GOVT-ISSUED-ID", c.governmentIssuedId()),
                Map.entry("CUST-DOB-YYYY-MM-DD", c.dateOfBirth()),
                Map.entry("CUST-EFT-ACCOUNT-ID", c.eftAccountId()),
                Map.entry("CUST-PRI-CARD-HOLDER-IND", c.primaryCardHolderIndicator()),
                Map.entry("CUST-FICO-CREDIT-SCORE", c.ficoCreditScore()));
    }
}
