package org.carddemo.batch.schedule;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * {@code carddemo.batch.schedule}: the calendar of the timers ({@code application.yaml}), disabled unless
 * {@code timers.enabled} is true (decision S4).
 */
@ConfigurationProperties("carddemo.batch.schedule")
public record ScheduleProperties(@DefaultValue Timers timers) {

    /**
     * @param enabled  false unless set: no timer is created
     * @param calendar when each chain is ordered
     */
    public record Timers(@DefaultValue("false") boolean enabled, @DefaultValue List<Entry> calendar) {

        public Timers {
            calendar = calendar == null ? List.of() : List.copyOf(calendar);
        }
    }

    /**
     * @param cron   a Spring cron expression (second, minute, hour, day of month, month, day of week), in the zone of
     *               the application's clock
     * @param chains the chains ordered together when it fires ({@link Scheduler#chainIds()})
     */
    public record Entry(String cron, List<String> chains) {

        public Entry {
            chains = List.copyOf(chains);
        }
    }
}
