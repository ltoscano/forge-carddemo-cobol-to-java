package org.carddemo.loader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import org.carddemo.loader.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Adapter, kept only for the callers that cannot change yet: the tests of {@code destination/parity-tests}
 * (protected) and the loader's {@code RoundTripIT}. The load and the unload of a keyed-file table are
 * {@link TableRecords} of the shared core (issue #176, decision JRR1); every method delegates to it, with the table
 * converted by {@link Table#toShared()}: no codec, no key order and no SQL of its own. New code uses the shared core.
 */
public final class KeyedFileLoader {

    /** Column holding the bytes without a column (decision D16; added by migration V4). */
    public static final String FILLER_COLUMN = TableRecords.FILLER_COLUMN;

    private final TableRecords records;

    public KeyedFileLoader(JdbcTemplate jdbc) {
        this.records = new TableRecords(jdbc);
    }

    /** Inserts every record of the file; returns the number of rows inserted. */
    public int load(Table table, Path file) throws IOException {
        return records.load(table.toShared(), file);
    }

    /** Writes every row as a record, in key order; returns the number of records written. */
    public int unload(Table table, OutputStream out) throws IOException {
        return records.unload(table.toShared(), out);
    }

    public long count(Table table) {
        return records.count(table.toShared());
    }
}
