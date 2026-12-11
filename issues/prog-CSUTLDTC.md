# CSUTLDTC: translate (subprogram, 157 lines)

*Unit `prog-CSUTLDTC` · context `transactions` · module `destination/transactions` · stage 3, place 2 in its context*

## What to do

Translate the legacy program **CSUTLDTC** (`legacy/app/cbl/CSUTLDTC.cbl`, 157 lines, subprogram) into the module `destination/transactions`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CSUTLDTC.cbl`
- Copybooks: none
- Started by: another program
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/CSUTLDTC.json`

## Depends on

- `data-transactions`: transactions: data access and the interfaces offered to other contexts

Do not start before these are merged.

## Tests

The tests exist already and are red with `CSUTLDTC is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 13 (`tests/scenarios/CSUTLDTC/scenarios.json`), of which 13 can be run; the others cannot be set up and are not asked of you

## Done when

```bash
tools/ci.sh CSUTLDTC
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick transactions <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): R4, P2, DC1, DC2, DC4, DC5, ADRR1, FMR1, AUPR1, AUPR2, AUPR3, AUD1, AUD2, TAD3, TAD4, TAR1

- Before writing, read `destination/transactions/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CSUTLDTC`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/transactions/` and `destination/translated/<PROGRAM>`. If the build needs a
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
