# shared-functions-mq-reasons (issue #141): note of the work

Unit `shared-functions-mq-reasons`, context `shared-core`: what the stops of #13 (prog-COTRTUPC) and #25
(prog-COACCT01) owed (decisions TPR1, TPR2, ACR1, NW10-1).

- Written: `Functions.testNumval`, `Functions.integerOfDate`, `Functions.dateOfInteger`
  (`destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java`); `MqCalls.reasonCode`, used
  by `MqCalls.answer` to read a forced reason code as a number or an `MQRC-*` name; the reference run of
  `destination/shared-core/src/test/resources/functions/` extended (FUNCS.cbl, 149 new inputs, output regenerated
  with the command of its README in `carddemo-cobol-reference:local`; the first 87 lines came out unchanged); 4 new
  tests in `FunctionsReferenceTest`, 3 in `MqCallsTest`.
- Proof: each new test was shown red once (the main versions of `Functions.java` and `MqCalls.java`, and six
  mutations of the new code), then restored; `tools/ci.sh --quick shared-core CODATE01` ended with `ci: QUICK OK`;
  the acceptance command of the issue was run in full on the final commit (result in the pull request).
- Expected values: from executing COBOL (GnuCOBOL 3.2, the reference image) for every function line; from the IBM MQ
  constants reference for 2033. z/OS was not executed: what it does for an invalid date (IGZ0160S, IGZ0159S) and
  for TEST-NUMVAL comes from IBM's documentation, cited in the code and in the README of the reference run.
- Not done: the digit limit of TEST-NUMVAL (18 under ARITH(COMPAT)): no program passes more than 2 characters;
  TEST-NUMVAL-C, LOWER-CASE, MOD (out of scope of the issue).
- Environment: no installation; the image `carddemo-cobol-reference:local` was already built.
- Decisions: in the pull request (FMR1 to FMR4).
