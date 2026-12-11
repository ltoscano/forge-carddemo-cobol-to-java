You wrote the test scenarios in `tests/scenarios/COPAUS1C/scenarios.json` for program **COPAUS1C** of a legacy application, from its source
under `legacy/`. 25 of them describe their starting state (`given`) with keys that the test harness does
not know: none, but some named keys are in the wrong shape (see the last section). Rewrite the `given` of those scenarios with the keys below, and **change nothing else**.
You are read-only: do not modify any file; answer with the whole rewritten JSON.

## The keys of `given`, and no others

- `commarea`, `data`, `clock`: as before. A row of `data` for a hierarchical database is
  `{"store": "IMS", "segment": "<segment name of the DBD>", "key": ..., "fields": {...}, "parent": ...}`.
- `after`: the `id` of another scenario of this program; this one starts from the state that one leaves
  (conversation state, data, what is on the screen).
- `screen`: `{"map": "<MAP>", "fields": {"<FIELD>": "<value>"}}`, what the terminal holds before the key is
  pressed, for fields the user does not retype.
- `state`: `{"<FIELD>": "<value>"}`, working storage that a called program keeps from an earlier call.
- `responses`: a list, in the order the commands are issued; each entry says what the platform answers at one
  command, whatever the data would give:
  `{"command": "READ", "resource": "USRSEC", "occurrence": 1, "response": "NOTFND", "detail": {...}}`.
  `command` is the verb as in the source (READ, READNEXT, STARTBR, REWRITE, WRITE, DELETE, OPEN, CLOSE, SELECT,
  FETCH, UPDATE, INSERT, GU, GN, REPL, CALL, MQGET, ...); `resource` the file or DD, table, cursor, segment,
  queue or called program; `occurrence` which execution of that command on that resource (1 if omitted);
  `response` the condition name or code as the program tests it (a CICS condition such as NOTFND or its
  number, a file status such as `"35"`, an SQLCODE such as `-803`, a DL/I status such as `"GE"`, a return or
  feedback code of a called routine); `detail` anything else the program reads back from that command
  (RESP2, values returned in host variables or parameters).
- `platform`: one line, only for a condition that no test could create (a control block of the operating
  system, the content of uninitialised storage). A scenario with `platform` is kept but cannot be run: use
  it only when none of the keys above can express the condition.

## Rules

- Every scenario stays, in the same order, with the same `id`.
- `when`, `then`, `evidence`, `purpose` and `label` are copied **unchanged, character for character**. If you
  now think an expected value is wrong, do not change it: say so in a line before the JSON.
- A scenario whose `given` already uses only these keys is copied unchanged.
- Do not drop information: what an old key said must be said by the new ones. If a file was said to be absent
  or closed, that is a `responses` entry on its OPEN or a `data` row with `"absent": true`, as fits the source.

## Format of the answer

A few lines on anything you could not express. Then **one** fenced `json` block with the whole file:
`{"program": "COPAUS1C", "scenarios": [...]}`.


## Problems found by the check in your previous answer

Your previous rewrite (or the original file) still has these problems in `given`; fix them, with the same rules:

- zero-account-is-numeric: given.responses: every entry needs "command" and "response"
- unhandled-key-overwrites-read-error: given.responses: every entry needs "command" and "response"
- pf8-displays-next-child: given.responses: every entry needs "command" and "response"
- pf8-next-ge: given.responses: every entry needs "command" and "response"
- pf8-next-gb: given.responses: every entry needs "command" and "response"
- schedule-tc-terminates-and-reschedules-once: given.responses: every entry needs "command" and "response"
- schedule-te-sends-error-but-continues-reading: given.responses: every entry needs "command" and "response"
- schedule-retry-tc-is-not-retried-again: given.responses: every entry needs "command" and "response"
- summary-ge-has-no-not-found-message: given.responses: every entry needs "command" and "response"
- summary-gb-has-no-not-found-message: given.responses: every entry needs "command" and "response"
- summary-error-still-reads-child: given.responses: every entry needs "command" and "response"
- selected-detail-ge-has-no-not-found-message: given.responses: every entry needs "command" and "response"
- selected-detail-gb-has-no-not-found-message: given.responses: every entry needs "command" and "response"
- selected-detail-error-sends-twice: given.responses: every entry needs "command" and "response"
- next-detail-error-sends-twice: given.responses: every entry needs "command" and "response"
- pf5-report-fraud-commits-returned-record: given.responses: every entry needs "command" and "response"
- pf5-remove-confirmed-fraud: given.responses: every entry needs "command" and "response"
- pf5-rereports-removed-fraud-and-accepts-fw: given.responses: every entry needs "command" and "response"
- pf5-linked-application-failure: given.responses: every entry needs "command" and "response"
- pf5-link-platform-failure: given.responses: every entry needs "command" and "response"
- pf5-replacement-failure-rolls-back: given.responses: every entry needs "command" and "response"
- receive-mapfail-does-not-stop-enter: given.responses: every entry needs "command" and "response"
- pf5-read-errors-do-not-prevent-link: given.responses: every entry needs "command" and "response"
- pf8-shorter-error-retains-previous-suffix: given.responses: every entry needs "command" and "response"
- pf8-continues-after-selected-detail-not-found: given.responses: every entry needs "command" and "response"
