package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The hook of the DL/I calls on DBPAUTP0 (decision PC1, the rule of {@link Dbpautp0} "Forced answers", decision ADRR1),
 * on the real database ({@link ProductDatabase}) holding the first two roots of the sample unload and their children
 * ({@link Dbpautp0IT#ROOTS}, {@link Dbpautp0IT#CHILDREN}). Expected values come from the sample's bytes, from the
 * copybooks (CIPAUSMY, CIPAUDTY, PAUTBPCB under {@code legacy/app/app-authorization-ims-db2-mq/cpy/}) and from the
 * rule, with the line cited. IMS does not run here.
 */
class DliResponsesIT {

    static final HexFormat HEX = HexFormat.of();
    static final String ROOT_1 = "00000000001c";      // the first root of the sample in key order
    static final String ROOT_2 = "00000000005c";      // the second

    /** A test's script: every call announced, in order, and the answers forced by (command, resource, occurrence). */
    static final class Script implements Responses {
        final List<String> announced = new ArrayList<>();
        final Map<String, Forced> forced = new HashMap<>();
        private final Map<String, Integer> count = new HashMap<>();

        Script force(String command, String resource, int occurrence, String response, Map<String, String> detail) {
            forced.put(command + " " + resource + " " + occurrence, new Forced(response, detail));
            return this;
        }

        @Override
        public Optional<Forced> at(String command, String resource) {
            String call = command + " " + resource;
            announced.add(call);
            int n = count.merge(call, 1, Integer::sum);
            return Optional.ofNullable(forced.get(call + " " + n));
        }
    }

    @BeforeEach
    void load() {
        ProductDatabase.jdbc().execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1");
        DliPcb pcb = Dbpautp0IT.pcb(Psb.PSBPAUTB);
        for (String root : List.of(ROOT_1, ROOT_2)) {
            assertThat(pcb.insert(Segment.PAUTSUM0, Dbpautp0IT.ROOTS.get(root))).isEqualTo(DliStatus.OK);
            for (byte[] c : Dbpautp0IT.CHILDREN.get(root)) {
                assertThat(pcb.insert(Segment.PAUTDTL1, c)).isEqualTo(DliStatus.OK);
            }
        }
    }

    static DliPcb pcb(Responses responses) {
        return Dbpautp0.batch(ProductDatabase.dataSource(), Psb.PSBPAUTB, new Dbpautp0IT.Commits(), responses).pcb();
    }

    static byte[] firstChild(String root) {
        return Dbpautp0IT.CHILDREN.get(root).stream().sorted((a, b) -> Arrays.compareUnsigned(a, 0, 8, b, 0, 8)).findFirst().orElseThrow();
    }

    static int rows(String table) {
        return ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM authorizations." + table, Integer.class);
    }

    static String text(byte[] segment, int offset, int length) {
        return CodePage.CP037.decode(Arrays.copyOfRange(segment, offset, offset + length));
    }

    /**
     * Rule 1: a forced status other than spaces is not performed. A GNP forced GE gives no segment and the status GE;
     * the position stays where the GU left it, so the next GNP gives the first child of that root. An ISRT forced II
     * inserts nothing; a REPL forced GE after a get changes nothing and ends the hold, so a REPL after it answers DJ
     * ({@code DliStatus.NO_PRECEDING_GET}).
     */
    @Test
    void a_forced_failure_is_not_performed() {
        Script script = new Script()
                .force("GNP", "PAUTDTL1", 1, "GE", Map.of())
                .force("ISRT", "PAUTSUM0", 1, "II", Map.of())
                .force("REPL", "PAUTSUM0", 1, "GE", Map.of());
        DliPcb pcb = pcb(script);
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).ok()).isTrue();

        DliResult forced = pcb.getNextWithinParent(Segment.PAUTDTL1);
        assertThat(forced.status()).isEqualTo("GE");
        assertThat(forced.segment()).isEmpty();
        assertThat(pcb.status()).isEqualTo("GE");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(firstChild(ROOT_1));

        byte[] newRoot = Dbpautp0IT.ROOTS.get(ROOT_1).clone();
        newRoot[4] = 0x09;                                  // ACCNTID X'00000000091C': not in the database
        int roots = rows("pautsum0");
        assertThat(pcb.insert(Segment.PAUTSUM0, newRoot)).isEqualTo("II");
        assertThat(rows("pautsum0")).isEqualTo(roots);

        byte[] root2 = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_2)).segment().orElseThrow();
        byte[] changed = root2.clone();
        changed[6] = (byte) 0xF9;                           // PA-CUST-ID, first digit (CIPAUSMY.cpy:20)
        assertThat(pcb.replace(Segment.PAUTSUM0, changed)).isEqualTo("GE");
        assertThat(pcb.replace(Segment.PAUTSUM0, changed)).isEqualTo(DliStatus.NO_PRECEDING_GET);
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_2)).segment().orElseThrow()).isEqualTo(root2);
        assertThat(script.announced).containsExactly("GU PAUTSUM0", "GNP PAUTDTL1", "GNP PAUTDTL1", "ISRT PAUTSUM0",
                "GU PAUTSUM0", "REPL PAUTSUM0", "REPL PAUTSUM0", "GU PAUTSUM0");
    }

    /**
     * Rule 2: a forced status of spaces is performed, with its effects. A GN forced spaces gives the first root and
     * moves the position, so the next GN gives the second; a GU forced spaces on a key the database does not hold
     * answers spaces with no segment (the I/O area left as it was); a DLET forced spaces deletes.
     */
    @Test
    void a_forced_normal_answer_is_performed() {
        Script script = new Script()
                .force("GN", "PAUTSUM0", 1, "  ", Map.of())
                .force("GU", "PAUTSUM0", 1, "  ", Map.of("where", "{\"ACCNTID\": \"00000000099\"}"))
                .force("DLET", "PAUTSUM0", 1, "  ", Map.of());
        DliPcb pcb = pcb(script);

        assertThat(pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow()).isEqualTo(Dbpautp0IT.ROOTS.get(ROOT_1));
        assertThat(pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow()).isEqualTo(Dbpautp0IT.ROOTS.get(ROOT_2));

        DliResult missing = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex("00000000099c"));
        assertThat(missing.status()).isEqualTo("  ");
        assertThat(missing.segment()).isEmpty();

        byte[] root1 = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).segment().orElseThrow();
        assertThat(pcb.delete(Segment.PAUTSUM0, root1)).isEqualTo("  ");
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).status()).isEqualTo("GE");
        assertThat(rows("pautdtl1")).isEqualTo(Dbpautp0IT.CHILDREN.get(ROOT_2).size());   // its children went with it
    }

    /**
     * A field of the detail read back from the PCB: PAUT-KEYFB X(255) ({@code cpy/PAUTBPCB.CPY:26}) holds the forced
     * value moved into it (padded with spaces), and PAUT-PCB-STATUS the forced status. A successful call after it
     * writes the concatenated key at the start of the area and leaves the bytes after it (DBUNLDGS reads the area
     * whole, {@code cbl/DBUNLDGS.CBL:255}).
     */
    @Test
    void a_field_of_the_detail_is_read_back_from_the_pcb() {
        Script script = new Script().force("GN", "PAUTSUM0", 1, "GE", Map.of("PAUT-PCB-STATUS", "GE", "PAUT-KEYFB", "0123456789ABCDEF"));
        DliPcb pcb = pcb(script);

        assertThat(pcb.getNext(Segment.PAUTSUM0).status()).isEqualTo("GE");
        assertThat(pcb.status()).isEqualTo("GE");
        assertThat(CodePage.CP037.decode(pcb.keyFeedbackArea())).isEqualTo("0123456789ABCDEF" + " ".repeat(239));

        assertThat(pcb.getNext(Segment.PAUTSUM0).ok()).isTrue();
        assertThat(HEX.formatHex(pcb.keyFeedback())).isEqualTo(ROOT_1);
        assertThat(CodePage.CP037.decode(pcb.keyFeedbackArea()))
                .isEqualTo(CodePage.CP037.decode(HEX.parseHex(ROOT_1)) + "6789ABCDEF" + " ".repeat(239));
    }

    /**
     * {@link Responses#NONE}, and the signatures without responses, change nothing: the same walk answers the same
     * segments and statuses through either, and no area is applied.
     */
    @Test
    void responses_none_changes_nothing() {
        DliPcb none = pcb(Responses.NONE);
        DliPcb old = Dbpautp0IT.pcb(Psb.PSBPAUTB);
        for (int i = 0; i < 2; i++) {
            DliResult a = none.getNext(Segment.PAUTSUM0);
            DliResult b = old.getNext(Segment.PAUTSUM0);
            assertThat(a.status()).isEqualTo(b.status());
            assertThat(a.segment().map(HEX::formatHex)).isEqualTo(b.segment().map(HEX::formatHex));
            DliResult c = none.getNextWithinParent(Segment.PAUTDTL1);
            DliResult d = old.getNextWithinParent(Segment.PAUTDTL1);
            assertThat(c.status()).isEqualTo(d.status());
            assertThat(c.segment().map(HEX::formatHex)).isEqualTo(d.segment().map(HEX::formatHex));
        }
        assertThat(none.keyFeedback()).isEqualTo(old.keyFeedback());
        assertThat(none.getNext(Segment.PAUTSUM0).status()).isEqualTo("GB");   // two roots, then the end
        assertThat(old.getNext(Segment.PAUTSUM0).status()).isEqualTo("GB");
    }

    /**
     * Rule 3: a GNP forced spaces whose detail states {@code fields}, on a database without the segment (the empty
     * database of {@code tests/scenarios/COPAUS1C/scenarios.json}, {@code pf8-displays-next-child}): the program
     * receives a segment as INITIALIZE leaves it with the fields given set, one in hex. CIPAUDTY.cpy: the key, the
     * group PA-AUTHORIZATION-KEY, bytes 1-8 (:19-21); PA-AUTH-ORIG-DATE X(06) at byte 9 (:22); PA-CARD-NUM X(16) at 21
     * (:24); PA-PROCESSING-CODE 9(06) at 69 (:33), zero; PA-TRANSACTION-AMT S9(10)V99 COMP-3 at 75 (:34), zero;
     * PA-MERCHANT-NAME X(22) at 113 (:40), spaces; FILLER X(17) at 184 (:54), spaces. The qualification
     * ({@code PAUT9CTS}) is not applied, nor is the field given as null (PA-AUTH-FRAUD X(01) at 175, :50: a space).
     */
    @Test
    void a_forced_get_with_fields_on_an_empty_database_returns_the_initialized_segment_with_the_fields_set() {
        ProductDatabase.jdbc().execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1");
        Script script = new Script()
                .force("GU", "PAUTSUM0", 1, "  ", Map.of("ACCNTID", "00000007766"))
                .force("GNP", "PAUTDTL1", 1, "  ", Map.of("PAUT9CTS", "{\"hex\":\"07766C000123456C\"}", "fields",
                        "{\"PA-AUTHORIZATION-KEY\": {\"hex\": \"07766C000123455C\"}, \"PA-AUTH-ORIG-DATE\": \"220608\","
                                + " \"PA-CARD-NUM\": \"5555555555554444\", \"PA-AUTH-FRAUD\": null}"));
        DliPcb pcb = pcb(script);
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex("00000007766c")).segment()).isEmpty();

        DliResult r = pcb.getNextWithinParent(Segment.PAUTDTL1);
        byte[] s = r.segment().orElseThrow();
        assertThat(r.status()).isEqualTo("  ");
        assertThat(s).hasSize(200);
        assertThat(HEX.formatHex(s, 0, 8)).isEqualTo("07766c000123455c");
        assertThat(text(s, 8, 6)).isEqualTo("220608");
        assertThat(text(s, 20, 16)).isEqualTo("5555555555554444");
        assertThat(text(s, 68, 6)).isEqualTo("000000");
        assertThat(HEX.formatHex(s, 74, 81)).isEqualTo("0000000000000c");
        assertThat(text(s, 112, 22)).isEqualTo(" ".repeat(22));
        assertThat(text(s, 174, 1)).isEqualTo(" ");
        assertThat(text(s, 183, 17)).isEqualTo(" ".repeat(17));
        assertThat(rows("pautdtl1")).isZero();
    }

    /**
     * Rule 3, the other form: the whole I/O area in hex under the name the programs give it
     * ({@code PENDING-AUTH-SUMMARY}, {@code cbl/DBUNLDGS.CBL:142}), over what the database returned; and {@code fields}
     * over the segment the database returned (PA-AUTH-STATUS X(01) at 16, {@code cpy/CIPAUSMY.cpy:21}).
     */
    @Test
    void a_forced_get_with_the_whole_area_or_fields_over_the_database_segment() {
        String area = "12345678901d" + "f1".repeat(94);
        Script script = new Script()
                .force("GN", "PAUTSUM0", 1, "  ", Map.of("PENDING-AUTH-SUMMARY", "{\"hex\": \"" + area + "\", \"length\": 100}"))
                .force("GN", "PAUTSUM0", 2, "  ", Map.of("fields", "{\"PA-AUTH-STATUS\": \"X\"}"));
        DliPcb pcb = pcb(script);

        assertThat(HEX.formatHex(pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow())).isEqualTo(area);
        assertThat(HEX.formatHex(pcb.keyFeedback())).isEqualTo(ROOT_1);        // the call was performed: GN on root 1

        byte[] got = pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow();
        byte[] expected = Dbpautp0IT.ROOTS.get(ROOT_2).clone();
        expected[15] = CodePage.CP037.encode("X")[0];
        assertThat(got).isEqualTo(expected);
    }

    /**
     * SCHD, TERM and CHKP are announced (SCHD and TERM with the PSB name, CHKP with its id, {@code cbl/CBPAUP0C.cbl:355})
     * and a forced status other than spaces is not performed: SCHD forced TC schedules nothing; TERM forced BA does not
     * commit; CHKP forced BA neither commits nor loses the position.
     */
    @Test
    void schedule_terminate_and_checkpoint_are_announced_and_forced() {
        Script task = new Script()
                .force("SCHD", "PSBPAUTB", 1, "TC", Map.of())
                .force("TERM", "PSBPAUTB", 1, "BA", Map.of());
        Dbpautp0IT.Commits uow = new Dbpautp0IT.Commits();
        PsbScheduler scheduler = Dbpautp0.online(ProductDatabase.dataSource(), uow, task);
        assertThat(scheduler.schedule("PSBPAUTB")).isEqualTo("TC");
        assertThat(scheduler.scheduled()).isFalse();
        assertThat(scheduler.schedule("PSBPAUTB")).isEqualTo("  ");
        assertThat(scheduler.terminate()).isEqualTo("BA");
        assertThat(scheduler.scheduled()).isTrue();
        assertThat(uow.commits).isZero();
        assertThat(scheduler.terminate()).isEqualTo("  ");
        assertThat(uow.commits).isEqualTo(1);
        assertThat(task.announced).containsExactly("SCHD PSBPAUTB", "SCHD PSBPAUTB", "TERM PSBPAUTB", "TERM PSBPAUTB");

        Script step = new Script().force("CHKP", "RMAD0000", 1, "BA", Map.of());
        Dbpautp0IT.Commits stepUow = new Dbpautp0IT.Commits();
        BatchPsb psb = Dbpautp0.batch(ProductDatabase.dataSource(), Psb.PSBPAUTB, stepUow, step);
        assertThat(psb.pcb().getNext(Segment.PAUTSUM0).ok()).isTrue();
        assertThat(psb.checkpoint("RMAD0000")).isEqualTo("BA");
        assertThat(stepUow.commits).isZero();
        assertThat(psb.pcb().getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(firstChild(ROOT_1));
        assertThat(psb.checkpoint("RMAD0001")).isEqualTo("  ");
        assertThat(stepUow.commits).isEqualTo(1);
        assertThat(step.announced).containsExactly("GN PAUTSUM0", "CHKP RMAD0000", "GNP PAUTDTL1", "CHKP RMAD0001");
    }
}
