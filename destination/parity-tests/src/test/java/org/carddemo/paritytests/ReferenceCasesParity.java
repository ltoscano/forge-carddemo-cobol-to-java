package org.carddemo.paritytests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.Programs;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The parity tests of the programs that were run: one test per recorded case of {@code references/cases/}, read at
 * run time. A program without an implementation fails with "{@code <PROGRAM> is not translated yet}" (never a skip).
 * The expected values are the recordings; nothing here is written by a model. Run with
 * {@code mvn -B -ntp verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test='ReferenceCasesParity'}.
 */
class ReferenceCasesParity {

    static List<ReferenceCase> cases() {
        return ReferenceCase.all();
    }

    @ParameterizedTest(name = "{0} (recording)")
    @MethodSource("cases")
    void the_translation_does_what_the_recording_shows(ReferenceCase c) {
        BatchProgram program = Programs.batch(c.program()).orElse(null);
        if (program == null) {
            fail(Programs.notTranslated(c.program()));
        }
        assertThat(ReferenceHarness.check(c, program)).as("differences from the recording of " + c.name()).isEmpty();
    }
}
