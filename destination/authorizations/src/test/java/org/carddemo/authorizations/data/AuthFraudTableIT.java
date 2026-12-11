package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.sql.Sqlca;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CARDDEMO.AUTHFRDS on the real database (migration V3, {@code ddl/AUTHFRDS.ddl}), through the two statements of
 * COPAUS2C ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:141-229}) in the unit of work of a task,
 * as COPAUS2C runs them. The host variables are those COPAUS2C moves from the first child of the sample unload
 * (PAUT9CTS X'76699C998747444C': PA-AUTH-ORIG-DATE 231027, PA-AUTH-TIME-9C 998747444, so AUTH-TS
 * "23-10-27 00.12.52555000" by {@code COPAUS2C.cbl:104-110}). DB2 does not run here: values that come from its
 * documentation say {@code not_verified_by_execution}.
 */
class AuthFraudTableIT {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
    static final String AUTH_TS = "23-10-27 00.12.52555000   ";

    @BeforeEach
    void empty() {
        ProductDatabase.jdbc().execute("TRUNCATE authorizations.authfrds");
    }

    static DclAuthfrds row(String authTs, String fraud) {
        return new DclAuthfrds("9680294154603697", authTs, "    ", "    ", "      ", "      ", "      ", "00", "0000",
                "000000", new BigDecimal("1.24"), new BigDecimal("1.24"), "5442", "USA", 1, "000000000000000", 22,
                "Amazon.com            ", "Wilmington   ", "DE", "19801    ", "960b9b5480d045a", "P", fraud,
                new BigDecimal("1"), new BigDecimal("1"));
    }

    /** Runs the statements in one task's unit of work, committed at the end, as COPAUS2C's task is. */
    static Sqlca[] inTask(java.util.function.Function<AuthFraudTable, Sqlca[]> body) {
        TaskUnitOfWork uow = TaskUnitOfWork.over(ProductDatabase.dataSource());
        Sqlca[] out;
        try {
            out = body.apply(new AuthFraudTable(new ExecSql(ProductDatabase.dataSource(), uow, Responses.NONE)));
        } catch (RuntimeException e) {
            uow.abandon();
            throw e;
        }
        uow.end();
        return out;
    }

    static Map<String, Object> stored() {
        return ProductDatabase.jdbc().queryForMap("SELECT * FROM authorizations.authfrds");
    }

    /**
     * The INSERT (COPAUS2C.cbl:141-198): every column as moved, AUTH_TS from TIMESTAMP_FORMAT in the century of the
     * current year, FRAUD_RPT_DATE the current date, MERCHANT_NAME at MERCHANT-NAME-LEN (22, trailing blanks kept).
     */
    @Test
    void insert_stores_the_host_variables() {
        Sqlca[] s = inTask(t -> new Sqlca[] {t.insert(row(AUTH_TS, "F"), TODAY)});
        assertThat(s[0].sqlcode()).isZero();
        Map<String, Object> r = stored();
        assertThat(r.get("card_num")).isEqualTo("9680294154603697");
        assertThat(r.get("auth_ts")).isEqualTo(Timestamp.valueOf(LocalDateTime.of(2023, 10, 27, 0, 12, 52, 555_000_000)));
        assertThat(r.get("auth_resp_code")).isEqualTo("00");
        assertThat(r.get("transaction_amt")).isEqualTo(new BigDecimal("1.24"));
        assertThat(r.get("pos_entry_mode")).isEqualTo(1);
        assertThat(r.get("merchant_name")).isEqualTo("Amazon.com            ");
        assertThat(r.get("auth_fraud")).isEqualTo("F");
        assertThat(r.get("fraud_rpt_date")).isEqualTo(java.sql.Date.valueOf(TODAY));
        assertThat(r.get("acct_id")).isEqualTo(new BigDecimal("1"));
        assertThat(r.get("cust_id")).isEqualTo(new BigDecimal("1"));
    }

    /**
     * The same CARD_NUM and AUTH_TS again is -803 (primary key, XAUTHFRD), and COPAUS2C then runs the UPDATE in the same
     * unit of work (COPAUS2C.cbl:199-204): 0, AUTH_FRAUD and FRAUD_RPT_DATE changed, committed with the task.
     */
    @Test
    void a_duplicate_insert_is_803_and_the_update_follows_in_the_same_unit_of_work() {
        inTask(t -> new Sqlca[] {t.insert(row(AUTH_TS, "F"), TODAY.minusDays(3))});
        Sqlca[] s = inTask(t -> new Sqlca[] {t.insert(row(AUTH_TS, "R"), TODAY),
                t.updateFraud("R", "9680294154603697", AUTH_TS, TODAY)});
        assertThat(s[0].sqlcode()).isEqualTo(-803);
        assertThat(s[0].sqlstate()).isEqualTo("23505");
        assertThat(s[1].sqlcode()).isZero();
        Map<String, Object> r = stored();
        assertThat(r.get("auth_fraud")).isEqualTo("R");
        assertThat(r.get("fraud_rpt_date")).isEqualTo(java.sql.Date.valueOf(TODAY));
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM authorizations.authfrds", Integer.class)).isEqualTo(1);
    }

    /** The UPDATE of a row that is not there is +100; a card number shorter by trailing blanks is equal, as CHAR is in DB2. */
    @Test
    void update_found_and_not_found() {
        inTask(t -> new Sqlca[] {t.insert(row(AUTH_TS, "F"), TODAY)});
        Sqlca[] s = inTask(t -> new Sqlca[] {t.updateFraud("R", "9680294154603698", AUTH_TS, TODAY),
                t.updateFraud("R", "9680294154603697", "23-10-27 00.12.52555001   ", TODAY)});
        assertThat(s[0].sqlcode()).isEqualTo(100);
        assertThat(s[1].sqlcode()).isEqualTo(100);
        assertThat(stored().get("auth_fraud")).isEqualTo("F");
    }

    /**
     * TIMESTAMP_FORMAT(:AUTH-TS, 'YY-MM-DD HH24.MI.SSNNNNNN') (not_verified_by_execution): the century of the current
     * year; an impossible month is a negative SQLCODE (-181) and a text of another shape too (-180); nothing is stored,
     * and the unit of work goes on (the next statement succeeds).
     */
    @Test
    void timestamp_format_and_its_failures() {
        assertThat(AuthFraudTable.timestampFormat(AUTH_TS, TODAY)).isEqualTo("2023-10-27 00:12:52.555000");
        assertThat(AuthFraudTable.timestampFormat("99-12-31 23.59.59999999", LocalDate.of(2100, 1, 1)))
                .isEqualTo("2199-12-31 23:59:59.999999");
        Sqlca[] s = inTask(t -> new Sqlca[] {t.insert(row("23-13-27 00.12.52555000   ", "F"), TODAY),
                t.insert(row("2023-10-27 00.12.52555000 ", "F"), TODAY), t.insert(row(AUTH_TS, "F"), TODAY)});
        assertThat(s[0].sqlcode()).isEqualTo(-181);
        assertThat(s[1].sqlcode()).isEqualTo(-180);
        assertThat(s[2].sqlcode()).isZero();
        assertThat(ProductDatabase.jdbc().queryForObject("SELECT count(*) FROM authorizations.authfrds", Integer.class)).isEqualTo(1);
    }

    /** The host variables have the length of their DCLGEN fields (AUTHFRDS.dcl) and amounts the digits of S9(10)V9(2). */
    @Test
    void host_variables_of_another_size_are_refused() {
        assertThatThrownBy(() -> row("23-10-27 00.12.52555000", "F")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DclAuthfrds("9680294154603697", AUTH_TS, "    ", "    ", "      ", "      ", "      ", "00",
                "0000", "000000", new BigDecimal("1.245"), BigDecimal.ZERO, "5442", "USA", 1, "000000000000000", 22,
                "Amazon.com            ", "Wilmington   ", "DE", "19801    ", "960b9b5480d045a", "P", "F", BigDecimal.ONE,
                BigDecimal.ONE)).isInstanceOf(IllegalArgumentException.class);
    }
}
