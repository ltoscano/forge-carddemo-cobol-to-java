# shared core: what every online program needs (COMMAREA, RESP, symbolic map, region)

*Unit `shared-online-pieces` · context `shared-core` · module `destination/shared-core` · stage 0, place 12 in its context*

## What to do

`destination/users/src/main/java/org/carddemo/users/programs/` holds, beside `Cosgn00c.java`, four drafts that are not specific to it: `CardDemoCommarea` (the fields, lengths and 88-levels of `legacy/app/cpy/COCOM01Y.cpy`), `Cics` (EIBRESP numbers of the conditions, a forced answer given by name or number, the region identity for ASSIGN APPLID / SYSID, how a forced RECEIVE gives back the input area), `SymbolicMap` (I and O sharing storage, RECEIVE MAP padding and LOW-VALUES, length -1 as cursor, the map set's CTRL on SEND) and `Cobol` (`FUNCTION UPPER-CASE` on single-byte data, the alphanumeric MOVE). The comment on issue #16 lists what the source requires of each, with lines. Move them into the shared core, in the packages where they belong (reuse `sharedcore.codec` where it already does the same), and make `Cosgn00c` use them. Make them fit all the online programs, not only this one: derive the symbolic maps from `data/screens/` and the copybooks under `legacy/app/cpy-bms/` rather than writing one class per map by hand; take the list of RESP conditions the programs test from the sources (`grep -n "DFHRESP\|WS-RESP-CD" legacy/app/cbl/CO*.cbl`); check on three other online programs of different contexts (one with a list screen, one that updates a file, one that links to another program) that what you provide is enough for them, and say in the pull request what you found. Other agents will build on this without seeing you: keep names close to the legacy vocabulary, document each public type in one paragraph with the source lines it mirrors, and add unit tests in the shared core whose expected values come from the legacy sources (line cited), each shown failing once. Do not change behaviour: the programs named in the acceptance command are translated and green on `main`, and must stay green with no change to any test. When you are done the local copies are gone: `grep` must find each of these pieces in one place only.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- `shared-keyed-table`: shared core: one keyed file on a table, for every context

Do not start before these are merged.

## Tests

tools/ci.sh COSGN00C

## Done when

```bash
tools/ci.sh COSGN00C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the translation of COSGN00C needed six pieces that every online program needs and the shared core did not hold (issue #16, M48); 24 more online programs would each write them again
- 25 units depend on this one and will use what it writes: its names and behaviour are a contract for them.

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-online-pieces`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/users/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any module but those named in rule 2. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
