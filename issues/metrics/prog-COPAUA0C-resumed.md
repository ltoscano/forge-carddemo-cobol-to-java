# prog-COPAUA0C (issue #55): note of the resumed run

The first run stopped on 5 runnable scenarios (note `prog-COPAUA0C.md`, comment on #55). Review AAR1 found a defect
of what judges the unit, in three items (AAR2-AAR4); pull request #165 restated the scenarios (AAR5) and #55 was
released with "May go on". This run did only what was left.

- Merged `origin/main` into the branch: no conflict; the translation (`COPAUA0C.java`, 943 lines) is unchanged.
- Added the marker `destination/translated/COPAUA0C`.
- First quick run: every online program failed with `Provider org.carddemo.transactions.programs.Csutldtc not
  found`. Cause: build output left in the clone's ignored `target/` by the first run. #160 moved CSUTLDTC to the
  shared core and deleted `destination/transactions/src/main/resources/META-INF/services/...OnlineProgram`, but the
  copy in `destination/transactions/target/classes/` stayed (Maven does not delete stale resources). Not a defect
  of the branch: a clean checkout has no `target/`. Removed `destination/*/target` in the clone and ran again.
- Second quick run, `tools/ci.sh --quick authorizations COPAUA0C`: `COPAUA0C: 30 tests, 19 passed, 11 cannot be set
  up, 0 failed`; `44 programs, 37 translated (720 tests passed), 7 not translated; 0 problems`; `ci: QUICK OK`.
- `python3 tools/protected_paths.py --base origin/main`: `5 files changed, 0 of them protected`.
- Lesson for whoever resumes a branch in an old clone: clear `destination/*/target` after merging main, or a
  file deleted on main survives in the build output.
