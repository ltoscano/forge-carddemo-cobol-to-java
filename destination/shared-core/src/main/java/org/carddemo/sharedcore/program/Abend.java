package org.carddemo.sharedcore.program;

import java.util.Optional;

/**
 * An abnormal end: a batch step that called CEE3ABD, or an online task that issued EXEC CICS ABEND. What happens
 * to what was written before it is the unit-of-work policy of the shared core ({@code UnitOfWorkPolicy}): in a
 * batch step, writes to former VSAM files stay written and recoverable data is kept to the last checkpoint (F9);
 * in an online task, the task's unit of work is rolled back (S13). The caller decides the exit status of a step.
 * An online task that sent something to the terminal before it abended (every CardDemo abend routine sends
 * ABEND-DATA, then issues EXEC CICS ABEND) says what it sent in {@link #before()} (decision PC8).
 */
public final class Abend extends RuntimeException {

    private final String code;
    private final int timing;
    private final transient Reply before;   // an exception is serializable; a reply is not

    public Abend(String code, int timing) {
        this(code, timing, null);
    }

    /** An online abend after the task had sent {@code before} (its sends and messages; its transfer is ignored). */
    public Abend(String code, int timing, Reply before) {
        super("abend " + code + (timing == 0 ? "" : " timing " + timing));
        this.code = code;
        this.timing = timing;
        this.before = before;
    }

    /** What the online task sent before it abended; empty if nothing, or for a batch step. */
    public Optional<Reply> before() {
        return Optional.ofNullable(before);
    }

    /** The abend code: the decimal user code of CEE3ABD ({@code 999}), or the four characters of ABCODE. */
    public String code() {
        return code;
    }

    /** The timing argument of CEE3ABD (0: at once); 0 for an online abend. */
    public int timing() {
        return timing;
    }
}
