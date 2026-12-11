You wrote the test scenarios in `tests/scenarios/COTRN00C/scenarios.json` for program **COTRN00C** of a legacy application, from its source
under `legacy/`. 27 of them describe their starting state (`given`) with keys that the test harness does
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
`{"program": "COTRN00C", "scenarios": [...]}`.


## Problems found by the check in your previous answer

Your previous rewrite (or the original file) still has these problems in `given`; fix them, with the same rules:

- numeric-search-includes-found-record-and-clears-old-rows: given.screen: map None is not in the screen inventory
- blank-search-with-immediate-endfile: given.screen: map None is not in the screen inventory
- search-startbr-not-found-preserves-old-rows: given.screen: map None is not in the screen inventory
- search-startbr-error: given.screen: map None is not in the screen inventory
- short-digit-search-is-not-numeric: given.screen: map None is not in the screen inventory
- numeric-error-overwritten-by-startbr-not-found: given.screen: map None is not in the screen inventory
- invalid-first-selection-wins-and-browsing-continues: given.screen: map None is not in the screen inventory
- numeric-validation-replaces-unsent-selection-error: given.screen: map None is not in the screen inventory
- selection-with-empty-id-blocks-later-selection: given.screen: map None is not in the screen inventory
- unhandled-pf1-displays-invalid-key: given.screen: map None is not in the screen inventory
- pf7-at-first-page-enables-next-page-without-browsing: given.screen: map None is not in the screen inventory
- pf8-with-no-next-page-does-not-browse: given.screen: map None is not in the screen inventory
- pf8-skips-anchor-and-shows-short-next-page: given.screen: map None is not in the screen inventory
- pf8-endfile-on-discard-keeps-old-page: given.screen: map None is not in the screen inventory
- pf8-error-on-discard-keeps-old-page: given.screen: map None is not in the screen inventory
- forward-read-error-after-one-row-still-increments-page: given.screen: map None is not in the screen inventory
- exactly-ten-forward-records-report-bottom: given.screen: map None is not in the screen inventory
- forward-probe-error-keeps-full-page: given.screen: map None is not in the screen inventory
- pf7-full-previous-page-with-earlier-record: given.screen: map None is not in the screen inventory
- pf7-full-previous-page-at-top-forces-page-one: given.screen: map None is not in the screen inventory
- pf7-partial-page-fills-bottom-and-keeps-page-number: given.screen: map None is not in the screen inventory
- pf7-endfile-on-discard-preserves-old-page: given.screen: map None is not in the screen inventory
- backward-read-error-after-one-row: given.screen: map None is not in the screen inventory
- backward-probe-error-forces-page-one: given.screen: map None is not in the screen inventory
- backward-startbr-not-found-still-attempts-discard: given.screen: map None is not in the screen inventory
- pf8-empty-last-id-uses-high-values-and-can-replace-notfound-message: given.screen: map None is not in the screen inventory
- pf7-empty-first-id-startbr-error: given.screen: map None is not in the screen inventory
