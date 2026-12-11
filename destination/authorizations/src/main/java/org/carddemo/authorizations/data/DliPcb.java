package org.carddemo.authorizations.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The database PCB PAUTBPCB of a scheduled PSB on DBPAUTP0: the DL/I calls the programs of the context make, with
 * the position, parentage and status of IMS, and the feedback the programs read from the PCB
 * ({@code cpy/PAUTBPCB.CPY}: DBD name, segment level, status, PROCOPT, segment name, key feedback). Decision S2: a
 * repository limited to the calls the programs use. Paths under {@code legacy/app/app-authorization-ims-db2-mq/}.
 *
 * <table>
 *   <caption>Calls of the legacy and the methods that make them</caption>
 *   <tr><th>Call</th><th>Source</th><th>Method</th></tr>
 *   <tr><td>GU PAUTSUM0 WHERE ACCNTID =</td><td>{@code cbl/COPAUA0C.cbl:620}, {@code COPAUS0C.cbl:973},
 *       {@code COPAUS1C.cbl:439}, {@code PAUDBLOD.CBL:295-299} (ROOT-QUAL-SSA)</td><td>{@link #getUnique}</td></tr>
 *   <tr><td>GN PAUTSUM0</td><td>{@code CBPAUP0C.cbl:223}, {@code PAUDBUNL.CBL:216}, {@code DBUNLDGS.CBL:222}</td>
 *       <td>{@link #getNext}</td></tr>
 *   <tr><td>GNP PAUTDTL1</td><td>{@code CBPAUP0C.cbl:255}, {@code COPAUS0C.cbl:461}, {@code COPAUS1C.cbl:495},
 *       {@code PAUDBUNL.CBL:260}, {@code DBUNLDGS.CBL:267}</td><td>{@link #getNextWithinParent(Segment)}</td></tr>
 *   <tr><td>GNP PAUTDTL1 WHERE PAUT9CTS =</td><td>{@code COPAUS0C.cbl:493}, {@code COPAUS1C.cbl:465}</td>
 *       <td>{@link #getNextWithinParent(Segment, byte[])}</td></tr>
 *   <tr><td>REPL</td><td>{@code COPAUA0C.cbl:825} (PAUTSUM0), {@code COPAUS1C.cbl:525} (PAUTDTL1)</td><td>{@link #replace}</td></tr>
 *   <tr><td>DLET</td><td>{@code CBPAUP0C.cbl:310} (PAUTDTL1), {@code :335} (PAUTSUM0)</td><td>{@link #delete}</td></tr>
 *   <tr><td>ISRT PAUTSUM0</td><td>{@code COPAUA0C.cbl:830}, {@code PAUDBLOD.CBL:244}</td><td>{@link #insert(Segment, byte[])}</td></tr>
 *   <tr><td>ISRT PAUTDTL1 (unqualified: under the current root)</td><td>{@code PAUDBLOD.CBL:321-324}</td>
 *       <td>{@link #insert(Segment, byte[])}</td></tr>
 *   <tr><td>ISRT PAUTSUM0 WHERE ACCNTID = / PAUTDTL1</td><td>{@code COPAUA0C.cbl:913-919}</td>
 *       <td>{@link #insert(byte[], Segment, byte[])}</td></tr>
 * </table>
 * CHKP is {@link BatchPsb#checkpoint()}; SCHD and TERM are {@link PsbScheduler}. A call no program makes (GU of a
 * child, GN of a child, a qualification on another field) is refused with {@link IllegalArgumentException}.
 *
 * <p><b>Order.</b> Roots in the order of ACCNTID's bytes, children under their root in the order of PAUT9CTS's
 * bytes, as unsigned bytes ({@code bytea} order in PostgreSQL, the order of {@code Comparators.bytes()} of the shared
 * core and of the loader's unload): that is how IMS orders a sequence field, and the sample's root whose key is six
 * spaces comes after X'00000000048C' (decision IMS2). Sequence fields are unique (U): there are no equal keys to
 * order.
 *
 * <p><b>Position, parentage, hold</b> (IBM's IMS documentation; not verified by execution, decision A2 of the pull
 * request). The position is a root and, under it, a child or none. A successful GU or GN sets it on the root got and
 * establishes parentage there; a successful GNP moves it to the child got, under the same parentage; an ISRT moves it
 * to the segment inserted; a DLET leaves it where the deleted segment was, so the next GN or GNP goes on with the
 * segment after it. A GN that finds no further root answers GB and puts the position back at the start of the
 * database; a GU that finds nothing answers GE and leaves the position where the key would be. An unsuccessful GU or
 * GN loses parentage; a GNP without parentage answers GP; a GNP that finds nothing answers GE and leaves position and
 * parentage as they were. A qualified GNP searches forward from the position, as every GN and GNP does. REPL and DLET
 * act on the segment got by the call immediately before on this PCB (DJ otherwise, also after an unsuccessful get),
 * and refuse an I/O area whose sequence field is not that segment's (DA); deleting a root deletes its children
 * (DLET of a parent, the {@code ON DELETE CASCADE} of V6).
 *
 * <p><b>Locks.</b> With a PROCOPT that may update (PSBPAUTB, A), a get is {@code SELECT ... FOR UPDATE}: the segment
 * got stays locked until the unit of work ends, so that two tasks cannot both read a summary and rewrite it
 * ({@code COPAUA0C.cbl:620-833}). Every statement goes through {@link JdbcTemplate}, in the transaction of the unit of
 * work of the task or step. PROCOPT G (PAUTBUNL, DLIGSAMP) reads without locking and answers AM to ISRT, REPL, DLET.
 *
 * <p><b>Feedback.</b> After a successful call: segment name and level of the segment reached, and the key feedback,
 * the concatenated key of its path (ACCNTID, then PAUT9CTS: 6 or 14 bytes, {@link #keyFeedbackLength()}). After an
 * unsuccessful call only the status changes (not verified by execution: IMS documents more detail on GE, which the
 * programs display only on paths that abend, {@code DBUNLDGS.CBL:255}). The key feedback area PAUT-KEYFB is 255
 * bytes ({@code cpy/PAUTBPCB.CPY:26}): a call writes the concatenated key at its start and the bytes after it keep what
 * they held (spaces before any call, as the translation of DBUNLDGS started it).
 *
 * <p><b>Forced answers.</b> Every call is announced to the {@link Responses} of the step or task before it takes
 * effect, as (function, segment name), and a forced answer is taken as {@link Dbpautp0} says ("Forced answers").
 *
 * <p><b>Command mode.</b> A PCB obtained through {@link Dbpautp0#batchCommands} or {@link Dbpautp0#onlineCommands} is
 * called with EXEC DLI commands: after each call, a status the command interface does not return ends the program
 * ({@link CommandInterface}). A PCB obtained through {@link Dbpautp0#batch} or {@link Dbpautp0#online} is called with
 * CALL 'CBLTDLI' and returns every status.
 */
public final class DliPcb {

    /** The PCB name of the database PCB of every PSB here. */
    public static final String PCB_NAME = "PAUTBPCB";
    /** Sensitive segments of the PCB: both. */
    public static final int SENSITIVE_SEGMENTS = 2;
    /** PAUT-KEYFB X(255) ({@code cpy/PAUTBPCB.CPY:26}). */
    public static final int KEY_FEEDBACK_AREA_LENGTH = 255;
    /** The name of the key feedback area in the copybook, as a forced detail names it. */
    static final String KEY_FEEDBACK_FIELD = "PAUT-KEYFB";

    private static final String ROOT_TABLE = Segment.PAUTSUM0.table().table();
    private static final String CHILD_TABLE = Segment.PAUTDTL1.table().table();

    private final JdbcTemplate jdbc;
    private final Psb psb;
    private final Responses responses;
    private final CommandInterface commands;    // null: CALL 'CBLTDLI', every status reaches the program
    private boolean scheduled;

    private byte[] positionRoot;      // null: the start of the database
    private byte[] positionChild;     // null: on the root itself (or where it was)
    private byte[] parentage;         // the root of the last successful GU or GN, while it holds
    private Held held;                // the segment got by the call immediately before

    private String status = DliStatus.OK;
    private Segment segment;
    private final byte[] keyFeedbackArea = CodePage.CP037.encode(Text.spaces(KEY_FEEDBACK_AREA_LENGTH));
    private int keyFeedbackLength;

    private record Held(Segment segment, byte[] root, byte[] child) {
    }

    private record Row(byte[] segment, byte[] root, byte[] child) {
    }

    DliPcb(DataSource database, Psb psb, Responses responses) {
        this(database, psb, responses, null);
    }

    /** A PCB called with EXEC DLI commands when {@code commands} is not null ({@link CommandInterface}). */
    DliPcb(DataSource database, Psb psb, Responses responses, CommandInterface commands) {
        this.jdbc = new JdbcTemplate(database);
        this.psb = psb;
        this.responses = responses;
        this.commands = commands;
        this.scheduled = true;
    }

    static DliPcb unscheduled(DataSource database, Responses responses, CommandInterface commands) {
        DliPcb pcb = new DliPcb(database, null, responses, commands);
        pcb.scheduled = false;
        return pcb;
    }

    // ------------------------------------------------------------------ feedback (cpy/PAUTBPCB.CPY)

    /** PAUT-DBDNAME. */
    public String dbdName() {
        return Dbpautp0.DBD_NAME;
    }

    /** PAUT-PCB-STATUS (DIBSTAT for EXEC DLI): the status of the last call. */
    public String status() {
        return status;
    }

    /** PAUT-SEG-LEVEL: "01" or "02" for the last segment reached, "00" before any. */
    public String segmentLevel() {
        return segment == null ? "00" : "0" + segment.level();
    }

    /** PAUT-SEG-NAME: the last segment reached, eight characters; spaces before any. */
    public String segmentName() {
        return segment == null ? " ".repeat(8) : segment.name();
    }

    /** PAUT-PCB-PROCOPT, four characters. */
    public String procopt() {
        return psb == null ? " ".repeat(4) : String.format("%-4s", psb.procopt());
    }

    /** The field the copybook names PAUT-KEYFB-NAME, the length of the key feedback: 6 or 14, 0 before any. */
    public int keyFeedbackLength() {
        return keyFeedbackLength;
    }

    /** PAUT-KEYFB: the concatenated key of the last segment reached (its first {@link #keyFeedbackLength()} bytes). */
    public byte[] keyFeedback() {
        return Arrays.copyOf(keyFeedbackArea, keyFeedbackLength);
    }

    /**
     * The whole key feedback area PAUT-KEYFB, {@value #KEY_FEEDBACK_AREA_LENGTH} bytes, as the program reads it: the
     * concatenated key of the last segment reached at its start, the bytes after it as they were; or what a forced
     * {@code PAUT-KEYFB} put there (moved: padded with spaces or cut).
     */
    public byte[] keyFeedbackArea() {
        return keyFeedbackArea.clone();
    }

    /** PAUT-NUM-SENSEGS. */
    public int sensitiveSegments() {
        return SENSITIVE_SEGMENTS;
    }

    boolean scheduled() {
        return scheduled;
    }

    // ------------------------------------------------------------------ get calls

    /** GU PAUTSUM0 WHERE (ACCNTID = key): the root of that key, or GE. */
    public DliResult getUnique(Segment s, byte[] accntid) {
        requireSegment(s, Segment.PAUTSUM0, "GU");
        byte[] key = key(accntid, Segment.PAUTSUM0);
        return get("GU", s, () -> performGetUnique(key));
    }

    private DliResult performGetUnique(byte[] key) {
        if (!scheduled) {
            return none(DliStatus.NOT_SCHEDULED);
        }
        held = null;
        List<Row> rows = jdbc.query(rootSelect("accntid = ?", ""), (rs, i) -> rootRow(rs), (Object) key);
        if (rows.isEmpty()) {
            positionRoot = key;
            positionChild = null;
            parentage = null;
            return none(DliStatus.NOT_FOUND);
        }
        return gotRoot(rows.get(0));
    }

    /** GN PAUTSUM0 (unqualified): the next root after the position, or GB at the end of the database. */
    public DliResult getNext(Segment s) {
        requireSegment(s, Segment.PAUTSUM0, "GN");
        return get("GN", s, this::performGetNext);
    }

    private DliResult performGetNext() {
        if (!scheduled) {
            return none(DliStatus.NOT_SCHEDULED);
        }
        held = null;
        List<Row> rows = positionRoot == null
                ? jdbc.query(rootSelect("TRUE", " ORDER BY accntid LIMIT 1"), (rs, i) -> rootRow(rs))
                : jdbc.query(rootSelect("accntid > ?", " ORDER BY accntid LIMIT 1"), (rs, i) -> rootRow(rs), (Object) positionRoot);
        if (rows.isEmpty()) {
            positionLost();
            return none(DliStatus.END_OF_DATABASE);
        }
        return gotRoot(rows.get(0));
    }

    /** GNP PAUTDTL1 (unqualified): the next child of the parent after the position; GE when there is none, GP without parentage. */
    public DliResult getNextWithinParent(Segment s) {
        requireSegment(s, Segment.PAUTDTL1, "GNP");
        return get("GNP", s, () -> nextChild(null));
    }

    /** GNP PAUTDTL1 WHERE (PAUT9CTS = key): the child of that key after the position, under the parent; GE, GP as unqualified. */
    public DliResult getNextWithinParent(Segment s, byte[] paut9cts) {
        requireSegment(s, Segment.PAUTDTL1, "GNP");
        byte[] key = key(paut9cts, Segment.PAUTDTL1);
        return get("GNP", s, () -> nextChild(key));
    }

    private DliResult nextChild(byte[] equalTo) {
        if (!scheduled) {
            return none(DliStatus.NOT_SCHEDULED);
        }
        held = null;
        if (parentage == null || !Arrays.equals(parentage, positionRoot)) {
            return none(DliStatus.NO_PARENTAGE);
        }
        List<Object> args = new ArrayList<>();
        StringBuilder where = new StringBuilder("accntid = ?");
        args.add(parentage);
        if (positionChild != null) {
            where.append(" AND paut9cts > ?");
            args.add(positionChild);
        }
        if (equalTo != null) {
            where.append(" AND paut9cts = ?");
            args.add(equalTo);
        }
        List<Row> rows = jdbc.query(childSelect(where.toString(), " ORDER BY paut9cts LIMIT 1"), (rs, i) -> childRow(rs), args.toArray());
        if (rows.isEmpty()) {
            return none(DliStatus.NOT_FOUND);
        }
        Row r = rows.get(0);
        positionChild = r.child();
        held = new Held(Segment.PAUTDTL1, r.root(), r.child());
        reached(Segment.PAUTDTL1, r.root(), r.child());
        return DliResult.found(r.segment());
    }

    // ------------------------------------------------------------------ update calls

    /** REPL of the segment got by the call before (FROM the I/O area); DJ, DA, AM as the class says. */
    public String replace(Segment s, byte[] ioArea) {
        s.table().requireLength(ioArea);
        return update("REPL", s, () -> performReplace(s, ioArea));
    }

    private String performReplace(Segment s, byte[] ioArea) {
        Held h = held;
        held = null;
        String refused = refusedUpdate('R', s, h, ioArea);
        if (refused != null) {
            return answered(refused);
        }
        SegmentTable t = s.table();
        List<String> cols = t.columns();
        Object[] values = t.values(ioArea);
        List<Object> args = new ArrayList<>(Arrays.asList(values));
        String set = String.join(", ", cols.stream().map(c -> c + " = ?").toList());
        String sql = "UPDATE " + t.table() + " SET " + set + " WHERE accntid = ?";
        args.add(h.root());
        if (s == Segment.PAUTDTL1) {
            sql += " AND paut9cts = ?";
            args.add(h.child());
        }
        if (jdbc.update(sql, args.toArray()) != 1) {
            throw new IllegalStateException("REPL " + s + ": the segment got is no longer in " + t.table());
        }
        reached(s, h.root(), h.child());
        return answered(DliStatus.OK);
    }

    /** DLET of the segment got by the call before; a root goes with its children. DJ, DA, AM as the class says. */
    public String delete(Segment s, byte[] ioArea) {
        s.table().requireLength(ioArea);
        return update("DLET", s, () -> performDelete(s, ioArea));
    }

    private String performDelete(Segment s, byte[] ioArea) {
        Held h = held;
        held = null;
        String refused = refusedUpdate('D', s, h, ioArea);
        if (refused != null) {
            return answered(refused);
        }
        int n = s == Segment.PAUTSUM0
                ? jdbc.update("DELETE FROM " + ROOT_TABLE + " WHERE accntid = ?", (Object) h.root())
                : jdbc.update("DELETE FROM " + CHILD_TABLE + " WHERE accntid = ? AND paut9cts = ?", h.root(), h.child());
        if (n != 1) {
            throw new IllegalStateException("DLET " + s + ": the segment got is no longer in " + s.table().table());
        }
        if (s == Segment.PAUTSUM0) {
            parentage = null;       // the parent is gone; the position stays where it was, for the next GN
        }
        reached(s, h.root(), h.child());
        return answered(DliStatus.OK);
    }

    /**
     * ISRT with one unqualified SSA (or SEGMENT alone): a root, by the ACCNTID at the start of the I/O area
     * ({@code COPAUA0C.cbl:830}, {@code PAUDBLOD.CBL:244}); or a child under the root of the current position
     * ({@code PAUDBLOD.CBL:321}, after a GU of the root), GE when there is none. II when the sequence field exists.
     */
    public String insert(Segment s, byte[] ioArea) {
        s.table().requireLength(ioArea);
        return update("ISRT", s, () -> performInsert(s, ioArea));
    }

    private String performInsert(Segment s, byte[] ioArea) {
        if (s == Segment.PAUTSUM0) {
            String refused = refusedInsert();
            if (refused != null) {
                return answered(refused);
            }
            byte[] root = s.keyOf(ioArea);
            List<String> cols = new ArrayList<>(List.of("accntid"));
            cols.addAll(s.table().columns());
            List<Object> args = new ArrayList<>(List.of((Object) root));
            args.addAll(Arrays.asList(s.table().values(ioArea)));
            if (jdbc.update(insertSql(ROOT_TABLE, cols), args.toArray()) == 0) {
                return answered(DliStatus.DUPLICATE);
            }
            positionRoot = root;
            positionChild = null;
            reached(s, root, null);
            return answered(DliStatus.OK);
        }
        return insertChild(positionRoot, ioArea);
    }

    /** ISRT PAUTSUM0 WHERE (ACCNTID = key) / PAUTDTL1 FROM the I/O area ({@code COPAUA0C.cbl:913-919}): GE when there is no such root, II when the child exists. */
    public String insert(byte[] accntid, Segment child, byte[] ioArea) {
        requireSegment(child, Segment.PAUTDTL1, "ISRT under a qualified parent");
        child.table().requireLength(ioArea);
        byte[] root = key(accntid, Segment.PAUTSUM0);
        return update("ISRT", child, () -> insertChild(root, ioArea));
    }

    private String insertChild(byte[] root, byte[] ioArea) {
        String refused = refusedInsert();
        if (refused != null) {
            return answered(refused);
        }
        if (root == null || jdbc.queryForList("SELECT 1 FROM " + ROOT_TABLE + " WHERE accntid = ? FOR KEY SHARE", (Object) root).isEmpty()) {
            return answered(DliStatus.NOT_FOUND);
        }
        Segment s = Segment.PAUTDTL1;
        byte[] child = s.keyOf(ioArea);
        List<String> cols = new ArrayList<>(List.of("accntid", "paut9cts"));
        cols.addAll(s.table().columns());
        List<Object> args = new ArrayList<>(List.of((Object) root, child));
        args.addAll(Arrays.asList(s.table().values(ioArea)));
        if (jdbc.update(insertSql(CHILD_TABLE, cols), args.toArray()) == 0) {
            return answered(DliStatus.DUPLICATE);
        }
        positionRoot = root;
        positionChild = child;
        reached(s, root, child);
        return answered(DliStatus.OK);
    }

    // ------------------------------------------------------------------ the hook (Responses, PC1)

    /** Announces a DL/I call to the hook, before it takes effect: the answer a test forces, if any. */
    Optional<Forced> announce(String function, String resource) {
        return responses.at(function, resource);
    }

    /** Whether a call is performed: no forced answer, or a forced status of spaces (rules 1 and 2 of {@link Dbpautp0}). */
    static boolean performed(Optional<Forced> forced) {
        return forced.isEmpty() || forced.get().response() == null || Text.isSpaces(forced.get().response());
    }

    /** The status a forced answer gives: its response, as PIC X(02) holds it. */
    static String forcedStatus(Forced forced) {
        return Text.move(forced.response() == null ? "" : forced.response(), 2);
    }

    /** A forced answer applied to the feedback: the status, and the key feedback area if the detail names it. */
    String forcedFeedback(Forced forced) {
        String k = forced.detail().get(KEY_FEEDBACK_FIELD);
        if (k != null) {
            byte[] area = CodePage.CP037.encode(Text.move(k, KEY_FEEDBACK_AREA_LENGTH));
            System.arraycopy(area, 0, keyFeedbackArea, 0, KEY_FEEDBACK_AREA_LENGTH);
        }
        return answered(forcedStatus(forced));
    }

    /** A get call: announced, then performed or not (rules 1 to 3); in command mode, its status checked. */
    private DliResult get(String function, Segment s, Supplier<DliResult> call) {
        DliResult r = answeredGet(function, s, call);
        returned(r.status());
        return r;
    }

    private DliResult answeredGet(String function, Segment s, Supplier<DliResult> call) {
        Optional<Forced> forced = announce(function, s.name());
        if (!performed(forced)) {
            held = null;
            return DliResult.none(forcedFeedback(forced.get()));
        }
        DliResult r = call.get();
        if (forced.isEmpty()) {
            return r;
        }
        String status = forcedFeedback(forced.get());
        Optional<byte[]> area = ForcedIoArea.of(s, forced.get().detail(), r.segment());
        return new DliResult(status, area.isPresent() ? area : r.segment());
    }

    /** An update call (REPL, DLET, ISRT): announced, then performed or not (rules 1 and 2); in command mode, its status checked. */
    private String update(String function, Segment s, Supplier<String> call) {
        return returned(answeredUpdate(function, s, call));
    }

    private String answeredUpdate(String function, Segment s, Supplier<String> call) {
        Optional<Forced> forced = announce(function, s.name());
        if (!performed(forced)) {
            held = null;
            return forcedFeedback(forced.get());
        }
        String status = call.get();
        return forced.isPresent() ? forcedFeedback(forced.get()) : status;
    }

    /**
     * The status a call gives the program: as it is for CALL 'CBLTDLI'; for EXEC DLI, as {@link CommandInterface}
     * says (a status the command interface does not return rolls back and ends the program with an abend).
     */
    String returned(String status) {
        return commands == null ? status : commands.returned(status, this);
    }

    // ------------------------------------------------------------------ state

    /** The position is lost (a checkpoint, a GB): the next GN starts from the first root; no parentage, no hold. */
    void positionLost() {
        positionRoot = null;
        positionChild = null;
        parentage = null;
        held = null;
    }

    /** The PSB is released (TERM, syncpoint): every later call answers TH. */
    void release() {
        positionLost();
        scheduled = false;
    }

    String answered(String code) {
        status = code;
        return code;
    }

    private DliResult none(String code) {
        answered(code);
        return DliResult.none(code);
    }

    private DliResult gotRoot(Row r) {
        positionRoot = r.root();
        positionChild = null;
        parentage = r.root();
        held = new Held(Segment.PAUTSUM0, r.root(), null);
        reached(Segment.PAUTSUM0, r.root(), null);
        return DliResult.found(r.segment());
    }

    private void reached(Segment s, byte[] root, byte[] child) {
        status = DliStatus.OK;
        segment = s;
        byte[] key = child == null ? root : concat(root, child);
        System.arraycopy(key, 0, keyFeedbackArea, 0, key.length);
        keyFeedbackLength = key.length;
    }

    private String refusedUpdate(char option, Segment s, Held h, byte[] ioArea) {
        if (!scheduled) {
            return DliStatus.NOT_SCHEDULED;
        }
        if (!allows(option)) {
            return DliStatus.NOT_ALLOWED_BY_PROCOPT;
        }
        if (h == null || h.segment() != s) {
            return DliStatus.NO_PRECEDING_GET;
        }
        byte[] got = s == Segment.PAUTSUM0 ? h.root() : h.child();
        if (!Arrays.equals(got, s.keyOf(ioArea))) {
            return DliStatus.KEY_CHANGED;
        }
        return null;
    }

    private String refusedInsert() {
        held = null;
        if (!scheduled) {
            return DliStatus.NOT_SCHEDULED;
        }
        return allows('I') ? null : DliStatus.NOT_ALLOWED_BY_PROCOPT;
    }

    /** PROCOPT A allows every call; otherwise the letter of the call (R replace, D delete, I insert). */
    private boolean allows(char option) {
        String p = psb.procopt();
        return p.indexOf('A') >= 0 || p.indexOf(option) >= 0;
    }

    private boolean locks() {
        return psb != null && (allows('R') || allows('D'));
    }

    private String rootSelect(String where, String tail) {
        return "SELECT " + String.join(", ", Segment.PAUTSUM0.table().columns()) + ", accntid FROM " + ROOT_TABLE
                + " WHERE " + where + tail + (locks() ? " FOR UPDATE" : "");
    }

    private String childSelect(String where, String tail) {
        return "SELECT " + String.join(", ", Segment.PAUTDTL1.table().columns()) + ", accntid, paut9cts FROM " + CHILD_TABLE
                + " WHERE " + where + tail + (locks() ? " FOR UPDATE" : "");
    }

    private static Row rootRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        SegmentTable t = Segment.PAUTSUM0.table();
        return new Row(t.segment(rs), rs.getBytes(t.columns().size() + 1), null);
    }

    private static Row childRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        SegmentTable t = Segment.PAUTDTL1.table();
        int n = t.columns().size();
        return new Row(t.segment(rs), rs.getBytes(n + 1), rs.getBytes(n + 2));
    }

    private static String insertSql(String table, List<String> cols) {
        return "INSERT INTO " + table + " (" + String.join(", ", cols) + ") VALUES ("
                + String.join(", ", Collections.nCopies(cols.size(), "?")) + ") ON CONFLICT DO NOTHING";
    }

    private static void requireSegment(Segment s, Segment expected, String call) {
        if (s != expected) {
            throw new IllegalArgumentException(call + " of " + s + " is not a call the programs of DBPAUTP0 make");
        }
    }

    private static byte[] key(byte[] key, Segment s) {
        if (key == null || key.length != s.keyLength()) {
            throw new IllegalArgumentException("the sequence field of " + s + " has " + s.keyLength() + " bytes, not "
                    + (key == null ? "none" : key.length));
        }
        return key.clone();
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
