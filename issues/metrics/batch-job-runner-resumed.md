# batch-job-runner (#44): resumed and carried to a pull request

Resumed on branch `batch-job-runner` after "May go on" (#176 `shared-table-records` merged, `TableRecords` in the
shared core). Dependencies #43, #38, #34 and #176 closed; `main` green on its last code commit (`a19823c`).

Written, all under `destination/batch/` (plus two lines of `destination/lock/`):

- `jcl/`: the job model (`Dd`, `Step`, `JobDefinition`) and `Jobs`, the 14 jobs of the issue and the CBTRN01C job
  of S6, transcribed once from their JCL with the lines they come from (REPROC expanded, REPROCT.ctl as its SYSIN).
- `dataset/`: `Catalog` (clusters as the tables of `tables.json`, whether each is defined; files and generations
  under a root folder), `GenerationDataGroup` (implements the shared core's `GenerationGroup`), `Allocation`.
- `utility/`: IDCAMS (REPRO, DELETE, DEFINE CLUSTER, SET, IF ... THEN), SORT (SORT FIELDS CH/BI/ZD/PD, INCLUDE
  COND, OUTREC with columns, blanks and EDIT, SYMNAMES, concatenated SORTIN, a cluster as SORTIN), IEFBR14.
- `runner/`: `JobRunner` and `JobRun` (COND, allocation, dispositions, JCL errors, S806, spool), results,
  `LanguageEnvironment` (CEE3ABD, MVSWAIT).
- `BatchJobs` (every job as a Spring Batch job, metadata in `batch_metadata`), `BatchConfiguration`, `JobCommand`
  (`--job=NAME`), `application.yaml` (table prefix of BM6, no schema initialisation).
- `JobRunnerIT`, 13 tests: POSTTRAN and TRANREPT through Spring Batch against their recordings, and the utility
  statements of PRTCATBL, TRANREPT, COMBTRAN, TRANBKP, CBEXPORT, CREASTMT, READACCT and WAITSTEP on hand-worked
  inputs. Each of the 13 was shown failing once with one expected value changed (13 failures, then restored).

Not built: IEBGENER and SORT's SUM (no job of the unit uses them; JR9). Not run by the test: the program steps of
READACCT, READCARD, READCUST, READXREF, INTCALC, CBEXPORT, CBIMPORT, CREASTMT (STEP020-040) and CBTRN01C, whose
running end to end is the `end-to-end` unit's.

## Second resumption (after JRR2): the proof run to its end

The first resumption ended before its acceptance run finished (JRR2: the run had been left in the background).
This run merged `main` (`89ab14e`) into the branch with no conflict, ran `tools/ci.sh` in full in the foreground on
a clean checkout (`ci: OK`, gate: 44 programs, 42 translated, 0 problems), then the four `grep`s of the acceptance
command on `TEST-org.carddemo.batch.JobRunnerIT.xml` (13 tests, 0 failures, 0 errors, 0 skipped: exit 0), and
`tools/protected_paths.py` (27 files changed, 0 protected). No code was changed in this run; the mutation of the 13
tests was not repeated. The metrics file next to this note is this run's (669 s); the first resumption left none, so its time is not measured.
