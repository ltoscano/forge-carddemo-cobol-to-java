# Restate thirteen scenarios of COPAUA0C, COPAUS0C, COPAUS1C and CBPAUP0C under two decided rules

You are in a read-only copy of a repository that migrates AWS CardDemo (COBOL) to Java. Do not modify anything.
You wrote, in earlier sessions, the scenarios of `tests/scenarios/<PROGRAM>/scenarios.json` by reading the legacy
source (`legacy/app/app-authorization-ims-db2-mq/cbl/`). The translation of COPAUA0C stopped on five of them, and a
review (`issues/reviews/prog-COPAUA0C.md`) took two decisions that thirteen scenarios of four programs contradict.
**The decisions are taken: apply them, do not reopen them.** Your task is to restate the expected outcome of those
thirteen scenarios, so that it is what the program does under each rule, statement by statement from the given data.

## Rule A: a forced FW (decision AAR3)

The four programs declare `88 STATUS-OK VALUE '  ', 'FW'` (COPAUA0C.cbl:86, COPAUS0C.cbl:79, COPAUS1C.cbl:80,
CBPAUP0C.cbl:84). In the scenario harness a forced DL/I status other than spaces is **not performed**: the database,
the position and the parentage stay as they were, nothing is read into the I/O area, the hold ends, and the program
receives the forced status. A forced status of spaces is performed on the database and the program receives spaces;
for a get call, `detail.fields` of a forced spaces states the I/O area the program receives. Read the rule in
`destination/authorizations/src/main/java/org/carddemo/authorizations/data/Dbpautp0.java:29-46` ("Forced answers"
(1) to (4)) and, for SCHD and TERM, `PsbScheduler.java` in the same folder (a forced SCHD other than spaces schedules
nothing). This is one convention for all programs; the batch scenarios that force FW already expect nothing
performed (for instance PAUDBLOD `root-insert-fw-returns-sixteen`, DBUNLDGS `root-fw-is-fatal`). Stated limit, not
yours to fix: on IMS a call answered FW completes; under the harness it changes nothing.

Five online scenarios read a forced FW as performed. Restate each one this way:

- where the scenario needs the call to take effect, the forced response becomes spaces (`"  "`);
- the scenario keeps FW on **one** call whose non-performance is visible in what the scenario states, and that the
  program accepts as OK (through STATUS-OK), so that a translation that dropped FW from STATUS-OK would fail it;
- then `then` is derived again from the given data and the source.

The five, with what the decision already fixes:

1. COPAUA0C `existing-summary-wins-and-tc-is-rescheduled`: FW is kept on the ISRT of PAUTDTL1 (8500-INSERT-AUTH,
   COPAUA0C.cbl:913-930); SCHD (occurrence 2), GU PAUTSUM0 and REPL PAUTSUM0 become spaces. Expected: the summary
   update, no detail insert, no error logged.
2. COPAUS0C `caller-entry-with-five-rows-and-lookahead`
3. COPAUS0C `pf8-incoming-no-flag-despite-reposition-success`
4. COPAUS0C `schedule-tc-terminates-and-retries`
5. COPAUS1C `pf8-continues-after-selected-detail-not-found`

For 2-5 you choose which call keeps FW, by the criterion above, and say why in `notes`.

## Rule B: a status the EXEC DLI command interface does not return (decision AAR4)

A program that uses EXEC DLI commands receives in DIBSTAT only the statuses IBM lists (blanks, BA, BC, FH, FW, GA,
GB, GD, GE, GG, GK, II, LB, NI, TG); "All other status codes indicate error conditions and cause your transaction or
batch program to abnormally terminate". The sentences, with their sources, are in
`destination/authorizations/src/main/java/org/carddemo/authorizations/data/CommandInterface.java:7-49` and in
`tests/scenarios/CBPAUP0C/council-aur2/codex-answer.md` (your own earlier answer, read it). So, on GP or DA forced
on any command other than SCHD (which these programs issue with NODHABEND):

- **online** (COPAUA0C, COPAUS0C, COPAUS1C): the unit of work of the task is rolled back, the PSB released, and the
  task ends with abend `DH` followed by the status (`DHGP`, `DHDA`). The program executes no further statement: no
  test of DIBSTAT, no error branch, no SEND, no WRITEQ, no MQCLOSE, no RETURN. What the task did before that command
  and that a rollback does not undo stays done (for instance a message put with `MQPMO-NO-SYNCPOINT`).
- **batch** (CBPAUP0C): the changes since the last checkpoint are backed out and the step ends with abend U1041, as
  you stated for the three delete scenarios of CBPAUP0C in `tests/scenarios/CBPAUP0C/council-aur2/rewrite-codex-answer.md`
  (follow those three as the model).

Eight scenarios force such a status and expect the program's own error path. Restate them:

- CBPAUP0C `summary-delete-fails-after-count-becomes-negative` (GP on DLET PAUTSUM0)
- COPAUS1C `unhandled-key-overwrites-read-error`, `selected-detail-error-sends-twice`, `next-detail-error-sends-twice`,
  `pf5-replacement-failure-rolls-back`, `pf5-read-errors-do-not-prevent-link`,
  `pf8-shorter-error-retains-previous-suffix` (GP)
- COPAUA0C `summary-replace-fails-after-reply` (DA on REPL PAUTSUM0)

## What the harness compares (use only these forms; do not invent keys)

Read `destination/parity-tests/src/test/java/org/carddemo/paritytests/ScenarioHarness.java` (method `compare` and
the methods it calls) if you need more than this summary.

- `then.exit`: an abend is `{"kind": "ABEND", "ABCODE": "<code>"}`; the code is compared (`U1041`; online `DHGP`,
  `DHDA`, the form `ScenarioHarness.abendCode` reads).
- An online task that abends returns nothing: its transfer and commarea do not exist (the shared-core `Abend` says
  "its transfer is ignored"). Do not state `transfer` or `commarea` for an abend. What the harness compares is what
  the task sent or put before the abend: `then.screen` (state `"screen": null` when no map was sent before the
  abend) and `then.messages` (messages put; when stated, the list of messages put must match exactly, in number and
  order).
- `then.data_changes` lists only changes that are there at the end; the harness asserts each listed change, and
  cannot assert that something did not happen. After a rollback list only what survives it.
- For a batch program, `then.output_contains` must each be in a line of the job log; keep only lines displayed before
  the failing command. `then.messages` items that are only DL/I operations are not compared; keep them as in the model.
- `given.responses`: the harness fails a scenario when a forced response is never used ("the program never issued
  ..."). Remove from `given.responses` exactly the entries the program can no longer reach after the abend; change no
  other entry of `given.responses` except the forced statuses Rule A names. `given` and `when` otherwise stay as they
  are, byte for byte.

## Rules of the rewrite

- Keep each `id`, `label` (`"not verified by execution"`) and the order of keys. Change `purpose`, `then` and
  `evidence` (each entry `path:lines` of the legacy source, as now), and `given.responses` only as above.
- Derive every expected value from the given data and the source; keep a value of the present `then` where the rule
  does not change it.
- Do not change any other scenario.

Answer with **one JSON object and nothing else**, in a fenced `json` block:
`{"scenarios": [ ...the thirteen scenario objects, complete, each with "program": "<PROGRAM>" added as its first key
so that it can be put back in its file... ], "notes": ["one line per scenario: what changed and why; for Rule A, which
call keeps FW and why its non-performance is visible"]}`.
