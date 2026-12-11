package org.carddemo.paritytests;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Picture;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.profile.CompilerProfile;
import tools.jackson.databind.JsonNode;

/**
 * The record layouts of the data step ({@code data/layouts.json}), used by the scenario harness to build the records
 * a scenario gives and to read the fields it expects, with the field codec of the shared core (cp037, the provisional
 * compiler profile). A value of a scenario is text: for an alphanumeric field it is padded with spaces or cut to the
 * field's length; for a numeric field it is a number (decision P10).
 */
final class Records {

    static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    /** A field of a record: elementary, or a group read as characters. */
    record Field(String name, int offset, int length, String kind, int digits, int scale, boolean signed, int occurs) {

        boolean numeric() {
            return switch (kind) {
                case "zoned", "packed", "binary", "comp5" -> true;
                default -> false;
            };
        }

        FieldType type() {
            Usage u = switch (kind) {
                case "packed" -> Usage.COMP_3;
                case "binary" -> Usage.COMP;
                case "comp5" -> Usage.COMP_5;
                default -> Usage.DISPLAY;
            };
            return new FieldType(new Picture(false, digits, digits, scale, signed), u, false);
        }
    }

    record Layout(String name, int length, List<Field> fields) {

        /** A field by name; {@code NAME(n)} is the n-th occurrence of a field under an OCCURS (one level). */
        Optional<Field> field(String name) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(.+?)\\s*\\((\\d+)\\)").matcher(name);
            if (!m.matches()) {
                return fields.stream().filter(f -> f.name().equals(name)).findFirst();
            }
            int n = Integer.parseInt(m.group(2));
            for (int i = 0; i < fields.size(); i++) {
                Field f = fields.get(i);
                if (f.name().equals(m.group(1))) {
                    Field group = f;
                    for (int j = i; j >= 0 && group.occurs() <= 1; j--) {
                        Field g = fields.get(j);
                        if (g.occurs() > 1 && g.offset() <= f.offset() && f.offset() < g.offset() + g.length()) {
                            group = g;
                        }
                    }
                    if (group.occurs() <= 1 || n < 1 || n > group.occurs()) {
                        return Optional.empty();
                    }
                    return Optional.of(new Field(name, f.offset() + (n - 1) * group.length(), f.length(), f.kind(), f.digits(), f.scale(), f.signed(), 1));
                }
            }
            return Optional.empty();
        }
    }

    private static Map<String, Layout> all;

    private Records() {
    }

    static synchronized Layout layout(String name) {
        if (all == null) {
            all = new HashMap<>();
            for (Map.Entry<String, JsonNode> r : Json.fields(Json.read(Env.methodData().resolve("layouts.json")).get("records")).entrySet()) {
                List<Field> fields = Json.items(r.getValue().get("fields")).stream()
                        .map(f -> new Field(f.get("name").asString(), f.get("offset").asInt(), f.get("length").asInt(),
                                f.get("kind").asString(), f.path("digits").asInt(0), f.path("scale").asInt(0), f.path("signed").asBoolean(false),
                                f.path("occurs").asInt(1)))
                        .toList();
                all.put(r.getKey(), new Layout(r.getKey(), r.getValue().get("length").asInt(), fields));
            }
        }
        Layout l = all.get(name);
        if (l == null) {
            throw new IllegalArgumentException("no layout " + name + " in data/layouts.json");
        }
        return l;
    }

    /** Find a field by name in any layout (for commarea fields, whose layout a scenario does not name). */
    static synchronized Optional<Field> anyField(String name) {
        layout("CVACT01Y:ACCOUNT-RECORD");
        return all.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .flatMap(e -> e.getValue().fields().stream()).filter(f -> f.name().equals(name) && !"group".equals(f.kind())).findFirst();
    }

    /** An empty record: spaces in character fields, zero in numeric fields (positive sign where the field is signed). */
    static byte[] blank(Layout l) {
        byte[] b = new byte[l.length()];
        java.util.Arrays.fill(b, (byte) 0x40);
        for (Field f : l.fields()) {
            if (f.numeric() && !"group".equals(f.kind())) {
                System.arraycopy(CODEC.encode(f.type(), BigDecimal.ZERO.setScale(f.scale())), 0, b, f.offset(), f.length());
            }
        }
        return b;
    }

    /** Sets a field of a record from a scenario value. */
    static void set(byte[] record, Field f, String value) {
        byte[] bytes = f.numeric() ? CODEC.encode(f.type(), number(f, value)) : text(value, f.length());
        System.arraycopy(bytes, 0, record, f.offset(), f.length());
    }

    /** The value of a field of a record, as text for a character field and as a number for a numeric one. */
    static Object get(byte[] record, Field f) {
        byte[] bytes = java.util.Arrays.copyOfRange(record, f.offset(), f.offset() + f.length());
        if (!f.numeric()) {
            return CodePage.CP037.decode(bytes);
        }
        Decoded d = CODEC.decode(f.type(), bytes);
        return d instanceof Decoded.Valid v ? v.value() : "(not a number: " + java.util.HexFormat.of().formatHex(bytes) + ")";
    }

    /** A character value as the field holds it: padded with spaces or cut to the field's length, in cp037. */
    static byte[] text(String value, int length) {
        return CodePage.CP037.encode(pad(value, length));
    }

    static String pad(String value, int length) {
        String v = value.length() > length ? value.substring(0, length) : value;
        return v + " ".repeat(length - v.length());
    }

    /**
     * A numeric value of a scenario: "+0000001234.56", "-56.78", "42". Digits without a point, as many as the picture
     * has, with a picture that has decimals, are the digits of the field ("000000123456" in S9(10)V99 is 1234.56).
     */
    static BigDecimal number(Field f, String value) {
        String v = value.strip().replace(",", "");
        if (v.isEmpty()) {
            return BigDecimal.ZERO.setScale(f.scale());
        }
        String digits = v.replaceAll("[^0-9]", "");
        BigDecimal n;
        if (!v.contains(".") && f.scale() > 0 && digits.length() == f.digits()) {
            n = new BigDecimal(new java.math.BigInteger(digits), f.scale());
            if (v.startsWith("-") || v.endsWith("-")) {
                n = n.negate();
            }
        } else {
            n = new BigDecimal(v.endsWith("-") ? "-" + v.substring(0, v.length() - 1) : v.replace("+", ""));
        }
        return n.setScale(f.scale(), java.math.RoundingMode.UNNECESSARY);
    }
}
