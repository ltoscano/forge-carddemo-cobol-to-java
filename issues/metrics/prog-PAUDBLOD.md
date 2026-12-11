# prog-PAUDBLOD (issue #52)

Translated PAUDBLOD (`legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL`, 369 lines, batch) into
`destination/authorizations/src/main/java/org/carddemo/authorizations/batch/PAUDBLOD.java`, in the shape of the
earlier translation of PAUDBUNL in the same module; registered by
`src/main/resources/META-INF/carddemo/programs/PAUDBLOD`; `destination/translated/PAUDBLOD` added.

- Data access: `Dbpautp0.batch(..., Psb.PSBPAUTB, ...)` (ISRT PAUTSUM0, GU PAUTSUM0 by ACCNTID, ISRT PAUTDTL1);
  files: the shared core's `SequentialFile`. Nothing written outside the unit.
- Quick run `tools/ci.sh --quick authorizations PAUDBLOD` on the committed branch: `ci: QUICK OK`; gate
  `PAUDBLOD: 18 tests, 3 passed, 15 cannot be set up, 0 failed` (the 15 are excused by the issue: INFILE2 has
  no field layout, D5; two need a platform condition).
- `tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected.
- The full acceptance (`tools/ci.sh PAUDBLOD`) is run by the checks of the pull request.
