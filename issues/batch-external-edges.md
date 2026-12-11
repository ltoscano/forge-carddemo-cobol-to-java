# batch: the file transfer and the PDF of the statements

*Unit `batch-external-edges` · context `batch` · module `destination/batch` · stage 4, place 2 in its context*

## What to do

As S15 decided: the FTP step performs the PUT against a configured endpoint in the mode, folder and name of the job, and keeps the step's success or failure (the test uses a pinned FTP server container and checks the content and path received, and a refused PUT failing the step); the PDF of the statements is produced by an open-source library and its text equals the text of the statement file. **Layout parity of the PDF is unresolved** (S15): say so in the pull request.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.batch`, class `ExternalEdgesIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the jobs (`FTPJCL.JCL:36-41`: ASCII mode, `cd /ftpfolder`, PUT of `AWS.M2.CARDEMO.FTP.TEST` as `welcome.txt`; `TXT2PDF1.JCL`: which file is converted) and S15; the expected PDF text is the statement file given to the test, not one produced by the code under test.

## From what

- Legacy files covered: `app/jcl/FTPJCL.JCL`, `app/jcl/TXT2PDF1.JCL`

## Depends on

- `batch-job-runner`: batch: jobs as Spring Batch jobs, with the utility steps they use

Do not start before these are merged.

## Tests

R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.ExternalEdgesIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.ExternalEdgesIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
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

1. One issue, one branch (`batch-external-edges`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
