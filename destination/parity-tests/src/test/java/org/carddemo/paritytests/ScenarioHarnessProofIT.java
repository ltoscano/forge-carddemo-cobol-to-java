package org.carddemo.paritytests;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.Predicate;
import org.carddemo.paritytests.ScenarioHarness.Setup;
import org.carddemo.paritytests.StatedAnswer.Change;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Task;
import tools.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The proof of the harness of the scenarios (step 7, section 7): with a stand-in that answers a scenario as it states,
 * it is green, for every scenario it can set up; with one field different, another target program, or one data change
 * missing, it is red, for that reason. The scenarios used for the negative proofs are the first (in name order) that
 * have what is changed.
 */
class ScenarioHarnessProofIT {

    static List<Scenario> runnable() {
        return Scenario.all().stream().filter(s -> ScenarioHarness.cannotSetUp(s).isEmpty()).toList();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("runnable")
    void a_stand_in_that_answers_as_stated_passes(Scenario s) {
        assertThat(ScenarioHarness.check(s, x -> new StatedAnswer(x, Change.NONE), Setup.FULL)).isEmpty();
    }

    /** The scenario answered with one change, the scenarios it follows answered as stated. */
    private static List<String> changed(Scenario s, Change change, Setup setup) {
        return ScenarioHarness.check(s, x -> new StatedAnswer(x, x == s ? change : Change.NONE), setup);
    }

    private static Scenario first(Predicate<Scenario> p) {
        return runnable().stream().filter(p).findFirst().orElseThrow(() -> new AssertionError("no runnable scenario for this proof"));
    }

    @Test
    void one_screen_field_different_fails_on_that_field() {
        Scenario s = first(x -> !x.batch() && x.then().path("screen").path("fields").size() > 0 && x.then().path("screen").path("map_data").isMissingNode());
        List<String> d = changed(s, Change.ONE_FIELD_DIFFERENT, Setup.FULL);
        assertThat(d).as(s.toString()).singleElement().asString().startsWith("screen field ");
    }

    /**
     * A program that changes a table the scenario does not name fails, also when the scenario states that nothing
     * changes ({@code "data_changes": []}): before, only the changes listed were looked at, and a program that wrote
     * where the source says it must not passed (adversarial review, issue #207).
     */
    @Test
    void a_change_of_a_table_the_scenario_does_not_state_fails() {
        Scenario s = first(x -> !x.batch() && x.then().path("data_changes").isArray() && x.then().get("data_changes").isEmpty()
                && Json.text(x.given().get("after")) == null && keyedTableGiven(x).isPresent());
        String table = keyedTableGiven(s).orElseThrow();
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        OnlineProgram writesAnyway = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                Database.jdbc().execute("DELETE FROM " + table);
                return new StatedAnswer(s, Change.NONE).handle(task);
            }
        };
        assertThat(ScenarioHarness.check(s, x -> x == s ? writesAnyway : new StatedAnswer(x, Change.NONE), Setup.FULL)).as(s.toString())
                .contains("table " + table + " changed; then.data_changes states no change of it");
    }

    /** The table of the first record of a keyed file a scenario gives. */
    private static java.util.Optional<String> keyedTableGiven(Scenario x) {
        return Json.items(x.given().get("data")).stream().filter(r -> !r.path("absent").asBoolean(false))
                .map(r -> ScenarioData.place(Json.text(r.get("store")), x.program(), java.util.Optional.empty()))
                .filter(p -> p instanceof ScenarioData.KeyedTable).map(p -> ((ScenarioData.KeyedTable) p).table().qualifiedName()).findFirst();
    }

    /**
     * A row a scenario gives after another one changes the fields it names in the record the earlier scenario left;
     * built from the sample it would give the other fields back their sample values (adversarial review, COACTUPC).
     */
    @Test
    void a_row_given_after_another_scenario_keeps_the_fields_it_does_not_name() {
        ScenarioData.KeyedTable t = (ScenarioData.KeyedTable) ScenarioData.place("ACCTDAT", "COACTUPC", java.util.Optional.empty());
        java.util.Map<String, JsonNode> first = java.util.Map.of("ACCT-CURR-BAL", new tools.jackson.databind.node.StringNode("+0000000100.25"));
        java.util.Map<String, JsonNode> later = java.util.Map.of("ACCT-CURR-CYC-DEBIT", new tools.jackson.databind.node.StringNode("+0000000041.75"));
        byte[] left = ScenarioData.record(t.layout(), t.store(), "00000000001", first);
        byte[] kept = ScenarioData.record(t.layout(), t.store(), "00000000001", later, java.util.Optional.of(left));
        byte[] fromSample = ScenarioData.record(t.layout(), t.store(), "00000000001", later);
        var balance = t.layout().field("ACCT-CURR-BAL").orElseThrow();
        var debit = t.layout().field("ACCT-CURR-CYC-DEBIT").orElseThrow();
        java.util.function.BiFunction<byte[], Integer, byte[]> at = (r, i) -> java.util.Arrays.copyOfRange(r, i == 0 ? balance.offset() : debit.offset(),
                i == 0 ? balance.offset() + balance.length() : debit.offset() + debit.length());
        assertThat(at.apply(kept, 0)).isEqualTo(at.apply(left, 0));
        assertThat(at.apply(kept, 1)).isNotEqualTo(at.apply(left, 1));
        assertThat(at.apply(fromSample, 0)).isNotEqualTo(at.apply(left, 0));
        assertThat(left).as("the record given is not changed").isNotEqualTo(kept);
    }

    /** Text of a column of varying length is compared with its blanks; of a fixed column, without (issue #209). */
    @Test
    void the_length_of_a_varying_text_is_compared() {
        JsonNode fifty = new tools.jackson.databind.node.StringNode("ABC" + " ".repeat(47));
        assertThat(ScenarioHarness.sqlEquals("ABC" + " ".repeat(47), fifty, true)).isTrue();
        assertThat(ScenarioHarness.sqlEquals("ABC", fifty, true)).isFalse();
        assertThat(ScenarioHarness.sqlEquals("ABC", fifty, false)).isTrue();
        assertThat(ScenarioHarness.varying("transaction_types.transaction_type", "tr_description")).isTrue();
    }

    @Test
    void another_target_program_fails_on_the_transfer() {
        Scenario s = first(x -> !x.batch() && x.then().path("transfer").path("program").isString());
        List<String> d = changed(s, Change.ANOTHER_PROGRAM, Setup.FULL);
        assertThat(d).as(s.toString()).singleElement().asString().startsWith("transfer: to program ");
    }

    @Test
    void one_data_change_missing_fails_on_that_change() {
        Scenario s = first(x -> Json.items(x.then().get("data_changes")).stream().findFirst()
                .map(c -> ScenarioData.place(Json.text(c.get("store")), x.program(), x.batch() ? MethodData.batchFiles(x.program()) : java.util.Optional.empty())
                        instanceof ScenarioData.KeyedTable && !"DELETE".equalsIgnoreCase(Json.text(c.get("operation")))).orElse(false));
        List<String> d = changed(s, Change.ONE_DATA_CHANGE_MISSING, Setup.FULL);
        assertThat(d).as(s.toString()).isNotEmpty();
        assertThat(d.get(0)).as(s.toString()).startsWith(Json.text(s.then().get("data_changes").get(0).get("store")) + " ");
    }

    /** The first expected change of a scenario, if it is a change of a segment of the hierarchical database. */
    private static java.util.Optional<JsonNode> firstSegmentChange(Scenario x) {
        return Json.items(x.then().get("data_changes")).stream().findFirst()
                .filter(c -> ScenarioData.place(Json.text(c.get("store")), x.program(), x.batch() ? MethodData.batchFiles(x.program()) : java.util.Optional.empty())
                        instanceof ScenarioData.Segments);
    }

    /** The first character field (not numeric in the segment's layout) a segment change states with a non-empty text. */
    private static java.util.Optional<String> characterField(JsonNode change) {
        Records.Layout layout = ScenarioSegments.layout(org.carddemo.authorizations.data.Dbpautp0.Segment.valueOf(Json.text(change.get("segment"))));
        return Json.fields(change.get("fields")).entrySet().stream().filter(e -> e.getValue().isString() && !e.getValue().asString().isEmpty()
                && layout.field(e.getKey()).map(f -> !f.numeric()).orElse(false)).map(java.util.Map.Entry::getKey).findFirst();
    }

    /** A scenario whose given data names segments of the hierarchical database. */
    private static boolean givesSegments(Scenario x) {
        return Json.items(x.given().get("data")).stream().anyMatch(r -> ScenarioData.place(Json.text(r.get("store")), x.program(),
                x.batch() ? MethodData.batchFiles(x.program()) : java.util.Optional.empty()) instanceof ScenarioData.Segments && !r.path("absent").asBoolean(false));
    }

    /**
     * A stand-in that empties a sequential file of the record a DELETE names passes; the same stand-in that leaves the
     * record fails on that store (CBIR1: the harness used to judge a DELETE on a sequential file as a WRITE, so a
     * program passed only by leaving the record OPEN OUTPUT removes).
     */
    @Test
    void a_record_left_in_a_sequential_file_where_a_delete_is_expected_fails() {
        Scenario s = first(x -> ScenarioHarness.cannotSetUp(x).isEmpty() && x.batch() && Json.items(x.then().get("data_changes")).stream().findFirst()
                .map(c -> "DELETE".equalsIgnoreCase(Json.text(c.get("operation")))
                        && ScenarioData.place(Json.text(c.get("store")), x.program(), MethodData.batchFiles(x.program())) instanceof ScenarioData.SeqFile).orElse(false));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        String store = Json.text(s.then().get("data_changes").get(0).get("store"));
        assertThat(changed(s, Change.ONE_DATA_CHANGE_MISSING, Setup.FULL)).as(s.toString())
                .anySatisfy(x -> assertThat(x).startsWith(store + ": DELETE expected, a record with").endsWith("is still there"));
    }

    /** A stand-in that deletes a segment as stated passes; the same stand-in that leaves it fails on that segment (IMS-H1). */
    @Test
    void a_segment_left_where_a_delete_is_expected_fails() {
        Scenario s = first(x -> givesSegments(x) && firstSegmentChange(x).map(c -> "DELETE".equalsIgnoreCase(Json.text(c.get("operation")))).orElse(false));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        List<String> d = changed(s, Change.ONE_DATA_CHANGE_MISSING, Setup.FULL);
        String store = Json.text(s.then().get("data_changes").get(0).get("store"));
        assertThat(d).as(s.toString()).anySatisfy(x -> assertThat(x).startsWith(store + " ").contains("DELETE expected, the segment is still there"));
    }

    /**
     * A stand-in that inserts or replaces a segment as stated passes; without that change, or against an expected
     * field of another value, it fails on that segment (IMS-H1).
     */
    @Test
    void a_segment_written_otherwise_than_expected_fails() {
        // the first scenario whose first segment change states a character field (decision AAR2 left one of COPAUA0C
        // with numeric fields only: picking it made this proof fail for want of a field to change, not of the harness)
        Scenario s = first(x -> firstSegmentChange(x).map(c -> !"DELETE".equalsIgnoreCase(Json.text(c.get("operation"))) && characterField(c).isPresent()).orElse(false));
        String store = Json.text(s.then().get("data_changes").get(0).get("store"));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.ONE_DATA_CHANGE_MISSING, Setup.FULL)).as(s.toString()).isNotEmpty().first().asString().startsWith(store + " ");
        // the same scenario expecting another value in one character field of that segment
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        tools.jackson.databind.node.ObjectNode fields = (tools.jackson.databind.node.ObjectNode) copy.get("then").get("data_changes").get(0).get("fields");
        String field = characterField(copy.get("then").get("data_changes").get(0)).orElseThrow();
        String was = fields.get(field).asString();
        fields.put(field, (was.charAt(0) == 'X' ? "Y" : "X") + was.substring(1));
        Scenario wrong = new Scenario(s.program(), s.id() + "-wrong-expected", copy);
        assertThat(ScenarioHarness.cannotSetUp(wrong)).as(wrong.toString()).isEmpty();
        assertThat(ScenarioHarness.check(wrong, x -> new StatedAnswer(s, Change.NONE), Setup.FULL)).as(wrong.toString())
                .singleElement().asString().startsWith(store + " ").contains(field + ": expected ");
    }

    /**
     * The segments given reach the program, and only they: the stand-in answers only if the database holds exactly
     * what the scenario gives, so a segment planted in the given data makes the scenario red (IMS-H1).
     */
    @Test
    void a_segment_planted_in_the_given_data_fails() {
        Scenario s = first(x -> givesSegments(x) && firstSegmentChange(x).isPresent());
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        JsonNode some = Json.items(copy.get("given").get("data")).stream().filter(r -> r.has("segment")).findFirst().orElseThrow();
        tools.jackson.databind.node.ObjectNode planted = ((tools.jackson.databind.node.ArrayNode) copy.get("given").get("data")).addObject();
        planted.put("store", Json.text(some.get("store"))).put("segment", "PAUTSUM0").put("key", "99999999999").putObject("fields");
        Scenario more = new Scenario(s.program(), s.id() + "-planted-segment", copy);
        assertThat(ScenarioHarness.cannotSetUp(more)).as(more.toString()).isEmpty();
        assertThat(ScenarioHarness.check(more, x -> new StatedAnswer(s, Change.NONE), Setup.FULL)).as(more.toString()).isNotEmpty();
    }

    /** Forms of a segment row that the scenarios do not use, or that contradict themselves, are not set up (IMS-H1). */
    @Test
    void a_segment_row_the_harness_cannot_read_is_refused() {
        tools.jackson.databind.json.JsonMapper m = tools.jackson.databind.json.JsonMapper.shared();
        for (String row : List.of(
                "{\"store\": \"IMS\", \"segment\": \"PAUTXXX0\", \"key\": \"1\"}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTSUM0\", \"key\": \"1\", \"parent\": \"2\"}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTSUM0\", \"key\": {\"PA-CUST-ID\": \"1\"}}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTDTL1\", \"key\": {\"PA-ACCT-ID\": \"1\", \"PA-AUTH-DATE-9C\": \"1\"}}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTDTL1\", \"key\": {\"PA-ACCT-ID\": \"1\", \"PAUT9CTS\": {\"hex\": \"0001\"}}}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTDTL1\", \"key\": {\"PA-ACCT-ID\": \"1\", \"PAUT9CTS\": {\"hex\": \"0000000000000001\"}}, \"parent\": \"2\"}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTSUM0\", \"key\": \"1\", \"fields\": {\"PA-ACCT-ID\": \"2\"}}",
                "{\"store\": \"IMS\", \"segment\": \"PAUTSUM0\", \"key\": \"1\", \"fields\": {\"NO-SUCH-FIELD\": \"2\"}}")) {
            JsonNode r = m.readTree(row);
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> ScenarioSegments.of(r, "CBPAUP0C", true)).as(row)
                    .isInstanceOf(ScenarioData.SetUpException.class);
        }
        JsonNode ok = m.readTree("{\"store\": \"IMS\", \"segment\": \"PAUTSUM0\", \"key\": {\"PA-ACCT-ID\": {\"first\": \"+1\", \"last\": \"+3\", \"step\": \"1\"}}}");
        assertThat(ScenarioSegments.of(ok, "CBPAUP0C", true)).as("a range of three roots").hasSize(3);
    }

    /** A forced response the program does not ask for is reported, and the scenario is red (PC1). */
    @Test
    void a_forced_response_the_program_ignores_fails() {
        Scenario s = first(x -> !x.batch() && Json.items(x.given().get("responses")).size() > 0);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        List<String> d = changed(s, Change.IGNORES_RESPONSES, Setup.FULL);
        assertThat(d).as(s.toString()).isNotEmpty();
        assertThat(d.get(0)).as(s.toString()).startsWith("given.responses: the program never issued ");
    }

    /** The same for a batch program, whose hook is in the job step. */
    @Test
    void a_forced_response_a_batch_program_ignores_fails() {
        Scenario s = first(x -> x.batch() && Json.items(x.given().get("responses")).size() > 0);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.IGNORES_RESPONSES, Setup.FULL)).as(s.toString()).anySatisfy(x -> assertThat(x).startsWith("given.responses: the program never issued "));
    }

    /** A scenario that follows another needs the state that one leaves: without it the stand-in answers otherwise (PC2). */
    @Test
    void a_scenario_run_without_the_one_it_follows_fails() {
        Scenario s = first(x -> !x.batch() && x.given().has("after") && carriesCommarea(x) && statesAnAnswer(x));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.NONE, Setup.WITHOUT_AFTER)).as(s.toString()).isNotEmpty();
    }

    /** The scenario states a map sent or a transfer: an empty answer differs from it. */
    private static boolean statesAnAnswer(Scenario x) {
        return x.then().path("screen").isObject() || x.then().path("transfer").isObject() || x.then().path("commarea").size() > 0;
    }

    private static boolean carriesCommarea(Scenario x) {
        java.util.Map<String, String> own = ScenarioHarness.strings(x.given().get("commarea"));
        return ScenarioHarness.strings(Scenario.find(x.program(), Json.text(x.given().get("after"))).orElseThrow().then().get("commarea"))
                .entrySet().stream().anyMatch(e -> e.getValue() != null && !own.containsKey(e.getKey()));
    }

    /** The fields the terminal holds must reach the program with the key (PC3). */
    @Test
    void a_scenario_run_without_its_screen_fails() {
        Scenario s = first(x -> !x.batch() && statesAnAnswer(x) && ScenarioHarness.strings(x.given().path("screen").get("fields")).keySet().stream()
                .anyMatch(f -> !x.when().path("fields").has(f)));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.NONE, Setup.WITHOUT_SCREEN)).as(s.toString()).isNotEmpty();
    }

    /** The working storage a called program kept must reach it (PC4). */
    @Test
    void a_scenario_run_without_its_state_fails() {
        Scenario s = first(x -> !x.batch() && statesAnAnswer(x) && x.given().path("state").size() > 0);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.NONE, Setup.WITHOUT_STATE)).as(s.toString()).isNotEmpty();
    }

    /** What an online task sent before it abended must reach the harness through the abend (PC8). */
    @Test
    void text_sent_before_an_abend_that_the_abend_does_not_carry_fails() {
        Scenario s = first(x -> !x.batch() && ScenarioHarness.abendCode(x.then().get("exit")) != null
                && Json.items(x.then().get("messages")).stream().anyMatch(m -> ScenarioHarness.said(x, m).stream().anyMatch(ScenarioHarness.Sent.class::isInstance)));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.SENDS_LOST_ON_ABEND, Setup.FULL)).as(s.toString()).singleElement().asString().startsWith("text sent: expected ");
    }

    /** The abend code is compared also when the scenario names it ABCODE, as EXEC CICS ABEND does (PC9). */
    @Test
    void another_abend_code_fails() {
        Scenario s = first(x -> !x.batch() && x.then().path("exit").path("ABCODE").isString());
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(changed(s, Change.ANOTHER_ABEND_CODE, Setup.FULL)).as(s.toString()).singleElement().asString().startsWith("exit: abend ");
    }

    /** A data row's dataset is accepted only when it is the dataset of the store it names (PC6). */
    @Test
    void a_dataset_of_another_store_is_refused() {
        Scenario s = first(x -> Json.items(x.given().get("data")).stream().anyMatch(r -> r.has("dataset")));
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        for (tools.jackson.databind.JsonNode r : Json.items(copy.get("given").get("data"))) {
            if (r.has("dataset")) {
                ((tools.jackson.databind.node.ObjectNode) r).put("dataset", "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS");
            }
        }
        assertThat(ScenarioHarness.cannotSetUp(s)).as(s.toString()).isEmpty();
        assertThat(ScenarioHarness.cannotSetUp(new Scenario(s.program(), s.id() + "-planted", copy)))
                .anySatisfy(x -> assertThat(x).contains("is not the dataset of that store"));
    }

    /**
     * Not a proof: the list of the scenarios the harness cannot set up, with the reasons (decision P9), and for every
     * scenario the parts of {@code then} it does not compare (HO5), written to target/cannot-set-up.json for the report.
     * It fails only if the list cannot be written.
     */
    @Test
    void what_the_harness_cannot_set_up_is_listed() throws Exception {
        StringBuilder b = new StringBuilder("[\n");
        List<Scenario> all = Scenario.all();
        for (int i = 0; i < all.size(); i++) {
            Scenario s = all.get(i);
            List<String> why = ScenarioHarness.cannotSetUp(s);
            b.append(" {\"program\": ").append(quote(s.program())).append(", \"id\": ").append(quote(s.id())).append(", \"reasons\": [")
                    .append(String.join(", ", why.stream().map(ScenarioHarnessProofIT::quote).toList())).append("], \"not_compared\": [")
                    .append(String.join(", ", ScenarioHarness.notCompared(s).stream().map(ScenarioHarnessProofIT::quote).toList())).append("]}")
                    .append(i + 1 < all.size() ? ",\n" : "\n");
        }
        java.nio.file.Files.writeString(java.nio.file.Path.of("target/cannot-set-up.json"), b.append("]\n").toString());
        assertThat(all).isNotEmpty();
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** Spaces expected in a field the scenario does not give are met by LOW-VALUES, and by nothing else (M57). */
    @Test
    void spaces_expected_in_a_field_not_given_accept_low_values_only() {
        assertThat(ScenarioHarness.sameCommareaValue("        ", "\0\0\0\0\0\0\0\0", false)).isTrue();
        assertThat(ScenarioHarness.sameCommareaValue("        ", "\0\0\0\0\0\0\0\0", true)).as("a field the scenario gives").isFalse();
        assertThat(ScenarioHarness.sameCommareaValue("        ", "COSGN00C", false)).isFalse();
        assertThat(ScenarioHarness.sameCommareaValue("        ", "\0\0\0\0\0\0\0 ", false)).as("partly set").isFalse();
        assertThat(ScenarioHarness.sameCommareaValue("COSGN00C", "\0\0\0\0\0\0\0\0", false)).isFalse();
        assertThat(ScenarioHarness.sameCommareaValue("0", "\0", false)).as("a numeric value").isFalse();
        assertThat(ScenarioHarness.sameCommareaValue("        ", null, false)).as("not passed").isFalse();
    }

    private static final class Received extends RuntimeException {
        final boolean commarea;

        Received(boolean commarea) {
            this.commarea = commarea;
        }
    }

    private static boolean receivesACommarea(Scenario s) {
        OnlineProgram probe = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                throw new Received(task.commarea().isPresent());
            }
        };
        try {
            ScenarioHarness.run(s, x -> probe, Setup.FULL);
            throw new AssertionError("the program of " + s + " was not run");
        } catch (Received r) {
            return r.commarea;
        }
    }

    /** A call the scenario records as failed is not a message put: a program that puts it anyway is red (CD1). */
    @Test
    void a_failed_put_is_not_a_message() {
        Scenario s = first(x -> !x.batch() && Json.items(x.then().get("messages")).stream()
                .anyMatch(m -> ScenarioHarness.failedCall(m) && m.has("body") && m.has("queue")));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as("the stated answer leaves the failed put out: " + s).isEmpty();
        JsonNode failed = Json.items(s.then().get("messages")).stream().filter(ScenarioHarness::failedCall).findFirst().orElseThrow();
        OnlineProgram putsItAnyway = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                Reply r = new StatedAnswer(s, Change.NONE).handle(task);
                java.util.List<Reply.Message> more = new java.util.ArrayList<>(r.messages());
                more.add(new Reply.Message(Json.text(failed.get("queue")), "x"));
                return new Reply(r.sends(), r.transfer(), r.commarea(), more, r.returnCode());
            }
        };
        assertThat(ScenarioHarness.check(s, x -> x == s ? putsItAnyway : new StatedAnswer(x, Change.NONE), Setup.FULL)).as(s.toString())
                .anyMatch(l -> l.startsWith("messages put"));
    }

    /** The identity a scenario states for a message is compared, and only it; a message without it fails (M64). */
    @Test
    void the_identity_of_a_message_is_compared() {
        Scenario s = first(x -> !x.batch() && Json.items(x.then().get("messages")).stream()
                .anyMatch(m -> m.isObject() && m.has("body") && !ScenarioHarness.descriptor(m).isEmpty()));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        java.util.Map<String, String> want = java.util.Map.of("MQMD-MSGID", "111111111111111111111111", "MQMD-CORRELID", "AAAA");
        assertThat(ScenarioHarness.carries(java.util.Map.of("MQMD-MSGID", "111111111111111111111111", "MQMD-CORRELID", "AAAA    ", "MQMD-FORMAT", "x"), want)).isTrue();
        assertThat(ScenarioHarness.carries(java.util.Map.of("MQMD-MSGID", "111111111111111111111111", "MQMD-CORRELID", "BBBB"), want)).as("another correlation id").isFalse();
        assertThat(ScenarioHarness.carries(java.util.Map.of("MQMD-MSGID", "111111111111111111111111"), want)).as("no correlation id").isFalse();
        assertThat(ScenarioHarness.carries(java.util.Map.of(), want)).as("no descriptor").isFalse();
        // a program that puts the stated message without its identity is red
        OnlineProgram bare = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                Reply r = new StatedAnswer(s, Change.NONE).handle(task);
                return new Reply(r.sends(), r.transfer(), r.commarea(),
                        r.messages().stream().map(m -> new Reply.Message(m.queue(), m.body())).toList(), r.returnCode());
            }
        };
        assertThat(ScenarioHarness.check(s, x -> x == s ? bare : new StatedAnswer(x, Change.NONE), Setup.FULL)).as(s.toString())
                .anyMatch(l -> l.startsWith("message put") && l.contains("descriptor"));
    }

    /**
     * The task of a scenario has files that are open and a unit of work that works (M62): what the program commits
     * stays, what it rolls back is undone, and what it leaves undone when it fails does not stay.
     */
    @Test
    void the_task_has_open_files_and_a_real_unit_of_work() {
        JdbcTemplate jdbc = new JdbcTemplate(Database.dataSource());
        jdbc.execute("DROP TABLE IF EXISTS public.m62_kept, public.m62_undone, public.m62_left");
        Scenario s = first(x -> !x.batch() && Json.text(x.given().get("after")) == null);
        boolean[] open = new boolean[1];
        OnlineProgram probe = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                open[0] = task.files().isOpenForOnline("USRSEC");
                JdbcTemplate inTask = new JdbcTemplate(task.database());
                inTask.execute("CREATE TABLE public.m62_kept (x int)");
                task.unitOfWork().commit();
                inTask.execute("CREATE TABLE public.m62_undone (x int)");
                task.unitOfWork().rollback();
                inTask.execute("CREATE TABLE public.m62_left (x int)");
                throw new Received(true);
            }
        };
        try {
            ScenarioHarness.run(s, x -> probe, Setup.FULL);
            throw new AssertionError("the program of " + s + " was not run");
        } catch (Received expected) {
            // the probe fails on purpose after its three writes
        }
        try {
            assertThat(open[0]).as("files open").isTrue();
            assertThat(jdbc.queryForObject("SELECT to_regclass('public.m62_kept') IS NOT NULL", Boolean.class)).as("committed").isTrue();
            assertThat(jdbc.queryForObject("SELECT to_regclass('public.m62_undone') IS NOT NULL", Boolean.class)).as("rolled back").isFalse();
            assertThat(jdbc.queryForObject("SELECT to_regclass('public.m62_left') IS NOT NULL", Boolean.class)).as("left by a failed task").isFalse();
        } finally {
            jdbc.execute("DROP TABLE IF EXISTS public.m62_kept, public.m62_undone, public.m62_left");
        }
    }

    /** What a batch stand-in read from SYSIN, card by card, until none was left. */
    private static final class Read extends RuntimeException {
        final List<String> cards;

        Read(List<String> cards) {
            this.cards = cards;
        }
    }

    private static List<String> cardsRead(Scenario s) {
        BatchProgram echo = new BatchProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public int run(JobStep step) {
                List<String> cards = new java.util.ArrayList<>();
                for (String card = step.acceptFromSysin(80); !card.isBlank(); card = step.acceptFromSysin(80)) {
                    cards.add(card.stripTrailing());
                }
                throw new Read(cards);
            }
        };
        try {
            ScenarioHarness.run(s, x -> echo, Setup.FULL);
            throw new AssertionError("the program of " + s + " was not run");
        } catch (Read r) {
            return r.cards;
        }
    }

    /** The cards of {@code when.sysin} are what a batch program ACCEPTs from SYSIN, one per line, in order (PUR2). */
    @Test
    void a_batch_program_reads_the_cards_the_scenario_gives_on_sysin() {
        Scenario s = first(x -> x.batch() && x.when().path("sysin").isString());
        assertThat(cardsRead(s)).as(s.toString()).containsExactly(Json.text(s.when().get("sysin")));
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        ((tools.jackson.databind.node.ObjectNode) copy.get("when")).put("sysin", "FIRST CARD\nSECOND CARD");
        Scenario two = new Scenario(s.program(), s.id() + "-two-cards", copy);
        assertThat(ScenarioHarness.cannotSetUp(two)).as(two.toString()).isEmpty();
        assertThat(cardsRead(two)).as(two.toString()).containsExactly("FIRST CARD", "SECOND CARD");
        ((tools.jackson.databind.node.ObjectNode) copy.get("when")).putArray("sysin").add("FIRST CARD");
        assertThat(ScenarioHarness.cannotSetUp(new Scenario(s.program(), s.id() + "-cards-as-a-list", copy))).as("sysin not text")
                .anySatisfy(x -> assertThat(x).startsWith("when.sysin: not text"));
        ((tools.jackson.databind.node.ObjectNode) copy.get("when")).remove("sysin");
        assertThat(cardsRead(new Scenario(s.program(), s.id() + "-no-card", copy))).as("no when.sysin: no card").isEmpty();
    }

    /** A program entered by a link that carries no commarea has EIBCALEN = 0; one whose link carries fields has them. */
    @Test
    void a_link_without_a_commarea_gives_the_program_none() {
        Predicate<Scenario> alone = x -> !x.batch() && x.when().has("link") && Json.text(x.given().get("after")) == null
                && (x.given().path("commarea").isNull() || x.given().path("commarea").isMissingNode());
        Scenario none = first(x -> alone.test(x) && x.when().get("link").path("commarea").isNull());
        Scenario some = first(x -> alone.test(x) && x.when().get("link").path("commarea").size() > 0);
        assertThat(receivesACommarea(none)).as(none.toString()).isFalse();
        assertThat(receivesACommarea(some)).as(some.toString()).isTrue();
    }

    // ---------------------------------------------------------------- bytes in a commarea, a LINK inside the task (PS1R1)

    /** The commarea a probe program received from the harness. */
    private static java.util.Map<String, String> commareaReceived(Scenario s) {
        java.util.List<java.util.Map<String, String>> got = new java.util.ArrayList<>();
        OnlineProgram probe = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                got.add(task.commarea().orElse(java.util.Map.of()));
                return new Reply(List.of(), java.util.Optional.empty(), java.util.Map.of(), List.of(), 0);
            }
        };
        ScenarioHarness.run(s, x -> probe, Setup.FULL);
        return got.get(0);
    }

    /** The text a binary field holds in a commarea map: one cp037 character per byte (PS1R1). */
    private static String cp037(String hex) {
        return org.carddemo.sharedcore.codec.CodePage.CP037.decode(java.util.HexFormat.of().parseHex(hex));
    }

    private static boolean statesHex(JsonNode commarea, Predicate<String> hex) {
        return Json.fields(commarea).values().stream().anyMatch(v -> v.isObject() && v.path("hex").isString() && hex.test(v.get("hex").asString()));
    }

    /**
     * A commarea field given as {@code {"hex": ...}} reaches the program as its bytes, one cp037 character per byte:
     * {@code 0000000000000000} as eight LOW-VALUES, {@code 07766C000123456C} as the eight characters that encode back to
     * those bytes; in {@code given.commarea} and in {@code when.link.commarea}. Any other object there cannot be set up.
     */
    @Test
    void a_commarea_field_given_in_hex_reaches_the_program_as_its_bytes() {
        Scenario low = first(x -> !x.batch() && statesHex(x.given().get("commarea"), h -> h.equals("0000000000000000")));
        Scenario some = first(x -> !x.batch() && statesHex(x.given().get("commarea"), h -> h.equalsIgnoreCase("07766C000123456C")));
        for (Scenario s : List.of(low, some)) {
            java.util.Map<String, String> got = commareaReceived(s);
            Json.fields(s.given().get("commarea")).forEach((k, v) -> {
                if (v.isObject()) {
                    assertThat(got.get(k)).as(s + " " + k).isEqualTo(cp037(v.get("hex").asString()));
                    assertThat(java.util.HexFormat.of().withUpperCase().formatHex(org.carddemo.sharedcore.codec.CodePage.CP037.encode(got.get(k))))
                            .as(s + " " + k + ", encoded back").isEqualTo(v.get("hex").asString().toUpperCase());
                }
            });
        }
        String lowField = Json.fields(low.given().get("commarea")).entrySet().stream().filter(e -> e.getValue().isObject()).findFirst().orElseThrow().getKey();
        assertThat(commareaReceived(low).get(lowField)).as("eight LOW-VALUES").isEqualTo("\0".repeat(8));
        // the same in the commarea a called program is entered with
        Scenario link = first(x -> !x.batch() && x.when().path("link").path("commarea").size() > 0 && Json.text(x.given().get("after")) == null);
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) link.json().deepCopy();
        ((tools.jackson.databind.node.ObjectNode) copy.get("when").get("link").get("commarea")).putObject("PS1R1-PROBE").put("hex", "00C140");
        Scenario hexLink = new Scenario(link.program(), link.id() + "-hex", copy);
        assertThat(ScenarioHarness.cannotSetUp(hexLink)).as(hexLink.toString()).isEmpty();
        assertThat(commareaReceived(hexLink).get("PS1R1-PROBE")).as("when.link.commarea").isEqualTo("\0A ");
        // an object that is not the bytes of a field is refused, not passed as its JSON text
        ((tools.jackson.databind.node.ObjectNode) copy.get("when").get("link").get("commarea")).putObject("PS1R1-PROBE").put("hex", "0G");
        assertThat(ScenarioHarness.cannotSetUp(new Scenario(link.program(), link.id() + "-bad-hex", copy)))
                .anySatisfy(x -> assertThat(x).startsWith("when.link.commarea.PS1R1-PROBE: "));
        tools.jackson.databind.node.ObjectNode other = (tools.jackson.databind.node.ObjectNode) some.json().deepCopy();
        ((tools.jackson.databind.node.ObjectNode) other.get("given").get("commarea")).putObject("PS1R1-PROBE").put("text", "A");
        assertThat(ScenarioHarness.cannotSetUp(new Scenario(some.program(), some.id() + "-object", other)))
                .anySatisfy(x -> assertThat(x).startsWith("given.commarea.PS1R1-PROBE: "));
    }

    /**
     * A commarea field expected as {@code {"hex": ...}} is compared as its bytes: the stand-in that replies them passes,
     * another byte expected is red on that field, and the field is no longer listed as not compared.
     */
    @Test
    void a_commarea_field_expected_in_hex_is_compared_as_its_bytes() {
        Scenario s = first(x -> !x.batch() && statesHex(x.then().get("commarea"), h -> !h.matches("0*")));
        String field = Json.fields(s.then().get("commarea")).entrySet().stream()
                .filter(e -> e.getValue().isObject() && e.getValue().path("hex").isString() && !e.getValue().get("hex").asString().matches("0*")).findFirst().orElseThrow().getKey();
        assertThat(ScenarioHarness.notCompared(s)).as(s.toString()).noneSatisfy(x -> assertThat(x).startsWith("then.commarea." + field + ":"));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        String hex = s.then().get("commarea").get(field).get("hex").asString();
        String another = hex.substring(0, hex.length() - 2) + (hex.endsWith("C1") ? "C2" : "C1");
        assertThat(edited(s, t -> ((tools.jackson.databind.node.ObjectNode) t.get("commarea").get(field)).put("hex", another)))
                .as(s.toString()).singleElement().asString().startsWith("commarea " + field + ": expected ");
    }

    private static boolean forcesLink(Scenario x) {
        return Json.items(x.given().get("responses")).stream().anyMatch(r -> "LINK".equalsIgnoreCase(Json.text(r.get("command"))));
    }

    /**
     * A LINK is not how a task ends (I5): no runnable scenario states it as the transfer of the reply, a reply that ends
     * with LINK fails where the scenario states the RETURN, and a forced LINK answer the program never asks for fails the
     * scenario (PC1), which is how the LINK itself is judged (PS1R1).
     */
    @Test
    void a_task_that_links_is_judged_on_the_link_it_asks_for_and_on_how_it_ends() {
        List<Scenario> links = runnable().stream().filter(x -> !x.batch() && forcesLink(x) && x.then().path("transfer").isObject()).toList();
        assertThat(links).isNotEmpty();
        links.forEach(x -> assertThat(Json.text(x.then().get("transfer").get("kind"))).as(x + ": then.transfer").isNotEqualTo("LINK"));
        Scenario s = links.get(0);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        OnlineProgram endsWithLink = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                Reply r = new StatedAnswer(s, Change.NONE).handle(task);
                return new Reply(r.sends(), java.util.Optional.of(new Reply.Transfer(Reply.Transfer.Kind.LINK, java.util.Optional.of("COPAUS2C"),
                        java.util.Optional.empty())), r.commarea(), r.messages(), r.returnCode());
            }
        };
        assertThat(ScenarioHarness.check(s, x -> x == s ? endsWithLink : new StatedAnswer(x, Change.NONE), Setup.FULL)).as(s.toString())
                .anySatisfy(x -> assertThat(x).startsWith("transfer: RETURN expected, got LINK"));
        OnlineProgram neverLinks = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                return new StatedAnswer(s, Change.NONE).handle(new Task(task.transactionId(), task.commarea(), task.stimulus(), task.clock(),
                        task.database(), task.files(), task.unitOfWork(),
                        (command, resource) -> "LINK".equalsIgnoreCase(command) ? java.util.Optional.empty() : task.responses().at(command, resource), task.state()));
            }
        };
        assertThat(ScenarioHarness.check(s, x -> x == s ? neverLinks : new StatedAnswer(x, Change.NONE), Setup.FULL)).as(s.toString())
                .anySatisfy(x -> assertThat(x).startsWith("given.responses: the program never issued LINK COPAUS2C"));
    }

    // ---------------------------------------------------------------- forms compared since HO1 to HO4

    /**
     * The scenario with its {@code then} edited, answered by a stand-in that answers the scenario as it was (the
     * scenarios it follows answered as stated): what the harness reports is what the edit changed.
     */
    private static List<String> edited(Scenario s, java.util.function.Consumer<tools.jackson.databind.node.ObjectNode> edit) {
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        edit.accept((tools.jackson.databind.node.ObjectNode) copy.get("then"));
        Scenario wrong = new Scenario(s.program(), s.id() + "-edited", copy);
        assertThat(ScenarioHarness.cannotSetUp(wrong)).as(wrong.toString()).isEmpty();
        return ScenarioHarness.check(wrong, x -> new StatedAnswer(x == wrong ? s : x, Change.NONE), Setup.FULL);
    }

    /** The index of the first item of a list of {@code then} that the harness reads as the form wanted. */
    private static int firstItem(Scenario s, String list, Predicate<JsonNode> form) {
        List<JsonNode> items = Json.items(s.then().get(list));
        for (int i = 0; i < items.size(); i++) {
            if (form.test(items.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static Predicate<Scenario> hasOutput(java.util.function.BiPredicate<Scenario, ScenarioHarness.Output> form) {
        return x -> Json.items(x.then().get("output_contains")).stream().anyMatch(c -> ScenarioHarness.output(x, c).stated().stream().anyMatch(o -> form.test(x, o)));
    }

    private static int outputItem(Scenario s, Class<? extends ScenarioHarness.Output> form, Predicate<JsonNode> also) {
        return firstItem(s, "output_contains", c -> ScenarioHarness.output(s, c).stated().stream().anyMatch(form::isInstance) && also.test(c));
    }

    private static tools.jackson.databind.node.ObjectNode item(tools.jackson.databind.node.ObjectNode then, String list, int i) {
        return (tools.jackson.databind.node.ObjectNode) then.get(list).get(i);
    }

    private static String other(String text) {
        return (text.isEmpty() || text.charAt(0) != 'X' ? "X" : "Y") + (text.isEmpty() ? "" : text.substring(1));
    }

    /** {"text", "length"} in output_contains is a whole line of the job log: another text, or another length, is red (HO1). */
    @Test
    void a_whole_line_of_the_job_log_is_compared() {
        Scenario s = first(hasOutput((x, o) -> o instanceof ScenarioHarness.Line));
        int i = outputItem(s, ScenarioHarness.Line.class, c -> true);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> item(t, "output_contains", i).put("text", other(Json.text(item(t, "output_contains", i).get("text"))))))
                .as(s.toString()).singleElement().asString().startsWith("job log: no line is ");
        // the same text a character longer: a string item would still find it in the line, a whole line does not
        assertThat(edited(s, t -> item(t, "output_contains", i).put("length", item(t, "output_contains", i).get("length").asInt() + 1)))
                .as(s.toString()).singleElement().asString().startsWith("job log: no line is ");
    }

    /** {"command": "SEND", "count"} and screen.send_count: one SEND more expected is red (HO1). */
    @Test
    void the_number_of_sends_is_compared() {
        Scenario s = first(hasOutput((x, o) -> o instanceof ScenarioHarness.SendCount));
        int i = outputItem(s, ScenarioHarness.SendCount.class, c -> true);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> item(t, "output_contains", i).put("count", item(t, "output_contains", i).get("count").asInt() + 1)))
                .as(s.toString()).singleElement().asString().startsWith("SEND: ");
        Scenario c = first(x -> !x.batch() && x.then().path("screen").path("send_count").isInt());
        assertThat(changed(c, Change.NONE, Setup.FULL)).as(c.toString()).isEmpty();
        assertThat(edited(c, t -> ((tools.jackson.databind.node.ObjectNode) t.get("screen")).put("send_count", t.get("screen").get("send_count").asInt() + 1)))
                .as(c.toString()).singleElement().asString().startsWith("screen send_count: ");
    }

    /** screen.sends and earlier_sends: another value in a field of a listed SEND, or one SEND more listed, is red (HO1). */
    @Test
    void the_sends_a_screen_lists_are_compared() {
        Scenario s = first(x -> !x.batch() && ScenarioHarness.listedSends(x.then().get("screen")).stream()
                .anyMatch(n -> n.fields().values().stream().anyMatch(v -> v != null && !v.isBlank() && v.chars().noneMatch(ch -> ch == 0))));
        String list = s.then().get("screen").has("sends") ? "sends" : "earlier_sends";
        ScenarioHarness.NthSend n = ScenarioHarness.listedSends(s.then().get("screen")).stream()
                .filter(x -> x.fields().values().stream().anyMatch(v -> v != null && !v.isBlank() && v.chars().noneMatch(ch -> ch == 0))).findFirst().orElseThrow();
        String field = n.fields().entrySet().stream().filter(e -> e.getValue() != null && !e.getValue().isBlank() && e.getValue().chars().noneMatch(ch -> ch == 0))
                .findFirst().orElseThrow().getKey();
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> {
            tools.jackson.databind.node.ObjectNode f = (tools.jackson.databind.node.ObjectNode) t.get("screen").get(list).get(n.ordinal() - 1).get("fields");
            f.put(field, other(f.get(field).asString()));
        })).as(s.toString()).anySatisfy(x -> assertThat(x).startsWith("SEND " + n.ordinal() + " field " + field + ": expected "));
        Scenario c = first(x -> !x.batch() && ScenarioHarness.listedSendCount(x.then().get("screen")) != null && !x.then().path("screen").has("send_count"));
        String l = c.then().get("screen").has("sends") ? "sends" : "earlier_sends";
        assertThat(changed(c, Change.NONE, Setup.FULL)).as(c.toString()).isEmpty();
        assertThat(edited(c, t -> ((tools.jackson.databind.node.ArrayNode) t.get("screen").get(l)).insert(0, JsonMapper.shared().createObjectNode())))
                .as(c.toString()).anySatisfy(x -> assertThat(x).startsWith("screen sends: "));
    }

    /**
     * {@code then.screen.prefix_only}: the sends listed are the first ones. One SEND listed and more made is green with
     * it and red without it; more listed than made is red with it too; a listed SEND is still compared (BPR4).
     */
    @Test
    void under_prefix_only_the_sends_listed_are_the_first_ones() {
        Scenario s = first(x -> !x.batch() && x.then().path("screen").path("prefix_only").asBoolean(false)
                && ScenarioHarness.listedSendCount(x.then().get("screen")) != null && !x.then().path("screen").has("send_count"));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        // the same scenario stating two SENDs: its stand-in makes two
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        ((tools.jackson.databind.node.ArrayNode) copy.get("then").get("screen").get("sends")).add(copy.get("then").get("screen").get("sends").get(0).deepCopy());
        Scenario two = new Scenario(s.program(), s.id() + "-two-sends", copy);
        assertThat(changed(two, Change.NONE, Setup.FULL)).as("two sends stated and made").isEmpty();
        assertThat(edited(two, t -> ((tools.jackson.databind.node.ArrayNode) t.get("screen").get("sends")).remove(1)))
                .as("one listed, two made, prefix_only").isEmpty();
        assertThat(edited(two, t -> {
            ((tools.jackson.databind.node.ArrayNode) t.get("screen").get("sends")).remove(1);
            ((tools.jackson.databind.node.ObjectNode) t.get("screen")).remove("prefix_only");
        })).as("one listed, two made, no prefix_only").anySatisfy(x -> assertThat(x).startsWith("screen sends: 1 sends expected"));
        assertThat(edited(two, t -> ((tools.jackson.databind.node.ArrayNode) t.get("screen").get("sends")).add(t.get("screen").get("sends").get(0).deepCopy())))
                .as("three listed, two made").anySatisfy(x -> assertThat(x).startsWith("screen sends: at least 3 sends expected"));
        String field = ScenarioHarness.strings(s.then().get("screen").get("sends").get(0).get("fields")).entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isBlank() && e.getValue().chars().noneMatch(ch -> ch == 0)).findFirst().orElseThrow().getKey();
        assertThat(edited(two, t -> {
            ((tools.jackson.databind.node.ArrayNode) t.get("screen").get("sends")).remove(1);
            tools.jackson.databind.node.ObjectNode f = (tools.jackson.databind.node.ObjectNode) t.get("screen").get("sends").get(0).get("fields");
            f.put(field, other(f.get(field).asString()));
        })).as("the first SEND is still compared").anySatisfy(x -> assertThat(x).startsWith("SEND 1 field " + field + ": expected "));
    }

    /** {"command": "SEND", "ordinal", "fields"}: another value expected in a field of that SEND is red (HO1). */
    @Test
    void the_fields_of_an_earlier_send_are_compared() {
        Scenario s = first(hasOutput((x, o) -> o instanceof ScenarioHarness.NthSend n && n.fields().values().stream().anyMatch(v -> v != null && !v.isBlank()
                && v.chars().noneMatch(ch -> ch == 0))));
        int i = outputItem(s, ScenarioHarness.NthSend.class, c -> true);
        String field = ScenarioHarness.strings(s.then().get("output_contains").get(i).get("fields")).entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isBlank() && e.getValue().chars().noneMatch(ch -> ch == 0)).findFirst().orElseThrow().getKey();
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> {
            tools.jackson.databind.node.ObjectNode f = (tools.jackson.databind.node.ObjectNode) item(t, "output_contains", i).get("fields");
            f.put(field, other(f.get(field).asString()));
        })).as(s.toString()).singleElement().asString().startsWith("SEND ").contains(" field " + field + ": expected ");
    }

    /** {"command", "store", "count"}: a command announced to the hook once more than the program did is red (HO1). */
    @Test
    void the_commands_announced_to_the_hook_are_counted() {
        Scenario s = first(hasOutput((x, o) -> o instanceof ScenarioHarness.Announced a && a.count() != null && a.count() > 0));
        int i = outputItem(s, ScenarioHarness.Announced.class, c -> c.path("count").asInt(0) > 0);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> item(t, "output_contains", i).put("count", item(t, "output_contains", i).get("count").asInt() + 1)))
                .as(s.toString()).singleElement().asString().contains("announced to the hook");
        // and a stand-in that announces nothing fails on every count it states
        OnlineProgram silent = new OnlineProgram() {
            @Override
            public String name() {
                return s.program();
            }

            @Override
            public Reply handle(Task task) {
                return new StatedAnswer(s, Change.NONE).handle(new Task(task.transactionId(), task.commarea(), task.stimulus(), task.clock(),
                        task.database(), task.files(), task.unitOfWork(), (command, resource) -> java.util.Optional.empty(), task.state()));
            }
        };
        assertThat(ScenarioHarness.check(s, x -> x == s ? silent : new StatedAnswer(x, Change.NONE), Setup.FULL)).as(s.toString())
                .anySatisfy(l -> assertThat(l).contains("announced to the hook"));
    }

    /** A message body described as one text padded to a length is that text: another text is red (HO2). */
    @Test
    void a_body_described_as_padded_text_is_compared() {
        Scenario s = first(x -> !x.batch() && firstItem(x, "messages", m -> m.path("body").isObject() && ScenarioHarness.padded(m.get("body")) != null
                && !ScenarioHarness.failedCall(m)) >= 0);
        int i = firstItem(s, "messages", m -> m.path("body").isObject() && ScenarioHarness.padded(m.get("body")) != null && !ScenarioHarness.failedCall(m));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> {
            tools.jackson.databind.node.ObjectNode b = (tools.jackson.databind.node.ObjectNode) item(t, "messages", i).get("body");
            String k = b.has("text") ? "text" : "prefix";
            b.put(k, other(b.get(k).asString()));
        })).as(s.toString()).singleElement().asString().startsWith("messages put: ");
        assertThat(ScenarioHarness.padded(JsonMapper.shared().readTree("{\"prefix\": \"AB\", \"length\": 4, \"trailing_spaces\": 2}"))).isEqualTo("AB  ");
        assertThat(ScenarioHarness.padded(JsonMapper.shared().readTree("{\"prefix\": \"AB\", \"length\": 4, \"trailing_spaces\": 1}")))
                .as("spaces that disagree with the length").isNull();
        assertThat(ScenarioHarness.padded(JsonMapper.shared().readTree("{\"layout\": \"X\", \"fields\": {}, \"length\": 4}"))).as("a layout").isNull();
    }

    /** A message put stated by its prefix and length, or a record of a transient data queue, is matched on each (HO3). */
    @Test
    void a_put_stated_by_prefix_length_or_records_is_compared() {
        tools.jackson.databind.json.JsonMapper m = JsonMapper.shared();
        Scenario online = first(x -> !x.batch());
        List<ScenarioHarness.Said> p = ScenarioHarness.said(online, m.readTree("{\"queue\": \"Q\", \"length\": 6, \"body_prefix\": \"AB,\"}"));
        assertThat(p).singleElement().isInstanceOfSatisfying(ScenarioHarness.Put.class, x -> {
            assertThat(x.matches(new Reply.Message("Q", "AB,CD,"))).isTrue();
            assertThat(x.matches(new Reply.Message("Q", "AB,CDE"))).isTrue();
            assertThat(x.matches(new Reply.Message("Q", "AX,CD,"))).as("another prefix").isFalse();
            assertThat(x.matches(new Reply.Message("Q", "AB,CD"))).as("another length").isFalse();
            assertThat(x.matches(new Reply.Message("R", "AB,CD,"))).as("another queue").isFalse();
        });
        List<ScenarioHarness.Said> r = ScenarioHarness.said(online, m.readTree("{\"queue\": \"JOBS\", \"operation\": \"WRITEQ TD\", \"length\": 4, \"records\": [\"A\", \"B\"]}"));
        assertThat(r).containsExactly(new ScenarioHarness.Put("JOBS", "A   "), new ScenarioHarness.Put("JOBS", "B   "));
        assertThat(ScenarioHarness.reading(online, m.readTree("{\"queue\": \"CSSL\", \"length\": 9, \"fields\": {\"ERR-DATE\": \"1\"}}")).notCompared())
                .as("the fields of the record are said not compared").anySatisfy(x -> assertThat(x).startsWith(".fields:"));
        // on a scenario that has such an item and can be set up, if any: the stand-in passes, another prefix is red
        runnable().stream().filter(x -> !x.batch() && firstItem(x, "messages", i -> i.has("body_prefix") && !ScenarioHarness.failedCall(i)) >= 0).findFirst().ifPresent(s -> {
            int i = firstItem(s, "messages", it -> it.has("body_prefix") && !ScenarioHarness.failedCall(it));
            assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
            assertThat(edited(s, t -> item(t, "messages", i).put("body_prefix", other(Json.text(item(t, "messages", i).get("body_prefix"))))))
                    .as(s.toString()).anySatisfy(x -> assertThat(x).startsWith("messages put: "));
        });
    }

    /** The fields of an area sent with SEND FROM are its text, laid out by the copybook: another value is red (HO4). */
    @Test
    void the_text_of_an_area_sent_from_its_fields_is_compared() {
        Predicate<JsonNode> form = m -> m.path("fields").isObject() && !m.has("queue") && !m.has("map")
                && Json.text(m.get("kind")) != null && Json.text(m.get("kind")).toUpperCase().contains("SEND");
        Scenario s = first(x -> !x.batch() && firstItem(x, "messages", form) >= 0);
        int i = firstItem(s, "messages", form);
        assertThat(ScenarioHarness.said(s, s.then().get("messages").get(i))).singleElement().isInstanceOf(ScenarioHarness.Sent.class);
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> {
            tools.jackson.databind.node.ObjectNode f = (tools.jackson.databind.node.ObjectNode) item(t, "messages", i).get("fields");
            String k = f.propertyNames().iterator().next();
            f.put(k, other(f.get(k).asString()));
        })).as(s.toString()).singleElement().asString().startsWith("text sent: expected ");
        assertThat(ScenarioHarness.laidOut(JsonMapper.shared().readTree("{\"ABEND-CODE\": \"0001\", \"ABEND-CULPRIT\": \"X\"}"), 134))
                .as("fields that leave part of the area unknown").isNull();
    }

    /** free_keyboard is the other spelling of freekb: the option expected and not sent is red (HO1). */
    @Test
    void free_keyboard_is_compared() {
        Scenario s = first(x -> !x.batch() && x.then().path("screen").path("free_keyboard").isBoolean() && !x.then().path("screen").has("freekb"));
        assertThat(changed(s, Change.NONE, Setup.FULL)).as(s.toString()).isEmpty();
        assertThat(edited(s, t -> ((tools.jackson.databind.node.ObjectNode) t.get("screen")).put("free_keyboard", !t.get("screen").get("free_keyboard").asBoolean())))
                .as(s.toString()).singleElement().asString().startsWith("screen option FREEKB");
    }

    /** What the harness does not compare is said, part by part (HO5): a call record, prose of an online program. */
    @Test
    void what_is_not_compared_is_listed() {
        Scenario batch = first(x -> x.batch() && firstItem(x, "messages", m -> m.has("call")) >= 0);
        assertThat(ScenarioHarness.notCompared(batch)).as(batch.toString()).anySatisfy(x -> assertThat(x).startsWith("then.messages[]: a record of a call"));
        Scenario online = first(x -> !x.batch() && firstItem(x, "output_contains", JsonNode::isString) >= 0);
        assertThat(ScenarioHarness.notCompared(online)).as(online.toString()).anySatisfy(x -> assertThat(x).startsWith("then.output_contains[]: text of an online program"));
    }

    /** A scenario that states only what the harness does not compare would pass anything: it cannot be set up (HO6). */
    @Test
    void a_scenario_that_states_nothing_compared_is_refused() {
        Scenario s = first(x -> !x.batch() && Json.text(x.given().get("after")) == null);
        tools.jackson.databind.node.ObjectNode copy = (tools.jackson.databind.node.ObjectNode) s.json().deepCopy();
        copy.putObject("then").putArray("output_contains").add("a text an online program would DISPLAY");
        Scenario only = new Scenario(s.program(), s.id() + "-prose-only", copy);
        assertThat(ScenarioHarness.cannotSetUp(only)).as(only.toString()).anySatisfy(x -> assertThat(x).startsWith("then: nothing it states can be compared"));
        ((tools.jackson.databind.node.ObjectNode) copy.get("then")).putObject("transfer").put("kind", "RETURN");
        assertThat(ScenarioHarness.cannotSetUp(new Scenario(s.program(), s.id() + "-with-transfer", copy))).as("with a transfer stated").isEmpty();
    }

    @Test
    void every_scenario_is_labelled() {
        Scenario.all().forEach(s -> assertThat(s.toString()).endsWith("(not verified by execution)"));
        Scenario.all().forEach(s -> assertThat(Json.text(s.json().get("label"))).isEqualTo(Scenario.LABEL));
    }

    @Test
    void no_stand_in_is_registered_as_an_implementation() {
        // a translation may be registered; a class of this module (a stand-in of the proofs) never
        Scenario.all().stream().map(Scenario::program).distinct().forEach(p -> {
            Programs.batch(p).ifPresent(i -> assertThat(i.getClass().getPackageName())
                    .as(p).doesNotStartWith("org.carddemo.paritytests"));
            Programs.online(p).ifPresent(i -> assertThat(i.getClass().getPackageName())
                    .as(p).doesNotStartWith("org.carddemo.paritytests"));
        });
    }
}
