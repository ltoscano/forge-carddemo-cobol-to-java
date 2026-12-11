# Suggested destination stack

*Status: approved by the user on 2026-11-28 (`decision-log.md`, S0); its open questions are decided in the same log (S1 to S16), which prevails where it differs from the text below; revised after one adversarial review round (section 11). Date: 2026-11-28. Legacy analysed: AWS CardDemo,
`aws-samples/aws-mainframe-modernization-carddemo`, commit `59cc6c2fd7ebd7ef7925cad552a01a4b8b6e4d5e` (per `README.md`;
`legacy/` is a `git archive` export without `.git`, so the commit was not re-verified here).*

## 1. Summary

CardDemo is a CICS/COBOL credit-card application: 44 COBOL programs (25 online under CICS, 17 batch of which 16 are run
by a job and 1 by nothing, 2 called subprograms), 61 JCL members, 21 BMS screens, VSAM files with three alternate indexes, and three optional
modules that add DB2 (32 `EXEC SQL`), IMS (a HIDAM database, 35 DL/I calls) and IBM MQ (22 calls).

Proposed destination: **Java 25 LTS, Spring Boot with Spring Batch, Maven; PostgreSQL for every data store (VSAM, DB2
and IMS); Apache Artemis (formerly ActiveMQ Artemis) for the MQ programs; an Angular front end faithful to the 21 maps; all of it run with
Docker Compose**, with builds, tests and the legacy reference runner in containers too.

Choices that most need a human decision (section 9): how the IMS hierarchy becomes tables and whether position-based
DL/I browsing is preserved; which collating order (EBCDIC or ASCII) parity is judged on; how job chains and
calendars from CA-7/Control-M and the shell scripts are run; whether PostgreSQL's atomic transactions may replace
CICS files defined `RECOVERY(NONE)` (a behaviour change); what to do with the steps that have no application
counterpart (CEMT open/close via SDSF, FTP, TXT2PDF).

Main tooling gap: **there is no way today to execute the online (CICS), IMS, MQ and DB2 programs, nor the batch programs
that call assembler routines, Language Environment services or z/OS control blocks**, to record a reference. Only
file-only batch programs can be run (GnuCOBOL, shown here for one program), and the collateral comparator was found to
accept corrupted output (section 6), so no parity result can be trusted yet.

The adversarial review (section 11) judged the first version NOT SOUND; its 28 findings were verified and the document
corrected.

## 2. Choices and who made them

Preselection shown to the user (one question, two choices), with the reason from the census:

| Point | Preselection | Reason from the census | Status |
| --- | --- | --- | --- |
| Java side | Java 25 LTS + Spring Boot + Spring Batch + Maven | 11 batch programs run by JCL (as shown in the question; 16 job-run programs after the checks in 3.2), 25 CICS online programs | preselected, confirmed by the user |
| Data | PostgreSQL for all stores | 31 `INDEXED` + 21 `SEQUENTIAL` file selects (KSDS with 3 AIX, ESDS/RRDS), DB2 (32 `EXEC SQL`, 6 DDL files), IMS HIDAM (4 DBD, 26 `EXEC DLI` + 9 `CBLTDLI`) | preselected, confirmed by the user |
| Messaging | Apache Artemis (the question said "Artemis") | 22 MQ calls in 3 programs (COPAUA0C, CODATE01, COACCT01) | preselected, confirmed by the user |
| User interface | Angular web front end faithful to the 21 BMS maps (fields, order, lengths, function keys) | 21 BMS map files, 1166 `DFHMDF` fields | preselected, confirmed by the user |
| Where it runs | Docker Compose | no other target requested | preselected, confirmed by the user |
| Scope | everything in the tree, the 3 optional modules included; IMS flagged as highest risk | goal is a complete migration | preselected, confirmed by the user |
| Exclusions | none beyond in-memory databases and floating point for amounts | baseline | preselected, confirmed by the user |
| Adversarial review | one round, Codex CLI 0.172 (installed), read-only | external agent available (`command -v codex`) | preselected, confirmed by the user |

The user's answer, verbatim: **"Proceed"**. The question and the answer are copied in `pre-analysis/user-confirmation.md`
(written by this session: the folder holds no independent transcript).

Note on counts: the question said "35 DL/I calls"; that is 26 `EXEC DLI` + 9 `CALL 'CBLTDLI'` (inventory markers
`exec_dli` and `ims_call`).

Row-level counterparts in section 4 that were **not** part of the preselection shown (for example what replaces
SORT, FTP, TXT2PDF, the CEMT commands, the scheduler, the assembler routines) are marked
**preselected, not confirmed**. They are listed together as open question 1. The prohibitions in section 8 that go
beyond the confirmed exclusions (JPA, WebFlux, Kafka...) are proposals of the same kind.

## 3. What is in the legacy

Reproduce: `python3 .claude/skills/pre-analysis-2-java/scripts/inventory.py legacy --out pre-analysis/inventory.json`
(deterministic). Follow-up commands: `pre-analysis/commands.md`.

### 3.1 Files by kind (329 files)

| Kind | Files | Lines | Kind | Files | Lines |
| --- | --- | --- | --- | --- | --- |
| cobol (`.cbl`/`.CBL`) | 44 | 30175 | jcl | 55 | 3388 |
| copybook | 62 | 10651 | jcl-proc | 6 | 588 |
| bms-map | 21 | 5756 | control-card | 8 | 253 |
| cics-csd | 4 | 685 | scheduler (CA-7, Control-M) | 2 | 664 |
| db2-dclgen | 3 | 192 | sql-ddl | 6 | 53 |
| ims-dbd | 4 | 135 | ims-psb | 4 | 88 |
| assembler | 2 | 114 | assembler-macro | 2 | 43 |
| data | 13 | 1990 | text | 10 | 4582 |
| shell | 9 | 408 | doc | 6 | 1112 |
| image | 12 | 1 | unknown | 56 | 253 |

Case matters: 5 programs have the extension `.CBL` (DBUNLDGS, PAUDBLOD, PAUDBUNL, CBSTM03A, CBSTM03B); the script
compares extensions case-insensitively.

### 3.2 COBOL programs by family (44)

| Family (inventory) | Count | Programs | What was found by hand |
| --- | --- | --- | --- |
| online | 25 | 17 base screen programs in `app/cbl`; 4 optional-module screen programs (COPAUS0C, COPAUS1C, COTRTLIC, COTRTUPC); 3 MQ-triggered programs without a screen (COPAUA0C, CODATE01, COACCT01); COPAUS2C, a helper reached by `EXEC CICS LINK` with a COMMAREA (`COPAUS2C.cbl:73`) | 25 = programs with at least one `EXEC CICS` |
| batch | 11 | CBACT01C-04C, CBCUS01C, CBEXPORT, CBIMPORT, CBSTM03A, CBTRN02C, CBTRN03C, COBSWAIT | run by `EXEC PGM=` in JCL |
| batch-not-run-by-any-jcl | 2 | COBTUPDT, CBTRN01C | **COBTUPDT is run**: `DSN RUN PROGRAM(COBTUPDT)` under IKJEFT01, `app/app-transaction-type-db2/jcl/MNTTRDB2.jcl:30`. **CBTRN01C is run by nothing**: only its own source mentions it (`rg -n CBTRN01C legacy`) |
| subprogram | 2 | CBSTM03B (13 calls from CBSTM03A), CSUTLDTC (4 calls from CORPT00C, COTRN02C) | |
| subprogram-not-called-in-tree | 4 | CBPAUP0C, PAUDBLOD, PAUDBUNL, DBUNLDGS | **IMS batch programs started by the IMS region controller** `DFSRRC00` through `PARM=`: `PARM='BMP,CBPAUP0C,PSBPAUTB'` (`CBPAUP0J.jcl:25`), `'BMP,PAUDBLOD,PSBPAUTB'` (`LOADPADB.JCL:27`), `'DLI,PAUDBUNL,PAUTBUNL,...'` (`UNLDPADB.JCL:39`), `'DLI,DBUNLDGS,DLIGSAMP,...'` (`UNLDGSAM.JCL:27`) |

Corrected classification: 16 programs run by a job (11 through `EXEC PGM=`, COBTUPDT through `DSN RUN PROGRAM`, 4 IMS
programs through the `DFSRRC00` `PARM`), 1 batch program run by nothing (CBTRN01C), 2 called subprograms, 25 online.

Also found: CSD transaction `CDV1` names program `COCRDSEC` (`app/csd/CARDDEMO.CSD:211,390`), which **is not in the
tree**. The inventory's 3 "dynamic CALL" programs (DBUNLDGS, PAUDBLOD, PAUDBUNL) are **false positives**: the marker
matched `DISPLAY 'GNP CALL FAILED'` and `PERFORM ... THRU` (`DBUNLDGS.CBL:291`, `PAUDBLOD.CBL:306-309`). No real
dynamic `CALL` was found; dynamic `XCTL PROGRAM(<table entry>)` exists in COMEN01C and COADM01C (menu tables
COMEN02Y, COADM02Y, per `collaterals/legacyscan/configs/carddemo.yaml`).

### 3.3 Technologies found

| Technology | Count (source) | Evidence |
| --- | --- | --- |
| CICS command level | **240** `EXEC CICS` in 25 programs (legacyscan `deps.json`, which joins continuation lines): RETURN 38, XCTL 32, SEND 31, READ 27, RECEIVE 21, SYNCPOINT 16, HANDLE 11, SEND TEXT 9, STARTBR 6, READPREV 6, ENDBR 6, REWRITE 5, ABEND 5, ASKTIME 5, FORMATTIME 5, READNEXT 4, RETRIEVE 3, WRITE 3, WRITEQ TD 2, ASSIGN 2, INQUIRE 1, LINK 1, DELETE 1. The inventory script reports **207**: it scans one line at a time (`inventory.py:95`) and misses commands whose verb is on the line after `EXEC CICS` (for example SYNCPOINT `COACTUPC.cbl:952`, REWRITE `:4065`, XCTL `COMEN01C.cbl:184`) | `COBIL00C.cbl:443` (STARTBR), `COPAUS1C.cbl:558` (SYNCPOINT), `CORPT00C.cbl:517` (WRITEQ TD) |
| Pseudo-conversation | 21 programs `RETURN TRANSID` (legacyscan call graph); `DFHCOMMAREA` referenced on 51 lines (`rg -n DFHCOMMAREA legacy`) | `pre-analysis/collaterals/legacyscan/all/call-graph.txt` |
| Read for update | `READ ... UPDATE` in 6 programs (COACTUPC, COCRDUPC, COBIL00C, COTRN01C, COUSR02C, COUSR03C) | `COACTUPC.cbl:3896,3923` |
| CICS definitions (CSD) | 4 files; 25 transactions (18 base + 2 + 2 + 3); 8 files (base CSD), all `RECOVERY(NONE)`, `READINTEG(UNCOMMITTED)`, `RLSACCESS(NO)` (`CARDDEMO.CSD:2-9`); TDQ `JOBS` ("SUBMIT JOBS FROM CICS"); DB2ENTRY/DB2TRAN; LIBRARY | `app/csd/CARDDEMO.CSD:499`, `CRDDEMO2.csd:69` |
| Job submission from CICS | CORPT00C writes JCL records to TDQ `JOBS` (internal reader) to start the report job | `CORPT00C.cbl:517-521` |
| CICS TD queue for errors | COPAUA0C writes to TDQ `CSSL` | `COPAUA0C.cbl:1001-1005` |
| BMS screens | 21 map files (17 base, 2 DB2 module, 2 IMS module), 1166 `DFHMDF` fields, 21 symbolic-map copybooks | `app/bms/`, `app/*/bms/` |
| VSAM KSDS | 13 distinct clusters in 14 `DEFINE CLUSTER` statements (TRANSACT is defined in `TRANFILE.jcl:49` and `TRANBKP.jcl:54`) (ACCTDATA, CARDDATA, CARDXREF, CUSTDATA, DISCGRP, TCATBALF, TRANCATG, TRANSACT, TRANTYPE, USRSEC, EXPORT.DATA, TRXFL, AWS.CUSTDATA.CLUSTER), keys 2 to 32 bytes, records 50 to 500 bytes | `pre-analysis/collaterals/legacyscan/all/jcl-steps.md` |
| VSAM AIX | 3, all `NONUNIQUEKEY UPGRADE`: CARDDATA (key 11 at 16), CARDXREF (11 at 25), TRANSACT (26 at 304) | `CARDFILE.jcl:86`, `XREFFILE.jcl:75`, `TRANIDX.jcl:28` |
| VSAM ESDS, RRDS | 1 each (copies of USRSEC), defined by `ESDSRRDS.jcl`; no program found that reads them | `app/jcl/ESDSRRDS.jcl:65,99` |
| Sequential files and GDG | 21 `ORGANIZATION SEQUENTIAL` selects; GDG bases defined in `DEFGDGB.jcl` (TRANSACT.BKUP, TRANSACT.DALY, TRANREPT, TCATBALF.BKUP, SYSTRAN, TRANSACT.COMBINED) and `DEFGDGD.jcl`; 38 lines with `(+1)`/`(0)`/GDG | `DEFGDGB.jcl:25-55` |
| COBOL data types | packed 30, binary 222, signed decimal 41 (inventory markers); `OCCURS ... DEPENDING ON` 21 lines; `REDEFINES` 740 lines; `ON SIZE ERROR` 0; `ROUNDED` 0 | `rg` loop in `commands.md` step 4 |
| Non-standard control flow | `ALTER` 4 statements and z/OS control-block walking (`SET ADDRESS OF PSA-BLOCK/TCB-BLOCK/TIOT-BLOCK`) in CBSTM03A | `CBSTM03A.CBL:266-309` |
| Clock reads | 59 (inventory); legacyscan non-determinism scan: 253 occurrences in 11 categories (14 configured patterns) | `pre-analysis/collaterals/legacyscan/all/nondeterminism.md` |
| DB2 | 32 `EXEC SQL` in 4 programs (COTRTLIC 16, COTRTUPC 7, COBTUPDT 5, COPAUS2C 4); 3 tables (`TRANSACTION_TYPE`, `TRANSACTION_TYPE_CATEGORY`, `AUTHFRDS`); 6 DDL, 3 DCLGEN; 2 cursor declarations (`COTRTLIC.cbl:338,354`), neither with `WITH HOLD` or `FOR UPDATE` (the 8 `rg` matches for those words are comments and messages) | `COTRTLIC.cbl:1856`, `ddl/TRNTYPE.ddl:1` |
| DB2 utilities | DSNTIAD, DSNTEP4 (`CREADB21.jcl`), DSNTIAUL (`TRANEXTR.jcl:88`) run under IKJEFT01 | |
| IMS DB | DBPAUTP0 HIDAM (root PAUTSUM0 100 bytes, child PAUTDTL1 200 bytes with unique sequence field `PAUT9CTS,SEQ,U`, `DBPAUTP0.dbd:37`), DBPAUTX0 index, 2 GSAM DBDs (PASFLDBD, PADFLDBD); 4 PSBs (PROCOPT AP, GOTP, L, GSAM LS); 26 `EXEC DLI` (CBPAUP0C 5, COPAUA0C 8, COPAUS0C 6, COPAUS1C 7), 9 `CALL 'CBLTDLI'` (DBUNLDGS 4, PAUDBLOD 3, PAUDBUNL 2) | `DBPAUTP0.dbd:18-36`, `PSBPAUTB.psb:17` |
| IMS utilities and checkpoints | `DFSRRC00` 5 steps, including `PARM=(ULU,DFSURGU0,DBPAUTP0)` (HD unload, VB format, `DBPAUTP0.jcl:25`); CBPAUP0C takes IMS checkpoints at a configurable frequency and handles checkpoint failure (`CBPAUP0C.cbl:160,201,355`) | `DBPAUTP0.jcl:16` |
| IBM MQ | 22 calls: COPAUA0C (MQOPEN, MQGET, MQPUT1, MQCLOSE), CODATE01 and COACCT01 (MQOPEN×3, MQGET, MQPUT×2, MQCLOSE×3). Request queue from the trigger message (`MQTM-QNAME`, `COPAUA0C.cbl:238`, `CODATE01.cbl:146`); reply queues `CARD.DEMO.REPLY.DATE`, `CARD.DEMO.REPLY.ACCT`, error queue `CARD.DEMO.ERROR` hard-coded | `CODATE01.cbl:147,243`, `COACCT01.cbl:198` |
| MQ units of work | COPAUA0C: `MQGMO-NO-SYNCPOINT` and `MQPMO-NO-SYNCPOINT` (`COPAUA0C.cbl:389,753`), IMS changes committed by `EXEC CICS SYNCPOINT` (`:335`). CODATE01/COACCT01: `MQGMO-SYNCPOINT`/`MQPMO-SYNCPOINT` (`CODATE01.cbl:296,379`), `MQGMO-CONVERT`, `MQFMT-STRING`. Reply properties set explicitly: COPAUA0C sends non-persistent replies with expiry 50, reply message type, cleared reply-to fields, correlation id kept (`COPAUA0C.cbl:744`); CODATE01 sets the reply message id from the request (`CODATE01.cbl:373`) | |
| Units of work across resources | COPAUS1C updates IMS and `EXEC CICS LINK`s COPAUS2C, which inserts into DB2, then `SYNCPOINT` (`COPAUS1C.cbl:248,558`) | |
| Assembler | COBDATFT (date conversion, called by CBACT01C, `CBACT01C.cbl:231`), MVSWAIT (timer wait, called by COBSWAIT, `COBSWAIT.cbl:38`); 2 macros | `app/asm/` |
| Language Environment services | `CEE3ABD` 11 calls (forced abend), `CEEDAYS` 1 call (date validation, `CSUTLDTC.cbl:116`) | |
| JCL utilities used as steps | IDCAMS 63, IEBGENER 16, IEFBR14 11, IKJEFT01 10, SDSF 10, SORT 6, DFSRRC00 5, FTP 1, IKJEFT1B 1 (TXT2PDF) | inventory `jcl_exec_pgm` |
| Job submission from batch (JES internal reader) | INTRDRJ1 copies a JCL member with IEBGENER to `SYSOUT=(A,INTRDR)`, which starts INTRDRJ2 (FTP-test datasets) | `INTRDRJ1.JCL:17-18`, `INTRDRJ2.JCL:10` |
| SORT | 3 steps with DFSORT symbolic names (`SYMNAMES`), `SORT FIELDS`, `INCLUDE COND`, `OUTREC`: COMBTRAN, PRTCATBL, TRANREPT (and the TRANREPT proc); CREASTMT uses positional `SORT FIELDS=(263,16,CH,A,1,16,CH,A)`; PRTCATBL uses `ZD` fields and `EDIT=(TTTTTTTTT.TT)` (`PRTCATBL.jcl:47,56`); TRANREPT sorts a `ZD` card number (`TRANREPT.jcl:41`) | `COMBTRAN.jcl:30`, `CREASTMT.JCL:53` |
| Operator commands from jobs | 10 SDSF steps: 8 issue `/F CICSAWSA,'CEMT SET FIL(...) CLO/OPE'` to close and reopen CICS files around batch; 2 issue program/map `NEWCOPY` after compiles (`samples/jcl/BMSCMP.jcl:46`, `CICCMP.jcl:49`) | `CLOSEFIL.jcl:22-28`, `CARDFILE.jcl:27,123` |
| File transfer | FTP `PUT` in ASCII mode to a hard-coded host | `FTPJCL.JCL:30-40` |
| Text to PDF | `IKJEFT1B` running REXX `%TXT2PDF` from a library not in the tree (`AWS.M2.LBD.TXT2PDF.EXEC`) | `TXT2PDF1.JCL:24-38` |
| Build toolchain (JCL) | IGYCRCTL 4, HEWL 4, IEWL 1, ASMA90 2, DFHECP1$ 2, DSNHPC 1, DFHCSDUP 1 (all under `samples/` except DFHCSDUP in `app/jcl/CBADMCDJ.jcl:27`) | |
| Scheduler and scripted workflows | CA-7 listing (`CardDemo.ca7`, 571 lines); Control-M export (`CardDemo.controlm`, 93 lines) with **15 job instances** (CLOSEFIL, WAITSTEP, OPENFIL each in 3 folders) in folders such as `MONTHLY-InterestCalculation` and `WEEKLY-DisclosureGroupsRefresh`, with in/out conditions; shell scripts that order whole batch chains (`scripts/run_full_batch.sh:13,47,66`, `run_posting.sh`, `run_interest_calc.sh`) | `pre-analysis/collaterals/legacyscan/all/deps.json` (`scheduler_jobs`) |
| Security | user file USRSEC (VSAM, 80-byte records) used by the sign-on and user programs; COSGN00C upper-cases user id and password before comparing (`COSGN00C.cbl:130-136`); RACF sample `samples/jcl/RACFCMDS.jcl` (`RALT GCICSTRN CARD ADDMEM(CT02)`, `CONNECT AWSCODR GROUP(M2APPDEV)`) | |
| Data | 12 EBCDIC `.PS` files + 1 IMS unload (`app/data/EBCDIC`, `app/app-authorization-ims-db2-mq/data/EBCDIC`), 9 ASCII `.txt` copies (`app/data/ASCII`) | |

### 3.4 Unknown file types

| Extension | Example | What it is |
| --- | --- | --- |
| (none), 47 files | `LICENSE`, `NOTICE`, `scripts/markers/*` | licence and notice texts; 45 empty marker files (`wc -c scripts/markers/*` = 0 bytes), named after jobs and copybooks |
| `.awk` | `scripts/pad.awk` | pads records to 80 characters (developer script) |
| `.gitignore`, `.gitkeep` | | repository housekeeping |
| `.init` | `app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT` | 350 bytes: 342 × `X'00'` then `F0F0F0F0F0F1F0F0` (EBCDIC `00000100`) at offsets 342-349 (`xxd -s 336`) |
| `.template` | `scripts/compile_batch.jcl.template` | batch compile JCL (`IGYCRCTL PARM=(APOST,LIST,MAP,NUMBER)`) |
| `.zip` | `samples/m2/mf/CardDemo_runtime.zip`, `samples/m2/unikix/UniKix_CardDemo_runtime_v1.zip` | runtime packages for Micro Focus and UniKix rehosting: catalog with VSAM data exports, CSD, XA switch modules (`unzip -l`) |

### 3.5 Referenced but not in the tree

System services and utilities the destination has to replace: `CBLTDLI` (IMS DL/I), `CEE3ABD`, `CEEDAYS`, `MQOPEN`,
`MQGET`, `MQPUT`, `MQPUT1`, `MQCLOSE`; JCL programs IDCAMS, IEBGENER, IEFBR14, IKJEFT01/IKJEFT1B (TSO batch: DB2 DSN
and TXT2PDF), SDSF, SORT, DFSRRC00, FTP, DFHCSDUP and the build toolchain. `COBDATFT` and `MVSWAIT` are reported by
the inventory as "not in tree" because it only resolves COBOL targets; they are in `app/asm/`. The program
`COCRDSEC` (transaction CDV1) and the TXT2PDF REXX library are referenced and absent.

## 4. Component map

"Source": **C** = preselected, confirmed by the user; **N** = preselected, not confirmed (row-level detail not
shown in the preselection). No row was required by the user.

| Legacy component | Found (count, evidence) | Java counterpart | Alternatives considered | Must preserve (not automatic) | Source | Confidence |
| --- | --- | --- | --- | --- | --- | --- |
| COBOL language, runtime | 44 programs, 30175 lines | Java 25 LTS, one class per program use case; shared module for record codecs and field types | Quarkus, Micronaut (not asked) | `BigDecimal` with the picture's scale on every `S9..V99`; COBOL `MOVE`/`COMPUTE` truncation (no `ROUNDED`, no `ON SIZE ERROR` anywhere: high-order digits are silently lost, Java keeps them); overpunched sign in zoned fields; binary `COMP` truncation per compiler `TRUNC` option (not found in build JCL: `compile_batch.jcl.template` has `APOST,LIST,MAP,NUMBER`; default is not verified); `INSPECT`/`FUNCTION` semantics (21 / 292 lines) | C | high |
| CICS online programs | 25 programs, 240 commands | Spring Boot (Spring MVC REST), one controller/use case per program | server-rendered pages (rejected: the Angular UI is the confirmed choice) | **pseudo-conversation**: state of each conversation (COMMAREA, 51 lines reference `DFHCOMMAREA`) kept server-side per conversation id, first-time vs re-entry branch (`EIBCALEN = 0`), behaviour with two browser tabs decided explicitly; `XCTL`/`RETURN TRANSID` navigation (32 XCTL, 21 programs with RETURN TRANSID); `HANDLE CONDITION`/`RESP` codes mapped to the same user messages; `ABEND` (5) and `HANDLE` (11) behaviour; dynamic `XCTL` from menu tables; `INQUIRE PROGRAM` check in COMEN01C (`COMEN01C.cbl:148`); system values (`ASKTIME`/`FORMATTIME`, `ASSIGN`) through an injectable clock and context | C | medium |
| CICS units of work and locking | `SYNCPOINT` 16, `READ UPDATE` in 6 programs, `REWRITE` 5, `DELETE` 1; every base CSD file `RECOVERY(NONE)`, `READINTEG(UNCOMMITTED)` | Spring `TransactionTemplate` boundaries placed where the original commits (task end or `SYNCPOINT`), `SELECT ... FOR UPDATE` for read-for-update | one `@Transactional` per controller (rejected: does not match explicit SYNCPOINT/ROLLBACK, `COPAUS1C.cbl:558-567`) | lock held from `READ UPDATE` until `REWRITE` or task end, within one interaction only (pseudo-conversation releases locks between screens; re-read and compare before rewrite as the programs do). **Recovery differs**: the VSAM files are non-recoverable, so a `SYNCPOINT ROLLBACK` after COACTUPC has rewritten the account and failed on the customer (`COACTUPC.cbl:4065,4085,4099`) does not undo the first rewrite in the legacy, while a PostgreSQL transaction would. Atomic behaviour is a deliberate behaviour change that needs a decision (open question 13); tests must cover failure after the first write. The IMS and DB2 resources in the optional module are recoverable, so there rollback does apply | C | medium (recovery semantics: low) |
| CICS file browse | `STARTBR` 6, `READNEXT` 4, `READPREV` 6, `ENDBR` 6 | keyset paging in SQL, **positioning per command**: `STARTBR ... GTEQ` (`COCRDLIC.cbl:1129`) as `WHERE key >= ?`; `STARTBR` with neither `GTEQ` nor `EQUAL` (`COBIL00C.cbl:443`, with a `NOTFND` branch at `:454`) is also `GTEQ`, the default for a keyed file, so `NOTFND` means no record at or after the key, not a missing exact key (corrected after approval: `decision-log.md` M17; the earlier text said "equal"); `READPREV` as the reverse order | offset paging (rejected: not equivalent when rows change) | position kept in the conversation state between screens; exact key order (collation, see VSAM row); `NOTFND`, `ENDFILE` and direction reversal (READNEXT after READPREV) as in VSAM; tests for missing start keys, direction reversal and duplicates | C | high |
| CICS TD queue `JOBS` (internal reader) | CORPT00C writes JCL to submit the report job | the `online` service launches the Spring Batch report job asynchronously (`JobOperator` with an async task executor, the batch module packaged in the online image, the `datasets` volume mounted read-write in `online`; see 5.2) | a message queue to the `batch` container (rejected: no need beyond launching a job); a sidecar launcher (more moving parts) | parameters inserted into the JCL text (dates) mapped to job parameters; the screen reply after submission (no wait for the job); who owns the report file; what happens when the launch fails | N | medium |
| JES internal reader from batch (INTRDRJ1 → INTRDRJ2) | `INTRDRJ1.JCL:17-18` | a Spring Batch step that launches the next job asynchronously (same launcher as above) | IEBGENER copy tasklet (rejected: a copy does not start a job); exclude as a test-only workflow | asynchronous start, no wait for completion; the datasets INTRDRJ2 uses | N | medium |
| CICS TD queue `CSSL` | COPAUA0C error log | application log (stderr), structured | a table | error records content | N | high |
| CICS CSD | 4 files: 25 transactions, 8 files, mapsets, TDQ, DB2ENTRY | Spring configuration: transaction id → endpoint routing table, data source config; Flyway for files | | transaction ids are user-visible (menu, `RETURN TRANSID`); `CDV1 → COCRDSEC` has no program in the tree (recorded, nothing to migrate) | N | high |
| BMS screens | 21 maps, 1166 fields | Angular front end, one component per map, served as its own container; REST calls to the online service | API only (rejected by confirmed scope) | field positions on a 24×80 grid, lengths, protection, numeric-only, hidden/dark fields (passwords), initial cursor, `MDT` and data-only vs full sends, function keys (PF3, PF7/PF8, ENTER, CLEAR...), message line, colour if logic depends on it | C | medium |
| Batch programs | 16 run by jobs, CBTRN01C run by nothing | Spring Batch: one job per legacy job, one step per program step; Spring Boot command-line runner in a batch container | plain command-line runners (kept only for trivial utilities) | **completion is two things**: a normal end with a return code (CBPAUP0C `MOVE 16 TO RETURN-CODE`, `CBPAUP0C.cbl:382`) and an abend with a code (CBACT04C `CEE3ABD` 999, `CBACT04C.cbl:628`). The legacy completion (RC or abend code) is recorded as structured job metadata (exit description, a completion file); the container exit status is a mapping of it (0 only for RC 0, a documented non-zero value otherwise), because a process status cannot hold every abend code. Program `DISPLAY` output on stdout, logs on stderr; rerun behaviour (Spring Batch refuses a completed job with the same parameters, JCL reruns: use a run id parameter); DD dispositions on normal vs abnormal end (`(NEW,CATLG,DELETE)` removes outputs only on abend); **write boundaries**: Spring Batch chunk commits must not change which effects survive a failure (CBTRN02C updates category balance, account and transaction in sequence, `CBTRN02C.cbl:440`): commit interval and failure effects defined per step and tested by fault injection | C | medium |
| JCL jobs, procs, PARM, control cards | 61 JCL members, `PARM=` and in-stream `SYSIN` (COBSWAIT reads its wait time from SYSIN), 8 control-card files | Spring Batch job definitions; `PARM` and control cards as job parameters; procs as reusable step builders | | step order and `COND=` codes (`TXT2PDF1.JCL:26` `COND=(0,NE)`); DD dispositions; symbolic parameters | C | medium |
| VSAM KSDS | 13 clusters, keys 2-32 bytes | PostgreSQL table per file, primary key = record key (`char(n)` / numeric as the copybook says), Flyway migration per cluster | another RDBMS (not asked); JSONB records (rejected: no key semantics) | **every sequential read gets an explicit `ORDER BY key`**; key comparisons in **EBCDIC order** where keys mix letters and digits (EBCDIC sorts letters before digits, ASCII the reverse; a default PostgreSQL collation follows neither): use binary collation `COLLATE "C"` plus an explicit EBCDIC sort where needed; `char(n)` padding; duplicate-key and not-found conditions; records rebuilt byte for byte when written to files | C | medium |
| VSAM AIX (non-unique, UPGRADE) | 3 | secondary non-unique index on the same table plus an insertion-sequence column; reads through the AIX ordered by `(alternate key, insertion sequence)` | `(alternate key, primary key)` (rejected: VSAM keeps duplicates of a non-unique AIX in the order they were added, not in primary-key order) | duplicate order as VSAM keeps it, including after an index rebuild (`BLDINDEX` in the refresh jobs, e.g. `CARDFILE.jcl:110`, `TRANIDX.jcl:52`, rebuilds the AIX from the base cluster; which duplicate order the programs see after a refresh is not verified); `UPGRADE` maintenance on every write | C | medium |
| VSAM ESDS, RRDS | 1 each (`ESDSRRDS.jcl`), no reader found | tables with a generated sequence (ESDS) / relative record number (RRDS), created by the loader | omit (rejected: scope is everything) | ESDS append order; RRDS slot numbers | C | low |
| Sequential files and GDG | 21 selects; 6+ GDG bases | files on a volume, written by Spring Batch `FlatFileItemWriter` with fixed-length records, or tables where only programs read them; GDG as versioned files with a generation index | object storage (not asked) | fixed-length records byte-exact (padding, filler); `RECORDING MODE` (10 lines) and variable records; GDG `(+1)`/`(0)` resolution and rolloff; append vs replace dispositions | C | medium |
| Copybooks | 62 files, 73 members copied, `COPY ... REPLACING` (COACTUPC) | Java record classes and codecs generated or written per copybook, in the shared module | | `REDEFINES` (740 lines), `OCCURS DEPENDING ON` (21 lines), filler, several record types in one file (CBEXPORT/CBIMPORT export file) | C | medium |
| COBOL data types | packed 30, binary 222, signed 41 | `BigDecimal` (scale from PIC), `int`/`long` for binary with explicit range checks | `double` (forbidden) | packed/zoned codecs for files and messages; signed vs unsigned zero; truncation | C | high |
| `ALTER` and control-block access in CBSTM03A | `CBSTM03A.CBL:266-309` | explicit state machine; file names from configuration instead of reading the TIOT | | the order in which files are opened by the altered paragraph; behaviour when a DD is missing | N | low |
| DB2 tables and SQL | 32 statements, 3 tables, 2 cursors | same PostgreSQL instance, schema `carddemo`, DDL translated in Flyway; Spring JDBC with the same SQL | JPA (rejected: hides ordering and flush timing) | `SQLCODE` handling mapped to the same branches (100 not found, -803 duplicate, -911 deadlock...); the cursors' predicates and `ORDER BY` (`COTRTLIC.cbl:338,354`), isolation (bind `ISOLATION (CS)` in `samples/proc/BLDCIDB2.prc:148` vs PostgreSQL read committed), commit points (`SYNCPOINT` in COTRTLIC); DB2 data types (DECIMAL, TIMESTAMP format) and `CHAR` padding | C | high |
| DB2 utilities (DSNTIAD, DSNTEP4, DSNTIAUL) | `CREADB21.jcl`, `TRANEXTR.jcl` | Flyway (DDL), loader (inserts), an unload step (`COPY ... TO` / Spring Batch writer) producing the same record layout | `pg_dump` (rejected: different format) | DSNTIAUL output layout used by downstream steps | N | medium |
| IMS HIDAM database | DBPAUTP0 + index DBPAUTX0; 26 `EXEC DLI`, 9 `CBLTDLI` | **relational model**: one table per segment (`pautsum0` root keyed by its sequence field; `pautdtl1` child with a foreign key to the root and the unique sequence field `PAUT9CTS` (8 bytes) as part of its key, `DBPAUTP0.dbd:37`), unique index from DBPAUTX0; a small DL/I-like repository API (GU, GN, GNP, ISRT, REPL, DLET, **CHKP**) over SQL | JSONB per root (simpler for whole-tree reads, weaker for key access); leave out (rejected: scope) | **segment hierarchy and twin order** (`RULES=(,HERE)` insertion rule, `DBPAUTP0.dbd:28`); **position** in the database between calls (GN/GNP continue from the last segment); DL/I status codes (`GE`, `GB`, `II`...) mapped to the same branches; PROCOPT restrictions; key feedback area; **checkpoints** (CHKP at the frequency CBPAUP0C reads, commit of the work since the last checkpoint, position after a checkpoint, checkpoint-failure branch, `CBPAUP0C.cbl:160,201,355`) | C | **low (highest risk)** |
| IMS GSAM and interchange files | PASFLDBD, PADFLDBD (100 and 200-byte records, `PASFLDBD.DBD:27`, `PADFLDBD.DBD:27`); PAUDBUNL output files (child record 206 bytes with a 6-byte packed parent key, `PAUDBUNL.CBL:46`, `UNLDPADB.JCL:55`); DFSURGU0 HD-unload file (VB) | sequential files with **three separate codecs** (GSAM, PAUDBUNL/PAUDBLOD format, HD-unload format), each with a round-trip fixture | one generic segment-layout parser (rejected: three different formats) | record formats byte for byte; whether the supplied IMS unload (`AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat`) is in HD-unload or PAUDBUNL format must be established before loading (not verified) | C | medium |
| IMS batch region (DFSRRC00, BMP/DLI) and HD unload/reload (DFSURGU0) | 5 steps | Spring Batch jobs; unload/reload as loader steps reading/writing the unload format | | BMP checkpoint behaviour (used by CBPAUP0C, see the IMS row); restart from a checkpoint (no XRST call found: not verified whether restart is expected) | N | low |
| IBM MQ | 22 calls, 3 programs | Apache Artemis + Spring JMS; queues defined in broker configuration | RabbitMQ, Kafka (different semantics) | request queue name from the trigger message (CKTI trigger → JMS listener on the configured queue); **COPAUA0C gets and puts outside syncpoint**: the message is gone even if the IMS work rolls back. A Spring listener container acknowledges after the listener returns, even in `CLIENT_ACKNOWLEDGE`, so the consumer must call `message.acknowledge()` explicitly as its first action (or receive with a plain `JmsTemplate`/`MessageConsumer` in client-acknowledge mode); crash tests before the IMS work, after it and before the reply is published; **CODATE01/COACCT01 get and put under syncpoint**: transacted JMS session committed where CICS commits; reply-to queue and correlation id; fixed-length text payload (`MQFMT-STRING`, `MQGMO-CONVERT`: code page conversion); wait interval (`MQGMO-WAITINTERVAL` 5000 in CODATE01); **reply properties**: non-persistent delivery, expiry 50 (MQ unit: tenths of a second → JMS time-to-live 5000 ms), reply message type, cleared reply-to, correlation id copied as bytes (`COPAUA0C.cbl:744`); message id of the reply set from the request in CODATE01 (`CODATE01.cbl:373`): JMS does not let a client set `JMSMessageID`, so the original id travels in a property or in the correlation id, and the deviation is recorded | C | medium |
| Unit of work IMS + DB2 (COPAUS1C → COPAUS2C) | `COPAUS1C.cbl:248,558` | one local PostgreSQL transaction (both stores land in the same database) | JTA/XA (not needed: one resource in the destination) | rollback of both on `SYNCPOINT ROLLBACK` | C | high |
| Assembler COBDATFT | date format conversion for CBACT01C | Java function in the shared module with a parity test per input type | | conversion rules read from `COBDATFT.asm` (input types `COINTYPE`) | N | medium |
| Assembler MVSWAIT (via COBSWAIT) | timer wait; COBSWAIT reads an 8-character value from **SYSIN** (`COBSWAIT.cbl:36`), in centiseconds (`WAITSTEP.jcl:20,25`: `00003600` = 36 seconds) | `Thread.sleep` in a tasklet, or omitted in tests via an injectable sleeper | | parsing of the 8-character SYSIN value (`MOVE PIC X(8)` to `PIC 9(8) COMP`) and the centisecond conversion, tested | N | high |
| LE `CEE3ABD` | 11 calls | an exception that ends the job, the abend code recorded as completion metadata and mapped to a non-zero exit (see the batch row) | | abend code and `DISPLAY` lines before it; partial effects already written | N | high |
| LE `CEEDAYS` (CSUTLDTC) | 1 call | `java.time` validation in the shared module | | feedback codes and messages returned by CSUTLDTC; Lilian day number | N | high |
| IDCAMS | 63 steps (DEFINE, DELETE, REPRO) | Flyway (DEFINE), loader step (REPRO), `TRUNCATE`/drop in a tasklet (DELETE) | | REPRO record order and replace semantics; return codes of DELETE when absent (`SET MAXCC`) | N | high |
| IEBGENER, IEFBR14 | 16, 11 | copy tasklet; allocate/delete file tasklet or nothing | | disposition side effects (empty file creation) | N | high |
| SORT (DFSORT) | 6 steps, symbolic names | Spring Batch step with a typed comparator per control-card field; `INCLUDE`/`OUTREC` as filter and mapper; one test case per control card | external `sort` (rejected: collation differs) | every control-card operation inventoried: **`CH` fields in EBCDIC order**, **`ZD` fields compared as signed numbers**, `EDIT=(TTTTTTTTT.TT)` output editing (`PRTCATBL.jcl:47,56`), `INCLUDE COND` with dates from parameters, concatenated inputs, output record lengths; stable vs unstable (`EQUALS` not specified: not verified) | N | medium |
| SDSF `CEMT SET FIL CLO/OPE` (8 steps) and `NEWCOPY` (2 steps, compile samples) | 10 steps | no counterpart in the default proposal: online and batch share PostgreSQL with transactions | maintenance flag that makes the online service answer "file closed" during the batch window | what online users see while batch runs; this is a behaviour change if dropped (to record as a deviation); `NEWCOPY` has no runtime counterpart (redeploy) | N | low |
| FTP | 1 step, ASCII mode, hard-coded host | **deviation, to decide**: (a) an FTP client step (Apache Commons Net) with host and credentials from configuration, ASCII conversion as in the original; or (b) an export file on a shared volume with the transfer left to the platform, which does **not** perform the transfer | | content, name and code-page conversion of the transferred file; failure handling | N | low |
| TXT2PDF (REXX, not in tree) | 1 step | Apache PDFBox step rendering the statement text | omit; keep text + HTML (CBSTM03A already writes HTML) | **deviation**: the original tool is not in the tree, so its layout cannot be reproduced or compared; parity on extracted text only, recorded as a weaker contract | N | low |
| Build toolchain JCL and DFHCSDUP | 15 steps, `samples/`, `CBADMCDJ.jcl` | Maven multi-module build in a container; CSD → configuration | | nothing at runtime | N | high |
| Scheduler (CA-7, Control-M) and scripted workflows | 2 files, 15 Control-M job instances; shell scripts that order batch chains | job chains as Spring Batch flow jobs started by a launcher command (`docker compose run --rm batch <chain>`); **every workflow** (each Control-M folder instance, each CA-7 chain, each chain in `run_full_batch.sh`, `run_posting.sh`, `run_interest_calc.sh`) inventoried and reconciled before any script is retired; calendar triggering by a named component, to decide (open question 4) | Quartz; a workflow engine; a container cron | order and conditions between jobs (e.g. CLOSEFIL → INTCALC → COMBTRAN), negative out-conditions, behaviour when a predecessor fails, retries | N | medium |
| Security (USRSEC, RACF sample) | USRSEC file, 1 RACF sample JCL | Spring Security with a custom authentication provider over the USRSEC table; roles from the user type (admin/user); endpoint authorization per transaction | external identity provider (not asked); Spring Security defaults (rejected: they change the sign-on contract) | **sign-on contract as coded**: user id and password upper-cased before comparison (`COSGN00C.cbl:130-136`), fixed-length 8-character comparison, the same messages, the wrong-password branch redisplays the screen with no retry counter and no lockout (`:241`); session and role behaviour after sign-on; RACF group membership (`CONNECT ... GROUP`) has no counterpart (sample, recorded); any lockout, hashing or stronger authentication is a behaviour change (open question 10) | N | medium |
| Data files (EBCDIC + ASCII copies) | 12 EBCDIC `.PS` + 1 `.INIT` + 1 IMS unload, 9 ASCII | a loader container that decodes the EBCDIC files with the copybook layouts and inserts into PostgreSQL | load the ASCII copies only (rejected as sole source: no ASCII copy for USRSEC, DALYTRAN.INIT, EXPORT, IMS unload) | code page (cp037 assumed, **not verified**), packed fields in the files, record counts after load | C | medium |
| Shell scripts | 9 scripts | **not retired until their workflows are mapped**: the batch chains they encode (`run_full_batch.sh`, `run_posting.sh`, `run_interest_calc.sh`) are business orchestration and go into the scheduler row; the rest (FTP upload of JCL, compile, refresh, `git-addSrcVersionInfo.sh`) operate the original platform and have no runtime counterpart | | the order of jobs in each scripted chain | N | medium |
| Other files, disposition | see 3.4 | **reference evidence**: the 2 runtime zips (VSAM data exports, see section 10), `app/catlg/LISTCAT.txt` (catalog snapshot); **documentation retained**: README files, `diagrams/` (12 images); **excluded** (no runtime role): `scripts/pad.awk`, 45 empty `scripts/markers/*`, `scripts/compile_batch.jcl.template`, `.gitignore`, `.gitkeep`, `LICENSE`, `NOTICE` (kept as licence obligations) | | nothing at runtime | N | high |

The "must preserve" items above are not enforced by section 8 (which checks technologies only); they become
behavioural acceptance gates in the tests of the next steps, one or more per row.

Baseline pieces used, with the reason: Java LTS, Spring Boot, Maven (always); Spring Batch (16 job-run programs);
PostgreSQL + Flyway + Spring JDBC (VSAM, DB2, IMS); Artemis + Spring JMS (22 MQ calls); Angular (21 maps); Spring
Security (USRSEC); Testcontainers (integration tests against the real database and broker); quality gates. Left out:
section 5.4.

## 5. Destination stack, containerized

### 5.1 Components and versions

Verification status, per item: **R** = release exists (official page or registry, looked up on 2026-11-28 by a
subagent of this session, `pre-analysis/versions.md`; raw responses not saved); **D** = tag resolved to a digest in
the registry by this session (`docker buildx imagetools inspect`, `pre-analysis/image-digests.txt`; manifests only,
nothing pulled, platform list not recorded); **C** = compatibility documented by the vendor; **X** = executed together
here. **No item has status X**: no Dockerfile, Compose file or build of the destination exists yet.

| Service | Role | Image | Version (pinned) and digest | Status |
| --- | --- | --- | --- | --- |
| `postgres` | all data: VSAM, DB2 and IMS tables | `postgres` | `18.7-trixie@sha256:64c8b0d31e4ab6ea665e8426ea406a94bf52de3c05b3a4a8bf713704eefa9328` | R, D (PostgreSQL 19.0 also released 2026-11-19; not chosen: Flyway lists 18 as verified, 19 not listed) |
| `artemis` | message broker for the 3 MQ programs | `apache/artemis` | `2.57.0@sha256:e9e3b52cc887c571f5966dc4b9a5c179e2b686bedde90a687290e144ce4b02bc` | R, D, C (Boot 4.2.0 manages client 2.57.0; Testcontainers 2.0.5 supports `apache/artemis`); the old `apache/activemq-artemis` repository stops at 2.44.0 |
| `online`, `batch`, `loader` | runtime stage of the application images | `eclipse-temurin` | `25.0.5.1_2-jre-noble@sha256:2ec98aa522c472deadfd2b7c5b39bca680e33ef522a53a72f10789bdf89a6bb5` | R, D, C (Boot 4.2.0 supports Java 17-27) |
| `ui` | Angular static build served as non-root | `nginxinc/nginx-unprivileged` | `1.30.6-alpine@sha256:f5116ed4606f3eb015dd4a8e28cb9b351476dc0ad4bc6e9f93b19cec130cdf03` | R, D (upstream stable is 1.30.8; the unprivileged image lags behind) |
| build stage (Java) | Maven multi-module build | `maven` | `3.10.2-eclipse-temurin-25-noble@sha256:9a8540b74334f715df4d5da44c36e99e22b9baa3b60794b1eb217baeeff8a57b` | R, D, C (Boot needs Maven ≥ 3.6.3; Maven 4.0 not GA) |
| JDK for tests outside the build image (if needed) | | `eclipse-temurin` | `25.0.5.1_2-jdk-noble@sha256:c7eef3dfeb81468533ea48c67bddaa8c7ca916454259e4d0d734d12bcff8e125` | R, D |
| build stage (UI) | Angular build | `node` | `26.13.1-trixie-slim@sha256:abe7e5a82b61a8ef67b315b85497c9e65173387ccf2f4a029248184b8e020be5` | R, D, C (Angular 22 supports Node `^26.0.0`) |
| `cobol-reference` (tooling) | runs legacy batch programs to record reference outputs | built from `debian` + package `gnucobol3` | base `trixie-slim@sha256:8aa5a7bf5a1955bddbe7d74fcdd0b91ab30e74362a8b73af672b0481b35b44a0`; package `gnucobol3=3.2-3` | base R, D; package R (sources.debian.org), **not installed here**; no official GnuCOBOL image exists |
| `analysis` (tooling) | `inventory.py`, legacyscan | built from `python` + PyYAML + ripgrep | base `3.15.2-slim-trixie@sha256:08a4c22c92b79ec821a7ad49768480039ee5b7accac3955228e75366e30abc8e`; PyYAML `6.0.4`; ripgrep: Debian trixie package, **version not verified** | base R, D; PyYAML installed and run here (`.venv/`) |
| `sonarqube` (tooling, optional) | static analysis of the Java code | `sonarqube` | `26.11.0.134175-community@sha256:7b2296713a92b8ea0dd7a083a25faadc59376c9a1e6daf2744a89711c54ea1ba` | R, D |

Libraries (no image of their own; versions managed by the Spring Boot BOM unless stated):

| Library | Version | Status |
| --- | --- | --- |
| Spring Boot (parent/BOM) | 4.2.0 (GA 2026-11-19; Spring Framework 7.1.0; Java 17-27) | R, C |
| Spring Batch | 6.1.0 (managed) | R, C (listed in Boot 4.2.0's managed coordinates) |
| Artemis Jakarta client | `org.apache.artemis:artemis-bom` 2.57.0 (managed; groupId changed from `org.apache.activemq`) | R, C |
| pgjdbc | Boot manages 42.7.14; **42.7.15** (security release, 2026-11-23) proposed as an override | R; the driver documents support for PostgreSQL 8.4 and later (correction from the review) |
| Flyway + `flyway-database-postgresql` | 12.11.0 (managed; 13.13.0 upstream, compatibility with Boot 4.2 not verified) | R, C (Red Gate lists PostgreSQL 18 as verified; the exact 12.11.0 / 18.7 pair is not stated) |
| Testcontainers (`testcontainers-postgresql`, Artemis support) | 2.0.5 (managed; 2.x renamed the artifacts) | R, C (works with Docker Engine 29) |
| Angular | 22.3.0 | R (the reviewer could not retrieve the exact npm package; a GitHub tag 22.3.1 exists but is not on npm) |
| Apache PDFBox | 3.0.8 (only if TXT2PDF is replaced; open question 1) | R |
| Build plugins and test libraries: maven-enforcer-plugin, extra-enforcer-rules, ArchUnit, JaCoCo, SpotBugs | **not chosen yet** | to pin in the next step (conformance), with the same statuses |
| Docker Compose (on the host) | the specification version is not pinned; Compose v2 bundled with the host Docker (29.9.2 here) | host prerequisite |

A lock manifest (image digests, Maven dependency versions resolved by the BOM, `package-lock.json`) is produced by the
first build and checked in; until then the versions above are the intended pins.

### 5.2 Topology

```
                 browser
                    |
             :8080  v
  +-----------------------------+        +---------------------------+
  | ui  (nginx, non-root)       |  /api  | online (Spring Boot JRE)  |
  | Angular static build        +------->| REST, Spring Security,    |
  +-----------------------------+        | conversation state, JMS   |
                                         +-----+-------------+-------+
                                               | JDBC        | JMS (core/AMQP)
                                               v             v
  +-----------------------------+        +-----------+  +-----------------+
  | batch (Spring Boot JRE,     | JDBC   | postgres  |  | artemis         |
  | Spring Batch, run on demand)+------->| :5432     |  | :61616 (no host |
  | profile "batch"             |        | volume pg |  | port by default)|
  +--------------+--------------+        +-----^-----+  +--------^--------+
                 | files volume "datasets"     | JDBC            |
                 v                             |                 |
  +-----------------------------+              |                 |
  | loader (one-shot): Flyway   +--------------+                 |
  | migrations + EBCDIC loader  |                                |
  +-----------------------------+   mq-client (tests/tools) -----+
```

- Services: `postgres`, `artemis`, `loader` (runs once, `service_completed_successfully` gates the others), `online`,
  `ui`; `batch` in a Compose profile `batch`, started per job (`docker compose run --rm batch <job> [params]`).
- Ports on the host: `ui` 8080 only by default; `postgres` and `artemis` reachable only on the Compose network
  (a `debug` profile can publish them).
- Volumes: `pgdata` (database), `datasets` (sequential files, GDG generations, reports, statements) shared by `batch`,
  `loader` and `online` (which launches the report job submitted from CORPT00C in-process, section 4); the legacy data
  files are mounted read-only into `loader`.
- Launching batch: chains and jobs from the command line with `docker compose run --rm batch <job|chain> [params]`;
  from the online service in-process (report job). What triggers chains on a calendar is open question 4: no
  scheduler component is part of the topology until it is decided.
- Health checks: `pg_isready` for postgres; Artemis readiness via its console/health endpoint or `artemis check`
  (to be confirmed for the pinned image); Spring Boot Actuator `/actuator/health` for `online`; an HTTP check for `ui`.
- From a clean clone, the intended path: `docker compose up --build` builds every image (multi-stage), applies
  migrations, loads the data and serves the UI. **Not demonstrated**: no Dockerfile or Compose file exists yet.

### 5.3 Build, test and tooling in containers

- **Build**: multi-stage Dockerfiles. Java: the Maven image builds the multi-module project and runs **unit tests
  only** (`mvn -B package`, integration tests skipped), because a Docker socket is not available to `RUN` steps of an
  image build; the runtime stage copies the jar onto the Temurin JRE image, runs as a non-root user, `HEALTHCHECK` on
  Actuator. UI: the Node image builds Angular, nginx-unprivileged serves it.
- **Tests**: integration and parity tests run in a separate Compose service `test` (profile `test`, Maven image, the
  project mounted, the host Docker socket mounted so that Testcontainers starts **real PostgreSQL and Artemis
  containers**): `docker compose --profile test run --rm test mvn -B verify`. CI runs the same command. This path is
  proposed, not verified; a rootless or remote Docker needs `DOCKER_HOST` set accordingly.
  No H2, no embedded broker in place of Artemis: ordering, `char` padding, numeric types and transactions are exactly
  what a substitute would hide.
- **Legacy reference runner**: a GnuCOBOL image built by us (proposed base: Debian with the distribution's GnuCOBOL
  package, version pinned; see 5.1) that compiles a batch program, loads its input files and records stdout and output
  files. Not built in this step: `legacyscan golden` ran here with the host's GnuCOBOL 3.2.0, which is exactly what the
  method must not depend on.
- **Analysis tools**: `legacyscan` and `inventory.py` in a `python` image (PyYAML, ripgrep installed in the image);
  SonarQube Community Build for the Java side, optional.
- **Host prerequisites**: Docker (with Compose) and Git. Exceptions: none required; Python 3 on the host is only used by
  this method's tooling (`tools/run_metrics.py`, `inventory.py`) and can also run in the analysis image.

### 5.4 Baseline pieces left out, and what has no containerized or open equivalent

Left out of the baseline, with the reason:

- **JTA / XA transaction manager**: no unit of work in the destination spans two resources. COPAUS1C's IMS + DB2 unit
  of work becomes one PostgreSQL transaction; COPAUA0C uses MQ outside syncpoint; CODATE01/COACCT01 use MQ under
  syncpoint with VSAM reads only (`COACCT01.cbl:327,347,475`). Revisit if a program is found that both writes data and
  puts a message under the same syncpoint.
- **External scheduler / Quartz**: job chains are expressed as Spring Batch flows; calendars stay outside the
  application (open question 4).
- **JPA**: Spring JDBC with explicit SQL, because ordering and flush timing matter.
- **Kubernetes manifests, cloud**: not asked.

No open, containerizable equivalent:

- **CICS** as a runtime: replaced by Spring Boot, not emulated. Consequence: there is no executable reference for
  online programs (section 7).
- **IMS DB / DL/I**: replaced by a relational model; no open IMS exists. Highest-risk row.
- **IBM MQ**: replaced by Artemis (confirmed choice). An IBM MQ developer container image exists under an IBM licence;
  it is not proposed as part of the destination, but it could serve as a reference runtime for the MQ semantics in
  tests if its licence suits the user (open question 14).
- **DFSORT, SDSF, TSO, IDCAMS, RACF**: replaced step by step (section 4).
- **TXT2PDF**: not in the tree; replacement proposed (PDFBox), parity limited to text.

## 6. Collaterals: what was tried

"Ran here" means the command ran in this folder and its output was looked at; it does not mean the capability is
validated. Defects marked **(review)** were found by the adversarial reviewer and then confirmed by the author.

| Tool | Command run | Result | Output | What it needs to work here |
| --- | --- | --- | --- | --- |
| legacyscan, unit tests | `../../.venv/bin/python -m unittest discover -s tests -v` (from `collaterals/legacyscan`) | ran and output inspected: the 3 synthetic tests pass | `pre-analysis/collaterals/legacyscan/unittest.log` | PyYAML (installed in `.venv/`) |
| legacyscan `all` (scan, partition, non-determinism, test groups) | `../../.venv/bin/python -m legacyscan all --repo ../../legacy --config configs/carddemo.yaml --out ../../pre-analysis/collaterals/legacyscan/all` | ran and output inspected; exit 0; 44 programs; 240 CICS commands (joins continuation lines, unlike `inventory.py`) | `pre-analysis/collaterals/legacyscan/all/` | (1) CSD parser misses 3 of 25 transactions (CPVS, CP00, CTTU: the block delimiter requires a leading space, `extractors/cics_csd.py`); (2) JCL `PARM` cut at the first comma, so DFSRRC00-started IMS programs and `DSN RUN PROGRAM` are not linked to jobs; JCL `COND` and in-stream control cards not kept (`extractors/jcl.py:36`, review); (3) Control-M: **15 job instances, 9 kept**: jobs keyed by name only, so CLOSEFIL, WAITSTEP, OPENFIL overwrite each other across folders; negative out-conditions, calendars and retries dropped (`extractors/controlm.py:14`, review); (4) no DL/I/IMS access in the read/write matrix; (5) `samples/` not scanned (13 JCL members); (6) reports stamped with the enclosing repository's commit `67ee18d` instead of the legacy's; (7) optional modules `in_scope: false` in the config, while the scope here is everything |
| legacyscan `golden` | `../../.venv/bin/python -m legacyscan golden --repo ../../legacy --config configs/carddemo.yaml --out ../../pre-analysis/collaterals/legacyscan/golden-run` | ran and output inspected; exit 0; CBACT02C, 52 lines; source, input and output hashes match the files | `pre-analysis/collaterals/legacyscan/golden-run/golden/CBACT02C/` | runs on the **host** GnuCOBOL (3.2.0): needs a container image; one program configured; uses the ASCII data copy; **returns 0 even when the legacy program fails** (`golden.py:95`; the program's code is only recorded, `:82`) and **ignores the configured compiler flags** (`-std=ibm` in `carddemo.yaml:88`, not passed at `golden.py:67`) (review); stderr and output datasets not captured |
| legacyscan `characterize` | positive and negative run (`RESULT.md`) | ran: identical → exit 0 `EQUAL`; one character changed inside a field → exit 1, field `CARD-EMBOSSED-NAME`. **But it accepts corrupted output** (review, confirmed by the author with its `compare()` on the same fixture): text appended to a record → no difference; a FILLER byte changed (offset 91) → no difference; exit status and stderr not compared (`charrun.py:19-20,35`) | `pre-analysis/collaterals/legacyscan/characterize-*.log` | compare record length, filler and every unmasked byte; compare completion status; `deps.json` next to the golden output (copied by hand); binary/packed records. **Not usable for parity until fixed** |

Details and exact commands: `pre-analysis/collaterals/legacyscan/RESULT.md`, `pre-analysis/commands.md`.

## 7. Tools to build

"Needed before" is the gate: what cannot be claimed or finished without the capability (or an equivalent that is
exhaustive and checked the same way). Every check must fail when the output is altered: each comes with a negative case.

| Capability | Status | Tool (existing or proposed) | Inputs | Outputs and format | How its output is checked | Needed before | Size |
| --- | --- | --- | --- | --- | --- | --- | --- |
| File and program inventory against a manifest | partly covered | `inventory.py` (ran) + a manifest checked in | `legacy/` | `inventory.json` | fixed expected totals (329 files, 44 programs, 5 `.CBL`); a test that adds or renames a file must fail | the scope can be declared complete | small |
| CICS command inventory per program | partly covered | legacyscan `deps.json` (ran: 240, joins continuation lines); `inventory.py` undercounts (207, single-line scan, `inventory.py:95`) | sources | JSON with line | the two extractors reconciled automatically; hand-written expected verbs for COACTUPC and COMEN01C (multi-line commands) | the online scope and the CICS-replacement design | small |
| COPY resolution with REPLACING | partly covered | legacyscan `copies` (no REPLACING expansion seen); external candidate: ProLeap COBOL parser (MIT), **not tried** | sources + copybooks | expanded source per program | hand-written expected expansion for `COACTUPC.cbl:3208` | codecs and translation of COACTUPC | medium |
| Program-to-program graph (CALL, XCTL, LINK, transaction → program, JCL `PARM`, `DSN RUN`, internal reader) | partly covered | legacyscan `call-graph.txt` (ran) | sources, CSD, JCL | JSON edges + text | must list 25 transactions, the 4 IMS programs under their jobs, COBTUPDT under MNTTRDB2, CORPT00C → report job, INTRDRJ1 → INTRDRJ2; fails today on the first three | partitioning (next steps) | small (fix) |
| Program-to-data read/write matrix (files, tables, segments, queues) | partly covered | legacyscan `rw-matrix.md` (VSAM via CICS and batch selects; SQL tables in `deps.json`) | sources, CSD, JCL, DBD/PSB | matrix JSON + md | expected cells written by hand for 5 programs incl. COPAUS1C (IMS write) and COPAUA0C (MQ get/put); fails today for IMS and MQ | data ownership, partitioning | medium |
| Job graph and scheduler/workflow graph | partly covered | legacyscan `jcl-steps.md`, `scheduler_jobs` (ran; loses 6 of 15 Control-M instances, `COND` and control cards) | JCL, procs, CA-7, Control-M, shell scripts | JSON | all 15 Control-M instances keyed by folder and job; CA-7 parsed; chains from `run_full_batch.sh` etc.; full `PARM`, `COND`, `SYSIN` | batch end-to-end tests; retiring the scripts | medium |
| Record layouts from copybooks (offset, length, type, scale, sign) | external candidate, not tried | cb2xml (Apache-2.0) or JRecord (either replaceable); legacyscan `field_layout` (text only) | copybooks | JSON per record | hand-computed layouts for CVACT01Y (300 bytes) and one with REDEFINES/OCCURS; record length equals IDCAMS `RECORDSIZE` | codecs, loaders, comparator | medium |
| Screen field inventory from BMS | to build | BMS macro parser (DFHMSD/DFHMDI/DFHMDF) | 21 `.bms` | JSON: map, field, row, column, length, attributes, initial value | count = 1166 `DFHMDF`; a hand-checked map (COSGN00) | UI parity | small |
| Schema extraction (DDL, DCLGEN, DBD, PSB) and IMS interchange formats | to build | DDL → PostgreSQL translator; DBD/PSB parser; three IMS file codecs (GSAM, PAUDBUNL/PAUDBLOD, HD unload) | `ddl/`, `dcl/`, `ims/`, IMS data | Flyway SQL + JSON hierarchy; decoded records | 3 tables; 2 HIDAM segments 100/200 bytes with the unique key `PAUT9CTS`; each IMS file format round-trips byte for byte | loading the IMS data | medium |
| Sources of non-determinism | partly covered | legacyscan `nondeterminism` (ran: 253 occurrences, 11 categories); no completeness test | sources | md/json/tsv | expected occurrences written by hand for 3 programs, missing and extra results reported | masks in parity comparisons | small |
| **Executable reference, batch (file-only)** | partly covered | legacyscan `golden` (ran on host for CBACT02C; returns 0 on program failure, ignores flags) → a GnuCOBOL container image + per-program cases | sources, input files | expected stdout, output files, completion status, manifest with hashes | rerun gives identical hashes; an altered input changes them; a failing program makes the runner fail unless the case declares the expected failure | batch parity | medium |
| **Executable reference, batch calling assembler, LE services or z/OS control blocks** (CBACT01C → COBDATFT, COBSWAIT → MVSWAIT, CBSTM03A → PSA/TCB/TIOT, CEE3ABD in 11 programs' error paths, CEEDAYS via CSUTLDTC) | **to build — no way exists today** (`cobc --list-system` has none of these, per the review) | GnuCOBOL-callable stubs written from the assembler source and from IBM's documentation of the LE services; CBSTM03A needs its DD-name discovery replaced in the reference run | programs, stub library | as above | each stub tested on its own against hand-written cases from the source/documentation. A stub and the Java code written from the same reading are **not independent evidence**: say so where they are the only oracle | parity of CBACT01C, COBSWAIT, CBSTM03A and every error path | medium |
| **Executable reference, batch with DB2** (COBTUPDT) | external candidate, not tried | GnuCOBOL + an `EXEC SQL` precompiler for PostgreSQL (GixSQL / esqlOC), licence to check | sources, DB | as above | as above | COBTUPDT parity | large |
| **Executable reference, online (CICS)**, including CICS + DB2 (COTRTLIC, COTRTUPC, COPAUS2C) | **to build — no way exists today** | CICS command stubs for GnuCOBOL (EXEC CICS translated to calls on a recording runtime: COMMAREA in/out, files on indexed files, maps as data), combined with the SQL precompiler path for the DB2 programs; or an open CICS emulator (none tried) | program, COMMAREA, map input, files | screen output + COMMAREA + file changes per interaction | a hand-written behaviour matrix per screen recorded from the source and reviewed; stubs tested on a tiny program | parity of 25 online programs | large |
| **Executable reference, IMS programs** | **to build — no way exists today** | DL/I stub over indexed files for GnuCOBOL, with CHKP | PSB, DBD, segments | segment state after calls, status codes | hand-written expected status sequence for CBPAUP0C, including a checkpoint | parity of the 4 IMS batch programs and the 3 IMS online programs (COPAUA0C, COPAUS0C, COPAUS1C) | large |
| **Executable reference, MQ programs** | **to build — no way exists today** | MQ API stub (MQOPEN/GET/PUT/PUT1/CLOSE) for GnuCOBOL, on top of the CICS stub; optionally the IBM MQ developer image as a semantics reference (open question 14) | messages | output messages with MQMD fields | hand-written expected reply for CODATE01, including expiry, persistence, correlation id | parity of 3 MQ programs | medium |
| **Executable reference, JCL utilities** (SORT control cards, IDCAMS REPRO, IEBGENER) | to build | utility cases run on a sort/copy implementation checked against hand-computed expected outputs (no DFSORT available) | control cards, input files | output files | hand-computed outputs for each of the 6 SORT steps (EBCDIC `CH`, `ZD`, `EDIT`) | batch chain parity | medium |
| Check of the reference against the real platform | to build | rule list (signed DISPLAY formats, uninitialized fields, collation, variable records, compiler options) applied to each golden | golden + program | report of risky fields | seeded divergences must be reported; a checklist cannot itself prove platform equivalence | trusting any golden | medium |
| Comparator and masks | **partly covered, defective** | legacyscan `characterize` (ran; accepts appended text and FILLER changes, review) | golden, actual | report JSON, exit 0/1/2 | negative cases: appended bytes, filler byte, wrong record count, wrong exit status → all must fail | any parity claim | small (fix) |
| Data loaders and round trip (EBCDIC → PostgreSQL → files) | to build | Java loader using the record layouts | EBCDIC files, layouts | tables; re-exported files | round trip byte-identical to the input; record counts; code page checked against the ASCII copies | loading data | medium |
| Fault injection, concurrency and restart tests | to build | test harness on the Java side (kill points in batch steps, MQ consumers, concurrent online updates) | destination | test reports | the failure cases listed in section 4 (`RECOVERY(NONE)`, CBTRN02C write boundaries, COPAUA0C acknowledge) | parity of failure behaviour | medium |
| Conformance checks on the destination stack | to build (next step) | Maven Enforcer, ArchUnit, a bytecode scan, an image check on Dockerfiles and resolved Compose (all replaceable) | build, images | pass/fail | each rule has a negative fixture for its escape route (section 8) | claiming conformance | small |

Order to build them, and why: (1) fix the comparator and the golden runner, because a parity result from them is
worthless today; (2) fix the graph extraction gaps (transactions, `PARM`, `DSN RUN`, Control-M instances, CICS
continuation lines), because every later partition and issue depends on a complete graph; (3) record layouts, IMS
formats and the BMS field inventory, needed by schema, loaders, comparator and UI; (4) the GnuCOBOL reference image
with per-program batch cases and the assembler/LE stubs; (5) the data loader with round trip; (6) the CICS stub runtime,
the largest and riskiest item, started in parallel because the online side has no oracle without it; DL/I and MQ stubs
after it.

## 8. Conformance rules for the next step

The next step turns this stack into deterministic tests. These rules check **technologies only**: a project could pass
all of them and still omit programs, screens, checkpoints, truncation or EBCDIC ordering. Behaviour is checked by the
acceptance gates attached to the rows of section 4 and by the manifest gate at the end of the block, kept separate on
purpose. Each rule states its check on **resolved** artefacts (the resolved Maven dependency list, the lockfile, the
fully resolved Compose configuration for every profile, image digests), the escape route it must close, and the
negative fixture that proves the check fails. `status` says where the rule comes from: `confirmed` (a point of the
confirmed preselection, section 2), `proposed` (added by this document, awaiting approval). All checks run in CI as
mandatory jobs; a check that is skipped counts as failed.

```yaml
approved:
  - id: java-lts
    status: confirmed
    technology: Java (Eclipse Temurin)
    version: "25.0.5.1+2"
    check: "maven-enforcer requireJavaVersion [25,26) and maven.compiler.release=25 in every module; no toolchains.xml pointing elsewhere; runtime images FROM eclipse-temurin:25.0.5.1_2-jre-noble@sha256:2ec98aa5... ; `java -version` inside the built image"
    escape: "Maven runs on 25 while another toolchain compiles; the deployed image uses another JRE"
    negative_fixture: "a module with maven.compiler.release=21; a Dockerfile FROM eclipse-temurin:21-jre"
  - id: spring-boot
    status: confirmed
    technology: Spring Boot (parent / BOM)
    version: "4.2.0"
    check: "resolved dependency list (mvn dependency:list -DoutputFile, all modules): every org.springframework.boot:* at 4.2.0; no <version> override of a Boot-managed artifact except the allow-listed pgjdbc override"
    escape: "a module imports another BOM or overrides a managed version; effective-pom prints fine with a wrong version"
    negative_fixture: "a module overriding spring-boot-starter-web to another version"
  - id: spring-batch
    status: confirmed
    technology: Spring Batch
    version: "6.1.0"
    check: "resolved dependency list: org.springframework.batch:* exactly 6.1.0"
    escape: "dependency:tree shows a mismatch but does not fail"
    negative_fixture: "spring-batch-core pinned to 6.0.6 in one module"
  - id: postgres
    status: confirmed
    technology: PostgreSQL server and pgjdbc driver
    version: "server 18.7 (postgres:18.7-trixie@sha256:64c8b0d3...); driver 42.7.15"
    check: "resolved Compose config: image equals the digest-pinned reference; Testcontainers image constant equals the same reference; resolved dependency list: org.postgresql:postgresql exactly 42.7.15; at test start, SELECT version() reports 18.7"
    escape: "a tag prefix admits other variants; an allow-list on coordinates accepts any driver version; tests use another image"
    negative_fixture: "compose image postgres:18-alpine; Testcontainers using postgres:17"
  - id: flyway
    status: confirmed
    technology: Flyway core + flyway-database-postgresql
    version: "12.11.0"
    check: "resolved dependency list has both artifacts at 12.11.0; an integration test asserts that flyway_schema_history has the expected migrations after `loader` ran"
    escape: "the PostgreSQL module is missing (Flyway fails at runtime only) or migrations never run"
    negative_fixture: "a build without flyway-database-postgresql; a profile with spring.flyway.enabled=false"
  - id: spring-jdbc
    status: confirmed
    technology: Spring JDBC / JdbcClient as the only data access
    version: "managed (Spring Framework 7.1.0)"
    check: "resolved dependency list; ArchUnit: classes in data-access packages use only org.springframework.jdbc.* and java.sql.*"
    escape: "the allow-list passes while code uses another access library pulled transitively"
    negative_fixture: "a repository class using a JPA EntityManager"
  - id: artemis
    status: confirmed
    technology: Apache Artemis broker and Jakarta client (spring-boot-starter-artemis)
    version: "broker apache/artemis:2.57.0@sha256:e9e3b52c... ; client org.apache.artemis:artemis-jakarta-client 2.57.0"
    check: "resolved Compose config: digest-pinned image; resolved dependency list: client exactly 2.57.0, no org.apache.activemq:artemis-* (old groupId)"
    escape: "`2.57.0*` admits other tags; the client version is not asserted; the old groupId slips in"
    negative_fixture: "client from org.apache.activemq; image apache/activemq-artemis:2.44.0"
  - id: angular
    status: confirmed
    technology: Angular
    version: "22.3.0"
    check: "ui/package-lock.json: every @angular/* resolved at exactly 22.3.0; `npm ci` with the lockfile"
    escape: "checking only the major; a range in package.json resolved differently"
    negative_fixture: "@angular/core 22.2.0 in the lockfile"
  - id: testcontainers
    status: proposed
    technology: Testcontainers (testcontainers-postgresql, Artemis support)
    version: "2.0.5"
    check: "resolved dependency list, test scope only; the CI job asserts that the integration-test count is above zero and that none was skipped"
    escape: "the dependency is present but integration tests are skipped"
    negative_fixture: "an integration test annotated @Disabled; -DskipITs in the CI command"
  - id: base-images
    status: proposed
    technology: Container images (runtime, build, tooling)
    version: "the digest-pinned references of section 5.1"
    check: "script over `docker compose config` for every profile, every Dockerfile FROM line after ARG substitution, and image constants in test code: each reference is name:tag@sha256:digest and is in the allow-list"
    escape: "ARG-substituted FROM lines, overrides, external build stages, test/helper images escape a plain line scan"
    negative_fixture: "FROM ${BASE} with BASE=debian:latest; a compose override file with an untagged image"
forbidden:
  - id: in-memory-db
    status: confirmed
    technology: H2, HSQLDB, Derby, embedded PostgreSQL substitutes
    reason: hide ordering, padding, numeric and transaction differences
    check: "maven-enforcer bannedDependencies on resolved dependencies (com.h2database:*, org.hsqldb:*, org.apache.derby:*, io.zonky.test:*); scan of packaged jars for org/h2/, org/hsqldb/ classes; no jdbc:h2/jdbc:hsqldb URL in any configuration"
    escape: "shaded or copied drivers; a substitute configured only by URL"
    negative_fixture: "a test dependency on com.h2database:h2; a test property spring.datasource.url=jdbc:h2:mem:"
  - id: embedded-broker-substitute
    status: confirmed
    technology: embedded Artemis or another broker in tests instead of the container
    reason: tests must hit the real broker
    check: "bannedDependencies org.apache.artemis:artemis-server, org.apache.artemis:artemis-jakarta-server, org.apache.activemq:* (old groupId); ArchUnit: no use of org.apache.activemq.artemis.core.server.embedded.*; spring.artemis.mode=native in all profiles"
    escape: "old groupId, shading, direct server construction, embedded mode by property"
    negative_fixture: "a test with spring.artemis.mode=embedded"
  - id: floating-point-amounts
    status: confirmed
    technology: float/double/Float/Double in domain, codecs, online and batch code; JavaScript arithmetic on amounts in the UI
    reason: COBOL decimals are exact
    check: "bytecode scan (ASM) of all production classes: no field, parameter, return or local of type F/D or java/lang/Float|Double, no float/double opcodes; allow-list limited to named non-monetary classes; UI: amounts kept as strings or a decimal library, lint rule banning arithmetic on amount fields"
    escape: "boxed types, code outside scanned packages, arithmetic in the Angular code"
    negative_fixture: "a codec returning double; a boxed Double field; a UI component summing amounts with +"
  - id: second-persistence-framework
    status: proposed
    technology: JPA/Hibernate, MyBatis, jOOQ
    reason: hide ordering and flush timing; one data access style
    check: "bannedDependencies jakarta.persistence:*, javax.persistence:*, org.hibernate*:*, org.mybatis*:*, org.jooq*:*; packaged-class scan for the same packages"
    escape: "old javax.persistence; shaded implementations"
    negative_fixture: "a dependency on javax.persistence:javax.persistence-api"
  - id: second-web-framework
    status: proposed
    technology: WebFlux, JAX-RS implementations, a second UI framework
    reason: one online stack
    check: "bannedDependencies org.springframework:spring-webflux, org.glassfish.jersey*:*, org.jboss.resteasy*:*; ui lockfile without react, vue, svelte, preact; built bundle scanned for their runtime markers"
    escape: "other coordinates; vendored browser code"
    negative_fixture: "react in ui/package-lock.json; a vendored vue.min.js under ui/src/assets"
  - id: other-brokers
    status: proposed
    technology: Kafka, RabbitMQ clients
    reason: different delivery semantics from MQ
    check: "bannedDependencies org.apache.kafka:*, com.rabbitmq:*, org.springframework.kafka:*, org.springframework.amqp:*; packaged-class scan"
    escape: "shaded clients; a bridge service outside the build"
    negative_fixture: "a dependency on spring-kafka"
  - id: unpinned-images
    status: confirmed
    technology: mutable image references (no digest, ":latest", variables left unresolved)
    reason: replicability
    check: "same script as base-images: a reference without @sha256 fails"
    escape: "a named tag accepted without a digest"
    negative_fixture: "postgres:18.7-trixie without digest"
  - id: module-boundaries
    status: proposed
    technology: dependency direction between modules
    reason: the shared module depends on nothing of ours; online and batch do not depend on each other except through the shared module and the declared batch-launch API; nothing depends on the parity-test module
    check: "script over the resolved reactor dependency graph: only allow-listed module edges; ArchUnit on bytecode for the same rule; extra-enforcer-rules banCircularDependencies"
    escape: "an unused forbidden POM dependency passes ArchUnit; an acyclic edge in the wrong direction passes the cycle check"
    negative_fixture: "shared module declaring a dependency on online"
gates:
  - id: manifest-completeness
    status: proposed
    technology: legacy manifest vs migration map
    check: "every program, copybook, map, JCL member, CSD transaction and data file in pre-analysis/inventory.json (plus the CICS commands from the reconciled extractor) is mapped to a destination artefact, a test, or an explicit exclusion with its decision reference"
    escape: "a new or renamed legacy file not listed"
    negative_fixture: "a manifest with one program removed"
```

## 9. Risks and open questions

*All sixteen questions were decided on 2026-11-28: see `decision-log.md`, rows S1 to S16, in the same order.
The text below is the question as it was asked.*

1. **Row-level counterparts not confirmed** (all rows marked N in section 4: SORT, IDCAMS, IEBGENER/IEFBR14, SDSF,
   FTP, TXT2PDF, scheduler and scripted workflows, assembler and LE services, TD queues, internal reader from batch,
   security, DB2/IMS utilities, CBSTM03A, shell scripts, other files) and the conformance rules with `status: proposed`
   (section 8). Decision: approve or change them. Who: the user. Blocks: the conformance rules for these pieces and
   the issues that implement them.
2. **IMS model** (highest risk). Decision: segment tables with a DL/I-like repository API (proposed) or JSONB per root;
   whether position-dependent GN/GNP semantics are reproduced exactly. Who: the user with the architect. Blocks: the
   authorization module (CBPAUP0C, COPAUA0C, COPAUS0C, COPAUS1C, PAUDBLOD, PAUDBUNL, DBUNLDGS).
3. **Collating order for parity**. The legacy orders keys and `SORT ... CH` fields in EBCDIC; a reference produced
   with GnuCOBOL on ASCII data orders them in ASCII. Decision: which order is the truth for parity tests, and how
   the reference is corrected. Who: the user. Blocks: every browse, sort and report test.
4. **Scheduling and calendars**. Decision: express the CA-7/Control-M chains (15 Control-M instances) and the chains
   encoded in the shell scripts as Spring Batch flows (proposed), and name the component that triggers them on a
   calendar (a scheduler container, CI, or the host's cron: each is an external component with its own credentials and
   failure handling). Who: the user. Blocks: the batch end-to-end tests and the retirement of the scripts.
5. **CEMT open/close around batch**. Dropping it changes what online users see during batch. Decision: drop
   (proposed) or reproduce with a maintenance flag. Who: the user.
6. **CBTRN01C** is run by nothing. Decision: migrate it as a job with no schedule (scope is everything) or confirm it
   as dead code. Who: the user.
7. **COCRDSEC** (transaction CDV1) is not in the tree. Decision: nothing to migrate (proposed); keep or remove the
   transaction id. Who: the user.
8. **Code page of the EBCDIC data files**: cp037 is assumed, not verified. Who: whoever owns the data; check with a
   round trip against the ASCII copies before loading. Blocks: the loader.
9. **Executable reference for online, IMS and MQ programs** does not exist. Decision: build the CICS/DL/I/MQ stub
   runtime (large), or accept a source-derived behaviour matrix reviewed adversarially as the oracle for those
   programs. The same holds for the batch programs that call assembler routines, LE services or z/OS control blocks.
   Who: the user. Blocks: parity of at least 33 programs (25 online, among them the 3 MQ programs; the 4 IMS batch
   programs; COBTUPDT, DB2; CBACT01C, COBSWAIT, CBSTM03A), plus the `CEE3ABD` error paths of 11 batch programs.
10. **Sign-on behaviour**: passwords are plain text and compared upper-cased, with no lockout, in the legacy. Decision:
    keep for parity, or hash and/or add lockout (each a recorded behaviour change). Who: the user.
11. **Order of duplicates on non-unique AIX** (3 indexes): which order the programs rely on is not verified. Who: next
    step (tests on the reference).
12. **Compiler options** of the original (TRUNC, ARITH, NUMPROC) are not in the tree; they change binary truncation
    and sign handling. Who: whoever knows the original build; otherwise documented assumption.
13. **Recovery semantics of the VSAM files**. The CICS files are defined `RECOVERY(NONE)`, so a rollback does not undo
    file writes already made (COACTUPC rewrites the account, then fails on the customer). PostgreSQL transactions would
    undo them. Decision: reproduce the non-atomic behaviour, or accept atomicity as a deliberate behaviour change and
    record it. Who: the user. Blocks: the online update programs and their failure tests.
14. **IBM MQ developer image as a semantics reference** in tests (IBM licence, not open source). Decision: allowed or
    not. Who: the user. Blocks: nothing in the destination; it affects how the MQ reference is obtained.
15. **External effects that become deviations**: FTP (perform the transfer or hand it to the platform), TXT2PDF
    (text-only parity), CEMT close/open (question 5). Decision: accept each deviation or require the original effect.
    Who: the user.
16. **Evidence of the step-2 confirmation**. The folder holds the question and the answer only as copied by this
    session (`pre-analysis/user-confirmation.md`). Decision: whether that suffices or the user confirms again. Who:
    the user.

## 10. Notes for the next steps

- legacyscan's partition (run here, perimeter = base module only) proposes contexts accounts, cards, transactions,
  users-security, branch-migration (CBEXPORT/CBIMPORT), messaging, kernel, navigation, statements-consumers
  (`pre-analysis/collaterals/legacyscan/all/partition-report.md`). The optional modules were outside its perimeter
  by config; the next step must change `in_scope` to include them.
- Programs that look hard: COACTUPC (4236 lines, the largest), COTRTLIC (2098, DB2 cursor and delete), CBSTM03A
  (`ALTER`, TIOT walking), COPAUA0C (MQ trigger + IMS), CBACT04C (interest calculation, arithmetic), CBTRN02C (posting:
  three files updated in sequence), CBPAUP0C (IMS checkpoints).
- Families of programs without an executable reference today: 25 online (CICS), the 4 IMS batch programs, COBTUPDT
  (DB2), CBACT01C (assembler COBDATFT), COBSWAIT (assembler MVSWAIT), CBSTM03A (z/OS control blocks). Programs whose
  reference can be produced now with GnuCOBOL: the other file-only batch programs in `app/cbl`, on their normal path
  only (`CEE3ABD` error paths need a stub; not verified one by one: only CBACT02C was run here).
- The two runtime zips in `samples/m2/` contain VSAM data exports (`catalog/data/*.DAT`, including 5 GDG generations
  of TRANSACT.BKUP): possible extra reference inputs, not inspected.
- Data ownership hint from the read/write matrix: ACCTDAT and CUSTDAT are rewritten by COACTUPC; TRANSACT is written by
  COBIL00C and COTRN02C online and by the batch posting.

## 11. Adversarial review

Reviewer: Codex CLI 0.172.0, model `gpt-6.1-sol`, reasoning effort high, sandbox read-only, standard input closed.
Date: 2026-11-28, 17:13:37 to 17:25:13 UTC. Tokens reported by the agent: 261533. Prompt:
`pre-analysis/review/prompt.md` (unchanged from the method's template). Full output: `pre-analysis/review/review-1.md`;
session log: `pre-analysis/review/review-1.log`.

**Verdict on the first version: NOT SOUND** (7 blocking, 19 important, 2 minor findings). Each finding was checked on
the sources before its disposition (commands in `pre-analysis/commands.md`, step 10). None was rejected. One round
only: a second, restricted round is possible only if the user asks for it (a blocking finding was accepted).

| # | Finding | Severity | Disposition | Where fixed |
| --- | --- | --- | --- | --- |
| 1 | CICS census wrong: `inventory.py` scans single lines and misses commands split after `EXEC CICS`; 240, not 207 (SYNCPOINT 16, REWRITE 5, XCTL 32...) | blocking | accepted (verified: legacyscan `deps.json` gives 240 with the same verb counts). `inventory.py` itself not changed: it belongs to the skill; its defect is recorded | 3.3, 4 (CICS rows), 7 (new row "CICS command inventory") |
| 2 | Other claims not reproducible: DFHCOMMAREA 51 not 88; `.INIT` not all zeros; 11 non-determinism categories not 14; 8 SDSF close/open + 2 NEWCOPY; online family description; 13 clusters in 14 definitions | important | accepted (each verified) | 3.2, 3.3, 3.4, 4 |
| 3 | DB2 `WITH HOLD`/`FOR UPDATE` semantics invented from comment matches | important | accepted (the 8 matches are comments and messages; cursors at `COTRTLIC.cbl:338,354` have neither clause) | 3.3, 4 (DB2 row) |
| 4 | COBSWAIT reads SYSIN in centiseconds, not a PARM of unverified unit | minor | accepted (`COBSWAIT.cbl:36`, `WAITSTEP.jcl:20,25`) | 4 (MVSWAIT, JCL rows) |
| 5 | JES internal reader from batch (INTRDRJ1 → INTRDRJ2) has no counterpart | important | accepted | 3.3, 4 (new row), 7 (graph row) |
| 6 | Some file types without disposition (pad.awk, LISTCAT, docs, diagrams) | minor | accepted | 4 (new row "Other files, disposition") |
| 7 | Retiring shell scripts would discard business orchestration | important | accepted (`run_full_batch.sh` orders whole chains) | 3.3, 4 (scheduler and shell rows), 7, 9 q.4 |
| 8 | CICS files are `RECOVERY(NONE)`; a PostgreSQL transaction changes rollback and visibility semantics | blocking | accepted for the document (verified on `CARDDEMO.CSD:2-9` and `COACTUPC.cbl:4065-4099`); **the choice is left to the user** (atomicity as a deliberate change or reproduce non-atomic behaviour) | 3.3, 4 (units of work row), 9 q.13 |
| 9 | IMS checkpoints are used (CBPAUP0C); the child's unique sequence field `PAUT9CTS,SEQ,U` is needed | blocking | accepted (verified; no XRST found) | 3.3, 4 (IMS rows), 7 |
| 10 | Three IMS interchange formats (GSAM, PAUDBUNL 206-byte child, HD unload VB) not distinguished | important | accepted | 4 (IMS GSAM row), 7 (schema row) |
| 11 | MQ reply properties omitted (non-persistent, expiry 50, message type, correlation, message id); listener container acknowledges after the listener returns | important | accepted; the message-id point recorded as a JMS deviation | 3.3, 4 (MQ row) |
| 12 | STARTBR generalised to GTEQ (COBIL00C has none); AIX counterpart contradicted its own preserve column | important | accepted (verified `COBIL00C.cbl:443-456`) | 4 (browse and AIX rows) |
| 13 | Return code vs abend conflated; container exit status cannot hold every abend code; chunk commits change failure effects | important | accepted | 4 (batch and CEE3ABD rows), 7 (fault-injection row) |
| 14 | SORT contract omits ZD and EDIT semantics | important | accepted (verified `PRTCATBL.jcl:47,56`) | 3.3, 4 (SORT row), 7 (utilities row) |
| 15 | Spring Security defaults do not preserve the sign-on contract (upper-casing, no retry counter); RACF group | important | accepted (verified `COSGN00C.cbl:130-136`) | 3.3, 4 (security row), 9 q.10 |
| 16 | FTP, PDF and calendar triggering are deviations, not preservation; topology lacks an online→batch launch path and online access to the datasets volume | important | accepted; deviations **left to the user** | 4 (JOBS, FTP, TXT2PDF, scheduler rows), 5.2, 9 q.4, q.15 |
| 17 | Not every component has a pinned image (floating Debian base, no Python tag, ripgrep, plugins unversioned) | blocking | accepted in part: every image now pinned by tag **and digest** (resolved in the registry here); ripgrep version and build plugins (Enforcer, ArchUnit, JaCoCo, SpotBugs) remain unpinned and are marked so, to be pinned in the next step; a lock manifest is produced by the first build | 5.1 |
| 18 | Version verification partial; "verified" too broad; pgjdbc does state server support | important | accepted: statuses R/D/C/X introduced, no item claimed as executed together; pgjdbc statement corrected | 5.1 |
| 19 | Clean-clone build claim unsupported; a Docker socket is not available to image build steps | important | accepted: unit tests in the image build, integration tests in a `test` Compose service; the path is marked proposed, not demonstrated | 5.2, 5.3 |
| 20 | "Covered" labels not justified (CICS inventory wrong, non-determinism without completeness test) | important | accepted: both now "partly covered"; "ran here" distinguished from "validated" | 6, 7 |
| 21 | Executable-reference gap also covers assembler (COBDATFT, MVSWAIT), z/OS control blocks (CBSTM03A), LE services, and CICS+DB2 programs | blocking | accepted | 1, 7 (new row), 9 q.9, 10 |
| 22 | Comparator accepts corrupted output (appended text, FILLER change; exit status not compared) | blocking | accepted (reproduced by the author with `compare()` on the same fixture: both return no difference) | 1, 6, 7 (comparator row, first in the build order) |
| 23 | Golden runner returns 0 after program failure and ignores the configured compiler flags | important | accepted (verified `golden.py:67,82,95`) | 6, 7 |
| 24 | Control-M extractor keeps 9 of 15 job instances; JCL COND and control cards dropped | important | accepted (15 `<JOB` elements; jobs keyed by name, `controlm.py:14`) | 3.3, 6, 7 |
| 25 | Capabilities lack enforceable prerequisites | important | accepted: column "Needed before" added; fault-injection and utility-reference rows added | 7 |
| 26 | Conformance rules are descriptions, each with an escape route | important | accepted: each rule now checks resolved artefacts and names its escape route and negative fixture | 8 |
| 27 | Rules do not enforce migration behaviour; some pieces lack rules | important | accepted: rules declared technology-only; manifest-completeness gate added; behaviour gates tied to section 4 rows | 4 (note under the table), 8 |
| 28 | User confirmation not substantiated in the folder; new prohibitions promoted to `approved`; IBM MQ container rejected on a constraint the user never set | important | accepted: question and answer copied to `pre-analysis/user-confirmation.md` (by this session, stated as such); rules carry `status: confirmed` or `proposed`; IBM MQ image rephrased and **left to the user** | 2, 5.4, 8, 9 q.14, q.16 |

What the reviewer could not check (from its output): image digests and architectures (its network was blocked; the
digests were later resolved by this session, architectures still unchecked); an assembled build; original-platform
behaviour; COCRDSEC and TXT2PDF (absent); provenance and raw version-query responses.

## Appendix: commands run

Every command that produced a number or a result in this document is in `pre-analysis/commands.md`, in order, with
its output where short. The census itself:

```bash
python3 .claude/skills/pre-analysis-2-java/scripts/inventory.py legacy --out pre-analysis/inventory.json
```
