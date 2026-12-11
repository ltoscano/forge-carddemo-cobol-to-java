# CBSTM03A: translate (batch, 924 lines)

*Unit `prog-CBSTM03A` · context `accounts` · module `destination/accounts` · stage 2, place 6 in its context*

## What to do

Translate the legacy program **CBSTM03A** (`legacy/app/cbl/CBSTM03A.CBL`, 924 lines, batch) into the module `destination/accounts`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/CBSTM03A.CBL`
- Copybooks: `legacy/app/cpy/COSTM01.CPY`, `legacy/app/cpy/CUSTREC.cpy`, `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`
- Started by: jobs CREASTMT (app/jcl/CREASTMT.JCL)
- Screens: none
- Calls: CBSTM03B
- Uses data of other contexts: none
- Program card: `program-cards/cards/CBSTM03A.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `prog-CBSTM03B`: CBSTM03B: translate (subprogram, 230 lines)
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)
- `shared-string-statement`: shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBSTM03A is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 23 (`tests/scenarios/CBSTM03A/scenarios.json`), of which 13 can be run; the others cannot be set up and are not asked of you: given.data[] of ACCTFILE: records is accepted only as a list for a sequential file; given.data[] of CUSTFILE: records is accepted only as a list for a sequential file; given.data[] of TRNXFILE: records is accepted only as a list for a sequential file

## Done when

```bash
tools/ci.sh CBSTM03A
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick accounts <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M26, C6, S9, D1, D3, D4, R4, PC10, BF2, AR2, RAR1, SB1, SB3, SBR2, SBR3, STM1, STM2, STM3, STM4, STM5, STM6, STM7, STM8, STMR1, CBI1, CBX3, CBXR2, PUR1

- Before writing, read `destination/accounts/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBSTM03A`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
