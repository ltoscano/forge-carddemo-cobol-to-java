package org.carddemo.paritytests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;
import org.carddemo.sharedcore.program.Programs;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The parity tests of the programs that could not be run: one test per scenario of {@code tests/scenarios/}, read at
 * run time, each named with the label {@code not verified by execution}. A program without an implementation fails
 * with "{@code <PROGRAM> is not translated yet}"; a scenario that asks for a condition the harness cannot create fails
 * with that reason (decision P9). The expected values are the other model's; nothing here is written by this step.
 * Run with {@code mvn -B -ntp verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test='ScenariosParity'}.
 */
class ScenariosParity {

    static List<Scenario> scenarios() {
        return Scenario.all();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void the_translation_does_what_the_scenario_states(Scenario s) {
        Object program = s.batch() ? Programs.batch(s.program()).orElse(null) : Programs.online(s.program()).orElse(null);
        if (program == null) {
            fail(Programs.notTranslated(s.program()));
        }
        List<String> cannot = ScenarioHarness.cannotSetUp(s);
        if (!cannot.isEmpty()) {
            fail("the harness cannot set up this scenario (decision P9): " + String.join("; ", cannot));
        }
        assertThat(ScenarioHarness.check(s, program)).as("differences from the scenario " + s + ", " + Scenario.LABEL).isEmpty();
    }
}
