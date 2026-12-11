package org.carddemo.online;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.carddemo.sharedcore.file.FileBarrier;

/**
 * The state of the files of the region (decision S5): each {@code DEFINE FILE} starts open for online requests when
 * the CSD enables it ({@code STATUS(ENABLED)}, {@code legacy/app/csd/CARDDEMO.CSD:4}; {@code OPENTIME(FIRSTREF)}
 * opens it on first use, which online requests cannot tell from open), and the operator closes and opens it with the
 * CEMT command the jobs CLOSEFIL and OPENFIL send ({@code legacy/app/jcl/CLOSEFIL.jcl:26-30}, {@code OPENFIL.jcl}).
 * While a file is closed, the file adapters that ask this barrier answer NOT_OPEN, the response the programs handle.
 *
 * <p>A name is compared without its trailing blanks ({@code WS-USRSEC-FILE} is {@code 'USRSEC  '},
 * {@code COSGN00C.cbl:39}). A file the CSD does not define is never open: CICS would answer FILENOTFOUND, for which
 * the file conditions of the shared core have no value; NOT_OPEN is the refusal they have. The states live in the
 * region's memory: a restart of the online service starts again from the CSD, as a CICS cold start does.
 */
public final class FileStates implements FileBarrier {

    /** {@code CEMT SET FIL(name) CLO}, as CLOSEFIL.jcl writes it; FILE, OPEN and CLOSED spelled out also accepted. */
    private static final Pattern CEMT_SET_FILE = Pattern.compile(
            "\\s*CEMT\\s+SET\\s+FILE?\\s*\\(\\s*([A-Z0-9@#$]{1,8})\\s*\\)\\s+(CLO|CLOS|CLOSE|CLOSED|OPE|OPEN)\\s*");

    private final Map<String, Csd.FileDefinition> definitions = new LinkedHashMap<>();
    private final Map<String, Boolean> open = new ConcurrentHashMap<>();

    public FileStates(Csd csd) {
        for (Csd.FileDefinition f : csd.files()) {
            definitions.put(f.file(), f);
            open.put(f.file(), f.enabled());
        }
    }

    /** One file and whether it is open for online requests. */
    public record State(String file, boolean open, String source) {
    }

    @Override
    public boolean isOpenForOnline(String fileName) {
        return open.getOrDefault(name(fileName), false);
    }

    @Override
    public void close(String fileName) {
        open.put(defined(fileName), false);
    }

    @Override
    public void open(String fileName) {
        open.put(defined(fileName), true);
    }

    /** Every file of the CSD with its state, in the order of the CSD (CEMT INQUIRE FILE). */
    public List<State> states() {
        return definitions.values().stream().map(f -> state(f.file())).toList();
    }

    /**
     * An operator command: {@code CEMT SET FIL(name) CLO} or {@code OPE}. Anything else, or a file the CSD does not
     * define, is refused with {@link IllegalArgumentException}.
     */
    public State command(String command) {
        Matcher m = CEMT_SET_FILE.matcher(command == null ? "" : command.toUpperCase(Locale.ROOT));
        if (!m.matches()) {
            throw new IllegalArgumentException("not an operator command of the region (CEMT SET FIL(name) CLO|OPE): " + command);
        }
        if (m.group(2).startsWith("CLO")) {
            close(m.group(1));
        } else {
            open(m.group(1));
        }
        return state(m.group(1));
    }

    private State state(String fileName) {
        String n = defined(fileName);
        return new State(n, open.get(n), definitions.get(n).source());
    }

    private String defined(String fileName) {
        String n = name(fileName);
        if (!definitions.containsKey(n)) {
            throw new IllegalArgumentException("file " + n + " NOT FOUND: no DEFINE FILE of that name in the CSD");
        }
        return n;
    }

    private static String name(String fileName) {
        return fileName == null ? "" : fileName.stripTrailing();
    }
}
