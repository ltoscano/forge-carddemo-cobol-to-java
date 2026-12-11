# Review of #63 `ui-terminal`: merged

- **Checked**: `tools/queue.py review 63` (checks green, CLEAN, 17 files, 0 outside the unit, 0 missing; lock unchanged); the description in full; `check.sh` and `ReplyDump.java`; how `ScenarioHarness.terminal` uses the `input` flag (`ScenarioHarness.java:376`).
- **Found**: the check compares the 21 maps with their drawings and the 15 stated screens of COSGN00C and COMEN01C with what the translated programs send, each part with a negative proof; nine mutations of `model.ts` named, each caught (not re-run here). The browser layer was run by hand once by the agent, not by a script.
- **Verified**: the 30 fields the terminal treats as ASKIP (BMS default) and the inventory as input are read by no program on RECEIVE (COACTVWC reads only `ACCTSIDI`, `COACTVWC.cbl:632`): no parity effect today (UR1).
- **Shared parts**: `ReplyDump` sits in the harness's package; a supported entry point in `parity-tests` is owed when a second user appears (UR3).
- **Parity given up**: none of a program; ten 3270/CICS choices stated, six of them not verified by execution (UT4-UT10).
- **Done**: pull request #91 merged, issue #63 closed, branch deleted; UT1-UT10 copied; review rows UR1-UR3.
- **Agent's run**: 1365.9 s, 9.41 USD (claude-opus-5-5; `issues/metrics/ui-terminal.md.metrics.json`).
- **Owed**: UR2, a `method` change that runs `destination/ui/check.sh` when the ui, `data/screens.json` or COUSR00C change; until then the review of #20 runs it by hand.
