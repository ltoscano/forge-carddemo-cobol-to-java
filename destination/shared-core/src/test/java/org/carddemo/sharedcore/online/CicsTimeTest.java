package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.carddemo.sharedcore.codec.Text;
import org.junit.jupiter.api.Test;

/**
 * ASKTIME and FORMATTIME with the options the four programs pass. Expected values: the CICS Application Programming
 * Reference, FORMATTIME (CICS TS 6.x, {@code https://www.ibm.com/docs/en/cics-ts/6.x?topic=summary-formattime}): the
 * forms of its examples ({@code 10/21/95}, {@code 11/21/1995}, {@code 95/10/21}, {@code 1995/06/21}, {@code 95/301}),
 * the default separators ({@code /}, {@code :}), the field lengths, ABSTIME counted from 1 January 1900 in local time.
 * <b>Not verified by execution</b>: no CICS runs here.
 */
class CicsTimeTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("1995-10-28T13:04:05.678Z"), ZoneOffset.UTC);

    @Test
    void abstime_is_the_milliseconds_since_1900_in_local_time() {
        // 1900-01-01 to 1995-10-28: 95 years of 365 days, 23 leap days (1904 to 1992; 1900 is not a leap year), 300 days: 34 998 days
        long expected = (34_998L * 86_400 + 13 * 3600 + 4 * 60 + 5) * 1000 + 678;
        assertThat(CicsTime.askTime(CLOCK)).isEqualTo(expected);
        assertThat(CicsTime.askTime(Clock.fixed(Instant.parse("1900-01-01T00:00:00Z"), ZoneOffset.UTC))).isZero();
        // "adjusted ... to apply the local timezone offset": an hour east, an hour later
        assertThat(CicsTime.askTime(CLOCK.withZone(ZoneId.of("+01:00")))).isEqualTo(expected + 3_600_000);
    }

    @Test
    void codate01_mmddyyyy_with_dash_and_time_with_the_default_separator() {
        // CODATE01.cbl:343-353: MMDDYYYY(WS-MMDDYYYY) DATESEP('-') TIME(WS-TIME) TIMESEP
        CicsTime.FormatTime t = CicsTime.formatTime(CicsTime.askTime(CLOCK)).dateSep('-').timeSep();
        assertThat(t.mmddyyyy()).isEqualTo("10-28-1995");
        assertThat(t.time()).isEqualTo("13:04:05");
    }

    @Test
    void cobil00c_yyyymmdd_with_dash_and_time_with_colon() {
        // COBIL00C.cbl:255-260
        CicsTime.FormatTime t = CicsTime.formatTime(CicsTime.askTime(CLOCK)).dateSep('-').timeSep(':');
        assertThat(t.yyyymmdd()).isEqualTo("1995-10-28");
        assertThat(t.time()).isEqualTo("13:04:05");
    }

    @Test
    void copaua0c_without_separators_left_aligned_in_the_documented_field() {
        // COPAUA0C.cbl:861-866: YYDDD, TIME, MILLISECONDS; :990-994: YYMMDD, TIME; no DATESEP, no TIMESEP
        CicsTime.FormatTime t = CicsTime.formatTime(CicsTime.askTime(CLOCK));
        assertThat(t.yyddd()).isEqualTo("95301 ");                 // 28 October 1995 is day 301; 6-character field
        assertThat(t.yymmdd()).isEqualTo("951028  ");              // 8-character field
        assertThat(t.time()).isEqualTo("130405  ");                // "6 bytes are returned in an 8-character field"
        assertThat(t.milliseconds()).isEqualTo(678);
        // received into PIC X(06) fields (COPAUA0C.cbl:51-52)
        assertThat(Text.move(t.yymmdd(), 6)).isEqualTo("951028");
        assertThat(Text.move(t.time(), 6)).isEqualTo("130405");
        assertThat(t.yyddd().substring(0, 5)).isEqualTo("95301");  // WS-CUR-DATE-X6(1:5), :868
    }

    @Test
    void copaus2c_mmddyy_with_datesep_without_a_value_is_a_slash() {
        // COPAUS2C.cbl:95-100: MMDDYY(WS-CUR-DATE) DATESEP NOHANDLE, WS-CUR-DATE PIC X(08)
        assertThat(CicsTime.formatTime(CicsTime.askTime(CLOCK)).dateSep().mmddyy()).isEqualTo("10/28/95");
        assertThat(CicsTime.formatTime(CicsTime.askTime(CLOCK)).dateSep().yyddd()).isEqualTo("95/301");
    }

    @Test
    void seconds_are_truncated_and_midnight_is_hour_zero() {
        Clock c = Clock.fixed(Instant.parse("2026-12-31T00:00:59.999Z"), ZoneOffset.UTC);
        CicsTime.FormatTime t = CicsTime.formatTime(CicsTime.askTime(c)).timeSep();
        assertThat(t.time()).isEqualTo("00:00:59");
        assertThat(t.milliseconds()).isEqualTo(999);
        assertThat(t.yyddd()).isEqualTo("26365 ");
    }
}
