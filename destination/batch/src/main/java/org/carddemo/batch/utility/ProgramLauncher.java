package org.carddemo.batch.utility;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * How a utility runs an application program inside its own step, as DSN's {@code RUN PROGRAM(...)} does under TSO in
 * batch ({@code legacy/app/app-transaction-type-db2/jcl/MNTTRDB2.jcl:28-30}): the program, through its translation,
 * with the DDs and SYSIN of the step and the PARM given. Supplied by the runner.
 */
@FunctionalInterface
public interface ProgramLauncher {

    /** No program can be run: every program is one that has no translation. */
    ProgramLauncher NONE = (program, parm) -> OptionalInt.empty();

    /**
     * Runs the program and returns its return code; empty when the program has no translation. An abend of the
     * program is an abend of the step: its exception goes through.
     */
    OptionalInt run(String program, Optional<String> parm);
}
