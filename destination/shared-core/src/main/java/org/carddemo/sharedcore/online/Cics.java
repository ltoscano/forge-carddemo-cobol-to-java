package org.carddemo.sharedcore.online;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * What a translated online program needs of CICS beyond the contracts of {@code program}: the EIBRESP of a file
 * condition and of an answer a test forces through {@link Responses}, the RESP2 and the areas such an answer gives back,
 * and the identity of the region ({@code EXEC CICS ASSIGN APPLID / SYSID}, {@code legacy/app/cbl/COSGN00C.cbl:196-202},
 * in the POPULATE-HEADER-INFO of 14 programs).
 *
 * <p>A forced answer is announced by the program before the command, with the command verb and the resource as the source
 * names them ({@code task.responses().at("READ", "USRSEC  ")}); a forced NORMAL performs the command, any other answer
 * does not (decision PC1). {@link #resp(Responses.Forced)} turns the answer into the number the program tests. LINK is
 * the exception: a forced answer to it is never performed ({@link #link}, decision PS1R1).
 */
public final class Cics {

    private Cics() {
    }

    /**
     * ASSIGN APPLID: 8 characters. The legacy names no region (no SIT or CSD value under {@code legacy/}); the
     * destination runs one region with this name.
     */
    public static final String APPLID = "CARDDEMO";

    /**
     * ASSIGN SYSID: 4 characters. Assigned to the 8-character {@code SYSIDO} of a map, CICS writes these 4 and leaves the
     * other 4 as they were: use {@link SymbolicMap#overlay}.
     */
    public static final String SYSID = "CDEM";

    /** The EIBRESP a condition of a file adapter of the shared core stands for. */
    public static int resp(FileCondition c) {
        return switch (c) {
            case NORMAL -> Dfhresp.NORMAL;
            case NOT_FOUND -> Dfhresp.NOTFND;
            case DUPLICATE_KEY -> Dfhresp.DUPREC;
            case DUPLICATE_ALTERNATE_KEY -> Dfhresp.DUPKEY;
            case INVALID_REQUEST -> Dfhresp.INVREQ;
            case NOT_OPEN -> Dfhresp.NOTOPEN;
            case END_OF_FILE -> Dfhresp.ENDFILE;
        };
    }

    /**
     * The EIBRESP of a forced answer: its number ({@code 13}, {@code +13}) or a condition by name ({@code NOTFND},
     * {@code DFHRESP(NOTFND)}). An answer that is neither (for example {@code ABEND}) is refused: the program tests
     * {@link Responses.Forced#response()} for it before calling this.
     */
    public static int resp(Responses.Forced forced) {
        String r = forced.response().strip();
        if (r.matches("[+-]?\\d+")) {
            return Integer.parseInt(r.startsWith("+") ? r.substring(1) : r);
        }
        return Dfhresp.of(r).orElseThrow(() ->
                new IllegalArgumentException("forced response " + forced.response() + " is not a CICS condition"));
    }

    /**
     * What {@code EXEC CICS LINK PROGRAM(program) COMMAREA(area)} gave the caller (decision PS1R1).
     *
     * @param resp     the EIBRESP: NORMAL when the called program ran, PGMIDERR when no program has that name, or the
     *                 forced answer's
     * @param commarea the caller's area as the called program left it, by the called program's field names: present
     *                 only when it ran
     * @param forced   the forced answer, when a test forced one: the caller sets its {@code detail.commarea} over the
     *                 area it passed (with NORMAL only)
     */
    public record Linked(int resp, Optional<Map<String, String>> commarea, Optional<Responses.Forced> forced) {
    }

    /**
     * {@code EXEC CICS LINK PROGRAM(program) COMMAREA(area) NOHANDLE}, inside the caller's task (decision I5: the region
     * carries out XCTL and RETURN; a LINK returns to the caller, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:248-253},
     * the one LINK of the legacy). The rule (PS1R1), an exception to PC1 as ADRR1 is for get calls:
     * <ul>
     *   <li>the LINK is announced to the hook first ({@code LINK}, the program name as the source names it);</li>
     *   <li><b>a forced answer is not performed</b>, whatever it is: the called program is not run, and nothing it
     *       would write changes (a scenario that forces the LINK states what the called program answers, not what it
     *       does). With NORMAL the caller sets the fields named in {@code detail.commarea} (text, {@code {"hex": ...}},
     *       or a group given as an object of its fields) over the area it passed, and reads that area back; any other
     *       answer only sets EIBRESP ({@link #resp(Responses.Forced)}), the area stays as passed;</li>
     *   <li>an answer not forced runs the called program in this task: {@link Programs#online} by name, with the
     *       stimulus {@link Task.Called}, the caller's area as its commarea, and the caller's clock, database, files,
     *       unit of work and hook. {@code area} is the caller's area by the called program's field names: the caller
     *       maps its own fields onto them by position (COPAUS1C's {@code WS-FRAUD-DATA} onto COPAUS2C's
     *       {@code DFHCOMMAREA}, {@code COPAUS2C.cbl:74-86}). An abend of the called program is an abend of the task. A
     *       called program that sends to the terminal or puts a message is refused: no program of the legacy does, and
     *       the reply of the task would lose it;</li>
     *   <li>no program of that name: PGMIDERR, nothing run.</li>
     * </ul>
     */
    public static Linked link(Task caller, String program, Map<String, String> area) {
        return link(caller, program, area, Programs::online);
    }

    /** {@link #link}, with the programs found by {@code programs} (a test gives its own). */
    static Linked link(Task caller, String program, Map<String, String> area, Function<String, Optional<OnlineProgram>> programs) {
        Optional<Responses.Forced> forced = caller.responses().at("LINK", program);
        if (forced.isPresent()) {
            return new Linked(resp(forced.get()), Optional.empty(), forced);
        }
        Optional<OnlineProgram> called = programs.apply(program.strip());
        if (called.isEmpty()) {
            return new Linked(Dfhresp.PGMIDERR, Optional.empty(), Optional.empty());
        }
        Reply r = called.get().handle(new Task(caller.transactionId(), Optional.of(area), new Task.Called(), caller.clock(), caller.database(),
                caller.files(), caller.unitOfWork(), caller.responses(), Map.of()));
        if (!r.sends().isEmpty() || !r.messages().isEmpty()) {
            throw new IllegalStateException(program + ", called by LINK, sent to the terminal or put a message: not carried by the caller's reply");
        }
        return new Linked(Dfhresp.NORMAL, Optional.of(r.commarea()), Optional.empty());
    }

    /** RESP2 of a forced answer ({@code detail.RESP2}); 0 when there is no forced answer or it names none. */
    public static int resp2(Optional<Responses.Forced> forced) {
        String v = forced.map(f -> f.detail().get("RESP2")).orElse(null);
        return v != null && v.strip().matches("[+-]?\\d+") ? Integer.parseInt(v.strip().replaceFirst("^\\+", "")) : 0;
    }

    /**
     * A detail of a forced answer that is an area by fields (for a RECEIVE, what its INTO area holds after the command),
     * as {@link Responses.Forced#detail()} carries an object: a JSON object of text, number, boolean or null values.
     * {@code name} is the key the scenarios of the program use ({@code COSGN0AI}, {@code fields}, ...). Empty when the
     * detail has no such key.
     */
    public static Map<String, String> area(Optional<Responses.Forced> forced, String name) {
        String v = forced.map(f -> f.detail().get(name)).orElse(null);
        return v == null ? Map.of() : new FlatObject(v).parse();
    }

    /** A JSON object whose values are text, numbers, booleans or null; nothing nested. */
    private static final class FlatObject {
        private final String s;
        private int i;

        FlatObject(String s) {
            this.s = s;
        }

        Map<String, String> parse() {
            Map<String, String> out = new LinkedHashMap<>();
            expect('{');
            if (peek() == '}') {
                i++;
                return out;
            }
            while (true) {
                String key = string();
                expect(':');
                out.put(key, value());
                char c = next();
                if (c == '}') {
                    return out;
                }
                if (c != ',') {
                    throw error("',' or '}'");
                }
            }
        }

        private String value() {
            char c = peek();
            if (c == '"') {
                return string();
            }
            int start = i;
            while (i < s.length() && ",}".indexOf(s.charAt(i)) < 0) {
                i++;
            }
            String v = s.substring(start, i).strip();
            if (v.isEmpty() || v.startsWith("{") || v.startsWith("[")) {
                throw error("a text, number, boolean or null value");
            }
            return v.equals("null") ? null : v;
        }

        private String string() {
            expect('"');
            StringBuilder b = new StringBuilder();
            while (true) {
                if (i >= s.length()) {
                    throw error("the end of a string");
                }
                char c = s.charAt(i++);
                if (c == '"') {
                    return b.toString();
                }
                if (c != '\\') {
                    b.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'u' -> {
                        b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    case 'b' -> b.append('\b');
                    case 'f' -> b.append('\f');
                    case 'n' -> b.append('\n');
                    case 'r' -> b.append('\r');
                    case 't' -> b.append('\t');
                    default -> b.append(e);
                }
            }
        }

        private void expect(char c) {
            if (next() != c) {
                throw error("'" + c + "'");
            }
        }

        private char next() {
            char c = peek();
            i++;
            return c;
        }

        private char peek() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
            if (i >= s.length()) {
                throw error("more text");
            }
            return s.charAt(i);
        }

        private IllegalArgumentException error(String expected) {
            return new IllegalArgumentException("detail is not a flat JSON object: expected " + expected + " at " + i + " in " + s);
        }
    }
}
