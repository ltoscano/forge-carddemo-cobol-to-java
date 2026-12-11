package org.carddemo.sharedcore.file.table;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.compare.KeyLayout;
import org.carddemo.sharedcore.compare.KeyType;

/**
 * The key of a keyed file (the primary key of a KSDS, or the key of an alternate index) as the columns of a table
 * of the loader hold it, and how a key the program gives (RIDFLD, RECORD KEY) becomes the values of those columns.
 *
 * <p>A VSAM key is a run of bytes compared left to right. Its fields are fixed-length, so byte order is the order of
 * the fields one after the other, each in its own order (decision S3): a character field in EBCDIC order
 * ({@link EbcdicOrder}), an unsigned numeric field (zoned DISPLAY, or binary COMP) by value, because the bytes of
 * an unsigned zoned or binary number grow with its value. Every numeric key field of the legacy is unsigned
 * ({@code data/tables.json}, {@code "signed": false} on every key column), and a negative value is refused here
 * rather than ordered wrongly. A key of several fields, such as TRAN-CAT-KEY
 * ({@code legacy/app/cpy/CVTRA01Y.cpy:5-8}: account 9(11), type X(2), category 9(4)), is several {@link Part}s.
 *
 * <p>A character value shorter than its field is padded with spaces, as RIDFLD with KEYLENGTH is
 * ({@code legacy/app/cbl/COUSR00C.cbl:588-591}) and as a MOVE to a PIC X field pads; a longer one is refused,
 * because a translated program must truncate where its COBOL moved, not here.
 *
 * @param <K>     the key as the program holds it: {@code String} for one character field, {@code Long} for one
 *                numeric field, any type for several fields
 * @param type    the class of {@code K}, checked by {@link KeyedTable#alternatePath}
 * @param parts   the fields of the key, in key order
 * @param toParts a key to the values of its parts, in the same order: a {@code String} for a character part, a
 *                {@code Number} for a numeric part
 */
public record TableKey<K>(Class<K> type, List<Part> parts, Function<K, List<?>> toParts) {

    public TableKey {
        parts = List.copyOf(parts);
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("a key has at least one part");
        }
    }

    /** A key of one character field, {@code char(length) COLLATE "C"}: CARD-NUM, SEC-USR-ID, TRAN-ID. */
    public static TableKey<String> character(String column, int length) {
        return new TableKey<>(String.class, List.of(Part.character(column, length)), List::of);
    }

    /** A key of one unsigned numeric field of {@code digits} digits, {@code numeric(digits)}: ACCT-ID, CUST-ID. */
    public static TableKey<Long> numeric(String column, int digits) {
        return new TableKey<>(Long.class, List.of(Part.numeric(column, digits)), List::of);
    }

    /** A key of several fields, for example the record {@code K} a context writes for TRAN-CAT-KEY. */
    public static <K> TableKey<K> of(Class<K> type, Function<K, List<?>> toParts, Part... parts) {
        return new TableKey<>(type, List.of(parts), toParts);
    }

    /**
     * One field of a key.
     *
     * @param column the column that holds it
     * @param type   how it compares
     * @param length characters of a character field, digits of a numeric field
     */
    public record Part(String column, KeyType type, int length) {

        public static Part character(String column, int length) {
            return new Part(column, KeyType.CHARACTER, length);
        }

        public static Part numeric(String column, int digits) {
            return new Part(column, KeyType.NUMERIC, digits);
        }

        /** The value of this part of a key, padded or checked: a {@code String} of {@code length}, or a {@link BigDecimal}. */
        Object normalize(Object value) {
            if (value == null) {
                throw new IllegalArgumentException(column + ": a key has no null part");
            }
            if (type == KeyType.CHARACTER) {
                if (!(value instanceof String s)) {
                    throw new IllegalArgumentException(column + " is a character field, not " + value.getClass().getName());
                }
                if (s.length() > length) {
                    throw new IllegalArgumentException(column + " has " + length + " characters, the key " + s.length());
                }
                return s.length() == length ? s : s + " ".repeat(length - s.length());
            }
            BigDecimal n = switch (value) {
                case BigDecimal d -> d;
                case BigInteger i -> new BigDecimal(i);
                case Long l -> BigDecimal.valueOf(l);
                case Integer i -> BigDecimal.valueOf(i);
                default -> throw new IllegalArgumentException(column + " is a numeric field, not " + value.getClass().getName());
            };
            if (n.signum() < 0 || n.stripTrailingZeros().scale() > 0 || n.precision() - n.scale() > length) {
                throw new IllegalArgumentException(column + " holds an unsigned whole number of " + length + " digits, not " + n);
            }
            return n;
        }

        /** The value as the column holds it, for a parameter: text through {@link ColumnText}. */
        Object toColumn(Object normalized) {
            return normalized instanceof String s ? ColumnText.toColumn(s) : normalized;
        }

        /** The sort key of the column, in the order of the legacy key. */
        String orderOfColumn() {
            return type == KeyType.CHARACTER ? EbcdicOrder.of(column, length) : column;
        }

        /** The sort key of a parameter holding a value as the column holds it. */
        String orderOfParameter() {
            return type == KeyType.CHARACTER ? EbcdicOrder.of("?", length) : "?";
        }

        /** The column equal to a parameter (a character key compares as {@code char(n)}: trailing spaces do not count). */
        String equalToParameter() {
            return column + (type == KeyType.CHARACTER ? " = CAST(? AS char(" + length + "))" : " = ?");
        }

        /** The value of the column in a row, as the column holds it (a position of a browse). */
        Object fromRow(ResultSet rs) throws SQLException {
            return type == KeyType.CHARACTER ? rs.getString(column) : rs.getBigDecimal(column);
        }
    }

    /** The parts of a key, normalized: what {@link #layout()} compares. */
    List<Object> normalize(K key) {
        List<?> values = toParts.apply(key);
        if (values.size() != parts.size()) {
            throw new IllegalArgumentException("a key of " + columns() + " has " + parts.size() + " parts, not " + values.size());
        }
        List<Object> out = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            out.add(parts.get(i).normalize(values.get(i)));
        }
        return out;
    }

    /**
     * Whether a key is HIGH-VALUES in every byte (X'FF' over its whole length: {@link Text#isHighValues} on every
     * part), the special key with which STARTBR positions a browse at the end of the file ({@link TableBrowse}). Only a
     * key of character parts can be: a numeric part holds a number, and no number is X'FF' bytes.
     */
    boolean isHighValues(K key) {
        List<Object> n = normalize(key);
        for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i).type() != KeyType.CHARACTER || !Text.isHighValues((String) n.get(i))) {
                return false;
            }
        }
        return true;
    }

    /** The parts of a key as the columns hold them, for the parameters of a statement. */
    List<Object> toColumns(K key) {
        List<Object> n = normalize(key);
        List<Object> out = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            out.add(parts.get(i).toColumn(n.get(i)));
        }
        return out;
    }

    /** How two normalized keys compare: part by part, each with the comparator of its type (the core's). */
    KeyLayout layout() {
        return new KeyLayout(parts.stream().map(Part::type).toList());
    }

    List<String> columns() {
        return parts.stream().map(Part::column).toList();
    }

    /** {@code a = ? AND b = ?}: the row whose key is the parameters. */
    String equalToParameters() {
        return String.join(" AND ", parts.stream().map(Part::equalToParameter).toList());
    }

    List<String> orderOfColumns() {
        return parts.stream().map(Part::orderOfColumn).toList();
    }

    List<String> orderOfParameters() {
        return parts.stream().map(Part::orderOfParameter).toList();
    }

    /** The key of a row, as the columns hold it. */
    List<Object> fromRow(ResultSet rs) throws SQLException {
        List<Object> out = new ArrayList<>();
        for (Part p : parts) {
            out.add(p.fromRow(rs));
        }
        return out;
    }
}
