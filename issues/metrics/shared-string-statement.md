# shared-string-statement (issue #120): note of the work

Unit `shared-string-statement`, context `shared-core`: the COBOL STRING statement once, in
`org.carddemo.sharedcore.codec.StringStatement`, and the seven translated programs that held a copy moved to it.

- Written: `destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/StringStatement.java` (100 lines),
  its test `StringStatementTest` (6 tests), and its COBOL reference under
  `destination/shared-core/src/test/resources/string/` (`STRINGS.cbl`, 52 inputs in eight shapes, `output.txt`
  produced by GnuCOBOL 3.2 in the reference image, `README.md` with the command).
- Moved to it: the 12 STRING statements of COADM01C (3), CODATE01 (2), COMEN01C (3), COUSR01C, COUSR02C, COUSR03C and
  COCRDUPC (1 each); the private helpers `Comen01c.delimitedBy` and `Codate01.string` are gone. No test changed.
- Proof: with four faults put in the class and two in the expected output, the 6 tests failed (6 of 6), then the
  files were restored. Quick run of `shared-core`: `ci: QUICK OK`, the seven programs green in the gate. The full
  acceptance command was run once on the final commit (result in the pull request). `tools/protected_paths.py`:
  13 files changed, 0 protected.
- Seen in the legacy, for the unit of COPAUA0C: its pointer `WS-RESP-LENGTH` (VALUE 1) and `W02-PUT-BUFFER` are never
  reset between the up to 500 messages one task processes (`COPAUA0C.cbl:46`, `:108`, `:326-339`, `:722-731`).
- Environment: the reference image `carddemo-cobol-reference:local` was present; nothing installed or downloaded.
- Decisions: in the pull request (S1 to S6).
