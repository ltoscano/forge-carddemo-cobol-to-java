package org.carddemo.sharedcore.codec;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * The codec against the reference vectors: every vector is a value stored by COBOL (GnuCOBOL 3.2, options in
 * vectors/cobc-options.txt) in a field of a picture and usage the legacy uses, with the bytes COBOL left in the
 * field and the value COBOL reads back. Produced by tools/cobol-reference/vectors.sh; expected values are never
 * written by hand. Expected values that depend on the compiler profile (binary truncation: TRUNC(STD)) come from
 * the options the vectors were produced with and are named "...-trunc-std" in the report.
 *
 * <p>DISPLAY bytes: GnuCOBOL runs in ASCII with -fsign=EBCDIC, so the vector holds the EBCDIC overpunch as ASCII
 * characters; translated with cp037 they are the mainframe bytes, which is what the codec writes.
 */
class ReferenceVectorsTest {

    static final CodePage CP037 = CodePage.CP037;
    static final int RECORD = 136;
    static final int EXPECTED_VECTORS = 107;
    static final FieldCodec EBCDIC = new FieldCodec(CP037, CompilerProfile.PROVISIONAL);
    static final FieldCodec ASCII = new FieldCodec(CodePage.ISO_8859_1, CompilerProfile.PROVISIONAL);

    /**
     * Vectors where GnuCOBOL is known to differ from Enterprise COBOL in the bytes (not in the value). For these the
     * codec writes the bytes of the IBM documentation, labelled not verified by execution; the value still comes
     * from the execution.
     */
    static final Map<String, String> REFERENCE_COMPILER_DIFFERS = Map.of(
            "p-s4-4", "MOVE 12345 TO S9(4) COMP-3: GnuCOBOL keeps the truncated digit in the unused half-byte (12345C); "
                    + "Enterprise COBOL truncates to the picture (02345C). Bytes not verified by execution.");

    record Vector(String id, String picture, String usage, String op, String input, byte[] bytes, String show) {
    }

    static List<Vector> vectors() throws IOException {
        byte[] all;
        try (InputStream in = ReferenceVectorsTest.class.getResourceAsStream("/vectors/vectors.dat")) {
            all = in.readAllBytes();
        }
        assertThat(all.length % RECORD).as("vectors.dat is made of 136-byte records").isZero();
        List<Vector> out = new ArrayList<>();
        for (int i = 0; i < all.length; i += RECORD) {
            byte[] r = Arrays.copyOfRange(all, i, i + RECORD);
            String t = new String(r, StandardCharsets.ISO_8859_1);
            int len = Integer.parseInt(t.substring(88, 90));
            out.add(new Vector(t.substring(0, 24).strip(), t.substring(24, 40).strip(), t.substring(40, 48).strip(),
                    t.substring(48, 56).strip(), t.substring(56, 88).strip(), Arrays.copyOfRange(r, 90, 90 + len), t.substring(110, 134).strip()));
        }
        return out;
    }

    @Test
    void every_vector_is_there() throws IOException {
        assertThat(vectors()).hasSize(EXPECTED_VECTORS);
    }

    @TestFactory
    Stream<DynamicTest> codec_agrees_with_cobol() throws IOException {
        return vectors().stream().map(v -> DynamicTest.dynamicTest(v.id() + " " + v.picture() + " " + v.usage() + " " + v.op() + " " + v.input(), () -> check(v)));
    }

    static void check(Vector v) {
        String cobolText = new String(v.bytes(), StandardCharsets.ISO_8859_1);
        if (v.usage().equals("EDITED")) {
            assertThat(NumericEdit.format(new BigDecimal(v.input()), v.picture())).isEqualTo(cobolText);
            return;
        }
        if (v.picture().startsWith("X")) {
            boolean just = v.picture().endsWith("J");
            FieldType t = FieldType.alphanumeric(Picture.parse(v.picture().replace("J", "")).length(), just);
            String moved = Text.move(v.input(), t);
            assertThat(moved).isEqualTo(cobolText);
            byte[] mainframe = CP037.encode(cobolText);
            assertThat(Text.encode(moved, t, CP037)).isEqualTo(mainframe);
            assertThat(Text.decode(mainframe, CP037)).isEqualTo(moved);
            return;
        }
        FieldType t = FieldType.of(v.picture(), Usage.parse(v.usage()));
        BigDecimal exact = evaluate(v.input());
        BigDecimal stored = v.op().equals("ROUNDED") ? Store.moveRounded(exact, t, CompilerProfile.PROVISIONAL)
                : Store.move(exact, t, CompilerProfile.PROVISIONAL);
        assertThat(stored).as("value held by the field").isEqualByComparingTo(new BigDecimal(v.show()));
        byte[] expected = switch (t.usage()) {
            case DISPLAY -> CP037.encode(cobolText);
            // GnuCOBOL stores COMP-5 in the byte order of the host (little-endian here); z/Architecture is big-endian.
            // The byte order is not verified by execution: the value is, by reversing the bytes.
            case COMP_5 -> reverse(v.bytes());
            default -> REFERENCE_COMPILER_DIFFERS.containsKey(v.id()) ? clearUnusedHalfByte(v.bytes()) : v.bytes();
        };
        byte[] encoded = EBCDIC.encode(t, stored);
        assertThat(HexFormat.of().formatHex(encoded)).as("bytes of the field").isEqualTo(HexFormat.of().formatHex(expected));
        assertThat(EBCDIC.decode(t, encoded)).isEqualTo(new Decoded.Valid(stored.setScale(t.picture().scale())));
        if (t.usage() == Usage.DISPLAY) {
            // the same field in an ASCII file carries the overpunch as a character, as the ASCII data copies do
            assertThat(new String(ASCII.encode(t, stored), StandardCharsets.ISO_8859_1)).isEqualTo(cobolText);
            assertThat(ASCII.decode(t, v.bytes())).isEqualTo(new Decoded.Valid(stored.setScale(t.picture().scale())));
        }
    }

    static final Pattern NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?");
    static final Pattern STEP = Pattern.compile("([*/+-])(-?\\d+(\\.\\d+)?)");

    /** "a", "a*b", "a*b/c", "a+b", "a-b": left to right, exact, division to 34 significant digits. */
    static BigDecimal evaluate(String expr) {
        String e = expr.replace(" ", "");
        Matcher first = NUMBER.matcher(e);
        if (!first.lookingAt()) {
            throw new IllegalArgumentException(expr);
        }
        BigDecimal acc = new BigDecimal(first.group());
        Matcher m = STEP.matcher(e).region(first.end(), e.length());
        int at = first.end();
        while (m.lookingAt()) {
            BigDecimal b = new BigDecimal(m.group(2));
            acc = switch (m.group(1)) {
                case "*" -> acc.multiply(b);
                case "/" -> acc.divide(b, MathContext.DECIMAL128);
                case "+" -> acc.add(b);
                default -> acc.subtract(b);
            };
            at = m.end();
            m.region(at, e.length());
        }
        if (at != e.length()) {
            throw new IllegalArgumentException(expr);
        }
        return acc;
    }

    static byte[] clearUnusedHalfByte(byte[] b) {
        byte[] r = b.clone();
        r[0] = (byte) (r[0] & 0x0F);
        return r;
    }

    static byte[] reverse(byte[] b) {
        byte[] r = new byte[b.length];
        for (int i = 0; i < b.length; i++) {
            r[i] = b[b.length - 1 - i];
        }
        return r;
    }
}
