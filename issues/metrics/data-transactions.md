# data-transactions (issue #29): note of the work

Unit `data-transactions`, context `transactions`: data access of the five keyed files the context owns
(TRANSACT, TCATBALF, DISCGRP, TRANTYPE, TRANCATG) on the tables of the loader, through `KeyedTable` of the shared
core, and the interface of `org.carddemo.transactions.api` that export-import calls (CBEXPORT).

- Written: `destination/transactions/src/main/java/org/carddemo/transactions/data/` (TransactionFiles,
  TransactionsOffered, TranCatBalRecord, DisGroupRecord, TranTypeRecord, TranCatRecord), `api/Transaction` (FILLER
  carried, LOW-VALUES numerics nullable) and `api/Transactions` (`inBatch`), the POM of the module (spring-jdbc; test
  dependencies of #74), `destination/lock/maven-dependencies.txt` rewritten by `./conformance/check.sh --write-lock`.
- Nothing written for the six sequential datasets of the context: they go through `SequentialFile` of the core.
- Proof: 14 integration tests against PostgreSQL (`TransactionFilesIT`, `OfferedInterfacesIT`), all green; with one
  expected value changed in each, 14 of 14 failed (one mutation run, then restored).
- Found and reported, not fixed (shared core, not this unit's to change): STARTBR with a key of HIGH-VALUES answers
  NOTFND (needed by COBIL00C, COTRN02C, COTRN00C, COUSR00C); `KeyedTable.write` throws on a null column value (the
  LOW-VALUES numerics of D15); amounts of a larger scale than the column are rounded by PostgreSQL silently.
- Environment: the first baseline run of `tools/ci.sh` was invalid (files were edited in the same working copy while
  it ran); `./conformance/check.sh` on the untouched `main` passed. One run failed with a connection timeout to the
  test database while another agent's tests ran on the same Docker host; the sample loads were made batch inserts and
  the next runs were green. Four full runs of `tools/ci.sh` and one module-only run in all.
- Decisions: in the pull request (T1 to T8).
