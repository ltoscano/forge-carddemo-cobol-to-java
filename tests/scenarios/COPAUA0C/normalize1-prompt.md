You wrote the test scenarios in `tests/scenarios/COPAUA0C/scenarios.json` for program **COPAUA0C** of a legacy application, from its source
under `legacy/`. In 30 of them the starting state (`given`) is written in a way the test harness cannot
use. Write a new `given` for each of those scenarios, with the keys below, and **nothing else**: do not send
back `when`, `then` or `evidence`. You are read-only: do not modify any file.

The scenarios concerned, and what is wrong with each:

- `first-entry-empty-request-queue`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `retrieve-failure-does-not-stop-queue-open`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `request-queue-open-failure`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `request-get-failure-is-labelled-cics`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `close-failure-is-warning`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `approve-account-boundary-and-insert-new-summary`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `existing-summary-wins-and-tc-is-rescheduled`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `summary-insufficient-adds-previous-detail-amount`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `account-insufficient-inserts-declined-summary`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `missing-card-declines-and-skips-other-data`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `missing-card-can-use-stale-summary-and-approve`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `missing-customer-still-approves`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `missing-customer-overrides-insufficient-reason`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `missing-account-without-summary-still-inserts`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `missing-account-with-summary-can-approve`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `negative-amount-is-approved`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `short-request-keeps-previous-trailing-fields`: given: keys the format does not name: task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `schedule-failure`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `tc-reschedule-failure`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `xref-read-error`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `account-read-error`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `customer-read-error`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `summary-get-error`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `reply-put-error-before-any-database-write`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `summary-insert-fails-after-reply`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `summary-replace-fails-after-reply`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `detail-insert-fails-after-summary`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `error-log-write-failure-is-ignored`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `critical-error-followed-by-close-warning`: given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses
- `processing-limit-stops-after-request-501`: given: keys the format does not name: queued_after_stimulus, task_state (use after, screen, state, responses, or platform); given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a code belongs in given.responses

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
- `platform`: **one line of text**, only for a condition that no test could create (a control block of the
  operating system, the content of uninitialised storage). A scenario with `platform` is kept but cannot be run: use
  it only when none of the keys above can express the condition.

## Rules

- Answer only for the scenarios listed above, by their `id`.
- Do not drop information: what the old `given` said must be said by the new one. A file said to be absent or
  closed is a `responses` entry on its OPEN or a `data` row with `"absent": true`, as fits the source.
- An answer of a command, a status, a return code, a condition code and reason of a queue call, a DL/I status
  are **never** `platform`: they are entries of `responses`, with the command and the resource of the source.
  What a command returns into the program's fields goes in the `detail` of its entry.
- If you now think an expected value of a scenario is wrong, do not try to change it: say so in a line before
  the JSON.

## Format of the answer

A few lines on anything you could not express. Then **one** fenced `json` block:

```json
{"program": "COPAUA0C", "given": {"<id of a scenario>": { ...its whole new given... }, "<another id>": { ... }}}
```
