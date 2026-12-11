package org.carddemo.online;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.Task;

/**
 * The terminals of the region and their pseudo-conversations: for each terminal, the transaction the next key runs
 * and the commarea it receives, as the last task left them with {@code EXEC CICS RETURN TRANSID(...) COMMAREA(...)}
 * ({@code legacy/app/cbl/COSGN00C.cbl:98-100}). A task that ends with RETURN and no transaction, or that abends,
 * leaves the terminal on a clear screen: the next key needs a transaction typed. One task at a time per terminal, as a
 * 3270 sends nothing while its keyboard is locked. Terminals live in the region's memory.
 */
public final class Terminals {

    private final Region region;
    private final Map<String, Terminal> terminals = new ConcurrentHashMap<>();

    public Terminals(Region region) {
        this.region = region;
    }

    /** What the pseudo-conversation of one terminal keeps between two tasks. */
    private static final class Terminal {
        Optional<String> next = Optional.empty();
        Optional<Map<String, String>> commarea = Optional.empty();
    }

    /** A new terminal, on a clear screen. */
    public String open() {
        String id = UUID.randomUUID().toString();
        terminals.put(id, new Terminal());
        return id;
    }

    public void close(String terminalId) {
        if (terminals.remove(terminalId) == null) {
            throw new NoSuchElementException("no terminal " + terminalId);
        }
    }

    /**
     * A key pressed on the terminal. The transaction is the one the last task named with RETURN TRANSID, whatever is
     * typed; on a clear screen it is the one typed, and the task starts with no commarea (EIBCALEN = 0).
     *
     * @throws NoSuchElementException   no such terminal
     * @throws IllegalArgumentException a clear screen and no transaction typed
     */
    public Region.Outcome press(String terminalId, Aid aid, Optional<String> typed, Optional<String> map, Map<String, String> fields) {
        Terminal t = terminals.get(terminalId);
        if (t == null) {
            throw new NoSuchElementException("no terminal " + terminalId);
        }
        synchronized (t) {
            String transactionId = t.next.or(() -> typed.map(String::strip).filter(s -> !s.isEmpty()))
                    .orElseThrow(() -> new IllegalArgumentException("the terminal is on a clear screen: type a transaction"));
            Optional<Map<String, String>> commarea = t.next.isPresent() ? t.commarea : Optional.empty();
            Region.Outcome outcome = region.run(transactionId, commarea, new Task.KeyPressed(aid, map, Map.copyOf(fields)));
            Region.End end = outcome.end();
            t.next = end.kind() == Region.EndKind.RETURN ? end.nextTransactionId() : Optional.empty();
            t.commarea = end.kind() == Region.EndKind.RETURN ? end.nextCommarea() : Optional.empty();
            return outcome;
        }
    }
}
