# Finding #224: DISPLAY of a record shows its FILLER bytes (CBACT01C, CBACT02C)

## What was wrong

`DISPLAY ACCOUNT-RECORD` (`legacy/app/cbl/CBACT01C.cbl:151`, filled by `READ ACCTFILE-FILE INTO ACCOUNT-RECORD`
at `:166`) and `DISPLAY CARD-RECORD` (`legacy/app/cbl/CBACT02C.cbl:78`, filled at `:93`) show every byte of the
group, FILLER included (`CVACT01Y.cpy:17` X(178), `CVACT02Y.cpy:11` X(59)). The translations built the line from
the typed record (`Account`, `Card`), which carries no FILLER, and wrote spaces there, although the tables keep
the bytes (`filler_bytes`, decision D16). Same defect as #205 (CBACT03C, CBCUS01C).

Before the fix, on this branch with the two recorded cases (`references/cases/CBACT01C/filler-not-spaces`,
`references/cases/CBACT02C/filler-not-spaces`), `tools/ci.sh --quick accounts CBACT01C` and
`tools/ci.sh --quick cards CBACT02C` both ended with `FAIL CBACT01C: filler-not-spaces (recording)` and
`FAIL CBACT02C: filler-not-spaces (recording)`, then `ci: QUICK FAILED`.

## What was changed

The shared parts added by #223 are used as they are; nothing in the shared core changes.

- `AccountFiles.acctDataWithFiller` and `CardFiles.cardDataWithFiller`: the batch views of the two masters
  through `TableLayout.withFiller()`, as `custDataWithFiller` and `cardXrefWithFiller`.
- `CBACT01C`: ACCTFILE is read through `acctDataWithFiller`; the record read keeps its FILLER bytes next to the
  `Account`, and `accountRecord(a, filler)` (`RecordLayout.characters(values, filler)`) builds the displayed
  line. OUTFILE, ARRYFILE and VBRCFILE are built from the named fields, as in the source (`CBACT01C.cbl:215-315`
  moves fields, never the group), and do not change. `accountRecord(Account)` (FILLER as spaces) is kept,
  unchanged in what it returns, because CBSTM03B calls it (`CBSTM03B.java:188`); this program no longer uses it.
- `CBACT02C`: CARDFILE is read through `cardDataWithFiller`; `cardRecord(c, filler)` replaces `cardRecord(c)`,
  which nothing else called.
- `CBACT01CTest` and `CBACT02CTest` asserted the FILLER as spaces, which is the defect: they now pass a
  non-blank FILLER and expect it in the line.

After the fix both quick runs end with `ci: QUICK OK` (gate: 44 programs, 1077 tests passed, 0 problems).

## CBSTM03B and CBSTM03A: the FILLER reaches no output

CBSTM03B returns to CBSTM03A the record it read, `READ ... INTO LK-M03B-FLDT` (`CBSTM03B.CBL:141,165,190,215`),
and the translation hands back that record with its FILLER as spaces. Reading `legacy/app/cbl/CBSTM03A.CBL`,
no byte of those FILLERs can reach an output of CBSTM03A:

- The returned area `WS-M03B-FLDT` X(1000) (`:83`) is only moved, whole, into the four records:
  `CARD-XREF-RECORD` (`:364`), `CUSTOMER-RECORD` (`:388`, layout `CUSTREC.cpy`, FILLER X(168) at `:23`),
  `ACCOUNT-RECORD` (`:412`) and `TRNX-RECORD` (`:756`, `:839`). It is never displayed or written, and neither is
  `WS-M03B-AREA`.
- The four records are never referenced as groups after that: no `DISPLAY`, `WRITE ... FROM`, `MOVE` or
  `STRING` of `CARD-XREF-RECORD`, `CUSTOMER-RECORD`, `ACCOUNT-RECORD` or `TRNX-RECORD` (search of the source for
  the four names gives only the lines above). A FILLER has no name, so it can only be reached through its group.
- The one group that holds a FILLER and is moved further is `TRNX-REST` (318 bytes, `COSTM01.CPY`, FILLER X(20)
  at its end): `MOVE TRNX-REST TO WS-TRAN-REST (CR-CNT, TR-CNT)` (`:829`) and back
  `MOVE WS-TRAN-REST (CR-JMP, TR-JMP) TO TRNX-REST` (`:426-427`). `WS-TRNX-TABLE` (`:225-230`) is never displayed
  or written either; after the move back only named fields are used: `TRNX-ID`, `TRNX-DESC`, `TRNX-AMT`
  (`:676-678`, written at `:679` and `:687-716`) and `TRNX-AMT` in the total (`:429`).
- Every value that reaches STMT-FILE or HTML-FILE is a named field: the customer's names, address lines, state,
  country, zip and FICO score (`:462-485`), `ACCT-ID` and `ACCT-CURR-BAL` (`:483-484`, `:529`), and the three
  transaction fields above. The cross-reference fields are used only as keys and for comparison (`:372`, `:396`,
  `:419-420`); `TRNX-CARD-NUM` only for grouping (`:757`, `:819-830`).

So the spaces in the FILLER of the records CBSTM03B hands back cannot change STMTFILE, HTMLFILE or SYSOUT of
CBSTM03A. CBSTM03B was not changed.

## Not done

- The full `tools/ci.sh` was not run locally: only the two quick runs; the checks of the pull request run the
  full acceptance.
- CBSTM03B still returns the FILLER as spaces; by the reading above this is not observable, and it was left as
  it is, as asked. No case was recorded to show it by execution.
- `CBACT04C.java:545-554` lays in the FILLER of TRAN-CAT-BAL-RECORD with a local splice that could now use
  `RecordLayout.characters(values, filler)` (noted in `finding-205.md`): not touched, it is correct.
- The check `protected-paths` fails by design: the branch adds two reference cases and changes the count of
  `ReferenceHarnessProofIT.the_cases_are_all_there` to 61.
