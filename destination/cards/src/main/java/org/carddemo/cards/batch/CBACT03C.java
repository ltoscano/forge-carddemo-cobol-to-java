package org.carddemo.cards.batch;

import java.util.Map;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.data.CardFiles;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.BatchParagraphs;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.file.table.TableLayout.WithFiller;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;

/**
 * CBACT03C, "Read and print account cross reference data file" ({@code legacy/app/cbl/CBACT03C.cbl}): reads the
 * card cross-reference XREFFILE in key order from the first record (ACCESS SEQUENTIAL, no START,
 * {@code CBACT03C.cbl:29-33}) and DISPLAYs every record, 50 characters of {@code CVACT03Y:CARD-XREF-RECORD},
 * <b>twice</b>: once in 1000-XREFFILE-GET-NEXT ({@code CBACT03C.cbl:96}) and once in the main loop
 * ({@code CBACT03C.cbl:78}). An OPEN, READ or CLOSE that does not answer as expected displays the FILE STATUS and
 * calls CEE3ABD with code 999. Started by job READXREF, step STEP05.
 *
 * <p>Paragraph names are the COBOL ones. The file is an {@link IndexedFile} of the shared core: it answers the two
 * characters the program tests ({@code XREFFILE-STATUS}, {@code CBACT03C.cbl:46-48}) and announces each OPEN, READ
 * and CLOSE to {@link JobStep#responses()}. 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM are those of
 * {@link BatchParagraphs}, whose text is the same in the other batch programs.
 */
public final class CBACT03C implements BatchProgram {

    private static final String DD = "XREFFILE";

    /** CARD-XREF-RECORD of CVACT03Y ({@code legacy/app/cpy/CVACT03Y.cpy:4-8}). */
    private static final RecordLayout CARD_XREF_RECORD = RecordLayout.of("CVACT03Y:CARD-XREF-RECORD");

    @Override
    public String name() {
        return "CBACT03C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final IndexedFile<String, WithFiller<CardCrossReference>> xreffileFile;   // XREFFILE-FILE (SELECT, CBACT03C.cbl:29-33)
        private String xreffileStatus = "  ";      // XREFFILE-STATUS X(2)
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private String cardXrefRecord;              // CARD-XREF-RECORD (CVACT03Y), 50 characters
        private int applResult;                     // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";             // END-OF-FILE X(01) VALUE 'N'

        Run(JobStep step) {
            this.step = step;
            this.xreffileFile = IndexedFile.of(step, CardFiles.cardXrefWithFiller(step.database(), DD),
                    AccessMode.SEQUENTIAL, x -> x.record().cardNumber());
        }

        private boolean applAok() {                 // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                 // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** PROCEDURE DIVISION, {@code CBACT03C.cbl:70-87}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBACT03C");
            xreffileOpen0000();

            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    xreffileGetNext1000();
                    if (endOfFile.equals("N")) {
                        display(cardXrefRecord);    // DISPLAY CARD-XREF-RECORD (CBACT03C.cbl:78)
                    }
                }
            }

            xreffileClose9000();

            display("END OF EXECUTION OF PROGRAM CBACT03C");

            return 0;                               // GOBACK; RETURN-CODE is never set
        }

        /** 1000-XREFFILE-GET-NEXT, {@code CBACT03C.cbl:92-116}. */
        private void xreffileGetNext1000() {
            xreffileStatus = xreffileFile.read();   // READ XREFFILE-FILE INTO CARD-XREF-RECORD
            xreffileFile.recordRead().ifPresent(x -> cardXrefRecord = cardXrefRecord(x.record(), x.filler()));
            if (xreffileStatus.equals("00")) {
                applResult = 0;
                display(cardXrefRecord);            // DISPLAY CARD-XREF-RECORD (CBACT03C.cbl:96), not commented out here
            } else {
                if (xreffileStatus.equals("10")) {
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
                    display("ERROR READING XREFFILE");
                    ioStatus = xreffileStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /** 0000-XREFFILE-OPEN, {@code CBACT03C.cbl:118-134}. */
        private void xreffileOpen0000() {
            applResult = 8;
            xreffileStatus = xreffileFile.open(OpenMode.INPUT);   // OPEN INPUT XREFFILE-FILE
            if (xreffileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING XREFFILE");
                ioStatus = xreffileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9000-XREFFILE-CLOSE, {@code CBACT03C.cbl:136-152}. */
        private void xreffileClose9000() {
            applResult = 8;                         // ADD 8 TO ZERO GIVING APPL-RESULT
            xreffileStatus = xreffileFile.close();  // CLOSE XREFFILE-FILE
            if (xreffileStatus.equals("00")) {
                applResult = applResult - applResult;   // SUBTRACT APPL-RESULT FROM APPL-RESULT
            } else {
                applResult = 12;                    // ADD 12 TO ZERO GIVING APPL-RESULT
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR CLOSING XREFFILE");
                ioStatus = xreffileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9999-ABEND-PROGRAM, {@code CBACT03C.cbl:154-158}. */
        private void abendProgram9999() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** 9910-DISPLAY-IO-STATUS, {@code CBACT03C.cbl:161-174}. */
        private void displayIoStatus9910() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    /**
     * CARD-XREF-RECORD as DISPLAY shows it, 50 characters ({@code legacy/app/cpy/CVACT03Y.cpy:4-8}): the fields of
     * the cross-reference in the layout of the copybook, and the FILLER X(14) ({@code CVACT03Y.cpy:8}) as the bytes the
     * record holds there ({@code filler}, the column {@code filler_bytes} of decision D16): DISPLAY of the group shows
     * every byte of it, FILLER included.
     */
    static String cardXrefRecord(CardCrossReference x, byte[] filler) {
        return CARD_XREF_RECORD.characters(Map.of(
                "XREF-CARD-NUM", x.cardNumber(),
                "XREF-CUST-ID", x.customerId(),
                "XREF-ACCT-ID", x.accountId()), filler);
    }
}
