package org.carddemo.paritytests;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.carddemo.paritytests.ScenarioData.KeyedTable;
import org.carddemo.paritytests.ScenarioData.Place;
import org.carddemo.paritytests.ScenarioData.Segments;
import org.carddemo.paritytests.ScenarioData.SeqFile;
import org.carddemo.paritytests.ScenarioData.SetUpException;
import org.carddemo.paritytests.ScenarioData.SqlTable;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import tools.jackson.databind.JsonNode;

/**
 * The harness of the scenarios (step 7, section 7 of the skill): {@code given} is set up (data through the codec,
 * from the legacy sample where the scenario names an existing key), {@code when} is applied through the interaction
 * contract (or the launch contract for a batch program), and everything {@code then} states in the format of the
 * scenarios is compared, nothing it does not state. Field values are compared as the legacy holds them: padded to
 * the length of the map field or of the copybook field. Decision P9 says what is done with keys outside the format.
 */
final class ScenarioHarness {

    /**
     * The keys of {@code given} the harness sets up (P9, extended by PC1 to PC4); {@code platform} is in the format but
     * names a condition no test can create; any other key is outside the format.
     */
    static final Set<String> GIVEN = Set.of("commarea", "data", "clock", "after", "screen", "state", "responses");
    /**
     * The keys of a data row the harness reads: those of the format, and two the other model added that have one exact
     * meaning (PC6): {@code dataset}, accepted when it is the dataset of the store named (or an alternate index path
     * over it), and {@code records}, the records of a sequential file in order ({@code []}: present and empty). A row
     * of the hierarchical database reads two more, {@code segment} and {@code parent} ({@link ScenarioSegments#ROW}).
     */
    static final Set<String> ROW = Set.of("store", "key", "fields", "absent", "dataset", "records");

    private ScenarioHarness() {
    }

    /**
     * What the harness sets up, all of it in a real run; the proofs switch one part off to show that a stand-in which
     * needs it then fails (completion of step 7).
     */
    enum Setup { FULL, WITHOUT_AFTER, WITHOUT_SCREEN, WITHOUT_STATE }

    /**
     * The outcome of a run: what the program answered, or the abend, the forced responses it never asked for, and the
     * commands it announced to the hook of the contract ({@link Responses}), in order.
     */
    record Outcome(Integer exit, Abend abend, List<String> log, Reply reply, Map<String, Dataset> datasets, Map<String, Place> places,
            List<String> unusedResponses, Path work, List<Call> calls, Map<String, String> tablesBefore) {
    }

    /** A command the program announced to the hook: verb and resource, without regard to case and trailing blanks. */
    record Call(String command, String resource) {
    }

    /**
     * What the scenario gives that the harness cannot create (P9): a key of {@code given} outside the format, a
     * condition of the platform ({@code given.platform}), a scenario it follows that cannot be set up, a data row with
     * keys outside the format, a store with no place in the destination, a stimulus outside the format. Empty: the
     * scenario can be run.
     */
    static List<String> cannotSetUp(Scenario s) {
        return cannotSetUp(s, new java.util.HashSet<>());
    }

    private static List<String> cannotSetUp(Scenario s, Set<String> chain) {
        List<String> why = new ArrayList<>();
        Json.fields(s.given()).keySet().stream().filter(k -> !GIVEN.contains(k) && !k.equals("platform")).sorted()
                .forEach(k -> why.add("given." + k + " (outside the format of the scenarios)"));
        if (s.given().has("platform")) {
            JsonNode pf = s.given().get("platform");
            why.add("given.platform: a condition of the platform that no test can create (" + (pf.isString() ? pf.asString() : pf.toString()) + ")");
        }
        JsonNode afterNode = s.given().get("after");
        String after = afterNode != null && afterNode.isString() ? afterNode.asString() : null;
        if (afterNode != null && !afterNode.isNull() && after == null) {
            why.add("given.after: not the id of a scenario (" + afterNode + ")");
        }
        if (after != null) {
            chain.add(s.id());
            Optional<Scenario> pred = Scenario.find(s.program(), after);
            if (pred.isEmpty() || chain.contains(after)) {
                why.add("given.after: " + after + (pred.isEmpty() ? " is not a scenario of " + s.program() : " closes a cycle of scenarios"));
            } else if (pred.get().batch() != s.batch()) {
                why.add("given.after: " + after + " is not started the same way (batch and online)");
            } else if (!cannotSetUp(pred.get(), chain).isEmpty()) {
                why.add("given.after: " + after + " cannot be set up");
            }
        }
        // a commarea field is a value or the bytes of the field, {"hex": ...} (PS1R1); any other object would reach the
        // program as its JSON text
        for (String where : List.of("given.commarea", "when.link.commarea")) {
            JsonNode area = where.startsWith("given") ? s.given().get("commarea") : s.when().path("link").get("commarea");
            Json.fields(area).forEach((k, v) -> {
                if (v.isContainer() && hexBytes(v).isEmpty()) {
                    why.add(where + "." + k + ": neither a value nor the bytes of the field ({\"hex\": an even number of hexadecimal digits})");
                }
            });
        }
        JsonNode screen = s.given().get("screen");
        if (screen != null && !screen.isNull()) {
            String map = Json.text(screen.get("map"));
            Json.fields(screen).keySet().stream().filter(k -> !k.equals("map") && !k.equals("fields")).sorted()
                    .forEach(k -> why.add("given.screen." + k + " (a screen has only map and fields)"));
            if (!screen.isObject() || (screen.has("fields") && !screen.get("fields").isObject())) {
                why.add("given.screen: not an object with map and fields");
            } else if (!s.when().has("aid")) {
                why.add("given.screen: the scenario is not started by a key pressed on a map");
            } else if (map != null && s.when().has("map") && !map.equals(Json.text(s.when().get("map")))) {
                why.add("given.screen: map " + map + " is not the map of the key pressed (" + Json.text(s.when().get("map")) + ")");
            }
        }
        JsonNode st = s.given().get("state");
        if (st != null && !st.isNull() && (!st.isObject() || !s.when().has("link"))) {
            why.add("given.state: " + (st.isObject() ? "only a called program (when: link) keeps working storage between calls" : "not an object of fields"));
        }
        JsonNode rs = s.given().get("responses");
        if (rs != null && !rs.isNull() && !rs.isArray()) {
            why.add("given.responses: not a list");
        }
        for (JsonNode r : Json.items(rs)) {
            if (Json.text(r.get("command")) == null || !r.has("response")) {
                why.add("given.responses: an entry without command or response");
            }
            // a statement answered with SQLCODE 0 or a warning other than +100 is performed (ExecSql): a detail that says
            // it changes no data states a condition no test can create (seen when unstated changes began to be judged, #207)
            JsonNode det = r.path("detail");
            if (det.path("rows_changed").asInt(-1) == 0 || (det.has("data_changed") && !det.get("data_changed").asBoolean(true))) {
                try {
                    int code = Integer.parseInt(Json.value(r.get("response")).strip().replaceFirst("^\\+", ""));
                    if (code >= 0 && code != 100) {
                        why.add("given.responses: " + Json.text(r.get("command")) + " answered " + code + " is performed, and its detail says it changes no data: a condition no test can create");
                    }
                } catch (RuntimeException e) {
                    // not an SQLCODE: nothing to say here
                }
            }
        }
        Optional<List<ReferenceCase.DdFile>> files = s.batch() ? MethodData.batchFiles(s.program()) : Optional.empty();
        if (s.batch() && files.isEmpty()) {
            why.add(s.program() + " is not in references/plan.json: its files are not known");
        }
        List<JsonNode> segmentRows = new ArrayList<>();
        boolean segmentRowsRead = true;
        for (JsonNode row : Json.items(s.given().get("data"))) {
            Object p = ScenarioData.place(Json.text(row.get("store")), s.program(), files);
            Json.fields(row).keySet().stream().filter(k -> !ROW.contains(k) && !(p instanceof Segments && ScenarioSegments.ROW.contains(k))).sorted()
                    .forEach(k -> why.add("given.data[]." + k + " (outside the format)"));
            if (row.path("key").isNull() && !row.path("absent").asBoolean(false) && row.path("fields").isEmpty() && !row.has("records")) {
                why.add("given.data[] of " + Json.text(row.get("store")) + " gives neither a key nor fields");
            }
            String ds = Json.value(row.get("dataset"));
            if (ds != null && p instanceof ScenarioData.Place pl) {
                String entity = switch (pl) {
                    case KeyedTable t -> t.store().entity();
                    case SeqFile f -> f.store().entity();
                    case SqlTable q -> q.store().entity();
                    case Segments g -> g.store().entity();
                };
                if (!ds.equals(entity) && !ds.startsWith(entity.replaceFirst("\\.KSDS$", "") + ".AIX")) {
                    why.add("given.data[] of " + Json.text(row.get("store")) + ": dataset " + ds + " is not the dataset of that store (" + entity + ")");
                }
            }
            if (row.has("records") && (!(p instanceof SeqFile) || !row.get("records").isArray())) {
                why.add("given.data[] of " + Json.text(row.get("store")) + ": records is accepted only as a list for a sequential file");
            }
            if (p instanceof KeyedTable && row.has("key") && row.get("key").isContainer()) {
                why.add("given.data[] of " + Json.text(row.get("store")) + ": the key of a keyed file is not a value");
            }
            if (p instanceof String r) {
                why.add("given: " + r);
            } else {
                unknownFields("given", p, row, why);
                if (p instanceof Segments) {
                    try {
                        ScenarioSegments.of(row, s.program(), true);
                        segmentRows.add(row);
                    } catch (SetUpException e) {
                        why.add("given: " + e.getMessage());
                        segmentRowsRead = false;
                    }
                }
                if (p instanceof SeqFile f) {
                    Json.items(row.get("records")).forEach(r -> Json.fields(r).keySet().stream().filter(x -> f.layout().field(x).isEmpty())
                            .forEach(x -> why.add("given: field " + x + " is not in layout " + f.layout().name() + " of " + Json.text(row.get("store")))));
                }
            }
        }
        if (segmentRowsRead && !segmentRows.isEmpty()) {
            try {
                ScenarioSegments.given(s, segmentRows);
            } catch (SetUpException e) {
                why.add("given: " + e.getMessage());
            }
        }
        List<JsonNode> segmentChanges = new ArrayList<>();
        boolean segmentChangesRead = true;
        for (JsonNode ch : Json.items(s.then().get("data_changes"))) {
            Object p = ScenarioData.place(Json.text(ch.get("store")), s.program(), files);
            if (p instanceof Segments) {
                try {
                    ScenarioSegments.of(ch, s.program(), false);
                    segmentChanges.add(ch);
                } catch (SetUpException e) {
                    why.add("then: " + e.getMessage());
                    segmentChangesRead = false;
                }
            }
            if (p instanceof KeyedTable && ch.has("key") && ch.get("key").isContainer()) {
                why.add("then.data_changes[] of " + Json.text(ch.get("store")) + ": the key of a keyed file is not a value");
            }
            if (p instanceof String r) {
                why.add("then: " + r);
            } else {
                unknownFields("then", p, ch, why);
            }
        }
        if (segmentRowsRead && segmentChangesRead && !segmentChanges.isEmpty()) {
            try {
                ScenarioSegments.expected(s, segmentRows, segmentChanges);
            } catch (SetUpException e) {
                why.add("then: " + e.getMessage());
            }
        }
        if (!comparesSomething(s)) {
            why.add("then: nothing it states can be compared (" + String.join("; ", notCompared(s)) + ")");
        }
        JsonNode w = s.when();
        if (w.has("aid")) {
            try {
                Aid.valueOf(w.get("aid").asString());
            } catch (IllegalArgumentException e) {
                why.add("when.aid " + w.get("aid") + " is not a key");
            }
        } else if (!w.has("run") && !w.has("message") && !w.has("link")) {
            why.add("when has none of aid, run, message, link");
        } else if (w.has("message") && (w.path("message").path("body").isObject() || w.path("message").path("body").isArray())) {
            // text, or null when no message is there to get (a trigger on an empty queue); an object is not defined (PC9)
            why.add("when.message.body: not text (" + w.path("message").get("body") + "), a form the format does not define");
        }
        if (w.has("sysin") && (!w.has("run") || !w.get("sysin").isString())) {
            why.add("when.sysin: " + (w.has("run") ? "not text (the cards, one per line)" : "only a batch program (when.run) reads SYSIN"));
        }
        return why.stream().distinct().toList();
    }

    /**
     * Whether the harness compares anything the scenario states (HO6): an end ({@code exit}), a screen, a transfer, a
     * commarea value, a data change, or an item of {@code messages} or {@code output_contains} it reads. A scenario that
     * states only what is not compared would pass whatever the program did: it cannot be set up.
     */
    static boolean comparesSomething(Scenario s) {
        JsonNode t = s.then();
        if ((t.has("exit") && !t.get("exit").isNull()) || !Json.items(t.get("data_changes")).isEmpty()) {
            return true;
        }
        if (!s.batch() && (t.has("screen") || t.has("transfer") || Json.fields(t.get("commarea")).values().stream().anyMatch(v -> v.isValueNode() || hexBytes(v).isPresent()))) {
            return true;
        }
        return Json.items(t.get("messages")).stream().anyMatch(m -> failedCall(m) || !said(s, m).isEmpty())
                || Json.items(t.get("output_contains")).stream().anyMatch(c -> !output(s, c).stated().isEmpty());
    }

    /** Fields of a row that are not in the layout of its store (a SQL table is checked when the row is inserted). */
    private static void unknownFields(String where, Object place, JsonNode row, List<String> why) {
        Records.Layout l = place instanceof KeyedTable kt ? kt.layout() : place instanceof SeqFile sf ? sf.layout() : null;
        if (l != null) {
            Json.fields(row.get("fields")).keySet().stream().filter(f -> l.field(f).isEmpty())
                    .forEach(f -> why.add(where + ": field " + f + " is not in layout " + l.name() + " of " + Json.text(row.get("store"))));
        }
    }

    static List<String> check(Scenario s, Object program) {
        return check(s, x -> program, Setup.FULL);
    }

    /** The check with a program per scenario (a stand-in answers one scenario; a translation answers all of them). */
    static List<String> check(Scenario s, Function<Scenario, Object> programs, Setup setup) {
        Outcome o = run(s, programs, setup);
        return compare(s, o);
    }

    static Outcome run(Scenario s, Function<Scenario, Object> programs, Setup setup) {
        String after = setup == Setup.WITHOUT_AFTER ? null : Json.text(s.given().get("after"));
        // a scenario that follows another starts from what that one leaves (PC2): its data, its files, its reply
        Outcome before = after == null ? null : run(Scenario.find(s.program(), after).orElseThrow(), programs, setup);
        if (before == null) {
            Database.emptyAllTables();
            Database.emptySqlTables();
        }
        Optional<List<ReferenceCase.DdFile>> files = s.batch() ? MethodData.batchFiles(s.program()) : Optional.empty();
        Path work;
        try {
            work = before != null && before.work() != null ? before.work() : Files.createTempDirectory("scenario-");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, Place> places = new LinkedHashMap<>();
        Map<KeyedTable, List<byte[]>> tableRows = new LinkedHashMap<>();
        Map<String, List<byte[]>> fileRows = new LinkedHashMap<>();
        List<JsonNode> segmentRows = new ArrayList<>();
        for (JsonNode row : Json.items(s.given().get("data"))) {
            Place p = (Place) ScenarioData.place(Json.text(row.get("store")), s.program(), files);
            places.put(Json.text(row.get("store")), p);
            if (p instanceof Segments) {
                segmentRows.add(row);
                continue;
            }
            if (row.path("absent").asBoolean(false)) {
                if (before != null && p instanceof KeyedTable t && Json.value(row.get("key")) != null) {
                    ScenarioData.remove(t, Json.value(row.get("key")));
                }
                continue;
            }
            Map<String, JsonNode> fields = Json.fields(row.get("fields"));
            switch (p) {
                case KeyedTable t -> tableRows.computeIfAbsent(t, x -> new ArrayList<>()).add(ScenarioData.record(t.layout(), t.store(), Json.text(row.get("key")), fields,
                        before != null ? ScenarioData.stored(t, Json.text(row.get("key"))) : Optional.empty()));
                case SeqFile f -> {
                    List<byte[]> rows = fileRows.computeIfAbsent(f.dd(), x -> new ArrayList<>());
                    if (row.has("records")) {
                        Json.items(row.get("records")).forEach(r -> rows.add(ScenarioData.record(f.layout(), f.store(), null, Json.fields(r))));
                    }
                    if (!fields.isEmpty() || !row.has("records")) {
                        rows.add(ScenarioData.record(f.layout(), f.store(), null, fields));
                    }
                }
                case SqlTable q -> {
                    if (before != null) {
                        ScenarioData.upsert(q, ScenarioData.withKey(q, row.get("key"), fields));
                    } else {
                        ScenarioData.insert(q, ScenarioData.withKey(q, row.get("key"), fields));
                    }
                }
                case Segments g -> throw new IllegalStateException("set up below");
            }
        }
        if (before == null) {
            tableRows.forEach(ScenarioData::load);
        } else {
            tableRows.forEach(ScenarioData::replace);
        }
        ScenarioSegments.setUp(s, segmentRows, before != null);
        Clock clock = clock(Json.text(s.given().get("clock")));
        List<String> log = new ArrayList<>();
        Platform platform = new ScenarioPlatform();
        ScriptedResponses responses = new ScriptedResponses(Json.items(s.given().get("responses")));
        Object program = programs.apply(s);
        // every table as the program finds it: a table that changes and is not stated in then.data_changes is a
        // difference (finding of the adversarial review, issue #207)
        Map<String, String> tablesBefore = Database.digests();
        Map<String, Dataset> datasets = new LinkedHashMap<>();
        if (s.batch()) {
            for (ReferenceCase.DdFile f : files.orElseThrow()) {
                Optional<org.carddemo.loader.TableMap.Table> t = ReferenceHarness.tableOf(f);
                if (t.isPresent()) {
                    datasets.put(f.dd(), Dataset.table(f.dd(), t.get().qualifiedName(), true));
                } else {
                    Path p = work.resolve(f.dd());
                    try {
                        java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
                        if (before != null && Files.exists(p)) {
                            b.writeBytes(Files.readAllBytes(p));
                        }
                        fileRows.getOrDefault(f.dd(), List.of()).forEach(b::writeBytes);
                        Files.write(p, b.toByteArray());
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                    datasets.put(f.dd(), Dataset.file(f.dd(), p));
                }
            }
            // when.parm is the PARM of the step, when.sysin its in-stream SYSIN, one card per line (PUR2)
            JobStep step = new JobStep(s.program(), Optional.ofNullable(Json.text(s.when().get("parm"))), clock,
                    new BufferedReader(new StringReader(Optional.ofNullable(Json.text(s.when().get("sysin"))).orElse(""))),
                    datasets, log::add, platform, Database.dataSource(), responses);
            try {
                return new Outcome(((BatchProgram) program).run(step), null, log, null, datasets, places, responses.unused(), work, responses.calls(), tablesBefore);
            } catch (Abend a) {
                return new Outcome(null, a, log, null, datasets, places, responses.unused(), work, responses.calls(), tablesBefore);
            }
        }
        JsonNode w = s.when();
        Map<String, String> commarea = new LinkedHashMap<>();
        Optional<Reply> previous = Optional.ofNullable(before).map(Outcome::reply);
        previous.ifPresent(r -> commarea.putAll(r.commarea()));
        commarea.putAll(commareaFields(s.given().get("commarea")));
        Task.Stimulus stimulus;
        if (w.has("aid")) {
            String map = Optional.ofNullable(Json.text(w.get("map"))).orElse(Json.text(s.given().path("screen").get("map")));
            stimulus = new Task.KeyPressed(Aid.valueOf(w.get("aid").asString()), Optional.ofNullable(map), terminal(s, map, previous, setup));
        } else if (w.has("message")) {
            stimulus = new Task.MessageArrived(Json.text(w.get("message").get("queue")), Json.text(w.get("message").get("body")),
                    descriptor(w.get("message")));
        } else {
            commarea.putAll(commareaFields(w.path("link").get("commarea")));
            stimulus = new Task.Called();
        }
        boolean firstEntry = previous.map(r -> r.commarea().isEmpty()).orElse(true)
                && (s.given().path("commarea").isNull() || s.given().path("commarea").isMissingNode());
        // working storage a called program kept (PC4): the instance of the scenario it follows keeps it; given.state sets fields
        Map<String, String> state = setup == Setup.WITHOUT_STATE ? Map.of() : strings(s.given().get("state"));
        String transid = Optional.ofNullable(Json.text(w.get("transid"))).or(() -> MethodData.transactionOf(s.program())).orElse(s.program());
        // EIBCALEN = 0: nothing given, nothing left by an earlier task, and a link that carries no commarea (found by the agent of #17)
        boolean linkCarriesNone = w.path("link").path("commarea").isNull() || w.path("link").path("commarea").isMissingNode();
        // no region runs the task here: its files are always open (S5), and its unit of work is a real one over the
        // database of the scenario, so that a SYNCPOINT ROLLBACK and an abend undo what S13 says they undo (M62)
        TaskUnitOfWork unitOfWork = TaskUnitOfWork.over(Database.dataSource());
        Task task = new Task(transid, firstEntry && (!w.has("link") || linkCarriesNone) ? Optional.empty() : Optional.of(commarea), stimulus, clock, Database.dataSource(),
                FileBarrier.ALWAYS_OPEN, unitOfWork, responses, state);
        try {
            Reply reply = ((OnlineProgram) program).handle(task);
            unitOfWork.end();
            return new Outcome(null, null, log, reply, datasets, places, responses.unused(), work, responses.calls(), tablesBefore);
        } catch (Abend a) {
            unitOfWork.abandon();
            // what the task sent before it abended is compared as its reply (PC8)
            return new Outcome(null, a, log, a.before().orElse(null), datasets, places, responses.unused(), work, responses.calls(), tablesBefore);
        } finally {
            unitOfWork.abandon();       // anything else the program threw: nothing of the task stays
        }
    }

    /**
     * What the terminal sends with the key (PC2, PC3, after the council): the screen the scenario it follows left, built
     * by applying its sends in order (a SEND with ERASE or MAPONLY clears the screen, a field left at LOW-VALUES keeps
     * what the screen shows), reduced to the fields that are sent back (input fields, and protected fields the map marks
     * FSET); then what {@code given.screen} says the terminal holds; then the fields typed. Tags set at run time are not
     * modelled: every input field the terminal holds is received.
     */
    static Map<String, String> terminal(Scenario s, String map, Optional<Reply> previous, Setup setup) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (map != null && previous.isPresent()) {
            Map<String, MethodData.MapField> inventory = MethodData.map(map);
            Map<String, String> screen = new LinkedHashMap<>();
            for (Reply.Send send : previous.get().sends()) {
                if (send instanceof Reply.Text) {
                    screen.clear();
                } else if (send instanceof Reply.Screen sc) {
                    if (!map.equals(sc.map()) || sc.options().contains("ERASE") || sc.options().contains("MAPONLY")) {
                        screen.clear();
                    }
                    if (map.equals(sc.map())) {
                        sc.fields().forEach((k, v) -> {
                            if (v != null && !v.chars().allMatch(c -> c == 0)) {
                                screen.put(k, v);
                            }
                        });
                    }
                }
            }
            screen.forEach((k, v) -> {
                MethodData.MapField mf = inventory.get(k);
                if (mf != null && (mf.input() || mf.fset())) {
                    fields.put(k, v);
                }
            });
        }
        if (setup != Setup.WITHOUT_SCREEN) {
            fields.putAll(strings(s.given().path("screen").get("fields")));
        }
        fields.putAll(strings(s.when().get("fields")));
        return fields;
    }

    /**
     * The forced responses of a scenario ({@code given.responses}, PC1): an entry answers the n-th execution of its
     * command on its resource (command and resource compared without regard to case and trailing blanks; an entry with
     * no resource matches any). An entry the program never reached is reported: the scenario's condition was not
     * created, so its outcome cannot be judged.
     */
    static final class ScriptedResponses implements Responses {
        private final List<JsonNode> entries;
        private final boolean[] used;
        private final Map<String, Integer> count = new LinkedHashMap<>();
        private final List<Call> calls = new ArrayList<>();

        ScriptedResponses(List<JsonNode> entries) {
            this.entries = entries;
            this.used = new boolean[entries.size()];
        }

        private static String norm(String x) {
            return x == null ? null : x.strip().toUpperCase(java.util.Locale.ROOT);
        }

        @Override
        public Optional<Forced> at(String command, String resource) {
            String c = norm(command);
            String r = norm(resource);
            calls.add(new Call(c, r));
            int n = count.merge(c + " " + r, 1, Integer::sum);
            for (int i = 0; i < entries.size(); i++) {
                JsonNode e = entries.get(i);
                String er = norm(Json.text(e.get("resource")));
                if (!used[i] && c.equals(norm(Json.text(e.get("command")))) && (er == null || er.equals(r))
                        && n == e.path("occurrence").asInt(1)) {
                    used[i] = true;
                    return Optional.of(new Forced(Json.text(e.get("response")), strings(e.get("detail"))));
                }
            }
            return Optional.empty();
        }

        /** Every command announced, in order. */
        List<Call> calls() {
            return List.copyOf(calls);
        }

        List<String> unused() {
            List<String> out = new ArrayList<>();
            for (int i = 0; i < entries.size(); i++) {
                if (!used[i]) {
                    JsonNode e = entries.get(i);
                    out.add("given.responses: the program never issued " + Json.text(e.get("command"))
                            + Optional.ofNullable(Json.text(e.get("resource"))).map(x -> " " + x).orElse("")
                            + " (occurrence " + e.path("occurrence").asInt(1) + "), so the forced response " + Json.text(e.get("response")) + " was not used");
                }
            }
            return out;
        }
    }

    /** The platform of a scenario: no stub lines (they belong to the reference runs); an abend is an abend. */
    static final class ScenarioPlatform implements Platform {
        @Override
        public Abend abend(int code, int timing) {
            throw new Abend(Integer.toString(code), timing);
        }

        @Override
        public void waitCentiseconds(long centiseconds) {
        }
    }

    private static final Pattern CLOCK = Pattern.compile("(\\d{4})[-/](\\d{2})[-/](\\d{2})(?:[ T-](\\d{2})[:.](\\d{2})(?:[:.](\\d{2})(?:[.,](\\d{1,9}))?)?)?");

    static Clock clock(String text) {
        if (text == null) {
            return Clock.systemUTC();
        }
        Matcher m = CLOCK.matcher(text.strip());
        if (!m.lookingAt()) {
            throw new SetUpException("clock " + text + " is not a date and time");
        }
        int nanos = m.group(7) == null ? 0 : Integer.parseInt((m.group(7) + "000000000").substring(0, 9));
        LocalDateTime t = LocalDateTime.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)),
                m.group(4) == null ? 0 : Integer.parseInt(m.group(4)), m.group(5) == null ? 0 : Integer.parseInt(m.group(5)),
                m.group(6) == null ? 0 : Integer.parseInt(m.group(6)), nanos);
        return Clock.fixed(t.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    static Map<String, String> strings(JsonNode object) {
        Map<String, String> out = new LinkedHashMap<>();
        Json.fields(object).forEach((k, v) -> out.put(k, v.isNull() ? null : v.isValueNode() ? v.asString() : v.toString()));
        return out;
    }

    /**
     * A commarea by field as the program receives or replies it (decision PS1R1): {@link #strings}, where a field given as
     * {@code {"hex": ...}} (the bytes of a field that holds no text: a key of the hierarchical database, PIC X(08),
     * {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:112}) is held as one character of cp037 per byte,
     * as a binary PIC X field is held in a commarea map ({@link org.carddemo.sharedcore.online.Commarea}): LOW-VALUES are
     * U+0000 and spaces U+0020, as in any other field, and the text encodes back to the same bytes. Used for
     * {@code given.commarea}, {@code when.link.commarea} and {@code then.commarea}.
     */
    static Map<String, String> commareaFields(JsonNode object) {
        Map<String, String> out = new LinkedHashMap<>();
        Json.fields(object).forEach((k, v) -> out.put(k, hexBytes(v).orElseGet(() -> v.isNull() ? null : v.isValueNode() ? v.asString() : v.toString())));
        return out;
    }

    /** The text of {@code {"hex": "..."}} (an even number of hexadecimal digits and no other key): one cp037 character per byte. */
    static Optional<String> hexBytes(JsonNode v) {
        if (v == null || !v.isObject() || v.size() != 1 || !v.path("hex").isString() || !v.get("hex").asString().matches("([0-9A-Fa-f]{2})*")) {
            return Optional.empty();
        }
        return Optional.of(CodePage.CP037.decode(HexFormat.of().parseHex(v.get("hex").asString())));
    }

    // ---------------------------------------------------------------- comparison

    static List<String> compare(Scenario s, Outcome o) {
        List<String> d = new ArrayList<>(o.unusedResponses());
        JsonNode t = s.then();
        compareEnd(t.get("exit"), o, d);
        if (o.reply() != null || !s.batch()) {
            compareScreen(t, o, d);
            compareTransfer(t, o, d);
            compareCommarea(s, t, o, d);
        }
        compareMessages(s, t, o, d);
        compareOutputContains(s, t, o, d);
        compareDataChanges(s, t, o, d);
        return d;
    }

    /** exit: a number is the RETURN-CODE; GOBACK (with or without a RETURN-CODE) a normal end; ABEND, CEE3ABD, abend: an abend. */
    private static void compareEnd(JsonNode exit, Outcome o, List<String> d) {
        if (exit == null || exit.isNull()) {
            if (o.abend() != null) {
                d.add("the program abended (" + o.abend().getMessage() + "); the scenario states no abend");
            }
            return;
        }
        String text = exit.toString().toUpperCase();
        boolean abendExpected = text.contains("ABEND") || text.contains("CEE3ABD");
        if (abendExpected) {
            if (o.abend() == null) {
                d.add("exit: the scenario expects an abend, the program ended normally");
            } else {
                String code = abendCode(exit);
                if (code != null && !code.equals(o.abend().code())) {
                    d.add("exit: abend " + code + " expected, got " + o.abend().code());
                }
            }
            return;
        }
        if (o.abend() != null) {
            d.add("the program abended (" + o.abend().getMessage() + "); the scenario expects " + exit);
            return;
        }
        Integer rc = exit.isInt() ? Integer.valueOf(exit.asInt()) : exit.has("RETURN-CODE") ? Integer.valueOf(exit.get("RETURN-CODE").asInt())
                : exit.has("return_code") ? Integer.valueOf(exit.get("return_code").asInt()) : null;
        Integer got = o.exit() != null ? o.exit() : o.reply() != null ? Integer.valueOf(o.reply().returnCode()) : null;
        if (rc != null && !rc.equals(got)) {
            d.add("exit: RETURN-CODE " + rc + " expected, got " + got);
        }
    }

    /** The abend code a scenario states: under {@code abend}, {@code code} or {@code ABCODE} (the option of EXEC CICS ABEND). */
    static String abendCode(JsonNode exit) {
        for (String k : List.of("abend", "code", "ABCODE")) {
            if (exit != null && exit.path(k).isValueNode()) {
                return exit.get(k).asString();
            }
        }
        return null;
    }

    private static void compareScreen(JsonNode t, Outcome o, List<String> d) {
        if (!t.has("screen")) {
            return;
        }
        JsonNode sc = t.get("screen");
        // send_count: how many SENDs the task made, maps and texts; sends and earlier_sends: what each held (HO1)
        if (sc.path("send_count").isInt() && sc.get("send_count").asInt() != sends(o).size()) {
            d.add("screen send_count: " + sc.get("send_count").asInt() + " sends expected, " + sends(o).size() + " made");
        }
        // prefix_only: the sends listed are the first ones, the task may make more, which the scenario does not state (BPR4)
        Integer listed = listedSendCount(sc);
        boolean prefix = sc.path("prefix_only").asBoolean(false);
        if (listed != null && !sc.path("send_count").isInt() && (prefix ? sends(o).size() < listed : listed != sends(o).size())) {
            d.add("screen sends: " + (prefix ? "at least " : "") + listed + " sends expected (the sends the scenario lists), " + sends(o).size() + " made");
        }
        listedSends(sc).forEach(n -> compareNthSend(n, o, d));
        Optional<Reply.Screen> got = o.reply() == null ? Optional.empty() : o.reply().lastScreen();
        if (sc.isNull()) {
            got.ifPresent(g -> d.add("screen: no map expected, map " + g.map() + " sent"));
            return;
        }
        if (got.isEmpty()) {
            d.add("screen: map " + Json.text(sc.get("map")) + " expected, no map sent");
            return;
        }
        Reply.Screen g = got.get();
        String map = Json.text(sc.get("map"));
        if (map != null && !map.equals(g.map())) {
            d.add("screen: map " + map + " expected, " + g.map() + " sent");
            return;
        }
        String mapset = Json.text(sc.get("mapset"));
        if (mapset != null && !mapset.equals(g.mapset())) {
            d.add("screen: mapset " + mapset + " expected, " + g.mapset() + " sent");
        }
        Map<String, MethodData.MapField> fields = MethodData.map(g.map());
        boolean erased = g.options().contains("ERASE") || g.options().contains("MAPONLY");
        for (Map.Entry<String, JsonNode> f : Json.fields(sc.get("fields")).entrySet()) {
            MethodData.MapField mf = fields.get(f.getKey());
            int len = mf == null ? f.getValue().asString().length() : mf.length();
            String want = shown(f.getValue().asString(), mf, erased, len);
            String shown = shown(g.fields().get(f.getKey()), mf, erased, len);
            if (!want.equals(shown)) {
                d.add("screen field " + f.getKey() + ": expected \"" + want + "\", shown \"" + shown + "\"");
            }
        }
        for (Map.Entry<String, JsonNode> f : Json.fields(sc.get("map_data")).entrySet()) {
            String sent = g.fields().get(f.getKey());
            if (!f.getValue().asString().equals(sent)) {
                d.add("map data " + f.getKey() + ": expected \"" + f.getValue().asString() + "\", the program set \"" + sent + "\"");
            }
        }
        String cursor = Json.text(sc.get("cursor"));
        if (cursor != null && !Optional.of(cursor).equals(g.cursor())) {
            d.add("screen cursor: expected on " + cursor + ", got " + g.cursor().orElse("(none)"));
        }
        for (String opt : List.of("erase", "alarm", "freekb")) {
            if (sc.has(opt) && sc.get(opt).isBoolean() && sc.get(opt).asBoolean() != g.options().contains(opt.toUpperCase())) {
                d.add("screen option " + opt.toUpperCase() + ": expected " + sc.get(opt).asBoolean() + ", options sent " + g.options());
            }
        }
        // free_keyboard: the other spelling of freekb (HO1)
        if (!sc.has("freekb") && sc.path("free_keyboard").isBoolean() && sc.get("free_keyboard").asBoolean() != g.options().contains("FREEKB")) {
            d.add("screen option FREEKB (free_keyboard): expected " + sc.get("free_keyboard").asBoolean() + ", options sent " + g.options());
        }
    }

    /**
     * The SENDs a screen lists, by ordinal: {@code sends}, every SEND of the task, the map of {@code then.screen} the
     * last; {@code earlier_sends}, the SENDs before that map. Only the fields of each are compared (as the terminal shows
     * them); a list with an item that repeats ({@code count}) does not say which SEND is which, and is not compared (HO1).
     */
    static List<NthSend> listedSends(JsonNode sc) {
        List<NthSend> out = new ArrayList<>();
        for (String k : List.of("sends", "earlier_sends")) {
            List<JsonNode> items = Json.items(sc == null ? null : sc.get(k));
            if (items.stream().anyMatch(i -> !i.isObject() || i.has("count"))) {
                continue;
            }
            for (int i = 0; i < items.size(); i++) {
                Map<String, String> f = strings(items.get(i).get("fields"));
                if (!f.isEmpty()) {
                    out.add(new NthSend(i + 1, f));
                }
            }
        }
        return out;
    }

    /** How many SENDs the lists of a screen imply: the length of {@code sends}, or of {@code earlier_sends} and one. */
    static Integer listedSendCount(JsonNode sc) {
        for (String k : List.of("sends", "earlier_sends")) {
            List<JsonNode> items = Json.items(sc == null ? null : sc.get(k));
            if (sc != null && sc.path(k).isArray() && items.stream().allMatch(i -> i.isObject() && !i.has("count"))) {
                return items.size() + (k.equals("sends") ? 0 : 1);
            }
        }
        return null;
    }

    /** Every SEND of the task, maps and texts, in order. */
    static List<Reply.Send> sends(Outcome o) {
        return o.reply() == null ? List.of() : o.reply().sends();
    }

    /**
     * What a terminal shows for a value of a map field: a field not sent (absent, or all U+0000) shows the map's initial
     * text when the SEND erased the screen, otherwise nothing; U+0000 characters inside a value show as blanks (P9).
     * Applied to the scenario's value and to the program's alike.
     */
    static String shown(String value, MethodData.MapField mf, boolean erased, int len) {
        if (value == null || value.chars().allMatch(c -> c == 0)) {
            return Records.pad(erased && mf != null && mf.initial() != null ? mf.initial() : "", len);
        }
        return Records.pad(value.replace('\u0000', ' '), len);
    }

    private static void compareTransfer(JsonNode t, Outcome o, List<String> d) {
        if (!t.has("transfer")) {
            return;
        }
        JsonNode tr = t.get("transfer");
        Optional<Reply.Transfer> got = o.reply() == null ? Optional.empty() : o.reply().transfer();
        if (tr.isNull()) {
            got.ifPresent(g -> d.add("transfer: none expected, got " + g));
            return;
        }
        if (got.isEmpty()) {
            d.add("transfer: " + tr + " expected, none");
            return;
        }
        Reply.Transfer g = got.get();
        String kind = Json.text(tr.get("kind"));
        if (kind != null && !kind.equals(g.kind().name())) {
            d.add("transfer: " + kind + " expected, got " + g.kind());
        }
        String prog = Json.text(tr.get("program"));
        if (prog != null && !Optional.of(prog).equals(g.program())) {
            d.add("transfer: to program " + prog + " expected, got " + g.program().orElse("(none)"));
        }
        String transid = Optional.ofNullable(Json.text(tr.get("transid"))).orElse(Json.text(tr.get("transaction")));
        if (transid != null && !Optional.of(transid).equals(g.transactionId())) {
            d.add("transfer: transaction " + transid + " expected, got " + g.transactionId().orElse("(none)"));
        }
    }

    /**
     * Whether a commarea field holds what the scenario expects. One equivalence, and only one (M57): where the scenario
     * expects spaces in a field it did not give, LOW-VALUES are accepted too. The scenarios were written reading the
     * source, and state "spaces" for a field nobody set; what such a field holds is what the caller passed, which the
     * scenario does not say. A field the scenario gives, or any other expected value, is compared as it is.
     */
    static boolean sameCommareaValue(String want, String got, boolean given) {
        if (want.equals(got)) {
            return true;
        }
        return !given && got != null && !want.isEmpty() && want.isBlank() && want.length() == got.length()
                && got.chars().allMatch(c -> c == 0);
    }

    private static void compareCommarea(Scenario s, JsonNode t, Outcome o, List<String> d) {
        java.util.Set<String> given = new java.util.HashSet<>(strings(s.given().get("commarea")).keySet());
        given.addAll(strings(s.when().path("link").get("commarea")).keySet());
        Map<String, String> got = o.reply() == null ? Map.of() : o.reply().commarea();
        for (Map.Entry<String, JsonNode> f : Json.fields(t.get("commarea")).entrySet()) {
            // a value, or the bytes of the field ({"hex"}, PS1R1); a list or any other object is not compared
            Optional<String> bytes = hexBytes(f.getValue());
            if (f.getValue().isNull() || (!f.getValue().isValueNode() && bytes.isEmpty())) {
                continue;
            }
            String want = bytes.orElseGet(() -> f.getValue().asString());
            Optional<Records.Field> field = Records.anyField(f.getKey());
            if (field.isPresent() && !field.get().numeric()) {
                want = Records.pad(want, field.get().length());
            }
            String g = got.get(f.getKey());
            if (!sameCommareaValue(want, g, given.contains(f.getKey()))) {
                d.add("commarea " + f.getKey() + ": expected \"" + want + "\", got " + (g == null ? "(not passed)" : "\"" + g + "\""));
            }
        }
    }

    /** What an item of {@code then.messages} states, in the forms the harness compares (P9, PC9, HO2 to HO4). */
    sealed interface Said permits JobLine, Put, Sent {
    }

    /** A line of the job log of a batch program, compared whole. */
    record JobLine(String text) implements Said {
    }

    /**
     * A message put on a queue (a record written to a transient data queue is one too). Each part is compared only when
     * the item states it: {@code queue}; {@code body}, the whole text; {@code prefix}, what the text starts with;
     * {@code length}, the length of the text (PC9, HO3).
     */
    record Put(String queue, String body, String prefix, Integer length) implements Said {

        Put(String queue, String body) {
            this(queue, body, null, null);
        }

        boolean matches(Reply.Message g) {
            return (queue == null || queue.equals(g.queue())) && (body == null || body.equals(g.body()))
                    && (prefix == null || g.body() != null && g.body().startsWith(prefix))
                    && (length == null || g.body() != null && g.body().length() == length);
        }

        /** The text a stand-in puts for it: the body, or the prefix padded to the length. */
        String text() {
            return body != null ? body : Records.pad(prefix == null ? "" : prefix, length != null ? length : prefix == null ? 0 : prefix.length());
        }
    }

    /** Text sent to the terminal without a map: SEND TEXT, or SEND FROM an area. */
    record Sent(String text) implements Said {
    }

    /** What an item of {@code then.output_contains} states, in the forms the harness compares (P9, HO1). */
    sealed interface Output permits InLine, Line, SendCount, NthSend, Announced {
    }

    /** A text some line of the job log contains (a string, batch). */
    record InLine(String text) implements Output {
    }

    /** A whole line of the job log: {@code {"text", "length"}}, the text padded or cut to the length (batch). */
    record Line(String text) implements Output {
    }

    /** How many SENDs the task made, maps and texts: {@code {"command": "SEND", "count"}}. */
    record SendCount(int count) implements Output {
    }

    /** Fields of the n-th SEND, a map, as the terminal shows them: {@code {"command": "SEND", "ordinal", "fields"}}. */
    record NthSend(int ordinal, Map<String, String> fields) implements Output {
    }

    /**
     * How many times the program announced a command to the hook ({@link Responses}), on a resource when the item names
     * a {@code store}: {@code {"command", "store", "count"}}; without a count, at least once.
     */
    record Announced(String command, String resource, Integer count) implements Output {
    }

    /**
     * How the harness reads one item: what it compares, and the parts it does not compare, each with its reason
     * (decision P9: the harness runs only what the format names and says what it does not). A part is {@code .KEY: why}
     * for one key of the item, or {@code : why} for the whole item.
     */
    record Reading<T>(List<T> stated, List<String> notCompared) {

        static <T> Reading<T> none(String why) {
            return new Reading<>(List.of(), List.of(": " + why));
        }
    }

    /** The keys of an item the harness does not read, as parts not compared, with the reason. */
    private static List<String> unread(JsonNode item, String why, String... read) {
        Set<String> r = Set.of(read);
        return Json.fields(item).keySet().stream().filter(k -> !r.contains(k)).sorted().map(k -> "." + k + ": " + why).toList();
    }

    private static List<String> plus(List<String> a, List<String> b) {
        List<String> out = new ArrayList<>(a);
        out.addAll(b);
        return out;
    }

    static final String NOT_DEFINED = "a form the format of the scenarios does not define";
    static final String CALL = "a record of a call the program makes: not observable today (the hook sees a DL/I call only if the program"
            + " announces it; the shared data access that will announce every DL/I call is issue #128)";

    /** The keys of a message put that the harness reads: the queue, the body, the identity (M64), and the outcome of the call (CD1). */
    private static final String[] PUT_KEYS = {"queue", "body", "kind", "api", "descriptor", "descriptor_at_call", "MQMD-MSGID",
        "MQMD-CORRELID", "MQMD-REPLYTOQ", "accepted", "delivered", "result", "MQ-CONDITION-CODE"};

    /** {@link #reading} without the parts not compared. */
    static List<Said> said(Scenario s, JsonNode m) {
        return reading(s, m).stated();
    }

    /**
     * An item of {@code then.messages}: a string is a job log line (batch) or a message put (online); an item that
     * records a failed call states that nothing was put (CD1); an item that records a call (DL/I and the like) is not
     * observable; an item whose {@code kind} is a SEND and that names no queue is sent to the terminal, its {@code text}
     * or {@code body}, or the {@code fields} of the area it was sent from laid out by their copybook (HO4); an item with
     * {@code body} is a message put, the body compared when it is text or the description of one text padded to a
     * length (HO2); an item with {@code body_prefix}, {@code records}, or a queue and a length is a message put (HO3);
     * an item with {@code text} is a job log line (batch) or text sent (online), padded to its {@code length} if stated.
     */
    static Reading<Said> reading(Scenario s, JsonNode m) {
        if (failedCall(m)) {
            return new Reading<>(List.of(), List.of());
        }
        if (m.isString()) {
            return new Reading<>(List.of(s.batch() ? new JobLine(m.asString()) : new Put(null, m.asString())), List.of());
        }
        if (!m.isObject()) {
            return Reading.none(NOT_DEFINED + " (" + m + ")");
        }
        Integer len = m.path("length").isInt() ? Integer.valueOf(m.get("length").asInt()) : null;
        if (m.has("call") || m.has("calls") || m.has("PCB") || m.has("segment") || (m.has("operation") && !m.has("queue"))) {
            return Reading.none(CALL);
        }
        boolean send = Optional.ofNullable(Json.text(m.get("kind"))).map(k -> k.toUpperCase().contains("SEND")).orElse(false)
                && !m.has("queue") && !m.has("api");
        if (send && !s.batch()) {
            if (m.has("map")) {
                return Reading.none("a SEND MAP listed as a message (the map sent last is compared under then.screen)");
            }
            JsonNode x = m.path("text").isString() ? m.get("text") : m.get("body");
            String text = x != null && x.isString() ? x.asString() : m.path("fields").isObject() ? laidOut(m.get("fields"), len) : null;
            if (text == null) {
                return Reading.none(m.has("fields") ? "the fields of a SEND FROM that no copybook lays out whole in that length" : "a SEND that states no text");
            }
            return new Reading<>(List.of(new Sent(len == null ? text : Records.pad(text, len))),
                    unread(m, "an option of the SEND, not compared", "kind", "text", "body", "fields", "length"));
        }
        String queue = Json.text(m.get("queue"));
        if (m.has("body")) {
            JsonNode b = m.get("body");
            String text = b.isString() ? b.asString() : padded(b);
            List<String> rest = plus(unread(m, "a detail of the call, not compared", PUT_KEYS), otherDescriptorFields(m));
            if (text == null) {
                return new Reading<>(List.of(new Put(queue, null)), plus(List.of(".body: " + NOT_DEFINED + " (a description of the text: "
                        + Json.fields(b).keySet() + "); its queue and its place among the messages are compared"), rest));
            }
            return new Reading<>(List.of(new Put(queue, text)), rest);
        }
        if (queue != null && m.has("records")) {
            List<Said> puts = new ArrayList<>();
            for (JsonNode r : Json.items(m.get("records"))) {
                puts.add(new Put(queue, len == null ? r.asString() : Records.pad(r.asString(), len)));
            }
            return new Reading<>(puts, unread(m, "a detail of the write, not compared", "queue", "records", "length", "operation"));
        }
        if (m.has("body_prefix") || (queue != null && (len != null || m.has("fields")))) {
            return new Reading<>(List.of(new Put(queue, null, Json.text(m.get("body_prefix")), len)),
                    plus(unread(m, "not compared (the record is compared by its queue, length and prefix only)", PUT_KEYS).stream()
                            .filter(x -> !x.startsWith(".body_prefix:") && !x.startsWith(".length:")).toList(), otherDescriptorFields(m)));
        }
        if (m.path("text").isString()) {
            if (m.has("repeat")) {
                return Reading.none("a line repeated (" + m.get("repeat") + "): " + NOT_DEFINED);
            }
            String text = len == null ? m.get("text").asString() : Records.pad(m.get("text").asString(), len);
            return new Reading<>(List.of(s.batch() ? new JobLine(text) : new Sent(text)), unread(m, NOT_DEFINED, "text", "length"));
        }
        return Reading.none(NOT_DEFINED + " (" + Json.fields(m).keySet() + ")");
    }

    /**
     * A body described as one text padded with spaces to a length: {@code {"text" or "prefix", "length"}}, with
     * {@code text_length}, {@code trailing_spaces} or {@code right_padding_spaces} when they agree with it (HO2). Null
     * for any other description.
     */
    static String padded(JsonNode b) {
        JsonNode t = b.has("text") ? b.get("text") : b.get("prefix");
        if (t == null || !t.isString() || !b.path("length").isInt()
                || !Set.of("text", "prefix", "length", "text_length", "trailing_spaces", "right_padding_spaces").containsAll(Json.fields(b).keySet())) {
            return null;
        }
        int length = b.get("length").asInt();
        String text = t.asString();
        JsonNode spaces = b.has("trailing_spaces") ? b.get("trailing_spaces") : b.get("right_padding_spaces");
        if (text.length() > length || (b.has("text_length") && b.get("text_length").asInt(-1) != text.length())
                || (spaces != null && spaces.asInt(-1) != length - text.length())) {
            return null;
        }
        return Records.pad(text, length);
    }

    /**
     * The text of an area sent with SEND FROM, from its fields: each a character field of a copybook, together covering
     * the length stated byte for byte (as {@code ABEND-DATA} of CSMSG02Y: ABEND-CODE, ABEND-CULPRIT, ABEND-REASON,
     * ABEND-MSG, 134 bytes). Null when the fields do not lay out the whole area (HO4).
     */
    static String laidOut(JsonNode fields, Integer length) {
        if (length == null) {
            return null;
        }
        char[] area = new char[length];
        boolean[] covered = new boolean[length];
        for (Map.Entry<String, JsonNode> f : Json.fields(fields).entrySet()) {
            Optional<Records.Field> fd = Records.anyField(f.getKey());
            if (fd.isEmpty() || fd.get().numeric() || !f.getValue().isString() || fd.get().offset() + fd.get().length() > length) {
                return null;
            }
            String v = Records.pad(f.getValue().asString(), fd.get().length());
            for (int i = 0; i < v.length(); i++) {
                if (covered[fd.get().offset() + i]) {
                    return null;
                }
                covered[fd.get().offset() + i] = true;
                area[fd.get().offset() + i] = v.charAt(i);
            }
        }
        for (boolean c : covered) {
            if (!c) {
                return null;
            }
        }
        return new String(area);
    }

    /** The fields of a descriptor other than its identity: stated as names of constants, not compared (M64). */
    private static List<String> otherDescriptorFields(JsonNode m) {
        List<String> out = new ArrayList<>();
        for (String k : List.of("descriptor", "descriptor_at_call")) {
            Json.fields(m.get(k)).keySet().stream().filter(f -> !IDENTITY.contains(f)).sorted()
                    .forEach(f -> out.add("." + k + "." + f + ": a field of the descriptor other than its identity, not compared (M64)"));
        }
        return out;
    }

    /**
     * An item that records a call that failed, in one of the three spellings the scenarios use: a condition code other
     * than 0 ({@code result.MQ-CONDITION-CODE} or {@code MQ-CONDITION-CODE}), {@code accepted: false},
     * {@code delivered: false}. The program issued the call and nothing was put: such an item is not a message
     * (decision CD1, found by the agent of CODATE01; {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:420-440}).
     */
    static boolean failedCall(JsonNode m) {
        if (m == null || !m.isObject()) {
            return false;
        }
        for (JsonNode code : new JsonNode[] {m.path("result").path("MQ-CONDITION-CODE"), m.path("MQ-CONDITION-CODE")}) {
            if (code.isNumber() ? code.asInt() != 0 : code.isString() && !code.asString().strip().matches("0*")) {
                return true;
            }
        }
        return (m.path("accepted").isBoolean() && !m.get("accepted").asBoolean())
                || (m.path("delivered").isBoolean() && !m.get("delivered").asBoolean());
    }

    /** messages: lines of the job log, messages put on queues, text sent to the terminal (see {@link #reading}). */
    private static void compareMessages(Scenario s, JsonNode t, Outcome o, List<String> d) {
        List<String> lines = new ArrayList<>();
        List<Put> puts = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (JsonNode m : Json.items(t.get("messages"))) {
            for (Said x : said(s, m)) {
                switch (x) {
                    case JobLine l -> lines.add(l.text());
                    case Put p -> puts.add(p);
                    case Sent st -> texts.add(st.text());
                }
            }
        }
        // text sent to the terminal: in this order, other sends may come between (as job log lines, P9)
        List<String> gotTexts = sends(o).stream().filter(Reply.Text.class::isInstance).map(x -> ((Reply.Text) x).text()).toList();
        int next = 0;
        for (String x : texts) {
            int found = gotTexts.subList(next, gotTexts.size()).indexOf(x);
            if (found < 0) {
                d.add("text sent: expected \"" + x + "\"" + (next > 0 ? " after text " + next : "") + ", got " + gotTexts);
                break;
            }
            next += found + 1;
        }
        // lines of the job log a batch scenario states: in this order, other lines may come between (P9)
        int at = 0;
        for (String l : lines) {
            int found = o.log().subList(at, o.log().size()).indexOf(l);
            if (found < 0) {
                d.add("job log: line \"" + l + "\" expected" + (at > 0 ? " after line " + at : "") + ", not found (log of " + o.log().size() + " lines)");
                break;
            }
            at += found + 1;
        }
        List<Reply.Message> put = o.reply() == null ? List.of() : o.reply().messages();
        if (!puts.isEmpty()) {
            boolean same = put.size() == puts.size();
            for (int i = 0; same && i < put.size(); i++) {
                same = puts.get(i).matches(put.get(i));
            }
            if (!same) {
                d.add("messages put: expected " + puts + ", got " + put);
            }
        }
        // the identity a scenario states for a message put (M64): some message put on that queue must carry it
        for (JsonNode m : Json.items(t.get("messages"))) {
            // only for an item compared as a message put: the others state too little to be matched
            Map<String, String> want = said(s, m).stream().anyMatch(Put.class::isInstance) ? descriptor(m) : Map.of();
            String queue = m.isObject() ? Json.text(m.get("queue")) : null;
            if (!want.isEmpty() && put.stream().filter(g -> queue == null || queue.equals(g.queue())).noneMatch(g -> carries(g.descriptor(), want))) {
                d.add("message put" + (queue == null ? "" : " on " + queue) + ": descriptor " + want + " expected, got "
                        + put.stream().filter(g -> queue == null || queue.equals(g.queue())).map(Reply.Message::descriptor).toList());
            }
        }
    }

    /** The fields of a message descriptor that say whose message it is: the only ones a scenario is held to (M64). */
    static final List<String> IDENTITY = List.of("MQMD-MSGID", "MQMD-CORRELID", "MQMD-REPLYTOQ");

    /**
     * The identity an item states: under {@code descriptor} or {@code descriptor_at_call}, or as keys of the item
     * itself (the three spellings the scenarios use). Other fields of a descriptor (format, options) are stated as names
     * of constants, not as values, and are not compared.
     */
    static Map<String, String> descriptor(JsonNode item) {
        Map<String, String> out = new LinkedHashMap<>();
        for (JsonNode from : new JsonNode[] {item, item == null ? null : item.get("descriptor"), item == null ? null : item.get("descriptor_at_call")}) {
            if (from != null && from.isObject()) {
                for (String k : IDENTITY) {
                    if (from.path(k).isString()) {
                        out.put(k, from.get(k).asString());
                    }
                }
            }
        }
        return out;
    }

    /** Whether a descriptor holds every field wanted; fixed-length fields: trailing spaces do not count. */
    static boolean carries(Map<String, String> got, Map<String, String> want) {
        return want.entrySet().stream().allMatch(e -> got.get(e.getKey()) != null && e.getValue().stripTrailing().equals(got.get(e.getKey()).stripTrailing()));
    }

    /**
     * An item of {@code then.output_contains}. Batch: a string is a text some line of the job log contains;
     * {@code {"text", "length"}} a whole line, the text padded or cut to the length (HO1). Online: a string is prose or
     * a DISPLAY, which no contract carries (P9); {@code {"command": ...}} counts what the task did: its SENDs (in the
     * reply), the fields of its n-th SEND, or a command it announced to the hook (HO1).
     */
    static Reading<Output> output(Scenario s, JsonNode c) {
        if (c.isString()) {
            return s.batch() ? new Reading<>(List.of(new InLine(c.asString())), List.of())
                    : Reading.none("text of an online program (prose, or a DISPLAY): no contract carries it (P9)");
        }
        if (!c.isObject()) {
            return Reading.none(NOT_DEFINED + " (" + c + ")");
        }
        String command = Json.text(c.get("command"));
        if (command == null && c.path("text").isString() && c.path("length").isInt()) {
            if (!s.batch()) {
                return Reading.none("a line an online program DISPLAYs: no contract carries it (P9)");
            }
            return new Reading<>(List.of(new Line(Records.pad(c.get("text").asString(), c.get("length").asInt()))), unread(c, NOT_DEFINED, "text", "length"));
        }
        if (command == null || s.batch()) {
            return Reading.none(NOT_DEFINED + " (" + Json.fields(c).keySet() + ")");
        }
        String verb = command.strip().toUpperCase(java.util.Locale.ROOT);
        String hook = "not carried by the hook, which announces a verb and a resource only";
        if (verb.equals("SEND")) {
            if (c.path("ordinal").isInt() && c.path("fields").isObject()) {
                return new Reading<>(List.of(new NthSend(c.get("ordinal").asInt(), strings(c.get("fields")))), unread(c, NOT_DEFINED, "command", "ordinal", "fields"));
            }
            if (c.path("count").isInt()) {
                return new Reading<>(List.of(new SendCount(c.get("count").asInt())), unread(c, NOT_DEFINED, "command", "count"));
            }
            return Reading.none("a SEND that states neither a count nor the fields of an ordinal (" + Json.fields(c).keySet() + ")");
        }
        Integer count = c.path("count").isInt() ? Integer.valueOf(c.get("count").asInt()) : null;
        return new Reading<>(List.of(new Announced(verb, Json.text(c.get("store")), count)), unread(c, hook, "command", "store", "count"));
    }

    /** output_contains (see {@link #output}). */
    private static void compareOutputContains(Scenario s, JsonNode t, Outcome o, List<String> d) {
        for (JsonNode c : Json.items(t.get("output_contains"))) {
            for (Output x : output(s, c).stated()) {
                switch (x) {
                    case InLine in -> {
                        if (o.log().stream().noneMatch(l -> l.contains(in.text()))) {
                            d.add("job log: no line contains \"" + in.text() + "\"");
                        }
                    }
                    case Line l -> {
                        if (!o.log().contains(l.text())) {
                            d.add("job log: no line is \"" + l.text() + "\" (" + l.text().length() + " characters)");
                        }
                    }
                    case SendCount n -> {
                        if (sends(o).size() != n.count()) {
                            d.add("SEND: " + n.count() + " sends expected, " + sends(o).size() + " made");
                        }
                    }
                    case NthSend n -> compareNthSend(n, o, d);
                    case Announced a -> {
                        long got = o.calls().stream().filter(k -> a.command().equals(k.command())
                                && (a.resource() == null || a.resource().strip().equalsIgnoreCase(k.resource() == null ? "" : k.resource()))).count();
                        if (a.count() == null ? got == 0 : got != a.count()) {
                            d.add(a.command() + (a.resource() == null ? "" : " on " + a.resource()) + ": " + (a.count() == null ? "at least 1" : a.count())
                                    + " expected, " + got + " announced to the hook (Responses)");
                        }
                    }
                }
            }
        }
    }

    /** The fields of the n-th SEND, compared as the terminal shows them, as {@code then.screen.fields} (P9). */
    private static void compareNthSend(NthSend n, Outcome o, List<String> d) {
        List<Reply.Send> all = sends(o);
        if (n.ordinal() < 1 || n.ordinal() > all.size() || !(all.get(n.ordinal() - 1) instanceof Reply.Screen g)) {
            d.add("SEND " + n.ordinal() + ": a map expected, " + (n.ordinal() >= 1 && n.ordinal() <= all.size() ? "text sent" : all.size() + " sends made"));
            return;
        }
        Map<String, MethodData.MapField> inventory = g.map() == null ? Map.of() : MethodData.map(g.map());
        boolean erased = g.options().contains("ERASE") || g.options().contains("MAPONLY");
        n.fields().forEach((k, v) -> {
            MethodData.MapField mf = inventory.get(k);
            int len = mf == null ? (v == null ? 0 : v.length()) : mf.length();
            String want = shown(v, mf, erased, len);
            String shown = shown(g.fields().get(k), mf, erased, len);
            if (!want.equals(shown)) {
                d.add("SEND " + n.ordinal() + " field " + k + ": expected \"" + want + "\", shown \"" + shown + "\"");
            }
        });
    }

    // ---------------------------------------------------------------- what is not compared

    /** The keys of {@code then} the format names; the parts of each that the harness compares are below. */
    static final Set<String> THEN = Set.of("screen", "transfer", "commarea", "data_changes", "messages", "exit", "output_contains");
    private static final Set<String> SCREEN = Set.of("map", "mapset", "fields", "map_data", "cursor", "erase", "alarm", "freekb", "free_keyboard", "send_count",
            "sends", "earlier_sends", "prefix_only");
    private static final Set<String> TRANSFER = Set.of("kind", "program", "transid", "transaction");
    private static final Set<String> EXIT = Set.of("abend", "code", "ABCODE", "RETURN-CODE", "return_code", "kind");
    private static final Set<String> CHANGE = Set.of("store", "operation", "key", "fields", "dataset");

    /**
     * What {@code then} states that the harness does not compare, part by part, with the reason (decision P9, HO5):
     * written next to the reasons a scenario cannot be set up, in {@code tests/cannot-set-up.json}. A scenario that can
     * be set up runs, and only what is not listed here is judged. The same part in several items is listed once, with
     * how many items state it.
     */
    static List<String> notCompared(Scenario s) {
        Map<String, Integer> out = new LinkedHashMap<>();
        java.util.function.BiConsumer<String, String> add = (where, why) -> out.merge("then." + where + why, 1, Integer::sum);
        JsonNode t = s.then();
        Json.fields(t).keySet().stream().filter(k -> !THEN.contains(k)).sorted().forEach(k -> add.accept(k, ": outside the format"));
        if (s.batch()) {
            for (String k : List.of("screen", "transfer", "commarea")) {
                if (t.has(k) && !t.get(k).isNull()) {
                    add.accept(k, ": a batch program sends no screen and passes no commarea");
                }
            }
        } else {
            JsonNode sc = t.get("screen");
            Json.fields(sc).keySet().stream().filter(k -> !SCREEN.contains(k)).sorted()
                    .forEach(k -> add.accept("screen." + k, ": not carried by the reply (a map is sent as fields, cursor and options)"));
            for (String k : List.of("sends", "earlier_sends")) {
                List<JsonNode> items = Json.items(sc == null ? null : sc.get(k));
                if (items.stream().anyMatch(i -> !i.isObject() || i.has("count"))) {
                    add.accept("screen." + k, ": a SEND repeated (count) leaves the ordinal of each one unknown");
                } else {
                    items.forEach(i -> unread(i, "not compared (a listed SEND is compared by its fields)", "fields").forEach(x -> add.accept("screen." + k + "[]", x)));
                }
            }
            Json.fields(t.get("transfer")).keySet().stream().filter(k -> !TRANSFER.contains(k)).sorted()
                    .forEach(k -> add.accept("transfer." + k, ": not carried by the transfer of the reply (kind, program, transaction)"));
            Json.fields(t.get("commarea")).forEach((k, v) -> {
                if (v.isContainer() && hexBytes(v).isEmpty()) {
                    add.accept("commarea." + k, ": not a value (" + (v.isArray() ? "a list" : "an object") + ")");
                }
            });
        }
        JsonNode exit = t.get("exit");
        Json.fields(exit).keySet().stream().filter(k -> !EXIT.contains(k)).sorted().forEach(k -> add.accept("exit." + k, ": " + NOT_DEFINED));
        String kind = exit != null ? Json.text(exit.get("kind")) : null;
        if (kind != null && Set.of("abnormal", "does-not-return").contains(kind)) {
            add.accept("exit.kind", ": \"" + kind + "\", " + NOT_DEFINED);
        }
        Optional<List<ReferenceCase.DdFile>> files = s.batch() ? MethodData.batchFiles(s.program()) : Optional.empty();
        for (JsonNode ch : Json.items(t.get("data_changes"))) {
            Object p = ScenarioData.place(Json.text(ch.get("store")), s.program(), files);
            Json.fields(ch).keySet().stream().filter(k -> !CHANGE.contains(k) && !(p instanceof Segments && ScenarioSegments.ROW.contains(k))).sorted()
                    .forEach(k -> add.accept("data_changes[]." + k, ": " + NOT_DEFINED));
            if (!(p instanceof Segments)) {
                Json.fields(ch.get("fields")).forEach((k, v) -> {
                    if (v.isContainer()) {
                        add.accept("data_changes[].fields." + k, ": not a value (" + Json.fields(v).keySet() + ")");
                    }
                });
            }
        }
        for (JsonNode m : Json.items(t.get("messages"))) {
            reading(s, m).notCompared().forEach(x -> add.accept("messages[]", x));
        }
        for (JsonNode c : Json.items(t.get("output_contains"))) {
            output(s, c).notCompared().forEach(x -> add.accept("output_contains[]", x));
        }
        return out.entrySet().stream().map(e -> e.getKey() + (e.getValue() > 1 ? " (" + e.getValue() + " items)" : "")).toList();
    }

    private static final Pattern TIMESTAMP = Pattern.compile("(\\d{4})-(\\d{2})-(\\d{2})(?:[ T-](\\d{2})[:.](\\d{2})[:.](\\d{2})(?:[.,](\\d{1,9}))?)?");

    /**
     * A value of a legacy SQL table against the scenario's text, by the column's type (P10, extended in the completion
     * run): a number by its value ({@code -0000000012.34} is -12.34), a timestamp or date by its instant (the DB2 form
     * {@code 2022-06-10-00.00.00.000000} too), anything else as text without trailing blanks. NULL equals only null.
     * With {@code exactText} (a column of varying length, whose length is part of its value) text is compared as it
     * is, blanks included (finding of the adversarial review, issue #209).
     */
    static boolean sqlEquals(Object v, JsonNode want) {
        return sqlEquals(v, want, false);
    }

    static boolean sqlEquals(Object v, JsonNode want, boolean exactText) {
        if (v == null || want == null || want.isNull()) {
            return v == null && (want == null || want.isNull());
        }
        String w = want.asString().strip();
        try {
            if (v instanceof Number n) {
                return new java.math.BigDecimal(n.toString()).compareTo(new java.math.BigDecimal(w.replaceFirst("^\\+", ""))) == 0;
            }
            if (v instanceof java.sql.Timestamp || v instanceof java.time.temporal.Temporal || v instanceof java.sql.Date) {
                Matcher a = TIMESTAMP.matcher(v.toString().strip());
                Matcher b = TIMESTAMP.matcher(w);
                return a.matches() && b.matches() && instant(a).equals(instant(b));
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return exactText ? v.toString().equals(want.asString()) : v.toString().strip().equals(w);
    }

    private static final Map<String, Boolean> VARYING = new java.util.concurrent.ConcurrentHashMap<>();

    /** Whether a column of a legacy SQL table is of varying length (VARCHAR): its text is compared with its blanks. */
    static boolean varying(String qualifiedTable, String column) {
        return VARYING.computeIfAbsent(qualifiedTable + "." + column, k -> Database.jdbc().queryForList(
                "SELECT format_type(atttypid, atttypmod) FROM pg_attribute WHERE attrelid = CAST(? AS regclass) AND attname = ? AND attnum > 0",
                String.class, qualifiedTable, column).stream().anyMatch(x -> x.startsWith("character varying")));
    }

    private static LocalDateTime instant(Matcher m) {
        int nanos = m.group(7) == null ? 0 : Integer.parseInt((m.group(7) + "000000000").substring(0, 9));
        return LocalDateTime.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)),
                m.group(4) == null ? 0 : Integer.parseInt(m.group(4)), m.group(5) == null ? 0 : Integer.parseInt(m.group(5)),
                m.group(6) == null ? 0 : Integer.parseInt(m.group(6)), nanos);
    }

    private static void compareDataChanges(Scenario s, JsonNode t, Outcome o, List<String> d) {
        Optional<List<ReferenceCase.DdFile>> files = s.batch() ? MethodData.batchFiles(s.program()) : Optional.empty();
        // the tables the scenario says change; any other table must be as the program found it. A scenario that has
        // no data_changes at all states nothing about the data and is not judged on it.
        Set<String> tablesStated = new java.util.HashSet<>();
        for (JsonNode ch : Json.items(t.get("data_changes"))) {
            switch ((Place) ScenarioData.place(Json.text(ch.get("store")), s.program(), files)) {
                case KeyedTable kt -> tablesStated.add(kt.table().qualifiedName());
                case SqlTable q -> tablesStated.add(q.qualifiedName().toLowerCase());
                case Segments g -> tablesStated.addAll(Database.SEGMENT_TABLES);
                case SeqFile sf -> Optional.ofNullable(o.datasets().get(sf.dd())).filter(x -> x.kind() == Dataset.Kind.TABLE).ifPresent(x -> tablesStated.add(x.table()));
            }
        }
        if (t.path("data_changes").isArray() && o.tablesBefore() != null) {
            Map<String, String> now = Database.digests();
            o.tablesBefore().forEach((table, before) -> {
                if (!before.equals(now.get(table)) && !tablesStated.contains(table)) {
                    d.add("table " + table + " changed; then.data_changes states no change of it");
                }
            });
        }
        for (JsonNode ch : Json.items(t.get("data_changes"))) {
            String store = Json.text(ch.get("store"));
            Place p = (Place) ScenarioData.place(store, s.program(), files);
            String op = Optional.ofNullable(Json.text(ch.get("operation"))).orElse("WRITE").toUpperCase();
            String key = Json.value(ch.get("key"));
            Map<String, JsonNode> fields = Json.fields(ch.get("fields"));
            switch (p) {
                case KeyedTable kt -> {
                    Optional<byte[]> r = key == null ? Optional.empty() : ScenarioData.find(kt, key);
                    if (op.equals("DELETE")) {
                        r.ifPresent(x -> d.add(store + " " + key + ": DELETE expected, the record is still there"));
                    } else if (r.isEmpty()) {
                        d.add(store + " " + key + ": " + op + " expected, no record with that key");
                    } else {
                        fields.forEach((f, v) -> kt.layout().field(f).flatMap(fd -> ScenarioData.compareField(fd, r.get(), v.asString()))
                                .ifPresent(x -> d.add(store + " " + key + ": " + x)));
                    }
                }
                case SeqFile sf -> {
                    byte[] all = ReferenceHarness.contents(o.datasets().get(sf.dd()));
                    boolean found = ScenarioData.split(all, sf.layout().length()).stream().anyMatch(r -> fields.entrySet().stream()
                            .allMatch(e -> sf.layout().field(e.getKey()).flatMap(fd -> ScenarioData.compareField(fd, r, e.getValue().asString())).isEmpty()));
                    if (op.equals("DELETE")) {
                        // a record of a sequential file goes only when the file is written anew (OPEN OUTPUT): none
                        // with the stated fields is left; with no fields stated, the file is empty (CBIR1)
                        if (found) {
                            d.add(store + ": DELETE expected, a record with " + fields + " is still there");
                        }
                    } else if (!found) {
                        d.add(store + ": no record written with " + fields);
                    }
                }
                case SqlTable q -> {
                    Map<String, JsonNode> keyed = ScenarioData.withKey(q, ch.get("key"), fields);
                    List<Map<String, Object>> rows = Database.jdbc().queryForList("SELECT * FROM " + q.qualifiedName());
                    Map<String, JsonNode> stated = keyed;
                    boolean found = rows.stream().anyMatch(row -> stated.entrySet().stream().allMatch(e -> {
                        String column = ScenarioData.column(e.getKey());
                        return sqlEquals(row.get(column), e.getValue(), varying(q.qualifiedName(), column));
                    }));
                    if (op.equals("DELETE") ? found && !keyed.isEmpty() : !found) {
                        d.add(store + ": " + op + " expected with " + keyed + ", rows " + rows);
                    }
                }
                case Segments g -> ScenarioSegments.compare(ch, store, s.program(), d);
            }
        }
    }
}
