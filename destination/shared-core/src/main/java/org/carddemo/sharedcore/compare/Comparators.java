package org.carddemo.sharedcore.compare;

import java.math.BigDecimal;
import java.util.Comparator;
import org.carddemo.sharedcore.codec.CodePage;

/**
 * The only comparisons of keys and sort fields in the project (rule collation-in-core forbids String.compareTo
 * elsewhere). Character data compares in EBCDIC cp037 byte order: letters before digits, lower case before upper
 * case, space first ({@code legacy/app/jcl/PRTCATBL.jcl:47-52} sorts CH fields this way on the mainframe). Expected
 * orders come from executing COBOL with an EBCDIC collating sequence (vectors/collation.txt).
 */
public final class Comparators {

    /** Code page of the data (decision S8). */
    public static final CodePage EBCDIC = CodePage.CP037;

    private static final Comparator<String> CHARACTERS = Comparators::compareCharacters;
    private static final Comparator<BigDecimal> NUMERIC = BigDecimal::compareTo;
    private static final Comparator<byte[]> BYTES = Comparators::compareBytes;

    private Comparators() {
    }

    /** Character data in EBCDIC order; values of different lengths compare as if the shorter were padded with spaces. */
    public static Comparator<String> characters() {
        return CHARACTERS;
    }

    /** Numeric data by value: 1.50 equals 1.5, -5 is less than 3. */
    public static Comparator<BigDecimal> numeric() {
        return NUMERIC;
    }

    /** Raw EBCDIC bytes of a key, unsigned, left to right. */
    public static Comparator<byte[]> bytes() {
        return BYTES;
    }

    private static int compareCharacters(String a, String b) {
        int n = Math.max(a.length(), b.length());
        byte[] x = EBCDIC.encode(pad(a, n));
        byte[] y = EBCDIC.encode(pad(b, n));
        return compareBytes(x, y);
    }

    private static int compareBytes(byte[] x, byte[] y) {
        int n = Math.min(x.length, y.length);
        for (int i = 0; i < n; i++) {
            int d = (x[i] & 0xff) - (y[i] & 0xff);
            if (d != 0) {
                return d;
            }
        }
        return x.length - y.length;
    }

    private static String pad(String s, int n) {
        return s.length() >= n ? s : s + " ".repeat(n - s.length());
    }
}
