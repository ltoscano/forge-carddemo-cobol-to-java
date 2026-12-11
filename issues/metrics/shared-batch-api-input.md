# shared-batch-api-input (issue #119): metrics note

What was done: `org.carddemo.sharedcore.batch.IndexedFile` gained three factories for an INPUT file of another
context, declared from its DD name and what that context's `api` offers: `sequentialInput(step, ddName,
Supplier<Browse<R>>)` (ACCESS SEQUENTIAL: CBSTM03B XREFFILE, CBEXPORT's five files), `randomInput(step, ddName,
Function<K, FileResult<R>>)` (ACCESS RANDOM read by key: CBTRN01C, CBTRN02C, CBACT04C by the alternate key,
CBTRN03C) and `randomInput(step, ddName)` (a RANDOM file only opened and closed: CBTRN01C CUSTFILE and CARDFILE).
They sit on a private read-only `KeyedFile` inside `IndexedFile`, so the statuses (00, 02, 10, 23, 35, 41, 42, 46,
47), forced answers and announcements are the existing code of `IndexedFile`, not a copy. OPEN OUTPUT, I-O, EXTEND,
START, WRITE, REWRITE, DELETE and READ by key without a reader throw `IllegalStateException` naming the DD, before
they are announced. No other file changed; `KeyedFile`, the `api` packages and every test of a context untouched.

Evidence: 170 lines added to `IndexedFile.java` (of which about 110 code), `ApiInputFileTest` 310 lines, 10 tests.
Each test shown failing once (one expected value changed in each: 10 of 10 red, then restored); the refusal shown
load-bearing by disabling it in the code (2 tests red, then restored). Quick run `tools/ci.sh --quick shared-core
CBACT01C`: QUICK OK. The acceptance command of the issue run in full once on the committed branch (see the pull
request for its last lines).

Duration and cost: `shared-batch-api-input.md.metrics.json`; tokens and cost are attached after the run from the
transcript (`RUN_METRICS_TOKENS=later`), so the file written here reports none. Not measured: the wait for the
checks of the pull request after the finish command.
