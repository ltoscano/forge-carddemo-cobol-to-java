package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.junit.jupiter.api.Test;

/**
 * The rule of a LINK (decision PS1R1): a forced answer is not performed and gives the caller its detail; an answer not
 * forced runs the called program inside the caller's task; no program of that name is PGMIDERR.
 */
class CicsLinkTest {

    private final List<String> announced = new ArrayList<>();
    private final List<Task> ran = new ArrayList<>();

    /** COPAUS2C as a stand-in: it records the task it was given and answers WS-FRD-UPDATE-STATUS 'S'. */
    private final OnlineProgram called = new OnlineProgram() {
        @Override
        public String name() {
            return "COPAUS2C";
        }

        @Override
        public Reply handle(Task task) {
            ran.add(task);
            Map<String, String> area = new LinkedHashMap<>(task.commarea().orElseThrow());
            area.put("WS-FRD-UPDATE-STATUS", "S");
            return new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty())), area, List.of(), 0);
        }
    };

    private final Function<String, Optional<OnlineProgram>> programs = n -> n.equals("COPAUS2C") ? Optional.of(called) : Optional.empty();

    private Task caller(Optional<Responses.Forced> forced) {
        Responses hook = (command, resource) -> {
            announced.add(command + " " + resource);
            return command.equals("LINK") ? forced : Optional.empty();
        };
        return new Task("CPVD", Optional.of(Map.of()), new Task.KeyPressed(org.carddemo.sharedcore.program.Aid.PF5, Optional.of("COPAU1A"), Map.of()),
                Clock.fixed(Instant.parse("2022-06-10T10:00:00Z"), ZoneOffset.UTC), null, FileBarrier.ALWAYS_OPEN, null, hook, Map.of());
    }

    private static final Map<String, String> AREA = Map.of("WS-ACCT-ID", "00000000001", "WS-FRD-ACTION", "F");

    @Test
    void a_forced_normal_link_is_not_performed_and_gives_its_detail() {
        Responses.Forced f = new Responses.Forced("NORMAL", Map.of("commarea", "{\"WS-FRD-UPDATE-STATUS\":\"S\"}"));
        Cics.Linked l = Cics.link(caller(Optional.of(f)), "COPAUS2C", AREA, programs);
        assertThat(announced).containsExactly("LINK COPAUS2C");
        assertThat(ran).as("the called program is not run").isEmpty();
        assertThat(l.resp()).isEqualTo(Dfhresp.NORMAL);
        assertThat(l.forced()).contains(f);
        assertThat(l.commarea()).as("no area comes back from a program that did not run").isEmpty();
    }

    @Test
    void a_forced_failure_only_sets_eibresp() {
        Cics.Linked l = Cics.link(caller(Optional.of(new Responses.Forced("PGMIDERR", Map.of()))), "COPAUS2C", AREA, programs);
        assertThat(ran).isEmpty();
        assertThat(l.resp()).isEqualTo(Dfhresp.PGMIDERR);
        assertThat(l.commarea()).isEmpty();
    }

    @Test
    void a_link_not_forced_runs_the_called_program_in_the_task() {
        Task task = caller(Optional.empty());
        Cics.Linked l = Cics.link(task, "COPAUS2C", AREA, programs);
        assertThat(announced).containsExactly("LINK COPAUS2C");
        assertThat(ran).singleElement().satisfies(t -> {
            assertThat(t.stimulus()).isInstanceOf(Task.Called.class);
            assertThat(t.commarea()).contains(AREA);
            assertThat(t.transactionId()).isEqualTo("CPVD");
            assertThat(t.clock()).isSameAs(task.clock());
            assertThat(t.responses()).isSameAs(task.responses());
            assertThat(t.files()).isSameAs(task.files());
        });
        assertThat(l.resp()).isEqualTo(Dfhresp.NORMAL);
        assertThat(l.forced()).isEmpty();
        assertThat(l.commarea()).hasValueSatisfying(c -> assertThat(c).containsEntry("WS-FRD-UPDATE-STATUS", "S").containsEntry("WS-ACCT-ID", "00000000001"));
    }

    @Test
    void no_program_of_that_name_is_pgmiderr() {
        Cics.Linked l = Cics.link(caller(Optional.empty()), "NOSUCHPG", AREA, programs);
        assertThat(l.resp()).isEqualTo(Dfhresp.PGMIDERR);
        assertThat(ran).isEmpty();
    }

    @Test
    void a_called_program_that_sends_is_refused() {
        OnlineProgram sends = new OnlineProgram() {
            @Override
            public String name() {
                return "COPAUS2C";
            }

            @Override
            public Reply handle(Task task) {
                return new Reply(List.of(new Reply.Text("HELLO", java.util.Set.of())), Optional.empty(), Map.of(), List.of(), 0);
            }
        };
        assertThatThrownBy(() -> Cics.link(caller(Optional.empty()), "COPAUS2C", AREA, n -> Optional.of(sends)))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("COPAUS2C, called by LINK");
    }
}
