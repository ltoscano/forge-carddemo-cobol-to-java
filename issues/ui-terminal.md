# ui: the terminal, on the API of the online region

*Unit `ui-terminal` · context `ui` · module `destination/ui` · stage 4, place 1 in its context*

## What to do

In `destination/ui` (Angular), a terminal that shows what the online programs send, from `data/screens.json` (position, length, attributes, initial text of every field; copied at build time, never edited): protected, numeric, bright and dark fields and the modified-data tag as the attributes say; the cursor; keys ENTER, CLEAR, PF1-PF24, PA1-PA3; the sends of a reply applied in order, with their options. It talks only to the API of `online-gateway` (`destination/online/api.yaml`). Tags set at run time are not in the contract (PC2): not asked.

**The check that closes this unit does not exist yet: you write it**, as `destination/ui/check.sh`, running in a container (the host has only Docker, Git and Python): (a) renders each of the 21 maps in the convention of the drawings and compares it, 24 lines of 80 characters, with `data/screens/<MAP>.txt`; (b) applies the replies of the named scenarios and compares the screen with what each states. Exit 0 only if every comparison holds. List in the pull request what it compares and what it cannot.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**Oracle**: (a) the drawings of the data step, `data/screens/<MAP>.txt` (21 maps, 24x80, from the BMS sources, M29), in their own convention: an output field without initial text drawn as dots, an input field as underscores, whatever its attributes (a dark field too); (b) the screens the scenarios of COSGN00C, COMEN01C and COUSR00C state in `then.screen` (`tests/scenarios/`), reached by applying the sends of each reply in order as PC2 says (ERASE or MAPONLY clears, a field at LOW-VALUES keeps what the screen shows).

## From what

- Legacy files covered: none named

## Depends on

- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)

Do not start before these are merged.

## Tests

destination/ui/check.sh && tools/ci.sh

## Done when

```bash
destination/ui/check.sh && tools/ci.sh
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick ui <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I6.

- Before writing, read `destination/ui/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`ui-terminal`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/ui/` and `destination/translated/<PROGRAM>`. If the build needs a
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
