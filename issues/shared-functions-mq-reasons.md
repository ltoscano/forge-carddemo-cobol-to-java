# shared core: what the stops of #13 and #25 owed (FUNCTION TEST-NUMVAL, INTEGER-OF-DATE and DATE-OF-INTEGER; an MQ reason code forced by name)

*Unit `shared-functions-mq-reasons` · context `shared-core` · module `destination/shared-core` · stage 0, place 5 in its context*

## What to do

The agents of #13 (`prog-COTRTUPC`) and #25 (`prog-COACCT01`) stopped because the shared core lacked something two programs need (decisions TPR1, TPR2 and ACR1 in `decision-log.md`; reviews `issues/reviews/prog-COTRTUPC.md`, `issues/reviews/prog-COACCT01.md`). The step that opened wave 10 made the two gaps one small unit (NW10-1). Provide them in the shared core, and nothing else: no program is translated or changed here.

**(1) Intrinsic functions, in `org.carddemo.sharedcore.codec.Functions`** (`destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java`), beside `numval` and `numvalC`, each a public static method documented in one paragraph with the source lines it mirrors:
- `testNumval(String)`: `FUNCTION TEST-NUMVAL`, 0 when the argument is a valid NUMVAL argument, otherwise the position of the first character in error (the length plus one when the argument ends too early). Users: `legacy/app/app-transaction-type-db2/cbl/COTRTUPC.cbl:934-949` (on `WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)`, the trimmed 2-character type code, `:671`, `:827-828`) and, through `legacy/app/cpy/CSUTLDPY.cpy:126, 170`, `legacy/app/cbl/COACTUPC.cbl` (`EDIT-MONTH`, `EDIT-DAY`, performed at `:1480, 1492, 1505, 1536`, copied at `:4232`). Shapes to cover at least: `01`, `9 `, ` 9`, `00`, `+1`, `-1`, `1-`, `1+`, `A1`, `1A`, `A!`, `. `, `1.`, `.5`, `1 2`, two spaces, LOW-VALUES.
- `integerOfDate(int yyyymmdd)`: `FUNCTION INTEGER-OF-DATE`, the day number counted from 31 December 1600 (1 January 1601 is 1). Users: `legacy/app/cbl/CORPT00C.cbl:229-230` and, through `CSUTLDPY.cpy:346-348` (`EDIT-DATE-OF-BIRTH`, performed at `COACTUPC.cbl:1540`), COACTUPC. An argument that is not a valid date in 16010101-99991231: say what the reference runtime does, and what z/OS does (Enterprise COBOL Language Reference, INTEGER-OF-DATE), and choose z/OS where they differ, as the README of the reference vectors already does for LENGTH.
- `dateOfInteger(int)`: `FUNCTION DATE-OF-INTEGER`, its inverse, used by CORPT00C in the same expression (`CORPT00C.cbl:229-230`). It is here although it has one user so that the day count has one definition (NW10-1).

**Expected values come from executing COBOL**, not from the Java: add the three functions to the reference run `destination/shared-core/src/test/resources/functions/` (`FUNCS.cbl`, `inputs.txt`, `output.txt`, `README.md`, regenerated with the command of its README in the reference image) and have `FunctionsReferenceTest` compare every new line. For INTEGER-OF-DATE and DATE-OF-INTEGER cover 16010101, 16011231, 19000228, 19000301, 20000229, 20000301, 20231231, 20240101, 99991231 and the month ends CORPT00C reaches (the day before the first of a month, December to January included). Where GnuCOBOL and z/OS may differ (TEST-NUMVAL on trailing or embedded spaces, an invalid date), cite the Language Reference and say which the code follows; z/OS is not executed: say so.

**(2) An MQ reason code forced by name, in `org.carddemo.sharedcore.mq.MqCalls`** (`destination/shared-core/src/main/java/org/carddemo/sharedcore/mq/MqCalls.java:185-208`). `answer` reads a forced reason code with `Integer.parseInt` only (`:193`), while `compCode` beside it reads `MQCC-*` names. Read the reason code either as a number or as the name of an `MQRC-*` constant held in `MqConstants` (`MQRC-NONE`, `MQRC-HOBJ-ERROR`, `MQRC-NO-MSG-AVAILABLE`, `MQRC-TRUNCATED-MSG-FAILED`), in the same way and spellings as `compCode`; an unknown name fails with a message naming the reason field and the value, not a `NumberFormatException`. The scenarios of COACCT01 force `"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"` (`tests/scenarios/COACCT01/scenarios.json`), the name the source tests (`legacy/app/app-vsam-mq/cbl/COACCT01.cbl:377`); those of CODATE01 and COPAUA0C give the number 2033 and must keep working. Add to `MqCallsTest` a test that forces `MQRC-NO-MSG-AVAILABLE` on MQGET and expects 2033, one with an unknown `MQRC-` name, and one with the number.

**Tests.** Each new test shown failing once without the change (say how in the pull request). Expected values from the COBOL run or from the IBM references cited, never from what the new code answers. Do not change any test or scenario of a context.

**Where you may write.** Only the shared core: `Functions.java`, `MqCalls.java` (and `MqConstants.java` if a name lookup belongs there), their tests, and the reference run of `functions/`. CODATE01 (MQ), COCRDUPC and COSGN00C (users of `Functions`) are translated and green on `main` and must stay green with no change. Four units wait for this one: prog-COTRTUPC (#13) and prog-COACCT01 (#25), stopped and resuming on their branches, prog-COACTUPC and prog-CORPT00C. Names and behaviour are a contract for them. Not in scope: `TEST-NUMVAL-C` and `LOWER-CASE` (one user, COACTUPC), `MOD` (one user, CBTRN03C). The acceptance command fails before the work: it requires the three methods and the named MQ test.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CODATE01 COCRDUPC COSGN00C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.codec\.FunctionsReferenceTest' .ci-test.log && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.mq\.MqCallsTest' .ci-test.log && grep -qE 'public static [a-z]+ testNumval\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java && grep -qE 'public static [a-z]+ integerOfDate\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java && grep -qE 'public static [a-z]+ dateOfInteger\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java && grep -q 'MQRC-NO-MSG-AVAILABLE' destination/shared-core/src/test/java/org/carddemo/sharedcore/mq/MqCallsTest.java

## Done when

```bash
tools/ci.sh CODATE01 COCRDUPC COSGN00C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.codec\.FunctionsReferenceTest' .ci-test.log && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.mq\.MqCallsTest' .ci-test.log && grep -qE 'public static [a-z]+ testNumval\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java && grep -qE 'public static [a-z]+ integerOfDate\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java && grep -qE 'public static [a-z]+ dateOfInteger\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/codec/Functions.java && grep -q 'MQRC-NO-MSG-AVAILABLE' destination/shared-core/src/test/java/org/carddemo/sharedcore/mq/MqCallsTest.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agents of #13 and #25 stopped on a missing shared part: TEST-NUMVAL (COTRTUPC, COACTUPC through CSUTLDPY) and INTEGER-OF-DATE (CORPT00C, COACTUPC) are not in Functions, and MqCalls does not read an MQRC-* name as COACCT01's scenarios force it (decision-log.md, rows TPR1, TPR2, ACR1, NW10-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-functions-mq-reasons`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
