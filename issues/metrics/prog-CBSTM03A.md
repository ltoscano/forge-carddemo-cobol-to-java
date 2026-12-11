# prog-CBSTM03A (issue #26): translated, pull request opened

- Taken from `ready`; dependencies #21, #23, #71, #120 closed; `main` green (run on `dc23265`; later commits documents
  and method only).
- Read: `legacy/app/cbl/CBSTM03A.CBL` (924 lines) and its four copybooks (COSTM01, CUSTREC, CVACT01Y, CVACT03Y),
  `destination/accounts/CONTEXT.md`, the contracts of `sharedcore/program/`, `CBSTM03B.java`, `SequentialFile`,
  `StringStatement`, `NumericEdit`, `Comparators`, the 23 scenarios and `ScenarioHarness`, decision rows M26, C6, S9,
  D1, D3, D4, R4, PC10, BF2, AR2, RAR1, SB1, SB3, SBR2, SBR3, the comment of AR2 on the issue.
- Wrote `CBSTM03A.java` (one class, paragraph by paragraph), its registration, `destination/translated/CBSTM03A`, and
  `CBSTM03AIT` (4 integration tests on the real database for the two text outputs, which the scenario harness cannot
  read back). Nothing outside `destination/accounts/` and `destination/translated/`.
- Quick run `tools/ci.sh --quick accounts CBSTM03A`, twice, on the clean commit and after merging `origin/main`:
  QUICK OK; gate CBSTM03A 23 tests, 13 passed, 10 cannot be set up, 0 failed. Protected paths: 4 files, 0 protected.
- Not run by me: the full `tools/ci.sh CBSTM03A` (the checks of the pull request run it) and the conformance checks.
- Decisions taken (in the pull request): TIOT walk without control blocks; CALL CBSTM03B and its forced return codes;
  CEE3ABD without arguments; output files without FILE STATUS; the table addressed as COBOL addresses it.
