package org.carddemo.sharedcore.program;

/**
 * A translated online program (CICS), or a program started by a message or called by another one: one task, from
 * the stimulus to the reply. Registered by one resource of its own, {@code META-INF/carddemo/programs/<PROGRAM>} (one line: the name of
 * the class; see {@link Programs}), in the resources of its context module, with a public
 * no-argument constructor. The program keeps nothing between tasks: what it needs next time travels in the
 * commarea of the reply, as in the pseudo-conversation of the legacy. One task is one unit of work (S13): it is
 * committed when the task ends normally, rolled back on SYNCPOINT ROLLBACK and on an abend, and no record stays
 * held for update after the task ({@code legacy/app/cbl/COACTUPC.cbl:4085-4100}).
 *
 * <p>A program called with USING parameters (a subprogram, {@link Task.Called}) receives them as the commarea of
 * the task and gives them back, with its RETURN-CODE, in the reply. A subprogram whose working storage and open
 * files last from one call to the next of the same caller, as the COBOL run unit keeps it loaded (CBSTM03B), keeps
 * them in its instance: its caller keeps one instance for its run unit, and a test calls the same instance for a chain
 * of calls. That lifetime is the caller's, not a unit of work: the rule "one task, one unit of work" above is about
 * the work the task commits. {@link Task#state}, empty outside tests, sets named fields of that storage before a call
 * (decision PC4).
 */
public interface OnlineProgram {

    /** The legacy PROGRAM-ID, upper case (for example {@code COSGN00C}). */
    String name();

    /** One task. An EXEC CICS ABEND is {@link Abend}, thrown out of this method. */
    Reply handle(Task task);
}
