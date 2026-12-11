package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWorkPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * DBPAUTP0 on the real database ({@link ProductDatabase}: the schema of the loader's migrations, V6), through the
 * DL/I calls of {@link DliPcb}. The data are the sample unload {@code AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat} (226
 * records: header, 22 roots, 202 children in hierarchical order, trailer; destination/loader/IMS.md), read here byte by
 * byte and inserted with ISRT; expected values are taken from those bytes, from the DBD and copybooks, with the line
 * cited. IMS does not run here: behaviour that comes from IBM's documentation says {@code not_verified_by_execution}.
 */
class Dbpautp0IT {

    static final String SAMPLE = "app/app-authorization-ims-db2-mq/data/EBCDIC/AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat";
    static final HexFormat HEX = HexFormat.of();

    /** A unit of work that only counts commits: the statements run in autocommit. */
    static final class Commits implements UnitOfWork {
        int commits;

        @Override
        public UnitOfWorkPolicy policy() {
            return UnitOfWorkPolicy.BATCH_STEP_RECOVERABLE;
        }

        @Override
        public void commit() {
            commits++;
        }

        @Override
        public void rollback() {
        }
    }

    /** The segments of the sample: each root with its children, in the order of the unload. */
    static final Map<String, List<byte[]>> CHILDREN = new LinkedHashMap<>();
    static final Map<String, byte[]> ROOTS = new LinkedHashMap<>();

    static {
        try {
            byte[] all = Files.readAllBytes(ProductDatabase.legacy().resolve(SAMPLE));
            String root = null;
            for (int i = 0; i < all.length; ) {
                int length = ((all[i] & 0xFF) << 8) | (all[i + 1] & 0xFF);      // record descriptor word
                int code = all[i + 4];                                          // 1 PAUTSUM0, 2 PAUTDTL1, 0 control
                if (code == 1) {
                    byte[] s = java.util.Arrays.copyOfRange(all, i + 39, i + 139);
                    root = HEX.formatHex(s, 0, 6);
                    ROOTS.put(root, s);
                    CHILDREN.put(root, new ArrayList<>());
                } else if (code == 2) {
                    CHILDREN.get(root).add(java.util.Arrays.copyOfRange(all, i + 39, i + 239));
                }
                i += length;
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static DliPcb pcb(Psb psb) {
        return Dbpautp0.batch(ProductDatabase.dataSource(), psb, new Commits()).pcb();
    }

    static byte[] key(String hex) {
        return HEX.parseHex(hex);
    }

    static String hex(byte[] b) {
        return HEX.formatHex(b);
    }

    @BeforeEach
    void load() {
        ProductDatabase.jdbc().execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1");
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        for (Map.Entry<String, byte[]> r : ROOTS.entrySet()) {
            assertThat(pcb.insert(Segment.PAUTSUM0, r.getValue())).isEqualTo(DliStatus.OK);
            for (byte[] c : CHILDREN.get(r.getKey())) {
                assertThat(pcb.insert(Segment.PAUTDTL1, c)).isEqualTo(DliStatus.OK);   // under the root just inserted
            }
        }
    }

    /**
     * The columns of each segment are those of the loader's map ({@code destination/loader/src/main/resources/dbpautp0.json},
     * read as text: this module has no JSON library) and of the tables: same fields, offsets, lengths.
     */
    @Test
    void the_columns_are_those_of_the_loader_map_and_of_the_tables() throws IOException {
        String map = Files.readString(Path.of("../loader/src/main/resources/dbpautp0.json"));
        String[] tables = map.split("\"entity\"");
        assertThat(tables).hasSize(3);
        for (int i = 1; i < tables.length; i++) {
            String t = tables[i];
            Matcher name = Pattern.compile("\"table\": \"([a-z0-9]+)\"").matcher(t);
            assertThat(name.find()).isTrue();
            Matcher length = Pattern.compile("\"record_length\": (\\d+)").matcher(t);
            assertThat(length.find()).isTrue();
            Segment s = Segment.valueOf(name.group(1).toUpperCase());
            List<String> expected = new ArrayList<>();
            Matcher c = Pattern.compile("\"column\": \"([a-z0-9_]+)\"[^}]*?\"offset\": (\\d+),\\s*\"length\": (\\d+)").matcher(t);
            while (c.find()) {
                expected.add(c.group(1) + "@" + c.group(2) + "+" + c.group(3));
            }
            List<String> actual = s.table().fields().stream()
                    .map(f -> f.column() + "@" + f.element().offset() + "+" + f.element().length()).toList();
            assertThat(actual).isEqualTo(expected).hasSize(s == Segment.PAUTSUM0 ? 16 : 27);
            assertThat(s.length()).isEqualTo(Integer.parseInt(length.group(1)));
            List<String> inDatabase = ProductDatabase.jdbc().queryForList(
                    "SELECT column_name FROM information_schema.columns WHERE table_schema = 'authorizations' AND table_name = ?",
                    String.class, name.group(1));
            assertThat(inDatabase).containsAll(s.table().columns());
        }
    }

    /**
     * Root 1 and its first child, field by field from the sample's bytes (CIPAUSMY.cpy:19-31, CIPAUDTY.cpy:19-54), as
     * the tables hold them; and the root of six spaces (record at offset 51508), whose packed fields are not numbers:
     * NULL columns, the bytes kept (IMS.md, decision IMS3).
     */
    @Test
    void the_tables_hold_the_fields_of_the_sample() {
        Map<String, Object> r = ProductDatabase.jdbc().queryForMap(
                "SELECT * FROM authorizations.pautsum0 WHERE accntid = decode('00000000001c', 'hex')");
        assertThat(r.get("pa_acct_id")).isEqualTo(new BigDecimal("1"));
        assertThat(r.get("pa_cust_id")).isEqualTo(new BigDecimal("1"));
        assertThat(r.get("pa_credit_limit")).isEqualTo(new BigDecimal("2022.00"));      // X'00000202200C'
        assertThat(r.get("pa_cash_limit")).isEqualTo(new BigDecimal("1020.00"));        // X'00000102000C'
        assertThat(r.get("pa_credit_balance")).isEqualTo(new BigDecimal("9.44"));       // X'00000000944C'
        assertThat(r.get("pa_approved_auth_cnt")).isEqualTo(new BigDecimal("6"));       // X'0006'
        assertThat(r.get("pa_approved_auth_amt")).isEqualTo(new BigDecimal("9.44"));
        assertThat((byte[]) r.get("raw_numeric_bytes")).isEmpty();
        assertThat((byte[]) r.get("filler_bytes")).hasSize(34);
        assertThat(r.get("unload_bytes")).isNull();                                      // not from an unload (IMS8)
        Map<String, Object> c = ProductDatabase.jdbc().queryForMap(
                "SELECT * FROM authorizations.pautdtl1 WHERE paut9cts = decode('76699c998747444c', 'hex')");
        assertThat(hex((byte[]) c.get("accntid"))).isEqualTo("00000000001c");
        assertThat(c.get("pa_auth_date_9c")).isEqualTo(new BigDecimal("76699"));
        assertThat(c.get("pa_auth_time_9c")).isEqualTo(new BigDecimal("998747444"));
        assertThat(c.get("pa_auth_orig_date")).isEqualTo("231027");
        assertThat(c.get("pa_card_num")).isEqualTo("9680294154603697");
        assertThat(c.get("pa_transaction_amt")).isEqualTo(new BigDecimal("1.24"));       // X'0000000000124C'
        assertThat(c.get("pa_merchant_name")).isEqualTo("Amazon.com            ");
        Map<String, Object> spaces = ProductDatabase.jdbc().queryForMap(
                "SELECT * FROM authorizations.pautsum0 WHERE accntid = decode('404040404040', 'hex')");
        assertThat(spaces.get("pa_credit_limit")).isNull();
        assertThat(spaces.get("pa_approved_auth_cnt")).isNull();                         // X'4040' = 16448 > S9(4)
        assertThat((byte[]) spaces.get("raw_numeric_bytes")).isNotEmpty();
    }

    /**
     * GN PAUTSUM0 then GNP PAUTDTL1 until GE, from the start (PAUDBUNL.CBL:216-260, CBPAUP0C.cbl:223-258): every segment
     * of the sample comes back with its bytes, roots in the order of ACCNTID's bytes (the root of spaces last, after
     * X'00000000048C'), children in the order of PAUT9CTS's bytes; then GB.
     */
    @Test
    void a_walk_of_the_database_gives_every_segment_back_in_key_order() {
        DliPcb pcb = pcb(Psb.PAUTBUNL);
        List<String> roots = new ArrayList<>();
        int children = 0;
        DliResult r;
        while ((r = pcb.getNext(Segment.PAUTSUM0)).ok()) {
            byte[] root = r.segment().orElseThrow();
            String k = hex(root).substring(0, 12);
            roots.add(k);
            assertThat(root).isEqualTo(ROOTS.get(k));
            List<String> keys = new ArrayList<>();
            DliResult c;
            while ((c = pcb.getNextWithinParent(Segment.PAUTDTL1)).ok()) {
                byte[] child = c.segment().orElseThrow();
                keys.add(hex(child).substring(0, 16));
                assertThat(CHILDREN.get(k)).anySatisfy(s -> assertThat(s).isEqualTo(child));
            }
            assertThat(c.status()).isEqualTo(DliStatus.NOT_FOUND);
            assertThat(keys).hasSize(CHILDREN.get(k).size()).isSorted();
            children += keys.size();
        }
        assertThat(r.status()).isEqualTo(DliStatus.END_OF_DATABASE);
        assertThat(r.segment()).isEmpty();
        assertThat(roots).hasSize(22).isSorted().startsWith("00000000001c").endsWith("00000000048c", "404040404040");
        assertThat(children).isEqualTo(202);
        assertThat(pcb.getNext(Segment.PAUTSUM0).segment().map(Dbpautp0IT::hex).orElseThrow()).startsWith("00000000001c"); // after GB: the start
    }

    /** GU PAUTSUM0 WHERE ACCNTID = (COPAUS0C.cbl:973-977): found, with the feedback of the PCB; GE; GN goes on after the key asked. */
    @Test
    void get_unique_found_and_not_found() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        DliResult found = pcb.getUnique(Segment.PAUTSUM0, key("00000000013c"));
        assertThat(found.ok()).isTrue();
        assertThat(found.segment().orElseThrow()).isEqualTo(ROOTS.get("00000000013c"));
        assertThat(pcb.status()).isEqualTo("  ");
        assertThat(pcb.segmentName()).isEqualTo("PAUTSUM0");
        assertThat(pcb.segmentLevel()).isEqualTo("01");
        assertThat(pcb.keyFeedbackLength()).isEqualTo(6);
        assertThat(hex(pcb.keyFeedback())).isEqualTo("00000000013c");
        assertThat(pcb.dbdName()).isEqualTo("DBPAUTP0");
        assertThat(pcb.procopt()).isEqualTo("AP  ");
        DliResult missing = pcb.getUnique(Segment.PAUTSUM0, key("00000000014c"));
        assertThat(missing).isEqualTo(new DliResult("GE", java.util.Optional.empty()));
        assertThat(pcb.status()).isEqualTo("GE");
        assertThat(pcb.segmentName()).isEqualTo("PAUTSUM0");                             // unchanged by GE
        // not_verified_by_execution: after GE the position is where the key would be
        assertThat(hex(pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow()).substring(0, 12)).isEqualTo("00000000015c");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).ok()).isTrue();
    }

    /**
     * GNP WHERE PAUT9CTS = (COPAUS1C.cbl:465-469) after GU of the root: found, key feedback of 14 bytes; an absent key is
     * GE; the search goes forward from the position, so a key already passed is GE (not_verified_by_execution).
     */
    @Test
    void get_next_within_parent_qualified() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        pcb.getUnique(Segment.PAUTSUM0, key("00000000001c"));
        DliResult third = pcb.getNextWithinParent(Segment.PAUTDTL1, key("76700c769089115c"));
        assertThat(third.ok()).isTrue();
        assertThat(hex(third.segment().orElseThrow())).startsWith("76700c769089115c");
        assertThat(pcb.segmentLevel()).isEqualTo("02");
        assertThat(pcb.segmentName()).isEqualTo("PAUTDTL1");
        assertThat(hex(pcb.keyFeedback())).isEqualTo("00000000001c76700c769089115c");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1, key("76699c998747444c")).status()).isEqualTo("GE");   // first child, passed
        pcb.getUnique(Segment.PAUTSUM0, key("00000000001c"));
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1, key("76699c998747444c")).ok()).isTrue();
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1, key("76700c835153123c")).status()).isEqualTo("GE");   // a child of root 5
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).ok()).isTrue();             // GE left position and parentage
    }

    /** GNP needs parentage from a successful GU or GN: GP before any, and after a GU that answered GE (not_verified_by_execution). */
    @Test
    void get_next_within_parent_without_parentage_is_gp() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GP");
        pcb.getUnique(Segment.PAUTSUM0, key("00000000002c"));
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GP");
        pcb.getUnique(Segment.PAUTSUM0, key("404040404040"));                          // the root with no child
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GE");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GE");
    }

    /**
     * ISRT: a root by the key at the start of its I/O area, II when it exists (PAUDBLOD.CBL:244-258); a child under a
     * qualified root (COPAUA0C.cbl:913-919), GE when the root does not exist, II when the child does; a child under the
     * root of the current position (PAUDBLOD.CBL:295-324). Every byte value of the I/O area comes back.
     */
    @Test
    void insert_roots_and_children() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        assertThat(pcb.insert(Segment.PAUTSUM0, ROOTS.get("00000000001c"))).isEqualTo("II");
        byte[] root = ROOTS.get("00000000001c").clone();
        root[5] = 0x2C;                                                                  // ACCNTID 2, not in the sample
        assertThat(pcb.insert(Segment.PAUTSUM0, root)).isEqualTo("  ");
        assertThat(hex(pcb.keyFeedback())).isEqualTo("00000000002c");
        byte[] child = new byte[200];
        for (int i = 0; i < child.length; i++) {
            child[i] = (byte) (i + 56);                                                  // every byte value, PAUT9CTS 38393a3b3c3d3e3f
        }
        assertThat(pcb.insert(key("00000000003c"), Segment.PAUTDTL1, child)).isEqualTo("GE");
        assertThat(pcb.insert(key("00000000002c"), Segment.PAUTDTL1, child)).isEqualTo("  ");
        assertThat(pcb.insert(key("00000000002c"), Segment.PAUTDTL1, child)).isEqualTo("II");
        assertThat(pcb.getUnique(Segment.PAUTSUM0, key("00000000002c")).segment().orElseThrow()).isEqualTo(root);
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(child);
        byte[] second = CHILDREN.get("00000000001c").get(0).clone();
        pcb.getUnique(Segment.PAUTSUM0, key("00000000002c"));
        assertThat(pcb.insert(Segment.PAUTDTL1, second)).isEqualTo("  ");                // unqualified: under root 2
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM authorizations.pautdtl1 WHERE accntid = decode('00000000002c', 'hex')",
                Integer.class)).isEqualTo(2);
        assertThat(pcb.getUnique(Segment.PAUTSUM0, key("00000000003c")).status()).isEqualTo("GE");
        assertThat(pcb.insert(Segment.PAUTDTL1, second)).isEqualTo("GE");                // the position is on no root
    }

    /**
     * REPL of the segment got just before (COPAUA0C.cbl:620-828 the root, COPAUS1C.cbl:465-528 the child); DJ without a
     * get just before, also after a get that answered GE; DA when the I/O area has another sequence field
     * (not_verified_by_execution).
     */
    @Test
    void replace_needs_the_get_just_before_and_the_same_key() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        byte[] root = pcb.getUnique(Segment.PAUTSUM0, key("00000000005c")).segment().orElseThrow();
        root[30] = 0x07;                                                                 // PA-CREDIT-LIMIT changes
        root[31] = 0x0C;
        assertThat(pcb.replace(Segment.PAUTSUM0, root)).isEqualTo("  ");
        assertThat(pcb.replace(Segment.PAUTSUM0, root)).isEqualTo("DJ");                 // no get just before
        assertThat(pcb.getUnique(Segment.PAUTSUM0, key("00000000005c")).segment().orElseThrow()).isEqualTo(root);
        byte[] child = pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow();
        child[198] = (byte) 0xC6;                                                        // a FILLER byte
        assertThat(pcb.replace(Segment.PAUTSUM0, root)).isEqualTo("DJ");                 // the child was got, not the root
        pcb.getUnique(Segment.PAUTSUM0, key("00000000005c"));
        pcb.getNextWithinParent(Segment.PAUTDTL1);
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GE");
        assertThat(pcb.replace(Segment.PAUTDTL1, child)).isEqualTo("DJ");                // GE in between
        pcb.getUnique(Segment.PAUTSUM0, key("00000000005c"));
        pcb.getNextWithinParent(Segment.PAUTDTL1);
        byte[] moved = child.clone();
        moved[7] = 0x1C;
        assertThat(pcb.replace(Segment.PAUTDTL1, moved)).isEqualTo("DA");
        pcb.getUnique(Segment.PAUTSUM0, key("00000000005c"));
        pcb.getNextWithinParent(Segment.PAUTDTL1);
        assertThat(pcb.replace(Segment.PAUTDTL1, child)).isEqualTo("  ");
        pcb.getUnique(Segment.PAUTSUM0, key("00000000005c"));
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow()).isEqualTo(child);
    }

    /**
     * DLET of a child (CBPAUP0C.cbl:310) leaves the position where it was: the next GNP gives the next child. DLET of a
     * root (CBPAUP0C.cbl:335) after a GN deletes its children too, and the next GN gives the next root. A DLET after a
     * GNP that answered GE is DJ (not_verified_by_execution).
     */
    @Test
    void delete_children_and_roots() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        pcb.getUnique(Segment.PAUTSUM0, key("00000000017c"));
        byte[] first = pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow();
        assertThat(pcb.delete(Segment.PAUTDTL1, first)).isEqualTo("  ");
        assertThat(hex(pcb.getNextWithinParent(Segment.PAUTDTL1).segment().orElseThrow())).startsWith("76700c835749189c");
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GE");
        byte[] root = ROOTS.get("00000000017c");
        assertThat(pcb.delete(Segment.PAUTSUM0, root)).isEqualTo("DJ");
        pcb.getUnique(Segment.PAUTSUM0, key("00000000016c"));
        byte[] r = pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow();
        assertThat(r).isEqualTo(root);
        assertThat(pcb.delete(Segment.PAUTSUM0, r)).isEqualTo("  ");
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM authorizations.pautdtl1 WHERE accntid = decode('00000000017c', 'hex')",
                Integer.class)).isZero();
        assertThat(pcb.getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GP");   // the parent is gone
        assertThat(hex(pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow())).startsWith("00000000018c");
        assertThat(pcb.getUnique(Segment.PAUTSUM0, key("00000000017c")).status()).isEqualTo("GE");
    }

    /** PROCOPT GOTP (PAUTBUNL.PSB:18-21, DLIGSAMP.PSB:18-23): reads, and AM to ISRT, REPL and DLET. */
    @Test
    void a_get_only_pcb_answers_am_to_updates() {
        DliPcb pcb = pcb(Psb.DLIGSAMP);
        assertThat(pcb.procopt()).isEqualTo("GOTP");
        byte[] root = pcb.getUnique(Segment.PAUTSUM0, key("00000000007c")).segment().orElseThrow();
        assertThat(pcb.replace(Segment.PAUTSUM0, root)).isEqualTo("AM");
        pcb.getUnique(Segment.PAUTSUM0, key("00000000007c"));
        assertThat(pcb.delete(Segment.PAUTSUM0, root)).isEqualTo("AM");
        assertThat(pcb.insert(Segment.PAUTSUM0, root)).isEqualTo("AM");
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM authorizations.pautdtl1 WHERE accntid = decode('00000000007c', 'hex')",
                Integer.class)).isEqualTo(50);
    }

    /**
     * CHKP (CBPAUP0C.cbl:355-356) commits the step's unit of work and, as IMS documents for a full-function database,
     * loses the position: the next GN gives the first root again, and GNP has no parentage (not_verified_by_execution).
     */
    @Test
    void a_checkpoint_commits_and_loses_the_position() {
        Commits uow = new Commits();
        BatchPsb psb = Dbpautp0.batch(ProductDatabase.dataSource(), Psb.PSBPAUTB, uow);
        psb.pcb().getNext(Segment.PAUTSUM0);
        psb.pcb().getNext(Segment.PAUTSUM0);
        assertThat(psb.checkpoint()).isEqualTo("  ");
        assertThat(uow.commits).isEqualTo(1);
        assertThat(psb.pcb().getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GP");
        assertThat(hex(psb.pcb().getNext(Segment.PAUTSUM0).segment().orElseThrow())).startsWith("00000000001c");
    }

    /**
     * EXEC DLI SCHD and TERM of an online task (COPAUS0C.cbl:1002-1014): SCHD, TC when scheduled, TE for another PSB
     * name; TERM commits the task's unit of work and releases the PSB; a syncpoint releases it too; a call then answers
     * TH (not_verified_by_execution).
     */
    @Test
    void schedule_terminate_and_syncpoint_of_an_online_task() {
        Commits uow = new Commits();
        PsbScheduler task = Dbpautp0.online(ProductDatabase.dataSource(), uow);
        assertThat(task.pcb().getUnique(Segment.PAUTSUM0, key("00000000001c")).status()).isEqualTo("TH");
        assertThat(task.schedule("IMSUNLOD")).isEqualTo("TE");
        assertThat(task.schedule("PSBPAUTB")).isEqualTo("  ");
        assertThat(task.pcb().getUnique(Segment.PAUTSUM0, key("00000000001c")).ok()).isTrue();
        assertThat(task.schedule("PSBPAUTB")).isEqualTo("TC");
        assertThat(task.pcb().getNextWithinParent(Segment.PAUTDTL1).ok()).isTrue();      // TC kept the position
        assertThat(task.terminate()).isEqualTo("  ");
        assertThat(uow.commits).isEqualTo(1);
        assertThat(task.pcb().getNext(Segment.PAUTSUM0).status()).isEqualTo("TH");
        assertThat(task.schedule("PSBPAUTB")).isEqualTo("  ");
        assertThat(task.pcb().getNextWithinParent(Segment.PAUTDTL1).status()).isEqualTo("GP");   // a new PCB, no position
        task.syncpointTaken();
        assertThat(task.scheduled()).isFalse();
        assertThat(task.pcb().insert(Segment.PAUTSUM0, ROOTS.get("00000000001c"))).isEqualTo("TH");
        assertThat(task.terminate()).isEqualTo("  ");
        assertThat(uow.commits).isEqualTo(1);                                            // nothing scheduled: no syncpoint
    }

    /**
     * With PROCOPT A a get locks the segment until the unit of work ends (COPAUA0C reads a summary at :620 and rewrites
     * it at :825): another transaction cannot take it meanwhile; after the end of the unit of work it can.
     */
    @Test
    void a_get_of_an_updating_pcb_locks_the_segment_until_the_unit_of_work_ends() throws SQLException {
        TaskUnitOfWork uow = TaskUnitOfWork.over(ProductDatabase.dataSource());
        try {
            PsbScheduler task = Dbpautp0.online(ProductDatabase.dataSource(), uow);
            task.schedule("PSBPAUTB");
            assertThat(task.pcb().getUnique(Segment.PAUTSUM0, key("00000000023c")).ok()).isTrue();
            assertThat(lockedByAnother("00000000023c")).isTrue();
            assertThat(lockedByAnother("00000000029c")).isFalse();
        } finally {
            uow.end();
        }
        assertThat(lockedByAnother("00000000023c")).isFalse();
    }

    static boolean lockedByAnother(String accntid) throws SQLException {
        try (Connection c = ProductDatabase.dataSource().getConnection(); Statement st = c.createStatement()) {
            st.executeQuery("SELECT 1 FROM authorizations.pautsum0 WHERE accntid = decode('" + accntid + "', 'hex') FOR UPDATE NOWAIT").close();
            return false;
        } catch (SQLException e) {
            if ("55P03".equals(e.getSQLState())) {
                return true;
            }
            throw e;
        }
    }

    /** A segment whose numeric fields are not numbers (the root of spaces) is inserted and read back as it is; keys of another length are refused. */
    @Test
    void any_bytes_round_trip_and_wrong_keys_are_refused() {
        DliPcb pcb = pcb(Psb.PSBPAUTB);
        byte[] odd = new byte[100];
        java.util.Arrays.fill(odd, (byte) 0xFF);
        odd[0] = 0x00;                                                                   // ACCNTID X'00FFFFFFFFFF', packed fields X'FF..'
        assertThat(pcb.insert(Segment.PAUTSUM0, odd)).isEqualTo("  ");
        assertThat(pcb.getUnique(Segment.PAUTSUM0, java.util.Arrays.copyOf(odd, 6)).segment().orElseThrow()).isEqualTo(odd);
        assertThat(hex(pcb.getNext(Segment.PAUTSUM0).segment().orElseThrow()).substring(0, 12)).isEqualTo("404040404040");
        assertThatThrownBy(() -> pcb.getUnique(Segment.PAUTSUM0, new byte[5])).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> pcb.getUnique(Segment.PAUTDTL1, new byte[6])).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> pcb.insert(Segment.PAUTSUM0, new byte[99])).isInstanceOf(IllegalArgumentException.class);
    }
}
