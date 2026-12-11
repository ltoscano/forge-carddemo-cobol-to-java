package org.carddemo.authorizations.data;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.batch.RecordLayout.Element;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * One segment type of DBPAUTP0 as its table of the loader holds it (migration {@code V6__ims_database_dbpautp0.sql},
 * {@code destination/loader/IMS.md}): the bytes of the segment (its I/O area, as the program reads it INTO and writes
 * it FROM) to the values of the columns, and back.
 *
 * <p>The columns are the elementary fields of the segment copybook, as {@link RecordLayout} of the shared core lays it
 * out ({@code data/layouts.json}), each named as the field in lower case with {@code _} for {@code -}
 * ({@code PA-ACCT-ID} is {@code pa_acct_id}); the test compares them with the map of the loader. The rules are those
 * the loader keeps (IMS.md, decisions IMS3 and D16): text in cp037 through {@link ColumnText}; a numeric field is a
 * value only if the codec writes that value back as the same bytes, otherwise its column is NULL and its bytes are in
 * {@code raw_numeric_bytes}, in offset order with the other such fields; FILLER in {@code filler_bytes}. Nothing is
 * repaired: a program that reads a segment gets its bytes, whatever they are.
 *
 * <p>The sequence field (ACCNTID, PAUT9CTS) is a column of its own ({@code accntid}, {@code paut9cts}, bytea), the
 * first bytes of the segment; the child's table also holds the key of its root ({@code accntid}).
 */
final class SegmentTable {

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final String FILLER = "FILLER";

    /** One elementary field and its column. */
    record Field(Element element, String column) {
    }

    private final String table;
    private final RecordLayout layout;
    private final List<Field> fields = new ArrayList<>();
    private final List<Element> filler = new ArrayList<>();

    /**
     * @param table  {@code schema.table}
     * @param layout the segment copybook, {@code CIPAUSMY:CIPAUSMY} or {@code CIPAUDTY:CIPAUDTY}
     */
    SegmentTable(String table, String layout) {
        this.table = table;
        this.layout = RecordLayout.of(layout);
        for (Element e : this.layout.elements()) {
            if (e.name().equals(FILLER)) {
                filler.add(e);
            } else {
                fields.add(new Field(e, e.name().toLowerCase(Locale.ROOT).replace('-', '_')));
            }
        }
    }

    String table() {
        return table;
    }

    /** The layout of the segment copybook. */
    RecordLayout layout() {
        return layout;
    }

    /** The length of the segment: 100 for PAUTSUM0, 200 for PAUTDTL1 ({@code DBPAUTP0.dbd:28}, {@code :36}). */
    int length() {
        return layout.length();
    }

    List<Field> fields() {
        return List.copyOf(fields);
    }

    /** The columns of the segment, in offset order, then {@code filler_bytes} if it has FILLER, then {@code raw_numeric_bytes}. */
    List<String> columns() {
        List<String> out = new ArrayList<>(fields.stream().map(Field::column).toList());
        if (!filler.isEmpty()) {
            out.add("filler_bytes");
        }
        out.add("raw_numeric_bytes");
        return out;
    }

    /** The values of {@link #columns()} for the bytes of a segment. */
    Object[] values(byte[] segment) {
        requireLength(segment);
        Object[] values = new Object[columns().size()];
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        int i = 0;
        for (Field f : fields) {
            Element e = f.element();
            byte[] b = Arrays.copyOfRange(segment, e.offset(), e.offset() + e.length());
            if (e.numeric()) {
                BigDecimal v = valueGivingBack(e.type(), b);
                if (v == null) {
                    raw.writeBytes(b);
                }
                values[i++] = v;
            } else {
                values[i++] = ColumnText.toColumn(Text.decode(b, CodePage.CP037));
            }
        }
        if (!filler.isEmpty()) {
            ByteArrayOutputStream fill = new ByteArrayOutputStream();
            for (Element e : filler) {
                fill.write(segment, e.offset(), e.length());
            }
            values[i++] = fill.toByteArray();
        }
        values[i] = raw.toByteArray();
        return values;
    }

    /** The bytes of the segment of a row selected with {@link #columns()} first, in that order. */
    byte[] segment(ResultSet rs) throws SQLException {
        byte[] segment = new byte[length()];
        byte[] raw = rs.getBytes(columns().size());
        int rawAt = 0;
        int i = 1;
        for (Field f : fields) {
            Element e = f.element();
            byte[] b;
            if (e.numeric()) {
                BigDecimal v = rs.getBigDecimal(i++);
                if (v == null) {
                    if (rawAt + e.length() > raw.length) {
                        throw new IllegalStateException(table + " field " + e.name() + ": null, and raw_numeric_bytes has no bytes left for it");
                    }
                    b = Arrays.copyOfRange(raw, rawAt, rawAt + e.length());
                    rawAt += e.length();
                } else {
                    b = CODEC.encode(e.type(), v);
                }
            } else {
                FieldType type = FieldType.alphanumeric(e.length(), false);
                b = Text.encode(ColumnText.fromColumn(rs.getString(i++)), type, CodePage.CP037);
            }
            System.arraycopy(b, 0, segment, e.offset(), e.length());
        }
        if (rawAt != raw.length) {
            throw new IllegalStateException(table + ": raw_numeric_bytes holds " + raw.length + " bytes, the null fields " + rawAt);
        }
        if (!filler.isEmpty()) {
            byte[] fill = rs.getBytes(i);
            int at = 0;
            for (Element e : filler) {
                System.arraycopy(fill, at, segment, e.offset(), e.length());
                at += e.length();
            }
            if (at != fill.length) {
                throw new IllegalStateException(table + ": " + fill.length + " filler bytes, the segment has " + at);
            }
        }
        return segment;
    }

    void requireLength(byte[] segment) {
        if (segment == null || segment.length != length()) {
            throw new IllegalArgumentException(table + ": a segment of " + length() + " bytes, not "
                    + (segment == null ? "none" : segment.length));
        }
    }

    /** The value of the field, if writing it back gives the same bytes; null otherwise (IMS.md, decision IMS3). */
    private static BigDecimal valueGivingBack(FieldType type, byte[] b) {
        if (!(CODEC.decode(type, b) instanceof Decoded.Valid v)) {
            return null;
        }
        try {
            return Arrays.equals(CODEC.encode(type, v.value()), b) ? v.value() : null;
        } catch (IllegalArgumentException doesNotFitThePicture) {
            return null;
        }
    }
}
