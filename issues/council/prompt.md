# Council: the units of work no rule produced, and what is left out

You are advising on a legacy migration of AWS CardDemo (COBOL, CICS, VSAM, JCL, IMS, DB2, MQ; sources under
`legacy/`, read-only) to Java 21 / Spring Boot / Spring Batch / PostgreSQL / Artemis / Angular in containers
(`destination/`). You are read-only. Your mandate is to **contest** the proposal below on the sources: say where it
is wrong, incomplete, impossible for an agent to carry out, or where it gives up parity with the legacy without
saying so. Cite `path:line` for every claim. Agreeing is allowed only where you checked.

## Context you can read

- `decision-log.md`: every decision taken so far (S1-S16 stack, C1-C10 contexts, F1-F18 foundation, D1-D19 data,
  R1-R15 references, P1-P14 and PC1-PC10 tests, M1-M43 method). In particular S4 (job chains: Spring Batch flows plus
  triggers inside the batch application, launch by command, duplicate guard), S5 (CEMT close/open: a barrier per
  file), S13, S14, S15 (FTP performed against a configured endpoint, PDF text parity), P1/P2 (program contracts),
  M40/M41 (an issue is closed by `tools/ci.sh [<PROGRAM>]`; protected paths), F17 (migrations only in `loader`).
- `issues/plan.json`: the 51 units made by rule: one `data-<context>` per context that owns data, one `prog-<PROGRAM>`
  per program (44). A unit's module is `destination/<context>/`; one agent per module at a time.
- `issues/manifest.json`: every file of `legacy/` and what covers it; 190 files are open (`covered_by: null`).
- `bounded-contexts/contexts.json`, `data/stores.json`, `data/tables.json`, `data/screens.json`, `data/screens/*.txt`
  (drawings of the 21 maps), `references/cases/`, `tests/cannot-set-up.json`.
- `destination/compose.yaml`, `destination/online`, `destination/batch`, `destination/loader`, `destination/ui`
  (application modules, nearly empty today), `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`
  (contracts).

## The proposal

Rules of an added unit: it names a module (one of `loader`, `online`, `ui`, `batch`, or a new folder
`destination/end-to-end/`), so that units of the same module are worked one at a time; it may write only under that
module; it may not change tests, recordings, scenarios, `tools/`, `destination/parity-tests/`,
`destination/conformance/`, `destination/shared-core/`. Its acceptance is `tools/ci.sh` plus a named integration test
of its module that must exist and be green (the command reads the failsafe report:
`R=destination/<m>/target/failsafe-reports/TEST-org.carddemo.<m>.<Test>.xml; tools/ci.sh && grep -q 'tests="[1-9]' $R && grep -q 'failures="0"' $R && grep -q 'errors="0"' $R && grep -q 'skipped="0"' $R`;
proven to pass on an existing green report and to fail when the report is missing or shows a failure). The test is
written by the agent of the unit; its expected values come from the legacy or from earlier steps (named below).

| Unit | Module | After | Covers (legacy) | Done when (test and its oracle) |
|---|---|---|---|---|
| `loader-ims-database` | loader | - (and `data-authorizations` after it) | `app/app-authorization-ims-db2-mq/ims/*` (4 DBD, 4 PSB), `.../data/EBCDIC/*.dat` | `ImsRoundTripIT`: segment tables as S2 (one per segment type of `DBPAUTP0.dbd`, parent key + sequence field, the secondary index of `DBPAUTX0.dbd`), the IMS unload sample loaded and unloaded byte for byte; oracle: the legacy file |
| `loader-db2-sample-rows` | loader | - | both `ddl/*`, `app-transaction-type-db2/ctl/DB2*.ctl`, `jcl/CREADB21.jcl` | `LegacySqlRowsIT`: V3 matches the DDL column by column; the rows INSERTed by `DB2LTTYP.ctl`, `DB2LTCAT.ctl` are loaded by `loader load`; oracle: the control cards |
| `online-gateway` | online | `data-users`, `prog-COSGN00C` | `app/csd/CARDDEMO.CSD`, the CSDs of the two DB2/IMS modules, `jcl/CBADMCDJ.jcl` | `TerminalGatewayIT`: the CICS region of the destination: transaction id -> program from the CSD, the pseudo-conversation per terminal (commarea and next transaction id kept between interactions), XCTL/LINK/RETURN between `OnlineProgram`s, one unit of work per task (S13), CEMT-like open/close of each CSD file held by the region and answered as NOTOPEN when closed (S5), an HTTP/JSON API under `/api/` (the nginx of `ui` proxies it). Oracle: the CSD (every transaction routes to the program it names) and COSGN00C's scenarios replayed through HTTP |
| `ui-terminal` | ui | `online-gateway` | - (BMS already in `data/screens.json`) | a check in a container renders the first screen of each of the 21 maps and compares it, 24x80 characters, with `data/screens/<MAP>.txt`; keys ENTER, CLEAR, PF1-PF24, PA1-PA3; protected and numeric fields as the attributes say. Oracle: the drawings of the data step |
| `online-queue-edges` | online | `online-gateway`, `prog-CODATE01`, `prog-COACCT01`, `prog-COPAUA0C` | `app/app-vsam-mq/csd/*` | `QueueEdgesIT` (Artemis): a message on the queue each program gets from starts it (as the MQ trigger did) and its reply goes where the program puts it, message id kept (S1: `CODATE01.cbl:379-380`) |
| `batch-job-runner` | batch | `prog-CBTRN02C`, `prog-CBTRN03C` | the 14 jobs of `app/jcl` that run a program or copy/sort data (READACCT, READCARD, READCUST, READXREF, POSTTRAN, INTCALC, TRANREPT, CREASTMT, CBEXPORT, CBIMPORT, WAITSTEP, COMBTRAN, PRTCATBL, TRANBKP), `app/proc/*`, both `REPROCT.ctl` | `JobRunnerIT`: a job = steps in order, program or utility (IDCAMS REPRO, IEBGENER, IEFBR14, SORT with the job's own control statements, collation S3), DD -> dataset, PARM, in-stream SYSIN, COND, GDG generations; POSTTRAN through the runner gives the files of `references/cases/CBTRN02C/posttran-step15`, TRANREPT gives those of `references/cases/CBTRN03C/tranrept-chain` |
| `batch-dataset-jobs` | batch | `batch-job-runner`, `online-gateway` | the 15 jobs that define and refresh datasets (ACCTFILE, CARDFILE, CUSTFILE, XREFFILE, TRANFILE, DISCGRP, TCATBALF, TRANCATG, TRANTYPE, DUSRSECJ, DALYREJS, DEFGDGB, DEFGDGD, REPTFILE, TRANIDX) | `DatasetJobsIT`: a refresh leaves the table equal to its sample (loader round trip), BLDINDEX resets the insertion sequence (S11), the CEMT close/open of the job goes through the region |
| `batch-jobs-ims-db2` | batch | `batch-dataset-jobs`, both loader units, the IMS and DB2 programs | `app-authorization-ims-db2-mq/jcl/*`, `MNTTRDB2.jcl`, `TRANEXTR.jcl` | `ImsDb2JobsIT`: unload then load of the IMS database gives it back; MNTTRDB2 runs COBTUPDT on its INPFILE; TRANEXTR extracts the two tables as the job writes them |
| `batch-schedule` | batch | `batch-jobs-ims-db2`, `online-gateway` | `app/scheduler/*`, `jcl/CLOSEFIL.jcl`, `jcl/OPENFIL.jcl`, `scripts/run_*.sh` | `ScheduleIT`: the three Control-M folders and the CA7 triggers as flows with their conditions and logical run date; a failed job stops its successors; the same run date twice is refused (S4); CLOSEFIL/OPENFIL close and open the files they name in the region (S5) |
| `batch-external-edges` | batch | `batch-job-runner` | `jcl/FTPJCL.JCL`, `jcl/TXT2PDF1.JCL` | `ExternalEdgesIT`: FTP PUT to an FTP server container, the step fails when the server refuses (S15); PDF whose text equals the statement text |
| `end-to-end` | end-to-end (new folder, a script) | every other unit | - | `destination/end-to-end/run.sh` exits 0 from a clean checkout: `docker compose up`, the daily, weekly and monthly chains on the samples by command, outputs compared with the recordings where a recording exists, a sign-on and one menu path through `/api/`. Taken by an agent that took no translation |

Exclusions (each a glob with its reason):

1. `.gitignore`, `*/.gitkeep`, `scripts/markers/*` (45 files of 0 bytes): repository housekeeping, no content.
2. `README.md`, `CODE_OF_CONDUCT.md`, `CONTRIBUTING.md`, `app/*/README.md`, `LICENSE`, `NOTICE`, `diagrams/*`:
   documentation of the sample, no behaviour (licence and notice stay with `legacy/` in the repository).
3. Build and install of the platform: `samples/jcl/{BATCMP,BMSCMP,CICCMP,CICDBCMP,IMSMQCMP}.jcl`, `samples/proc/*`,
   `scripts/{compile_batch.jcl.template,local_compile.sh,remote_compile.sh,upld_module.sh,git-addSrcVersionInfo.sh,pad.awk,remote_refresh.sh,remote_submit.sh}`.
4. `samples/jcl/RACFCMDS.jcl`: security definitions of the mainframe (RACF groups for CICS transactions); the
   application's own access rule (admin or user, COSGN00C) is migrated with its program.
5. `app/data/ASCII/*`, `app/data/EBCDIC/AWS.M2.CARDDEMO.ACCDATA.PS`: other copies of the data (S8, D11).
6. `samples/m2/*/*.zip`: packaging of the same application for two other runtimes (Micro Focus, UniKix): copies of
   sources and data plus product configuration.
7. `app/catlg/LISTCAT.txt`, `samples/jcl/LISTCAT.jcl`: a catalog listing and the job that prints it.
8. `samples/jcl/REPRTEST.jcl`, `samples/jcl/SORTTEST.jcl`: test jobs of the sample's authors, repeating steps of
   TRANBKP and TRANREPT.
9. `app/jcl/{INTRDRJ1.JCL,INTRDRJ2.JCL,ESDSRRDS.jcl,DEFCUST.jcl}`: demonstration jobs whose datasets
   (`CARDEMO.FTP.TEST`, `USRSEC.VSAM.ESDS`, `AWS.CUSTDATA.CLUSTER`) no program reads (not in `data/stores.json`).
10. `app/asm/*.asm`, `app/maclib/*.mac`: no unit of their own: MVSWAIT is `Platform.waitCentiseconds` of the batch
    contract (P1), used by COBSWAIT; COBDATFT is called only by CBACT01C, whose recordings were made with the stub of
    R3, so its translation reproduces it.
11. `*/dcl/*.dcl`: DCLGEN host-variable declarations included by EXEC SQL INCLUDE in COTRTLIC, COTRTUPC, COBTUPDT
    (DCLTRTYP, DCLTRCAT) and COPAUS2C (AUTHFRDS); translated with those programs (the cards name them without a path,
    so the rule cannot see it).

The pilot already opened (M43): `data-cards`, `prog-CBACT02C`, `data-users`, `prog-COSGN00C`.

## What to answer

For each unit and each exclusion: AGREE or DISAGREE, with the evidence. Then: (a) anything of `legacy/` that is
behaviour and is excluded, or covered by a unit that cannot deliver it; (b) dependencies missing or wrong, and any
place where two agents would write the same file; (c) an acceptance test whose oracle is not independent of the agent
or that a wrong implementation could pass; (d) for the user interface and the gateway, whether the split and the API
boundary are right, given P2 (`Task`/`Reply`) and the drawings. Be brief: a table and short notes.
