# COCRDLIC: translate (online, 1459 lines)

*Unit `prog-COCRDLIC` · context `cards` · module `destination/cards` · stage 1, place 5 in its context*

## What to do

Translate the legacy program **COCRDLIC** (`legacy/app/cbl/COCRDLIC.cbl`, 1459 lines, online) into the module `destination/cards`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/COCRDLIC.cbl`
- Copybooks: `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/cpy-bms/COCRDLI.CPY`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CSSTRPFY.cpy`, `legacy/app/cpy/CSUSR01Y.cpy`, `legacy/app/cpy/CVACT02Y.cpy`, `legacy/app/cpy/CVCRD01Y.cpy`
- Started by: transactions CCLI
- Screens: LIT-THISMAP (`data/screens/LIT-THISMAP.txt`)
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/COCRDLIC.json`

## Depends on

- `data-cards`: cards: data access and the interfaces offered to other contexts
- `shared-online-abend-keys`: shared core: the abend routine, the key handling and the text and number functions of the online programs
- `shared-online-pieces`: shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)

Do not start before these are merged.

## Tests

The tests exist already and are red with `COCRDLIC is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 40 (`tests/scenarios/COCRDLIC/scenarios.json`), of which 40 can be run; the others cannot be set up and are not asked of you

## Done when

```bash
tools/ci.sh COCRDLIC
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick cards <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): P8, UR1, LR1, M66, LR2, LC1, LC2, LC4, LR3, CN3, CN8, CN9, UU2, UL2, UL3, TLI4, AVR1

- Before writing, read `destination/cards/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-COCRDLIC`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/cards/` and `destination/translated/<PROGRAM>`. If the build needs a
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
