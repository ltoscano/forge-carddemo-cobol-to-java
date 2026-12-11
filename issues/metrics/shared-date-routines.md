# shared-date-routines (#160): note of the work

Shared unit, no program translated. Two things the reviews of #28 and #36 owed to the shared core (AUPR1, IC-R2,
NW13-1).

1. CSUTLDTC and CEEDAYS moved from `destination/transactions/.../programs/` to the new package
   `org.carddemo.sharedcore.subprogram`: `Csutldtc.java`, `Ceedays.java` and `CsutldtcTest.java` changed only in
   their package line (git sees them as renames); the `META-INF/services` file of `transactions`, whose only line
   registered CSUTLDTC, is deleted and replaced by `shared-core/.../META-INF/carddemo/programs/CSUTLDTC`;
   `Corpt00c.java` gains one import. A `package-info.java` documents the new package.
2. `BatchParagraphs.db2FormatTimestamp(JobStep)` is the paragraph Z-GET-DB2-FORMAT-TIMESTAMP
   (`CBACT04C.cbl:613-626` = `CBTRN02C.cbl:692-705`, records `:141-165` = `:150-174`, compared again here after
   cutting columns 1-6 and 73-80: identical). Its body is CBACT04C's private method, moved; CBACT04C calls the
   shared one and loses its now unused import of `Functions`. `Db2FormatTimestampTest`: five tests, expected values
   built by hand from the layouts; all five shown red once in one run with every expected value altered
   (5 failures of 5), then restored.

Checks run: the mutation run above (shared-core only, `-Dtest=Db2FormatTimestampTest`); `tools/protected_paths.py`
(12 files, 0 protected); the full acceptance command of the issue, once, on the committed branch.
