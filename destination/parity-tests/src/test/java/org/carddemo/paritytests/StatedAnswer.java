package org.carddemo.paritytests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.paritytests.ScenarioData.KeyedTable;
import org.carddemo.paritytests.ScenarioData.Place;
import org.carddemo.paritytests.ScenarioData.Segments;
import org.carddemo.paritytests.ScenarioData.SeqFile;
import org.carddemo.paritytests.ScenarioData.SqlTable;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import tools.jackson.databind.JsonNode;

/**
 * A stand-in that is not a translation: it answers one scenario as the scenario states, through the contracts
 * (writes the stated data changes, sends the stated map, transfers as stated, ...), to prove the scenario harness:
 * green when faithful, red when one thing is changed. It answers only if what the scenario gives has reached it: it
 * asks the hook of the contract for every forced response at the stated command and occurrence, and finds the fields
 * of {@code given.screen}, the {@code given.state} and the commarea left by the scenario it follows in its task, and
 * the segments of the hierarchical database the scenario gives, and no other, in the database (read through the data
 * access); otherwise it answers nothing, as a translation would answer something else. Kept in the test sources, never
 * registered for ServiceLoader.
 */
final class StatedAnswer implements BatchProgram, OnlineProgram {

    /** One change, for the negative proofs. */
    enum Change { NONE, ONE_FIELD_DIFFERENT, ANOTHER_PROGRAM, ONE_DATA_CHANGE_MISSING, IGNORES_RESPONSES, SENDS_LOST_ON_ABEND, ANOTHER_ABEND_CODE }

    private final Scenario s;
    private final Change change;
    /** How many times each command was announced, by command and resource (upper case), so far in this run. */
    private final Map<String, Integer> asked = new LinkedHashMap<>();

    StatedAnswer(Scenario s, Change change) {
        this.s = s;
        this.change = change;
    }

    @Override
    public String name() {
        return s.program();
    }

    @Override
    public int run(JobStep step) {
        if (!responsesArrive(step.responses()) || !segmentsArrive()) {
            return 0;
        }
        writeData(step);
        JsonNode t = s.then();
        List<String> logged = new ArrayList<>();
        for (JsonNode m : Json.items(t.get("messages"))) {
            for (ScenarioHarness.Said x : ScenarioHarness.said(s, m)) {
                if (x instanceof ScenarioHarness.JobLine l) {
                    step.log().line(l.text());
                    logged.add(l.text());
                }
            }
        }
        for (JsonNode c : Json.items(t.get("output_contains"))) {
            for (ScenarioHarness.Output x : ScenarioHarness.output(s, c).stated()) {
                String line = x instanceof ScenarioHarness.InLine in ? in.text() : x instanceof ScenarioHarness.Line l ? l.text() : null;
                if (line == null) {
                    continue;
                }
                String want = line;
                if (x instanceof ScenarioHarness.InLine ? logged.stream().noneMatch(g -> g.contains(want)) : !logged.contains(want)) {
                    step.log().line(want);
                    logged.add(want);
                }
            }
        }
        JsonNode exit = t.get("exit");
        String e = exit == null ? "" : exit.toString().toUpperCase();
        if (e.contains("ABEND") || e.contains("CEE3ABD")) {
            // an abend the platform gives with a code of its own (IMS's U1041, decision AUR4) is stated with that code
            String code = ScenarioHarness.abendCode(exit);
            throw code == null ? step.platform().abend(999, 0) : new Abend(code, 0);
        }
        return exit == null || exit.isNull() ? 0 : exit.isInt() ? exit.asInt() : exit.path("RETURN-CODE").asInt(exit.path("return_code").asInt(0));
    }

    @Override
    public Reply handle(Task task) {
        if (!responsesArrive(task.responses()) || !givenArrives(task) || !segmentsArrive()) {
            return new Reply(List.of(), Optional.empty(), Map.of(), List.of(), 0);
        }
        writeData(null);
        JsonNode t = s.then();
        JsonNode exit = t.get("exit");
        boolean abends = exit != null && (exit.toString().toUpperCase().contains("ABEND") || exit.toString().toUpperCase().contains("CEE3ABD"));
        List<Reply.Send> sends = new ArrayList<>();
        JsonNode sc = t.get("screen");
        if (sc != null && !sc.isNull()) {
            Map<String, String> fields = new LinkedHashMap<>(ScenarioHarness.strings(sc.get("fields")));
            fields.putAll(ScenarioHarness.strings(sc.get("map_data")));
            if (change == Change.ONE_FIELD_DIFFERENT && !fields.isEmpty()) {
                String k = fields.keySet().iterator().next();
                fields.put(k, "X" + fields.get(k));
            }
            Set<String> options = new LinkedHashSet<>();
            for (String o : List.of("erase", "alarm", "freekb")) {
                if (sc.path(o).asBoolean(false)) {
                    options.add(o.toUpperCase());
                }
            }
            if (sc.path("free_keyboard").asBoolean(false)) {
                options.add("FREEKB");
            }
            sends.add(new Reply.Screen(Json.text(sc.get("mapset")), Json.text(sc.get("map")), fields, Optional.ofNullable(Json.text(sc.get("cursor"))), options));
        }
        List<Reply.Message> puts = new ArrayList<>();
        for (JsonNode m : Json.items(t.get("messages"))) {
            for (ScenarioHarness.Said x : ScenarioHarness.said(s, m)) {
                switch (x) {
                    case ScenarioHarness.Put p -> puts.add(new Reply.Message(p.queue(), p.text(), ScenarioHarness.descriptor(m)));
                    case ScenarioHarness.Sent st -> sends.add(new Reply.Text(st.text(), Set.of()));
                    case ScenarioHarness.JobLine l -> { }
                }
            }
        }
        sends = stated(sends, sc, task.responses());
        Optional<Reply.Transfer> transfer = Optional.empty();
        JsonNode tr = t.get("transfer");
        if (tr != null && !tr.isNull()) {
            String kind = Optional.ofNullable(Json.text(tr.get("kind"))).orElse("RETURN");
            Optional<String> prog = Optional.ofNullable(Json.text(tr.get("program")));
            if (change == Change.ANOTHER_PROGRAM) {
                prog = Optional.of(prog.map(p -> p.equals("COMEN01C") ? "COADM01C" : "COMEN01C").orElse("COMEN01C"));
            }
            transfer = Optional.of(new Reply.Transfer(Reply.Transfer.Kind.valueOf(kind), prog,
                    Optional.ofNullable(Json.text(tr.get("transid"))).or(() -> Optional.ofNullable(Json.text(tr.get("transaction"))))));
        }
        int rc = exit != null && exit.isInt() ? exit.asInt() : exit != null ? exit.path("RETURN-CODE").asInt(0) : 0;
        Reply reply = new Reply(sends, transfer, ScenarioHarness.commareaFields(t.get("commarea")), puts, rc);
        if (abends) {
            String code = Optional.ofNullable(ScenarioHarness.abendCode(exit)).orElse("ABND");
            throw new Abend(change == Change.ANOTHER_ABEND_CODE ? code + "X" : code, 0, change == Change.SENDS_LOST_ON_ABEND ? null : reply);
        }
        return reply;
    }

    /**
     * The SENDs as the scenario counts them (HO1): {@code then.screen.send_count}, the lists {@code then.screen.sends} or
     * {@code earlier_sends}, or an output item {@code {"command": "SEND", "count"}} say how many; those lists and the
     * items {@code {"command": "SEND", "ordinal", "fields"}} what each held; the map of {@code then.screen} is the last.
     * Also announces to the hook every command the output items count, as a translation announces what it issues, on top
     * of what {@link #responsesArrive} asked.
     */
    private List<Reply.Send> stated(List<Reply.Send> sends, JsonNode sc, Responses hook) {
        Integer count = sc != null && sc.path("send_count").isInt() ? Integer.valueOf(sc.get("send_count").asInt()) : ScenarioHarness.listedSendCount(sc);
        Map<Integer, Map<String, String>> nth = new LinkedHashMap<>();
        ScenarioHarness.listedSends(sc).forEach(n -> nth.computeIfAbsent(n.ordinal(), k -> new LinkedHashMap<>()).putAll(n.fields()));
        Map<String, Integer> announce = new LinkedHashMap<>();
        for (JsonNode c : Json.items(s.then().get("output_contains"))) {
            for (ScenarioHarness.Output x : ScenarioHarness.output(s, c).stated()) {
                switch (x) {
                    case ScenarioHarness.SendCount n -> count = n.count();
                    case ScenarioHarness.NthSend n -> nth.computeIfAbsent(n.ordinal(), k -> new LinkedHashMap<>()).putAll(n.fields());
                    case ScenarioHarness.Announced a -> {
                        String k = a.command() + " " + Optional.ofNullable(a.resource()).orElse("");
                        announce.merge(k, a.count() == null ? 1 : a.count(), Math::max);
                    }
                    default -> { }
                }
            }
        }
        announce.forEach((k, n) -> {
            String[] cr = k.split(" ", 2);
            int done = asked.entrySet().stream().filter(e -> {
                String[] a = e.getKey().split(" ", 2);
                return a[0].strip().equalsIgnoreCase(cr[0]) && (cr[1].isEmpty() || a[1].strip().equalsIgnoreCase(cr[1].strip()));
            }).mapToInt(Map.Entry::getValue).sum();
            for (int i = done; i < n; i++) {
                hook.at(cr[0], cr[1]);
            }
        });
        List<Reply.Send> out = new ArrayList<>(sends);
        int want = count == null ? Math.max(out.size(), nth.keySet().stream().mapToInt(Integer::intValue).max().orElse(0)) : count;
        Optional<Reply.Screen> last = out.stream().filter(Reply.Screen.class::isInstance).map(Reply.Screen.class::cast).reduce((a, b) -> b);
        while (out.size() < want) {
            int at = last.map(out::indexOf).orElse(out.size());
            out.add(at, new Reply.Screen(last.map(Reply.Screen::mapset).orElse(null), last.map(Reply.Screen::map).orElse(null),
                    new LinkedHashMap<>(), Optional.empty(), Set.of()));
        }
        nth.forEach((i, fields) -> {
            if (i >= 1 && i <= out.size() && out.get(i - 1) instanceof Reply.Screen g) {
                Map<String, String> f = new LinkedHashMap<>(g.fields());
                f.putAll(fields);
                out.set(i - 1, new Reply.Screen(g.mapset(), g.map(), f, g.cursor(), g.options()));
            }
        });
        return out;
    }

    /**
     * Asks the hook for every forced response of the scenario, at its command, resource and occurrence, as a translation
     * announces its commands; true if each was answered. A stand-in that ignores the hook asks nothing.
     */
    private boolean responsesArrive(Responses hook) {
        if (change == Change.IGNORES_RESPONSES) {
            return true;
        }
        for (JsonNode e : Json.items(s.given().get("responses"))) {
            String command = Json.text(e.get("command"));
            String resource = Optional.ofNullable(Json.text(e.get("resource"))).orElse("");
            int occurrence = e.path("occurrence").asInt(1);
            Optional<Responses.Forced> got = Optional.empty();
            while (asked.getOrDefault(command + " " + resource, 0) < occurrence) {
                asked.merge(command + " " + resource, 1, Integer::sum);
                got = hook.at(command, resource);
            }
            if (got.isEmpty() || !got.get().response().equals(Json.text(e.get("response")))) {
                return false;
            }
        }
        return true;
    }

    /** True if the screen, the state and the commarea of the scenario it follows reached the task. */
    private boolean givenArrives(Task task) {
        JsonNode g = s.given();
        Map<String, String> typed = ScenarioHarness.strings(s.when().get("fields"));
        if (task.stimulus() instanceof Task.KeyPressed k) {
            for (Map.Entry<String, String> f : ScenarioHarness.strings(g.path("screen").get("fields")).entrySet()) {
                if (!typed.containsKey(f.getKey()) && !java.util.Objects.equals(f.getValue(), k.fields().get(f.getKey()))) {
                    return false;
                }
            }
        }
        for (Map.Entry<String, String> f : ScenarioHarness.strings(g.get("state")).entrySet()) {
            if (!java.util.Objects.equals(f.getValue(), task.state().get(f.getKey()))) {
                return false;
            }
        }
        // the commarea given, and the one a link carries, as the program holds them (a field in hex: its bytes, PS1R1)
        Map<String, String> own = ScenarioHarness.commareaFields(g.get("commarea"));
        own.putAll(ScenarioHarness.commareaFields(s.when().path("link").get("commarea")));
        for (Map.Entry<String, String> f : own.entrySet()) {
            if (!java.util.Objects.equals(f.getValue(), task.commarea().map(c -> c.get(f.getKey())).orElse(null))) {
                return false;
            }
        }
        String after = Json.text(g.get("after"));
        if (after != null) {
            Map<String, String> left = ScenarioHarness.commareaFields(Scenario.find(s.program(), after).orElseThrow().then().get("commarea"));
            for (Map.Entry<String, String> f : left.entrySet()) {
                if (f.getValue() != null && !own.containsKey(f.getKey())
                        && !f.getValue().equals(task.commarea().map(c -> c.get(f.getKey())).orElse(null))) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * True if the database holds the segments {@code given} names, byte for byte, none it says are absent, and (for a
     * scenario that follows no other) no other segment.
     */
    private boolean segmentsArrive() {
        Optional<List<ReferenceCase.DdFile>> files = s.batch() ? MethodData.batchFiles(s.program()) : Optional.empty();
        List<JsonNode> rows = Json.items(s.given().get("data")).stream()
                .filter(r -> ScenarioData.place(Json.text(r.get("store")), s.program(), files) instanceof Segments).toList();
        if (rows.isEmpty()) {
            return true;
        }
        List<ScenarioSegments.Seg> want = ScenarioSegments.given(s, rows);
        List<ScenarioSegments.Seg> have = ScenarioSegments.all();
        for (ScenarioSegments.Seg w : want) {
            Optional<ScenarioSegments.Seg> h = have.stream().filter(w::sameKey).findFirst();
            if (w.absent() ? h.isPresent() : h.isEmpty() || !java.util.Arrays.equals(h.get().bytes(), w.bytes())) {
                return false;
            }
        }
        return Json.text(s.given().get("after")) != null || have.size() == want.stream().filter(w -> !w.absent()).count();
    }

    /** The stated data changes, written where the harness put each store. */
    private void writeData(JobStep step) {
        List<JsonNode> changes = Json.items(s.then().get("data_changes"));
        Optional<List<ReferenceCase.DdFile>> files = s.batch() ? MethodData.batchFiles(s.program()) : Optional.empty();
        for (int i = 0; i < changes.size(); i++) {
            if (change == Change.ONE_DATA_CHANGE_MISSING && i == 0) {
                continue;
            }
            JsonNode ch = changes.get(i);
            Place p = (Place) ScenarioData.place(Json.text(ch.get("store")), s.program(), files);
            String op = Optional.ofNullable(Json.text(ch.get("operation"))).orElse("WRITE").toUpperCase();
            String key = Json.value(ch.get("key"));
            Map<String, JsonNode> fields = Json.fields(ch.get("fields"));
            switch (p) {
                case KeyedTable kt -> {
                    List<byte[]> all = new ArrayList<>(ScenarioData.records(kt));
                    byte[] existing = null;
                    for (byte[] r : all) {
                        if (key != null && ScenarioData.keyMatches(kt.layout(), r, kt.store().keys().get(0), key)) {
                            existing = r;
                        }
                    }
                    if (existing != null) {
                        all.remove(existing);
                    }
                    if (!op.equals("DELETE")) {
                        byte[] r = existing != null ? existing.clone() : ScenarioData.record(kt.layout(), kt.store(), key, Map.of());
                        for (Map.Entry<String, JsonNode> f : fields.entrySet()) {
                            kt.layout().field(f.getKey()).ifPresent(fd -> Records.set(r, fd, f.getValue().asString()));
                        }
                        all.add(r);
                    }
                    Database.jdbc().execute("TRUNCATE " + kt.table().qualifiedName());
                    ScenarioData.load(kt, all);
                }
                case SeqFile sf -> {
                    byte[] r = ScenarioData.record(sf.layout(), sf.store(), null, fields);
                    try {
                        if (op.equals("DELETE")) {      // the records with the stated fields go; with none stated, all of them
                            java.io.ByteArrayOutputStream kept = new java.io.ByteArrayOutputStream();
                            for (byte[] x : ScenarioData.split(Files.readAllBytes(step.dataset(sf.dd()).file()), sf.layout().length())) {
                                if (!fields.isEmpty() && fields.entrySet().stream().anyMatch(e -> sf.layout().field(e.getKey())
                                        .flatMap(fd -> ScenarioData.compareField(fd, x, e.getValue().asString())).isPresent())) {
                                    kept.writeBytes(x);
                                }
                            }
                            Files.write(step.dataset(sf.dd()).file(), kept.toByteArray());
                            continue;
                        }
                        Files.write(step.dataset(sf.dd()).file(), r, StandardOpenOption.APPEND);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
                case Segments g -> ScenarioSegments.write(ch, s.program());
                case SqlTable q -> {
                    if (op.equals("DELETE")) {
                        Database.jdbc().execute("TRUNCATE " + q.qualifiedName() + " CASCADE");
                    } else {
                        ScenarioData.upsert(q, ScenarioData.withKey(q, ch.get("key"), fields));
                    }
                }
            }
        }
    }

}
