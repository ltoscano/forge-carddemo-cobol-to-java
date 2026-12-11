package org.carddemo.sharedcore.file.table;

import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.compare.Comparators;

/**
 * The order of {@link Comparators#characters()} (cp037 bytes, decision S3), written as a PostgreSQL expression, so
 * that a browse can be positioned and ordered by the database. The columns are {@code COLLATE "C"}: they compare by
 * code point, that is in ASCII order, where digits come before letters; EBCDIC puts letters first
 * ({@code legacy/app/jcl/PRTCATBL.jcl:47-52} sorts CH fields in EBCDIC on the mainframe).
 *
 * <p>The expression maps every character a column can hold (the 256 characters of the code page, U+0000 as
 * {@link ColumnText} stores it) to the character U+0100 + its EBCDIC byte, and compares the result with
 * {@code COLLATE "C"}: code-point order of the mapped text is then the byte order of the EBCDIC key. The value is
 * padded to the length of the key first, because a {@code char(n)} column loses its trailing spaces when it becomes
 * text, and a key compares as if padded with spaces. No index serves the expression (decision K2): one query per
 * read stays correct on a file of any size, and an expression index would be a migration of the loader.
 * {@code KeyedTableIT} compares this order with the comparator of the core on every byte.
 */
public final class EbcdicOrder {

    private static final String FROM;
    private static final String TO;

    static {
        StringBuilder from = new StringBuilder();
        StringBuilder to = new StringBuilder();
        for (int b = 0; b < 256; b++) {
            from.append(ColumnText.toColumn(Comparators.EBCDIC.decode(new byte[] {(byte) b})));
            to.append((char) (0x100 + b));
        }
        FROM = literal(from.toString());
        TO = literal(to.toString());
    }

    private EbcdicOrder() {
    }

    /** The sort key of a character column or parameter of {@code length} characters, as an SQL expression. */
    public static String of(String expression, int length) {
        return "(translate(rpad((" + expression + ")::text, " + length + "), " + FROM + ", " + TO + ") COLLATE \"C\")";
    }

    private static String literal(String s) {
        return "'" + s.replace("'", "''") + "'";
    }
}
