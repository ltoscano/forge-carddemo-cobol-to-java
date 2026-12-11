# prog-COTRTUPC (#13): resumed after #141, translated

The earlier run stopped before translating because `FUNCTION TEST-NUMVAL` was not in the shared core
(`prog-COTRTUPC.md`, decisions TPR1 and TPR2). Pull request #145 (#141) added `Functions.testNumval`. The review
commented "May go on" and relabelled the issue `ready`.

This run took the issue (`ready` to `in-progress`). It found the branch `prog-COTRTUPC` in its own clone and merged
`origin/main` into it. It checked that the six dependencies were closed (#11, #98, #141, #85, #72, #120) and that the
last run of the checks on `main` had succeeded. It then read the source again in full (1702 lines), along with the
copybooks, the 63 scenarios and the shared pieces it uses. The two translations of the same shape, COTRTLIC (same
module) and COCRDUPC, gave the form to follow.

It translated COTRTUPC into
`destination/transaction-types/src/main/java/org/carddemo/transactiontypes/online/COTRTUPC.java` (1200 lines). The
program is registered by `META-INF/carddemo/programs/COTRTUPC`. A clean checkout gave these results:

- quick run (`tools/ci.sh --quick transaction-types COTRTUPC`): `ci: QUICK OK`, gate `COTRTUPC: 63 tests, 63 passed`;
- `python3 tools/protected_paths.py --base origin/main`: 0 protected files;
- `./conformance/check.sh`: 21 rules checked, 0 failed.

Written that is not specific to this unit: nothing. Every shared piece came from the shared core: `Functions`
(TRIM, LENGTH, UPPER-CASE, NUMVAL, TEST-NUMVAL), `StringStatement`, `NumericEdit`, `AbendRoutine`
(`Form.MOVE_CODE_SEND_ERASE`), `SymbolicMap.csSetAty`, `CcWorkArea`, `WsDateTime`, `ExecSql`/`Sqlca`. The statements
came from `TransactionTypeTable` and `DclTransactionType` of this module.
