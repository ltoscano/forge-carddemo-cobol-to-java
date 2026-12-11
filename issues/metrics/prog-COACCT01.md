# prog-COACCT01 (issue #25): stopped before the pull request

**Outcome: stopped** (skill `implement-issue-2-java`, "When to stop": a change is needed in the shared core).

## What was done

- Dependencies #21, #108, #72, #120 closed; last CI run on `main` green (`dc23265`; the later commit `a65cefc`
  changes only `issues/` and `decision-log.md`).
- COACCT01 (`legacy/app/app-vsam-mq/cbl/COACCT01.cbl`, 620 lines) translated to
  `destination/accounts/src/main/java/org/carddemo/accounts/online/COACCT01.java`, following the shape of the MQ
  pathfinder CODATE01 (`destination/no-shared-data/.../Codate01.java`), whose source differs from COACCT01 only in
  4000-PROCESS-REQUEST-REPLY, the reply queue name and the paragraph name 'CICS RETREIVE'. Registered by
  `destination/accounts/src/main/resources/META-INF/carddemo/programs/COACCT01`.
- `destination/translated/COACCT01` **not** added: the program is not green.

## Quick run

`tools/ci.sh --quick accounts COACCT01` (module accounts and what it depends on, then the parity tests and gate):

```
gate: COACCT01: 20 tests, 13 passed, 0 cannot be set up, 7 failed
  FAIL COACCT01: first-entry-queue-already-empty (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
  FAIL COACCT01: drain-backlog-and-clear-shorter-reply (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
  FAIL COACCT01: input-close-fails-once-then-recovers (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
  FAIL COACCT01: persistent-input-close-error (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
  FAIL COACCT01: reply-close-error-restarts-with-stale-input-handle (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
  FAIL COACCT01: error-close-fails-and-error-put-succeeds (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
  FAIL COACCT01: error-close-fails-and-error-put-fails (not verified by execution): For input string: "MQRC-NO-MSG-AVAILABLE"
ci: QUICK FAILED
```

(The gate also says "translated but not listed in translated", expected while `destination/translated/COACCT01` is
absent.) Every other translated program stayed green.

## Why it stopped

The 7 failures are a `NumberFormatException` thrown in the shared core, not in the translation:

```
at org.carddemo.sharedcore.mq.MqCalls.answer(MqCalls.java:193)
at org.carddemo.sharedcore.mq.MqCalls.mqget(MqCalls.java:112)
at org.carddemo.accounts.online.COACCT01$Run.getRequest3000(COACCT01.java:337)
```

`MqCalls.answer` reads the reason code a test forces with `Integer.parseInt` only
(`destination/shared-core/src/main/java/org/carddemo/sharedcore/mq/MqCalls.java:193`), while the completion code
next to it accepts a name (`compCode`, `MQCC-OK` ...). The 7 runnable scenarios force the MQGET reason as the
constant name, `"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"` (`tests/scenarios/COACCT01/scenarios.json` lines 26, 1225,
1325, 1399, 1475, 1569, 1702), the reason the source tests by name (`COACCT01.cbl:377`,
`IF MQ-REASON-CODE = MQRC-NO-MSG-AVAILABLE`). The scenario is right about the source; the shared core cannot read
it. Working around it in the module (catching the exception, or wrapping `task.responses()` to translate names) would
be a local copy of something general: COPAUA0C and `online-queue-edges` force MQ calls through the same class.

Missing piece, for the shared core: `MqCalls.answer` should accept a reason code given as an MQRC constant name
(at least `MQRC-NO-MSG-AVAILABLE`, 2033, already in `MqConstants`), as `compCode` does for completion codes.

## Decisions taken in the translation (to be carried to the pull request when the unit resumes)

1. `WS-KEY > ZEROES` on a key that is not zoned digits: the codec's decode is used with `orThrow` (the task stops, as
   the data exception of a numeric comparison on z/OS would; not verified by execution) / alternative: treat invalid
   data as zero (reply "INVALID REQUEST PARAMETERS ... FUNCTION"). No scenario has such a key.
2. Amounts of WS-ACCT-RESPONSE (S9(10)V99 DISPLAY) rendered as zoned digits in code page 037 with the sign in the
   zone of the last digit (`FieldCodec`), e.g. `00000001234E`; the scenarios state these bodies as objects and do not
   compare them (decision PC9).
3. Package `org.carddemo.accounts.online`, class named as the program, as `cards/online/COCRDSLC`.

## Written that is not specific to this unit

Nothing new. Two private one-line helpers over shared-core classes: `unsigned` (as in `Codate01.unsigned`, over
`NumericEdit`) and `zoned` (over `FieldCodec`/`Store`).
