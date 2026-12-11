# Review of #49 `prog-COPAUS2C`: stopped, a defect of its scenarios (method change owed)

- **Checked**: `tools/queue.py review 49` (no pull request; branch `prog-COPAUS2C` at `926a8e5`, 4 files, 278-line translation, no scenario value in the code); the agent's comment in full; the 10 scenarios of `tests/scenarios/COPAUS2C/scenarios.json`; `COPAUS2C.cbl:120-126`; `CIPAUDTY.cpy:33-36`; `codex-answer.md:3`; `scenarios.py defaults` (`:275-330`).
- **Found**: the stop is right. All scenarios set `given.commarea: null` and put their input in `when.link.commarea`. Six of them omit the two COMP-3 amounts that the program moves, so the LOW-VALUES of OP4 are not a number. The author's convention ("omitted input fields contain spaces ... zeros") is stated only in prose. Also, `defaults` fills `given.commarea` only.
- **Counted**: 32 fields of `COPAUS2C:DFHCOMMAREA` and 221 values missing over the 10 link inputs. With them added, the agent's experiment gave 7/3/0 with the translation unchanged.
- **Scope**: extending `defaults` to `when.link.commarea` also reaches COCRDLIC (3 link scenarios, 66 values), which is already 40/40. CBSTM03B states its own request convention in prose (173 values absent) and is green without a defaults file, so it is not touched.
- **Kind**: a defect of what judges the unit. The fix changes the method (protected `tests/` and `.claude/`), so it was not made here.
- **Decided**: PS2R1, option (e): `given-defaults.json` for COPAUS2C, plus `scenarios.py defaults` extended to `when.link.commarea`, through a `method` pull request.
- **Done**: comment on #49 (what is owed, the proof); row PS2R1 in `decision-log.md`; #49 stays `needs-attention`.
- **Owed**: the `method` pull request with its proof. `--verify` fails with 221 values missing and then passes. `tools/ci.sh COPAUS2C` goes from 0/3/7 to 7/3/0 with the branch on top. COCRDLIC and every other translated program stay green. Then "May go on": add `destination/translated/COPAUS2C`, then the pull request.
- **Agent's run**: 757.5 s (`issues/metrics/prog-COPAUS2C.md.metrics.json` on the branch); its tokens and cost are attached later. This review's cost is reported as 0 (`RUN_METRICS_TOKENS=later`).
