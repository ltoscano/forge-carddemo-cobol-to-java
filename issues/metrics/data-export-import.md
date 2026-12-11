# data-export-import (issue #40): note of the work

Unit `data-export-import`, context `export-import`: data access of AWS.M2.CARDDEMO.EXPORT.DATA on the table
`export_import.export` of the loader. No program translated; the context offers no interface to other contexts.

- Written: `destination/export-import/src/main/java/org/carddemo/exportimport/data/` (`ExportRecord`, `ExportFiles`),
  the integration test `ExportFilesIT`, the POM of the module (spring-jdbc; test dependencies; failsafe), and
  `destination/lock/maven-dependencies.txt` rewritten by `./conformance/check.sh --write-lock lock-manifest` (only
  lines of export-import changed, all of them test scope).
- The six other datasets of the context (ACCTOUT, CUSTOUT, XREFOUT, TRNXOUT, CARDOUT, ERROUT) are sequential files of
  CBIMPORT: they have no table and are opened through `SequentialFile` of the shared core; nothing was written for them.
- Proof: 9 integration tests against PostgreSQL (the shared `ProductDatabase`), all green; with one expected value
  changed in each, 9 of 9 failed (mutation run, then restored).
- Nothing written that is not specific to this unit.
- Decisions: in the pull request (X1 to X4).
