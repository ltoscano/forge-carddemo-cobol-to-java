# Review of #18 `prog-COUSR03C`: stopped on a defect of one scenario; a change of the method is owed

- **Checked**: `tools/queue.py review 18` showed no pull request. The branch `prog-COUSR03C` at `448ca97` has 4 files: `Cousr03c`, its registration and the metrics note. Also checked: the agent's comment in full; `tests/scenarios/COUSR03C/scenarios.json` (`no-commarea-sign-on`); `ScenarioHarness.java:326-331` on main; `COUSR03C.cbl:84-105`; `Cousr03c.java:123-129`; and a scan of every `scenarios.json` for a link that carries `{}`.
- **Found**: the stop is right. The scenario expects EIBCALEN = 0 but its link carries `{}`. Since M57 (a), the harness reads that as a commarea, so a faithful translation takes the ELSE branch and returns with TRANSID CU03 instead of an XCTL to COSGN00C.
- **Reach**: this is the only link with `{}` in all the scenarios. `COUSR01C/entry-without-commarea` writes the same case as `null`.
- **Kind**: a defect of what judges the unit, in one item. Neither a missing shared part nor an error of the agent.
- **Decided**: DU1. Correct the one scenario to `"link": {"commarea": null}`. A harness rule reading `{}` as "none" was rejected, and so was a special case in the program.
- **Done**: a comment on #18 saying what is owed. The issue stays `needs-attention`. Nothing was merged, and no protected file was changed here.
- **Owed**: a pull request labelled `method` with that correction and its proof: `tools/ci.sh COUSR03C` 21 of 21 with the branch on top, and red on this scenario without the correction. Then the unit resumes on its branch: add `destination/translated/COUSR03C` and open the pull request.
- **Agent's run**: 311.1 s (its metrics note on the branch). Its cost is attached after the run (`RUN_METRICS_TOKENS=later`) and is not known here.
