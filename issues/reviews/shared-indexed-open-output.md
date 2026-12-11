# Review of #166 `shared-indexed-open-output`: merged

- **Checked**: `tools/queue.py review 166` (both checks green on head `81140bf`, run 46868141666, CLEAN, 6 files, 0 outside the unit, 0 missing); the description in full; the whole diff (`IndexedFile`, `Dataset`, `IndexedFileTest`, `KeyedTableIT`, the metrics note).
- **Verified**: `IndexedFile.open(OUTPUT)` removes every record through `browseFromTheFirst()` and `delete(K)` only inside the performed statement, after the 41 check and before `allocate()` (T2R2, PC1); `Dataset` changes only in its documentation; `KeyedFile` and every context untouched; each expected value cites T2R1/T2R2, PC1 or a probe.
- **Reach**: of the translated programs that OPEN OUTPUT, only CBEXPORT's EXPFILE is an `IndexedFile`; the full run kept every translated program green with no test changed.
- **Found**: nothing to send back. Not re-run here: the red-before runs, the guard mutation, the proof with `prog-CBTRN02C` (`b85aac1`) on top (CBTRN02C 7 of 7).
- **Shared parts**: the unit is the shared part; nothing else written twice.
- **Parity given up**: none; T2R2 follows the recordings (z/OS without REUSE not verified, R11).
- **Done**: pull request #170 merged (`f804c52`), issue #166 closed, branch deleted; IO1-IO5 copied to `decision-log.md`, IOR1 for the review.
- **Agent's run**: 1420.8 s (24 min), 1114 s of it the proof from a clean state; cost attached later from the transcript (`issues/metrics/shared-indexed-open-output.md.metrics.json`).
- **Owed**: #38 `prog-CBTRN02C` waits only on this unit (NW15-1); the next `next-wave` releases it with "May go on".
