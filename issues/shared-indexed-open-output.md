# shared core: OPEN OUTPUT of an indexed file empties its table (T2R2, BF12 overturned)

*Unit `shared-indexed-open-output` · context `shared-core` · module `destination/shared-core` · stage 0, place 6 in its context*

## What to do

The agent of #38 (`prog-CBTRN02C`) stopped after translating: 6 of its 7 reference cases fail on TRANFILE alone, because OPEN OUTPUT of an indexed file does not empty the table that already holds a record. The review confirmed the stop and decided a shared-core unit (rows T2R1 and T2R2 in `decision-log.md`, review `issues/reviews/prog-CBTRN02C.md`); the step that opened wave 15 made it this unit (NW15-1). Provide it in the shared core, and nothing else: no program is translated or changed here.

**What is known.** `org.carddemo.sharedcore.batch.IndexedFile.open(OpenMode.OUTPUT)` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/batch/IndexedFile.java`, method `open`) only calls `dataset().allocate()`, and `Dataset.allocate()` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/program/Dataset.java`) only marks a table allocated: the records already in the table stay. That was decision BF12 (agent of #71, pull request #77: "in the jobs, the step that defines the cluster gives it to the program empty"). Its premise is false for CBTRN02C: `legacy/app/cbl/CBTRN02C.cbl:34-38` declares TRANFILE INDEXED and `:254-256` opens it OUTPUT, while `legacy/app/jcl/TRANFILE.jcl` STEP10 defines the cluster without REUSE and STEP15 loads the INIT record into it (REPRO of `DALYTRAN.PS.INIT`). The recorded runs of the reference runtime show the table emptied: TRANFILE holds 262 records (91700 bytes) after case `posttran-step15`, only what the program wrote, and the INIT record is kept only in `no-dalytran`, where the program ends before its OPEN (`references/cases/CBTRN02C/`, the seven cases; T2R1 lists the sizes). Decision T2R2 overturns BF12: **(a) OPEN OUTPUT of an indexed file over a table removes every record of that dataset, then marks it allocated**. Rejected there, do not reopen: (b) OPEN OUTPUT of a non-empty file fails, as R11 expects of z/OS without REUSE (it contradicts the recordings and rests on an unverified reading); (c) the cases bind TRANFILE empty; a local delete of every key in CBTRN02C (the copy `CLAUDE.md` forbids; CBEXPORT's EXPFILE, `legacy/app/cbl/CBEXPORT.cbl`, OPEN OUTPUT of an INDEXED file, is the second user).

**What to provide.** In `IndexedFile.open`, for `OpenMode.OUTPUT`, when the OPEN is performed (not when it answers 41 on a file already open, nor when a forced failure answers in its place, decision PC1; a forced success is performed with its effects, as for every statement): every record of the file is removed, then the dataset is allocated, then the file is open for output as today. Use the operations `KeyedFile` already offers (`browseFromTheFirst()` and `delete(K)`, `destination/shared-core/src/main/java/org/carddemo/sharedcore/file/KeyedFile.java`) unless that cannot work on the PostgreSQL implementation in `org.carddemo.sharedcore.file.table`; if you need another operation, stop and comment with the reason, label `needs-attention`. The files declared from another context's `api` (`IndexedFile.sequentialInput`, `randomInput`) already refuse OPEN OUTPUT (decision AI2): unchanged. Sequential files (`SequentialFile`) already recreate the file: unchanged. Correct the documentation of `IndexedFile.open` and of `Dataset.allocate` (and of the class `Dataset` where it says what OPEN OUTPUT does) to say what the code now does, citing T2R2. Nothing else changes: no status, no other statement, no announcement to `JobStep.responses()`.

**Tests.** In `destination/shared-core/src/test/java/org/carddemo/sharedcore/file/IndexedFileTest.java`, over `InMemoryKeyedFile` as the other tests there, a test method whose name begins `open_output_empties_`: a table with records, OPEN OUTPUT answers `00`, after CLOSE an OPEN INPUT reads `10` at once (nothing left), and a record written after the OPEN OUTPUT is the only one left. Also: OPEN OUTPUT forced to a failure (as `forced_answers` forces statuses) leaves the records in place; OPEN OUTPUT on a file already open (`41`) leaves them in place. Each test shown failing once before the change (say how in the pull request). Where the PostgreSQL implementation of `KeyedFile` is used for the emptying, a test against the real database where the shared core already has such tests. Expected values come from T2R1 and T2R2 (the recordings) and from the source lines above, never from what the new code answers; list in the pull request every assertion and where its expected value comes from.

**Proof with the stopped unit.** In the pull request, say what `tools/ci.sh CBTRN02C` gives with branch `prog-CBTRN02C` (head `b85aac1` or later) merged on top of this branch in a throw-away clone: the review expects 6 failed before and 7 passed after (T2R2). Do not push anything to that branch. If it is not 7 passed, say which cases fail and why.

**Where you may write.** In the shared core only (`destination/shared-core/`). Do not change `KeyedFile`'s operations, the code or tests of any context, `references/`, `tests/`, or the harness. CBEXPORT (the other program that opens an indexed file OUTPUT; none of its scenarios plants an EXPFILE record) and every other translated program must stay green with no change to any test. #38 (`prog-CBTRN02C`) waits for this unit and resumes on its branch after its merge. The acceptance command fails before the work: it requires a test `open_output_empties_*` in `IndexedFileTest` and `IndexedFileTest` run green.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBEXPORT && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.file\.IndexedFileTest' .ci-test.log && grep -qE 'void open_output_empties_[a-z_]+\(' destination/shared-core/src/test/java/org/carddemo/sharedcore/file/IndexedFileTest.java

## Done when

```bash
tools/ci.sh CBEXPORT && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.file\.IndexedFileTest' .ci-test.log && grep -qE 'void open_output_empties_[a-z_]+\(' destination/shared-core/src/test/java/org/carddemo/sharedcore/file/IndexedFileTest.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agent of #38 (prog-CBTRN02C) stopped: OPEN OUTPUT of the indexed TRANFILE leaves the INIT record the job chain loads, while the recordings show the file emptied; the review decided OPEN OUTPUT empties the table, overturning BF12, in the shared core (decision-log.md, rows T2R1, T2R2, NW15-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-indexed-open-output`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
