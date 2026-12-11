package org.carddemo.accounts.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.testing.InMemoryFileBarrier;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The test database of this module and what the tests of this context do with it (empty and load its files). The
 * database is the one of every module ({@link ProductDatabase}, test-jar of the shared core): the schema of the
 * product, from the migrations of the loader, on the image of the test service of compose.yaml. The samples are
 * loaded with plain SQL, field by field as {@link RecordLayout} of the shared core decodes them, so that what is
 * tested is not used to set up.
 */
final class TestDatabase {

    static final String ACCTDATA = "app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS";
    static final String CUSTDATA = "app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS";

    private TestDatabase() {
    }

    static DataSource dataSource() {
        return ProductDatabase.dataSource();
    }

    static JdbcTemplate jdbc() {
        return ProductDatabase.jdbc();
    }

    static void empty() {
        jdbc().execute("TRUNCATE accounts.acctdata, accounts.custdata, accounts.trxfl");
    }

    /** The records of a sample file of fixed length. */
    static List<byte[]> records(String sample, int length) {
        try {
            byte[] all = Files.readAllBytes(ProductDatabase.legacy().resolve(sample));
            List<byte[]> out = new ArrayList<>();
            for (int i = 0; i < all.length; i += length) {
                out.add(Arrays.copyOfRange(all, i, i + length));
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The account master sample, one row per record in file order, its FILLER bytes kept (D16). */
    static void loadAccounts() {
        RecordLayout layout = RecordLayout.of("CVACT01Y:ACCOUNT-RECORD");
        for (byte[] r : records(ACCTDATA, 300)) {
            Map<String, Object> v = layout.values(r);
            jdbc().update("INSERT INTO accounts.acctdata (acct_id, acct_active_status, acct_curr_bal, acct_credit_limit,"
                    + " acct_cash_credit_limit, acct_open_date, acct_expiraion_date, acct_reissue_date, acct_curr_cyc_credit,"
                    + " acct_curr_cyc_debit, acct_addr_zip, acct_group_id, filler_bytes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    v.get("ACCT-ID"), col(v, "ACCT-ACTIVE-STATUS"), v.get("ACCT-CURR-BAL"), v.get("ACCT-CREDIT-LIMIT"),
                    v.get("ACCT-CASH-CREDIT-LIMIT"), col(v, "ACCT-OPEN-DATE"), col(v, "ACCT-EXPIRAION-DATE"), col(v, "ACCT-REISSUE-DATE"),
                    v.get("ACCT-CURR-CYC-CREDIT"), v.get("ACCT-CURR-CYC-DEBIT"), col(v, "ACCT-ADDR-ZIP"), col(v, "ACCT-GROUP-ID"),
                    Arrays.copyOfRange(r, 122, 300));
        }
    }

    /** The customer master sample, one row per record in file order, its FILLER bytes kept (D16). */
    static void loadCustomers() {
        RecordLayout layout = RecordLayout.of("CVCUS01Y:CUSTOMER-RECORD");
        for (byte[] r : records(CUSTDATA, 500)) {
            Map<String, Object> v = layout.values(r);
            jdbc().update("INSERT INTO accounts.custdata (cust_id, cust_first_name, cust_middle_name, cust_last_name, cust_addr_line_1,"
                    + " cust_addr_line_2, cust_addr_line_3, cust_addr_state_cd, cust_addr_country_cd, cust_addr_zip, cust_phone_num_1,"
                    + " cust_phone_num_2, cust_ssn, cust_govt_issued_id, cust_dob_yyyy_mm_dd, cust_eft_account_id,"
                    + " cust_pri_card_holder_ind, cust_fico_credit_score, filler_bytes)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    v.get("CUST-ID"), col(v, "CUST-FIRST-NAME"), col(v, "CUST-MIDDLE-NAME"), col(v, "CUST-LAST-NAME"),
                    col(v, "CUST-ADDR-LINE-1"), col(v, "CUST-ADDR-LINE-2"), col(v, "CUST-ADDR-LINE-3"), col(v, "CUST-ADDR-STATE-CD"),
                    col(v, "CUST-ADDR-COUNTRY-CD"), col(v, "CUST-ADDR-ZIP"), col(v, "CUST-PHONE-NUM-1"), col(v, "CUST-PHONE-NUM-2"),
                    v.get("CUST-SSN"), col(v, "CUST-GOVT-ISSUED-ID"), col(v, "CUST-DOB-YYYY-MM-DD"), col(v, "CUST-EFT-ACCOUNT-ID"),
                    col(v, "CUST-PRI-CARD-HOLDER-IND"), v.get("CUST-FICO-CREDIT-SCORE"), Arrays.copyOfRange(r, 332, 500));
        }
    }

    private static String col(Map<String, Object> values, String field) {
        return ColumnText.toColumn((String) values.get(field));
    }

    /** The FILLER bytes of a row, in hex. */
    static String filler(String table, String keyColumn, Object key) {
        return jdbc().queryForObject("SELECT encode(filler_bytes, 'hex') FROM accounts." + table + " WHERE " + keyColumn + " = ?",
                String.class, key);
    }

    /** CEMT SET FIL(...) CLO / OPE, in memory: the one of the shared core, under the name the tests of this module use. */
    static final class Barrier extends InMemoryFileBarrier {
    }
}
