package org.carddemo.sharedcore.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * A cursor the program declares ({@code EXEC SQL DECLARE name CURSOR FOR ...}), opened, fetched and closed by name, as
 * COTRTLIC does with C-TR-TYPE-FORWARD and C-TR-TYPE-BACKWARD
 * ({@code legacy/app/app-transaction-type-db2/cbl/COTRTLIC.cbl:338-368}). Each of {@link #open}, {@link #fetch} and
 * {@link #close} is a statement of {@link ExecSql}: announced to the test hook with the cursor name, atomic, answering
 * the SQLCA. FETCH answers +100 after the last row and the cursor stays open; FETCH or CLOSE of a cursor that is not
 * open answers -501, OPEN of an open cursor -502. The cursors of the legacy are not declared WITH HOLD, so DB2 closes
 * them at the end of the unit of work: here a cursor opened inside a transaction is closed when that transaction ends
 * (a commit, a rollback, the -911 of {@link ExecSql}). Inside a transaction the rows come from the server in batches
 * (a PostgreSQL portal); outside one, the driver reads them at OPEN. Either way the result is the rows as they were at
 * OPEN, which is what PostgreSQL's cursors give.
 */
public final class SqlCursor {

    /** Rows read from the server at a time, inside a transaction. */
    private static final int FETCH_SIZE = 100;

    private final ExecSql statements;
    private final String name;
    private final String sql;
    private Connection connection;
    private PreparedStatement statement;
    private ResultSet rows;

    SqlCursor(ExecSql statements, String name, String sql) {
        this.statements = statements;
        this.name = name;
        this.sql = sql;
    }

    /** The cursor name, as the source declares it; the resource under which its statements are announced. */
    public String name() {
        return name;
    }

    public boolean isOpen() {
        return rows != null;
    }

    /** OPEN, with the values of the host variables of its query, in order. */
    public Sqlca open(Object... parameters) {
        return statements.statement("OPEN", name, c -> {
            if (isOpen()) {
                return SqlCodes.CURSOR_ALREADY_OPEN;
            }
            Connection own = DataSourceUtils.getConnection(statements.database());
            PreparedStatement ps = null;
            try {
                ps = own.prepareStatement(sql);
                ps.setFetchSize(FETCH_SIZE);
                ExecSql.bind(ps, parameters);
                ResultSet rs = ps.executeQuery();
                connection = own;
                statement = ps;
                rows = rs;
            } catch (SQLException | RuntimeException e) {
                JdbcUtils.closeStatement(ps);
                DataSourceUtils.releaseConnection(own, statements.database());
                throw e;
            }
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                ResultSet opened = rows;
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (rows == opened) {
                            release();
                        }
                    }
                });
            }
            return 0;
        });
    }

    /** FETCH ... INTO: {@code into} receives the next row; +100 when there is none. */
    public Sqlca fetch(RowCallbackHandler into) {
        return statements.statement("FETCH", name, c -> {
            if (!isOpen()) {
                return SqlCodes.CURSOR_NOT_OPEN;
            }
            try {
                if (!rows.next()) {
                    return SqlCodes.NOT_FOUND;
                }
                into.processRow(rows);
                return 0;
            } catch (SQLException e) {
                release();     // a cursor whose FETCH failed cannot be used again (PostgreSQL) and DB2 closes it
                throw e;
            }
        });
    }

    /** CLOSE. */
    public Sqlca close() {
        return statements.statement("CLOSE", name, c -> {
            if (!isOpen()) {
                return SqlCodes.CURSOR_NOT_OPEN;
            }
            release();
            return 0;
        });
    }

    private void release() {
        JdbcUtils.closeResultSet(rows);
        JdbcUtils.closeStatement(statement);
        DataSourceUtils.releaseConnection(connection, statements.database());
        rows = null;
        statement = null;
        connection = null;
    }
}
