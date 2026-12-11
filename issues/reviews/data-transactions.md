# Review of #29 `data-transactions`: merged

- **Checked**: `tools/queue.py review 29` (checks green, CLEAN, 15 files, 0 outside the unit, 0 missing; the lock changed: test-scope lines only, same versions as `cards`); the description in full; the diff of `api/Transaction`; whether any other module uses the `api` it changed (none).
- **Found**: five keyed files on `KeyedTable`, 14 integration tests with expected values from the samples and the source, each shown failing once (one run, 14 failures; not re-run here). FILLER carried in the record because COBIL00C writes the one READPREV left (TX1, scenario evidence); LOW-VALUES numerics null rather than 0 (TX3): an `api` change with no consumer yet.
- **Shared parts**: the in-memory `FileBarrier` of the tests is the third copy (AR1, owed). `TestDatabase.zoned` decodes overpunch for test loading; the loader has the same in `RecordCodec`, which a context cannot depend on: test scope, left.
- **Verified gaps of the shared core**: STARTBR with HIGH-VALUES answers NOT_FOUND (`TableBrowse.java:93`), needed by COBIL00C, COTRN00C, COTRN02C, COUSR00C; `KeyedTable.write` throws on a NULL column (`KeyedTable.java:181`). One shared unit owed to the next wave, with AR1 and AR3 (TR1); comments on #20, #33, #37, #39.
- **Parity given up**: none.
- **Done**: pull request #90 merged, issue #29 closed, branch deleted; its T1-T8 copied as TX1-TX8 (T1-T11 were taken); review row TR1.
- **Agent's run**: 1933.3 s, 7.51 USD (claude-opus-5-5; `issues/metrics/data-transactions.md.metrics.json`).
- **Owed**: the shared unit of TR1 (with AR1, AR3), before any of #20, #33, #37, #39 is opened.
