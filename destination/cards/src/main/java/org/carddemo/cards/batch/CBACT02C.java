package org.carddemo.cards.batch;

import java.util.Map;
import org.carddemo.cards.api.Card;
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
 * CBACT02C, "Read and print card data file" ({@code legacy/app/cbl/CBACT02C.cbl}): reads the card master CARDFILE in
 * key order from the first record (ACCESS SEQUENTIAL, no START, {@code CBACT02C.cbl:29-33}) and DISPLAYs every
 * record, 150 characters of {@code CVACT02Y:CARD-RECORD}. An OPEN, READ or CLOSE that does not answer as expected
 * displays the FILE STATUS and calls CEE3ABD with code 999. Started by job READCARD, step STEP05.
 *
 * <p>Paragraph names are the COBOL ones. The file is an {@link IndexedFile} of the shared core: it answers the two
 * characters the program tests ({@code CARDFILE-STATUS}, {@code CBACT02C.cbl:47-49}) and announces each OPEN, READ
 * and CLOSE to {@link JobStep#responses()}. 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM are those of
 * {@link BatchParagraphs}, whose text is the same in the other batch programs.
 */
public final class CBACT02C implements BatchProgram {

    private static final String DD = "CARDFILE";

    /** CARD-RECORD of CVACT02Y ({@code legacy/app/cpy/CVACT02Y.cpy:4-11}). */
    private static final RecordLayout CARD_RECORD = RecordLayout.of("CVACT02Y:CARD-RECORD");

    @Override
    public String name() {
        return "CBACT02C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final IndexedFile<String, WithFiller<Card>> cardfileFile;   // CARDFILE-FILE (SELECT, CBACT02C.cbl:29-33)
        private String cardfileStatus = "  ";      // CARDFILE-STATUS X(2)
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private String cardRecord;                  // CARD-RECORD (CVACT02Y), 150 characters
        private int applResult;                     // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";             // END-OF-FILE X(01) VALUE 'N'

        Run(JobStep step) {
            this.step = step;
            this.cardfileFile = IndexedFile.of(step, CardFiles.cardDataWithFiller(step.database(), DD), AccessMode.SEQUENTIAL,
                    c -> c.record().cardNumber());
        }

        private boolean applAok() {                 // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                 // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** PROCEDURE DIVISION, {@code CBACT02C.cbl:70-87}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBACT02C");
            cardfileOpen0000();

            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    cardfileGetNext1000();
                    if (endOfFile.equals("N")) {
                        display(cardRecord);
                    }
                }
            }

            cardfileClose9000();

            display("END OF EXECUTION OF PROGRAM CBACT02C");

            return 0;                               // GOBACK; RETURN-CODE is never set
        }

        /** 1000-CARDFILE-GET-NEXT, {@code CBACT02C.cbl:92-116}. */
        private void cardfileGetNext1000() {
            cardfileStatus = cardfileFile.read();   // READ CARDFILE-FILE INTO CARD-RECORD
            cardfileFile.recordRead().ifPresent(c -> cardRecord = cardRecord(c.record(), c.filler()));
            if (cardfileStatus.equals("00")) {
                applResult = 0;
            } else {
                if (cardfileStatus.equals("10")) {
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
                    display("ERROR READING CARDFILE");
                    ioStatus = cardfileStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /** 0000-CARDFILE-OPEN, {@code CBACT02C.cbl:118-134}. */
        private void cardfileOpen0000() {
            applResult = 8;
            cardfileStatus = cardfileFile.open(OpenMode.INPUT);   // OPEN INPUT CARDFILE-FILE
            if (cardfileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR OPENING CARDFILE");
                ioStatus = cardfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9000-CARDFILE-CLOSE, {@code CBACT02C.cbl:136-152}. */
        private void cardfileClose9000() {
            applResult = 8;                         // ADD 8 TO ZERO GIVING APPL-RESULT
            cardfileStatus = cardfileFile.close();  // CLOSE CARDFILE-FILE
            if (cardfileStatus.equals("00")) {
                applResult = applResult - applResult;   // SUBTRACT APPL-RESULT FROM APPL-RESULT
            } else {
                applResult = 12;                    // ADD 12 TO ZERO GIVING APPL-RESULT
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR CLOSING CARDFILE");
                ioStatus = cardfileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9999-ABEND-PROGRAM, {@code CBACT02C.cbl:154-158}. */
        private void abendProgram9999() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** 9910-DISPLAY-IO-STATUS, {@code CBACT02C.cbl:161-174}. */
        private void displayIoStatus9910() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    /**
     * CARD-RECORD as DISPLAY shows it, 150 characters ({@code legacy/app/cpy/CVACT02Y.cpy:4-11}): the fields of the
     * card in the layout of the copybook, and the FILLER X(59) ({@code CVACT02Y.cpy:11}) as the bytes the record holds
     * there ({@code filler}, the column {@code filler_bytes} of decision D16): DISPLAY of the group shows every byte of
     * it, FILLER included.
     */
    static String cardRecord(Card c, byte[] filler) {
        return CARD_RECORD.characters(Map.of(
                "CARD-NUM", c.cardNumber(),
                "CARD-ACCT-ID", c.accountId(),
                "CARD-CVV-CD", c.cvvCode(),
                "CARD-EMBOSSED-NAME", c.embossedName(),
                "CARD-EXPIRAION-DATE", c.expirationDate(),
                "CARD-ACTIVE-STATUS", c.activeStatus()), filler);
    }
}
