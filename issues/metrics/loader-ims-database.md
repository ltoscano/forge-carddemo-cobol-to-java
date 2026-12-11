# loader-ims-database (issue #47): work note

Unit `loader-ims-database`, context `loader`, module `destination/loader`. No program translated.

- Written: migration `V6__ims_database_dbpautp0.sql` (tables `authorizations.pautsum0`, `pautdtl1`,
  `dbpautp0_unload_control`, index `pautindx`), the column map `dbpautp0.json` (from `data/layouts.json`),
  `SegmentCodec` (150 lines), `ImsDatabaseLoader` (301 lines), `loader load` and `loader unload DBPAUTP0 <file>` in
  `LoaderApplication`, `IMS.md` (tables, rules, unload format, PSB table); `ImsRoundTripIT`, 8 integration tests
  against PostgreSQL 18.7 (303 lines). Changed: `RecordCodec.numericType` made package-private; `FlywayMigrationIT`
  expects migration 6; `LegacySqlRowsIT` passes the IMS loader to `LoaderApplication.run`.
- Found in the oracle: the last root (file offset 51508) holds spaces in its packed fields (key included) and
  X'4040' in its two halfword counts; the file is written by `DFSURGU0` (`jcl/DBPAUTP0.jcl`), not by `UNLDPADB.JCL`.
- Proof that the tests can fail: (A) one expected value changed in each of the 8 tests at once: 8 of 8 red;
  (B) every numeric field stored as opaque bytes: round trip green, 4 field tests red; (C) the map's offsets of two
  fields swapped (reader and writer wrong the same way): round trip green, 2 tests red; (D) children unloaded in
  descending order: the 2 round-trip tests red. Sources restored after each (byte compare against saved copies).
- Commands run: `tools/ci.sh --quick loader` (QUICK OK), the 4 mutation runs of `ImsRoundTripIT` alone in the test
  container, then on the committed branch the acceptance command of the issue (`tools/ci.sh` + report greps: exit 0,
  `ci: OK`) and `tools/protected_paths.py --base origin/main` (0 protected of 10 files).
- Decisions: in the pull request (IMS1-IMS8), to be copied into `decision-log.md` by whoever merges.
- Not done here: the diary entry (`diary-experiment-03.md` is outside the unit's perimeter).
