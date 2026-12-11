# Review of #35 `prog-CORPT00C`: merged (pull request #150)

- **Checked**: `tools/queue.py review 35` (0 missing, 5 files, 0 outside the unit); protected-paths and tests-conformance-parity green on head `222ea54` (run 46809971359, 14m1s), merge state CLEAN. The first run (head `6079f99`) failed on conformance rule collation-in-core; the agent corrected it with `Comparators.characters()` and said so.
- **Read**: the description in full; `Corpt00c.java` (611 lines) against `CORPT00C.cbl` MAIN-PARA `:163-202`, PROCESS-ENTER-KEY `:208-456`, SUBMIT-JOB-TO-INTRDR `:462-510`, WIRTE-JOBSUB-TDQ `:515-535`, `:540-646`, and JOB-DATA `:81-127` (17 JCL lines, the three FILLER groups by width).
- **Found**: same paragraph order and flags; the first SEND ends the task (`:580`); oddities kept and stated. No test or scenario in the diff, no scenario value in the code. Not specific: nothing declared; four private helpers about this program's fields, accepted.
- **Found too**: GR3 (catch a broker failure after the commit in `Region.run`, `Region.java:144`) was owed to this unit, but a program unit may not write in `destination/online/`. Not done, and still true on `main`.
- **Done**: merged (merge commit `47f7834`), #35 closed; decisions CR-1 to CR-4 copied; CR-R1 (the merge) and CR-R2 (GR3 moved to a unit of the `online` module) added to `decision-log.md`.
- **Owed**: GR3, to `next-wave`: a small unit in `destination/online` with a test where `queues.put` throws and the task still ends as committed. It holds no unit.
- **Agent's run**: 633.1 s (`issues/metrics/prog-CORPT00C.md.metrics.json`); its tokens and cost are attached later. This review's cost is reported as 0 (`RUN_METRICS_TOKENS=later`).
- `main` after the merge not checked here: the loop checks it once after the last review of the wave.
