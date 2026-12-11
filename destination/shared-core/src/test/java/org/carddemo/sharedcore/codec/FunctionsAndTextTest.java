package org.carddemo.sharedcore.codec;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** FUNCTION UPPER-CASE, FUNCTION CURRENT-DATE and the figurative constants of {@link Text}, as the online programs use them. */
class FunctionsAndTextTest {

    @Test
    void upper_case_changes_a_to_z_only_and_never_the_length() {
        // COSGN00C.cbl:132-135 upper-cases what the user typed; "ß" stays one character, X'00' and digits stay
        assertThat(Functions.upperCase("user0001")).isEqualTo("USER0001");
        assertThat(Functions.upperCase("aßé\u0000z9 ")).isEqualTo("Aßé\u0000Z9 ");
    }

    @Test
    void current_date_is_21_characters_hundredths_and_offset() {
        // CURRENT-DATE: YYYYMMDDhhmmsshh+hhmm; CSDAT01Y.cpy:18-29 keeps the first 16 in WS-CURDATE-DATA
        Clock utc = Clock.fixed(Instant.parse("2026-11-30T09:05:07.129Z"), ZoneOffset.UTC);
        assertThat(Functions.currentDate(utc)).isEqualTo("2026113009050712+0000");
        Clock west = Clock.fixed(Instant.parse("2026-11-30T09:05:07Z"), ZoneOffset.ofHoursMinutes(-5, -30));
        assertThat(Functions.currentDate(west)).isEqualTo("2026113003350700-0530");
    }

    @Test
    void move_pads_and_truncates_and_figurative_constants_compare() {
        // COSGN00C.cbl:242 MOVE 'Wrong Password. Try again ...' TO WS-MESSAGE (PIC X(80), :38)
        assertThat(Text.move("Wrong Password. Try again ...", 80)).hasSize(80).startsWith("Wrong Password. Try again ...").endsWith(" ");
        assertThat(Text.move("ABCDEFGHIJ", 8)).isEqualTo("ABCDEFGH");
        // COSGN00C.cbl:118-127: USERIDI = SPACES OR LOW-VALUES
        assertThat(Text.isSpaces(Text.spaces(8))).isTrue();
        assertThat(Text.isSpaces(Text.lowValues(8))).isFalse();
        assertThat(Text.isLowValues(Text.lowValues(8))).isTrue();
        assertThat(Text.isLowValues("\u0000\u0000 ")).isFalse();
    }
}
