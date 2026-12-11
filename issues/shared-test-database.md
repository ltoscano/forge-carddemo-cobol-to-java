# shared core: one test database for the integration tests of every context

*Unit `shared-test-database` · context `shared-core` · module `destination/shared-core` · stage 0, place 16 in its context*

## What to do

Three test helpers do the same thing: `destination/shared-core/src/test/java/org/carddemo/sharedcore/file/table/ProductDatabase.java`, `destination/cards/src/test/.../TestDatabase.java` and the test set-up of `destination/users` (`ServiceImages` and what uses it) each start PostgreSQL in Testcontainers and apply the loader's migrations. Provide it once, where every module's tests can use it (a test-jar of the shared core or a small test-support module declared in the parent: choose the lighter that the conformance rules and `destination/stack.json` allow, and say why), with the image taken from the one place the foundation fixed it; then make the three use it and delete their copies. Do not change what any test asserts: only how it obtains its database. The parity-tests module is protected and keeps its own. Other agents will build on this without seeing you: document in one paragraph how a new context's integration test obtains its database. When you are done, at most one file under the test sources of `shared-core`, `cards` and `users` names `PostgreSQLContainer` (the acceptance command counts them; today there are three). The modules `loader`, `batch` and `online` start their own for other purposes and are not part of this unit.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- `shared-keyed-table`: shared core: one keyed file on a table, for every context

Do not start before these are merged.

## Tests

tools/ci.sh CBACT02C COSGN00C && test "$(grep -rlE 'PostgreSQLContainer' destination/shared-core/src/test destination/cards/src/test destination/users/src/test | wc -l | tr -d ' ')" -le 1

## Done when

```bash
tools/ci.sh CBACT02C COSGN00C && test "$(grep -rlE 'PostgreSQLContainer' destination/shared-core/src/test destination/cards/src/test destination/users/src/test | wc -l | tr -d ' ')" -le 1
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: three modules each start PostgreSQL with the loader's migrations in their own test helper (pull request #73, M51); five more data units would each write another
- 7 units depend on this one and will use what it writes: its names and behaviour are a contract for them.

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-test-database`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
