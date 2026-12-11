package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.batch.jcl.JobDefinition;
import org.carddemo.batch.jcl.Jobs;
import org.carddemo.batch.jcl.Step;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.runner.JobRunner;
import org.carddemo.batch.runner.LanguageEnvironment;
import org.carddemo.batch.runner.StepResult;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.testing.ProductDatabase;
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
 * The job runner, on the real database of the product ({@link ProductDatabase}).
 *
 * <p>Oracle (issue #44): jobs POSTTRAN and TRANREPT, launched as Spring Batch jobs, against the recordings
 * {@code references/cases/CBTRN02C/posttran-step15} and {@code references/cases/CBTRN03C/tranrept-chain}; every other
 * utility statement of the jobs on a small input whose output is worked out by hand from the statement, with the line
 * of the job it comes from. No expected value is taken from the implementation.
 */
@SpringBootTest
class JobRunnerIT {

    static final CodePage EBCDIC = CodePage.CP037;
    static final TableMap MAP = TableMap.fromResource();
    static final String HLQ = "AWS.M2.CARDDEMO.";
    static final Path DATASETS = temporaryFolder("datasets");

    /** COB_CURRENT_DATE of the POSTTRAN recording (posttran-step15/case.json:24). */
    static final Clock POSTTRAN_CLOCK = Clock.fixed(LocalDateTime.of(2022, 6, 10, 23, 0, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @TestConfiguration
    static class Database {

        @Bean
        DataSource dataSource() {
            return ProductDatabase.dataSource();
        }

        @Bean
        Clock clock() {
            return POSTTRAN_CLOCK;
        }
    }

    @DynamicPropertySource
    static void folders(DynamicPropertyRegistry registry) {
        registry.add("carddemo.batch.datasets", DATASETS::toString);
        registry.add("carddemo.batch.spool", () -> DATASETS.resolve(".spool").toString());
    }

    @Autowired
    BatchJobs batchJobs;

    @Autowired
    Catalog catalog;

    final JdbcTemplate jdbc = ProductDatabase.jdbc();
    final TableRecords records = new TableRecords(jdbc);

    @BeforeEach
    void emptyTables() {
        MAP.tables().forEach(t -> jdbc.execute("TRUNCATE " + t.qualifiedName()));
    }

    // ------------------------------------------------------------------------------------------------ the recordings

    /**
     * POSTTRAN ({@code legacy/app/jcl/POSTTRAN.jcl:23-42}) on the inputs of {@code posttran-step15/case.json:5-20}:
     * the job's condition code is the step's exit status 4 ({@code result.json} "exit": 4), its job log is
     * {@code sysout.txt}, the masters it writes are {@code outputs/ACCTFILE}, {@code outputs/TCATBALF},
     * {@code outputs/TRANFILE} (bytes 324-325 of each record left out: volatile, {@code case.json:26-35}), the new
     * generation of DALYREJS is {@code outputs/DALYREJS}, and what it only reads is unchanged
     * ({@code outputs/XREFFILE}, {@code outputs/DALYTRAN}). The run is recorded in the metadata of Spring Batch.
     */
    @Test
    void posttran_gives_the_files_job_log_and_exit_status_of_the_recording() throws IOException {
        Path rec = references().resolve("cases/CBTRN02C/posttran-step15");
        load(HLQ + "TRANSACT.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT"));
        load(HLQ + "CARDXREF.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS"));
        load(HLQ + "ACCTDATA.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS"));
        load(HLQ + "TCATBALF.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TCATBALF.PS"));
        Files.copy(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS"), DATASETS.resolve(HLQ + "DALYTRAN.PS"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        int before = catalog.latestGeneration(HLQ + "DALYREJS");

        JobExecution execution = batchJobs.launch("POSTTRAN");
        JobResult result = batchJobs.result(execution.getId());

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(execution.getExitStatus().getExitCode()).isEqualTo("CC 0004");
        assertThat(result.step("STEP15").log()).containsExactlyElementsOf(sysout(rec));
        assertThat(unload(HLQ + "ACCTDATA.VSAM.KSDS")).isEqualTo(bytes(rec.resolve("outputs/ACCTFILE")));
        assertThat(unload(HLQ + "TCATBALF.VSAM.KSDS")).isEqualTo(bytes(rec.resolve("outputs/TCATBALF")));
        assertThat(masked(unload(HLQ + "TRANSACT.VSAM.KSDS"), 350, 324, 2))
                .isEqualTo(masked(bytes(rec.resolve("outputs/TRANFILE")), 350, 324, 2));
        assertThat(unload(HLQ + "CARDXREF.VSAM.KSDS")).isEqualTo(bytes(rec.resolve("outputs/XREFFILE")));
        assertThat(catalog.latestGeneration(HLQ + "DALYREJS")).isEqualTo(before + 1);
        assertThat(bytes(catalog.generation(HLQ + "DALYREJS", before + 1))).isEqualTo(bytes(rec.resolve("outputs/DALYREJS")));
        assertThat(bytes(DATASETS.resolve(HLQ + "DALYTRAN.PS"))).isEqualTo(bytes(rec.resolve("outputs/DALYTRAN")));
        assertThat(jdbc.queryForObject("SELECT exit_code FROM batch_metadata.batch_job_execution WHERE job_execution_id = ?",
                String.class, execution.getId())).isEqualTo("CC 0004");
        assertThat(jdbc.queryForList("SELECT step_name FROM batch_metadata.batch_step_execution WHERE job_execution_id = ?",
                String.class, execution.getId())).containsExactly("STEP15");
    }

    /**
     * TRANREPT ({@code legacy/app/jcl/TRANREPT.jcl:23-80}) on the transaction master CBTRN02C wrote
     * ({@code posttran-step15/outputs/TRANFILE}, which {@code tranrept-chain/make_inputs.py:16} starts from) and the
     * inputs of {@code tranrept-chain/case.json:8-25}: the REPRO backup is that master unchanged, in key order
     * ({@code make_inputs.py:5}); the sorted daily file is {@code tranrept-chain/TRANFILE} ({@code make_inputs.py:6-11,
     * 17-19}; limit of that oracle: built with a stable sort, R12); the report is {@code outputs/TRANREPT}, the job log
     * of CBTRN03C {@code sysout.txt}, every step ends with 0 ({@code result.json} "exit": 0).
     */
    @Test
    void tranrept_gives_the_report_of_the_recording() throws IOException {
        Path chain = references().resolve("cases/CBTRN03C/tranrept-chain");
        Path master = references().resolve("cases/CBTRN02C/posttran-step15/outputs/TRANFILE");
        load(HLQ + "TRANSACT.VSAM.KSDS", master);
        load(HLQ + "CARDXREF.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS"));
        load(HLQ + "TRANTYPE.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANTYPE.PS"));
        load(HLQ + "TRANCATG.VSAM.KSDS", legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANCATG.PS"));
        Files.copy(chain.resolve("DATEPARM"), DATASETS.resolve(HLQ + "DATEPARM"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        JobExecution execution = batchJobs.launch("TRANREPT");
        JobResult result = batchJobs.result(execution.getId());

        assertThat(execution.getExitStatus().getExitCode()).isEqualTo("CC 0000");
        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(bytes(latest(HLQ + "TRANSACT.BKUP"))).isEqualTo(bytes(master));
        assertThat(bytes(latest(HLQ + "TRANSACT.DALY"))).isEqualTo(bytes(chain.resolve("TRANFILE")));
        assertThat(bytes(latest(HLQ + "TRANREPT"))).isEqualTo(bytes(chain.resolve("outputs/TRANREPT")));
        assertThat(result.step("STEP10R").log()).containsExactlyElementsOf(sysout(chain));
        assertThat(unload(HLQ + "TRANSACT.VSAM.KSDS")).isEqualTo(bytes(master));
    }

    // ------------------------------------------------------------------------------- utility statements, by hand

    /**
     * PRTCATBL ({@code legacy/app/jcl/PRTCATBL.jcl}) on three category balances. DELDEF (:21-25) deletes the report
     * left by an earlier run; REPRO (:29-39) writes the cluster in key order (account, type, category); the SORT
     * (:43-56) sorts on the same fields and reformats each record to account, blank, type, blank, category, blank,
     * the balance as {@code TTTTTTTTT.TT} (its eleven digits, no sign), nine blanks: 41 bytes, cut to the LRECL of 40
     * of SORTOUT (:61).
     */
    @Test
    void prtcatbl_backs_up_sorts_and_edits_the_category_balances() throws IOException {
        Runner r = new Runner();
        byte[] b1 = tcatbal("00000000002", "02", "0005", "0012345678I");   // +1234567.89 (I: +9)
        byte[] b2 = tcatbal("00000000002", "01", "0010", "0000000005}");   // -0.50 (}: -0)
        byte[] b3 = tcatbal("00000000001", "03", "0001", "0000000000{");   // +0.00
        records.load(table(HLQ + "TCATBALF.VSAM.KSDS"), List.of(b1, b2, b3));
        Path report = r.datasets.resolve(HLQ + "TCATBALF.REPT");
        Files.write(report, new byte[] {1, 2, 3});

        JobResult result = r.run(Jobs.named("PRTCATBL").orElseThrow());

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(bytes(r.catalog.generation(HLQ + "TCATBALF.BKUP", 1))).isEqualTo(concat(b3, b2, b1));
        assertThat(bytes(report)).isEqualTo(concat(
                ebcdic("00000000001 03 0001 000000000.00        "),
                ebcdic("00000000002 01 0010 000000000.50        "),
                ebcdic("00000000002 02 0005 001234567.89        ")));
    }

    /**
     * The SORT of TRANREPT ({@code TRANREPT.jcl:41-48}) on six records out of order: only those whose TRAN-PROC-DT
     * (305,10,CH) is from C'2022-01-01' to C'2022-07-06', both included, are kept; they are sorted by TRAN-CARD-NUM
     * (263,16,ZD) by value; two records of the same card keep their input order (decision JR5).
     */
    @Test
    void tranrept_sort_includes_by_date_and_sorts_by_card_number() throws IOException {
        Runner r = new Runner();
        byte[] a = transaction("A", "0000000000000002", "2022-03-01");
        byte[] b = transaction("B", "0000000000000001", "2022-07-07");
        byte[] c = transaction("C", "0000000000000001", "2022-01-01");
        byte[] d = transaction("D", "0000000000000002", "2022-07-06");
        byte[] e = transaction("E", "0000000000000001", "2021-12-31");
        byte[] f = transaction("F", "0000000000000001", "2022-05-05");
        Files.write(r.datasets.resolve("IN"), concat(a, b, c, d, e, f));
        Step sort = replaced(Jobs.named("TRANREPT").orElseThrow().steps().get(1),
                Dd.shr("SORTIN", "IN", "FB", 350), Dd.create("SORTOUT", "OUT", "FB", 350));

        JobResult result = r.run(JobDefinition.of("SORTTEST", "test", sort));

        assertThat(result.exitCode()).isEqualTo("CC 0000");
        assertThat(bytes(r.datasets.resolve("OUT"))).isEqualTo(concat(c, f, a, d));
    }

    /**
     * COMBTRAN ({@code legacy/app/jcl/COMBTRAN.jcl}): the SORT (:22-37) reads the backup and the interest
     * transactions as one input (a concatenation) and sorts them by TRAN-ID (1,16,CH), in EBCDIC order, where a letter
     * comes before a digit; the REPRO (:41-48) loads the result into the transaction cluster.
     */
    @Test
    void combtran_merges_backup_and_interest_by_transaction_id_and_loads_the_master() throws IOException {
        Runner r = new Runner();
        List<byte[]> posted = split(bytes(references().resolve("cases/CBTRN02C/posttran-step15/outputs/TRANFILE")), 350);
        byte[] t300 = withId(posted.get(0), "0000000000000300");
        byte[] t100 = withId(posted.get(1), "0000000000000100");
        byte[] t200 = withId(posted.get(2), "0000000000000200");
        byte[] tz = withId(posted.get(3), "Z000000000000000");
        write(r.catalog.generation(HLQ + "TRANSACT.BKUP", 1), concat(t300, t100));
        write(r.catalog.generation(HLQ + "SYSTRAN", 1), concat(t200, tz));

        JobResult result = r.run(Jobs.named("COMBTRAN").orElseThrow());

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000");
        assertThat(bytes(r.catalog.generation(HLQ + "TRANSACT.COMBINED", 1))).isEqualTo(concat(tz, t100, t200, t300));
        assertThat(unload(HLQ + "TRANSACT.VSAM.KSDS")).isEqualTo(concat(tz, t100, t200, t300));
    }

    /**
     * TRANBKP ({@code legacy/app/jcl/TRANBKP.jcl}): REPRO (:23-33) backs the master up; STEP05 (:37-46) deletes the
     * cluster (condition code 0), then its alternate index, gone with it (8), each followed by
     * {@code IF MAXCC LE 08 THEN SET MAXCC = 0}: the step ends with 0; STEP10 (:51-68), COND=(4,LT), runs and defines
     * the cluster again, empty.
     */
    @Test
    void tranbkp_backs_up_deletes_and_defines_the_transaction_master() throws IOException {
        Runner r = new Runner();
        List<byte[]> posted = split(bytes(references().resolve("cases/CBTRN02C/posttran-step15/outputs/TRANFILE")), 350);
        records.load(table(HLQ + "TRANSACT.VSAM.KSDS"), List.of(posted.get(1), posted.get(0)));

        JobResult result = r.run(Jobs.named("TRANBKP").orElseThrow());

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(bytes(r.catalog.generation(HLQ + "TRANSACT.BKUP", 1))).isEqualTo(concat(posted.get(0), posted.get(1)));
        assertThat(result.step("STEP05").log()).filteredOn(l -> l.startsWith("FUNCTION COMPLETED"))
                .containsExactly("FUNCTION COMPLETED, CONDITION CODE WAS 0", "FUNCTION COMPLETED, CONDITION CODE WAS 8");
        assertThat(records.count(table(HLQ + "TRANSACT.VSAM.KSDS"))).isZero();
        assertThat(r.catalog.clusterDefined(HLQ + "TRANSACT.VSAM.KSDS")).isTrue();
    }

    /**
     * A cluster deleted by STEP05 of TRANBKP ({@code TRANBKP.jcl:40-41}) and not defined again does not exist for
     * the next step: the REPRO of the backup (:23-27) cannot allocate it, a JCL error, and the job ends there.
     */
    @Test
    void a_deleted_cluster_is_not_found_by_a_later_step() {
        Runner r = new Runner();
        List<Step> steps = Jobs.named("TRANBKP").orElseThrow().steps();
        JobResult result = r.run(new JobDefinition("TRANBKP", "test", List.of(steps.get(1), steps.get(0), steps.get(2))));

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "JCL ERROR", "FLUSH");
        assertThat(r.catalog.clusterDefined(HLQ + "TRANSACT.VSAM.KSDS")).isFalse();
    }

    /**
     * COND=(4,LT) of TRANBKP STEP10 ({@code TRANBKP.jcl:51}): bypassed when an earlier step ended with more than 4; a
     * DELETE of an entry that does not exist ends with 8. The cluster is left as it was.
     */
    @Test
    void cond_bypasses_a_step_after_a_return_code_above_it() {
        Runner r = new Runner();
        Step delete = Step.exec("DELNONE", "IDCAMS", "test", Dd.sysout("SYSPRINT"),
                Dd.inStream("SYSIN", "  DELETE AWS.M2.CARDDEMO.NO.SUCH.DATASET"));
        Step define = Jobs.named("TRANBKP").orElseThrow().steps().get(2);

        JobResult result = r.run(new JobDefinition("TRANBKP", "test", List.of(delete, define)));

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0008", "FLUSH");
        assertThat(r.catalog.clusterDefined(HLQ + "TRANSACT.VSAM.KSDS")).isTrue();
    }

    /**
     * STEP01 of CBEXPORT ({@code legacy/app/jcl/CBEXPORT.jcl:27-38}): the export cluster is deleted (0, or 8 when it
     * does not exist), {@code SET MAXCC = 0}, and defined again, empty: the step ends with 0 both times.
     */
    @Test
    void cbexport_deletes_and_defines_the_export_cluster() throws IOException {
        Runner r = new Runner();
        byte[] export = Arrays.copyOf(bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.EXPORT.DATA.PS")), 500);
        records.load(table(HLQ + "EXPORT.DATA"), List.of(export));
        JobDefinition step01 = JobDefinition.of("CBEXPORT", "test", Jobs.named("CBEXPORT").orElseThrow().steps().get(0));

        assertThat(r.run(step01).exitCode()).isEqualTo("CC 0000");
        assertThat(records.count(table(HLQ + "EXPORT.DATA"))).isZero();
        r.catalog.deleteCluster(HLQ + "EXPORT.DATA");
        JobResult again = r.run(step01);

        assertThat(again.exitCode()).isEqualTo("CC 0000");
        assertThat(again.steps().get(0).log()).filteredOn(l -> l.startsWith("FUNCTION COMPLETED"))
                .containsExactly("FUNCTION COMPLETED, CONDITION CODE WAS 8", "FUNCTION COMPLETED, CONDITION CODE WAS 0");
        assertThat(r.catalog.clusterDefined(HLQ + "EXPORT.DATA")).isTrue();
    }

    /**
     * STEP010 of CREASTMT ({@code legacy/app/jcl/CREASTMT.JCL:44-55}): the transaction cluster sorted by card number
     * (263,16,CH) then transaction id (1,16,CH), each record rebuilt as bytes 263-278 at column 1, bytes 1-262 at
     * column 17, bytes 279-328 at column 279: 328 bytes, padded to the LRECL of 350 of SORTOUT (:50) with binary
     * zeros (decision JR7). The DELETE of the sequential file and of the cluster before it (:25-27) end with 8 and 0,
     * SET MAXCC = 0, DEFINE 0.
     */
    @Test
    void creastmt_sorts_the_transactions_by_card_and_rebuilds_them() throws IOException {
        Runner r = new Runner();
        List<byte[]> posted = split(bytes(references().resolve("cases/CBTRN02C/posttran-step15/outputs/TRANFILE")), 350);
        byte[] x = withCard(withId(posted.get(0), "0000000000000001"), "4000000000000002");
        byte[] y = withCard(withId(posted.get(1), "0000000000000002"), "4000000000000001");
        byte[] z = withCard(withId(posted.get(2), "0000000000000003"), "4000000000000002");
        records.load(table(HLQ + "TRANSACT.VSAM.KSDS"), List.of(x, y, z));
        List<Step> steps = Jobs.named("CREASTMT").orElseThrow().steps();

        JobResult result = r.run(new JobDefinition("CREASTMT", "test", List.of(steps.get(0), steps.get(1))));

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000");
        assertThat(result.steps().get(0).log()).filteredOn(l -> l.startsWith("FUNCTION COMPLETED")).containsExactly(
                "FUNCTION COMPLETED, CONDITION CODE WAS 8", "FUNCTION COMPLETED, CONDITION CODE WAS 0",
                "FUNCTION COMPLETED, CONDITION CODE WAS 0");
        assertThat(bytes(r.datasets.resolve(HLQ + "TRXFL.SEQ"))).isEqualTo(concat(trxfl(y), trxfl(x), trxfl(z)));
    }

    /**
     * STEP PREDEL of READACCT ({@code legacy/app/jcl/READACCT.jcl:22-28}): IEFBR14 with DISP=(MOD,DELETE,DELETE)
     * leaves none of the three datasets, whether it existed (PSCOMP) or not (the other two); the step ends with 0.
     */
    @Test
    void iefbr14_with_mod_delete_removes_the_datasets() throws IOException {
        Runner r = new Runner();
        Files.write(r.datasets.resolve(HLQ + "ACCTDATA.PSCOMP"), new byte[] {9});
        JobResult result = r.run(JobDefinition.of("READACCT", "test", Jobs.named("READACCT").orElseThrow().steps().get(0)));

        assertThat(result.exitCode()).isEqualTo("CC 0000");
        assertThat(r.datasets.resolve(HLQ + "ACCTDATA.PSCOMP")).doesNotExist();
        assertThat(r.datasets.resolve(HLQ + "ACCTDATA.ARRYPS")).doesNotExist();
        assertThat(r.datasets.resolve(HLQ + "ACCTDATA.VBPS")).doesNotExist();
    }

    /** WAITSTEP ({@code legacy/app/jcl/WAITSTEP.jcl:25-26}): COBSWAIT reads its in-stream SYSIN, 00003600 centiseconds. */
    @Test
    void waitstep_gives_cobswait_its_in_stream_input() {
        List<Long> waits = new ArrayList<>();
        Runner r = new Runner(new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                throw new Abend(Integer.toString(code), timing);
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
                waits.add(centiseconds);
            }
        });
        assertThat(r.run(Jobs.named("WAITSTEP").orElseThrow()).exitCode()).isEqualTo("CC 0000");
        assertThat(waits).containsExactly(3600L);
    }

    /**
     * A program with no translation is a load module not found: abend S806, and the later steps are bypassed. The
     * definitions: every job of the unit is defined, with the steps of its JCL.
     */
    @Test
    void a_program_not_found_abends_and_every_job_is_defined() {
        Runner r = new Runner();
        JobResult result = r.run(JobDefinition.of("NOPGM", "test",
                Step.exec("STEP01", "ZZNOPGM", "test", Dd.sysout("SYSOUT")),
                Step.exec("STEP02", "IEFBR14", "test")));
        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("ABEND S806", "FLUSH");
        assertThat(batchJobs.names()).containsExactly("READACCT", "READCARD", "READCUST", "READXREF", "POSTTRAN",
                "INTCALC", "TRANREPT", "CBEXPORT", "CBIMPORT", "WAITSTEP", "COMBTRAN", "PRTCATBL", "TRANBKP", "CREASTMT",
                "CBTRN01C", "FTPJCLS", "TXT2PDF1",           // the last two: unit batch-external-edges (#45)
                "ACCTFILE", "CARDFILE", "CUSTFILE", "XREFFILE", "TRANFILE", "DISCGRP", "TCATBALF", "TRANCATG", "TRANTYPE",
                "DUSRSECJ", "DALYREJS", "DEFGDGB", "DEFGDGD", "REPTFILE", "TRANIDX",    // unit batch-dataset-jobs (#58)
                "INTRDRJ1", "INTRDRJ2",                                                  // unit batch-internal-reader (#59)
                "CBPAUP0J", "DBPAUTP0", "LOADPADB", "UNLDGSAM", "UNLDPADB", "MNTTRDB2", "TRANEXTR",    // batch-jobs-ims-db2 (#60)
                "CLOSEFIL", "OPENFIL");                                                  // batch-schedule (#61)
        assertThat(Jobs.named("CREASTMT").orElseThrow().steps()).extracting(Step::qualifiedName)
                .containsExactly("DELDEF01", "STEP010", "STEP020", "STEP030", "STEP040");
        assertThat(Jobs.named("TRANREPT").orElseThrow().steps()).extracting(Step::qualifiedName)
                .containsExactly("STEP05R.PRC001", "STEP05R", "STEP10R");
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** A runner of its own: a fresh catalog and folder, the database of the product, the clock of the recording. */
    final class Runner {

        final Path datasets = temporaryFolder("utility");
        final Catalog catalog = new Catalog(datasets, MAP, jdbc);
        final JobRunner runner;
        int runs;

        Runner() {
            this(new LanguageEnvironment());
        }

        Runner(Platform platform) {
            runner = new JobRunner(catalog, ProductDatabase.dataSource(), POSTTRAN_CLOCK, platform, datasets.resolve(".spool"));
        }

        JobResult run(JobDefinition job) {
            return runner.run(job, Integer.toString(++runs));
        }
    }

    static Step replaced(Step step, Dd... dds) {
        List<Dd> all = new ArrayList<>();
        for (Dd d : step.dds()) {
            all.add(Arrays.stream(dds).filter(x -> x.name().equals(d.name())).findFirst().orElse(d));
        }
        return new Step(step.name(), step.procStep(), step.program(), step.parm(), step.cond(), all, step.source());
    }

    /** TRAN-CAT-BAL-RECORD (CVTRA01Y): account 9(11), type X(2), category 9(4), balance S9(9)V99, FILLER X(22). */
    static byte[] tcatbal(String acct, String type, String cd, String balance) {
        return ebcdic(acct + type + cd + balance + " ".repeat(22));
    }

    /** A 350-byte record with an id at 1, a card number at 263 and a date at 305, blanks elsewhere. */
    static byte[] transaction(String id, String card, String date) {
        byte[] r = ebcdic(" ".repeat(350));
        System.arraycopy(ebcdic(id), 0, r, 0, id.length());
        System.arraycopy(ebcdic(card), 0, r, 262, 16);
        System.arraycopy(ebcdic(date), 0, r, 304, 10);
        return r;
    }

    static byte[] withId(byte[] record, String id) {
        byte[] r = record.clone();
        System.arraycopy(ebcdic(id), 0, r, 0, 16);
        return r;
    }

    static byte[] withCard(byte[] record, String card) {
        byte[] r = record.clone();
        System.arraycopy(ebcdic(card), 0, r, 262, 16);
        return r;
    }

    /** {@code OUTREC FIELDS=(1:263,16,17:1,262,279:279,50)} by hand, then 22 binary zeros to 350 (CREASTMT.JCL:50, 54). */
    static byte[] trxfl(byte[] t) {
        return concat(Arrays.copyOfRange(t, 262, 278), Arrays.copyOfRange(t, 0, 262), Arrays.copyOfRange(t, 278, 328), new byte[22]);
    }

    Table table(String dsn) {
        return MAP.tables().stream().filter(t -> t.entity().equals(dsn)).findFirst().orElseThrow();
    }

    void load(String dsn, Path file) throws IOException {
        records.load(table(dsn), file);
    }

    byte[] unload(String dsn) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        records.unload(table(dsn), out);
        return out.toByteArray();
    }

    Path latest(String base) {
        return catalog.generation(base, catalog.latestGeneration(base));
    }

    static byte[] masked(byte[] data, int n, int offset, int length) {
        byte[] b = data.clone();
        for (int r = 0; r + offset < b.length; r += n) {
            Arrays.fill(b, r + offset, Math.min(b.length, r + offset + length), (byte) 0);
        }
        return b;
    }

    static List<byte[]> split(byte[] data, int n) {
        List<byte[]> out = new ArrayList<>();
        for (int i = 0; i < data.length; i += n) {
            out.add(Arrays.copyOfRange(data, i, i + n));
        }
        return out;
    }

    static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) {
            out.writeBytes(p);
        }
        return out.toByteArray();
    }

    static byte[] ebcdic(String s) {
        return EBCDIC.encode(s);
    }

    /** The job log of a recording, read as the parity harness reads it (ISO-8859-1, one line per line). */
    static List<String> sysout(Path recording) throws IOException {
        String s = new String(Files.readAllBytes(recording.resolve("sysout.txt")), StandardCharsets.ISO_8859_1);
        List<String> lines = new ArrayList<>(Arrays.asList(s.split("\n", -1)));
        if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
            lines.remove(lines.size() - 1);
        }
        return lines;
    }

    static byte[] bytes(Path p) throws IOException {
        return Files.readAllBytes(p);
    }

    static void write(Path p, byte[] data) throws IOException {
        Files.createDirectories(p.getParent());
        Files.write(p, data);
    }

    static Path legacy(String relative) {
        return ProductDatabase.legacy().resolve(relative);
    }

    static Path references() {
        String v = System.getenv("REFERENCES_DIR");
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("REFERENCES_DIR is not set: run the tests with 'docker compose --profile test run --rm test'");
        }
        return Path.of(v);
    }

    static Path temporaryFolder(String prefix) {
        try {
            return Files.createTempDirectory(prefix);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
