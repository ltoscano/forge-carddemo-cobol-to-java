# Blind reading of scenarios (step 5 of parity-tests-2-java)

You work out, from the COBOL source only, what a legacy program does in a few given situations. Another model
already wrote its own answer; you must NOT read it: do not open anything under `tests/scenarios/`, nor
`tests/scenario-*`, nor `.claude/skills/parity-tests-2-java/references/`. Do not modify any file except the one
output file named below. Work in `<repo>`.

Inputs, for each program assigned to you:
- `tests/review/blind/<PROGRAM>.json`: the situations, each with an `id`, a `given` (commarea fields on entry, or
  null on first entry; records in data stores by store name, key and fields; the clock) and a `when` (the key
  pressed on a map with the fields typed; or a batch run with its PARM; or a message; or a call with a commarea);
- the source under `legacy/` (find it with `program-cards/cards/<PROGRAM>.json`, field `path`), every copybook it
  copies (`legacy/app/cpy/`, `legacy/app/cpy-bms/`, and the `cpy` folders of the sub-applications), its BMS maps
  (`legacy/app/bms/...`, drawn in `data/screens/<MAP>.txt`), the record layouts in `data/layouts.json`.

For each situation, follow the control flow from the entry point and write what is observable after it, with
literal values as the program produces them (exact message text with its padding to the field length, numbers
with the picture's digits, the map and field names of the legacy without the I/O/L suffix):
`screen` (map, fields set, cursor), `transfer` (XCTL/LINK/RETURN with transid/START, program),
`commarea` (fields passed), `data_changes` (store, operation, key, fields written), `messages` (lines DISPLAYed by
a batch program, or messages put on a queue), `exit` (RETURN-CODE, or "ABEND" with the code).
Where the source does not let you decide (the given lacks a needed value, or the platform decides), write
`"undecidable": "<why>"` for that item instead of guessing. Be exact and brief; do not describe what is not changed.

Output: ONE file `tests/review/readings/<GROUP>.json`:
{"reader": "<GROUP>", "readings": [{"program": "...", "id": "...", "then": {...}, "deciding_lines":
["app/...:first-last", ...], "notes": "one or two lines: anything surprising in the source"}]}
Then reply with one line: how many situations you read, and how many you could not decide in full.
