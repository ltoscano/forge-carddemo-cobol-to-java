# prog-COTRTUPC (#13): stopped before translating

The run took the issue (`ready` to `in-progress`), checked its five dependencies (#11, #98, #85, #72, #120: all
closed) and the last run of the checks on `main` (success), cloned the repository into its own working copy and
read the issue, `destination/transaction-types/` (CONTEXT.md, `TransactionTypeTable`, `DclTransactionType` and
its integration test), the contracts of `org.carddemo.sharedcore.program`, the online pieces of the shared core,
the source `COTRTUPC.cbl` (1702 lines) with its copybooks, the scenarios (63) and their harness, the decisions the
issue names (D14, P8, I13, SA4, SA6, TTR1, SQ2, SQ9, TT2, TT6), and COCRDUPC, the translated program of the same
shape.

It stopped there: `1245-EDIT-NUM-REQD` uses `FUNCTION TEST-NUMVAL` (`COTRTUPC.cbl:934`), which the shared core
does not provide (`Functions` has TRIM, LENGTH, NUMVAL, NUMVAL-C), and COACTUPC needs it too
(`CSUTLDPY.cpy:126, 170`, performed from `COACTUPC.cbl:1480, 1492, 1505`). The skill and rule 4 of the issue say to
stop rather than write a local copy. The comment on the issue gives the lines and what would unblock it.

Nothing was written in `destination/`. Written that is not specific to this unit: nothing.
