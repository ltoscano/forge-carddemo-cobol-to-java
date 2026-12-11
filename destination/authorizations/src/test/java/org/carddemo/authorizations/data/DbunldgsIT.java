package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.authorizations.batch.DBUNLDGS;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * DBUNLDGS on the real database, over the sample unload of DBPAUTP0 ({@link Dbpautp0IT#ROOTS}, {@link
 * Dbpautp0IT#CHILDREN}): the paths the scenarios of {@code tests/scenarios/DBUNLDGS} cannot set up (their data are
 * IMS segments, outside the format of the harness). Expected values come from the sample bytes and from the source
 * ({@code legacy/app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL}), with the lines cited; the order of roots and
 * children is that of the sequence fields as unsigned bytes (decision IMS2). Not verified by execution on IMS.
 */
class DbunldgsIT {

    @TempDir
    Path work;

    final List<String> log = new ArrayList<>();

    @BeforeEach
    void load() {
        ProductDatabase.jdbc().execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1");
        DliPcb pcb = Dbpautp0IT.pcb(Psb.PSBPAUTB);
        for (Map.Entry<String, byte[]> r : Dbpautp0IT.ROOTS.entrySet()) {
            assertThat(pcb.insert(Segment.PAUTSUM0, r.getValue())).isEqualTo(DliStatus.OK);
            for (byte[] c : Dbpautp0IT.CHILDREN.get(r.getKey())) {
                assertThat(pcb.insert(Segment.PAUTDTL1, c)).isEqualTo(DliStatus.OK);
            }
        }
    }

    JobStep step(Responses responses) {
        Clock clock = Clock.fixed(Instant.parse("2022-06-10T10:00:00Z"), ZoneOffset.UTC);
        Map<String, Dataset> datasets = Map.of(
                "PASFILOP", Dataset.file("PASFILOP", work.resolve("PASFILOP")),
                "PADFILOP", Dataset.file("PADFILOP", work.resolve("PADFILOP")));
        Platform platform = new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                throw new Abend(Integer.toString(code), timing);
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
            }
        };
        return new JobStep("DBUNLDGS", Optional.of("DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N"), clock,
                new BufferedReader(new StringReader("")), datasets, log::add, platform, ProductDatabase.dataSource(), responses);
    }

    /** PA-ACCT-ID IS NUMERIC (:241) on S9(11) COMP-3: eleven digit half-bytes and a sign half-byte A to F. */
    static boolean validPacked(byte[] root) {
        for (int i = 0; i < 6; i++) {
            int hi = (root[i] >> 4) & 0xF;
            int lo = root[i] & 0xF;
            if (hi > 9 || (i < 5 ? lo > 9 : lo < 0xA)) {
                return false;
            }
        }
        return true;
    }

    static int compareKeys(byte[] a, byte[] b, int length) {
        return Arrays.compareUnsigned(a, 0, length, b, 0, length);
    }

    static byte[] concat(List<byte[]> records) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        records.forEach(out::writeBytes);
        return out.toByteArray();
    }

    /**
     * Every root with a numeric PA-ACCT-ID goes to PASFILOP (ISRT, :302-304) in key order, every child under it to
     * PADFILOP (ISRT, :321-323) in key order, root by root; the root whose key is six spaces (the last of the sample,
     * IMS2) is not numeric and is skipped with its children, without a line (:241). Each root ends its children with
     * GE and "CHILD SEG FLAG GE : Y" (:284-289); the GN that answers GB ends the loop (:249-252), then "CLOSING THE
     * FILE" (:339); RETURN-CODE is not set (0).
     */
    @Test
    void unloads_the_numeric_roots_and_their_children_in_key_order() throws IOException {
        int rc = new DBUNLDGS().run(step(Responses.NONE));

        List<byte[]> roots = Dbpautp0IT.ROOTS.values().stream()
                .sorted((a, b) -> compareKeys(a, b, 6)).filter(DbunldgsIT::validPacked).toList();
        List<byte[]> children = new ArrayList<>();
        for (byte[] r : roots) {
            Dbpautp0IT.CHILDREN.get(Dbpautp0IT.hex(Arrays.copyOf(r, 6))).stream()
                    .sorted(Comparator.comparing(c -> c, (a, b) -> compareKeys(a, b, 8))).forEach(children::add);
        }
        assertThat(roots).hasSize(Dbpautp0IT.ROOTS.size() - 1);       // only the root of spaces is not numeric
        assertThat(rc).isZero();
        assertThat(Files.readAllBytes(work.resolve("PASFILOP"))).isEqualTo(concat(roots));
        assertThat(Files.readAllBytes(work.resolve("PADFILOP"))).isEqualTo(concat(children));
        List<String> expected = new ArrayList<>(List.of("STARTING PROGRAM DBUNLDGS::", "*-------------------------------------*",
                "TODAYS DATE            :220610", " "));
        roots.forEach(r -> expected.add("CHILD SEG FLAG GE : Y"));
        expected.add("CLOSING THE FILE");
        assertThat(log).containsExactlyElementsOf(expected);
    }

    /**
     * A GNP that answers anything but spaces or GE (:290-294): the status and the key feedback area are displayed, then
     * "DBUNLDGS ABENDING ...", RETURN-CODE 16 (:357-363), without "CLOSING THE FILE". The key feedback area holds the
     * key of the root the GN reached (PAUT-KEYFB X(255), cpy/PAUTBPCB.CPY:26; the rest spaces, as this translation
     * starts it). The root was inserted before the GNP, so PASFILOP holds it.
     */
    @Test
    void a_failed_gnp_displays_the_key_feedback_of_the_root_and_ends_with_16() throws IOException {
        Responses gpOnFirstGnp = (command, resource) -> command.equals("GNP")
                ? Optional.of(new Responses.Forced("GP", Map.of())) : Optional.empty();
        int rc = new DBUNLDGS().run(step(gpOnFirstGnp));

        byte[] first = Dbpautp0IT.ROOTS.values().stream().sorted((a, b) -> compareKeys(a, b, 6)).findFirst().orElseThrow();
        assertThat(rc).isEqualTo(16);
        assertThat(Files.readAllBytes(work.resolve("PASFILOP"))).isEqualTo(first);
        assertThat(work.resolve("PADFILOP")).doesNotExist();         // never opened: GSAM opens at the first call
        assertThat(log.subList(4, log.size())).containsExactly("GNP CALL FAILED  :GP",
                "KFB AREA IN CHILD:" + CodePage.CP037.decode(Arrays.copyOf(first, 6)) + " ".repeat(249),
                "DBUNLDGS ABENDING ...");
    }
}
