package org.carddemo.sharedcore.batch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Picture;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * A record of the legacy as its layout lays it out, from {@code data/layouts.json} (the data step): every elementary
 * field and FILLER at its offset, so that a program builds the image of a record from the values of its fields
 * instead of writing one method per record. The bytes are those of the data, code page 037 (decision S8): text as
 * {@link Text#move} leaves it, numbers through the {@link FieldCodec} of the core (zoned with the sign in the last
 * byte, packed, binary), FILLER as spaces. Its characters, {@link #characters}, are what a {@code DISPLAY} of the
 * record shows: {@code DISPLAY CARD-RECORD} ({@code legacy/app/cbl/CBACT02C.cbl:78}) shows the 150 characters of
 * {@code CVACT02Y.cpy:4-11}, numbers as their digits, FILLER as spaces.
 *
 * <p>A record is named as in {@code data/layouts.json}: {@code COPYBOOK:RECORD} for a copybook
 * ({@code CVACT02Y:CARD-RECORD}), {@code PROGRAM:RECORD} for a record a program declares itself
 * ({@code CBACT01C:VBRC-REC1}); a field by its COBOL name, an element of an OCCURS as {@code data/layouts.json}
 * names it. The layouts are packaged as {@code record-layouts.tsv}, derived from {@code data/layouts.json} and
 * compared with it by a test; screens (BMS maps) are not there. A record with REDEFINES is laid out by its first
 * definition, as {@code data/layouts.json} lists its elements.
 *
 * <p>Values: a {@link String} for alphanumeric and numeric-edited fields (moved: padded or cut), a {@link BigDecimal}
 * or an integral {@link Number} for numeric ones (refused if the field cannot hold it: store it with
 * {@link org.carddemo.sharedcore.codec.Store} first; never a double). Characters that a HIGH-VALUES byte
 * would show are those of cp037 (U+009F), where the reference runtime writes X'FF': not reconciled, no record the
 * programs display holds one.
 */
public final class RecordLayout {

    /** One elementary field or FILLER, as {@code data/layouts.json} lists it. */
    public record Element(String name, int offset, int length, String kind, int digits, int scale, boolean signed) {

        public boolean numeric() {
            return switch (kind) {
                case "zoned", "packed", "binary", "comp5" -> true;
                default -> false;
            };
        }

        /** The type of the codec for a numeric field. */
        public FieldType type() {
            Usage usage = switch (kind) {
                case "zoned" -> Usage.DISPLAY;
                case "packed" -> Usage.COMP_3;
                case "binary" -> Usage.COMP;
                case "comp5" -> Usage.COMP_5;
                default -> throw new IllegalStateException(name + " is not numeric (" + kind + ")");
            };
            FieldType t = new FieldType(new Picture(false, digits, digits, scale, signed), usage, false);
            if (t.byteLength() != length) {
                throw new IllegalStateException(name + ": " + kind + " of " + digits + " digits is " + t.byteLength() + " bytes, the layout has " + length);
            }
            return t;
        }
    }

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final byte EBCDIC_SPACE = 0x40;
    private static final String FILLER = "FILLER";

    private final String name;
    private final int length;
    private final List<Element> elements;
    private final Map<String, List<Element>> byName = new HashMap<>();

    private RecordLayout(String name, int length, List<Element> elements) {
        this.name = name;
        this.length = length;
        this.elements = List.copyOf(elements);
        for (Element e : elements) {
            byName.computeIfAbsent(e.name(), k -> new ArrayList<>()).add(e);
        }
    }

    /** The layout of a record ({@code CVACT02Y:CARD-RECORD}); an unknown name, or a layout this class cannot lay out, is refused. */
    public static RecordLayout of(String name) {
        RecordLayout l = Layouts.ALL.get(name);
        if (l == null) {
            throw new IllegalArgumentException("no record " + name + " in data/layouts.json (screens are not packaged)");
        }
        l.checkContiguous();
        return l;
    }

    public String name() {
        return name;
    }

    /** The length of the record in bytes. */
    public int length() {
        return length;
    }

    public List<Element> elements() {
        return elements;
    }

    /** The bytes of the record: every field that is not FILLER given in {@code values}, FILLER as spaces. */
    public byte[] bytes(Map<String, ?> values) {
        values.keySet().forEach(this::element);    // a name that is not a field is reported first
        for (Element e : elements) {
            if (!e.name().equals(FILLER) && !values.containsKey(e.name())) {
                throw new IllegalArgumentException(name + ": no value for " + e.name());
            }
        }
        byte[] spaces = new byte[length];
        Arrays.fill(spaces, EBCDIC_SPACE);
        return bytes(spaces, values);
    }

    /** The bytes of {@code base} with the fields given in {@code values} replaced; the rest, FILLER included, kept. */
    public byte[] bytes(byte[] base, Map<String, ?> values) {
        if (base.length != length) {
            throw new IllegalArgumentException(name + ": a record of " + base.length + " bytes, the layout has " + length);
        }
        byte[] out = base.clone();
        for (Map.Entry<String, ?> v : values.entrySet()) {
            Element e = element(v.getKey());
            byte[] field = encode(e, v.getValue());
            System.arraycopy(field, 0, out, e.offset(), e.length());
        }
        return out;
    }

    /** What {@code DISPLAY} of the record shows: its bytes as characters of cp037, one per byte. */
    public String characters(Map<String, ?> values) {
        return CodePage.CP037.decode(bytes(values));
    }

    /**
     * What {@code DISPLAY} of a record read from a file shows: as {@link #characters(Map)}, but the FILLERs hold
     * {@code filler}, the bytes the record keeps without a column (decision D16), in offset order, instead of spaces.
     * {@code DISPLAY CUSTOMER-RECORD} ({@code legacy/app/cbl/CBCUS01C.cbl:78}) shows the FILLER X(168) of
     * {@code CVCUS01Y.cpy:23} as the file holds it. A {@code filler} whose length is not that of the FILLERs is refused.
     */
    public String characters(Map<String, ?> values, byte[] filler) {
        int fillers = elements.stream().filter(e -> e.name().equals(FILLER)).mapToInt(Element::length).sum();
        if (filler.length != fillers) {
            throw new IllegalArgumentException(name + ": " + filler.length + " bytes of FILLER, the layout has " + fillers);
        }
        byte[] out = bytes(values);
        int at = 0;
        for (Element e : elements) {
            if (e.name().equals(FILLER)) {
                System.arraycopy(filler, at, out, e.offset(), e.length());
                at += e.length();
            }
        }
        return CodePage.CP037.decode(out);
    }

    /**
     * The values of the fields of a record, by name, FILLER left out: text for alphanumeric and edited fields,
     * {@link BigDecimal} with the scale of the picture for numeric ones. A numeric field that does not hold a number
     * is refused, naming it (a program that must read such a field reads its bytes with the codec).
     */
    public Map<String, Object> values(byte[] record) {
        if (record.length != length) {
            throw new IllegalArgumentException(name + ": a record of " + record.length + " bytes, the layout has " + length);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        for (Element e : elements) {
            if (e.name().equals(FILLER) || byName.get(e.name()).size() > 1) {
                continue;
            }
            byte[] b = Arrays.copyOfRange(record, e.offset(), e.offset() + e.length());
            if (e.numeric()) {
                try {
                    out.put(e.name(), CODEC.decode(e.type(), b).orThrow());
                } catch (IllegalStateException x) {
                    throw new IllegalStateException(name + ": field " + e.name() + ": " + x.getMessage(), x);
                }
            } else {
                requireText(e);
                out.put(e.name(), Text.decode(b, CodePage.CP037));
            }
        }
        return Collections.unmodifiableMap(out);
    }

    /**
     * A field of the layout by its copybook name ({@code DALYTRAN-CARD-NUM} of {@code CVTRA06Y:DALYTRAN-RECORD},
     * {@code legacy/app/cpy/CVTRA06Y.cpy:13}), so that a program reads a field of a record it holds as characters
     * ({@link #field}) where the source names it, as {@code MOVE DALYTRAN-CARD-NUM TO XREF-CARD-NUM} does
     * ({@code legacy/app/cbl/CBTRN01C.cbl:171}). A name that is not a field of the layout, FILLER, or a name the layout
     * uses more than once (an element of an OCCURS is named as {@code data/layouts.json} names it) is a programming
     * error: refused with an {@link IllegalArgumentException} naming the layout and the field. A program resolves its
     * fields once, when its class is loaded, so that such an error stops it before it reads anything.
     */
    public Element element(String field) {
        List<Element> es = byName.get(field);
        if (es == null || field.equals(FILLER)) {
            throw new IllegalArgumentException(name + ": no field " + field);
        }
        if (es.size() > 1) {
            throw new IllegalArgumentException(name + ": the name " + field + " is used " + es.size() + " times in the layout");
        }
        return es.get(0);
    }

    /**
     * The characters of a field in a record held as a string, one character per byte, as {@link #characters} and
     * {@link CodePage#decode} give it: what the source reads when it names an alphanumeric field of a group it holds
     * ({@code DALYTRAN-ID} and {@code DALYTRAN-CARD-NUM} in the DISPLAY of {@code legacy/app/cbl/CBTRN01C.cbl:183-184}),
     * the {@code length} characters from the {@code offset} of the field in {@code data/layouts.json}. A record whose
     * length is not that of the layout, or a field of another layout, is refused. The characters are given as the
     * record holds them; a numeric field is not decoded here ({@link #values} does it from the bytes).
     */
    public String field(String record, Element field) {
        if (record.length() != length) {
            throw new IllegalArgumentException(name + ": a record of " + record.length() + " characters, the layout has " + length);
        }
        List<Element> es = byName.get(field.name());
        if (es == null || !es.contains(field)) {
            throw new IllegalArgumentException(name + ": " + field.name() + " at offset " + field.offset() + " is not a field of this layout");
        }
        return record.substring(field.offset(), field.offset() + field.length());
    }

    private static byte[] encode(Element e, Object value) {
        if (e.numeric()) {
            return CODEC.encode(e.type(), decimal(e, value));
        }
        requireText(e);
        if (!(value instanceof String s)) {
            throw new IllegalArgumentException(e.name() + " is " + e.kind() + ": its value is a String, not " + value);
        }
        return Text.encode(Text.move(s, FieldType.alphanumeric(e.length(), false)), FieldType.alphanumeric(e.length(), false), CodePage.CP037);
    }

    private static void requireText(Element e) {
        if (!e.kind().equals("alnum") && !e.kind().equals("edited")) {
            throw new IllegalStateException(e.name() + ": a field of kind " + e.kind() + " has no value in a record image");
        }
    }

    private static BigDecimal decimal(Element e, Object value) {
        return switch (value) {
            case BigDecimal d -> d;
            case BigInteger i -> new BigDecimal(i);
            case Long l -> BigDecimal.valueOf(l);
            case Integer i -> BigDecimal.valueOf(i);
            case Short s -> BigDecimal.valueOf(s);
            default -> throw new IllegalArgumentException(e.name() + " is numeric: its value is a BigDecimal or an integral number, not " + value);
        };
    }

    private void checkContiguous() {
        int at = 0;
        for (Element e : elements) {
            if (e.offset() != at) {
                throw new IllegalStateException(name + ": element " + e.name() + " at offset " + e.offset() + ", expected " + at
                        + " (an overlapping or incomplete layout in data/layouts.json)");
            }
            at += e.length();
        }
        if (at != length) {
            throw new IllegalStateException(name + ": elements cover " + at + " bytes of " + length);
        }
    }

    /** The packaged layouts, read once. */
    private static final class Layouts {

        static final Map<String, RecordLayout> ALL = read();

        private static Map<String, RecordLayout> read() {
            Map<String, RecordLayout> out = new HashMap<>();
            try (InputStream in = RecordLayout.class.getResourceAsStream("record-layouts.tsv")) {
                if (in == null) {
                    throw new IllegalStateException("resource record-layouts.tsv not found");
                }
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                String record = null;
                int length = 0;
                List<Element> elements = new ArrayList<>();
                for (String line = r.readLine(); line != null; line = r.readLine()) {
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    String[] f = line.split("\t", -1);
                    if (f[0].equals("R")) {
                        if (record != null) {
                            out.put(record, new RecordLayout(record, length, elements));
                        }
                        record = f[1];
                        length = Integer.parseInt(f[2]);
                        elements = new ArrayList<>();
                    } else {
                        elements.add(new Element(f[1], Integer.parseInt(f[2]), Integer.parseInt(f[3]), f[4], number(f[5]), number(f[6]),
                                f[7].equals("true")));
                        if (!f[8].equals("-") && !f[8].equals("trailing")) {
                            throw new IllegalStateException(record + "." + f[1] + ": sign " + f[8] + " is not laid out by the codec");
                        }
                    }
                }
                if (record != null) {
                    out.put(record, new RecordLayout(record, length, elements));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return Map.copyOf(out);
        }

        private static int number(String s) {
            return s.equals("-") ? 0 : Integer.parseInt(s);
        }
    }
}
