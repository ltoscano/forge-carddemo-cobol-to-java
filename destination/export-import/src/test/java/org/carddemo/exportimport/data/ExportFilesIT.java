package org.carddemo.exportimport.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The keyed file of export-import, AWS.M2.CARDDEMO.EXPORT.DATA, on the real database ({@link ProductDatabase}: the
 * schema of the loader's migrations), as CBEXPORT writes it and CBIMPORT reads it. Expected values come from the
 * sample {@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.EXPORT.DATA.PS} (500 records of 500 bytes, decision D7), read
 * here byte by byte, from {@code legacy/app/cpy/CVEXPORT.cpy} and from the decisions cited. The sample is loaded with
 * plain SQL, the header decoded by {@link RecordLayout} of the shared core, so that what is tested is not used to set
 * up. VSAM does not run here: a behaviour no execution of the legacy shows says {@code not_verified_by_execution}.
 */
class ExportFilesIT {

    static final String SAMPLE = "app/data/EBCDIC/AWS.M2.CARDDEMO.EXPORT.DATA.PS";
    static final String DD = "EXPFILE";

    @BeforeEach
    void load() {
        empty();
        for (byte[] r : sample()) {
            Map<String, Object> v = RecordLayout.of("CVEXPORT:EXPORT-RECORD").values(r);
            ProductDatabase.jdbc().update("INSERT INTO export_import.export (export_rec_type, export_timestamp, export_sequence_num,"
                    + " export_branch_id, export_region_code, export_record_data) VALUES (?, ?, ?, ?, ?, ?)",
                    col(v, "EXPORT-REC-TYPE"), col(v, "EXPORT-TIMESTAMP"), v.get("EXPORT-SEQUENCE-NUM"), col(v, "EXPORT-BRANCH-ID"),
                    col(v, "EXPORT-REGION-CODE"), Arrays.copyOfRange(r, 40, 500));
        }
    }

    static void empty() {
        ProductDatabase.jdbc().execute("TRUNCATE export_import.export");
    }

    static List<byte[]> sample() {
        try {
            byte[] all = Files.readAllBytes(ProductDatabase.legacy().resolve(SAMPLE));
            List<byte[]> out = new ArrayList<>();
            for (int i = 0; i < all.length; i += 500) {
                out.add(Arrays.copyOfRange(all, i, i + 500));
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String col(Map<String, Object> values, String field) {
        return ColumnText.toColumn((String) values.get(field));
    }

    static KeyedFile<Long, ExportRecord> file() {
        return ExportFiles.exportData(ProductDatabase.dataSource(), DD);
    }

    static List<Long> keys(Browse<ExportRecord> b) {
        List<Long> out = new ArrayList<>();
        FileResult<ExportRecord> r;
        while ((r = b.next()).condition() == FileCondition.NORMAL) {
            out.add(r.record().orElseThrow().sequenceNum());
        }
        assertThat(r.condition()).isEqualTo(FileCondition.END_OF_FILE);
        return out;
    }

    /** A record of type C with the header of the sample and a data area of {@code fill}. */
    static ExportRecord record(long seq, byte fill) {
        byte[] data = new byte[460];
        Arrays.fill(data, fill);
        return new ExportRecord("C", "2025-09-28 22:53:40.000000", seq, "0001", "NORTH", data);
    }

    /**
     * CBIMPORT reads EXPFILE INTO EXPORT-RECORD (CBIMPORT.cbl:261) and splits it by EXPORT-REC-TYPE: every record of the
     * sample reads back by its key with its 500 bytes unchanged, binary and packed fields of the data area included.
     */
    @Test
    void every_record_of_the_sample_reads_back_byte_for_byte() {
        KeyedFile<Long, ExportRecord> file = file();
        List<byte[]> records = sample();
        assertThat(records).hasSize(500);
        for (byte[] r : records) {
            long key = Integer.toUnsignedLong(ByteBuffer.wrap(r, 27, 4).getInt());   // EXPORT-SEQUENCE-NUM, COMP, big-endian
            FileResult<ExportRecord> read = file.read(key);
            assertThat(read.condition()).isEqualTo(FileCondition.NORMAL);
            assertThat(read.record().orElseThrow().image()).isEqualTo(r);
            assertThat(ExportRecord.of(r)).isEqualTo(read.record().orElseThrow());
        }
    }

    /** The first record of the sample, read field by field from its bytes: type C, sequence 1, branch 0001, region NORTH. */
    @Test
    void read_found_and_not_found() {
        KeyedFile<Long, ExportRecord> file = file();
        ExportRecord first = file.read(1L).record().orElseThrow();
        assertThat(first.recType()).isEqualTo("C");
        assertThat(first.timestamp()).isEqualTo("2025-09-28 22:53:40.000000");
        assertThat(first.sequenceNum()).isEqualTo(1L);
        assertThat(first.branchId()).isEqualTo("0001");
        assertThat(first.regionCode()).isEqualTo("NORTH");
        // EXP-CUST-ID 9(09) COMP is the first 4 bytes of the data area (CVEXPORT.cpy:24): customer 1
        assertThat(Arrays.copyOfRange(first.recordData(), 0, 4)).containsExactly(0, 0, 0, 1);
        // the sample has no sequence numbers 451 to 459, nor 0, nor above 509
        assertThat(file.read(451L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(file.read(0L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(file.read(510L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(file.read(999_999_999L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /**
     * CBIMPORT.cbl:37-41 (ACCESS SEQUENTIAL, no START): every record in key order from the first; the sample holds
     * sequence numbers 1 to 509 without 451-459, in file order. An empty file is END_OF_FILE at once (decision K6).
     */
    @Test
    void browse_from_the_first_is_in_key_order_and_an_empty_file_is_end_of_file_at_once() {
        KeyedFile<Long, ExportRecord> file = file();
        List<Long> keys = keys(ExportFiles.fromTheFirst(file));
        assertThat(keys).hasSize(500).startsWith(1L, 2L).endsWith(508L, 509L).isSorted().doesNotContain(451L, 459L);
        assertThat(keys).contains(450L, 460L);
        empty();
        assertThat(ExportFiles.fromTheFirst(file).next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }

    /**
     * Decision S3: EXPORT-SEQUENCE-NUM is unsigned binary, whose bytes grow with its value, so key order is numeric
     * order (255 before 256, where the low bytes alone would not be). START positions on the next key.
     */
    @Test
    void key_order_is_numeric_and_start_positions_on_the_next_key_not_verified_by_execution() {
        empty();
        KeyedFile<Long, ExportRecord> file = file();
        for (long k : new long[] {256, 9, 999_999_999, 255, 10, 0}) {
            assertThat(file.write(record(k, (byte) 0x40))).isEqualTo(FileCondition.NORMAL);
        }
        assertThat(keys(ExportFiles.fromTheFirst(file))).containsExactly(0L, 9L, 10L, 255L, 256L, 999_999_999L);
        assertThat(file.startBrowse(11L, StartMode.GREATER_OR_EQUAL).next().record().orElseThrow().sequenceNum()).isEqualTo(255L);
        assertThat(file.startBrowse(11L, StartMode.EQUAL).next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /**
     * CBEXPORT writes EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD (CBEXPORT.cbl:301): a new key is NORMAL and reads back
     * with its bytes, low values and X'FF' included; an existing key is DUPLICATE_KEY (FILE STATUS 22) and changes
     * nothing.
     */
    @Test
    void write_a_new_key_and_a_duplicate_key() {
        KeyedFile<Long, ExportRecord> file = file();
        ExportRecord before = file.read(1L).record().orElseThrow();
        assertThat(file.write(record(1, (byte) 0x00))).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(file.read(1L).record()).contains(before);
        byte[] data = new byte[460];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;                  // every byte value, X'00' to X'FF'
        }
        ExportRecord added = new ExportRecord("T", "2026-12-01 10:00:00.00    ", 451, "0001", "NORTH", data);
        assertThat(file.write(added)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.read(451L).record()).contains(added);
        assertThat(file.read(451L).record().orElseThrow().image()).isEqualTo(added.image());
    }

    /** No program rewrites or deletes EXPFILE; the keyed-file contract holds: REWRITE needs a READ UPDATE, DELETE by key. */
    @Test
    void rewrite_needs_a_read_for_update_and_delete_by_key() {
        KeyedFile<Long, ExportRecord> file = file();
        ExportRecord changed = record(2, (byte) 0xF1);
        assertThat(file.rewrite(changed)).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(file.readForUpdate(2L).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(file.rewrite(changed)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.read(2L).record()).contains(changed);
        assertThat(file.delete(2L)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.delete(2L)).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(file.read(2L).condition()).isEqualTo(FileCondition.NOT_FOUND);
    }

    /**
     * EXPORT-SEQUENCE-NUM is 9(9) (CVEXPORT.cpy:16) and the counter CBEXPORT moves into it is 9(09)
     * (CBEXPORT.cbl:124): a key of ten digits, or negative, is refused rather than stored or ordered wrongly.
     */
    @Test
    void a_key_outside_nine_unsigned_digits_is_refused() {
        KeyedFile<Long, ExportRecord> file = file();
        assertThatThrownBy(() -> file.read(1_000_000_000L)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> file.write(record(-1, (byte) 0x40))).isInstanceOf(IllegalArgumentException.class);
    }

    /** EXPFILE has no alternate index (data/tables.json; CBEXPORT.jcl defines none): a path is refused; there are no equal alternate keys to order. */
    @Test
    void the_file_has_no_alternate_index() {
        assertThatThrownBy(() -> file().alternatePath("EXPAIX", Long.class)).isInstanceOf(IllegalArgumentException.class);
    }

    /** The data area is EXPORT-RECORD-DATA X(460) (CVEXPORT.cpy:18): another length is refused, and the record keeps its own copy. */
    @Test
    void the_data_area_has_460_bytes_and_is_copied() {
        assertThatThrownBy(() -> new ExportRecord("C", " ".repeat(26), 1, "0001", "NORTH", new byte[459]))
                .isInstanceOf(IllegalArgumentException.class);
        byte[] data = new byte[460];
        ExportRecord r = new ExportRecord("C", " ".repeat(26), 1, "0001", "NORTH", data);
        data[0] = 1;
        assertThat(r.recordData()[0]).isEqualTo((byte) 0);
    }
}
