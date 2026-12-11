package org.carddemo.sharedcore.file.table;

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
import org.carddemo.sharedcore.codec.Picture;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.table.TableMap.Column;
import org.carddemo.sharedcore.file.table.TableMap.Range;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * One fixed-length record of a keyed file (the record of the copybook named by {@link Table#layout()}, as a sequential
 * file or a KSDS holds it) to the values of the columns of its table, and back, with the field codecs of the shared
 * core. Text in the code page of the data, cp037 (decision S8), stored with {@link ColumnText}; numbers as
 * {@link BigDecimal}; columns of type bytea as the bytes; the bytes without a column (FILLER) as one byte array, the
 * ranges in offset order (decision D16). The columns and the FILLER ranges must cover the record exactly once.
 *
 * <p>Invalid numeric data is never repaired: a numeric field that holds LOW-VALUES and nothing else becomes null, which
 * only a column made nullable by a decision accepts (D15; the last record of
 * {@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT}); any other bytes that are not a number are refused.
 * Moved from the loader (issue #176, decision JRR1): the record REPRO copies between a KSDS and a sequential file.
 */
public final class RecordCodec {

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    private final Table table;
    private final List<FieldType> types = new ArrayList<>();

    public RecordCodec(Table table) {
        this.table = table;
        for (Column c : table.columns()) {
            types.add(c.numeric() ? numericType(c) : null);
        }
        checkCoverage();
    }

    /** The values of the columns, in the order of the map, followed by the bytes without a column (if any). */
    public Object[] decode(byte[] record, long recordNumber) {
        if (record.length != table.recordLength()) {
            throw new IllegalArgumentException(table.qualifiedName() + " record " + recordNumber + ": " + record.length
                    + " bytes, the record has " + table.recordLength());
        }
        List<Column> cols = table.columns();
        Object[] values = new Object[cols.size() + (table.noColumn().isEmpty() ? 0 : 1)];
        for (int i = 0; i < cols.size(); i++) {
            Column c = cols.get(i);
            byte[] b = Arrays.copyOfRange(record, c.offset(), c.offset() + c.length());
            if (c.bytes()) {
                values[i] = b;
            } else if (c.numeric()) {
                values[i] = switch (CODEC.decode(types.get(i), b)) {
                    case Decoded.Valid v -> v.value();
                    case Decoded.Invalid inv when lowValues(b) -> null;
                    case Decoded.Invalid inv -> throw new IllegalArgumentException(table.qualifiedName() + " record "
                            + recordNumber + " field " + c.field() + ": not a number (" + inv + ")");
                };
            } else {
                values[i] = ColumnText.toColumn(Text.decode(b, CodePage.CP037));
            }
        }
        if (!table.noColumn().isEmpty()) {
            ByteArrayOutputStream filler = new ByteArrayOutputStream();
            for (Range r : table.noColumn()) {
                filler.write(record, r.offset(), r.length());
            }
            values[cols.size()] = filler.toByteArray();
        }
        return values;
    }

    /** The record from the values of its columns (same order as {@link #decode}). */
    public byte[] encode(Object[] values) {
        byte[] record = new byte[table.recordLength()];
        List<Column> cols = table.columns();
        for (int i = 0; i < cols.size(); i++) {
            Column c = cols.get(i);
            byte[] b;
            if (c.bytes()) {
                b = (byte[]) values[i];
            } else if (c.numeric()) {
                b = values[i] == null ? new byte[c.length()] : CODEC.encode(types.get(i), (BigDecimal) values[i]);
            } else {
                String text = ColumnText.fromColumn((String) values[i]);
                b = Text.encode(text, FieldType.alphanumeric(c.length(), false), CodePage.CP037);
            }
            put(record, c.offset(), c.length(), b, c.field());
        }
        if (!table.noColumn().isEmpty()) {
            byte[] filler = (byte[]) values[cols.size()];
            int at = 0;
            for (Range r : table.noColumn()) {
                put(record, r.offset(), r.length(), Arrays.copyOfRange(filler, at, at + r.length()), r.field());
                at += r.length();
            }
            if (at != filler.length) {
                throw new IllegalArgumentException(table.qualifiedName() + ": " + filler.length + " filler bytes, the record has " + at);
            }
        }
        return record;
    }

    public Table table() {
        return table;
    }

    private void put(byte[] record, int offset, int length, byte[] b, String field) {
        if (b.length != length) {
            throw new IllegalArgumentException(table.qualifiedName() + " field " + field + ": " + b.length + " bytes for " + length);
        }
        System.arraycopy(b, 0, record, offset, length);
    }

    private static boolean lowValues(byte[] b) {
        for (byte x : b) {
            if (x != 0) {
                return false;
            }
        }
        return true;
    }

    /** The field type of a numeric column, for the codec; refuses a storage or a sign the codec does not handle. */
    public static FieldType numericType(Column c) {
        Usage usage = switch (c.kind()) {
            case "zoned" -> Usage.DISPLAY;
            case "packed" -> Usage.COMP_3;
            case "binary" -> Usage.COMP;
            case "comp5" -> Usage.COMP_5;
            default -> throw new IllegalArgumentException("column " + c.column() + ": numeric type for kind " + c.kind());
        };
        if (usage == Usage.DISPLAY && c.signed() && c.sign() != null && !c.sign().equals("trailing")) {
            throw new IllegalArgumentException("column " + c.column() + ": sign " + c.sign() + " is not handled by the codec");
        }
        FieldType t = new FieldType(new Picture(false, c.digits(), c.digits(), c.scale(), c.signed()), usage, false);
        if (t.byteLength() != c.length()) {
            throw new IllegalArgumentException("column " + c.column() + ": codec length " + t.byteLength() + ", map length " + c.length());
        }
        return t;
    }

    /** The columns and the bytes without a column cover the record exactly once. */
    private void checkCoverage() {
        int[] owner = new int[table.recordLength()];
        List<int[]> ranges = new ArrayList<>();
        table.columns().forEach(c -> ranges.add(new int[] {c.offset(), c.length()}));
        table.noColumn().forEach(r -> ranges.add(new int[] {r.offset(), r.length()}));
        for (int[] r : ranges) {
            for (int i = r[0]; i < r[0] + r[1]; i++) {
                if (i >= owner.length || owner[i]++ > 0) {
                    throw new IllegalStateException(table.qualifiedName() + ": byte " + i + " is covered twice or outside the record");
                }
            }
        }
        for (int i = 0; i < owner.length; i++) {
            if (owner[i] == 0) {
                throw new IllegalStateException(table.qualifiedName() + ": byte " + i + " has neither a column nor a filler range");
            }
        }
    }
}
