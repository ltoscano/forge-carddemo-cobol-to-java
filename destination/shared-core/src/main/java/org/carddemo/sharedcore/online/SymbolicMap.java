package org.carddemo.sharedcore.online;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.online.SymbolicMaps.MapField;
import org.carddemo.sharedcore.online.SymbolicMaps.MapLayout;
import org.carddemo.sharedcore.program.Reply;

/**
 * The storage of a symbolic map ({@code COPY <mapset>}, for example {@code legacy/app/cpy-bms/COSGN00.CPY:17-152}): the
 * input structure {@code <map>I} and the output structure {@code <map>O}, which REDEFINES it, so one value per named
 * field serves both, as in the legacy. A value received stays in the field and is sent back unless the program moves
 * something else into it. Each field also has its length subfield L ({@code COMP PIC S9(4)}), its attribute byte A (on
 * input, the flag byte F that A redefines) and the extended attributes C (colour), P (programmed symbols), H (highlight)
 * and V (validation) of {@code DSATTS}/{@code EXTATT=YES}. Fields go by the name of the map without suffix
 * ({@code USERID} for USERIDI, USERIDO, USERIDL), as in {@link Reply.Screen} and in the scenarios.
 *
 * <p>Built from {@link SymbolicMaps}, never by hand: {@code SymbolicMap.of("COSGN0A")}. A new map is working storage
 * without VALUE: every field and every subfield LOW-VALUES, every L zero.
 *
 * <p>What BMS does, as this class does it (CICS Application Programming Guide, BMS; not verified by execution):
 * <ul>
 *   <li>RECEIVE MAP ({@link #receive}): every named field takes what the terminal sent for it, left-justified and padded
 *       with blanks (DFHMDF JUSTIFY default), its L the length received; a field not sent is LOW-VALUES with L zero. The
 *       flag byte is not modelled (X'00': no field cleared with EOF).</li>
 *   <li>SEND MAP ({@link #send}): the output fields as the program left them (LOW-VALUES are not sent: the screen keeps
 *       what it shows), the options written on the SEND plus the CTRL options of the map set. The cursor: with CURSOR,
 *       the first field in the order of the map whose L is -1 (symbolic cursor positioning), else the field with IC;
 *       without CURSOR, the field with IC. The attribute bytes are kept but {@link Reply.Screen} does not carry them.</li>
 * </ul>
 */
public final class SymbolicMap {

    /** The subfields of a field besides its value and its length. */
    public enum Attribute { A, C, P, H, V }

    private final MapLayout layout;
    private final Map<String, String> values = new LinkedHashMap<>();
    private final Map<String, Integer> lengths = new LinkedHashMap<>();
    private final Map<String, Map<Attribute, String>> attributes = new LinkedHashMap<>();

    private SymbolicMap(MapLayout layout) {
        this.layout = layout;
        lowValues();
    }

    /** A new symbolic map of the legacy map {@code map} ({@code COSGN0A}). */
    public static SymbolicMap of(String map) {
        return new SymbolicMap(SymbolicMaps.layout(map));
    }

    public String mapset() {
        return layout.mapset();
    }

    public String map() {
        return layout.map();
    }

    public MapLayout layout() {
        return layout;
    }

    /** MOVE LOW-VALUES TO {@code <map>O} (or {@code I}): every field and every subfield X'00', every L zero. */
    public void lowValues() {
        for (MapField f : layout.fields()) {
            values.put(f.name(), Text.lowValues(f.length()));
            lengths.put(f.name(), 0);
            Map<Attribute, String> a = new LinkedHashMap<>();
            for (Attribute x : Attribute.values()) {
                a.put(x, Text.lowValues(1));
            }
            attributes.put(f.name(), a);
        }
    }

    /** MOVE value TO {@code <field>O} or {@code <field>I}: alphanumeric MOVE to the length of the field. */
    public void move(String field, String value) {
        values.put(field, Text.move(value, field(field).length()));
    }

    /**
     * MOVE number TO {@code <field>O} where the copybook gives the O field the PICOUT of the map
     * ({@code legacy/app/cpy-bms/COACTVW.CPY:302}, ACRDLIMO PIC +ZZZ,ZZZ,ZZZ.99): a numeric-edited MOVE.
     */
    public void moveEdited(String field, BigDecimal value) {
        MapField f = field(field);
        String picture = f.picout().orElseThrow(() -> new IllegalArgumentException(field + " of " + map() + " has no PICOUT"));
        values.put(field, NumericEdit.format(value, picture));
    }

    /**
     * The first characters of the field replaced by {@code value}, the rest kept: what a command that writes a shorter
     * area into the field leaves (ASSIGN SYSID into the 8-character SYSIDO writes 4, {@code COSGN00C.cbl:200-202}).
     */
    public void overlay(String field, String value) {
        int n = field(field).length();
        String old = values.get(field);
        String head = value.length() > n ? value.substring(0, n) : value;
        values.put(field, head + old.substring(head.length()));
    }

    /** The value of the field ({@code <field>I}, the same storage as {@code <field>O}). */
    public String get(String field) {
        field(field);
        return values.get(field);
    }

    /** MOVE n TO {@code <field>L}; -1 asks for the cursor on the field. */
    public void setLength(String field, int n) {
        field(field);
        lengths.put(field, n);
    }

    /** {@code <field>L}. */
    public int length(String field) {
        field(field);
        return lengths.get(field);
    }

    /** MOVE value TO {@code <field>A} (or C, P, H, V): one character, a constant of {@link Dfhbmsca}. */
    public void setAttribute(String field, Attribute which, String value) {
        field(field);
        attributes.get(field).put(which, Text.move(value, 1));
    }

    /**
     * {@code COPY CSSETATY REPLACING ==(TESTVAR1)== BY ==flag== ==(SCRNVAR2)== BY ==field== ==(MAPNAME3)== BY ==map==}
     * ({@code legacy/app/cpy/CSSETATY.cpy:17-27}), the template COACTUPC copies 39 times ({@code COACTUPC.cbl:3208-3435})
     * and COTRTUPC once ({@code COTRTUPC.cbl:1358-1361}): when the edit of a field failed or found it blank and the
     * program is reentered, the colour of the field turns red ({@code MOVE DFHRED TO <field>C}) and a blank field shows
     * {@code *} ({@code MOVE '*' TO <field>O}). The three conditions are what the program tests by name:
     *
     * @param field           SCRNVAR2, the field of this map
     * @param flgNotOk        {@code FLG-<TESTVAR1>-NOT-OK}
     * @param flgBlank        {@code FLG-<TESTVAR1>-BLANK}
     * @param cdemoPgmReenter {@code CDEMO-PGM-REENTER} of the commarea
     */
    public void csSetAty(String field, boolean flgNotOk, boolean flgBlank, boolean cdemoPgmReenter) {
        field(field);
        if ((flgNotOk || flgBlank) && cdemoPgmReenter) {
            setAttribute(field, Attribute.C, Dfhbmsca.DFHRED);
            if (flgBlank) {
                move(field, "*");
            }
        }
    }

    /** {@code <field>A} (or C, P, H, V). */
    public String attribute(String field, Attribute which) {
        field(field);
        return attributes.get(field).get(which);
    }

    /**
     * RECEIVE MAP INTO {@code <map>I}: each named field takes what the terminal sent for it, padded with blanks, its L the
     * length received; a field the terminal did not send is LOW-VALUES with L zero; A and the extended attributes X'00'.
     */
    public void receive(Map<String, String> sent) {
        for (MapField f : layout.fields()) {
            String v = sent.get(f.name());
            if (v == null) {
                values.put(f.name(), Text.lowValues(f.length()));
                lengths.put(f.name(), 0);
            } else {
                values.put(f.name(), Text.move(v, f.length()));
                lengths.put(f.name(), Math.min(v.length(), f.length()));
            }
            attributes.get(f.name()).replaceAll((k, x) -> Text.lowValues(1));
        }
    }

    /**
     * Fields of the input structure set by name, as a test states the area after a command that failed
     * ({@link Cics#area}); a name may carry the suffix I ({@code USERIDI}). A name that is not a field of the map is
     * refused; a null value is LOW-VALUES.
     */
    public void setInput(Map<String, String> fields) {
        fields.forEach((name, v) -> {
            String f = values.containsKey(name) ? name
                    : name.endsWith("I") && values.containsKey(name.substring(0, name.length() - 1)) ? name.substring(0, name.length() - 1)
                    : null;
            if (f == null) {
                throw new IllegalArgumentException(name + " is not a field of map " + map());
            }
            move(f, v == null ? Text.lowValues(field(f).length()) : v);
        });
    }

    /** The output fields as SEND MAP sends them, by name, in the order of the map. */
    public Map<String, String> output() {
        return new LinkedHashMap<>(values);
    }

    /** Where SEND MAP puts the cursor, given the options of the SEND (see the class description). */
    public Optional<String> cursor(Set<String> sendOptions) {
        Optional<String> initial = layout.fields().stream().filter(MapField::initialCursor).map(MapField::name).findFirst();
        if (sendOptions.contains("CURSOR")) {
            Optional<String> symbolic = lengths.entrySet().stream().filter(e -> e.getValue() == -1).map(Map.Entry::getKey).findFirst();
            return symbolic.isPresent() ? symbolic : initial;
        }
        return initial;
    }

    /**
     * EXEC CICS SEND MAP(map) MAPSET(mapset) FROM({@code <map>O}) with the options written on it ({@code ERASE},
     * {@code CURSOR}, {@code FREEKB}, ...): the screen as the reply carries it, with the CTRL options of the map set added.
     */
    public Reply.Screen send(String... options) {
        Set<String> all = new LinkedHashSet<>(List.of(options));
        all.addAll(layout.ctrl());
        return new Reply.Screen(mapset(), map(), output(), cursor(all), Set.copyOf(all));
    }

    private MapField field(String name) {
        return layout.field(name).orElseThrow(() -> new IllegalArgumentException(name + " is not a field of map " + map()));
    }
}
