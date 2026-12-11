# prog-COTRN01C (issue #31): pull request opened

Translation of COTRN01C (`legacy/app/cbl/COTRN01C.cbl`, 330 lines, online, transaction CT01, map COTRN1A) into
`destination/transactions/src/main/java/org/carddemo/transactions/programs/Cotrn01c.java` (351 lines), registered by
`destination/transactions/src/main/resources/META-INF/carddemo/programs/COTRN01C`, with the empty marker
`destination/translated/COTRN01C`.

Quick run on the committed branch (`tools/ci.sh --quick transactions COTRN01C`): `gate: COTRN01C: 20 tests, 19 passed,
1 cannot be set up, 0 failed`, `ci: QUICK OK`. The scenario that cannot be set up is the one the issue excuses
(`record-has-invalid-amount-bytes`, a platform trap on invalid numeric bytes). Protected paths: 3 files changed, 0
protected. The full acceptance run (`tools/ci.sh COTRN01C`) is left to the checks of the pull request, as the skill says.

The translation follows the shape of `Cousr03c` (users), the closest earlier program (view a record by key with READ
UPDATE). Decisions (forced RECEIVE area applied on NORMAL too, LOW-VALUES numeric fields of the master) are in the pull
request. Nothing written that is not specific to the unit.

Not measured here: tokens and cost (attached from the transcript after the run).
