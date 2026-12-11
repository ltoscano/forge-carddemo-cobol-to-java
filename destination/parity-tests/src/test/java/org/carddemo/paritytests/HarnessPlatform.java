package org.carddemo.paritytests;

import java.util.Locale;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.JobLog;
import org.carddemo.sharedcore.program.Platform;

/**
 * The platform of a reference case, as the reference run had it: the stubs of {@code references/stubs/} printed one
 * line in the job log for each call (decisions R2, R3), and this platform writes the same line, so that the job log
 * of a translation is compared line by line with the recording. It is the environment of the test, not an
 * expected value: the line is written when, and only when, the program makes the call.
 */
final class HarnessPlatform implements Platform {

    /** The exit status the stub of CEE3ABD left (MOVE 99 TO RETURN-CODE, references/stubs/CEE3ABD.cbl:25). */
    static final int ABEND_EXIT = 99;

    private final JobLog log;

    HarnessPlatform(JobLog log) {
        this.log = log;
    }

    /** {@code DISPLAY 'CEE3ABD (stub): ABEND CODE ' ABCODE ' TIMING ' TIMING} (CEE3ABD.cbl:23-24). */
    static String abendLine(int code, int timing) {
        return "CEE3ABD (stub): ABEND CODE " + binary(code) + " TIMING " + binary(timing);
    }

    /** {@code DISPLAY 'MVSWAIT (stub): WAIT OF ' DELAY-CS ' CENTISECONDS, NOT PERFORMED'} (MVSWAIT.cbl:19-20). */
    static String waitLine(long centiseconds) {
        return "MVSWAIT (stub): WAIT OF " + binary(centiseconds) + " CENTISECONDS, NOT PERFORMED";
    }

    /** A PIC S9(9) BINARY field as GnuCOBOL DISPLAYs it: the sign, then the 10 digits of a fullword. */
    private static String binary(long v) {
        return (v < 0 ? "-" : "+") + String.format(Locale.ROOT, "%010d", Math.abs(v));
    }

    @Override
    public Abend abend(int code, int timing) {
        log.line(abendLine(code, timing));
        throw new Abend(Integer.toString(code), timing);
    }

    @Override
    public void waitCentiseconds(long centiseconds) {
        log.line(waitLine(centiseconds));
    }
}
