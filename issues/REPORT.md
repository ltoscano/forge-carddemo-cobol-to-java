# Issues: report

*2026-11-30. Inputs: the outputs of the earlier steps (`tools/ci.sh`: `ci: OK`; module tests green, 21 conformance
rules, 1187 parity tests red only as `not translated yet`), `decision-log.md` (rows read up to PC10 and M43).
Repository: `ltoscano/carddemo-java-experiment-03` (private), issues #1 to #64. Decisions taken in this run: I1 to I23
(council with Codex: `issues/council/`).*

## 1. What was produced

64 units: 44 programs, 7 data access units, 13 added by decision. The table gives them by stage and by context
(module). Contexts of the same stage can be worked in parallel. Inside a context the units go one at a time.

| Stage | Context / module | Programs | Data | Added | Issues |
|---|---|---|---|---|---|
| 1 | cards | 5 | 1 | 0 | #1-#6 |
| 1 | no-shared-data | 4 | 0 | 0 | #7-#10 |
| 1 | transaction-types | 3 | 1 | 0 | #11-#14 |
| 1 | users | 5 | 1 | 0 | #15-#20 |
| 2 | accounts | 7 | 1 | 0 | #21-#28 |
| 3 | transactions | 10 | 1 | 0 | #29-#39 |
| 3 | authorizations | 8 | 1 | 0 | #48-#56 |
| 4 | export-import | 2 | 1 | 0 | #40-#42 |
| 4* | loader | 0 | 0 | 3 | #43, #46, #47 |
| 4* | online | 0 | 0 | 2 | #57, #62 |
| 4* | ui | 0 | 0 | 1 | #63 |
| 4* | batch | 0 | 0 | 6 | #44, #45, #58-#61 |
| 4* | end-to-end | 0 | 0 | 1 | #64 |

\* Every added unit gets the label of the last stage, whatever it precedes (I19). The real order comes from the
dependencies. For example `loader-ims-database` (#47) comes before `data-authorizations` (#48).

Last lines of the commands:

- `plan`: `64 units (44 programs, 7 data, 13 added by decision) in 4 stages`
- `manifest`: `329 files of the legacy; 329 covered, 0 open`; `--verify`: `0 covered by nothing; the file on disk is current`
- `render`: `64 issues written`
- `publish`: `64 issues created, 0 already published; ready: data-cards, data-users, prog-CBACT02C, prog-COSGN00C`

How the 329 legacy files are covered:

| Covered by | Files |
|---|---|
| program units | 44 |
| units added in this run | 79 |
| earlier steps: layouts (copybooks) 62, screens (BMS) 21, samples 12 | 95 |
| exclusions: no behaviour | 100 |
| exclusions: scope decision or deviation (SORTTEST, ESDSRRDS, DEFCUST, RACF) | 4 |
| exclusions that say which units cover them (assembler, macros, DCLGEN) | 7 |

**Issues open for the pilot** (I18, following M43):

- #1 `data-cards` and #2 `prog-CBACT02C`;
- #15 `data-users` and #16 `prog-COSGN00C`.

The other 60 issues are `blocked`.

## 2. What had to be decided

**Units added** (`issues/decisions.json`, written by `issues/make_decisions.py`). Each issue says which oracle its test
must use. "Done" means the command shown below exits 0. For most units the command is
`tools/ci.sh && <the named test's failsafe report exists and is green>`. That check was tested on three reports: it
passed on a green report and failed on a missing one and on a failed one (`issues/evidence/acceptance-pattern.log`).

| Unit | # | Covers | Done when | Log |
|---|---|---|---|---|
| `loader-ims-database` | 47 | 2 DBDs, 4 PSBs, the IMS unload sample | `ImsRoundTripIT`: byte round trip and decoded fields | I2 |
| `loader-db2-sample-rows` | 46 | the 6 DDL files, the DB2 control cards, CREADB21 | `LegacySqlRowsIT`: V3 matches the DDL (FK included); the INSERTed rows are loaded | I3 |
| `loader-batch-metadata` | 43 | (F17) | `BatchMetadataIT`: matches the schema shipped with Spring Batch | I4 |
| `online-gateway` | 57 | 3 CSDs, CBADMCDJ | `TerminalGatewayIT`: routing from the CSD, COSGN00C replayed over HTTP | I5 |
| `ui-terminal` | 63 | (BMS already covered) | `destination/ui/check.sh`: 21 drawings, plus screens stated by scenarios | I6 |
| `online-queue-edges` | 62 | MQ CSD | `QueueEdgesIT`; waits for I14 | I7, I14 |
| `batch-job-runner` | 44 | 14 jobs, 2 procedures, REPROCT | `JobRunnerIT`: POSTTRAN and TRANREPT match their recordings; utility cases worked out by hand | I8 |
| `batch-external-edges` | 45 | FTPJCL, TXT2PDF1 | `ExternalEdgesIT` (PDF layout unresolved, S15) | I8 |
| `batch-dataset-jobs` | 58 | 15 jobs that define or refresh datasets | `DatasetJobsIT` | I8 |
| `batch-internal-reader` | 59 | INTRDRJ1/2 | `InternalReaderIT`: CORPT00C's JOBS queue runs TRANREPT | I9 |
| `batch-jobs-ims-db2` | 60 | 5 IMS jobs, 2 GSAM DBDs, MNTTRDB2, TRANEXTR | `ImsDb2JobsIT` | I8 |
| `batch-schedule` | 61 | 2 scheduler files, CLOSEFIL/OPENFIL, 4 scripts | `ScheduleIT`: 5 Control-M folders, CA7 triggers, timers off by default | I8 |
| `end-to-end` | 64 | - | `destination/end-to-end/run.sh` from a clean checkout; taken by an agent that took no other issue | I10 |

**Exclusions** (36 globs, 111 files):

| Kind | Files | Log |
|---|---|---|
| repository housekeeping (including 45 empty marker files) | 49 | I11 |
| documentation, licence, diagrams | 20 | I11 |
| platform build and upload, catalog listing, the REPRTEST test job | 19 | I12 |
| other copies of the data | 10 | S8, D11 |
| packaging for other runtimes (the zips) | 2 | I17 |
| scope decisions: SORTTEST, ESDSRRDS, DEFCUST | 3 | I12 |
| a deviation, stated as such: RACF | 1 | I13 |
| covered by the units of their callers or programs: assembler, macros, DCLGEN | 7 | I13 |

**Dependency added**: `data-authorizations` comes after `loader-ims-database` (I2).

**Council** (Codex gpt-6.1-sol, 280 s, 162,484 tokens, `issues/council/codex-answer.md`):

- It agreed with 2 of the 11 proposed units and 5 of the 11 exclusions.
- Every objection was checked on the sources. All were accepted except one (I1). The rejected one was the Java version:
  the prompt said 21 by mistake, and the approved stack is 25.
- What changed as a result:
  - 2 units added: Spring Batch metadata and the internal reader, from CORPT00C's JOBS queue.
  - The gateway now comes after the two menu programs, because a sign-on XCTLs to a menu.
  - LINK is done inside the caller's task.
  - The UI is checked against the drawings in their own convention (dots and underscores), not as first screens.
  - The scheduler unit models 5 Control-M folders, not 3.
  - The dataset jobs load the job's own input, not always the sample.
  - The IMS round trip must also check decoded fields.
  - RACF, SORTTEST, ESDSRRDS and DEFCUST are named as scope decisions or deviations.
  - The zips may hold outputs of runs.
  - `remote_refresh.sh` is covered by a unit instead of being excluded.

## 3. What is not there

**Units whose "done" rests on tests that do not exist yet.**

- Every added unit is closed by a test that its own agent writes (I16).
- The oracle is named in each issue. The pull request must list every assertion with the line of the oracle it comes
  from.
- These tests are still not independent of their author. Two things give some independence: the reviewer of each pull
  request, and `end-to-end`, which another agent writes.
- Tests written first by another model, as M30 did for the programs, would be a further step of the method. It was not
  taken here.
- The utility steps of the jobs (SORT, REPRO, IEBGENER) have no recording except the TRANREPT chain. That chain's sorted
  input was itself made by script (R12).
- **Data units**: the acceptance the rule gives them, `tools/ci.sh`, is green without any work. They are judged by the
  first program of their context (I21).

**What an agent can be held to.**

- 9 programs rest on recordings.
- 35 programs rest on 1144 scenarios read from the source, of which 977 can be run. These are "not verified by
  execution".
- Six programs have few runnable scenarios:

  | Program | Runnable / total scenarios |
  |---|---|
  | COBTUPDT | 0 / 21 |
  | PAUDBUNL | 0 / 15 |
  | DBUNLDGS | 2 / 8 |
  | PAUDBLOD | 2 / 18 |
  | CBPAUP0C | 3 / 26 |
  | COPAUA0C | 12 / 30 |

- For COBTUPDT and PAUDBUNL the gate is passed by any translation that runs at all. Their issues hold an agent to
  nothing runnable, and the review of their pull requests is the only check.
- CODATE01, COACCT01 and COPAUA0C cannot be translated faithfully until message identity is in the contract (I14). They
  stay `blocked` until then.

**Where two agents could still collide.**

- `destination/translated-programs.txt` is shared by every program issue. A conflict there is one line and can be
  resolved by keeping both lines (I22).
- `destination/lock/` can be rewritten by any agent that adds a dependency.
- `compose.yaml`, the parent pom and `conformance/` are changed only by the orchestration (I15).

**Defects found.**

- *In `issues.py`*:
  - Added units outside a context get the last stage (I19).
  - Data units get a vacuous acceptance (I21).
  - `render` repeats the acceptance of an added unit under "Tests".
  - The manifest has no wording for "covered by the unit of its caller", so such files appear as "excluded: COVERED
    BY ..." (I13).
- *In the template*: it sends every unit to `destination/<module>/CONTEXT.md`. The modules that are not contexts
  (loader, online, ui, batch, end-to-end) have none. The bodies of the added units say so.
- *In the cards*: DCLGEN includes are named without a path, and the two assembler routines are marked as not in the
  tree (I13).
- *In the contracts*: there is no message identity (I14).
- *In earlier outputs*: the runtime archives were not inventoried as references (I17).
- *Owed*:
  - the method change of I14;
  - the inventory of I17;
  - wiring the `manifest-completeness` gate to `issues.py manifest --verify` (I20).
- *In the run*: the first push was refused by GitHub because the commit carried a private author address. It was
  re-authored with the user's noreply address, with the user's permission.

## 4. Commands

```bash
I=.claude/skills/issues-2-java
python3 $I/scripts/issues.py plan --out issues --decisions issues/decisions.json      # units by rule (first run)
python3 issues/make_decisions.py                                                     # the decisions of this run
python3 $I/scripts/issues.py plan --out issues --decisions issues/decisions.json      # units with the decisions
python3 $I/scripts/issues.py manifest --out issues --decisions issues/decisions.json  # coverage of legacy/
python3 $I/scripts/issues.py render --out issues --template $I/references/issue-template.md
python3 $I/scripts/issues.py manifest --out issues --decisions issues/decisions.json --verify
python3 $I/scripts/issues.py publish --out issues --ready <id> [--ready <id> ...]     # publishes only new units
gh issue edit <number> --remove-label blocked --add-label ready                      # open one more issue
gh issue list --label ready                                                           # what an agent may take
gh issue list --label needs-attention                                                 # where agents stopped
```

The council: `codex exec -s read-only --skip-git-repo-check -o issues/council/codex-answer.md "$(cat issues/council/prompt.md)" < /dev/null`
(log in `issues/council/codex-run.log`). Nothing was installed or downloaded in this run. Duration and cost:
`issues/REPORT.md.metrics.json`.
