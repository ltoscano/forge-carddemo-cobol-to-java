# online-gateway (issue #57): region built and green; stopped before the pull request

Built in `destination/online` (Java 690 lines, OpenAPI 241, test 641): `api.yaml` first, then `Csd` (the 23
`DEFINE TRANSACTION` and 8 `DEFINE FILE` of the three CSDs, as `csd-transactions.tsv` and `csd-files.tsv`, each row
with its CSD line), `Region` (routing, XCTL in the task, one unit of work per task, messages after the commit),
`Terminals` (pseudo-conversation), `FileStates` (the `FileBarrier` of the region and `CEMT SET FIL`),
`RegionController` (the API), `RegionConfiguration`. Test dependencies added: the shared core's test jar and Flyway
12.11.0 (lock rewritten with `./conformance/check.sh --write-lock`).

On commit `c8f98cf`, clean: the acceptance command exits 0 (`TerminalGatewayIT` tests="44" failures="0" errors="0"
skipped="0"; conformance 21 rules, 0 failed; gate 0 problems); `tools/protected_paths.py --base origin/main`: 14 files
changed, 0 protected. Six mutations of the region, each alone, turn the test red: routing CC00 to COMEN01C (18
failures), USRSEC starting closed (1; uncaught at first, because the CLOSEFIL/OPENFIL test reopened the shared
file states before the initial-state test ran: the test was fixed, then the mutation rerun), no rollback on abend (2),
messages put after an abend (1), XCTL not carried out (4), commarea not kept between tasks (12). Two defects found by
the first run and fixed: a 500 on a key without fields (`Map.of().containsKey(null)`), and the test's own reading of
object values.

**Why it stopped** (comment on #57, label `needs-attention`): `Task` carries no `FileBarrier` and no `UnitOfWork`.
The region's barrier closes USRSEC, but COSGN00C builds its adapter with `new UserSecurityFile(task.database())`,
whose barrier never closes, so CLOSEFIL would not stop a sign-on (S5); and no program can issue SYNCPOINT or
SYNCPOINT ROLLBACK on the region's unit of work (S13; `COACTUPC.cbl:953`, `:4100` and nine other places). Both are a
change of a contract of the shared core, which this unit may not make.

## Assertions of TerminalGatewayIT and where their expected values come from

| Test | Asserts | Expected value from |
| --- | --- | --- |
| `the_region_routes_every_transaction...` | `GET /api/region/transactions` lists exactly the (transaction, program) pairs of the CSDs, in order | every `DEFINE TRANSACTION` of `CARDDEMO.CSD`, `CRDDEMO2.csd`, `CRDDEMOD.csd`, parsed by the test |
| `each_transaction_typed_on_a_clear_screen...` (23 dynamic) | the task of each transaction runs the program its CSD names first; a program not installed abends APCT | program: the CSD line named in the test's name; APCT: IBM documentation, **not the oracle** |
| `cdv1_names_a_program_that_is_not_in_the_legacy...` | no file `COCRDSEC.*` under `legacy/app`; CDV1 runs COCRDSEC, not installed, abend APCT, nothing sent | `CARDDEMO.CSD:388-390`, the legacy tree; S7; APCT: IBM documentation |
| `a_transaction_no_csd_defines_is_not_recognized` | ZZZZ is in no CSD; its key ends NOT_RECOGNIZED with no program | the CSDs; the answer: IBM documentation (DFHAC2001), **not the oracle** |
| `every_file_of_the_csds_starts_in_the_state...` (runs first) | `GET /api/operator/files`, the region's barrier, and a region started anew: each file open iff `STATUS(ENABLED)` | every `DEFINE FILE` of the CSDs |
| `closefil_closes_the_files_it_names...` | each CEMT line of CLOSEFIL closes its file; the 3 files it does not name stay open; `isOpenForOnline("USRSEC  ")` false; OPENFIL reopens all; an unknown file and another CEMT command are refused (400) | `CLOSEFIL.jcl:26-30`, `OPENFIL.jcl:26-30`, `COSGN00C.cbl:39`; the refusals: this unit's API |
| `each_scenario_of_cosgn00c_replayed...` (12 dynamic) | through the API: the sends of COSGN00C equal, in order and field by field, those of the program called directly with the scenario's task; same transfer; the scenario's map, mapset, fields, cursor, ERASE/ALARM/FREEKB, transfer kind, transid, program, `output_contains`; for an XCTL, the next program run is the one named, installed, and the task ends RETURN | `tests/scenarios/COSGN00C/scenarios.json`, and COSGN00C called directly |
| `the_terminal_keeps_the_transaction_of_return_transid...` | after first entry the next transaction is CC00; a key with CM00 typed still runs CC00; PF3 ends with no next transaction; then a key without a transaction is refused (400); a closed terminal is 404 | `COSGN00C.cbl:98-101` (RETURN TRANSID), scenario `pf3-exit`, `COSGN00C.cbl:162-172`; "whatever is typed": IBM documentation |
| `a_task_that_ends_normally_commits...` | a stand-in's row is committed; its two messages reach queue JOBS in order | decisions I5, S13; queue name from `CORPT00C.cbl:517-518` |
| `a_task_that_abends_is_rolled_back...` | abend code as thrown; the text sent before the abend is in the reply; the row is rolled back; no message | S13, PC8 |
| `an_xctl_carries_the_commarea...` | the XCTL target receives the commarea passed and EIBTRNID CC00; an XCTL to a program not installed abends AEI0 and rolls back the first program's row and messages | I5; AEI0: IBM documentation |

Not asserted: the two scenarios that force a response (`usrsec-read-other-error`, `receive-error-response-ignored`:
the API never carries forced responses, P2); a closed file seen by a program (gap 1); SYNCPOINT and ROLLBACK (gap 2);
START (no program of the legacy issues it); the exact text of the region's messages; `docker compose up` of the
product with the region (not run in this session).

## Decisions (options, choice, source)

- **G1** Routing source: the CSD exports / `CBADMCDJ.jcl` / both. **CSD exports**: CBADMCDJ's DFHCSDUP input defines an
  older set (`CBADMCDJ.jcl:147-157`: CCDM to COADM00C, CCT1-CCT4 to COTSTP1C-4C, programs not in the legacy) and none
  of CC00, CM00, CA00...; the CSD is what was installed.
- **G2** `app-vsam-mq/csd/CRDDEMOM.csd` (CDRA, CDRD): routed here / left to `online-queue-edges`. **Left**: that unit
  covers `app/app-vsam-mq/csd/*` (`issues/decisions.json:87`), and the issue names two optional CSDs.
- **G3** How the region knows the CSD at run time: tables in the module's resources checked by the test / mount
  `legacy/` into the online service (a change of `compose.yaml`, I15) / copies of the CSD files. **Tables**, each row
  with its CSD line; the test parses the CSDs and fails on any difference.
- **G4** What the region answers where the program has no say: APCT (transaction's program not installed), AEI0
  (XCTL to a program not installed: PGMIDERR, which no XCTL of CardDemo handles, `COSGN00C.cbl:231-239`), ASRA (a
  Java failure of a program, and a reply ending in LINK or START), AICA (more than 16 programs in one XCTL chain),
  DFHAC2001 (unknown transaction). Alternatives: one generic error. **The CICS codes**, from IBM documentation, not
  verified by execution; the message is on `end`, not a send.
- **G5** A file the CSD does not define: open / not open / exception. **Not open**: CICS answers FILENOTFOUND, which
  `FileCondition` lacks; NOT_OPEN is the refusal the programs handle.
- **G6** Initial state: `STATUS(ENABLED)` is open, `OPENTIME(FIRSTREF)` not told apart from open (online requests
  cannot see the difference).
- **G7** Terminal and file states: in memory / in a table. **Memory**: a restart is a cold start; a table needs a
  migration of the loader (another module).
- **G8** Messages and the database commit: after the commit in one transacted JMS session / XA / an outbox table.
  **After the commit**: no XA manager in the stack; an outbox needs a migration elsewhere. Limit: a broker failure
  right after the commit loses the messages (logged).
- **G9** A key on a terminal with a next transaction runs it whatever is typed; on a clear screen a transaction must
  be typed, else 400.
- **G10** XCTL gives the next program the same transaction id and stimulus (EIBTRNID, EIBAID and the map received
  stay those of the task) and the commarea passed; none passed is EIBCALEN = 0.
- **G11** The clock of tasks: the container's default zone.
- **G12** The stop: open the pull request with the gaps declared / stop before it. **Stop**: S5 would look done and
  not be ("the most dangerous of the 16"); the skill names a needed contract change as a stop.

Written that is not specific to this unit: nothing. What surprised: the CSD defines CDV1 to a program that does not
exist (known, S7), and the installation job of the CSD defines a different, older set of transactions than the CSD.
