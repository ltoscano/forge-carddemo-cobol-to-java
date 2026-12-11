# CBTRN02C: translate (batch, 731 lines)

*Unit `prog-CBTRN02C` · context `transactions` · module `destination/transactions` · stage 3, place 10 in its context*

## What to do

Translate the legacy program **CBTRN02C** (`legacy/app/cbl/CBTRN02C.cbl`, 731 lines, batch) into the module `destination/transactions`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBTRN02C.cbl`
- Copybooks: `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVTRA01Y.cpy`, `legacy/app/cpy/CVTRA05Y.cpy`, `legacy/app/cpy/CVTRA06Y.cpy`
- Started by: jobs POSTTRAN (app/jcl/POSTTRAN.jcl)
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: `accounts` (through its `api` package, see `destination/transactions/CONTEXT.md`), `cards` (through its `api` package, see `destination/transactions/CONTEXT.md`)
- Program card: `program-cards/cards/CBTRN02C.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `data-transactions`: transactions: data access and the interfaces offered to other contexts
- `shared-batch-api-input`: shared core: an indexed INPUT file of a batch program read through another context's api (SEQUENTIAL from a browse, RANDOM by key)
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)
- `shared-batch-helpers`: shared core: the small helpers the reviews owed (a field of a record layout by name, INVALID KEY, DISPLAY of an unsigned PIC 9(n), SPACES OR LOW-VALUES)
- `shared-date-routines`: shared core: what the reviews of #28 and #36 owed (CSUTLDTC and CEEDAYS moved out of transactions; the paragraph Z-GET-DB2-FORMAT-TIMESTAMP)
- `shared-indexed-open-output`: shared core: OPEN OUTPUT of an indexed file empties its table (T2R2, BF12 overturned)

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBTRN02C is not translated yet`. They rest on **recordings of the legacy program**.
- Recorded cases: 7 (`references/cases/CBTRN02C/`: duplicate-tran-id, no-acctfile, no-dalytran, no-tcatbalf, no-xreffile, posttran-step15, validation-rejects)
- Scenarios: 0

## Done when

```bash
tools/ci.sh CBTRN02C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick transactions <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M15, M21, M28, M62, C2, C3, S5, F9, F14, D9, R7, R8, R11, R12, R15, I8, A2, A6, A7, TX1, RAR1, AIR1, CB1, CBR2, SBH2, IO5, IOR1, AUPR6, PUR7

- Before writing, read `destination/transactions/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBTRN02C`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
