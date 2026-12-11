# prog-CBCUS01C (issue #22): metrics note

Outcome: **pull request opened**, quick run green; the checks of the pull request run the acceptance in full.
No stop, no general code written.

- Translated: `legacy/app/cbl/CBCUS01C.cbl` (178 lines) and `CVCUS01Y.cpy` (CUSTOMER-RECORD, 500 bytes) into
  `destination/accounts/src/main/java/org/carddemo/accounts/batch/CBCUS01C.java` (197 lines), registered in
  `destination/accounts/src/main/resources/META-INF/services/org.carddemo.sharedcore.program.BatchProgram` (new
  file: first batch program of the module); unit test `CBCUS01CTest.java` (31 lines, 1 test) for the record layout;
  empty marker `destination/translated/CBCUS01C`.
- Built only on what was there: `IndexedFile`, `BatchParagraphs` (which already names Z-DISPLAY-IO-STATUS and
  Z-ABEND-PROGRAM of CBCUS01C), `RecordLayout` (`CVCUS01Y:CUSTOMER-RECORD`) of the shared core;
  `AccountFiles.custData` and `Customer` of the module (#21). Shape follows `CBACT03C.java` of module cards.
- Gate: `CBCUS01C: 2 tests, 2 passed, 0 cannot be set up, 0 failed`; `protected: 4 files changed, 0 of them protected`.
- Runs of `tools/ci.sh --quick accounts CBCUS01C`: two. The first had both tests green and one gate problem (the
  marker `destination/translated/CBCUS01C` not added yet, as step 4 adds it); the second, from a clean committed
  tree, `ci: QUICK OK`. Green at the first run: no iteration on the translation.
- The full `tools/ci.sh` was not run locally (the checks of the pull request run it).
