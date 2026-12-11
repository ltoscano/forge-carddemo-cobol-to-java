package org.carddemo.batch.schedule;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.AbstractStep;
import org.springframework.batch.core.step.StepExecution;

/**
 * The one guard against running the same job instance twice (decision S4): every launch of a node, by the timers or
 * by the command, goes through here. A job instance is a node for an ODATE: the Spring Batch job named as the node,
 * with the ODATE as its one identifying parameter, its executions in the metadata tables of the database
 * ({@code batch_metadata}, decision BM6). Spring Batch refuses a second launch of an instance that ended OK
 * ({@link JobInstanceAlreadyCompleteException}) or that is running, in this process or another
 * ({@link JobExecutionAlreadyRunningException}); an instance that ended NOTOK may be launched again, as an operator
 * reruns a job (decision BS5).
 */
public final class NodeGuard {

    static final String ODATE = "odate";
    private static final DateTimeFormatter YYYYMMDD = DateTimeFormatter.BASIC_ISO_DATE;

    private final JobRepository repository;
    private final JobOperator operator;

    public NodeGuard(JobRepository repository, JobOperator operator) {
        this.repository = repository;
        this.operator = operator;
    }

    /** How a launch through the guard ended. */
    public enum Outcome {
        ENDED_OK,
        ENDED_NOTOK,
        /** Refused: the instance has ended OK already. */
        REFUSED_ENDED,
        /** Refused: the instance is running. */
        REFUSED_RUNNING
    }

    public record Launch(Outcome outcome, String exitCode) {
    }

    /** Launches the node for the ODATE, unless the guard refuses it, and waits for its end. */
    public Launch launch(Node node, LocalDate odate, NodeLauncher launcher) {
        AtomicReference<NodeLauncher.JobEnd> end = new AtomicReference<>();
        NodeLauncher recorded = n -> {
            NodeLauncher.JobEnd e = launcher.run(n);
            end.set(e);
            return e;
        };
        Job job = new JobBuilder(node.id(), repository).start(new NodeStep(node, recorded, repository)).build();
        JobExecution execution;
        try {
            execution = operator.start(job, parameters(odate));
        } catch (JobInstanceAlreadyCompleteException e) {
            return new Launch(Outcome.REFUSED_ENDED, "");
        } catch (JobExecutionAlreadyRunningException e) {
            return new Launch(Outcome.REFUSED_RUNNING, "");
        } catch (Exception e) {
            throw new IllegalStateException("node " + node.id() + " could not be launched for " + odate + ": " + e, e);
        }
        String exitCode = end.get() == null ? execution.getExitStatus().getExitCode() : end.get().exitCode();
        return new Launch(execution.getStatus() == BatchStatus.COMPLETED ? Outcome.ENDED_OK : Outcome.ENDED_NOTOK, exitCode);
    }

    /** The last execution of the node's instance for the ODATE, if it was ever launched. */
    public Optional<JobExecution> last(Node node, LocalDate odate) {
        return Optional.ofNullable(repository.getLastJobExecution(node.id(), parameters(odate)));
    }

    /** Whether the node's instance for the ODATE has ended OK. */
    public boolean endedOk(Node node, LocalDate odate) {
        return last(node, odate).map(e -> e.getStatus() == BatchStatus.COMPLETED).orElse(false);
    }

    static JobParameters parameters(LocalDate odate) {
        return new JobParametersBuilder().addString(ODATE, odate.format(YYYYMMDD), true).toJobParameters();
    }

    /** The one step of a node: its job, run by the launcher; a job that ends NOTOK fails the step and the node. */
    private static final class NodeStep extends AbstractStep {

        private final Node node;
        private final NodeLauncher launcher;

        NodeStep(Node node, NodeLauncher launcher, JobRepository repository) {
            super(node.member());
            this.node = node;
            this.launcher = launcher;
            setJobRepository(repository);
            setObservationRegistry(io.micrometer.observation.ObservationRegistry.NOOP);
        }

        @Override
        protected void doExecute(StepExecution stepExecution) {
            NodeLauncher.JobEnd end = launcher.run(node);
            stepExecution.setExitStatus(new ExitStatus(end.ok() ? "ENDED OK" : "ENDED NOTOK", end.exitCode()));
            if (!end.ok()) {
                throw new IllegalStateException(node.id() + " ended NOTOK: " + end.exitCode());
            }
        }
    }
}
