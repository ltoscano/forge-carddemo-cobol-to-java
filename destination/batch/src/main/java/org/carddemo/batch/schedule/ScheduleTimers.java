package org.carddemo.batch.schedule;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;

/**
 * The timers of the schedule (decision S4): each entry of the calendar orders its chains when its cron expression
 * fires, for the ODATE of the clock's date, through the same {@link Scheduler} and guard as the command. Disabled
 * unless {@code carddemo.batch.schedule.timers.enabled} is true: then, and only then, a timer is created. The timers
 * fire one at a time (one thread).
 */
public final class ScheduleTimers implements AutoCloseable {

    private final ScheduleProperties.Timers timers;
    private final Clock clock;
    private final BiConsumer<List<String>, LocalDate> order;
    private ThreadPoolTaskScheduler scheduler;
    private int scheduled;

    /**
     * @param order what a timer does when it fires: in the application, {@link Scheduler#order} and the report
     */
    public ScheduleTimers(ScheduleProperties.Timers timers, Clock clock, BiConsumer<List<String>, LocalDate> order) {
        this.timers = timers;
        this.clock = clock;
        this.order = order;
    }

    public boolean enabled() {
        return timers.enabled();
    }

    /** Creates a timer for every entry of the calendar, if the timers are enabled; otherwise does nothing. */
    public synchronized void start() {
        if (!timers.enabled() || scheduler != null) {
            return;
        }
        scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("schedule-timer-");
        scheduler.initialize();
        for (ScheduleProperties.Entry e : timers.calendar()) {
            scheduler.schedule(() -> order.accept(e.chains(), LocalDate.now(clock)), new CronTrigger(e.cron(), clock.getZone()));
            scheduled++;
        }
    }

    /** The number of timers created: 0 while the timers are disabled. */
    public synchronized int scheduled() {
        return scheduled;
    }

    @Override
    public synchronized void close() {
        if (scheduler != null) {
            scheduler.shutdown();
            scheduler = null;
        }
    }
}
