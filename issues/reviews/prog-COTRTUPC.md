# Review of #13 `prog-COTRTUPC`: stopped, a missing shared part

- **Checked**: `tools/queue.py review 13` (no pull request, branch `prog-COTRTUPC` pushed with only the agent's metrics, `3f5990b`); the agent's comment on #13 in full.
- **Verified**: `COTRTUPC.cbl:934-949` calls `FUNCTION TEST-NUMVAL` before NUMVAL (`:954`); `Functions.java` has no TEST-NUMVAL, nor does anything in `destination/`; COACTUPC needs it too through `CSUTLDPY.cpy:126, 170` (performed via `COACTUPC.cbl:1480, 1492, 1505, 1536`, copied at `:4232`). The agent is right.
- **Found besides**: NW1-1 counted functions in `CO*.cbl` only; `issues/common.json` does not count functions. `grep -rioE 'FUNCTION +[A-Z-]+' legacy/app` gives TEST-NUMVAL: COTRTUPC, CSUTLDPY (COACTUPC); INTEGER-OF-DATE: CORPT00C, CSUTLDPY (COACTUPC); single users: LOWER-CASE, TEST-NUMVAL-C (COACTUPC), DATE-OF-INTEGER (CORPT00C), MOD (CBTRN03C).
- **Decided**: a missing shared part (TPR1), owed to `next-wave`: `Functions.testNumval` (and suggested `INTEGER-OF-DATE`) in the shared core, expected values from the COBOL run; #13, #28 (and #35) wait by dependency. Not a method change (TPR2).
- **Done**: comment on #13; label `needs-attention` kept; TPR1, TPR2 in `decision-log.md`. Nothing merged, no code changed.
- **Agent's run**: 157.6 s up to the stop; tokens and cost attached later from its transcript (`issues/metrics/prog-COTRTUPC.md.metrics.json` on its branch).
- **Owed**: the shared unit of TPR1 (next-wave); then #13 relabelled `ready` and resumed on its branch.
