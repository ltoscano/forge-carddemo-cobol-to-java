package org.carddemo.paritytests;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliPcb;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.DliStatus;
import org.carddemo.paritytests.Records.Field;
import org.carddemo.paritytests.Records.Layout;
import org.carddemo.paritytests.ScenarioData.SetUpException;
import org.carddemo.sharedcore.uow.UnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWorkPolicy;
import tools.jackson.databind.JsonNode;

/**
 * The segments of the hierarchical database DBPAUTP0 that a scenario gives ({@code given.data}) or expects
 * ({@code then.data_changes}), on the segment tables of the data access of context authorizations: every segment is
 * written and read through {@link Dbpautp0} and its {@link DliPcb} (ISRT, REPL, DLET, GU, GN, GNP), the calls the
 * translated programs make, so that the harness and a program see the same tables. Decision IMS-H1 of the pull request
 * that added this class.
 *
 * <p>A row names the store ({@code IMS}, or {@code DDPAUTP0}, the DD of the database's data set group,
 * {@code legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24}) and the {@code segment}, PAUTSUM0 or PAUTDTL1.
 * The forms of key, parent and field below are those the scenarios use (counted by script before this class was
 * written), and no other:
 * <ul>
 *   <li>the key of a root (ACCNTID, the first 6 bytes, PA-ACCT-ID S9(11) COMP-3): a number ({@code "00000000001"},
 *       {@code "+00000000001"}, {@code "-12345678901"}), {@code {"hex": ...}}, or an object of one field
 *       {@code PA-ACCT-ID} or {@code ACCNTID} holding either; for a root row only, a range
 *       {@code {"first", "last", "step"}}, one root per value from first to last;</li>
 *   <li>the key of a child (PAUT9CTS, the first 8 bytes, PA-AUTH-DATE-9C and PA-AUTH-TIME-9C): an object with the
 *       root's key ({@code PA-ACCT-ID} or {@code ACCNTID}) and either {@code PAUT9CTS} as {@code {"hex": ...}}, or
 *       {@code PA-AUTH-DATE-9C} and {@code PA-AUTH-TIME-9C} as numbers, or {@code occurrence} (the n-th child of its
 *       root in key order, its key in the bytes the row gives); or {@code {"hex": ...}} alone, the root then being
 *       the {@code parent};</li>
 *   <li>{@code parent}: null for a root; for a child, the root's key in any form above, or
 *       {@code {"segment": "PAUTSUM0", "key": ...}}; when the key carries the root too, the two must be the same;</li>
 *   <li>a field: a field of the segment's copybook (CIPAUSMY, CIPAUDTY in {@code data/layouts.json}), as a value, as
 *       {@code {"hex": ...}} (its bytes), or as a list for a field under OCCURS (one value per occurrence); or the
 *       record the program reads the segment INTO ({@code <PROGRAM>:<name>} of the layouts, as long as the segment),
 *       as {@code {"hex": ..., "length": n}}, the whole segment.</li>
 * </ul>
 * A segment given is built from an empty one (spaces, zeros: the database's sample is an unload file, not a record
 * sample), its key, then its fields; the key must be the sequence field the fields leave. Anything else is a reason
 * the scenario cannot be set up (decision P9).
 */
final class ScenarioSegments {

    /** The DD of DBPAUTP0's data set group ({@code DSG001 DATASET DD1=DDPAUTP0}, {@code ims/DBPAUTP0.dbd:24}). */
    static final String DATABASE_DD = "DDPAUTP0";

    /** The copybook of each segment type (the layouts {@link Dbpautp0.Segment} is built on). */
    private static final Map<Segment, String> LAYOUT = Map.of(Segment.PAUTSUM0, "CIPAUSMY:CIPAUSMY", Segment.PAUTDTL1, "CIPAUDTY:CIPAUDTY");
    private static final Set<String> ROOT_KEY = Set.of("PA-ACCT-ID", "ACCNTID");
    private static final Set<String> CHILD_KEY = Set.of("PA-ACCT-ID", "ACCNTID", "PAUT9CTS", "PA-AUTH-DATE-9C", "PA-AUTH-TIME-9C", "occurrence");
    private static final int MAX_RANGE = 10_000;

    /** The keys of a data row this store reads besides those of every row (ScenarioHarness.ROW). */
    static final Set<String> ROW = Set.of("segment", "parent");

    private ScenarioSegments() {
    }

    /**
     * One segment a row names: its type, the key of its root, the key of the child (null for a root), the bytes (null
     * when the row says it is absent, or for an expected change), the occurrence a row gives instead of a child key.
     */
    record Seg(Segment segment, byte[] root, byte[] child, byte[] bytes, Integer occurrence, boolean absent) {

        String describe() {
            return segment + " ACCNTID X'" + HexFormat.of().withUpperCase().formatHex(root) + "'"
                    + (child == null ? "" : " PAUT9CTS X'" + HexFormat.of().withUpperCase().formatHex(child) + "'");
        }

        boolean sameKey(Seg o) {
            return segment == o.segment && Arrays.equals(root, o.root) && Arrays.equals(child, o.child);
        }
    }

    // ---------------------------------------------------------------- reading a row

    static Layout layout(Segment s) {
        Layout l = Records.layout(LAYOUT.get(s));
        if (l.length() != s.length()) {
            throw new IllegalStateException(l.name() + " has " + l.length() + " bytes, segment " + s + " " + s.length());
        }
        return l;
    }

    /**
     * The segments a row names (several for a range of roots), built when {@code build} (a row of {@code given}) and
     * the row does not say {@code absent}; for an expected change only the keys, the fields being checked here.
     */
    static List<Seg> of(JsonNode row, String program, boolean build) {
        String name = Json.value(row.get("segment"));
        Segment seg;
        try {
            seg = Segment.valueOf(name == null ? "" : name.strip());
        } catch (IllegalArgumentException e) {
            throw new SetUpException("a row of the hierarchical database names no segment of " + Dbpautp0.DBD_NAME + " (PAUTSUM0, PAUTDTL1): " + row.get("segment"));
        }
        Layout layout = layout(seg);
        JsonNode key = row.get("key");
        JsonNode parent = row.get("parent");
        boolean absent = row.path("absent").asBoolean(false);
        List<byte[]> roots;
        byte[] child = null;
        Integer occurrence = null;
        if (seg == Segment.PAUTSUM0) {
            if (parent != null && !parent.isNull()) {
                throw new SetUpException("segment PAUTSUM0 is the root: it has no parent (" + parent + ")");
            }
            roots = rootKeys(key);
        } else {
            byte[] fromKey = null;
            if (key != null && key.isObject() && key.has("hex") && key.size() == 1) {
                child = hex(key, Segment.PAUTDTL1.keyLength(), "the key of PAUTDTL1");
            } else if (key != null && key.isObject()) {
                for (String k : Json.fields(key).keySet()) {
                    if (!CHILD_KEY.contains(k)) {
                        throw new SetUpException("key field " + k + " of PAUTDTL1 is neither its sequence field nor its root's");
                    }
                }
                if (key.has("PA-ACCT-ID") && key.has("ACCNTID")) {
                    throw new SetUpException("the key of PAUTDTL1 gives its root twice (PA-ACCT-ID and ACCNTID)");
                }
                JsonNode r = key.has("PA-ACCT-ID") ? key.get("PA-ACCT-ID") : key.get("ACCNTID");
                fromKey = r == null ? null : rootOne(r);
                int forms = (key.has("PAUT9CTS") ? 1 : 0) + (key.has("PA-AUTH-DATE-9C") || key.has("PA-AUTH-TIME-9C") ? 1 : 0) + (key.has("occurrence") ? 1 : 0);
                if (forms != 1) {
                    throw new SetUpException("the key of PAUTDTL1 must give one of PAUT9CTS, PA-AUTH-DATE-9C with PA-AUTH-TIME-9C, occurrence: " + key);
                }
                if (key.has("PAUT9CTS")) {
                    child = hex(key.get("PAUT9CTS"), Segment.PAUTDTL1.keyLength(), "PAUT9CTS");
                } else if (key.has("occurrence")) {
                    if (!key.get("occurrence").isInt() || key.get("occurrence").asInt() < 1) {
                        throw new SetUpException("occurrence of PAUTDTL1 is not a number from 1: " + key.get("occurrence"));
                    }
                    occurrence = key.get("occurrence").asInt();
                } else {
                    if (!key.has("PA-AUTH-DATE-9C") || !key.has("PA-AUTH-TIME-9C")) {
                        throw new SetUpException("the key of PAUTDTL1 gives one of PA-AUTH-DATE-9C, PA-AUTH-TIME-9C without the other");
                    }
                    byte[] b = Records.blank(layout);
                    set(b, field(layout, "PA-AUTH-DATE-9C"), key.get("PA-AUTH-DATE-9C"), "key field PA-AUTH-DATE-9C");
                    set(b, field(layout, "PA-AUTH-TIME-9C"), key.get("PA-AUTH-TIME-9C"), "key field PA-AUTH-TIME-9C");
                    child = Segment.PAUTDTL1.keyOf(b);
                }
            } else {
                throw new SetUpException("the key of PAUTDTL1 is not an object of its keys: " + key);
            }
            byte[] fromParent = parent == null || parent.isNull() ? null : parentKey(parent);
            if (fromKey != null && fromParent != null && !Arrays.equals(fromKey, fromParent)) {
                throw new SetUpException("the key of PAUTDTL1 names root X'" + HexFormat.of().formatHex(fromKey) + "', its parent X'"
                        + HexFormat.of().formatHex(fromParent) + "'");
            }
            byte[] root = fromKey != null ? fromKey : fromParent;
            if (root == null) {
                throw new SetUpException("a PAUTDTL1 row names no root (neither in its key nor as parent)");
            }
            roots = List.of(root);
        }
        if (occurrence != null && (!build || absent)) {
            throw new SetUpException("a PAUTDTL1 row names its segment by occurrence without giving its bytes");
        }
        Map<String, JsonNode> fields = Json.fields(row.get("fields"));
        if (row.has("fields") && !row.get("fields").isObject() && !row.get("fields").isNull()) {
            throw new SetUpException("fields of a " + seg + " row is not an object: " + row.get("fields"));
        }
        List<Seg> out = new ArrayList<>();
        for (byte[] root : roots) {
            // the fields are applied to an empty segment even for an expected change: their names and forms are checked
            byte[] b = Records.blank(layout);
            System.arraycopy(root, 0, b, 0, root.length);
            if (child != null) {
                System.arraycopy(child, 0, b, 0, child.length);
            }
            apply(b, seg, layout, fields, program);
            byte[] seq = seg.keyOf(b);
            byte[] want = seg == Segment.PAUTSUM0 ? root : child;
            if (build && !absent && want != null && !Arrays.equals(seq, want)) {
                throw new SetUpException("the key of the " + seg + " row is X'" + HexFormat.of().formatHex(want) + "', the sequence field its fields leave X'"
                        + HexFormat.of().formatHex(seq) + "'");
            }
            byte[] c = seg == Segment.PAUTSUM0 ? null : child != null ? child : seq;
            out.add(new Seg(seg, root, c, build && !absent ? b : null, occurrence, absent));
        }
        return out;
    }

    /** The keys of a root row: one, or a range of them. */
    private static List<byte[]> rootKeys(JsonNode key) {
        if (key != null && key.isObject() && key.size() == 1 && ROOT_KEY.contains(key.properties().iterator().next().getKey())) {
            JsonNode v = key.properties().iterator().next().getValue();
            if (v.isObject() && (v.has("first") || v.has("last") || v.has("step"))) {
                return range(v);
            }
        }
        return List.of(rootOne(key));
    }

    /** {@code {"first", "last", "step"}}: the roots first, first + step, ... up to last (CBPAUP0C's scenarios). */
    private static List<byte[]> range(JsonNode r) {
        if (r.size() != 3 || !r.has("first") || !r.has("last") || !r.has("step")) {
            throw new SetUpException("a range of keys is {first, last, step}: " + r);
        }
        Field f = field(layout(Segment.PAUTSUM0), "PA-ACCT-ID");
        BigDecimal first;
        BigDecimal last;
        BigDecimal step;
        try {
            first = Records.number(f, Json.value(r.get("first")));
            last = Records.number(f, Json.value(r.get("last")));
            step = Records.number(f, Json.value(r.get("step")));
        } catch (RuntimeException e) {
            throw new SetUpException("a range of keys that are not numbers of PA-ACCT-ID: " + r);
        }
        if (step.signum() <= 0 || last.compareTo(first) < 0 || last.subtract(first).divide(step, java.math.RoundingMode.DOWN).intValue() >= MAX_RANGE) {
            throw new SetUpException("a range of keys that is empty, backwards or longer than " + MAX_RANGE + ": " + r);
        }
        List<byte[]> out = new ArrayList<>();
        for (BigDecimal v = first; v.compareTo(last) <= 0; v = v.add(step)) {
            out.add(rootOne(tools.jackson.databind.node.JsonNodeFactory.instance.stringNode(v.toPlainString())));
        }
        return out;
    }

    /** The key of one root: a number of PA-ACCT-ID, its bytes, or an object of PA-ACCT-ID or ACCNTID holding either. */
    static byte[] rootOne(JsonNode v) {
        if (v == null || v.isNull()) {
            throw new SetUpException("a root key is missing");
        }
        if (v.isObject() && v.has("hex") && v.size() == 1) {
            return hex(v, Segment.PAUTSUM0.keyLength(), "ACCNTID");
        }
        if (v.isObject() && v.size() == 1 && ROOT_KEY.contains(v.properties().iterator().next().getKey())) {
            return rootOne(v.properties().iterator().next().getValue());
        }
        if (!v.isValueNode()) {
            throw new SetUpException("a root key in a form the harness does not read: " + v);
        }
        Layout l = layout(Segment.PAUTSUM0);
        byte[] b = Records.blank(l);
        set(b, field(l, "PA-ACCT-ID"), v, "key PA-ACCT-ID");
        return Segment.PAUTSUM0.keyOf(b);
    }

    /** The root a {@code parent} names: a root key, or {@code {"segment": "PAUTSUM0", "key": ...}}. */
    private static byte[] parentKey(JsonNode p) {
        if (p.isObject() && p.has("segment")) {
            if (!"PAUTSUM0".equals(Json.value(p.get("segment"))) || p.size() != 2 || !p.has("key")) {
                throw new SetUpException("the parent of PAUTDTL1 is a PAUTSUM0 with its key: " + p);
            }
            return rootOne(p.get("key"));
        }
        return rootOne(p);
    }

    private static byte[] hex(JsonNode v, int length, String what) {
        byte[] b;
        try {
            b = HexFormat.of().parseHex(Json.value(v.get("hex")));
        } catch (RuntimeException e) {
            throw new SetUpException(what + ": " + v + " is not hexadecimal");
        }
        if (b.length != length || (v.has("length") && v.get("length").asInt(-1) != b.length)) {
            throw new SetUpException(what + " has " + length + " bytes, the scenario gives " + b.length + (v.has("length") ? " (length " + v.get("length") + ")" : ""));
        }
        return b;
    }

    private static Field field(Layout l, String name) {
        return l.field(name).orElseThrow(() -> new SetUpException("field " + name + " is not in layout " + l.name()));
    }

    /** A record of the program's layouts that is the whole segment (the I/O area it reads it INTO), if the name is one. */
    private static Optional<Layout> wholeSegment(String program, String name, Segment seg) {
        try {
            Layout l = Records.layout(program + ":" + name);
            return l.length() == seg.length() ? Optional.of(l) : Optional.empty();
        } catch (IllegalArgumentException notALayout) {
            return Optional.empty();
        }
    }

    /** Sets the fields of a row into a segment. */
    private static void apply(byte[] b, Segment seg, Layout layout, Map<String, JsonNode> fields, String program) {
        for (Map.Entry<String, JsonNode> e : fields.entrySet()) {
            String name = e.getKey();
            JsonNode v = e.getValue();
            Optional<Field> f = layout.field(name);
            if (f.isEmpty()) {
                if (wholeSegment(program, name, seg).isEmpty()) {
                    throw new SetUpException("field " + name + " is not in layout " + layout.name() + " of segment " + seg
                            + ", nor a record of " + program + " as long as the segment");
                }
                if (!v.isObject() || !v.has("hex")) {
                    throw new SetUpException("the whole segment " + name + " is given as {hex, length} only: " + v);
                }
                System.arraycopy(hex(v, seg.length(), name), 0, b, 0, seg.length());
            } else if (v.isArray()) {
                List<JsonNode> items = Json.items(v);
                for (int i = 0; i < items.size(); i++) {
                    String n = name + "(" + (i + 1) + ")";
                    set(b, layout.field(n).orElseThrow(() -> new SetUpException("field " + name + " has fewer occurrences than the " + items.size() + " values given")),
                            items.get(i), "field " + n);
                }
            } else {
                set(b, f.get(), v, "field " + name);
            }
        }
    }

    /** One value into a field: its bytes ({@code hex}) or a value through the codec; null leaves the field as it is. */
    private static void set(byte[] b, Field f, JsonNode v, String what) {
        if (v == null || v.isNull()) {
            return;
        }
        if (v.isObject() && v.has("hex")) {
            System.arraycopy(hex(v, f.length(), what), 0, b, f.offset(), f.length());
            return;
        }
        if (!v.isValueNode()) {
            throw new SetUpException(what + ": " + v + " is not a value");
        }
        try {
            Records.set(b, f, v.asString());
        } catch (RuntimeException e) {
            throw new SetUpException(what + ": value " + v + " does not fit the field: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- the segments of a scenario

    /**
     * Every segment the scenario's {@code given} names, checked as a whole: no key twice, a child's root given, a child
     * named by occurrence at that place among its root's children in key order.
     */
    static List<Seg> given(Scenario s, List<JsonNode> rows) {
        List<Seg> all = new ArrayList<>();
        rows.forEach(r -> all.addAll(of(r, s.program(), true)));
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                if (all.get(i).sameKey(all.get(j))) {
                    throw new SetUpException("two rows give segment " + all.get(i).describe());
                }
            }
        }
        boolean follows = Json.text(s.given().get("after")) != null;
        Map<String, List<Seg>> children = new LinkedHashMap<>();
        for (Seg g : all) {
            if (g.segment() == Segment.PAUTDTL1 && !g.absent()) {
                boolean rootGiven = all.stream().anyMatch(r -> r.segment() == Segment.PAUTSUM0 && !r.absent() && Arrays.equals(r.root(), g.root()));
                if (!rootGiven && !follows) {
                    throw new SetUpException("segment " + g.describe() + " is given without its root, which IMS cannot hold");
                }
                children.computeIfAbsent(HexFormat.of().formatHex(g.root()), x -> new ArrayList<>()).add(g);
            }
        }
        for (List<Seg> under : children.values()) {
            List<Seg> sorted = new ArrayList<>(under);
            sorted.sort((a, b) -> Arrays.compareUnsigned(a.child(), b.child()));
            for (int i = 0; i < sorted.size(); i++) {
                Integer n = sorted.get(i).occurrence();
                if (n != null && n != i + 1) {
                    throw new SetUpException("segment " + sorted.get(i).describe() + " is given as occurrence " + n + ", its key puts it at " + (i + 1));
                }
            }
        }
        return all;
    }

    // ---------------------------------------------------------------- the database, through the data access

    /** The harness takes no checkpoint: the calls run in the transaction of the thread (a task's), or each on its own. */
    private static final UnitOfWork NO_CHECKPOINT = new UnitOfWork() {
        @Override
        public UnitOfWorkPolicy policy() {
            return UnitOfWorkPolicy.BATCH_STEP_RECOVERABLE;
        }

        @Override
        public void commit() {
            throw new UnsupportedOperationException("the scenario harness takes no checkpoint");
        }

        @Override
        public void rollback() {
            throw new UnsupportedOperationException("the scenario harness takes no checkpoint");
        }
    };

    private static DliPcb pcb(Psb psb) {
        return Dbpautp0.batch(Database.dataSource(), psb, NO_CHECKPOINT).pcb();
    }

    /** The segment with that key, read through a PCB of PROCOPT G (PAUTBUNL): GU of the root, then GNP of the child. */
    static Optional<byte[]> find(byte[] root, byte[] child) {
        DliPcb p = pcb(Psb.PAUTBUNL);
        DliResult r = p.getUnique(Segment.PAUTSUM0, root);
        if (!r.ok() || child == null) {
            return r.segment();
        }
        return p.getNextWithinParent(Segment.PAUTDTL1, child).segment();
    }

    /** Every segment of the database in hierarchical order (GN, then GNP until GE, until GB). */
    static List<Seg> all() {
        List<Seg> out = new ArrayList<>();
        DliPcb p = pcb(Psb.PAUTBUNL);
        for (DliResult r = p.getNext(Segment.PAUTSUM0); r.ok(); r = p.getNext(Segment.PAUTSUM0)) {
            byte[] root = r.segment().orElseThrow();
            out.add(new Seg(Segment.PAUTSUM0, Segment.PAUTSUM0.keyOf(root), null, root, null, false));
            for (DliResult c = p.getNextWithinParent(Segment.PAUTDTL1); c.ok(); c = p.getNextWithinParent(Segment.PAUTDTL1)) {
                byte[] child = c.segment().orElseThrow();
                out.add(new Seg(Segment.PAUTDTL1, Segment.PAUTSUM0.keyOf(root), Segment.PAUTDTL1.keyOf(child), child, null, false));
            }
        }
        return out;
    }

    /** Writes a segment with a PCB of PSBPAUTB: REPL if its key is there (got first), ISRT otherwise. */
    static void put(Seg g) {
        DliPcb p = pcb(Psb.PSBPAUTB);
        DliResult r = p.getUnique(Segment.PAUTSUM0, g.root());
        String status;
        if (g.segment() == Segment.PAUTSUM0) {
            status = r.ok() ? p.replace(Segment.PAUTSUM0, g.bytes()) : p.insert(Segment.PAUTSUM0, g.bytes());
        } else {
            if (!r.ok()) {
                throw new SetUpException("segment " + g.describe() + ": its root is not in the database");
            }
            DliResult c = p.getNextWithinParent(Segment.PAUTDTL1, g.child());
            status = c.ok() ? p.replace(Segment.PAUTDTL1, g.bytes()) : p.insert(g.root(), Segment.PAUTDTL1, g.bytes());
        }
        if (!DliStatus.OK.equals(status)) {
            throw new SetUpException("segment " + g.describe() + " cannot be written: DL/I status " + status);
        }
    }

    /** Deletes the segment with that key, if it is there (a root goes with its children, as DLET does). */
    static void delete(Segment s, byte[] root, byte[] child) {
        DliPcb p = pcb(Psb.PSBPAUTB);
        DliResult r = p.getUnique(Segment.PAUTSUM0, root);
        if (r.ok() && s == Segment.PAUTDTL1) {
            r = p.getNextWithinParent(Segment.PAUTDTL1, child);
        }
        if (r.ok()) {
            String status = p.delete(s, r.segment().orElseThrow());
            if (!DliStatus.OK.equals(status)) {
                throw new IllegalStateException("DLET " + s + ": DL/I status " + status);
            }
        }
    }

    /**
     * Sets up what {@code given} names: roots first, then children; a row {@code absent} after another scenario
     * removes its segment (PC2), as for a keyed file. The tables are emptied by {@link Database#emptyAllTables()}.
     */
    static void setUp(Scenario s, List<JsonNode> rows, boolean follows) {
        if (rows.isEmpty()) {
            return;
        }
        List<Seg> all = given(s, rows);
        for (Segment type : List.of(Segment.PAUTSUM0, Segment.PAUTDTL1)) {
            for (Seg g : all) {
                if (g.segment() == type && g.absent() && follows) {
                    delete(type, g.root(), g.child());
                } else if (g.segment() == type && !g.absent()) {
                    put(g);
                }
            }
        }
    }

    // ---------------------------------------------------------------- expected changes

    /**
     * What the expected changes ask of the database the scenario gives, checked as a whole (for a scenario that follows
     * no other): a segment replaced (UPDATE) must be given, and a child inserted must have its root given or inserted
     * too. A REPL changes a segment that is there, and IMS holds no child without its root; a scenario that expects
     * otherwise names a segment the database never holds, for instance one that its forced responses (GU, GNP) stand
     * for without the scenario giving it, and what such a response does to the database the format does not say.
     */
    static void expected(Scenario s, List<JsonNode> givenRows, List<JsonNode> changes) {
        if (Json.text(s.given().get("after")) != null) {
            return;
        }
        List<Seg> held = given(s, givenRows).stream().filter(g -> !g.absent()).toList();
        List<Seg> inserted = new ArrayList<>();
        for (JsonNode ch : changes) {
            String op = Optional.ofNullable(Json.text(ch.get("operation"))).orElse("WRITE").toUpperCase();
            for (Seg g : of(ch, s.program(), false)) {
                if (op.equals("UPDATE") && held.stream().noneMatch(g::sameKey)) {
                    throw new SetUpException("UPDATE of segment " + g.describe() + ", which the given data does not hold: the format does not say how the"
                            + " forced responses that stand for it would put it in the database");
                }
                if (op.equals("INSERT") && g.segment() == Segment.PAUTDTL1 && Stream.concat(held.stream(), inserted.stream())
                        .noneMatch(r -> r.segment() == Segment.PAUTSUM0 && Arrays.equals(r.root(), g.root()))) {
                    throw new SetUpException("INSERT of segment " + g.describe() + " under a root that is neither given nor inserted");
                }
                if (op.equals("INSERT")) {
                    inserted.add(g);
                }
            }
        }
    }

    /**
     * Compares one expected change: DELETE, the segment must be gone; any other operation (INSERT, UPDATE), the segment
     * must be there with every field stated, as the field holds it (the same comparison as a keyed file's record).
     */
    static void compare(JsonNode ch, String store, String program, List<String> d) {
        String op = Optional.ofNullable(Json.text(ch.get("operation"))).orElse("WRITE").toUpperCase();
        for (Seg g : of(ch, program, false)) {
            Optional<byte[]> got = find(g.root(), g.child());
            String at = store + " " + g.describe() + ": ";
            if (op.equals("DELETE")) {
                got.ifPresent(x -> d.add(at + "DELETE expected, the segment is still there"));
            } else if (got.isEmpty()) {
                d.add(at + op + " expected, no segment with that key");
            } else {
                differences(got.get(), g.segment(), Json.fields(ch.get("fields")), program).forEach(x -> d.add(at + x));
            }
        }
    }

    /** The fields stated that the segment does not hold. */
    static List<String> differences(byte[] segment, Segment seg, Map<String, JsonNode> fields, String program) {
        Layout layout = layout(seg);
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, JsonNode> e : fields.entrySet()) {
            String name = e.getKey();
            JsonNode v = e.getValue();
            Optional<Field> f = layout.field(name);
            if (f.isEmpty()) {
                byte[] want = hex(v, seg.length(), name);
                if (!Arrays.equals(want, segment)) {
                    out.add(name + ": expected X'" + HexFormat.of().formatHex(want) + "', got X'" + HexFormat.of().formatHex(segment) + "'");
                }
            } else if (v.isArray()) {
                List<JsonNode> items = Json.items(v);
                for (int i = 0; i < items.size(); i++) {
                    compareOne(segment, layout.field(name + "(" + (i + 1) + ")").orElseThrow(), items.get(i)).ifPresent(out::add);
                }
            } else if (!v.isNull()) {
                compareOne(segment, f.get(), v).ifPresent(out::add);
            }
        }
        return out;
    }

    private static Optional<String> compareOne(byte[] segment, Field f, JsonNode v) {
        if (v.isObject() && v.has("hex")) {
            byte[] want = hex(v, f.length(), f.name());
            byte[] got = Arrays.copyOfRange(segment, f.offset(), f.offset() + f.length());
            return Arrays.equals(want, got) ? Optional.empty()
                    : Optional.of(f.name() + ": expected X'" + HexFormat.of().formatHex(want) + "', got X'" + HexFormat.of().formatHex(got) + "'");
        }
        return ScenarioData.compareField(f, segment, v.asString());
    }

    /** A stand-in's write of a change as stated: DELETE removes the segment, anything else writes it with the fields stated. */
    static void write(JsonNode ch, String program) {
        String op = Optional.ofNullable(Json.text(ch.get("operation"))).orElse("WRITE").toUpperCase();
        for (Seg g : of(ch, program, false)) {
            if (op.equals("DELETE")) {
                delete(g.segment(), g.root(), g.child());
                continue;
            }
            if (g.segment() == Segment.PAUTDTL1 && find(g.root(), null).isEmpty()) {
                continue;       // no root to put it under: an ISRT would answer GE and write nothing
            }
            byte[] b = find(g.root(), g.child()).orElseGet(() -> {
                byte[] blank = Records.blank(layout(g.segment()));
                System.arraycopy(g.segment() == Segment.PAUTSUM0 ? g.root() : g.child(), 0, blank, 0, g.segment().keyLength());
                return blank;
            });
            apply(b, g.segment(), layout(g.segment()), Json.fields(ch.get("fields")), program);
            put(new Seg(g.segment(), g.root(), g.child(), b, null, false));
        }
    }
}
