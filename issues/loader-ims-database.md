# loader: the tables of the IMS database and the load of its unload file

*Unit `loader-ims-database` · context `loader` · module `destination/loader` · stage 4, place 3 in its context*

## What to do

Create, as a new Flyway migration of the loader, the tables of the hierarchical database `DBPAUTP0` as decided in S2: one table per segment type of `legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd` (root `PAUTSUM0`, child `PAUTDTL1`), each with its parent key and its sequence field, typed columns from the segment copybooks `CIPAUSMY` and `CIPAUDTY` (`data/layouts.json`), in the schema of context `authorizations`; the secondary index of `DBPAUTX0.dbd` as an index. Then teach `loader load` to read the unload file of the IMS utility (`UNLDPADB.JCL`, segment prefixes, D13) into those tables, and the unloader to write it back. The PSBs (`ims/*.psb`, `*.PSB`) give, per program, the segments it sees and its processing options: write them as a table in `destination/loader/IMS.md` for `data-authorizations` and the IMS programs, who enforce them; this unit only records them. Not here: the access semantics (position, GN/GNP, checkpoint: `data-authorizations`), the two GSAM databases (`PADFLDBD.DBD`, `PASFLDBD.DBD`: `batch-jobs-ims-db2`), the files PAUDBUNL writes (D5).

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.loader`, class `ImsRoundTripIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the legacy file `legacy/app/app-authorization-ims-db2-mq/data/EBCDIC/AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat` (loaded and unloaded byte for byte) **and**, field by field, the segments decoded with the layouts of `data/layouts.json` for at least the first root and its children, values read by hand from the file and written in the test with their offsets: a loader that stores opaque bytes, or a reader and a writer wrong in the same way, must fail it.

## From what

- Legacy files covered: `app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd`, `app/app-authorization-ims-db2-mq/ims/DBPAUTX0.dbd`, `app/app-authorization-ims-db2-mq/ims/*.psb`, `app/app-authorization-ims-db2-mq/ims/*.PSB`, `app/app-authorization-ims-db2-mq/data/EBCDIC/*.dat`

## Depends on

- nothing

Do not start before these are merged.

## Tests

R=destination/loader/target/failsafe-reports/TEST-org.carddemo.loader.ImsRoundTripIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/loader/target/failsafe-reports/TEST-org.carddemo.loader.ImsRoundTripIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick loader <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I2.

- Before writing, read `destination/loader/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`loader-ims-database`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
