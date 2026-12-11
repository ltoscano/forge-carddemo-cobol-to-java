package org.carddemo.sharedcore.online;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;

/**
 * A communication area held by elementary field name, as {@link org.carddemo.sharedcore.program.Task#commarea()} gives
 * it and {@link org.carddemo.sharedcore.program.Reply#commarea()} carries it (decision P2). Its {@link Layout} is the
 * list of elementary fields in the order of the copybook: {@link CardDemoCommarea#LAYOUT} for {@code CARDDEMO-COMMAREA}
 * ({@code legacy/app/cpy/COCOM01Y.cpy:19-44}), extended by a program with the fields it writes after the {@code COPY}
 * ({@code legacy/app/cbl/COTRN00C.cbl:60-70}, {@code COPAUS1C.cbl:109-121}) or with an area of its own sent after it
 * ({@code COCRDUPC.cbl:396-400}).
 *
 * <p>Values are text as the legacy field holds it: a PIC X field padded with spaces to its length; an unsigned DISPLAY
 * numeric field its digits with leading zeros ({@code CDEMO-ACCT-ID}, 11 digits); a signed or binary numeric field
 * ({@code CDEMO-CPVD-PAGE-NUM PIC S9(04) COMP}) the plain decimal value ({@code 1}, {@code -3}), the form in which the
 * scenarios state it. A PIC X field that holds bytes which are not text (a key of the hierarchical database:
 * {@code CDEMO-CPVD-PAU-SELECTED PIC X(08)}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:112}) holds one
 * character of cp037 per byte ({@link org.carddemo.sharedcore.codec.CodePage#CP037}, which decodes and encodes every
 * byte one to one), LOW-VALUES being U+0000 and spaces U+0020 as in any other field; a scenario states such a value as
 * {@code {"hex": ...}} (decision PS1R1). An element of an OCCURS is named {@code NAME(i)}, from 1, as the scenarios name it.
 *
 * <p>A new area holds each field's VALUE clause, or LOW-VALUES where it has none (working storage without VALUE,
 * the model taken by the translations). {@link #receive} is {@code MOVE DFHCOMMAREA(1:EIBCALEN) TO ...}: the fields the
 * task received take their value, the others keep theirs (a commarea given by field cannot be shorter than its copybook).
 * {@link #initialize} is {@code INITIALIZE}: PIC X to spaces, numeric to zero, VALUE clauses not applied.
 */
public final class Commarea {

    /** One elementary field: name, type, VALUE clause (null when none). */
    public record Field(String name, FieldType type, String value) {

        /** {@code PIC X(length)}, no VALUE. */
        public static Field alphanumeric(String name, int length) {
            return new Field(name, FieldType.alphanumeric(length, false), null);
        }

        /** A field of any picture and usage ({@code "9(08)"}, {@code "S9(04)"} with {@link Usage#COMP}), no VALUE. */
        public static Field of(String name, String picture, Usage usage) {
            return new Field(name, FieldType.of(picture, usage), null);
        }

        /** The same field with a VALUE clause, as the field holds it. */
        public Field withValue(String v) {
            return new Field(name, type, v);
        }

        /** {@code OCCURS n TIMES}: the elements {@code NAME(1)} to {@code NAME(n)}. */
        public List<Field> occurs(int n) {
            List<Field> out = new ArrayList<>();
            for (int i = 1; i <= n; i++) {
                out.add(new Field(name + "(" + i + ")", type, value));
            }
            return out;
        }
    }

    /** The elementary fields of an area, in order. */
    public record Layout(List<Field> fields) {

        public Layout {
            fields = List.copyOf(fields);
            Map<String, Boolean> seen = new LinkedHashMap<>();
            for (Field f : fields) {
                if (seen.put(f.name(), true) != null) {
                    throw new IllegalArgumentException("field " + f.name() + " twice in a commarea layout");
                }
            }
        }

        /** This layout followed by more fields (the program's own, after the copybook). */
        public Layout with(List<Field> more) {
            List<Field> all = new ArrayList<>(fields);
            all.addAll(more);
            return new Layout(all);
        }

        /** {@link #with(List)} for single fields. */
        public Layout with(Field... more) {
            return with(List.of(more));
        }

        /** LENGTH OF the area: the bytes of its fields. */
        public int byteLength() {
            return fields.stream().mapToInt(f -> f.type().byteLength()).sum();
        }

        /** A new area of this layout (VALUE clauses, LOW-VALUES elsewhere). */
        public Commarea newArea() {
            return new Commarea(this);
        }
    }

    private final Layout layout;
    private final Map<String, Field> byName = new LinkedHashMap<>();
    private final Map<String, String> values = new LinkedHashMap<>();

    private Commarea(Layout layout) {
        this.layout = layout;
        for (Field f : layout.fields()) {
            byName.put(f.name(), f);
            values.put(f.name(), f.value() != null ? f.value() : Text.lowValues(textLength(f)));
        }
    }

    public Layout layout() {
        return layout;
    }

    /** The value of a field as the area holds it. */
    public String get(String field) {
        field(field);
        return values.get(field);
    }

    /**
     * A condition name (88): the field holds {@code value}. On a PIC X field the comparison is of text, after padding
     * the value to the field. On a numeric field the 88 has a numeric VALUE and the test is the numeric comparison
     * {@code field = value}, read as {@link #comparisonValue} reads it: {@code CDEMO-PGM-ENTER} (VALUE 0 of
     * {@code CDEMO-PGM-CONTEXT} 9(01), {@code legacy/app/cpy/COCOM01Y.cpy:29-31}) is TRUE on LOW-VALUES and on a space,
     * {@code CDEMO-PGM-REENTER} (VALUE 1) is FALSE there ({@code commarea/output.txt} lines 4-5, columns ENTER and
     * REENT).
     */
    public boolean is(String field, String value) {
        Field f = field(field);
        if (f.type().picture().alphanumeric()) {
            return values.get(field).equals(Text.move(value, f.type()));
        }
        return comparisonValue(field).compareTo(new BigDecimal(value)) == 0;
    }

    /**
     * {@code IF field = value} on a numeric field: {@link #comparisonValue} equal to {@code value}. The form the programs
     * write as {@code IF CDEMO-ACCT-ID = 0} ({@code legacy/app/cbl/COCRDLIC.cbl:849, :861}, {@code COCRDSLC.cbl:462, :468}).
     */
    public boolean equalsNumber(String field, long value) {
        return comparisonValue(field).compareTo(BigDecimal.valueOf(value)) == 0;
    }

    /**
     * The value a numeric comparison ({@code IF field = 0}, {@code WHEN field = 0}, an 88 of the field) reads from a
     * numeric field of the area. When the field holds a number, that number ({@link #number}). When an unsigned DISPLAY
     * field holds bytes that are not digits (LOW-VALUES or spaces, as a commarea received from a caller that never set the
     * field), each byte gives the digit of its low half, as PACK does under NUMPROC(NOPFD) of the compiler profile
     * (decision S12): LOW-VALUE (X'00') and a space (X'40', X'20' in ASCII) give 0, so a field of LOW-VALUES or of spaces
     * is 0 and {@code 1234567} followed by four spaces is 12345670000 (run of {@code commarea/PIC9.cbl}, decision LR3:
     * {@code commarea/output.txt} lines 4-5, 14-15, 16-20, columns EQ0, EQ1 and EQV; z/OS not executed). The field is not
     * NUMERIC for all that ({@link #isNumeric}, column NUM). Refused for any other byte (a letter has no single low half
     * across EBCDIC and ASCII, and no run covers it) and for a non-numeric field of another usage or a signed one (no
     * run covers them).
     *
     * <p>Arithmetic on such a field is not this value: GnuCOBOL's COMPUTE reads a trailing X'00' otherwise (column VAL of
     * the same lines), and no program of CardDemo computes with a field of COCOM01Y.
     */
    public BigDecimal comparisonValue(String field) {
        Field f = field(field);
        if (f.type().picture().alphanumeric()) {
            throw new IllegalArgumentException(field + " is not numeric");
        }
        if (isNumeric(field)) {
            return number(field);
        }
        return new BigDecimal(new BigInteger(lowHalfDigits(f)), f.type().picture().scale());
    }

    /**
     * {@code MOVE field TO} a PIC 9(length) DISPLAY field (unsigned integer), as the text that field then holds. From a
     * field holding a number: its digits, with leading zeros, cut on the left to {@code length} (a numeric MOVE). From an
     * unsigned DISPLAY field holding bytes that are not digits, to a field of the same length: the bytes unchanged,
     * LOW-VALUES staying LOW-VALUES ({@code commarea/output.txt}, column M9: every line). The moves of the programs are of
     * this kind: {@code MOVE CDEMO-ACCT-ID TO CC-ACCT-ID-N}, 9(11) to 9(11) ({@code legacy/app/cbl/COCRDSLC.cbl:342-343},
     * {@code COCRDUPC.cbl:490-491}), {@code MOVE CDEMO-ACCT-ID TO WS-ACCT-ID} 9(11) ({@code COPAUS1C.cbl:213, :231}). Such
     * bytes to a field of another length are refused: no run covers it.
     */
    public String moveToDisplay(String field, int length) {
        Field f = field(field);
        if (isNumeric(field)) {
            String digits = number(field).toBigInteger().abs().toString();
            return digits.length() >= length ? digits.substring(digits.length() - length) : "0".repeat(length - digits.length()) + digits;
        }
        requireUnsignedDisplay(f);
        if (f.type().picture().digits() != length) {
            throw new IllegalStateException(field + " holds \"" + values.get(field) + "\": a MOVE of it to a PIC 9(" + length
                    + ") field is not covered by a run");
        }
        return values.get(field);
    }

    /**
     * {@code MOVE field TO} a PIC S9(digits) COMP-3 field (integer), as the value that field then holds: the value of
     * {@link #comparisonValue}, cut on the left to {@code digits} digits. A field of LOW-VALUES or spaces gives a packed 0
     * with a positive sign ({@code commarea/output.txt}, column MP: lines 4-5 X'0C', every other line the value of EQ0 /
     * EQ1). The move of the programs: {@code MOVE CDEMO-ACCT-ID TO PA-ACCT-ID}, 9(11) to S9(11) COMP-3
     * ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:971}, {@code cpy/CIPAUSMY.cpy:19}).
     */
    public BigDecimal moveToPacked(String field, int digits) {
        BigInteger v = comparisonValue(field).toBigInteger();
        BigInteger kept = v.abs().mod(BigInteger.TEN.pow(digits));
        return new BigDecimal(v.signum() < 0 ? kept.negate() : kept);
    }

    /**
     * {@code MOVE field TO} a PIC X(length) field, from an unsigned integer DISPLAY field: an alphanumeric MOVE of the
     * field's bytes, padded with spaces or cut on the right, whatever they are (digits, LOW-VALUES, spaces;
     * {@code commarea/output.txt}, column MX: every line). The moves of the programs: {@code MOVE CDEMO-ACCT-ID TO
     * WS-ACCT-ID} X(11) ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:208}), {@code MOVE CDEMO-ACCT-ID
     * TO ACCTSIDO} X(11) and {@code CDEMO-CARD-NUM TO CARDSIDO} X(16) ({@code legacy/app/cbl/COCRDLIC.cbl:852, :864}).
     * Refused from a field of another usage or a signed one, whose text here is not its bytes.
     */
    public String moveToAlphanumeric(String field, int length) {
        Field f = field(field);
        requireUnsignedDisplay(f);
        if (f.type().picture().scale() != 0) {
            throw new IllegalArgumentException(field + " is not an integer");
        }
        return Text.move(values.get(field), length);
    }

    private void requireUnsignedDisplay(Field f) {
        var p = f.type().picture();
        if (p.alphanumeric() || p.signed() || f.type().usage() != Usage.DISPLAY) {
            throw new IllegalStateException(f.name() + " holds \"" + values.get(f.name())
                    + "\": only an unsigned DISPLAY field is read when it holds bytes that are not digits");
        }
    }

    /** The digits of an unsigned DISPLAY field read byte by byte: a digit as itself, LOW-VALUE and space as 0. */
    private String lowHalfDigits(Field f) {
        requireUnsignedDisplay(f);
        String v = values.get(f.name());
        StringBuilder digits = new StringBuilder("0");
        for (char c : v.toCharArray()) {
            if (c >= '0' && c <= '9') {
                digits.append(c);
            } else if (c == '\u0000' || c == ' ') {
                digits.append('0');
            } else {
                throw new IllegalStateException(f.name() + " holds \"" + v + "\": no digit can be read from it");
            }
        }
        return digits.toString();
    }

    /**
     * MOVE text TO field. A PIC X field takes it padded or truncated (alphanumeric MOVE); a numeric field takes it as the
     * field holds it, unchanged (use {@link #setNumber} for a numeric MOVE).
     */
    public void move(String field, String value) {
        Field f = field(field);
        values.put(field, f.type().picture().alphanumeric() ? Text.move(value, f.type()) : value);
    }

    /**
     * MOVE number TO a numeric field: truncated to the digits of the picture on the left and to its scale on the right,
     * as a numeric MOVE does; the sign is lost in an unsigned field. Written in the text form of the class description.
     */
    public void setNumber(String field, BigDecimal value) {
        Field f = field(field);
        var p = f.type().picture();
        if (p.alphanumeric()) {
            throw new IllegalArgumentException(field + " is not numeric");
        }
        BigInteger unscaled = value.setScale(p.scale(), java.math.RoundingMode.DOWN).unscaledValue();
        BigInteger mod = BigInteger.TEN.pow(p.digits());
        BigInteger kept = unscaled.abs().mod(mod);
        boolean negative = p.signed() && unscaled.signum() < 0 && kept.signum() != 0;
        if (f.type().usage() == Usage.DISPLAY && !p.signed()) {
            String digits = kept.toString();
            values.put(field, "0".repeat(p.digits() - digits.length()) + digits);
        } else {
            values.put(field, new BigDecimal(negative ? kept.negate() : kept, p.scale()).toPlainString());
        }
    }

    /** The numeric value of a field; refused when it does not hold a number (test {@link #isNumeric} first, as COBOL does). */
    public BigDecimal number(String field) {
        Field f = field(field);
        if (!isNumeric(field)) {
            throw new IllegalStateException(field + " does not hold a number: \"" + values.get(field) + "\"");
        }
        var p = f.type().picture();
        String v = values.get(field);
        if (f.type().usage() == Usage.DISPLAY && !p.signed()) {
            return new BigDecimal(new BigInteger(v), p.scale());
        }
        return new BigDecimal(v).setScale(p.scale());
    }

    /** {@code field IS NUMERIC}, for the text forms of the class description. */
    public boolean isNumeric(String field) {
        Field f = field(field);
        String v = values.get(field);
        if (f.type().picture().alphanumeric()) {
            return !v.isEmpty() && v.chars().allMatch(c -> c >= '0' && c <= '9');
        }
        if (f.type().usage() == Usage.DISPLAY && !f.type().picture().signed()) {
            return v.length() == f.type().picture().digits() && v.chars().allMatch(c -> c >= '0' && c <= '9');
        }
        return v.matches("[+-]?\\d+(\\.\\d+)?");
    }

    /** INITIALIZE the whole area: PIC X fields to spaces, numeric fields to zero. */
    public void initialize() {
        for (Field f : layout.fields()) {
            initialize(f);
        }
    }

    /** INITIALIZE the fields named (the elements of an OCCURS by their names). */
    public void initialize(String... fields) {
        for (String name : fields) {
            initialize(field(name));
        }
    }

    private void initialize(Field f) {
        if (f.type().picture().alphanumeric()) {
            values.put(f.name(), Text.spaces(f.type().picture().length()));
        } else {
            setNumber(f.name(), BigDecimal.ZERO);
        }
    }

    /**
     * {@code MOVE DFHCOMMAREA(1:EIBCALEN) TO} the area: each field the task received takes its value (a PIC X field
     * padded to its length, a numeric field as received); fields it did not receive keep theirs. A received field that is
     * not in the layout is ignored: it belongs to an area this program does not describe.
     */
    public void receive(Map<String, String> received) {
        received.forEach((name, v) -> {
            if (byName.containsKey(name) && v != null) {
                move(name, v);
            }
        });
    }

    /** The fields as a reply carries them, in the order of the layout. */
    public Map<String, String> asMap() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    private Field field(String name) {
        Field f = byName.get(name);
        if (f == null) {
            throw new IllegalArgumentException(name + " is not a field of this commarea");
        }
        return f;
    }

    /** Characters of the text form of a field before anything is moved to it: the length of a DISPLAY field. */
    private static int textLength(Field f) {
        return f.type().picture().length();
    }
}
