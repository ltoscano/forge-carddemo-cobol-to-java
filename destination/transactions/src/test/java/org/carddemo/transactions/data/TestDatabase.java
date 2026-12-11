package org.carddemo.transactions.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.testing.InMemoryFileBarrier;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The test database of this module ({@link ProductDatabase}, the schema of the product from the migrations of the
 * loader) and what the tests of this context do with it: empty and load its five keyed files from the samples of
 * the legacy, with plain SQL, so that what is tested is not used to set up.
 */
final class TestDatabase {

    static final String DALYTRAN = "app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS";
    static final String TRANSACT_INIT = "app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT";

    private TestDatabase() {
    }

    static DataSource dataSource() {
        return ProductDatabase.dataSource();
    }

    static JdbcTemplate jdbc() {
        return ProductDatabase.jdbc();
    }

    static void empty() {
        jdbc().execute("TRUNCATE transactions.transact, transactions.tcatbalf, transactions.discgrp, transactions.trantype,"
                + " transactions.trancatg RESTART IDENTITY");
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

    static String text(byte[] r, int from, int to) {
        return CodePage.CP037.decode(Arrays.copyOfRange(r, from, to));
    }

    private static String column(byte[] r, int from, int to) {
        return ColumnText.toColumn(text(r, from, to));
    }

    /**
     * A zoned decimal field, sign (if any) overpunched on the last byte (zone D is negative), as the sample holds
     * it; null when its bytes are all X'00' (LOW-VALUES, decision D15).
     */
    static BigDecimal zoned(byte[] r, int from, int to, int scale) {
        boolean lowValues = true;
        StringBuilder digits = new StringBuilder();
        for (int i = from; i < to; i++) {
            lowValues &= r[i] == 0;
            digits.append((char) ('0' + (r[i] & 0x0F)));
        }
        if (lowValues) {
            return null;
        }
        BigDecimal v = new BigDecimal(new BigInteger(digits.toString()), scale);
        return (r[to - 1] & 0xF0) == 0xD0 ? v.negate() : v;
    }

    /** TRAN-RECORD layout ({@code CVTRA05Y.cpy}); DALYTRAN-RECORD of CVTRA06Y has the same fields and offsets. */
    static void loadTransact(String sample) {
        List<Object[]> rows = new ArrayList<>();
        for (byte[] r : records(sample, 350)) {
            rows.add(new Object[] {column(r, 0, 16), column(r, 16, 18), zoned(r, 18, 22, 0), column(r, 22, 32), column(r, 32, 132),
                    zoned(r, 132, 143, 2), zoned(r, 143, 152, 0), column(r, 152, 202), column(r, 202, 252),
                    column(r, 252, 262), column(r, 262, 278), column(r, 278, 304), column(r, 304, 330),
                    Arrays.copyOfRange(r, 330, 350)});
        }
        jdbc().batchUpdate("INSERT INTO transactions.transact (tran_id, tran_type_cd, tran_cat_cd, tran_source, tran_desc, tran_amt,"
                    + " tran_merchant_id, tran_merchant_name, tran_merchant_city, tran_merchant_zip, tran_card_num, tran_orig_ts,"
                    + " tran_proc_ts, filler_bytes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", rows);
    }

    static void loadTranCatBal() {
        List<Object[]> rows = new ArrayList<>();
        for (byte[] r : records("app/data/EBCDIC/AWS.M2.CARDDEMO.TCATBALF.PS", 50)) {
            rows.add(new Object[] {zoned(r, 0, 11, 0), column(r, 11, 13), zoned(r, 13, 17, 0), zoned(r, 17, 28, 2),
                    Arrays.copyOfRange(r, 28, 50)});
        }
        jdbc().batchUpdate("INSERT INTO transactions.tcatbalf (trancat_acct_id, trancat_type_cd, trancat_cd, tran_cat_bal, filler_bytes)"
                    + " VALUES (?, ?, ?, ?, ?)", rows);
    }

    static void loadDisGroup() {
        List<Object[]> rows = new ArrayList<>();
        for (byte[] r : records("app/data/EBCDIC/AWS.M2.CARDDEMO.DISCGRP.PS", 50)) {
            rows.add(new Object[] {column(r, 0, 10), column(r, 10, 12), zoned(r, 12, 16, 0), zoned(r, 16, 22, 2),
                    Arrays.copyOfRange(r, 22, 50)});
        }
        jdbc().batchUpdate("INSERT INTO transactions.discgrp (dis_acct_group_id, dis_tran_type_cd, dis_tran_cat_cd, dis_int_rate, filler_bytes)"
                    + " VALUES (?, ?, ?, ?, ?)", rows);
    }

    static void loadTranType() {
        List<Object[]> rows = new ArrayList<>();
        for (byte[] r : records("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANTYPE.PS", 60)) {
            rows.add(new Object[] {column(r, 0, 2), column(r, 2, 52), Arrays.copyOfRange(r, 52, 60)});
        }
        jdbc().batchUpdate("INSERT INTO transactions.trantype (tran_type, tran_type_desc, filler_bytes) VALUES (?, ?, ?)", rows);
    }

    static void loadTranCat() {
        List<Object[]> rows = new ArrayList<>();
        for (byte[] r : records("app/data/EBCDIC/AWS.M2.CARDDEMO.TRANCATG.PS", 60)) {
            rows.add(new Object[] {column(r, 0, 2), zoned(r, 2, 6, 0), column(r, 6, 56), Arrays.copyOfRange(r, 56, 60)});
        }
        jdbc().batchUpdate("INSERT INTO transactions.trancatg (tran_type_cd, tran_cat_cd, tran_cat_type_desc, filler_bytes) VALUES (?, ?, ?, ?)", rows);
    }

    /** The stored FILLER bytes of a row. */
    static byte[] storedFiller(String table, String keyColumn, Object key) {
        return jdbc().queryForObject("SELECT filler_bytes FROM " + table + " WHERE " + keyColumn + " = ?", byte[].class, key);
    }

    /** CEMT SET FIL(...) CLO / OPE, in memory: the one of the shared core, under the name the tests of this module use. */
    static final class Barrier extends InMemoryFileBarrier {
    }
}
