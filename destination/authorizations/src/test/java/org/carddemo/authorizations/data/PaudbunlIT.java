package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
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
import org.carddemo.authorizations.batch.PAUDBUNL;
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
 * PAUDBUNL on the real database, over the sample unload of DBPAUTP0 ({@link Dbpautp0IT#ROOTS}, {@link
 * Dbpautp0IT#CHILDREN}): the paths the scenarios of {@code tests/scenarios/PAUDBUNL} cannot set up (all 15 are in
 * {@code tests/cannot-set-up.json}). Expected values come from the sample bytes and from the source
 * ({@code legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL}), with the lines cited; the order of roots and
 * children is that of the sequence fields as unsigned bytes (decision IMS2). Not verified by execution on IMS.
 */
class PaudbunlIT {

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
                "OUTFIL1", Dataset.file("OUTFIL1", work.resolve("OUTFIL1")),
                "OUTFIL2", Dataset.file("OUTFIL2", work.resolve("OUTFIL2")));
        Platform platform = new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                throw new Abend(Integer.toString(code), timing);
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
            }
        };
        return new JobStep("PAUDBUNL", Optional.of("DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"), clock,
                new BufferedReader(new StringReader("")), datasets, log::add, platform, ProductDatabase.dataSource(), responses);
    }

    static List<byte[]> numericRootsInKeyOrder() {
        return Dbpautp0IT.ROOTS.values().stream()
                .sorted((a, b) -> DbunldgsIT.compareKeys(a, b, 6)).filter(DbunldgsIT::validPacked).toList();
    }

    static List<byte[]> childrenInKeyOrder(byte[] root) {
        return Dbpautp0IT.CHILDREN.get(Dbpautp0IT.hex(Arrays.copyOf(root, 6))).stream()
                .sorted(Comparator.comparing(c -> c, (a, b) -> DbunldgsIT.compareKeys(a, b, 8))).toList();
    }

    /**
     * Every root with a numeric PA-ACCT-ID goes to OUTFIL1 as it is (MOVE PENDING-AUTH-SUMMARY TO OPFIL1-REC, WRITE,
     * :227, :233) in key order; every child under it goes to OUTFIL2 (:270-271) as 206 bytes: ROOT-SEG-KEY, the
     * root's PA-ACCT-ID moved (:230), then the 200 bytes of the child. The sample's packed keys carry the preferred
     * sign C (checked below), so the numeric move leaves their six bytes as they are. The root whose key is six spaces
     * (the last of the sample, IMS2) is not numeric and is skipped with its children, without a line (:232). Each
     * root ends its children with GE and "CHILD SEG FLAG GE : Y" (:273-278); the GN that answers GB ends the loop
     * (:239-242), then "CLOSING THE FILE" and the two CLOSEs, which answer 00 and display nothing (:289-304);
     * RETURN-CODE is not set (0).
     */
    @Test
    void unloads_the_numeric_roots_and_their_children_in_key_order() throws IOException {
        int rc = new PAUDBUNL().run(step(Responses.NONE));

        List<byte[]> roots = numericRootsInKeyOrder();
        assertThat(roots).hasSize(Dbpautp0IT.ROOTS.size() - 1);       // only the root of spaces is not numeric
        assertThat(roots).allSatisfy(r -> assertThat(r[5] & 0x0F).isEqualTo(0x0C));
        List<byte[]> children = new ArrayList<>();
        for (byte[] r : roots) {
            for (byte[] c : childrenInKeyOrder(r)) {
                byte[] rec = new byte[206];
                System.arraycopy(r, 0, rec, 0, 6);
                System.arraycopy(c, 0, rec, 6, 200);
                children.add(rec);
            }
        }
        assertThat(children).isNotEmpty();
        assertThat(rc).isZero();
        assertThat(Files.readAllBytes(work.resolve("OUTFIL1"))).isEqualTo(DbunldgsIT.concat(roots));
        assertThat(Files.readAllBytes(work.resolve("OUTFIL2"))).isEqualTo(DbunldgsIT.concat(children));
        List<String> expected = new ArrayList<>(List.of("STARTING PROGRAM PAUDBUNL::", "*-------------------------------------*",
                "TODAYS DATE            :220610", " "));
        roots.forEach(r -> expected.add("CHILD SEG FLAG GE : Y"));
        expected.add("CLOSING THE FILE");
        assertThat(log).containsExactlyElementsOf(expected);
    }

    /**
     * A GNP that answers anything but spaces or GE (:279-283): the status and the key feedback area are displayed, then
     * "IMSUNLOD ABENDING ...", RETURN-CODE 16 (:308-314), without "CLOSING THE FILE". The key feedback area holds the
     * key of the root the GN reached (PAUT-KEYFB X(255), cpy/PAUTBPCB.CPY:26). The root was written before the GNP
     * (:233), so OUTFIL1 holds it; OUTFIL2 was opened (:194) and holds nothing.
     */
    @Test
    void a_failed_gnp_displays_the_key_feedback_of_the_root_and_ends_with_16() throws IOException {
        Responses gpOnFirstGnp = (command, resource) -> command.equals("GNP")
                ? Optional.of(new Responses.Forced("GP", Map.of())) : Optional.empty();
        int rc = new PAUDBUNL().run(step(gpOnFirstGnp));

        byte[] first = numericRootsInKeyOrder().get(0);
        assertThat(rc).isEqualTo(16);
        assertThat(Files.readAllBytes(work.resolve("OUTFIL1"))).isEqualTo(first);
        assertThat(Files.readAllBytes(work.resolve("OUTFIL2"))).isEmpty();
        assertThat(log.subList(4, log.size())).containsExactly("GNP CALL FAILED  :GP",
                "KFB AREA IN CHILD:" + CodePage.CP037.decode(Arrays.copyOf(first, 6)) + " ".repeat(249),
                "IMSUNLOD ABENDING ...");
    }

    /**
     * A root GN that answers anything but spaces or GB (:243-246): "AUTH SUM  GN FAILED  :" and the status, the key
     * feedback area, then "IMSUNLOD ABENDING ...", RETURN-CODE 16. Forced on the first GN, nothing is written.
     */
    @Test
    void a_failed_root_gn_ends_with_16_before_anything_is_written() throws IOException {
        Responses aiOnGn = (command, resource) -> command.equals("GN")
                ? Optional.of(new Responses.Forced("AI", Map.of())) : Optional.empty();
        int rc = new PAUDBUNL().run(step(aiOnGn));

        assertThat(rc).isEqualTo(16);
        assertThat(Files.readAllBytes(work.resolve("OUTFIL1"))).isEmpty();
        assertThat(Files.readAllBytes(work.resolve("OUTFIL2"))).isEmpty();
        assertThat(log.subList(4, log.size())).containsExactly("AUTH SUM  GN FAILED  :AI",
                "KEY FEEDBACK AREA    :" + " ".repeat(255), "IMSUNLOD ABENDING ...");
    }

    /**
     * An OPEN of OPFILE2 that answers anything but spaces or 00 (:194-200): "ERROR IN OPENING OPFILE2:" and the status,
     * then "IMSUNLOD ABENDING ...", RETURN-CODE 16; no DL/I call is made and nothing is closed.
     */
    @Test
    void a_failed_open_of_the_second_file_ends_with_16_before_any_dli_call() {
        List<String> announced = new ArrayList<>();
        Responses openFails = (command, resource) -> {
            announced.add(command + " " + resource);
            return command.equals("OPEN") && resource.equals("OUTFIL2")
                    ? Optional.of(new Responses.Forced("37", Map.of())) : Optional.empty();
        };
        int rc = new PAUDBUNL().run(step(openFails));

        assertThat(rc).isEqualTo(16);
        assertThat(announced).containsExactly("OPEN OUTFIL1", "OPEN OUTFIL2");
        assertThat(log.subList(4, log.size())).containsExactly("ERROR IN OPENING OPFILE2:37", "IMSUNLOD ABENDING ...");
    }
}
