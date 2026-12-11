# shared-mq-time-display (issue #108): note of the work

Unit `shared-mq-time-display`, context `shared-core` (also `no-shared-data`): the three pieces the pathfinder CODATE01
wrote locally, moved into the shared core and fitted to the programs that will use them (decisions CDR1, NW5-1).

- Written: `destination/shared-core/.../sharedcore/mq/` (MqConstants, Mqmd, Mqod, Mqgmo, Mqpmo, Mqtm, MqCalls with
  MQPUT1 and both spellings of a forced call), `sharedcore/online/CicsTime` (ASKTIME, FORMATTIME with every option of
  COBIL00C, CODATE01, COPAUA0C, COPAUS2C), `sharedcore/online/Display` (DISPLAY in an online task); `Codate01` uses
  them; the local package `org.carddemo.noshareddata.mq` and `Codate01.display` are deleted.
- Evidence for DISPLAY: the COBOL probe `destination/shared-core/src/test/resources/display/DISPLAY.cbl` was run in the
  reference image (`carddemo-cobol-reference:local`, already present: nothing downloaded); its output is kept and read
  by `DisplayReferenceTest`. CMQV values were checked against the IBM MQ constants reference (PDF of V7.0.1.4, page per
  family, and the MQ 9.4 page for MQOO); the FORMATTIME passages come from the CICS TS 6.x reference. Neither MQ nor CICS
  was executed.
- Proof: 20 unit tests (MqCallsTest 10, CicsTimeTest 6, DisplayReferenceTest 4), all green. Two mutation runs of the
  main code turned 16 and then the other 4 red, and the code was restored byte for byte. Quick run
  `tools/ci.sh --quick no-shared-data CODATE01`: QUICK OK, CODATE01 10 of 10 runnable. The full acceptance command was
  run once (its result is in the pull request). `tools/protected_paths.py`: 0 protected.
- Not done: COMP-5 and binary items of more than 9 digits in DISPLAY (no online program displays them; refused); the
  message id MQ would assign to a put (left to whoever delivers, I7).
- Decisions: in the pull request (1 to 7).
