# Review of #28 `prog-COACTUPC`: pull request #167 not merged, sent back (conformance build red)

- **Before**: two stops reviewed (AUPR1/AUPR2, CALL CSUTLDTC, settled by #162; AUPR3/AUPR4, two scenarios, corrected by #164); their reviews are in this file's git history.
- **Checked**: `tools/queue.py review 28`: pull request #167, head `bfb09a6`, 17 files, 0 outside the unit, none protected; protected-paths green, tests-conformance-parity **red** (run 46864707704): steps 1 and 3 green (gate: COACTUPC 166 tests, 164 passed, 2 cannot be set up, 0 failed), step 2 `FAIL lock-manifest`, phase `maven-build` broken, 7 rules failed.
- **Reproduced**: `./conformance/check.sh` in a clone of the branch (`.agents/review-prog-COACTUPC`): `CsLkpCdyTest.the_three_tables_hold_exactly_the_values_of_the_copybook` fails on `LEGACY_DIR` unset; `accounts` FAILURE, the eight modules after it SKIPPED, so no resolved dependency list and `lock-manifest` fails with the build.
- **Cause**: a unit test reading the legacy; the conformance build runs unit tests in `build-tools` (`conformance/check.sh:53`, `-DskipITs`), with no legacy mount (`compose.yaml:161-166`). The other three legacy readers are ITs. The agent's quick run skips conformance; the full check caught it, as designed (M67): not a method defect.
- **Read**: the description in full; the diff where it points. No scenario id or expected value in `COACTUPC.java` (script over the 166 ids); forced answers go through the shared `AbendRoutine.at` hook as in other translations; decisions 1-9 stated with their cost (1 marked not verified on z/OS); code not specific to the unit already owed (UPR1, NW5-2, NW10-1).
- **Decided**: AUPR5, send back.
- **Done**: comment on #167 with the failure, the cause and what is owed; issue #28 relabelled `in-review` -> `needs-attention`, comment on #28; row AUPR5 in `decision-log.md`. The pull request's decisions are not copied yet (copied at merge).
- **Owed by the agent**: the copybook comparison as an IT (a failure, not a skip, without the copybook), shown red once; `./conformance/check.sh` or full `tools/ci.sh COACTUPC` before pushing.
- **Agent's runs**: 227.3 s, 1726.9 s, 175.8 s (`issues/metrics/prog-COACTUPC*.md.metrics.json` on the branch); tokens and cost attached after the workflow run.
- **Not run here**: the full `tools/ci.sh COACTUPC`; only the conformance step was repeated.
