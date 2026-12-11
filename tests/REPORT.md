# Parity tests: report

*2026-11-29. Inputs: `references/` (coverage exit 0, 43 cases of 9 programs), `data/` (`stores.py build ... --verify`
passed), `destination/` (foundation, data step), `decision-log.md` (rows read up to M33, P1 onwards written here). The
other model: Codex CLI 0.172.0, model `gpt-6.1-sol` (from `asked.json`), read-only sandbox, standard input closed.
Decisions taken in this run: P1 to P14.*

## 1. What was produced

Every program of the cards has a command that says whether its translation does what the legacy does. For 9 programs
the expected values are recordings of the COBOL run; for 35 they are scenarios written from the source by Codex,
labelled `not verified by execution`. Nothing is translated; every test is red with `<PROGRAM> is not translated yet`.

| Program | Family | Tests rest on | Cases / scenarios | Runnable by the harness (P9) | Paragraphs cited |
|---|---|---|---:|---:|---:|
| CBACT01C | batch | recordings | 2 | 2 | - |
| CBACT02C | batch | recordings | 2 | 2 | - |
| CBACT03C | batch | recordings | 2 | 2 | - |
| CBACT04C | batch | recordings | 8 | 8 | - |
| CBCUS01C | batch | recordings | 2 | 2 | - |
| CBEXPORT | batch | reading (not verified by execution) | 19 | 1 | 21 of 21 |
| CBIMPORT | batch | reading (not verified by execution) | 24 | 7 | 16 of 16 |
| CBPAUP0C | batch | reading (not verified by execution) | 26 | 1 | 9 of 10 |
| CBSTM03A | batch | reading (not verified by execution) | 23 | 5 | 24 of 24 |
| CBSTM03B | subprogram | reading (not verified by execution) | 50 | 0 | 10 of 10 |
| CBTRN01C | batch-not-run-by-any-jcl | recordings | 8 | 8 | - |
| CBTRN02C | batch | recordings | 7 | 7 | - |
| CBTRN03C | batch | recordings | 11 | 11 | - |
| COACCT01 | online | reading (not verified by execution) | 20 | 0 | 13 of 13 |
| COACTUPC | online | reading (not verified by execution) | 166 | 1 | 42 of 46 |
| COACTVWC | online | reading (not verified by execution) | 34 | 19 | 17 of 19 |
| COADM01C | online | reading (not verified by execution) | 18 | 12 | 8 of 8 |
| COBIL00C | online | reading (not verified by execution) | 30 | 9 | 16 of 16 |
| COBSWAIT | batch | recordings | 1 | 1 | - |
| COBTUPDT | batch | reading (not verified by execution) | 21 | 0 | 9 of 9 |
| COCRDLIC | online | reading (not verified by execution) | 40 | 28 | 19 of 22 |
| COCRDSLC | online | reading (not verified by execution) | 28 | 16 | 16 of 19 |
| COCRDUPC | online | reading (not verified by execution) | 47 | 38 | 23 of 24 |
| CODATE01 | online | reading (not verified by execution) | 15 | 0 | 13 of 13 |
| COMEN01C | online | reading (not verified by execution) | 21 | 16 | 7 of 7 |
| COPAUA0C | online | reading (not verified by execution) | 30 | 0 | 21 of 21 |
| COPAUS0C | online | reading (not verified by execution) | 41 | 12 | 20 of 20 |
| COPAUS1C | online | reading (not verified by execution) | 34 | 5 | 15 of 15 |
| COPAUS2C | online | reading (not verified by execution) | 10 | 0 | 2 of 2 |
| CORPT00C | online | reading (not verified by execution) | 30 | 21 | 10 of 10 |
| COSGN00C | online | reading (not verified by execution) | 14 | 7 | 6 of 6 |
| COTRN00C | online | reading (not verified by execution) | 41 | 11 | 16 of 16 |
| COTRN01C | online | reading (not verified by execution) | 20 | 12 | 9 of 9 |
| COTRN02C | online | reading (not verified by execution) | 52 | 35 | 18 of 18 |
| COTRTLIC | online | reading (not verified by execution) | 60 | 41 | 31 of 33 |
| COTRTUPC | online | reading (not verified by execution) | 63 | 51 | 32 of 33 |
| COUSR00C | online | reading (not verified by execution) | 43 | 14 | 16 of 16 |
| COUSR01C | online | reading (not verified by execution) | 16 | 11 | 9 of 9 |
| COUSR02C | online | reading (not verified by execution) | 33 | 25 | 11 of 11 |
| COUSR03C | online | reading (not verified by execution) | 21 | 1 | 11 of 11 |
| CSUTLDTC | subprogram | reading (not verified by execution) | 13 | 0 | 2 of 2 |
| DBUNLDGS | batch | reading (not verified by execution) | 8 | 0 | 9 of 9 |
| PAUDBLOD | batch | reading (not verified by execution) | 18 | 0 | 10 of 10 |
| PAUDBUNL | batch | reading (not verified by execution) | 15 | 0 | 6 of 6 |
| **Total** | | 9 on recordings, 35 on readings | **43 cases, 1144 scenarios** | 43 cases, 399 scenarios | 517 of 534 |

How to read the column "runnable": a scenario whose `given` asks for a condition the format does not name (a forced
response, a chained state, an IMS segment) cannot be set up by the harness (P9); once the program is translated, its
test fails with that reason, not with a verdict. 399 of 1144 scenarios are runnable as written; for CBSTM03B, COACCT01,
COBTUPDT, CODATE01, COPAUA0C, COPAUS2C, CSUTLDTC and the IMS batch programs DBUNLDGS, PAUDBLOD, PAUDBUNL none is (CBPAUP0C: 1 of 26).

Last lines of the scripts (all in `tests/commands.md`):

```
prompts:  35 programs without a reference by execution (25 online) -> tests/scenarios/<PROGRAM>/prompt.md; 9 programs have reference cases and get none
ask:      35 programs, 0 failed; 2799904 tokens and 21267 s in all                       (first round)
ask:      10 programs, 0 failed; 826157 tokens and 5253 s in all                         (second round, the programs that failed the check)
ask:      8 programs, 0 failed; 824189 tokens and 1459 s in all                          (coverage round, new scenarios only, P11)
check:    35 programs, 1144 scenarios, 25 problems                                       (DBUNLDGS, PAUDBLOD, after the second answer)
coverage: 35 programs with scenarios, 1144 scenarios; 517 of 534 paragraphs cited; 0 programs with no scenario; 0 paragraphs or programs with no reason given
```

**The contracts**, in `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/` (P1 to P3):

- *Launch of a batch program*: `BatchProgram.run(JobStep)` returns the RETURN-CODE; `JobStep` carries the PARM, a
  `Clock`, SYSIN, one `Dataset` per DD name (a table of `tables.json` or a sequential file in the legacy format, possibly
  not allocated, which is how a missing dataset gives status 35), the job log, the platform (CEE3ABD throws `Abend`,
  MVSWAIT) and the `DataSource`.
- *Interaction of an online program* (also message-driven and called programs): `OnlineProgram.handle(Task)` returns a
  `Reply`. `Task`: transaction id, commarea by copybook field (none on first entry), the key pressed with map and
  fields, a message, or a call. `Reply`: every SEND in order (map, fields of the symbolic map, cursor, options; text),
  the transfer, the commarea passed, messages put, RETURN-CODE. Data changes are read from the database.
- *Finding a program*: `ServiceLoader`, by `name()`; none found: `<PROGRAM> is not translated yet`, a failure.

The module `destination/parity-tests` holds the two harnesses: `ReferenceCasesParity` (one test per recorded case) and
`ScenariosParity` (one test per scenario), and their proofs `ReferenceHarnessProofIT` and `ScenarioHarnessProofIT`.

## 2. What had to be decided

- **Contracts** (P1, P2, P3), put to a council with Codex (`tests/council/`, 152 s, 99,004 tokens): it agreed on the
  lookup and contested the two contracts; accepted before any test ran: ordered sends, RETURN-CODE and USING
  parameters of a called program, one task = one unit of work rolled back on abend (S13), the batch unit of work of
  F9, variable-length files, datasets only read compared too. Rejected: the commarea length as a separate value.
- **Where the parity tests run** (P4): their own command (`-Dit.test='*Parity'`); `mvn verify` runs only the proofs.
- **The file kept `as_is`** (VBRCFILE of CBACT01C, P5): the destination writes RDW records in cp037; the harness
  compares records (count, length, characters through the reference's code page table), not bytes.
- **Datasets the program only reads** (P6): compared with the input given, which must be left unchanged.
- **Keys the format does not name** (P9): `given` keys outside the format make a scenario not runnable (745);
  `then` keys are compared where the contract carries them (screen options, `map_data`, mapset), ignored otherwise
  (attributes, IMS call traces, prose `output_contains` of online programs). Values are read through the layouts (P10).
- **Asked twice** (step 4): CBPAUP0C, COPAUA0C, COPAUS0C, DBUNLDGS, PAUDBLOD (IMS segment and PCB names that are no
  store), COACTVWC (a fictitious caller program), COMEN01C (transfer without program), COSGN00C (map missing), COTRN01C
  (`then` empty), COPAUS1C (`transfer` as a list, which stops the check: P13).
- **Asked for new scenarios** (P11): 8 programs, for paragraphs outcomes pass through; 17 scenarios appended.
- **Facts added to prompts** (P8): the real map name in 7 prompts whose card names `LIT-THISMAP` as a map.
- **Codex asked early** (P7): its calls ran in the background during steps 2 and 3.
- **Reasons that hold for all programs**: none was needed; every unreached paragraph has its own reason by name.

## 3. How far the tests can be trusted, and what is not there

**The sample read by this session** (`tests/review.md`, P12): 139 scenarios, read blind by readers of this session
that saw only `given` and `when`, then compared item by item (1,579 items) and judged on the source. **134 agree; 2
disagree, both settled by the source for the scenario** (the reader missed that `'Current Cycle Credit Limit'`, 26
characters, is cut by `PIC X(25)`, `COACTUPC.cbl:53`, `:1515`); **3 not decided by the reader**; **0 disputed**. Of
the 43 that differed at the first comparison, 38 were representation (LOW-VALUES written as a word or as U+0000, files
opened and left empty listed as changes, the same records split differently). The comparison covers only what both
readings state: an outcome one of them leaves out is not checked by it.

**Not usable**: 13 scenarios of DBUNLDGS (3 of 8) and PAUDBLOD (10 of 18) still fail the check after the second
answer (IMS names that no store has: D13); listed in `tests/review.md`, not repaired. **Not runnable as written**: 745
scenarios (P9, `tests/cannot-set-up.json`): the largest single finding of the run. The template lets the other model
invent keys for forced responses and chained states, and it does so in two thirds of the scenarios; the format must
name them, in one form, before the issues of those programs are written.

**Paragraphs explained rather than tested** (17, `tests/missing-scenarios.md`): 9 dead code (no PERFORM, THRU or GO TO
names them; for two of them Codex says the same, `tests/coverage-round/scenarios/COACTUPC/codex-answer.md`), 7 `-EXIT`
paragraphs holding only EXIT and the COPY of a procedure copybook, 1 continuation of PROCEDURE DIVISION USING.

**What a recording cannot show** (`references/REPORT.md`): z/OS behaviour not reproduced by GnuCOBOL (OPEN OUTPUT
of a loaded KSDS, abend dumps, ARITH(COMPAT), RDW), the stubs' own limits. **What a reading cannot show**: anything
the platform decides; the readers marked such items undecidable (uninitialised FILLER, DSNTIAC text, z/OS control
blocks), and Codex left them out or fixed them by an extra key.

**Proofs** (all green in the clean-state run):

| Harness | Stand-in | Changed | Result |
|---|---|---|---|
| reference cases | replays each recording | nothing | 43 of 43 green |
| | | one byte of OUTFILE (CBACT01C), of ACCTFILE as a table (CBTRN02C), of VBRCFILE (variable length), of XREFFILE (only read) | red, on that dataset, record and offset |
| | | one job log line; exit status 4 to 0; RETURN-CODE 99 without calling CEE3ABD | red, on that line / the exit status / the missing stub line |
| | | the two volatile bytes of TRAN-PROC-TS, then the byte before them | green, then red |
| scenarios | answers each runnable scenario as stated | nothing | 399 of 399 green |
| | | one screen field; the target program; the first data change missing | red, for that reason |
| scenario check | | a field name and an evidence line of a copy of COUSR01C | `2 problems`, exit 1 (`tests/planted-check.log`) |

**Defects found**:

- *In the inputs*: the cards name map variables as maps (`LIT-THISMAP`, P8); the stores have no IMS segments (D13),
  so IMS scenarios cannot name a store the check accepts.
- *In the method's tools* (not changed in the run): `scenarios.py check` stops with an exception on a `transfer` that is
  a list (P13), and does not report `output_contains` written as an object (CBSTM03A, COACCT01); its paragraph detector
  misses a header whose period is on the next line (`2000-SEND-MAP` of COTRTLIC), gives the COPY after an EXIT to the
  EXIT paragraph and counts the continuation of PROCEDURE DIVISION USING; `reference.py run --all` regenerates
  `tranrept-chain/TRANFILE` after five cases that read it ran (P6; only volatile bytes differ); the prompt template
  does not stop the other model from inventing `given` keys (P9).
- *In the step itself, found by the clean-state run* (P14): the module order broke the architecture tests; connections
  without a pool failed now and then. Both fixed before the final run.

## 4. Commands

The clean-state run, `tests/clean-run.sh` (output `tests/clean-run.log`), from `experiment-03/`:

| Command | Last line | Time |
|---|---|---|
| `docker compose --profile '*' down -v --remove-orphans`; every `target/` removed | `target directories left: 0; volumes carddemo_*: 0` | 1 s |
| `docker compose build --no-cache` | `Image carddemo-ui:local Built` (loader, online too) | 29 s |
| `docker compose up -d --wait` | loader `Exited (0)`; postgres, artemis, online, ui `healthy` | 24 s |
| `docker compose --profile test run --rm -T test` | `BUILD SUCCESS`: shared-core 128, online 2, batch 1, loader 15, **parity-tests 458 (the proofs)**, architecture 8; 0 failures | 63 s |
| `./conformance/check.sh` | `conformance: 21 rules checked, 0 failed, 1 not applicable yet` | 52 s |
| `modules.py check` (original script and inputs) | `modules: 14 modules, 65 dependencies between them checked; failures 0` | 0 s |
| `docker compose --profile test run --rm -T test mvn -B -ntp verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test='*Parity'` | `Tests run: 1187, Failures: 1187, Errors: 0, Skipped: 0` | 9 s |
| `python3 tests/classify-failures.py <the two reports>` | `tests 43; red: not translated yet 43` and `tests 1144; red: not translated yet 1144` | 0 s |

**Counts**: 43 cases and 1144 scenarios; 1187 tests red for the planned reason; **0 red for any other reason**.

**The tests of one program**: in `destination/`, `docker compose --profile test run --rm test mvn -B -ntp verify
-Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test='ReferenceCasesParity'` (or `'ScenariosParity'`) and read
the tests whose name starts with the program (`<PROGRAM>/<case> (recording)`, `<PROGRAM>/<id> (not verified by
execution)`) in `parity-tests/target/failsafe-reports/`. A recording rests on an execution; a scenario on a reading.

**The other model**: 4,549,254 tokens (first round 2,799,904; second 826,157; coverage round 824,189; council 99,004),
28,131 s of calls summed (they ran 8 at a time: about 70, 15 and 5 minutes of wall clock, plus 2.5 for the council).
`--parallel 8` held: no call failed. The blind readers are subagents of this session: in its metrics.

**Built or downloaded**: nothing installed on the host. Maven dependencies were downloaded again into the volume
`carddemo_m2` after the clean-state `down -v` (remove: `docker volume rm carddemo_m2`); the images are those of the
foundation (remove: `docker compose --profile '*' down -v --rmi local` in `destination/`). The lock gained 82 lines,
module `parity-tests` only (`./conformance/check.sh --write-lock`, diff reviewed). Duration and cost of this step:
`tests/REPORT.md.metrics.json`.

## Addendum, 2026-11-29 (after the run, by the assistant)

The body above is as the run wrote it. Since then (`decision-log.md` M34 to M36): the format of the scenarios
names the keys of `given` that the other model had invented (`after`, `screen`, `state`, `responses`,
`platform`), and `scenarios.py normalize` has them rewritten without touching any expected value; the tool
defects of section 3 are fixed. The scenarios on disk are **not yet rewritten** and the harness does not yet
know the new keys: that is the completion run of the skill (`tests/COMPLETION.md` when done). Until then the
count stands: 399 of 1144 scenarios can be run as written.


*Completed on 2026-11-29 by the completion run of the skill: `tests/COMPLETION.md` (the scenarios rewritten, the contracts and the harness extended to `after`, `screen`, `state`, `responses`; 903 of 1144 scenarios runnable).*

*Completed further by the second completion run: `tests/COMPLETION-2.md` (the rewrite of M37 applied; 977 of 1144 scenarios runnable; what an online program sends before an abend carried by the contract, PC8 to PC10).*
