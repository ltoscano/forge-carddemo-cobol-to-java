# shared core: any table as fixed-length legacy records and back (REPRO and SORT on a KSDS), moved from the loader

*Unit `shared-table-records` · context `shared-core` · module `destination/shared-core` · stage 0, place 15 in its context*

## What to do

The agent of #44 (`batch-job-runner`) stopped before writing any code: several steps of the jobs it runs copy a keyed file to a sequential file or back, and only the loader can do that (review `issues/reviews/batch-job-runner.md`, row JRR1 of `decision-log.md`; the step that opened wave 18 made it this unit, NW18-1). Move that code into the shared core, and nothing else: no job, no program, no utility step is written here.

**What is known.** REPRO from a KSDS (`legacy/app/proc/REPROC.prc:21-28` with `REPROCT.ctl`; `legacy/app/jcl/TRANREPT.jcl:23-27`, `PRTCATBL.jcl:29-33`, `TRANBKP.jcl:23-27`), REPRO into a KSDS (`COMBTRAN.jcl:44-48`, `CREASTMT.JCL:57-61`) and SORT with a KSDS as SORTIN (`CREASTMT.JCL:45`) need any table of `data/tables.json` as fixed-length cp037 records in key order, and records turned back into rows. That code is in module `loader` only: `TableMap` (84 lines: the records `Table`, `Column`, `Range`, `fromResource()` and `parse(InputStream)`, the packaged copy `destination/loader/src/main/resources/tables.json`, identical to `data/tables.json`, decision D17), `RecordCodec` (167 lines: `decode`, `encode`, `numericType`, decision D16 for FILLER) and `KeyedFileLoader` (147 lines: `load(Table, Path)` at `:45`, `unload(Table, OutputStream)` at `:62`, rows ordered by key type, decision D18; `count`; `FILLER_COLUMN`), all under `destination/loader/src/main/java/org/carddemo/loader/`. `loader` is an application module (`destination/conformance/modules/stack.json`) and `ArchitectureTest.java:96-97` forbids every module to use one, so `batch` cannot reach it. The shared core has the field codecs and `KeyedTable` over a `TableLayout` written per record class (`org.carddemo.sharedcore.file.table`), no raw-record view of a table, and no JSON reader.

**What to provide.** In the shared core, package `org.carddemo.sharedcore.file.table` beside `KeyedTable` (or a sub-package of it): (1) the table map read from `tables.json`, packaged unchanged once, in the shared core, at a resource path the shared core owns (no second copy in the loader; still byte-identical to `data/tables.json`, D17), and a `parse` that the IMS segment map `dbpautp0.json` keeps using (`ImsDatabaseLoader.segmentMap`, decision IMS7); (2) the record codec (one fixed-length cp037 record to its column values and back, the FILLER ranges as today); (3) the unload of a table to records in key order (D18) and the load of records into a table, from a file and from any sequence of records, over the `JdbcTemplate` the caller gives, for example a class `TableRecords` with `unload(table, OutputStream)` and `load(table, records)`. The JSON reader the shared core then needs is the one the loader already uses (Jackson 3, `tools.jackson`, version managed by the Spring Boot parent: no `<version>`); rewrite `destination/lock/` with `./conformance/check.sh --write-lock` and say in the pull request what it added. Behaviour does not change: same records, same order, same rows, same errors.

**The loader after the move.** `LoaderApplication`, `SegmentCodec`, `ImsDatabaseLoader` and `Db2InsertCards` use the shared core; `RecordCodec.java` and the loader's `tables.json` are gone. Two callers cannot be changed here: the tests of `destination/parity-tests` are protected (`tools/protected_paths.py`) and import `org.carddemo.loader.TableMap`, `TableMap.Table` and `KeyedFileLoader` (`Database.java:4-5, 16, 46-47`, `ScenarioData.java:14`, `MethodData.java:17`, `ReferenceHarness.java:21`, `ScenarioHarness.java:356`), and the loader's `RoundTripIT` must stay unchanged (it is the proof that nothing moved in the bytes). So `org.carddemo.loader.TableMap` (with `Table`, `Column`, `Range`, `fromResource`, `parse`) and `KeyedFileLoader` (constructor on a `JdbcTemplate`, `load`, `unload`, `count`, `FILLER_COLUMN`) keep their names and signatures, as thin adapters over the shared core: no parsing, no codec, no key order and no SQL of their own. Say in the pull request, in a section of its own, the exact change of `parity-tests` that would let the adapters go (for the orchestration, decision I15). If the adapters cannot be written without changing a protected file or `RoundTripIT`, stop: comment with the reason and the exact change needed, label `needs-attention`.

**Tests.** Move to the shared core the tests of the moved code that are not about the loader's application; add unit tests of the codec and of the unload order in the shared core whose expected values come from the legacy samples and sources (file and line cited), never from what the code answers; each shown failing once (say how in the pull request). Where a test needs the real database, use the test database the shared core already has (`shared-test-database`).

**Where you may write.** `destination/shared-core/`, `destination/loader/` (only to replace the local copies by the shared ones, as above) and `destination/lock/`. Not `destination/batch/` (#44 resumes on its branch after this merge and uses what you provide), not `parity-tests`, `references/`, `tests/`, `data/` or the harness. Other agents will build on this without seeing you: keep names close to the legacy vocabulary (REPRO, unload, KSDS), document each public type in one paragraph with the source lines it mirrors, and say in the pull request how #44 calls it for REPRO in each direction and for a SORTIN on a KSDS. Every translated program must stay green with no change to any test; the acceptance command names the batch programs and checks that `RoundTripIT` and `ReferenceHarnessProofIT` ran green, that `RecordCodec.java` and the loader's `tables.json` are gone, and that `RoundTripIT` is unchanged.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBACT01C CBACT02C CBACT03C CBACT04C CBCUS01C CBEXPORT CBIMPORT CBPAUP0C CBSTM03A CBSTM03B CBTRN01C CBTRN02C CBTRN03C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: 0, .* in org\.carddemo\.loader\.RoundTripIT' .ci-test.log && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: 0, .* in org\.carddemo\.paritytests\.ReferenceHarnessProofIT' .ci-test.log && test ! -e destination/loader/src/main/java/org/carddemo/loader/RecordCodec.java && test ! -e destination/loader/src/main/resources/tables.json && test -n "$(grep -rlE 'unload\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/file/table)" && git diff --quiet origin/main -- destination/loader/src/test/java/org/carddemo/loader/RoundTripIT.java

## Done when

```bash
tools/ci.sh CBACT01C CBACT02C CBACT03C CBACT04C CBCUS01C CBEXPORT CBIMPORT CBPAUP0C CBSTM03A CBSTM03B CBTRN01C CBTRN02C CBTRN03C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: 0, .* in org\.carddemo\.loader\.RoundTripIT' .ci-test.log && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: 0, .* in org\.carddemo\.paritytests\.ReferenceHarnessProofIT' .ci-test.log && test ! -e destination/loader/src/main/java/org/carddemo/loader/RecordCodec.java && test ! -e destination/loader/src/main/resources/tables.json && test -n "$(grep -rlE 'unload\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/file/table)" && git diff --quiet origin/main -- destination/loader/src/test/java/org/carddemo/loader/RoundTripIT.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agent of #44 (batch-job-runner) stopped: REPRO from and into a KSDS and SORT with a KSDS as SORTIN need a raw-record view of any table, which only the loader has and no module may use; the review decided to move it into the shared core (decision-log.md, rows JRR1, NW18-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-table-records`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/loader/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any module but those named in rule 2. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
