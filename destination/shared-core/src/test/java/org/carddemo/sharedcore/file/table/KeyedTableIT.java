package org.carddemo.sharedcore.file.table;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.TestSteps;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.file.table.TableLayout.AlternateIndex;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.testing.InMemoryFileBarrier;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * The keyed table of the shared core on the real database, on tables of the product with the three shapes of key the
 * legacy has: one character field (USRSEC, {@code legacy/app/cpy/CSUSR01Y.cpy:18}), several fields mixing numeric and
 * character data (TCATBALF, TRAN-CAT-KEY, {@code legacy/app/cpy/CVTRA01Y.cpy:5-8}), and a character alternate key with
 * duplicates (TRANSACT, TRAN-PROC-TS, {@code legacy/app/jcl/TRANIDX.jcl:25-28}: KEYS(26 304) NONUNIQUEKEY). The
 * numeric alternate key (CARDDATA, CARDXREF) is shown by the integration tests of context cards.
 *
 * <p>Expected orders come from COBOL executed with an EBCDIC collating sequence ({@code vectors/collation.txt}) and from
 * the sample data of the legacy; the CICS and VSAM conditions are from the IBM documentation and the decisions cited,
 * and are not verified by execution (no CICS or VSAM runs here): those tests say so in their names.
 */
class KeyedTableIT {

    // ---- the three layouts of the test, on tables of the product (data/tables.json)

    record User(String id, String name) {
    }

    static final TableLayout<String, User> USRSEC = new TableLayout<>("users.usrsec", TableKey.character("sec_usr_id", 8), User::id, null,
            List.of("sec_usr_id", "sec_usr_fname", "sec_usr_lname", "sec_usr_pwd", "sec_usr_type", "sec_usr_filler"),
            (rs, i) -> new User(text(rs.getString(1)), text(rs.getString(2)).strip()),
            u -> new Object[] {u.id(), u.name(), "", "", "U", ""}, null);

    record CatKey(long accountId, String typeCode, int categoryCode) {
    }

    record CatBalance(CatKey key, BigDecimal balance) {
    }

    static final TableLayout<CatKey, CatBalance> TCATBALF = new TableLayout<>("transactions.tcatbalf",
            TableKey.of(CatKey.class, k -> List.of(k.accountId(), k.typeCode(), k.categoryCode()),
                    TableKey.Part.numeric("trancat_acct_id", 11), TableKey.Part.character("trancat_type_cd", 2),
                    TableKey.Part.numeric("trancat_cd", 4)),
            CatBalance::key, null, List.of("trancat_acct_id", "trancat_type_cd", "trancat_cd", "tran_cat_bal"),
            (rs, i) -> new CatBalance(new CatKey(rs.getLong(1), text(rs.getString(2)), rs.getInt(3)), rs.getBigDecimal(4)),
            b -> new Object[] {b.key().accountId(), b.key().typeCode(), b.key().categoryCode(), b.balance()}, spaces(22));

    record Tran(String id, String processedAt) {
    }

    static final TableLayout<String, Tran> TRANSACT = new TableLayout<>("transactions.transact", TableKey.character("tran_id", 16), Tran::id,
            new AlternateIndex<>(TableKey.character("tran_proc_ts", 26), Tran::processedAt),
            List.of("tran_id", "tran_type_cd", "tran_cat_cd", "tran_source", "tran_desc", "tran_amt", "tran_merchant_id",
                    "tran_merchant_name", "tran_merchant_city", "tran_merchant_zip", "tran_card_num", "tran_orig_ts", "tran_proc_ts"),
            (rs, i) -> new Tran(text(rs.getString(1)), text(rs.getString(13))),
            t -> new Object[] {t.id(), "01", 1, "", "", BigDecimal.ZERO, 0, "", "", "", "", "", t.processedAt()}, spaces(20));

    /**
     * TRAN-RECORD with its three numeric fields ({@code legacy/app/cpy/CVTRA05Y.cpy:7,10,11}: TRAN-CAT-CD 9(04),
     * TRAN-AMT S9(09)V99, TRAN-MERCHANT-ID 9(09)), null where the field is LOW-VALUES (decisions D15, TX3).
     */
    record TranNumbers(String id, Integer category, BigDecimal amount, Long merchant, String processedAt) {
    }

    static final TableLayout<String, TranNumbers> TRANSACT_NUMBERS = new TableLayout<>("transactions.transact",
            TableKey.character("tran_id", 16), TranNumbers::id, null,
            List.of("tran_id", "tran_type_cd", "tran_cat_cd", "tran_source", "tran_desc", "tran_amt", "tran_merchant_id",
                    "tran_merchant_name", "tran_merchant_city", "tran_merchant_zip", "tran_card_num", "tran_orig_ts", "tran_proc_ts"),
            (rs, i) -> new TranNumbers(text(rs.getString(1)), rs.getObject(3) == null ? null : rs.getInt(3), rs.getBigDecimal(6),
                    rs.getObject(7) == null ? null : rs.getLong(7), text(rs.getString(13))),
            t -> new Object[] {t.id(), "01", t.category(), "", "", t.amount(), t.merchant(), "", "", "", "", "", t.processedAt()},
            spaces(20));

    static final String LOW_VALUES_8 = "\u0000".repeat(8);

    final InMemoryFileBarrier barrier = new InMemoryFileBarrier();

    KeyedTable<String, User> users;
    KeyedTable<CatKey, CatBalance> balances;
    KeyedTable<String, Tran> transactions;
    KeyedTable<String, TranNumbers> numbers;

    @BeforeEach
    void empty() {
        ProductDatabase.jdbc().execute("TRUNCATE users.usrsec, transactions.tcatbalf, transactions.transact RESTART IDENTITY");
        users = new KeyedTable<>(ProductDatabase.dataSource(), USRSEC, "USRSEC", barrier);
        balances = new KeyedTable<>(ProductDatabase.dataSource(), TCATBALF, "TCATBALF", null);
        transactions = new KeyedTable<>(ProductDatabase.dataSource(), TRANSACT, "TRANSACT", barrier);
        numbers = new KeyedTable<>(ProductDatabase.dataSource(), TRANSACT_NUMBERS, "TRANSACT", null);
    }

    // ---- order of a character key

    /**
     * The 16 keys of vectors/collation-keys.txt, browsed through the database, come in the order COBOL gave them with
     * an EBCDIC collating sequence: every one of the 256 lines of vectors/collation.txt (line 5: 'A' before '0'; line
     * 2: 'A' after 'a'; key 07, all spaces, first of all).
     */
    @Test
    void a_browse_follows_the_order_cobol_gives_on_every_pair_of_the_collation_vectors() throws IOException {
        List<String> keys = lines("collation-keys.txt").stream().map(l -> l.substring(3, 7)).toList();
        for (String k : keys) {
            assertThat(users.write(new User(k, ""))).as("'" + k + "'").isEqualTo(FileCondition.NORMAL);
        }
        List<String> order = ids(users.startBrowse(LOW_VALUES_8, StartMode.GREATER_OR_EQUAL));
        assertThat(order).hasSize(16);
        for (String p : lines("collation.txt")) {
            String a = pad(keys.get(Integer.parseInt(p.substring(0, 2)) - 1), 8);
            String b = pad(keys.get(Integer.parseInt(p.substring(3, 5)) - 1), 8);
            int expected = switch (p.charAt(6)) {
                case '<' -> -1;
                case '=' -> 0;
                default -> 1;
            };
            assertThat(Integer.signum(order.indexOf(a) - order.indexOf(b))).as(p + ": '" + a + "' vs '" + b + "'").isEqualTo(expected);
        }
    }

    /**
     * Every one of the 256 bytes, LOW-VALUES and HIGH-VALUES included, and a key that ends in spaces (a char(n)
     * column loses them as text): the order of the database is the order of the comparator of the core, which
     * CollationVectorsTest ties to the COBOL vectors.
     */
    @Test
    void the_order_of_the_database_is_the_order_of_the_core_comparator_on_every_byte() {
        List<String> written = new ArrayList<>();
        for (int b = 0; b < 256; b++) {
            written.add("K" + Comparators.EBCDIC.decode(new byte[] {(byte) b}) + "000000");
        }
        written.add("K" + " ".repeat(7));
        for (String k : written) {
            assertThat(users.write(new User(k, ""))).as(k).isEqualTo(FileCondition.NORMAL);
        }
        List<String> expected = new ArrayList<>(written);
        expected.sort(Comparators.characters());
        assertThat(ids(users.startBrowse(LOW_VALUES_8, StartMode.GREATER_OR_EQUAL))).containsExactlyElementsOf(expected);
    }

    // ---- a key of several fields, numeric and character

    /**
     * The sample of TCATBALF is the input of the REPRO that loads the KSDS ({@code legacy/app/jcl/TCATBALF.jcl:55-61},
     * KEYS(17 0) at :40), and REPRO into a KSDS takes records in ascending key order: the order of the file is the
     * order of the key. Written here in the reverse order, they are browsed back in the order of the file.
     */
    @Test
    void a_key_of_several_fields_browses_in_the_order_of_the_sample_written_in_reverse() throws IOException {
        List<CatBalance> sample = tcatbalfSample();
        assertThat(sample).hasSize(50);
        for (CatBalance b : sample.reversed()) {
            assertThat(balances.write(b)).isEqualTo(FileCondition.NORMAL);
        }
        List<CatBalance> browsed = new ArrayList<>();
        try (Browse<CatBalance> b = KeyedTable.fromTheFirst(balances)) {
            for (FileResult<CatBalance> r = b.next(); r.condition() == FileCondition.NORMAL; r = b.next()) {
                browsed.add(r.record().orElseThrow());
            }
        }
        assertThat(browsed).containsExactlyElementsOf(sample);
        // AWS.M2.CARDDEMO.TCATBALF.PS, record 1: key 00000000001 01 0001, balance zero
        assertThat(balances.read(new CatKey(1, "01", 1)).record().orElseThrow().balance()).isEqualByComparingTo("0");
        assertThat(balances.read(new CatKey(1, "01", 2)).condition()).isEqualTo(FileCondition.NOT_FOUND);
    }

    /**
     * The bytes of TRAN-CAT-KEY compare field after field: the account by value (zoned digits), then the type in EBCDIC
     * (letters before digits: collation.txt line 5, 'A' &lt; '0'), then the category by value (0002 before 0010).
     */
    @Test
    void a_key_of_several_fields_compares_each_field_in_its_own_order() {
        CatKey[] expected = {new CatKey(1, "A1", 1), new CatKey(1, "01", 2), new CatKey(1, "01", 10), new CatKey(2, "01", 1)};
        for (int i = expected.length - 1; i >= 0; i--) {
            balances.write(new CatBalance(expected[i], BigDecimal.ONE));
        }
        List<CatKey> keys = new ArrayList<>();
        try (Browse<CatBalance> b = balances.startBrowse(new CatKey(0, "  ", 0), StartMode.GREATER_OR_EQUAL)) {
            for (FileResult<CatBalance> r = b.next(); r.condition() == FileCondition.NORMAL; r = b.next()) {
                keys.add(r.record().orElseThrow().key());
            }
        }
        assertThat(keys).containsExactly(expected);
        try (Browse<CatBalance> b = balances.startBrowse(new CatKey(1, "01", 3), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.next().record().orElseThrow().key()).isEqualTo(new CatKey(1, "01", 10));
        }
    }

    // ---- a character alternate key with duplicates (TRANSACT)

    /** Decision S11: duplicates in insertion order, not key order; DUPKEY while more records of the key follow. */
    @Test
    void duplicates_of_a_character_alternate_key_come_in_insertion_order_not_verified_by_execution() {
        String ts = "2022-06-10 19:27:53.000000";
        for (String id : List.of("3000000000000000", "1000000000000000", "2000000000000000")) {
            transactions.write(new Tran(id, ts));
        }
        transactions.write(new Tran("0000000000000001", "2022-06-10 19:27:54.000000"));
        KeyedFile<String, Tran> byTime = transactions.alternatePath("TRANAIX", String.class);

        FileResult<Tran> first = byTime.read(ts);
        assertThat(first.condition()).isEqualTo(FileCondition.DUPLICATE_ALTERNATE_KEY);
        assertThat(first.record().orElseThrow().id()).isEqualTo("3000000000000000");
        assertThat(byTime.read("2022-06-10 19:27:54.000000").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(byTime.read("2022-06-10 19:27:55.000000")).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));

        List<String> seen = new ArrayList<>();
        try (Browse<Tran> b = byTime.startBrowse(ts, StartMode.GREATER_OR_EQUAL)) {
            for (FileResult<Tran> r = b.next(); r.record().isPresent(); r = b.next()) {
                seen.add(r.condition() + " " + r.record().get().id());
            }
        }
        assertThat(seen).containsExactly("DUPLICATE_ALTERNATE_KEY 3000000000000000", "DUPLICATE_ALTERNATE_KEY 1000000000000000",
                "NORMAL 2000000000000000", "NORMAL 0000000000000001");
    }

    /** A character alternate key is in EBCDIC order too: a before A before 0 (collation.txt lines 2 and 5). */
    @Test
    void a_character_alternate_key_browses_in_ebcdic_order() {
        transactions.write(new Tran("1000000000000000", "0"));
        transactions.write(new Tran("2000000000000000", "A"));
        transactions.write(new Tran("3000000000000000", "a"));
        List<String> seen = new ArrayList<>();
        try (Browse<Tran> b = transactions.alternatePath("TRANAIX", String.class).startBrowse(" ", StartMode.GREATER_OR_EQUAL)) {
            for (FileResult<Tran> r = b.next(); r.record().isPresent(); r = b.next()) {
                seen.add(r.record().get().processedAt().strip());
            }
        }
        assertThat(seen).containsExactly("a", "A", "0");
    }

    /** VSAM upgrades a non-unique alternate index on REWRITE: a record whose key changes goes last of its new key (K5). */
    @Test
    void rewrite_that_changes_the_alternate_key_puts_the_record_last_of_its_new_key_not_verified_by_execution() {
        transactions.write(new Tran("1000000000000000", "T1"));
        transactions.write(new Tran("2000000000000000", "T1"));
        transactions.write(new Tran("3000000000000000", "T2"));
        KeyedFile<String, Tran> byTime = transactions.alternatePath("TRANAIX", String.class);
        transactions.readForUpdate("1000000000000000");
        assertThat(transactions.rewrite(new Tran("1000000000000000", "T1"))).isEqualTo(FileCondition.NORMAL);
        assertThat(byTime.read("T1").record().orElseThrow().id()).as("same key, same place").isEqualTo("1000000000000000");
        transactions.readForUpdate("1000000000000000");
        assertThat(transactions.rewrite(new Tran("1000000000000000", "T2"))).isEqualTo(FileCondition.NORMAL);
        assertThat(byTime.read("T1")).isEqualTo(FileResult.of(FileCondition.NORMAL, new Tran("2000000000000000", pad("T1", 26))));
        assertThat(byTime.read("T2")).isEqualTo(FileResult.of(FileCondition.DUPLICATE_ALTERNATE_KEY, new Tran("3000000000000000", pad("T2", 26))));
    }

    /** No program of the legacy updates through a path (decision K8); a path has the key type of its layout. */
    @Test
    void a_path_reads_only_and_has_the_key_type_of_its_layout() {
        KeyedFile<String, Tran> byTime = transactions.alternatePath("TRANAIX", String.class);
        assertThatThrownBy(() -> byTime.write(new Tran("1", "T"))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> byTime.readForUpdate("T")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> transactions.alternatePath("TRANAIX", Long.class)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> users.alternatePath("USRSECAIX", String.class)).isInstanceOf(IllegalArgumentException.class);
    }

    // ---- browse: STARTBR, direction, ENDBR, position

    /** STARTBR answers at once (COUSR00C.cbl:596-605 tests it before any READNEXT); EQUAL on a missing key is NOTFND. */
    @Test
    void startbr_answers_at_once_and_every_read_after_a_failed_start_answers_the_same_not_verified_by_execution() {
        users.write(new User("ADMIN001", ""));
        users.write(new User("ADMIN003", ""));
        TableBrowse<User> gteq = users.startBrowse("ADMIN002", StartMode.GREATER_OR_EQUAL);
        assertThat(gteq.started()).isEqualTo(FileCondition.NORMAL);
        assertThat(gteq.next().record().orElseThrow().id()).isEqualTo("ADMIN003");
        TableBrowse<User> equal = users.startBrowse("ADMIN002", StartMode.EQUAL);
        assertThat(equal.started()).isEqualTo(FileCondition.NOT_FOUND);
        users.write(new User("ADMIN002", ""));
        assertThat(equal.next()).as("a failed STARTBR is no browse").isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        barrier.close("USRSEC");
        TableBrowse<User> whileClosed = users.startBrowse("ADMIN001", StartMode.EQUAL);
        assertThat(whileClosed.started()).isEqualTo(FileCondition.NOT_OPEN);
        barrier.open("USRSEC");
        assertThat(whileClosed.next()).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
    }

    /**
     * READPREV right after STARTBR returns the record STARTBR found (COUSR00C.cbl:336-360); a change of direction
     * returns the last record again (COCRDLIC.cbl:1294-1322); after ENDBR a read is INVREQ.
     */
    @Test
    void direction_changes_and_endbr_not_verified_by_execution() {
        for (String id : List.of("USER0001", "USER0002", "USER0003")) {
            users.write(new User(id, ""));
        }
        TableBrowse<User> b = users.startBrowse("USER0003", StartMode.GREATER_OR_EQUAL);
        assertThat(id(b.previous())).isEqualTo("USER0003");
        assertThat(id(b.previous())).isEqualTo("USER0002");
        assertThat(id(b.next())).isEqualTo("USER0002");
        assertThat(id(b.next())).isEqualTo("USER0003");
        assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
        b.close();
        assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.INVALID_REQUEST));
        assertThat(b.previous()).isEqualTo(FileResult.none(FileCondition.INVALID_REQUEST));
    }

    /** A browse keeps a position, not a copy (decision K11): it sees a record written after it started. */
    @Test
    void a_browse_sees_a_record_written_after_it_started_not_verified_by_execution() {
        users.write(new User("USER0001", ""));
        users.write(new User("USER0003", ""));
        try (TableBrowse<User> b = users.startBrowse("USER0001", StartMode.GREATER_OR_EQUAL)) {
            assertThat(id(b.next())).isEqualTo("USER0001");
            users.write(new User("USER0002", ""));
            assertThat(id(b.next())).isEqualTo("USER0002");
            assertThat(id(b.next())).isEqualTo("USER0003");
        }
    }

    // ---- STARTBR with a key of HIGH-VALUES: at the end of the file (CICS TS 6.x API reference, STARTBR, RIDFLD)

    /**
     * {@code MOVE HIGH-VALUES TO SEC-USR-ID} then STARTBR ({@code legacy/app/cbl/COUSR00C.cbl:263}, :588-595): STARTBR
     * is NORMAL and READPREV gives the last record, then the one before ("For VSAM, a full record id of X'FF's
     * indicates that the browse is to be positioned at the end of the data set in preparation for a backwards browse
     * using READPREV commands", https://www.ibm.com/docs/en/cics-ts/6.x?topic=summary-startbr). A change of direction
     * returns the record last returned again, as from any other start.
     */
    @Test
    void startbr_at_high_values_positions_at_the_end_and_readprev_gives_the_last_record_not_verified_by_execution() {
        for (String id : List.of("USER0002", "USER0001", "USER0003")) {
            users.write(new User(id, ""));
        }
        try (TableBrowse<User> b = users.startBrowse(Text.highValues(8), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.started()).isEqualTo(FileCondition.NORMAL);
            assertThat(id(b.previous())).isEqualTo("USER0003");
            assertThat(id(b.previous())).isEqualTo("USER0002");
            assertThat(id(b.next())).isEqualTo("USER0002");
            assertThat(id(b.next())).isEqualTo("USER0003");
            assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
        }
    }

    /**
     * READNEXT right after STARTBR at HIGH-VALUES is NOTFND ("This may occur if the READNEXT command immediately
     * follows a STARTBR command that specified the key of the last record in the data set (a complete key of
     * X'FF's)", READNEXT, NOTFND, RESP2 80, https://www.ibm.com/docs/en/cics-ts/6.x?topic=summary-readnext); the
     * browse stays at the end, and a READPREV after it still gives the last record.
     */
    @Test
    void readnext_right_after_startbr_at_high_values_is_notfnd_and_the_browse_stays_at_the_end_not_verified_by_execution() {
        users.write(new User("USER0001", ""));
        users.write(new User("USER0002", ""));
        try (TableBrowse<User> b = users.startBrowse(Text.highValues(8), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
            assertThat(id(b.previous())).isEqualTo("USER0002");
        }
    }

    /**
     * On an empty file STARTBR at HIGH-VALUES is NORMAL (it positions, it does not search) and READPREV is ENDFILE:
     * with the special 'last record' key, X'FF....', READPREV "reads the preceding record, or returns the ENDFILE
     * condition if there is none" (CICS TS 5.5 Shared Data Tables Guide, p. 32, "Delete during browse"). This is what
     * {@code legacy/app/cbl/COTRN02C.cbl:688-689} and {@code COBIL00C.cbl:487-488} expect of an empty transaction
     * master (the next transaction is number 1), and what the scenarios add-first-transaction-with-negative-amount
     * (COTRN02C) and lowercase-confirmation-first-transaction (COBIL00C) give. A key that is HIGH-VALUES only in part
     * is an ordinary key: on an empty file, NOTFND.
     */
    @Test
    void startbr_at_high_values_on_an_empty_file_is_normal_and_readprev_is_endfile_not_verified_by_execution() {
        try (TableBrowse<User> b = users.startBrowse(Text.highValues(8), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.started()).isEqualTo(FileCondition.NORMAL);
            assertThat(b.previous()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
            assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        }
        try (TableBrowse<User> b = users.startBrowse(Text.highValues(4), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.started()).as("padded with spaces: not HIGH-VALUES").isEqualTo(FileCondition.NOT_FOUND);
        }
        barrier.close("USRSEC");
        assertThat(users.startBrowse(Text.highValues(8), StartMode.GREATER_OR_EQUAL).started()).isEqualTo(FileCondition.NOT_OPEN);
    }

    /**
     * The same through an alternate index (the path of TRANSACT over TRAN-PROC-TS, X(26)): READPREV from the end gives
     * the records in the reverse order of the path, the duplicates of a key last inserted first, with DUPKEY while
     * the record after this one, in the direction of reading, has the same key (decisions S11, K7); on an empty file
     * STARTBR is NORMAL and READPREV is ENDFILE.
     */
    @Test
    void startbr_at_high_values_on_an_alternate_index_not_verified_by_execution() {
        KeyedFile<String, Tran> byTime = transactions.alternatePath("TRANAIX", String.class);
        try (Browse<Tran> b = byTime.startBrowse(Text.highValues(26), StartMode.GREATER_OR_EQUAL)) {
            assertThat(((TableBrowse<Tran>) b).started()).isEqualTo(FileCondition.NORMAL);
            assertThat(b.previous()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
        }
        transactions.write(new Tran("1000000000000000", "T1"));
        transactions.write(new Tran("3000000000000000", "T2"));
        transactions.write(new Tran("2000000000000000", "T2"));
        List<String> seen = new ArrayList<>();
        try (Browse<Tran> b = byTime.startBrowse(Text.highValues(26), StartMode.GREATER_OR_EQUAL)) {
            assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
            for (FileResult<Tran> r = b.previous(); r.record().isPresent(); r = b.previous()) {
                seen.add(r.condition() + " " + r.record().get().id());
            }
        }
        assertThat(seen).containsExactly("DUPLICATE_ALTERNATE_KEY 2000000000000000", "NORMAL 3000000000000000",
                "NORMAL 1000000000000000");
    }

    // ---- WRITE and REWRITE: NULL for LOW-VALUES numerics, and the scale guard

    /**
     * The low-values record of the transaction master (decision D15: TRAN-CAT-CD, TRAN-AMT, TRAN-MERCHANT-ID are
     * NULL, migration V4) written and rewritten through the table: NULL is stored and a READ gives the same record.
     */
    @Test
    void write_and_rewrite_store_null_for_a_low_values_numeric_and_read_gives_it_back() {
        TranNumbers lowValues = new TranNumbers("0000000000000000", null, null, null, "T0");
        assertThat(numbers.write(lowValues)).isEqualTo(FileCondition.NORMAL);
        assertThat(numbers.read("0000000000000000").record().orElseThrow()).isEqualTo(new TranNumbers("0000000000000000", null, null,
                null, pad("T0", 26)));
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM transactions.transact WHERE tran_cat_cd IS NULL"
                + " AND tran_amt IS NULL AND tran_merchant_id IS NULL", Integer.class)).isEqualTo(1);
        numbers.write(new TranNumbers("0000000000000001", 1, new BigDecimal("1.00"), 2L, "T1"));
        assertThat(numbers.readForUpdate("0000000000000001").condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(numbers.rewrite(new TranNumbers("0000000000000001", null, null, null, "T1"))).isEqualTo(FileCondition.NORMAL);
        assertThat(numbers.read("0000000000000001").record().orElseThrow()).isEqualTo(new TranNumbers("0000000000000001", null, null,
                null, pad("T1", 26)));
    }

    /**
     * Decision AR3. TRAN-AMT is S9(09)V99 ({@code CVTRA05Y.cpy:10}, {@code numeric(11,2)}): a third decimal would be
     * rounded by PostgreSQL where a COBOL MOVE truncates, and ACCT-CURR-BAL, S9(10)V99 ({@code CVACT01Y.cpy:7}),
     * moved to it loses its leading digit ({@code COBIL00C.cbl:224}): both are refused, naming the column, and nothing
     * is written. TRAN-CAT-CD 9(04) and TRAN-MERCHANT-ID 9(09) hold no more digits. A value that fits is stored as
     * it is, trailing zeros of a longer scale included (they change nothing).
     */
    @Test
    void write_and_rewrite_refuse_a_number_its_column_would_change() {
        String id = "0000000000000007";
        assertThatThrownBy(() -> numbers.write(new TranNumbers(id, 1, new BigDecimal("12.345"), 1L, "T")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tran_amt");
        assertThatThrownBy(() -> numbers.write(new TranNumbers(id, 1, new BigDecimal("1234567890.12"), 1L, "T")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tran_amt");
        assertThatThrownBy(() -> numbers.write(new TranNumbers(id, 12345, BigDecimal.ONE, 1L, "T")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tran_cat_cd");
        assertThatThrownBy(() -> numbers.write(new TranNumbers(id, 1, BigDecimal.ONE, 1234567890L, "T")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tran_merchant_id");
        assertThat(numbers.read(id).condition()).as("nothing written").isEqualTo(FileCondition.NOT_FOUND);

        assertThat(numbers.write(new TranNumbers(id, 9999, new BigDecimal("-999999999.99"), 999999999L, "T"))).isEqualTo(FileCondition.NORMAL);
        assertThat(numbers.read(id).record().orElseThrow().amount()).isEqualTo(new BigDecimal("-999999999.99"));
        numbers.readForUpdate(id);
        assertThatThrownBy(() -> numbers.rewrite(new TranNumbers(id, 1, new BigDecimal("0.005"), 1L, "T")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tran_amt");
        assertThat(numbers.read(id).record().orElseThrow().amount()).as("REWRITE refused, record unchanged").isEqualTo(new BigDecimal("-999999999.99"));
        assertThat(numbers.rewrite(new TranNumbers(id, 1, new BigDecimal("0.500"), 1L, "T"))).isEqualTo(FileCondition.NORMAL);
        assertThat(numbers.read(id).record().orElseThrow().amount()).isEqualTo(new BigDecimal("0.50"));
    }

    /** A sequential READ of an empty file is end of file at once (FILE STATUS 10, decision K6). */
    @Test
    void reading_an_empty_file_from_the_first_record_is_end_of_file() {
        try (TableBrowse<CatBalance> b = KeyedTable.fromTheFirst(balances)) {
            assertThat(b.next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
        }
    }

    /**
     * Decision T2R2 (BF12 overturned), on the real database: OPEN OUTPUT of an indexed file removes every row of its
     * table through the keyed table's own browse and DELETE by key, then the file holds only what is written. On the
     * table of CBTRN02C's TRANFILE (INDEXED, ACCESS RANDOM, OPEN OUTPUT: {@code legacy/app/cbl/CBTRN02C.cbl:34-38,
     * 254-256}), with four rows (the browse reads one row per query, K11) sharing one alternate key.
     */
    @Test
    void open_output_of_an_indexed_file_empties_its_table() {
        KeyedTable<String, Tran> tranfile = new KeyedTable<>(ProductDatabase.dataSource(), TRANSACT, "TRANFILE", null);
        for (String id : List.of("0000000000000001", "0000000000000002", "0000000000000003", "0000000000000004")) {
            assertThat(tranfile.write(new Tran(id, "T1"))).isEqualTo(FileCondition.NORMAL);
        }
        TestSteps steps = new TestSteps().dataset(Dataset.table("TRANFILE", "transactions.transact", true));
        IndexedFile<String, Tran> f = IndexedFile.of(steps.step(), tranfile, AccessMode.RANDOM, Tran::id);

        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("00");
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM transactions.transact", Integer.class)).isZero();
        assertThat(f.write(new Tran("0000000000000003", "T2"))).isEqualTo("00");
        assertThat(f.close()).isEqualTo("00");
        assertThat(ProductDatabase.jdbc().queryForList("SELECT tran_id FROM transactions.transact", String.class))
                .map(String::strip).containsExactly("0000000000000003");
    }

    // ---- update, the barrier, the unit of work

    /** READ UPDATE then REWRITE (COUSR02C.cbl:322-377) or DELETE (COUSR03C.cbl:269-323), on a key of several fields. */
    @Test
    void rewrite_and_delete_need_the_record_held_on_a_key_of_several_fields() {
        CatKey key = new CatKey(7, "01", 1);
        balances.write(new CatBalance(key, BigDecimal.ONE));
        balances.write(new CatBalance(new CatKey(7, "01", 2), BigDecimal.ONE));
        CatBalance changed = new CatBalance(key, new BigDecimal("12.34"));
        assertThat(balances.rewrite(changed)).as("nothing held").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(balances.readForUpdate(new CatKey(7, "01", 2)).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(balances.rewrite(changed)).as("another key held").isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(balances.readForUpdate(key).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(balances.rewrite(changed)).isEqualTo(FileCondition.NORMAL);
        assertThat(balances.read(key).record().orElseThrow().balance()).isEqualByComparingTo("12.34");
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT encode(filler_bytes, 'hex') FROM transactions.tcatbalf"
                + " WHERE trancat_acct_id = 7 AND trancat_cd = 1", String.class)).as("FILLER of a WRITE, kept by REWRITE").isEqualTo("40".repeat(22));
        assertThat(balances.write(new CatBalance(key, BigDecimal.TEN))).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(balances.readForUpdate(key).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(balances.deleteHeld()).isEqualTo(FileCondition.NORMAL);
        assertThat(balances.deleteHeld()).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(balances.delete(key)).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(balances.delete(new CatKey(7, "01", 2))).isEqualTo(FileCondition.NORMAL);
    }

    /** Decision S5: the file and its path close separately, by the names the programs use (CLOSEFIL.jcl:27-29, K10). */
    @Test
    void the_barrier_closes_a_file_and_its_path_by_their_own_names() {
        transactions.write(new Tran("1000000000000000", "T1"));
        barrier.close("TRANSACT");
        assertThat(transactions.read("1000000000000000")).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(transactions.write(new Tran("2000000000000000", "T1"))).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(transactions.delete("1000000000000000")).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(transactions.alternatePath("TRANAIX", String.class).read("T1").condition()).isEqualTo(FileCondition.NORMAL);
        barrier.close("TRANAIX");
        assertThat(transactions.alternatePath("TRANAIX", String.class).read("T1").condition()).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(balances.read(new CatKey(1, "01", 1)).condition()).as("a batch file has no barrier").isEqualTo(FileCondition.NOT_FOUND);
    }

    /**
     * The unit of work is the runtime's (UnitOfWorkPolicy): inside an online interaction (S13) a rollback undoes the
     * writes, a duplicate WRITE does not abort it (COUSR01C.cbl:260-268 goes on after DUPREC), and READ UPDATE holds
     * the row until it ends; in a batch step on files (F9) every write is durable when it is made.
     */
    @Test
    void the_table_takes_part_in_the_unit_of_work_of_the_runtime() {
        TransactionTemplate interaction = new TransactionTemplate(new DataSourceTransactionManager(ProductDatabase.dataSource()));
        users.write(new User("USER0001", ""));
        FileCondition afterDuplicate = interaction.execute(s -> {
            assertThat(users.write(new User("USER0001", "OTHER"))).isEqualTo(FileCondition.DUPLICATE_KEY);
            FileCondition c = users.write(new User("USER0002", ""));
            users.readForUpdate("USER0001");
            assertThat(lockedElsewhere("USER0001")).as("held while the interaction lasts").isTrue();
            return c;
        });
        assertThat(afterDuplicate).isEqualTo(FileCondition.NORMAL);
        assertThat(lockedElsewhere("USER0001")).as("released when it ends").isFalse();
        assertThat(users.read("USER0002").condition()).isEqualTo(FileCondition.NORMAL);

        interaction.executeWithoutResult(s -> {
            users.write(new User("USER0003", ""));
            s.setRollbackOnly();
        });
        assertThat(users.read("USER0003").condition()).as("SYNCPOINT ROLLBACK undid it").isEqualTo(FileCondition.NOT_FOUND);

        balances.write(new CatBalance(new CatKey(9, "01", 1), BigDecimal.ONE));
        try (Connection c = ProductDatabase.dataSource().getConnection(); Statement s = c.createStatement()) {
            assertThat(s.executeQuery("SELECT 1 FROM transactions.tcatbalf WHERE trancat_acct_id = 9").next())
                    .as("a batch write is visible to another connection at once").isTrue();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---- helpers

    static List<String> ids(Browse<User> b) {
        List<String> out = new ArrayList<>();
        for (FileResult<User> r = b.next(); r.condition() == FileCondition.NORMAL; r = b.next()) {
            out.add(r.record().orElseThrow().id());
        }
        return out;
    }

    static String id(FileResult<User> r) {
        assertThat(r.condition()).isEqualTo(FileCondition.NORMAL);
        return r.record().orElseThrow().id();
    }

    /** The records of AWS.M2.CARDDEMO.TCATBALF.PS (50 bytes, CVTRA01Y.cpy:4-9), in file order. */
    static List<CatBalance> tcatbalfSample() throws IOException {
        byte[] all = Files.readAllBytes(ProductDatabase.legacy().resolve("app/data/EBCDIC/AWS.M2.CARDDEMO.TCATBALF.PS"));
        List<CatBalance> out = new ArrayList<>();
        for (int at = 0; at < all.length; at += 50) {
            String r = Comparators.EBCDIC.decode(Arrays.copyOfRange(all, at, at + 28));
            assertThat(r.substring(17, 28)).as("these balances are all zero").isEqualTo("0000000000{");
            out.add(new CatBalance(new CatKey(Long.parseLong(r.substring(0, 11)), r.substring(11, 13), Integer.parseInt(r.substring(13, 17))),
                    new BigDecimal("0.00")));
        }
        return out;
    }

    static List<String> lines(String name) throws IOException {
        try (InputStream in = KeyedTableIT.class.getResourceAsStream("/vectors/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).lines().toList();
        }
    }

    static boolean lockedElsewhere(String id) {
        try (Connection c = ProductDatabase.dataSource().getConnection(); Statement s = c.createStatement()) {
            s.executeQuery("SELECT 1 FROM users.usrsec WHERE sec_usr_id = '" + id + "' FOR UPDATE NOWAIT").close();
            return false;
        } catch (SQLException e) {
            if ("55P03".equals(e.getSQLState())) { // lock_not_available
                return true;
            }
            throw new IllegalStateException(e);
        }
    }

    static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }

    static String text(String column) {
        return ColumnText.fromColumn(column);
    }

    static byte[] spaces(int n) {
        byte[] b = new byte[n];
        Arrays.fill(b, (byte) 0x40);
        return b;
    }
}
