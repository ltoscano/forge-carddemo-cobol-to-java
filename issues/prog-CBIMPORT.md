# CBIMPORT: translate (batch, 487 lines)

*Unit `prog-CBIMPORT` · context `export-import` · module `destination/export-import` · stage 4, place 2 in its context*

## What to do

Translate the legacy program **CBIMPORT** (`legacy/app/cbl/CBIMPORT.cbl`, 487 lines, batch) into the module `destination/export-import`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBIMPORT.cbl`
- Copybooks: `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT02Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVCUS01Y.cpy`, `legacy/app/cpy/CVEXPORT.cpy`, `legacy/app/cpy/CVTRA05Y.cpy`
- Started by: jobs CBIMPORT (app/jcl/CBIMPORT.jcl)
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/CBIMPORT.json`

## Depends on

- `data-export-import`: export-import: data access and the interfaces offered to other contexts
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBIMPORT is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 24 (`tests/scenarios/CBIMPORT/scenarios.json`), of which 22 can be run; the others cannot be set up and are not asked of you: then: store ERROUT has no field layout (text): its records cannot be built from fields

## Done when

```bash
tools/ci.sh CBIMPORT
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick export-import <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M7, M15, C10, D6, D7, R4, R7, X1, X2, X3, X4, X5, CUR1, CBIR2, RAR1, CBIR1, CBI1, CBI2, CBI3, CBI4, CBI5, CBIR3, CBX3, CBX5, CBXR2, PUR1

- Before writing, read `destination/export-import/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBIMPORT`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/export-import/` and `destination/translated/<PROGRAM>`. If the build needs a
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
