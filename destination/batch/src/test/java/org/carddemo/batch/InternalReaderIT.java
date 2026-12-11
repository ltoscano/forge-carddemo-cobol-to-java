package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.intrdr.InternalReader;
import org.carddemo.batch.intrdr.InternalReader.Submission;
import org.carddemo.batch.intrdr.JobsQueue;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.batch.jcl.Step;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.runner.StepResult;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.activemq.ArtemisContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The internal reader (unit batch-internal-reader, issue #59), on the real database and a real broker.
 *
 * <p>Oracle, never the implementation (decision I16): the records CORPT00C writes to the queue JOBS as its scenarios
 * state them ({@code tests/scenarios/CORPT00C/scenarios.json}, read by this test), put on the queue as the region puts
 * the messages of a task that committed (one text message per record, one transaction: unit online-gateway); the job
 * those records form, TRANREPT ({@code legacy/app/proc/TRANREPT.prc}) with the dates of the records
 * ({@code CORPT00C.cbl:100-121}), whose outputs for the dates 2022-01-01 to 2022-07-06 are the recording
 * {@code references/cases/CBTRN03C/tranrept-chain} (the one {@code JobRunnerIT} compares TRANREPT with); the report
 * header that shows the dates of DATEPARM ({@code legacy/app/cpy/CVTRA07Y.cpy:10-13}, {@code CBTRN03C.cbl:277-278});
 * and {@code legacy/app/jcl/INTRDRJ1.JCL:17-18} (a member copied to the internal reader is run), with what INTRDRJ1
 * and INTRDRJ2 copy ({@code INTRDRJ1.JCL:8-11}, {@code INTRDRJ2.JCL:9-12}).
 */
@SpringBootTest
@Testcontainers
class InternalReaderIT {

    static final CodePage EBCDIC = CodePage.CP037;
    static final TableMap MAP = TableMap.fromResource();
    static final String HLQ = "AWS.M2.CARDDEMO.";
    static final Path DATASETS = JobRunnerIT.temporaryFolder("intrdr");
    static final long WAIT_S = 180;

    @Container
    @ServiceConnection
    static ArtemisContainer artemis = new ArtemisContainer(ServiceImages.artemis());

    @TestConfiguration
    static class Database {

        @Bean
        DataSource dataSource() {
            return ProductDatabase.dataSource();
        }

        @Bean
        Clock clock() {
            return JobRunnerIT.POSTTRAN_CLOCK;
        }
    }

    @DynamicPropertySource
    static void folders(DynamicPropertyRegistry registry) {
        registry.add("carddemo.batch.datasets", DATASETS::toString);
        registry.add("carddemo.batch.spool", () -> DATASETS.resolve(".spool").toString());
    }

    @Autowired
    InternalReader internalReader;

    @Autowired
    JobsQueue jobsQueue;

    @Autowired
    ConnectionFactory connectionFactory;

    @Autowired
    BatchJobs batchJobs;

    @Autowired
    Catalog catalog;

    final JdbcTemplate jdbc = ProductDatabase.jdbc();
    final TableRecords records = new TableRecords(jdbc);
    static final BlockingQueue<Submission> READ = new LinkedBlockingQueue<>();
    static boolean listening;

    @BeforeEach
    void start() {
        MAP.tables().forEach(t -> jdbc.execute("TRUNCATE " + t.qualifiedName()));
        if (!listening) {
            internalReader.addListener(READ::add);
            listening = true;
        }
        READ.clear();
        jobsQueue.start();
    }

    // ------------------------------------------------------------------------------------------ the queue JOBS

    /**
     * The records of scenario {@code yearly-precedes-custom} with the end date 2022-07-06 where CORPT00C places the end
     * date (FILLER-1 to FILLER-3, {@code CORPT00C.cbl:103-121}; the scenario has 2022-12-31 there), put on JOBS: the job
     * TRNRPT00 runs the steps of procedure TRANREPT, and its outputs are those of the recording for 2022-01-01 to
     * 2022-07-06: the backup is the master, the daily file is {@code tranrept-chain/TRANFILE}, the report is
     * {@code outputs/TRANREPT}, the job log of CBTRN03C is {@code sysout.txt}, every step ends with 0
     * ({@code result.json} "exit": 0). The DATEPARM of the recording is the dates of the records
     * ({@code tranrept-chain/DATEPARM}: "2022-01-01 2022-07-06").
     */
    @Test
    void a_report_job_written_to_JOBS_runs_TRANREPT_with_its_dates() throws Exception {
        Path chain = references().resolve("cases/CBTRN03C/tranrept-chain");
        Path master = loadReportTables();
        List<String> cards = scenarioRecords("yearly-precedes-custom").stream().map(c -> c.replace("2022-12-31", "2022-07-06")).toList();
        assertThat(String.join("\n", cards)).contains("PARM-END-DATE,C'2022-07-06'", "2022-01-01 2022-07-06");
        assertThat(EBCDIC.decode(bytes(chain.resolve("DATEPARM"))).strip()).isEqualTo("2022-01-01 2022-07-06");

        put(cards);
        Submission s = next();
        JobResult result = s.result().get(WAIT_S, TimeUnit.SECONDS);

        assertThat(s.source()).isEqualTo("queue JOBS");
        assertThat(s.job()).isEqualTo("TRNRPT00");                          // CORPT00C.cbl:83, the JOB statement
        assertThat(s.cards()).containsExactlyElementsOf(cards.subList(0, 16));   // /*EOF ends the job, CORPT00C.cbl:124
        assertThat(result.job()).isEqualTo("TRNRPT00");
        assertThat(result.steps()).extracting(StepResult::step)
                .containsExactly("STEP10.STEP01R.PRC001", "STEP10.STEP05R", "STEP10.STEP10R");   // TRANREPT.prc:21, 35, 57
        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(bytes(latest(HLQ + "TRANSACT.BKUP"))).isEqualTo(bytes(master));
        assertThat(bytes(latest(HLQ + "TRANSACT.DALY"))).isEqualTo(bytes(chain.resolve("TRANFILE")));
        assertThat(bytes(latest(HLQ + "TRANREPT"))).isEqualTo(bytes(chain.resolve("outputs/TRANREPT")));
        assertThat(result.step("STEP10.STEP10R").log()).containsExactlyElementsOf(JobRunnerIT.sysout(chain));
    }

    /**
     * The records of scenario {@code yearly-precedes-custom} as they are (2022-01-01 to 2022-12-31): every transaction of
     * the master is of 2022-06-10 (checked here on the master), so the daily file is still {@code tranrept-chain/TRANFILE};
     * the report is the recording's with the end date of the records in every header (REPT-END-DATE,
     * {@code CVTRA07Y.cpy:13}, moved from DATEPARM at {@code CBTRN03C.cbl:278}): the dates reach SORT and CBTRN03C from
     * the records, not from the procedure.
     */
    @Test
    void the_dates_of_the_records_are_those_the_job_runs_with() throws Exception {
        Path chain = references().resolve("cases/CBTRN03C/tranrept-chain");
        Path master = loadReportTables();
        byte[] m = bytes(master);
        for (int r = 0; r < m.length; r += 350) {
            assertThat(EBCDIC.decode(Arrays.copyOfRange(m, r + 304, r + 314))).isEqualTo("2022-06-10");
        }
        List<String> cards = scenarioRecords("yearly-precedes-custom");

        put(cards);
        JobResult result = next().result().get(WAIT_S, TimeUnit.SECONDS);

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(bytes(latest(HLQ + "TRANSACT.DALY"))).isEqualTo(bytes(chain.resolve("TRANFILE")));
        byte[] expected = replaceAll(bytes(chain.resolve("outputs/TRANREPT")), EBCDIC.encode("to 2022-07-06"), EBCDIC.encode("to 2022-12-31"));
        assertThat(expected).isNotEqualTo(bytes(chain.resolve("outputs/TRANREPT")));
        assertThat(bytes(latest(HLQ + "TRANREPT"))).isEqualTo(expected);
    }

    /**
     * Scenario {@code tdq-failure-after-written-prefix}: the task wrote two records, then the third write failed, and the
     * task ended with RETURN, so its two records reach the queue (unit online-gateway: the messages of a task that ended
     * normally are put). They are a job with no EXEC statement, ended by the JOB statement of the next job (scenario
     * {@code monthly-december-year-rollover}): the first is rejected and reported, never run; the second runs with the
     * dates of its records in SYMNAMES and DATEPARM ({@code CORPT00C.cbl:100-121}).
     */
    @Test
    void the_records_of_a_failed_task_are_rejected_and_the_next_job_runs() throws Exception {
        List<String> prefix = scenarioRecords("tdq-failure-after-written-prefix");
        List<String> december = scenarioRecords("monthly-december-year-rollover");
        assertThat(prefix).hasSize(2);

        put(prefix);
        put(december);
        Submission rejected = next();
        Submission ran = next();

        assertThat(rejected.job()).isEqualTo("TRNRPT00");
        assertThat(rejected.cards()).containsExactlyElementsOf(prefix);
        assertThat(rejected.definition()).isEmpty();
        assertThat(rejected.rejection()).hasValueSatisfying(r -> assertThat(r).contains("no EXEC statement"));
        assertThat(rejected.result()).isCompletedExceptionally();
        assertThat(spoolOf("TRNRPT00")).anySatisfy(l -> assertThat(l).contains("REJECTED BY THE INTERNAL READER"));

        assertThat(ran.rejection()).isEmpty();
        List<Step> steps = ran.definition().orElseThrow().steps();
        assertThat(steps).extracting(Step::qualifiedName).containsExactly("STEP10.STEP01R.PRC001", "STEP10.STEP05R", "STEP10.STEP10R");
        assertThat(cards(steps.get(1), "SYMNAMES")).containsExactlyElementsOf(december.subList(8, 12));
        assertThat(cards(steps.get(2), "DATEPARM")).containsExactly(december.get(14));
        assertThat(december.get(14)).startsWith("2022-12-01 2022-12-31");
        assertThat(ran.result().get(WAIT_S, TimeUnit.SECONDS).steps()).hasSize(3);
    }

    /**
     * A job that is not defined is rejected and reported, never guessed: the job of CORPT00C calling a procedure that
     * does not exist (put on the queue: the next job on the queue is still read), INTRDRJ2 under another job name, and
     * INTRDRJ2 with a DD statement its JCL does not have. None runs: no Spring Batch job has their names.
     */
    @Test
    void a_job_that_is_not_defined_is_rejected_and_not_run() throws Exception {
        List<String> unknownProcedure = scenarioRecords("monthly-december-year-rollover").stream()
                .map(c -> c.replace("PROC=TRANREPT", "PROC=TRANREPX").replace("//TRNRPT00 ", "//TRNRPTX9 ")).toList();
        put(unknownProcedure);
        Submission s = next();
        assertThat(s.job()).isEqualTo("TRNRPTX9");
        assertThat(s.rejection()).hasValueSatisfying(r -> assertThat(r).contains("procedure TRANREPX"));

        List<String> member = member("app/jcl/INTRDRJ2.JCL");
        List<String> renamed = new ArrayList<>(member);
        renamed.set(0, card(member.get(0).replace("//INTRDRJ2 ", "//INTRDRJ9 ")));
        List<String> extraDd = new ArrayList<>(member);
        extraDd.add(10, card("//EXTRA DD DSN=AWS.M2.CARDEMO.FTP.TEST,DISP=SHR"));

        String count = "SELECT count(*) FROM batch_metadata.batch_job_instance WHERE job_name = 'INTRDRJ2'";
        int intrdrj2Before = jdbc.queryForObject(count, Integer.class);
        List<Submission> read = internalReader.read("test", Stream.concat(renamed.stream(), extraDd.stream()).toList());

        assertThat(read).hasSize(2);
        assertThat(read.get(0).rejection()).hasValueSatisfying(r -> assertThat(r).contains("INTRDRJ9 is not a job this runner defines"));
        assertThat(read.get(1).job()).isEqualTo("INTRDRJ2");
        assertThat(read.get(1).rejection()).hasValueSatisfying(r -> assertThat(r).contains("DD statement"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM batch_metadata.batch_job_instance WHERE job_name IN ('TRNRPTX9', 'INTRDRJ9')",
                Integer.class)).isZero();
        assertThat(internalReader.awaitIdle(java.time.Duration.ofSeconds(WAIT_S))).isTrue();
        assertThat(jdbc.queryForObject(count, Integer.class)).isEqualTo(intrdrj2Before);
    }

    // --------------------------------------------------------------------------- the INTRDR output of a step

    /**
     * INTRDRJ1: its REPRO copies FTP.TEST into FTP.TEST.BKUP ({@code INTRDRJ1.JCL:8-11}), then IEBGENER copies member
     * INTRDRJ2 of the JCL library to the internal reader ({@code :17-18}), which runs it: INTRDRJ2's REPRO copies
     * FTP.TEST.BKUP into FTP.TEST.BKUP.INTRDR ({@code INTRDRJ2.JCL:9-12}). Both outputs are FTP.TEST's records. The
     * member is the JCL of the legacy, one card per line, 80 bytes in code page 037.
     */
    @Test
    void a_job_copied_to_the_internal_reader_by_a_step_is_run() throws Exception {
        byte[] test = concat(EBCDIC.encode(card("FIRST RECORD OF FTP.TEST")), EBCDIC.encode(card("SECOND RECORD")),
                EBCDIC.encode(card("THIRD RECORD")));
        write(DATASETS.resolve("AWS.M2.CARDEMO.FTP.TEST"), test);
        write(DATASETS.resolve("AWS.M2.CARDEMO.FTP.TEST.BKUP"), new byte[0]);
        write(DATASETS.resolve("AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR"), new byte[0]);
        List<String> member = member("app/jcl/INTRDRJ2.JCL");
        write(DATASETS.resolve(HLQ + "JCL(INTRDRJ2)"), concat(member.stream().map(EBCDIC::encode).toArray(byte[][]::new)));

        JobExecution execution = batchJobs.launch("INTRDRJ1");
        JobResult first = batchJobs.result(execution.getId());
        Submission s = next();
        JobResult second = s.result().get(WAIT_S, TimeUnit.SECONDS);

        assertThat(first.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000");
        assertThat(s.source()).isEqualTo("INTRDRJ1.STEP01.SYSUT2");
        assertThat(s.cards()).containsExactlyElementsOf(member);
        assertThat(second.job()).isEqualTo("INTRDRJ2");
        assertThat(second.steps()).extracting(StepResult::step, StepResult::exitCode)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("IDCAMS", "CC 0000"));
        assertThat(bytes(DATASETS.resolve("AWS.M2.CARDEMO.FTP.TEST.BKUP"))).isEqualTo(test);
        assertThat(bytes(DATASETS.resolve("AWS.M2.CARDEMO.FTP.TEST.BKUP.INTRDR"))).isEqualTo(test);
    }

    // ------------------------------------------------------------------------------------------------ helpers

    /** The tables TRANREPT reads, as {@code JobRunnerIT} loads them for the recording; returns the master. */
    Path loadReportTables() throws IOException {
        Path master = references().resolve("cases/CBTRN02C/posttran-step15/outputs/TRANFILE");
        load(HLQ + "TRANSACT.VSAM.KSDS", master);
        load(HLQ + "CARDXREF.VSAM.KSDS", JobRunnerIT.legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS"));
        load(HLQ + "TRANTYPE.VSAM.KSDS", JobRunnerIT.legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANTYPE.PS"));
        load(HLQ + "TRANCATG.VSAM.KSDS", JobRunnerIT.legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANCATG.PS"));
        return master;
    }

    /** The records a scenario of CORPT00C states written to JOBS. */
    static List<String> scenarioRecords(String id) throws IOException {
        JsonNode root = JsonMapper.builder().build().readTree(Files.readString(scenarios().resolve("scenarios/CORPT00C/scenarios.json")));
        for (JsonNode s : root.get("scenarios")) {
            if (s.get("id").asString().equals(id)) {
                for (JsonNode m : s.get("then").get("messages")) {
                    if (m.get("queue").asString().equals("JOBS")) {
                        List<String> out = new ArrayList<>();
                        m.get("records").forEach(r -> out.add(r.asString()));
                        return out;
                    }
                }
            }
        }
        throw new IllegalStateException("no scenario " + id + " writing to JOBS");
    }

    /** Puts the records on JOBS as the region puts the messages of one task: text messages, one transaction. */
    void put(List<String> cards) throws JMSException {
        try (Connection c = connectionFactory.createConnection()) {
            Session session = c.createSession(true, Session.SESSION_TRANSACTED);
            MessageProducer producer = session.createProducer(session.createQueue(JobsQueue.QUEUE));
            for (String card : cards) {
                producer.send(session.createTextMessage(card));
            }
            session.commit();
        }
    }

    static Submission next() throws InterruptedException {
        Submission s = READ.poll(WAIT_S, TimeUnit.SECONDS);
        assertThat(s).as("a job read by the internal reader").isNotNull();
        return s;
    }

    static List<String> cards(Step step, String dd) {
        return step.dd(dd).orElseThrow().parts().stream().map(p -> (Dd.InStream) p).flatMap(p -> p.cards().stream()).toList();
    }

    /** The lines of a member of the legacy, each a card of 80 characters. */
    static List<String> member(String relative) throws IOException {
        return Files.readAllLines(JobRunnerIT.legacy(relative), StandardCharsets.ISO_8859_1).stream().map(InternalReaderIT::card).toList();
    }

    static String card(String text) {
        String t = text.stripTrailing();
        return t + " ".repeat(80 - t.length());
    }

    static List<String> spoolOf(String job) throws IOException {
        Path dir = DATASETS.resolve(".spool").resolve(job);
        List<String> lines = new ArrayList<>();
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path p : files.filter(f -> f.getFileName().toString().equals("JOBLOG.txt")).toList()) {
                lines.addAll(Files.readAllLines(p));
            }
        }
        return lines;
    }

    static byte[] replaceAll(byte[] data, byte[] from, byte[] to) {
        byte[] out = data.clone();
        for (int i = 0; i + from.length <= out.length; i++) {
            if (Arrays.equals(out, i, i + from.length, from, 0, from.length)) {
                System.arraycopy(to, 0, out, i, to.length);
            }
        }
        return out;
    }

    Table table(String dsn) {
        return MAP.tables().stream().filter(t -> t.entity().equals(dsn)).findFirst().orElseThrow();
    }

    void load(String dsn, Path file) throws IOException {
        records.load(table(dsn), file);
    }

    Path latest(String base) {
        return catalog.generation(base, catalog.latestGeneration(base));
    }

    static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) {
            out.writeBytes(p);
        }
        return out.toByteArray();
    }

    static byte[] bytes(Path p) throws IOException {
        return Files.readAllBytes(p);
    }

    static void write(Path p, byte[] data) throws IOException {
        Files.createDirectories(p.getParent());
        Files.write(p, data);
    }

    static Path references() {
        return JobRunnerIT.references();
    }

    static Path scenarios() {
        String v = System.getenv("SCENARIOS_DIR");
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("SCENARIOS_DIR is not set: run the tests with 'docker compose --profile test run --rm test'");
        }
        return Path.of(v);
    }
}
