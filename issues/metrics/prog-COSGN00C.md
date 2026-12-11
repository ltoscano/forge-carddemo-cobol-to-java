# prog-COSGN00C (issue #16): stopped, no pull request

- Translated: `legacy/app/cbl/COSGN00C.cbl` (260 lines) into `destination/users/.../programs/Cosgn00c.java`. The
  helpers `CardDemoCommarea`, `Cics`, `SymbolicMap` and `Cobol` are drafts of pieces that every online program
  needs. They do not belong to this unit.
- Result of `tools/ci.sh COSGN00C` on the branch's files: the parity gate passes 14 of 14 scenarios, but `ci: FAILED`.
  The protected proof test `ScenarioHarnessProofIT.no_stand_in_is_registered_as_an_implementation` refuses any
  registered program. `tools/protected_paths.py`: 0 protected files changed.
- Stopped under "When to stop" and under the rule "no two agents are led to write the same thing". The facts are in
  the comment on issue #16, and the issue is labelled `needs-attention`.
- Base before any change: `tools/ci.sh` gave `ci: OK` (44 programs not translated, 0 problems).
