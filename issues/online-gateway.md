# online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)

*Unit `online-gateway` · context `online` · module `destination/online` · stage 4, place 1 in its context*

## What to do

Build in `destination/online` what the CICS region did around the online programs, and none of their logic: (1) **routing**: transaction id to program from the `DEFINE TRANSACTION` of the CSDs (`legacy/app/csd/CARDDEMO.CSD` and those of the two optional modules; `CBADMCDJ.jcl` is the job that installs it); a transaction whose program does not exist (CDV1, S7) answers as CICS does for a program not found; programs found through `Programs` of the shared core; (2) **pseudo-conversation**: per terminal session, the commarea and the next transaction id of `RETURN TRANSID` kept between two interactions; `XCTL`, `RETURN` and `START` of the `Reply` carried out by the region; `LINK` is not: a program that links resumes after it, so the call happens inside its task (P2, `COPAUS1C.cbl:248`); (3) **one unit of work per task**, rolled back on abend or ROLLBACK (S13); the messages of the `Reply` put on their queues (Artemis) only when the task commits, transient-data queue `JOBS` included (CORPT00C, `CORPT00C.cbl:517`); (4) **file states**: the region implements `FileBarrier` of the shared core (S5): each `DEFINE FILE` open or closed as the CSD says, closed and opened by an operator command (the CEMT that `CLOSEFIL.jcl` and `OPENFIL.jcl` send); the file adapters of the contexts ask it (S5); (5) an **HTTP/JSON API under `/api/`** that the nginx of `ui` already proxies (`destination/ui/nginx.conf`), written first as `destination/online/api.yaml` (OpenAPI): open a terminal session, send a key with the fields of the map, receive every send of the task in order (map, mapset, fields with LOW-VALUES kept as such, cursor, options; text), and the operator command for file states. P2 is the contract of the programs, not of the wire: the API never carries the `DataSource`, forced responses or working storage.

This module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent `destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there (a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the orchestration makes it (I15).

**The test that closes this unit does not exist yet: you write it**, in package `org.carddemo.online`, class `TerminalGatewayIT`, as an integration test (suffix `IT`, run by `tools/ci.sh` against the real database). Its expected values come only from the oracle named below, never from your implementation; list in the pull request every assertion and where its expected value comes from (file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request checks that list: this test is not independent of you (I16).

**Oracle**: the CSD files (every `DEFINE TRANSACTION` routes to the program the CSD names, except CDV1 whose program COCRDSEC is not in the legacy, S7; every `DEFINE FILE` starts in the state the CSD gives it), and the scenarios of COSGN00C (`tests/scenarios/COSGN00C/scenarios.json`): replayed through the HTTP API, each gives the same sends and transfer as the program called directly, and a successful sign-on reaches the menu program it XCTLs to.

## From what

- Legacy files covered: `app/csd/CARDDEMO.CSD`, `app/app-authorization-ims-db2-mq/csd/*`, `app/app-transaction-type-db2/csd/*`, `app/jcl/CBADMCDJ.jcl`

## Depends on

- `data-users`: users: data access and the interfaces offered to other contexts
- `prog-COADM01C`: COADM01C: translate (online, 288 lines)
- `prog-COMEN01C`: COMEN01C: translate (online, 308 lines)
- `prog-COSGN00C`: COSGN00C: translate (online, 260 lines)

Do not start before these are merged.

## Tests

R=destination/online/target/failsafe-reports/TEST-org.carddemo.online.TerminalGatewayIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R

## Done when

```bash
R=destination/online/target/failsafe-reports/TEST-org.carddemo.online.TerminalGatewayIT.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick online <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: decision-log.md, row I5.

- Before writing, read `destination/online/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`online-gateway`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
