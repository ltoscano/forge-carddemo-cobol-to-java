package org.carddemo.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.core.JmsTemplate;
import org.testcontainers.activemq.ArtemisContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * The region of the destination through its HTTP API, on the real database and the real broker (unit online-gateway).
 * The expected values come from the oracle the issue names, read here from the legacy and the scenarios at test time:
 * the CSDs ({@code legacy/app/csd/CARDDEMO.CSD} and the CSDs of the two optional modules), the jobs CLOSEFIL and
 * OPENFIL, and the scenarios of COSGN00C ({@code tests/scenarios/COSGN00C/scenarios.json}). Where an expected value
 * comes from elsewhere (a CICS abend code, a decision of the log), the test says so. This test is not independent of
 * the region's author (decision I16): the pull request lists every assertion and its source.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Import(TerminalGatewayIT.TestRegion.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TerminalGatewayIT {

    /** The clock the scenarios of COSGN00C give ({@code given.clock}, "2022-06-10 10:00:00"), as the parity harness reads it (UTC). */
    static final Instant SCENARIO_CLOCK = Instant.parse("2022-06-10T10:00:00Z");

    /**
     * The CSDs the region installs (the issue: CARDDEMO.CSD and those of the two optional modules; and the CSD of the MQ
     * extension, which unit online-queue-edges added, decision G2).
     */
    static final List<String> CSDS = List.of("app/csd/CARDDEMO.CSD", "app/app-authorization-ims-db2-mq/csd/CRDDEMO2.csd",
            "app/app-transaction-type-db2/csd/CRDDEMOD.csd", "app/app-vsam-mq/csd/CRDDEMOM.csd");

    @Container
    @ServiceConnection
    static ArtemisContainer artemis = new ArtemisContainer(ServiceImages.artemis());

    @TestConfiguration(proxyBeanMethods = false)
    static class TestRegion {
        @Bean
        @Primary
        DataSource productDatabase() {
            return ProductDatabase.dataSource();
        }

        @Bean
        @Primary
        Clock scenarioClock() {
            return Clock.fixed(SCENARIO_CLOCK, ZoneOffset.UTC);
        }
    }

    @LocalServerPort
    int port;

    @Autowired
    FileStates fileStates;

    @Autowired
    Region.Queues queues;

    @Autowired
    JmsTemplate jms;

    final HttpClient http = HttpClient.newHttpClient();
    final JsonMapper json = JsonMapper.builder().build();

    // ------------------------------------------------------------------------------------------- the CSDs, read here

    /** One DEFINE of a CSD: its kind, name, attributes, and where it is. */
    record Define(String kind, String name, Map<String, String> attributes, String source) {
    }

    static List<Define> defines(String kind) throws IOException {
        Pattern start = Pattern.compile("^\\s*DEFINE\\s+(\\w+)\\(([^)]+)\\)");
        Pattern attribute = Pattern.compile("(\\w+)\\(([^)]*)\\)");
        List<Define> out = new ArrayList<>();
        for (String csd : CSDS) {
            List<String> lines = Files.readAllLines(ProductDatabase.legacy().resolve(csd), StandardCharsets.ISO_8859_1);
            String name = null;
            String k = null;
            int at = 0;
            StringBuilder text = new StringBuilder();
            for (int i = 0; i <= lines.size(); i++) {
                Matcher m = i < lines.size() ? start.matcher(lines.get(i)) : null;
                if (i == lines.size() || m.find()) {
                    if (name != null && k.equals(kind)) {
                        Map<String, String> attributes = new LinkedHashMap<>();
                        Matcher a = attribute.matcher(text);
                        while (a.find()) {
                            attributes.putIfAbsent(a.group(1), a.group(2));
                        }
                        out.add(new Define(k, name, attributes, csd + ":" + at));
                    }
                    if (i < lines.size()) {
                        k = m.group(1);
                        name = m.group(2).strip();
                        at = i + 1;
                        text.setLength(0);
                    }
                }
                if (i < lines.size()) {
                    text.append(' ').append(lines.get(i));
                }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------- routing and files

    @Test
    void the_region_routes_every_transaction_of_the_csds_to_the_program_they_name_and_nothing_else() throws Exception {
        List<Define> transactions = defines("TRANSACTION");
        assertThat(transactions).isNotEmpty();
        List<List<String>> want = transactions.stream().map(d -> List.of(d.name(), d.attributes().get("PROGRAM"))).toList();
        List<List<String>> got = new ArrayList<>();
        for (JsonNode t : get("/api/region/transactions")) {
            got.add(List.of(t.get("transactionId").asString(), t.get("program").asString()));
        }
        assertThat(got).isEqualTo(want);
    }

    @TestFactory
    Stream<DynamicTest> each_transaction_typed_on_a_clear_screen_starts_its_program() throws Exception {
        return defines("TRANSACTION").stream().map(d -> DynamicTest.dynamicTest(d.name() + " -> " + d.attributes().get("PROGRAM") + " (" + d.source() + ")", () -> {
            String program = d.attributes().get("PROGRAM");
            JsonNode r = press(open(), "ENTER", d.name(), null, Map.of());
            assertThat(r.get("transactionId").asString()).isEqualTo(d.name());
            JsonNode first = r.get("programs").get(0);
            assertThat(first.get("program").asString()).isEqualTo(program);
            if (!first.get("installed").asBoolean()) {
                // a program that is not installed: CICS abends the task APCT (IBM documentation, not the oracle)
                assertThat(r.get("end").get("kind").asString()).isEqualTo("ABEND");
                assertThat(r.get("end").get("abendCode").asString()).isEqualTo("APCT");
            }
        }));
    }

    @Test
    void cdv1_names_a_program_that_is_not_in_the_legacy_and_answers_as_a_program_not_found() throws Exception {
        Define cdv1 = defines("TRANSACTION").stream().filter(d -> d.name().equals("CDV1")).findFirst().orElseThrow();
        String program = cdv1.attributes().get("PROGRAM");
        try (Stream<Path> all = Files.walk(ProductDatabase.legacy().resolve("app"))) {
            assertThat(all.map(p -> p.getFileName().toString()).filter(n -> n.toUpperCase().startsWith(program + "."))).isEmpty();
        }
        JsonNode r = press(open(), "ENTER", "CDV1", null, Map.of());
        assertThat(r.get("programs").get(0).get("program").asString()).isEqualTo(program);
        assertThat(r.get("programs").get(0).get("installed").asBoolean()).isFalse();
        assertThat(r.get("end").get("abendCode").asString()).isEqualTo("APCT");   // decision S7; code: IBM documentation
        assertThat(r.get("sends")).isEmpty();
    }

    @Test
    void a_transaction_no_csd_defines_is_not_recognized() throws Exception {
        Set<String> defined = new HashSet<>(defines("TRANSACTION").stream().map(Define::name).toList());
        assertThat(defined).doesNotContain("ZZZZ");
        JsonNode r = press(open(), "ENTER", "ZZZZ", null, Map.of());
        assertThat(r.get("end").get("kind").asString()).isEqualTo("NOT_RECOGNIZED");
        assertThat(r.get("programs")).isEmpty();
    }

    /**
     * First of the class: the file states are the region's, shared by every test, and the CLOSEFIL/OPENFIL test leaves
     * every file open whatever the CSD says (a mutation that started USRSEC closed went unseen when it ran first).
     */
    @Test
    @Order(1)
    void every_file_of_the_csds_starts_in_the_state_the_csd_gives_it() throws Exception {
        List<Define> files = defines("FILE");
        assertThat(files).isNotEmpty();
        // STATUS(ENABLED): online requests may use the file (OPENTIME(FIRSTREF) opens it on the first one)
        List<List<Object>> want = files.stream().map(d -> List.<Object>of(d.name(), "ENABLED".equals(d.attributes().get("STATUS")))).toList();
        List<List<Object>> got = new ArrayList<>();
        for (JsonNode f : get("/api/operator/files")) {
            got.add(List.of(f.get("file").asString(), f.get("open").asBoolean()));
        }
        assertThat(got).isEqualTo(want);
        files.forEach(d -> assertThat(fileStates.isOpenForOnline(d.name())).isEqualTo("ENABLED".equals(d.attributes().get("STATUS"))));
        // and a region started now, whatever the other tests did to this one
        FileStates started = new RegionConfiguration().fileStates(Csd.installed());
        assertThat(started.states().stream().map(f -> List.<Object>of(f.file(), f.open())).toList()).isEqualTo(want);
    }

    /** The CEMT commands of a job, as it sends them: {@code /F CICSAWSA,'CEMT SET FIL(TRANSACT ) CLO'}. */
    static List<String> cemt(String job) throws IOException {
        List<String> out = new ArrayList<>();
        for (String line : Files.readAllLines(ProductDatabase.legacy().resolve("app/jcl/" + job + ".jcl"), StandardCharsets.ISO_8859_1)) {
            Matcher m = Pattern.compile("'(CEMT [^']*)'").matcher(line);
            if (m.find()) {
                out.add(m.group(1));
            }
        }
        return out;
    }

    static String fileOf(String cemt) {
        Matcher m = Pattern.compile("FIL\\(\\s*(\\S+)\\s*\\)").matcher(cemt);
        assertThat(m.find()).as(cemt).isTrue();
        return m.group(1);
    }

    @Test
    void closefil_closes_the_files_it_names_and_openfil_opens_them_again() throws Exception {
        List<String> close = cemt("CLOSEFIL");
        List<String> reopen = cemt("OPENFIL");
        assertThat(close).hasSize(5);
        assertThat(reopen).hasSize(5);
        Set<String> named = new HashSet<>(close.stream().map(TerminalGatewayIT::fileOf).toList());
        try {
            for (String c : close) {
                JsonNode r = post("/api/operator/commands", Map.of("command", c), 200);
                assertThat(r.get("file").asString()).isEqualTo(fileOf(c));
                assertThat(r.get("open").asBoolean()).isFalse();
            }
            for (JsonNode f : get("/api/operator/files")) {
                assertThat(f.get("open").asBoolean()).as(f.get("file").asString()).isEqualTo(!named.contains(f.get("file").asString()));
            }
            // the barrier the file adapters ask, by the name a program gives (WS-USRSEC-FILE 'USRSEC  ', COSGN00C.cbl:39)
            assertThat(fileStates.isOpenForOnline("USRSEC  ")).isFalse();
        } finally {
            for (String c : reopen) {
                JsonNode r = post("/api/operator/commands", Map.of("command", c), 200);
                assertThat(r.get("open").asBoolean()).isTrue();
            }
        }
        for (JsonNode f : get("/api/operator/files")) {
            assertThat(f.get("open").asBoolean()).isTrue();
        }
        assertThat(fileStates.isOpenForOnline("USRSEC  ")).isTrue();
        post("/api/operator/commands", Map.of("command", "CEMT SET FIL(NOSUCH) CLO"), 400);
        post("/api/operator/commands", Map.of("command", "CEMT SET TRAN(CC00) DIS"), 400);
    }

    // ------------------------------------------------------------------------------------------- COSGN00C scenarios

    static List<JsonNode> scenariosOf(String program) throws IOException {
        Path file = Path.of(System.getenv("SCENARIOS_DIR")).resolve("scenarios").resolve(program).resolve("scenarios.json");
        List<JsonNode> out = new ArrayList<>();
        JsonMapper.shared().readTree(Files.readString(file)).get("scenarios").values().forEach(out::add);
        return out;
    }

    static Map<String, String> strings(JsonNode object) {
        Map<String, String> out = new LinkedHashMap<>();
        if (object != null && object.isObject()) {
            object.properties().forEach(e -> out.put(e.getKey(), e.getValue().isNull() ? null
                    : e.getValue().isValueNode() ? e.getValue().asString() : e.getValue().toString()));
        }
        return out;
    }

    /**
     * The scenarios that force the answer of a command ({@code given.responses}) cannot be replayed through the API,
     * which never carries forced responses (P2): they are listed in the pull request, not run here. Any other set-up
     * this test does not know fails the scenario instead of being ignored.
     */
    @TestFactory
    Stream<DynamicTest> each_scenario_of_cosgn00c_replayed_through_the_api_gives_the_sends_and_transfer_of_the_program() throws IOException {
        List<JsonNode> scenarios = scenariosOf("COSGN00C");
        assertThat(scenarios).hasSize(14);
        return scenarios.stream().filter(s -> !s.get("given").has("responses"))
                .map(s -> DynamicTest.dynamicTest(s.get("id").asString(), () -> replay(s)));
    }

    void replay(JsonNode s) throws Exception {
        JsonNode given = s.get("given");
        JsonNode when = s.get("when");
        JsonNode then = s.get("then");
        for (String k : given.propertyNames()) {
            assertThat(k).as("set-up this test knows").isIn("commarea", "clock", "data");
        }
        if (given.has("clock")) {
            assertThat(given.get("clock").asString()).isEqualTo("2022-06-10 10:00:00");
        }
        usrsec(given.get("data"));

        // the program called directly, as the scenario gives the task
        boolean firstEntry = !given.has("commarea") || given.get("commarea").isNull();
        Aid aid = Aid.valueOf(when.get("aid").asString());
        String map = when.has("map") ? when.get("map").asString() : null;
        Map<String, String> fields = strings(when.get("fields"));
        OnlineProgram cosgn00c = Programs.online("COSGN00C").orElseThrow();
        TaskUnitOfWork directUnit = TaskUnitOfWork.over(ProductDatabase.dataSource());
        Reply direct;
        try {
            direct = cosgn00c.handle(new Task("CC00", firstEntry ? Optional.empty() : Optional.of(strings(given.get("commarea"))),
                    new Task.KeyPressed(aid, Optional.ofNullable(map), fields), Clock.fixed(SCENARIO_CLOCK, ZoneOffset.UTC),
                    ProductDatabase.dataSource(), FileBarrier.ALWAYS_OPEN, directUnit, Responses.NONE, Map.of()));
        } finally {
            directUnit.abandon();   // COSGN00C only reads; nothing of the direct call stays
        }

        // through the API: CC00 typed on a clear screen; with a commarea, the key of the scenario after the first entry
        String terminal = open();
        JsonNode r;
        if (firstEntry) {
            r = press(terminal, aid.name(), "CC00", null, fields);
        } else {
            JsonNode entry = press(terminal, "ENTER", "CC00", null, Map.of());
            assertThat(entry.get("end").get("nextTransactionId").asString()).isEqualTo("CC00");
            r = press(terminal, aid.name(), null, map, fields);
        }
        assertThat(r.get("transactionId").asString()).isEqualTo("CC00");
        JsonNode first = r.get("programs").get(0);
        assertThat(first.get("program").asString()).isEqualTo("COSGN00C");

        // the same sends, in order, and the same transfer as the program called directly
        List<JsonNode> sends = new ArrayList<>();
        r.get("sends").values().forEach(sends::add);
        assertThat(sends.size()).isGreaterThanOrEqualTo(direct.sends().size());
        for (int i = 0; i < direct.sends().size(); i++) {
            assertThat(sends.get(i)).as("send " + (i + 1)).isEqualTo(wire(direct.sends().get(i)));
        }
        Reply.Transfer t = direct.transfer().orElseThrow();
        JsonNode gotTransfer = first.get("transfer");
        assertThat(gotTransfer.get("kind").asString()).isEqualTo(t.kind().name());
        assertThat(Optional.ofNullable(gotTransfer.get("program")).map(JsonNode::asString)).isEqualTo(t.program());
        assertThat(Optional.ofNullable(gotTransfer.get("transactionId")).map(JsonNode::asString)).isEqualTo(t.transactionId());

        // what the scenario states
        JsonNode tr = then.get("transfer");
        assertThat(gotTransfer.get("kind").asString()).isEqualTo(tr.get("kind").asString());
        if (tr.has("transid")) {
            assertThat(gotTransfer.get("transactionId").asString()).isEqualTo(tr.get("transid").asString());
        }
        if (tr.has("program")) {
            assertThat(gotTransfer.get("program").asString()).isEqualTo(tr.get("program").asString());
            // a successful sign-on reaches the menu program it XCTLs to, in the same task
            JsonNode menu = r.get("programs").get(1);
            assertThat(menu.get("program").asString()).isEqualTo(tr.get("program").asString());
            assertThat(menu.get("installed").asBoolean()).isTrue();
            assertThat(r.get("end").get("kind").asString()).isEqualTo("RETURN");
        }
        List<JsonNode> own = sends.subList(0, direct.sends().size());
        if (then.has("screen")) {
            JsonNode want = then.get("screen");
            JsonNode screen = own.reversed().stream().filter(x -> x.get("type").asString().equals("map")).findFirst().orElseThrow();
            assertThat(screen.get("map").asString()).isEqualTo(want.get("map").asString());
            assertThat(screen.get("mapset").asString()).isEqualTo(want.get("mapset").asString());
            for (Map.Entry<String, String> f : strings(want.get("fields")).entrySet()) {
                assertThat(screen.get("fields").get(f.getKey()).asString()).as("field " + f.getKey()).isEqualTo(f.getValue());
            }
            if (want.has("cursor")) {
                assertThat(screen.get("cursor").asString()).isEqualTo(want.get("cursor").asString());
            }
            List<String> options = new ArrayList<>();
            screen.get("options").values().forEach(o -> options.add(o.asString()));
            for (String o : List.of("erase", "alarm", "freekb")) {
                if (want.has(o)) {
                    assertThat(options.contains(o.toUpperCase())).as("option " + o).isEqualTo(want.get(o).asBoolean());
                }
            }
        }
        if (then.has("output_contains")) {
            List<String> texts = own.stream().filter(x -> x.get("type").asString().equals("text")).map(x -> x.get("text").asString()).toList();
            for (JsonNode text : then.get("output_contains").values()) {
                assertThat(texts).contains(text.asString());
            }
        }
    }

    /** A send of the program as the API carries it ({@code destination/online/api.yaml}, MapSend and TextSend). */
    JsonNode wire(Reply.Send send) {
        ObjectNode n = json.createObjectNode();
        switch (send) {
            case Reply.Screen m -> {
                n.put("type", "map");
                n.put("mapset", m.mapset());
                n.put("map", m.map());
                ObjectNode f = n.putObject("fields");
                m.fields().forEach(f::put);
                if (m.cursor().isPresent()) {
                    n.put("cursor", m.cursor().get());
                } else {
                    n.putNull("cursor");
                }
                List<String> order = List.of("ERASE", "ERASEAUP", "ALARM", "FREEKB", "DATAONLY", "MAPONLY", "CURSOR");
                order.stream().filter(m.options()::contains).forEach(n.putArray("options")::add);
                if (!n.has("options")) {
                    n.putArray("options");
                }
            }
            case Reply.Text t -> {
                n.put("type", "text");
                n.put("text", t.text());
                List<String> order = List.of("ERASE", "ERASEAUP", "ALARM", "FREEKB", "DATAONLY", "MAPONLY", "CURSOR");
                var a = n.putArray("options");
                order.stream().filter(t.options()::contains).forEach(a::add);
            }
        }
        return n;
    }

    /** USRSEC as the scenario gives it ({@code given.data}): emptied, then its records, each field padded to its length. */
    static void usrsec(JsonNode data) {
        JdbcTemplate jdbc = ProductDatabase.jdbc();
        jdbc.execute("TRUNCATE users.usrsec");
        if (data == null) {
            return;
        }
        // SEC-USER-DATA, legacy/app/cpy/CSUSR01Y.cpy:17-23
        Map<String, Integer> lengths = new LinkedHashMap<>();
        lengths.put("SEC-USR-ID", 8);
        lengths.put("SEC-USR-FNAME", 20);
        lengths.put("SEC-USR-LNAME", 20);
        lengths.put("SEC-USR-PWD", 8);
        lengths.put("SEC-USR-TYPE", 1);
        lengths.put("SEC-USR-FILLER", 23);
        for (JsonNode row : data.values()) {
            assertThat(row.get("store").asString()).isEqualTo("USRSEC");
            if (row.path("absent").asBoolean(false)) {
                continue;
            }
            Map<String, String> f = strings(row.get("fields"));
            List<String> columns = new ArrayList<>();
            List<Object> values = new ArrayList<>();
            lengths.forEach((name, len) -> {
                columns.add(name.toLowerCase().replace('-', '_'));
                String v = f.getOrDefault(name, "");
                values.add(v + " ".repeat(Math.max(0, len - v.length())));
            });
            jdbc.update("INSERT INTO users.usrsec (" + String.join(", ", columns) + ") VALUES (?, ?, ?, ?, ?, ?)", values.toArray());
        }
    }

    // ------------------------------------------------------------------------------------------- pseudo-conversation

    @Test
    void the_terminal_keeps_the_transaction_of_return_transid_and_a_conversation_ended_needs_one_typed() throws Exception {
        usrsec(null);
        String terminal = open();
        // first entry: EXEC CICS RETURN TRANSID(WS-TRANID 'CC00') COMMAREA(...) (COSGN00C.cbl:98-101, :36)
        JsonNode entry = press(terminal, "ENTER", "CC00", null, Map.of());
        assertThat(entry.get("end").get("nextTransactionId").asString()).isEqualTo("CC00");
        // CICS runs the transaction of RETURN TRANSID whatever is typed (IBM documentation, not the oracle)
        JsonNode again = press(terminal, "PF1", "CM00", "COSGN0A", Map.of());
        assertThat(again.get("transactionId").asString()).isEqualTo("CC00");
        assertThat(again.get("programs").get(0).get("program").asString()).isEqualTo("COSGN00C");
        // PF3: SEND TEXT, then EXEC CICS RETURN with no transaction (scenario pf3-exit; COSGN00C.cbl:162-172)
        JsonNode exit = press(terminal, "PF3", null, "COSGN0A", Map.of());
        assertThat(exit.get("end").get("kind").asString()).isEqualTo("RETURN");
        assertThat(exit.get("end").has("nextTransactionId")).isFalse();
        // the conversation ended: the next key needs a transaction typed
        post("/api/terminals/" + terminal + "/keys", Map.of("aid", "ENTER"), 400);
        assertThat(press(terminal, "ENTER", "CC00", null, Map.of()).get("programs").get(0).get("program").asString()).isEqualTo("COSGN00C");
        delete("/api/terminals/" + terminal, 204);
        post("/api/terminals/" + terminal + "/keys", Map.of("aid", "ENTER", "transactionId", "CC00"), 404);
    }

    // ------------------------------------------------------------------------------------------- one unit of work per task

    /** A stand-in program: writes a USRSEC record, sends a text, puts messages, then ends as told. */
    static OnlineProgram standIn(String name, String userId, Reply.Transfer transfer, boolean abend) {
        return new OnlineProgram() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public Reply handle(Task task) {
                new JdbcTemplate(task.database()).update("INSERT INTO users.usrsec (sec_usr_id, sec_usr_fname, sec_usr_lname, sec_usr_pwd, "
                        + "sec_usr_type, sec_usr_filler) VALUES (?, ?, ?, ?, ?, ?)", userId, " ".repeat(20), " ".repeat(20), "PASSWORD", "U", " ".repeat(23));
                Reply reply = new Reply(List.of(new Reply.Text("written " + userId, Set.of("ERASE"))), Optional.of(transfer), Map.of(),
                        List.of(new Reply.Message("JOBS", userId + " 1"), new Reply.Message("JOBS", userId + " 2")), 0);
                if (abend) {
                    throw new Abend("ABCD", 0, reply);
                }
                return reply;
            }
        };
    }

    Region regionWith(Map<String, OnlineProgram> installed) {
        return new Region(Csd.installed(), n -> Optional.ofNullable(installed.get(n)), ProductDatabase.dataSource(), fileStates,
                queues, Clock.fixed(SCENARIO_CLOCK, ZoneOffset.UTC));
    }

    int usrsecRows(String userId) {
        return ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM users.usrsec WHERE sec_usr_id = ?", Integer.class, userId);
    }

    List<String> drain(String queue, long timeoutMillis) {
        jms.setReceiveTimeout(timeoutMillis);
        List<String> out = new ArrayList<>();
        for (Object m = jms.receiveAndConvert(queue); m != null; m = jms.receiveAndConvert(queue)) {
            out.add((String) m);
        }
        return out;
    }

    @Test
    void a_task_that_ends_normally_commits_and_then_puts_its_messages_in_order() {
        usrsec(null);
        drain("JOBS", 500);
        Region region = regionWith(Map.of("COSGN00C", standIn("COSGN00C", "UOWOK001",
                new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of("CC00")), false)));
        Region.Outcome o = region.run("CC00", Optional.empty(), new Task.KeyPressed(Aid.ENTER, Optional.empty(), Map.of()));
        assertThat(o.end().kind()).isEqualTo(Region.EndKind.RETURN);
        assertThat(usrsecRows("UOWOK001")).isEqualTo(1);
        // the transient-data queue JOBS (CORPT00C.cbl:517-518) is a queue of the broker; decisions I5, S13
        assertThat(drain("JOBS", 10_000)).containsExactly("UOWOK001 1", "UOWOK001 2");
    }

    @Test
    void a_task_that_abends_is_rolled_back_puts_nothing_and_still_shows_what_it_sent() {
        usrsec(null);
        drain("JOBS", 500);
        Region region = regionWith(Map.of("COSGN00C", standIn("COSGN00C", "UOWAB001",
                new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of("CC00")), true)));
        Region.Outcome o = region.run("CC00", Optional.empty(), new Task.KeyPressed(Aid.ENTER, Optional.empty(), Map.of()));
        assertThat(o.end().kind()).isEqualTo(Region.EndKind.ABEND);
        assertThat(o.end().abendCode()).contains("ABCD");
        assertThat(o.sends()).containsExactly(new Reply.Text("written UOWAB001", Set.of("ERASE")));   // PC8
        assertThat(usrsecRows("UOWAB001")).isZero();                                                 // S13
        assertThat(drain("JOBS", 2_000)).isEmpty();
    }

    @Test
    void an_xctl_carries_the_commarea_into_the_same_task_and_a_program_not_installed_there_rolls_it_all_back() {
        usrsec(null);
        drain("JOBS", 500);
        List<Optional<Map<String, String>>> received = new ArrayList<>();
        OnlineProgram second = new OnlineProgram() {
            @Override
            public String name() {
                return "COMEN01C";
            }

            @Override
            public Reply handle(Task task) {
                received.add(task.commarea());
                assertThat(task.transactionId()).isEqualTo("CC00");   // EIBTRNID stays the transaction of the task
                return new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of("NOTINST"), Optional.empty())),
                        Map.of(), List.of(), 0);
            }
        };
        OnlineProgram first = new OnlineProgram() {
            @Override
            public String name() {
                return "COSGN00C";
            }

            @Override
            public Reply handle(Task task) {
                Reply written = standIn("COSGN00C", "UOWXC001", new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty()), false)
                        .handle(task);
                return new Reply(written.sends(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of("COMEN01C"), Optional.empty())),
                        Map.of("CDEMO-USER-ID", "UOWXC001"), written.messages(), 0);
            }
        };
        Region region = regionWith(Map.of("COSGN00C", first, "COMEN01C", second));
        Region.Outcome o = region.run("CC00", Optional.empty(), new Task.KeyPressed(Aid.ENTER, Optional.empty(), Map.of()));
        assertThat(received).containsExactly(Optional.of(Map.of("CDEMO-USER-ID", "UOWXC001")));
        assertThat(o.programs()).extracting(Region.ProgramRun::program).containsExactly("COSGN00C", "COMEN01C", "NOTINST");
        assertThat(o.end().kind()).isEqualTo(Region.EndKind.ABEND);
        assertThat(o.end().abendCode()).contains("AEI0");   // PGMIDERR not handled (IBM documentation)
        assertThat(usrsecRows("UOWXC001")).isZero();
        assertThat(drain("JOBS", 2_000)).isEmpty();
    }

    /** The USRSEC record of a user, written as a program would and outside any task. */
    static void writeUser(String userId) {
        ProductDatabase.jdbc().update("INSERT INTO users.usrsec (sec_usr_id, sec_usr_fname, sec_usr_lname, sec_usr_pwd, sec_usr_type, "
                + "sec_usr_filler) VALUES (?, ?, ?, ?, ?, ?)", userId, " ".repeat(20), " ".repeat(20), "PASSWORD", "U", " ".repeat(23));
    }

    /** A stand-in that writes one user, issues SYNCPOINT or SYNCPOINT ROLLBACK, writes another, then ends as told. */
    static OnlineProgram syncpointStandIn(String before, boolean rollback, String after, boolean abend) {
        return new OnlineProgram() {
            @Override
            public String name() {
                return "COSGN00C";
            }

            @Override
            public Reply handle(Task task) {
                writeUser(before);   // on the thread of the task, through the same DataSource: inside its unit of work
                if (rollback) {
                    task.unitOfWork().rollback();   // EXEC CICS SYNCPOINT ROLLBACK (COACTUPC.cbl:4100)
                } else {
                    task.unitOfWork().commit();     // EXEC CICS SYNCPOINT (COACTUPC.cbl:953)
                }
                writeUser(after);
                Reply reply = new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty())),
                        Map.of(), List.of(), 0);
                if (abend) {
                    throw new Abend("ABCD", 0, reply);
                }
                return reply;
            }
        };
    }

    @Test
    void a_syncpoint_rollback_undoes_what_the_task_wrote_and_the_task_goes_on() {
        usrsec(null);
        Region region = regionWith(Map.of("COSGN00C", syncpointStandIn("UOWRB001", true, "UOWRB002", false)));
        Region.Outcome o = region.run("CC00", Optional.empty(), new Task.KeyPressed(Aid.ENTER, Optional.empty(), Map.of()));
        assertThat(o.end().kind()).isEqualTo(Region.EndKind.RETURN);
        assertThat(usrsecRows("UOWRB001")).isZero();       // backed out by SYNCPOINT ROLLBACK (S13)
        assertThat(usrsecRows("UOWRB002")).isEqualTo(1);   // the task went on and ended normally: committed
    }

    @Test
    void a_syncpoint_makes_the_work_so_far_durable_and_an_abend_after_it_backs_out_only_what_follows() {
        usrsec(null);
        Region region = regionWith(Map.of("COSGN00C", syncpointStandIn("UOWSP001", false, "UOWSP002", true)));
        Region.Outcome o = region.run("CC00", Optional.empty(), new Task.KeyPressed(Aid.ENTER, Optional.empty(), Map.of()));
        assertThat(o.end().kind()).isEqualTo(Region.EndKind.ABEND);
        assertThat(usrsecRows("UOWSP001")).isEqualTo(1);   // committed at SYNCPOINT (S13)
        assertThat(usrsecRows("UOWSP002")).isZero();       // after it: backed out by the abend
    }

    // ------------------------------------------------------------------------------------------- a closed file seen by a program

    /**
     * While CLOSEFIL has closed USRSEC, a sign-on with a user and password that would succeed gets the answer of the
     * WHEN OTHER branch of READ-USER-SEC-FILE (NOTOPEN is neither 0 nor 13, {@code COSGN00C.cbl:250-256}): the screen of
     * scenario {@code usrsec-read-other-error}. Once OPENFIL has reopened it, the same key signs on as scenario
     * {@code ordinary-user-login} says. Both expected values are read from the scenarios; the credentials and data are
     * those of {@code ordinary-user-login}.
     */
    @Test
    void a_sign_on_while_closefil_has_closed_usrsec_is_refused_as_cosgn00c_refuses_a_read_that_fails() throws Exception {
        Map<String, JsonNode> byId = new LinkedHashMap<>();
        scenariosOf("COSGN00C").forEach(s -> byId.put(s.get("id").asString(), s));
        JsonNode login = byId.get("ordinary-user-login");
        JsonNode refused = byId.get("usrsec-read-other-error").get("then");
        usrsec(login.get("given").get("data"));
        Map<String, String> fields = strings(login.get("when").get("fields"));
        String map = login.get("when").get("map").asString();
        String closeUsrsec = cemt("CLOSEFIL").stream().filter(c -> fileOf(c).equals("USRSEC")).findFirst().orElseThrow();
        String openUsrsec = cemt("OPENFIL").stream().filter(c -> fileOf(c).equals("USRSEC")).findFirst().orElseThrow();

        String terminal = open();
        press(terminal, "ENTER", "CC00", null, Map.of());
        JsonNode r;
        try {
            assertThat(post("/api/operator/commands", Map.of("command", closeUsrsec), 200).get("open").asBoolean()).isFalse();
            r = press(terminal, login.get("when").get("aid").asString(), null, map, fields);
        } finally {
            post("/api/operator/commands", Map.of("command", openUsrsec), 200);
        }
        assertThat(r.get("programs")).hasSize(1);
        JsonNode transfer = r.get("programs").get(0).get("transfer");
        assertThat(transfer.get("kind").asString()).isEqualTo(refused.get("transfer").get("kind").asString());
        assertThat(transfer.get("transactionId").asString()).isEqualTo(refused.get("transfer").get("transid").asString());
        JsonNode screen = null;
        for (JsonNode send : r.get("sends").values()) {
            if (send.get("type").asString().equals("map")) {
                screen = send;
            }
        }
        assertThat(screen).as("a map was sent").isNotNull();
        assertThat(screen.get("map").asString()).isEqualTo(refused.get("screen").get("map").asString());
        assertThat(screen.get("fields").get("ERRMSG").asString()).isEqualTo(refused.get("screen").get("fields").get("ERRMSG").asString());
        assertThat(screen.get("cursor").asString()).isEqualTo(refused.get("screen").get("cursor").asString());

        // reopened: the same key signs on (ordinary-user-login: XCTL to the menu)
        JsonNode again = press(terminal, login.get("when").get("aid").asString(), null, map, fields);
        JsonNode t = again.get("programs").get(0).get("transfer");
        assertThat(t.get("kind").asString()).isEqualTo(login.get("then").get("transfer").get("kind").asString());
        assertThat(t.get("program").asString()).isEqualTo(login.get("then").get("transfer").get("program").asString());
        delete("/api/terminals/" + terminal, 204);
    }

    // ------------------------------------------------------------------------------------------- HTTP

    String open() throws Exception {
        return post("/api/terminals", Map.of(), 201).get("terminalId").asString();
    }

    JsonNode press(String terminal, String aid, String transactionId, String map, Map<String, String> fields) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("aid", aid);
        if (transactionId != null) {
            body.put("transactionId", transactionId);
        }
        if (map != null) {
            body.put("map", map);
        }
        body.put("fields", fields);
        return post("/api/terminals/" + terminal + "/keys", body, 200);
    }

    JsonNode get(String path) throws Exception {
        HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(r.statusCode()).as(path + ": " + r.body()).isEqualTo(200);
        return json.readTree(r.body());
    }

    JsonNode post(String path, Object body, int status) throws Exception {
        HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(r.statusCode()).as(path + ": " + r.body()).isEqualTo(status);
        return r.body().isEmpty() ? json.createObjectNode() : json.readTree(r.body());
    }

    void delete(String path, int status) throws Exception {
        HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).DELETE().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(r.statusCode()).as(path).isEqualTo(status);
    }
}
