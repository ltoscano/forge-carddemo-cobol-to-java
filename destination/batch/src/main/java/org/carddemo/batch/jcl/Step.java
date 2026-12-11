package org.carddemo.batch.jcl;

import java.util.List;
import java.util.Optional;

/**
 * One step of a job: an {@code EXEC PGM=} statement, directly in the job or in a procedure the job calls.
 *
 * @param name     the step name in the job ({@code STEP05R})
 * @param procStep the step name inside the procedure, for a step that comes from one ({@code PRC001} of
 *                 {@code REPROC}); empty otherwise
 * @param program  the program executed: an application program (launched through its translation) or a utility
 *                 (IDCAMS, SORT, IEFBR14)
 * @param parm     {@code PARM=} of the EXEC statement
 * @param cond     {@code COND=} of the EXEC statement: the step is bypassed if any test is true
 * @param dds      the DD statements, in the order of the job
 * @param source   where the step is written in the legacy, {@code file:lines}
 */
public record Step(String name, Optional<String> procStep, String program, Optional<String> parm, List<Cond> cond,
        List<Dd> dds, String source) {

    public Step {
        cond = List.copyOf(cond);
        dds = List.copyOf(dds);
    }

    /** {@code STEP05R.PRC001} for a procedure step, {@code STEP05R} otherwise: unique in a job. */
    public String qualifiedName() {
        return procStep.map(p -> name + "." + p).orElse(name);
    }

    public Optional<Dd> dd(String ddName) {
        return dds.stream().filter(d -> d.name().equals(ddName)).findFirst();
    }

    /** {@code //name EXEC PGM=program} with these DDs. */
    public static Step exec(String name, String program, String source, Dd... dds) {
        return new Step(name, Optional.empty(), program, Optional.empty(), List.of(), List.of(dds), source);
    }

    /** The same step with {@code PARM=parm}. */
    public Step parm(String text) {
        return new Step(name, procStep, program, Optional.of(text), cond, dds, source);
    }

    /** The same step with {@code COND=(code,op)}. */
    public Step cond(int code, Cond.Op op) {
        List<Cond> all = new java.util.ArrayList<>(cond);
        all.add(new Cond(code, op));
        return new Step(name, procStep, program, parm, all, dds, source);
    }

    /** The same step as step {@code procStep} of a procedure called by step {@code name}. */
    public Step inProcedure(String procStepName) {
        return new Step(name, Optional.of(procStepName), program, parm, cond, dds, source);
    }

    /**
     * A test of {@code COND=(code,operator)}: true when {@code code operator returnCode} holds, for the return code of
     * an earlier step; then this step is bypassed. {@code COND=(4,LT)} bypasses a step when 4 is less than the return
     * code of an earlier step.
     */
    public record Cond(int code, Op op) {

        public enum Op { GT, GE, EQ, NE, LT, LE }

        public boolean bypasses(int returnCode) {
            return switch (op) {
                case GT -> code > returnCode;
                case GE -> code >= returnCode;
                case EQ -> code == returnCode;
                case NE -> code != returnCode;
                case LT -> code < returnCode;
                case LE -> code <= returnCode;
            };
        }
    }
}
