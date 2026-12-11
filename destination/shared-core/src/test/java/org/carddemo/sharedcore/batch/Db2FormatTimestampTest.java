package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.carddemo.sharedcore.program.JobStep;
import org.junit.jupiter.api.Test;

/**
 * Z-GET-DB2-FORMAT-TIMESTAMP ({@code legacy/app/cbl/CBACT04C.cbl:613-626}, the same in {@code CBTRN02C.cbl:692-705}).
 * Expected values are built from the layouts by hand: COBOL-TS ({@code CBACT04C.cbl:141-149}) is FUNCTION CURRENT-DATE,
 * YYYYMMDDHHMMSShh then the offset; DB2-FORMAT-TS ({@code :150-165}) is DB2-YYYY '-' DB2-MM '-' DB2-DD '-' DB2-HH '.'
 * DB2-MIN '.' DB2-SS '.' DB2-MIL (9(002), from COB-MIL) DB2-REST ('0000', {@code :622}), 26 characters.
 */
class Db2FormatTimestampTest {

    private static String at(LocalDateTime t) {
        JobStep s = new TestSteps().step();
        JobStep step = new JobStep(s.program(), s.parm(), Clock.fixed(t.toInstant(ZoneOffset.UTC), ZoneOffset.UTC), s.sysin(),
                s.datasets(), s.log(), s.platform(), s.database(), s.responses());
        return BatchParagraphs.db2FormatTimestamp(step);
    }

    /** Every field a different value, so that a field moved to the wrong place shows. */
    @Test
    void every_field_goes_to_its_own_place() {
        assertThat(at(LocalDateTime.of(2023, 11, 28, 13, 45, 59, 870_000_000))).isEqualTo("2023-11-28-13.45.59.870000");
    }

    @Test
    void midnight_is_all_zeros_after_the_date() {
        assertThat(at(LocalDateTime.of(2024, 1, 1, 0, 0, 0, 0))).isEqualTo("2024-01-01-00.00.00.000000");
    }

    @Test
    void the_last_hundredth_of_a_year() {
        assertThat(at(LocalDateTime.of(2022, 12, 31, 23, 59, 59, 990_000_000))).isEqualTo("2022-12-31-23.59.59.990000");
    }

    /** CURRENT-DATE gives hundredths, not a rounded value: .999 is 99 and the second stays 56. */
    @Test
    void the_hundredths_are_truncated_not_rounded() {
        assertThat(at(LocalDateTime.of(2022, 6, 10, 12, 34, 56, 999_000_000))).isEqualTo("2022-06-10-12.34.56.990000");
        assertThat(at(LocalDateTime.of(2022, 6, 10, 12, 34, 56, 5_000_000))).isEqualTo("2022-06-10-12.34.56.000000");
    }

    /** DB2-FORMAT-TS PIC X(26), {@code CBACT04C.cbl:150}. */
    @Test
    void the_timestamp_has_26_characters() {
        assertThat(at(LocalDateTime.of(2023, 11, 28, 13, 45, 59, 870_000_000))).hasSize(26);
    }
}
