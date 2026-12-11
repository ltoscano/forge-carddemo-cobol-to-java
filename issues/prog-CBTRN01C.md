# CBTRN01C: translate (batch-not-run-by-any-jcl, 494 lines)

*Unit `prog-CBTRN01C` · context `transactions` · module `destination/transactions` · stage 3, place 4 in its context*

## What to do

Translate the legacy program **CBTRN01C** (`legacy/app/cbl/CBTRN01C.cbl`, 494 lines, batch-not-run-by-any-jcl) into the module `destination/transactions`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBTRN01C.cbl`
- Copybooks: `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT02Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVCUS01Y.cpy`, `legacy/app/cpy/CVTRA05Y.cpy`, `legacy/app/cpy/CVTRA06Y.cpy`
- Started by: another program
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: `accounts` (through its `api` package, see `destination/transactions/CONTEXT.md`), `cards` (through its `api` package, see `destination/transactions/CONTEXT.md`)
- Program card: `program-cards/cards/CBTRN01C.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `data-transactions`: transactions: data access and the interfaces offered to other contexts
- `shared-batch-api-input`: shared core: an indexed INPUT file of a batch program read through another context's api (SEQUENTIAL from a browse, RANDOM by key)
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBTRN01C is not translated yet`. They rest on **recordings of the legacy program**.
- Recorded cases: 8 (`references/cases/CBTRN01C/`: no-acctfile, no-cardfile, no-custfile, no-dalytran, no-tranfile, no-xreffile, s6-contract, unknown-card-and-account)
- Scenarios: 0

## Done when

```bash
tools/ci.sh CBTRN01C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick transactions <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M6, M15, C7, C10, S6, R13, R15, I8, A7, AI3, AIR1, CB1, CB2, CB3, CB4, CB5, CBR1, CBR2, SBH2, SBH3, SBH4, SBHR1, AAR2

- Before writing, read `destination/transactions/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBTRN01C`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
