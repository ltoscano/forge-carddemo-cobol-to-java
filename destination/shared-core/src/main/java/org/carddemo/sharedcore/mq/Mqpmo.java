package org.carddemo.sharedcore.mq;

/**
 * MQPMO, the put-message options ({@code COPY CMQPMOV}: {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:74-75},
 * {@code COACCT01.cbl:74-75}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:166-167}): the one field
 * the programs set before MQPUT or MQPUT1 ({@code CODATE01.cbl:378-380}; {@code COPAUA0C.cbl:753-754}). Initial value
 * 0 (MQPMO-NONE). {@link MqCalls} reads only MQPMO-NO-SYNCPOINT, to hand the put to the task's unit of work under
 * syncpoint or not (decision QER1); the other options are honoured by whoever delivers the messages.
 */
public final class Mqpmo {

    /** MQPMO-OPTIONS PIC S9(9) BINARY. */
    public int options;
}
