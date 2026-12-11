package org.carddemo.online;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.Reply;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * The HTTP API of the region, as {@code destination/online/api.yaml} writes it. The wire carries what a terminal and
 * an operator see, never the program contract's database, forced responses, working storage or commarea (P2).
 */
@RestController
@RequestMapping("/api")
class RegionController {

    private final Terminals terminals;
    private final Region region;
    private final Csd csd;
    private final FileStates files;

    RegionController(Terminals terminals, Region region, Csd csd, FileStates files) {
        this.terminals = terminals;
        this.region = region;
        this.csd = csd;
        this.files = files;
    }

    record Terminal(String terminalId) {
    }

    record KeyInput(Aid aid, String transactionId, String map, Map<String, String> fields) {
    }

    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    record Transfer(String kind, Optional<String> program, Optional<String> transactionId) {
    }

    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    record ProgramRun(String program, boolean installed, Optional<Transfer> transfer) {
    }

    record MapSend(String type, String mapset, String map, Map<String, String> fields, String cursor, List<String> options) {
    }

    record TextSend(String type, String text, List<String> options) {
    }

    @JsonInclude(JsonInclude.Include.NON_ABSENT)
    record End(String kind, Optional<String> nextTransactionId, Optional<String> abendCode, Optional<String> message) {
    }

    record TaskResult(String terminalId, String transactionId, List<ProgramRun> programs, List<Object> sends, End end) {
    }

    record TransactionDefinition(String transactionId, String program, boolean installed, String source) {
    }

    record OperatorCommand(String command) {
    }

    @PostMapping("/terminals")
    @ResponseStatus(HttpStatus.CREATED)
    Terminal open() {
        return new Terminal(terminals.open());
    }

    @DeleteMapping("/terminals/{terminalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void close(@PathVariable String terminalId) {
        terminals.close(terminalId);
    }

    @PostMapping("/terminals/{terminalId}/keys")
    TaskResult press(@PathVariable String terminalId, @RequestBody KeyInput key) {
        if (key.aid() == null) {
            throw new IllegalArgumentException("aid is required");
        }
        Map<String, String> fields = key.fields() == null ? Map.of() : key.fields();
        if (fields.entrySet().stream().anyMatch(f -> f.getKey() == null || f.getValue() == null)) {
            throw new IllegalArgumentException("a field of the map has no name or no value");
        }
        Region.Outcome o = terminals.press(terminalId, key.aid(), Optional.ofNullable(key.transactionId()),
                Optional.ofNullable(key.map()), fields);
        List<Object> sends = new ArrayList<>();
        for (Reply.Send s : o.sends()) {
            sends.add(switch (s) {
                case Reply.Screen m -> new MapSend("map", m.mapset(), m.map(), m.fields(), m.cursor().orElse(null), sorted(m.options()));
                case Reply.Text t -> new TextSend("text", t.text(), sorted(t.options()));
            });
        }
        Region.End e = o.end();
        return new TaskResult(terminalId, o.transactionId(),
                o.programs().stream().map(p -> new ProgramRun(p.program(), p.installed(), p.transfer().map(RegionController::transfer))).toList(),
                sends, new End(e.kind().name(), e.nextTransactionId(), e.abendCode(), e.message()));
    }

    @GetMapping("/region/transactions")
    List<TransactionDefinition> transactions() {
        return csd.transactions().stream()
                .map(t -> new TransactionDefinition(t.transactionId(), t.program(), region.installed(t.program()), t.source())).toList();
    }

    @GetMapping("/operator/files")
    List<FileStates.State> files() {
        return files.states();
    }

    @PostMapping("/operator/commands")
    FileStates.State command(@RequestBody OperatorCommand command) {
        return files.command(command.command());
    }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail notFound(NoSuchElementException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    private static Transfer transfer(Reply.Transfer t) {
        return new Transfer(t.kind().name(), t.program(), t.transactionId());
    }

    /** The options of a SEND in the order of the contract ({@link Reply.Screen}), any other after them as given. */
    private static final List<String> OPTION_ORDER = List.of("ERASE", "ERASEAUP", "ALARM", "FREEKB", "DATAONLY", "MAPONLY", "CURSOR");

    private static List<String> sorted(java.util.Set<String> options) {
        List<String> out = new ArrayList<>(OPTION_ORDER.stream().filter(options::contains).toList());
        options.stream().filter(o -> !OPTION_ORDER.contains(o)).forEach(out::add);
        return out;
    }
}
