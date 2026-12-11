package org.carddemo.loader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableMap.Column;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The IMS database DBPAUTP0 (two segment types, migration V6) loaded from the file its HD reorganization unload
 * writes, and unloaded back into that file (destination/loader/IMS.md).
 *
 * <p>The file ({@code legacy/app/app-authorization-ims-db2-mq/jcl/DBPAUTP0.jcl:7-19}: program DFSURGU0, RECFM=VB) is
 * a sequence of variable-length records, each starting with its record descriptor word (2 bytes length, 2 bytes
 * zero). The first record is a header and the last a statistics trailer (segment code 0); every other record is
 * one segment, in hierarchical order (a root, then its children):
 *
 * <pre>
 *   0   4  record descriptor word
 *   4   1  segment code (1 PAUTSUM0, 2 PAUTDTL1: the order of the SEGM statements, DBPAUTP0.dbd:28, :36)
 *   8   2  length of the segment data (100, 200)
 *  10   8  segment name
 *  39   n  the segment
 *  39+n 1  one more byte
 * </pre>
 *
 * The other bytes (4 to 38 and the last) are not interpreted; they are kept in {@code unload_bytes}, as are the
 * header and the trailer in {@code dbpautp0_unload_control}, so that the unload gives the file back.
 */
public final class ImsDatabaseLoader {

    /** The sample of the legacy, relative to the legacy tree. */
    public static final String SAMPLE = "app/app-authorization-ims-db2-mq/data/EBCDIC/AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat";
    public static final String DATABASE = "DBPAUTP0";

    static final int PREFIX = 35;
    static final int SUFFIX = 1;
    static final String ROOT = "pautsum0";
    static final String CHILD = "pautdtl1";
    static final String CONTROL = "authorizations.dbpautp0_unload_control";
    /** Sequence fields: ACCNTID (DBPAUTP0.dbd:30, START=1 BYTES=6), PAUT9CTS (DBPAUTP0.dbd:37, START=1 BYTES=8). */
    static final int ROOT_KEY_LENGTH = 6;
    static final int CHILD_KEY_LENGTH = 8;

    private final JdbcTemplate jdbc;
    private final SegmentCodec root;
    private final SegmentCodec child;

    public ImsDatabaseLoader(JdbcTemplate jdbc, TableMap segments) {
        this.jdbc = jdbc;
        this.root = new SegmentCodec(segments.table("authorizations." + ROOT));
        this.child = new SegmentCodec(segments.table("authorizations." + CHILD));
    }

    public static TableMap segmentMap() {
        try (InputStream in = ImsDatabaseLoader.class.getResourceAsStream("/dbpautp0.json")) {
            if (in == null) {
                throw new IllegalStateException("resource /dbpautp0.json not found");
            }
            return TableMap.parse(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT count(*) FROM authorizations." + ROOT, Long.class);
        return n == null ? 0 : n;
    }

    /** What was loaded: roots, children. */
    public record Loaded(int roots, int children) {
    }

    /** Inserts every segment of the unload file, and its header and trailer. */
    public Loaded load(Path file) throws IOException {
        List<byte[]> records = records(Files.readAllBytes(file), file);
        if (records.size() < 2 || code(records.getFirst()) != 0 || code(records.getLast()) != 0) {
            throw new IllegalArgumentException(file + ": the first and the last record must be the header and the trailer (segment code 0)");
        }
        List<Object[]> roots = new ArrayList<>();
        List<Object[]> children = new ArrayList<>();
        byte[] parent = null;
        for (int i = 1; i < records.size() - 1; i++) {
            byte[] r = records.get(i);
            int code = code(r);
            if (code == 1) {
                byte[] segment = segment(r, root, i);
                parent = Arrays.copyOf(segment, ROOT_KEY_LENGTH);
                roots.add(row(parent, null, root.decode(segment), unloadBytes(r, segment.length)));
            } else if (code == 2) {
                if (parent == null) {
                    throw new IllegalArgumentException(file + " record " + (i + 1) + ": a PAUTDTL1 segment before any root");
                }
                byte[] segment = segment(r, child, i);
                children.add(row(parent, Arrays.copyOf(segment, CHILD_KEY_LENGTH), child.decode(segment), unloadBytes(r, segment.length)));
            } else {
                throw new IllegalArgumentException(file + " record " + (i + 1) + ": segment code " + code);
            }
        }
        jdbc.update("INSERT INTO " + CONTROL + " (record_kind, record) VALUES ('header', ?), ('trailer', ?)",
                records.getFirst(), records.getLast());
        insert(root, false, roots);
        insert(child, true, children);
        return new Loaded(roots.size(), children.size());
    }

    /** Writes the database as its unload file: header, each root in key order followed by its children, trailer. */
    public Loaded unload(OutputStream out) throws IOException {
        Map<String, byte[]> control = new LinkedHashMap<>();
        jdbc.query("SELECT record_kind, record FROM " + CONTROL, (rs, n) -> Map.entry(rs.getString(1), rs.getBytes(2)))
                .forEach(e -> control.put(e.getKey(), e.getValue()));
        if (!control.containsKey("header") || !control.containsKey("trailer")) {
            throw new IllegalStateException(CONTROL + " has no header or no trailer: the database was not loaded from an unload file");
        }
        List<Stored> roots = read(root, false);
        List<Stored> children = read(child, true);
        Comparator<byte[]> bytes = Comparators.bytes();
        roots.sort((a, b) -> bytes.compare(a.parent, b.parent));
        children.sort((a, b) -> {
            int c = bytes.compare(a.parent, b.parent);
            return c != 0 ? c : bytes.compare(a.key, b.key);
        });
        out.write(control.get("header"));
        int next = 0;
        for (Stored r : roots) {
            out.write(record(r, root, 1, ROOT_KEY_LENGTH, r.parent));
            while (next < children.size() && Arrays.equals(children.get(next).parent, r.parent)) {
                Stored c = children.get(next++);
                out.write(record(c, child, 2, CHILD_KEY_LENGTH, c.key));
            }
        }
        if (next != children.size()) {
            throw new IllegalStateException(CHILD + ": " + (children.size() - next) + " segments without a root");
        }
        out.write(control.get("trailer"));
        return new Loaded(roots.size(), children.size());
    }

    // --- the file

    private static List<byte[]> records(byte[] data, Path file) {
        List<byte[]> records = new ArrayList<>();
        int at = 0;
        while (at < data.length) {
            if (at + 4 > data.length) {
                throw new IllegalArgumentException(file + " at byte " + at + ": a record descriptor word is cut");
            }
            int length = (data[at] & 0xff) << 8 | data[at + 1] & 0xff;
            if (length < 4 || at + length > data.length || data[at + 2] != 0 || data[at + 3] != 0) {
                throw new IllegalArgumentException(file + " at byte " + at + ": invalid record descriptor word");
            }
            records.add(Arrays.copyOfRange(data, at, at + length));
            at += length;
        }
        return records;
    }

    private static int code(byte[] record) {
        if (record.length < 5) {
            throw new IllegalArgumentException("a record of " + record.length + " bytes has no segment code");
        }
        return record[4] & 0xff;
    }

    /** The segment data of a segment record, after checking its name, length and record length. */
    private static byte[] segment(byte[] record, SegmentCodec codec, int index) {
        int n = codec.table().recordLength();
        String name = codec.table().table().toUpperCase();
        String found = record.length >= 18 ? CodePage.CP037.decode(Arrays.copyOfRange(record, 10, 18)) : "";
        int length = record.length >= 10 ? (record[8] & 0xff) << 8 | record[9] & 0xff : -1;
        if (!found.equals(name) || length != n || record.length != 4 + PREFIX + n + SUFFIX) {
            throw new IllegalArgumentException("record " + (index + 1) + ": segment code " + code(record) + " should be " + name
                    + " of " + n + " bytes in a record of " + (4 + PREFIX + n + SUFFIX) + "; found " + found + ", " + length
                    + ", " + record.length);
        }
        return Arrays.copyOfRange(record, 4 + PREFIX, 4 + PREFIX + n);
    }

    private static byte[] unloadBytes(byte[] record, int segmentLength) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(record, 4, PREFIX);
        b.write(record, 4 + PREFIX + segmentLength, SUFFIX);
        return b.toByteArray();
    }

    private static byte[] record(Stored s, SegmentCodec codec, int code, int keyLength, byte[] key) {
        byte[] segment = codec.encode(s.values);
        if (!Arrays.equals(Arrays.copyOf(segment, keyLength), key)) {
            throw new IllegalStateException(codec.table().table() + ": the sequence field column and the segment's own bytes differ");
        }
        if (s.unloadBytes == null) {
            throw new IllegalStateException(codec.table().table() + ": a segment with no unload_bytes (not loaded from an unload file); "
                    + "the bytes of its unload record are not decided");
        }
        if (s.unloadBytes.length != PREFIX + SUFFIX || s.unloadBytes[0] != code) {
            throw new IllegalStateException(codec.table().table() + ": unload_bytes of " + s.unloadBytes.length + " bytes, segment code " + s.unloadBytes[0]);
        }
        int length = 4 + PREFIX + segment.length + SUFFIX;
        byte[] r = new byte[length];
        r[0] = (byte) (length >> 8);
        r[1] = (byte) length;
        System.arraycopy(s.unloadBytes, 0, r, 4, PREFIX);
        System.arraycopy(segment, 0, r, 4 + PREFIX, segment.length);
        System.arraycopy(s.unloadBytes, PREFIX, r, 4 + PREFIX + segment.length, SUFFIX);
        return r;
    }

    // --- the tables

    /** A row as stored: parent key (the root's own key for a root), sequence field (children), segment values. */
    private record Stored(byte[] parent, byte[] key, Object[] values, byte[] unloadBytes) {
    }

    private static Object[] row(byte[] parent, byte[] key, Object[] values, byte[] unloadBytes) {
        List<Object> row = new ArrayList<>();
        row.add(parent);
        if (key != null) {
            row.add(key);
        }
        row.addAll(Arrays.asList(values));
        row.add(unloadBytes);
        return row.toArray();
    }

    private static List<String> columns(SegmentCodec codec, boolean isChild) {
        List<String> names = new ArrayList<>();
        names.add("accntid");
        if (isChild) {
            names.add("paut9cts");
        }
        codec.table().columns().forEach(c -> names.add(c.column()));
        if (!codec.table().noColumn().isEmpty()) {
            names.add(TableRecords.FILLER_COLUMN);
        }
        names.add("raw_numeric_bytes");
        names.add("unload_bytes");
        return names;
    }

    private void insert(SegmentCodec codec, boolean isChild, List<Object[]> rows) {
        List<String> names = columns(codec, isChild);
        String sql = "INSERT INTO " + codec.table().qualifiedName() + " (" + String.join(", ", names) + ") VALUES ("
                + String.join(", ", names.stream().map(x -> "?").toList()) + ")";
        int first = isChild ? 2 : 1;
        List<Column> cols = codec.table().columns();
        jdbc.batchUpdate(sql, rows, 500, (PreparedStatement ps, Object[] row) -> {
            for (int i = 0; i < row.length; i++) {
                int c = i - first;
                Object v = row[i];
                if (c >= 0 && c < cols.size() && cols.get(c).numeric()) {
                    if (v == null) {
                        ps.setNull(i + 1, Types.NUMERIC);
                    } else {
                        ps.setBigDecimal(i + 1, (BigDecimal) v);
                    }
                } else if (c >= 0 && c < cols.size()) {
                    ps.setString(i + 1, (String) v);
                } else {
                    ps.setBytes(i + 1, (byte[]) v);
                }
            }
        });
    }

    private List<Stored> read(SegmentCodec codec, boolean isChild) {
        List<String> names = columns(codec, isChild);
        int first = isChild ? 2 : 1;
        List<Column> cols = codec.table().columns();
        return new ArrayList<>(jdbc.query("SELECT " + String.join(", ", names) + " FROM " + codec.table().qualifiedName(), (rs, n) -> {
            Object[] values = new Object[codec.width()];
            for (int i = 0; i < values.length; i++) {
                int at = first + i + 1;
                if (i < cols.size() && cols.get(i).numeric()) {
                    values[i] = rs.getBigDecimal(at);
                } else if (i < cols.size()) {
                    values[i] = rs.getString(at);
                } else {
                    values[i] = rs.getBytes(at);
                }
            }
            return new Stored(rs.getBytes(1), isChild ? rs.getBytes(2) : null, values, rs.getBytes(names.size()));
        }));
    }
}
