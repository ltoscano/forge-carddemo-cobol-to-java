# Review of #49 `prog-COPAUS2C`: merged (pull request #155)

- **Checked**: `tools/queue.py review 49` (0 missing, 7 files, 0 outside the unit); checks on head `d8af0d4` green (protected-paths, tests-conformance-parity); mergeable CLEAN; the description in full; `COPAUS2C.java` read against `COPAUS2C.cbl:30-244`.
- **Found**: a faithful translation of MAIN-PARA and FRAUD-UPDATE. The COMPUTE into PIC 9(09) loses the sign and the high-order digits (`:107`), STRING keeps the old tail of WS-FRD-ACT-MSG, SQLCODE is edited `+9(06)`, and -803 goes to the UPDATE. The SQL goes through `AuthFraudTable` (#48, AU6/AU7) and the time through `CicsTime`. `wsSqlcode` and `wsSqlstate` are specific to this unit, because COPAUS2C is the only legacy program that reads SQLSTATE. No test, scenario or lock was touched.
- **Limit**: 3 of the 10 scenarios stay `given.platform`, as the issue excuses them. PS2-5 refuses an SQLSTATE that contains letters. That is a stated deviation at an edge no scenario reaches: it would abend, not pass. The pull request cites `:34-35` for the initial values; they are at `:58-59` (corrected in PS2-2).
- **Done**: merged (merge commit `56b931e`), branch deleted, #49 closed. Decisions PS2-1 to PS2-5 and review row PS2R4 are in `decision-log.md`.
- **Owed**: nothing for this unit. `main` was not checked here: the loop checks it after the last review of the wave.
- **Agent's run**: 183.2 s for the resumed run (`issues/metrics/prog-COPAUS2C-resumed.md.metrics.json`) and 757.5 s for the stopped one. Tokens and cost are attached after the run and are not known here.
- **Next** (`tools/queue.py next`): #42 prog-CBEXPORT.
