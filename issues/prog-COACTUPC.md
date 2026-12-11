# COACTUPC: translate (online, 4236 lines)

*Unit `prog-COACTUPC` · context `accounts` · module `destination/accounts` · stage 2, place 8 in its context*

## What to do

Translate the legacy program **COACTUPC** (`legacy/app/cbl/COACTUPC.cbl`, 4236 lines, online) into the module `destination/accounts`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/COACTUPC.cbl`
- Copybooks: `legacy/app/cpy-bms/COACTUP.CPY`, `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/cpy/CSLKPCDY.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CSMSG02Y.cpy`, `legacy/app/cpy/CSSETATY.cpy`, `legacy/app/cpy/CSSTRPFY.cpy`, `legacy/app/cpy/CSUSR01Y.cpy`, `legacy/app/cpy/CSUTLDPY.cpy`, `legacy/app/cpy/CSUTLDWY.cpy`, `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVCRD01Y.cpy`, `legacy/app/cpy/CVCUS01Y.cpy`
- Started by: transactions CAUP
- Screens: LIT-THISMAP (`data/screens/LIT-THISMAP.txt`)
- Calls: no program of the application
- Uses data of other contexts: `cards` (through its `api` package, see `destination/accounts/CONTEXT.md`)
- Program card: `program-cards/cards/COACTUPC.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `shared-commarea-numeric`: shared core: one reading of a numeric commarea field that holds non-digits (comparison, condition name, numeric MOVE)
- `shared-date-routines`: shared core: what the reviews of #28 and #36 owed (CSUTLDTC and CEEDAYS moved out of transactions; the paragraph Z-GET-DB2-FORMAT-TIMESTAMP)
- `shared-functions-mq-reasons`: shared core: what the stops of #13 and #25 owed (FUNCTION TEST-NUMVAL, INTEGER-OF-DATE and DATE-OF-INTEGER; an MQ reason code forced by name)
- `shared-online-abend-keys`: shared core: the abend routine, the key handling and the text and number functions of the online programs
- `shared-online-pieces`: shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)
- `shared-string-statement`: shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

Do not start before these are merged.

## Tests

The tests exist already and are red with `COACTUPC is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 166 (`tests/scenarios/COACTUPC/scenarios.json`), of which 164 can be run; the others cannot be set up and are not asked of you: given.platform: a condition of the platform that no test can create (Before the test at COACTUPC.cbl:880-882 and before DFHCOMMAREA is copied, uninitialised CARDDEMO-COMMAREA storage contains CDEMO-FROM-PROGRAM as eight spaces and CDEMO-PGM-CONTEXT as "0".); given.platform: a condition of the platform that no test can create (Before the test at COACTUPC.cbl:880-882 and before DFHCOMMAREA is copied, uninitialised CARDDEMO-COMMAREA storage contains CDEMO-FROM-PROGRAM as eight spaces and CDEMO-PGM-CONTEXT as "1".)

## Done when

```bash
tools/ci.sh COACTUPC
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick accounts <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M62, P2, P8, P12, PC2, PC6, K8, T11, SA4, SA6, UPR1, AUPR4, TPR1, TPR2, FMR1, AUPR1, AUPR2, AUPR3, AUPR5, AUD1, AUD2, AUD3, AUD4, AUD5, AUD6, AUD7, AUD8, AUD9, AUD10, AUPR6, TAD4

- Before writing, read `destination/accounts/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-COACTUPC`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/accounts/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change `destination/shared-core/` or another context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
