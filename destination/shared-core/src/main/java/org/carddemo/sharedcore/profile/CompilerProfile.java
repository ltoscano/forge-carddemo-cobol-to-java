package org.carddemo.sharedcore.profile;

/**
 * The options of the original COBOL build that change results, as one immutable configuration read by the codec.
 *
 * <p>The original build sets none of them ({@code legacy/samples/proc/BUILDBAT.prc:35-36}), so the profile is
 * provisional (decision S12 of decision-log.md): TRUNC(STD), ARITH(COMPAT), NUMPROC(NOPFD). Tests whose expected
 * value depends on the profile say so in their name. Only the provisional values are implemented: another value
 * is refused, because nothing has been executed to show its behaviour.
 */
public record CompilerProfile(Trunc trunc, Arith arith, NumProc numProc) {

    /** TRUNC: how a binary (COMP) field holds a value with more digits than its picture. */
    public enum Trunc {
        /** Truncated to the digits of the picture (executed: GnuCOBOL -fbinary-truncate). */
        STD,
        /** Undefined by IBM for values beyond the picture: not supported. */
        OPT,
        /** Truncated to the capacity of the binary field only. */
        BIN
    }

    /** ARITH: the maximum precision of intermediate results (31 digits for EXTEND, 30 for COMPAT). */
    public enum Arith { COMPAT, EXTEND }

    /** NUMPROC: which sign nibbles are accepted and produced. NOPFD accepts any valid sign, writes C, D or F. */
    public enum NumProc { NOPFD, PFD, MIG }

    /** The provisional profile of decision S12. */
    public static final CompilerProfile PROVISIONAL = new CompilerProfile(Trunc.STD, Arith.COMPAT, NumProc.NOPFD);

    public CompilerProfile {
        if (trunc == Trunc.OPT || numProc != NumProc.NOPFD) {
            throw new UnsupportedOperationException("only TRUNC(STD|BIN) with NUMPROC(NOPFD) is implemented: " + trunc + ", " + numProc);
        }
    }
}
