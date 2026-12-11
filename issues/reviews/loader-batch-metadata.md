# Review of #43 `loader-batch-metadata`: merged

- **Checked**: `tools/queue.py review 43` (checks green, mergeable, 7 files, 0 outside the unit, 0 missing; lock changed); the description in full; `BatchMetadataIT` and the assertion table (I16).
- **Found**: the oracle (`schema-postgresql.sql` of the locked spring-batch-core 6.1.0) is executed unchanged in a scratch schema and the catalogues compared (tables, 44 columns, 3 sequences, constraints, 6 indexes), with counts read by hand; seven mutations named, each caught (not re-run here).
- **Lock**: 6 new lines, all `loader ... :test`, each already locked at the same version in `batch`; no compile or runtime dependency added.
- **Shared parts**: none; nothing written another unit would need.
- **Parity given up**: none (no legacy behaviour in this unit).
- **Done**: pull request #93 merged, issue #43 closed, branch deleted; BM1-BM6 copied; review row BR1 (hand-over of the table prefix written on #44).
- **Agent's run**: 1848.6 s, 2.39 USD (`issues/metrics/loader-batch-metadata.md.metrics.json`).
- **Owed**: `batch-job-runner` (#44) sets `spring.batch.jdbc.table-prefix: batch_metadata.BATCH_` and does not initialise the schema. The agent saw one transient connection timeout in `transactions` (`OfferedInterfacesIT`) on a baseline run with other agents' containers up; not investigated.
