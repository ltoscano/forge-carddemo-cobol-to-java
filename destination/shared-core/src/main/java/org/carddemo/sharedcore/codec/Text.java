package org.carddemo.sharedcore.codec;

/**
 * Alphanumeric fields: what a MOVE leaves in the field, and the bytes in the code page of the data ({@link CodePage}:
 * every byte maps to one character and back, so a record decoded and encoded again is byte-identical).
 */
public final class Text {

    private Text() {
    }

    /**
     * MOVE to an alphanumeric field: padded with spaces on the right and truncated on the right; with
     * {@code JUST RIGHT} ({@code legacy/app/cbl/COMEN01C.cbl:45}) padded on the left and truncated on the left.
     */
    public static String move(String value, FieldType target) {
        int n = target.picture().length();
        if (value.length() >= n) {
            return target.justifiedRight() ? value.substring(value.length() - n) : value.substring(0, n);
        }
        String pad = " ".repeat(n - value.length());
        return target.justifiedRight() ? pad + value : value + pad;
    }

    /** MOVE to a PIC X field of {@code length} characters, not justified: {@link #move(String, FieldType)}. */
    public static String move(String value, int length) {
        return move(value, FieldType.alphanumeric(length, false));
    }

    /** SPACES in a field of {@code length} characters. */
    public static String spaces(int length) {
        return " ".repeat(length);
    }

    /**
     * LOW-VALUES in a field of {@code length} characters: X'00', which every {@link CodePage} decodes to U+0000. Also
     * what the translations hold in working storage that has no VALUE clause and has not been written yet (the model
     * the translation of COSGN00C took; issue #72).
     */
    public static String lowValues(int length) {
        return "\u0000".repeat(length);
    }

    /**
     * The character of HIGH-VALUES: what the code page of the data, {@link CodePage#CP037}, decodes X'FF' to (U+009F).
     * A key moved from HIGH-VALUES ({@code MOVE HIGH-VALUES TO TRAN-ID}, {@code legacy/app/cbl/COBIL00C.cbl:212}) holds
     * it in every position, and the keyed files of the core recognise such a key by it.
     */
    public static final char HIGH_VALUE = CodePage.CP037.decode(new byte[] {(byte) 0xFF}).charAt(0);

    /**
     * HIGH-VALUES in a field of {@code length} characters: X'FF' in every position, as {@code MOVE HIGH-VALUES TO
     * SEC-USR-ID} leaves it ({@code legacy/app/cbl/COUSR00C.cbl:263}), decoded as {@link #HIGH_VALUE}.
     */
    public static String highValues(int length) {
        return String.valueOf(HIGH_VALUE).repeat(length);
    }

    /** {@code field = HIGH-VALUES}: every character X'FF' ({@link #HIGH_VALUE}); false for a field of length 0. */
    public static boolean isHighValues(String field) {
        return !field.isEmpty() && field.chars().allMatch(c -> c == HIGH_VALUE);
    }

    /** {@code field = SPACES}: every character a space (a field of length 0 too, as a figurative constant compares). */
    public static boolean isSpaces(String field) {
        return field.chars().allMatch(c -> c == ' ');
    }

    /** {@code field = LOW-VALUES}: every character X'00'. */
    public static boolean isLowValues(String field) {
        return field.chars().allMatch(c -> c == 0);
    }

    /**
     * {@code field = SPACES OR LOW-VALUES}, the condition the online programs test on an input field
     * ({@code IF USRIDINI OF COUSR2AI = SPACES OR LOW-VALUES}, {@code legacy/app/cbl/COUSR02C.cbl:146}): either every
     * character a space ({@link #isSpaces}) or every character X'00' ({@link #isLowValues}), each figurative constant
     * compared with the whole field. A field that mixes spaces and X'00' is equal to neither, so false; a field of
     * length 0 is true, as {@link #isSpaces} has it.
     */
    public static boolean isSpacesOrLowValues(String field) {
        return isSpaces(field) || isLowValues(field);
    }

    public static byte[] encode(String value, FieldType target, CodePage codePage) {
        if (value.length() != target.picture().length()) {
            throw new IllegalArgumentException("length " + value.length() + " for a field of " + target.picture().length() + ": use move first");
        }
        return codePage.encode(value);
    }

    public static String decode(byte[] bytes, CodePage codePage) {
        return codePage.decode(bytes);
    }
}
