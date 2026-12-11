package org.carddemo.loader;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.table.RecordCodec;
import org.carddemo.sharedcore.file.table.TableMap.Column;
import org.carddemo.sharedcore.file.table.TableMap.Range;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * One segment of the IMS database DBPAUTP0 to the values of its columns, and back (map: {@code /dbpautp0.json}, the
 * segment copybooks as {@code data/layouts.json} reads them).
 *
 * <p>As {@link RecordCodec} for text (cp037, {@link ColumnText}) and FILLER (one byte array, decision D16). Numeric
 * fields differ, because a segment of the sample holds fields that are not values of their picture (destination/
 * loader/IMS.md): a numeric field becomes a {@link BigDecimal} only if the codec writes that value back as the same
 * bytes; otherwise its column is null and its bytes go, in offset order with the other such fields, into
 * {@code raw_numeric_bytes}. Nothing is repaired and nothing is refused: every segment is carried as it is.
 *
 * <p>Values, in order: the columns of the map, then {@code filler_bytes} (if the segment has FILLER), then
 * {@code raw_numeric_bytes}.
 */
public final class SegmentCodec {

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    private final Table table;
    private final List<FieldType> types = new ArrayList<>();

    public SegmentCodec(Table table) {
        new RecordCodec(table); // the columns and the FILLER ranges cover the segment exactly once
        this.table = table;
        for (Column c : table.columns()) {
            types.add(c.numeric() ? RecordCodec.numericType(c) : null);
        }
    }

    public Table table() {
        return table;
    }

    /** Number of values {@link #decode} gives and {@link #encode} takes. */
    public int width() {
        return table.columns().size() + (table.noColumn().isEmpty() ? 0 : 1) + 1;
    }

    public Object[] decode(byte[] segment) {
        if (segment.length != table.recordLength()) {
            throw new IllegalArgumentException(table.table() + ": " + segment.length + " bytes, the segment has " + table.recordLength());
        }
        List<Column> cols = table.columns();
        Object[] values = new Object[width()];
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        for (int i = 0; i < cols.size(); i++) {
            Column c = cols.get(i);
            byte[] b = Arrays.copyOfRange(segment, c.offset(), c.offset() + c.length());
            if (c.numeric()) {
                BigDecimal v = valueGivingBack(types.get(i), b);
                if (v == null) {
                    raw.writeBytes(b);
                }
                values[i] = v;
            } else {
                values[i] = ColumnText.toColumn(Text.decode(b, CodePage.CP037));
            }
        }
        int at = cols.size();
        if (!table.noColumn().isEmpty()) {
            ByteArrayOutputStream filler = new ByteArrayOutputStream();
            for (Range r : table.noColumn()) {
                filler.write(segment, r.offset(), r.length());
            }
            values[at++] = filler.toByteArray();
        }
        values[at] = raw.toByteArray();
        return values;
    }

    public byte[] encode(Object[] values) {
        if (values.length != width()) {
            throw new IllegalArgumentException(table.table() + ": " + values.length + " values, the segment has " + width());
        }
        byte[] segment = new byte[table.recordLength()];
        List<Column> cols = table.columns();
        byte[] raw = (byte[]) values[values.length - 1];
        int rawAt = 0;
        for (int i = 0; i < cols.size(); i++) {
            Column c = cols.get(i);
            byte[] b;
            if (c.numeric() && values[i] == null) {
                if (rawAt + c.length() > raw.length) {
                    throw new IllegalArgumentException(table.table() + " field " + c.field() + ": null, and raw_numeric_bytes has no bytes left for it");
                }
                b = Arrays.copyOfRange(raw, rawAt, rawAt + c.length());
                rawAt += c.length();
            } else if (c.numeric()) {
                b = CODEC.encode(types.get(i), (BigDecimal) values[i]);
            } else {
                b = Text.encode(ColumnText.fromColumn((String) values[i]), FieldType.alphanumeric(c.length(), false), CodePage.CP037);
            }
            put(segment, c.offset(), c.length(), b, c.field());
        }
        if (rawAt != raw.length) {
            throw new IllegalArgumentException(table.table() + ": raw_numeric_bytes holds " + raw.length + " bytes, the null fields " + rawAt);
        }
        if (!table.noColumn().isEmpty()) {
            byte[] filler = (byte[]) values[cols.size()];
            int at = 0;
            for (Range r : table.noColumn()) {
                if (at + r.length() > filler.length) {
                    throw new IllegalArgumentException(table.table() + ": " + filler.length + " filler bytes, too few");
                }
                put(segment, r.offset(), r.length(), Arrays.copyOfRange(filler, at, at + r.length()), r.field());
                at += r.length();
            }
            if (at != filler.length) {
                throw new IllegalArgumentException(table.table() + ": " + filler.length + " filler bytes, the segment has " + at);
            }
        }
        return segment;
    }

    /** The value of the field, if writing it back gives the same bytes; null otherwise. */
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

    private void put(byte[] segment, int offset, int length, byte[] b, String field) {
        if (b.length != length) {
            throw new IllegalArgumentException(table.table() + " field " + field + ": " + b.length + " bytes for " + length);
        }
        System.arraycopy(b, 0, segment, offset, length);
    }
}
