You are writing test scenarios for one program of a legacy application that is being migrated. The program
cannot be executed here, so the scenarios are derived from its source. Another model will later translate
the program; it will not see how you reasoned, only your scenarios, and its translation must satisfy them.
You are read-only: do not modify any file. Work only from the files under `legacy/` and the files named below.

Program: **COACTUPC**

- Source: `legacy/app/cbl/COACTUPC.cbl` (4236 lines), family: online
- Copybooks: `legacy/app/cpy-bms/COACTUP.CPY`, `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/cpy/CSLKPCDY.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CSMSG02Y.cpy`, `legacy/app/cpy/CSSETATY.cpy`, `legacy/app/cpy/CSSTRPFY.cpy`, `legacy/app/cpy/CSUSR01Y.cpy`, `legacy/app/cpy/CSUTLDPY.cpy`, `legacy/app/cpy/CSUTLDWY.cpy`, `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVCRD01Y.cpy`, `legacy/app/cpy/CVCUS01Y.cpy`
- Maps: CCARD-NEXT-MAP (drawn in `data/screens/CCARD-NEXT-MAP.txt`), LIT-THISMAP (drawn in `data/screens/LIT-THISMAP.txt`)
- Added by the session, because the card names variables as maps: `LIT-THISMAP` and `CCARD-NEXT-MAP` are fields, not map names. The program's own map is **CACTUPA** (`LIT-THISMAP` VALUE 'CACTUPA', `app/cbl/COACTUPC.cbl:539-540`), drawn in `data/screens/CACTUPA.txt`; any other map it sends is named by a `LIT-...MAP` field of its working storage. Use the real map names in the scenarios.
- Data: ACCTDAT (AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS): READ, REWRITE; CUSTDAT (AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS): READ, REWRITE; CXACAIX (AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH): READ
- Started by: transactions CAUP; control from COMEN01C
- Transfers to: COMEN01C; returns with transaction CAUP

Other files you may read: `data/layouts.json` (offset, length and storage of every field of every record),
`data/stores.json` (the data files, their keys and layouts), `program-cards/cards/COACTUPC.json` (what an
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
{"program": "COACTUPC", "scenarios": [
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

Scenarios for COACTUPC already exist in `tests/scenarios/COACTUPC/scenarios.json` (read it). An adversarial review (`adversarial-review/COACTUPC/review.md`) found behaviours of the program that no usable scenario states: a wrong translation of them would pass. They are listed below. Write ONLY NEW scenarios (new ids, not repeating existing ones), at least one per item, derived from the source as always (the review tells you where to look, not what the answer is: read the lines yourself), each citing in `evidence` the lines that decide its outcome, in the same format and with the same rules. Your JSON block holds only the new scenarios.

Three rules of the harness that judges the scenarios, which the first answer could not know:
- a text the program shows at the terminal is compared only where it is stated as the value of a field of the screen (`then.screen.fields`, for instance the message field); a text stated only in `then.output_contains` of an online program is not compared;
- `"data_changes": []` states that no record and no row changes, and is compared; a table or file that must stay as it was after a failure is stated that way or by a change list that leaves it out;
- `given.platform` makes a scenario impossible to set up: use it only for a condition the program reads and no test can create. Do not state there the content of storage the program never reads.

- 9700-CHECK-CHANGE-IN-REC (COACTUPC.cbl, lines 4109-4193): the record read for update is compared with the values fetched earlier, field by field. Existing scenarios change only ACCT-CURR-BAL and CUST-FICO-CREDIT-SCORE between fetch and save. Write one scenario for EACH other field compared there (one field changed by another user per scenario, account fields and customer fields), stating what is shown and that nothing is rewritten.
- The edited amounts shown on the screen (edit picture WS-EDIT-CURRENCY-9-2-F, COACTUPC.cbl:371 and its uses): every amount in the existing scenarios is below 1,000,000.00. Write scenarios that fetch an account whose amounts are at least 1,000,000.00, at least 1,000,000,000.00 where the field allows it, and negative, stating the exact text of each amount field shown.
- 9600-WRITE-PROCESSING (COACTUPC.cbl:3888-4105): after a REWRITE of the account file that fails, what happens to the customer record. State the data changes exactly (see the rule on `data_changes` above). Likewise for a failure of the second REWRITE: what is left of the first.
