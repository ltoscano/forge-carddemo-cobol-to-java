package org.carddemo.sharedcore.program;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.StringReader;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** ACCEPT ... FROM SYSIN: one card per call, as a MOVE into the field, then spaces when none is left (CW1). */
class JobStepTest {

    private static JobStep withSysin(String text) {
        return new JobStep("ZZBATCH1", Optional.empty(), Clock.systemUTC(), new BufferedReader(new StringReader(text)),
                Map.of(), line -> { }, null, null, Responses.NONE);
    }

    @Test
    void each_accept_takes_the_next_card_then_spaces_when_none_is_left() {
        JobStep step = withSysin("00003600\n05|99999|99999|N|\n");
        assertThat(step.acceptFromSysin(8)).isEqualTo("00003600");
        assertThat(step.acceptFromSysin(17)).isEqualTo("05|99999|99999|N|");
        assertThat(step.acceptFromSysin(8)).isEqualTo("        ");
        assertThat(step.acceptFromSysin(8)).as("still spaces").isEqualTo("        ");
    }

    @Test
    void a_card_is_cut_or_padded_to_the_field() {
        JobStep step = withSysin("1234567890\n12\n");
        assertThat(step.acceptFromSysin(8)).isEqualTo("12345678");
        assertThat(step.acceptFromSysin(8)).isEqualTo("12      ");
    }

    @Test
    void a_step_with_no_sysin_gives_spaces() {
        assertThat(withSysin("").acceptFromSysin(5)).isEqualTo("     ");
    }
}
