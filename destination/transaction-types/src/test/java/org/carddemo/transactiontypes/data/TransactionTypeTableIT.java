package org.carddemo.transactiontypes.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.sql.Sqlca;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.StepUnitOfWork;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.carddemo.transactiontypes.data.TransactionTypeTable.Filters;
import org.carddemo.transactiontypes.data.TransactionTypeTable.TypeCursor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The statements of {@link TransactionTypeTable} on the real database ({@link ProductDatabase}: the schema of the
 * loader's migrations, {@code V3__legacy_sql_tables.sql}).
 *
 * <p>Where the expected values come from: the rows are the sample of the legacy,
 * {@code legacy/app/app-transaction-type-db2/ctl/DB2LTTYP.ctl:17-23} (types) and {@code DB2LTCAT.ctl:20-21}
 * (categories of type 01); the SQLCODEs are DB2's as {@code SqlCodes} of the shared core cites them (IBM, Db2 13 for
 * z/OS, SQL codes: +100, -501, -532, -803); the order of the cursors is the cp037 byte order of decision S3: blank
 * X'40' &lt; 'a' X'81' &lt; 'A' X'C1' &lt; 'B' X'C2' &lt; '0' X'F0' &lt; '1' X'F1', and LOW-VALUES X'00' below all.
 * The SQLCODEs and DB2's order are <b>not verified by execution</b>: there is no DB2 here.
 */
@Timeout(60)
class TransactionTypeTableIT {

    private static final String X = "transaction_types.transaction_type";

    private final DataSource db = ProductDatabase.dataSource();
    private final JdbcTemplate jdbc = new JdbcTemplate(db);

    /** No filter: both flags other than '1' (the values of COTRTLIC's first screen). */
    private static final Filters NONE = new Filters(" ", "  ", " ", " ".repeat(52));

    @BeforeEach
    void sample() {
        jdbc.execute("TRUNCATE transaction_types.transaction_type_category, " + X);
        String[][] types = {{"01", "PURCHASE"}, {"02", "PAYMENT"}, {"03", "CREDIT"}, {"04", "AUTHORIZATION"},
            {"05", "REFUND"}, {"06", "REVERAL"}, {"07", "ADJUSTMENT"}};
        for (String[] t : types) {
            jdbc.update("INSERT INTO " + X + " (tr_type, tr_description) VALUES (?, ?)", t[0], t[1]);
        }
        jdbc.update("INSERT INTO transaction_types.transaction_type_category VALUES ('01', '0001', 'REGULAR SALES DRAFT')");
        jdbc.update("INSERT INTO transaction_types.transaction_type_category VALUES ('01', '0002', 'REGULAR CASH ADVANCE')");
    }

    /** Runs the body in an online task's unit of work (S13), ended normally: committed. */
    private void inTask(Consumer<TransactionTypeTable> body) {
        TaskUnitOfWork u = TaskUnitOfWork.over(db);
        try {
            body.accept(new TransactionTypeTable(new ExecSql(db, u, Responses.NONE)));
        } catch (RuntimeException | Error e) {
            u.abandon();
            throw e;
        }
        u.end();
    }

    private String description(String type) {
        List<String> d = jdbc.queryForList("SELECT tr_description FROM " + X + " WHERE tr_type = ?", String.class, type);
        return d.isEmpty() ? null : d.get(0);
    }

    private static DclTransactionType withType(String type) {
        DclTransactionType h = new DclTransactionType();
        h.trType(type);
        return h;
    }

    // ---- SELECT INTO (COTRTUPC.cbl:1475-1482)

    @Test
    void select_into_a_type_of_the_sample_fills_the_host_structure() {
        DclTransactionType h = withType("04");
        Sqlca[] r = new Sqlca[1];
        inTask(t -> r[0] = t.selectInto(h));
        assertThat(r[0]).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(h.trType()).isEqualTo("04");
        assertThat(h.trDescriptionLen()).isEqualTo(13);                         // 'AUTHORIZATION', DB2LTTYP.ctl:20
        assertThat(h.trDescription()).isEqualTo("AUTHORIZATION");
        assertThat(h.trDescriptionText()).isEqualTo("AUTHORIZATION" + " ".repeat(37));
    }

    @Test
    void select_into_a_type_that_is_not_there_answers_100_and_leaves_the_host_variables() {
        DclTransactionType h = withType("99");
        h.trDescriptionText("BEFORE");
        h.trDescriptionLen(6);
        Sqlca[] r = new Sqlca[1];
        inTask(t -> r[0] = t.selectInto(h));
        assertThat(r[0].sqlcode()).isEqualTo(100);
        assertThat(r[0].sqlstate()).isEqualTo("02000");
        assertThat(h.trDescription()).isEqualTo("BEFORE");
    }

    @Test
    void a_type_is_compared_as_char_padded_with_blanks() {
        jdbc.update("INSERT INTO " + X + " (tr_type, tr_description) VALUES ('a ', 'LOWER')");
        DclTransactionType h = withType("a");                                   // MOVE 'a' TO X(2): 'a '
        Sqlca[] r = new Sqlca[1];
        inTask(t -> r[0] = t.selectInto(h));
        assertThat(r[0]).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(h.trType()).isEqualTo("a ");
    }

    @Test
    void the_text_after_the_received_value_is_left_as_it_was() {
        DclTransactionType h = withType("03");
        h.trDescriptionText("X".repeat(50));
        inTask(t -> t.selectInto(h));
        assertThat(h.trDescriptionLen()).isEqualTo(6);                          // 'CREDIT', DB2LTTYP.ctl:19
        assertThat(h.trDescriptionText()).isEqualTo("CREDIT" + "X".repeat(44));
    }

    // ---- INSERT (COBTUPDT.cbl:137-148, COTRTUPC.cbl:1597-1602)

    @Test
    void insert_of_a_new_type_keeps_the_length_of_the_host_variable() {
        Sqlca[] r = new Sqlca[1];
        String desc = "FEE" + " ".repeat(47);                                   // INPUT-REC-DESC X(50), COBTUPDT.cbl:146
        inTask(t -> r[0] = t.insert("08", desc));
        assertThat(r[0]).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(description("08")).isEqualTo(desc).hasSize(50);
    }

    @Test
    void insert_of_a_varying_length_host_variable_stores_its_length_only() {
        DclTransactionType h = withType("09");
        h.trDescriptionText("INTEREST");
        h.trDescriptionLen(8);
        inTask(t -> t.insert(h.trType(), h.trDescription()));
        assertThat(description("09")).isEqualTo("INTEREST");
    }

    @Test
    void a_duplicate_insert_answers_803_and_the_unit_of_work_goes_on() {
        List<Sqlca> r = new ArrayList<>();
        inTask(t -> {
            r.add(t.insert("02", "AGAIN"));
            r.add(t.insert("08", "FEE"));
        });
        assertThat(r.get(0).sqlcode()).isEqualTo(-803);
        assertThat(r.get(0).sqlstate()).isEqualTo("23505");
        assertThat(r.get(1)).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(description("02")).isEqualTo("PAYMENT");
        assertThat(description("08")).isEqualTo("FEE");
    }

    @Test
    void in_a_batch_step_a_failed_insert_does_not_undo_the_work_before_it() {
        // COBTUPDT goes on to the next card after a negative SQLCODE (COBTUPDT.cbl:149-160) and never commits: one
        // unit of work up to the end of the step (SQ1)
        List<Sqlca> r = new ArrayList<>();
        StepUnitOfWork.run(db, u -> {
            TransactionTypeTable t = new TransactionTypeTable(new ExecSql(db, u, Responses.NONE));
            r.add(t.update("01", "CHANGED"));
            r.add(t.insert("01", "DUPLICATE"));
            r.add(t.delete("07"));
            return 0;
        });
        assertThat(r).extracting(Sqlca::sqlcode).containsExactly(0, -803, 0);
        assertThat(description("01")).isEqualTo("CHANGED");
        assertThat(description("07")).isNull();
    }

    @Test
    void low_values_in_a_host_variable_are_stored_and_read_back() {
        DclTransactionType h = withType("\u0000\u0000");
        inTask(t -> t.insert("\u0000\u0000", "\u0000LOW"));
        inTask(t -> t.selectInto(h));
        assertThat(h.trType()).isEqualTo("\u0000\u0000");
        assertThat(h.trDescription()).isEqualTo("\u0000LOW");
    }

    // ---- UPDATE, DELETE

    @Test
    void update_of_a_type_answers_0_and_of_a_missing_one_100() {
        List<Sqlca> r = new ArrayList<>();
        inTask(t -> {
            r.add(t.update("05", "REFUND OF A PURCHASE"));
            r.add(t.update("99", "NOWHERE"));
        });
        assertThat(r).extracting(Sqlca::sqlcode).containsExactly(0, 100);
        assertThat(description("05")).isEqualTo("REFUND OF A PURCHASE");
        assertThat(description("99")).isNull();
    }

    @Test
    void delete_answers_0_100_and_532_when_categories_refer_to_the_type() {
        List<Sqlca> r = new ArrayList<>();
        inTask(t -> {
            r.add(t.delete("06"));
            r.add(t.delete("99"));
            r.add(t.delete("01"));                                              // DB2LTCAT.ctl:20-21 refer to 01
            r.add(t.update("02", "STILL USABLE"));
        });
        assertThat(r).extracting(Sqlca::sqlcode).containsExactly(0, 100, -532, 0);
        assertThat(r.get(2).sqlstate()).isEqualTo("23504");
        assertThat(description("06")).isNull();
        assertThat(description("01")).isEqualTo("PURCHASE");
        assertThat(description("02")).isEqualTo("STILL USABLE");
    }

    // ---- cursors and count (COTRTLIC.cbl:338-368, 1803-1815)

    private List<String> fetchAll(TypeCursor c, String startKey, Filters f) {
        List<String> types = new ArrayList<>();
        assertThat(c.open(startKey, f)).isEqualTo(Sqlca.SUCCESSFUL);
        DclTransactionType h = new DclTransactionType();
        while (c.fetch(h).successful()) {
            types.add(h.trType());
            h.initialize();
        }
        assertThat(c.fetch(h).sqlcode()).as("FETCH after the last row").isEqualTo(100);
        assertThat(c.close()).isEqualTo(Sqlca.SUCCESSFUL);
        return types;
    }

    private void mixedKeys() {
        jdbc.update("INSERT INTO " + X + " (tr_type, tr_description) VALUES ('A1', 'UPPER'), ('a1', 'LOWER'), ('B2', 'B'), ('  ', 'BLANK')");
    }

    @Test
    void the_forward_cursor_from_low_values_gives_every_type_in_ebcdic_order() {
        mixedKeys();
        List<String> types = new ArrayList<>();
        inTask(t -> types.addAll(fetchAll(t.forwardCursor(), "\u0000\u0000", NONE)));
        assertThat(types).containsExactly("  ", "a1", "A1", "B2", "01", "02", "03", "04", "05", "06", "07");
    }

    @Test
    void the_forward_cursor_starts_at_the_start_key_included() {
        mixedKeys();
        List<String> types = new ArrayList<>();
        inTask(t -> types.addAll(fetchAll(t.forwardCursor(), "A1", NONE)));
        assertThat(types).containsExactly("A1", "B2", "01", "02", "03", "04", "05", "06", "07");
    }

    @Test
    void the_backward_cursor_gives_the_types_below_the_start_key_in_descending_ebcdic_order() {
        mixedKeys();
        List<String> types = new ArrayList<>();
        inTask(t -> types.addAll(fetchAll(t.backwardCursor(), "01", NONE)));
        assertThat(types).containsExactly("B2", "A1", "a1", "  ");
    }

    @Test
    void the_type_filter_applies_only_when_its_flag_is_1() {
        List<String> on = new ArrayList<>();
        List<String> off = new ArrayList<>();
        inTask(t -> {
            on.addAll(fetchAll(t.forwardCursor(), "\u0000\u0000", new Filters("1", "03", " ", " ".repeat(52))));
            off.addAll(fetchAll(t.forwardCursor(), "\u0000\u0000", new Filters("0", "03", " ", " ".repeat(52))));
        });
        assertThat(on).containsExactly("03");
        assertThat(off).hasSize(7);
    }

    @Test
    void the_description_filter_is_like_its_trimmed_value_when_its_flag_is_1() {
        // WS-TYPE-DESC-FILTER is STRING '%' TRIM(input) '%' into X(52) (COTRTLIC.cbl:1155-1162)
        String filter = String.format("%-52s", "%PAY%");
        List<String> types = new ArrayList<>();
        long[] count = new long[1];
        inTask(t -> {
            types.addAll(fetchAll(t.forwardCursor(), "\u0000\u0000", new Filters(" ", "  ", "1", filter)));
            t.count(new Filters(" ", "  ", "1", filter), n -> count[0] = n);
        });
        assertThat(types).containsExactly("02");                                // 'PAYMENT', DB2LTTYP.ctl:18
        assertThat(count[0]).isEqualTo(1);
    }

    @Test
    void the_backslash_is_not_an_escape_character_in_the_description_filter() {
        jdbc.update("INSERT INTO " + X + " (tr_type, tr_description) VALUES ('11', 'A\\B'), ('12', 'AB')");
        List<String> types = new ArrayList<>();
        inTask(t -> types.addAll(fetchAll(t.forwardCursor(), "\u0000\u0000",
                new Filters(" ", "  ", "1", String.format("%-52s", "%\\B%")))));
        assertThat(types).containsExactly("11");
    }

    @Test
    void count_with_both_filters_and_with_none() {
        long[] counts = new long[3];
        inTask(t -> {
            t.count(NONE, n -> counts[0] = n);
            t.count(new Filters("1", "01", "1", String.format("%-52s", "%PURCH%")), n -> counts[1] = n);
            t.count(new Filters("1", "01", "1", String.format("%-52s", "%PAY%")), n -> counts[2] = n);
        });
        assertThat(counts).containsExactly(7, 1, 0);
    }

    @Test
    void fetch_and_close_of_a_cursor_that_is_not_open_answer_501_and_a_second_open_502() {
        List<Sqlca> r = new ArrayList<>();
        inTask(t -> {
            TypeCursor c = t.forwardCursor();
            r.add(c.fetch(new DclTransactionType()));
            r.add(c.close());
            r.add(c.open("\u0000\u0000", NONE));
            r.add(c.open("\u0000\u0000", NONE));
            r.add(c.close());
        });
        assertThat(r).extracting(Sqlca::sqlcode).containsExactly(-501, -501, 0, -502, 0);
    }

    @Test
    void the_statements_are_announced_to_the_test_hook_under_the_names_of_the_source() {
        List<String> announced = new ArrayList<>();
        Responses hook = (verb, resource) -> {
            announced.add(verb + " " + resource);
            return java.util.Optional.empty();
        };
        TaskUnitOfWork u = TaskUnitOfWork.over(db);
        TransactionTypeTable t = new TransactionTypeTable(new ExecSql(db, u, hook));
        t.selectInto(withType("01"));
        t.count(NONE, n -> { });
        TypeCursor b = t.backwardCursor();
        b.open("01", NONE);
        b.fetch(new DclTransactionType());
        b.close();
        u.end();
        assertThat(announced).containsExactly("SELECT CARDDEMO.TRANSACTION_TYPE", "SELECT CARDDEMO.TRANSACTION_TYPE",
                "OPEN C-TR-TYPE-BACKWARD", "FETCH C-TR-TYPE-BACKWARD", "CLOSE C-TR-TYPE-BACKWARD");
    }
}
