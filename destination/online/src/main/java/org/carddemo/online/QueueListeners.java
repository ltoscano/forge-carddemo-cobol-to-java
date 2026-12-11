package org.carddemo.online;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.Session;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.carddemo.sharedcore.program.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.jms.listener.DefaultMessageListenerContainer;
import org.springframework.jms.listener.SessionAwareMessageListener;

/**
 * The queue edges of the region (unit online-queue-edges, decision I7): in the legacy a message arriving on a request
 * queue made the trigger monitor start the transaction of the queue (CDRD, CDRA: {@code app/app-vsam-mq/csd/CRDDEMOM.csd};
 * CP00: {@code app/app-authorization-ims-db2-mq/csd/CRDDEMO2.csd}), whose program got the message with MQGET. Here one
 * listener per queue of {@code queue-triggers.tsv} starts, for each message, one task of the region with that message as
 * its stimulus ({@link Region#started}; one task, one message: decision CD3).
 *
 * <p>The message is received in a transacted JMS session of its own, and stays on its queue until the task says what
 * became of it (decision QER1): consumed (MQGET outside syncpoint, at once, {@code COPAUA0C.cbl:389}; under syncpoint,
 * at the SYNCPOINT or the end of the task, {@code CODATE01.cbl:296}) commits the session; backed out (the task abended
 * or rolled back before that) rolls it back, and the broker gives the message again to a new task, as MQ leaves a
 * backed-out message on its queue for the next trigger. A message the program never got (it failed before its MQGET)
 * stays on its queue the same way. How many times the broker gives a message again before it moves it aside is the
 * broker's setting (Artemis: max-delivery-attempts of the address), as the backout threshold of an MQ queue is the
 * queue's (no queue is defined under {@code legacy/}). The messages the task puts go through the region
 * ({@link RegionConfiguration#queues}), each in a session of its own, so that a put outside syncpoint is not undone with
 * the get.
 *
 * <p>One consumer per queue: the messages of a queue start their tasks one after the other, in the order of the queue,
 * as one triggered task drained the queue in the legacy ({@code CODATE01.cbl:164}, PERFORM 4000-MAIN-PROCESS UNTIL
 * NO-MORE-MSGS). What is not reproduced: the wait of the MQGET (MQGMO-WAIT, WAITINTERVAL 5000, {@code CODATE01.cbl:286});
 * the task's next MQGET answers NO-MSG-AVAILABLE at once and the next message starts the next task (CD3).
 */
final class QueueListeners implements SmartLifecycle {

    private static final Logger LOG = LoggerFactory.getLogger(QueueListeners.class);

    /** A queue and the transaction its messages start, with where the pair comes from. */
    record Trigger(String queue, String transactionId, String source) {
    }

    private final List<DefaultMessageListenerContainer> containers = new ArrayList<>();
    private volatile boolean running;

    QueueListeners(ConnectionFactory connectionFactory, Region region, Csd csd, List<Trigger> triggers) {
        for (Trigger t : triggers) {
            if (csd.transaction(t.transactionId()).isEmpty()) {
                throw new IllegalStateException("queue " + t.queue() + " triggers " + t.transactionId() + ", which no CSD defines");
            }
            DefaultMessageListenerContainer c = new DefaultMessageListenerContainer();
            c.setConnectionFactory(connectionFactory);
            c.setDestinationName(t.queue());
            c.setSessionTransacted(true);
            c.setConcurrentConsumers(1);
            c.setMaxConcurrentConsumers(1);
            c.setMessageListener((SessionAwareMessageListener<jakarta.jms.Message>) (message, session) ->
                    task(region, t, MqMessages.received(t.queue(), message), session));
            c.setBeanName("queue-listener-" + t.queue());
            c.afterPropertiesSet();
            containers.add(c);
        }
    }

    /** The triggers of the region, from {@code queue-triggers.tsv} of this package. */
    static List<Trigger> installed() {
        List<Trigger> out = new ArrayList<>();
        try (InputStream in = QueueListeners.class.getResourceAsStream("queue-triggers.tsv")) {
            if (in == null) {
                throw new IllegalStateException("missing resource queue-triggers.tsv");
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = r.readLine(); line != null; line = r.readLine()) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    String[] f = line.split("\t");
                    out.add(new Trigger(f[0], f[1], f[2]));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }

    /** One task for one message; the session is committed or rolled back as the task says (QER1). */
    private static void task(Region region, Trigger t, Task.MessageArrived message, Session session) throws JMSException {
        boolean[] settled = {false};
        Region.Gets gets = new Region.Gets() {
            @Override
            public void consumed(Task.MessageArrived m) {
                settle(session, true, t);
                settled[0] = true;
            }

            @Override
            public void backedOut(Task.MessageArrived m) {
                settle(session, false, t);
                settled[0] = true;
            }
        };
        Region.Outcome o;
        try {
            o = region.started(t.transactionId(), message, gets);
        } catch (RuntimeException | Error failure) {
            LOG.error("queue {}: the task of transaction {} failed outside its programs", t.queue(), t.transactionId(), failure);
            if (!settled[0]) {
                session.rollback();
            }
            return;
        }
        if (o.end().kind() != Region.EndKind.RETURN) {
            LOG.warn("queue {}: transaction {} ended {} {}", t.queue(), t.transactionId(), o.end().kind(), o.end().abendCode().orElse(""));
        }
        if (!settled[0]) {
            session.rollback();          // never got: the message stays on its queue
        }
    }

    private static void settle(Session session, boolean consumed, Trigger t) {
        try {
            if (consumed) {
                session.commit();
            } else {
                session.rollback();
            }
        } catch (JMSException e) {
            // The task goes on: a get the broker did not record as consumed is given again (a duplicate task), one it did
            // not roll back is lost; reported, as the broker failures of G8.
            LOG.error("queue {}: the broker failed to {} the message of transaction {}", t.queue(), consumed ? "commit" : "roll back",
                    t.transactionId(), e);
        }
    }

    @Override
    public void start() {
        containers.forEach(DefaultMessageListenerContainer::start);
        running = true;
    }

    @Override
    public void stop() {
        containers.forEach(DefaultMessageListenerContainer::stop);
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    /** Stops the listeners and releases their connections (the application context closing). */
    void destroy() {
        containers.forEach(DefaultMessageListenerContainer::destroy);
    }
}
