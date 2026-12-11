You are writing test scenarios for one program of a legacy application that is being migrated. The program
cannot be executed here, so the scenarios are derived from its source. Another model will later translate
the program; it will not see how you reasoned, only your scenarios, and its translation must satisfy them.
You are read-only: do not modify any file. Work only from the files under `legacy/` and the files named below.

Program: **{{PROGRAM}}**

{{FACTS}}

Other files you may read: `data/layouts.json` (offset, length and storage of every field of every record),
`data/stores.json` (the data files, their keys and layouts), `program-cards/cards/{{PROGRAM}}.json` (what an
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
{"program": "{{PROGRAM}}", "scenarios": [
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

`given` has these keys and **no others**: `commarea` (`null` on first entry), `data`, `clock`, and, when the
outcome needs them:
- `after`: the `id` of another scenario of this program, when this one starts from the state that one leaves;
- `screen`: `{"map", "fields"}`, what the terminal holds before the key, for fields the user does not retype;
- `state`: `{"FIELD": "value"}`, working storage a called program keeps from an earlier call;
- `responses`: a list, in the order the commands are issued, of what the platform answers at a command whatever
  the data would give (the way to state a failed read, a status, an SQLCODE, a DL/I status, the result of a
  called routine): `{"command": "READ", "resource": "USRSEC", "occurrence": 1, "response": "NOTFND", "detail": {...}}`;
- `platform`: one line, only for a condition no test could create (a control block, uninitialised storage); such
  a scenario is kept but cannot be run, so use it only when no other key can say it.
A row of `data` for a hierarchical database is `{"store": "IMS", "segment": "<name in the DBD>", "key", "fields", "parent"}`.
Do not invent other keys in `given`: a scenario with one cannot be run. `then.output_contains` is a list of texts.
How what you state is judged:
- a text an online program shows at the terminal is compared only where it is stated as the value of a field of
  the screen (`then.screen.fields`, for instance the message field); stated only in `then.output_contains` it is
  not compared;
- `"data_changes": []` states that no record and no row changes, and is compared: a table or file that must stay
  as it was after a failure is stated that way, or by a list of changes that leaves it out;
- a row of `given.data` in a scenario that has `after` changes only the fields it names of the record the earlier
  scenario left (the way to state "another user changed this field meanwhile"): name every field that differs;
- do not state in `platform` the content of storage the program never reads: it would make the scenario
  impossible to run for nothing.
The `body` of a message, received or put, is its text exactly as the program reads or builds it, never an object
that describes it; `state` is only for a program called by another (`when.link`).
 `when` is one of: `{"aid", "map", "fields"}` (a key pressed on a
screen; keys are ENTER, CLEAR, PA1, PA2, PF1 to PF24), `{"run": true, "parm": "...", "sysin": "..."}` (a batch program: `parm` is the
PARM of its job step, given only to a program that takes one; `sysin` is its in-stream SYSIN, the cards it reads with
`ACCEPT ... FROM SYSIN`, one per line),
`{"message": {"queue", "body"}}` (a program started by a message), `{"link": {"commarea": {...}}}` (a
program called by another). In `then`, give only what applies: `screen`, `transfer` (kind XCTL, LINK, RETURN
with `transid`, or START), `commarea`, `data_changes` (operation WRITE, REWRITE, DELETE, INSERT, UPDATE),
`messages`, `exit`, `output_contains`. The label is always exactly `not verified by execution`.
