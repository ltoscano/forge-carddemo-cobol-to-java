# Review of #176 `shared-table-records`: pull request #177 merged

- **Checked**: `tools/queue.py review 176`: 0 missing, 18 files, 0 outside the unit; protected-paths and tests-conformance-parity green on head `46f57ad` (run `46897772950`, conclusion success), merge state CLEAN.
- **Read**: the description in full; `TableRecords`, `TableMap`, `RecordCodec` of the shared core diffed against the loader's originals on `main`: package, doc, `RESOURCE`, `public` on `parse`/`numericType`, and the new `load(table, Iterable<byte[]>)` only; same SQL, comparator, errors.
- **Verified**: the packaged `tables.json` is `cmp`-identical to `data/tables.json` (D17); the loader's adapters `TableMap` and `KeyedFileLoader` only convert and delegate; `RoundTripIT` and every program test unchanged.
- **Accepted**: `LegacySqlRowsIT` and `ImsRoundTripIT` changed imports and a constructor only, following the new `LoaderApplication.run` (STD5); loader application tests, not protected.
- **Lock**: Jackson 3 moves from `test` to `compile` in the modules over the shared core, same versions.
- **Tests**: `RecordCodecTest` (6) and `TableRecordsIT` (6), expected values from the legacy samples and copybooks, each shown failing once.
- **Done**: merged (merge commit `8ef5c53`), issue #176 closed; decisions STD1-STD6 and review row STR1 in `decision-log.md`.
- **Agent's run**: 1225.4 s (`issues/metrics/shared-table-records.md.metrics.json`); tokens and cost attached later from its transcript.
- **Owed**: #44 may go on (NW18-1); the `parity-tests` change listed in the pull request, to retire the adapters (I15), for the orchestration.
- `main` not checked here: the loop checks it after the last review of the wave.
