# Review of #20 `prog-COUSR00C`: merged

- **Checked**: `tools/queue.py review 20` (protected-paths and tests-conformance-parity green, 5 files, 0 outside the unit, 0 missing); the description in full; the whole of `Cousr00c.java` (650 lines) against `COUSR00C.cbl:98-144, 183-232, 282-380, 586-614`.
- **Found**: the abbreviated conditions (`EIBAID NOT = DFHENTER AND DFHPF7 AND DFHPF3`, `NOT = SPACES AND LOW-VALUES`), the first selected row winning, the bottom-aligned backward page and the SEND without ERASE are read as the source writes them. No test, scenario or protected path touched; no scenario value in the code.
- **UR2 run by hand**: `destination/ui/check.sh` on a clone of the branch merged locally with `main` (`.agents/review-COUSR00C`): exit 0; COUSR00C 31 of 31 stated screens, COSGN00C 9 of 9, COMEN01C 6 of 6, 21 of 21 maps; both negative proofs differ as they must.
- **Shared parts**: none new. The MAPFAIL area read from field names at the top of the detail (UL5) is one more per-program scenario convention, as every program reads its own key with `Cics.area`; kept local (ULR1).
- **Parity given up**: none unstated; UL2 (INVREQ after a failed STARTBR changes only the RESP number displayed) and UL3 (no AEIP on ENDBR, as LC3) are stated.
- **Done**: pull request #122 merged (`6ed593f`), issue #20 closed, branch deleted; UL1-UL7 copied; review row ULR1.
- **Agent's run**: 565.3 s; tokens and cost not in its metrics file yet (attached from the workflow transcript after the run).
- **Owed**: the `method` change of UR2 (run the UI check from `tools/ci.sh` when the ui, `data/screens.json` or COUSR00C change) stays owed; not blocking.
