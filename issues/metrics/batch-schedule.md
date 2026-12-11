# batch-schedule (#61)

This unit adds the chains of the legacy's schedulers as flows of the batch application, in package
`destination/batch/.../schedule/`:
- the five Control-M folders, the three pages of the CA7 trigger listing, and the four scripts, written by hand
  with their lines;
- a scheduler with Control-M conditions read back per ODATE, CA7 triggers, and scripts in order;
- one guard against running the same job instance twice, on the Spring Batch metadata;
- calendar timers, disabled by default;
- `--schedule=CHAIN --odate=YYYYMMDD`.

It also adds CLOSEFIL and OPENFIL to `Jobs`. The closing test is `ScheduleIT`, with 16 tests whose expected values
come from the scheduler definitions, the scripts and the two JCL members.

- The first run of `ScheduleIT` (with `JobRunnerIT`, whose list of jobs gets the two new ones) was green: 16/16
  and 13/13.
- One mutation run made 11/16 tests fail. It changed five things at once: conditions ignored, CA7 propagating
  after NOTOK, scripts stopping at NOTOK, the guard defeated by a unique parameter, and timers created while
  disabled. The five tests that stayed green check orders and commands those mutations did not touch.
- The acceptance command of the issue ran once, in full, on the clean commit. Its result is in the pull request.
- There was no stop. Nothing changed outside `destination/batch/`: no change to compose, the POM, the lock or the
  conformance checks.
- Decisions BS1-BS7 are in the pull request.
- What is assumed rather than read from the legacy:
  - how the CA7 listing is cut into nodes (BS2);
  - MAXCCOK 4 (BS3);
  - the hours and days of the calendar (BS4).
- Lost time:
  - the first test launch did not run, because `timeout` does not exist on this macOS host (exit 127);
  - the mutation run took about 2 minutes longer, because the guard mutation let a blocked thread wait out its
    60-second latch.
