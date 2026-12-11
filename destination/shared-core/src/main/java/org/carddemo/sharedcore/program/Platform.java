package org.carddemo.sharedcore.program;

/**
 * The services of the platform that the legacy programs call and that are not COBOL: Language Environment's
 * CEE3ABD and the assembler routine MVSWAIT (COBDATFT, also assembler, is a pure function and is translated as
 * one). A test environment gives an implementation that records the calls as the reference stubs printed them
 * ({@code references/stubs/}); the batch application gives the real ones.
 */
public interface Platform {

    /** CALL 'CEE3ABD' USING code, timing: ends the step abnormally. Never returns: throws {@link Abend}. */
    Abend abend(int code, int timing);

    /** CALL 'MVSWAIT' USING centiseconds: suspends the step for that time. */
    void waitCentiseconds(long centiseconds);
}
