package org.carddemo.sharedcore.mq;

/**
 * MQGMO, the get-message options ({@code COPY CMQGMOV}: {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:70-71},
 * {@code COACCT01.cbl:70-71}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:169-170}): the two fields
 * the three programs set before MQGET ({@code CODATE01.cbl:290, 300-303}; {@code COPAUA0C.cbl:389-393}). Initial values
 * 0 (MQGMO-NO-WAIT and a wait interval of 0, MQGMO in the IBM MQ reference); every program sets both before its get.
 * Wait and conversion are carried out by whoever delivers the messages (the unit {@code online-queue-edges}, decision
 * I7), not inside the task; {@link MqCalls#mqget} reads only MQGMO-NO-SYNCPOINT, to hand the get to the task's unit of
 * work under syncpoint or not (decision QER1).
 */
public final class Mqgmo {

    /** MQGMO-OPTIONS PIC S9(9) BINARY. */
    public int options;
    /** MQGMO-WAITINTERVAL PIC S9(9) BINARY, in milliseconds. */
    public int waitInterval;
}
