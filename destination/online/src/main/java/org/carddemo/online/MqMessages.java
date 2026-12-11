package org.carddemo.online;

import jakarta.jms.BytesMessage;
import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageProducer;
import jakarta.jms.Queue;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.carddemo.sharedcore.mq.MqConstants;
import org.carddemo.sharedcore.mq.Mqmd;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;

/**
 * An MQ message on the JMS broker, both ways (unit online-queue-edges): the message descriptor the three programs read
 * and set ({@link Mqmd}, decision M64) carried by the JMS message, and the body converted as MQGMO-CONVERT asks
 * ({@code CODATE01.cbl:298}, {@code COACCT01.cbl:349}, {@code COPAUA0C.cbl:390}).
 *
 * <p><b>The descriptor.</b> Every field travels as a string property named as the legacy field with {@code _} for
 * {@code -} ({@code MQMD_MSGID}, {@code MQMD_CORRELID}, ...: a JMS property name cannot hold a hyphen). JMS has its own
 * place for three of them, which is also used, both ways: the correlation id ({@code JMSCorrelationID}), the reply-to
 * queue ({@code JMSReplyTo}), the persistence ({@code JMSDeliveryMode}) and the expiry (the time to live, in
 * milliseconds where MQMD-EXPIRY counts tenths of a second, {@code COPAUA0C.cbl:750}). The message id cannot be given a
 * JMS message by its sender ({@code JMSMessageID} is the provider's), so it travels in {@code MQMD_MSGID} only, the
 * value the program set, unchanged (decision S1, {@code CODATE01.cbl:373}).
 *
 * <p><b>Ids the queue manager assigns.</b> A message put with MQMD-MSGID at MQMI-NONE gets a new, unique id from the
 * queue manager ({@code COPAUA0C.cbl:746}; {@link org.carddemo.sharedcore.mq.MqCalls}: "the id is assigned by whoever
 * delivers"); so does a request that arrives without {@code MQMD_MSGID}: 24 characters of a random UUID. A correlation id
 * at MQCI-NONE is not sent. MQMD-PERSISTENCE: NOT-PERSISTENT (0) is a non-persistent JMS message; PERSISTENT (1) and
 * AS-Q-DEF (2: the queues are not defined under {@code legacy/}, so the broker's default) are persistent.
 *
 * <p><b>The body.</b> A text message is the body as it is (the JMS client has already converted it). A bytes message is
 * converted from the coded character set its {@code MQMD_CODEDCHARSETID} names (an IBM CCSID: 37, 500, 1047, 819,
 * 1208, ...; none: UTF-8, CCSID 1208), as MQGMO-CONVERT converts a message of format MQFMT-STRING to the character set
 * of the program. Any other kind of message has no body a program can read: it arrives as a message of length zero.
 * What the programs put is text (MQFMT-STRING, MQCCSI-Q-MGR: {@code CODATE01.cbl:375-377}) and is sent as a text message.
 */
final class MqMessages {

    private MqMessages() {
    }

    /** The JMS property that carries a field of the descriptor: its legacy name with {@code _} for {@code -}. */
    static String property(String field) {
        return field.replace('-', '_');
    }

    /** A message got from {@code queue}, as the MQGET of the program receives it. */
    static Task.MessageArrived received(String queue, Message message) throws JMSException {
        Map<String, String> descriptor = new LinkedHashMap<>();
        for (String field : FIELDS) {
            String value = message.getStringProperty(property(field));
            if (value != null) {
                descriptor.put(field, value);
            }
        }
        descriptor.putIfAbsent(Mqmd.MQMD_MSGID, newMessageId());
        if (!descriptor.containsKey(Mqmd.MQMD_CORRELID) && message.getJMSCorrelationID() != null) {
            descriptor.put(Mqmd.MQMD_CORRELID, message.getJMSCorrelationID());
        }
        if (message.getJMSReplyTo() instanceof Queue replyTo) {
            descriptor.put(Mqmd.MQMD_REPLYTOQ, replyTo.getQueueName());
        }
        return new Task.MessageArrived(queue, body(message), Map.copyOf(descriptor));
    }

    /** Sends a message a program put, on its queue, with its descriptor. */
    static void send(Session session, Reply.Message m) throws JMSException {
        Map<String, String> d = m.descriptor();
        TextMessage out = session.createTextMessage(m.body());
        for (String field : FIELDS) {
            String value = d.get(field);
            if (value != null && !field.equals(Mqmd.MQMD_MSGID) && !field.equals(Mqmd.MQMD_CORRELID)) {
                out.setStringProperty(property(field), value);
            }
        }
        String msgId = d.getOrDefault(Mqmd.MQMD_MSGID, MqConstants.MQMI_NONE);
        out.setStringProperty(property(Mqmd.MQMD_MSGID), msgId.equals(MqConstants.MQMI_NONE) ? newMessageId() : msgId);
        String correlId = d.getOrDefault(Mqmd.MQMD_CORRELID, MqConstants.MQCI_NONE);
        if (!correlId.equals(MqConstants.MQCI_NONE)) {
            out.setStringProperty(property(Mqmd.MQMD_CORRELID), correlId);
            out.setJMSCorrelationID(correlId);
        }
        String replyTo = d.getOrDefault(Mqmd.MQMD_REPLYTOQ, "").strip();
        if (!replyTo.isEmpty()) {
            out.setJMSReplyTo(session.createQueue(replyTo));
        }
        int persistence = number(d.get(Mqmd.MQMD_PERSISTENCE), MqConstants.MQPER_PERSISTENCE_AS_Q_DEF);
        int deliveryMode = persistence == MqConstants.MQPER_NOT_PERSISTENT ? DeliveryMode.NON_PERSISTENT : DeliveryMode.PERSISTENT;
        int expiry = number(d.get(Mqmd.MQMD_EXPIRY), MqConstants.MQEI_UNLIMITED);
        long timeToLive = expiry > 0 ? expiry * 100L : 0L;      // tenths of a second; 0: unlimited
        try (MessageProducer producer = session.createProducer(session.createQueue(m.queue().strip()))) {
            producer.send(out, deliveryMode, Message.DEFAULT_PRIORITY, timeToLive);
        }
    }

    /** The fields of the descriptor carried as properties ({@link Mqmd}). */
    private static final String[] FIELDS = {Mqmd.MQMD_MSGID, Mqmd.MQMD_CORRELID, Mqmd.MQMD_REPLYTOQ, Mqmd.MQMD_REPLYTOQMGR,
            Mqmd.MQMD_FORMAT, Mqmd.MQMD_CODEDCHARSETID, Mqmd.MQMD_MSGTYPE, Mqmd.MQMD_PERSISTENCE, Mqmd.MQMD_EXPIRY};

    /** A message id as the queue manager assigns one: 24 characters, unique. */
    static String newMessageId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 24).toUpperCase(Locale.ROOT);
    }

    private static String body(Message message) throws JMSException {
        if (message instanceof TextMessage text) {
            return text.getText() == null ? "" : text.getText();
        }
        if (message instanceof BytesMessage bytes) {
            byte[] data = new byte[(int) bytes.getBodyLength()];
            bytes.readBytes(data);
            String ccsid = message.getStringProperty(property(Mqmd.MQMD_CODEDCHARSETID));
            return new String(data, charset(ccsid));
        }
        return "";
    }

    /** The Java character set of an IBM coded character set id; none or 1208: UTF-8. */
    static Charset charset(String ccsid) {
        if (ccsid == null || ccsid.isBlank()) {
            return StandardCharsets.UTF_8;
        }
        int id = Integer.parseInt(ccsid.strip());
        return switch (id) {
            case 1208 -> StandardCharsets.UTF_8;
            case 819 -> StandardCharsets.ISO_8859_1;
            case 367 -> StandardCharsets.US_ASCII;
            default -> Charset.forName(id < 100 ? String.format("IBM%03d", id) : "IBM" + id);
        };
    }

    private static int number(String value, int otherwise) {
        return value == null || value.isBlank() ? otherwise : Integer.parseInt(value.strip().replaceFirst("^\\+", ""));
    }
}
