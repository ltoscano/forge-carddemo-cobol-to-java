package org.carddemo.accounts.batch;

/**
 * COBDATFT, the assembler routine CBACT01C calls to reformat a date ({@code legacy/app/asm/COBDATFT.asm}), translated
 * as the pure function it is (the interface {@code Platform} of the shared core says so; decision I13: COBDATFT is
 * covered by CBACT01C, its only caller). It works on the 80 characters of CODATECN-REC
 * ({@code legacy/app/cpy/CODATECN.cpy}; the assembler maps it with {@code legacy/app/maclib/COCDATFT.mac}), every field
 * PIC X:
 *
 * <pre>
 *   CODATECN-TYPE      X(1)  at  0   COINTYPE
 *   CODATECN-INP-DATE  X(20) at  1   COINPDT
 *   CODATECN-OUTTYPE   X(1)  at 21   COOUTYPE
 *   CODATECN-0UT-DATE  X(20) at 22   COOUTDT
 *   CODATECN-ERROR-MSG X(38) at 42   COERMSG
 * </pre>
 *
 * What it does, as the assembler does and as the reference stub ({@code references/stubs/COBDATFT.cbl}, decision R3)
 * records it:
 *
 * <ul>
 *   <li>input type '1' (YYYYMMDD, VALIDIN1): an error if the output type is '2'; otherwise the output is YYYY-MM-DD
 *       ({@code COBDATFT.asm:35-45});</li>
 *   <li>input type '2' (YYYY-MM-DD, VALIDIN2): an error if the output type is '1'; otherwise the output is YYYYMMDD
 *       ({@code COBDATFT.asm:46-54}); the test of the '-' is commented out in the source ({@code :47-48});</li>
 *   <li>any other input type: an error ({@code :34});</li>
 *   <li>the bytes of the output date the routine does not move keep what they held; it returns 0 ({@code SR R15,R15}, {@code :61}).</li>
 * </ul>
 *
 * Two things the assembler does that cannot be reproduced, taken as the stub takes them (R3): {@code CLC COINPDT+4,=C'-'}
 * ({@code :36}) has no explicit length, so it compares 20 bytes with the literal pool: taken as never equal; and
 * {@code MVC COERMSG,=C'INVALID INPUT'} ({@code :56}) moves 38 bytes from a 13-byte literal, the other 25 coming from
 * the literal pool: only the 13 bytes are moved. CBACT01C uses input type '2' with output type '2'
 * ({@code CBACT01C.cbl:225-226}), which takes neither path.
 */
final class COBDATFT {

    private static final int COINTYPE = 0;
    private static final int COINPDT = 1;
    private static final int COOUTYPE = 21;
    private static final int COOUTDT = 22;
    private static final int COERMSG = 42;

    /** The length of CODATECN-REC ({@code CODATECN.cpy:17-52}). */
    static final int LENGTH = 80;

    private COBDATFT() {
    }

    /** CALL 'COBDATFT' USING CODATECN-REC: changes {@code corec} in place (80 characters). */
    static void call(char[] corec) {
        if (corec.length != LENGTH) {
            throw new IllegalArgumentException("CODATECN-REC is " + LENGTH + " characters, not " + corec.length);
        }
        char inType = corec[COINTYPE];
        char outType = corec[COOUTYPE];
        if (inType == '1') {                                   // CLI COINTYPE,C'1' / BE VALIDIN1
            // VALIDIN1: CLC COINPDT+4,=C'-' / BE GOTOERR, taken as never equal (see above)
            if (outType == '2') {                              // CLI COOUTYPE,C'2' / BE GOTOERR
                gotoErr(corec);
                return;
            }
            move(corec, COINPDT, COOUTDT, 4);                  // MVC COOUTDT(4),COINPDT
            corec[COOUTDT + 4] = '-';                          // MVI COOUTDT+4,C'-'
            move(corec, COINPDT + 4, COOUTDT + 5, 2);          // MVC COOUTDT+5(2),COINPDT+4
            corec[COOUTDT + 7] = '-';                          // MVI COOUTDT+7,C'-'
            move(corec, COINPDT + 6, COOUTDT + 8, 2);          // MVC COOUTDT+8(2),COINPDT+6
        } else if (inType == '2') {                            // CLI COINTYPE,C'2' / BE VALIDIN2
            if (outType == '1') {                              // CLI COOUTYPE,C'1' / BE GOTOERR
                gotoErr(corec);
                return;
            }
            move(corec, COINPDT, COOUTDT, 4);                  // MVC COOUTDT(4),COINPDT
            move(corec, COINPDT + 5, COOUTDT + 4, 2);          // MVC COOUTDT+4(2),COINPDT+5
            move(corec, COINPDT + 8, COOUTDT + 6, 2);          // MVC COOUTDT+6(2),COINPDT+8
        } else {
            gotoErr(corec);                                    // B GOTOERR
        }
    }

    /** GOTOERR: MVC COERMSG,=C'INVALID INPUT', the 13 bytes of the literal (see above). */
    private static void gotoErr(char[] corec) {
        "INVALID INPUT".getChars(0, 13, corec, COERMSG);
    }

    private static void move(char[] corec, int from, int to, int n) {
        System.arraycopy(corec, from, corec, to, n);
    }
}
