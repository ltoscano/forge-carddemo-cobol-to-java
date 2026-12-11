# prog-COCRDLIC (issue #5): run 1, stopped (needs-attention)

## What was done

- `destination/cards/src/main/java/org/carddemo/cards/online/COCRDLIC.java`: the whole program translated
  (`legacy/app/cbl/COCRDLIC.cbl`, 1459 lines; every paragraph that is performed), registered in
  `META-INF/services/org.carddemo.sharedcore.program.OnlineProgram`. Built on the shared core only (CcWorkArea,
  CardDemoCommarea, Commarea, SymbolicMap, WsDateTime, Cics, Dfhresp, Dfhbmsca) and on `CardFiles.cardData` of the
  module for the browse of CARDDAT.
- `destination/translated/COCRDLIC` is **not** added: 12 of its 40 scenarios are red for a reason outside the
  translation (below).

## Result

`tools/ci.sh COCRDLIC` on the branch: module tests and conformance green (21 rules, 0 failed); COCRDLIC 40 scenarios,
28 passed, 12 failed, 0 cannot be set up. `python3 tools/protected_paths.py --base origin/main`: 0 protected files.

## Why it stopped

The 12 red scenarios differ only in fields of the received commarea that the scenario does not give:
`WS-CA-SCREEN-NUM`, `WS-CA-LAST-PAGE-DISPLAYED`, `WS-CA-FIRST-CARD-ACCT-ID`. The other model wrote the scenarios with
defaults for omitted commarea fields that are stated only in the prose of `tests/scenarios/COCRDLIC/codex-answer.md`
(line 3: "omitted fields are initialized, except CDEMO-USER-TYPE defaults to "U", WS-CA-SCREEN-NUM to "1",
WS-CA-LAST-PAGE-DISPLAYED to "9", and unused saved rows to LOW-VALUES"); the normalization did not carry them into
`given`, and the harness passes only the fields given (the others are LOW-VALUES, OP4). A translation cannot pass them
without inventing those values. Experiment (not committed): the eight non-row fields of WS-THIS-PROGCOMMAREA added
with those defaults to the `given.commarea` of the 38 scenarios that have one, where not given (255 values): **40 of
40 pass**, with the translation unchanged. Four other programs state similar conventions in the same prose
(`COACTVWC`, `COPAUS1C`, `COTRTLIC`, `COTRN00C`: `grep -l -i -E 'omitted (commarea )?fields|defaults to'
tests/scenarios/*/codex-answer.md`); not checked further.

## Decisions taken (to be copied into decision-log.md by whoever reviews)

1. Non-digit bytes in an unsigned DISPLAY field of the commarea used in a numeric condition or computation
   (`IF WS-CA-SCREEN-NUM = 0`, `ADD +1`, the 88 levels on PIC 9): read the low half of each byte as the digit, as PACK
   does under the default NUMPROC(NOPFD) (X'00' and a space are 0) / treat the field as equal to no number
   (COCRDSLC's `numericZero`) / refuse. **Chosen: the first**, the IBM default; with the defaults of the scenarios it
   changes no outcome. Differs from COCRDSLC's choice for `CDEMO-ACCT-ID = 0`.
2. A forced DUPREC on READNEXT or READPREV: performed (the record is read and the browse moves) / not performed.
   **Performed**: the program handles DUPREC as a record read (`COCRDLIC.cbl:1157-1158, 1305-1306, 1333-1334`), and
   `pf8-full-page-uses-unfiltered-duplicate-lookahead` expects the record read with it.
3. A STARTBR forced to fail opens no browse; a read after it answers INVREQ unless forced; ENDBR without a browse does
   nothing / model the INVREQ of ENDBR (an AEIP abend, ENDBR has no RESP, `:1258`, `:1375`). **Nothing**: the source
   shows no abend there and the shared core models no platform abend of a command without RESP; the scenarios
   `first-entry-empty-file` and `failed-forward-start-is-not-reported-directly` end normally.
4. `WS-EDIT-SELECT(I-SELECTED)` with I-SELECTED = 0 (`:518`, `:546`): read as the byte before the array, the last byte
   of WS-EDIT-SELECT-COUNTER (X'0C' after INITIALIZE), neither S nor U / an error. **The first** (subscripts not checked).
5. CARD-RECORD after a read that brings no record keeps the last record read (CICS leaves the INTO area alone); it is
   what `:1236-1237` copies to the last key on ENDFILE. The scenarios leave that key out.
6. `MOVE DFHBMPRO TO CRDSEL4A OF CCRDLIAI I` (`:789-790`, I a second receiver): not translated, nothing reads I after it.
7. The 12 red scenarios: stop and ask for the defaults to be stated in `given` / put the defaults in the program /
   edit the scenarios. **Stop**: the other two go around what judges.

## Written that is not specific to this unit

Nothing. (`numericValue`, the nibble reading of decision 1, is private to the program; if the reviewer accepts the
decision, it is a candidate for `Commarea` in the shared core, since COCRDSLC answers the same question differently.)

## What surprised

The list ignores the user type ("only the ones associated with ACCT in COMMAREA if user is not admin", `:4-7`, is not
implemented); STARTBR responses are never tested; ENDFILE in the backward loop is a "File Error"; a selection
transfers the row saved by the previous task even when the filters changed; PF3 from another program relists.
