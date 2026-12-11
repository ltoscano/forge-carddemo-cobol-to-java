# prog-CBACT03C (issue #3): metrics note

Outcome: **pull request opened**, acceptance command green. No stop, no general code written (proof of the pilot, M53).

- Translated: `legacy/app/cbl/CBACT03C.cbl` (178 lines) and `CVACT03Y.cpy` (8 lines of layout) into
  `destination/cards/src/main/java/org/carddemo/cards/batch/CBACT03C.java` (183 lines), registered in
  `destination/cards/src/main/resources/META-INF/services/org.carddemo.sharedcore.program.BatchProgram`;
  unit test `CBACT03CTest.java` (22 lines, 1 test) for the record layout.
- Built only on what was there: `IndexedFile`, `BatchParagraphs`, `RecordLayout` of the shared core,
  `CardFiles.cardXref` and `CardCrossReference` of the module. Shape follows `CBACT02C.java`.
- Gate: `CBACT03C: 2 tests, 2 passed, 0 cannot be set up, 0 failed`; `protected: 4 files changed, 0 of them protected`.
- Runs of `tools/ci.sh`: one on the untouched base (`ci: OK`, 5 min 20 s), two with the translation (`ci: OK`
  both, the second from a clean committed tree). Green at the first run: no iteration on the translation.
