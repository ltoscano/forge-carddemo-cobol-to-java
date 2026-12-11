# prog-CODATE01 (issue #10): stopped

Stopped after translating, before the pull request: the source contradicts one runnable scenario
(`CODATE01/error-put-failure-displays-replacement-error`), and the test can only turn green if the program reports
a message it did not put. Issue labelled `needs-attention`; the facts are in the comment on the issue.

- Source: `legacy/app/app-vsam-mq/cbl/CODATE01.cbl`, 524 lines; copybooks CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV,
  CMQTML (IBM MQ, not under `legacy/`).
- Java on the branch (not marked translated: no `destination/translated/CODATE01`):
  `destination/no-shared-data/.../programs/Codate01.java` (481 lines) and, as the issue asks of a pathfinder, the
  MQ side in its own package `destination/no-shared-data/.../mq/` (7 classes, 389 lines: `MqConstants`, `Mqmd`,
  `Mqod`, `Mqgmo`, `Mqpmo`, `Mqtm` with RETRIEVE of the trigger, `MqCalls` with MQOPEN, MQGET, MQPUT, MQCLOSE).
- Quick run `tools/ci.sh --quick no-shared-data CODATE01`: module build and tests green (198 and 24 tests); gate
  `CODATE01: 15 tests, 9 passed, 5 cannot be set up, 1 failed`; the failure is
  `messages put: expected [Put[queue=CARD.DEMO.ERROR, body=null]], got []`.
- `tools/protected_paths.py --base origin/main`: 0 protected files changed.
- Base: `main` at 2e4d872; its last checks (run on 023bea8; later pushes change records only) completed with
  success. Dependency #72 closed.
- Also found, not blocking (the body is not compared, PC9): the same scenario family states the RETRIEVE error text
  with RESP2 `00000007`, while `CODATE01.cbl:151` moves RESP2 to itself, so the text shows `00000000`.
- Tokens and cost: attached after the run from this agent's transcript (RUN_METRICS_TOKENS=later).
