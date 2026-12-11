# COPAUS1C: translate (online, 604 lines)

*Unit `prog-COPAUS1C` · context `authorizations` · module `destination/authorizations` · stage 3, place 9 in its context*

## What to do

Translate the legacy program **COPAUS1C** (`legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl`, 604 lines, online) into the module `destination/authorizations`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl`
- Copybooks: `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy`, `legacy/app/cpy/COCOM01Y.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy-bms/COPAU01.cpy`, `legacy/app/cpy/COTTL01Y.cpy`, `legacy/app/cpy/CSDAT01Y.cpy`, `legacy/app/cpy/CSMSG01Y.cpy`, `legacy/app/cpy/CSMSG02Y.cpy`
- Started by: transactions CPVD
- Screens: COPAU1A (`data/screens/COPAU1A.txt`)
- Calls: COPAUS2C
- Uses data of other contexts: none
- Program card: `program-cards/cards/COPAUS1C.json`

## Depends on

- `authorizations-dli-command-statuses`: authorizations data: a DL/I status the EXEC DLI command interface does not return ends the program as IMS does
- `authorizations-dli-responses`: authorizations data: every DL/I call announced to the test hook (Responses), one rule for a forced DL/I answer
- `data-authorizations`: authorizations: data access and the interfaces offered to other contexts
- `prog-COPAUS2C`: COPAUS2C: translate (online, 244 lines)
- `shared-commarea-numeric`: shared core: one reading of a numeric commarea field that holds non-digits (comparison, condition name, numeric MOVE)
- `shared-mq-time-display`: shared core: the MQ side of a queue-started program, ASKTIME/FORMATTIME, and DISPLAY in an online task
- `shared-online-abend-keys`: shared core: the abend routine, the key handling and the text and number functions of the online programs
- `shared-online-pieces`: shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)
- `shared-string-statement`: shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

Do not start before these are merged.

## Tests

The tests exist already and are red with `COPAUS1C is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 34 (`tests/scenarios/COPAUS1C/scenarios.json`), of which 33 can be run; the others cannot be set up and are not asked of you: then: UPDATE of segment PAUTDTL1 ACCNTID X'00000000001C' PAUT9CTS X'07766C000123456C', which the given data does not hold: the format does not say how the forced responses that stand for it would put it in the database

## Done when

```bash
tools/ci.sh COPAUS1C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick authorizations <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): P13, I5, LR1, CD5, AU1, AU4, AUR1, AUR3, H8, HR1, BPR2, M80, M81, BPR3, PDR1, ADRR1, DLR1, DLR6, DCS1, DCS4, DCSR1, AVR1, BPR1, AAR1, AAR3, AAR4

- Before writing, read `destination/authorizations/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-COPAUS1C`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/authorizations/` and `destination/translated/<PROGRAM>`. If the build needs a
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
