package org.carddemo.sharedcore.codec;

/**
 * Text of a character field as it is stored in a database column, and back.
 *
 * <p>A PostgreSQL text column cannot hold U+0000, which is what cp037 gives for X'00' (LOW-VALUES), and the legacy data
 * has such fields ({@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT}, loaded into the transaction master
 * by {@code legacy/app/jcl/TRANFILE.jcl:70-74}). In a column U+0000 is written as U+2400 (SYMBOL FOR NULL), which no
 * byte of a single-byte code page of this project decodes to, so the mapping is one to one (decision D15 of
 * decision-log.md). Every other character is stored as it is.
 */
public final class ColumnText {

    /** What U+0000 becomes in a column. */
    public static final char NUL_IN_COLUMN = '␀';

    private ColumnText() {
    }

    /** The decoded text of a field, as a column holds it. */
    public static String toColumn(String decoded) {
        if (decoded.indexOf(NUL_IN_COLUMN) >= 0) {
            throw new IllegalArgumentException("U+2400 cannot come from a single-byte code page: " + decoded);
        }
        return decoded.replace('\u0000', NUL_IN_COLUMN);
    }

    /** The text of a column, as the field decodes it. */
    public static String fromColumn(String column) {
        return column.replace(NUL_IN_COLUMN, '\u0000');
    }
}
