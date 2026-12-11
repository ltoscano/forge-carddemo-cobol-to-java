package org.carddemo.exportimport.data;

import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.table.KeyedTable;
import org.carddemo.sharedcore.file.table.TableKey;
import org.carddemo.sharedcore.file.table.TableLayout;

/**
 * The keyed file context export-import owns, as its two programs use it, on the table of the loader (migration V2,
 * {@code data/tables.json}), through the keyed table of the shared core ({@link KeyedTable}).
 *
 * <ul>
 *   <li>AWS.M2.CARDDEMO.EXPORT.DATA, record {@code CVEXPORT:EXPORT-RECORD} ({@link ExportRecord}), in
 *       {@code export_import.export}: key EXPORT-SEQUENCE-NUM 9(9) COMP, the RECORD KEY both programs declare
 *       ({@code legacy/app/cbl/CBEXPORT.cbl:65-69}, {@code CBIMPORT.cbl:37-41}), not KEYS(4 28) of the cluster
 *       (decision D7); no alternate index. DD name EXPFILE in both programs; batch only, not defined to CICS.
 *       CBEXPORT writes it (OPEN OUTPUT, ACCESS SEQUENTIAL), CBIMPORT reads it from the first record.</li>
 * </ul>
 *
 * The other six datasets of the context (ACCTOUT, CUSTOUT, XREFOUT, TRNXOUT, CARDOUT, ERROUT, {@code CBIMPORT.cbl:43-71})
 * are sequential files: they are kept as files in the legacy format and a program opens them with the sequential
 * file of the shared core ({@code org.carddemo.sharedcore.batch.SequentialFile}, decision P5), with no table and
 * nothing of this module. The record has no FILLER outside EXPORT-RECORD-DATA, so the table has no
 * {@code filler_bytes} column (migration V4 adds none to it).
 */
public final class ExportFiles {

    static final TableLayout<Long, ExportRecord> EXPORT_DATA = new TableLayout<>("export_import.export",
            TableKey.numeric("export_sequence_num", 9), ExportRecord::sequenceNum, null,
            List.of("export_rec_type", "export_timestamp", "export_sequence_num", "export_branch_id", "export_region_code",
                    "export_record_data"),
            (rs, i) -> new ExportRecord(text(rs.getString(1)), text(rs.getString(2)), rs.getLong(3), text(rs.getString(4)),
                    text(rs.getString(5)), rs.getBytes(6)),
            e -> new Object[] {e.recType(), e.timestamp(), e.sequenceNum(), e.branchId(), e.regionCode(), e.recordData()},
            null);

    private ExportFiles() {
    }

    /** The export file for a batch step, under the DD name of the program (EXPFILE). */
    public static KeyedFile<Long, ExportRecord> exportData(DataSource database, String ddName) {
        return new KeyedTable<>(database, EXPORT_DATA, ddName, null);
    }

    /**
     * Every record of the file in key order from the first, as the sequential READ of CBIMPORT reads it
     * ({@code CBIMPORT.cbl:261}): END_OF_FILE at the end, and at once on an empty file (decision K6).
     */
    public static Browse<ExportRecord> fromTheFirst(KeyedFile<Long, ExportRecord> file) {
        return KeyedTable.fromTheFirst(file);
    }

    private static String text(String column) {
        return ColumnText.fromColumn(column);
    }
}
