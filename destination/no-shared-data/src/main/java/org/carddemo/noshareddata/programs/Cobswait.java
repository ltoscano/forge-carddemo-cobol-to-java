package org.carddemo.noshareddata.programs;

import java.math.BigDecimal;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;

/**
 * COBSWAIT, "utility program to wait (parm in centiseconds)" ({@code legacy/app/cbl/COBSWAIT.cbl}): reads the delay
 * from SYSIN and calls the assembler routine MVSWAIT with it. Started by job WAITSTEP, step WAIT, whose in-stream
 * SYSIN starts with {@code 00003600} ({@code legacy/app/jcl/WAITSTEP.jcl}).
 *
 * <p>No copybook. MVSWAIT is not a program of the application: its call is {@link
 * org.carddemo.sharedcore.program.Platform#waitCentiseconds} (decision I13), which the batch application makes a real
 * wait and a test environment records.
 */
public final class Cobswait implements BatchProgram {

    /** MVSWAIT-TIME PIC 9(8) COMP ({@code COBSWAIT.cbl:30}). */
    private static final FieldType MVSWAIT_TIME = FieldType.of("9(8)", Usage.COMP);

    /** PARM-VALUE PIC X(8) ({@code COBSWAIT.cbl:31}). */
    private static final FieldType PARM_VALUE = FieldType.alphanumeric(8, false);

    /**
     * PARM-VALUE as the sending field of a MOVE to a numeric field: an alphanumeric sender is read as an unsigned
     * integer of as many digits as it has characters, PIC 9(8) DISPLAY.
     */
    private static final FieldType PARM_VALUE_AS_NUMBER = FieldType.of("9(8)", Usage.DISPLAY);

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    @Override
    public String name() {
        return "COBSWAIT";
    }

    /** PROCEDURE DIVISION, {@code COBSWAIT.cbl:34-40}. */
    @Override
    public int run(JobStep step) {
        String parmValue = step.acceptFromSysin(PARM_VALUE.picture().length());  // ACCEPT PARM-VALUE FROM SYSIN.
        BigDecimal mvswaitTime = Store.move(asNumber(parmValue), MVSWAIT_TIME,   // MOVE PARM-VALUE TO MVSWAIT-TIME.
                CompilerProfile.PROVISIONAL);
        step.platform().waitCentiseconds(mvswaitTime.longValueExact());          // CALL 'MVSWAIT' USING MVSWAIT-TIME.
        return 0;                                  // STOP RUN; RETURN-CODE is the 0 that MVSWAIT leaves in R15
    }

    /**
     * The value of PARM-VALUE when it is moved to a numeric field: its eight characters read as the zoned digits of
     * PIC 9(8). Characters that are not eight digits are refused: the platforms do not agree on what such a MOVE
     * gives (the reference runtime reads {@code 3600    } as 3600 and {@code 12A4    } as 0, z/OS packs the low
     * half-bytes) and no recording shows it; see the pull request of this program.
     */
    private static BigDecimal asNumber(String parmValue) {
        return CODEC.decode(PARM_VALUE_AS_NUMBER, Text.encode(parmValue, PARM_VALUE, CodePage.CP037)).orThrow();
    }
}
