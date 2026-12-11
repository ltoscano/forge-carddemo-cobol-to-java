# Review of #5 `prog-COCRDLIC`: stopped, a `method` change owed

- **Checked**: `tools/queue.py review 5` (no pull request; branch `prog-COCRDLIC` at c36c8d9); the agent's comment in full; `tests/scenarios/COCRDLIC/codex-answer.md:3` and `scenarios.json` (which commarea fields each scenario gives); the conventions of the four other programs the agent named; `Records.java:108`; `COCRDSLC.java:574` against `COCRDLIC.java:1023` on the branch.
- **Found**: the stop is right. The scenarios rest on defaults stated only in prose (WS-CA-SCREEN-NUM "1" given in 10 of 38 commareas, WS-CA-LAST-PAGE-DISPLAYED "9" in 4); the harness gives LOW-VALUES (OP4). The agent's experiment: 40/40 with the stated values, translation unchanged (not re-run here).
- **Kind**: a defect of what judges, two programs (COCRDLIC, COTRTLIC): a rule, not one item.
- **Decided**: LR1, a script writes the stated convention into `given` for those two programs, harness unchanged, plus one line in the normalization prompt; LR2, the two readings of a non-numeric PIC 9 commarea field in `cards` are a missing shared conversion, to settle at the review of COCRDLIC's pull request.
- **Done**: decision commented on #5; label stays `needs-attention`.
- **Owed**: a pull request labelled `method` (proof: `tools/ci.sh COCRDLIC` 28/40 → 40/40 with the branch on top, translated programs green); then the branch opened as it is with `destination/translated/COCRDLIC`.
