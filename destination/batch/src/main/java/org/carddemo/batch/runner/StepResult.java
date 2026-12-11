package org.carddemo.batch.runner;

import java.util.List;

/**
 * How a step of a job ended.
 *
 * @param step       the qualified step name ({@code STEP05R.PRC001})
 * @param program    the program of the EXEC statement
 * @param status     what happened
 * @param returnCode the return code of a step that ran to its end; 0 otherwise
 * @param abendCode  for an abend: {@code U0999} for a user abend (CEE3ABD), {@code S806} for a program that has no
 *                   translation, {@code EXCEPTION} for a Java exception out of the step; empty otherwise
 * @param log        the job log of the step: what the program DISPLAYed, or the utility's messages
 * @param message    why the step did not run or ended abnormally; empty otherwise
 */
public record StepResult(String step, String program, Status status, int returnCode, String abendCode, List<String> log,
        String message) {

    public enum Status {
        /** The step ran to its end, with a return code. */
        RAN,
        /** The step ended abnormally. */
        ABENDED,
        /** The step was bypassed: by its COND, or because an earlier step ended the job. */
        FLUSHED,
        /** A dataset of the step could not be allocated: the step did not run and the job ended. */
        JCL_ERROR
    }

    public StepResult {
        log = List.copyOf(log);
    }

    /** The exit code shown for the step: {@code CC 0004}, {@code ABEND U0999}, {@code FLUSH}, {@code JCL ERROR}. */
    public String exitCode() {
        return switch (status) {
            case RAN -> String.format("CC %04d", returnCode);
            case ABENDED -> "ABEND " + abendCode;
            case FLUSHED -> "FLUSH";
            case JCL_ERROR -> "JCL ERROR";
        };
    }
}
