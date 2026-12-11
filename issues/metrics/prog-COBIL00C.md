# prog-COBIL00C (issue #33): pull request opened

Translation of COBIL00C (`legacy/app/cbl/COBIL00C.cbl`, 572 lines, online, transaction CB00, map COBIL0A) into
`destination/transactions/src/main/java/org/carddemo/transactions/programs/Cobil00c.java` (695 lines), registered by
`destination/transactions/src/main/resources/META-INF/carddemo/programs/COBIL00C`, with the empty marker
`destination/translated/COBIL00C`.

Quick run on the committed branch (`tools/ci.sh --quick transactions COBIL00C`): `gate: COBIL00C: 30 tests, 30 passed,
0 cannot be set up, 0 failed`, `ci: QUICK OK`. The first quick run, before the marker was added, already had the 30
scenarios green and failed only on "translated but not listed in translated". Protected paths: 3 files changed, 0
protected. The full acceptance run (`tools/ci.sh COBIL00C`) is left to the checks of the pull request, as the skill says.

The translation follows the shape of `Cotrn01c` and, for the browse, `Cotrn00c` (same module). ACCTDAT is read through
`Accounts` and rewritten through `AccountBalancePostings.postPayment` of context accounts; CXACAIX through
`CardCrossReferences.readFirstByAccountId` of context cards; TRANSACT through `TransactionFiles`. The decisions (key
that is not 11 digits, TRAN-ID that is not 16 digits, ENDBR announced, timestamp by reference modification) are in the
pull request. Nothing written that is not specific to the unit.

Not measured here: tokens and cost (attached from the transcript after the run).
