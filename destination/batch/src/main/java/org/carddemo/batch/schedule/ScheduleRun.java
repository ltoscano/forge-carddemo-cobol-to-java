package org.carddemo.batch.schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.carddemo.batch.schedule.NodeGuard.Outcome;

/**
 * What one order of chains for an ODATE did, in the order it happened: every launch of a node through the guard
 * ({@link #entries()}), the Control-M jobs left waiting for a condition ({@link #waiting()}), and the Control-M jobs
 * that had ended OK for this ODATE before and were not started again ({@link #endedBefore()}).
 */
public final class ScheduleRun {

    /** One launch of a node through the guard. */
    public record Entry(Node node, Outcome outcome, String exitCode) {

        @Override
        public String toString() {
            return node.id() + " (" + node.member() + ") " + switch (outcome) {
                case ENDED_OK -> "ENDED OK " + exitCode;
                case ENDED_NOTOK -> "ENDED NOTOK " + exitCode;
                case REFUSED_ENDED -> "REFUSED: this job instance has ended OK already";
                case REFUSED_RUNNING -> "REFUSED: this job instance is running";
            };
        }
    }

    private final LocalDate odate;
    private final List<Entry> entries = new ArrayList<>();
    private final Map<Node, List<String>> waiting = new LinkedHashMap<>();
    private final List<Node> endedBefore = new ArrayList<>();

    ScheduleRun(LocalDate odate) {
        this.odate = odate;
    }

    public LocalDate odate() {
        return odate;
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }

    /** The ids of the nodes that ran (ended OK or NOTOK), in the order they ran. */
    public List<String> ran() {
        return entries.stream().filter(e -> e.outcome() == Outcome.ENDED_OK || e.outcome() == Outcome.ENDED_NOTOK)
                .map(e -> e.node().id()).toList();
    }

    /** By node, the in-conditions that do not exist for the ODATE. */
    public Map<Node, List<String>> waiting() {
        return Map.copyOf(waiting);
    }

    public List<Node> endedBefore() {
        return List.copyOf(endedBefore);
    }

    /** Every node ran and ended OK, or had ended OK before; none is waiting, failed or refused as running. */
    public boolean endedOk() {
        return waiting.isEmpty() && entries.stream()
                .allMatch(e -> e.outcome() == Outcome.ENDED_OK || e.outcome() == Outcome.REFUSED_ENDED);
    }

    void add(Entry e) {
        entries.add(e);
    }

    void waiting(Node node, List<String> missing) {
        waiting.put(node, List.copyOf(missing));
    }

    void endedBefore(Node node) {
        endedBefore.add(node);
    }

    /** One line per entry, then the waiting jobs. */
    public List<String> report() {
        List<String> lines = new ArrayList<>();
        entries.forEach(e -> lines.add(e.toString()));
        endedBefore.forEach(n -> lines.add(n.id() + " (" + n.member() + ") ended OK before for this ODATE: not ordered again"));
        waiting.forEach((n, missing) -> lines.add(n.id() + " (" + n.member() + ") WAITING for " + String.join(", ", missing)));
        return lines;
    }
}
