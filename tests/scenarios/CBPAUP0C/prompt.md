You are writing test scenarios for one program of a legacy application that is being migrated. The program
cannot be executed here, so the scenarios are derived from its source. Another model will later translate
the program; it will not see how you reasoned, only your scenarios, and its translation must satisfy them.
You are read-only: do not modify any file. Work only from the files under `legacy/` and the files named below.

Program: **CBPAUP0C**

- Source: `legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl` (386 lines), family: batch
- Copybooks: `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy`
- Maps: none
- Data: none; hierarchical database calls
- Started by: jobs CBPAUP0J
- Transfers to: none

Other files you may read: `data/layouts.json` (offset, length and storage of every field of every record),
`data/stores.json` (the data files, their keys and layouts), `program-cards/cards/CBPAUP0C.json` (what an
analysis found about the program), the sample data under `legacy/app/data/EBCDIC/` (EBCDIC, code page 037).

## What to produce

A set of scenarios that, together, pin down what the program does as seen from outside: for each one, the
state before (`given`), one stimulus (`when`), and everything observable after (`then`). Be exact:

- **Read the source, including every copybook it copies, before writing anything.** Follow the control flow
  from the entry point: what happens on first entry, for each key the program tests, for each validation,
  for each response of each file or database command, for each branch that sends a message.
- **One scenario per distinct outcome**, not per line. Cover at least: first entry; every key the program
  handles and one it does not; every validation message; record found and not found; each update, with the
  values written; every transfer to another program, with what it passes; the error paths a user or the
  data can cause.
- **Expected values are literal.** A message is the exact text of the source, with its length and padding
  as the field receives it. A value written to a file is the value the statements compute, with the
  picture's digits and scale. If the result depends on the clock, fix the clock in `given`. Where the
  source does not let you determine a value (it comes from the platform), leave the field out and say so
  in the purpose.
- **Use the names of the legacy**: map and field names as in the map (without the I/O/L/F/A suffix), DD or
  file names and dataset names as in the program, field names of the copybooks.
- **Cite the source for every scenario**: `evidence` lists the lines that decide the outcome, as
  `app/...:line` or `app/...:first-last` relative to `legacy/`. At least one in the program itself.
- **Do not improve the program.** If it does something odd (a message never shown, a field not cleared, a
  check in the wrong order), the scenario describes what it does, and the purpose says "as the source does".
- Paragraphs you could not cover with any scenario: list them after the JSON, one line each, with why.

## Format of the answer

First, in a few lines, anything a reader must know (ambiguities, behaviour that depends on the platform).
Then **one** fenced `json` block, and nothing but the list of uncovered paragraphs after it:

```json
{"program": "CBPAUP0C", "scenarios": [
 {"id": "lower-case-with-hyphens", "purpose": "one line",
  "label": "not verified by execution",
  "given": {"commarea": {"FIELD": "value"}, "data": [{"store": "DDNAME", "key": "value", "fields": {"FIELD": "value"}, "absent": false}], "clock": "2022-06-10 10:00:00"},
  "when": {"aid": "ENTER", "map": "MAPNAME", "fields": {"FIELD": "typed value"}},
  "then": {"screen": {"map": "MAPNAME", "fields": {"FIELD": "value shown"}, "cursor": "FIELD"},
           "transfer": {"kind": "XCTL", "program": "NAME"},
           "commarea": {"FIELD": "value"},
           "data_changes": [{"store": "DDNAME", "operation": "REWRITE", "key": "value", "fields": {"FIELD": "value"}}]},
  "evidence": ["app/cbl/NAME.cbl:120-134"]}
]}
```

`given.commarea` is `null` on first entry. `when` is one of: `{"aid", "map", "fields"}` (a key pressed on a
screen; keys are ENTER, CLEAR, PA1, PA2, PF1 to PF24), `{"run": true, "parm": "..."}` (a batch program),
`{"message": {"queue", "body"}}` (a program started by a message), `{"link": {"commarea": {...}}}` (a
program called by another). In `then`, give only what applies: `screen`, `transfer` (kind XCTL, LINK, RETURN
with `transid`, or START), `commarea`, `data_changes` (operation WRITE, REWRITE, DELETE, INSERT, UPDATE),
`messages`, `exit`, `output_contains`. The label is always exactly `not verified by execution`.


## Problems found by the check in your previous answer

Your previous answer is kept as `tests/scenarios/CBPAUP0C/scenarios-round1.json`. Answer again, in full, with the same format; every line below must be resolved (use the names the legacy and the stores use; a store must be a DD name, a file name, a dataset or a table of `data/stores.json`; a transfer is one object).

- retain-recent-and-future-details: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- retain-recent-and-future-details: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- retain-recent-and-future-details: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- delete-approved-at-exact-expiry-without-replacing-summary: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- delete-approved-at-exact-expiry-without-replacing-summary: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- delete-approved-at-exact-expiry-without-replacing-summary: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- delete-nonapproved-detail-and-zero-approved-summary: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- delete-nonapproved-detail-and-zero-approved-summary: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- delete-nonapproved-detail-and-zero-approved-summary: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- delete-nonapproved-detail-and-zero-approved-summary: then.data_changes: store 'PAUTSUM0' is not a store or DD name of the legacy
- delete-summary-despite-unexpired-declined-child: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- delete-summary-despite-unexpired-declined-child: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- delete-summary-despite-unexpired-declined-child: then.data_changes: store 'PAUTSUM0' is not a store or DD name of the legacy
- debug-processing-across-two-summaries: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- debug-processing-across-two-summaries: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- debug-processing-across-two-summaries: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- debug-processing-across-two-summaries: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- debug-processing-across-two-summaries: then.data_changes: store 'PAUTSUM0' is not a store or DD name of the legacy
- clear-delete-qualification-for-next-detail: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- clear-delete-qualification-for-next-detail: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- clear-delete-qualification-for-next-detail: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- clear-delete-qualification-for-next-detail: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- invalid-expiry-defaults-to-five-without-validation-message: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- invalid-expiry-defaults-to-five-without-validation-message: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- invalid-expiry-defaults-to-five-without-validation-message: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- invalid-expiry-defaults-to-five-without-validation-message: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- zero-expiry-deletes-today-but-retains-future: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- zero-expiry-deletes-today-but-retains-future: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- zero-expiry-deletes-today-but-retains-future: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- zero-expiry-deletes-today-but-retains-future: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- year-boundary-uses-raw-yyddd-subtraction: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- year-boundary-uses-raw-yyddd-subtraction: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- year-boundary-uses-raw-yyddd-subtraction: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- single-zero-frequency-fields-receive-defaults: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- low-value-frequency-fields-receive-defaults: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- nonnumeric-frequencies-are-not-validated: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- checkpoint-frequency-is-an-alphanumeric-comparison: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- checkpoint-display-frequency-and-counter-reset: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- summary-ge-after-one-summary-is-fatal: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- detail-read-unavailable-is-fatal-without-retry: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- detail-delete-nonblank-status-is-fatal: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- detail-delete-nonblank-status-is-fatal: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- summary-delete-fails-after-count-becomes-negative: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- summary-delete-fails-after-count-becomes-negative: given.data: store 'PAUTDTL1' is not a store or DD name of the legacy
- summary-delete-fails-after-count-becomes-negative: then.data_changes: store 'PAUTDTL1' is not a store or DD name of the legacy
- periodic-checkpoint-failure-stops-before-next-summary: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
- final-checkpoint-failure-suppresses-totals: given.data: store 'PAUTSUM0' is not a store or DD name of the legacy
