package org.carddemo.batch.runner;

import java.util.List;

/**
 * Where the records a step writes to {@code SYSOUT=(class,INTRDR)} go when the step ends: the internal reader of the
 * system ({@code legacy/app/jcl/INTRDRJ1.JCL:18}), which reads them as jobs and runs them
 * ({@code org.carddemo.batch.intrdr.InternalReader}).
 */
@FunctionalInterface
public interface Intrdr {

    /**
     * Hands over the records a step wrote, as card images, in order, once the step has ended.
     *
     * @param source who wrote them, {@code job.step.dd}, for the job log
     * @param cards  the records, decoded from code page 037
     */
    void submit(String source, List<String> cards);
}
