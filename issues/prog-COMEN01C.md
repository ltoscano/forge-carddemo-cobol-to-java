# COMEN01C: translate (online, 308 lines)

*Unit `prog-COMEN01C` · context `no-shared-data` · module `destination/no-shared-data` · stage 1, place 3 in its context*

## What to do

Translate the legacy program **COMEN01C** (`legacy/app/cbl/COMEN01C.cbl`, 308 lines, online) into the module `destination/no-shared-data`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/COMEN01C.cbl`
- Copybooks: `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/cpy-bms/COMEN01.CPY`, `legacy/app/cpy/COMEN02Y.cpy`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CSUSR01Y.cpy`
- Started by: transactions CM00
- Screens: COMEN1A (`data/screens/COMEN1A.txt`)
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/COMEN01C.json`

## Depends on

- `shared-online-pieces`: shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)

Do not start before these are merged.

## Tests

The tests exist already and are red with `COMEN01C is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 21 (`tests/scenarios/COMEN01C/scenarios.json`), of which 18 can be run; the others cannot be set up and are not asked of you: given.platform: a condition of the platform that no test can create (On entry without a COMMAREA, uninitialised working-storage field CDEMO-TO-PROGRAM contains "        ".); given.platform: a condition of the platform that no test can create (On entry without a COMMAREA, uninitialised working-storage field CDEMO-TO-PROGRAM contains "COACTVWC".); then: nothing it states can be compared (then.output_contains[]: text of an online program (prose, or a DISPLAY): no contract carries it (P9))

## Done when

```bash
tools/ci.sh COMEN01C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick no-shared-data <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M55, M58, PC10, I5, I6, CM1, CM2, CM3, CN5, BPR3, ULR1, TL9

- Before writing, read `destination/no-shared-data/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-COMEN01C`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/no-shared-data/` and `destination/translated/<PROGRAM>`. If the build needs a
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
