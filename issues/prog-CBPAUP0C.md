# CBPAUP0C: translate (batch, 386 lines)

*Unit `prog-CBPAUP0C` · context `authorizations` · module `destination/authorizations` · stage 3, place 8 in its context*

## What to do

Translate the legacy program **CBPAUP0C** (`legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl`, 386 lines, batch) into the module `destination/authorizations`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl`
- Copybooks: `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy`
- Started by: jobs CBPAUP0J (app/app-authorization-ims-db2-mq/jcl/CBPAUP0J.jcl)
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/CBPAUP0C.json`

## Depends on

- `authorizations-dli-command-statuses`: authorizations data: a DL/I status the EXEC DLI command interface does not return ends the program as IMS does
- `authorizations-dli-responses`: authorizations data: every DL/I call announced to the test hook (Responses), one rule for a forced DL/I answer
- `data-authorizations`: authorizations: data access and the interfaces offered to other contexts
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)

Do not start before these are merged.

## Tests

The tests exist already and are red with `CBPAUP0C is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 26 (`tests/scenarios/CBPAUP0C/scenarios.json`), of which 22 can be run; the others cannot be set up and are not asked of you: given.platform: a condition of the platform that no test can create (Under IMS, each successful periodic CHKP loses database position, so this run repeats root 1 without end.); given.platform: a condition of the platform that no test can create (Under IMS, each successful periodic CHKP loses database position, so this run repeats roots 1 through 1000 without end and never reaches roots 1001 through 2000.); given.platform: a condition of the platform that no test can create (Under IMS, each successful periodic CHKP loses database position, so this run repeats roots 1 through 1000 without end.)

## Done when

```bash
tools/ci.sh CBPAUP0C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick authorizations <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): S2, F9, CW4, M74, IMS6, AU2, AU3, AUR1, AUR2, AUR3, H4, HR1, AUR4, M80, PUR3, PUR6, PDR1, DLR1, DLR7, DCS5, DCSR1, PUR1, PUR2, AAR1, AAR3, AAR4, PUR4, PUR5, AUPR6, PUD1, PUD2, PUD3, PUD4, PUD5, PUD6, PUD7, PUD8, PUD9, PUR7

- Before writing, read `destination/authorizations/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-CBPAUP0C`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
