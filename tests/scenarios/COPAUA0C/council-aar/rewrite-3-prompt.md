# One restated scenario failed against the translation: COPAUA0C `existing-summary-wins-and-tc-is-rescheduled`

You are in a read-only copy of a repository that migrates AWS CardDemo (COBOL) to Java. Do not modify anything.
In your answer `tests/scenarios/COPAUA0C/council-aar/rewrite-codex-answer.md` (the task was `rewrite-prompt.md` in the
same folder, read both) you restated this scenario and added `"body": null` to its expected reply, so that the harness
checks that the reply is the only message put. Its expected values were then run against the translation of
COPAUA0C. Every other value of the scenario held; one did not:

```
message put on REPLY.Q: descriptor {MQMD-CORRELID=CORRELATION00000000000001} expected,
got [{... MQMD-CORRELID=CORRELATION0000000000000, ...}]
```

The facts, on the source:

- the expected `MQMD-CORRELID` is `CORRELATION00000000000001`, 25 characters, the same text `given.responses` gives
  in the `detail` of the first MQGET;
- the program keeps the correlation id of the request in `05 WS-SAVE-CORRELID PIC X(24)` (`COPAUA0C.cbl:45`,
  `:411-412`) and moves it to the reply's descriptor (`:745`); the MQMD correlation id is 24 bytes (MQBYTE24);
- so the reply can only carry the first 24 characters, `CORRELATION0000000000000`. Before your restatement the item
  had no `body`, and the harness compared neither the message nor its descriptor (`ScenarioHarness.compareMessages`:
  only an item with `body` is a message put, and only such an item has its identity checked, decision M64).

Restate this one scenario so that every value it states is one the program can put, keeping what decision AAR3 and
your restatement fixed (FW on the ISRT of PAUTDTL1, spaces on SCHD occurrence 2, GU and REPL; the summary update; no
detail insert; no error logged, judged by the reply being the only message put). Change only `purpose`, `then` and
`evidence`; `given` and `when` stay byte for byte. If you hold the present value, explain on the source why.

Answer with **one JSON object and nothing else**, in a fenced `json` block:
`{"scenarios": [ the one scenario object, complete, with "program": "COPAUA0C" as its first key ], "notes": ["what
changed and why"]}`.
