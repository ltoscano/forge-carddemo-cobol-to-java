package org.carddemo.sharedcore.mq;

import java.util.LinkedHashMap;
import java.util.Map;
import org.carddemo.sharedcore.codec.Text;

/**
 * MQMD, the message descriptor ({@code COPY CMQMDV}: {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:78-79},
 * {@code COACCT01.cbl:78-79}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:151-158}, twice there):
 * the fields one of the three programs reads or sets, with the initial values CMQMDV gives them (the "Initial values"
 * of MQMD in the IBM MQ reference; CMQMDV is not under {@code legacy/}). Read or set: MSGID, CORRELID, REPLYTOQ
 * ({@code CODATE01.cbl:313-315, 373-374}; {@code COPAUA0C.cbl:395-396, 411-414, 745-747}), FORMAT and CODEDCHARSETID
 * ({@code CODATE01.cbl:375-377}; {@code COPAUA0C.cbl:397, 751}), MSGTYPE, REPLYTOQMGR, PERSISTENCE, EXPIRY
 * ({@code COPAUA0C.cbl:744, 748-750}). The other fields of the descriptor (report, feedback, encoding, priority, put
 * date, ...) are neither read nor set by any of them and are not here.
 *
 * <p>Names are the legacy names ({@link #descriptor()}); the same names travel in {@code Task.MessageArrived} and
 * {@code Reply.Message} (decision M64), and a test gives them in the detail of a forced MQGET or MQPUT.
 */
public final class Mqmd {

    public static final String MQMD_MSGID = "MQMD-MSGID";
    public static final String MQMD_CORRELID = "MQMD-CORRELID";
    public static final String MQMD_REPLYTOQ = "MQMD-REPLYTOQ";
    public static final String MQMD_REPLYTOQMGR = "MQMD-REPLYTOQMGR";
    public static final String MQMD_FORMAT = "MQMD-FORMAT";
    public static final String MQMD_CODEDCHARSETID = "MQMD-CODEDCHARSETID";
    public static final String MQMD_MSGTYPE = "MQMD-MSGTYPE";
    public static final String MQMD_PERSISTENCE = "MQMD-PERSISTENCE";
    public static final String MQMD_EXPIRY = "MQMD-EXPIRY";

    /** MQMD-MSGID PIC X(24), VALUE MQMI-NONE. */
    public String msgId = MqConstants.MQMI_NONE;
    /** MQMD-CORRELID PIC X(24), VALUE MQCI-NONE. */
    public String correlId = MqConstants.MQCI_NONE;
    /** MQMD-REPLYTOQ PIC X(48), VALUE SPACES. */
    public String replyToQ = Text.spaces(48);
    /** MQMD-REPLYTOQMGR PIC X(48), VALUE SPACES. */
    public String replyToQMgr = Text.spaces(48);
    /** MQMD-FORMAT PIC X(8), VALUE MQFMT-NONE. */
    public String format = MqConstants.MQFMT_NONE;
    /** MQMD-CODEDCHARSETID PIC S9(9) BINARY, VALUE MQCCSI-Q-MGR. */
    public int codedCharSetId = MqConstants.MQCCSI_Q_MGR;
    /** MQMD-MSGTYPE PIC S9(9) BINARY, VALUE MQMT-DATAGRAM. */
    public int msgType = MqConstants.MQMT_DATAGRAM;
    /** MQMD-PERSISTENCE PIC S9(9) BINARY, VALUE MQPER-PERSISTENCE-AS-Q-DEF. */
    public int persistence = MqConstants.MQPER_PERSISTENCE_AS_Q_DEF;
    /** MQMD-EXPIRY PIC S9(9) BINARY, VALUE MQEI-UNLIMITED; in tenths of a second. */
    public int expiry = MqConstants.MQEI_UNLIMITED;

    /** The descriptor as it stands, by legacy name: what an MQPUT or MQPUT1 hands over with its message. */
    public Map<String, String> descriptor() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put(MQMD_MSGID, msgId);
        out.put(MQMD_CORRELID, correlId);
        out.put(MQMD_REPLYTOQ, replyToQ);
        out.put(MQMD_REPLYTOQMGR, replyToQMgr);
        out.put(MQMD_FORMAT, format);
        out.put(MQMD_CODEDCHARSETID, Integer.toString(codedCharSetId));
        out.put(MQMD_MSGTYPE, Integer.toString(msgType));
        out.put(MQMD_PERSISTENCE, Integer.toString(persistence));
        out.put(MQMD_EXPIRY, Integer.toString(expiry));
        return out;
    }

    /**
     * Sets the fields of this descriptor named in {@code values} (a message descriptor received, or what a test says a
     * call left in it); other names are ignored. Character fields are moved as a MOVE to their PIC X; binary fields read
     * a signed integer.
     */
    public void set(Map<String, String> values) {
        values.forEach((k, v) -> {
            if (v == null) {
                return;
            }
            switch (k) {
                case MQMD_MSGID -> msgId = Text.move(v, 24);
                case MQMD_CORRELID -> correlId = Text.move(v, 24);
                case MQMD_REPLYTOQ -> replyToQ = Text.move(v, 48);
                case MQMD_REPLYTOQMGR -> replyToQMgr = Text.move(v, 48);
                case MQMD_FORMAT -> format = Text.move(v, 8);
                case MQMD_CODEDCHARSETID -> codedCharSetId = binary(v);
                case MQMD_MSGTYPE -> msgType = binary(v);
                case MQMD_PERSISTENCE -> persistence = binary(v);
                case MQMD_EXPIRY -> expiry = binary(v);
                default -> { }
            }
        });
    }

    static int binary(String v) {
        return Integer.parseInt(v.strip().replaceFirst("^\\+", ""));
    }
}
