/**
 * The MQ side of a program started by a message, for the three programs that copy the six MQ copybooks and RETRIEVE
 * their trigger (CODATE01, COACCT01, COPAUA0C: {@code issues/common.json}): the copybooks CMQV
 * ({@link org.carddemo.sharedcore.mq.MqConstants}), CMQMDV ({@link org.carddemo.sharedcore.mq.Mqmd}), CMQODV
 * ({@link org.carddemo.sharedcore.mq.Mqod}), CMQGMOV ({@link org.carddemo.sharedcore.mq.Mqgmo}), CMQPMOV
 * ({@link org.carddemo.sharedcore.mq.Mqpmo}), CMQTML with EXEC CICS RETRIEVE ({@link org.carddemo.sharedcore.mq.Mqtm}),
 * and the calls MQOPEN, MQGET, MQPUT, MQPUT1, MQCLOSE ({@link org.carddemo.sharedcore.mq.MqCalls}). Written by the
 * pathfinder CODATE01 (#10) in its own module and moved here by issue #108 (decisions CDR1, NW5-1).
 */
package org.carddemo.sharedcore.mq;
