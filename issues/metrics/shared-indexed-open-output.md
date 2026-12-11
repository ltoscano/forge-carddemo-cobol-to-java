# shared-indexed-open-output (issue #166): metrics note

What was done: `org.carddemo.sharedcore.batch.IndexedFile.open(OpenMode.OUTPUT)`, when the OPEN is performed, now
removes every record of the file (in key order, through `KeyedFile.browseFromTheFirst()` and `delete(K)` of the
RECORD KEY), then allocates the dataset, then opens the file as before (decision T2R2, which overturns BF12). Not
performed, nothing removed, on a file already open (41) or under a forced failure (PC1); a forced success empties.
The documentation of `IndexedFile` (class and `open`) and of `Dataset` (class and `allocate`) now says so. No status,
no other statement, no announcement changed; `KeyedFile` and every context untouched.

Evidence: `IndexedFile.java` +28/-2, `Dataset.java` +10/-3 (documentation only), `IndexedFileTest` 4 new tests (in memory), `KeyedTableIT`
1 new test (real PostgreSQL, the table of CBTRN02C's TRANFILE). Before the change: 3 of the 4 in-memory tests red and
the database test red; the two that guard what must not change (41, forced failure) shown red by a mutation (emptying
moved outside the performed statement: 2 red), then restored. Acceptance command of the issue run in full once on the
committed branch: `ci: OK`, CBEXPORT 17 passed, 2 cannot be set up, 0 failed. Proof with branch `prog-CBTRN02C`
(b85aac1) merged on top in a throw-away clone: `tools/ci.sh CBTRN02C` gives CBTRN02C 7 passed of 7, `ci: OK`.

Duration and cost: `shared-indexed-open-output.md.metrics.json`; tokens and cost are attached after the run from the
transcript (`RUN_METRICS_TOKENS=later`), so the file written here reports none. Not measured: the wait for the checks
of the pull request after the finish command.
