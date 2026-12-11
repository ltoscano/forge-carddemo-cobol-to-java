package org.carddemo.loader;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;
import org.carddemo.loader.TableMap.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * The data step's proof, against the real database: every table that has sample data in the legacy is loaded from the
 * legacy file and unloaded, and the result is the file byte for byte, with one row per record. The legacy tree is
 * mounted read-only at $LEGACY_DIR by the test service of compose.yaml; a missing sample fails, it is not skipped.
 */
@SpringBootTest
@Testcontainers
class RoundTripIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(ServiceImages.postgres());

    static final TableMap MAP = TableMap.fromResource();

    @Autowired
    JdbcTemplate jdbc;

    KeyedFileLoader loader;

    static Path legacy() {
        String dir = System.getenv("LEGACY_DIR");
        assertThat(dir).as("LEGACY_DIR (set by the test service of compose.yaml)").isNotBlank();
        return Path.of(dir);
    }

    static Stream<String> tablesWithSample() {
        return MAP.tables().stream().filter(t -> t.sample() != null).map(Table::qualifiedName);
    }

    @BeforeEach
    void empty() {
        loader = new KeyedFileLoader(jdbc);
        MAP.tables().forEach(t -> jdbc.execute("TRUNCATE " + t.qualifiedName()));
    }

    @ParameterizedTest
    @MethodSource("tablesWithSample")
    void load_then_unload_gives_the_legacy_file_back(String name) throws Exception {
        Table t = MAP.table(name);
        byte[] sample = Files.readAllBytes(legacy().resolve(t.sample()));

        int loaded = loader.load(t, legacy().resolve(t.sample()));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int unloaded = loader.unload(t, out);

        assertThat(loaded).isEqualTo(sample.length / t.recordLength());
        assertThat(loader.count(t)).isEqualTo(loaded);
        assertThat(unloaded).isEqualTo(loaded);
        assertThat(HexFormat.of().formatHex(out.toByteArray())).isEqualTo(HexFormat.of().formatHex(sample));
    }

    @Test
    void the_samples_cover_the_tables_the_map_says() {
        assertThat(tablesWithSample()).hasSize(11);
        MAP.tables().stream().filter(t -> t.sample() != null)
                .forEach(t -> assertThat(legacy().resolve(t.sample())).isRegularFile());
    }

    /**
     * One byte changed in a copy of a sample: the sign half-byte of ACCT-CURR-BAL of the first account from C to F.
     * Both are valid positive signs (NUMPROC NOPFD), so the record loads, but the field is written back as the codec
     * writes a positive signed number: the unload differs from the file and a round trip would fail.
     */
    @Test
    void a_byte_changed_in_a_copy_of_a_sample_is_caught(@TempDir Path tmp) throws Exception {
        Table t = MAP.table("accounts.acctdata");
        byte[] copy = Files.readAllBytes(legacy().resolve(t.sample()));
        int last = t.column("acct_curr_bal").offset() + t.column("acct_curr_bal").length() - 1;
        assertThat(copy[last] & 0xF0).isEqualTo(0xC0);
        copy[last] = (byte) (0xF0 | (copy[last] & 0x0F));
        Path changed = Files.write(tmp.resolve("ACCTDATA.changed"), copy);

        loader.load(t, changed);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        loader.unload(t, out);

        assertThat(out.toByteArray()).isNotEqualTo(copy);
        assertThat(out.toByteArray()).isEqualTo(Files.readAllBytes(legacy().resolve(t.sample())));
    }

    /** The record of low values of the transaction master (decisions D15, D16): what the table holds. */
    @Test
    void the_low_values_record_is_carried_not_repaired() throws Exception {
        Table t = MAP.table("transactions.transact");
        loader.load(t, legacy().resolve(t.sample()));
        List<List<String>> row = jdbc.query("SELECT tran_id, tran_amt, encode(filler_bytes, 'hex') FROM transactions.transact",
                (rs, i) -> List.of(rs.getString(1), String.valueOf(rs.getBigDecimal(2)), rs.getString(3)));
        assertThat(row).containsExactly(List.of("␀".repeat(16), "null", "00".repeat(12) + "f0f0f0f0f0f1f0f0"));
    }
}
