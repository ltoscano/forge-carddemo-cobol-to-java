package org.carddemo.online;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.Session;
import java.time.Clock;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.core.JmsTemplate;

/** The region as Spring beans: the CSD, the file states, the region and its terminals. */
@Configuration(proxyBeanMethods = false)
class RegionConfiguration {

    @Bean
    Csd csd() {
        return Csd.installed();
    }

    @Bean
    FileStates fileStates(Csd csd) {
        return new FileStates(csd);
    }

    /** The clock of the tasks (ASKTIME, CURRENT-DATE): the time zone of the container. */
    @Bean
    Clock regionClock() {
        return Clock.systemDefaultZone();
    }

    /**
     * The queues of the broker. The messages given at once are put in one transacted JMS session, committed after they
     * are all sent: all or none reach the broker, in order. Each message carries the descriptor the program set
     * ({@link MqMessages#send}: identity, reply-to queue, persistence, expiry, decision M64). If the broker fails, the
     * messages are lost and the region reports it (no two-phase commit, G8; the legacy's CICS and MQ shared one unit of
     * work, which a database and a broker without XA cannot).
     */
    @Bean
    Region.Queues queues(ConnectionFactory connectionFactory) {
        JmsTemplate jms = new JmsTemplate(connectionFactory);
        jms.setSessionTransacted(true);
        return messages -> jms.execute((Session session) -> {
            for (Reply.Message m : messages) {
                MqMessages.send(session, m);
            }
            session.commit();
            return null;
        }, true);
    }

    /** The listeners of the request queues: each message starts the transaction of its queue (unit online-queue-edges). */
    @Bean(destroyMethod = "destroy")
    QueueListeners queueListeners(ConnectionFactory connectionFactory, Region region, Csd csd) {
        return new QueueListeners(connectionFactory, region, csd, QueueListeners.installed());
    }

    @Bean
    Region region(Csd csd, DataSource dataSource, FileStates fileStates, Region.Queues queues, Clock regionClock) {
        return new Region(csd, Programs::online, dataSource, fileStates, queues, regionClock);
    }

    @Bean
    Terminals terminals(Region region) {
        return new Terminals(region);
    }
}
