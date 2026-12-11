package org.carddemo.batch.schedule;

import org.carddemo.batch.BatchJobs;
import org.carddemo.batch.runner.JobResult;

/** Runs the job of a node and says how it ended, as the scheduler sees it. */
@FunctionalInterface
public interface NodeLauncher {

    /**
     * The highest condition code of a job that the schedulers take as ended OK (decision BS3): Control-M for z/OS
     * takes a job as ended NOTOK when it abends, has a JCL error, or ends a step with a condition code above
     * {@code MAXCCOK}, 4 unless the site sets another (from the vendor's documentation; not verified by execution).
     */
    int MAX_CC_OK = 4;

    JobEnd run(Node node);

    /**
     * @param ok       ended OK: the successors may start
     * @param exitCode how it ended, as the job log shows it ({@code CC 0004}, {@code ABEND U0999})
     */
    record JobEnd(boolean ok, String exitCode) {
    }

    /** How a run of a job of the legacy ended, for a scheduler. */
    static JobEnd of(JobResult result) {
        return new JobEnd(result.failure().isEmpty() && result.highestReturnCode() <= MAX_CC_OK, result.exitCode());
    }

    /** The jobs of the batch application: a node runs its member as a Spring Batch job ({@link BatchJobs}). */
    static NodeLauncher of(BatchJobs jobs) {
        return node -> of(jobs.result(jobs.launch(node.member()).getId()));
    }
}
