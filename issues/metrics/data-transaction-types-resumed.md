# data-transaction-types (#11): resumed, pull request opened

The run resumed the unit after `shared-sql-statement` (#102) was merged ("May go on" on issue #11). Branch
`data-transaction-types` was merged with `main` (8d21d87); dependencies #70, #92, #102, #74 closed; the last checks
run of `main` (7a27844) green, later commits only under paths the checks ignore.

- Written (module `destination/transaction-types`, package `data`): `TransactionTypeTable`, the statements of
  COBTUPDT, COTRTUPC and COTRTLIC on CARDDEMO.TRANSACTION_TYPE run through `ExecSql` of the shared core
  (SELECT INTO, INSERT, UPDATE, DELETE, COUNT, the two cursors of COTRTLIC); `DclTransactionType`, the host
  structure of DCLTRTYP.dcl. Test dependencies in `pom.xml` and the lock rewritten with
  `./conformance/check.sh --write-lock lock-manifest` (only test-scope lines of `transaction-types` added).
- Tests: `TransactionTypeTableIT`, 20 integration tests on the real database. Each shown red once: implementation
  mutations (ASCII order, default LIKE escape, text equality, no ColumnText, blank-padded receive: 10 red; order and
  escape alone: 6 red), then the expected values of the other 11 tests changed (11 red); all put back.
- INPFILE: nothing written; COBTUPDT reads it with `SequentialFile.fixed(step, "INPFILE", 53)` of the shared core.
- Ran: `tools/ci.sh --quick transaction-types` (QUICK OK), `tools/protected_paths.py --base origin/main` (0
  protected), and the acceptance command `tools/ci.sh` once at the end.
- Decisions TT1-TT8: in the pull request. Written that is not specific to this unit: nothing.
