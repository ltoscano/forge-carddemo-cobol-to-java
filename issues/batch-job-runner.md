# batch: jobs as Spring Batch jobs, with the utility steps they use

*Unit `batch-job-runner` · context `batch` · module `destination/batch` · stage 4, place 1 in its context*

## What to do

In `destination/batch`, a job runner: each job of the legacy as a job definition read from its JCL once and kept in the module (steps in order; a program of the application launched through `BatchProgram` (P1) or a utility; DD name to dataset, a keyed file being its table through `data/tables.json` packaged unchanged as the loader does (D17); PARM; in-stream SYSIN; COND codes and the conditional steps they skip; GDG generations `(+1)`/`(0)`), and the utilities these jobs use: IDCAMS REPRO, DELETE and DEFINE, IEBGENER, IEFBR14, SORT with the control statements written in the job (`SORT FIELDS`, `INCLUDE`, `SUM`, `OUTREC`, symbols), comparing as S3 says (`CH` by EBCDIC byte, `ZD`/`PD` by value) and keeping equal keys in input order only where the job asks EQUALS. Also a job definition, without schedule, for CBTRN01C, which no job runs, under the launch contract of S6. Jobs whose program is not translated yet (READACCT needs CBACT01C, CREASTMT needs CBSTM03A, ...) are defined all the same; running them is the end-to-end unit's.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.batch`, class `JobRunnerIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: `references/cases/CBTRN02C/posttran-step15` (job POSTTRAN through the runner gives its files, job log and exit status 4) and `references/cases/CBTRN03C/tranrept-chain` (job TRANREPT: REPRO, SORT and CBTRN03C give its report; its sorted input was made by script with a stable sort, R12: a limit of that oracle); for each other utility statement, a small input and the output worked out by hand from the control statement, written in the test with the line of the job it comes from.

## From what

- Legacy files covered: `app/jcl/READACCT.jcl`, `app/jcl/READCARD.jcl`, `app/jcl/READCUST.jcl`, `app/jcl/READXREF.jcl`, `app/jcl/POSTTRAN.jcl`, `app/jcl/INTCALC.jcl`, `app/jcl/TRANREPT.jcl`, `app/jcl/CBEXPORT.jcl`, `app/jcl/CBIMPORT.jcl`, `app/jcl/WAITSTEP.jcl`, `app/jcl/COMBTRAN.jcl`, `app/jcl/PRTCATBL.jcl`, `app/jcl/TRANBKP.jcl`, `app/jcl/CREASTMT.JCL`, `app/proc/*`, `app/ctl/REPROCT.ctl`, `app/app-transaction-type-db2/ctl/REPROCT.ctl`

## Depends on

- `loader-batch-metadata`: loader: the tables of Spring Batch, as a migration
- `prog-CBTRN02C`: CBTRN02C: translate (batch, 731 lines)
- `prog-CBTRN03C`: CBTRN03C: translate (batch, 649 lines)
- `shared-table-records`: shared core: any table as fixed-length legacy records and back (REPRO and SORT on a KSDS), moved from the loader

Do not start before these are merged.

## Tests

R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.JobRunnerIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.JobRunnerIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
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

1. One issue, one branch (`batch-job-runner`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
