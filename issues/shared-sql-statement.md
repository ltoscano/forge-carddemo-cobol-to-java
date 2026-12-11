# shared core: one SQL statement on a legacy DB2 table, with DB2's statement atomicity and the SQLCA the programs read

*Unit `shared-sql-statement` · context `shared-core` · module `destination/shared-core` · stage 0, place 13 in its context*

## What to do

The agent of #11 (`data-transaction-types`) stopped before writing code, and the review confirmed the stop (decision TTR1 in `decision-log.md`; the agent's comment on #11 holds its PostgreSQL runs): the shared core has no way to run one SQL statement on a legacy DB2 table the way DB2 runs it. Provide it once, in the shared core, and nothing else.

**What is known.** DB2 undoes only the statement that failed; the unit of work goes on and the program reads SQLCODE. The programs rely on it: `COBTUPDT.cbl:149-160, 176-191, 230-233` (message, RETURN-CODE 4, next card, no commit until the end of the step); `COTRTUPC.cbl:1597-1614` (INSERT failure reported, task goes on); `COTRTUPC.cbl:1627-1645` and `COTRTLIC.cbl:1900-1914` (DELETE answered -532 by the `ON DELETE RESTRICT` of D14, message with SQLERRM); `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-204` (an INSERT answered -803 is followed by an UPDATE in the same task, which then shows SQLCODE and SQLSTATE, `:209, :237`). They test SQLCODE 0, +100, -532, -803, -911 and `< 0` (`COTRTUPC.cbl:1561`, `COTRTLIC.cbl:1865-1874`). PostgreSQL, once a statement fails, refuses every later statement of the transaction and turns the COMMIT into a ROLLBACK, while an online task is one transaction (S13, `TaskUnitOfWork`) and a batch step on DB2 data is one up to its checkpoint or end (F9, `destination/shared-core/src/main/java/org/carddemo/sharedcore/uow/UnitOfWorkPolicy.java:33`). A savepoint before the statement and `ROLLBACK TO SAVEPOINT` after a failure leave the transaction usable (the agent's third run on #11). U5's `ON CONFLICT DO NOTHING` in `KeyedTable` is for the VSAM files and does not cover this. The tables are in `destination/loader/src/main/resources/db/migration/V3__legacy_sql_tables.sql`.

**What to provide, in a new package `org.carddemo.sharedcore.sql`.** (1) A way for a translated program to run one statement on a legacy SQL table (SELECT INTO, INSERT, UPDATE, DELETE, and the FETCH of a cursor the program declares) inside the unit of work the runtime gave it, through Spring's transaction as `KeyedTable` does, so that a failed statement undoes only itself and the unit of work stays usable under both policies S13 and F9, which do not change. Mind that rolling back to a savepoint closes a cursor opened after it: a cursor opened before stays usable. (2) The SQLCA the programs read (`EXEC SQL INCLUDE SQLCA`, no copybook in `legacy/`): SQLCODE, SQLERRM, SQLSTATE, as a small type whose names follow the DB2 SQLCA. SQLCODE: 0; +100 when SELECT INTO or FETCH finds no row and when a searched UPDATE or DELETE touches none; -803 duplicate key; -532 delete refused by a foreign key; -911 deadlock or lock timeout; a negative code for any other failure, by a mapping from PostgreSQL's SQLSTATE written in one table. SQLSTATE: DB2's value for each code above, not PostgreSQL's where they differ (a foreign key refusal is 23504 in DB2, 23503 in PostgreSQL). SQLERRM: DB2 puts there message tokens, not a sentence; state in one paragraph the rule you choose for its text and length here, since three messages of COTRTUPC show it, and record it as a decision. (3) **-911.** In DB2 -911 means the whole unit of work was rolled back, not only the statement. Read the DB2 for z/OS codes reference for -911 (and -913, which is the statement-only variant), cite the passage and its address in the pull request, and implement what it says: when PostgreSQL reports a deadlock or a lock timeout, the work since the last commit is undone through the unit of work of the policy in force, and the program receives -911 and goes on in a unit of work that is usable. Do not answer it like a statement failure inside a transaction that still holds the earlier work.

**Tests.** Integration tests in the shared core on the real database (`org.carddemo.sharedcore.testing.ProductDatabase`, which applies the loader's migrations): each SQLCODE and SQLSTATE above produced by a real statement on the tables of V3 (a duplicate INSERT, a DELETE of a type that has a category row, an UPDATE of a missing row, a deadlock between two connections), and, in one unit of work, a failed statement followed by a successful one that is still there after the commit, for each of the two policies. The expected codes come from the DB2 reference (passage cited), not from what the Java answers; each test shown failing once. Expected values that cannot be verified by execution (there is no DB2 here) are labelled `not verified by execution`.

**Where you may write.** In the shared core only. Do not change the policies of `UnitOfWorkPolicy`, `KeyedTable` or the tests of any context. The units that need this (`data-transaction-types` #11 and `data-authorizations` #48, then prog-COBTUPDT, prog-COTRTUPC, prog-COTRTLIC, prog-COPAUS2C) are not opened until it is merged (decision NW4-1): its names and behaviour are a contract for them. Other agents will build on this without seeing you: keep names close to the DB2 vocabulary, document each public type in one paragraph with the source lines it mirrors, and say in one paragraph of the package documentation how a data unit runs a statement and reads its SQLCODE. The acceptance command fails before the work: it requires tests of the package `org.carddemo.sharedcore.sql` to have run green.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBACT02C COSGN00C COUSR01C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.sql\.' .ci-test.log

## Done when

```bash
tools/ci.sh CBACT02C COSGN00C COUSR01C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.sql\.' .ci-test.log
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agent of #11 stopped before writing code: nothing in the shared core runs an SQL statement that leaves the unit of work usable after a failure and answers a DB2 SQLCODE; two data units and four programs of two contexts need it (decision-log.md, row TTR1; NW4-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-sql-statement`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
