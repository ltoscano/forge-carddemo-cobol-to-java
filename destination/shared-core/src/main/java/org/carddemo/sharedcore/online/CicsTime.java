package org.carddemo.sharedcore.online;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * EXEC CICS ASKTIME ABSTIME and EXEC CICS FORMATTIME, for the four online programs that use them
 * ({@code issues/common.json}: COBIL00C, CODATE01, COPAUA0C, COPAUS2C), with every option they pass:
 * <ul>
 *   <li>CODATE01: MMDDYYYY with DATESEP('-'), TIME with TIMESEP (no value) ({@code
 *       legacy/app/app-vsam-mq/cbl/CODATE01.cbl:343-353});</li>
 *   <li>COBIL00C: YYYYMMDD with DATESEP('-'), TIME with TIMESEP(':') ({@code legacy/app/cbl/COBIL00C.cbl:251-260});</li>
 *   <li>COPAUA0C: YYDDD, TIME and MILLISECONDS, no separator ({@code
 *       legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:857-866}); YYMMDD and TIME, no separator
 *       ({@code COPAUA0C.cbl:986-993}); ASKTIME with NOHANDLE;</li>
 *   <li>COPAUS2C: MMDDYY with DATESEP (no value), ASKTIME and FORMATTIME with NOHANDLE ({@code
 *       legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-100}).</li>
 * </ul>
 * Neither command can fail on the values these programs pass, so neither is announced to {@code Task.responses()} (no
 * scenario forces them). The task clock ({@code Task.clock()}) is the time-of-day clock of the region.
 *
 * <p>What the CICS Application Programming Reference says, and this class does (CICS TS 6.x, "FORMATTIME",
 * {@code https://www.ibm.com/docs/en/cics-ts/6.x?topic=summary-formattime}; not verified by execution, no CICS runs
 * here): ABSTIME is "the number of milliseconds since 00:00 on 1 January 1900", "adjusted ... to apply the local
 * timezone offset", "truncated to the millisecond". DATESEP: "If you omit this option, no separator is supplied. If you
 * omit data-value, a slash (/) is assumed". TIMESEP: "If you omit this option, no separator is assumed and 6 bytes are
 * returned in an 8-character field. If you omit data-value, a colon (:) is used". The date fields are of 10 characters
 * (MMDDYYYY, YYYYMMDD), 8 (MMDDYY, YYMMDD) and 6 (YYDDD); "if no separator is requested, the returned value is
 * left-aligned" in that field (here: padded with blanks, which the reference does not state). TIME is an 8-character
 * field, hh:mm:ss, "the number of seconds is truncated"; MILLISECONDS "the number of milliseconds in the current second
 * ... in the range 0 - 999".
 *
 * <p>A program receives each value into a field of its own length: {@code Text.move(value, length)}. COPAUA0C receives
 * the 8-character YYMMDD and TIME into fields of 6 ({@code COPAUA0C.cbl:51-52}); CICS writes the field length it
 * documents, so the 2 bytes past the field fall on the next field of working storage: the date on WS-CUR-TIME-X6, which
 * TIME then overwrites; the time on WS-CUR-TIME-N6, which 8500-INSERT-AUTH moves before reading
 * ({@code COPAUA0C.cbl:869}) and 9500-LOG-ERROR does not read. Nothing reads those 2 bytes, so the move to 6 characters
 * gives what the programs see.
 */
public final class CicsTime {

    private CicsTime() {
    }

    /** The origin of ABSTIME: 00:00, 1 January 1900. */
    public static final LocalDateTime ABSTIME_EPOCH = LocalDateTime.of(1900, 1, 1, 0, 0);

    /**
     * EXEC CICS ASKTIME ABSTIME(...): the milliseconds since 1 January 1900 in the local time of the clock's zone,
     * truncated to the millisecond (PIC S9(15) COMP-3 in all four programs).
     */
    public static long askTime(Clock clock) {
        LocalDateTime now = LocalDateTime.ofInstant(clock.instant(), clock.getZone());
        return ChronoUnit.MILLIS.between(ABSTIME_EPOCH, now);
    }

    /** EXEC CICS FORMATTIME ABSTIME(absTime), with neither DATESEP nor TIMESEP: add them with the methods of the result. */
    public static FormatTime formatTime(long absTime) {
        return new FormatTime(ABSTIME_EPOCH.plus(absTime, ChronoUnit.MILLIS), null, null);
    }

    /**
     * One FORMATTIME: the time it formats ({@code at}) and its separators ({@code null}: the option omitted, no separator). Each
     * method gives what CICS returns in the data area of that option, at the length the reference gives the area.
     */
    public record FormatTime(LocalDateTime at, Character dateSeparator, Character timeSeparator) {

        /** DATESEP(value). */
        public FormatTime dateSep(char value) {
            return new FormatTime(at, value, timeSeparator);
        }

        /** DATESEP without a value: a slash. */
        public FormatTime dateSep() {
            return dateSep('/');
        }

        /** TIMESEP(value). */
        public FormatTime timeSep(char value) {
            return new FormatTime(at, dateSeparator, value);
        }

        /** TIMESEP without a value: a colon. */
        public FormatTime timeSep() {
            return timeSep(':');
        }

        /** MMDDYYYY: 10 characters, {@code mm/dd/yyyy} with the date separator. */
        public String mmddyyyy() {
            return field(10, two(at.getMonthValue()), two(at.getDayOfMonth()), four(at.getYear()));
        }

        /** YYYYMMDD: 10 characters, {@code yyyy/mm/dd} with the date separator. */
        public String yyyymmdd() {
            return field(10, four(at.getYear()), two(at.getMonthValue()), two(at.getDayOfMonth()));
        }

        /** MMDDYY: 8 characters, {@code mm/dd/yy} with the date separator. */
        public String mmddyy() {
            return field(8, two(at.getMonthValue()), two(at.getDayOfMonth()), two(at.getYear() % 100));
        }

        /** YYMMDD: 8 characters, {@code yy/mm/dd} with the date separator. */
        public String yymmdd() {
            return field(8, two(at.getYear() % 100), two(at.getMonthValue()), two(at.getDayOfMonth()));
        }

        /** YYDDD: 6 characters, {@code yy/ddd} with the date separator (the day of the year in three digits). */
        public String yyddd() {
            return field(6, two(at.getYear() % 100), "%03d".formatted(at.getDayOfYear()));
        }

        /** TIME: 8 characters, {@code hh:mm:ss} on the 24-hour clock with the time separator, seconds truncated. */
        public String time() {
            String sep = timeSeparator == null ? "" : timeSeparator.toString();
            String t = two(at.getHour()) + sep + two(at.getMinute()) + sep + two(at.getSecond());
            return t + " ".repeat(8 - t.length());
        }

        /** MILLISECONDS: the milliseconds of the current second, 0 to 999 (a fullword binary). */
        public int milliseconds() {
            return at.getNano() / 1_000_000;
        }

        private String field(int length, String... parts) {
            String v = String.join(dateSeparator == null ? "" : dateSeparator.toString(), parts);
            return v + " ".repeat(length - v.length());
        }

        private static String two(int n) {
            return "%02d".formatted(n);
        }

        private static String four(int n) {
            return "%04d".formatted(n);
        }
    }
}
