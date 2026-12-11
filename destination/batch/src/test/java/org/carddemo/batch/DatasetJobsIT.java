package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.AfterAll;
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
 * The jobs that define and refresh the datasets (issue #58), on the real database of the product.
 *
 * <p>Oracle (issue #58), never the implementation: each job's own input, the sample file it REPROs
 * ({@code legacy/app/data/EBCDIC/...}, read by the test itself) or the in-stream records it carries
 * ({@code legacy/app/jcl/DUSRSECJ.jcl:35-44}, typed into this test from the job); the GDG definitions
 * ({@code DEFGDGB.jcl}, {@code DEFGDGD.jcl}, {@code REPTFILE.jcl}, {@code DALYREJS.jcl}: limit, SCRATCH, and the
 * {@code IF LASTCC=12} the author wrote for a base defined already); {@code TRANIDX.jcl:52} with decision S11 for the
 * order of equal alternate keys after BLDINDEX; the operator commands of the SDSF steps as the jobs write them
 * ({@code CARDFILE.jcl:26-27, 122-123}). Where an expected value is a choice of this destination and not the
 * legacy's (the return code of an SDSF step with no region), the test says so.
 *
 * <p>The online region is a stub HTTP server of this test that answers the operator API of unit online-gateway
 * ({@code destination/online/api.yaml}, {@code POST /api/operator/commands}) and records each command with the
 * number of rows of the refreshed table at that moment: what the batch side sends, and when. The region itself is
 * tested by unit online-gateway.
 */
@SpringBootTest
class DatasetJobsIT {

    static final CodePage EBCDIC = CodePage.CP037;
    static final TableMap MAP = TableMap.fromResource();
    static final String HLQ = "AWS.M2.CARDDEMO.";
    static final Path DATASETS = JobRunnerIT.temporaryFolder("datasetjobs");
    static final Region REGION = new Region();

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
        registry.add("carddemo.batch.online.url", () -> REGION.url().toString());
    }

    @AfterAll
    static void stopRegion() {
        REGION.server.stop(0);
    }

    @Autowired
    BatchJobs batchJobs;

    final JdbcTemplate jdbc = ProductDatabase.jdbc();
    final TableRecords records = new TableRecords(jdbc);

    @BeforeEach
    void emptyTables() {
        MAP.tables().forEach(t -> jdbc.execute("TRUNCATE " + t.qualifiedName()));
        REGION.commands.clear();
        REGION.rows = () -> -1;
    }

    // --------------------------------------------------------------------------------------------- the refreshes

    /**
     * ACCTFILE ({@code legacy/app/jcl/ACCTFILE.jcl}) on a table that holds other rows: a row of a key the sample
     * does not have, and the sample's first account with another status. The refresh is destructive: STEP05 deletes
     * the cluster (:25-27, condition code 0), STEP10 defines it (:36-49), STEP15 REPROs the sample (:56-61): the
     * table is then exactly the sample's 50 records (the sample's keys ascend, so key order is file order). Launched
     * as a Spring Batch job.
     */
    @Test
    void acctfile_replaces_every_row_with_the_sample() throws IOException {
        byte[] sample = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS"));
        List<byte[]> accounts = split(sample, 300);
        byte[] changed = accounts.get(0).clone();
        changed[11] = ebcdic(changed[11] == ebcdic("Y")[0] ? "N" : "Y")[0];       // ACCT-ACTIVE-STATUS, CVACT01Y
        byte[] other = withKey(accounts.get(49), 0, "99999999999");
        records.load(table("ACCTDATA.VSAM.KSDS"), List.of(changed, other));
        dataset("ACCTDATA.PS", sample);

        JobExecution execution = batchJobs.launch("ACCTFILE");
        JobResult result = batchJobs.result(execution.getId());

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(conditionCodes(result.step("STEP05"))).containsExactly(0);
        assertThat(unload("ACCTDATA.VSAM.KSDS")).isEqualTo(sample);
        assertThat(REGION.commands).isEmpty();                                     // ACCTFILE has no SDSF step
    }

    /**
     * CARDFILE ({@code legacy/app/jcl/CARDFILE.jcl}): CARDDAT and CARDAIX closed in the region (:26-27) while the
     * table still holds its old rows; the cluster deleted (0) and its alternate index with it, so the DELETE of the
     * index finds nothing (8; {@code IF MAXCC LE 08 THEN SET MAXCC = 0}, :36-41); defined (:50-63); the sample
     * REPROed (:70-75); the alternate index defined (:83-92), its path (:100-102), the index built (:110-112); the
     * files opened again (:122-123) once the table holds the sample. Every step ends with 0. Launched as a Spring
     * Batch job.
     */
    @Test
    void cardfile_closes_the_files_refreshes_and_rebuilds_then_opens_them() throws IOException {
        byte[] sample = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDDATA.PS"));
        List<byte[]> cards = split(sample, 150);
        records.load(table("CARDDATA.VSAM.KSDS"), List.of(cards.get(3), withKey(cards.get(0), 0, "9999999999999999")));
        dataset("CARDDATA.PS", sample);
        REGION.rows = () -> records.count(table("CARDDATA.VSAM.KSDS"));

        JobResult result = batchJobs.result(batchJobs.launch("CARDFILE").getId());

        assertThat(result.steps()).extracting(StepResult::step)
                .containsExactly("CLCIFIL", "STEP05", "STEP10", "STEP15", "STEP40", "STEP50", "STEP60", "OPCIFIL");
        assertThat(result.steps()).extracting(StepResult::exitCode).containsOnly("CC 0000");
        assertThat(conditionCodes(result.step("STEP05"))).containsExactly(0, 8);
        assertThat(REGION.commands).containsExactly(
                "CEMT SET FIL(CARDDAT ) CLO @2", "CEMT SET FIL(CARDAIX ) CLO @2",
                "CEMT SET FIL(CARDDAT ) OPE @50", "CEMT SET FIL(CARDAIX ) OPE @50");
        assertThat(unload("CARDDATA.VSAM.KSDS")).isEqualTo(sample);
    }

    /**
     * CUSTFILE ({@code legacy/app/jcl/CUSTFILE.jcl}): CUSTDAT closed (:26), the customer cluster refreshed from the
     * sample (:35-71), CUSTDAT opened (:80).
     */
    @Test
    void custfile_refreshes_the_customers_between_close_and_open() throws IOException {
        byte[] sample = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS"));
        records.load(table("CUSTDATA.VSAM.KSDS"), List.of(withKey(split(sample, 500).get(0), 0, "999999999")));
        dataset("CUSTDATA.PS", sample);
        REGION.rows = () -> records.count(table("CUSTDATA.VSAM.KSDS"));

        JobResult result = batchJobs.result(batchJobs.launch("CUSTFILE").getId());

        assertThat(result.steps()).extracting(StepResult::exitCode).containsOnly("CC 0000");
        assertThat(REGION.commands).containsExactly("CEMT SET FIL(CUSTDAT ) CLO @1", "CEMT SET FIL(CUSTDAT ) OPE @50");
        assertThat(unload("CUSTDATA.VSAM.KSDS")).isEqualTo(sample);
    }

    /**
     * XREFFILE ({@code legacy/app/jcl/XREFFILE.jcl}) and TRANFILE ({@code TRANFILE.jcl}): the same refresh with the
     * alternate index rebuilt (XREFFILE :72-102, TRANFILE :82-111); TRANFILE loads {@code DALYTRAN.PS.INIT} (:70),
     * not a file named after the cluster, and closes TRANSACT and CXACAIX around it (:26-27, :120-121).
     */
    @Test
    void xreffile_and_tranfile_refresh_with_their_alternate_index() throws IOException {
        Runner r = new Runner(Optional.of(REGION.url()));
        byte[] xref = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS"));
        byte[] tran = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT"));
        records.load(table("CARDXREF.VSAM.KSDS"), List.of(withKey(split(xref, 50).get(0), 0, "9999999999999999")));
        records.load(table("TRANSACT.VSAM.KSDS"), List.of(withKey(tran, 0, "9999999999999999")));
        r.dataset("CARDXREF.PS", xref);
        r.dataset("DALYTRAN.PS.INIT", tran);

        JobResult x = r.run(Jobs.named("XREFFILE").orElseThrow());
        JobResult t = r.run(Jobs.named("TRANFILE").orElseThrow());

        assertThat(x.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000", "CC 0000",
                "CC 0000", "CC 0000");
        assertThat(t.steps()).extracting(StepResult::exitCode).containsOnly("CC 0000").hasSize(8);
        assertThat(unload("CARDXREF.VSAM.KSDS")).isEqualTo(xref);
        assertThat(unload("TRANSACT.VSAM.KSDS")).isEqualTo(tran);
        assertThat(REGION.commands).containsExactly("CEMT SET FIL(TRANSACT ) CLO", "CEMT SET FIL(CXACAIX ) CLO",
                "CEMT SET FIL(TRANSACT ) OPE", "CEMT SET FIL(CXACAIX ) OPE");
        assertThat(r.catalog.alternateIndexDefined(HLQ + "CARDXREF.VSAM.AIX")).isTrue();
        assertThat(r.catalog.pathDefined(HLQ + "TRANSACT.VSAM.AIX.PATH")).isTrue();
    }

    /**
     * DISCGRP, TCATBALF, TRANCATG, TRANTYPE ({@code legacy/app/jcl/<job>.jcl}): each table, holding a row whose key
     * is not in the sample, becomes exactly its sample ({@code <job>.PS}, :56-61). STEP05 ends with 0 even where
     * nothing was there to delete: {@code SET MAXCC = 0} (:27).
     */
    @Test
    void the_reference_tables_are_replaced_by_their_samples() throws IOException {
        Runner r = new Runner(Optional.empty());
        for (String job : List.of("DISCGRP", "TCATBALF", "TRANCATG", "TRANTYPE")) {
            Table t = table(job + ".VSAM.KSDS");
            byte[] sample = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO." + job + ".PS"));
            List<byte[]> rows = split(sample, t.recordLength());
            records.load(t, List.of(withKey(rows.get(rows.size() - 1), 0, "9")));    // every key starts at byte 1
            r.dataset(job + ".PS", sample);

            JobResult result = r.run(Jobs.named(job).orElseThrow());

            assertThat(result.steps()).as(job).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
            assertThat(unload(job + ".VSAM.KSDS")).as(job).isEqualTo(sample);
            jdbc.execute("TRUNCATE " + t.qualifiedName());
            r.catalog.deleteCluster(HLQ + job + ".VSAM.KSDS");                        // nothing to delete: still 0
            assertThat(r.run(Jobs.named(job).orElseThrow()).exitCode()).as(job).isEqualTo("CC 0000");
            assertThat(unload(job + ".VSAM.KSDS")).as(job).isEqualTo(sample);
        }
    }

    // ------------------------------------------------------------------------------------------ in-stream input

    /**
     * DUSRSECJ ({@code legacy/app/jcl/DUSRSECJ.jcl}): PREDEL removes the user file of an earlier run (:23-26);
     * IEBGENER writes the ten in-stream records (:35-44), each an 80-byte card (LRECL=80, :48); STEP02 deletes and
     * defines the cluster (:62-73); STEP03 REPROs the file into it (:82-87). The table, which held another user,
     * holds exactly the ten, in key order (ADMIN001-005 then USER0001-005, the order of the job).
     */
    @Test
    void dusrsecj_loads_the_users_of_its_in_stream_records() throws IOException {
        Runner r = new Runner(Optional.empty());
        List<byte[]> cards = new ArrayList<>();
        for (String card : List.of(
                "ADMIN001MARGARET            GOLD                PASSWORDA",
                "ADMIN002RUSSELL             RUSSELL             PASSWORDA",
                "ADMIN003RAYMOND             WHITMORE            PASSWORDA",
                "ADMIN004EMMANUEL            CASGRAIN            PASSWORDA",
                "ADMIN005GRANVILLE           LACHAPELLE          PASSWORDA",
                "USER0001LAWRENCE            THOMAS              PASSWORDU",
                "USER0002AJITH               KUMAR               PASSWORDU",
                "USER0003LAURITZ             ALME                PASSWORDU",
                "USER0004AVERARDO            MAZZI               PASSWORDU",
                "USER0005LEE                 TING                PASSWORDU")) {
            cards.add(ebcdic(card + " ".repeat(80 - card.length())));
        }
        byte[] expected = concat(cards.toArray(byte[][]::new));
        records.load(table("USRSEC.VSAM.KSDS"), List.of(ebcdic("ZZUSER01" + " ".repeat(72))));
        r.dataset("USRSEC.PS", new byte[] {1, 2, 3});

        JobResult result = r.run(Jobs.named("DUSRSECJ").orElseThrow());

        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000", "CC 0000");
        assertThat(bytes(r.datasets.resolve(HLQ + "USRSEC.PS"))).isEqualTo(expected);
        assertThat(unload("USRSEC.VSAM.KSDS")).isEqualTo(expected);
    }

    // -------------------------------------------------------------------------------------- generation data groups

    /**
     * DEFGDGB ({@code legacy/app/jcl/DEFGDGB.jcl}) defines six bases with LIMIT(5) SCRATCH; run again, each DEFINE
     * finds its base (12) and {@code IF LASTCC=12 THEN SET MAXCC=0} (:29) makes the step end with 0. DALYREJS and
     * REPTFILE have no such IF: DALYREJS defined twice ends with 12; REPTFILE after DEFGDGB finds TRANREPT defined
     * and ends with 12. Then six new generations of TRANSACT.BKUP: the sixth rolls the first off and, SCRATCH (:27),
     * deletes it; five are kept (LIMIT(5), :26).
     */
    @Test
    void defgdgb_defines_the_bases_and_their_limit_rolls_the_oldest_off() throws IOException {
        Runner r = new Runner(Optional.empty());

        JobResult first = r.run(Jobs.named("DEFGDGB").orElseThrow());
        JobResult again = r.run(Jobs.named("DEFGDGB").orElseThrow());
        JobResult rejects = r.run(Jobs.named("DALYREJS").orElseThrow());
        JobResult rejectsAgain = r.run(Jobs.named("DALYREJS").orElseThrow());
        JobResult reports = r.run(Jobs.named("REPTFILE").orElseThrow());

        assertThat(first.exitCode()).isEqualTo("CC 0000");
        assertThat(conditionCodes(first.step("STEP05"))).containsExactly(0, 0, 0, 0, 0, 0);
        assertThat(again.exitCode()).isEqualTo("CC 0000");
        assertThat(conditionCodes(again.step("STEP05"))).containsExactly(12, 12, 12, 12, 12, 12);
        assertThat(rejects.exitCode()).isEqualTo("CC 0000");
        assertThat(rejectsAgain.exitCode()).isEqualTo("CC 0012");
        assertThat(reports.exitCode()).isEqualTo("CC 0012");

        String base = HLQ + "TRANSACT.BKUP";
        for (int i = 1; i <= 6; i++) {
            assertThat(r.run(newGeneration(base)).exitCode()).isEqualTo("CC 0000");
        }
        assertThat(r.catalog.generations(base)).containsExactly(2, 3, 4, 5, 6);
        assertThat(r.catalog.generation(base, 1)).doesNotExist();
        assertThat(r.datasets.resolve(".uncatalogued")).doesNotExist();
    }

    /**
     * REPTFILE ({@code legacy/app/jcl/REPTFILE.jcl}) on its own defines TRANREPT with LIMIT(10) (:27) and no SCRATCH:
     * NOSCRATCH, the default of DEFINE GENERATIONDATAGROUP (IBM documentation; not in the tree). The eleventh
     * generation rolls the first off the group, which keeps ten; its data is not deleted.
     */
    @Test
    void reptfile_keeps_ten_generations_and_does_not_scratch_the_oldest() throws IOException {
        Runner r = new Runner(Optional.empty());
        assertThat(r.run(Jobs.named("REPTFILE").orElseThrow()).exitCode()).isEqualTo("CC 0000");
        String base = HLQ + "TRANREPT";
        for (int i = 1; i <= 11; i++) {
            r.run(newGeneration(base));
        }
        assertThat(r.catalog.generations(base)).containsExactly(2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        assertThat(r.catalog.generation(base, 1)).doesNotExist();
        assertThat(r.datasets.resolve(".uncatalogued").resolve(base + ".G0001V00")).exists();
    }

    /**
     * DEFGDGD ({@code legacy/app/jcl/DEFGDGD.jcl}): on a system without the three bases, every step ends with 0 and
     * the first generation of each base is a copy of its reference file (IEBGENER, SYSIN DUMMY: :36-43, :59-66,
     * :82-89). Run again, STEP10 finds its base (12), and every later step with COND=(0,NE) is bypassed (:36, :47,
     * :59, :82); STEP50 has no COND (:70) and ends with 12 too. No second generation is made.
     */
    @Test
    void defgdgd_defines_and_loads_the_first_generations_then_bypasses_on_a_rerun() throws IOException {
        Runner r = new Runner(Optional.empty());
        byte[] trantype = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANTYPE.PS"));
        byte[] trancatg = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANCATG.PS"));
        byte[] discgrp = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.DISCGRP.PS"));
        r.dataset("TRANTYPE.PS", trantype);
        r.dataset("TRANCATG.PS", trancatg);
        r.dataset("DISCGRP.PS", discgrp);

        JobResult first = r.run(Jobs.named("DEFGDGD").orElseThrow());
        JobResult again = r.run(Jobs.named("DEFGDGD").orElseThrow());

        assertThat(first.steps()).extracting(StepResult::exitCode).containsOnly("CC 0000").hasSize(6);
        assertThat(bytes(r.catalog.generation(HLQ + "TRANTYPE.BKUP", 1))).isEqualTo(trantype);
        assertThat(bytes(r.catalog.generation(HLQ + "TRANCATG.PS.BKUP", 1))).isEqualTo(trancatg);
        assertThat(bytes(r.catalog.generation(HLQ + "DISCGRP.BKUP", 1))).isEqualTo(discgrp);
        assertThat(again.steps()).extracting(StepResult::exitCode)
                .containsExactly("CC 0012", "FLUSH", "FLUSH", "FLUSH", "CC 0012", "FLUSH");
        assertThat(r.catalog.generations(HLQ + "TRANTYPE.BKUP")).containsExactly(1);
        assertThat(r.catalog.generations(HLQ + "DISCGRP.BKUP")).containsExactly(1);
    }

    // ----------------------------------------------------------------------------------------- the index rebuild

    /**
     * TRANIDX ({@code legacy/app/jcl/TRANIDX.jcl}) after the alternate index was deleted (as STEP05 of TRANFILE does,
     * {@code TRANFILE.jcl:38-39}): three transactions with the same TRAN-PROC-TS, inserted in the order 3, 1, 2, are
     * read through the index in that order before the job (insertion order, S11) and in primary-key order 1, 2, 3
     * after BLDINDEX (:52); a transaction inserted afterwards with the same TRAN-PROC-TS comes after them, though its
     * key is the lowest.
     */
    @Test
    void tranidx_rebuild_puts_equal_alternate_keys_in_primary_key_order() throws IOException {
        Runner r = new Runner(Optional.empty());
        byte[] tran = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT"));
        byte[] t1 = withKey(tran, 0, "0000000000000001");
        byte[] t2 = withKey(tran, 0, "0000000000000002");
        byte[] t3 = withKey(tran, 0, "0000000000000003");
        byte[] t0 = withKey(tran, 0, "0000000000000000");
        Table transact = table("TRANSACT.VSAM.KSDS");
        records.load(transact, List.of(t3));
        records.load(transact, List.of(t1));
        records.load(transact, List.of(t2));
        JobResult delete = r.run(JobDefinition.of("DELAIX", "test", Step.exec("STEP05", "IDCAMS", "TRANFILE.jcl:38-39",
                Dd.sysout("SYSPRINT"), Dd.inStream("SYSIN",
                        "   DELETE AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX -",
                        "          ALTERNATEINDEX"))));
        List<String> before = alternateOrder();

        JobResult result = r.run(Jobs.named("TRANIDX").orElseThrow());
        List<String> after = alternateOrder();
        records.load(transact, List.of(t0));

        assertThat(delete.exitCode()).isEqualTo("CC 0000");
        assertThat(before).containsExactly("0000000000000003", "0000000000000001", "0000000000000002");
        assertThat(result.steps()).extracting(StepResult::exitCode).containsExactly("CC 0000", "CC 0000", "CC 0000");
        assertThat(after).containsExactly("0000000000000001", "0000000000000002", "0000000000000003");
        assertThat(alternateOrder()).containsExactly("0000000000000001", "0000000000000002", "0000000000000003",
                "0000000000000000");
        assertThat(unload("TRANSACT.VSAM.KSDS")).isEqualTo(concat(t0, t1, t2, t3));
    }

    // ----------------------------------------------------------------------------------- destination choices

    /**
     * No online region configured: the SDSF step sends nothing and ends with 8 (a choice of this destination,
     * decision DJ4: the legacy cannot tell, SDSF reaching a region that is not up is not in the tree); the steps
     * after it have no COND, so the refresh goes on, as the job would on z/OS.
     */
    @Test
    void an_sdsf_step_without_a_region_ends_with_8_and_the_job_goes_on() throws IOException {
        Runner r = new Runner(Optional.empty());
        byte[] sample = bytes(legacy("app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS"));
        r.dataset("CUSTDATA.PS", sample);

        JobResult result = r.run(Jobs.named("CUSTFILE").orElseThrow());

        assertThat(result.steps()).extracting(StepResult::exitCode)
                .containsExactly("CC 0008", "CC 0000", "CC 0000", "CC 0000", "CC 0008");
        assertThat(unload("CUSTDATA.VSAM.KSDS")).isEqualTo(sample);
    }

    /** Every job of the unit is defined, as a Spring Batch job too, with the steps of its JCL. */
    @Test
    void every_job_of_the_unit_is_defined_with_the_steps_of_its_jcl() {
        assertThat(batchJobs.names()).containsSubsequence("ACCTFILE", "CARDFILE", "CUSTFILE", "XREFFILE", "TRANFILE",
                "DISCGRP", "TCATBALF", "TRANCATG", "TRANTYPE", "DUSRSECJ", "DALYREJS", "DEFGDGB", "DEFGDGD", "REPTFILE",
                "TRANIDX");
        assertThat(steps("TRANFILE")).containsExactly("CLCIFIL", "STEP05", "STEP10", "STEP15", "STEP20", "STEP25",
                "STEP30", "OPCIFIL");
        assertThat(steps("XREFFILE")).containsExactly("STEP05", "STEP10", "STEP15", "STEP20", "STEP25", "STEP30");
        assertThat(steps("DUSRSECJ")).containsExactly("PREDEL", "STEP01", "STEP02", "STEP03");
        assertThat(steps("DEFGDGD")).containsExactly("STEP10", "STEP20", "STEP30", "STEP40", "STEP50", "STEP60");
        assertThat(steps("DEFGDGB")).containsExactly("STEP05");
        assertThat(steps("TRANIDX")).containsExactly("STEP20", "STEP25", "STEP30");
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** A runner of its own: a fresh catalog and folder, the database of the product, and the region given. */
    final class Runner {

        final Path datasets = JobRunnerIT.temporaryFolder("datasetjobs-runner");
        final Catalog catalog = new Catalog(datasets, MAP, jdbc);
        final JobRunner runner;
        int runs;

        Runner(Optional<URI> region) {
            runner = new JobRunner(catalog, ProductDatabase.dataSource(), JobRunnerIT.POSTTRAN_CLOCK, new LanguageEnvironment(),
                    datasets.resolve(".spool"), Optional.empty(), region);
        }

        JobResult run(JobDefinition job) {
            return runner.run(job, Integer.toString(++runs));
        }

        void dataset(String name, byte[] data) throws IOException {
            Files.write(datasets.resolve(HLQ + name), data);
        }
    }

    /** A job that only creates a new generation of the group (IEFBR14, DISP=(NEW,CATLG,DELETE)). */
    static JobDefinition newGeneration(String base) {
        return JobDefinition.of("NEWGEN", "test", Step.exec("STEP01", "IEFBR14", "test", Dd.createGeneration("DD01", base, 1, "FB", 80)));
    }

    /** The transaction ids in the order the alternate index reads them: TRAN-PROC-TS, then insertion sequence (S11). */
    List<String> alternateOrder() {
        return jdbc.queryForList("SELECT tran_id FROM transactions.transact ORDER BY tran_proc_ts, ins_seq", String.class)
                .stream().map(String::strip).toList();
    }

    /** The condition code of every IDCAMS command of a step, from its job log, in order. */
    static List<Integer> conditionCodes(StepResult step) {
        Pattern p = Pattern.compile("FUNCTION COMPLETED, CONDITION CODE WAS (\\d+)");
        List<Integer> out = new ArrayList<>();
        for (String line : step.log()) {
            Matcher m = p.matcher(line);
            if (m.matches()) {
                out.add(Integer.parseInt(m.group(1)));
            }
        }
        return out;
    }

    static List<String> steps(String job) {
        return Jobs.named(job).orElseThrow().steps().stream().map(Step::qualifiedName).toList();
    }

    void dataset(String name, byte[] data) throws IOException {
        Files.write(DATASETS.resolve(HLQ + name), data);
    }

    static Table table(String cluster) {
        return MAP.tables().stream().filter(t -> t.entity().equals(HLQ + cluster)).findFirst().orElseThrow();
    }

    byte[] unload(String cluster) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        records.unload(table(cluster), out);
        return out.toByteArray();
    }

    /** The record with {@code key} written at {@code offset}, in code page 037. */
    static byte[] withKey(byte[] record, int offset, String key) {
        byte[] r = record.clone();
        System.arraycopy(ebcdic(key), 0, r, offset, key.length());
        return r;
    }

    static List<byte[]> split(byte[] data, int n) {
        return JobRunnerIT.split(data, n);
    }

    static byte[] concat(byte[]... parts) {
        return JobRunnerIT.concat(parts);
    }

    static byte[] ebcdic(String s) {
        return EBCDIC.encode(s);
    }

    static byte[] bytes(Path p) throws IOException {
        return Files.readAllBytes(p);
    }

    static Path legacy(String relative) {
        return ProductDatabase.legacy().resolve(relative);
    }

    /**
     * The online region as the batch side sees it: the operator API of unit online-gateway, answering every command
     * as carried out and recording it, followed by {@code " @<rows>"} when the test gives the number of rows of the
     * table being refreshed.
     */
    static final class Region {

        final HttpServer server;
        final List<String> commands = Collections.synchronizedList(new ArrayList<>());
        volatile LongSupplier rows = () -> -1;

        Region() {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            server.createContext("/api/operator/commands", exchange -> {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Matcher m = Pattern.compile("\\{\"command\":\"(.*)\"}").matcher(body);
                String command = m.matches() ? m.group(1) : "MALFORMED " + body;
                long n = rows.getAsLong();
                commands.add(n < 0 ? command : command + " @" + n);
                byte[] answer = "{\"file\":\"X\",\"open\":true,\"source\":\"stub\"}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, answer.length);
                exchange.getResponseBody().write(answer);
                exchange.close();
            });
            server.start();
        }

        URI url() {
            return URI.create("http://127.0.0.1:" + server.getAddress().getPort());
        }
    }
}
