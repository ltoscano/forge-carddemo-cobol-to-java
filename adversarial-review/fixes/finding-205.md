# Finding #205: DISPLAY of a record shows its FILLER bytes (CBACT03C, CBCUS01C)

## What was wrong

`DISPLAY CARD-XREF-RECORD` (`legacy/app/cbl/CBACT03C.cbl:78,96`) and `DISPLAY CUSTOMER-RECORD`
(`legacy/app/cbl/CBCUS01C.cbl:78,96`) show every byte of the group, FILLER included (`CVACT03Y.cpy:8` X(14),
`CVCUS01Y.cpy:23` X(168)). The translations built the line from the typed record (`CardCrossReference`,
`Customer`), which carries no FILLER, and wrote spaces there. The tables keep the bytes (`filler_bytes`,
decision D16), so the information was available but not read. No shipped record has a non-blank FILLER, so the
recorded cases did not see it; the two cases of the adversarial review do.

## What was changed

- Shared core, `TableLayout.withFiller()` and the record `TableLayout.WithFiller<R>(record, filler)`: the same
  table read with its `filler_bytes` next to the typed record, for a layout whose FILLER is outside the record
  type. Nothing else in `TableLayout` or `KeyedTable` changes.
- Shared core, `RecordLayout.characters(values, filler)`: as `characters(values)`, with the FILLER elements
  holding the given bytes in offset order instead of spaces; a filler of the wrong length is refused.
- `CardFiles.cardXrefWithFiller` and `AccountFiles.custDataWithFiller`: the batch views of the two files
  through `withFiller()`.
- `CBACT03C.cardXrefRecord(x, filler)` and `CBCUS01C.customerRecord(c, filler)`: the displayed line carries
  the FILLER bytes of the record read. `CBCUS01C.customerRecord(c)` (FILLER as spaces) is kept only because
  CBSTM03B calls it (see below).
- `CBACT03CTest` and `CBCUS01CTest` asserted the FILLER as spaces, which is the defect: they now pass a
  non-blank FILLER and expect it in the line.
- `references/cases/CBACT03C/filler-not-spaces` and `references/cases/CBCUS01C/filler-not-spaces`: copied byte
  for byte from `adversarial-review/`; only the docstring of the CBACT03C `make_inputs.py` names its new path.

Before the fix both quick runs ended with `FAIL <PROGRAM>: filler-not-spaces (recording)`; after it,
`tools/ci.sh --quick cards CBACT03C` and `tools/ci.sh --quick accounts CBCUS01C` end with `ci: QUICK OK`
(gate: 44 programs, 0 problems).

## The same pattern elsewhere (not fixed)

| Program | Source | Java | What it shows |
| --- | --- | --- | --- |
| CBACT01C | `DISPLAY ACCOUNT-RECORD`, `CBACT01C.cbl:151`; FILLER X(178) at `CVACT01Y.cpy:17` | `CBACT01C.accountRecord(Account)`, `destination/accounts/.../batch/CBACT01C.java:445` | FILLER as spaces |
| CBACT02C | `DISPLAY CARD-RECORD`, `CBACT02C.cbl:78`; FILLER X(59) at `CVACT02Y.cpy:11` | `CBACT02C.cardRecord(Card)`, `destination/cards/.../batch/CBACT02C.java:173` | FILLER as spaces |
| CBSTM03B | `READ ... INTO LK-M03B-FLDT`, `CBSTM03B.CBL:141,165,190,215` (TRNX-RECORD FILLER X(20) `COSTM01.CPY:36`, CVACT03Y, CVCUS01Y, CVACT01Y) | `CBSTM03B.trnxRecord`, `cardXrefRecord` (`CBSTM03B.java:282,300`), `CBCUS01C.customerRecord(Customer)`, `CBACT01C.accountRecord(Account)` | the record handed to CBSTM03A has its FILLER as spaces. CBSTM03A moves it into its records (`CBSTM03A.CBL:364,388,412,756,839`) and displays none of them; whether the FILLER reaches an output was not checked |

Checked and not affected: CBACT04C (`DISPLAY TRAN-CAT-BAL-RECORD`, `CBACT04C.cbl:193`: `TranCatBalRecord`
carries its FILLER and the program lays it in, `CBACT04C.java:545-554`, a local splice that could now use
`RecordLayout.characters(values, filler)`), CBTRN01C (`DISPLAY DALYTRAN-RECORD`, `CBTRN01C.cbl:168`: the bytes
of the sequential record), CBTRN03C (`DISPLAY TRAN-RECORD`, `CBTRN03C.cbl:180`: the bytes read). REWRITEs keep
the stored FILLER (`KeyedTable`, decision K4). CBIMPORT writes records built by INITIALIZE and MOVE
(`CBIMPORT.cbl:290-312` and following), not records read from a file: not this pattern.

## Not done

- The programs listed above are not fixed.
- The full `tools/ci.sh` was not run locally: only the two quick runs; the checks of the pull request run the
  full acceptance.
- The check `protected-paths` fails by design: the pull request adds two reference cases.
