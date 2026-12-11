package org.carddemo.sharedcore.codec;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * HIGH-VALUES is X'FF' in every byte of the field ({@code MOVE HIGH-VALUES TO TRAN-ID},
 * {@code legacy/app/cbl/COTRN02C.cbl:444}): as the translations hold it, it encodes back to X'FF' in the code page of
 * the data, and only a field made entirely of it is HIGH-VALUES.
 */
class HighValuesTest {

    @Test
    void high_values_are_x_ff_in_every_byte_of_the_field() {
        assertThat(CodePage.CP037.encode(Text.highValues(16))).containsOnly((byte) 0xFF).hasSize(16);
        assertThat(Text.isHighValues(Text.highValues(8))).isTrue();
        assertThat(Text.isHighValues(Text.highValues(7) + " ")).isFalse();
        assertThat(Text.isHighValues(Text.lowValues(8))).isFalse();
        assertThat(Text.isHighValues("")).isFalse();
    }
}
