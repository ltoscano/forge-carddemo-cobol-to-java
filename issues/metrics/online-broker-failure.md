# online-broker-failure (#154): note of the work

- `Region.run` catches a failure of `queues.put` after the commit, logs it (transaction, number of messages,
  queues) and returns the outcome of the committed task (GR3, CR-R2, NW12-2). No retry, no outbox (G8).
- New `BrokerFailureIT` (2 tests): a test program writes a USRSEC record and XCTLs to CORPT00C, which submits the
  monthly report to JOBS. With a refusing broker the task ends as committed, the record is in the database, the
  terminal's next key runs CR00 with the REENTER commarea; with the real broker JOBS holds exactly the 17 records
  of `CORPT00C.cbl:81-125`. Shown red before the change (`UncategorizedJmsException` at `Region.java:144`).
- Runs: quick run before the change (red, 4 min 52 s), quick run after (QUICK OK), protected paths (0 of 2),
  the acceptance command of the issue in full once (see the pull request).
- Nothing written that is not specific to the unit. No change outside `destination/online/`.
