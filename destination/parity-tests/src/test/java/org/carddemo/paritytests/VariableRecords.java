package org.carddemo.paritytests;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.carddemo.sharedcore.codec.CodePage;

/**
 * Variable-length sequential files (decision P5). The destination writes them as z/OS does: each record preceded by
 * its RDW (2 bytes big-endian, the record length plus 4, then 2 zero bytes), data in code page 037. The recording
 * keeps the file as the reference runtime wrote it ({@code as_is}, decisions R6 and M27): a 4-byte prefix (the
 * record length, 2 bytes big-endian, then 2 zero bytes) and the data in the code page of the run. The two are
 * compared record by record, as text: same number of records, same length, same characters.
 */
final class VariableRecords {

    private VariableRecords() {
    }

    /** The records of the recorded file, as text of the run (each byte through the reference's table, ISO-8859-1). */
    static List<String> ofRecording(byte[] file) {
        return split(file, 0, b -> new String(b, java.nio.charset.StandardCharsets.ISO_8859_1));
    }

    /** The records of a destination file, as text: each byte through the reference's table from cp037 ({@link Native}). */
    static List<String> ofDestination(byte[] file) {
        return split(file, 4, Native::fromEbcdic);
    }

    /** The recorded file in the destination's format (RDW, cp037): what a faithful translation writes. */
    static byte[] recordingAsDestination(byte[] recorded) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (String r : ofRecording(recorded)) {
            int n = r.length() + 4;
            out.write(n >> 8);
            out.write(n & 0xff);
            out.write(0);
            out.write(0);
            out.writeBytes(Native.toEbcdic(r));
        }
        return out.toByteArray();
    }

    private static List<String> split(byte[] file, int lengthIncludes, java.util.function.Function<byte[], String> text) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < file.length) {
            if (i + 4 > file.length) {
                throw new IllegalArgumentException("record prefix cut at byte " + i);
            }
            int n = ((file[i] & 0xff) << 8 | (file[i + 1] & 0xff)) - lengthIncludes;
            if (n < 0 || i + 4 + n > file.length) {
                throw new IllegalArgumentException("record at byte " + i + " has length " + n + " beyond the end of the file");
            }
            byte[] data = new byte[n];
            System.arraycopy(file, i + 4, data, 0, n);
            out.add(text.apply(data));
            i += 4 + n;
        }
        return out;
    }

    /**
     * The translation table of the reference runs ({@code reference.py}, E2N): cp037 to ISO-8859-1 one to one, except
     * that X'FF' stays X'FF' (HIGH-VALUES) and the byte that cp037 maps to U+00FF takes U+009F instead.
     */
    static final class Native {

        private static final char[] E2N = new char[256];
        private static final int[] N2E = new int[256];

        static {
            String all;
            byte[] b = new byte[256];
            for (int i = 0; i < 256; i++) {
                b[i] = (byte) i;
            }
            all = CodePage.CP037.decode(b);
            int ff = -1;
            for (int i = 0; i < 256; i++) {
                E2N[i] = all.charAt(i);
                if (E2N[i] == 'ÿ') {
                    ff = i;
                }
            }
            E2N[ff] = E2N[0xff];
            E2N[0xff] = 'ÿ';
            for (int i = 0; i < 256; i++) {
                N2E[E2N[i]] = i;
            }
        }

        private Native() {
        }

        static String fromEbcdic(byte[] b) {
            StringBuilder s = new StringBuilder(b.length);
            for (byte x : b) {
                s.append(E2N[x & 0xff]);
            }
            return s.toString();
        }

        static byte[] toEbcdic(String s) {
            byte[] out = new byte[s.length()];
            for (int i = 0; i < out.length; i++) {
                out[i] = (byte) N2E[s.charAt(i)];
            }
            return out;
        }
    }
}
