/**
 * Module online (application): the CICS region of the destination (unit online-gateway, decision I5 of
 * decision-log.md), and none of the logic of the programs.
 *
 * <ul>
 *   <li>{@link org.carddemo.online.Csd}: the transactions and files of the CSDs, from {@code csd-transactions.tsv} and
 *       {@code csd-files.tsv} of this package (each row names the CSD line it comes from; TerminalGatewayIT reads the
 *       CSDs and fails if the tables differ from them).</li>
 *   <li>{@link org.carddemo.online.Region}: one task, routed by the CSD, XCTL carried out, one unit of work (S13),
 *       MQ work in that unit of work (QER1), other messages put after the commit.</li>
 *   <li>{@link org.carddemo.online.Terminals}: the pseudo-conversation of each terminal (RETURN TRANSID and commarea).</li>
 *   <li>{@link org.carddemo.online.FileStates}: the {@link org.carddemo.sharedcore.file.FileBarrier} of the region
 *       (S5) and the operator command CEMT SET FIL.</li>
 *   <li>{@link org.carddemo.online.QueueListeners}: the request queues of {@code queue-triggers.tsv}, each message the
 *       stimulus of one task of the transaction its queue triggers (unit online-queue-edges); {@link
 *       org.carddemo.online.MqMessages}: the message descriptor and the conversion of the body on the broker.</li>
 *   <li>{@link org.carddemo.online.RegionController}: the HTTP API of {@code destination/online/api.yaml}.</li>
 * </ul>
 */
package org.carddemo.online;
