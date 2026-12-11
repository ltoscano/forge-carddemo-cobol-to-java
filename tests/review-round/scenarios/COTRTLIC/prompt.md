You are writing test scenarios for one program of a legacy application that is being migrated. The program
cannot be executed here, so the scenarios are derived from its source. Another model will later translate
the program; it will not see how you reasoned, only your scenarios, and its translation must satisfy them.
You are read-only: do not modify any file. Work only from the files under `legacy/` and the files named below.

Program: **COTRTLIC**

- Source: `legacy/app/app-transaction-type-db2/cbl/COTRTLIC.cbl` (2098 lines), family: online
- Copybooks: `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/app-transaction-type-db2/cpy/CSDB2RPY.cpy`, `legacy/app/app-transaction-type-db2/cpy/CSDB2RWY.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CSSTRPFY.cpy`, `legacy/app/cpy/CSUSR01Y.cpy`, `legacy/app/cpy/CVACT02Y.cpy`, `legacy/app/cpy/CVCRD01Y.cpy`
- Maps: LIT-THISMAP (drawn in `data/screens/LIT-THISMAP.txt`)
- Added by the session, because the card names variables as maps: `LIT-THISMAP` and `CCARD-NEXT-MAP` are fields, not map names. The program's own map is **CTRTLIA** (`LIT-THISMAP` VALUE 'CTRTLIA', `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:46`), drawn in `data/screens/CTRTLIA.txt`; any other map it sends is named by a `LIT-...MAP` field of its working storage. Use the real map names in the scenarios.
- Data: table CARDDEMO.TRANSACTION_TYPE: DECLARE; table CARDDEMO.TRANSACTION_TYPE: DELETE; table CARDDEMO.TRANSACTION_TYPE: SELECT; table CARDDEMO.TRANSACTION_TYPE: UPDATE
- Started by: transactions CTLI; control from COADM01C
- Transfers to: COADM01C, COTRTUPC; returns with transaction CTLI

Other files you may read: `data/layouts.json` (offset, length and storage of every field of every record),
`data/stores.json` (the data files, their keys and layouts), `program-cards/cards/COTRTLIC.json` (what an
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
{"program": "COTRTLIC", "scenarios": [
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

## Only for this request: behaviours no scenario judges

Scenarios for COTRTLIC already exist in `tests/scenarios/COTRTLIC/scenarios.json` (read it). An adversarial review (`adversarial-review/COTRTLIC/review.md`) found behaviours of the program that no usable scenario states: a wrong translation of them would pass. They are listed below. Write ONLY NEW scenarios (new ids, not repeating existing ones), at least one per item, derived from the source as always (the review tells you where to look, not what the answer is: read the lines yourself), each citing in `evidence` the lines that decide its outcome, in the same format and with the same rules. Your JSON block holds only the new scenarios.

Three rules of the harness that judges the scenarios, which the first answer could not know:
- a text the program shows at the terminal is compared only where it is stated as the value of a field of the screen (`then.screen.fields`, for instance the message field); a text stated only in `then.output_contains` of an online program is not compared;
- `"data_changes": []` states that no record and no row changes, and is compared; a table or file that must stay as it was after a failure is stated that way or by a change list that leaves it out;
- `given.platform` makes a scenario impossible to set up: use it only for a condition the program reads and no test can create. Do not state there the content of storage the program never reads.

- 1210-EDIT-ARRAY (COTRTLIC.cbl:1017-1046): two or more valid actions on different rows in one ENTER (D and U, U and U, D and D, in different positions): which row is the selected one, stated in `then.commarea` and in what the screen shows.
- Every message text the program moves to the message field of the screen. In the existing scenarios many are stated only in `then.output_contains` (for instance `update-deadlock` and every other scenario of 9200-UPDATE-RECORD, 9300-DELETE-RECORD and of the SQL error branches). For each such scenario write a new one (id of the old one with the suffix `-message`) that states the text as the value of the message field in `then.screen.fields`, exact, including what the program appends (SQLCODE, SQLERRM) where the source does.
- 9200-UPDATE-RECORD: the length given to the VARCHAR description (DCL-TR-DESCRIPTION-LEN) for a description shorter than the field, with leading blanks, with trailing blanks, and blank: state the stored value in `data_changes` with its exact length, trailing blanks included.
