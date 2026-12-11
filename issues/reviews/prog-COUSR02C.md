# Review of #19 `prog-COUSR02C`: merged (pull request #114)

- **Checked**: `tools/queue.py review 19`. Both checks were green (`protected-paths`, and `tests-conformance-parity` in 11m9s). The pull request has 5 files, none outside the unit, and nothing is missing from its description. The agent's quick run reports 33 of 33 scenarios.
- **Read**: the description in full, and `Cousr02c.java` (450 lines) against `COUSR02C.cbl:143-245, 320-390`, `Cics.area` (`Cics.java:72-78`) and `SymbolicMap.get/move` (fixed-length values, `:86`).
- **Found**: the paragraphs and branches follow the source in its order. That includes the up to three screens one task sends, the REWRITE attempted after a failed READ, and PF3 saving and then leaving even after an error. No test input is special-cased: `into_after` is the scenario's key, read through the documented `Cics.area`, as the other online programs do. No parity is given up.
- **Not specific to the unit**: the agent declares nothing. The diff shows `STRING ... DELIMITED BY SPACE` written inline for the third time on main (after `Comen01c` and `Cousr01c`), and 4 more legacy programs use it.
- **Decided**: UUR1 (merge) and UUR2 (merge despite the repetition; next-wave decides whether a shared STRING helper becomes a shared unit before COBIL00C, CORPT00C and COTRN02C).
- **Done**: merged (merge commit `3af1842`) and issue #19 closed. The agent's decisions are copied as UU1-UU6.
- **Owed**: the next-wave decision named in UUR2. Nothing is owed by this unit.
- **Agent's run**: 350.7 s from start to the pull request, from its metrics note. Its cost is attached after the run (`RUN_METRICS_TOKENS=later`) and is not known here.
- **Not run here**: the branch was not run locally. The checks of the pull request are the full run.
