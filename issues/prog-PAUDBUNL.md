# PAUDBUNL: translate (batch, 317 lines)

*Unit `prog-PAUDBUNL` · context `authorizations` · module `destination/authorizations` · stage 3, place 5 in its context*

## What to do

Translate the legacy program **PAUDBUNL** (`legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL`, 317 lines, batch) into the module `destination/authorizations`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.

## From what

- Source: `legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL`
- Copybooks: `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy`, `legacy/app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY`
- Started by: jobs UNLDPADB (app/app-authorization-ims-db2-mq/jcl/UNLDPADB.JCL)
- Screens: none
- Calls: no program of the application
- Uses data of other contexts: none
- Program card: `program-cards/cards/PAUDBUNL.json`

## Depends on

- `authorizations-dli-responses`: authorizations data: every DL/I call announced to the test hook (Responses), one rule for a forced DL/I answer
- `data-authorizations`: authorizations: data access and the interfaces offered to other contexts
- `shared-batch-files`: shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)

Do not start before these are merged.

## Tests

The tests exist already and are red with `PAUDBUNL is not translated yet`. They rest on **scenarios read from the source by another model: not verified by execution**.
- Recorded cases: 0
- Scenarios: 15 (`tests/scenarios/PAUDBUNL/scenarios.json`), of which 0 can be run; the others cannot be set up and are not asked of you: given.platform: a condition of the platform that no test can create (On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = "ZZ". MOVE PA-ACCT-ID TO ROOT-SEG-KEY: returns normally for the supplied invalid packed bytes; PA-ACCT-ID IS NUMERIC is false.); given.platform: a condition of the platform that no test can create (On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = "ZZ".); then: field OPFIL1-REC is not in layout CIPAUSMY:CIPAUSMY of OUTFIL1

## Done when

```bash
tools/ci.sh PAUDBUNL
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick authorizations <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Decisions that name this program (`decision-log.md`): D5, PC10, CW4, IMS1, IMS3, AUR3, HR1, PDR1, DLR1, CBX5, PUR1

- Before writing, read `destination/authorizations/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`prog-PAUDBUNL`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
