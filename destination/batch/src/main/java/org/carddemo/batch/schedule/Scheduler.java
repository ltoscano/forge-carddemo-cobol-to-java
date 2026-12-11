package org.carddemo.batch.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.batch.schedule.Chain.ConditionChange;
import org.carddemo.batch.schedule.Chain.ControlmFolder;
import org.carddemo.batch.schedule.Chain.ControlmJob;
import org.carddemo.batch.schedule.Chain.Script;
import org.carddemo.batch.schedule.Chain.TriggerChain;
import org.carddemo.batch.schedule.NodeGuard.Launch;
import org.carddemo.batch.schedule.NodeGuard.Outcome;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;

/**
 * Orders chains for a logical run date (ODATE) and runs their jobs, one at a time, each through the one guard
 * ({@link NodeGuard}). The timers and the command both come here (decision S4).
 *
 * <ul>
 *   <li><b>Control-M folders</b> ordered together are run together: a job is started when every one of its
 *       in-conditions exists for the ODATE; the jobs that can start at the same moment are started one after
 *       another, in the order of the definitions, without looking at the conditions again (Control-M submits them
 *       together); then the conditions are read again. The conditions of an ODATE are those the jobs that ended OK
 *       for it made and deleted, in the order they ended, whoever ordered them, plus those of a SMART folder whose
 *       jobs have all ended OK: they are read back from the guard's records, so a folder ordered later, in this
 *       process or another, sees the conditions of one ordered earlier (decision BS1). A job that ends NOTOK makes
 *       no condition: what waits for it is left waiting.</li>
 *   <li><b>A CA7 chain</b> starts its root; a node that ends OK triggers its nodes, which run in the order they were
 *       triggered. A node that ends NOTOK triggers nothing. A node triggered twice runs once: the second launch is
 *       refused by the guard (the join of page 2). A node refused because it ended OK for this ODATE in an earlier
 *       order triggers its nodes once, so that an order after a failure goes on where the failure stopped.</li>
 *   <li><b>A script</b> runs its jobs in its order, each whatever the one before did: the script submits them
 *       without looking (decision BS6).</li>
 * </ul>
 */
public final class Scheduler {

    private final Map<String, Chain> chains = new LinkedHashMap<>();
    private final NodeGuard guard;
    private final NodeLauncher launcher;

    public Scheduler(List<Chain> chains, NodeGuard guard, NodeLauncher launcher) {
        chains.forEach(c -> this.chains.put(c.id(), c));
        this.guard = guard;
        this.launcher = launcher;
    }

    public List<String> chainIds() {
        return List.copyOf(chains.keySet());
    }

    public Chain chain(String id) {
        Chain c = chains.get(id);
        if (c == null) {
            throw new IllegalArgumentException("no chain " + id + "; the chains are " + chains.keySet());
        }
        return c;
    }

    /**
     * Orders the chains for the ODATE and runs them to the point where nothing more can start. The Control-M folders
     * among them are ordered together, at the place of the first; the other chains run in the order given.
     */
    public ScheduleRun order(List<String> chainIds, LocalDate odate) {
        List<Chain> ordered = chainIds.stream().distinct().map(this::chain).toList();
        ScheduleRun run = new ScheduleRun(odate);
        boolean folders = false;
        for (Chain c : ordered) {
            switch (c) {
                case ControlmFolder f -> {
                    if (!folders) {
                        folders = true;
                        runFolders(ordered.stream().filter(ControlmFolder.class::isInstance).map(ControlmFolder.class::cast)
                                .toList(), odate, run);
                    }
                }
                case TriggerChain t -> runTriggers(t, odate, run);
                case Script s -> runScript(s, odate, run);
            }
        }
        return run;
    }

    // ------------------------------------------------------------------------------------------------ Control-M

    private void runFolders(List<ControlmFolder> folders, LocalDate odate, ScheduleRun run) {
        List<ControlmJob> jobs = folders.stream().flatMap(f -> f.jobs().stream()).toList();
        Set<Node> attempted = new HashSet<>();
        while (true) {
            Set<String> conditions = conditions(odate);
            List<ControlmJob> eligible = jobs.stream()
                    .filter(j -> !attempted.contains(j.node()) && conditions.containsAll(j.in())).toList();
            if (eligible.isEmpty()) {
                break;
            }
            for (ControlmJob j : eligible) {
                attempted.add(j.node());
                run.add(launch(j.node(), odate));
            }
        }
        Set<String> conditions = conditions(odate);
        for (ControlmJob j : jobs) {
            if (attempted.contains(j.node())) {
                continue;
            }
            if (guard.endedOk(j.node(), odate)) {
                run.endedBefore(j.node());
            } else {
                run.waiting(j.node(), j.in().stream().filter(c -> !conditions.contains(c)).toList());
            }
        }
    }

    /**
     * The Control-M conditions that exist for the ODATE: every change made by a job that ended OK for it, and by a
     * SMART folder all of whose jobs ended OK for it, applied in the order they ended (by end time, then by the order
     * the executions were created; a folder's changes after those of its last job).
     */
    public Set<String> conditions(LocalDate odate) {
        List<Change> changes = new ArrayList<>();
        for (Chain c : chains.values()) {
            if (!(c instanceof ControlmFolder f)) {
                continue;
            }
            Change last = null;
            boolean all = true;
            for (ControlmJob j : f.jobs()) {
                Optional<JobExecution> e = guard.last(j.node(), odate).filter(x -> x.getStatus() == BatchStatus.COMPLETED);
                if (e.isEmpty()) {
                    all = false;
                    continue;
                }
                Change change = new Change(e.get().getEndTime(), e.get().getId(), 0, j.out());
                changes.add(change);
                if (last == null || ORDER.compare(change, last) > 0) {
                    last = change;
                }
            }
            if (f.smart() && all && last != null) {
                changes.add(new Change(last.end(), last.execution(), 1, f.atEnd()));
            }
        }
        changes.sort(ORDER);
        Set<String> conditions = new LinkedHashSet<>();
        for (Change change : changes) {
            for (ConditionChange cc : change.changes()) {
                if (cc.add()) {
                    conditions.add(cc.name());
                } else {
                    conditions.remove(cc.name());
                }
            }
        }
        return conditions;
    }

    /** The changes of conditions made by one job, or by a SMART folder at its end ({@code order} 1). */
    private record Change(LocalDateTime end, long execution, int order, List<ConditionChange> changes) {
    }

    private static final Comparator<Change> ORDER = Comparator.comparing(Change::end).thenComparingLong(Change::execution)
            .thenComparingInt(Change::order);

    // ------------------------------------------------------------------------------------------------------ CA7

    private void runTriggers(TriggerChain chain, LocalDate odate, ScheduleRun run) {
        Deque<Node> queue = new ArrayDeque<>(List.of(chain.root()));
        Set<Node> propagated = new HashSet<>();
        while (!queue.isEmpty()) {
            Node n = queue.removeFirst();
            ScheduleRun.Entry e = launch(n, odate);
            run.add(e);
            boolean ok = e.outcome() == Outcome.ENDED_OK || e.outcome() == Outcome.REFUSED_ENDED;
            if (ok && propagated.add(n)) {
                queue.addAll(chain.triggeredBy(n));
            }
        }
    }

    // -------------------------------------------------------------------------------------------------- scripts

    private void runScript(Script script, LocalDate odate, ScheduleRun run) {
        for (Node n : script.nodes()) {
            run.add(launch(n, odate));
        }
    }

    private ScheduleRun.Entry launch(Node node, LocalDate odate) {
        Launch l = guard.launch(node, odate, launcher);
        return new ScheduleRun.Entry(node, l.outcome(), l.exitCode());
    }
}
