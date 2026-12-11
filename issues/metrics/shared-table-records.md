# shared-table-records (issue #176): metrics note

What was done: the raw-record view of any table of `data/tables.json` moved from the loader into the shared core,
package `org.carddemo.sharedcore.file.table`: `TableMap` (the map, now packaged once at
`/org/carddemo/sharedcore/file/table/tables.json`, byte-identical to `data/tables.json`; `parse` public, used by
the loader for `dbpautp0.json`), `RecordCodec` (moved with `git mv`, unchanged code but the package, `numericType`
made public for `SegmentCodec`), and `TableRecords` (the load and unload of `KeyedFileLoader`, plus
`load(table, Iterable<byte[]>)` for records that are not in a file). The loader keeps `TableMap` and
`KeyedFileLoader` as adapters that only convert records and delegate, for `parity-tests` (protected) and
`RoundTripIT` (unchanged). `LoaderApplication`, `ImsDatabaseLoader` and `SegmentCodec` use the shared core;
`LegacySqlRowsIT` and `ImsRoundTripIT` follow the new signature of `LoaderApplication.run` (imports and the
constructor only). Jackson 3 (`tools.jackson.core:jackson-databind`, managed version) added to the shared core;
the lock rewritten with `./conformance/check.sh --write-lock`: scopes test to compile, no new version.

Evidence: `RecordCodecTest` (6 unit tests) and `TableRecordsIT` (6 integration tests on the shared test database),
expected values from the legacy samples, their ASCII copies and the copybooks. Each test shown failing once: one
expected value changed in each, 6 of 6 unit tests red, then (unit tests restored, since a red unit test stops the
build before the integration tests) 6 of 6 integration tests red, then both restored and compared with `cmp`.
Quick run `tools/ci.sh --quick loader`: QUICK OK. The acceptance command of the issue run in full once on the
committed branch: exit 0, `ci: OK`, 21 conformance rules checked and 0 failed, `RoundTripIT` 14 tests and
`ReferenceHarnessProofIT` 53 tests green.

Duration and cost: `shared-table-records.md.metrics.json`; tokens and cost are attached after the run from the
transcript (`RUN_METRICS_TOKENS=later`), so the file written here reports none. Not measured: the wait for the
checks of the pull request after the finish command.
