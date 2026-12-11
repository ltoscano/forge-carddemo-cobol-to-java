package org.carddemo.paritytests;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.carddemo.paritytests.ReplayingStandIn.ExitStatus;
import org.carddemo.paritytests.ReplayingStandIn.LogLine;
import org.carddemo.paritytests.ReplayingStandIn.None;
import org.carddemo.paritytests.ReplayingStandIn.OutputByte;
import org.carddemo.sharedcore.program.Programs;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The proof of the harness of the reference cases, before it is trusted (step 7, section 3): with a stand-in that
 * replays a recording it is green, for every case; with one byte of one output, one line of the job log or the exit
 * status changed it is red, for that reason and no other. Also: the volatile bytes are the only ones left out, and
 * no stand-in is registered as an implementation.
 */
class ReferenceHarnessProofIT {

    static List<ReferenceCase> cases() {
        return ReferenceCase.all();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void a_stand_in_that_replays_the_recording_passes(ReferenceCase c) {
        assertThat(ReferenceHarness.check(c, new ReplayingStandIn(c, new None()))).isEmpty();
    }

    /**
     * No folder under {@code references/cases/<PROGRAM>/} is passed over: a folder without its {@code case.json}
     * (a recording left half made) would be skipped in silence by the list, and its program would look covered.
     * The number of cases is not written here: a case that is added changes no proof.
     */
    @Test
    void the_cases_are_all_there() throws IOException {
        List<Path> folders = new ArrayList<>();
        try (Stream<Path> programs = Files.list(Env.references().resolve("cases"))) {
            for (Path program : programs.filter(Files::isDirectory).toList()) {
                try (Stream<Path> c = Files.list(program)) {
                    folders.addAll(c.filter(Files::isDirectory).toList());
                }
            }
        }
        assertThat(folders).allMatch(f -> Files.isRegularFile(f.resolve("case.json")));
        assertThat(cases()).hasSameSizeAs(folders);
        assertThat(cases().stream().map(ReferenceCase::program).distinct()).hasSize(9);
    }

    /** OUTFILE of CBACT01C, a sequential file: the first digit of ACCT-ID of record 1 (F0 to F9). */
    @Test
    void one_byte_changed_in_a_file_fails_on_that_byte() {
        ReferenceCase c = ReferenceCase.named("CBACT01C/readacct-step05");
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new OutputByte("OUTFILE", 1, 0, 0xF9)));
        assertThat(d).hasSize(1);
        assertThat(d.get(0)).startsWith("OUTFILE: record 1, offset 0 ");
    }

    /** ACCTFILE of CBTRN02C, a table (written back through the unloader): ACCT-ACTIVE-STATUS (offset 11) of record 37, Y to N. */
    @Test
    void one_byte_changed_in_a_table_fails_on_that_byte() {
        ReferenceCase c = ReferenceCase.named("CBTRN02C/posttran-step15");
        byte[] rec = ReferenceHarness.bytes(c.recordedOutput("ACCTFILE"));
        assertThat(rec[36 * 300 + 11] & 0xff).as("Y in cp037").isEqualTo(0xE8);
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new OutputByte("ACCTFILE", 37, 11, 0xD5)));
        assertThat(d).hasSize(1);
        assertThat(d.get(0)).startsWith("ACCTFILE: record 37, offset 11 ");
    }

    /** VBRCFILE of CBACT01C, variable length, compared as records: one character of the first record. */
    @Test
    void one_byte_changed_in_a_variable_length_file_fails_on_that_record() {
        ReferenceCase c = ReferenceCase.named("CBACT01C/readacct-step05");
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new OutputByte("VBRCFILE", 1, 5, 0xF9)));
        assertThat(d).hasSize(1);
        assertThat(d.get(0)).startsWith("VBRCFILE: record 1 (variable length, compared as records)");
    }

    /** XREFFILE of CBTRN02C is only read: a stand-in that changes it (a byte of the FILLER of record 3, kept in filler_bytes, D16) is caught. */
    @Test
    void a_dataset_only_read_and_changed_fails() {
        ReferenceCase c = ReferenceCase.named("CBTRN02C/posttran-step15");
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new OutputByte("XREFFILE", 3, 40, 0xC1)));
        assertThat(d).singleElement().asString().startsWith("XREFFILE: record 3, offset 40 ");
    }

    @Test
    void one_log_line_changed_fails_on_that_line() {
        ReferenceCase c = ReferenceCase.named("CBTRN02C/posttran-step15");
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new LogLine(2, c.recordedLog().get(1) + " ")));
        assertThat(d).hasSize(1);
        assertThat(d.get(0)).startsWith("job log line 2: ");
    }

    @Test
    void another_exit_status_fails_on_the_exit_status() {
        ReferenceCase c = ReferenceCase.named("CBTRN02C/posttran-step15");
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new ExitStatus(0)));
        assertThat(d).containsExactly("exit status: recorded 4, got 0");
    }

    /**
     * An abend case replayed without calling CEE3ABD but returning 99 all the same: the exit status agrees, and the
     * job log catches it, because the stub's line is written only by the call.
     */
    @Test
    void a_return_code_of_99_is_not_an_abend() {
        ReferenceCase c = ReferenceCase.named("CBTRN02C/no-acctfile");
        int last = c.recordedLog().size();
        List<String> d = ReferenceHarness.check(c, new ReplayingStandIn(c, new LogLine(last, "ABEND NOT CALLED")));
        assertThat(d).singleElement().asString().startsWith("job log line " + last + ": recorded \"CEE3ABD (stub)");
    }

    /** The two volatile bytes of TRAN-PROC-TS (R8) are left out, and only they: a change there passes, one byte before fails. */
    @Test
    void only_the_volatile_bytes_are_left_out() {
        ReferenceCase c = ReferenceCase.named("CBTRN02C/posttran-step15");
        assertThat(ReferenceHarness.check(c, new ReplayingStandIn(c, new OutputByte("TRANFILE", 5, 324, 0xF9)))).isEmpty();
        assertThat(ReferenceHarness.check(c, new ReplayingStandIn(c, new OutputByte("TRANFILE", 5, 323, 0xF9))))
                .singleElement().asString().startsWith("TRANFILE: record 5, offset 323 ");
    }

    /** A translation may be registered; a class of this module (a stand-in of the proofs) never. */
    @Test
    void no_stand_in_is_registered_as_an_implementation() {
        cases().stream().map(ReferenceCase::program).distinct()
                .forEach(p -> Programs.batch(p).ifPresent(i -> assertThat(i.getClass().getPackageName())
                        .as(p).doesNotStartWith("org.carddemo.paritytests")));
    }
}
