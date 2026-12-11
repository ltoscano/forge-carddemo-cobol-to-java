# end-to-end: the whole application from a clean checkout

*Unit `end-to-end` · context `end-to-end` · module `destination/end-to-end` · stage 4, place 1 in its context*

## What to do

Write `destination/end-to-end/run.sh` (a new folder; Docker, Git and Python only on the host): from a clean checkout, `docker compose up -d --wait`; run, by the commands of `batch-schedule`, a full cycle on the samples and compare each output that has a recording with it (`references/cases/CBTRN02C/posttran-step15`, `CBACT04C/intcalc-after-posttran`, `CBTRN03C/tranrept-chain`, ...), telling an expected non-zero end from a failure to run, and listing the outputs that have no recording; sign on through `/api/` as a user of the sample (`USRSEC.PS`), walk one path of the main menu, submit the report of CORPT00C and see it run; stop everything (`docker compose down -v`). Exit 0 only if every comparison holds. **Taken by an agent that took no other issue of this queue**: this unit is the test of the others.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**Oracle**: the recordings of `references/cases/` for every job whose program has one, with their exit status (POSTTRAN ends with 4), their fixed clock and their volatile bytes as each `case.json` declares; the scenarios of the online programs on the path taken.

## From what

- Legacy files covered: none named

## Depends on

- `batch-dataset-jobs`: batch: the jobs that define and refresh the datasets
- `batch-external-edges`: batch: the file transfer and the PDF of the statements
- `batch-internal-reader`: batch: jobs submitted through the internal reader (the JOBS queue of CORPT00C)
- `batch-job-runner`: batch: jobs as Spring Batch jobs, with the utility steps they use
- `batch-jobs-ims-db2`: batch: the jobs of the IMS and DB2 modules
- `batch-schedule`: batch: the job chains of the schedulers, their triggers, and the close and open of online files
- `data-accounts`: accounts: data access and the interfaces offered to other contexts
- `data-authorizations`: authorizations: data access and the interfaces offered to other contexts
- `data-cards`: cards: data access and the interfaces offered to other contexts
- `data-export-import`: export-import: data access and the interfaces offered to other contexts
- `data-transaction-types`: transaction-types: data access and the interfaces offered to other contexts
- `data-transactions`: transactions: data access and the interfaces offered to other contexts
- `data-users`: users: data access and the interfaces offered to other contexts
- `loader-batch-metadata`: loader: the tables of Spring Batch, as a migration
- `loader-db2-sample-rows`: loader: the rows the DB2 control cards insert, and a check of V3 against the DDL
- `loader-ims-database`: loader: the tables of the IMS database and the load of its unload file
- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)
- `online-queue-edges`: online: the queues that start CODATE01, COACCT01 and COPAUA0C
- `prog-CBACT01C`: CBACT01C: translate (batch, 430 lines)
- `prog-CBACT02C`: CBACT02C: translate (batch, 178 lines)
- `prog-CBACT03C`: CBACT03C: translate (batch, 178 lines)
- `prog-CBACT04C`: CBACT04C: translate (batch, 652 lines)
- `prog-CBCUS01C`: CBCUS01C: translate (batch, 178 lines)
- `prog-CBEXPORT`: CBEXPORT: translate (batch, 582 lines)
- `prog-CBIMPORT`: CBIMPORT: translate (batch, 487 lines)
- `prog-CBPAUP0C`: CBPAUP0C: translate (batch, 386 lines)
- `prog-CBSTM03A`: CBSTM03A: translate (batch, 924 lines)
- `prog-CBSTM03B`: CBSTM03B: translate (subprogram, 230 lines)
- `prog-CBTRN01C`: CBTRN01C: translate (batch-not-run-by-any-jcl, 494 lines)
- `prog-CBTRN02C`: CBTRN02C: translate (batch, 731 lines)
- `prog-CBTRN03C`: CBTRN03C: translate (batch, 649 lines)
- `prog-COACCT01`: COACCT01: translate (online, 620 lines)
- `prog-COACTUPC`: COACTUPC: translate (online, 4236 lines)
- `prog-COACTVWC`: COACTVWC: translate (online, 941 lines)
- `prog-COADM01C`: COADM01C: translate (online, 288 lines)
- `prog-COBIL00C`: COBIL00C: translate (online, 572 lines)
- `prog-COBSWAIT`: COBSWAIT: translate (batch, 41 lines)
- `prog-COBTUPDT`: COBTUPDT: translate (batch, 237 lines)
- `prog-COCRDLIC`: COCRDLIC: translate (online, 1459 lines)
- `prog-COCRDSLC`: COCRDSLC: translate (online, 887 lines)
- `prog-COCRDUPC`: COCRDUPC: translate (online, 1560 lines)
- `prog-CODATE01`: CODATE01: translate (online, 524 lines)
- `prog-COMEN01C`: COMEN01C: translate (online, 308 lines)
- `prog-COPAUA0C`: COPAUA0C: translate (online, 1026 lines)
- `prog-COPAUS0C`: COPAUS0C: translate (online, 1032 lines)
- `prog-COPAUS1C`: COPAUS1C: translate (online, 604 lines)
- `prog-COPAUS2C`: COPAUS2C: translate (online, 244 lines)
- `prog-CORPT00C`: CORPT00C: translate (online, 649 lines)
- `prog-COSGN00C`: COSGN00C: translate (online, 260 lines)
- `prog-COTRN00C`: COTRN00C: translate (online, 699 lines)
- `prog-COTRN01C`: COTRN01C: translate (online, 330 lines)
- `prog-COTRN02C`: COTRN02C: translate (online, 783 lines)
- `prog-COTRTLIC`: COTRTLIC: translate (online, 2098 lines)
- `prog-COTRTUPC`: COTRTUPC: translate (online, 1702 lines)
- `prog-COUSR00C`: COUSR00C: translate (online, 695 lines)
- `prog-COUSR01C`: COUSR01C: translate (online, 299 lines)
- `prog-COUSR02C`: COUSR02C: translate (online, 414 lines)
- `prog-COUSR03C`: COUSR03C: translate (online, 359 lines)
- `prog-CSUTLDTC`: CSUTLDTC: translate (subprogram, 157 lines)
- `prog-DBUNLDGS`: DBUNLDGS: translate (batch, 366 lines)
- `prog-PAUDBLOD`: PAUDBLOD: translate (batch, 369 lines)
- `prog-PAUDBUNL`: PAUDBUNL: translate (batch, 317 lines)
- `ui-terminal`: ui: the terminal, on the API of the online region

Do not start before these are merged.

## Tests

destination/end-to-end/run.sh

## Done when

```bash
destination/end-to-end/run.sh
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick end-to-end <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I10.

- Before writing, read `destination/end-to-end/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`end-to-end`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/end-to-end/` and `destination/translated/<PROGRAM>`. If the build needs a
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
