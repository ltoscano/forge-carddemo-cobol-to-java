# shared-batch-files (issue #71): metrics note

What was done: the pieces of CBACT02C that every batch program needs were moved to the shared core, package
`org.carddemo.sharedcore.batch`, and widened to what the other batch programs do: `IndexedFile` and
`SequentialFile` (FILE STATUS of OPEN, READ, START, WRITE, REWRITE, DELETE, CLOSE, announced to the test hook,
forced answers), `RecordLayout` (a record of data/layouts.json as bytes and DISPLAY characters, from field values;
packaged as `record-layouts.tsv`, checked against data/layouts.json by a test), `BatchParagraphs`
(9910-DISPLAY-IO-STATUS, 9999-ABEND-PROGRAM). `KeyedFile` gained a default `browseFromTheFirst()`. CBACT02C now
uses them; its tests are unchanged and green.

Evidence: 1047 lines of main Java in the new package, 691 lines of tests (27 new tests, each shown failing once by
altering its expected values, then restored); a GnuCOBOL probe of the statuses no legacy program exercises
(`destination/shared-core/src/test/resources/batch/file-status-probe/`), run in the local reference image, nothing
downloaded. Acceptance: `tools/ci.sh CBACT02C` and `tools/protected_paths.py --base origin/main` (see the pull
request for their last lines).

Duration and cost: `shared-batch-files.md.metrics.json` (1526 s, 8.80 USD at list prices). Not measured: the closing
message after the finish command, and the review of the pull request.
