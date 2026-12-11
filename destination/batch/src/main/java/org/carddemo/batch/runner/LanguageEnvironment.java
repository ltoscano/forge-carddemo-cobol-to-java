package org.carddemo.batch.runner;

import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Platform;

/**
 * The platform services of the batch application: CEE3ABD ends the step abnormally with the user code it is given
 * (the runner shows it as {@code ABEND U<code>}), MVSWAIT suspends the step for the time it is given (decision I13
 * made the wait real in the batch application).
 */
public final class LanguageEnvironment implements Platform {

    @Override
    public Abend abend(int code, int timing) {
        throw new Abend(Integer.toString(code), timing);
    }

    @Override
    public void waitCentiseconds(long centiseconds) {
        try {
            Thread.sleep(centiseconds * 10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("the wait of the step was interrupted", e);
        }
    }
}
