package org.carddemo.sharedcore.codec;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

/**
 * A single-byte code page as a bijective table: every byte is one character and back, so a record decoded and
 * encoded again is byte-identical. Built from the JDK charset, with the corrections a charset needs to be bijective.
 *
 * <p>cp037 (decision S8): the JDK charset IBM037 decodes both X'15' and X'25' to U+000A and encodes U+000A as
 * X'15', so X'25' does not survive a round trip (found by CodecRulesTest). IBM's definition of CCSID 37 maps X'15'
 * to NL (U+0085) and X'25' to LF (U+000A): that correction is applied (IBM documentation, not verified by execution).
 */
public final class CodePage {

    public static final CodePage CP037 = of(Charset.forName("IBM037"), Map.of(0x15, '\u0085'));
    public static final CodePage ISO_8859_1 = of(Charset.forName("ISO-8859-1"), Map.of());

    private final String name;
    private final char[] toChar = new char[256];
    private final Map<Character, Byte> toByte = new HashMap<>();

    private CodePage(String name) {
        this.name = name;
    }

    static CodePage of(Charset charset, Map<Integer, Character> corrections) {
        CodePage cp = new CodePage(charset.name());
        for (int b = 0; b < 256; b++) {
            char c = corrections.containsKey(b) ? corrections.get(b) : new String(new byte[] {(byte) b}, charset).charAt(0);
            cp.toChar[b] = c;
            if (cp.toByte.put(c, (byte) b) != null) {
                throw new IllegalStateException(charset + " is not bijective at byte " + b);
            }
        }
        return cp;
    }

    public String name() {
        return name;
    }

    public String decode(byte[] bytes) {
        char[] out = new char[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            out[i] = toChar[bytes[i] & 0xff];
        }
        return new String(out);
    }

    public byte[] encode(String text) {
        byte[] out = new byte[text.length()];
        for (int i = 0; i < out.length; i++) {
            Byte b = toByte.get(text.charAt(i));
            if (b == null) {
                throw new IllegalArgumentException("character U+" + Integer.toHexString(text.charAt(i)) + " has no byte in " + name);
            }
            out[i] = b;
        }
        return out;
    }
}
