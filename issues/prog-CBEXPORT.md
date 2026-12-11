# CBEXPORT: translate (batch, 582 lines)

*Unit `prog-CBEXPORT` · context `export-import` · module `destination/export-import` · stage 4, place 3 in its context*

## What to do

Translate the legacy program **CBEXPORT** (`legacy/app/cbl/CBEXPORT.cbl`, 582 lines, batch) into the module `destination/export-import`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBEXPORT.cbl`
- Copybooks: `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT02Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVCUS01Y.cpy`, `legacy/app/cpy/CVEXPORT.cpy`, `legacy/app/cpy/CVTRA05Y.cpy`
- Started by: jobs CBEXPORT (app/jcl/CBEXPORT.jcl)
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: `accounts` (through its `api` package, see `destination/export-import/CONTEXT.md`), `cards` (through its `api` package, see `destination/export-import/CONTEXT.md`), `transactions` (through its `api` package, see `destination/export-import/CONTEXT.md`)
- Program card: `program-cards/cards/CBEXPORT.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `data-export-import`: export-import: data access and the interfaces offered to other contexts
- `data-transactions`: transactions: data access and the interfaces offered to other contexts
- `shared-batch-api-input`: shared core: an indexed INPUT file of a batch program read through another context's api (SEQUENTIAL from a browse, RANDOM by key)
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)
- `shared-string-statement`: shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBEXPORT is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 19 (`tests/scenarios/CBEXPORT/scenarios.json`), of which 17 can be run; the others cannot be set up and are not asked of you: then: field EXPORT-TIMESTAMP(1:22) is not in layout CVEXPORT:EXPORT-RECORD of EXPFILE

## Done when

```bash
tools/ci.sh CBEXPORT
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick export-import <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): D7, R4, R7, K6, BF4, A7, TX4, X1, X2, X4, X5, M74, CUR1, SBR1, RAR1, AIR1, CBI1, CBI2, CBIR3, CBX1, CBX2, CBX3, CBX4, CBX5, CBXR1, CBXR2, PUR1, IOR1

- Before writing, read `destination/export-import/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBEXPORT`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
