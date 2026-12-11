# shared core: one keyed file on a table, for every context

*Unit `shared-keyed-table` · context `shared-core` · module `destination/shared-core` · stage 0, place 7 in its context*

## What to do

Move into the shared core (package `org.carddemo.sharedcore.file`, or a sub-package of it) the implementation of `KeyedFile` and `Browse` on a table of the loader that the context `cards` wrote for itself: `KeyedTable`, `TableBrowse`, `EbcdicOrder`, `TableLayout` under `destination/cards/src/main/java/org/carddemo/cards/data/`. Its behaviour is the one to keep (decisions K2 and K11: rows ordered by the database with an expression proven equal to the core's comparator; a browse keeps a position and sees later writes, as a VSAM browse does). Then refit `cards` (`CardFiles`) and `users` (`UserSecurityFile`, `SecUserData`, which today sorts in memory and reads once: U1, U2) to the shared implementation and delete their own. Alternate indexes with duplicates, START with its modes, READ UPDATE / REWRITE / DELETE and the unit of work must be covered as the contracts of `sharedcore.file` and `sharedcore.uow` say, for the five data units still to come (`data/stores.json` lists every store and its keys: check that each can be expressed). The integration tests of `cards` and `users` stay as they are and stay green; move to the shared core those that test the generic classes. Other agents will build on this without seeing you: keep names close to the legacy vocabulary, document each public type in one paragraph with the source lines it mirrors, and add unit tests in the shared core whose expected values come from the legacy sources (line cited), each shown failing once. Do not change behaviour: the programs named in the acceptance command are translated and green on `main`, and must stay green with no change to any test. When you are done the local copies are gone: `grep` must find each of these pieces in one place only.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBACT02C COSGN00C && test -z "$(ls destination/cards/src/main/java/org/carddemo/cards/data/KeyedTable.java destination/cards/src/main/java/org/carddemo/cards/data/TableBrowse.java 2>/dev/null)"

## Done when

```bash
tools/ci.sh CBACT02C COSGN00C && test -z "$(ls destination/cards/src/main/java/org/carddemo/cards/data/KeyedTable.java destination/cards/src/main/java/org/carddemo/cards/data/TableBrowse.java 2>/dev/null)"
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the two data units of the pilot each wrote their own keyed file on a table, with different choices (M44, M47); five more data units would each write a third
- 10 units depend on this one and will use what it writes: its names and behaviour are a contract for them.

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-keyed-table`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/cards/` (only to replace the local copies), `destination/users/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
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
