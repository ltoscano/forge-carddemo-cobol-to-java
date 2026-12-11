package org.carddemo.batch.schedule;

import java.time.Clock;
import org.carddemo.batch.BatchJobs;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The schedule of the batch application (unit batch-schedule, decision S4): the chains of {@link Schedules}, run by
 * the jobs of {@link BatchJobs} through the one guard, launched by the command ({@code --schedule}) or by the timers
 * of the calendar, which are created only when enabled.
 */
@Configuration
@EnableConfigurationProperties(ScheduleProperties.class)
public class ScheduleConfiguration {

    @Bean
    NodeGuard nodeGuard(JobRepository repository, JobOperator operator) {
        return new NodeGuard(repository, operator);
    }

    @Bean
    Scheduler scheduler(NodeGuard guard, BatchJobs jobs) {
        return new Scheduler(Schedules.all(), guard, NodeLauncher.of(jobs));
    }

    @Bean(initMethod = "start", destroyMethod = "close")
    ScheduleTimers scheduleTimers(ScheduleProperties properties, Scheduler scheduler, ObjectProvider<Clock> clock) {
        return new ScheduleTimers(properties.timers(), clock.getIfAvailable(Clock::systemDefaultZone), (chains, odate) -> {
            System.out.println("timer: " + chains + " ODATE " + odate);
            try {
                scheduler.order(chains, odate).report().forEach(System.out::println);
            } catch (RuntimeException e) {
                System.out.println("timer: " + chains + " ODATE " + odate + " could not be run: " + e);
            }
        });
    }
}
