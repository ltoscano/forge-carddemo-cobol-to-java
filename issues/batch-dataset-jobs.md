# batch: the jobs that define and refresh the datasets

*Unit `batch-dataset-jobs` · context `batch` · module `destination/batch` · stage 4, place 3 in its context*

## What to do

Each of these jobs deletes and defines a dataset and reloads it from what the job names; some close and open the online file around it. In the destination: a refresh is destructive (the table emptied and reloaded with the IDCAMS REPRO of `batch-job-runner`, unlike `loader load`, which leaves a table with rows alone); the close and open go through the operator command of `online-gateway`; `BLDINDEX` resets the insertion sequence of a non-unique alternate key to primary-key order (S11); a GDG base is defined with its limit, and creating a generation past the limit removes the oldest as the definition says. Test a refresh of a table that holds other rows, the in-stream input, the GDG lifecycle and the order of equal alternate keys after a rebuild.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.batch`, class `DatasetJobsIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: each job's own input, which is not always the sample: the sample file it REPROs, or the in-stream records it carries (`DUSRSECJ.jcl:34-46`), read by hand into the test; the GDG definitions (`DEFGDGB.jcl`, `DEFGDGD.jcl`: limit and what happens to the oldest generation); `TRANIDX.jcl:52` for the rebuild.

## From what

- Legacy files covered: `app/jcl/ACCTFILE.jcl`, `app/jcl/CARDFILE.jcl`, `app/jcl/CUSTFILE.jcl`, `app/jcl/XREFFILE.jcl`, `app/jcl/TRANFILE.jcl`, `app/jcl/DISCGRP.jcl`, `app/jcl/TCATBALF.jcl`, `app/jcl/TRANCATG.jcl`, `app/jcl/TRANTYPE.jcl`, `app/jcl/DUSRSECJ.jcl`, `app/jcl/DALYREJS.jcl`, `app/jcl/DEFGDGB.jcl`, `app/jcl/DEFGDGD.jcl`, `app/jcl/REPTFILE.jcl`, `app/jcl/TRANIDX.jcl`

## Depends on

- `batch-job-runner`: batch: jobs as Spring Batch jobs, with the utility steps they use
- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)

Do not start before these are merged.

## Tests

R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.DatasetJobsIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.DatasetJobsIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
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

1. One issue, one branch (`batch-dataset-jobs`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
