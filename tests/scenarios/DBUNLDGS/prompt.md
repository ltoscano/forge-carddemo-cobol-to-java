You are writing test scenarios for one program of a legacy application that is being migrated. The program
cannot be executed here, so the scenarios are derived from its source. Another model will later translate
the program; it will not see how you reasoned, only your scenarios, and its translation must satisfy them.
You are read-only: do not modify any file. Work only from the files under `legacy/` and the files named below.

Program: **DBUNLDGS**

- Source: `legacy/app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL` (366 lines), family: batch
- Copybooks: `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/PADFLPCB.CPY`, `legacy/app/app-authorization-ims-db2-mq/cpy/PASFLPCB.CPY`, `legacy/app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY`
- Maps: none
- Data: none; hierarchical database calls
- Started by: jobs UNLDGSAM
- Transfers to: none

Other files you may read: `data/layouts.json` (offset, length and storage of every field of every record),
`data/stores.json` (the data files, their keys and layouts), `program-cards/cards/DBUNLDGS.json` (what an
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
{"program": "DBUNLDGS", "scenarios": [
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

Your previous answer is kept as `tests/scenarios/DBUNLDGS/scenarios-round1.json`. Answer again, in full, with the same format; every line below must be resolved (use the names the legacy and the stores use; a store must be a DD name, a file name, a dataset or a table of `data/stores.json`; a transfer is one object).

- copy-roots-and-children-verbatim: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: then.data_changes: store 'PASFLPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: then.data_changes: store 'PADFLPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: then.data_changes: store 'PADFLPCB' is not a store or DD name of the legacy
- copy-roots-and-children-verbatim: then.data_changes: store 'PASFLPCB' is not a store or DD name of the legacy
- nonnumeric-account-is-silently-skipped: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- child-gb-is-fatal: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- child-gb-is-fatal: then.data_changes: store 'PASFLPCB' is not a store or DD name of the legacy
- parent-gsam-insert-fails: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- child-gsam-insert-fails: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- child-gsam-insert-fails: given.data: store 'PAUTBPCB' is not a store or DD name of the legacy
- child-gsam-insert-fails: then.data_changes: store 'PASFLPCB' is not a store or DD name of the legacy
