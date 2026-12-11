# Review of #64 `end-to-end`: merged

- **Checked**: `tools/queue.py review 64` (checks green on head `2f02eab`, CLEAN, 7 files, 0 outside the unit, 0 missing; lock unchanged); the description in full; `run.sh`, `clock.xml` and `e2e.py` in full; the online scenarios the path compares with (`tests/scenarios/CORPT00C`, `COSGN00C`).
- **Run here**: the checks do not run `run.sh`, so the acceptance command was rerun on a clean clone of the branch (`.agents/review-end-to-end`): `end-to-end: OK`, exit 0, 83 comparisons `ok`, 0 failed, 212 s with cached images. The agent's mutation run (5 differences) was not repeated.
- **Found**: every failure to run is a failure; each job's condition code is held to the recorded exit of its step (POSTTRAN CC 0004 told apart from a failure); no expected value in the code; outputs with no recording listed (phase 7).
- **Limits, stated and not sent back**: the commarea of the online replies is not compared, and the path uses the nearest scenario of each program, not its exact inputs (E2E8); WAITSTEP's job log is not compared (E2E7).
- **Shared parts**: none written.
- **Parity given up**: none; the volatile bytes left out are those the recordings declare (E2E6).
- **Done**: pull request #194 merged (`7d10292`), issue #64 closed, branch deleted; E2E1-E2E8 copied; review row E2ER3.
- **Agent's run**: 1902 s (first run, stopped by E2ER1) + 958 s (resumed); tokens and cost attached afterwards from the transcripts (`issues/metrics/end-to-end*.md.metrics.json`).
- **Owed**: nothing for this unit. `main` not checked here: the loop checks it once after the wave.
