# prog-CBIMPORT (#41): stopped

CBIMPORT (487 lines, batch) translated in
`destination/export-import/src/main/java/org/carddemo/exportimport/batch/CBIMPORT.java`, with the five readings of
EXPORT-RECORD-DATA in `ExportRecordData.java` beside it and unit tests in `ExportRecordDataTest.java`; registered by
`META-INF/carddemo/programs/CBIMPORT`. Not added to `destination/translated/`: one runnable scenario fails.

Quick run (`tools/ci.sh --quick export-import CBIMPORT`): 24 scenarios, 21 passed, 2 cannot be set up (excused by
the issue: ERROUT has no field layout), 1 failed: `first-entry-empty-input-replaces-output`. The scenario states
`"operation": "DELETE"` for the CUSTOUT and ACCTOUT records it gives, because `OPEN OUTPUT` empties the files
(`legacy/app/cbl/CBIMPORT.cbl:205`, `:212`); the translation empties them (`SequentialFile.open(OUTPUT)`). The
harness, for a sequential file, ignores the operation and requires a record with those fields to be there
(`destination/parity-tests/src/test/java/org/carddemo/paritytests/ScenarioHarness.java:876-882`, the `SeqFile`
branch of `compareDataChanges`), so it reports "CUSTOUT: no record written with {CUST-ID=999999999}". Experiment, not
committed, reverted: with that branch reading DELETE as "no such record" (`op.equals("DELETE") ? found : !found`, as
the `SqlTable` branch does) and `destination/translated/CBIMPORT` added, the same translation, unchanged, gave
`gate: CBIMPORT: 24 tests, 22 passed, 2 cannot be set up, 0 failed` and `ci: QUICK OK`.

Stop rule: the test that judges the unit is wrong against the source and the scenario, and
`destination/parity-tests/` is protected.

First two quick runs failed in `ExportFilesIT` (data unit #40, not touched) with `Connect timed out` to the test
database while other agents' builds ran; the third run passed step 1.

Decisions taken (for the pull request when the unit resumes): CBI1 argument-less `CALL 'CEE3ABD'` as
`platform().abend(0, 0)`; CBI2 the five readings of CVEXPORT as a class of the module (`ExportRecordData`); CBI3 MOVE
of a numeric source that holds no number (bytes for zoned to zoned, UNPK layout for packed to zoned); CBI4 INITIALIZE
of the output records not written out (every named field is moved after it, FILLER keeps LOW-VALUES); CBI5 each
`FUNCTION CURRENT-DATE` read again, as the source does. Details in the comment on #41.
