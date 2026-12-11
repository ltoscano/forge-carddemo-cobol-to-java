package org.carddemo.authorizations.data;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.batch.RecordLayout.Element;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * The I/O area that a forced normal answer to a get call states in its {@code detail} (rule 3 of {@link Dbpautp0},
 * decision ADRR1): what the program then finds in the area it reads the segment INTO. Two forms, as the scenarios of
 * the context write them:
 * <ul>
 *   <li>the whole area in hex under the name every program of the context gives it, {@link Segment#ioArea()}
 *       ({@code PENDING-AUTH-SUMMARY}, {@code PENDING-AUTH-DETAILS}): {@code {"hex": ..., "length": n}}, the bytes of
 *       the segment ({@code length}, when given, must be the segment's);</li>
 *   <li>{@code fields}: an object of fields of the segment's copybook (CIPAUSMY, CIPAUDTY), by their COBOL names, or
 *       the sequence field by its name ({@link Segment#sequenceField()}, the group PA-AUTHORIZATION-KEY of
 *       {@code cpy/CIPAUDTY.cpy:19-21}); each value is text (moved into an alphanumeric field; a number for a numeric
 *       one), {@code {"hex": ...}} (the bytes of the field), or null (the field left as it is). The fields are set over
 *       the segment the database returned or, when it returned none, over a segment as {@code INITIALIZE} leaves it:
 *       alphanumeric fields spaces, numeric fields zero, FILLER spaces.</li>
 * </ul>
 * Both given: the whole area first, then the fields over it. Neither: no area, the program keeps what the database
 * gave. A field named FILLER is set when the copybook has one FILLER (CIPAUDTY: X(17), {@code cpy/CIPAUDTY.cpy:54}).
 * Other keys of the detail (the PCB fields, the qualification the program is expected to use: {@code where},
 * {@code ACCNTID}, {@code PAUT9CTS}) are not read here. A form this class does not know is refused with
 * {@link IllegalArgumentException}, naming it: a scenario is never answered with a guess.
 *
 * <p>Written for the seven programs of the context that read DBPAUTP0, once, with the hook (pull request of unit
 * {@code authorizations-dli-responses}); a numeric value is read as the harness writes it ({@code "00000000001"},
 * {@code "-56.78"}; digits without a point, as many as the picture has, are the digits of the field).
 *
 * <p><b>The area of a forced LINK answer</b> (decision PS1R1; the rule is in
 * {@link org.carddemo.sharedcore.online.Cics#link}). A forced NORMAL answer to {@code EXEC CICS LINK} is not performed:
 * its {@code detail.commarea} names the fields of the caller's area that the called program would have set, and the
 * caller sets them over the area it passed, then reads it back. {@link #linkArea} reads that object; a field that holds
 * a segment of this database (COPAUS1C's {@code WS-FRAUD-AUTH-RECORD X(200)}, which holds PENDING-AUTH-DETAILS,
 * {@code COPAUS1C.cbl:96, :244}) is given as an object of the fields of the segment's copybook and is set with
 * {@link #overSegment}, the same reading as {@code fields} above, over the bytes the caller passed. Public for the
 * programs of the context ({@code online}); it moves to the shared core only when a second context needs a nested
 * detail (decision ADRR3).
 */
public final class ForcedIoArea {

    /** The key of the detail that holds the fields of the segment. */
    static final String FIELDS = "fields";

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    private ForcedIoArea() {
    }

    /**
     * {@code detail.commarea} of a forced LINK answer, by field of the caller's area: each value text, null, or an object
     * ({@code {"hex": ...}}, or the fields of a segment for {@link #overSegment}). Empty when the detail names no area.
     */
    public static Map<String, Object> linkArea(Map<String, String> detail) {
        String area = detail.get("commarea");
        return area == null ? Map.of() : object(Json.parse(area), "commarea");
    }

    /**
     * The fields of a segment's copybook stated in a detail ({@code fields} of a get call, a field of {@link #linkArea}
     * that holds a segment), set over {@code passed}, the bytes of the area as the caller passed it: a new array; the
     * fields not named keep their bytes. Refused when {@code passed} is not as long as the segment.
     */
    public static byte[] overSegment(Segment segment, Object fields, byte[] passed) {
        if (passed.length != segment.length()) {
            throw new IllegalArgumentException(segment.ioArea() + " has " + segment.length() + " bytes, the area passed " + passed.length);
        }
        byte[] area = passed.clone();
        for (Map.Entry<String, Object> f : object(fields, segment.ioArea()).entrySet()) {
            set(segment, area, f.getKey(), f.getValue());
        }
        return area;
    }

    /** The area the detail states for a get of {@code segment}, over {@code got} (the database's answer); empty when it states none. */
    static Optional<byte[]> of(Segment segment, Map<String, String> detail, Optional<byte[]> got) {
        String whole = detail.get(segment.ioArea());
        String fields = detail.get(FIELDS);
        if (whole == null && fields == null) {
            return Optional.empty();
        }
        byte[] area = whole != null ? wholeArea(segment, whole) : got.map(byte[]::clone).orElseGet(() -> initialized(segment));
        if (fields != null) {
            for (Map.Entry<String, Object> f : object(Json.parse(fields), FIELDS).entrySet()) {
                set(segment, area, f.getKey(), f.getValue());
            }
        }
        return Optional.of(area);
    }

    /** The segment as {@code INITIALIZE} leaves it: alphanumeric fields and FILLER spaces, numeric fields zero. */
    static byte[] initialized(Segment segment) {
        RecordLayout layout = segment.table().layout();
        byte[] b = CodePage.CP037.encode(Text.spaces(layout.length()));
        for (Element e : layout.elements()) {
            if (e.numeric()) {
                System.arraycopy(CODEC.encode(e.type(), BigDecimal.ZERO.setScale(e.scale())), 0, b, e.offset(), e.length());
            }
        }
        return b;
    }

    private static byte[] wholeArea(Segment segment, String json) {
        Map<String, Object> v = object(Json.parse(json), segment.ioArea());
        if (!v.containsKey("hex") || v.keySet().stream().anyMatch(k -> !k.equals("hex") && !k.equals("length"))) {
            throw new IllegalArgumentException(segment.ioArea() + " is given as {hex, length} only: " + json);
        }
        if (v.get("length") != null && !String.valueOf(v.get("length")).equals(Integer.toString(segment.length()))) {
            throw new IllegalArgumentException(segment.ioArea() + " has " + segment.length() + " bytes, the detail says length " + v.get("length"));
        }
        return hex(v.get("hex"), segment.length(), segment.ioArea());
    }

    private static void set(Segment segment, byte[] area, String name, Object value) {
        if (value == null) {
            return;
        }
        int offset;
        int length;
        Element numeric = null;
        if (name.equals(segment.sequenceField())) {
            offset = 0;
            length = segment.keyLength();
            numeric = element(segment, name).filter(Element::numeric).orElse(null);
        } else {
            Element e = element(segment, name).orElseThrow(() -> new IllegalArgumentException(
                    "field " + name + " is not in layout " + segment.table().layout().name() + " of segment " + segment));
            offset = e.offset();
            length = e.length();
            numeric = e.numeric() ? e : null;
        }
        byte[] bytes;
        if (value instanceof Map<?, ?> m) {
            if (m.size() != 1 || !m.containsKey("hex")) {
                throw new IllegalArgumentException("field " + name + ": " + m + " is neither a value nor {hex}");
            }
            bytes = hex(m.get("hex"), length, "field " + name);
        } else if (value instanceof String s) {
            bytes = numeric != null
                    ? CODEC.encode(numeric.type(), number(numeric, s))
                    : Text.encode(Text.move(s, length), FieldType.alphanumeric(length, false), CodePage.CP037);
        } else {
            throw new IllegalArgumentException("field " + name + ": " + value + " is not a value (a list is not a form of these details)");
        }
        System.arraycopy(bytes, 0, area, offset, length);
    }

    /** The element of that name: one only (a FILLER when the copybook has one). */
    private static Optional<Element> element(Segment segment, String name) {
        List<Element> found = segment.table().layout().elements().stream().filter(e -> e.name().equals(name)).toList();
        return found.size() == 1 ? Optional.of(found.get(0)) : Optional.empty();
    }

    /** A number of a detail: {@code "00000000001"}, {@code "+12.50"}, {@code "-56.78"}, {@code "1234-"}. */
    static BigDecimal number(Element e, String value) {
        String v = value.strip().replace(",", "");
        if (v.isEmpty()) {
            return BigDecimal.ZERO.setScale(e.scale());
        }
        boolean negative = v.startsWith("-") || v.endsWith("-");
        String body = v.replaceFirst("^[+-]", "").replaceFirst("[+-]$", "");
        if (!body.matches("\\d+(\\.\\d*)?|\\.\\d+")) {
            throw new IllegalArgumentException("field " + e.name() + ": " + value + " is not a number");
        }
        BigDecimal n = !body.contains(".") && e.scale() > 0 && body.length() == e.digits()
                ? new BigDecimal(new BigInteger(body), e.scale())
                : new BigDecimal(body);
        return (negative ? n.negate() : n).setScale(e.scale(), RoundingMode.UNNECESSARY);
    }

    private static byte[] hex(Object hex, int length, String what) {
        byte[] b;
        try {
            b = HexFormat.of().parseHex(String.valueOf(hex));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(what + ": " + hex + " is not hexadecimal", e);
        }
        if (b.length != length) {
            throw new IllegalArgumentException(what + " has " + length + " bytes, the detail gives " + b.length);
        }
        return b;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object v, String what) {
        if (!(v instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(what + " is not an object: " + v);
        }
        return (Map<String, Object>) v;
    }

    /**
     * The JSON a detail carries for an object ({@code Responses.Forced} holds every value as text): objects, text,
     * numbers and booleans (kept as their text), null, lists. This module has no JSON library and adds none.
     */
    static final class Json {
        private final String s;
        private int i;

        private Json(String s) {
            this.s = s;
        }

        static Object parse(String text) {
            Json j = new Json(text);
            Object v = j.value();
            if (j.skip() < text.length()) {
                throw j.error("the end of the text");
            }
            return v;
        }

        private Object value() {
            char c = peek();
            if (c == '{') {
                i++;
                Map<String, Object> out = new LinkedHashMap<>();
                if (peek() == '}') {
                    i++;
                    return out;
                }
                while (true) {
                    String key = string();
                    expect(':');
                    out.put(key, value());
                    char n = next();
                    if (n == '}') {
                        return out;
                    }
                    if (n != ',') {
                        throw error("',' or '}'");
                    }
                }
            }
            if (c == '[') {
                i++;
                List<Object> out = new ArrayList<>();
                if (peek() == ']') {
                    i++;
                    return out;
                }
                while (true) {
                    out.add(value());
                    char n = next();
                    if (n == ']') {
                        return out;
                    }
                    if (n != ',') {
                        throw error("',' or ']'");
                    }
                }
            }
            if (c == '"') {
                return string();
            }
            int start = i;
            while (i < s.length() && ",}] \t\r\n".indexOf(s.charAt(i)) < 0) {
                i++;
            }
            String literal = s.substring(start, i);
            if (literal.equals("null")) {
                return null;
            }
            if (literal.equals("true") || literal.equals("false") || literal.matches("-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?")) {
                return literal;
            }
            throw error("a value");
        }

        private String string() {
            expect('"');
            StringBuilder b = new StringBuilder();
            while (true) {
                if (i >= s.length()) {
                    throw error("the end of a string");
                }
                char c = s.charAt(i++);
                if (c == '"') {
                    return b.toString();
                }
                if (c != '\\') {
                    b.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'u' -> {
                        b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    case 'b' -> b.append('\b');
                    case 'f' -> b.append('\f');
                    case 'n' -> b.append('\n');
                    case 'r' -> b.append('\r');
                    case 't' -> b.append('\t');
                    default -> b.append(e);
                }
            }
        }

        private void expect(char c) {
            if (next() != c) {
                throw error("'" + c + "'");
            }
        }

        private char next() {
            char c = peek();
            i++;
            return c;
        }

        private char peek() {
            if (skip() >= s.length()) {
                throw error("more text");
            }
            return s.charAt(i);
        }

        private int skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
            return i;
        }

        private IllegalArgumentException error(String expected) {
            return new IllegalArgumentException("detail is not JSON: expected " + expected + " at " + i + " in " + s);
        }
    }
}
