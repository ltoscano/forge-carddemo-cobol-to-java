# prog-CBACT01C (issue #24): metrics note

Outcome: **pull request opened**, quick run green; the checks of the pull request run the acceptance in full.
No stop, no general code written.

- Translated: `legacy/app/cbl/CBACT01C.cbl` (430 lines), its copybooks `CVACT01Y.cpy` (ACCOUNT-RECORD) and
  `CODATECN.cpy` (CODATECN-REC), and the assembler routine it calls, `legacy/app/asm/COBDATFT.asm` (84 lines; decision
  I13: covered by CBACT01C), into `destination/accounts/src/main/java/org/carddemo/accounts/batch/CBACT01C.java`
  (485 lines) and `COBDATFT.java` (89 lines). Registered by
  `destination/accounts/src/main/resources/META-INF/carddemo/programs/CBACT01C` (M72). Unit tests: `CBACT01CTest.java`
  (2 tests) and `COBDATFTTest.java` (4 tests). Empty marker `destination/translated/CBACT01C`.
- Built only on what was there: `IndexedFile`, `SequentialFile` (fixed and variable with RDW), `BatchParagraphs`,
  `RecordLayout` (`CVACT01Y:ACCOUNT-RECORD`, `CBACT01C:OUT-ACCT-REC`, `CBACT01C:ARR-ARRAY-REC`, `CBACT01C:VBRC-REC1`,
  `CBACT01C:VBRC-REC2`), `Text`, `CodePage`, `Display` of the shared core; `AccountFiles.acctData` and `Account` of
  the module (#21). Shape follows `CBCUS01C.java` of the same module.
- Gate: `CBACT01C: 2 tests, 2 passed, 0 cannot be set up, 0 failed`; `protected: 6 files changed, 0 of them protected`.
- Runs of `tools/ci.sh --quick accounts CBACT01C`: three. The first failed on a defect of mine (a static constant
  used before its initialisation: `ExceptionInInitializerError`) and on the missing marker; the second, after moving
  the constant, green (both cases); the third, from a clean committed tree, `ci: QUICK OK`. No change was needed to
  make the recorded outputs match: OUTFILE, ARRYFILE and VBRCFILE agreed at the first run that loaded the class.
- The full `tools/ci.sh` was not run locally (the checks of the pull request run it).
