# Rewrite eight scenarios of CBPAUP0C under IMS's documented behaviour

You are in a read-only copy of a repository that migrates AWS CardDemo (COBOL) to Java. Do not modify anything.
You wrote, in an earlier session, the scenarios of `tests/scenarios/CBPAUP0C/scenarios.json` by reading the source
and assuming a lenient IMS. A council (`tests/scenarios/CBPAUP0C/council-aur2/codex-answer.md`, read it whole) then
established, on IBM's documentation, two rules that eight of those scenarios contradict:

1. **Command-level error.** `DLET SEGMENT(PAUTSUM0)` issued after a `GNP` on the same PCB (successful or answering GE)
   is refused (status DJ), and a program that uses EXEC DLI commands does not receive DJ: it is abended with user
   abend 1041 before its next statement, and the changes it made since the last commit point are backed out.
2. **Position lost at a commit point.** After a successful `CHKP`, the next unqualified `GN SEGMENT(PAUTSUM0)`
   returns the first root of the database again.

Rewrite these eight scenarios, keeping each `id`, its `given` and its `when` exactly as they are unless a rule
makes a given value meaningless, and changing `purpose`, `then` and `evidence` to what the program does on IMS:

- `delete-nonapproved-detail-and-zero-approved-summary`
- `delete-summary-despite-unexpired-declined-child`
- `debug-processing-across-two-summaries`
- `checkpoint-frequency-is-an-alphanumeric-comparison`
- `checkpoint-processing-counter-resets`
- `checkpoint-display-frequency-and-counter-reset`
- `nonnumeric-frequencies-are-not-validated`
- `final-checkpoint-failure-suppresses-totals`

Rules of the rewrite:

- Use only the keys and forms the scenario format already uses in this repository. Read
  `.claude/skills/parity-tests-2-java/references/prompt-template.md` and
  `.claude/skills/parity-tests-2-java/references/normalize-template.md` for the format, and look in the other
  `tests/scenarios/*/scenarios.json` for how an abend is stated (`"exit": {"kind": "ABEND", ...}`) and how a run
  that does not return is stated (`"exit": {"kind": "does-not-return"}` is used twice): reuse those forms, do not
  invent keys.
- For rule 1: the expected exit is the abend U1041; `then.data_changes` holds only what survives the backout (say
  in `purpose` what was backed out and from which commit point: there is none before the abend in these runs unless
  a periodic checkpoint was taken); `then.output_contains` holds only the lines displayed before the DLET (the
  debug line before it included, when debug is on); no line of `6000-DELETE-AUTH-SUMMARY`'s error branch, no
  "CBPAUP0C ABENDING ...", no totals.
- For rule 2: follow the program statement by statement from the given data. If the run ends (for instance because
  a later command fails or the data change), state its end. If it never ends, the scenario cannot state an end:
  set `"exit": {"kind": "does-not-return"}`, keep in `then.messages` only the calls up to and including the first
  `GN` after the first periodic `CHKP`, keep in `then.output_contains` the lines displayed up to that point, state
  no `data_changes` that depend on the end, and add to `given` the key `"platform"` with one sentence saying that
  under IMS this run repeats the same roots without end (the harness lists a scenario with `given.platform` as
  impossible to set up, with that sentence as the reason: that is the intended effect for these, until a bounded
  run exists).
- Keep `"label": "not verified by execution"`. Every `evidence` entry is `path:lines` of the legacy source, as now.
- Do not change any other scenario.

Answer with **one JSON object and nothing else**, in a fenced `json` block:
`{"scenarios": [ ...the eight scenario objects, complete... ], "notes": ["one line per scenario saying what changed and why"]}`.
