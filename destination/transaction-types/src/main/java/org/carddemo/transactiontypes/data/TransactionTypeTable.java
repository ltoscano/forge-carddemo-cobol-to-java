package org.carddemo.transactiontypes.data;

import java.util.function.LongConsumer;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.table.EbcdicOrder;
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.sql.SqlCursor;
import org.carddemo.sharedcore.sql.Sqlca;

/**
 * The {@code EXEC SQL} statements of the three programs of this context on the DB2 table
 * {@code CARDDEMO.TRANSACTION_TYPE} ({@code legacy/app/app-transaction-type-db2/ddl/TRNTYPE.ddl}), written once for
 * PostgreSQL on the table of the loader, {@code transaction_types.transaction_type}
 * ({@code destination/loader/src/main/resources/db/migration/V3__legacy_sql_tables.sql}), and run through the
 * {@link ExecSql} of the program run: DB2's statement atomicity, the SQLCA, the rule of -911 and the test hook are
 * there (decisions SQ1-SQ9). Every method answers the {@link Sqlca} the program reads after its statement.
 *
 * <table>
 *   <caption>Statements of the legacy and the methods that run them</caption>
 *   <tr><th>Statement</th><th>Source</th><th>Method</th></tr>
 *   <tr><td>INSERT</td><td>{@code COBTUPDT.cbl:137-148}, {@code COTRTUPC.cbl:1597-1602}</td><td>{@link #insert}</td></tr>
 *   <tr><td>UPDATE</td><td>{@code COBTUPDT.cbl:171-175}, {@code COTRTUPC.cbl:1544-1548}, {@code COTRTLIC.cbl:1846-1850}</td><td>{@link #update}</td></tr>
 *   <tr><td>DELETE</td><td>{@code COBTUPDT.cbl:201-204}, {@code COTRTUPC.cbl:1627-1630}, {@code COTRTLIC.cbl:1900-1903}</td><td>{@link #delete}</td></tr>
 *   <tr><td>SELECT INTO</td><td>{@code COTRTUPC.cbl:1475-1482}</td><td>{@link #selectInto}</td></tr>
 *   <tr><td>SELECT COUNT(1) INTO</td><td>{@code COTRTLIC.cbl:1803-1815}</td><td>{@link #count}</td></tr>
 *   <tr><td>DECLARE C-TR-TYPE-FORWARD, OPEN, FETCH, CLOSE</td><td>{@code COTRTLIC.cbl:338-352, 1626-1665, 1943-1973}</td><td>{@link #forwardCursor}</td></tr>
 *   <tr><td>DECLARE C-TR-TYPE-BACKWARD, OPEN, FETCH, CLOSE</td><td>{@code COTRTLIC.cbl:354-368, 1753-1757, 1998-2029}</td><td>{@link #backwardCursor}</td></tr>
 * </table>
 *
 * <p><b>How DB2's semantics are kept on PostgreSQL</b> (decisions TT1-TT5 of the pull request of issue #11):
 * <ul>
 *   <li>Every character host variable is passed as {@link ColumnText} stores it (U+0000, LOW-VALUES, as U+2400: a
 *       PostgreSQL text cannot hold U+0000, decision D15), and every column read back through it. COTRTLIC starts its
 *       cursors at WS-CA-FIRST-TR-CODE, which is LOW-VALUES on a first screen.</li>
 *   <li>DB2 on z/OS compares TR_TYPE (CHAR) in EBCDIC: the cursors' {@code >=} and {@code <} and their ORDER BY use
 *       {@link EbcdicOrder} (decision S3; the {@code COLLATE "C"} of the column is ASCII order, digits before letters,
 *       where EBCDIC puts letters first).</li>
 *   <li>An equality of a CHAR column or host variable is DB2's: the shorter value padded with blanks. TR_TYPE and the
 *       flags are compared as {@code char(n)}, whose equality ignores trailing blanks as that padding does.</li>
 *   <li>{@code LIKE TRIM(:WS-TYPE-DESC-FILTER)} has {@code ESCAPE ''}: DB2 has no escape character unless the statement
 *       names one, PostgreSQL takes the backslash by default. TRIM removes blanks at both ends in both.</li>
 *   <li>TR_DESCRIPTION is VARCHAR(50): it is stored with the length the host variable gives it, trailing blanks
 *       included (COBTUPDT passes the X(50) INPUT-REC-DESC, {@code COBTUPDT.cbl:146}; COTRTUPC and COTRTLIC the
 *       varying-length DCL-TR-DESCRIPTION, {@link DclTransactionType#trDescription()}).</li>
 * </ul>
 * One instance per program run, on the program's {@link ExecSql}: the program makes {@code ExecSql.of(task)} (or
 * {@code ExecSql.of(step, uow)} in a {@code StepUnitOfWork}) and {@code new TransactionTypeTable(sql)}. Nothing here
 * commits.
 */
public final class TransactionTypeTable {

    /** The table as the source names it: the resource under which the statements are announced to the test hook. */
    public static final String TABLE = "CARDDEMO.TRANSACTION_TYPE";
    /** The forward cursor of COTRTLIC ({@code COTRTLIC.cbl:339}). */
    public static final String FORWARD_CURSOR = "C-TR-TYPE-FORWARD";
    /** The backward cursor of COTRTLIC ({@code COTRTLIC.cbl:355}). */
    public static final String BACKWARD_CURSOR = "C-TR-TYPE-BACKWARD";

    private static final String T = "transaction_types.transaction_type";
    private static final String TYPE_IS = "tr_type = CAST(? AS char(2))";
    private static final String TYPE_ORDER = EbcdicOrder.of("tr_type", DclTransactionType.TR_TYPE_LENGTH);
    private static final String START_KEY = EbcdicOrder.of("?", DclTransactionType.TR_TYPE_LENGTH);

    /**
     * The filters common to the cursors and the count ({@code COTRTLIC.cbl:344-350, 360-366, 1807-1814}), with their
     * host variables in this order: WS-EDIT-TYPE-FLAG, WS-TYPE-CD-FILTER, WS-EDIT-TYPE-FLAG, WS-EDIT-DESC-FLAG,
     * WS-TYPE-DESC-FILTER, WS-EDIT-DESC-FLAG.
     */
    private static final String FILTERS =
            "((CAST(? AS char(1)) = '1' AND " + TYPE_IS + ") OR (CAST(? AS char(1)) <> '1'))"
            + " AND ((CAST(? AS char(1)) = '1' AND tr_description LIKE trim(CAST(? AS varchar)) ESCAPE '')"
            + " OR (CAST(? AS char(1)) <> '1'))";

    static final String SELECT_INTO = "SELECT tr_type, tr_description FROM " + T + " WHERE " + TYPE_IS;
    static final String INSERT = "INSERT INTO " + T + " (tr_type, tr_description) VALUES (?, ?)";
    static final String UPDATE = "UPDATE " + T + " SET tr_description = ? WHERE " + TYPE_IS;
    static final String DELETE = "DELETE FROM " + T + " WHERE " + TYPE_IS;
    static final String COUNT = "SELECT COUNT(1) FROM " + T + " WHERE " + FILTERS;
    static final String FORWARD = "SELECT tr_type, tr_description FROM " + T
            + " WHERE " + TYPE_ORDER + " >= " + START_KEY + " AND " + FILTERS + " ORDER BY " + TYPE_ORDER;
    static final String BACKWARD = "SELECT tr_type, tr_description FROM " + T
            + " WHERE " + TYPE_ORDER + " < " + START_KEY + " AND " + FILTERS + " ORDER BY " + TYPE_ORDER + " DESC";

    private final ExecSql sql;

    public TransactionTypeTable(ExecSql sql) {
        this.sql = sql;
    }

    /** The statements' SQLCA after the last one ({@link ExecSql#sqlca()}). */
    public Sqlca sqlca() {
        return sql.sqlca();
    }

    /**
     * {@code SELECT TR_TYPE, TR_DESCRIPTION INTO :DCL-TR-TYPE, :DCL-TR-DESCRIPTION WHERE TR_TYPE = :DCL-TR-TYPE}
     * ({@code COTRTUPC.cbl:1475-1482}): 0 and the row in {@code hostVariables}; +100 with the host variables
     * unchanged.
     */
    public Sqlca selectInto(DclTransactionType hostVariables) {
        return sql.selectInto(TABLE, SELECT_INTO,
                rs -> hostVariables.receive(column(rs.getString(1)), column(rs.getString(2))),
                param(hostVariables.trType()));
    }

    /** {@code INSERT (TR_TYPE, TR_DESCRIPTION) VALUES (:type, :description)}: 0, or -803 when the type exists. */
    public Sqlca insert(String trType, String trDescription) {
        return sql.insert(TABLE, INSERT, param(trType), param(trDescription));
    }

    /** {@code UPDATE ... SET TR_DESCRIPTION = :description WHERE TR_TYPE = :type}: 0, or +100 when there is no such row. */
    public Sqlca update(String trType, String trDescription) {
        return sql.update(TABLE, UPDATE, param(trDescription), param(trType));
    }

    /**
     * {@code DELETE ... WHERE TR_TYPE = :type}: 0; +100 when there is no such row; -532 when rows of
     * TRANSACTION_TYPE_CATEGORY refer to it (its {@code ON DELETE RESTRICT} key, decision D14).
     */
    public Sqlca delete(String trType) {
        return sql.delete(TABLE, DELETE, param(trType));
    }

    /**
     * {@code SELECT COUNT(1) INTO :WS-RECORDS-COUNT} with the filters of COTRTLIC ({@code COTRTLIC.cbl:1803-1815}):
     * {@code into} receives the count; storing it in WS-RECORDS-COUNT (S9(4) COMP-3) is the program's.
     */
    public Sqlca count(Filters filters, LongConsumer into) {
        return sql.selectInto(TABLE, COUNT, rs -> into.accept(rs.getLong(1)), filters.parameters());
    }

    /** {@code DECLARE C-TR-TYPE-FORWARD CURSOR}: the types from the start key up, in EBCDIC order. */
    public TypeCursor forwardCursor() {
        return new TypeCursor(sql.declareCursor(FORWARD_CURSOR, FORWARD));
    }

    /** {@code DECLARE C-TR-TYPE-BACKWARD CURSOR}: the types below the start key, in descending EBCDIC order. */
    public TypeCursor backwardCursor() {
        return new TypeCursor(sql.declareCursor(BACKWARD_CURSOR, BACKWARD));
    }

    /**
     * The host variables of COTRTLIC's filters ({@code COTRTLIC.cbl:103, 107, 276-278}), as the program holds them:
     * WS-EDIT-TYPE-FLAG X(1), WS-TYPE-CD-FILTER X(2), WS-EDIT-DESC-FLAG X(1), WS-TYPE-DESC-FILTER X(52).
     */
    public record Filters(String editTypeFlag, String typeCdFilter, String editDescFlag, String typeDescFilter) {

        Object[] parameters() {
            return new Object[] {param(editTypeFlag), param(typeCdFilter), param(editTypeFlag),
                param(editDescFlag), param(typeDescFilter), param(editDescFlag)};
        }
    }

    /** One of COTRTLIC's two cursors: OPEN with the start key and the filters, FETCH into the host structure, CLOSE. */
    public static final class TypeCursor {

        private final SqlCursor cursor;

        private TypeCursor(SqlCursor cursor) {
            this.cursor = cursor;
        }

        /** The cursor name, as the source declares it. */
        public String name() {
            return cursor.name();
        }

        public boolean isOpen() {
            return cursor.isOpen();
        }

        /** OPEN, with WS-START-KEY X(2) and the filters: 0; -502 when it is open already. */
        public Sqlca open(String startKey, Filters filters) {
            Object[] f = filters.parameters();
            Object[] all = new Object[f.length + 1];
            all[0] = param(startKey);
            System.arraycopy(f, 0, all, 1, f.length);
            return cursor.open(all);
        }

        /** {@code FETCH ... INTO :DCL-TR-TYPE, :DCL-TR-DESCRIPTION}: 0 and the row; +100 after the last; -501 when not open. */
        public Sqlca fetch(DclTransactionType into) {
            return cursor.fetch(rs -> into.receive(column(rs.getString(1)), column(rs.getString(2))));
        }

        /** CLOSE: 0; -501 when not open. */
        public Sqlca close() {
            return cursor.close();
        }
    }

    private static String param(String hostVariable) {
        return ColumnText.toColumn(hostVariable);
    }

    private static String column(String value) {
        return ColumnText.fromColumn(value);
    }
}
