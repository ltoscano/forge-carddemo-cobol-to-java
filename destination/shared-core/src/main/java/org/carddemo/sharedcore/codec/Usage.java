package org.carddemo.sharedcore.codec;

/** How a field is stored: the USAGE clauses the legacy uses (census in foundation/REPORT.md, section 2). */
public enum Usage {
    /** Zoned decimal for numeric pictures (sign in the last byte), characters for alphanumeric ones. */
    DISPLAY,
    /** Binary, big-endian, 2, 4 or 8 bytes by number of digits; COMP, COMP-4 and BINARY. */
    COMP,
    /** Packed decimal, two digits per byte, sign in the last half-byte. */
    COMP_3,
    /** Native binary: same sizes as COMP, never truncated to the digits of the picture. */
    COMP_5;

    /** Parses a USAGE clause as written in a copybook ({@code COMP}, {@code COMP-3}, {@code BINARY}...); blank is DISPLAY. */
    public static Usage parse(String clause) {
        return switch (clause.strip().toUpperCase()) {
            case "", "DISPLAY" -> DISPLAY;
            case "COMP", "COMP-4", "BINARY", "COMPUTATIONAL", "COMPUTATIONAL-4" -> COMP;
            case "COMP-3", "PACKED-DECIMAL", "COMPUTATIONAL-3" -> COMP_3;
            case "COMP-5", "COMPUTATIONAL-5" -> COMP_5;
            default -> throw new IllegalArgumentException("usage not used by the legacy: " + clause);
        };
    }
}
