package org.carddemo.sharedcore.mq;

/**
 * The constants of IBM MQ that the three queue-started programs name, from the copybook {@code CMQV}
 * ({@code COPY CMQV} at {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:87}, {@code COACCT01.cbl:87},
 * {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:161}). CMQV is supplied by IBM MQ and is not under
 * {@code legacy/}: each value is that of the IBM MQ constants reference, cited beside it as
 * <i>Constants p. N</i>: <i>WebSphere MQ Constants</i>, V7.0.1.4,
 * {@code https://public.dhe.ibm.com/software/integration/wmq/docs/V7.0/PDFs/V7.0.1.4/Constants.pdf}, page N of 212 (the
 * same values stand in CMQV, cmqc.h and the IBM MQ 9.4 constants pages, for example
 * {@code https://www.ibm.com/docs/en/ibm-mq/9.4.x?topic=constants-mqoo-open-options}). Not verified by execution: no
 * queue manager runs here.
 *
 * <p>Only the constants one of CODATE01, COACCT01 and COPAUA0C uses are here ({@code issues/common.json}: the three copy
 * CMQV), with the defaults the other copybooks give their fields.
 */
public final class MqConstants {

    private MqConstants() {
    }

    // MQCC_* completion codes, Constants p. 55
    public static final int MQCC_OK = 0;
    public static final int MQCC_WARNING = 1;
    public static final int MQCC_FAILED = 2;

    // MQRC_* reason codes, Constants p. 151-153
    public static final int MQRC_NONE = 0;
    public static final int MQRC_HOBJ_ERROR = 2019;
    public static final int MQRC_NO_MSG_AVAILABLE = 2033;
    public static final int MQRC_TRUNCATED_MSG_FAILED = 2080;

    // MQOO_* open options, Constants p. 130 (and the IBM MQ 9.4 page cited above)
    public static final int MQOO_INPUT_SHARED = 2;
    public static final int MQOO_OUTPUT = 16;
    public static final int MQOO_SAVE_ALL_CONTEXT = 128;
    public static final int MQOO_PASS_ALL_CONTEXT = 512;
    public static final int MQOO_FAIL_IF_QUIESCING = 8192;

    // MQGMO_* get-message options, Constants p. 96
    public static final int MQGMO_WAIT = 1;
    public static final int MQGMO_SYNCPOINT = 2;
    public static final int MQGMO_NO_SYNCPOINT = 4;
    public static final int MQGMO_FAIL_IF_QUIESCING = 8192;
    public static final int MQGMO_CONVERT = 16384;

    // MQPMO_* put-message options, Constants p. 135
    public static final int MQPMO_SYNCPOINT = 2;
    public static final int MQPMO_NO_SYNCPOINT = 4;
    public static final int MQPMO_DEFAULT_CONTEXT = 32;
    public static final int MQPMO_FAIL_IF_QUIESCING = 8192;

    /** MQCO_NONE, the close option, Constants p. 78. */
    public static final int MQCO_NONE = 0;

    /** MQHO_UNUSABLE_HOBJ, Constants p. 98: the handle MQ leaves after a successful MQCLOSE or a failed MQOPEN. */
    public static final int MQHO_UNUSABLE_HOBJ = -1;

    /** MQOT_Q, the object type of a queue, Constants p. 132. */
    public static final int MQOT_Q = 1;

    // MQMT_* message types, Constants p. 126
    public static final int MQMT_REPLY = 2;
    public static final int MQMT_DATAGRAM = 8;

    // MQPER_* persistence, Constants p. 134
    public static final int MQPER_NOT_PERSISTENT = 0;
    public static final int MQPER_PERSISTENCE_AS_Q_DEF = 2;

    /** MQEI_UNLIMITED, the expiry of a message that never expires, Constants p. 89. */
    public static final int MQEI_UNLIMITED = -1;

    /** MQMI_NONE (Constants p. 125), MQCI_NONE (p. 68): 24 nulls (X'00'). */
    public static final String MQMI_NONE = "\u0000".repeat(24);
    public static final String MQCI_NONE = "\u0000".repeat(24);

    /** MQFMT_NONE: 8 blanks (Constants p. 93); MQFMT_STRING: {@code MQSTR} and 3 blanks (p. 94). */
    public static final String MQFMT_NONE = "        ";
    public static final String MQFMT_STRING = "MQSTR   ";

    /** MQCCSI_Q_MGR, the coded character set of the queue manager, Constants p. 56. */
    public static final int MQCCSI_Q_MGR = 0;
}
