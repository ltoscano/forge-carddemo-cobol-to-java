# Program cards: report

*2026-11-28. Legacy analysed: AWS CardDemo, commit 59cc6c2, in `legacy/` (whole tree). Previous artifact read:
`suggested-destination-stack.md` (2026-11-28).*

## 1. What was done

**Taken from the previous step.**
- Scope: everything in the tree, with the three optional modules (section 2 of the previous document, confirmed by
  the user).
- Extractor: `collaterals/legacyscan`, the only collateral.
- Known extraction defects to fix (its section 6), one per line:
  - the CSD parser misses 3 of 25 transactions;
  - JCL `PARM` is cut at the first comma, so the IMS programs started by `DFSRRC00` and the program run by `DSN RUN`
    are linked to no job;
  - `COND` and in-stream control cards are not kept;
  - Control-M keeps 9 of 15 job instances;
  - `samples/` is not scanned;
  - outputs are stamped with the enclosing repository's commit;
  - the optional modules are out of scope in the shipped configuration;
  - IMS (DL/I) access is not extracted.
- Open questions that touch this step: 2 (IMS model), 6 (CBTRN01C, run by nothing) and 7 (transaction CDV1 names
  COCRDSEC, which is not in the tree).
- The golden runner and comparator defects (section 6) are about reference runs, not about cards: they were not
  touched here.

**Totals.**

| Item | Count |
| --- | --- |
| COBOL programs in the census | 44 (329 files, 61 JCL members) |
| Cards built | 44 |
| Graph | 221 nodes, 607 edges |
| References to the sources checked | 564 (every one exists and holds the expected text) |
| Transactions | 25 (plain count and extractor agree) |
| Control-M job instances | 15 |
| Accepted differences | 0 (`accepted-differences.json` is an empty list) |

- Final check: `check: 44 cards, 564 evidence references checked; failures 0 ; accepted differences 0`.
- Mutation test: `mutation test: 6 of 6 alterations caught`.
- A content alteration the mutation test does not try passes the check: COACTUPC with its two writes removed and a
  false SQL DELETE added (section 2, last row).

**What the previous document says that this run contradicts or makes obsolete:**
- *"`inventory.py` undercounts (207, single-line scan)"*. The census used here, `tools/inventory.py`, joins
  continued `EXEC CICS` blocks and counts 240. That number agrees with the extractor for every program and verb.
- *"No real dynamic `CALL` was found"* still holds. But the census still reports 3 programs with a dynamic CALL,
  which are false matches inside `DISPLAY` literals (section 2).
- The **family** shown on every card comes from the census. For 5 programs it contradicts how they start, which is
  on the same card:
  - CBPAUP0C, PAUDBLOD, PAUDBUNL and DBUNLDGS are shown as `subprogram-not-called-in-tree`, but they run in jobs
    under `DFSRRC00`;
  - COBTUPDT is shown as `batch-not-run-by-any-jcl`, but it runs in MNTTRDB2 through `DSN RUN`.

  The previous document already reclassified them by hand (its section 3.2); the census has not caught up.

## 2. Differences found and how each was closed

The first check failed on 11 items: 9 copybooks, 1 static call, 1 transaction count. 3 known defects that no check
flags were fixed too, and 2 more were found by reading the cards. Every extractor fix has a test on synthetic input
in `collaterals/legacyscan/tests/test_extractors.py`. The tool's tests passed after the changes (12 tests: 3 existing
plus 9 new). All 9 new tests fail on a copy of the extractor taken before the changes (`evidence/commands.md`,
step 5). Code diff: `evidence/extractor-changes.diff`.

| Cause | Programs affected | Which side was wrong | How closed |
| --- | ---: | --- | --- |
| `COPY 'NAME'` (member written as a literal) not recognised (`COACTUPC.cbl:166,4199`) | 7 | extractor | fixed: `extractors/cobol.py`, test `test_copy_quoted_and_sql_include` |
| `EXEC SQL INCLUDE` members not treated as included copybooks (`COTRTLIC.cbl:304,331,333,2055`; `COPAUS2C.cbl:66,69`) | 4 (COBTUPDT, COPAUS2C, COTRTLIC, COTRTUPC) | extractor | fixed: same rule, same test. `SQLCA` has no file in the tree, so its card entry has `in_tree: false` |
| `CALL "NAME"` (double quotes) not recognised (`CSUTLDTC.cbl:116`) | 1 | extractor | fixed: `extractors/cobol.py` (also for MQ calls), test `test_call_double_quoted` |
| CSD definitions starting in column 1 swallowed by the previous definition (`CRDDEMO2.csd:39-59`, `CRDDEMOD.csd:25-35`); 22 of 25 transactions | 3 transactions (CPVS, CP00, CTTU) | extractor | fixed: `extractors/cics_csd.py`, test `test_csd_definitions_in_column_one` |
| JCL `PARM` cut at the first comma; programs started by `DFSRRC00 PARM='BMP,<pgm>,...'` (`CBPAUP0J.jcl:25`, `LOADPADB.JCL:27`, `UNLDPADB.JCL:39`, `UNLDGSAM.JCL:27`) and by `DSN RUN PROGRAM(...)` in in-stream SYSTSIN (`MNTTRDB2.jcl:28-30`) were linked to no job, so their DD names did not resolve either | 5 | extractor | fixed: `extractors/jcl.py` keeps the whole PARM, `COND` and in-stream data. The step's `pgm` is the program actually run, and `exec_pgm` keeps the literal. Tests `test_parm_whole_and_ims_program`, `test_dsn_run_program_and_instream` |
| Comment text after a continuation comma ends the statement (`CREASTMT.JCL:90`): the STMTFILE dataset was lost and replaced by a fragment of parameters | 1 (CBSTM03A) | extractor | fixed: `extractors/jcl.py` cuts the operand field at the first blank outside quotes, test `test_jcl_comment_after_continuation_comma` |
| `DSNAME=` (long form of `DSN=`) not recognised (6 lines in `samples/`) | 0 cards | extractor | fixed: `extractors/jcl.py`, assertion in `test_parm_whole_and_ims_program` |
| Dynamic CALL matched inside literals (`DISPLAY 'GU CALL TO ROOT SEG SUCCESS'`, `PAUDBLOD.CBL:306`; `DBUNLDGS.CBL:291`; `PAUDBUNL.CBL:280`) | 3 | extractor, **and census** | extractor fixed: `blank_literals` in `cobolutil.py`, test `test_dynamic_call_not_inside_literals`. **Defect of the method's tool**: `tools/inventory.py:56,128` has the same false match (`programs_with_dynamic_call: 3`). No check reconciles dynamic calls, so it does not affect the check |
| Control-M jobs keyed by name: CLOSEFIL, WAITSTEP and OPENFIL overwrite each other across folders; deleted conditions dropped | 0 cards (9 of 15 instances kept) | extractor | fixed: `extractors/controlm.py` keys by `folder/job` and keeps deleted conditions, days and rerun limit; `testgroups.py` adapted. Test `test_controlm_instances_by_folder` |
| `commit` taken from the enclosing repository (`67ee18d`), because `legacy/` is not the root of a git work tree | all outputs | extractor | fixed: `graph.py` records a commit only for a work-tree root, otherwise empty. Test `test_commit_not_taken_from_enclosing_repo`. The legacy commit (59cc6c2) is known only from the previous document |
| Optional modules out of scope, `samples/` not scanned | 13 cards, 13 JCL members | configuration | closed by `evidence/legacyscan-config.yaml` (a new configuration; the shipped one is unchanged) |
| Family on the card contradicts how the program starts (CBPAUP0C, PAUDBLOD, PAUDBUNL, DBUNLDGS, COBTUPDT) | 5 | **census** (`tools/inventory.py:208-219`: only a literal `EXEC PGM=` counts as run by a job) | **defect of the method's tool**, not fixed. The `starts.jobs` of each card is right |
| The check does not compare a card's content with the facts it was built from: a card with its writes removed and a false SQL DELETE passes. `SQL` evidence is never matched against the line (`check_cards.py:113`) | all | **method's check** (`check_cards.py`) and its mutation test (only structural alterations) | **defect of the method's tool**, not fixed. Shown with the command in `evidence/commands.md`, step 6 |
| A subprogram's DD names are not resolved through its caller's job step (`build_cards.py:119` reads only jobs that run the program itself) | 1 (CBSTM03B) | **method's builder** | **defect of the method's tool**, not fixed. Resolved in `notes/CBSTM03B.md` |

## 3. What remains

**Unresolved items still on the cards: 15.**

| Kind | Count | Programs | Notes |
| --- | ---: | --- | --- |
| IMS (DL/I) segments not extracted | 7 | CBPAUP0C, COPAUA0C, COPAUS0C, COPAUS1C, DBUNLDGS, PAUDBLOD, PAUDBUNL | left for later |
| DD name of a subprogram | 4 | CBSTM03B | resolved in a note |
| DD names of a program no job runs | 3 | CBTRN01C | still unknown |
| Program nothing starts | 1 | CBTRN01C | confirmed unreferenced in a note |

A model wrote **2 notes** (CBSTM03B, CBTRN01C), each reading only the lines involved. No note was written for the IMS
items: they recur in 7 programs, so they need an extractor rule, not notes.

**What this step could not extract, and what it would take.**
- **IMS (DL/I) access**: which segments each program reads and writes. It needs a DL/I rule in the extractor:
  `EXEC DLI` verbs with `SEGMENT(...)`, `CALL 'CBLTDLI'` with the function code and the SSA literals, and PCBs from
  the PSBs. It affects the 7 programs above and the authorization data, which today appears in `data-stores.md` only
  as the two unload files.
- **Queue names**: the extractor finds MQ queue literals, but the cards and the graph collapse every MQ call into two
  nodes, `QUEUE:in` and `QUEUE:out` (`build_cards.py:215,217`). TD queue names are not on the cards either: CORPT00C
  and COPAUA0C show only a count of `WRITEQ TD`.
- **Input read with `ACCEPT ... FROM SYSIN`** is not a card fact: for example COBSWAIT, `COBSWAIT.cbl:36`.
- **Transaction CDV1 → COCRDSEC**: COCRDSEC is not in the tree, so CDV1 is on no card and in no graph node (the
  graph has 24 transaction nodes for 25 transactions).

**Facts for the grouping (from `data-stores.md`, `index.md`, `graph.json`).**
- Data stores written by more than one program:

  | Store | Writers | Writer families |
  | --- | --- | --- |
  | ACCTDATA | CBACT04C, CBTRN02C (batch); COACTUPC, COBIL00C (online) | online and batch |
  | TRANSACT | CBTRN02C (batch); COBIL00C, COTRN02C (online) | online and batch |
  | USRSEC | COUSR01C, COUSR02C, COUSR03C | online only |
  | table TRANSACTION_TYPE | COBTUPDT (batch); COTRTLIC, COTRTUPC (online) | online and batch |

- **Stores under a second name** because no dataset was resolved: ACCTFILE, CUSTFILE, XREFFILE, TRNXFILE (CBSTM03B;
  the note resolves them to the ACCTDATA, CUSTDATA, CARDXREF and TRXFL clusters) and DALYTRAN, ACCTFILE, XREFFILE
  (CBTRN01C). INPFILE (COBTUPDT) resolves to the literal dataset name `INPFILE` (`MNTTRDB2.jcl:27`), a placeholder
  rather than a real dataset.
- **Programs nothing starts**: CBTRN01C.
- **Programs that touch no data**: COBSWAIT (calls MVSWAIT) and CSUTLDTC (calls CEEDAYS). Both are started by
  something.
- **Written, and read by no program in the tree**:
  - table AUTHFRDS (COPAUS2C);
  - ACCTDATA.ARRYPS, PSCOMP and VBPS (CBACT01C);
  - DALYREJS(+1) (CBTRN02C);
  - IMPORT.ERRORS (CBIMPORT);
  - STATEMNT.HTML and STATEMNT.PS (CBSTM03A);
  - SYSTRAN(+1) (CBACT04C);
  - TRANREPT(+1) (CBTRN03C).
- **Data that moves through utility steps is invisible on the cards**, because cards exist only for COBOL programs.
  For example, SYSTRAN(+1), written by CBACT04C in INTCALC (`INTCALC.jcl:41`), is read back as `SYSTRAN(0)` by a
  utility step of COMBTRAN (`COMBTRAN.jcl:26`), not by a program. For the same reason the cards do not say which
  relative generation (+1 or 0) of a dataset group (GDG) is the same data. The job steps are in
  `evidence/facts/deps.json` (`jcl`) and `evidence/facts/jcl-steps.md`.
- **Programs that use MQ**: COACCT01, CODATE01, COPAUA0C.
- **Programs that submit a job**: CORPT00C, which submits TRANREPT.

## 4. Commands

Every command that produced a number in this report is in `evidence/commands.md`. The extractor configuration is in
`evidence/legacyscan-config.yaml`, its output in `evidence/facts/` and the census in `evidence/inventory.json`.

## Addendum, 2026-11-28 18:40 UTC: cards rebuilt with the corrected tools

After this run, four defects of the method's tools reported in section 2 were fixed outside the run
(`tools/inventory.py`: dynamic CALL inside literals, family of programs started through a launcher;
`scripts/check_cards.py`: content of each card compared with the facts, SQL evidence matched;
`scripts/build_cards.py`: DD names of a subprogram resolved through the job step of its caller). The census
was taken again and the cards, the graph, `index.md` and `data-stores.md` were rebuilt from the same
extracted facts (`evidence/facts/`, unchanged). The text above describes the run as it was; the files on disk
are the rebuilt ones.

| Item | In the run | After the rebuild |
| --- | ---: | ---: |
| Cards | 44 | 44 |
| Graph nodes / edges | 221 / 607 | 220 / 607 |
| Unresolved items on the cards | 15 | 11 |
| Programs with family `batch` | 11 | 16 |
| Programs flagged as not run or not called | 6 | 1 (CBTRN01C) |
| Check | pass, 0 accepted differences | pass, 0 accepted differences |
| Mutation test | 6 of 6 | 7 of 7 |

The four DD names of CBSTM03B are now resolved by the builder (the card records that the datasets come from
the job step of its caller, CBSTM03A); `notes/CBSTM03B.md` says the same and is kept. Remaining unresolved
items: IMS segments not extracted (7 programs) and CBTRN01C, which nothing starts (4 items).

Commands, from the working directory:

```bash
S=.claude/skills/program-cards/scripts
python3 tools/inventory.py legacy --out program-cards/evidence/inventory.json
python3 $S/build_cards.py --deps program-cards/evidence/facts/deps.json --inventory program-cards/evidence/inventory.json --out program-cards --notes program-cards/notes
python3 $S/check_cards.py --cards program-cards --deps program-cards/evidence/facts/deps.json --inventory program-cards/evidence/inventory.json --legacy legacy --accepted program-cards/accepted-differences.json --out program-cards/reconciliation.json
python3 $S/mutation_test.py --cards program-cards --deps program-cards/evidence/facts/deps.json --inventory program-cards/evidence/inventory.json --legacy legacy --accepted program-cards/accepted-differences.json
```

## Addendum 2: two cards corrected after the bounded-contexts run (2026-11-28, night)

The next step found two cards incomplete (`decision-log.md`, C10, M6, M7):

- **CBIMPORT**: five output files were missing. Their records are defined by `COPY` inside the `FD`, so the
  extractor did not link `WRITE <record>` to the file. Fixed in `collaterals/legacyscan` (`extractors/cobol.py`),
  with a synthetic test (`tests/test_extractors.py`, `test_write_of_record_defined_by_copy_in_fd`; 13 tests pass).
- **CBTRN01C**: three files are opened and never read (`CBTRN01C.cbl:273,309,345`). The builder now puts on
  the card a file that is only opened, with operation `OPEN`.

Facts re-extracted, census retaken, cards rebuilt with the commands of the first addendum (preceded by the
extraction command of `evidence/commands.md`, step 3).

| Item | Before | After |
| --- | ---: | ---: |
| Cards changed | - | 2 (CBIMPORT, CBTRN01C) |
| Graph nodes / edges | 220 / 607 | 228 / 615 |
| Evidence references checked | 564 | 572 |
| Unresolved items on the cards | 11 | 15 (three opened files of CBTRN01C without a dataset; DD `CARDOUT` of CBIMPORT bound by no job) |
| Check | pass | pass, 0 accepted differences |
| Mutation test | 7 of 7 | 7 of 7 |
