# COBIL00C: translate (online, 572 lines)

*Unit `prog-COBIL00C` · context `transactions` · module `destination/transactions` · stage 3, place 5 in its context*

## What to do

Translate the legacy program **COBIL00C** (`legacy/app/cbl/COBIL00C.cbl`, 572 lines, online) into the module `destination/transactions`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/cbl/COBIL00C.cbl`
- Copybooks: `legacy/app/cpy-bms/COBIL00.CPY`, `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CVACT01Y.cpy`, `legacy/app/cpy/CVACT03Y.cpy`, `legacy/app/cpy/CVTRA05Y.cpy`
- Started by: transactions CB00
- Screens: COBIL0A (`data/screens/COBIL0A.txt`)
- Calls: no program of the application
- Uses data of other contexts: `accounts` (through its `api` package, see `destination/transactions/CONTEXT.md`), `cards` (through its `api` package, see `destination/transactions/CONTEXT.md`)
- Program card: `program-cards/cards/COBIL00C.json`

## Depends on

- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `data-transactions`: transactions: data access and the interfaces offered to other contexts
- `shared-keyed-table-gaps`: shared core: STARTBR at HIGH-VALUES, WRITE of a NULL column, a scale guard and one in-memory file barrier for tests
- `shared-mq-time-display`: shared core: the MQ side of a queue-started program, ASKTIME/FORMATTIME, and DISPLAY in an online task
- `shared-online-pieces`: shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)
- `shared-string-statement`: shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

Do not start before these are merged.

## Tests

The tests exist already and are red with `COBIL00C is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 30 (`tests/scenarios/COBIL00C/scenarios.json`), of which 30 can be run; the others cannot be set up and are not asked of you

## Done when

```bash
tools/ci.sh COBIL00C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick transactions <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): M17, C3, C4, F14, F15, K8, GR1, A2, TX1, TR1, KG1, KG3, CD5, CD6, SMTR1, BPR2, M81, BPR3, BPR5, UUR2, BPR1, BPR4, AAR9

- Before writing, read `destination/transactions/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-COBIL00C`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
