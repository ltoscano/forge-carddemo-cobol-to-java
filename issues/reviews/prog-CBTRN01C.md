# Review of prog-CBTRN01C (issue #32, pull request #129)

- Checked mechanically: `tools/queue.py review 32`: protected-paths and tests-conformance-parity green (run 46775795312, 10m45s), CLEAN, 5 files, 0 outside the unit, 0 missing.
- Read: the description in full; the whole of `CBTRN01C.java` (402 lines) against `legacy/app/cbl/CBTRN01C.cbl:155-489`, paragraph by paragraph.
- Found faithful: the lookups still run after the READ that hit end of file (last card looked up twice), INVALID KEY / NOT INVALID KEY with the INTO moved only on success, each OPEN/CLOSE showing its own status, the copy-paste of 9000-DALYTRAN-CLOSE kept (`:372-373`), RETURN-CODE 0.
- No test, recording or scenario changed; no scenario value in the code; 8 of 8 recorded cases pass in the full run.
- Not specific to the unit: `nines`, `invalidKey` (listed by the agent), `element`/`field` over `RecordLayout` (not listed). Accepted, owed to the shared core (CBR2, same treatment as TVR2).
- Minor: the agent's note says "CB1 to CB4"; the pull request has CB5.
- Done: merged (merge commit `dc23265`, head `8724205`), issue #32 closed, branch deleted.
- Decisions copied: CB1-CB5; review rows CBR1, CBR2 (`decision-log.md`).
- Agent's run: 868 s up to the pull request (`issues/metrics/prog-CBTRN01C.md.metrics.json`); cost attached later from its transcript.
- Owed: the helpers of CBR2 in the shared core with its next batch unit; `main` is checked by the loop after the wave.
