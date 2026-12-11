# Parity tests: completion run

*2026-11-29. The completion path of `parity-tests-2-java` ("Completing an earlier run"), after `tests/REPORT.md`
and the changes M34 to M36 (`decision-log.md`, read in full). The other model: Codex CLI 0.172.0, model
`gpt-6.1-sol`, read-only sandbox, standard input closed. Decisions taken in this run: PC1 to PC7.*

## 1. What was done, and the counts before and after

| | Before (end of the first run) | After |
|---|---:|---:|
| Problems found by `scenarios.py check` (current script) | 535 in 30 programs | **32** in 4 programs |
| Scenarios the harness can run as written | 399 of 1144 | **903** of 1144 |
| Scenarios that depend on a condition of the platform (`given.platform`) | 96 | 130 |
| Paragraphs cited / explained (`coverage`, detector of M35) | 513 / 9 of 522 | 513 / 9 of 522, exit 0 |
| Parity tests red, `not translated yet` / any other reason | 1187 / 0 | 1187 / 0 |
| Harness proofs (`ScenarioHarnessProofIT`) | 405 | 915 |

No expected value was written or changed: the rewrite touched only `given`, and an answer that moved anything else
was refused by the guard (six times, below). No program was translated.

**Step 1, check.** The current check over the scenarios of the first run: 535 problems (364 `given` keys the format
does not name, 110 `responses` in the wrong shape, 27 `given.screen` without a map, 34 IMS rows), 96 scenarios with a
platform condition (`tests/completion-check-before.log`).

**Step 2, rewrite of `given`.**

- First pass, `scenarios.py normalize --all`, 8 at a time: 30 programs asked, 26 accepted, 4 refused (CBSTM03A: the
  answer was not valid JSON; COACTVWC, COCRDUPC, COPAUA0C: the guard found a change outside `given`); 5 programs had
  nothing to rewrite. 2,097,635 tokens, 14,042 s of calls summed, about 35 minutes of wall clock
  (`tests/normalize-round1.log`). Check after it: 177 problems.
- Second pass, once more for the 12 programs still failing, with the check's lines about `given` appended to the
  prompt (`tests/normalize-again.py`, PC5; prompts, answers and logs `tests/scenarios/<P>/normalize2-*`): 9 accepted,
  3 refused by the guard (COACTVWC, COPAUA0C, DBUNLDGS). 935,089 tokens, 6,660 s summed, about 15 minutes
  (`tests/normalize-round2.log`). Check after it: **32 problems**, recorded and not repaired by hand:
  COACTVWC 15 (keys `cics`, `working_storage`: its rewrite was refused twice), COPAUA0C 8 (`task_state`, refused
  twice), DBUNLDGS 7 and PAUDBLOD 2 (IMS PCB names in `then`, which a rewrite of `given` may not touch: D13).
- **What the guard refused**: every refusal was a copying slip on a long literal, not a deliberate change: a run of
  LOW-VALUES copied at another length (`COACTVWC/first-entry`, field ACSADL2, twice), an empty `data_changes: []`
  added (`COCRDUPC/both-search-keys-missing`), nine fields dropped from a data change
  (`COPAUA0C/missing-customer-still-approves`), digit strings copied at another length (DBUNLDGS, three scenarios).
- The files before each pass are kept: `scenarios.before-normalize.json` (before the first),
  `scenarios.before-normalize-2.json` (before the second).

**Step 3, contracts and harness.** Put to a council with Codex before any scenario ran (`tests/completion-council/`,
153 s, 121,788 tokens): it agreed with the four choices and raised seven objections, five accepted, two recorded as
limits (rows PC1 to PC4).

- *Forced responses* (PC1): a new hook in both contracts, `Responses.at(command, resource)` returning an optional
  forced answer, a component of `Task` and `JobStep` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/program/Responses.java`).
  A forced normal answer is performed with its effects, a forced failure is not. The harness fails a scenario whose
  forced response the program never asked for, so a translation that ignores the hook cannot pass.
- *Chained scenarios* (PC2): the predecessor runs first, on the same program instance; the database, the batch work
  files and the commarea carry over; the screen is rebuilt from every send of the predecessor in order, keeping input
  fields and protected FSET fields.
- *The screen the terminal holds* (PC3): merged into the fields received with the key; no contract change.
- *Working storage of a called program* (PC4): kept by its instance for the caller's run unit; `Task.state`, empty
  outside tests, sets named fields. P1's limit for CBSTM03B ("its tests go through its caller") is lifted: 41 of its
  50 scenarios run.
- *Data row keys the check does not report* (PC6): `dataset` accepted only when it is the dataset of the store named,
  `records` only as the records of a sequential file. One `dataset` row (`COACTUPC/fetch-account`) had blocked 149
  chained scenarios.
- *Comparisons reached for the first time* (PC7): SQL values by type, `{"text"}` messages of a batch program as job
  log lines, object items not read as text.

Proofs (all in `ScenarioHarnessProofIT`, green in the clean-state run), each on the first runnable scenario in name
order that has what is proven:

| What | Scenario | Green | Red |
|---|---|---|---|
| a forced response, online | `CBSTM03B/trnxfile-open-input` | stand-in asks the hook and answers as stated | stand-in ignores the hook: `given.responses: the program never issued ...` |
| a forced response, batch | `CBEXPORT/customer-open-fails` | as above, through `JobStep` | as above |
| `after` | `CBSTM03B/trnxfile-read-eof` | predecessor run, its commarea carried | harness without `after`: the stand-in does not find the state, red |
| `screen` | `COBIL00C/empty-account-precedes-confirmation` | the fields reach `KeyPressed.fields` | harness without `screen`: red |
| `state` | `CBSTM03B/trnxfile-unsupported-read-mode` | the fields reach `Task.state` | harness without `state`: red |
| `dataset` | `COACTUPC/fetch-account` | accepted | the dataset of another store: refused |

Among the 903 runnable scenarios, 316 use `responses`, 196 `after`, 19 `screen`, 14 `state`.

**Step 4, coverage and the clean-state run.** Coverage: `513 of 522 paragraphs cited; 0 programs with no scenario;
0 paragraphs or programs with no reason given` (`tests/completion-coverage.log`). The clean-state run: section 3.

## 2. What still cannot be run, and why

241 scenarios, each with its reason in `tests/cannot-set-up.json` (the list of the first run is kept as
`tests/cannot-set-up.before-completion.json`). A test of such a scenario fails with its reason once its program is
translated, not with a verdict.

| Reason | Scenarios | Programs |
|---|---:|---|
| a condition of the platform no test can create (`given.platform`: uninitialised storage, z/OS control blocks, MQ and task conditions) | 130 | COPAUA0C 30, COTRN00C 20, COACCT01 19, CODATE01 15, PAUDBUNL 15, COCRDSLC 7, COPAUS0C 7, 9 others 17 |
| the IMS database, which has no tables in the destination (D13) | 52 | CBPAUP0C 23, PAUDBLOD 10, COPAUS1C 9, COPAUS0C 5, DBUNLDGS 5 |
| a file with no field layout in `data/stores.json` (INPFILE of COBTUPDT, INFILE2, ERROUT, STMTFILE) | 28 | COBTUPDT 21, PAUDBLOD 4, CBIMPORT 2, CBSTM03A 1 |
| a `given` key outside the format, rewrite refused twice | 15 | COACTVWC |
| a field not in the layout of its store (FD names such as `FD-CUST-ID`, a reference modification `EXPORT-TIMESTAMP(1:22)`) | 10 | CBSTM03B 8, CBEXPORT 2 |
| `records` given for a keyed file | 6 | CBSTM03A |

Programs with no runnable scenario: COBTUPDT, CODATE01, COPAUA0C, PAUDBUNL. Per program, runnable before and after:
`tests/cannot-set-up.json` read with the program name.

**Limits recorded, not fixed** (council): tags set at run time are not modelled, every input field the terminal holds
is received (PC2); a chained scenario that also sets the status its predecessor leaves does not test that the status
was retained (PC4).

**Defects of the method's tools, found by this run and not changed** (the skill forbids it during a run):

- `scenarios.py normalize` selects only programs with keys the format does not name, so a program whose named keys
  are in the wrong shape (COBTUPDT, CORPT00C, COTRN00C, COPAUS1C) is never rewritten; asked again, it writes its prompt
  from the template (appended problems lost) and replaces `scenarios.before-normalize.json` (original lost). Worked
  around by `tests/normalize-again.py` (PC5).
- `scenarios.py check` does not check the keys of a data row (`dataset`, `records`, `segment`, `parent` pass
  unreported), so the rewrite is never asked to fix them (PC6).
- **For the method**: `normalize` asks the other model to copy the whole file back. Of its 42 answers, six were refused
  for copying slips on long literals (a seventh was not valid JSON). An answer that gives only the new `given` of each
  scenario by id, merged by the script, would leave nothing to miscopy.
- The data step has no field layout for INPFILE of COBTUPDT, so 21 scenarios cannot build their input.

`tests/scenario-check.json` was overwritten by the check of this run (a generated file); the first run's last check is
in `tests/check-final.log`.

## 3. Commands

All in `tests/commands.md` (rows C1 to C5 and the clean-state run). The clean-state run, `tests/clean-run.sh` unchanged,
output `tests/completion-clean-run.log`:

| Command | Last line | Time |
|---|---|---|
| `docker compose --profile '*' down -v --remove-orphans`; every `target/` removed | `target directories left: 0; volumes carddemo_*: 0` | 1 s |
| `docker compose build --no-cache` | `Image carddemo-ui:local Built` (loader, online too) | 37 s |
| `docker compose up -d --wait` | loader `Exited (0)`; postgres, artemis, online, ui `healthy` | 25 s |
| `docker compose --profile test run --rm -T test` | `BUILD SUCCESS`: shared-core 128, online 2, batch 1, loader 15, **parity-tests 968 (the proofs)**, architecture 8; 0 failures | 71 s |
| `./conformance/check.sh` | `conformance: 21 rules checked, 0 failed, 1 not applicable yet` | 56 s |
| `modules.py check` (original script and inputs) | `modules: 14 modules, 65 dependencies between them checked; failures 0` | 0 s |
| `... mvn -B -ntp verify -Dtest=NONE ... -Dit.test='*Parity'` | `Tests run: 1187, Failures: 1187, Errors: 0, Skipped: 0` | 5 s |
| `python3 tests/classify-failures.py <the two reports>` | `tests 43; red: not translated yet 43` and `tests 1144; red: not translated yet 1144` | 0 s |

**Counts**: 43 cases and 1144 scenarios; 903 scenarios can be run as written, 130 depend on a condition of the
platform, 111 cannot be set up for the other reasons of section 2; 1187 tests red for the planned reason, **0 for
any other reason**.

**The other model**: 3,154,512 tokens (first rewrite 2,097,635; second 935,089; council 121,788), 20,855 s of calls
summed (8 at a time). Eight in parallel held: no call failed for the limits of the account.

**Built or downloaded**: nothing installed on the host. Maven dependencies downloaded again into the volume
`carddemo_m2` after the clean-state `down -v` (remove: `docker volume rm carddemo_m2`); images are those of the
foundation. The dependency lock is unchanged (the conformance rule `lock-manifest` passes). Duration and cost of this
run: `tests/COMPLETION.md.metrics.json`. The contract and harness work overlapped the Codex calls of step 2; the
marks keep the skill's order.

## Addendum, 2026-11-29 (after the run, by the assistant)

The three defects of `scenarios.py` named in section 2 are fixed (`decision-log.md` M37), and the review found
one more thing: of the 130 scenarios with `given.platform`, 89 hold answers of commands written as objects under
that key, which `responses` can express and the harness can inject. `platform` is now one line of text and the
check reports the rest: on the scenarios as they are, 121 problems (these 89 and the 32 of section 1) and 41
true platform conditions. The rewrite now returns only the new `given` of each scenario. Not yet applied to the
files here: a further completion run does it (`tests/COMPLETION-2.md` when done).

