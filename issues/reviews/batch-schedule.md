# Review of #61 `batch-schedule`: merged

- **Checked**: `tools/queue.py review 61` (checks green on head `da4bc7f`, run 47022867402, CLEAN, 17 files, 0 outside the unit, 0 missing, no lock change); the description in full; the whole main diff (`Chain`, `Node`, `NodeGuard`, `NodeLauncher`, `Scheduler`, `Schedules`, `ScheduleRun`, `ScheduleTimers`, `ScheduleProperties`, `ScheduleConfiguration`, `JobCommand`, `Jobs.closefil/openfil`, `application.yaml`), `ScheduleIT` in full and the one line of `JobRunnerIT`.
- **Verified on the legacy**: every in-condition, out-condition and SMART-folder out-condition of `CardDemo.controlm:3-92`; every `TRIGGERED JOBS` line and `1LJOB` section of `CardDemo.ca7` (the pages start at :18, :159 and :465); every `put` line of the four scripts; the ten CEMT commands of `CLOSEFIL.jcl` and `OPENFIL.jcl:22-30`.
- **Found**: the expected values of `ScheduleIT` are the oracle's job orders and conditions, recorded by a launcher of the test, not taken from the implementation. The one value that does not come from the oracle (MAXCCOK 4, BS3) is labelled as such. The agent's mutation run (11 of 16 red) was not rerun here.
- **Nit, not sent back**: the last node of CA7 page 3 is cited `@569` and described as having no section of its own. In fact the file ends with an empty `1LJOB,JOB=OPENFIL` section at :571 (the last line, with no newline). The behaviour is the same: that node triggers nothing.
- **Shared parts**: none. The guard reuses Spring Batch's refusal of a duplicate instance, and the timers use spring-context. Both stay in `org.carddemo.batch.schedule`.
- **Parity given up**: none silent. These are stated: MAXCCOK 4 (BS3), the hour and month day of the calendar (BS4), `MAXRERUN` not enforced (BS5), and the scripts' `sleep`s not reproduced (BS6).
- **Done**: pull request #192 merged (`bba492c`), issue #61 closed, branch deleted. BS1-BS7 copied, and review row BSR1 added.
- **Agent's run**: 1714 s from start to the pull request (as the pull request states). Tokens and cost were not measured by the run and will be attached from the workflow transcript.
- **Owed**: nothing.
