package org.carddemo.sharedcore.codec;

/**
 * What {@code DISPLAY} writes for an unsigned numeric item of USAGE DISPLAY, {@code PIC 9(n)}: its n digits, with
 * leading zeros, no sign and no point ({@code DISPLAY 'ACCOUNT ID : ' XREF-ACCT-ID}, {@code legacy/app/cbl/CBTRN01C.cbl:237},
 * XREF-ACCT-ID {@code PIC 9(11)} of {@code legacy/app/cpy/CVACT03Y.cpy:7}; {@code DISPLAY 'TRANSACTIONS PROCESSED :'
 * WS-TRANSACTION-COUNT}, {@code PIC 9(09)}, {@code legacy/app/cbl/CBTRN02C.cbl:185, 227}). The form is the one the
 * reference runtime wrote for the items {@code 9(02)}, {@code 9(05)} and {@code 9(09)} of the DISPLAY probe
 * ({@code destination/shared-core/src/test/resources/display/output.txt:20-27}: 2 in a 9(02) shows {@code 02}, 123456789
 * in a 9(09) shows {@code 123456789}).
 *
 * <p>Why here, in {@code codec}, and not in {@link org.carddemo.sharedcore.online.Display}, which shows every numeric
 * item of the online programs: a DISPLAY of a batch program writes to its job log, not through the online package, and
 * the characters an unsigned zoned item shows are its own characters, as a record image gives them
 * ({@link org.carddemo.sharedcore.batch.RecordLayout#characters}); like {@link Text} and {@link NumericEdit}, this is
 * a conversion of a value to the characters of a field, which is what this package holds, and both a batch and an
 * online program may depend on it.
 *
 * <p>The value is the one the item holds: a program keeps a {@code PIC 9(n)} item as a non-negative number of at most
 * n digits (a MOVE or an ADD to it has already dropped the sign and the digits that do not fit, {@link Store}). A
 * negative value or one of more than n digits cannot be in the item, so it is a programming error, refused with an
 * {@link IllegalArgumentException}; so is n outside 1 to 18, the digits a {@code long} holds.
 */
public final class NumericDisplay {

    private static final int MAX_DIGITS = 18;

    private NumericDisplay() {
    }

    /** The characters DISPLAY writes for an unsigned {@code PIC 9(digits)} USAGE DISPLAY item holding {@code value}. */
    public static String unsigned(long value, int digits) {
        if (digits < 1 || digits > MAX_DIGITS) {
            throw new IllegalArgumentException("PIC 9(" + digits + "): from 1 to " + MAX_DIGITS + " digits");
        }
        if (value < 0) {
            throw new IllegalArgumentException("PIC 9(" + digits + ") cannot hold " + value + ": an unsigned item has no sign");
        }
        String shown = Long.toString(value);
        if (shown.length() > digits) {
            throw new IllegalArgumentException("PIC 9(" + digits + ") cannot hold " + value + ": more than " + digits + " digits");
        }
        return "0".repeat(digits - shown.length()) + shown;
    }
}
