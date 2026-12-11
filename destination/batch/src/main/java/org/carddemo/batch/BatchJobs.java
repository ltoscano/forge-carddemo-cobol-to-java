package org.carddemo.batch;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.carddemo.batch.jcl.JobDefinition;
import org.carddemo.batch.jcl.Jobs;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.runner.JobRun;
import org.carddemo.batch.runner.JobRunner;
import org.carddemo.batch.runner.StepResult;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.builder.SimpleJobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.AbstractStep;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.stereotype.Component;

/**
 * Every job of {@link Jobs} as a Spring Batch job of the same name, with one Spring Batch step per JCL step, also of
 * the same name ({@code STEP05R.PRC001} for a procedure step). Its executions are recorded in the metadata tables of
 * the loader's migration V5, in schema {@code batch_metadata} ({@code spring.batch.jdbc.table-prefix}, decisions BM6
 * and BR1). A step's exit code is the JCL one ({@code CC 0004}, {@code FLUSH}, {@code ABEND U0999},
 * {@code JCL ERROR}); an abend or a JCL error fails the step, and the job, as it ends the job on z/OS; the job's exit
 * code is the job's ({@link JobResult#exitCode}). A job runs once per launch ({@link RunIdIncrementer}) and is not
 * restarted: z/OS jobs are submitted again, not restarted.
 *
 * <p>The steps are plain {@link AbstractStep}s, not tasklets: a tasklet step runs inside a transaction of Spring
 * Batch, and a program must write under the unit-of-work policy of the shared core, each write to a former VSAM
 * file durable when made (decision F9; JR10). The jobs are not beans, so Spring Boot launches none at start.
 */
@Component
public class BatchJobs {

    private final JobRunner runner;
    private final JobOperator operator;
    private final JobRepository repository;
    private final Map<String, Job> jobs = new LinkedHashMap<>();
    private final Map<Long, JobRun> running = new ConcurrentHashMap<>();
    private final Map<Long, JobResult> results = new ConcurrentHashMap<>();

    public BatchJobs(JobRunner runner, JobRepository repository, JobOperator operator) {
        this.runner = runner;
        this.operator = operator;
        this.repository = repository;
        for (JobDefinition definition : Jobs.all()) {
            jobs.put(definition.name(), build(definition, repository));
        }
    }

    public List<String> names() {
        return List.copyOf(jobs.keySet());
    }

    public Job job(String name) {
        Job j = jobs.get(name);
        if (j == null) {
            throw new IllegalArgumentException("no job " + name + "; the jobs are " + jobs.keySet());
        }
        return j;
    }

    /** Launches a new run of the job and waits for its end. */
    public JobExecution launch(String name) {
        try {
            return operator.startNextInstance(job(name));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("job " + name + " could not be launched: " + e, e);
        }
    }

    /**
     * Launches a new run of a job that is not one of {@link Jobs#all()}, built as they are: a job read by the internal
     * reader, its values bound from its cards (unit batch-internal-reader). Waits for its end.
     */
    public JobExecution launch(JobDefinition definition) {
        try {
            return operator.startNextInstance(build(definition, repository));
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("job " + definition.name() + " could not be launched: " + e, e);
        }
    }

    /** The result of a finished execution, by its id. */
    public JobResult result(long jobExecutionId) {
        JobResult r = results.get(jobExecutionId);
        if (r == null) {
            throw new IllegalArgumentException("no finished execution " + jobExecutionId);
        }
        return r;
    }

    private Job build(JobDefinition definition, JobRepository repository) {
        JobExecutionListener listener = new JobExecutionListener() {
            @Override
            public void beforeJob(JobExecution execution) {
                running.put(execution.getId(), runner.start(definition, Long.toString(execution.getId())));
            }

            @Override
            public void afterJob(JobExecution execution) {
                JobRun run = running.remove(execution.getId());
                if (run != null) {
                    JobResult r = run.finish();
                    results.put(execution.getId(), r);
                    execution.setExitStatus(new ExitStatus(r.exitCode(), r.failure().map(StepResult::message).orElse("")));
                }
            }
        };
        SimpleJobBuilder builder = null;
        for (int i = 0; i < definition.steps().size(); i++) {
            JclStep step = new JclStep(definition.steps().get(i).qualifiedName(), i, repository);
            builder = builder == null
                    ? new JobBuilder(definition.name(), repository).incrementer(new RunIdIncrementer()).preventRestart()
                            .listener(listener).start(step)
                    : builder.next(step);
        }
        return builder.build();
    }

    /** One JCL step of the run of the job execution. */
    private final class JclStep extends AbstractStep {

        private final int index;

        JclStep(String name, int index, JobRepository repository) {
            super(name);
            this.index = index;
            setJobRepository(repository);
            setObservationRegistry(io.micrometer.observation.ObservationRegistry.NOOP);
        }

        @Override
        protected void doExecute(StepExecution stepExecution) {
            JobRun run = running.get(stepExecution.getJobExecution().getId());
            StepResult r = run.step(index);
            stepExecution.setExitStatus(new ExitStatus(r.exitCode(), r.message()));
            if (r.status() == StepResult.Status.ABENDED || r.status() == StepResult.Status.JCL_ERROR) {
                throw new IllegalStateException(r.step() + " " + r.exitCode() + (r.message().isEmpty() ? "" : ": " + r.message()));
            }
        }
    }
}
