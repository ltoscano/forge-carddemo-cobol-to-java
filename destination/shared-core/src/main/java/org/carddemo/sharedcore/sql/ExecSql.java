package org.carddemo.sharedcore.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.uow.UnitOfWork;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.SqlTypeValue;
import org.springframework.jdbc.core.StatementCreatorUtils;
import org.springframework.jdbc.datasource.DataSourceUtils;

/**
 * The {@code EXEC SQL} statements of one program on the legacy DB2 tables: SELECT INTO, INSERT, UPDATE, DELETE, and
 * the cursors it declares ({@link #declareCursor}), each answering the {@link Sqlca} DB2 would. One instance per
 * program run (a task, a job step), as the program has one SQLCA; {@link #sqlca()} is the SQLCA after the last
 * statement.
 *
 * <p><b>Statement atomicity, as in DB2.</b> DB2 undoes only the statement that failed; the unit of work goes on and
 * the program reads SQLCODE (COBTUPDT goes on to the next card, {@code COBTUPDT.cbl:149-160, 176-191, 230-233};
 * COPAUS2C follows a -803 INSERT with an UPDATE, {@code COPAUS2C.cbl:199-237}). PostgreSQL refuses every statement of
 * a transaction after one fails. So, inside a transaction, every statement runs after a savepoint: released when the
 * statement succeeds, rolled back to when it fails, which leaves the unit of work as it was before the statement.
 * Rolling back to a savepoint closes a cursor opened after it; a cursor opened by an earlier, successful statement
 * was opened before that savepoint and stays usable. Outside a transaction (autocommit) a failed statement has no
 * effect of its own and nothing else to protect.
 *
 * <p><b>-911.</b> DB2 answers -911 when the unit of work was the victim of a deadlock or timed out, and "The
 * application is rolled back to the previous COMMIT" (IBM, Db2 13 for z/OS, SQL codes, -911,
 * {@code https://www.ibm.com/docs/en/db2-for-zos/13.0.0?topic=codes-911}); -913, the variant where "The statement
 * cannot be processed" and the application is left to "commit or roll back to the previous COMMIT" (SQLSTATE 57033,
 * {@code topic=codes-913}), is not answered here: the programs test -911 ({@code COTRTUPC.cbl:1561},
 * {@code COTRTLIC.cbl:1870}) and none tests -913. Here, when PostgreSQL reports a deadlock (40P01), a lock timeout (55P03) or a
 * serialization failure (40001), the statement is undone, then the work since the last commit is undone through
 * {@link UnitOfWork#rollback()} of the policy in force (which opens a new unit of work, so the program goes on), and
 * the program receives -911. Cursors are closed by it, as DB2 closes them at a rollback. A test that forces -911 gets
 * the same rollback. Under a policy whose rollback undoes nothing ({@code BATCH_STEP_FILES}) only the statement fails.
 *
 * <p><b>The test hook</b> (decision PC1): every statement is announced to {@link Responses} as (verb, resource) before
 * it takes effect: SELECT, INSERT, UPDATE, DELETE with the table as the source names it ({@code CARDDEMO.TRANSACTION_TYPE}),
 * OPEN, FETCH, CLOSE with the cursor name ({@code C-TR-TYPE-FORWARD}); the program does not announce them again. A
 * forced SQLCODE of 0 or a positive warning other than +100 is performed; +100 and negative codes are not performed.
 * The SQLCA is the forced code, with {@code detail.SQLSTATE} or DB2's SQLSTATE for that code, and
 * {@code detail.SQLERRMC} or no tokens. {@link #forced()} gives the program the rest of the detail.
 *
 * <p><b>SQLERRM.</b> DB2 puts message tokens there, separated by X'FF', not a sentence: for -532 the constraint name and
 * the RID, for -803 the index space and the RID, for -911 the reason code, the resource type and name. A RID or an
 * index space does not exist here. The rule: SQLERRMC holds one token, never longer than 70 characters (SQLERRML is its
 * length): for -911 DB2's reason code, {@code 00C90088} for a deadlock and {@code 00C9008E} for a timeout; for any
 * other failure answered by PostgreSQL, PostgreSQL's SQLSTATE (five characters, so that whoever reads the message can
 * find the cause); empty (SQLERRML 0, "not pertinent") for 0, +100, and the cursor states -501 and -502, which this
 * class answers itself. Decision SQ2 of the pull request of issue #102.
 */
public final class ExecSql {

    /** What a statement does on the database: returns its SQLCODE when it does not fail (0, +100, -811, -501, -502). */
    @FunctionalInterface
    interface Work {
        int perform(Connection connection) throws SQLException;
    }

    private final DataSource database;
    private final UnitOfWork unitOfWork;
    private final Responses responses;
    private Sqlca sqlca = Sqlca.SUCCESSFUL;
    private Optional<Forced> forced = Optional.empty();

    /**
     * @param database   the database of the legacy SQL tables ({@link Task#database()}, {@link JobStep#database()})
     * @param unitOfWork the unit of work the program runs in: the task's, or a step's
     *                   ({@link org.carddemo.sharedcore.uow.StepUnitOfWork})
     * @param responses  the test hook of the task or step
     */
    public ExecSql(DataSource database, UnitOfWork unitOfWork, Responses responses) {
        this.database = database;
        this.unitOfWork = unitOfWork;
        this.responses = responses;
    }

    /** The statements of an online task, in the unit of work of the task (S13). */
    public static ExecSql of(Task task) {
        return new ExecSql(task.database(), task.unitOfWork(), task.responses());
    }

    /** The statements of a batch step, in the unit of work the step runs in (F9). */
    public static ExecSql of(JobStep step, UnitOfWork unitOfWork) {
        return new ExecSql(step.database(), unitOfWork, step.responses());
    }

    /** The SQLCA after the last statement. */
    public Sqlca sqlca() {
        return sqlca;
    }

    /** The answer a test forced on the last statement, if any (its detail: host variables and the like). */
    public Optional<Forced> forced() {
        return forced;
    }

    /**
     * SELECT ... INTO: {@code into} receives the row (the host variables) only when there is exactly one; +100 when
     * there is none, -811 when there are more (the host variables are then left as they were).
     *
     * @param table the table as the source names it, for the test hook
     */
    public Sqlca selectInto(String table, String sql, RowCallbackHandler into, Object... parameters) {
        return statement("SELECT", table, c -> {
            try (PreparedStatement ps = c.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
                bind(ps, parameters);
                ps.setMaxRows(2);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return SqlCodes.NOT_FOUND;
                    }
                    if (rs.next()) {
                        return SqlCodes.MORE_THAN_ONE_ROW;
                    }
                    rs.first();
                    into.processRow(rs);
                    return 0;
                }
            }
        });
    }

    /** INSERT; +100 when it inserts no row (an INSERT with a fullselect that selects none). */
    public Sqlca insert(String table, String sql, Object... parameters) {
        return change("INSERT", table, sql, parameters);
    }

    /** A searched UPDATE; +100 when no row met its condition. */
    public Sqlca update(String table, String sql, Object... parameters) {
        return change("UPDATE", table, sql, parameters);
    }

    /** A searched DELETE; +100 when no row met its condition; -532 when a foreign key restricts it. */
    public Sqlca delete(String table, String sql, Object... parameters) {
        return change("DELETE", table, sql, parameters);
    }

    /** DECLARE name CURSOR FOR sql: nothing runs until {@link SqlCursor#open}. */
    public SqlCursor declareCursor(String name, String sql) {
        return new SqlCursor(this, name, sql);
    }

    private Sqlca change(String verb, String table, String sql, Object[] parameters) {
        return statement(verb, table, c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, parameters);
                return ps.executeUpdate() == 0 ? SqlCodes.NOT_FOUND : 0;
            }
        });
    }

    static void bind(PreparedStatement ps, Object[] parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            StatementCreatorUtils.setParameterValue(ps, i + 1, SqlTypeValue.TYPE_UNKNOWN, parameters[i]);
        }
    }

    DataSource database() {
        return database;
    }

    /** One statement through the test hook, with DB2's statement atomicity and the rule of -911. */
    Sqlca statement(String verb, String resource, Work work) {
        forced = responses.at(verb, resource);
        if (forced.isPresent()) {
            Forced f = forced.get();
            String r = f.response().strip();
            int code = Integer.parseInt(r.startsWith("+") ? r.substring(1) : r);
            if (code >= 0 && code != SqlCodes.NOT_FOUND) {
                run(verb, work);
            } else if (code == SqlCodes.DEADLOCK_OR_TIMEOUT) {
                undoUnitOfWork();
            }
            String state = f.detail().get("SQLSTATE");
            sqlca = new Sqlca(code, state != null ? state : SqlCodes.sqlstateOf(code), f.detail().get("SQLERRMC"));
            return sqlca;
        }
        sqlca = run(verb, work);
        if (sqlca.sqlcode() == SqlCodes.DEADLOCK_OR_TIMEOUT) {
            undoUnitOfWork();
        }
        return sqlca;
    }

    private Sqlca run(String verb, Work work) {
        Connection c = DataSourceUtils.getConnection(database);
        Savepoint savepoint = null;
        try {
            if (!c.getAutoCommit()) {
                savepoint = c.setSavepoint();
            }
            int code = work.perform(c);
            if (savepoint != null) {
                c.releaseSavepoint(savepoint);
            }
            return new Sqlca(code, SqlCodes.sqlstateOf(code), "");
        } catch (SQLException e) {
            if (savepoint != null) {
                try {
                    c.rollback(savepoint);
                } catch (SQLException again) {
                    e.addSuppressed(again);
                    throw new IllegalStateException("the unit of work could not be restored after a failed " + verb, e);
                }
            }
            int code = SqlCodes.codeOf(e.getSQLState(), verb);
            return new Sqlca(code, SqlCodes.sqlstateOf(code), tokenOf(code, e.getSQLState()));
        } finally {
            DataSourceUtils.releaseConnection(c, database);
        }
    }

    /** SQLERRMC under the rule of the class documentation. */
    static String tokenOf(int code, String postgresSqlState) {
        if (code == SqlCodes.DEADLOCK_OR_TIMEOUT) {
            return "55P03".equals(postgresSqlState) ? "00C9008E" : "00C90088";
        }
        return postgresSqlState == null ? "" : postgresSqlState;
    }

    /** -911: the work since the last commit is undone, as the policy in force undoes it; a new unit of work is open. */
    private void undoUnitOfWork() {
        if (unitOfWork.policy().rollbackUndoesSinceLastCommit()) {
            unitOfWork.rollback();
        }
    }
}
