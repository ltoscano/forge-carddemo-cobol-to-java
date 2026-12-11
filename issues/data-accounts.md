# accounts: data access and the interfaces offered to other contexts

*Unit `data-accounts` · context `accounts` · module `destination/accounts` · stage 2, place 1 in its context*

## What to do

Implement, in the module `destination/accounts`, the access to the data this context owns, on the tables of the loader, behind the record-file interfaces of the shared core, and the interfaces of its `api` package that other contexts call. No program is translated here.

## From what

- Data owned: `AWS.M2.CARDDEMO.ACCTDATA.ARRYPS`, `AWS.M2.CARDDEMO.ACCTDATA.PSCOMP`, `AWS.M2.CARDDEMO.ACCTDATA.VBPS`, `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS`, `AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS`, `AWS.M2.CARDDEMO.STATEMNT.HTML`, `AWS.M2.CARDDEMO.STATEMNT.PS`, `AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS`
- Tables and columns: `data/tables.json`; layouts: `data/layouts.json`; stores: `data/stores.json`
- Interfaces offered: to `authorizations`: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS (read); to `authorizations`: AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS (read); to `export-import`: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS (read); to `export-import`: AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS (read); to `transactions`: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS (read); to `transactions`: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS (write); to `transactions`: AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS (read)
- Context page: `destination/accounts/CONTEXT.md`

## Depends on

- `shared-keyed-table`: shared core: one keyed file on a table, for every context
- `shared-test-database`: shared core: one test database for the integration tests of every context

Do not start before these are merged.

## Tests

No parity test names this unit: it is judged by the programs that use it. Write integration tests against the real database for every operation you implement (found, not found, duplicate, browse in key order, the order of equal alternate keys), and keep everything else green.

## Done when

```bash
tools/ci.sh
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick accounts <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Read in `decision-log.md` the rows on collation, key order, duplicates and units of work (S3, S5, S11, S13, F9, D15, D16, D18) before writing.

- Before writing, read `destination/accounts/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`data-accounts`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/accounts/` and `destination/translated/<PROGRAM>`. If the build needs a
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
