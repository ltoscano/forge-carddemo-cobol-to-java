# CBACT01C: translate (batch, 430 lines)

*Unit `prog-CBACT01C` · context `accounts` · module `destination/accounts` · stage 2, place 4 in its context*

## What to do

Translate the legacy program **CBACT01C** (`legacy/app/cbl/CBACT01C.cbl`, 430 lines, batch) into the module `destination/accounts`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBACT01C.cbl`
- Copybooks: `legacy/app/cpy/CODATECN.cpy`, `legacy/app/cpy/CVACT01Y.cpy`
- Started by: jobs READACCT (app/jcl/READACCT.jcl)
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/CBACT01C.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBACT01C is not translated yet`. They rest on **recordings of the legacy program**.
- Recorded cases: 2 (`references/cases/CBACT01C/`: no-acctfile, readacct-step05)
- Scenarios: 0

## Done when

```bash
tools/ci.sh CBACT01C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick accounts <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M27, D2, R6, P5, I13, A7, M74, CUR1, RA1, RA2, RA3, RA4, RA5, RA6, RA7, RAR1, AIR1, CB1

- Before writing, read `destination/accounts/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBACT01C`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
