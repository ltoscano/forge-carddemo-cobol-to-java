# Review of #56 `prog-COPAUS0C`: stopped, a change of the method is owed

- **Checked**: `tools/queue.py review 56` found no pull request. Branch `prog-COPAUS0C` (`5b54bed`) has 5 files: `COPAUS0C.java` (976 lines), its registration, the marker and the metrics note. No scenario value is in the code. Read the agent's comment in full. Checked:
  - `ScenarioData.java:103-108` (P10, the sample record) and `ScenarioSegments.java:54-55` (IMS segments built blank);
  - `COPAUS0C.cbl:757-783`;
  - lines 1 and 3 of `tests/scenarios/COPAUS0C/codex-answer.md`;
  - the given rows and expected screens of the five failing scenarios;
  - rows AVR1, AVR2 and PS1R1.
- **Found**: the agent is right. Five scenarios give CUSTDAT `000000001` and ACCTDAT `00000000001` rows with only their key. Both keys are in the sample, so the harness builds the sample's record. The scenarios expect blank fields, as the author's prose states ("COBOL initialization defaults"). The source moves those fields to the screen unconditionally.
- **Kind**: a defect of what judges the unit, its scenarios. It is the same defect as AVR1, whose scope count missed COPAUS0C. It is one item: COPAUS1C gives only IMS rows.
- **Decided**: PS0R1, `given-defaults.json` for COPAUS0C, `data` for CUSTDAT and ACCTDAT (260 values missing). It goes through a pull request labelled `method`, the route of AVR2.
- **Done**: commented on #56 with what is owed and the proofs. #56 stays `needs-attention`. Nothing was made here.
- **Owed**:
  - the `method` pull request, with its proofs (`--verify` 260 then 0; `tools/ci.sh COPAUS0C` with the branch on top 29/7/5, then 34/7/0 expected);
  - #56 also waits for PS1R1 part (1), the hex decoding. After both, #56 gets "May go on" and the label `ready`.
- **Agent's run**: 719.9 s. Its cost is attached after the run (`RUN_METRICS_TOKENS=later`), so it is not known here.
