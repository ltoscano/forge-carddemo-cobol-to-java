package org.carddemo.batch.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A chain of jobs as one of the legacy's schedulers defines it: a Control-M folder, a page of the CA7 trigger listing,
 * or one of the scripts that submit jobs in a fixed order. Each is ordered for a logical run date (ODATE) by
 * {@link Scheduler}.
 */
public sealed interface Chain {

    /** What the command and the calendar call it: {@code controlm-1}, {@code ca7-2}, {@code posting}. */
    String id();

    /** The name the legacy gives it, where it gives one. */
    String name();

    String source();

    /** Every node of the chain, in the order of its definition. */
    List<Node> nodes();

    /** A change of a Control-M condition: {@code <OUTCOND NAME=... SIGN="+|-">}. */
    record ConditionChange(String name, boolean add) {

        static ConditionChange add(String name) {
            return new ConditionChange(name, true);
        }

        static ConditionChange delete(String name) {
            return new ConditionChange(name, false);
        }
    }

    /**
     * A job of a Control-M folder: it is started when every in-condition exists for the ODATE ({@code AND_OR="A"}),
     * and its out-conditions are made, in their order, when it ends OK.
     */
    record ControlmJob(Node node, List<String> in, List<ConditionChange> out) {

        public ControlmJob {
            in = List.copyOf(in);
            out = List.copyOf(out);
        }
    }

    /**
     * A Control-M folder. A SMART folder ({@code <SMART_FOLDER>}) has out-conditions of its own, made when every job of
     * it has ended OK.
     */
    record ControlmFolder(String id, String name, boolean smart, List<ControlmJob> jobs, List<ConditionChange> atEnd,
            String source) implements Chain {

        public ControlmFolder {
            jobs = List.copyOf(jobs);
            atEnd = List.copyOf(atEnd);
        }

        @Override
        public List<Node> nodes() {
            return jobs.stream().map(ControlmJob::node).toList();
        }
    }

    /**
     * A chain of CA7 triggers: the root is started, and each node that ends OK triggers the nodes listed under it.
     *
     * @param triggers by node id, the nodes it triggers, in the order of the listing
     */
    record TriggerChain(String id, String name, Node root, Map<String, List<Node>> triggers, String source) implements Chain {

        public TriggerChain {
            triggers = Map.copyOf(triggers);
        }

        public List<Node> triggeredBy(Node node) {
            return triggers.getOrDefault(node.id(), List.of());
        }

        @Override
        public List<Node> nodes() {
            List<Node> all = new ArrayList<>();
            List<Node> next = new ArrayList<>(List.of(root));
            while (!next.isEmpty()) {
                Node n = next.removeFirst();
                if (!all.contains(n)) {
                    all.add(n);
                    next.addAll(triggeredBy(n));
                }
            }
            return all;
        }
    }

    /** A script that submits its jobs one after another, each whatever became of the one before. */
    record Script(String id, String name, List<Node> nodes, String source) implements Chain {

        public Script {
            nodes = List.copyOf(nodes);
        }
    }
}
