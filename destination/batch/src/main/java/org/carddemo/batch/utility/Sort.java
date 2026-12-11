package org.carddemo.batch.utility;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.utility.Records.UtilityException;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.Dataset;

/**
 * SORT (DFSORT) with the control statements of the jobs, read from SYSIN, with the symbols of SYMNAMES:
 *
 * <ul>
 *   <li>{@code SORT FIELDS=(p,l,f,o,...)}, or with symbols {@code (name,o,...)}: {@code CH} and {@code BI} fields
 *       compare by their bytes, unsigned (EBCDIC order for character data, decision S3); {@code ZD} and {@code PD} by
 *       value, sign included ({@code TRANREPT.jcl:46}, {@code COMBTRAN.jcl:30}, {@code PRTCATBL.jcl:52},
 *       {@code CREASTMT.JCL:53}). Records with equal keys keep their input order (decision JR5).</li>
 *   <li>{@code INCLUDE COND=(a,op,b,AND|OR,...)}: a field compared with a field or a constant ({@code C'...'},
 *       {@code X'...'}, a number), AND before OR; a character constant shorter than the field is padded with blanks
 *       ({@code TRANREPT.jcl:47-48}).</li>
 *   <li>{@code OUTREC FIELDS=(...)}: {@code p,l} or a symbol copies bytes; {@code c:} starts the next item at column
 *       c, blanks before it; {@code X} and {@code nX} are blanks; {@code EDIT=(mask)} after a ZD or PD field writes
 *       its digits into the mask, one per {@code T}, other characters as they are ({@code PRTCATBL.jcl:53-56},
 *       {@code CREASTMT.JCL:54}).</li>
 * </ul>
 *
 * SORTIN may be a concatenation of files and clusters (a cluster is read in key order). SORTOUT is written with its
 * LRECL: a shorter record is padded with binary zeros and a longer one is cut, with a line in the job log (DFSORT's
 * defaults PAD=RC0 and TRUNC=RC0 as documented by IBM, not verified by execution; decision JR7). The step ends with
 * 0, or 16 with a line in the job log when a statement or the data cannot be handled.
 */
final class Sort implements Utility {

    private static final CodePage EBCDIC = CodePage.CP037;
    private static final byte BLANK = EBCDIC.encode(" ")[0];
    private static final FieldCodec CODEC = new FieldCodec(EBCDIC, CompilerProfile.PROVISIONAL);

    /** A field of the records: 1-based position, length, format. */
    record Field(int position, int length, String format) {

        byte[] bytes(byte[] record) {
            if (position - 1 + length > record.length) {
                throw new UtilityException("field " + position + "," + length + " is beyond a record of " + record.length + " bytes");
            }
            return Arrays.copyOfRange(record, position - 1, position - 1 + length);
        }

        boolean numeric() {
            return format.equals("ZD") || format.equals("PD");
        }

        BigDecimal value(byte[] record) {
            byte[] b = bytes(record);
            FieldType type = format.equals("ZD") ? FieldType.of("S9(" + length + ")", Usage.DISPLAY)
                    : FieldType.of("S9(" + (2 * length - 1) + ")", Usage.COMP_3);
            Decoded d = CODEC.decode(type, b);
            if (d instanceof Decoded.Invalid i) {
                throw new UtilityException("invalid " + format + " data in field " + position + "," + length + ": " + i);
            }
            return ((Decoded.Valid) d).value();
        }
    }

    /** A sort key: a field and its order. */
    record Key(Field field, boolean ascending) {
    }

    /** A constant of INCLUDE COND: its bytes (character or hexadecimal) or its value (a number). */
    record Constant(byte[] bytes, BigDecimal number) {
    }

    /** A symbol of SYMNAMES: a field or a constant. */
    record Symbol(Field field, Constant constant) {
    }

    @Override
    public int run(UtilityStep step) {
        try {
            Map<String, Symbol> symbols = symbols(step.cards("SYMNAMES"));
            List<Key> keys = null;
            List<List<Comparison>> include = null;
            List<OutItem> outrec = null;
            for (String statement : statements(step.cards("SYSIN"))) {
                String verb = statement.split("\\s+")[0].toUpperCase(Locale.ROOT);
                String operands = statement.substring(verb.length()).strip();
                switch (verb) {
                    case "SORT" -> keys = sortFields(operand(operands, "FIELDS"), symbols);
                    case "INCLUDE" -> include = condition(operand(operands, "COND"), symbols);
                    case "OUTREC" -> outrec = outrec(operand(operands, "FIELDS"), symbols);
                    default -> throw new UtilityException("statement " + verb + " is not understood by this SORT");
                }
            }
            if (keys == null) {
                throw new UtilityException("no SORT statement");
            }
            List<byte[]> in = new ArrayList<>();
            Allocation sortin = step.dd("SORTIN").orElseThrow(() -> new UtilityException("no SORTIN"));
            for (Allocation.Bound part : sortin.parts()) {
                in.addAll(Records.read(part, step.catalog()));
            }
            List<byte[]> kept = new ArrayList<>();
            for (byte[] r : in) {
                if (include == null || holds(include, r)) {
                    kept.add(r);
                }
            }
            kept.sort(order(keys));                    // List.sort is stable: equal keys keep input order
            Allocation sortout = step.dd("SORTOUT").orElseThrow(() -> new UtilityException("no SORTOUT"));
            Allocation.Bound out = sortout.parts().get(0);
            if (out.dataset() == null || out.dataset().kind() != Dataset.Kind.FILE) {
                throw new UtilityException("SORTOUT must be a sequential dataset");
            }
            int lrecl = Records.length(out, step.catalog());
            List<byte[]> written = new ArrayList<>();
            boolean padded = false;
            boolean cut = false;
            for (byte[] r : kept) {
                byte[] o = outrec == null ? r : reformat(outrec, r);
                padded |= o.length < lrecl;
                cut |= o.length > lrecl;
                written.add(Arrays.copyOf(o, lrecl));       // pads with X'00' or cuts
            }
            if (padded) {
                step.log().line("SORTOUT LRECL " + lrecl + " IS LONGER THAN THE RECORDS: PADDED WITH BINARY ZEROS");
            }
            if (cut) {
                step.log().line("SORTOUT LRECL " + lrecl + " IS SHORTER THAN THE RECORDS: TRUNCATED");
            }
            Records.writeFile(out.dataset().file(), written);
            step.log().line("RECORDS: IN " + in.size() + ", INCLUDED " + kept.size() + ", OUT " + written.size());
            return 0;
        } catch (UtilityException e) {
            step.log().line("ERROR: " + e.getMessage());
            return 16;
        }
    }

    // --- control statements

    /**
     * The statements of SYSIN: columns 1 to 71 of each card; a statement whose operands end with a comma continues on
     * the next card. A card starting with {@code *} is a comment.
     */
    static List<String> statements(List<String> cards) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String card : cards) {
            if (card.startsWith("*")) {
                continue;
            }
            String text = (card.length() > 71 ? card.substring(0, 71) : card).strip();
            if (text.isEmpty()) {
                continue;
            }
            current.append(current.isEmpty() ? "" : " ").append(text);
            if (!text.endsWith(",")) {
                out.add(current.toString());
                current.setLength(0);
            }
        }
        if (!current.isEmpty()) {
            out.add(current.toString());
        }
        return out;
    }

    /** {@code NAME,p,l,f} and {@code NAME,constant}; anything after the first blank is a remark. */
    static Map<String, Symbol> symbols(List<String> cards) {
        Map<String, Symbol> symbols = new HashMap<>();
        for (String card : cards) {
            String text = firstWord(card.strip());
            if (text.isEmpty() || text.startsWith("*")) {
                continue;
            }
            List<String> parts = split(text);
            String name = parts.get(0).toUpperCase(Locale.ROOT);
            if (parts.size() == 4) {
                symbols.put(name, new Symbol(new Field(Integer.parseInt(parts.get(1)), Integer.parseInt(parts.get(2)),
                        parts.get(3).toUpperCase(Locale.ROOT)), null));
            } else if (parts.size() == 2) {
                symbols.put(name, new Symbol(null, constant(parts.get(1))));
            } else {
                throw new UtilityException("SYMNAMES not understood: " + card.strip());
            }
        }
        return symbols;
    }

    /** The text up to the first blank outside a quoted constant. */
    private static String firstWord(String s) {
        boolean quoted = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\'') {
                quoted = !quoted;
            } else if (c == ' ' && !quoted) {
                return s.substring(0, i);
            }
        }
        return s;
    }

    /** The parenthesised value of {@code KEYWORD=(...)}. */
    private static String operand(String operands, String keyword) {
        String upper = operands.toUpperCase(Locale.ROOT);
        int at = upper.indexOf(keyword + "=(");
        if (at < 0) {
            throw new UtilityException(keyword + "=(...) expected in: " + operands);
        }
        int start = at + keyword.length() + 2;
        int depth = 1;
        boolean quoted = false;
        for (int i = start; i < operands.length(); i++) {
            char c = operands.charAt(i);
            if (c == '\'') {
                quoted = !quoted;
            } else if (!quoted && c == '(') {
                depth++;
            } else if (!quoted && c == ')' && --depth == 0) {
                String rest = operands.substring(i + 1).strip();
                if (!rest.isEmpty()) {
                    throw new UtilityException("operands not understood after " + keyword + ": " + rest);
                }
                return operands.substring(start, i);
            }
        }
        throw new UtilityException("unbalanced parentheses in: " + operands);
    }

    /** The items of a list, split on the commas that are outside quotes and parentheses, blanks removed. */
    static List<String> split(String list) {
        List<String> items = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int depth = 0;
        boolean quoted = false;
        for (char c : list.toCharArray()) {
            if (c == '\'') {
                quoted = !quoted;
            } else if (!quoted && c == '(') {
                depth++;
            } else if (!quoted && c == ')') {
                depth--;
            }
            if (c == ',' && depth == 0 && !quoted) {
                items.add(current.toString().strip());
                current.setLength(0);
            } else if (quoted || c != ' ') {
                current.append(c);
            }
        }
        items.add(current.toString().strip());
        return items;
    }

    private static boolean isNumber(String s) {
        return !s.isEmpty() && s.chars().allMatch(Character::isDigit);
    }

    /** A field written as {@code p,l,f} at {@code items[i]}, or as a symbol; returns the field and the next index. */
    private static Object[] field(List<String> items, int i, Map<String, Symbol> symbols) {
        String t = items.get(i);
        if (isNumber(t)) {
            if (i + 2 >= items.size()) {
                throw new UtilityException("field p,l,f expected at " + t);
            }
            return new Object[] {new Field(Integer.parseInt(t), Integer.parseInt(items.get(i + 1)),
                    items.get(i + 2).toUpperCase(Locale.ROOT)), i + 3};
        }
        Symbol s = symbols.get(t.toUpperCase(Locale.ROOT));
        if (s == null || s.field() == null) {
            throw new UtilityException("not a field: " + t);
        }
        return new Object[] {s.field(), i + 1};
    }

    static List<Key> sortFields(String fields, Map<String, Symbol> symbols) {
        List<String> items = split(fields);
        List<Key> keys = new ArrayList<>();
        int i = 0;
        while (i < items.size()) {
            Object[] f = field(items, i, symbols);
            Field field = (Field) f[0];
            i = (int) f[1];
            if (i >= items.size()) {
                throw new UtilityException("order A or D expected after " + field);
            }
            String order = items.get(i++).toUpperCase(Locale.ROOT);
            if (!order.equals("A") && !order.equals("D")) {
                throw new UtilityException("order A or D expected, not " + order);
            }
            if (!List.of("CH", "BI", "ZD", "PD").contains(field.format())) {
                throw new UtilityException("format " + field.format() + " is not understood by this SORT");
            }
            keys.add(new Key(field, order.equals("A")));
        }
        return keys;
    }

    private static Comparator<byte[]> order(List<Key> keys) {
        return (a, b) -> {
            for (Key k : keys) {
                int c = k.field().numeric()
                        ? Comparators.numeric().compare(k.field().value(a), k.field().value(b))
                        : Comparators.bytes().compare(k.field().bytes(a), k.field().bytes(b));
                if (c != 0) {
                    return k.ascending() ? c : -c;
                }
            }
            return 0;
        };
    }

    // --- INCLUDE COND

    /** One comparison of INCLUDE COND. */
    record Comparison(Field left, String op, Field rightField, Constant rightConstant) {
    }

    private static Constant constant(String t) {
        String u = t.toUpperCase(Locale.ROOT);
        if (u.startsWith("C'") && t.endsWith("'")) {
            return new Constant(EBCDIC.encode(t.substring(2, t.length() - 1)), null);
        }
        if (u.startsWith("X'") && t.endsWith("'")) {
            return new Constant(HexFormat.of().parseHex(t.substring(2, t.length() - 1)), null);
        }
        try {
            return new Constant(null, new BigDecimal(t));
        } catch (NumberFormatException e) {
            throw new UtilityException("constant not understood: " + t);
        }
    }

    /** OR of ANDs of comparisons: AND binds before OR. */
    static List<List<Comparison>> condition(String cond, Map<String, Symbol> symbols) {
        List<String> items = split(cond);
        List<List<Comparison>> ors = new ArrayList<>();
        List<Comparison> ands = new ArrayList<>();
        int i = 0;
        while (true) {
            Object[] l = field(items, i, symbols);
            i = (int) l[1];
            if (i + 1 >= items.size()) {
                throw new UtilityException("operator and operand expected in COND");
            }
            String op = items.get(i++).toUpperCase(Locale.ROOT);
            if (!List.of("EQ", "NE", "GT", "GE", "LT", "LE").contains(op)) {
                throw new UtilityException("operator " + op + " is not understood");
            }
            String t = items.get(i);
            Symbol s = symbols.get(t.toUpperCase(Locale.ROOT));
            Comparison c;
            if (s != null && s.constant() != null) {
                c = new Comparison((Field) l[0], op, null, s.constant());
                i++;
            } else if (s != null || (isNumber(t) && i + 2 < items.size() && isNumber(items.get(i + 1))
                    && List.of("CH", "BI", "ZD", "PD").contains(items.get(i + 2).toUpperCase(Locale.ROOT)))) {
                Object[] r = field(items, i, symbols);
                c = new Comparison((Field) l[0], op, (Field) r[0], null);
                i = (int) r[1];
            } else {
                c = new Comparison((Field) l[0], op, null, constant(t));
                i++;
            }
            ands.add(c);
            if (i >= items.size()) {
                break;
            }
            String conj = items.get(i++).toUpperCase(Locale.ROOT);
            if (conj.equals("OR") || conj.equals("|")) {
                ors.add(ands);
                ands = new ArrayList<>();
            } else if (!conj.equals("AND") && !conj.equals("&")) {
                throw new UtilityException("AND or OR expected, not " + conj);
            }
        }
        ors.add(ands);
        return ors;
    }

    private static boolean holds(List<List<Comparison>> ors, byte[] record) {
        for (List<Comparison> ands : ors) {
            boolean all = true;
            for (Comparison c : ands) {
                all &= holds(c, record);
            }
            if (all) {
                return true;
            }
        }
        return false;
    }

    private static boolean holds(Comparison c, byte[] record) {
        int r;
        if (c.left().numeric()) {
            BigDecimal right = c.rightField() != null ? c.rightField().value(record) : c.rightConstant().number();
            if (right == null) {
                throw new UtilityException("a numeric field compared with a character constant");
            }
            r = Comparators.numeric().compare(c.left().value(record), right);
        } else {
            byte[] left = c.left().bytes(record);
            byte[] right = c.rightField() != null ? c.rightField().bytes(record) : c.rightConstant().bytes();
            if (right == null) {
                throw new UtilityException("a character field compared with a number");
            }
            r = Comparators.bytes().compare(left, padded(right, left.length));
        }
        return switch (c.op()) {
            case "EQ" -> r == 0;
            case "NE" -> r != 0;
            case "GT" -> r > 0;
            case "GE" -> r >= 0;
            case "LT" -> r < 0;
            default -> r <= 0;
        };
    }

    /** A character constant padded with blanks, or cut, to the length of the field. */
    private static byte[] padded(byte[] b, int n) {
        byte[] out = Arrays.copyOf(b, n);
        for (int i = b.length; i < n; i++) {
            out[i] = BLANK;
        }
        return out;
    }

    // --- OUTREC

    /** One item of OUTREC FIELDS: at a column (0 if next), blanks, a field copied, or a field edited by a mask. */
    record OutItem(int column, int blanks, Field field, String mask) {
    }

    static List<OutItem> outrec(String fields, Map<String, Symbol> symbols) {
        List<String> items = split(fields);
        List<OutItem> out = new ArrayList<>();
        int i = 0;
        while (i < items.size()) {
            String t = items.get(i);
            int column = 0;
            int colon = t.indexOf(':');
            if (colon > 0 && isNumber(t.substring(0, colon))) {
                column = Integer.parseInt(t.substring(0, colon));
                t = t.substring(colon + 1);
                items.set(i, t);
            }
            String u = t.toUpperCase(Locale.ROOT);
            if (u.matches("\\d*X")) {
                out.add(new OutItem(column, u.length() == 1 ? 1 : Integer.parseInt(u.substring(0, u.length() - 1)), null, null));
                i++;
                continue;
            }
            Field f;
            if (isNumber(t)) {
                if (i + 1 >= items.size() || !isNumber(items.get(i + 1))) {
                    throw new UtilityException("p,l expected at " + t);
                }
                f = new Field(Integer.parseInt(t), Integer.parseInt(items.get(i + 1)), "CH");
                i += 2;
                if (i < items.size() && List.of("ZD", "PD", "CH").contains(items.get(i).toUpperCase(Locale.ROOT))) {
                    f = new Field(f.position(), f.length(), items.get(i).toUpperCase(Locale.ROOT));
                    i++;
                }
            } else {
                Object[] sf = field(items, i, symbols);
                f = (Field) sf[0];
                i = (int) sf[1];
            }
            String mask = null;
            if (i < items.size() && items.get(i).toUpperCase(Locale.ROOT).startsWith("EDIT=(")) {
                String e = items.get(i++);
                mask = e.substring("EDIT=(".length(), e.length() - 1);
                if (!f.numeric()) {
                    throw new UtilityException("EDIT on a field that is not ZD or PD");
                }
                for (char c : mask.toCharArray()) {
                    if ("IS".indexOf(c) >= 0) {
                        throw new UtilityException("EDIT mask character " + c + " is not understood by this SORT");
                    }
                }
            }
            out.add(new OutItem(column, 0, f, mask));
        }
        return out;
    }

    private static byte[] reformat(List<OutItem> items, byte[] record) {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        for (OutItem item : items) {
            if (item.column() > 0) {
                if (item.column() - 1 < out.size()) {
                    throw new UtilityException("OUTREC column " + item.column() + " is before the end of the previous item");
                }
                while (out.size() < item.column() - 1) {
                    out.write(BLANK);
                }
            }
            if (item.field() == null) {
                for (int b = 0; b < item.blanks(); b++) {
                    out.write(BLANK);
                }
            } else if (item.mask() == null) {
                out.writeBytes(item.field().bytes(record));
            } else {
                out.writeBytes(EBCDIC.encode(edit(item.mask(), item.field().value(record))));
            }
        }
        return out.toByteArray();
    }

    /** The digits of the value, right-aligned in the {@code T} positions of the mask; the sign is not shown. */
    static String edit(String mask, BigDecimal value) {
        String digits = value.unscaledValue().abs().toString();
        int slots = (int) mask.chars().filter(c -> c == 'T').count();
        digits = digits.length() >= slots ? digits.substring(digits.length() - slots) : "0".repeat(slots - digits.length()) + digits;
        StringBuilder sb = new StringBuilder();
        int d = 0;
        for (char c : mask.toCharArray()) {
            sb.append(c == 'T' ? digits.charAt(d++) : c);
        }
        return sb.toString();
    }
}
