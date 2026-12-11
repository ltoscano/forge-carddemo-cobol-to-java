package org.carddemo.sharedcore.online;

/**
 * {@code COPY DFHBMSCA}, the IBM-supplied constants of BMS attribute bytes and extended attributes, copied by the 21
 * online programs with a map ({@code legacy/app/cbl/COUSR00C.cbl:84}) and moved into the A, C and H subfields of their
 * symbolic maps ({@link SymbolicMap#setAttribute}). The copybook is not under {@code legacy/}: the values are the EBCDIC
 * bytes of DFHBMSCA as IBM documents them (CICS Transaction Server, BMS constants), written as cp037 decodes them, as the
 * maps hold text. Not verified by execution; {@link org.carddemo.sharedcore.program.Reply.Screen} does not carry
 * attributes, so no test observes them. Only the constants the sources use are here
 * ({@code grep -ohE "DFH[A-Z]+" legacy/app/**}{@code /CO*.cbl}): a new one is added here, once.
 */
public final class Dfhbmsca {

    private Dfhbmsca() {
    }

    /** X'40': unprotected, normal intensity. */
    public static final String DFHBMUNP = " ";
    /** X'60': protected. */
    public static final String DFHBMPRO = "-";
    /** X'61': protected, modified data tag on. */
    public static final String DFHBMPRF = "/";
    /** X'C1': unprotected, modified data tag on. */
    public static final String DFHBMFSE = "A";
    /** X'C8': unprotected, bright. */
    public static final String DFHBMBRY = "H";
    /** X'4C': unprotected, dark (not displayed). */
    public static final String DFHBMDAR = "<";
    /** X'F1': autoskip, modified data tag on. */
    public static final String DFHBMASF = "1";
    /** X'F8': autoskip, bright. */
    public static final String DFHBMASB = "8";
    /** X'00': default colour. */
    public static final String DFHDFCOL = "\u0000";
    /** X'F1': blue. */
    public static final String DFHBLUE = "1";
    /** X'F2': red. */
    public static final String DFHRED = "2";
    /** X'F4': green. */
    public static final String DFHGREEN = "4";
    /** X'F7': neutral (white). */
    public static final String DFHNEUTR = "7";
}
