package org.carddemo.batch.utility;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.sharedcore.program.JobLog;

/**
 * What a utility step is given: its DD statements, allocated; the catalog (IDCAMS DELETE and DEFINE act on it); the
 * job log of the step (its SYSPRINT or SYSOUT); how to run an application program in the step (DSN RUN, under TSO).
 */
public record UtilityStep(String name, Map<String, Allocation> dds, Catalog catalog, JobLog log, ProgramLauncher programs) {

    /** A step in which no application program can be run. */
    public UtilityStep(String name, Map<String, Allocation> dds, Catalog catalog, JobLog log) {
        this(name, dds, catalog, log, ProgramLauncher.NONE);
    }

    public Optional<Allocation> dd(String ddName) {
        return Optional.ofNullable(dds.get(ddName));
    }

    /** The cards of an in-stream DD ({@code SYSIN DD *}); empty when the step has no such DD. */
    public List<String> cards(String ddName) {
        return dd(ddName).map(Allocation::cards).orElse(List.of());
    }
}
