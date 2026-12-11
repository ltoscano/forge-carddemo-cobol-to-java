package org.carddemo.sharedcore.file.table;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Tables as records and back, on the real database (the test database of the shared core, {@link ProductDatabase}).
 * The expected records are the sample files of the legacy: each is the content of a KSDS written out by REPRO
 * ({@code legacy/app/jcl/TRANBKP.jcl:23-27} is such a step), so it is in key order and its bytes are what an unload
 * must give. The table map itself is compared with {@code data/tables.json} (METHOD_DATA_DIR in the test container).
 */
class TableRecordsIT {

    static final HexFormat HEX = HexFormat.of().withUpperCase();
    static final TableMap MAP = TableMap.fromResource();

    final JdbcTemplate jdbc = ProductDatabase.jdbc();
    final TableRecords records = new TableRecords(jdbc);

    @BeforeEach
    void empty() {
        jdbc.execute("TRUNCATE transactions.trancatg, transactions.tcatbalf");
    }

    static byte[] sample(Table t) throws Exception {
        return Files.readAllBytes(ProductDatabase.legacy().resolve(t.sample()));
    }

    static List<byte[]> split(byte[] data, int n) {
        List<byte[]> out = new ArrayList<>();
        for (int i = 0; i < data.length; i += n) {
            out.add(Arrays.copyOfRange(data, i, i + n));
        }
        return out;
    }

    byte[] unload(Table t) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThat(records.unload(t, out)).isEqualTo((int) records.count(t));
        return out.toByteArray();
    }

    /** Decision D17: the map is data/tables.json packaged unchanged, once, in the shared core. */
    @Test
    void the_packaged_map_is_data_tables_json_byte_for_byte() throws Exception {
        Path data = Path.of(System.getenv().getOrDefault("METHOD_DATA_DIR", "../../data"), "tables.json");
        try (InputStream in = TableMap.class.getResourceAsStream(TableMap.RESOURCE)) {
            assertThat(in).as(TableMap.RESOURCE).isNotNull();
            assertThat(HEX.formatHex(in.readAllBytes())).isEqualTo(HEX.formatHex(Files.readAllBytes(data)));
        }
    }

    /**
     * Records loaded in reverse order come out in key order (decisions S3, D18): TRAN-CAT-KEY of TCATBALF is
     * TRANCAT-ACCT-ID 9(11), TRANCAT-TYPE-CD X(02), TRANCAT-CD 9(04) ({@code legacy/app/cpy/CVTRA01Y.cpy:5-8}),
     * numeric and character parts mixed. The expected bytes are the sample file, a KSDS in key order.
     */
    @Test
    void records_loaded_in_reverse_come_out_in_the_key_order_of_the_sample() throws Exception {
        for (String name : List.of("transactions.tcatbalf", "transactions.trancatg")) {
            Table t = MAP.table(name);
            byte[] sample = sample(t);
            List<byte[]> reversed = split(sample, t.recordLength());
            Collections.reverse(reversed);
            assertThat(HEX.formatHex(reversed.getFirst())).as(name + ": the reversed records start elsewhere")
                    .isNotEqualTo(HEX.formatHex(sample, 0, t.recordLength()));

            assertThat(records.load(t, reversed)).isEqualTo(sample.length / t.recordLength());
            assertThat(HEX.formatHex(unload(t))).as(name).isEqualTo(HEX.formatHex(sample));
        }
    }

    /**
     * Character keys in EBCDIC order, not ASCII (decision S3): in cp037 'A' is X'C1' and '0' is X'F0', so a
     * TRAN-TYPE-CD "A1" sorts before "01" (in ASCII it would sort after). Both records are the first record of the
     * TRANCATG sample, one with its TRAN-TYPE-CD (CVTRA04Y.cpy:6, X(02), offset 0) changed to "A1".
     */
    @Test
    void a_character_key_sorts_in_ebcdic_order() throws Exception {
        Table t = MAP.table("transactions.trancatg");
        byte[] first = Arrays.copyOf(sample(t), t.recordLength());
        byte[] letter = first.clone();
        letter[0] = (byte) 0xC1; // 'A'
        letter[1] = (byte) 0xF1; // '1'

        records.load(t, List.of(first, letter));

        assertThat(HEX.formatHex(unload(t))).isEqualTo(HEX.formatHex(letter) + HEX.formatHex(first));
    }

    /** A file of TRANCATG (60-byte records, CVTRA04Y.cpy) loads one row per record: 1080 bytes, 18 rows. */
    @Test
    void a_file_loads_one_row_per_record() throws Exception {
        Table t = MAP.table("transactions.trancatg");
        Path file = ProductDatabase.legacy().resolve(t.sample());
        assertThat(Files.size(file)).isEqualTo(1080);
        assertThat(records.load(t, file)).isEqualTo(18);
        assertThat(records.count(t)).isEqualTo(18);
    }

    @Test
    void a_file_that_is_not_whole_records_is_refused_and_nothing_is_loaded(@TempDir Path tmp) throws Exception {
        Table t = MAP.table("transactions.trancatg");
        Path cut = Files.write(tmp.resolve("TRANCATG.cut"), Arrays.copyOf(sample(t), 119));
        assertThatThrownBy(() -> records.load(t, cut)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage(cut + ": 119 bytes is not a whole number of records of 60");
        assertThat(records.count(t)).isZero();
    }

    /** Every record is decoded before the first insert: a bad second record leaves the table as it was. */
    @Test
    void a_record_that_cannot_be_decoded_leaves_the_table_empty() throws Exception {
        Table t = MAP.table("transactions.trancatg");
        List<byte[]> two = split(Arrays.copyOf(sample(t), 120), 60);
        Arrays.fill(two.get(1), 2, 6, (byte) 0xC1); // TRAN-CAT-CD, 9(04) at offset 2, "AAAA"
        assertThatThrownBy(() -> records.load(t, two)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("record 2 field TRAN-CAT-CD: not a number");
        assertThat(records.count(t)).isZero();
    }
}
