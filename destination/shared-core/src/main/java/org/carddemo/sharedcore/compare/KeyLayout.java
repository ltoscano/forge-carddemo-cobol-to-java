package org.carddemo.sharedcore.compare;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * The parts of a key or of a sort specification, each with its type. A key whose parts are character and numeric
 * fields (a SORT with CH and ZD fields, {@code legacy/app/jcl/PRTCATBL.jcl:47-52}) compares part by part, each
 * with the comparator of its type.
 */
public record KeyLayout(List<KeyType> parts) implements Comparator<List<?>> {

    public KeyLayout {
        parts = List.copyOf(parts);
    }

    public static KeyLayout of(KeyType... parts) {
        return new KeyLayout(List.of(parts));
    }

    @Override
    public int compare(List<?> a, List<?> b) {
        if (a.size() != parts.size() || b.size() != parts.size()) {
            throw new IllegalArgumentException("a key of this layout has " + parts.size() + " parts");
        }
        for (int i = 0; i < parts.size(); i++) {
            int c = switch (parts.get(i)) {
                case CHARACTER -> Comparators.characters().compare((String) a.get(i), (String) b.get(i));
                case NUMERIC -> Comparators.numeric().compare((BigDecimal) a.get(i), (BigDecimal) b.get(i));
            };
            if (c != 0) {
                return c;
            }
        }
        return 0;
    }
}
