package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.StepUnitOfWork;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The EXEC DLI command interface on DBPAUTP0 ({@link CommandInterface}, decisions AUR3 and NW9-2), on the real
 * database ({@link ProductDatabase}) holding the first two roots of the sample unload and their children
 * ({@link Dbpautp0IT#ROOTS}, {@link Dbpautp0IT#CHILDREN}), in a real unit of work. Expected outcomes come from IBM's
 * sentences, topic <i>Specifying the DL/I interface block (DIB)</i>: GE is in the list of statuses returned in DIBSTAT
 * ("DL/I was unable to find the segment you requested"); DJ is not, and "All other status codes indicate error
 * conditions and cause your transaction or batch program to abnormally terminate", "Batch BMP programs abend with abend
 * 1041", "the last 2 bytes of the abend code are the IMS status code" (with DH, topic <i>SCHD command</i>); the changes
 * since the last commit point are backed out (topic <i>Backing out database changes</i>). DJ itself is
 * {@link DliPcb}'s answer to a DLET or REPL not preceded by a get on the PCB (topic <i>DLET command</i>: "You cannot
 * issue any commands using the same PCB between the retrieval command and the DLET command"). IMS does not run here.
 */
class DliCommandStatusesIT {

    static final HexFormat HEX = HexFormat.of();
    static final String ROOT_1 = DliResponsesIT.ROOT_1;
    static final String ROOT_2 = DliResponsesIT.ROOT_2;

    private StepUnitOfWork step;
    private TaskUnitOfWork task;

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
        assertThat(Dbpautp0IT.CHILDREN.get(ROOT_1)).hasSizeGreaterThanOrEqualTo(3);
    }

    /**
     * The unit of work of a batch step, begun by the test that needs it: one unit of work per thread at a time, as a
     * second one begun on the same thread would only join the first (and its rollback would undo nothing).
     */
    private StepUnitOfWork step() {
        step = StepUnitOfWork.over(ProductDatabase.dataSource());
        return step;
    }

    @AfterEach
    void close() {
        if (step != null) {
            step.abandon();
        }
        if (task != null) {
            task.abandon();
        }
    }

    /** The children of a root in the sample, in key order (PAUT9CTS, the first 8 bytes). */
    static List<byte[]> children(String root) {
        return Dbpautp0IT.CHILDREN.get(root).stream().sorted((a, b) -> Arrays.compareUnsigned(a, 0, 8, b, 0, 8)).toList();
    }

    /**
     * Whether the child is in the database, as the unit of work open on this thread sees it (the template joins its
     * connection): right after an abend, that shows what the command interface itself backed out, before whoever runs
     * the program abandons the unit of work.
     */
    static boolean held(String root, byte[] child) {
        return ProductDatabase.jdbc().queryForObject(
                "SELECT count(*) FROM authorizations.pautdtl1 WHERE accntid = ? AND paut9cts = ?", Integer.class,
                HEX.parseHex(root), Arrays.copyOf(child, 8)) == 1;
    }

    static boolean rootHeld(String root) {
        return ProductDatabase.jdbc().queryForObject(
                "SELECT count(*) FROM authorizations.pautsum0 WHERE accntid = ?", Integer.class, HEX.parseHex(root)) == 1;
    }

    private BatchPsb commands(Responses responses) {
        return Dbpautp0.batchCommands(ProductDatabase.dataSource(), Psb.PSBPAUTB, step(), responses);
    }

    /** GE is in IBM's list ("For GU, GN, GNP, ISRT, and STAT commands"): a GU of a key not there returns it. */
    @Test
    void a_returnable_status_reaches_the_command_caller() {
        DliPcb pcb = commands(Responses.NONE).pcb();
        DliResult r = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex("00000000099c"));
        assertThat(r.status()).isEqualTo("GE");
        assertThat(r.segment()).isEmpty();
        assertThat(pcb.status()).isEqualTo("GE");
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).status()).isEqualTo("  ");
    }

    /**
     * CBPAUP0C's path ({@code cbl/CBPAUP0C.cbl:223-335}): a child deleted, a checkpoint, a second child deleted, a GNP,
     * then the DLET of the root: DJ (the GNP came between the get of the root and its DLET), not in IBM's list, so
     * the step abends U1041 and the second child, deleted since the checkpoint, is back; the first stays deleted.
     */
    @Test
    void a_status_not_returned_ends_a_batch_caller_with_u1041_and_backs_out_to_the_checkpoint() {
        List<byte[]> kids = children(ROOT_1);
        BatchPsb psb = commands(Responses.NONE);
        DliPcb pcb = psb.pcb();
        byte[] root = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).segment().orElseThrow();
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(0));
        assertThat(pcb.delete(Segment.PAUTDTL1, kids.get(0))).isEqualTo("  ");
        assertThat(psb.checkpoint("RMAD0001")).isEqualTo("  ");
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).status()).isEqualTo("  ");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(1));
        assertThat(pcb.delete(Segment.PAUTDTL1, kids.get(1))).isEqualTo("  ");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(2));

        Abend abend = catchThrowableOfType(Abend.class, () -> pcb.delete(Segment.PAUTSUM0, root));
        assertThat(abend).isNotNull();
        assertThat(abend.code()).isEqualTo("U1041");
        assertThat(abend.timing()).isZero();
        assertThat(rootHeld(ROOT_1)).isTrue();
        assertThat(held(ROOT_1, kids.get(1))).isTrue();
        assertThat(held(ROOT_1, kids.get(0))).isFalse();
    }

    /** A DJ forced on a DLET that the database would perform ends the step the same way: forced or not, it is not returned. */
    @Test
    void a_forced_status_not_returned_ends_a_batch_caller_the_same_way() {
        List<byte[]> kids = children(ROOT_1);
        DliResponsesIT.Script script = new DliResponsesIT.Script().force("DLET", "PAUTDTL1", 2, "DJ", Map.of());
        DliPcb pcb = commands(script).pcb();
        assertThat(pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).status()).isEqualTo("  ");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(0));
        assertThat(pcb.delete(Segment.PAUTDTL1, kids.get(0))).isEqualTo("  ");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(1));

        Abend abend = catchThrowableOfType(Abend.class, () -> pcb.delete(Segment.PAUTDTL1, kids.get(1)));
        assertThat(abend).isNotNull();
        assertThat(abend.code()).isEqualTo("U1041");
        assertThat(held(ROOT_1, kids.get(0))).isTrue();
        assertThat(held(ROOT_1, kids.get(1))).isTrue();
        assertThat(script.announced).containsExactly("GU PAUTSUM0", "GNP PAUTDTL1", "DLET PAUTDTL1", "GNP PAUTDTL1",
                "DLET PAUTDTL1");
    }

    /** The same DLET of the root through CALL 'CBLTDLI' ({@link Dbpautp0#batch}): DJ is in the PCB, and nothing is backed out. */
    @Test
    void the_same_dlet_through_cbltdli_returns_dj() {
        List<byte[]> kids = children(ROOT_1);
        DliPcb pcb = Dbpautp0.batch(ProductDatabase.dataSource(), Psb.PSBPAUTB, step(), Responses.NONE).pcb();
        byte[] root = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_1)).segment().orElseThrow();
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(0));
        assertThat(pcb.delete(Segment.PAUTDTL1, kids.get(0))).isEqualTo("  ");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(1));

        assertThat(pcb.delete(Segment.PAUTSUM0, root)).isEqualTo("DJ");
        assertThat(pcb.status()).isEqualTo("DJ");
        step.end();
        assertThat(rootHeld(ROOT_1)).isTrue();
        assertThat(held(ROOT_1, kids.get(0))).isFalse();
    }

    /**
     * Online: SCHD with NODHABEND returns TC (not in the DIB list: "the status code in the DIB [is] passed back", topic
     * <i>SCHD command</i>); a REPL of the root right after the DLET of a child (not after a get of the root) gives
     * DJ, so the task abends DHDJ, its unit of work is rolled back (the child it deleted is back) and the PSB is
     * released.
     */
    @Test
    void a_status_not_returned_ends_an_online_caller_with_dh_and_the_status() {
        List<byte[]> kids = children(ROOT_2);
        task = TaskUnitOfWork.over(ProductDatabase.dataSource());
        PsbScheduler scheduler = Dbpautp0.onlineCommands(ProductDatabase.dataSource(), task, Responses.NONE);
        assertThat(scheduler.schedule("PSBPAUTB")).isEqualTo("  ");
        assertThat(scheduler.schedule("PSBPAUTB")).isEqualTo("TC");
        DliPcb pcb = scheduler.pcb();
        byte[] root = pcb.getUnique(Segment.PAUTSUM0, HEX.parseHex(ROOT_2)).segment().orElseThrow();
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(kids.get(0));
        assertThat(pcb.delete(Segment.PAUTDTL1, kids.get(0))).isEqualTo("  ");

        Abend abend = catchThrowableOfType(Abend.class, () -> pcb.replace(Segment.PAUTSUM0, root));
        assertThat(abend).isNotNull();
        assertThat(abend.code()).isEqualTo("DHDJ");
        assertThat(scheduler.scheduled()).isFalse();
        assertThat(held(ROOT_2, kids.get(0))).isTrue();
    }
}
