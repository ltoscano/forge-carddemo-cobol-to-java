# Review of #48 `data-authorizations`: merged

- **Checked**: `tools/queue.py review 48` (both checks green on head `dcb8562`, run 46702014260, CLEAN, 15 files, 0 outside the unit, 0 missing); the description in full; `DliPcb` read whole; the lock change (32 lines, all `test` scope, `--write-lock`).
- **Verified on the sources**: every DL/I call of the eight programs (`grep EXEC DLI / CBLTDLI`) against AU2's hold rule: COPAUA0C (GU then REPL, `:620, 825`) and COPAUS1C (GU, qualified GNP, LINK to COPAUS2C, which takes no syncpoint, REPL, `:439-525`) satisfy it; CBPAUP0C does not (`:146-157, 335-345, 355`).
- **Found**: AU2 (DJ after a GE) and AU3 (position lost at CHKP) contradict six scenarios of CBPAUP0C; the agent stated it with the scenario names and changed no test. Confirmed by reading the six scenarios' expected call sequences.
- **Shared parts**: `SegmentTable` repeats the loader's `SegmentCodec` rule; accepted (AUR1): the loader cannot be a dependency, only two modules touch these tables, and `Dbpautp0IT` fails on a drift.
- **Parity given up, stated**: AU5 (locks held longer than IMS), AU6 (-180 where Db2 answers -20448), AU10 (less feedback after GE).
- **Not re-run here**: the 19 failing proofs of the tests (taken from the description).
- **Done**: pull request #116 merged (`50ac89a`), issue #48 closed, branch deleted; AU1-AU11 copied to `decision-log.md`, AUR1-AUR2 for the review.
- **Agent's run**: 1588.9 s; tokens and cost attached later from its transcript (`issues/metrics/data-authorizations.md.metrics.json`).
- **Owed (AUR2)**: a pull request labelled `method` correcting the six CBPAUP0C scenarios to IMS's documented behaviour, with a council with Codex and a proof that fails against a lenient `DliPcb`; #53 must not be opened before it (a `hold` for `next-wave`).
