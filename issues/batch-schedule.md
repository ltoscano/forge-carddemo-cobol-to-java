# batch: the job chains of the schedulers, their triggers, and the close and open of online files

*Unit `batch-schedule` · context `batch` · module `destination/batch` · stage 4, place 6 in its context*

## What to do

As S4 decided: the five Control-M folders and the CA7 triggers as flows inside the batch application, a job started when its in-conditions hold for the logical run date (ODATE), its out-conditions added and removed as written; the same job name under different folders or schedule ids is a different node; a failed job stops its successors; one guard refuses the same job instance twice; timer triggers from a calendar in configuration, **disabled by default**, and launch by command. `CLOSEFIL` and `OPENFIL` send the operator command of the region (S5). The scripts give the order of a full cycle, posting, interest and refresh: one command each. Test the conditions across folders, the failure path, the duplicate guard, and that no timer fires unless enabled.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.batch`, class `ScheduleIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the scheduler definitions, read by hand into the test: `CardDemo.controlm` (five folders, two of them named `WEEKLY-TransactionTypesDBRefresh`, with conditions that cross folders) and `CardDemo.ca7` (triggers, the same job name under different schedule ids, TXT2PDF1 at `:495`); and the order of the scripts.

## From what

- Legacy files covered: `app/scheduler/*`, `app/jcl/CLOSEFIL.jcl`, `app/jcl/OPENFIL.jcl`, `scripts/run_full_batch.sh`, `scripts/run_interest_calc.sh`, `scripts/run_posting.sh`, `scripts/remote_refresh.sh`

## Depends on

- `batch-external-edges`: batch: the file transfer and the PDF of the statements
- `batch-internal-reader`: batch: jobs submitted through the internal reader (the JOBS queue of CORPT00C)
- `batch-jobs-ims-db2`: batch: the jobs of the IMS and DB2 modules
- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)

Do not start before these are merged.

## Tests

R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.ScheduleIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/batch/target/failsafe-reports/TEST-org.carddemo.batch.ScheduleIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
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

1. One issue, one branch (`batch-schedule`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
