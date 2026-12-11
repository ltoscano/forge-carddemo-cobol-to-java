# batch: jobs submitted through the internal reader (the JOBS queue of CORPT00C)

*Unit `batch-internal-reader` · context `batch` · module `destination/batch` · stage 4, place 4 in its context*

## What to do

On the mainframe, records written to the internal reader are a job that the system then runs: CORPT00C writes the JCL of the report job, with the dates the user typed, to the transient-data queue `JOBS` (`CORPT00C.cbl:498-525`, queue defined at `CARDDEMO.CSD:499`), and `INTRDRJ1.JCL` copies a member to `SYSOUT=(A,INTRDR)`. Build, in `destination/batch`, the reader of the `JOBS` queue on Artemis (filled by the region when the task commits, `online-gateway`) and of the `INTRDR` output of a step: collect the records of one job, recognise a job the runner defines, bind the values the records carry (dates, dataset names) and run it; a job it does not define is rejected and reported, never guessed.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.batch`, class `InternalReaderIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the scenarios of CORPT00C that state the records written to `JOBS` (`tests/scenarios/CORPT00C/scenarios.json`), the job those records form (TRANREPT with the dates typed on the screen), and `INTRDRJ1.JCL:17` (a job copied to the internal reader is run).

## From what

- Legacy files covered: `app/jcl/INTRDRJ1.JCL`, `app/jcl/INTRDRJ2.JCL`

## Depends on

- `batch-job-runner`: batch: jobs as Spring Batch jobs, with the utility steps they use
- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)
- `prog-CORPT00C`: CORPT00C: translate (online, 649 lines)

Do not start before these are merged.

## Tests

R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.InternalReaderIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.InternalReaderIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick batch <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I9.

- Before writing, read `destination/batch/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`batch-internal-reader`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
