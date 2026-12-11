package org.carddemo.cards.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.testing.InMemoryFileBarrier;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The test database of this module and what the tests of this context do with it (empty and load its two files). The
 * database itself is the one of every module ({@link ProductDatabase}, test-jar of the shared core): the schema of the
 * product, from the migrations of the loader, on the image of the test service of compose.yaml.
 */
final class TestDatabase {

    private TestDatabase() {
    }

    static DataSource dataSource() {
        return ProductDatabase.dataSource();
    }

    static JdbcTemplate jdbc() {
        return ProductDatabase.jdbc();
    }

    static void empty() {
        jdbc().execute("TRUNCATE cards.carddata, cards.cardxref RESTART IDENTITY");
    }

    /** The legacy tree, mounted read-only by the test service of compose.yaml. */
    static Path legacy() {
        return ProductDatabase.legacy();
    }

    /** The records of a sample file of fixed length, as cp037 text (the fields of these two files are text or unsigned zoned digits). */
    static List<byte[]> records(String sample, int length) {
        try {
            byte[] all = Files.readAllBytes(legacy().resolve(sample));
            List<byte[]> out = new ArrayList<>();
            for (int i = 0; i < all.length; i += length) {
                out.add(Arrays.copyOfRange(all, i, i + length));
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String text(byte[] record, int from, int to) {
        return Comparators.EBCDIC.decode(Arrays.copyOfRange(record, from, to));
    }

    /**
     * Loads the card master sample as the loader does (one row per record, in file order, decision S11), with plain
     * SQL, so that what is tested is not used to set up.
     */
    static void loadCardData() {
        for (byte[] r : records("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDDATA.PS", 150)) {
            jdbc().update("INSERT INTO cards.carddata (card_num, card_acct_id, card_cvv_cd, card_embossed_name, card_expiraion_date,"
                    + " card_active_status, filler_bytes) VALUES (?, ?::numeric, ?::numeric, ?, ?, ?, ?)",
                    ColumnText.toColumn(text(r, 0, 16)), text(r, 16, 27), text(r, 27, 30), ColumnText.toColumn(text(r, 30, 80)),
                    ColumnText.toColumn(text(r, 80, 90)), ColumnText.toColumn(text(r, 90, 91)), Arrays.copyOfRange(r, 91, 150));
        }
    }

    static void loadCardXref() {
        for (byte[] r : records("app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS", 50)) {
            jdbc().update("INSERT INTO cards.cardxref (xref_card_num, xref_cust_id, xref_acct_id, filler_bytes) VALUES (?, ?::numeric, ?::numeric, ?)",
                    ColumnText.toColumn(text(r, 0, 16)), text(r, 16, 25), text(r, 25, 36), Arrays.copyOfRange(r, 36, 50));
        }
    }

    /** CEMT SET FIL(...) CLO / OPE, in memory: the one of the shared core, under the name the tests of this module use. */
    static final class Barrier extends InMemoryFileBarrier {
    }
}
