package org.carddemo.sharedcore.program;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** A program is found by the file that registers it, one file per program (decision M72). */
class ProgramsTest {

    /** Registered by src/test/resources/META-INF/carddemo/programs/ZZBATCH1. */
    public static final class Zzbatch1 implements BatchProgram {
        @Override
        public String name() {
            return "ZZBATCH1";
        }

        @Override
        public int run(JobStep step) {
            return 4;
        }
    }

    /** Registered under another name, ZZWRONG1: the registration is refused. */
    public static final class Misnamed implements BatchProgram {
        @Override
        public String name() {
            return "ZZOTHER1";
        }

        @Override
        public int run(JobStep step) {
            return 0;
        }
    }

    @Test
    void a_program_is_found_by_its_own_registration_file_whatever_the_case() {
        assertThat(Programs.batch("zzbatch1")).get().isInstanceOf(Zzbatch1.class);
        assertThat(Programs.batch("ZZBATCH1").orElseThrow().run(null)).isEqualTo(4);
    }

    @Test
    void it_is_found_only_as_what_it_is() {
        assertThat(Programs.online("ZZBATCH1")).isEmpty();
    }

    @Test
    void a_name_nothing_registers_has_no_implementation() {
        assertThat(Programs.batch("ZZNONE01")).isEmpty();
        assertThat(Programs.online("ZZNONE01")).isEmpty();
    }

    @Test
    void a_file_that_registers_a_class_of_another_name_is_refused() {
        assertThatThrownBy(() -> Programs.batch("ZZWRONG1")).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ZZOTHER1").hasMessageContaining("ZZWRONG1");
    }
}
