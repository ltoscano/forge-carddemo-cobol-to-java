package org.carddemo.batch.runner;

import java.util.Locale;
import java.util.Optional;
import org.carddemo.batch.jcl.Step;

/**
 * What the IMS region controller of a step ({@code EXEC PGM=DFSRRC00}) is asked to run, read from the PARM of the
 * step: the region type, the program, the PSB ({@code PARM='BMP,CBPAUP0C,PSBPAUTB'},
 * {@code legacy/app/app-authorization-ims-db2-mq/jcl/CBPAUP0J.jcl:24-25}; {@code PARM='DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N'},
 * {@code UNLDGSAM.JCL:26-27}). The positional parameters after the PSB (buffers, IMS id, ..., {@code N}) change
 * nothing a translated program can see and are ignored. A PSB left out is the program's name, as IMS takes it.
 *
 * <p>The runner launches the program named, through its translation, with no PARM: the region controller does not
 * pass its PARM to the application program, which receives its PCBs instead. The PSB is scheduled by the
 * translation's data access (each program of the legacy is run by one job with one PSB, which its translation names;
 * decision IJ1); the runner writes the region, program and PSB in the job log of the step.
 *
 * @param type    the region type: BMP, DLI, or ULU for the utilities of IMS
 * @param program the program the region runs
 * @param psb     the PSB the job names
 */
public record ImsRegion(String type, String program, String psb) {

    /** The region controller of IMS. */
    public static final String CONTROLLER = "DFSRRC00";

    /** The region of a DFSRRC00 step; empty for any other step. A DFSRRC00 step without a program is an error. */
    public static Optional<ImsRegion> of(Step step) {
        if (!step.program().equalsIgnoreCase(CONTROLLER)) {
            return Optional.empty();
        }
        String[] p = step.parm().orElse("").split(",", -1);
        if (p.length < 2 || p[1].isBlank()) {
            throw new IllegalArgumentException(step.qualifiedName() + ": DFSRRC00 without a program in its PARM");
        }
        String program = p[1].strip().toUpperCase(Locale.ROOT);
        String psb = p.length > 2 && !p[2].isBlank() ? p[2].strip().toUpperCase(Locale.ROOT) : program;
        return Optional.of(new ImsRegion(p[0].strip().toUpperCase(Locale.ROOT), program, psb));
    }

    /** The line of the job log: {@code DFSRRC00 REGION BMP PROGRAM CBPAUP0C PSB PSBPAUTB}. */
    public String logLine() {
        return CONTROLLER + " REGION " + type + " PROGRAM " + program + " PSB " + psb;
    }
}
