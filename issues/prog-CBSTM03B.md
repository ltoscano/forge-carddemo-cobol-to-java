# CBSTM03B: translate (subprogram, 230 lines)

*Unit `prog-CBSTM03B` · context `accounts` · module `destination/accounts` · stage 2, place 3 in its context*

## What to do

Translate the legacy program **CBSTM03B** (`legacy/app/cbl/CBSTM03B.CBL`, 230 lines, subprogram) into the module `destination/accounts`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBSTM03B.CBL`
- Copybooks: none
- Started by: another program
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: `cards` (through its `api` package, see `destination/accounts/CONTEXT.md`)
- Program card: `program-cards/cards/CBSTM03B.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `shared-batch-api-input`: shared core: an indexed INPUT file of a batch program read through another context's api (SEQUENTIAL from a browse, RANDOM by key)

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBSTM03B is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 50 (`tests/scenarios/CBSTM03B/scenarios.json`), of which 41 can be run; the others cannot be set up and are not asked of you: given.after: trnxfile-read-first-ignores-key cannot be set up; given.after: xreffile-read-first-ignores-key cannot be set up; given.platform: a condition of the platform that no test can create (On the first call, TRNXFILE-STATUS contains uninitialised, platform-dependent storage.)

## Done when

```bash
tools/ci.sh CBSTM03B
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick accounts <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): D4, R4, P1, PC1, PC4, A7, M74, SBR1, AIR1, TLR1, SB1, SB2, SB3, SB4, SB5, SBR2, SBR3, TUR2, STM2, STM3, STMR1

- Before writing, read `destination/accounts/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBSTM03B`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
