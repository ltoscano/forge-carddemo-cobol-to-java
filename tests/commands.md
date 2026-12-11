# Commands of the step `parity-tests-2-java`

Every command run by the step, from `experiment-03/`, with its last line. Long outputs are in the files named.

| # | Command | Last line |
|---|---|---|
| 1 | `python3 .claude/skills/legacy-references/scripts/reference.py coverage --legacy legacy --out references` | `coverage: 9 sources with a reference; 1549 statements, 786 run by legacy data, 442 only by constructed cases, 321 not run; 10 programs without a reference by execution; 0 statements or programs with no reason given` (exit 0) |
| 2 | `python3 .claude/skills/data-2-java/scripts/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json --cards program-cards --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json --verify` | `verify: stores.json matches the inputs and the decisions` (exit 0) |
| 3 | `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py prompts --legacy legacy --cards program-cards --screens data/screens --references references --template .claude/skills/parity-tests-2-java/references/prompt-template.md --out tests` | `prompts: 35 programs without a reference by execution (25 online) -> tests/scenarios/<PROGRAM>/prompt.md; 9 programs have reference cases and get none` |
| 4 | (background) `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py ask --out tests --all --parallel 8 < /dev/null` | see `tests/ask-round1.log` |
| 5 | (background) council on the contracts: `codex exec -s read-only --skip-git-repo-check -o tests/council/codex-answer.md "$(cat tests/council/prompt.md)" < /dev/null` | `exit 0 seconds 152` (`tests/council/codex-run.log`) |
| 6 | `python3 .claude/skills/foundation-2-java/scripts/modules.py scaffold --contexts bounded-contexts/contexts.json --stack foundation/stack.json --out destination` (after adding `parity-tests` to `extra_modules`; the parent POM's module list edited by hand, as scaffold never overwrites it) | `scaffold: 14 modules (8 contexts); 2 files created, existing files left as they are -> destination` |
| 7 | `python3 .claude/skills/foundation-2-java/scripts/modules.py check --contexts bounded-contexts/contexts.json --stack foundation/stack.json --out destination` | `modules: 14 modules, 56 dependencies between them checked; failures 0` |
| 8 | `cd destination && docker compose --profile test run --rm -T test mvn -B -ntp -pl parity-tests -am verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=ReferenceHarnessProofIT -Dfailsafe.failIfNoSpecifiedTests=false` (5th run, after the fixes of the run) | `Tests run: 53, Failures: 0, Errors: 0, Skipped: 0` / `BUILD SUCCESS` (`tests/proof-reference-harness.log`) |
| 9 | `cd destination && docker compose --profile test run --rm -T test mvn -B -ntp -pl parity-tests -am verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=ReferenceCasesParity -Dfailsafe.failIfNoSpecifiedTests=false` | `Tests run: 43, Failures: 43, Errors: 0, Skipped: 0` (`tests/run-reference-parity.log`) |
| 10 | `python3 tests/classify-failures.py destination/parity-tests/target/failsafe-reports/TEST-org.carddemo.paritytests.ReferenceCasesParity.xml` | `tests 43; red: not translated yet 43` |
| 11 | `cd destination && ./conformance/check.sh --write-lock` | `conformance: lock/maven-dependencies.txt rewritten: review the diff` (82 lines added, all of module parity-tests; nothing else changed) |
| 12 | `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py check ... --out tests` (round 1) | crashed: `AttributeError: 'list' object has no attribute 'get'` on COPAUS1C (`tests/check-round1.log`) |
| 13 | the same check on a scratch copy of the answers without COPAUS1C | `check: 34 programs, 1082 scenarios, 129 problems` (`tests/check-round1-without-COPAUS1C.log`) |
| 14 | (background) `scenarios.py ask --out tests --program <P> ... --parallel 8 < /dev/null` for the 10 programs of `tests/round2-programs.txt` | see `tests/ask-round2.log` |
| 15 | planted errors in a scratch copy of COUSR01C (a field name, an evidence line), then `scenarios.py check` on it | `check: 1 programs, 16 scenarios, 2 problems`, exit 1 (`tests/planted-check.log`) |
| 16 | `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py check ... --out tests` (after round 2) | `check: 35 programs, 1127 scenarios, 25 problems` (DBUNLDGS 6, PAUDBLOD 19; `tests/check-round2.log`) |
| 17 | `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py coverage --legacy legacy --cards program-cards --out tests` (first) | `coverage: 35 programs with scenarios, 1127 scenarios; 497 of 534 paragraphs cited; 0 programs with no scenario; 37 paragraphs or programs with no reason given` |
| 18 | (background) `scenarios.py ask --out tests/coverage-round --all --parallel 8 < /dev/null` (new scenarios only, for the paragraphs outcomes pass through) | see `tests/ask-coverage-round.log` |
| 19 | merge of the 17 new scenarios of the coverage round into `tests/scenarios/<P>/scenarios.json` (appended, key `asked_in`; P11) | `merged 17` |
| 20 | `scenarios.py check ... --out tests` (final) | `check: 35 programs, 1144 scenarios, 25 problems` (DBUNLDGS, PAUDBLOD: IMS names, after the second answer; `tests/check-final.log`) |
| 21 | `scenarios.py coverage --legacy legacy --cards program-cards --out tests` (final, after `tests/not-tested.json`) | see the next line |
| 22 | `python3 tests/sample.py tests`; seven + two blind readers (Claude subagents, `tests/review/reader-prompt.md`); `python3 tests/compare-readings.py tests`; `python3 tests/review/render.py` | `sample: 136 scenarios of 35 programs`; `compare: 136 readings, 94 agree on every item both state, 42 differ; 1503 items compared`; `review: {'agrees': 131, 'not decided by the reader': 3, 'disagrees': 2} 25 unusable` |
| 23 | `cd destination && docker compose --profile test run --rm -T test mvn ... -Dit.test=ScenarioHarnessProofIT` (5th run, after the fixes of P9, P10) | `Tests run: 405, Failures: 0, Errors: 0, Skipped: 0` |
| 24 | `... -Dit.test='*Parity'` | `Tests run: 1187, Failures: 1187, Errors: 0, Skipped: 0`; `classify-failures.py`: 43 and 1144 red, `not translated yet` |
| 25 | `tests/clean-run.sh` (3rd run; the 1st failed on the module order, the 2nd on two JDBC connections, P14) | see `tests/clean-run.log` and section 4 of the report |

## Completion run (2026-11-29, `parity-tests-2-java-completion`)

| # | Command | Last line |
|---|---|---|
| C1 | `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py check --legacy legacy --cards program-cards --screens-json data/screens.json --stores data/stores.json --out tests` (before the rewrite) | `check: 35 programs, 1144 scenarios, 535 problems; 96 scenarios depend on a condition of the platform and cannot be run; 109 state an expected output in a shape the format does not define` (`tests/completion-check-before.log`) |
| C2 | (background) `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py normalize --template .claude/skills/parity-tests-2-java/references/normalize-template.md --out tests --all < /dev/null` | `normalize: 35 programs, 4 failed; 2097635 tokens and 14042 s in all` (`tests/normalize-round1.log`) |
| C3 | (in parallel with C2) `codex exec -s read-only --skip-git-repo-check -o tests/completion-council/codex-answer.md "$(cat tests/completion-council/prompt.md)" < /dev/null` (council on PC1-PC4) | exit 0, 153 s, 121,788 tokens |
| C4 | `scenarios.py check ...` (after the first rewrite) | `check: 35 programs, 1144 scenarios, 177 problems; 130 scenarios depend on a condition of the platform` (`tests/completion-check-round1.log`) |
| C5 | (background) `python3 tests/normalize-again.py tests .claude/skills/parity-tests-2-java/references/normalize-template.md CBSTM03A COACTUPC COACTVWC COBTUPDT COCRDUPC COPAUA0C COPAUS0C COPAUS1C CORPT00C COTRN00C COTRN02C DBUNLDGS < /dev/null` (second rewrite, PC5) | see `tests/normalize-round2.log` |
| C6 | `python3 tests/normalize-again.py ...` (result of C5) | `normalize-again: 12 programs, 3 failed; 935089 tokens and 6660 s in all` |
| C7 | `scenarios.py check ...` (after the second rewrite) | `check: 35 programs, 1144 scenarios, 32 problems; 130 scenarios depend on a condition of the platform` (`tests/completion-check-round2.log`) |
| C8 | `cd destination && docker compose --profile test run --rm -T test mvn -B -ntp verify -pl parity-tests -am -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false -Dit.test=ScenarioHarnessProofIT` (last of several runs while the harness was extended; earlier ones found the defects of PC7) | `Tests run: 915, Failures: 0, Errors: 0, Skipped: 0` (`tests/completion-proof.log`) |
| C9 | `scenarios.py coverage --legacy legacy --cards program-cards --out tests` | `coverage: 35 programs with scenarios, 1144 scenarios; 513 of 522 paragraphs cited; 0 programs with no scenario; 0 paragraphs or programs with no reason given` |
| C10 | `bash tests/clean-run.sh > tests/completion-clean-run.log` | every step as planned; `Tests run: 1187, Failures: 1187`; 43 and 1144 red, `not translated yet` (section 3 of `tests/COMPLETION.md`) |

## Second completion run (2026-11-29)

- D1: `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py check --legacy legacy --cards program-cards --screens-json data/screens.json --stores data/stores.json --out tests` -> `tests/completion2-check-before.log`
- D2: `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py normalize --template .claude/skills/parity-tests-2-java/references/normalize-template.md --out tests --all --parallel 8 < /dev/null` -> `tests/completion2-normalize-round1.log`
- D3: second pass of D2, the same command, for what was left -> `tests/completion2-normalize-round2.log` (`0 tokens`: nothing to rewrite)
- D4: the harness proofs, after the fixes PC8 and PC9: `cd destination && docker compose --profile test run --rm -T test mvn -B -ntp verify -pl parity-tests -am -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dfailsafe.failIfNoSpecifiedTests=false -Dit.test=ScenarioHarnessProofIT` -> `Tests run: 991, Failures: 0, Errors: 0, Skipped: 0` (`tests/completion2-proof.log`)
- D5: `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py coverage --legacy legacy --cards program-cards --out tests` -> `tests/completion2-coverage.log`
- D6: `bash tests/clean-run.sh` (unchanged) -> `tests/completion2-clean-run.log`; then `cp destination/parity-tests/target/cannot-set-up.json tests/cannot-set-up.json` (the list of the first completion kept as `tests/cannot-set-up.before-completion-2.json`)

## Review round (2026-12-03, after the adversarial review, issues #208, #210, #216 to #219)

| # | Command | Result |
| --- | --- | --- |
| R1 | `tests/review-round/scenarios/<P>/prompt.md` for COACTUPC, COTRTLIC, CODATE01, COUSR02C: the prompt of the first round plus a section "Only for this request: behaviours no scenario judges" (written by the orchestration session from `adversarial-review/<P>/review.json`) | 4 prompts |
| R2 | (background) `python3 .claude/skills/parity-tests-2-java/scripts/scenarios.py ask --out tests/review-round --all --parallel 4 < /dev/null` | `ask: 4 programs, 0 failed; 483448 tokens and 1913 s in all` (`tests/ask-review-round.log`) |
| R3 | the 73 new scenarios appended to `tests/scenarios/<P>/scenarios.json` (key `asked_in: review-round`), then `scenarios.py check ...` and `scenarios.py defaults ...` | `check: 35 programs, 1217 scenarios, 20 problems` (none of the four programs; `tests/check-review-round.log`); `defaults: ... 393 values added` (COTRTLIC) |
| R4 | `tools/ci.sh --quick parity-tests COACTUPC COTRTLIC CODATE01 COUSR02C` | 72 of the 73 pass; `COTRTLIC/update-deadlock-formatted-diagnostic-is-truncated` fails and is left out of the judged file (decision M100, issue #227): 1216 scenarios |
| R5 | the 12 breaks of `adversarial-review/<P>/review.json` put back one at a time, `tools/ci.sh --quick <module> <P>` | 11 fail a scenario of the program; break 1 of COACTUPC does not, until the harness keeps the fields a later row does not name (`ScenarioData.stored`), then 12 of 12 |
| R6 | `tools/ci.sh --quick parity-tests COACTUPC COTRTLIC CODATE01 COUSR02C` (final; `tests/cannot-set-up.json` copied from the proof) | `Tests run: 1201, Failures: 0` (proofs); `gate: 44 programs, 44 translated (1148 tests passed), 0 not translated; 0 problems`; 1216 scenarios, 128 cannot be set up |
