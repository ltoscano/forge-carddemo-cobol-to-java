package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.carddemo.sharedcore.program.Abend;
import org.junit.jupiter.api.Test;

/** 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM; expected values from {@code legacy/app/cbl/CBACT02C.cbl}, lines cited. */
class BatchParagraphsTest {

    private final TestSteps steps = new TestSteps();

    /** CBACT02C.cbl:169-171: MOVE '0000' TO IO-STATUS-04, MOVE IO-STATUS TO IO-STATUS-04(3:2); the recorded case no-cardfile shows NNNN0035. */
    @Test
    void a_numeric_status_is_shown_after_two_zeros() {
        BatchParagraphs.displayIoStatus(steps.step(), "35");

        assertThat(steps.log).containsExactly("FILE STATUS IS: NNNN0035");
    }

    /** CBACT02C.cbl:162-167: IO-STAT1, then TWO-BYTES-BINARY whose right byte is IO-STAT2: '3' is X'F3' in cp037, 243. */
    @Test
    void a_status_starting_with_9_shows_the_binary_value_of_its_second_byte() {
        BatchParagraphs.displayIoStatus(steps.step(), "93");

        assertThat(steps.log).containsExactly("FILE STATUS IS: NNNN9243");
    }

    /** CBACT02C.cbl:162 (IO-STATUS NOT NUMERIC): 'A' is X'C1' in cp037, 193; a space is X'40', 64. */
    @Test
    void a_status_that_is_not_numeric_shows_the_binary_value_of_its_second_byte() {
        BatchParagraphs.displayIoStatus(steps.step(), "1A");
        BatchParagraphs.displayIoStatus(steps.step(), "4");

        assertThat(steps.log).containsExactly("FILE STATUS IS: NNNN1193", "FILE STATUS IS: NNNN4064");
    }

    /** CBACT02C.cbl:154-158: DISPLAY 'ABENDING PROGRAM', then CEE3ABD with ABCODE 999 and TIMING 0. */
    @Test
    void abend_program_displays_then_calls_cee3abd_with_999_and_0() {
        assertThatThrownBy(() -> {
            throw BatchParagraphs.abendProgram(steps.step());
        }).isInstanceOf(Abend.class).hasMessage("abend 999");

        assertThat(steps.log).containsExactly("ABENDING PROGRAM", "abend 999 0");
    }
}
