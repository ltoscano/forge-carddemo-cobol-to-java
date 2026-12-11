# loader: the rows the DB2 control cards insert, and a check of V3 against the DDL

*Unit `loader-db2-sample-rows` · context `loader` · module `destination/loader` · stage 4, place 2 in its context*

## What to do

The tables of the two DB2 modules exist (migration `V3__legacy_sql_tables.sql`, D14) but their rows are not loaded. Make `loader load` insert, into empty tables only (D17), the rows of the INSERT statements of `DB2LTTYP.ctl` (transaction types) and `DB2LTCAT.ctl` (categories), which job `CREADB21.jcl` loads after creating the database. The test checks that V3 has every column of the DDL with its type and nullability, every unique index and the foreign key of the category table with its delete rule (`TRNTYCAT.ddl`; COTRTUPC depends on it, D14), and that after `loader load` each table holds exactly the rows the control cards insert. This does not reproduce the installation job as a whole: `DB2CREAT.ctl` (database, table spaces, grants), `DB2FREE.ctl`, `DB2TEP41.ctl`, `DB2TIAD1.ctl` are statements of the platform; `CREADB21.jcl` is shipped with `TYPRUN=SCAN`.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.loader`, class `LegacySqlRowsIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the DDL files (`legacy/app/app-transaction-type-db2/ddl/*.ddl`, `legacy/app/app-authorization-ims-db2-mq/ddl/*.ddl`) and the INSERT statements of `legacy/app/app-transaction-type-db2/ctl/DB2LTTYP.ctl` and `DB2LTCAT.ctl`, read by hand into the test.

## From what

- Legacy files covered: `app/app-authorization-ims-db2-mq/ddl/*`, `app/app-transaction-type-db2/ddl/*`, `app/app-transaction-type-db2/ctl/DB2*`, `app/app-transaction-type-db2/jcl/CREADB21.jcl`

## Depends on

- nothing

Do not start before these are merged.

## Tests

R=destination/loader/target/failsafe-reports/TEST-org.carddemo.loader.LegacySqlRowsIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/loader/target/failsafe-reports/TEST-org.carddemo.loader.LegacySqlRowsIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick loader <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I3.

- Before writing, read `destination/loader/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`loader-db2-sample-rows`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/loader/` and `destination/translated/<PROGRAM>`. If the build needs a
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
