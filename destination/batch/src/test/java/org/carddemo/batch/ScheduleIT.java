package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sql.DataSource;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.runner.StepResult;
import org.carddemo.batch.schedule.Node;
import org.carddemo.batch.schedule.NodeGuard;
import org.carddemo.batch.schedule.NodeGuard.Outcome;
import org.carddemo.batch.schedule.NodeLauncher;
import org.carddemo.batch.schedule.ScheduleProperties;
import org.carddemo.batch.schedule.ScheduleRun;
import org.carddemo.batch.schedule.ScheduleTimers;
import org.carddemo.batch.schedule.Scheduler;
import org.carddemo.batch.schedule.Schedules;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * The chains of the schedulers (issue #61, unit batch-schedule), on the real database: each launch of a job goes
 * through the guard, whose records are the Spring Batch metadata tables of the product.
 *
 * <p>Oracle (issue #61), never the implementation: the Control-M definitions
 * ({@code legacy/app/scheduler/CardDemo.controlm}: folders, in-conditions, out-conditions, ODATE "ODAT"), the CA7
 * listing ({@code legacy/app/scheduler/CardDemo.ca7}: which job triggers which, under which SCHID), the order of the
 * {@code put} lines of the four scripts ({@code legacy/scripts/}), and {@code CLOSEFIL.jcl}/{@code OPENFIL.jcl}
 * for the operator commands. Each expected value below cites its lines. Where the expected value rests on a reading
 * of this destination rather than on the oracle alone (how the CA7 listing is cut into nodes, BS2; what ends OK,
 * BS3; a rerun after NOTOK, BS5; a script that does not stop, BS6), the test says which decision it is.
 *
 * <p>Most tests run the chains with a launcher of this test in place of the jobs ({@link Recorder}): what is checked
 * is which job the scheduler starts, when, and what it does with the end, not the jobs, which their own tests check.
 * The last tests run the real CLOSEFIL and OPENFIL against a stub of the online region, as {@code DatasetJobsIT}
 * does. Every test uses its own ODATE: the metadata tables are not emptied between tests.
 */
@SpringBootTest
class ScheduleIT {

    static final Path DATASETS = JobRunnerIT.temporaryFolder("schedule");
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
    JobRepository repository;

    @Autowired
    JobOperator operator;

    @Autowired
    BatchJobs batchJobs;

    @Autowired
    Scheduler applicationScheduler;

    @Autowired
    ScheduleTimers applicationTimers;

    Recorder recorder;
    Scheduler scheduler;

    @BeforeEach
    void scheduler() {
        recorder = new Recorder();
        scheduler = new Scheduler(Schedules.all(), new NodeGuard(repository, operator), recorder);
        recorder.scheduler = scheduler;
        REGION.commands.clear();
        REGION.status = 200;
    }

    // ------------------------------------------------------------------------------------------------ Control-M

    /**
     * DAILY-TransactionBackup ({@code CardDemo.controlm:3-25}): CLOSEFIL has no in-condition and makes
     * {@code DAILY-TransactionBackup-CLOSEFIL} (:5); TRANBKP waits for it (:9), deletes it and makes its own
     * (:10-11); WAITSTEP likewise (:15-17); OPENFIL waits for WAITSTEP's and deletes it (:21-22). So the four run in
     * that order, each seeing only its predecessor's condition, and none is left at the end.
     */
    @Test
    void daily_folder_runs_its_jobs_in_the_order_of_their_conditions() {
        LocalDate odate = LocalDate.of(2025, 1, 1);
        recorder.odate = odate;

        ScheduleRun run = scheduler.order(List.of("controlm-1"), odate);

        assertThat(run.ran()).containsExactly("controlm-1/CLOSEFIL", "controlm-1/TRANBKP", "controlm-1/WAITSTEP",
                "controlm-1/OPENFIL");
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "TRANBKP", "WAITSTEP", "OPENFIL");
        assertThat(recorder.conditionsAtStart).containsExactly(
                Set.of(),
                Set.of("DAILY-TransactionBackup-CLOSEFIL"),
                Set.of("DAILY-TransactionBackup-TRANBKP"),
                Set.of("DAILY-TransactionBackup-WAITSTEP"));
        assertThat(scheduler.conditions(odate)).isEmpty();
        assertThat(run.waiting()).isEmpty();
        assertThat(run.endedOk()).isTrue();
    }

    /**
     * Conditions across folders, and their ODATE: the first job of the SMART folder WEEKLY-DisclosureGroupsRefresh
     * (:33-34) and TRANEXTR of the second WEEKLY-TransactionTypesDBRefresh (:58-59) wait for
     * {@code WEEKLY-TransactionTypesDBRefresh-MNTTRDB2}, which only MNTTRDB2 of folder 2 makes (:28), all with
     * {@code ODATE="ODAT"}: ordered alone they wait; MNTTRDB2 ended for another date does not release them; once it
     * has ended for theirs, both start, then the rest of the SMART folder in its order (:39-53). Each SMART folder
     * deletes the condition when it ends (:55, :62), so none is left for that date, while the other date keeps it.
     */
    @Test
    void conditions_cross_folders_and_belong_to_their_odate() {
        LocalDate odate = LocalDate.of(2025, 1, 4);
        LocalDate dayBefore = odate.minusDays(1);

        ScheduleRun alone = scheduler.order(List.of("controlm-3", "controlm-4"), odate);
        assertThat(alone.ran()).isEmpty();
        assertThat(waiting(alone)).containsEntry("controlm-3/CLOSEFIL", List.of("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2"))
                .containsEntry("controlm-4/TRANEXTR", List.of("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2"))
                .containsEntry("controlm-3/DISCGRP", List.of("WEEKLY-DisclosureGroupsRefresh-CLOSEFIL"));

        assertThat(scheduler.order(List.of("controlm-2"), dayBefore).ran()).containsExactly("controlm-2/MNTTRDB2");
        assertThat(scheduler.order(List.of("controlm-3", "controlm-4"), odate).ran()).isEmpty();

        assertThat(scheduler.order(List.of("controlm-2"), odate).ran()).containsExactly("controlm-2/MNTTRDB2");
        assertThat(scheduler.conditions(odate)).containsExactly("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2");

        ScheduleRun released = scheduler.order(List.of("controlm-3", "controlm-4"), odate);
        assertThat(released.ran()).containsExactly("controlm-3/CLOSEFIL", "controlm-4/TRANEXTR", "controlm-3/DISCGRP",
                "controlm-3/WAITSTEP", "controlm-3/OPENFIL");
        assertThat(recorder.members()).containsExactly("MNTTRDB2", "MNTTRDB2", "CLOSEFIL", "TRANEXTR", "DISCGRP",
                "WAITSTEP", "OPENFIL");
        assertThat(released.waiting()).isEmpty();
        assertThat(scheduler.conditions(odate)).isEmpty();
        assertThat(scheduler.conditions(dayBefore)).containsExactly("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2");
    }

    /**
     * The three weekly folders ordered together run as above in one order. Ordered without folder 3, the SMART
     * folder of TRANEXTR ends and deletes the condition (:62) that folder 3's CLOSEFIL waits for (:34): folder 3,
     * ordered afterwards for the same date, waits. An oddity of the definitions, kept.
     */
    @Test
    void the_weekly_folders_together_and_the_condition_deleted_by_the_other_smart_folder() {
        LocalDate together = LocalDate.of(2025, 1, 11);
        assertThat(scheduler.order(List.of("controlm-2", "controlm-3", "controlm-4"), together).ran()).containsExactly(
                "controlm-2/MNTTRDB2", "controlm-3/CLOSEFIL", "controlm-4/TRANEXTR", "controlm-3/DISCGRP",
                "controlm-3/WAITSTEP", "controlm-3/OPENFIL");
        assertThat(scheduler.conditions(together)).isEmpty();

        LocalDate apart = LocalDate.of(2025, 1, 18);
        assertThat(scheduler.order(List.of("controlm-2", "controlm-4"), apart).ran())
                .containsExactly("controlm-2/MNTTRDB2", "controlm-4/TRANEXTR");
        assertThat(scheduler.conditions(apart)).isEmpty();
        ScheduleRun late = scheduler.order(List.of("controlm-3"), apart);
        assertThat(late.ran()).isEmpty();
        assertThat(waiting(late)).containsEntry("controlm-3/CLOSEFIL", List.of("WEEKLY-TransactionTypesDBRefresh-MNTTRDB2"));
    }

    /**
     * The failure path in Control-M: INTCALC of MONTHLY-InterestCalculation ends NOTOK, so its out-conditions are not
     * made (:71-72): CLOSEFIL's condition stays (:66) and COMBTRAN, WAITSTEP and OPENFIL wait (:76, :82, :88). Ordered
     * again for the same date once INTCALC can end OK, INTCALC runs again and the rest follows (decision BS5); CLOSEFIL,
     * which ended OK, is refused by the guard.
     */
    @Test
    void a_job_that_ends_notok_stops_its_successors_until_it_is_run_again() {
        LocalDate odate = LocalDate.of(2025, 2, 1);
        recorder.failing.add("controlm-5/INTCALC");

        ScheduleRun failed = scheduler.order(List.of("controlm-5"), odate);

        assertThat(failed.ran()).containsExactly("controlm-5/CLOSEFIL", "controlm-5/INTCALC");
        assertThat(failed.entries()).extracting(ScheduleRun.Entry::outcome).containsExactly(Outcome.ENDED_OK, Outcome.ENDED_NOTOK);
        assertThat(waiting(failed)).containsOnlyKeys("controlm-5/COMBTRAN", "controlm-5/WAITSTEP", "controlm-5/OPENFIL")
                .containsEntry("controlm-5/COMBTRAN", List.of("MONTHLY-InterestCalculation-INTCALC"));
        assertThat(scheduler.conditions(odate)).containsExactly("MONTHLY-InterestCalculation-CLOSEFIL");
        assertThat(failed.endedOk()).isFalse();

        recorder.failing.clear();
        ScheduleRun again = scheduler.order(List.of("controlm-5"), odate);

        assertThat(again.entries()).extracting(e -> e.node().id(), ScheduleRun.Entry::outcome).containsExactly(
                org.assertj.core.groups.Tuple.tuple("controlm-5/CLOSEFIL", Outcome.REFUSED_ENDED),
                org.assertj.core.groups.Tuple.tuple("controlm-5/INTCALC", Outcome.ENDED_OK),
                org.assertj.core.groups.Tuple.tuple("controlm-5/COMBTRAN", Outcome.ENDED_OK),
                org.assertj.core.groups.Tuple.tuple("controlm-5/WAITSTEP", Outcome.ENDED_OK),
                org.assertj.core.groups.Tuple.tuple("controlm-5/OPENFIL", Outcome.ENDED_OK));
        assertThat(scheduler.conditions(odate)).isEmpty();
        assertThat(again.endedOk()).isTrue();
    }

    // ------------------------------------------------------------------------------------------------------ CA7

    /** CA7 page 1 (:18-149): CLOSEFIL, CBPAUP0J (:43), POSTTRAN (:70), WAITSTEP (:97), OPENFIL (:124). */
    @Test
    void ca7_page_1_runs_its_trigger_chain() {
        ScheduleRun run = scheduler.order(List.of("ca7-1"), LocalDate.of(2025, 3, 1));
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "CBPAUP0J", "POSTTRAN", "WAITSTEP", "OPENFIL");
        assertThat(run.endedOk()).isTrue();
    }

    /** The failure path in CA7: POSTTRAN ends NOTOK, so it triggers nothing (:96-97): WAITSTEP and OPENFIL never run. */
    @Test
    void ca7_a_job_that_ends_notok_triggers_nothing() {
        recorder.failing.add("ca7-1/POSTTRAN.030@72");
        ScheduleRun run = scheduler.order(List.of("ca7-1"), LocalDate.of(2025, 3, 2));
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "CBPAUP0J", "POSTTRAN");
        assertThat(run.endedOk()).isFalse();
    }

    /**
     * CA7 page 2 (:159-455), read as decision BS2 says: every trigger of the listing holds (each job after the job
     * that triggers it), the same job under SCHID 030, 031 and 032 is three nodes (WAITSTEP at :191, :300, :332),
     * CLOSEFIL1 and CLOSEFIL2 run member CLOSEFIL (:225, :252), and CLOSEFIL 030, triggered by both WAITSTEPs (:303,
     * :335), runs once: its second launch is refused by the guard.
     */
    @Test
    void ca7_page_2_two_branches_meet_and_the_same_job_under_another_schid_is_another_node() {
        ScheduleRun run = scheduler.order(List.of("ca7-2"), LocalDate.of(2025, 3, 3));
        List<String> ran = run.ran();
        String p = "ca7-2/";
        String[][] triggers = {
            {"CLOSEFIL@159", "TRANTYPE.030@164"}, {"TRANTYPE.030@164", "WAITSTEP.030@191"},
            {"WAITSTEP.030@191", "CLOSEFIL1.031@219"}, {"WAITSTEP.030@191", "CLOSEFIL2.032@246"},
            {"CLOSEFIL1.031@219", "TRANCATG.031@273"}, {"CLOSEFIL2.032@246", "TCATBALF.032@305"},
            {"TRANCATG.031@273", "WAITSTEP.031@300"}, {"TCATBALF.032@305", "WAITSTEP.032@332"},
            {"WAITSTEP.031@300", "CLOSEFIL.030@337"}, {"WAITSTEP.032@332", "CLOSEFIL.030@337"},
            {"CLOSEFIL.030@337", "READACCT.030@342"}, {"READACCT.030@342", "READCARD.030@369"},
            {"READCARD.030@369", "READCUST.030@396"}, {"READCUST.030@396", "READXREF.030@423"},
            {"READXREF.030@423", "WAITSTEP.030@450"}, {"WAITSTEP.030@450", "OPENFIL.030@455"}};
        for (String[] t : triggers) {
            assertThat(ran).as("%s triggers %s", t[0], t[1]).contains(p + t[0], p + t[1]);
            assertThat(ran.indexOf(p + t[0])).as("%s before %s", t[0], t[1]).isLessThan(ran.indexOf(p + t[1]));
        }
        assertThat(ran).hasSize(16).doesNotHaveDuplicates();
        assertThat(run.entries()).filteredOn(e -> e.node().id().equals(p + "CLOSEFIL.030@337"))
                .extracting(ScheduleRun.Entry::outcome).containsExactly(Outcome.ENDED_OK, Outcome.REFUSED_ENDED);
        assertThat(recorder.members()).filteredOn("CLOSEFIL"::equals).hasSize(4);   // root, CLOSEFIL1, CLOSEFIL2, 030
        assertThat(recorder.members()).filteredOn("WAITSTEP"::equals).hasSize(4);   // :191, :300, :332, :450
        assertThat(run.endedOk()).isTrue();
    }

    /**
     * CA7 page 3 (:465-570): CREASTMT (:468), TXT2PDF1 (:495), WAITSTEP (:522), OPENFIL (:527) under 030; that
     * OPENFIL triggers CLOSEFIL 031 (:531-532); PRTCATBL (:537), WAITSTEP (:564), OPENFIL (:569) under 031.
     */
    @Test
    void ca7_page_3_triggers_txt2pdf1_and_goes_on_under_schid_031() {
        ScheduleRun run = scheduler.order(List.of("ca7-3"), LocalDate.of(2025, 3, 4));
        assertThat(run.ran()).containsExactly("ca7-3/CLOSEFIL@465", "ca7-3/CREASTMT.030@470", "ca7-3/TXT2PDF1.030@497",
                "ca7-3/WAITSTEP.030@524", "ca7-3/OPENFIL.030@529", "ca7-3/CLOSEFIL.031@534", "ca7-3/PRTCATBL.031@539",
                "ca7-3/WAITSTEP.031@566", "ca7-3/OPENFIL.031@569");
    }

    // -------------------------------------------------------------------------------------------------- scripts

    /** The four scripts, one command each, in the order of their {@code put} lines. */
    @Test
    void each_script_runs_its_jobs_in_the_order_of_its_puts() {
        LocalDate odate = LocalDate.of(2025, 4, 1);
        scheduler.order(List.of("posting"), odate);                                    // run_posting.sh:13-34
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "ACCTFILE", "TCATBALF", "TRANBKP", "POSTTRAN",
                "TRANIDX", "OPENFIL");
        recorder.runs.clear();
        scheduler.order(List.of("interest"), odate);                                   // run_interest_calc.sh:15-34
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "INTCALC", "TRANBKP", "COMBTRAN", "TRANIDX", "OPENFIL");
        recorder.runs.clear();
        scheduler.order(List.of("refresh"), odate);                                    // remote_refresh.sh:13-50
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "ACCTFILE", "CARDFILE", "XREFFILE", "CUSTFILE",
                "TRANFILE", "DISCGRP", "TCATBALF", "TRANCATG", "TRANTYPE", "DUSRSECJ", "OPENFIL");
        recorder.runs.clear();
        scheduler.order(List.of("full-batch"), odate);                                 // run_full_batch.sh:13-66
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "ACCTFILE", "CARDFILE", "XREFFILE", "CUSTFILE",
                "TRANBKP", "DISCGRP", "TCATBALF", "TRANTYPE", "DUSRSECJ", "POSTTRAN", "INTCALC", "TRANBKP", "COMBTRAN",
                "TRANIDX", "OPENFIL");
    }

    /**
     * A script submits every job without looking at how the one before ended (each {@code put} of
     * {@code run_posting.sh:13-34} is unconditional; decision BS6): POSTTRAN ending NOTOK does not stop TRANIDX and
     * OPENFIL.
     */
    @Test
    void a_script_goes_on_after_a_job_that_ends_notok() {
        recorder.failing.add("posting/POSTTRAN@26");
        ScheduleRun run = scheduler.order(List.of("posting"), LocalDate.of(2025, 4, 2));
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "ACCTFILE", "TCATBALF", "TRANBKP", "POSTTRAN",
                "TRANIDX", "OPENFIL");
        assertThat(run.endedOk()).isFalse();
    }

    // ---------------------------------------------------------------------------------------------- the guard

    /** The same chain ordered twice for the same date runs nothing the second time (decision S4). */
    @Test
    void the_guard_refuses_a_job_instance_that_has_ended_ok() {
        LocalDate odate = LocalDate.of(2025, 5, 1);
        scheduler.order(List.of("controlm-1"), odate);
        scheduler.order(List.of("ca7-1"), odate);
        scheduler.order(List.of("posting"), odate);
        int runs = recorder.runs.size();

        ScheduleRun daily = scheduler.order(List.of("controlm-1"), odate);
        ScheduleRun ca7 = scheduler.order(List.of("ca7-1"), odate);
        ScheduleRun posting = scheduler.order(List.of("posting"), odate);

        assertThat(recorder.runs).hasSize(runs);
        assertThat(daily.entries()).extracting(ScheduleRun.Entry::outcome).containsOnly(Outcome.REFUSED_ENDED);
        assertThat(daily.endedBefore()).extracting(Node::id).containsExactly("controlm-1/TRANBKP", "controlm-1/WAITSTEP",
                "controlm-1/OPENFIL");
        assertThat(ca7.entries()).extracting(ScheduleRun.Entry::outcome).hasSize(5).containsOnly(Outcome.REFUSED_ENDED);
        assertThat(posting.entries()).extracting(ScheduleRun.Entry::outcome).hasSize(7).containsOnly(Outcome.REFUSED_ENDED);
        assertThat(scheduler.order(List.of("controlm-1"), odate.plusDays(1)).ran()).hasSize(4);   // another ODATE
    }

    /**
     * While a job instance runs, a second launch of it is refused, from another thread as from another process:
     * the timer and the command go through the same guard.
     */
    @Test
    void the_guard_refuses_a_job_instance_that_is_running() throws Exception {
        LocalDate odate = LocalDate.of(2025, 5, 2);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        recorder.block = node -> {
            if (node.id().equals("ca7-1/CLOSEFIL@18")) {
                started.countDown();
                await(release);
            }
        };
        CompletableFuture<ScheduleRun> first = CompletableFuture.supplyAsync(() -> scheduler.order(List.of("ca7-1"), odate));
        assertThat(started.await(30, TimeUnit.SECONDS)).isTrue();

        ScheduleRun second = scheduler.order(List.of("ca7-1"), odate);

        assertThat(second.entries()).extracting(e -> e.node().id(), ScheduleRun.Entry::outcome)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("ca7-1/CLOSEFIL@18", Outcome.REFUSED_RUNNING));
        assertThat(second.endedOk()).isFalse();
        release.countDown();
        assertThat(first.get(30, TimeUnit.SECONDS).ran()).hasSize(5);
        assertThat(recorder.members()).filteredOn("CLOSEFIL"::equals).hasSize(1);
    }

    // --------------------------------------------------------------------------------------------- the timers

    /**
     * No timer fires unless enabled: the application's timers are disabled by default and create none; timers built
     * on a calendar that fires every second create none and order nothing while disabled. The same calendar,
     * enabled, orders the chain for the clock's date, through the same guard as the command: a command for that date
     * afterwards runs nothing again.
     */
    @Test
    void no_timer_fires_unless_enabled() throws Exception {
        assertThat(applicationTimers.enabled()).isFalse();
        assertThat(applicationTimers.scheduled()).isZero();

        Clock clock = Clock.fixed(LocalDate.of(2025, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        List<ScheduleProperties.Entry> everySecond = List.of(new ScheduleProperties.Entry("* * * * * *", List.of("controlm-1")));
        List<LocalDate> fired = Collections.synchronizedList(new ArrayList<>());
        try (ScheduleTimers disabled = new ScheduleTimers(new ScheduleProperties.Timers(false, everySecond), clock,
                (chains, odate) -> fired.add(odate))) {
            disabled.start();
            Thread.sleep(3_000);
            assertThat(disabled.scheduled()).isZero();
            assertThat(fired).isEmpty();
        }

        try (ScheduleTimers enabled = new ScheduleTimers(new ScheduleProperties.Timers(true, everySecond), clock,
                (chains, odate) -> {
                    scheduler.order(chains, odate);
                    fired.add(odate);
                })) {
            enabled.start();
            long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
            while (fired.isEmpty() && System.nanoTime() < deadline) {
                Thread.sleep(100);
            }
            assertThat(enabled.scheduled()).isEqualTo(1);
        }
        assertThat(fired).isNotEmpty().allMatch(LocalDate.of(2025, 6, 1)::equals);
        assertThat(recorder.members()).containsExactly("CLOSEFIL", "TRANBKP", "WAITSTEP", "OPENFIL");
        assertThat(scheduler.order(List.of("controlm-1"), LocalDate.of(2025, 6, 1)).ran()).isEmpty();
    }

    // ------------------------------------------------------------------------------- CLOSEFIL and OPENFIL, real

    /**
     * CLOSEFIL and OPENFIL send the five operator commands of their ISFIN to the region, in order
     * ({@code CLOSEFIL.jcl:26-30}, {@code OPENFIL.jcl:26-30}; decision S5), and end with 0 when the region carries
     * them out.
     */
    @Test
    void closefil_and_openfil_send_the_operator_commands_of_the_region() {
        JobResult close = batchJobs.result(batchJobs.launch("CLOSEFIL").getId());
        JobResult open = batchJobs.result(batchJobs.launch("OPENFIL").getId());

        assertThat(close.steps()).extracting(StepResult::step, StepResult::exitCode)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("CLCIFIL", "CC 0000"));
        assertThat(open.steps()).extracting(StepResult::step, StepResult::exitCode)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("OPCIFIL", "CC 0000"));
        assertThat(REGION.commands).containsExactly(
                "CEMT SET FIL(TRANSACT ) CLO", "CEMT SET FIL(CCXREF ) CLO", "CEMT SET FIL(ACCTDAT ) CLO",
                "CEMT SET FIL(CXACAIX ) CLO", "CEMT SET FIL(USRSEC ) CLO",
                "CEMT SET FIL(TRANSACT ) OPE", "CEMT SET FIL(CCXREF ) OPE", "CEMT SET FIL(ACCTDAT ) OPE",
                "CEMT SET FIL(CXACAIX ) OPE", "CEMT SET FIL(USRSEC ) OPE");
    }

    /**
     * The scheduler of the application, with the real jobs: when the region refuses to close the files, CLOSEFIL
     * ends with condition code 8 (the SDSF step's, decision DJ4), which is NOTOK (decision BS3), so TRANBKP, which
     * waits for CLOSEFIL's condition (:9), does not start: no batch job runs on files the region still has open.
     */
    @Test
    void the_application_scheduler_stops_the_daily_folder_when_the_region_refuses_to_close() {
        REGION.status = 400;
        LocalDate odate = LocalDate.of(2025, 7, 1);

        ScheduleRun run = applicationScheduler.order(List.of("controlm-1"), odate);

        assertThat(run.entries()).extracting(e -> e.node().id(), ScheduleRun.Entry::outcome, ScheduleRun.Entry::exitCode)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("controlm-1/CLOSEFIL", Outcome.ENDED_NOTOK, "CC 0008"));
        assertThat(waiting(run)).containsEntry("controlm-1/TRANBKP", List.of("DAILY-TransactionBackup-CLOSEFIL"));
        assertThat(REGION.commands).hasSize(5);
    }

    /**
     * What ends OK (decision BS3, from Control-M's documented default MAXCCOK 4, not from the oracle): condition code
     * 4 is OK, 8 is NOTOK, an abend is NOTOK.
     */
    @Test
    void a_job_ends_ok_up_to_condition_code_4() {
        assertThat(NodeLauncher.of(result(StepResult.Status.RAN, 4)).ok()).isTrue();
        assertThat(NodeLauncher.of(result(StepResult.Status.RAN, 8)).ok()).isFalse();
        assertThat(NodeLauncher.of(result(StepResult.Status.ABENDED, 0)).ok()).isFalse();
    }

    // ------------------------------------------------------------------------------------------------- helpers

    static JobResult result(StepResult.Status status, int rc) {
        return new JobResult("J", "1", List.of(new StepResult("S", "P", status, rc,
                status == StepResult.Status.ABENDED ? "U0999" : "", List.of(), "")));
    }

    static Map<String, List<String>> waiting(ScheduleRun run) {
        Map<String, List<String>> w = new HashMap<>();
        run.waiting().forEach((n, missing) -> w.put(n.id(), missing));
        return w;
    }

    static void await(CountDownLatch latch) {
        try {
            latch.await(60, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * The launcher of this test: records each node it is asked to run (and, when {@link #odate} is set, the
     * Control-M conditions of that ODATE at that moment), and ends it OK unless its id is in {@link #failing}.
     */
    static final class Recorder implements NodeLauncher {

        final List<Node> runs = Collections.synchronizedList(new ArrayList<>());
        final List<Set<String>> conditionsAtStart = Collections.synchronizedList(new ArrayList<>());
        final Set<String> failing = Collections.synchronizedSet(new HashSet<>());
        volatile java.util.function.Consumer<Node> block = n -> {
        };
        volatile Scheduler scheduler;
        volatile LocalDate odate;

        @Override
        public JobEnd run(Node node) {
            runs.add(node);
            if (odate != null) {
                conditionsAtStart.add(Set.copyOf(scheduler.conditions(odate)));
            }
            block.accept(node);
            return failing.contains(node.id()) ? new JobEnd(false, "CC 0012") : new JobEnd(true, "CC 0000");
        }

        List<String> members() {
            return runs.stream().map(Node::member).toList();
        }
    }

    /** A stub of the online region's operator API (unit online-gateway), answering with {@link #status}. */
    static final class Region {

        final HttpServer server;
        final List<String> commands = Collections.synchronizedList(new ArrayList<>());
        volatile int status = 200;

        Region() {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            server.createContext("/api/operator/commands", exchange -> {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Matcher m = Pattern.compile("\\{\"command\":\"(.*)\"}").matcher(body);
                commands.add(m.matches() ? m.group(1) : "MALFORMED " + body);
                byte[] answer = (status == 200 ? "{\"file\":\"X\",\"open\":false,\"source\":\"stub\"}"
                        : "{\"title\":\"refused\",\"status\":" + status + "}").getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(status, answer.length);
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
