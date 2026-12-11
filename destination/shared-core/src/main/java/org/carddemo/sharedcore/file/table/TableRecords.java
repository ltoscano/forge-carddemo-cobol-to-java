package org.carddemo.sharedcore.file.table;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.compare.KeyLayout;
import org.carddemo.sharedcore.compare.KeyType;
import org.carddemo.sharedcore.file.table.TableMap.Column;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Any table of {@link TableMap} as the fixed-length records of its keyed file (VSAM KSDS), and back: what IDCAMS
 * REPRO does from a KSDS to a sequential file ({@code legacy/app/proc/REPROC.prc:21-28} with {@code REPROCT.ctl},
 * {@code legacy/app/jcl/TRANBKP.jcl:23-27}) and from a sequential file into a KSDS
 * ({@code legacy/app/jcl/COMBTRAN.jcl:44-48}, {@code CREASTMT.JCL:57-61}), and what a SORT reads when its SORTIN is a
 * KSDS ({@code CREASTMT.JCL:45}). Each record goes through {@link RecordCodec}.
 *
 * <ul>
 *   <li>{@link #unload}: the rows written as records in key order, with the comparators of the shared core by key type
 *       (decisions S3, D18): character parts in cp037 order, numeric parts by value. The rows are sorted in memory.</li>
 *   <li>{@link #load}: one row per record, inserted in the order given (so the insertion sequence of a non-unique
 *       alternate key starts in that order, decision S11). Every record is decoded before the first insert: a record
 *       that cannot be decoded leaves the table as it was. A key already in the table is refused by the database (the
 *       primary key), as the loader always did; what REPRO does with a duplicate is the caller's to decide.</li>
 * </ul>
 *
 * <p>Every statement goes through the {@link JdbcTemplate} the caller gives, so it takes part in the caller's
 * transaction if there is one. Moved from the loader's {@code KeyedFileLoader} (issue #176, decision JRR1), which
 * now delegates here.
 */
public final class TableRecords {

    /** Column holding the bytes without a column (decision D16; added by migration V4). */
    public static final String FILLER_COLUMN = "filler_bytes";

    private final JdbcTemplate jdbc;

    public TableRecords(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Inserts every record of the file, in file order; returns the number of rows inserted. */
    public int load(Table table, Path file) throws IOException {
        byte[] data = Files.readAllBytes(file);
        int n = table.recordLength();
        if (data.length % n != 0) {
            throw new IllegalArgumentException(file + ": " + data.length + " bytes is not a whole number of records of " + n);
        }
        List<byte[]> records = new ArrayList<>();
        for (int i = 0; i < data.length; i += n) {
            records.add(Arrays.copyOfRange(data, i, i + n));
        }
        return load(table, records);
    }

    /** Inserts every record, in the order given; returns the number of rows inserted. */
    public int load(Table table, Iterable<byte[]> records) {
        RecordCodec codec = new RecordCodec(table);
        List<Object[]> rows = new ArrayList<>();
        long number = 0;
        for (byte[] record : records) {
            rows.add(codec.decode(record, ++number));
        }
        List<Column> cols = table.columns();
        jdbc.batchUpdate(insert(table), rows, 500, (ps, row) -> bind(ps, cols, row));
        return rows.size();
    }

    /** Writes every row as a record, in key order; returns the number of records written. */
    public int unload(Table table, OutputStream out) throws IOException {
        RecordCodec codec = new RecordCodec(table);
        List<Object[]> rows = jdbc.query("SELECT " + String.join(", ", selected(table)) + " FROM " + table.qualifiedName(),
                (rs, i) -> read(rs, table));
        rows.sort(keyOrder(table));
        for (Object[] row : rows) {
            out.write(codec.encode(row));
        }
        return rows.size();
    }

    public long count(Table table) {
        Long n = jdbc.queryForObject("SELECT count(*) FROM " + table.qualifiedName(), Long.class);
        return n == null ? 0 : n;
    }

    private static List<String> selected(Table table) {
        List<String> names = new ArrayList<>(table.columns().stream().map(Column::column).toList());
        if (!table.noColumn().isEmpty()) {
            names.add(FILLER_COLUMN);
        }
        return names;
    }

    private static String insert(Table table) {
        List<String> names = selected(table);
        return "INSERT INTO " + table.qualifiedName() + " (" + String.join(", ", names) + ") VALUES ("
                + String.join(", ", names.stream().map(x -> "?").toList()) + ")";
    }

    private static void bind(PreparedStatement ps, List<Column> cols, Object[] row) throws SQLException {
        for (int i = 0; i < row.length; i++) {
            Object v = row[i];
            if (i >= cols.size() || cols.get(i).bytes()) {
                ps.setBytes(i + 1, (byte[]) v);
            } else if (cols.get(i).numeric()) {
                if (v == null) {
                    ps.setNull(i + 1, Types.NUMERIC);
                } else {
                    ps.setBigDecimal(i + 1, (BigDecimal) v);
                }
            } else {
                ps.setString(i + 1, (String) v);
            }
        }
    }

    private static Object[] read(ResultSet rs, Table table) throws SQLException {
        List<Column> cols = table.columns();
        Object[] row = new Object[cols.size() + (table.noColumn().isEmpty() ? 0 : 1)];
        for (int i = 0; i < row.length; i++) {
            if (i >= cols.size() || cols.get(i).bytes()) {
                row[i] = rs.getBytes(i + 1);
            } else if (cols.get(i).numeric()) {
                row[i] = rs.getBigDecimal(i + 1);
            } else {
                row[i] = rs.getString(i + 1);
            }
        }
        return row;
    }

    private static Comparator<Object[]> keyOrder(Table table) {
        List<Integer> at = new ArrayList<>();
        List<KeyType> types = new ArrayList<>();
        for (String k : table.keyColumns()) {
            Column c = table.column(k);
            if (c.bytes()) {
                throw new IllegalStateException(table.qualifiedName() + ": key column " + k + " holds bytes; no comparator decided");
            }
            at.add(table.columns().indexOf(c));
            types.add(c.numeric() ? KeyType.NUMERIC : KeyType.CHARACTER);
        }
        KeyLayout layout = new KeyLayout(types);
        return (a, b) -> layout.compare(key(a, at, types), key(b, at, types));
    }

    private static List<Object> key(Object[] row, List<Integer> at, List<KeyType> types) {
        List<Object> key = new ArrayList<>();
        for (int i = 0; i < at.size(); i++) {
            Object v = row[at.get(i)];
            key.add(types.get(i) == KeyType.CHARACTER ? ColumnText.fromColumn((String) v) : v);
        }
        return key;
    }
}
