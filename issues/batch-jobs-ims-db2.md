# batch: the jobs of the IMS and DB2 modules

*Unit `batch-jobs-ims-db2` · context `batch` · module `destination/batch` · stage 4, place 5 in its context*

## What to do

The IMS jobs run their programs under the region controller (`DFSRRC00`) with a PSB: in the destination, jobs of the runner that launch the translated programs with the PSB the job names, the two GSAM databases bound as sequential files with their DBD record. Test: the purge deletes what CBPAUP0C deletes and commits at its checkpoints (F9); unload then load gives the database back; the GSAM outputs; `TRANEXTR` writes the two tables in the layouts the job gives; `MNTTRDB2` runs COBTUPDT on its input.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.batch`, class `ImsDb2JobsIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the IMS sample and the jobs' own statements: the purge of `CBPAUP0J.jcl` (CBPAUP0C, checkpoints at `CBPAUP0C.cbl:355`), the GSAM files of `PADFLDBD.DBD`/`PASFLDBD.DBD`, the unload and load of `UNLDPADB.JCL` and `LOADPADB.JCL`, what `TRANEXTR.jcl` selects and writes (both outputs), what `MNTTRDB2.jcl` gives COBTUPDT.

## From what

- Legacy files covered: `app/app-authorization-ims-db2-mq/jcl/*`, `app/app-authorization-ims-db2-mq/ims/PADFLDBD.DBD`, `app/app-authorization-ims-db2-mq/ims/PASFLDBD.DBD`, `app/app-transaction-type-db2/jcl/MNTTRDB2.jcl`, `app/app-transaction-type-db2/jcl/TRANEXTR.jcl`

## Depends on

- `batch-dataset-jobs`: batch: the jobs that define and refresh the datasets
- `loader-db2-sample-rows`: loader: the rows the DB2 control cards insert, and a check of V3 against the DDL
- `loader-ims-database`: loader: the tables of the IMS database and the load of its unload file
- `prog-CBPAUP0C`: CBPAUP0C: translate (batch, 386 lines)
- `prog-COBTUPDT`: COBTUPDT: translate (batch, 237 lines)
- `prog-DBUNLDGS`: DBUNLDGS: translate (batch, 366 lines)
- `prog-PAUDBLOD`: PAUDBLOD: translate (batch, 369 lines)
- `prog-PAUDBUNL`: PAUDBUNL: translate (batch, 317 lines)

Do not start before these are merged.

## Tests

R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.ImsDb2JobsIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.ImsDb2JobsIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick batch <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I8.

- Before writing, read `destination/batch/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`batch-jobs-ims-db2`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/batch/` and `destination/translated/<PROGRAM>`. If the build needs a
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
