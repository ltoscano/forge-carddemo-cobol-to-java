# Review of #54 `prog-COPAUS1C`: stopped, a change of the method is owed

- **Checked**: `tools/queue.py review 54` found no pull request. Branch `prog-COPAUS1C` holds only the metrics note. Read the agent's comment in full. Checked `ScenarioHarness.java:388`, `:554-558` and `:737-765`, `Region.java:47-48` and `:196`, and `COPAUS1C.cbl:112`, `:202-256` and `:465-469`. Counted objects in `given.commarea` across every scenario file. Read the PF5 scenarios: their forced LINK answers, `transfer`, `exit` and `data_changes`. Read `tests/cannot-set-up.json`, `Programs`, `Task.Called`, and rows PC1, I5, ADRR1 and ADRR3.
- **Found**: the three facts hold.
  - (1) The harness passes `{"hex"}` commarea fields as their JSON text. This hits COPAUS1C (31 runnable scenarios) and COPAUS0C (22).
  - (2) Five PF5 scenarios (four runnable) expect a LINK transfer, but the task ends with RETURN TRANSID.
  - (3) No rule covers a forced LINK answer. No PF5 scenario expects `AUTHFRDS` to change, so a forced NORMAL LINK is not performed, against PC1(1).
- **Kind**: a defect of what judges the unit: the harness, the scenarios and a missing rule. It is not a defect of the unit, and not a missing shared part.
- **Decided**: PS1R1. One pull request labelled `method`, in three parts:
  - cp037 characters for binary bytes in a commarea map, with hex decoding and hex comparison in the harness;
  - the five PF5 scenarios restated as RETURN TRANSID CPVD;
  - a forced LINK is not performed, and `detail.commarea` is set over the caller's area; an unforced LINK runs the callee in the task.
- **Done**: commented on #54 with what is owed and the proofs. #54 stays `needs-attention`. Nothing was made here.
- **Owed**: the `method` pull request, with its proofs, from the session that maintains the method. After it merges, #54 gets "May go on" and the label `ready`.
- **Agent's run**: 254.5 s. Its cost is attached after the run (`RUN_METRICS_TOKENS=later`), so it is not known here.
