# online: the queues that start CODATE01, COACCT01 and COPAUA0C

*Unit `online-queue-edges` · context `online` · module `destination/online` · stage 4, place 3 in its context*

## What to do

In the legacy an MQ trigger started a CICS transaction when a message arrived (the transactions of `legacy/app/app-vsam-mq/csd/CRDDEMOM.csd` and of the authorization CSD). Build, in `destination/online`, the listeners on Artemis that do the same for the three programs, calling them through the region with the message as stimulus (P2), and putting what they put where they put it, within the unit of work the program asks (syncpoint), with the conversion and the wait it asks (S14: the IBM MQ image may be used only as a probe), and what happens to a message whose task fails. **The program contract does not carry message identity today** (`Task.MessageArrived(queue, body)`, `Reply.Message(queue, body)`): the reply of CODATE01 keeps the message id the program sets (S1, `CODATE01.cbl:379-380`) and the reply queue comes from the request. This unit starts only after the contract change of I14 is merged.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.online`, class `QueueEdgesIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the sources of the three programs (`MQOPEN`, `MQGET`, `MQPUT` and their options, the queues named) and S1, S14.

## From what

- Legacy files covered: `app/app-vsam-mq/csd/*`

## Depends on

- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)
- `prog-COACCT01`: COACCT01: translate (online, 620 lines)
- `prog-CODATE01`: CODATE01: translate (online, 524 lines)
- `prog-COPAUA0C`: COPAUA0C: translate (online, 1026 lines)

Do not start before these are merged.

## Tests

R=destination/online/target/failsafe-reports/TEST-org.carddemo.online.QueueEdgesIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/online/target/failsafe-reports/TEST-org.carddemo.online.QueueEdgesIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick online <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I7, I14.

- Before writing, read `destination/online/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`online-queue-edges`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/online/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change `destination/shared-core/` or another context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
