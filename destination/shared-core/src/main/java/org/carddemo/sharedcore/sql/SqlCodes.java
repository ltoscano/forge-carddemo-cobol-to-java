package org.carddemo.sharedcore.sql;

import java.util.Map;
import java.util.Optional;

/**
 * The SQLCODEs of DB2 for z/OS this destination answers, in one table: which PostgreSQL SQLSTATE gives which SQLCODE,
 * and which SQLSTATE DB2 sets with each SQLCODE. The programs test 0, +100, -532, -803, -911 and {@code < 0}
 * ({@code legacy/app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1487-1567, 1635-1638},
 * {@code COTRTLIC.cbl:1855-1880, 1908-1914}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-203}),
 * and the scenarios of those programs force a few more ({@code tests/scenarios/COTRTLIC}, {@code COTRTUPC},
 * {@code COPAUS2C}: -180, -204, -501, -551, -805, -904), whose SQLSTATE is in {@link #SQLSTATE_OF}.
 *
 * <p>Source of every value: IBM, Db2 13 for z/OS, "SQL codes" ({@code https://www.ibm.com/docs/en/db2-for-zos/13.0.0?topic=codes-<n>},
 * for example {@code topic=codes-911}). Not verified by execution: there is no DB2 here.
 */
public final class SqlCodes {

    private SqlCodes() {
    }

    /** +100: "ROW NOT FOUND FOR FETCH, UPDATE OR DELETE, OR THE RESULT OF A QUERY IS AN EMPTY TABLE"; SQLSTATE 02000. */
    public static final int NOT_FOUND = 100;
    /** -803: a duplicate value of a unique index; SQLSTATE 23505. */
    public static final int DUPLICATE_KEY = -803;
    /** -530: an INSERT or UPDATE of a foreign key with no parent; SQLSTATE 23503. */
    public static final int FOREIGN_KEY_NO_PARENT = -530;
    /** -532: "THE RELATIONSHIP constraint-name RESTRICTS THE DELETION OF ROW WITH RID X rid-number"; SQLSTATE 23504. */
    public static final int DELETE_RESTRICTED = -532;
    /** -811: SELECT INTO whose result has more than one row; SQLSTATE 21000. */
    public static final int MORE_THAN_ONE_ROW = -811;
    /**
     * -911: "THE CURRENT UNIT OF WORK HAS BEEN ROLLED BACK DUE TO DEADLOCK OR TIMEOUT"; system action "The application
     * is rolled back to the previous COMMIT"; SQLSTATE 40001 ({@code topic=codes-911}).
     */
    public static final int DEADLOCK_OR_TIMEOUT = -911;
    /** -501: FETCH or CLOSE of a cursor that is not open; SQLSTATE 24501. */
    public static final int CURSOR_NOT_OPEN = -501;
    /** -502: OPEN of a cursor that is already open; SQLSTATE 24502. */
    public static final int CURSOR_ALREADY_OPEN = -502;
    /**
     * -901: "UNSUCCESSFUL EXECUTION CAUSED BY A SYSTEM ERROR THAT DOES NOT PRECLUDE THE SUCCESSFUL EXECUTION OF
     * SUBSEQUENT SQL STATEMENTS"; SQLSTATE 58004. The answer to a PostgreSQL failure with no row in {@link #FROM_POSTGRESQL}.
     */
    public static final int OTHER_FAILURE = -901;

    /**
     * DB2's SQLSTATE for each SQLCODE answered or forced here. A positive SQLCODE that is not listed is a warning
     * ({@value #WARNING}); a negative one that is not listed has the SQLSTATE of -901.
     */
    static final Map<Integer, String> SQLSTATE_OF = Map.ofEntries(
            Map.entry(0, "00000"),
            Map.entry(NOT_FOUND, "02000"),
            Map.entry(-104, "42601"),     // illegal symbol (syntax)
            Map.entry(-180, "22007"),     // the string representation of a datetime value has invalid syntax
            Map.entry(-181, "22007"),     // not a valid datetime value
            Map.entry(-204, "42704"),     // undefined name
            Map.entry(-206, "42703"),     // column not valid in the context
            Map.entry(-302, "22001"),     // value of an input variable too large for the target column
            Map.entry(-404, "22001"),     // value too long for the column
            Map.entry(-406, "22003"),     // numeric value out of the range of the target column
            Map.entry(-407, "23502"),     // null assigned to a NOT NULL column
            Map.entry(CURSOR_NOT_OPEN, "24501"),
            Map.entry(CURSOR_ALREADY_OPEN, "24502"),
            Map.entry(FOREIGN_KEY_NO_PARENT, "23503"),
            Map.entry(-531, "23504"),     // parent key update restricted
            Map.entry(DELETE_RESTRICTED, "23504"),
            Map.entry(-551, "42501"),     // not authorized
            Map.entry(DUPLICATE_KEY, "23505"),
            Map.entry(-805, "51002"),     // DBRM or package not found in the plan
            Map.entry(MORE_THAN_ONE_ROW, "21000"),
            Map.entry(OTHER_FAILURE, "58004"),
            Map.entry(-904, "57011"),     // resource unavailable
            Map.entry(DEADLOCK_OR_TIMEOUT, "40001"),
            Map.entry(-913, "57033"));    // deadlock or timeout, statement only (not answered here: see ExecSql)

    /** SQLSTATE class 01 with no subclass: a warning. */
    static final String WARNING = "01000";

    /**
     * PostgreSQL's SQLSTATE (appendix A of its documentation) to DB2's SQLCODE. A parent row whose deletion a foreign
     * key refuses is 23001 (restrict_violation) when the key is {@code ON DELETE RESTRICT}, as the one of
     * {@code transaction_types.transaction_type_category} (V3; seen by execution in {@code ExecSqlIT}), and 23503
     * (foreign_key_violation) when it is NO ACTION: on DELETE both are DB2's -532; 23001 on an UPDATE of the parent key
     * is -531; 23503 otherwise is the child row that has no parent (-530).
     */
    static final Map<String, Integer> FROM_POSTGRESQL = Map.ofEntries(
            Map.entry("23505", DUPLICATE_KEY),            // unique_violation
            Map.entry("23503", FOREIGN_KEY_NO_PARENT),    // foreign_key_violation (DELETE: -532, see codeOf)
            Map.entry("23001", -531),                     // restrict_violation (DELETE: -532, see codeOf)
            Map.entry("23502", -407),                     // not_null_violation
            Map.entry("22001", -404),                     // string_data_right_truncation
            Map.entry("22003", -406),                     // numeric_value_out_of_range
            Map.entry("22007", -180),                     // invalid_datetime_format
            Map.entry("22008", -181),                     // datetime_field_overflow
            Map.entry("40P01", DEADLOCK_OR_TIMEOUT),      // deadlock_detected
            Map.entry("55P03", DEADLOCK_OR_TIMEOUT),      // lock_not_available (lock_timeout)
            Map.entry("40001", DEADLOCK_OR_TIMEOUT),      // serialization_failure
            Map.entry("42P01", -204),                     // undefined_table
            Map.entry("42703", -206),                     // undefined_column
            Map.entry("42601", -104),                     // syntax_error
            Map.entry("42501", -551));                    // insufficient_privilege

    /** The SQLCODE of a PostgreSQL failure of a statement with this verb (SELECT, INSERT, UPDATE, DELETE, FETCH, OPEN). */
    public static int codeOf(String postgresSqlState, String verb) {
        if (("23503".equals(postgresSqlState) || "23001".equals(postgresSqlState)) && "DELETE".equals(verb)) {
            return DELETE_RESTRICTED;
        }
        return Optional.ofNullable(postgresSqlState).map(FROM_POSTGRESQL::get).orElse(OTHER_FAILURE);
    }

    /** DB2's SQLSTATE for an SQLCODE. */
    public static String sqlstateOf(int sqlcode) {
        String s = SQLSTATE_OF.get(sqlcode);
        if (s != null) {
            return s;
        }
        return sqlcode > 0 ? WARNING : SQLSTATE_OF.get(OTHER_FAILURE);
    }
}
