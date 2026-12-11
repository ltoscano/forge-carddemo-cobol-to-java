package org.carddemo.sharedcore.sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.StepUnitOfWork;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWork;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * The statements of {@link ExecSql} on the real database, on the two DB2 tables of the transaction-type module
 * ({@code destination/loader/src/main/resources/db/migration/V3__legacy_sql_tables.sql}: TRANSACTION_TYPE, and
 * TRANSACTION_TYPE_CATEGORY with its {@code ON DELETE RESTRICT} foreign key), in the unit of work of each policy that
 * holds DB2 data: an online task (S13) and a batch step on recoverable data (F9).
 *
 * <p>The expected SQLCODEs and SQLSTATEs come from IBM, Db2 13 for z/OS, SQL codes
 * ({@code https://www.ibm.com/docs/en/db2-for-zos/13.0.0?topic=codes-100}, {@code -532}, {@code -803}, {@code -911}):
 * +100 "ROW NOT FOUND FOR FETCH, UPDATE OR DELETE, OR THE RESULT OF A QUERY IS AN EMPTY TABLE", 02000; -803 duplicate
 * value of a unique index, 23505; -532 "THE RELATIONSHIP constraint-name RESTRICTS THE DELETION OF ROW", 23504; -911
 * "THE CURRENT UNIT OF WORK HAS BEEN ROLLED BACK DUE TO DEADLOCK OR TIMEOUT", "The application is rolled back to the
 * previous COMMIT", 40001. They are <b>not verified by execution</b>: there is no DB2 here. What is verified by
 * execution is what PostgreSQL does with them: the statement undone, the unit of work usable, the work committed.
 */
@Timeout(60)
class ExecSqlIT {

    private static final String TYPE = "CARDDEMO.TRANSACTION_TYPE";
    private static final String INSERT = "INSERT INTO transaction_types.transaction_type (tr_type, tr_description) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE transaction_types.transaction_type SET tr_description = ? WHERE tr_type = ?";
    private static final String DELETE = "DELETE FROM transaction_types.transaction_type WHERE tr_type = ?";
    private static final String SELECT = "SELECT tr_type, tr_description FROM transaction_types.transaction_type WHERE tr_type = ?";

    private final DataSource db = ProductDatabase.dataSource();
    private final JdbcTemplate jdbc = new JdbcTemplate(db);

    /** The two policies under which a program runs statements on DB2 data. */
    enum Policy {
        ONLINE_TASK, BATCH_STEP;

        /** Runs the body in a unit of work of this policy, ended normally (committed) when it returns. */
        void run(DataSource db, Responses responses, Consumer<ExecSql> body) {
            if (this == ONLINE_TASK) {
                TaskUnitOfWork u = TaskUnitOfWork.over(db);
                try {
                    body.accept(new ExecSql(db, u, responses));
                } catch (RuntimeException | Error e) {
                    u.abandon();
                    throw e;
                }
                u.end();
            } else {
                StepUnitOfWork.run(db, u -> {
                    body.accept(new ExecSql(db, u, responses));
                    return 0;
                });
            }
        }

        void run(DataSource db, Consumer<ExecSql> body) {
            run(db, Responses.NONE, body);
        }
    }

    @AfterEach
    void no_unit_of_work_is_left_open() {
        assertThat(TransactionSynchronizationManager.getResourceMap()).as("a transaction left bound to the thread").isEmpty();
        assertThat(TransactionSynchronizationManager.isSynchronizationActive()).isFalse();
    }

    @BeforeEach
    void empty() {
        no_unit_of_work_is_left_open();
        jdbc.execute("TRUNCATE transaction_types.transaction_type_category, transaction_types.transaction_type");
        jdbc.update(INSERT, "01", "Purchase");
        jdbc.update(INSERT, "02", "Payment");
        jdbc.update("INSERT INTO transaction_types.transaction_type_category (trc_type_code, trc_type_category, trc_cat_data) VALUES (?, ?, ?)",
                "01", "0001", "Regular Sales Draft");
    }

    private String description(String type) {
        List<String> d = jdbc.queryForList("SELECT tr_description FROM transaction_types.transaction_type WHERE tr_type = ?", String.class, type);
        return d.isEmpty() ? null : d.get(0);
    }

    // ---- each SQLCODE and SQLSTATE from a real statement

    @ParameterizedTest
    @EnumSource(Policy.class)
    void a_duplicate_insert_answers_803_with_23505_and_the_unit_of_work_goes_on(Policy policy) {
        List<Sqlca> answers = new ArrayList<>();
        policy.run(db, sql -> {
            answers.add(sql.insert(TYPE, INSERT, "02", "Again"));
            answers.add(sql.insert(TYPE, INSERT, "03", "Fee"));
        });
        assertThat(answers.get(0).sqlcode()).isEqualTo(-803);
        assertThat(answers.get(0).sqlstate()).isEqualTo("23505");
        assertThat(answers.get(0).sqlerrmc()).isEqualTo("23505");      // the token rule: PostgreSQL's SQLSTATE
        assertThat(answers.get(1)).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(description("02")).isEqualTo("Payment");
        assertThat(description("03")).isEqualTo("Fee");
    }

    @ParameterizedTest
    @EnumSource(Policy.class)
    void a_delete_restricted_by_the_foreign_key_answers_532_with_23504_and_a_later_update_is_committed(Policy policy) {
        List<Sqlca> answers = new ArrayList<>();
        policy.run(db, sql -> {
            answers.add(sql.delete(TYPE, DELETE, "01"));
            answers.add(sql.update(TYPE, UPDATE, "Changed", "02"));
        });
        assertThat(answers.get(0).sqlcode()).as(answers.get(0).toString()).isEqualTo(-532);
        assertThat(answers.get(0).sqlstate()).isEqualTo("23504");      // DB2's, not PostgreSQL's 23503
        assertThat(answers.get(0).sqlerrml()).isEqualTo(5);
        assertThat(answers.get(1)).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(description("01")).isEqualTo("Purchase");
        assertThat(description("02")).isEqualTo("Changed");
    }

    @Test
    void no_row_answers_100_with_02000_for_select_into_update_delete_and_an_insert_that_selects_nothing() {
        List<Sqlca> answers = new ArrayList<>();
        String[] into = new String[] {"unchanged"};
        Policy.ONLINE_TASK.run(db, sql -> {
            answers.add(sql.selectInto(TYPE, SELECT, rs -> into[0] = rs.getString(2), "99"));
            answers.add(sql.update(TYPE, UPDATE, "Nothing", "99"));
            answers.add(sql.delete(TYPE, DELETE, "99"));
            answers.add(sql.insert(TYPE, "INSERT INTO transaction_types.transaction_type (tr_type, tr_description) "
                    + "SELECT tr_type, tr_description FROM transaction_types.transaction_type WHERE tr_type = ?", "99"));
        });
        assertThat(answers).extracting(Sqlca::sqlcode).containsExactly(100, 100, 100, 100);
        assertThat(answers).extracting(Sqlca::sqlstate).containsOnly("02000");
        assertThat(answers).extracting(Sqlca::sqlerrml).containsOnly(0);
        assertThat(into[0]).isEqualTo("unchanged");
    }

    @Test
    void select_into_gives_the_row_and_answers_0_and_811_with_21000_when_there_are_more() {
        List<Sqlca> answers = new ArrayList<>();
        String[] into = new String[] {"unchanged", "unchanged"};
        Policy.ONLINE_TASK.run(db, sql -> {
            answers.add(sql.selectInto(TYPE, SELECT, rs -> into[0] = rs.getString(2), "02"));
            answers.add(sql.selectInto(TYPE, "SELECT tr_description FROM transaction_types.transaction_type", rs -> into[1] = rs.getString(1)));
        });
        assertThat(answers.get(0)).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(into[0]).isEqualTo("Payment");
        assertThat(answers.get(1).sqlcode()).isEqualTo(-811);
        assertThat(answers.get(1).sqlstate()).isEqualTo("21000");
        assertThat(into[1]).isEqualTo("unchanged");
    }

    @Test
    void any_other_failure_answers_a_negative_code_from_the_table_and_the_unit_of_work_goes_on() {
        List<Sqlca> answers = new ArrayList<>();
        Policy.ONLINE_TASK.run(db, sql -> {
            answers.add(sql.insert(TYPE, INSERT, "04", "x".repeat(51)));    // VARCHAR(50): PostgreSQL 22001
            answers.add(sql.insert(TYPE, INSERT, "05", null));              // NOT NULL: PostgreSQL 23502
            answers.add(sql.insert(TYPE, INSERT, "06", "Ok"));
        });
        assertThat(answers.get(0).sqlcode()).isEqualTo(-404);
        assertThat(answers.get(0).sqlstate()).isEqualTo("22001");
        assertThat(answers.get(1).sqlcode()).isEqualTo(-407);
        assertThat(answers.get(1).sqlstate()).isEqualTo("23502");
        assertThat(answers.get(2)).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(description("04")).isNull();
        assertThat(description("06")).isEqualTo("Ok");
    }

    // ---- a failed statement followed by a successful one, under each policy

    @ParameterizedTest
    @EnumSource(Policy.class)
    void work_before_and_after_a_failed_statement_is_committed_and_the_failed_statement_only_is_undone(Policy policy) {
        List<Sqlca> answers = new ArrayList<>();
        policy.run(db, sql -> {
            answers.add(sql.update(TYPE, UPDATE, "Before", "02"));
            answers.add(sql.insert(TYPE, INSERT, "01", "Duplicate"));
            answers.add(sql.insert(TYPE, INSERT, "07", "After"));
        });
        assertThat(answers).extracting(Sqlca::sqlcode).containsExactly(0, -803, 0);
        assertThat(description("02")).isEqualTo("Before");
        assertThat(description("01")).isEqualTo("Purchase");
        assertThat(description("07")).isEqualTo("After");
    }

    @Test
    void a_commit_of_the_task_between_statements_keeps_working_after_a_failure() {
        TaskUnitOfWork u = TaskUnitOfWork.over(db);
        List<Sqlca> answers = new ArrayList<>();
        try {
            ExecSql sql = new ExecSql(db, u, Responses.NONE);
            answers.add(sql.delete(TYPE, DELETE, "01"));
            u.commit();                                                     // SYNCPOINT
            answers.add(sql.insert(TYPE, INSERT, "08", "Synced"));
            u.rollback();                                                   // SYNCPOINT ROLLBACK
            answers.add(sql.insert(TYPE, INSERT, "09", "Kept"));
            u.end();
        } finally {
            u.abandon();
        }
        assertThat(answers).extracting(Sqlca::sqlcode).as(answers.toString()).containsExactly(-532, 0, 0);
        assertThat(description("08")).isNull();
        assertThat(description("09")).isEqualTo("Kept");
    }

    // ---- -911: the unit of work is undone, the program goes on in a new one

    @ParameterizedTest
    @EnumSource(Policy.class)
    void a_deadlock_answers_911_with_40001_undoes_the_unit_of_work_and_leaves_a_usable_one(Policy policy) throws Exception {
        List<Sqlca> answers = new ArrayList<>();
        try (Connection other = db.getConnection()) {
            other.setAutoCommit(false);
            try (Statement s = other.createStatement()) {
                s.execute("SET deadlock_timeout = '60s'");     // the program's connection detects the deadlock (1 s)
                s.executeUpdate("UPDATE transaction_types.transaction_type SET tr_description = 'Other' WHERE tr_type = '02'");
            }
            policy.run(db, sql -> {
                answers.add(sql.insert(TYPE, INSERT, "10", "Undone by -911"));
                answers.add(sql.update(TYPE, UPDATE, "Mine", "01"));
                CompletableFuture<Void> blocked = CompletableFuture.runAsync(() -> {
                    try (Statement s = other.createStatement()) {
                        Thread.sleep(300);
                        s.executeUpdate("UPDATE transaction_types.transaction_type SET tr_description = 'Other' WHERE tr_type = '01'");
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                });
                answers.add(sql.update(TYPE, UPDATE, "Mine", "02"));    // waits for the other: deadlock
                try {
                    blocked.get(30, TimeUnit.SECONDS);                      // the other goes on once -911 undid ours
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
                answers.add(sql.insert(TYPE, INSERT, "11", "After -911"));
            });
            other.rollback();
        }
        assertThat(answers).extracting(Sqlca::sqlcode).containsExactly(0, 0, -911, 0);
        assertThat(answers.get(2).sqlstate()).isEqualTo("40001");
        assertThat(answers.get(2).sqlerrmc()).isEqualTo("00C90088");
        assertThat(description("10")).isNull();
        assertThat(description("01")).isEqualTo("Purchase");
        assertThat(description("11")).isEqualTo("After -911");
    }

    @Test
    void a_lock_timeout_answers_911_with_the_timeout_reason_and_undoes_the_unit_of_work() throws Exception {
        List<Sqlca> answers = new ArrayList<>();
        try (Connection other = db.getConnection()) {
            other.setAutoCommit(false);
            try (Statement s = other.createStatement()) {
                s.executeUpdate("UPDATE transaction_types.transaction_type SET tr_description = 'Other' WHERE tr_type = '02'");
            }
            Policy.BATCH_STEP.run(db, sql -> {
                answers.add(sql.insert(TYPE, INSERT, "12", "Undone by -911"));
                new JdbcTemplate(db).execute("SET lock_timeout = '300ms'");
                answers.add(sql.update(TYPE, UPDATE, "Mine", "02"));
                answers.add(sql.insert(TYPE, INSERT, "13", "After -911"));
            });
            other.rollback();
        }
        assertThat(answers).extracting(Sqlca::sqlcode).containsExactly(0, -911, 0);
        assertThat(answers.get(1).sqlstate()).isEqualTo("40001");
        assertThat(answers.get(1).sqlerrmc()).isEqualTo("00C9008E");
        assertThat(description("12")).isNull();
        assertThat(description("13")).isEqualTo("After -911");
    }

    // ---- cursors

    @Test
    void a_cursor_fetches_in_order_answers_100_at_the_end_and_501_502_on_wrong_use() {
        List<String> fetched = new ArrayList<>();
        List<Integer> codes = new ArrayList<>();
        Policy.ONLINE_TASK.run(db, sql -> {
            SqlCursor c = sql.declareCursor("C-TR-TYPE-FORWARD",
                    "SELECT tr_type FROM transaction_types.transaction_type WHERE tr_type >= ? ORDER BY tr_type");
            codes.add(c.fetch(rs -> fetched.add("never")).sqlcode());
            codes.add(c.open("00").sqlcode());
            codes.add(c.open("00").sqlcode());
            codes.add(c.fetch(rs -> fetched.add(rs.getString(1))).sqlcode());
            codes.add(c.fetch(rs -> fetched.add(rs.getString(1))).sqlcode());
            codes.add(c.fetch(rs -> fetched.add(rs.getString(1))).sqlcode());
            codes.add(c.close().sqlcode());
            codes.add(c.close().sqlcode());
        });
        assertThat(codes).containsExactly(-501, 0, -502, 0, 0, 100, 0, -501);
        assertThat(fetched).containsExactly("01", "02");
    }

    @Test
    void a_cursor_opened_before_a_failed_statement_stays_usable_and_is_closed_by_the_end_of_the_unit_of_work() {
        List<String> fetched = new ArrayList<>();
        List<Integer> codes = new ArrayList<>();
        TaskUnitOfWork u = TaskUnitOfWork.over(db);
        try {
            ExecSql sql = new ExecSql(db, u, Responses.NONE);
            SqlCursor c = sql.declareCursor("C-TR-TYPE-FORWARD", "SELECT tr_type FROM transaction_types.transaction_type ORDER BY tr_type");
            codes.add(c.open().sqlcode());
            codes.add(c.fetch(rs -> fetched.add(rs.getString(1))).sqlcode());
            codes.add(sql.delete(TYPE, DELETE, "01").sqlcode());            // fails: rolled back to its own savepoint
            codes.add(c.fetch(rs -> fetched.add(rs.getString(1))).sqlcode());
            u.commit();                                                     // not WITH HOLD: closed by the commit
            codes.add(c.fetch(rs -> fetched.add(rs.getString(1))).sqlcode());
            u.end();
        } finally {
            u.abandon();
        }
        assertThat(codes).containsExactly(0, 0, -532, 0, -501);
        assertThat(fetched).containsExactly("01", "02");
    }

    // ---- the test hook (decision PC1)

    @Test
    void a_forced_answer_is_announced_with_the_verb_and_the_resource_and_performed_only_when_normal() {
        List<String> announced = new ArrayList<>();
        Responses forcing = (command, resource) -> {
            announced.add(command + " " + resource);
            return switch (command) {
                case "INSERT" -> Optional.of(new Responses.Forced("-803", Map.of()));
                case "UPDATE" -> Optional.of(new Responses.Forced("0", Map.of()));
                case "DELETE" -> Optional.of(new Responses.Forced("-911", Map.of("SQLERRMC", "00C9008E")));
                default -> Optional.empty();
            };
        };
        List<Sqlca> answers = new ArrayList<>();
        Policy.ONLINE_TASK.run(db, forcing, sql -> {
            answers.add(sql.insert(TYPE, INSERT, "14", "Not performed"));
            answers.add(sql.update(TYPE, UPDATE, "Performed", "02"));
            answers.add(sql.delete(TYPE, DELETE, "02"));                     // forced -911: the update above is undone
            SqlCursor c = sql.declareCursor("C-TR-TYPE-BACKWARD", "SELECT tr_type FROM transaction_types.transaction_type");
            c.open();
        });
        assertThat(announced).containsExactly("INSERT CARDDEMO.TRANSACTION_TYPE", "UPDATE CARDDEMO.TRANSACTION_TYPE",
                "DELETE CARDDEMO.TRANSACTION_TYPE", "OPEN C-TR-TYPE-BACKWARD");
        assertThat(answers.get(0).sqlcode()).isEqualTo(-803);
        assertThat(answers.get(0).sqlstate()).isEqualTo("23505");
        assertThat(answers.get(1)).isEqualTo(Sqlca.SUCCESSFUL);
        assertThat(answers.get(2).sqlcode()).isEqualTo(-911);
        assertThat(answers.get(2).sqlstate()).isEqualTo("40001");
        assertThat(answers.get(2).sqlerrmc()).isEqualTo("00C9008E");
        assertThat(description("14")).isNull();
        assertThat(description("02")).isEqualTo("Payment");
    }

    @Test
    void a_unit_of_work_of_the_step_is_undone_by_an_abend() {
        assertThatThrownBy(() -> StepUnitOfWork.run(db, u -> {
            new ExecSql(db, u, Responses.NONE).insert(TYPE, INSERT, "15", "Abended");
            throw new IllegalStateException("abend");
        })).hasMessage("abend");
        assertThat(description("15")).isNull();
    }

    @Test
    void the_runtime_gives_the_policy_of_each_unit_of_work() {
        TaskUnitOfWork task = TaskUnitOfWork.over(db);
        task.end();
        StepUnitOfWork step = StepUnitOfWork.over(db);
        step.end();
        UnitOfWork[] both = {task, step};
        assertThat(both).extracting(w -> w.policy().name()).containsExactly("ONLINE_INTERACTION", "BATCH_STEP_RECOVERABLE");
    }
}
