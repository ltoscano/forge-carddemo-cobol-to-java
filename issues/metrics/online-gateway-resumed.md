# online-gateway (issue #57), resumed after M62: the region gives each task its file states and unit of work

The first run stopped before the pull request (`online-gateway.md`, comment on #57): `Task` had no `FileBarrier`
and no `UnitOfWork`. Pull request #84 (M62, M63) added both to `Task`, `FileBarrier.ALWAYS_OPEN` and
`TaskUnitOfWork` to the shared core. This run merged `main` into the branch (no conflict) and did only what was
left.

## What changed (commit after the merge, 3 files, +153 -23)

- `Region`: takes the region's `FileBarrier` (the `FileStates` bean) and builds one `TaskUnitOfWork` per task over
  a `DataSourceTransactionManager` of its database (the `TransactionTemplate` of the first run is gone). Every
  program of the task (the first one and each XCTL target) receives the same barrier and unit of work in its `Task`.
  The task ends with `end()` when the last program returned, `abandon()` on an abend (APCT, AEI0, ASRA, AICA, the
  program's own) or on anything thrown; the messages of the replies are put after `end()` only, as before.
- `RegionConfiguration`: passes `FileStates` to `Region`.
- `TerminalGatewayIT`: the direct call of COSGN00C in the scenario replay gives `FileBarrier.ALWAYS_OPEN` and a
  `TaskUnitOfWork` (abandoned: COSGN00C only reads); `regionWith` gives the region's `FileStates`; three tests added
  (below).

## Proof

On the commit, clean working copy: the acceptance command of #57 exits 0, `TerminalGatewayIT` tests="47"
failures="0" errors="0" skipped="0"; `ci: OK` (gate: 7 translated programs, 94 tests passed, 0 problems);
`tools/protected_paths.py --base origin/main`: 16 files changed, 0 protected.

Two mutations of `Region`, each alone, run with `TerminalGatewayIT` on the online module:

| Mutation | Red |
| --- | --- |
| programs get `FileBarrier.ALWAYS_OPEN` instead of the region's file states | 1: the sign-on after CLOSEFIL |
| programs get a unit of work whose `commit` and `rollback` do nothing | 2: both SYNCPOINT tests |

## Assertions added, and where their expected values come from

| Test | Asserts | Expected value from |
| --- | --- | --- |
| `a_sign_on_while_closefil_has_closed_usrsec_is_refused_as_cosgn00c_refuses_a_read_that_fails` | with USRSEC closed by the CEMT line of CLOSEFIL that names it, the data and key of scenario `ordinary-user-login` give one program, transfer RETURN CC00, the map, ERRMSG and cursor of scenario `usrsec-read-other-error`; after the CEMT line of OPENFIL, the same key XCTLs to the program of `ordinary-user-login` | `CLOSEFIL.jcl`, `OPENFIL.jcl` (read by the test); `tests/scenarios/COSGN00C/scenarios.json` (`ordinary-user-login`, `usrsec-read-other-error`); NOTOPEN reaches WHEN OTHER: `COSGN00C.cbl:220,250-256` |
| `a_syncpoint_rollback_undoes_what_the_task_wrote_and_the_task_goes_on` | a stand-in writes, issues `unitOfWork().rollback()`, writes again, ends normally: the first row is gone, the second committed | S13; `COACTUPC.cbl:4100` (SYNCPOINT ROLLBACK, the task goes on); IBM documentation for the semantics, **not verified by execution** |
| `a_syncpoint_makes_the_work_so_far_durable_and_an_abend_after_it_backs_out_only_what_follows` | a stand-in writes, issues `unitOfWork().commit()`, writes again, abends: the first row stays, the second is gone | S13; `COACTUPC.cbl:953` (SYNCPOINT); IBM documentation, **not verified by execution** |

## Decisions of this run

- **G13** Where the unit of work of a task lives: one `TaskUnitOfWork` per task, shared by every program of its
  XCTL chain / one per program. **Per task**: XCTL stays in the task and its unit of work (CICS), and the first run
  already rolled the whole chain back on an AEI0 (`an_xctl_carries_the_commarea...`).
- **G14** Messages and SYNCPOINT: messages of the replies put only at the end of a task that ends normally (kept) /
  put at each SYNCPOINT. **Kept**: a `Reply` carries its messages without saying which SYNCPOINT they precede, so the
  region cannot tell; the programs with MQPUT under syncpoint (`COACCT01.cbl:475-479`, `CODATE01.cbl:379-383`) are
  MQ-triggered (G2, not routed here), and `COPAUA0C.cbl:753-758` puts with NO-SYNCPOINT. Declared as a limit: a
  message put before a SYNCPOINT by a task that then abends is lost here, kept by CICS.

Written that is not specific to this unit: nothing (the region uses `TaskUnitOfWork` and `FileBarrier` of the
shared core, as the review of the stop asked).

Not run: `docker compose up` of the product with the region (not asked by the acceptance command).
