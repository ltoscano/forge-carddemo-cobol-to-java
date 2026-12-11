You wrote the scenarios in `tests/scenarios/COACTUPC/scenarios.json` from the COBOL source. A translation of COACTUPC
that passes 162 of the 164 runnable scenarios fails two of them, and a reviewer says the two scenarios are wrong,
not the translation. Decide from the sources only (read-only; change no file).

The claim. In `first-entry` and `ssn-first-invalid-skips-rest` the program moves LOW-VALUES to the output fields
ACTSSN1O, ACTSSN2O, ACTSSN3O (first entry), or leaves ACTSSN2O and ACTSSN3O at LOW-VALUES (second scenario), and
sends the map with ERASE and without DATAONLY. A field of the symbolic map that holds nulls is not sent, so the
terminal shows the INITIAL value of the physical map: `app/bms/COACTUP.bms:264-284` gives ACTSSN1 INITIAL='999',
ACTSSN2 INITIAL='99', ACTSSN3 INITIAL='9999'. The scenarios expect blanks there.

Questions.
1. Follow the path of each of the two scenarios in `app/cbl/COACTUPC.cbl` and say what ACTSSN1O, ACTSSN2O and
   ACTSSN3O hold at the SEND MAP, with the lines.
2. Is the SEND a full send (map and data, ERASE)? With the lines.
3. What does the terminal show in the three fields, for each scenario? Answer with a JSON object
   {"first-entry": {"ACTSSN1": "...", "ACTSSN2": "...", "ACTSSN3": "..."}, "ssn-first-invalid-skips-rest": {...}}
   holding the values `then.screen.fields` should state, and say whether any other expected value of the two
   scenarios changes for the same reason (another field left at nulls whose INITIAL is not blank).
