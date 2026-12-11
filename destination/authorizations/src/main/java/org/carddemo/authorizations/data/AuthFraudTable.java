package org.carddemo.authorizations.data;

import java.sql.Date;
import java.time.LocalDate;
import java.util.regex.Pattern;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.sql.Sqlca;

/**
 * The {@code EXEC SQL} statements of context authorizations on the DB2 table CARDDEMO.AUTHFRDS
 * ({@code legacy/app/app-authorization-ims-db2-mq/ddl/AUTHFRDS.ddl}), written once for PostgreSQL on the table of the
 * loader, {@code authorizations.authfrds} (migration V3), and run through the program's {@link ExecSql}: DB2's
 * statement atomicity, the SQLCA, -911 and the test hook are there. Only COPAUS2C uses the table, with two statements:
 *
 * <ul>
 *   <li>{@link #insert}: {@code INSERT INTO CARDDEMO.AUTHFRDS (...) VALUES (...)} ({@code cbl/COPAUS2C.cbl:141-198});
 *       0, or -803 when CARD_NUM and AUTH_TS exist (the primary key; the unique index XAUTHFRD is on the same
 *       columns, {@code ddl/XAUTHFRD.ddl}). The program then runs the UPDATE ({@code :199-204}).</li>
 *   <li>{@link #updateFraud}: {@code UPDATE CARDDEMO.AUTHFRDS SET AUTH_FRAUD = :AUTH-FRAUD, FRAUD_RPT_DATE = CURRENT
 *       DATE WHERE CARD_NUM = :CARD-NUM AND AUTH_TS = TIMESTAMP_FORMAT(...)} ({@code :222-229}); 0, or +100.</li>
 * </ul>
 *
 * <p><b>TIMESTAMP_FORMAT(:AUTH-TS, 'YY-MM-DD HH24.MI.SSNNNNNN')</b> (decision A6 of the pull request, from IBM's Db2
 * documentation, not verified by execution): trailing blanks of the host variable are removed (AUTH-TS is X(26), the
 * program moves 23 characters into it, {@code COPAUS2C.cbl:34-47}); YY takes the century of the current year; SS is
 * followed without separator by six digits of fraction. Here the text is turned into a timestamp literal at those
 * positions and cast to {@code timestamp} by PostgreSQL, which has no time zone in it: an impossible date or time
 * answers -181 (datetime field overflow) as PostgreSQL's 22008 maps in the shared core, and a text that does not
 * have the shape of the format answers -180 (DB2 answers -20448 for that case, which the shared core does not map;
 * no program tests either, both are negative as COPAUS2C sees them, {@code :200-215}).
 *
 * <p><b>CURRENT DATE</b> is the date of the task's clock, given by the program, so that a run is reproducible.
 * Character host variables go through {@link ColumnText} (LOW-VALUES, decision D15); a CHAR equality is DB2's, which
 * ignores trailing blanks, as {@code char(16)} does. MERCHANT_NAME is VARCHAR(22) and stored at the length the host
 * variable gives (MERCHANT-NAME-LEN, {@code COPAUS2C.cbl:139}). Nothing here commits.
 */
public final class AuthFraudTable {

    /** The table as the source names it: the resource under which the statements are announced to the test hook. */
    public static final String TABLE = "CARDDEMO.AUTHFRDS";

    private static final String T = "authorizations.authfrds";
    private static final String TS = "CAST(? AS timestamp(6))";

    static final String INSERT = "INSERT INTO " + T + " (card_num, auth_ts, auth_type, card_expiry_date, message_type,"
            + " message_source, auth_id_code, auth_resp_code, auth_resp_reason, processing_code, transaction_amt,"
            + " approved_amt, merchant_catagory_code, acqr_country_code, pos_entry_mode, merchant_id, merchant_name,"
            + " merchant_city, merchant_state, merchant_zip, transaction_id, match_status, auth_fraud, fraud_rpt_date,"
            + " acct_id, cust_id) VALUES (?, " + TS + ", ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    static final String UPDATE = "UPDATE " + T + " SET auth_fraud = ?, fraud_rpt_date = ?"
            + " WHERE card_num = CAST(? AS char(16)) AND auth_ts = " + TS;

    /** YY-MM-DD HH.MI.SS followed by six digits: the shape of 'YY-MM-DD HH24.MI.SSNNNNNN'. */
    private static final Pattern FORMAT = Pattern.compile("\\d\\d-\\d\\d-\\d\\d \\d\\d\\.\\d\\d\\.\\d{8}");

    private final ExecSql sql;

    public AuthFraudTable(ExecSql sql) {
        this.sql = sql;
    }

    /** The statements' SQLCA after the last one ({@link ExecSql#sqlca()}). */
    public Sqlca sqlca() {
        return sql.sqlca();
    }

    /** The INSERT of COPAUS2C, FRAUD_RPT_DATE being CURRENT DATE ({@code COPAUS2C.cbl:194}). */
    public Sqlca insert(DclAuthfrds h, LocalDate currentDate) {
        return sql.insert(TABLE, INSERT, col(h.cardNum()), timestampFormat(h.authTs(), currentDate), col(h.authType()),
                col(h.cardExpiryDate()), col(h.messageType()), col(h.messageSource()), col(h.authIdCode()),
                col(h.authRespCode()), col(h.authRespReason()), col(h.processingCode()), h.transactionAmt(),
                h.approvedAmt(), col(h.merchantCatagoryCode()), col(h.acqrCountryCode()), (short) h.posEntryMode(),
                col(h.merchantId()), col(h.merchantName()), col(h.merchantCity()), col(h.merchantState()),
                col(h.merchantZip()), col(h.transactionId()), col(h.matchStatus()), col(h.authFraud()),
                Date.valueOf(currentDate), h.acctId(), h.custId());
    }

    /** The UPDATE of COPAUS2C's FRAUD-UPDATE ({@code COPAUS2C.cbl:222-229}): the host variables AUTH-FRAUD, CARD-NUM, AUTH-TS. */
    public Sqlca updateFraud(String authFraud, String cardNum, String authTs, LocalDate currentDate) {
        return sql.update(TABLE, UPDATE, col(authFraud), Date.valueOf(currentDate), col(cardNum), timestampFormat(authTs, currentDate));
    }

    /**
     * The text PostgreSQL casts to {@code timestamp(6)} for {@code TIMESTAMP_FORMAT(text, 'YY-MM-DD HH24.MI.SSNNNNNN')}:
     * {@code 22-06-09 12.34.56000123} becomes {@code 2022-06-09 12:34:56.000123} in 2022. A text of another shape is
     * given as it is, marked so that the cast fails (22007, -180) rather than read it some other way.
     */
    static String timestampFormat(String authTs, LocalDate currentDate) {
        String s = authTs.stripTrailing();
        if (!FORMAT.matcher(s).matches()) {
            return "not YY-MM-DD HH24.MI.SSNNNNNN: " + s;
        }
        String century = String.format("%04d", currentDate.getYear()).substring(0, 2);
        return century + s.substring(0, 8) + " " + s.substring(9, 11) + ":" + s.substring(12, 14) + ":" + s.substring(15, 17)
                + "." + s.substring(17, 23);
    }

    private static String col(String value) {
        return ColumnText.toColumn(value);
    }
}
