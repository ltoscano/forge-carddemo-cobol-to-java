# Review of #128 authorizations-dli-responses: pull request #140 merged

- **Before**: the first review of this unit was a stop (`authorizations-dli-responses.md`, decision ADRR1: the rule amended for get calls); the agent resumed on its branch.
- **Checked**: `tools/queue.py review 128`: protected-paths and tests-conformance-parity green on head `030029b` (run 46786640444, 13 min), mergeable, 13 files, 0 outside the unit, 0 missing.
- **Read**: the diff of the main code in full (DliPcb, PsbScheduler, BatchPsb, Dbpautp0, ForcedIoArea, DBUNLDGS) and the assertions of `DliResponsesIT`. Every DL/I call goes through one `announce`; the rule of ADRR1 is written once in `Dbpautp0` ("Forced answers"); old signatures answer `Responses.NONE`; DBUNLDGS's local `dli` is gone, its GSAM ISRT stays; no existing test changed.
- **Found**: no parity given up silently (DLR3, DLR5 stated with evidence); no test special-cased. One overlap: `ForcedIoArea.Json`, a nested JSON reader beside the shared core's flat `Cics.FlatObject`; accepted where ADRR1 placed it, declared by the agent, with a trigger to move it (ADRR3).
- **Not re-run**: the agent's negative run of `DliResponsesIT` (7 of 7 failing on altered values) and its acceptance command; the checks of the pull request are the full run.
- **Done**: merged (`386a8e0`), issue closed, branch deleted; DLR1-DLR9 copied, ADRR2 and ADRR3 added in `decision-log.md`.
- **Agent's runs**: stop 168.9 s, resumed run 1277 s (`issues/metrics/authorizations-dli-responses*.metrics.json`); tokens and cost attached later from its transcript.
- **Owed**: nothing for this unit. Six units waiting for it can now use the hook; `authorizations-dli-command-statuses` (NW9-2) still follows it.
