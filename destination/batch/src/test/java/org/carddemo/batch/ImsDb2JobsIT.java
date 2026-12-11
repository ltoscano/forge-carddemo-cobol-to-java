package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sql.DataSource;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliPcb;
import org.carddemo.authorizations.data.DliStatus;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.jcl.JobDefinition;
import org.carddemo.batch.jcl.Jobs;
import org.carddemo.batch.jcl.Step;
import org.carddemo.batch.runner.ImsRegion;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.runner.JobRunner;
import org.carddemo.batch.runner.LanguageEnvironment;
import org.carddemo.batch.runner.StepResult;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.StepUnitOfWork;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * The jobs of the IMS and DB2 modules (issue #60, unit batch-jobs-ims-db2), on the real database of the product.
 *
 * <p>Oracle (issue #60), never the implementation: the IMS sample, the unload {@code AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat}
 * (22 roots and 202 children, read here byte by byte: record descriptor word, segment code at offset 4, the segment
 * from offset 39, as decision IMS1 describes the file), put into the database with ISRT before each test; the jobs'
 * own statements, with their lines ({@code legacy/app/app-authorization-ims-db2-mq/jcl/*.JCL},
 * {@code legacy/app/app-transaction-type-db2/jcl/MNTTRDB2.jcl}, {@code TRANEXTR.jcl}); the GSAM DBDs
 * ({@code ims/PASFLDBD.DBD:27}, {@code ims/PADFLDBD.DBD:27}); the rules of the programs the jobs run, with their
 * lines ({@code cbl/CBPAUP0C.cbl}, {@code cbl/PAUDBUNL.CBL}, {@code cbl/PAUDBLOD.CBL}, {@code cbl/DBUNLDGS.CBL},
 * {@code app-transaction-type-db2/cbl/COBTUPDT.cbl}); the rows the DB2 control cards insert
 * ({@code app-transaction-type-db2/ctl/DB2LTTYP.ctl}, {@code DB2LTCAT.ctl}, read here) and the reference files of the
 * legacy ({@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.TRANTYPE.PS}, {@code TRANCATG.PS}). Where an expected value is
 * a choice of this destination and not the legacy's, the test says so.
 */
@SpringBootTest
class ImsDb2JobsIT {

    static final CodePage EBCDIC = CodePage.CP037;
    static final String HLQ = "AWS.M2.CARDDEMO.";
    static final Path DATASETS = JobRunnerIT.temporaryFolder("imsdb2jobs");
    static final String SAMPLE = "app/app-authorization-ims-db2-mq/data/EBCDIC/AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat";
    static final HexFormat HEX = HexFormat.of();
    /** The key of the sample's root whose PA-ACCT-ID is six blanks, the last in key order (decision IMS2). */
    static final String BLANK_KEY = "404040404040";

    /** The roots of the sample, in the order of the unload, and the children of each, by the root's key in hex. */
    static final Map<String, byte[]> ROOTS = new LinkedHashMap<>();
    static final Map<String, List<byte[]>> CHILDREN = new LinkedHashMap<>();

    static {
        try {
            byte[] all = Files.readAllBytes(ProductDatabase.legacy().resolve(SAMPLE));
            String root = null;
            for (int i = 0; i < all.length; ) {
                int length = ((all[i] & 0xFF) << 8) | (all[i + 1] & 0xFF);      // record descriptor word
                int code = all[i + 4];                                          // 1 PAUTSUM0, 2 PAUTDTL1, 0 control
                if (code == 1) {
                    byte[] s = Arrays.copyOfRange(all, i + 39, i + 139);        // BYTES=100, DBPAUTP0.dbd:28
                    root = HEX.formatHex(s, 0, 6);
                    ROOTS.put(root, s);
                    CHILDREN.put(root, new ArrayList<>());
                } else if (code == 2) {
                    CHILDREN.get(root).add(Arrays.copyOfRange(all, i + 39, i + 239));      // BYTES=200, :36
                }
                i += length;
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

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
        registry.add("carddemo.batch.online.url", () -> "");
    }

    @Autowired
    BatchJobs batchJobs;

    final JdbcTemplate jdbc = ProductDatabase.jdbc();
    final Catalog catalog = new Catalog(DATASETS, TableMap.fromResource(), jdbc);
    int runs;

    @BeforeEach
    void loadTheSample() throws IOException {
        jdbc.execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1");
        StepUnitOfWork.run(ProductDatabase.dataSource(), unitOfWork -> {
            DliPcb pcb = Dbpautp0.batch(ProductDatabase.dataSource(), Psb.PSBPAUTB, unitOfWork).pcb();
            for (Map.Entry<String, byte[]> r : ROOTS.entrySet()) {
                assertThat(pcb.insert(Segment.PAUTSUM0, r.getValue())).isEqualTo(DliStatus.OK);
                for (byte[] c : CHILDREN.get(r.getKey())) {
                    assertThat(pcb.insert(Segment.PAUTDTL1, c)).isEqualTo(DliStatus.OK);
                }
            }
            return 0;
        });
        assertThat(ROOTS).hasSize(22);
        assertThat(CHILDREN.values().stream().mapToInt(List::size).sum()).isEqualTo(202);
        for (String dsn : List.of("PAUTDB.ROOT.FILEO", "PAUTDB.CHILD.FILEO", "PAUTDB.ROOT.GSAM", "PAUTDB.CHILD.GSAM",
                "TRANTYPE.PS", "TRANCATG.PS", "IMSDATA.DBPAUTP0")) {
            Files.deleteIfExists(catalog.file(HLQ + dsn));
        }
    }

    // ------------------------------------------------------------------------------------------- the definitions

    /**
     * Every job of the unit is defined, as a Spring Batch job too, with the steps of its JCL; each IMS step runs the
     * program and PSB its PARM names (CBPAUP0J.jcl:24-25, DBPAUTP0.jcl:15-16, LOADPADB.JCL:26-27, UNLDGSAM.JCL:26-27,
     * UNLDPADB.JCL:38-39); the GSAM DDs carry the record of their DBD (PASFLDBD.DBD:27 RECORD=(100), PADFLDBD.DBD:27
     * RECORD=(200), both RECFM=F), the DDs of UNLDGSAM.JCL:36-40.
     */
    @Test
    void every_job_of_the_unit_is_defined_with_the_steps_and_region_of_its_jcl() {
        assertThat(batchJobs.names()).containsSubsequence("CBPAUP0J", "DBPAUTP0", "LOADPADB", "UNLDGSAM", "UNLDPADB",
                "MNTTRDB2", "TRANEXTR");
        assertThat(steps("CBPAUP0J")).containsExactly("STEP01");
        assertThat(steps("DBPAUTP0")).containsExactly("STEPDEL", "UNLOAD");
        assertThat(steps("LOADPADB")).containsExactly("STEP01");
        assertThat(steps("UNLDGSAM")).containsExactly("STEP01");
        assertThat(steps("UNLDPADB")).containsExactly("STEP0", "STEP01");
        assertThat(steps("MNTTRDB2")).containsExactly("STEP1");
        assertThat(steps("TRANEXTR")).containsExactly("STEP10", "STEP20", "STEP30", "STEP40", "STEP50");
        assertThat(region("CBPAUP0J", "STEP01")).isEqualTo(new ImsRegion("BMP", "CBPAUP0C", "PSBPAUTB"));
        assertThat(region("DBPAUTP0", "UNLOAD")).isEqualTo(new ImsRegion("ULU", "DFSURGU0", "DBPAUTP0"));
        assertThat(region("LOADPADB", "STEP01")).isEqualTo(new ImsRegion("BMP", "PAUDBLOD", "PSBPAUTB"));
        assertThat(region("UNLDGSAM", "STEP01")).isEqualTo(new ImsRegion("DLI", "DBUNLDGS", "DLIGSAMP"));
        assertThat(region("UNLDPADB", "STEP01")).isEqualTo(new ImsRegion("DLI", "PAUDBUNL", "PAUTBUNL"));
        Step gsam = Jobs.named("UNLDGSAM").orElseThrow().steps().get(0);
        assertThat(gsam.dd("PASFILOP").orElseThrow().parts()).singleElement()
                .isEqualTo(new org.carddemo.batch.jcl.Dd.DataSet(HLQ + "PAUTDB.ROOT.GSAM", java.util.Optional.empty(),
                        org.carddemo.batch.jcl.Dd.Disp.OLD_KEEP_KEEP, "F", 100));
        assertThat(gsam.dd("PADFILOP").orElseThrow().parts()).singleElement()
                .isEqualTo(new org.carddemo.batch.jcl.Dd.DataSet(HLQ + "PAUTDB.CHILD.GSAM", java.util.Optional.empty(),
                        org.carddemo.batch.jcl.Dd.Disp.OLD_KEEP_KEEP, "F", 200));
    }

    // ------------------------------------------------------------------------------------------------- the purge

    /**
     * CBPAUP0J on the sample without its root whose key is six blanks (see the next test), on 25 October 2023
     * (CURRENT-YYDDD 23298). The control card of the job is {@code 00,00001,00001,Y} (CBPAUP0J.jcl:37), accepted into
     * PRM-INFO X(17) (CBPAUP0C.cbl:98-108, :189), so displayed with one blank after it (:192): expiry 00 days
     * (P-EXPIRY-DAYS numeric, :194-195), so a child is expired when CURRENT-YYDDD - (99999 - PA-AUTH-DATE-9C) >= 0
     * (:280-284); an expired child is deleted (:146-148, DLET :310) after its approved count is taken from the summary
     * in the I/O area (:286-288). A summary whose approved count is then not positive would be deleted (:156-157); on
     * this day none is (computed below from the sample), so the run goes through. The checkpoint frequency '00001'
     * compares as characters with the eight digits of WS-AUTH-SMRY-PROC-CNT (:160): '00000021' is less, so the only
     * checkpoint is the last one (:169), whose commit makes the deletions durable (F9): they are seen from another
     * connection after the job. RETURN-CODE is not set (CC 0000). The step's job log starts with the region the PARM
     * names (a line of this destination).
     */
    @Test
    void cbpaup0j_deletes_the_expired_details_and_commits_them_at_its_checkpoint() {
        jdbc.update("DELETE FROM authorizations.pautsum0 WHERE accntid = decode(?, 'hex')", BLANK_KEY);
        int yyddd = 23298;
        Expiry expiry = expiry(yyddd);
        assertThat(expiry.expired()).as("the day chosen expires some children of the sample").isNotEmpty();
        assertThat(expiry.summariesToDelete()).as("and no summary").isEmpty();

        JobResult result = run("CBPAUP0J", yyddd);

        assertThat(result.steps()).as("%s", result.failure()).extracting(StepResult::exitCode).containsExactly("CC 0000");
        List<String> log = result.step("STEP01").log();
        assertThat(log.get(0)).isEqualTo("DFSRRC00 REGION BMP PROGRAM CBPAUP0C PSB PSBPAUTB");
        assertThat(log).contains("CBPAUP0C PARM RECEIVED :00,00001,00001,Y ", "TODAYS DATE            :23298");
        List<String> remaining = new ArrayList<>(allChildKeys());
        remaining.removeAll(expiry.expired());
        assertThat(childKeysInDatabase()).containsExactlyInAnyOrderElementsOf(remaining);
        assertThat(rootKeysInDatabase()).containsExactlyInAnyOrderElementsOf(
                ROOTS.keySet().stream().filter(k -> !k.equals(BLANK_KEY)).toList());
    }

    /**
     * The same on the whole sample: its last root in key order has six blanks for PA-ACCT-ID (decision IMS2), which
     * CBPAUP0C moves to WS-CURR-APP-ID after its GN (:233). The translation stops the step there, as a data exception
     * would (decision PUD9, a stated difference from z/OS, where that MOVE alone may not trap): the step abends, after
     * the deletions of the other roots, and they are all backed out, as no checkpoint was taken before (F9): the
     * database is as before the job.
     */
    @Test
    void cbpaup0j_on_the_whole_sample_stops_at_the_root_of_blanks_and_backs_out() {
        List<String> before = childKeysInDatabase();
        assertThat(expiry(23298).expired()).isNotEmpty();

        JobResult result = run("CBPAUP0J", 23298);

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("ABEND EXCEPTION");
        assertThat(result.step("STEP01").message()).contains("404040404040");
        assertThat(childKeysInDatabase()).containsExactlyInAnyOrderElementsOf(before);
        assertThat(rootKeysInDatabase()).containsExactlyInAnyOrderElementsOf(ROOTS.keySet());
    }

    /**
     * The same on 26 October 2023 (23299): the children dated 23299 expire too, and the summary of account 5 (one child,
     * approved count 1, the first such root in key order) is then not positive, so CBPAUP0C deletes it (:156-157,
     * :335) after its GNP loop ended with GE. That DLET is refused (DJ: the root is no longer held, decision AU2), which
     * a program of EXEC DLI commands never sees: the BMP abends with U1041 (decisions AUR3, DCS5) and IMS backs out the
     * work since the last checkpoint (F9). No checkpoint was taken before (the only one is at the end, :169), so the
     * children of account 1 deleted before the abend are back: the database is as before the job.
     */
    @Test
    void cbpaup0j_backs_out_everything_since_its_last_checkpoint_when_it_abends() {
        int yyddd = 23299;
        Expiry expiry = expiry(yyddd);
        assertThat(expiry.summariesToDelete()).as("the day chosen makes a summary deletable").isNotEmpty();
        assertThat(expiry.expired()).anyMatch(k -> k.startsWith(firstRootInKeyOrder()));
        List<String> before = childKeysInDatabase();

        JobResult result = run("CBPAUP0J", yyddd);

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("ABEND U1041");
        assertThat(childKeysInDatabase()).containsExactlyInAnyOrderElementsOf(before);
        assertThat(rootKeysInDatabase()).containsExactlyInAnyOrderElementsOf(ROOTS.keySet());
    }

    // --------------------------------------------------------------------------------------- the unload and load

    /**
     * UNLDPADB then LOADPADB give the database back. A first UNLDPADB, before its files exist, ends with a JCL error:
     * STEP0 deletes them with DISP=(OLD,DELETE,DELETE) (UNLDPADB.JCL:33-36), which needs them; STEP01 is bypassed. Once
     * they exist, STEP0 deletes them and STEP01 (PAUDBUNL) writes them again (:48-56): ROOT.FILEO the roots whose
     * PA-ACCT-ID is numeric, in key order, as they are (PAUDBUNL.CBL:222-233), 100 bytes; CHILD.FILEO each child under
     * them, preceded by the root's key, 206 bytes (:230, :270-271; ROOT-SEG-KEY S9(11) COMP-3, :47). Then the database
     * is emptied and LOADPADB (PAUDBLOD) loads it from the two files (PAUDBLOD.CBL:226-247, :277-324): every table holds
     * the rows it held, but for the root whose key is six blanks, which is not numeric (IMS2) and so is not unloaded.
     */
    @Test
    void unldpadb_then_loadpadb_give_the_database_back() throws IOException {
        Map<String, List<String>> before = databaseRows();

        JobResult first = run("UNLDPADB", 23298);
        assertThat(first.steps()).extracting(StepResult::exitCode).containsExactly("JCL ERROR", "FLUSH");

        dataset("PAUTDB.ROOT.FILEO", new byte[0]);
        dataset("PAUTDB.CHILD.FILEO", new byte[0]);
        JobResult unload = run("UNLDPADB", 23298);
        assertThat(unload.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000");
        assertThat(unload.step("STEP01").log().get(0)).isEqualTo("DFSRRC00 REGION DLI PROGRAM PAUDBUNL PSB PAUTBUNL");
        List<byte[]> roots = numericRootsInKeyOrder();
        List<byte[]> children = new ArrayList<>();
        for (byte[] r : roots) {
            for (byte[] c : childrenInKeyOrder(r)) {
                children.add(concat(List.of(Arrays.copyOf(r, 6), c)));
            }
        }
        assertThat(roots).hasSize(21);
        assertThat(children).hasSize(202);
        assertThat(bytes("PAUTDB.ROOT.FILEO")).isEqualTo(concat(roots));
        assertThat(bytes("PAUTDB.CHILD.FILEO")).isEqualTo(concat(children));

        jdbc.execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1");
        JobResult load = run("LOADPADB", 23298);

        assertThat(load.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000");
        assertThat(load.step("STEP01").log().get(0)).isEqualTo("DFSRRC00 REGION BMP PROGRAM PAUDBLOD PSB PSBPAUTB");
        Map<String, List<String>> after = databaseRows();
        assertThat(after.get("pautsum0")).containsExactlyElementsOf(
                before.get("pautsum0").stream().filter(r -> !r.startsWith(BLANK_KEY)).toList());
        assertThat(after.get("pautdtl1")).containsExactlyElementsOf(before.get("pautdtl1"));
    }

    // ------------------------------------------------------------------------------------------------ the GSAM files

    /**
     * UNLDGSAM: its GSAM DDs are DISP=(OLD,KEEP,KEEP) (UNLDGSAM.JCL:36-40), so the job ends with a JCL error until the
     * datasets exist. Then DBUNLDGS under PSB DLIGSAMP writes each root whose PA-ACCT-ID is numeric to PASFLDBD (the
     * dataset of PASFILOP) and each of its children to PADFLDBD (PADFILOP) (DBUNLDGS.CBL:222-225, :267-270,
     * :302-304, :321-323), in key order, fixed records of the DBD, 100 and 200 bytes (PASFLDBD.DBD:27,
     * PADFLDBD.DBD:27).
     */
    @Test
    void unldgsam_writes_the_two_gsam_databases() throws IOException {
        JobResult first = run("UNLDGSAM", 23298);
        assertThat(first.steps()).extracting(StepResult::exitCode).containsExactly("JCL ERROR");

        dataset("PAUTDB.ROOT.GSAM", new byte[0]);
        dataset("PAUTDB.CHILD.GSAM", new byte[0]);
        JobResult result = run("UNLDGSAM", 23298);

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000");
        assertThat(result.step("STEP01").log().get(0)).isEqualTo("DFSRRC00 REGION DLI PROGRAM DBUNLDGS PSB DLIGSAMP");
        List<byte[]> roots = numericRootsInKeyOrder();
        List<byte[]> children = new ArrayList<>();
        roots.forEach(r -> children.addAll(childrenInKeyOrder(r)));
        assertThat(bytes("PAUTDB.ROOT.GSAM")).hasSize(100 * roots.size()).isEqualTo(concat(roots));
        assertThat(bytes("PAUTDB.CHILD.GSAM")).hasSize(200 * children.size()).isEqualTo(concat(children));
    }

    /**
     * DBPAUTP0: STEPDEL deletes the unload file whether it exists or not (DISP=(MOD,DELETE), DBPAUTP0.jcl:9-10). The
     * HD reorganization unload DFSURGU0 (:15-16) is IMS's, not a program of the legacy, and has no translation: the
     * step ends as a program not found, S806, and the dataset it was to create is deleted by its abnormal disposition
     * DELETE (:26). A choice of this destination (decision IJ3), not the legacy's: the file is written by the loader.
     */
    @Test
    void dbpautp0_has_no_translation_of_the_ims_unload_utility() throws IOException {
        dataset("IMSDATA.DBPAUTP0", new byte[] {1, 2, 3});

        JobResult result = run("DBPAUTP0", 23298);

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "ABEND S806");
        assertThat(result.step("UNLOAD").log().get(0)).isEqualTo("DFSRRC00 REGION ULU PROGRAM DFSURGU0 PSB DBPAUTP0");
        assertThat(catalog.file(HLQ + "IMSDATA.DBPAUTP0")).doesNotExist();
    }

    // ------------------------------------------------------------------------------------------------ the DB2 jobs

    /**
     * TRANEXTR on the rows the control cards insert (DB2LTTYP.ctl, DB2LTCAT.ctl), put into the tables in the reverse
     * order, and on the reference files of the legacy as the previous versions. STEP10 and STEP20 copy the previous
     * files to new generations (TRANEXTR.jcl:31-49); STEP30 deletes them (:53-61); STEP40 writes TRANTYPE.PS with one
     * record per row of CARDDEMO.TRANSACTION_TYPE in TR_TYPE order: TR_TYPE, TR_DESCRIPTION as CHAR(50), then eight
     * zeros, 60 characters (:76-84); STEP50 TRANCATG.PS with one record per row of the categories in the order of
     * TRC_TYPE_CODE, TRC_TYPE_CATEGORY: code, category, TRC_CAT_DATA as CHAR(50), four zeros (:106-115). Records in
     * code page 037 (decision S8). Every step ends with 0.
     */
    @Test
    void tranextr_backs_up_the_reference_files_and_writes_both_tables_in_the_layouts_of_the_job() throws IOException {
        List<String[]> types = insertCards("DB2LTTYP.ctl");
        List<String[]> categories = insertCards("DB2LTCAT.ctl");
        assertThat(types).hasSize(7);
        assertThat(categories).hasSize(18);
        jdbc.execute("TRUNCATE transaction_types.transaction_type_category, transaction_types.transaction_type");
        for (String[] t : types.reversed()) {
            jdbc.update("INSERT INTO transaction_types.transaction_type VALUES (?, ?)", t[0], t[1]);
        }
        for (String[] c : categories.reversed()) {
            jdbc.update("INSERT INTO transaction_types.transaction_type_category VALUES (?, ?, ?)", c[0], c[1], c[2]);
        }
        byte[] oldTypes = Files.readAllBytes(ProductDatabase.legacy().resolve("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANTYPE.PS"));
        byte[] oldCategories = Files.readAllBytes(ProductDatabase.legacy().resolve("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANCATG.PS"));
        dataset("TRANTYPE.PS", oldTypes);
        dataset("TRANCATG.PS", oldCategories);
        int typeGeneration = catalog.latestGeneration(HLQ + "TRANTYPE.BKUP") + 1;
        int categoryGeneration = catalog.latestGeneration(HLQ + "TRANCATG.PS.BKUP") + 1;

        JobResult result = run("TRANEXTR", 23298);

        assertThat(result.steps()).extracting(StepResult::exitCode)
                .containsExactly("CC 0000", "CC 0000", "CC 0000", "CC 0000", "CC 0000");
        assertThat(Files.readAllBytes(catalog.generation(HLQ + "TRANTYPE.BKUP", typeGeneration))).isEqualTo(oldTypes);
        assertThat(Files.readAllBytes(catalog.generation(HLQ + "TRANCATG.PS.BKUP", categoryGeneration))).isEqualTo(oldCategories);
        List<String> expectedTypes = types.stream()
                .sorted((a, b) -> Comparators.characters().compare(a[0], b[0]))
                .map(t -> t[0] + pad(t[1], 50) + "0".repeat(8)).toList();
        List<String> expectedCategories = categories.stream()
                .sorted((a, b) -> Comparators.characters().compare(a[0] + a[1], b[0] + b[1]))
                .map(c -> c[0] + c[1] + pad(c[2], 50) + "0".repeat(4)).toList();
        assertThat(records("TRANTYPE.PS", 60)).containsExactlyElementsOf(expectedTypes);
        assertThat(records("TRANCATG.PS", 60)).containsExactlyElementsOf(expectedCategories);
        assertThat(expectedTypes.get(0)).isEqualTo("01PURCHASE" + " ".repeat(42) + "00000000");    // DB2LTTYP.ctl, first row
    }

    /**
     * MNTTRDB2, launched as a Spring Batch job: TSO runs DSN, which runs COBTUPDT (MNTTRDB2.jcl:21-30) on the cards of
     * INPFILE (:27), in the format the job documents (:8-19): column 1 the action, A add, U update, D delete,
     * {@code *} comment; columns 2-3 the type; 4-53 the description (COBTUPDT.cbl:39-46, fixed records of 53). The
     * table holds the rows of DB2LTTYP.ctl. Each card does what its action says (:137-148 INSERT, :171-175 UPDATE,
     * :199-202 DELETE; the description is stored with the 50 characters of INPUT-TR-DESC). An update of a type that
     * does not exist answers +100: "No records found." and RETURN-CODE 4 (:181-185, 9999-ABEND :230-233), which DSN
     * gives back as the return code of the step: CC 0004.
     */
    @Test
    void mnttrdb2_runs_cobtupdt_on_its_input_cards() throws IOException {
        List<String[]> types = insertCards("DB2LTTYP.ctl");
        jdbc.execute("TRUNCATE transaction_types.transaction_type_category, transaction_types.transaction_type");
        for (String[] t : types) {
            jdbc.update("INSERT INTO transaction_types.transaction_type VALUES (?, ?)", t[0], t[1]);
        }
        List<String> cards = List.of(
                "*THE CARDS OF THIS TEST",
                "A08" + pad("LOYALTY BONUS", 50),
                "U01" + pad("PURCHASE AT A MERCHANT", 50),
                "D06" + " ".repeat(50),
                "U99" + pad("NO SUCH TYPE", 50));
        ByteArrayOutputStream input = new ByteArrayOutputStream();
        cards.forEach(c -> input.writeBytes(EBCDIC.encode(pad(c, 53))));
        Files.write(catalog.file("INPFILE"), input.toByteArray());

        JobExecution execution = batchJobs.launch("MNTTRDB2");
        JobResult result = batchJobs.result(execution.getId());

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0004");
        assertThat(result.step("STEP1").log()).contains("IGNORING COMMENTED LINE", "RECORD INSERTED SUCCESSFULLY",
                "RECORD UPDATED SUCCESSFULLY", "RECORD DELETED SUCCESSFULLY");
        assertThat(result.step("STEP1").log()).anyMatch(l -> l.startsWith("No records found."));
        Map<String, String> rows = new LinkedHashMap<>();
        jdbc.query("SELECT tr_type, tr_description FROM transaction_types.transaction_type ORDER BY tr_type",
                rs -> {
                    rows.put(rs.getString(1), rs.getString(2));
                });
        Map<String, String> expected = new LinkedHashMap<>();
        types.forEach(t -> expected.put(t[0], t[1]));
        expected.put("01", pad("PURCHASE AT A MERCHANT", 50));
        expected.remove("06");
        expected.put("08", pad("LOYALTY BONUS", 50));
        assertThat(rows).containsExactlyInAnyOrderEntriesOf(expected);
    }

    // -------------------------------------------------------------------------------------------------- helpers

    /** The children expired on day {@code yyddd} and the summaries that would then be deleted, by CBPAUP0C's rules. */
    record Expiry(List<String> expired, List<String> summariesToDelete) {
    }

    /**
     * CBPAUP0C.cbl:280-290 with expiry 0 days: WS-AUTH-DATE 9(05) = 99999 - PA-AUTH-DATE-9C (S9(5) COMP-3, the
     * first 3 bytes of the child, CIPAUDTY.cpy:20), WS-DAY-DIFF S9(4) COMP = CURRENT-YYDDD - WS-AUTH-DATE, four digits
     * kept; expired when >= 0. An expired child whose PA-AUTH-RESP-CODE (offset 62, CIPAUDTY.cpy:30) is '00' takes 1
     * from PA-APPROVED-AUTH-CNT (S9(4) COMP at offset 50 of the summary, CIPAUSMY.cpy:27); the summary is deleted
     * when that count is then not positive (:156).
     */
    static Expiry expiry(int yyddd) {
        List<String> expired = new ArrayList<>();
        List<String> summaries = new ArrayList<>();
        for (Map.Entry<String, byte[]> r : ROOTS.entrySet()) {
            int approved = (short) (((r.getValue()[50] & 0xFF) << 8) | (r.getValue()[51] & 0xFF));
            for (byte[] c : CHILDREN.get(r.getKey())) {
                String digits = HEX.formatHex(c, 0, 3);
                int date = Integer.parseInt(digits.substring(0, 5));
                int authDate = Math.abs(99999 - date) % 100000;
                int diff = yyddd - authDate;
                diff = Integer.signum(diff) * (Math.abs(diff) % 10000);
                if (diff >= 0) {
                    expired.add(r.getKey() + HEX.formatHex(c, 0, 8));
                    if (EBCDIC.decode(Arrays.copyOfRange(c, 62, 64)).equals("00")) {
                        approved--;
                    }
                }
            }
            if (approved <= 0) {
                summaries.add(r.getKey());
            }
        }
        return new Expiry(expired, summaries);
    }

    static String firstRootInKeyOrder() {
        return ROOTS.values().stream().sorted((a, b) -> Comparators.bytes().compare(Arrays.copyOf(a, 6), Arrays.copyOf(b, 6)))
                .map(r -> HEX.formatHex(r, 0, 6)).findFirst().orElseThrow();
    }

    /** The roots whose PA-ACCT-ID (S9(11) COMP-3, CIPAUSMY.cpy:19) is a valid packed number, in key order (IMS2). */
    static List<byte[]> numericRootsInKeyOrder() {
        return ROOTS.values().stream().filter(r -> validPacked(Arrays.copyOf(r, 6)))
                .sorted((a, b) -> Comparators.bytes().compare(Arrays.copyOf(a, 6), Arrays.copyOf(b, 6))).toList();
    }

    static List<byte[]> childrenInKeyOrder(byte[] root) {
        return CHILDREN.get(HEX.formatHex(root, 0, 6)).stream()
                .sorted((a, b) -> Comparators.bytes().compare(Arrays.copyOf(a, 8), Arrays.copyOf(b, 8))).toList();
    }

    static boolean validPacked(byte[] b) {
        for (int i = 0; i < b.length; i++) {
            int hi = (b[i] >> 4) & 0x0F;
            int lo = b[i] & 0x0F;
            if (hi > 9 || (i < b.length - 1 ? lo > 9 : lo < 0x0A)) {
                return false;
            }
        }
        return true;
    }

    List<String> allChildKeys() {
        List<String> keys = new ArrayList<>();
        CHILDREN.forEach((root, children) -> children.forEach(c -> keys.add(root + HEX.formatHex(c, 0, 8))));
        return keys;
    }

    List<String> childKeysInDatabase() {
        return jdbc.queryForList("SELECT encode(accntid, 'hex') || encode(paut9cts, 'hex') FROM authorizations.pautdtl1",
                String.class);
    }

    List<String> rootKeysInDatabase() {
        return jdbc.queryForList("SELECT encode(accntid, 'hex') FROM authorizations.pautsum0", String.class);
    }

    /** Every row of the two segment tables, every column, in key order: the key in hex first. */
    Map<String, List<String>> databaseRows() {
        Map<String, List<String>> rows = new LinkedHashMap<>();
        rows.put("pautsum0", jdbc.query("SELECT * FROM authorizations.pautsum0 ORDER BY accntid", (rs, i) -> row(rs)));
        rows.put("pautdtl1", jdbc.query("SELECT * FROM authorizations.pautdtl1 ORDER BY accntid, paut9cts", (rs, i) -> row(rs)));
        return rows;
    }

    static String row(java.sql.ResultSet rs) throws java.sql.SQLException {
        StringBuilder b = new StringBuilder(HEX.formatHex(rs.getBytes("accntid")));
        for (int c = 1; c <= rs.getMetaData().getColumnCount(); c++) {
            Object v = rs.getObject(c);
            b.append('|').append(rs.getMetaData().getColumnName(c)).append('=')
                    .append(v instanceof byte[] bytes ? HEX.formatHex(bytes) : String.valueOf(v));
        }
        return b.toString();
    }

    /**
     * The rows an INSERT ... SELECT 'a','b'[,'c'] ... of a control card inserts, in the order of the card
     * ({@code legacy/app/app-transaction-type-db2/ctl/}).
     */
    static List<String[]> insertCards(String member) throws IOException {
        String text = Files.readString(ProductDatabase.legacy().resolve("app/app-transaction-type-db2/ctl/" + member),
                StandardCharsets.US_ASCII);
        Matcher m = Pattern.compile("SELECT\\s+('[^']*'(?:\\s*,\\s*'[^']*')+)\\s+FROM").matcher(text);
        List<String[]> rows = new ArrayList<>();
        while (m.find()) {
            Matcher v = Pattern.compile("'([^']*)'").matcher(m.group(1));
            List<String> values = new ArrayList<>();
            while (v.find()) {
                values.add(v.group(1));
            }
            rows.add(values.toArray(String[]::new));
        }
        return rows;
    }

    JobResult run(String job, int yyddd) {
        LocalDate day = LocalDate.ofYearDay(2000 + yyddd / 1000, yyddd % 1000);
        Clock clock = Clock.fixed(day.atTime(10, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        JobRunner runner = new JobRunner(catalog, ProductDatabase.dataSource(), clock, new LanguageEnvironment(),
                DATASETS.resolve(".spool"));
        return runner.run(Jobs.named(job).orElseThrow(), "it" + (++runs));
    }

    static List<String> steps(String job) {
        return Jobs.named(job).orElseThrow().steps().stream().map(Step::qualifiedName).toList();
    }

    static ImsRegion region(String job, String step) {
        JobDefinition j = Jobs.named(job).orElseThrow();
        return ImsRegion.of(j.steps().stream().filter(s -> s.name().equals(step)).findFirst().orElseThrow()).orElseThrow();
    }

    void dataset(String dsn, byte[] data) throws IOException {
        Path f = catalog.file(HLQ + dsn);
        Files.createDirectories(f.getParent());
        Files.write(f, data);
    }

    byte[] bytes(String dsn) throws IOException {
        return Files.readAllBytes(catalog.file(HLQ + dsn));
    }

    List<String> records(String dsn, int length) throws IOException {
        byte[] data = bytes(dsn);
        assertThat(data.length % length).isZero();
        List<String> out = new ArrayList<>();
        for (int i = 0; i < data.length; i += length) {
            out.add(EBCDIC.decode(Arrays.copyOfRange(data, i, i + length)));
        }
        return out;
    }

    static byte[] concat(List<byte[]> parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        parts.forEach(out::writeBytes);
        return out.toByteArray();
    }

    static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }
}
