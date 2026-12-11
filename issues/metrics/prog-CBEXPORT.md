# prog-CBEXPORT (#42): pull request opened

CBEXPORT (582 lines, batch) translated in
`destination/export-import/src/main/java/org/carddemo/exportimport/batch/CBEXPORT.java` (646 lines), paragraph by
paragraph, on the five readings of `ExportRecordData` (CBI2) and the `api` browses of accounts, cards and transactions
declared with `IndexedFile.sequentialInput` (AIR1); EXPFILE through `ExportFiles.exportData` and `ExportRecord` (X2).
Registered by `META-INF/carddemo/programs/CBEXPORT`; `destination/translated/CBEXPORT` added. Unit tests:
`CbexportRecordTest` (7 tests, expected bytes worked out by hand from `CVEXPORT.cpy`).

Quick run (`tools/ci.sh --quick export-import CBEXPORT`) on the committed, clean branch: `gate: CBEXPORT: 19 tests,
17 passed, 2 cannot be set up, 0 failed`, `ci: QUICK OK`. The two that cannot be set up are excused by the issue
(EXPORT-TIMESTAMP(1:22) is not a field of the layout); the unit tests cover the record images they would check.
`tools/protected_paths.py --base origin/main`: 4 files changed, 0 protected. The first quick run, before the marker
was added, failed only on "translated but not listed in translated".

Decisions (in the pull request): CBX1 the 4 bytes of the timestamp STRING does not write are LOW-VALUES (RA3); CBX2 a
LOW-VALUES numeric field of the transaction master (null, D15) gives X'00' in every byte of its target; CBX3 the
argument-less CEE3ABD as `platform().abend(0, 0)` (as CBI1); CBX4 the MOVEs of each reading as static methods of the
program, so a unit test can check the image; CBX5 ACCEPT FROM DATE / FROM TIME read the clock of the step, once each,
inline. Nothing written that is not specific to the unit.
