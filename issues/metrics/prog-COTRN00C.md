# prog-COTRN00C (#37): stopped

COTRN00C (699 lines, online, list of transactions) translated in
`destination/transactions/src/main/java/org/carddemo/transactions/programs/Cotrn00c.java`, registered by
`META-INF/carddemo/programs/COTRN00C`. Not added to `destination/translated/`: its tests are not all green.

Quick run (`tools/ci.sh --quick transactions COTRN00C`, clean clone): 41 scenarios, 28 passed, 2 cannot be set up
(excused by the issue), 11 failed. Every difference of the 11 is in TDATEnn, TDESCnn, TAMTnnn of rows filled
from records the scenarios give with no fields: the harness builds them blank (spaces, zero), while the author of
the scenarios states in prose that every data entry carries TRAN-DESC "ABCDEFGHIJKLMNOPQRSTUVWXYZ", TRAN-AMT
+000000001.00 and TRAN-ORIG-TS "2022-06-09 01:02:03.123456" unless overridden
(`tests/scenarios/COTRN00C/codex-answer.md:3`). The defaults of M66 (`given-defaults.json`) cover commarea fields
only. Experiment, not committed: with those three values written into `given.data` (254 values), the same
translation, unchanged, passed 39 of 39 runnable scenarios (`ci: QUICK OK`).

Stop rule: the tests lack what their author stated, and the agent may not change `tests/` (same class as LR1).
