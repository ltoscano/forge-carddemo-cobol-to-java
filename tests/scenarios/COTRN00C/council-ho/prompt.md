You wrote the scenarios in `tests/scenarios/COTRN00C/scenarios.json` from the COBOL source
(`legacy/app/cbl/COTRN00C.cbl`). The test harness has just begun to compare `then.screen.send_count`, and two of
your scenarios now fail against a translation that passes the other 37 runnable ones:
`pf8-error-on-discard-keeps-old-page` and `pf7-endfile-on-discard-preserves-old-page`. Both state `send_count: 2`;
the translated program makes 3 SENDs. Decide from the sources only (read-only; change no file).

Facts of the harness. A store a scenario gives no record for is empty (TRANSACT here: neither scenario has
`given.data`). A command with no forced response in `given.responses` runs against that data: a STARTBR on an empty
TRANSACT answers NOTFND. A forced response is applied to the stated occurrence of the stated command only.

The reading offered. With TRANSACT empty, the STARTBR of the page (around `COTRN00C.cbl:591-611`) answers NOTFND,
the program takes its NOTFND path and sends the map once more than you counted. Either the scenarios meant a
TRANSACT file with records (then `given.data` lacks them), or the count is 3 and other expected values (the
message, the cursor, the fields) follow the NOTFND path.

Questions.
1. For each of the two scenarios, follow the path in the source, command by command, under the facts above, and
   list every SEND made, with the lines.
2. Say which correction keeps the purpose each scenario states: adding records to `given.data` (and which, with
   every field a TRANSACT record needs: follow the form of the other scenarios of the file, where records are
   given with TRAN-ID and the stated defaults TRAN-DESC, TRAN-AMT, TRAN-ORIG-TS), or restating `then`.
3. Answer with one JSON object {"scenarios": [ ... ]} holding the two scenarios in full, corrected, in the format
   of the file, with every key they have now. Change nothing that does not follow from the correction.
