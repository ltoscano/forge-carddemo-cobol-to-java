package org.carddemo.sharedcore.online;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.codec.Functions;
import org.carddemo.sharedcore.codec.Text;

/**
 * {@code WS-DATE-TIME} ({@code legacy/app/cpy/CSDAT01Y.cpy:17-55}), the working storage in which the 21 online programs
 * with a map build the date and time of their screen header: {@code MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA}, then
 * the parts moved one by one into the edited groups ({@code legacy/app/cbl/COSGN00C.cbl:177-194}). Fields go by their
 * COBOL name; a group ({@code WS-CURDATE-MM-DD-YY}) reads as the concatenation of its fields, FILLER separators included.
 *
 * <p>Every elementary field is PIC 9(nn) DISPLAY: {@link #move} is a MOVE to it (right-justified, zeros on the left,
 * truncated on the left, as a MOVE to an unsigned integer). Fields without VALUE start at LOW-VALUES; the FILLERs hold
 * their VALUE ({@code '/'}, {@code ':'}, {@code '-'}, {@code ' '}, {@code '.'}).
 */
public final class WsDateTime {

    private record Item(String name, int length, String literal) {
    }

    private static final List<Item> ITEMS = List.of(
            new Item("WS-CURDATE-YEAR", 4, null), new Item("WS-CURDATE-MONTH", 2, null), new Item("WS-CURDATE-DAY", 2, null),
            new Item("WS-CURTIME-HOURS", 2, null), new Item("WS-CURTIME-MINUTE", 2, null), new Item("WS-CURTIME-SECOND", 2, null),
            new Item("WS-CURTIME-MILSEC", 2, null),
            new Item("WS-CURDATE-MM", 2, null), new Item("FILLER-1", 1, "/"), new Item("WS-CURDATE-DD", 2, null),
            new Item("FILLER-2", 1, "/"), new Item("WS-CURDATE-YY", 2, null),
            new Item("WS-CURTIME-HH", 2, null), new Item("FILLER-3", 1, ":"), new Item("WS-CURTIME-MM", 2, null),
            new Item("FILLER-4", 1, ":"), new Item("WS-CURTIME-SS", 2, null),
            new Item("WS-TIMESTAMP-DT-YYYY", 4, null), new Item("FILLER-5", 1, "-"), new Item("WS-TIMESTAMP-DT-MM", 2, null),
            new Item("FILLER-6", 1, "-"), new Item("WS-TIMESTAMP-DT-DD", 2, null), new Item("FILLER-7", 1, " "),
            new Item("WS-TIMESTAMP-TM-HH", 2, null), new Item("FILLER-8", 1, ":"), new Item("WS-TIMESTAMP-TM-MM", 2, null),
            new Item("FILLER-9", 1, ":"), new Item("WS-TIMESTAMP-TM-SS", 2, null), new Item("FILLER-10", 1, "."),
            new Item("WS-TIMESTAMP-TM-MS6", 6, null));

    /** The groups, by their first and last elementary field (REDEFINES -N included). */
    private static final Map<String, String[]> GROUPS = Map.of(
            "WS-CURDATE-DATA", new String[] {"WS-CURDATE-YEAR", "WS-CURTIME-MILSEC"},
            "WS-CURDATE", new String[] {"WS-CURDATE-YEAR", "WS-CURDATE-DAY"},
            "WS-CURDATE-N", new String[] {"WS-CURDATE-YEAR", "WS-CURDATE-DAY"},
            "WS-CURTIME", new String[] {"WS-CURTIME-HOURS", "WS-CURTIME-MILSEC"},
            "WS-CURTIME-N", new String[] {"WS-CURTIME-HOURS", "WS-CURTIME-MILSEC"},
            "WS-CURDATE-MM-DD-YY", new String[] {"WS-CURDATE-MM", "WS-CURDATE-YY"},
            "WS-CURTIME-HH-MM-SS", new String[] {"WS-CURTIME-HH", "WS-CURTIME-SS"},
            "WS-TIMESTAMP", new String[] {"WS-TIMESTAMP-DT-YYYY", "WS-TIMESTAMP-TM-MS6"});

    private final Map<String, String> values = new LinkedHashMap<>();

    public WsDateTime() {
        for (Item i : ITEMS) {
            values.put(i.name(), i.literal() != null ? i.literal() : Text.lowValues(i.length()));
        }
    }

    /** MOVE FUNCTION CURRENT-DATE TO WS-CURDATE-DATA: its first 16 characters, {@code YYYYMMDDhhmmsshh}. */
    public void moveCurrentDate(Clock clock) {
        moveGroup("WS-CURDATE-DATA", Functions.currentDate(clock));
    }

    /** An elementary field or a group, as the storage holds it. */
    public String get(String name) {
        if (GROUPS.containsKey(name)) {
            StringBuilder b = new StringBuilder();
            for (Item i : items(name)) {
                b.append(values.get(i.name()));
            }
            return b.toString();
        }
        item(name);
        return values.get(name);
    }

    /** MOVE value TO an elementary field (PIC 9: right-justified, zeros on the left, truncated on the left). */
    public void move(String field, String value) {
        Item i = item(field);
        if (i.literal() != null) {
            throw new IllegalArgumentException(field + " is a FILLER");
        }
        String v = value.length() >= i.length() ? value.substring(value.length() - i.length())
                : "0".repeat(i.length() - value.length()) + value;
        values.put(field, v);
    }

    /** A group MOVE: the characters laid over the fields of the group, in order, padded with spaces or truncated. */
    private void moveGroup(String group, String value) {
        List<Item> items = items(group);
        int total = items.stream().mapToInt(Item::length).sum();
        String v = Text.move(value, total);
        int at = 0;
        for (Item i : items) {
            values.put(i.name(), v.substring(at, at + i.length()));
            at += i.length();
        }
    }

    private static List<Item> items(String group) {
        String[] g = GROUPS.get(group);
        List<Item> out = new ArrayList<>();
        boolean in = false;
        for (Item i : ITEMS) {
            in = in || i.name().equals(g[0]);
            if (in) {
                out.add(i);
            }
            if (i.name().equals(g[1])) {
                break;
            }
        }
        return out;
    }

    private static Item item(String name) {
        return ITEMS.stream().filter(i -> i.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(name + " is not a field of WS-DATE-TIME"));
    }
}
