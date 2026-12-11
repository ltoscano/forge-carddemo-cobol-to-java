package org.carddemo.batch.jcl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A job of the legacy, read once from its JCL and kept here: its name and its steps in order.
 *
 * @param name   the job name ({@code POSTTRAN})
 * @param source the JCL member, or the decision that defines a job no JCL has (CBTRN01C, S6)
 * @param steps  the steps, procedures expanded
 */
public record JobDefinition(String name, String source, List<Step> steps) {

    public JobDefinition {
        steps = List.copyOf(steps);
        Set<String> names = new HashSet<>();
        for (Step s : steps) {
            if (!names.add(s.qualifiedName())) {
                throw new IllegalArgumentException(name + ": two steps named " + s.qualifiedName());
            }
        }
    }

    public static JobDefinition of(String name, String source, Step... steps) {
        return new JobDefinition(name, source, List.of(steps));
    }
}
