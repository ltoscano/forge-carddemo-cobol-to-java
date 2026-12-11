# batch-internal-reader (#59)

The internal reader of the destination, in `destination/batch/.../intrdr/`: it reads the job CORPT00C writes to the
queue `JOBS` (Artemis) and the job a step writes to `SYSOUT=(A,INTRDR)` (INTRDRJ1), recognises a procedure or job the
runner defines, binds the dates, dataset names and in-stream data of the cards, and runs it as a Spring Batch job; any
other job is rejected and reported in the spool. Jobs INTRDRJ1, INTRDRJ2 and procedure TRANREPT added to `Jobs.java`;
REPRO `IFILE`/`OFILE`; in-stream data for a program DD. Test `InternalReaderIT`, 5 tests, expected values from the
CORPT00C scenarios, the TRANREPT recording `tranrept-chain`, `CVTRA07Y.cpy` and `INTRDRJ1/2.JCL`.

- First quick run: 4 of 5 tests errored (the scenarios folder is `SCENARIOS_DIR/scenarios/`, not `SCENARIOS_DIR/`);
  fixed, then 5/5 green (7.9 s).
- One mutation run (three mutations at once: overrides not applied, an unknown job guessed, INTRDR output dropped):
  5/5 failed. Mutations removed with `git checkout`.
- The acceptance command of the issue (full `tools/ci.sh` plus the report checks) ran once on the clean commit:
  see the pull request for its last lines.
- New dependency: `spring-boot-starter-artemis` and `testcontainers-activemq` (test) in `batch`; lock rewritten with
  `./conformance/check.sh --write-lock lock-manifest`. No compose, parent POM or conformance change (IR6: the reader
  runs with `--internal-reader`; a compose service for it is suggested to the orchestration, not needed).
- No stop. Decisions IR1-IR12 are in the pull request, to be copied into `decision-log.md` by whoever merges.
- Lost time: the first compile attempt used `timeout`, which this macOS host does not have (exit 127); run again
  without it.
