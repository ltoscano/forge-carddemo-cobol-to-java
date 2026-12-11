# shared-keyed-table (issue #70): note of the work

Unit `shared-keyed-table`, context `shared-core`: one implementation of `KeyedFile` and `Browse` on a table of the
loader, for every context; `cards` and `users` refitted to it, their own copies deleted. No program translated.

- Written: package `org.carddemo.sharedcore.file.table` (`KeyedTable`, `TableBrowse`, `TableKey`, `TableLayout`,
  `EbcdicOrder`, 818 lines with javadoc), moved from `cards` and generalised to the keys of every keyed file in
  `data/tables.json`: one character field, one numeric field, several fields mixing both, and a numeric or character
  alternate key. `CardFiles` (cards) and `UserSecurityFile` (users) now describe their tables in a `TableLayout`;
  `SecUserData.key` removed (the padding of a key is now in `TableKey`). `shared-core/pom.xml`: `spring-jdbc`, and the
  test dependencies `cards` already had; `destination/lock/maven-dependencies.txt` rewritten with
  `./conformance/check.sh --write-lock` (+40 lines, -1).
- Behaviour kept: the one of `cards` (K2, K11). Changed for `users`: a browse keeps a position and sees later writes,
  instead of a sorted snapshot read at STARTBR (U1, U2 superseded). The integration tests of both modules are
  unchanged and green (cards 23, users 17), and so are CBACT02C (2 of 2) and COSGN00C (14 of 14).
- Proof: `TableKeyTest` (4 unit tests) and `KeyedTableIT` (15 integration tests, PostgreSQL 18.7, the loader's
  migrations, tables USRSEC, TCATBALF and TRANSACT of the product). With one expected value changed in each, all at
  once: 19 of 19 failed; restored.
- Acceptance command: `tools/ci.sh CBACT02C COSGN00C && test -z "$(ls .../KeyedTable.java .../TableBrowse.java)"`
  exit 0 on the committed branch; `tools/protected_paths.py --base origin/main`: 17 files changed, 0 protected.
- Not done by this unit: the reset of the alternate-index order by the jobs that rebuild it (S11, BLDINDEX); an index
  for the EBCDIC order expression (K2); a numeric key given as text (COACTUPC reads CXACAIX and ACCTDAT with
  RIDFLD `WS-CARD-RID-ACCT-ID-X`, an X(11) redefinition of a 9(11) field, `COACTUPC.cbl:381-383`, `:3655-3657`,
  `:3704-3706`): `TableKey.numeric` takes a `Long`, so the translator converts, as the digits are the same bytes.
- Decisions: in the pull request.
