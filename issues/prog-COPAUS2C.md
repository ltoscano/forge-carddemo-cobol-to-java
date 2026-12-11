# COPAUS2C: translate (online, 244 lines)

*Unit `prog-COPAUS2C` · context `authorizations` · module `destination/authorizations` · stage 3, place 4 in its context*

## What to do

Translate the legacy program **COPAUS2C** (`legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl`, 244 lines, online) into the module `destination/authorizations`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl`
- Copybooks: `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`
- Started by: another program
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/COPAUS2C.json`

## Depends on

- `data-authorizations`: authorizations: data access and the interfaces offered to other contexts
- `shared-mq-time-display`: shared core: the MQ side of a queue-started program, ASKTIME/FORMATTIME, and DISPLAY in an online task
- `shared-online-pieces`: shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)
- `shared-string-statement`: shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

Do not start before these are merged.

## Tests

The tests exist already and are red with `COPAUS2C is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 10 (`tests/scenarios/COPAUS2C/scenarios.json`), of which 7 can be run; the others cannot be set up and are not asked of you: given.platform: a condition of the platform that no test can create (An external task executes DELETE on CARDDEMO.AUTHFRDS for CARD_NUM=4000000000000001 and AUTH_TS=2022-06-09 12:34:56.789000 after the INSERT returns -803 and before the fallback UPDATE executes.); given.platform: a condition of the platform that no test can create (EIBAID is ENTER at entry.); given.platform: a condition of the platform that no test can create (EIBAID is PF3 at entry.)

## Done when

```bash
tools/ci.sh COPAUS2C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick authorizations <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): PC7, PC10, I13, TTR1, SQ9, CD6, SMTR1, AU6, AU7, AUR1, AUR3, HR1

- Before writing, read `destination/authorizations/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-COPAUS2C`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
