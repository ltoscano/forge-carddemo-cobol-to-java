package org.carddemo.batch.runner;

import java.util.List;
import java.util.Optional;

/** How a job ended: each step, in order. */
public record JobResult(String job, String runId, List<StepResult> steps) {

    public JobResult {
        steps = List.copyOf(steps);
    }

    public StepResult step(String qualifiedName) {
        return steps.stream().filter(s -> s.step().equals(qualifiedName)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(job + " has no step " + qualifiedName));
    }

    /** The highest return code of the steps that ran (the job's condition code). */
    public int highestReturnCode() {
        return steps.stream().filter(s -> s.status() == StepResult.Status.RAN).mapToInt(StepResult::returnCode).max().orElse(0);
    }

    /** The first step that ended the job abnormally (an abend or a JCL error), if any. */
    public Optional<StepResult> failure() {
        return steps.stream().filter(s -> s.status() == StepResult.Status.ABENDED || s.status() == StepResult.Status.JCL_ERROR)
                .findFirst();
    }

    /** {@code CC 0004} for a job that ended normally, else the exit code of the step that ended it. */
    public String exitCode() {
        return failure().map(StepResult::exitCode).orElse(String.format("CC %04d", highestReturnCode()));
    }
}
