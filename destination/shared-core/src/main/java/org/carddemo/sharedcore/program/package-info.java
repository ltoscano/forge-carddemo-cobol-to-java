/**
 * The two contracts every translated program is written against, and how a program is found by its legacy name
 * (decisions P1 to P3 of decision-log.md, step 7). They are deliberately narrow: what the reference cases and the
 * scenarios of the parity tests need, in the names of the legacy, nothing of a future user interface.
 *
 * <ul>
 *   <li>{@link org.carddemo.sharedcore.program.BatchProgram}: a job step. It receives {@link JobStep} (the job
 *       parameter, the clock, standard input, one {@link Dataset} per DD name, the job log, the platform services)
 *       and returns its return code; an abend is {@link Abend}.</li>
 *   <li>{@link org.carddemo.sharedcore.program.OnlineProgram}: one task of a pseudo-conversation. It receives
 *       {@link Task} (the commarea, or none on first entry; the key pressed with the map and fields typed, a
 *       message, or a call) and returns a {@link Reply} (every map and text sent, in order, with fields, cursor and
 *       options; the transfer of control and the commarea it carries; the messages put; the RETURN-CODE of a called
 *       program). Changes to data are read from the database.</li>
 *   <li>{@link Programs}: the implementation of a legacy program is found through its registration file (see the class) or {@link java.util.ServiceLoader};
 *       a test that finds none fails with {@code <PROGRAM> is not translated yet}.</li>
 * </ul>
 */
package org.carddemo.sharedcore.program;
