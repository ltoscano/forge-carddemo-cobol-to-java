package org.carddemo.sharedcore.codec;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * The intrinsic functions of COBOL that the programs apply to character data and to the clock, with the semantics of
 * the legacy rather than of Java.
 *
 * <ul>
 *   <li>{@code FUNCTION UPPER-CASE} on single-byte character data ({@code legacy/app/cbl/COSGN00C.cbl:132-135},
 *       {@code COCRDUPC.cbl:680-681}): the lowercase letters a to z become A to Z and nothing else changes, the length
 *       never changes. {@link String#toUpperCase} is not that: it also changes letters outside a-z and can change the
 *       length ("ß" becomes "SS").</li>
 *   <li>{@code FUNCTION CURRENT-DATE}: 21 characters, {@code YYYYMMDDhhmmsshh} then the offset from UTC as
 *       {@code +hhmm} or {@code -hhmm} (COBOL 2002, 15.12; Enterprise COBOL Language Reference, CURRENT-DATE). The
 *       programs move it to {@code WS-CURDATE-DATA} of {@code legacy/app/cpy/CSDAT01Y.cpy:18-29}, which keeps the
 *       first 16.</li>
 *   <li>{@code FUNCTION TRIM}, {@code FUNCTION LENGTH}, {@code FUNCTION NUMVAL}, {@code FUNCTION NUMVAL-C} (issue #85),
 *       {@code FUNCTION TEST-NUMVAL}, {@code FUNCTION INTEGER-OF-DATE}, {@code FUNCTION DATE-OF-INTEGER} (issue #141):
 *       see each method. Their expected values come from executing COBOL: the program
 *       {@code src/test/resources/functions/FUNCS.cbl}, run in the reference image with the options of the reference
 *       runs, and its output {@code functions/output.txt}, read by {@code FunctionsReferenceTest}.</li>
 * </ul>
 */
public final class Functions {

    private Functions() {
    }

    /** FUNCTION UPPER-CASE: a-z to A-Z, every other character unchanged. */
    public static String upperCase(String value) {
        char[] c = value.toCharArray();
        for (int i = 0; i < c.length; i++) {
            if (c[i] >= 'a' && c[i] <= 'z') {
                c[i] = (char) (c[i] - 'a' + 'A');
            }
        }
        return new String(c);
    }

    /** FUNCTION CURRENT-DATE at the instant of {@code clock}, in its zone: {@code YYYYMMDDhhmmsshh+hhmm}. */
    public static String currentDate(Clock clock) {
        ZonedDateTime t = ZonedDateTime.now(clock);
        int offsetMinutes = t.getOffset().getTotalSeconds() / 60;
        int abs = Math.abs(offsetMinutes);
        return pad(t.getYear(), 4) + pad(t.getMonthValue(), 2) + pad(t.getDayOfMonth(), 2)
                + pad(t.getHour(), 2) + pad(t.getMinute(), 2) + pad(t.getSecond(), 2) + pad(t.getNano() / 10_000_000, 2)
                + (offsetMinutes < 0 ? "-" : "+") + pad(abs / 60, 2) + pad(abs % 60, 2);
    }

    /**
     * FUNCTION TRIM(argument), without LEADING or TRAILING: the argument without its leading and trailing spaces. Only
     * the space is removed (LOW-VALUES stay); an argument of spaces only gives a value of length 0, so that
     * {@code FUNCTION LENGTH(FUNCTION TRIM(x)) = 0} holds for a blank x, as the programs test it
     * ({@code legacy/app/cbl/COACTUPC.cbl:1833-1834}, {@code COCRDUPC.cbl:828}, {@code COTRTUPC.cbl:858-859}). The
     * argument is the field as the program passes it: whole ({@code COTRTUPC.cbl:671}) or reference-modified
     * ({@code WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)}, {@code COACTUPC.cbl:1834}), the caller cuts it.
     * TRIM LEADING and TRIM TRAILING are not here: no program of the legacy uses them.
     */
    public static String trim(String argument) {
        int from = 0;
        int to = argument.length();
        while (from < to && argument.charAt(from) == ' ') {
            from++;
        }
        while (to > from && argument.charAt(to - 1) == ' ') {
            to--;
        }
        return argument.substring(from, to);
    }

    /**
     * FUNCTION LENGTH(argument) of an alphanumeric argument: its number of characters; of a field, the length of its
     * picture ({@code FUNCTION LENGTH(WS-INFO-MSG)}, {@code COTRTLIC.cbl:1567}), of FUNCTION TRIM, the length of what
     * TRIM left ({@link #trim}). Pass the field as the translation holds it, at its full length.
     */
    public static int length(String argument) {
        return argument.length();
    }

    /**
     * FUNCTION NUMVAL(argument): the numeric value of a number written as text, as the reference runtime (GnuCOBOL 3.2)
     * computes it. For an argument in the form the standard allows (spaces, a sign {@code +} or {@code -} before or
     * after the digits, or {@code CR} / {@code DB} after them, digits with at most one decimal point) that is its value:
     * {@code "  -12.50 "} is -12.5, {@code "12.5 CR"} is -12.5, spaces only is 0. For any other argument the standard
     * and z/OS leave the result undefined; the reference runtime reads it so, and so does this method:
     * <ul>
     *   <li>characters are read from the left; {@code CR} or {@code DB} (in either case) makes the value negative and
     *       ends the reading;</li>
     *   <li>every {@code -} makes the value negative; the first {@code .} starts the decimals, a later one is
     *       ignored;</li>
     *   <li>the digits are the digits of the value, wherever they are; every other character (spaces, {@code +},
     *       commas, letters, LOW-VALUES, {@code $}) is ignored: {@code "12a"} is 12, {@code "1 2"} is 12,
     *       {@code "abc"} is 0, {@code "1.2.3"} is 1.23.</li>
     * </ul>
     * The scale of the result is the number of decimals read; a COMPUTE into a field stores it with the picture of the
     * field. Used by COACTUPC ({@code :2156}), COTRTUPC ({@code :836}, {@code :954}), COPAUA0C ({@code :377}), COTRN02C
     * ({@code :204}, {@code :218}).
     */
    public static BigDecimal numval(String argument) {
        return numericValue(argument);
    }

    /**
     * FUNCTION NUMVAL-C(argument), with the default currency sign {@code $} and comma as the group separator: on the
     * reference runtime the same reading as {@link #numval} (the currency sign and the commas are among the characters
     * it ignores): {@code "$1,234.56"} is 1234.56, {@code "-$12.00"} and {@code "12.00 DB"} are -12. Used by COACTUPC
     * ({@code :1080-1136}, after TEST-NUMVAL-C), COTRN02C ({@code :383}, {@code :456}), CORPT00C ({@code :305-326}).
     */
    public static BigDecimal numvalC(String argument) {
        return numericValue(argument);
    }

    /**
     * FUNCTION TEST-NUMVAL(argument): 0 when the argument is a valid argument of {@link #numval}, otherwise the position
     * (from 1) of the first character in error, or the length of the argument plus one when the argument ends before it
     * is complete (spaces only, a sign or a decimal point without a digit, a {@code C} without its {@code R}). The valid
     * forms are those of the Enterprise COBOL Language Reference, NUMVAL: spaces, then a sign {@code +} or {@code -}
     * and spaces, then the digits with at most one decimal point ({@code 1.}, {@code .5} and {@code 1.5}), then spaces;
     * or, with no leading sign, the digits, spaces, then {@code +}, {@code -}, {@code CR} or {@code DB} and spaces. A space
     * inside the number is an error at the first character after the spaces ({@code "0 1"} is 3, the example of the
     * Language Reference, TEST-NUMVAL). Every answer here was produced by executing COBOL ({@code
     * src/test/resources/functions/}, function {@code TESTNUMV}): {@code CR} and {@code DB} only in capitals
     * ({@code "1cr"} is 2), LOW-VALUES an error at 1, {@code ". "} 2. Where the Language Reference documents an answer
     * ({@code "0 1"}, spaces only, {@code " +."}, a zero length) the reference runtime gives the same; z/OS is not
     * executed. Not here: the limit on the number of digits (18 under ARITH(COMPAT): the position of the 19th digit),
     * which no argument of the programs reaches (they pass 2 characters).
     * Users: {@code legacy/app/app-transaction-type-db2/cbl/COTRTUPC.cbl:934-935}, on
     * {@code WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)} (the caller cuts it), and {@code legacy/app/cpy/CSUTLDPY.cpy:126, 170}
     * ({@code EDIT-MONTH}, {@code EDIT-DAY}), copied by COACTUPC ({@code COACTUPC.cbl:4232}). Both only test it for 0.
     */
    public static int testNumval(String argument) {
        final int lead = 0;        // leading spaces, nothing else yet
        final int leadSign = 1;    // after a leading sign and its spaces
        final int point = 2;       // a decimal point with no digit yet
        final int number = 3;      // in the digits (integer or decimals)
        final int after = 4;       // spaces after the digits
        final int end = 5;         // after a trailing sign, CR or DB, only spaces may follow
        int state = lead;
        boolean signed = false;
        boolean decimals = false;
        int n = argument.length();
        for (int i = 0; i < n; i++) {
            char c = argument.charAt(i);
            boolean digit = c >= '0' && c <= '9';
            switch (state) {
                case lead, leadSign -> {
                    if (c == ' ') {
                        continue;
                    } else if (state == lead && (c == '+' || c == '-')) {
                        signed = true;
                        state = leadSign;
                    } else if (digit) {
                        state = number;
                    } else if (c == '.') {
                        decimals = true;
                        state = point;
                    } else {
                        return i + 1;
                    }
                }
                case point -> {
                    if (!digit) {
                        return i + 1;
                    }
                    state = number;
                }
                case number, after -> {
                    if (c == ' ') {
                        state = after;
                    } else if (state == number && digit) {
                        continue;
                    } else if (state == number && c == '.' && !decimals) {
                        decimals = true;
                    } else if (!signed && (c == '+' || c == '-')) {
                        state = end;
                    } else if (!signed && (c == 'C' || c == 'D')) {
                        if (i + 1 == n) {
                            return n + 1;
                        }
                        if (argument.charAt(i + 1) != (c == 'C' ? 'R' : 'B')) {
                            return i + 2;
                        }
                        i++;
                        state = end;
                    } else {
                        return i + 1;
                    }
                }
                default -> {
                    if (c != ' ') {
                        return i + 1;
                    }
                }
            }
        }
        return state == number || state == after || state == end ? 0 : n + 1;
    }

    /** The day before 1 January 1601, from which INTEGER-OF-DATE counts (INTDATE(ANSI), the default of the compiler). */
    private static final LocalDate DAY_ZERO = LocalDate.of(1600, 12, 31);

    /** The largest integer date, 31 December 9999. */
    private static final int LAST_DAY = 3_067_671;

    /**
     * FUNCTION INTEGER-OF-DATE(yyyymmdd): the number of days from 31 December 1600 to the date, in the Gregorian
     * calendar, 1 January 1601 being 1 and 31 December 9999 being 3,067,671 (Enterprise COBOL Language Reference,
     * INTEGER-OF-DATE, under INTDATE(ANSI), the default; INTDATE(LILIAN) would count from 15 October 1582, and nothing in
     * the legacy sets it). An argument that is not a date of 16010101-99991231 is refused with an
     * {@link IllegalArgumentException}: the reference runtime answers 0 and goes on (exception EC-ARGUMENT-FUNCTION),
     * z/OS ends the run unit with IGZ0160S for an argument below 16010101 or above 99991231 (z/OS Language Environment
     * messages, IGZ0160S; not executed here); for a month or a day that does not exist in a year of the range no runtime
     * message was found, and the same refusal is chosen, the Language Reference requiring a valid date. No program
     * reaches it: CORPT00C passes the first day of a month built from the clock, COACTUPC a date of birth that
     * {@code EDIT-DATE-CCYYMMDD} validated (century 19 or 20, {@code CSUTLDPY.cpy:70-84}; CSUTLDTC) and the clock.
     * Users: {@code legacy/app/cbl/CORPT00C.cbl:229-230}, {@code legacy/app/cpy/CSUTLDPY.cpy:345-348}
     * ({@code EDIT-DATE-OF-BIRTH}, performed at {@code COACTUPC.cbl:1540}).
     */
    public static int integerOfDate(int yyyymmdd) {
        if (yyyymmdd < 16010101 || yyyymmdd > 99991231) {
            throw new IllegalArgumentException("IGZ0160S Argument-1 for function INTEGER-OF-DATE was less than 16010101 or greater than 99991231: "
                    + yyyymmdd);
        }
        LocalDate date;
        try {
            date = LocalDate.of(yyyymmdd / 10000, yyyymmdd / 100 % 100, yyyymmdd % 100);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Argument-1 for function INTEGER-OF-DATE is not a valid date: " + yyyymmdd, e);
        }
        return (int) (date.toEpochDay() - DAY_ZERO.toEpochDay());
    }

    /**
     * FUNCTION DATE-OF-INTEGER(days): the date, as the integer {@code yyyymmdd}, that is {@code days} days after
     * 31 December 1600; the inverse of {@link #integerOfDate}, which holds the one definition of the day count.
     * CORPT00C takes the last day of the month with it, {@code DATE-OF-INTEGER(INTEGER-OF-DATE(first of next month) - 1)}
     * ({@code legacy/app/cbl/CORPT00C.cbl:229-230}). An argument outside 1-3,067,671 is refused with an
     * {@link IllegalArgumentException}: the reference runtime answers 0, z/OS ends the run unit with IGZ0159S (z/OS
     * Language Environment messages, IGZ0159S; not executed here); no program reaches it.
     */
    public static int dateOfInteger(int days) {
        if (days < 1 || days > LAST_DAY) {
            throw new IllegalArgumentException("IGZ0159S Argument-1 for function DATE-OF-INTEGER was less than 1 or greater than 3067671: "
                    + days);
        }
        LocalDate date = DAY_ZERO.plusDays(days);
        return date.getYear() * 10000 + date.getMonthValue() * 100 + date.getDayOfMonth();
    }

    private static BigDecimal numericValue(String argument) {
        boolean negative = false;
        boolean decimalSeen = false;
        int scale = 0;
        StringBuilder digits = new StringBuilder("0");
        int n = argument.length();
        for (int i = 0; i < n; i++) {
            char c = argument.charAt(i);
            if (i < n - 1) {
                char u = Character.toUpperCase(c);
                char next = Character.toUpperCase(argument.charAt(i + 1));
                if ((u == 'C' && next == 'R') || (u == 'D' && next == 'B')) {
                    negative = true;
                    break;
                }
            }
            if (c == '-') {
                negative = true;
            } else if (c == '.') {
                decimalSeen = true;
            } else if (c >= '0' && c <= '9') {
                digits.append(c);
                if (decimalSeen) {
                    scale++;
                }
            }
        }
        BigDecimal value = new BigDecimal(new BigInteger(digits.toString()), scale);
        return negative ? value.negate() : value;
    }

    private static String pad(int n, int width) {
        String s = Integer.toString(n);
        return "0".repeat(Math.max(0, width - s.length())) + s;
    }
}
