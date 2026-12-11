# Review of #31 `prog-COTRN01C`: merged

- **Checked**: `tools/queue.py review 31` (protected-paths and tests-conformance-parity green on head `09a2102`, run 46760853499, 11m40s; 5 files, 0 outside the unit, 0 missing); the description in full; the whole of `Cotrn01c.java` (351 lines) against `COTRN01C.cbl:86-325`.
- **Found**: the translation follows the source paragraph by paragraph: double SEND on first entry with a selection (`:109`, `:191`), READ UPDATE through `TransactionFiles.transact` (S5 barrier), details cleared only after the id is accepted, PF4 after a failed RECEIVE, the ninth integer digit of TRAN-AMT lost through `NumericEdit`. No test, scenario or protected path touched; no scenario value in the code; the one scenario not runnable is the one the issue excuses.
- **Noted, not blocking**: a forced READ `NORMAL` on a key absent from the data would leave `tranRecord` null; no scenario states it (uninitialised storage, PC10).
- **Shared parts**: none new. The two-line `empty(field)` helper is in its seventh program; accepted, with `Text.isSpacesOrLowValues` owed to the next shared-core unit that changes `Text` (TVR2).
- **Parity given up**: none unstated; TV2 (LOW-VALUES numeric fields) is stated and unreachable through the screen.
- **Done**: pull request #121 merged (`3556ff2`), issue #31 closed, branch deleted; TV1-TV3 copied; review rows TVR1, TVR2.
- **Agent's run**: 552.2 s; tokens and cost not in its metrics file (attached from the workflow transcript after the run).
- **Owed**: `Text.isSpacesOrLowValues` (TVR2), not blocking. `main` not checked here: the loop checks it after the last review of the wave.
