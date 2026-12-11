# Review of #51 `prog-DBUNLDGS`: merged

- **Checked**: `tools/queue.py review 51` (protected-paths and tests-conformance-parity green on head `87e0e0d`, run 46761845413, 11m18s; CLEAN; 6 files, 0 outside the unit, 0 missing); the description in full; the whole diff of `DBUNLDGS.java` and `DbunldgsIT.java`.
- **Verified on the source**: `DBUNLDGS.CBL:164-363` against the translation: the abbreviated conditions `NOT EQUAL TO SPACES AND 'GB'/'GE'`, the INITIALIZE of PAUT-PCB-STATUS at the end of 3000, "GSAM PARENT FAIL" in the child paragraph, no "CLOSING THE FILE" on the RC 16 path, RETURN-CODE 0 on the normal path. No test, scenario or protected path touched; no scenario value in the code.
- **Shared parts**: `Run.dli` (the announcement of a DL/I call with its forced answer, about 20 lines) is not specific; it is the only copy, and PDR1 (review of #50) already makes the shared unit of the authorizations data replace it. Merged with that debt (DBR1). `Gsam` is specific: DBUNLDGS is the only GSAM user (DB1).
- **Parity choices, stated**: DB2 (AO on an I/O error), DB5 (key feedback starts as spaces), DB6 (IS NUMERIC through the shared codec, signs A-F), all not verified by execution.
- **Not re-run here**: the tests were not shown red once (the agent says so); six of eight scenarios cannot be set up.
- **Done**: pull request #123 merged (`611f29e`), issue #51 closed, branch deleted; DB1-DB8 copied to `decision-log.md`, DBR1 for the review.
- **Agent's run**: 883.7 s; tokens and cost attached later from its transcript (`issues/metrics/prog-DBUNLDGS.md.metrics.json`).
- **Owed**: the shared DL/I announcement unit of PDR1 (opened by `next-wave`), whose acceptance includes `tools/ci.sh DBUNLDGS` and the removal of `DBUNLDGS.Run.dli`.
