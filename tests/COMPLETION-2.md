# Parity tests: second completion run

*2026-11-29. The completion path of `parity-tests-2-java`, run again after `tests/COMPLETION.md` and the change M37
(`platform` is one line of text; `normalize` asks only for the new `given` of each scenario and merges it itself).
The other model: Codex CLI 0.172.0, model `gpt-6.1-sol`, read-only sandbox, standard input closed. Decisions taken
in this run: PC8, PC9, PC10 (`decision-log.md`, section "second completion run").*

## 1. What was done, and the counts before and after

| | Before (end of the first completion) | After |
|---|---:|---:|
| Problems found by `scenarios.py check` (script of M37) | 121 in 9 programs | **10** in 3 programs |
| Scenarios the harness can run as written | 903 of 1144 | **977** of 1144 |
| Scenarios that depend on a condition of the platform (`given.platform`, one line of text) | 41 (and 89 objects, counted as problems) | 53 |
| Paragraphs cited / explained (`coverage`) | 513 / 9 of 522 | 513 / 9 of 522, exit 0 |
| Parity tests red, `not translated yet` / any other reason | 1187 / 0 | 1187 / 0 |
| Harness proofs (`ScenarioHarnessProofIT`) | 915 | 991 |

No expected value was written or changed, and no program was translated.

**Step 1, check** (`tests/completion2-check-before.log`): 121 problems. 104 are in `given`, in 7 programs (89 answers
of commands written as objects under `platform`, the 15 unnamed keys of COACTVWC, 8 of COPAUA0C). 17 are not in
`given` and the rewrite cannot touch them: 7 IMS PCB names in `then` (DBUNLDGS, PAUDBLOD, D13), and store names in
data rows.

**Step 2, rewrite of `given`.** `scenarios.py normalize --all`, 8 at a time (`tests/completion2-normalize-round1.log`):
7 programs asked, **104 of 104 scenarios rewritten, none refused**, 329,018 tokens, 1,104 s of calls summed (the
longest, COPAUA0C, 402 s; wall clock about 7 minutes). For each program the run compared the new file with the file
kept before the call: everything except `given` is identical (104 `given` changed, nothing else). COACTVWC and
COPAUA0C had been refused twice by the old rewrite. Check after it (`tests/completion2-check-round1.log`): **10
problems**. A second `normalize` found nothing to rewrite (0 calls, `tests/completion2-normalize-round2.log`): the 10
are not about the shape of `given`. Recorded, not repaired by hand:

- DBUNLDGS 6 and PAUDBLOD 2: IMS PCB names (`PASFILOP`, `PADFILOP`, `DDPAUTP0`) as stores in `then.data_changes` (D13);
- DBUNLDGS `first-entry-empty-database`: a data row for `SYSIN`, which is not a store of the legacy;
- COPAUA0C `processing-limit-stops-after-request-501`: a data row for `REQUEST.Q`, the MQ queue, which is not a store.

The rewrite moved 12 conditions from objects to lines of text, so platform conditions went from 41 to 53 (PC10:
accepted, five listed as doubtful for the issues).

**Step 3, contracts and harness: skipped at first** (marked `--skipped`): the rewritten `given` use only the keys
PC1 to PC4 had already taught the harness, and responses only in the named form. **The clean-state run then proved
that wrong**: two proofs were red, on scenarios made runnable by the rewrite that reach forms the harness had never
met (`tests/completion2-clean-run.log` of the first attempt was overwritten by the second; the failures were
`COACTVWC/handled-abend-sends-initial-abend-data` and `CODATE01/get-warning-does-not-generate-date-reply`). The run
looked for the same forms in all 1144 scenarios and fixed them in step 4, in the harness and in one place of the
contract:

- **PC8, what is sent before an online abend.** Every abend routine of CardDemo sends ABEND-DATA, then issues EXEC
  CICS ABEND (`COACTVWC.cbl:924-935`). Six runnable scenarios state that send; the contract carried nothing out of an
  abend, so five of them were silently not compared and one was red. `Abend` now carries the reply sent before it
  (`Abend(code, timing, Reply before)`, `before()`; the old constructor stays); the harness compares it as the reply
  of the task.
- **PC9, forms of messages, exit and stimulus.** A `SEND` item that names no queue is text sent to the terminal, not a
  message put. A message body written as an object (32 scenarios, 25 runnable, mostly COACCT01) is not compared; its
  queue and place are. Before, it was compared as JSON text, which only the stand-in could produce, so every
  translation would have failed it. The abend code under `ABCODE` is now compared. A stimulus body written as an
  object makes the scenario not runnable instead of crashing the harness. `null` stays allowed: a trigger with no
  message to get. Text sent is compared as a list in order.

Proofs, in `ScenarioHarnessProofIT`, green in the clean-state run:

| What | Scenario | Green | Red |
|---|---|---|---|
| text sent before an abend | `COACTVWC/handled-abend-sends-initial-abend-data` | stand-in abends carrying what it sent | stand-in abends without it: `text sent: expected ...` |
| abend code under `ABCODE` | `COACTVWC/handled-abend-sends-initial-abend-data` | code `9999` | code `9999X`: `exit: abend 9999 expected, got 9999X` |

Among the 977 runnable scenarios, 390 use `responses`, 196 `after`, 36 `screen` and 14 `state`.

**Step 4, coverage and the clean-state run.** Coverage: `513 of 522 paragraphs cited; 0 programs with no scenario;
0 paragraphs or programs with no reason given` (`tests/completion2-coverage.log`). The clean-state run: section 3.

## 2. What still cannot be run, and why

167 scenarios, each with its reason in `tests/cannot-set-up.json` (the list before this run is kept as
`tests/cannot-set-up.before-completion-2.json`). Each counts once, under its first reason in this order: platform,
IMS, then the others.

| Reason | Scenarios | Programs |
|---|---:|---|
| the IMS database, which has no tables in the destination (D13) | 65 | CBPAUP0C 23, COPAUA0C 13, PAUDBLOD 10, COPAUS1C 9, COPAUS0C 5, DBUNLDGS 5 |
| a condition of the platform no test can create (uninitialised storage, z/OS and IMS control blocks) | 53 | PAUDBUNL 15, COPAUS0C 7, COACTVWC 4, CODATE01 4, CBSTM03A 3, COCRDSLC 3, COPAUS2C 3, 10 others 14 |
| `records` given where the harness accepts it only as the list of a sequential file: INPFILE of COBTUPDT, which has no field layout, and the keyed XREFFILE and TRNXFILE of CBSTM03A | 26 | COBTUPDT 20, CBSTM03A 6 |
| a file with no field layout in `data/stores.json` (INPFILE, INFILE2, ERROUT, STMTFILE) | 8 | PAUDBLOD 4, CBIMPORT 2, CBSTM03A 1, COBTUPDT 1 |
| a field not in the layout of its store (FD names such as `FD-CUST-ID`; `EXPORT-TIMESTAMP(1:22)`) | 8 | CBSTM03B 6, CBEXPORT 2 |
| working storage given for a program that is not called (`given.state`, PC4) | 4 | COPAUA0C (10 in all, 6 of them also IMS) |
| a predecessor that cannot be set up | 2 | CBSTM03B |
| a stimulus body written as an object (PC9) | 1 | CODATE01 |

Runnable per program, where it changed: COACCT01 1 to 20 of 20; COACTVWC 19 to 30 of 34; COCRDSLC 21 to 25 of 28;
CODATE01 0 to 10 of 15; COPAUA0C 0 to 12 of 30; COTRN00C 21 to 39 of 41. Programs with no runnable scenario:
COBTUPDT and PAUDBUNL (before: also CODATE01 and COPAUA0C).

**Limits recorded, not fixed.**

- Five of the six abend scenarios of PC8 state the send of ABEND-DATA as its `fields`, not as text. For them the
  abend and its code are compared, the send is not.
- 25 runnable scenarios have a message body that is not compared (PC9).
- The limits of the first completion still hold (run-time FSET; a status re-seeded in a chained scenario).

**Defects of the method's tools found by this run, not changed** (the skill forbids it during a run):

- `scenarios.py normalize` numbers its files from the first free `normalize<n>-prompt.md`. The unnumbered first
  pass of the earlier completion (`normalize-prompt.md`) is not counted, so in 7 programs this run's files are
  `normalize1-*` and come after `normalize2-*` of the earlier one. Nothing is overwritten (the earlier
  `scenarios.before-normalize-2.json` stays), but the order of the names is wrong.
- `scenarios.py check` reports as problems only the store names it does not know. It does not report a `given.state`
  for a program that is not called (10 in COPAUA0C), which the harness refuses, so the rewrite was never asked to
  change them.
- **For the method**: the format should either define a message body longer than one line (text and length) or
  forbid descriptive objects, as it now does for `platform` (PC9).

## 3. Commands

All in `tests/commands.md`, section "Second completion run" (D1 to D6). The clean-state run, `tests/clean-run.sh`
unchanged, output `tests/completion2-clean-run.log`:

| Command | Last line | Time |
|---|---|---|
| `docker compose --profile '*' down -v --remove-orphans`; every `target/` removed | `target directories left: 0; volumes carddemo_*: 0` | 2 s |
| `docker compose build --no-cache` | `Image carddemo-ui:local Built` (loader, online too) | 31 s |
| `docker compose up -d --wait` | loader `Exited (0)`; postgres, artemis, online, ui `healthy` | 24 s |
| `docker compose --profile test run --rm -T test` | `BUILD SUCCESS`: shared-core 128, online 2, batch 1, loader 15, **parity-tests 1044 (the proofs: 991 of the scenarios, 53 of the reference cases)**, architecture 8; 0 failures | 71 s |
| `./conformance/check.sh` | `conformance: 21 rules checked, 0 failed, 1 not applicable yet` | 65 s |
| `modules.py check` (original script and inputs) | `modules: 14 modules, 65 dependencies between them checked; failures 0` | 0 s |
| `... mvn -B -ntp verify -Dtest=NONE ... -Dit.test='*Parity'` | `Tests run: 1187, Failures: 1187, Errors: 0, Skipped: 0` | 5 s |
| `python3 tests/classify-failures.py <the two reports>` | `tests 43; red: not translated yet 43` and `tests 1144; red: not translated yet 1144` | 0 s |

**Counts**: 43 cases and 1144 scenarios. 977 scenarios can be run as written, 53 depend on a condition of the
platform, and 114 cannot be set up for the other reasons of section 2. 1187 tests are red for the planned reason,
**0 for any other reason**.

**The other model**: 329,018 tokens, 1,104 s of calls summed (one pass, 7 calls; the second pass made none). No
council. Eight in parallel held.

**Built or downloaded**: nothing installed on the host. Maven dependencies were downloaded again into the volume
`carddemo_m2` after the clean-state `down -v` (to remove: `docker volume rm carddemo_m2`). The images are those of
the foundation. Duration and cost of this run: `tests/COMPLETION-2.md.metrics.json`.
