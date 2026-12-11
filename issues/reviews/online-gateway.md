# Review of #57 `online-gateway`: stopped, a `method` pull request owed

- **Checked**: `tools/queue.py review 57` (branch `online-gateway` pushed, no pull request, label `needs-attention`); the agent's comment on the issue; its claims against `Task.java`, `UserSecurityFile.java:62-68`, `Cosgn00c.java:212`, `Cousr01c.java:248`, `COSGN00C.cbl:250-256`, `COACTUPC.cbl:953,4100`, `COCRDUPC.cbl:470`, `CLOSEFIL.jcl:26-30`, rows S5, S13, U4, K3.
- **Found**: the stop is right. `Task` carries neither `FileBarrier` nor `UnitOfWork`, so the region's file states never reach a program and no program can SYNCPOINT or ROLLBACK. U4 had already written this as owed. Pull request #83 (COCRDSLC) works around the same gap with `FileBarrier NO_BARRIER = null`: a finding for its own review.
- **Kind**: a missing part of a contract of the shared core whose change reaches the parity harness (protected), so it is a change of the method.
- **Scope** (program cards): 21 online programs use a CICS file (17) or issue SYNCPOINT (9).
- **Decided**: M62 (add `FileBarrier files` and `UnitOfWork unitOfWork` to `Task` through a pull request labelled `method`, with the proof it must contain); GR1 (7 unopened units on hold in `issues/decisions.json`, plan regenerated).
- **Done**: comment on #57 with the decision and what follows; label left `needs-attention`. No code of the agent changed; branch kept.
- **Owed**: the `method` pull request (by the session that maintains the method); then the region wires `FileStates` and a unit of work into each task, adds its two tests and opens the pull request.
- **Agent's run** (its metrics on the branch): 1590 s, 6.99 USD (claude-opus-5-5); TerminalGatewayIT 44 tests green on `c8f98cf`; decisions G1-G12 to be copied when it is merged.
