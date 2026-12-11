package org.carddemo.sharedcore.subprogram;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * CEEDAYS, the Language Environment service that converts a date string to a Lilian day number (days since
 * 14 October 1582: 15 October 1582 is day 1), as CSUTLDTC calls it ({@code legacy/app/cbl/CSUTLDTC.cbl:116-120}).
 * It is not part of the legacy sources: it is the platform's. In the whole legacy only CSUTLDTC calls it
 * ({@code grep -rli CEEDAYS legacy} names that one file), so it lives next to its only caller.
 *
 * <p>What is implemented is what the callers of CSUTLDTC pass: a picture string made of {@code YYYY}, {@code MM},
 * {@code DD} and separators ({@code 'YYYY-MM-DD'}, {@code CORPT00C.cbl:72}, {@code COTRN02C.cbl:60}). A picture with
 * any other letter is answered as an invalid picture string (CEE2EM), although Language Environment accepts more
 * (Julian days, month names, eras): a declared limit, not a behaviour of the legacy. The feedback codes and their
 * order of checking follow IBM's description of CEEDAYS (z/OS Language Environment Programming Reference); nothing
 * here could be executed against the real service (decision R4): not verified by execution.
 */
final class Ceedays {

    /** The facility of every Language Environment condition token: 'CEE' in EBCDIC. */
    private static final byte[] CEE = {(byte) 0xC3, (byte) 0xC5, (byte) 0xC5};
    /** Case 1, severity 3, control 1: the byte that follows the message number in a severity-3 token. */
    private static final byte CASE_1_SEVERITY_3 = 0x59;

    static final int CEE2EB_INSUFFICIENT_DATA = 2507;
    static final int CEE2EC_BAD_DATE_VALUE = 2508;
    static final int CEE2EH_UNSUPPORTED_RANGE = 2513;
    static final int CEE2EL_INVALID_MONTH = 2517;
    static final int CEE2EM_BAD_PICTURE_STRING = 2518;
    static final int CEE2EO_NON_NUMERIC_DATA = 2520;

    private static final LocalDate LILIAN_DAY_ZERO = LocalDate.of(1582, 10, 14);
    private static final LocalDate LAST_SUPPORTED = LocalDate.of(9999, 12, 31);

    /**
     * What CEEDAYS returns in its last two parameters.
     *
     * @param lilian        OUTPUT-LILLIAN: the Lilian day, 0 when the date is not converted
     * @param feedbackToken the 8 bytes of FEEDBACK-TOKEN-VALUE: all zeros when the date is converted
     * @param iSInfo        I-S-INFO, the instance-specific information of the condition: 0 here
     */
    record Result(int lilian, byte[] feedbackToken, int iSInfo) {
    }

    private Ceedays() {
    }

    /** CALL "CEEDAYS" USING date, picture, lilian, feedback: the two strings as their Vstring texts. */
    static Result call(String date, String picture) {
        String pic = stripTrailing(picture);
        int yearAt = pic.indexOf("YYYY");
        int monthAt = pic.indexOf("MM");
        int dayAt = pic.indexOf("DD");
        if (yearAt < 0 || monthAt < 0 || dayAt < 0 || !onlySeparatorsBesides(pic, yearAt, monthAt, dayAt)) {
            return condition(CEE2EM_BAD_PICTURE_STRING);
        }
        String text = stripTrailing(date);
        if (text.length() < pic.length()) {
            return condition(CEE2EB_INSUFFICIENT_DATA);
        }
        if (text.length() > pic.length()) {
            return condition(CEE2EO_NON_NUMERIC_DATA);           // the date string does not match the picture
        }
        for (int i = 0; i < pic.length(); i++) {
            boolean digit = inField(i, yearAt, 4) || inField(i, monthAt, 2) || inField(i, dayAt, 2);
            char c = text.charAt(i);
            if (digit ? c < '0' || c > '9' : c != pic.charAt(i)) {
                return condition(CEE2EO_NON_NUMERIC_DATA);
            }
        }
        int year = Integer.parseInt(text.substring(yearAt, yearAt + 4));
        int month = Integer.parseInt(text.substring(monthAt, monthAt + 2));
        int day = Integer.parseInt(text.substring(dayAt, dayAt + 2));
        if (month < 1 || month > 12) {
            return condition(CEE2EL_INVALID_MONTH);
        }
        if (day < 1 || day > YearMonth.of(year, month).lengthOfMonth()) {
            return condition(CEE2EC_BAD_DATE_VALUE);
        }
        LocalDate d = LocalDate.of(year, month, day);
        if (!d.isAfter(LILIAN_DAY_ZERO) || d.isAfter(LAST_SUPPORTED)) {
            return condition(CEE2EH_UNSUPPORTED_RANGE);
        }
        return new Result((int) ChronoUnit.DAYS.between(LILIAN_DAY_ZERO, d), new byte[8], 0);
    }

    /** A severity-3 condition of facility CEE with the message number given; the Lilian day is 0. */
    static Result condition(int msgNo) {
        byte[] token = {0x00, 0x03, (byte) (msgNo >> 8), (byte) msgNo, CASE_1_SEVERITY_3, CEE[0], CEE[1], CEE[2]};
        return new Result(0, token, 0);
    }

    private static boolean inField(int i, int at, int length) {
        return i >= at && i < at + length;
    }

    private static boolean onlySeparatorsBesides(String pic, int yearAt, int monthAt, int dayAt) {
        for (int i = 0; i < pic.length(); i++) {
            if (!inField(i, yearAt, 4) && !inField(i, monthAt, 2) && !inField(i, dayAt, 2)
                    && (Character.isLetterOrDigit(pic.charAt(i)) || pic.charAt(i) == ' ')) {
                return false;
            }
        }
        return pic.indexOf("YYYY", yearAt + 1) < 0 && pic.indexOf("MM", monthAt + 2) < 0 && pic.indexOf("DD", dayAt + 2) < 0;
    }

    private static String stripTrailing(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == ' ') {
            end--;
        }
        return s.substring(0, end);
    }
}
