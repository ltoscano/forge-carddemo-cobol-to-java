# Review of #10 `prog-CODATE01`: stopped, a defect of what judges it; a change of the method is owed

- **Checked**: `tools/queue.py review 10` showed no pull request, with the branch `prog-CODATE01` at `3af3186` (11 files: `Codate01`, the MQ classes in `org.carddemo.noshareddata.mq`, the metrics note). Also checked: the agent's comment in full; `CODATE01.cbl:140-160, 420-440`; both scenarios that list a failed MQPUT; `ScenarioHarness.said` and `compareMessages` on main `66ada66`; and a scan of every `scenarios.json` for a forced MQPUT/MQPUT1 failure.
- **Found**: the stop is right. A faithful translation puts nothing when the error MQPUT fails (`CODATE01.cbl:420-440`), but the scenario lists that call with a `body`, and the harness counts it as a message put. Also confirmed: `CODATE01.cbl:151` moves RESP2 onto itself, so the RETRIEVE text the scenarios state is wrong. That text is not compared.
- **Reach**: 6 scenarios list a failed put, in three spellings: `result.MQ-CONDITION-CODE` ≠ 0 (CODATE01), `accepted: false` (COACCT01) and `delivered: false` (COPAUA0C). 4 of them are runnable, 1 in CODATE01 and 3 in COACCT01.
- **Kind**: a defect of the harness, for all units, so one rule rather than a fix per item. This is a change of the method.
- **Decided**: CD1 (the harness rule, owed in a pull request labelled `method`, with its proof) and CD2 (follow the source for RESP2, and correct the scenario text with CD1 or state that it is not corrected).
- **Done**: a comment on #10 with what is owed. The issue stays `needs-attention`. Nothing was merged, and the change was not made here.
- **Owed**: the `method` pull request of CD1, tried with `prog-CODATE01` on top (`tools/ci.sh CODATE01` 10/10). After that, the unit resumes on its branch: add `destination/translated/CODATE01` and open the pull request.
- **Agent's run**: 609.4 s. Its cost is attached after the run (`RUN_METRICS_TOKENS=later`) and is not known here.
