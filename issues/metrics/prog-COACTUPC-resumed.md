# prog-COACTUPC (#28): second run, resumed after #162, stopped after translating

The agent resumed on branch `prog-COACTUPC` (after "May go on", NW14-1), merged `main` (`a8079f5`, CI green on
`684fd0b`; the commits after it touch only `issues/`, the log and the diary), and translated COACTUPC.

**What is on the branch.**

- `destination/accounts/src/main/java/org/carddemo/accounts/online/COACTUPC.java`: the program, with the paragraphs of
  `CSUTLDPY` it performs (`EDIT-DATE-CCYYMMDD` ... `-EXIT`, `EDIT-DATE-OF-BIRTH`) and the CALL of CSUTLDTC through
  `org.carddemo.sharedcore.subprogram.Csutldtc`.
- `CsLkpCdy.java`: the three condition names of `CSLKPCDY` the program tests (410, 56, 240 values, taken from the
  copybook by script; `CsLkpCdyTest` compares them with the copybook).
- `LocalFunctions.java`: TEST-NUMVAL-C and LOWER-CASE (one user each, NW1-1, NW10-1); `LocalFunctionsTest` compares them
  with the reference runtime (`src/test/resources/coactupc-functions/`, GnuCOBOL 3.2 in `carddemo-cobol-reference:local`).
- The registration `META-INF/carddemo/programs/COACTUPC`. Not added: `destination/translated/COACTUPC` (its tests are not
  all green).

**Quick run** (`tools/ci.sh --quick accounts COACTUPC`): module tests green (including the four new unit tests);
COACTUPC 166 scenarios, 162 passed, 2 cannot be set up (`given.platform`), **2 failed**.

**Why it stopped.** The two failures are scenarios the source contradicts (rule of the skill: "the source contradicts a
test"): `first-entry` and `ssn-first-invalid-skips-rest` expect blanks in ACTSSN1-3, where the program leaves the
fields at LOW-VALUES and SEND MAP ERASE shows the INITIAL of the map (`'999'`, `'99'`, `'9999'`,
`legacy/app/bms/COACTUP.bms:268, 276, 284`). Details, lines and options in the comment on #28.

**For whoever resumes.** Once the two scenarios are settled, what is left: add `destination/translated/COACTUPC`, the
quick run, the pull request (its description: the decisions listed in the comment).
