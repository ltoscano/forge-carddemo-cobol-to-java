package org.carddemo.sharedcore.program;

import java.util.Map;
import java.util.Optional;

/**
 * Where a test meets the platform: a translated program announces here every command whose answer it tests or passes
 * on (a FILE STATUS copied to its caller, {@code legacy/app/cbl/CBSTM03B.CBL:151}), before the command takes effect, and
 * a test may force the answer (decision PC1 of decision-log.md, completion of step 7).
 * The commands are those of the legacy: file and queue commands (EXEC CICS READ, STARTBR, WRITE, ...; OPEN, READ,
 * WRITE of a batch file), program commands (LINK, XCTL), SQL statements, DL/I calls, CALLs of a routine the program
 * does not contain, MQ calls. {@code command} is the verb as in the source ({@code READ}, {@code SELECT}, {@code GU},
 * {@code CALL}); {@code resource} the file or DD name, table, cursor, segment, queue or called program, as the source
 * names it. A forced answer replaces what the command would answer, and the program goes on as the source does when the
 * command answers that: a forced failure (NOTFND, status 35, SQLCODE -803, GE) is not performed; a forced normal answer
 * (NORMAL, status 00, SQLCODE 0) is performed, with its effects (an OPEN opens and positions the file, a read returns
 * the record and advances), so that what follows finds the state it expects. Two exceptions: a forced normal answer to a
 * DL/I get call gives the program the I/O area its {@code detail} states (decision ADRR1); and <b>a forced answer to a
 * LINK is never performed</b>: the called program is not run, with NORMAL the fields named in {@code detail.commarea}
 * are set over the area the caller passed, and an unforced LINK runs the called program inside the caller's task
 * (decision PS1R1, {@code org.carddemo.sharedcore.online.Cics#link}, which does both).
 *
 * <p>Outside tests the hook is {@link #NONE}. A file adapter of the shared core may announce its operations on the
 * program's behalf; the program then does not announce them again.
 */
@FunctionalInterface
public interface Responses {

    /** Answers nothing: every command answers what the data gives. */
    Responses NONE = (command, resource) -> Optional.empty();

    /**
     * One execution of a command. Returns the answer forced by the test, if any: the program then behaves as if the
     * command had answered so (performed when the answer is a normal one, not performed otherwise).
     */
    Optional<Forced> at(String command, String resource);

    /**
     * A forced answer.
     *
     * @param response the condition or code as the program tests it: a CICS condition by name ({@code NOTFND}) or by
     *                 its EIBRESP number, a FILE STATUS ({@code 35}), an SQLCODE ({@code -803}), a DL/I status
     *                 ({@code GE}), a return or feedback code of a called routine
     * @param detail   anything else the program reads back from the command, by name (RESP2, host variables, values
     *                 returned in parameters); empty when nothing
     */
    record Forced(String response, Map<String, String> detail) {
    }
}
