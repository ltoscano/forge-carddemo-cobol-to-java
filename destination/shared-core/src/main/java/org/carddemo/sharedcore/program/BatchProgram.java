package org.carddemo.sharedcore.program;

/**
 * A translated batch program, launched as the job step that ran the COBOL program. Registered for
 * one resource of its own, {@code META-INF/carddemo/programs/<PROGRAM>} (one line: the name of the class; see
 * {@link Programs}), in the resources of its
 * context module, with a public no-argument constructor: everything it uses comes in the {@link JobStep}.
 */
public interface BatchProgram {

    /** The legacy PROGRAM-ID, upper case (for example {@code CBACT01C}). */
    String name();

    /**
     * Runs the step to its end. Returns the RETURN-CODE the COBOL program leaves at STOP RUN or GOBACK (0 unless it
     * sets one). A call of CEE3ABD is {@link Platform#abend}, which throws {@link Abend} out of this method: what
     * the program wrote before it stays written (decision F9).
     */
    int run(JobStep step);
}
