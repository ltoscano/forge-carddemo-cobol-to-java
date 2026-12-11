# prog-COTRN02C (issue #39): pull request opened

Translation of COTRN02C (`legacy/app/cbl/COTRN02C.cbl`, 783 lines, online, transaction CT02, map COTRN2A) into
`destination/transactions/src/main/java/org/carddemo/transactions/programs/Cotrn02c.java` (881 lines), registered by
`destination/transactions/src/main/resources/META-INF/carddemo/programs/COTRN02C`, with the empty marker
`destination/translated/COTRN02C`.

Quick run on the committed branch (`tools/ci.sh --quick transactions COTRN02C`): `gate: COTRN02C: 52 tests, 52 passed,
0 cannot be set up, 0 failed`, `ci: QUICK OK`; green at the first run. Protected paths: 3 files changed, 0 protected.
The full acceptance run (`tools/ci.sh COTRN02C`) is left to the checks of the pull request, as the skill says.

The translation follows the shape of `Cotrn00c` (STARTBR / READPREV / ENDBR on TRANSACT, forced answers) and of
`Corpt00c` (the CALL of CSUTLDTC, now in the shared core); the card cross-reference is read through the `api` of
cards (`CardCrossReferences.online`). Decisions are in the pull request. Nothing written that is not specific to the
unit (the CSUTLDTC call wrapper follows the private one of `Corpt00c`; CORPT00C and COTRN02C are its only callers).

Not measured here: tokens and cost (attached from the transcript after the run).
