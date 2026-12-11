package org.carddemo.users.programs;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.junit.jupiter.api.Test;

/** Paths of COUSR01C that touch no data, with expected values read from the source. */
class Cousr01cTest {

    private static Task task(Optional<Map<String, String>> commarea) {
        return new Task("CU01", commarea, new Task.Called(), Clock.systemUTC(), null, FileBarrier.ALWAYS_OPEN, null, Responses.NONE, Map.of());
    }

    /**
     * EIBCALEN = 0 (no commarea at all): MOVE 'COSGN00C' TO CDEMO-TO-PROGRAM, then RETURN-TO-PREV-SCREEN sets
     * CDEMO-FROM-TRANID, CDEMO-FROM-PROGRAM, CDEMO-PGM-CONTEXT and XCTLs ({@code COUSR01C.cbl:78-80}, {@code :165-178}).
     */
    @Test
    void without_a_commarea_it_transfers_to_the_sign_on() {
        Reply r = new Cousr01c().handle(task(Optional.empty()));

        assertThat(r.sends()).isEmpty();
        assertThat(r.transfer()).contains(new Reply.Transfer(Reply.Transfer.Kind.XCTL, Optional.of("COSGN00C"), Optional.empty()));
        assertThat(r.commarea()).containsEntry("CDEMO-TO-PROGRAM", "COSGN00C")
                .containsEntry("CDEMO-FROM-TRANID", "CU01")
                .containsEntry("CDEMO-FROM-PROGRAM", "COUSR01C")
                .containsEntry("CDEMO-PGM-CONTEXT", "0");
    }

    /**
     * A commarea is received (EIBCALEN > 0) and CDEMO-PGM-CONTEXT is not 1: the form is sent and the task returns with
     * CDEMO-PGM-REENTER set ({@code COUSR01C.cbl:81-87}, {@code :107-110}).
     */
    @Test
    void with_a_commarea_on_first_entry_it_sends_the_form() {
        Reply r = new Cousr01c().handle(task(Optional.of(Map.of("CDEMO-PGM-CONTEXT", "0"))));

        assertThat(r.lastScreen()).hasValueSatisfying(s -> assertThat(s.map()).isEqualTo("COUSR1A"));
        assertThat(r.transfer()).contains(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.of("CU01")));
        assertThat(r.commarea()).containsEntry("CDEMO-PGM-CONTEXT", "1");
    }
}
