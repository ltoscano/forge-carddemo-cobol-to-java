package org.carddemo.sharedcore.online;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * {@code DFHRESP(condition)}: the EIBRESP number of a CICS condition, as the programs test it after a command with
 * {@code RESP(WS-RESP-CD)} ({@code legacy/app/cbl/COSGN00C.cbl:222-252}: {@code WHEN 0}, {@code WHEN 13}, {@code WHEN OTHER})
 * or with {@code EIBRESP = DFHRESP(NORMAL)} ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:253}).
 *
 * <p>The conditions are those the sources test (NORMAL, NOTFND, DUPREC, DUPKEY, ENDFILE:
 * {@code grep -n "DFHRESP" legacy/app/**}{@code /CO*.cbl}) and those the scenarios of the online programs force by name
 * (ERROR, INVREQ, IOERR, NOSPACE, NOTOPEN, LENGERR, PGMIDERR, MAPFAIL, QIDERR, DISABLED, LOCKED; {@code tests/scenarios/CO*}),
 * plus DSIDERR (12), which the scenarios force by number. The numbers are not in {@code legacy/}: they are the EIBRESP
 * values of the CICS Transaction Server Application Programming Reference (the DFHRESP translation of the CICS translator),
 * not verified by execution. A name outside this list is refused, so that a new one is added here, once, with its number.
 */
public final class Dfhresp {

    private Dfhresp() {
    }

    public static final int NORMAL = 0;
    public static final int ERROR = 1;
    public static final int DSIDERR = 12;
    public static final int NOTFND = 13;
    public static final int DUPREC = 14;
    public static final int DUPKEY = 15;
    public static final int INVREQ = 16;
    public static final int IOERR = 17;
    public static final int NOSPACE = 18;
    public static final int NOTOPEN = 19;
    public static final int ENDFILE = 20;
    public static final int LENGERR = 22;
    public static final int PGMIDERR = 27;
    public static final int MAPFAIL = 36;
    public static final int QIDERR = 44;
    public static final int DISABLED = 84;
    public static final int LOCKED = 100;

    private static final Map<String, Integer> BY_NAME = Map.ofEntries(
            Map.entry("NORMAL", NORMAL), Map.entry("ERROR", ERROR), Map.entry("DSIDERR", DSIDERR),
            Map.entry("FILENOTFOUND", DSIDERR), Map.entry("NOTFND", NOTFND), Map.entry("DUPREC", DUPREC),
            Map.entry("DUPKEY", DUPKEY), Map.entry("INVREQ", INVREQ), Map.entry("IOERR", IOERR),
            Map.entry("NOSPACE", NOSPACE), Map.entry("NOTOPEN", NOTOPEN), Map.entry("ENDFILE", ENDFILE),
            Map.entry("LENGERR", LENGERR), Map.entry("PGMIDERR", PGMIDERR), Map.entry("MAPFAIL", MAPFAIL),
            Map.entry("QIDERR", QIDERR), Map.entry("DISABLED", DISABLED), Map.entry("LOCKED", LOCKED));

    /** The EIBRESP of a condition named as in the source, with or without {@code DFHRESP( )}; empty when unknown. */
    public static Optional<Integer> of(String name) {
        String n = name.strip().toUpperCase(Locale.ROOT).replaceFirst("^DFHRESP\\s*\\(\\s*(.*?)\\s*\\)$", "$1");
        return Optional.ofNullable(BY_NAME.get(n));
    }
}
