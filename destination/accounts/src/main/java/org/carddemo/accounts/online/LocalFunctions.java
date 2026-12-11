package org.carddemo.accounts.online;

/**
 * Two intrinsic functions that one program of the legacy uses and the shared core does not hold: decision NW1-1 (and
 * NW10-1) left them to their one user, COACTUPC. In a class of their own so that a shared unit can move them if a
 * second user appears; listed in the pull request of issue #28 as not specific to the unit.
 *
 * <p>Expected values: {@code LocalFunctionsTest} compares both with what the reference runtime (GnuCOBOL 3.2, image
 * {@code carddemo-cobol-reference:local}, the options of the reference runs) answers for the argument shapes COACTUPC
 * passes ({@code src/test/resources/coactupc-functions/}).
 */
final class LocalFunctions {

    private LocalFunctions() {
    }

    /**
     * FUNCTION LOWER-CASE on single-byte character data: A to Z become a to z, every other character unchanged, the
     * length unchanged (the counterpart of {@code Functions.upperCase} of the shared core). User:
     * {@code legacy/app/cbl/COACTUPC.cbl:4139-4140}, on ACCT-GROUP-ID and ACUP-OLD-GROUP-ID.
     */
    static String lowerCase(String value) {
        char[] c = value.toCharArray();
        for (int i = 0; i < c.length; i++) {
            if (c[i] >= 'A' && c[i] <= 'Z') {
                c[i] = (char) (c[i] - 'A' + 'a');
            }
        }
        return new String(c);
    }

    /**
     * FUNCTION TEST-NUMVAL-C(argument), default currency sign {@code $}: 0 when the argument is a valid argument of
     * NUMVAL-C, otherwise a position (from 1) in the argument where it stops being one, or its length plus one when it
     * ends too early. The valid forms (Enterprise COBOL Language Reference, NUMVAL-C, as the reference runtime reads
     * them): spaces, an optional sign {@code +} or {@code -} and spaces, an optional currency sign and spaces (the sign
     * may also come after it: {@code $-12}), then the digits, with a comma after any digit of the integer part (not two
     * in a row) and at most one decimal point ({@code 1.}, {@code .5}, {@code 1,234.56}, {@code 12,}), then spaces; or,
     * with no leading sign, the same followed by {@code +}, {@code -}, {@code CR} or {@code DB} (capitals) and spaces. COACTUPC
     * tests the answer for 0 only ({@code COACTUPC.cbl:1078, 1092, 1106, 1120, 1134, 2201}), so the position given for
     * an invalid argument is not relied upon.
     */
    static int testNumvalC(String argument) {
        int n = argument.length();
        int i = skipSpaces(argument, 0);
        boolean leadingSign = false;
        if (i < n && (argument.charAt(i) == '+' || argument.charAt(i) == '-')) {
            leadingSign = true;
            i = skipSpaces(argument, i + 1);
        }
        if (i < n && argument.charAt(i) == '$') {
            i = skipSpaces(argument, i + 1);
            if (!leadingSign && i < n && (argument.charAt(i) == '+' || argument.charAt(i) == '-')) {
                leadingSign = true;                       // the sign after the currency sign: accepted by the reference runtime
                i = skipSpaces(argument, i + 1);
            }
        }
        boolean digit = false;
        boolean point = false;
        while (i < n) {
            char c = argument.charAt(i);
            if (c >= '0' && c <= '9') {
                digit = true;
            } else if (c == ',' && digit && !point && argument.charAt(i - 1) != ',') {
                // a group separator after a digit of the integer part
            } else if (c == '.' && !point) {
                point = true;
            } else {
                break;
            }
            i++;
        }
        if (!digit) {
            return i < n ? i + 1 : n + 1;
        }
        i = skipSpaces(argument, i);
        if (i < n && !leadingSign) {
            char c = argument.charAt(i);
            if (c == '+' || c == '-') {
                i++;
            } else if (c == 'C' || c == 'D') {
                if (i + 1 == n) {
                    return n + 1;
                }
                if (argument.charAt(i + 1) != (c == 'C' ? 'R' : 'B')) {
                    return i + 2;
                }
                i += 2;
            } else {
                return i + 1;
            }
            i = skipSpaces(argument, i);
        }
        return i == n ? 0 : i + 1;
    }

    private static int skipSpaces(String s, int from) {
        int i = from;
        while (i < s.length() && s.charAt(i) == ' ') {
            i++;
        }
        return i;
    }
}
