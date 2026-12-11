package org.carddemo.batch.runner;

import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.jcl.JobDefinition;
import org.carddemo.batch.utility.FtpEndpoint;
import org.carddemo.sharedcore.program.Platform;

/**
 * Runs the jobs of the legacy: each step in order, as z/OS would, with the datasets of the {@link Catalog}. A step
 * runs a utility ({@code org.carddemo.batch.utility}) or a translated program, found by its name through the
 * registry of the shared core ({@code Programs}) and launched through its contract ({@code BatchProgram}, decision
 * P1). The job log of every step is written to the spool folder, one file per step, and a summary of the job.
 */
public final class JobRunner {

    private final Catalog catalog;
    private final DataSource database;
    private final Clock clock;
    private final Platform platform;
    private final Path spool;
    private final Optional<FtpEndpoint> ftp;
    private final Optional<URI> region;
    private final Optional<Intrdr> intrdr;

    /**
     * @param catalog  where the datasets are
     * @param database the database of the tables, given to the programs (each writes under the unit-of-work policy
     *                 of the shared core, F9: the runner opens no transaction around a step)
     * @param clock    the clock the programs read (CURRENT-DATE, ACCEPT FROM DATE)
     * @param platform CEE3ABD and MVSWAIT
     * @param spool    where the job logs are written
     */
    public JobRunner(Catalog catalog, DataSource database, Clock clock, Platform platform, Path spool) {
        this(catalog, database, clock, platform, spool, Optional.empty());
    }

    /** The same, with the FTP endpoint the FTP steps send to (decision S15); empty when none is configured. */
    public JobRunner(Catalog catalog, DataSource database, Clock clock, Platform platform, Path spool,
            Optional<FtpEndpoint> ftp) {
        this(catalog, database, clock, platform, spool, ftp, Optional.empty());
    }

    /**
     * The same, with the online region the SDSF steps send their operator commands to (its base URL, the
     * {@code online} service; decision S5); empty when none is configured.
     */
    public JobRunner(Catalog catalog, DataSource database, Clock clock, Platform platform, Path spool,
            Optional<FtpEndpoint> ftp, Optional<URI> region) {
        this(catalog, database, clock, platform, spool, ftp, region, Optional.empty());
    }

    /**
     * The same, with the internal reader that takes what a step writes to {@code SYSOUT=(class,INTRDR)} when the step
     * ends; empty: those records stay in the spool of the step and no job is submitted.
     */
    public JobRunner(Catalog catalog, DataSource database, Clock clock, Platform platform, Path spool,
            Optional<FtpEndpoint> ftp, Optional<URI> region, Optional<Intrdr> intrdr) {
        this.intrdr = intrdr;
        this.region = region;
        this.catalog = catalog;
        this.database = database;
        this.clock = clock;
        this.platform = platform;
        this.spool = spool;
        this.ftp = ftp;
    }

    /** Runs every step of the job. */
    public JobResult run(JobDefinition job, String runId) {
        JobRun run = start(job, runId);
        for (int i = 0; i < job.steps().size(); i++) {
            run.step(i);
        }
        return run.finish();
    }

    /** A run of the job whose steps the caller runs one at a time (the Spring Batch job does). */
    public JobRun start(JobDefinition job, String runId) {
        return new JobRun(job, runId, this);
    }

    Catalog catalog() {
        return catalog;
    }

    DataSource database() {
        return database;
    }

    Clock clock() {
        return clock;
    }

    Platform platform() {
        return platform;
    }

    Path spool() {
        return spool;
    }

    Optional<FtpEndpoint> ftp() {
        return ftp;
    }

    Optional<URI> region() {
        return region;
    }

    Optional<Intrdr> intrdr() {
        return intrdr;
    }
}
