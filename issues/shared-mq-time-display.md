# shared core: the MQ side of a queue-started program, ASKTIME/FORMATTIME, and DISPLAY in an online task

*Unit `shared-mq-time-display` · context `shared-core` · module `destination/shared-core` · stage 0, place 10 in its context*

## What to do

The pathfinder CODATE01 (#10, pull request #107) wrote, in a package of its own beside the program, the MQ side of a program started by a message: `destination/no-shared-data/src/main/java/org/carddemo/noshareddata/mq/` (`MqConstants`, `Mqmd`, `Mqod`, `Mqgmo`, `Mqpmo`, `Mqtm` with EXEC CICS RETRIEVE of the trigger, `MqCalls` with MQOPEN, MQGET, MQPUT, MQCLOSE; 389 lines). It also wrote, inside `Codate01.java`, two things that are not specific to it: EXEC CICS ASKTIME / FORMATTIME (`Codate01.Run.processRequestReply4000`, decision CD6) and DISPLAY in an online task (`Codate01.display`, decision CD5). Move all three into the shared core, make `Codate01` use them, delete the local package and the local `display`. Nothing else.

**(1) The MQ side**, in a new package `org.carddemo.sharedcore.mq`. Keep the behaviour of the pathfinder and its decisions (CD3: one task, one message; CD4: an unforced MQOPEN / MQCLOSE answers OK; M64: `Task.MessageArrived`, `Reply.Message` with its descriptor; CD1: a failed put is not a message put). Make it fit the two other programs that copy the six copybooks `CMQV`, `CMQTML`, `CMQODV`, `CMQMDV`, `CMQGMOV`, `CMQPMOV` and RETRIEVE their trigger (`issues/common.json`): `legacy/app/app-vsam-mq/cbl/COACCT01.cbl` (MQOPEN :233, :267, :302; MQGET :352; MQPUT :479, :516; MQCLOSE :557, :579, :602; RETRIEVE :191) and `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl` (RETRIEVE :233, MQOPEN :262, MQGET :400, **MQPUT1** :758, MQCLOSE :956). Add MQPUT1 (open, put one message, close, in one call). Hold every field of the structures that one of the three programs reads or sets, not only CODATE01's; the values of CMQV come from the IBM MQ constants reference (the copybooks are not under `legacy/`): cite the page for each value used. The reason parameter is named by the caller (`MQ-REASON-CODE` in CODATE01 and COACCT01, `WS-REASON` in COPAUA0C), as `MqCalls` already allows. **The scenarios force MQ calls in two spellings, and they are frozen**: CODATE01 and COACCT01 give `command: MQOPEN` (MQGET, MQPUT, MQCLOSE) on the queue name; COPAUA0C gives `command: CALL` on the program name (`MQOPEN`, `MQGET`, `MQPUT1`, `MQCLOSE`), 102 items in `tests/scenarios/COPAUA0C/scenarios.json`. A forced answer must be found under either spelling; say in the pull request which one wins if both are given.

**(2) ASKTIME and FORMATTIME**, beside `WsDateTime` in `org.carddemo.sharedcore.online` (or where it fits better: say why). ASKTIME ABSTIME from the task clock (`Task.clock`), FORMATTIME with every option the four programs that use them pass (`issues/common.json`: COBIL00C, CODATE01, COPAUA0C, COPAUS2C): `MMDDYYYY` with `DATESEP('-')` and `TIME` with `TIMESEP` (`CODATE01.cbl:343-353`), `YYYYMMDD` with `DATESEP('-')`, `TIME` with `TIMESEP(':')` (`COBIL00C.cbl:251-260`), `YYMMDD` and `TIME` without separators (`COPAUA0C.cbl:857-864, 986-993`, NOHANDLE), `MMDDYY` with `DATESEP` and no value (`COPAUS2C.cbl:91-98`; read the rest of that command in the source). Read the CICS Application Programming Reference for FORMATTIME (default separators, field lengths) and cite the passage in the pull request; those tests are labelled `not verified by execution`.

**(3) DISPLAY in an online task**: one method that DISPLAYs a list of items the way COBOL does (alphanumeric as is; a numeric item as COBOL shows it, a signed binary such as `WS-RESP-CD` included) and writes the line where CD5 chose (standard output, playing the region's CEEOUT). Eleven online programs DISPLAY: CODATE01, COACCT01 (:320, :534), COBIL00C, CORPT00C, COTRN00C, COTRN01C (:290), COTRN02C, COUSR00C, COUSR02C, COUSR03C (:294), COPAUS1C (:523); most display `'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD`. **Expected values of the numeric forms come from executing COBOL**, not from the Java: a small COBOL program under `destination/shared-core/src/test/resources/display/`, run in the reference image with the options of `destination/tools/cobol-reference/vectors.sh`, its output kept beside it and read by the tests, the command in the pull request (as NW1-3). z/OS is not executed: say so.

Other agents will build on this without seeing you: keep names close to the legacy vocabulary, document each public type in one paragraph with the source lines it mirrors, and add unit tests in the shared core whose expected values come from the legacy sources or the references cited, each shown failing once. Do not change behaviour: CODATE01 is translated and green on `main` (10 of 10 runnable scenarios) and must stay green with no change to any test or scenario. When you are done the local copies are gone: `grep` must find each of these pieces in one place only.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CODATE01 && test -z "$(ls destination/no-shared-data/src/main/java/org/carddemo/noshareddata/mq 2>/dev/null)" && ! grep -q 'static void display(' destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Codate01.java && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.mq\.' .ci-test.log

## Done when

```bash
tools/ci.sh CODATE01 && test -z "$(ls destination/no-shared-data/src/main/java/org/carddemo/noshareddata/mq 2>/dev/null)" && ! grep -q 'static void display(' destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Codate01.java && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.mq\.' .ci-test.log
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the pathfinder CODATE01 (#10, pull request #107) wrote locally the MQ side that COACCT01 and COPAUA0C copy, ASKTIME/FORMATTIME that three more online programs use, and DISPLAY in an online task that ten more online programs use (decision-log.md, rows CD5, CD6, CDR1; NW5-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-mq-time-display`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/no-shared-data/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any module but those named in rule 2. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
