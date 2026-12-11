package org.carddemo.batch;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.carddemo.batch.intrdr.InternalReader;
import org.carddemo.batch.intrdr.JobsQueue;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.schedule.ScheduleRun;
import org.carddemo.batch.schedule.ScheduleTimers;
import org.carddemo.batch.schedule.Scheduler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;

/**
 * {@code --job=NAME} on the command line runs that job once and ends the application with the job's condition code
 * (the highest return code of its steps, at most 255), or 255 after an abend or a JCL error. The jobs a step of it
 * submitted through the internal reader ({@code INTRDRJ1.JCL:17-18}) are run before the application ends; their
 * condition codes are not the job's, as on z/OS. {@code --internal-reader} reads the queue JOBS of the broker and runs
 * the jobs written there ({@code CORPT00C.cbl:462-535}) until the application is stopped.
 *
 * <p>{@code --schedule=CHAIN[,CHAIN...]} orders the chains of the schedulers ({@code Schedules}: {@code controlm-1}
 * to {@code controlm-5}, {@code ca7-1} to {@code ca7-3}, {@code full-batch}, {@code posting}, {@code interest},
 * {@code refresh}) for the ODATE of {@code --odate=YYYYMMDD} (the clock's date if absent), through the same guard as
 * the timers, prints what each job did, and ends with 0 when every job ended OK (or had ended OK before for that
 * ODATE), 8 otherwise (decision BS7). Without any of these options the application runs nothing; it stays up only
 * while the timers of the calendar are enabled ({@code carddemo.batch.schedule.timers.enabled}), which they are not
 * by default.
 */
@Component
public class JobCommand implements ApplicationRunner, ExitCodeGenerator {

    private final BatchJobs jobs;
    private final InternalReader internalReader;
    private final JobsQueue jobsQueue;
    private final Scheduler scheduler;
    private final ScheduleTimers timers;
    private final Clock clock;
    private int exitCode;

    public JobCommand(BatchJobs jobs, InternalReader internalReader, JobsQueue jobsQueue, Scheduler scheduler,
            ScheduleTimers timers, ObjectProvider<Clock> clock) {
        this.jobs = jobs;
        this.internalReader = internalReader;
        this.jobsQueue = jobsQueue;
        this.scheduler = scheduler;
        this.timers = timers;
        this.clock = clock.getIfAvailable(Clock::systemDefaultZone);
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {
        if (args.containsOption("job")) {
            for (String name : args.getOptionValues("job")) {
                JobExecution execution = jobs.launch(name);
                JobResult result = jobs.result(execution.getId());
                System.out.println(name + " ENDED " + result.exitCode());
                exitCode = Math.max(exitCode, result.failure().isPresent() ? 255 : Math.min(255, result.highestReturnCode()));
            }
            while (!internalReader.awaitIdle(Duration.ofMinutes(1))) {
                System.out.println("waiting for the jobs read by the internal reader");
            }
        }
        if (args.containsOption("schedule")) {
            LocalDate odate = args.containsOption("odate")
                    ? LocalDate.parse(args.getOptionValues("odate").getFirst(), DateTimeFormatter.BASIC_ISO_DATE)
                    : LocalDate.now(clock);
            List<String> chains = args.getOptionValues("schedule").stream()
                    .flatMap(v -> Arrays.stream(v.split(","))).map(String::strip).filter(v -> !v.isEmpty()).toList();
            ScheduleRun run = scheduler.order(chains, odate);
            System.out.println("schedule " + chains + " ODATE " + odate.format(DateTimeFormatter.BASIC_ISO_DATE));
            run.report().forEach(System.out::println);
            exitCode = Math.max(exitCode, run.endedOk() ? 0 : 8);
            while (!internalReader.awaitIdle(Duration.ofMinutes(1))) {
                System.out.println("waiting for the jobs read by the internal reader");
            }
        }
        if (args.containsOption("internal-reader")) {
            jobsQueue.start();
            jobsQueue.awaitStop();
        }
        boolean command = args.containsOption("job") || args.containsOption("schedule") || args.containsOption("internal-reader");
        if (!command && timers.enabled()) {
            System.out.println("schedule: " + timers.scheduled() + " timers enabled; running until stopped");
            new CountDownLatch(1).await();
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}
