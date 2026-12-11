You are asked to contest four design decisions of a COBOL-to-Java migration before they are fixed for every
agent that will translate a program. You are read-only: do not modify any file. Read the files named; argue
from them, cite `path:line`. Be brief and concrete: for each decision say agree, or what is wrong and what
you would do instead, with the evidence.

Context: `legacy/` is AWS CardDemo (COBOL, CICS, VSAM, JCL; also IMS, DB2, MQ). Programs that could not be
run off the mainframe get declarative test scenarios written from the source by a model, in the format at the
top of `.claude/skills/parity-tests-2-java/scripts/scenarios.py` (read it: `given`, `when`, `then`). Their
starting state (`given`) may now use, besides `commarea`, `data`, `clock`, the keys `after`, `screen`,
`state`, `responses` and `platform`, as that format describes. The scenarios are in
`tests/scenarios/<PROGRAM>/scenarios.json`. The test harness that runs them is
`destination/parity-tests/src/test/java/org/carddemo/paritytests/ScenarioHarness.java` (today it refuses any
`given` key but `commarea`, `data`, `clock`: decision P9 of `decision-log.md`). The contracts every
translated program implements are in `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`
(read every file there; decisions P1-P3 of `decision-log.md`, which an earlier council of yours advised on:
`tests/council/codex-answer.md`). The keyed-file semantics the translations will use are in
`destination/shared-core/src/main/java/org/carddemo/sharedcore/file/` (interfaces only: the PostgreSQL
implementation is written with the first context that needs it).

The four decisions, proposed:

Q1. `responses` (a command answers what the scenario forces, whatever the data: a READ answering NOTFND, an
    OPEN status 35, an SQLCODE -803, a DL/I status GE, a feedback code of a called routine).
    Options: (a) a hook in both contracts: a new interface `Responses` with
    `Optional<Forced> at(String command, String resource)`, `Forced(String response, Map<String,String> detail)`,
    added as a component of `Task` and of `JobStep`. A translated program announces every command whose
    answer it tests (file, queue, program and SQL commands, DL/I calls, CALLs of routines it does not contain)
    with the verb as in the source and the resource as the source names it, before the command takes effect;
    a response returned replaces the command's answer. Outside tests it is a hook that answers nothing; a
    file adapter of the shared core may announce on the program's behalf. The harness builds it from
    `given.responses` (matching command and resource without regard to case and trailing blanks, counting
    occurrences per command and resource) and fails the scenario if a stated response was never asked for
    ("the program never issued READ USRSEC (occurrence 1)"), so a translation that ignores the hook cannot pass.
    (b) inject at the data layer (a DataSource that raises SQL errors): covers SQL only, not CICS
    conditions, MQ, CALL results or file statuses. (c) leave such scenarios not runnable.
    Proposed: (a).

Q2. `after` (a scenario starts from the state another scenario leaves).
    Options: (a) the harness runs the named scenario first (recursively), with the same program, and does not
    empty the database between them (a batch chain keeps the same work files); the commarea the predecessor's
    reply passes is the commarea received, overlaid by the fields of `given.commarea` when it is an object;
    `given.data` rows are added on top. The terminal holds the predecessor's last map sent, when `when.map` is
    that map: its input fields (those that are input fields in the map inventory `data/screens.json`) as the
    program set them, a field left at LOW-VALUES not carried; `given.screen` overlays them, then
    `when.fields`. If the predecessor cannot be set up, neither can this scenario. (b) carry the data and the
    commarea, not the screen. (c) leave chained scenarios not runnable.
    Proposed: (a). Known limit: the harness cannot know which fields have their modified data tag on (FSET is
    set in the BMS maps and at run time, e.g. `legacy/app/cbl/COACTUPC.cbl:2996`, `:3502`), so it treats every
    input field the terminal holds as received.

Q3. `screen` (what the terminal holds before the key, for fields the user does not retype).
    Options: (a) no contract change: the fields of `given.screen` go into `Task.KeyPressed.fields`, overlaid by
    `when.fields` (the contract already says "the fields the user typed or left"); a `given.screen.map`
    different from `when.map` makes the scenario not runnable. (b) a separate component of `KeyPressed` for
    fields left on the screen, distinct from those typed.
    Proposed: (a): the receiving program cannot tell a typed field from one sent back with its tag on, so a
    distinction would carry nothing a translation could use.

Q4. `state` (working storage a called program keeps from an earlier call). The rewritten scenarios of
    CBSTM03B (`tests/scenarios/CBSTM03B/scenarios.json`, source `legacy/app/cbl/CBSTM03B.CBL`) express an open
    file as an `after` chain of calls (open, then read) and put only the four file statuses in `state`.
    Options: (a) `Task` gains `Map<String,String> state` in and `Reply` gives the state to keep out, by field
    name; the caller passes it back on the next call, so the rule "the program keeps nothing between tasks"
    holds; an open file must then be described as a value and reopened and repositioned on every call.
    (b) a called program keeps its working storage and open files in its instance: its caller keeps one
    instance for its run, as the COBOL run unit keeps the subprogram loaded; a test calls the same instance
    for a chain (`after`); `Task.state`, empty outside tests, sets named fields of that storage before the
    call (`given.state`); nothing comes out. (c) scenarios with `state` not runnable, as P1 decided for CBSTM03B
    ("its tests go through its caller").
    Proposed: (b), already written in `Task.java` and `OnlineProgram.java`.

Also say, from the scenarios on disk, whether any of the four would make a correct translation fail, or let a
wrong one pass, and name one scenario that shows it.
