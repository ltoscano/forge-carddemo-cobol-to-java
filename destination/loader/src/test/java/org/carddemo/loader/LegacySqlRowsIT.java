package org.carddemo.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;
import java.util.List;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * The tables the legacy defines in SQL (migration V3, decision D14) against their DDL, and the rows its DB2 control
 * cards insert, after {@code loader load} (decision I3), against the real database.
 *
 * <p>Oracle, read by hand into this class (never from the implementation): the DDL files
 * {@code legacy/app/app-transaction-type-db2/ddl/*.ddl} and {@code legacy/app/app-authorization-ims-db2-mq/ddl/*.ddl},
 * and the INSERT statements of {@code legacy/app/app-transaction-type-db2/ctl/DB2LTTYP.ctl} and {@code DB2LTCAT.ctl}.
 * The comment next to each expected value names the file and line it comes from.
 */
@SpringBootTest
@Testcontainers
class LegacySqlRowsIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(ServiceImages.postgres());

    static final String TYPES = "transaction_types.transaction_type";
    static final String CATEGORIES = "transaction_types.transaction_type_category";

    @Autowired
    JdbcTemplate jdbc;

    /** {@code loader load}, as the loader service of compose.yaml runs it (the command line, through the same code). */
    void loaderLoad() throws Exception {
        LoaderApplication.run(new DefaultApplicationArguments("load"), new TableRecords(jdbc), TableMap.fromResource(),
                new Db2InsertCards(jdbc), new ImsDatabaseLoader(jdbc, ImsDatabaseLoader.segmentMap()));
    }

    @BeforeEach
    void emptyThenLoad() throws Exception {
        jdbc.execute("TRUNCATE " + CATEGORIES + ", " + TYPES);
        loaderLoad();
    }

    // ---------------------------------------------------------------------------------------------- the DDL in V3

    @Test
    void transaction_type_has_the_columns_of_the_ddl() {
        assertThat(columns("transaction_types", "transaction_type")).containsExactly(
                "tr_type #1 character(2) null=NO default=none",                // TRNTYPE.ddl:2  CHAR(2) NOT NULL
                "tr_description #2 character varying(50) null=NO default=none"); // TRNTYPE.ddl:3  VARCHAR(50) NOT NULL
    }

    @Test
    void transaction_type_category_has_the_columns_of_the_ddl() {
        assertThat(columns("transaction_types", "transaction_type_category")).containsExactly(
                "trc_type_code #1 character(2) null=NO default=none",          // TRNTYCAT.ddl:2 CHAR(2) NOT NULL
                "trc_type_category #2 character(4) null=NO default=none",      // TRNTYCAT.ddl:3 CHAR(4) NOT NULL
                "trc_cat_data #3 character varying(50) null=NO default=none"); // TRNTYCAT.ddl:4 VARCHAR(50) NOT NULL
    }

    @Test
    void authfrds_has_the_columns_of_the_ddl() {
        assertThat(columns("authorizations", "authfrds")).containsExactly(
                "card_num #1 character(16) null=NO default=none",              // AUTHFRDS.ddl:2  CHAR(16) NOT NULL
                // AUTHFRDS.ddl:3 TIMESTAMP NOT NULL; precision 6 is DB2's default for TIMESTAMP (not written in the DDL)
                "auth_ts #2 timestamp without time zone p6 null=NO default=none",
                "auth_type #3 character(4) null=YES default=none",             // AUTHFRDS.ddl:4  CHAR(4)
                "card_expiry_date #4 character(4) null=YES default=none",      // AUTHFRDS.ddl:5  CHAR(4)
                "message_type #5 character(6) null=YES default=none",          // AUTHFRDS.ddl:6  CHAR(6)
                "message_source #6 character(6) null=YES default=none",        // AUTHFRDS.ddl:7  CHAR(6)
                "auth_id_code #7 character(6) null=YES default=none",          // AUTHFRDS.ddl:8  CHAR(6)
                "auth_resp_code #8 character(2) null=YES default=none",        // AUTHFRDS.ddl:9  CHAR(2)
                "auth_resp_reason #9 character(4) null=YES default=none",      // AUTHFRDS.ddl:10 CHAR(4)
                "processing_code #10 character(6) null=YES default=none",      // AUTHFRDS.ddl:11 CHAR(6)
                "transaction_amt #11 numeric(12,2) null=YES default=none",     // AUTHFRDS.ddl:12 DECIMAL(12,2)
                "approved_amt #12 numeric(12,2) null=YES default=none",        // AUTHFRDS.ddl:13 DECIMAL(12,2)
                "merchant_catagory_code #13 character(4) null=YES default=none", // AUTHFRDS.ddl:14 CHAR(4) (spelling of the DDL)
                "acqr_country_code #14 character(3) null=YES default=none",    // AUTHFRDS.ddl:15 CHAR(3)
                "pos_entry_mode #15 smallint null=YES default=none",           // AUTHFRDS.ddl:16 SMALLINT
                "merchant_id #16 character(15) null=YES default=none",         // AUTHFRDS.ddl:17 CHAR(15)
                "merchant_name #17 character varying(22) null=YES default=none", // AUTHFRDS.ddl:18 VARCHAR(22)
                "merchant_city #18 character(13) null=YES default=none",       // AUTHFRDS.ddl:19 CHAR(13)
                "merchant_state #19 character(2) null=YES default=none",       // AUTHFRDS.ddl:20 CHAR(02)
                "merchant_zip #20 character(9) null=YES default=none",         // AUTHFRDS.ddl:21 CHAR(09)
                "transaction_id #21 character(15) null=YES default=none",      // AUTHFRDS.ddl:22 CHAR(15)
                "match_status #22 character(1) null=YES default=none",         // AUTHFRDS.ddl:23 CHAR(1)
                "auth_fraud #23 character(1) null=YES default=none",           // AUTHFRDS.ddl:24 CHAR(1)
                "fraud_rpt_date #24 date null=YES default=none",               // AUTHFRDS.ddl:25 DATE
                "acct_id #25 numeric(11,0) null=YES default=none",             // AUTHFRDS.ddl:26 DECIMAL(11)
                "cust_id #26 numeric(9,0) null=YES default=none");             // AUTHFRDS.ddl:27 DECIMAL(9)
    }

    @Test
    void the_keys_and_the_delete_rule_are_those_of_the_ddl() {
        assertThat(constraints()).containsExactly(
                "authfrds p PRIMARY KEY (card_num, auth_ts)",                  // AUTHFRDS.ddl:28
                "transaction_type p PRIMARY KEY (tr_type)",                    // TRNTYPE.ddl:4
                // TRNTYCAT.ddl:6-7: FOREIGN KEY TRC_TYPE_CODE (TRC_TYPE_CODE) REFERENCES TRANSACTION_TYPE (TR_TYPE) ON DELETE RESTRICT
                "transaction_type_category f FOREIGN KEY (trc_type_code) REFERENCES transaction_types.transaction_type(tr_type) ON DELETE RESTRICT",
                "transaction_type_category p PRIMARY KEY (trc_type_code, trc_type_category)"); // TRNTYCAT.ddl:5
    }

    @Test
    void every_unique_index_of_the_ddl_exists_and_no_other_index() {
        // AUTHFRDS.ddl:28 (primary key) and XAUTHFRD.ddl:1-3 (CARD_NUM ASC, AUTH_TS DESC)
        assertThat(indexes("authorizations", "authfrds"))
                .containsExactlyInAnyOrder("UNIQUE (card_num, auth_ts)", "UNIQUE (card_num, auth_ts DESC)");
        // TRNTYPE.ddl:4 (primary key) and XTRNTYPE.ddl:1-3 (TR_TYPE ASC): the same index
        assertThat(indexes("transaction_types", "transaction_type")).containsExactlyInAnyOrder("UNIQUE (tr_type)");
        // TRNTYCAT.ddl:5 (primary key) and XTRNTYCAT.ddl:1-3 (TRC_TYPE_CODE ASC, TRC_TYPE_CATEGORY ASC): the same index
        assertThat(indexes("transaction_types", "transaction_type_category"))
                .containsExactlyInAnyOrder("UNIQUE (trc_type_code, trc_type_category)");
    }

    @Test
    void a_type_that_has_categories_cannot_be_deleted() {
        // TRNTYCAT.ddl:7 ON DELETE RESTRICT: refused at once (SQLSTATE 23001 restrict_violation, where NO ACTION
        // would give 23503); type '01' has categories (DB2LTCAT.ctl:20-24)
        assertThatThrownBy(() -> jdbc.update("DELETE FROM " + TYPES + " WHERE tr_type = '01'"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(e -> assertThat(((SQLException) e.getCause()).getSQLState()).isEqualTo("23001"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM " + TYPES + " WHERE tr_type = '01'", Long.class)).isEqualTo(1);
    }

    // ----------------------------------------------------------------------------- the rows of the control cards

    static final List<String> EXPECTED_TYPES = List.of(
            "01|PURCHASE",       // DB2LTTYP.ctl:17
            "02|PAYMENT",        // DB2LTTYP.ctl:18
            "03|CREDIT",         // DB2LTTYP.ctl:19
            "04|AUTHORIZATION",  // DB2LTTYP.ctl:20
            "05|REFUND",         // DB2LTTYP.ctl:21
            "06|REVERAL",        // DB2LTTYP.ctl:22 (spelling of the card, kept)
            "07|ADJUSTMENT");    // DB2LTTYP.ctl:23

    static final List<String> EXPECTED_CATEGORIES = List.of(
            "01|0001|REGULAR SALES DRAFT",            // DB2LTCAT.ctl:20
            "01|0002|REGULAR CASH ADVANCE",           // DB2LTCAT.ctl:21
            "01|0003|CONVENIENCE CHECK DEBIT",        // DB2LTCAT.ctl:22
            "01|0004|ATM CASH ADVANCE",               // DB2LTCAT.ctl:23
            "01|0005|INTEREST AMOUNT",                // DB2LTCAT.ctl:24
            "02|0001|CASH PAYMENT",                   // DB2LTCAT.ctl:25
            "02|0002|ELECTRONIC PAYMENT",             // DB2LTCAT.ctl:26
            "02|0003|CHECK PAYMENT",                  // DB2LTCAT.ctl:27
            "03|0001|CREDIT TO ACCOUNT",              // DB2LTCAT.ctl:28
            "03|0002|CREDIT TO PURCHASE BALANCE",     // DB2LTCAT.ctl:29
            "03|0003|CREDIT TO CASH BALANCE",         // DB2LTCAT.ctl:30
            "04|0001|ZERO DOLLAR AUTHORIZATION",      // DB2LTCAT.ctl:31
            "04|0002|ONLINE PURCHASE AUTHORIZATION",  // DB2LTCAT.ctl:32
            "04|0003|TRAVEL BOOKING AUTHORIZATION",   // DB2LTCAT.ctl:33
            "05|0001|REFUND CREDIT",                  // DB2LTCAT.ctl:34
            "06|0001|FRAUD REVERSAL",                 // DB2LTCAT.ctl:35
            "06|0002|NON FRAUD REVERSAL",             // DB2LTCAT.ctl:36
            "07|0001|SALES DRAFT CREDIT ADJUSTMENT"); // DB2LTCAT.ctl:37

    @Test
    void after_load_the_types_are_exactly_the_rows_of_db2lttyp() {
        assertThat(types()).containsExactlyElementsOf(EXPECTED_TYPES);
    }

    @Test
    void after_load_the_categories_are_exactly_the_rows_of_db2ltcat() {
        assertThat(categories()).containsExactlyElementsOf(EXPECTED_CATEGORIES);
    }

    @Test
    void a_table_that_holds_rows_is_left_as_it_is_and_an_empty_one_is_loaded() throws Exception {
        // D17: only empty tables are loaded, each decided on its own
        jdbc.update("UPDATE " + TYPES + " SET tr_description = 'CHANGED' WHERE tr_type = '01'");
        jdbc.execute("TRUNCATE " + CATEGORIES);

        loaderLoad();

        List<String> types = types();
        assertThat(types).hasSize(7).first().isEqualTo("01|CHANGED");
        assertThat(types.subList(1, 7)).containsExactlyElementsOf(EXPECTED_TYPES.subList(1, 7));
        assertThat(categories()).containsExactlyElementsOf(EXPECTED_CATEGORIES);
    }

    @Test
    void a_second_load_inserts_nothing() throws Exception {
        loaderLoad();
        assertThat(types()).containsExactlyElementsOf(EXPECTED_TYPES);
        assertThat(categories()).containsExactlyElementsOf(EXPECTED_CATEGORIES);
    }

    // ------------------------------------------------------------------------------------------------- catalogue

    private List<String> types() {
        return jdbc.query("SELECT tr_type, tr_description FROM " + TYPES + " ORDER BY tr_type COLLATE \"C\"",
                (rs, i) -> rs.getString(1) + "|" + rs.getString(2));
    }

    private List<String> categories() {
        return jdbc.query("SELECT trc_type_code, trc_type_category, trc_cat_data FROM " + CATEGORIES
                        + " ORDER BY trc_type_code COLLATE \"C\", trc_type_category COLLATE \"C\"",
                (rs, i) -> rs.getString(1) + "|" + rs.getString(2) + "|" + rs.getString(3));
    }

    /** column #position type(length|precision,scale) [p<timestamp precision>] null=... default=..., in column order. */
    private List<String> columns(String schema, String table) {
        return jdbc.queryForList("""
                SELECT column_name || ' #' || ordinal_position || ' ' || data_type
                       || COALESCE('(' || character_maximum_length || ')', '')
                       || CASE WHEN data_type = 'numeric' THEN '(' || numeric_precision || ',' || numeric_scale || ')' ELSE '' END
                       || CASE WHEN data_type LIKE 'timestamp%' THEN ' p' || datetime_precision ELSE '' END
                       || ' null=' || is_nullable || ' default=' || COALESCE(column_default, 'none')
                FROM information_schema.columns WHERE table_schema = ? AND table_name = ? ORDER BY ordinal_position""",
                String.class, schema, table);
    }

    /** Primary, unique, foreign, check and exclusion constraints of the three tables (not the NOT NULL ones). */
    private List<String> constraints() {
        return jdbc.queryForList("""
                SELECT cl.relname || ' ' || con.contype::text || ' ' || pg_get_constraintdef(con.oid)
                FROM pg_constraint con JOIN pg_class cl ON cl.oid = con.conrelid
                JOIN pg_namespace n ON n.oid = cl.relnamespace
                WHERE n.nspname || '.' || cl.relname IN ('authorizations.authfrds', ?, ?) AND con.contype IN ('p', 'u', 'f', 'c', 'x')
                ORDER BY cl.relname COLLATE "C", con.contype::text COLLATE "C\"""", String.class, TYPES, CATEGORIES);
    }

    /** Every index of the table, as UNIQUE or INDEX with its column list and order. */
    private List<String> indexes(String schema, String table) {
        return jdbc.queryForList("""
                SELECT CASE WHEN indexdef LIKE 'CREATE UNIQUE INDEX %' THEN 'UNIQUE ' ELSE 'INDEX ' END
                       || substring(indexdef from 'USING btree (\\(.*\\))$')
                FROM pg_indexes WHERE schemaname = ? AND tablename = ?""", String.class, schema, table);
    }
}
