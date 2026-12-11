# shared-online-abend-keys (issue #85): note of the work

Unit `shared-online-abend-keys`, context `shared-core`. No program translated; COCRDSLC switched to the shared pieces.

- Written: `CcWorkArea`, `AbendData`, `AbendRoutine` moved from `cards/.../online/pathfinder/` to
  `org.carddemo.sharedcore.online` (with the twelve PFK 88 levels and the three forms of ABEND-ROUTINE);
  `SymbolicMap.csSetAty` (CSSETATY); `Functions.trim`, `length`, `numval`, `numvalC`. Tests: `AbendAndKeysTest`
  (the nine tests of the pathfinder, moved, plus three), `FunctionsReferenceTest` (5 tests over 87 COBOL results).
- Expected values of the functions: `shared-core/src/test/resources/functions/FUNCS.cbl` run with GnuCOBOL 3.2 in the
  image of the service `cobol-reference` (command in the README there and in the pull request). Two runs were
  needed: the first applied LENGTH to a reference modification, which GnuCOBOL answers with the length of the whole
  field (recorded in the README, decision SA4).
- Proof that the tests can fail: 12 mutations of the code, one at a time, in the test container; 11 red at once, one
  (trailing zero decimals of NUMVAL) green, so an assertion was added and the mutation run again: red. Restored: green.
- Commands run: `tools/ci.sh` on the branch before committing (ci: OK); `mvn -pl shared-core test` in the test
  container for the new tests and the mutations; `tools/ci.sh COCRDSLC` plus the `ls` of the acceptance command, and
  `tools/protected_paths.py --base origin/main`, on the committed branch with a clean `git status` (both exit 0).
- Not clean: the baseline `tools/ci.sh` ran while files were already being edited in the same working copy, so it is
  not a proof that `main` was green by itself; the acceptance run on the committed branch is. The phase mark "3/6"
  was written after the code had been written (reading and writing overlapped).
- Decisions: in the pull request (SA1 to SA9), to be copied into `decision-log.md` by whoever merges.
