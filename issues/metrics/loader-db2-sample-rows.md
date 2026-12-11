# loader-db2-sample-rows (issue #46): work note

Unit `loader-db2-sample-rows`, context `loader`, module `destination/loader`. No program translated.

- Written: `org.carddemo.loader.Db2InsertCards` (131 lines: reads `DB2LTTYP.ctl` and `DB2LTCAT.ctl` from
  `$LEGACY_DIR` in the order of `CREADB21.jcl` and inserts each card as one multi-row INSERT into empty tables
  only); `LoaderApplication` calls it after the keyed files (+5 lines); `LegacySqlRowsIT` (10 integration tests,
  240 lines: V3 against the DDL, foreign key and delete rule, unique indexes, the 7 and 18 rows after
  `loader load`, the empty-table rule); `Db2InsertCardsTest` (3 unit tests of the card reader).
- V3 not changed: it already matched the DDL. No dependency added.
- Proof that the test can fail: one expected value changed per test, all at once: 10 of 10 failed; then code and
  V3 changed (empty-table check off, `ON DELETE NO ACTION`, `xauthfrd` dropped): 5 of 10 failed. Restored with
  `git checkout`.
- Commands run: `tools/ci.sh --quick loader` (QUICK OK) on the work tree; on the clean committed branch
  `python3 tools/protected_paths.py --base origin/main` (4 files, 0 protected) and the acceptance command of the
  issue in full (exit 0, `ci: OK`, `LegacySqlRowsIT` tests="10" failures="0" errors="0" skipped="0").
- Decisions: in the pull request (LDB1-LDB6), to be copied into `decision-log.md` by whoever merges.
- Not done here: the diary entry (outside the unit's perimeter).
