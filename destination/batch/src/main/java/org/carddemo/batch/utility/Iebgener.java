package org.carddemo.batch.utility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.utility.Records.UtilityException;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Dataset;

/**
 * IEBGENER as the jobs use it: {@code SYSIN DD DUMMY} (no control statements), every record of SYSUT1 copied
 * unchanged, in order, to SYSUT2, a sequential dataset written from its start ({@code legacy/app/jcl/DUSRSECJ.jcl:32-52},
 * {@code DEFGDGD.jcl:36-43, 59-66, 82-89}). SYSUT1 is a sequential dataset with the attributes the job gives it, or
 * in-stream data ({@code DD *}), whose records are the cards: 80 bytes each, the text of the card padded with blanks,
 * in code page 037 as every dataset of the destination (decision S8).
 *
 * <p>Return code 0 when the copy is done. 12, with nothing written, when SYSIN has control statements (the jobs give
 * none), when a DD is missing, when SYSUT2 is not a sequential dataset, or when a record of SYSUT1 is not of the
 * length of SYSUT2 (IEBGENER without control statements does not reformat; decision DJ5).
 */
public final class Iebgener implements Utility {

    /** The length of a card image, the record of in-stream data. */
    static final int CARD = 80;

    @Override
    public int run(UtilityStep step) {
        try {
            if (step.dd("SYSIN").map(a -> !a.cards().isEmpty()).orElse(false)) {
                throw new UtilityException("SYSIN holds control statements: only SYSIN DD DUMMY is understood by this IEBGENER");
            }
            Allocation in = step.dd("SYSUT1").orElseThrow(() -> new UtilityException("DD SYSUT1 is not in the step"));
            Allocation out = step.dd("SYSUT2").orElseThrow(() -> new UtilityException("DD SYSUT2 is not in the step"));
            if (out.parts().size() != 1 || out.parts().get(0).dataset() == null
                    || out.parts().get(0).dataset().kind() != Dataset.Kind.FILE) {
                throw new UtilityException("SYSUT2 is not one sequential dataset");
            }
            Allocation.Bound target = out.parts().get(0);
            int length = Records.length(target, step.catalog());
            List<byte[]> records = new ArrayList<>();
            for (Allocation.Bound part : in.parts()) {
                records.addAll(part.inStream() ? cards(part.cards()) : Records.read(part, step.catalog()));
            }
            for (byte[] r : records) {
                if (r.length != length) {
                    throw new UtilityException("a record of " + r.length + " bytes in SYSUT1, SYSUT2 has LRECL " + length);
                }
            }
            Records.writeFile(target.dataset().file(), records);
            target.dataset().allocate();
            step.log().line("NUMBER OF RECORDS COPIED WAS " + records.size());
            step.log().line("PROCESSING ENDED AT EOD");
            return 0;
        } catch (UtilityException e) {
            step.log().line("ERROR: " + e.getMessage());
            return 12;
        }
    }

    /**
     * In-stream cards as records: each card's text padded with blanks to 80 bytes, in code page 037. Also what a
     * program reads from a DD of in-stream data ({@code org.carddemo.batch.runner.JobRun}).
     */
    public static List<byte[]> cards(List<String> cards) {
        List<byte[]> records = new ArrayList<>();
        for (String card : cards) {
            String text = card.length() > CARD ? card.substring(0, CARD) : card;
            byte[] r = CodePage.CP037.encode(text + " ".repeat(CARD - text.length()));
            records.add(Arrays.copyOf(r, CARD));
        }
        return records;
    }
}
