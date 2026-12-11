# prog-COBTUPDT (issue #12): metrics note

Outcome: **pull request opened**, quick run green; the checks of the pull request run the acceptance in full.
No stop, no general code written.

- Translated: `legacy/app/app-transaction-type-db2/cbl/COBTUPDT.cbl` (237 lines, no copybook; `DCLTRTYP` is
  included but none of its fields is used) into
  `destination/transaction-types/src/main/java/org/carddemo/transactiontypes/batch/COBTUPDT.java` (236 lines),
  registered by `src/main/resources/META-INF/carddemo/programs/COBTUPDT`; empty marker
  `destination/translated/COBTUPDT`.
- Built only on what was there: `SequentialFile.fixed(step, "INPFILE", 53)` (TT7), `StringStatement`,
  `NumericEdit` (`----9`), `ExecSql` and `StepUnitOfWork` (SQ1) of the shared core; `TransactionTypeTable` of the
  module (#11).
- Tests: the 21 scenarios cannot be set up by the harness (INPFILE has no field layout, D8): gate
  `COBTUPDT: 21 tests, 0 passed, 21 cannot be set up, 0 failed`. So the program is judged by an integration test
  of its own on the real database, `COBTUPDTIT` (12 tests, 304 lines), expected values from the source with the
  lines cited. Shown failing: one mutation run (message tail cleared before STRING; RETURN-CODE reset after -911)
  made exactly the two tests that cover them red, then the source was restored.
- Runs of `tools/ci.sh --quick transaction-types COBTUPDT`: three (green; the mutation run, red as intended; green
  from a clean committed tree). Green at the first run: no iteration on the translation.
- `python3 tools/protected_paths.py --base origin/main`: `protected: 4 files changed, 0 of them protected`.
- The full `tools/ci.sh` was not run locally (the checks of the pull request run it).
