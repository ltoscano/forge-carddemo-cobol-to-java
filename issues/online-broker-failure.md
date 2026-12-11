# online: a task that committed ends as committed when the broker refuses its messages (GR3)

*Unit `online-broker-failure` · context `online` · module `destination/online` · stage 4, place 2 in its context*

## What to do

In `Region.run` (`destination/online/src/main/java/org/carddemo/online/Region.java`, the call `queues.put(List.copyOf(messages))` after `unitOfWork.end()`) the messages of a task are put on their queues only after its unit of work has committed (S13, G8). That call is outside any handler: if the broker refuses them, the exception reaches the HTTP client as a server error, and the terminal session keeps its previous next transaction and commarea although the task committed. Decision G8 already states that the messages are then lost (there is no XA manager and no outbox); what is owed (GR3, CR-R2) is that the task still **ends as committed**: catch the failure of `queues.put` in `Region.run`, log it with the transaction id and the queues concerned, and return the `Outcome` of the task as if the put had succeeded (its sends, its end, the next transaction and the commarea of its `RETURN`). Nothing else changes: no retry, no outbox, no change to what is put on a successful run, to the order of the sends, or to a task that does not commit (abend, ROLLBACK: nothing is put, as today).

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here (G8, GR3, CR-R2, S13 in `decision-log.md`). `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there, stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.online`, class `BrokerFailureIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database), shown failing once before the change: a `Region.Queues` whose `put` throws; a task of a program that puts a message and returns (CORPT00C submitting a report to queue `JOBS`, or a program written in the test for that purpose) ends with its sends and its `RETURN` as on a successful run, its database changes committed (read them back from the database), and the next task of the same terminal session starts from the next transaction and commarea that `RETURN` set. A second test: the same task with a `put` that succeeds puts exactly the messages it put before this change. Expected values come from the decisions cited and from the program's source (`legacy/app/cbl/CORPT00C.cbl`), never from what the new code answers; list in the pull request every assertion and where its expected value comes from.

**Where you may write.** Only `destination/online/` (`Region.java` and the new test). `TerminalGatewayIT` must stay green with no change. The acceptance command fails before the work: it requires `BrokerFailureIT` to have run green, and CORPT00C to stay translated and green.

## From what

- Legacy files covered: none named

## Depends on

- `online-gateway`: online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)
- `prog-CORPT00C`: CORPT00C: translate (online, 649 lines)

Do not start before these are merged.

## Tests

R=destination/online/target/failsafe-reports/TEST-org.carddemo.online.BrokerFailureIT.xml; tools/ci.sh CORPT00C && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/online/target/failsafe-reports/TEST-org.carddemo.online.BrokerFailureIT.xml; tools/ci.sh CORPT00C && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick online <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: owed since the review of #57 (decision-log.md, row GR3) and moved to a unit of the online module by the review of #35 (row CR-R2): a program unit may not write in destination/online/; with CORPT00C merged the path is reachable in a running region (queue JOBS, CORPT00C.cbl:517-518) (row NW12-2)

- Before writing, read `destination/online/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`online-broker-failure`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
