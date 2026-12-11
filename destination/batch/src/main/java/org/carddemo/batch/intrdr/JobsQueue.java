package org.carddemo.batch.intrdr;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The reader of the transient-data queue {@code JOBS} ({@code legacy/app/csd/CARDDEMO.CSD:499}), which the region of
 * the destination puts on the broker, one text message per record, when the task of CORPT00C commits (unit
 * online-gateway, decisions I5 and S13; {@code CORPT00C.cbl:515-535}). Each message is one card, given to a
 * {@link InternalReader.Deck} in the order of the queue.
 *
 * <p>The messages are received in one transacted session, committed each time a card ends a job (the job, or the
 * stray cards before it, has then been read by the internal reader). The cards of a job not yet ended stay
 * uncommitted: if the reader stops or loses the broker, they are given again to the next reader, which reads them
 * from the start. Limits, stated: a job is consumed when it is read, before it runs, so a reader that dies between
 * the two loses it (it is never run twice); the JOB statement that ends the job before it is consumed with that job,
 * so a reader that dies before the new job ends loses that statement too, and the rest of the new job is rejected as
 * cards before a JOB statement. A message that is not text has no card: it is read as a blank card, which makes its
 * job unreadable (rejected), and the log says so.
 *
 * <p>Started by {@code --internal-reader} on the command line of the batch application ({@code JobCommand}); it runs
 * until the application stops. If the broker is not reachable it tries again every {@value #RETRY_MS} ms.
 */
public final class JobsQueue implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(JobsQueue.class);

    /** The queue CORPT00C writes to ({@code CORPT00C.cbl:517}). */
    public static final String QUEUE = "JOBS";
    static final long RECEIVE_MS = 500;
    static final long RETRY_MS = 5000;

    private final ConnectionFactory connectionFactory;
    private final InternalReader reader;
    private volatile boolean running;
    private Thread thread;

    public JobsQueue(ConnectionFactory connectionFactory, InternalReader reader) {
        this.connectionFactory = connectionFactory;
        this.reader = reader;
    }

    /** Starts reading the queue, in a thread of its own. */
    public synchronized void start() {
        if (thread != null) {
            return;
        }
        running = true;
        thread = new Thread(this::loop, "intrdr-" + QUEUE);
        thread.start();
    }

    /** Waits until the reader has stopped. */
    public void awaitStop() throws InterruptedException {
        Thread t;
        synchronized (this) {
            t = thread;
        }
        if (t != null) {
            t.join();
        }
    }

    /** Stops reading; the cards of a job not yet ended stay on the queue. */
    @Override
    public void close() {
        Thread t;
        synchronized (this) {
            running = false;
            t = thread;
        }
        if (t != null) {
            try {
                t.join(RECEIVE_MS * 4 + RETRY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void loop() {
        while (running) {
            try (Connection connection = connectionFactory.createConnection()) {
                Session session = connection.createSession(true, Session.SESSION_TRANSACTED);
                MessageConsumer consumer = session.createConsumer(session.createQueue(QUEUE));
                connection.start();
                LOG.info("internal reader: reading queue {}", QUEUE);
                InternalReader.Deck deck = reader.deck("queue " + QUEUE);
                while (running) {
                    Message m = consumer.receive(RECEIVE_MS);
                    if (m == null) {
                        continue;
                    }
                    List<InternalReader.Submission> read = deck.card(card(m));
                    if (!read.isEmpty()) {
                        session.commit();
                    }
                }
                session.rollback();
            } catch (JMSException | RuntimeException e) {
                if (running) {
                    LOG.error("internal reader: queue {} not reachable, trying again in {} ms", QUEUE, RETRY_MS, e);
                    try {
                        Thread.sleep(RETRY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
        LOG.info("internal reader: queue {} no longer read", QUEUE);
    }

    private static String card(Message m) throws JMSException {
        if (m instanceof TextMessage t && t.getText() != null) {
            return t.getText();
        }
        LOG.warn("internal reader: a message of queue {} is not text ({}): read as a blank card", QUEUE, m.getClass().getSimpleName());
        return "";
    }
}
