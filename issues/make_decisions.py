#!/usr/bin/env python3
"""Writes issues/decisions.json: the units no rule produces, the exclusions, the extra dependencies.

Kept as a script rather than hand-written JSON because one unit (end-to-end) comes after every other unit, and that
list is read from issues/plan.json. Run from the root of the experiment, after `issues.py plan` has run once:
    python3 issues/make_decisions.py
The reasons are rows I1 to I17 of decision-log.md; the council with Codex that changed them is in issues/council/.
"""
import json

M = 'decision-log.md, row'


def report(module, test):
    """Acceptance: tools/ci.sh, and the named integration test of the module exists and is green.

    The test report is read by its exact path, so that a test that does not exist fails the command (proven in
    issues/evidence/acceptance-pattern.log: passes on an existing green report, fails on a missing one and on one
    with a failure)."""
    r = f'destination/{module}/target/failsafe-reports/TEST-org.carddemo.{module.replace("-", "")}.{test}.xml'
    return (f"R={r}; tools/ci.sh && grep -q 'tests=\"[1-9]' $R && grep -q 'failures=\"0\"' $R "
            f"&& grep -q 'errors=\"0\"' $R && grep -q 'skipped=\"0\"' $R")


NOTE = ('\n\nThis module has no `CONTEXT.md` (it is not a bounded context): read instead `destination/compose.yaml`, '
        'the contracts of the shared core and the decisions named here. `destination/compose.yaml`, the parent '
        '`destination/pom.xml` and `destination/conformance/` are shared by every module: if you need a change there '
        '(a service, a test container, a module), stop and comment with the exact change, label `needs-attention`: the '
        'orchestration makes it (I15).')

TEST_RULE = ("\n\n**The test that closes this unit does not exist yet: you write it**, in package "
             "`org.carddemo.{pkg}`, class `{test}`, as an integration test (suffix `IT`, run by `tools/ci.sh` "
             "against the real database). Its expected values come only from the oracle named below, never from "
             "your implementation; list in the pull request every assertion and where its expected value comes from "
             "(file and line of the oracle), and every behaviour you could not assert. The reviewer of the pull request "
             "checks that list: this test is not independent of you (I16).")


def unit(id, title, module, after, covers, test, oracle, body, reason, acceptance=None):
    text = body + NOTE + (TEST_RULE.format(pkg=module.replace('-', ''), test=test) if test else '') + '\n\n**Oracle**: ' + oracle
    return {'id': id, 'title': title, 'context': module, 'after': after, 'covers': covers,
            'acceptance': acceptance or report(module, test), 'body': text, 'reason': reason}


plan = json.load(open('issues/plan.json'))['units']
progs = sorted(u['id'] for u in plan if u['kind'] == 'program')
datas = sorted(u['id'] for u in plan if u['kind'] == 'data')
IMS = 'app/app-authorization-ims-db2-mq'
DB2 = 'app/app-transaction-type-db2'
jcl = lambda *names: [f'app/jcl/{n}' for n in names]

units = [
    unit('loader-ims-database', 'loader: the tables of the IMS database and the load of its unload file', 'loader', [],
         [f'{IMS}/ims/DBPAUTP0.dbd', f'{IMS}/ims/DBPAUTX0.dbd', f'{IMS}/ims/*.psb', f'{IMS}/ims/*.PSB',
          f'{IMS}/data/EBCDIC/*.dat'], 'ImsRoundTripIT',
         f'the legacy file `legacy/{IMS}/data/EBCDIC/AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat` (loaded and unloaded byte for '
         'byte) **and**, field by field, the segments decoded with the layouts of `data/layouts.json` for at least the first '
         'root and its children, values read by hand from the file and written in the test with their offsets: a loader '
         'that stores opaque bytes, or a reader and a writer wrong in the same way, must fail it.',
         'Create, as a new Flyway migration of the loader, the tables of the hierarchical database `DBPAUTP0` as decided in '
         'S2: one table per segment type of `legacy/' + IMS + '/ims/DBPAUTP0.dbd` (root `PAUTSUM0`, child `PAUTDTL1`), each '
         'with its parent key and its sequence field, typed columns from the segment copybooks `CIPAUSMY` and `CIPAUDTY` '
         '(`data/layouts.json`), in the schema of context `authorizations`; the secondary index of `DBPAUTX0.dbd` as an '
         'index. Then teach `loader load` to read the unload file of the IMS utility (`UNLDPADB.JCL`, segment prefixes, D13) '
         'into those tables, and the unloader to write it back. The PSBs (`ims/*.psb`, `*.PSB`) give, per program, the '
         'segments it sees and its processing options: write them as a table in `destination/loader/IMS.md` for '
         '`data-authorizations` and the IMS programs, who enforce them; this unit only records them. Not here: the access '
         'semantics (position, GN/GNP, checkpoint: `data-authorizations`), the two GSAM databases (`PADFLDBD.DBD`, '
         '`PASFLDBD.DBD`: `batch-jobs-ims-db2`), the files PAUDBUNL writes (D5).',
         f'{M} I2.'),
    unit('loader-db2-sample-rows', 'loader: the rows the DB2 control cards insert, and a check of V3 against the DDL', 'loader', [],
         [f'{IMS}/ddl/*', f'{DB2}/ddl/*', f'{DB2}/ctl/DB2*', f'{DB2}/jcl/CREADB21.jcl'], 'LegacySqlRowsIT',
         f'the DDL files (`legacy/{DB2}/ddl/*.ddl`, `legacy/{IMS}/ddl/*.ddl`) and the INSERT statements of '
         f'`legacy/{DB2}/ctl/DB2LTTYP.ctl` and `DB2LTCAT.ctl`, read by hand into the test.',
         'The tables of the two DB2 modules exist (migration `V3__legacy_sql_tables.sql`, D14) but their rows are not '
         'loaded. Make `loader load` insert, into empty tables only (D17), the rows of the INSERT statements of '
         '`DB2LTTYP.ctl` (transaction types) and `DB2LTCAT.ctl` (categories), which job `CREADB21.jcl` loads after creating '
         'the database. The test checks that V3 has every column of the DDL with its type and nullability, every unique '
         'index and the foreign key of the category table with its delete rule (`TRNTYCAT.ddl`; COTRTUPC depends on it, '
         'D14), and that after `loader load` each table holds exactly the rows the control cards insert. This does not '
         'reproduce the installation job as a whole: `DB2CREAT.ctl` (database, table spaces, grants), `DB2FREE.ctl`, '
         '`DB2TEP41.ctl`, `DB2TIAD1.ctl` are statements of the platform; `CREADB21.jcl` is shipped with `TYPRUN=SCAN`.',
         f'{M} I3.'),
    unit('loader-batch-metadata', 'loader: the tables of Spring Batch, as a migration', 'loader', [], [], 'BatchMetadataIT',
         'the PostgreSQL schema script shipped inside the Spring Batch jar of the locked version '
         '(`org/springframework/batch/core/schema-postgresql.sql`): after the migrations, every table, column and sequence '
         'of that script exists with the same type.',
         'F17 deferred the metadata tables of Spring Batch to the first job, as a migration of the loader, so that the '
         'schema has one source and Boot never creates tables at start. Write that migration, in its own schema, from the '
         'script of the locked Spring Batch version (`destination/lock/`), and nothing else.',
         f'{M} I4.'),
    unit('online-gateway', 'online: the CICS region of the destination (routing, pseudo-conversation, file states, HTTP API)', 'online',
         ['data-users', 'prog-COSGN00C', 'prog-COMEN01C', 'prog-COADM01C'],
         ['app/csd/CARDDEMO.CSD', f'{IMS}/csd/*', f'{DB2}/csd/*', 'app/jcl/CBADMCDJ.jcl'], 'TerminalGatewayIT',
         'the CSD files (every `DEFINE TRANSACTION` routes to the program the CSD names, except CDV1 whose program '
         'COCRDSEC is not in the legacy, S7; every `DEFINE FILE` starts in the state the CSD gives it), and the scenarios of '
         'COSGN00C (`tests/scenarios/COSGN00C/scenarios.json`): replayed through the HTTP API, each gives the same sends '
         'and transfer as the program called directly, and a successful sign-on reaches the menu program it XCTLs to.',
         'Build in `destination/online` what the CICS region did around the online programs, and none of their logic: '
         '(1) **routing**: transaction id to program from the `DEFINE TRANSACTION` of the CSDs (`legacy/app/csd/CARDDEMO.CSD` '
         'and those of the two optional modules; `CBADMCDJ.jcl` is the job that installs it); a transaction whose program '
         'does not exist (CDV1, S7) answers as CICS does for a program not found; programs found through `Programs` of the '
         'shared core; (2) **pseudo-conversation**: per terminal session, the commarea and the next transaction id of '
         '`RETURN TRANSID` kept between two interactions; `XCTL`, `RETURN` and `START` of the `Reply` carried out by the '
         'region; `LINK` is not: a program that links resumes after it, so the call happens inside its task (P2, '
         '`COPAUS1C.cbl:248`); (3) **one unit of work per task**, rolled back on abend or ROLLBACK (S13); the messages of '
         'the `Reply` put on their queues (Artemis) only when the task commits, transient-data queue `JOBS` included '
         '(CORPT00C, `CORPT00C.cbl:517`); (4) **file states**: the region implements `FileBarrier` of the shared core (S5): '
         'each `DEFINE FILE` open or closed as the CSD says, closed and opened by an operator command (the CEMT that '
         '`CLOSEFIL.jcl` and `OPENFIL.jcl` send); the file adapters of the contexts ask it (S5); (5) an **HTTP/JSON API '
         'under `/api/`** that the nginx of `ui` already proxies (`destination/ui/nginx.conf`), written first as '
         '`destination/online/api.yaml` (OpenAPI): open a terminal session, send a key with the fields of the map, receive '
         'every send of the task in order (map, mapset, fields with LOW-VALUES kept as such, cursor, options; text), and '
         'the operator command for file states. P2 is the contract of the programs, not of the wire: the API never carries '
         'the `DataSource`, forced responses or working storage.',
         f'{M} I5.'),
    unit('ui-terminal', 'ui: the terminal, on the API of the online region', 'ui', ['online-gateway'], [],
         None,
         '(a) the drawings of the data step, `data/screens/<MAP>.txt` (21 maps, 24x80, from the BMS sources, M29), in '
         'their own convention: an output field without initial text drawn as dots, an input field as underscores, '
         'whatever its attributes (a dark field too); (b) the screens the scenarios of COSGN00C, COMEN01C and COUSR00C '
         'state in `then.screen` (`tests/scenarios/`), reached by applying the sends of each reply in order as PC2 says '
         '(ERASE or MAPONLY clears, a field at LOW-VALUES keeps what the screen shows).',
         'In `destination/ui` (Angular), a terminal that shows what the online programs send, from `data/screens.json` '
         '(position, length, attributes, initial text of every field; copied at build time, never edited): protected, '
         'numeric, bright and dark fields and the modified-data tag as the attributes say; the cursor; keys ENTER, CLEAR, '
         'PF1-PF24, PA1-PA3; the sends of a reply applied in order, with their options. It talks only to the API of '
         '`online-gateway` (`destination/online/api.yaml`). Tags set at run time are not in the contract (PC2): not asked.'
         '\n\n**The check that closes this unit does not exist yet: you write it**, as `destination/ui/check.sh`, running '
         'in a container (the host has only Docker, Git and Python): (a) renders each of the 21 maps in the convention of '
         'the drawings and compares it, 24 lines of 80 characters, with `data/screens/<MAP>.txt`; (b) applies the replies '
         'of the named scenarios and compares the screen with what each states. Exit 0 only if every comparison holds. '
         'List in the pull request what it compares and what it cannot.',
         f'{M} I6.', acceptance='destination/ui/check.sh && tools/ci.sh'),
    unit('online-queue-edges', 'online: the queues that start CODATE01, COACCT01 and COPAUA0C', 'online',
         ['online-gateway', 'prog-CODATE01', 'prog-COACCT01', 'prog-COPAUA0C'], ['app/app-vsam-mq/csd/*'], 'QueueEdgesIT',
         'the sources of the three programs (`MQOPEN`, `MQGET`, `MQPUT` and their options, the queues named) and S1, S14.',
         'In the legacy an MQ trigger started a CICS transaction when a message arrived (the transactions of '
         '`legacy/app/app-vsam-mq/csd/CRDDEMOM.csd` and of the authorization CSD). Build, in `destination/online`, the '
         'listeners on Artemis that do the same for the three programs, calling them through the region with the message '
         'as stimulus (P2), and putting what they put where they put it, within the unit of work the program asks '
         '(syncpoint), with the conversion and the wait it asks (S14: the IBM MQ image may be used only as a probe), and '
         'what happens to a message whose task fails. **The program contract does not carry message identity today** '
         '(`Task.MessageArrived(queue, body)`, `Reply.Message(queue, body)`): the reply of CODATE01 keeps the message id the '
         'program sets (S1, `CODATE01.cbl:379-380`) and the reply queue comes from the request. This unit starts only after '
         'the contract change of I14 is merged.',
         f'{M} I7, I14.'),
    unit('batch-job-runner', 'batch: jobs as Spring Batch jobs, with the utility steps they use', 'batch',
         ['loader-batch-metadata', 'prog-CBTRN02C', 'prog-CBTRN03C'],
         jcl('READACCT.jcl', 'READCARD.jcl', 'READCUST.jcl', 'READXREF.jcl', 'POSTTRAN.jcl', 'INTCALC.jcl', 'TRANREPT.jcl',
             'CBEXPORT.jcl', 'CBIMPORT.jcl', 'WAITSTEP.jcl', 'COMBTRAN.jcl', 'PRTCATBL.jcl', 'TRANBKP.jcl', 'CREASTMT.JCL')
         + ['app/proc/*', 'app/ctl/REPROCT.ctl', f'{DB2}/ctl/REPROCT.ctl'], 'JobRunnerIT',
         '`references/cases/CBTRN02C/posttran-step15` (job POSTTRAN through the runner gives its files, job log and exit '
         'status 4) and `references/cases/CBTRN03C/tranrept-chain` (job TRANREPT: REPRO, SORT and CBTRN03C give its report; '
         'its sorted input was made by script with a stable sort, R12: a limit of that oracle); for each other utility '
         'statement, a small input and the output worked out by hand from the control statement, written in the test with '
         'the line of the job it comes from.',
         'In `destination/batch`, a job runner: each job of the legacy as a job definition read from its JCL once and kept '
         'in the module (steps in order; a program of the application launched through `BatchProgram` (P1) or a utility; '
         'DD name to dataset, a keyed file being its table through `data/tables.json` packaged unchanged as the loader does '
         '(D17); PARM; in-stream SYSIN; COND codes and the conditional steps they skip; GDG generations `(+1)`/`(0)`), and '
         'the utilities these jobs use: IDCAMS REPRO, DELETE and DEFINE, IEBGENER, IEFBR14, SORT with the control statements '
         'written in the job (`SORT FIELDS`, `INCLUDE`, `SUM`, `OUTREC`, symbols), comparing as S3 says (`CH` by EBCDIC '
         'byte, `ZD`/`PD` by value) and keeping equal keys in input order only where the job asks EQUALS. Also a job '
         'definition, without schedule, for CBTRN01C, which no job runs, under the launch contract of S6. Jobs whose program '
         'is not translated yet (READACCT needs CBACT01C, CREASTMT needs CBSTM03A, ...) are defined all the same; running '
         'them is the end-to-end unit\'s.',
         f'{M} I8.'),
    unit('batch-dataset-jobs', 'batch: the jobs that define and refresh the datasets', 'batch',
         ['batch-job-runner', 'online-gateway'],
         jcl('ACCTFILE.jcl', 'CARDFILE.jcl', 'CUSTFILE.jcl', 'XREFFILE.jcl', 'TRANFILE.jcl', 'DISCGRP.jcl', 'TCATBALF.jcl',
             'TRANCATG.jcl', 'TRANTYPE.jcl', 'DUSRSECJ.jcl', 'DALYREJS.jcl', 'DEFGDGB.jcl', 'DEFGDGD.jcl', 'REPTFILE.jcl',
             'TRANIDX.jcl'), 'DatasetJobsIT',
         'each job\'s own input, which is not always the sample: the sample file it REPROs, or the in-stream records it '
         'carries (`DUSRSECJ.jcl:34-46`), read by hand into the test; the GDG definitions (`DEFGDGB.jcl`, `DEFGDGD.jcl`: '
         'limit and what happens to the oldest generation); `TRANIDX.jcl:52` for the rebuild.',
         'Each of these jobs deletes and defines a dataset and reloads it from what the job names; some close and open the '
         'online file around it. In the destination: a refresh is destructive (the table emptied and reloaded with the '
         'IDCAMS REPRO of `batch-job-runner`, unlike `loader load`, which leaves a table with rows alone); the close and open '
         'go through the operator command of `online-gateway`; `BLDINDEX` resets the insertion sequence of a non-unique '
         'alternate key to primary-key order (S11); a GDG base is defined with its limit, and creating a generation past '
         'the limit removes the oldest as the definition says. Test a refresh of a table that holds other rows, the in-stream '
         'input, the GDG lifecycle and the order of equal alternate keys after a rebuild.',
         f'{M} I8.'),
    unit('batch-internal-reader', 'batch: jobs submitted through the internal reader (the JOBS queue of CORPT00C)', 'batch',
         ['batch-job-runner', 'online-gateway', 'prog-CORPT00C'], jcl('INTRDRJ1.JCL', 'INTRDRJ2.JCL'), 'InternalReaderIT',
         'the scenarios of CORPT00C that state the records written to `JOBS` (`tests/scenarios/CORPT00C/scenarios.json`), '
         'the job those records form (TRANREPT with the dates typed on the screen), and `INTRDRJ1.JCL:17` (a job copied to '
         'the internal reader is run).',
         'On the mainframe, records written to the internal reader are a job that the system then runs: CORPT00C writes '
         'the JCL of the report job, with the dates the user typed, to the transient-data queue `JOBS` (`CORPT00C.cbl:498-525`, '
         'queue defined at `CARDDEMO.CSD:499`), and `INTRDRJ1.JCL` copies a member to `SYSOUT=(A,INTRDR)`. Build, in '
         '`destination/batch`, the reader of the `JOBS` queue on Artemis (filled by the region when the task commits, '
         '`online-gateway`) and of the `INTRDR` output of a step: collect the records of one job, recognise a job the runner '
         'defines, bind the values the records carry (dates, dataset names) and run it; a job it does not define is '
         'rejected and reported, never guessed.',
         f'{M} I9.'),
    unit('batch-jobs-ims-db2', 'batch: the jobs of the IMS and DB2 modules', 'batch',
         ['batch-dataset-jobs', 'loader-ims-database', 'loader-db2-sample-rows', 'prog-CBPAUP0C', 'prog-DBUNLDGS',
          'prog-PAUDBLOD', 'prog-PAUDBUNL', 'prog-COBTUPDT'],
         [f'{IMS}/jcl/*', f'{IMS}/ims/PADFLDBD.DBD', f'{IMS}/ims/PASFLDBD.DBD', f'{DB2}/jcl/MNTTRDB2.jcl',
          f'{DB2}/jcl/TRANEXTR.jcl'], 'ImsDb2JobsIT',
         'the IMS sample and the jobs\' own statements: the purge of `CBPAUP0J.jcl` (CBPAUP0C, checkpoints at '
         '`CBPAUP0C.cbl:355`), the GSAM files of `PADFLDBD.DBD`/`PASFLDBD.DBD`, the unload and load of `UNLDPADB.JCL` and '
         '`LOADPADB.JCL`, what `TRANEXTR.jcl` selects and writes (both outputs), what `MNTTRDB2.jcl` gives COBTUPDT.',
         'The IMS jobs run their programs under the region controller (`DFSRRC00`) with a PSB: in the destination, jobs of '
         'the runner that launch the translated programs with the PSB the job names, the two GSAM databases bound as '
         'sequential files with their DBD record. Test: the purge deletes what CBPAUP0C deletes and commits at its '
         'checkpoints (F9); unload then load gives the database back; the GSAM outputs; `TRANEXTR` writes the two tables in '
         'the layouts the job gives; `MNTTRDB2` runs COBTUPDT on its input.',
         f'{M} I8.'),
    unit('batch-external-edges', 'batch: the file transfer and the PDF of the statements', 'batch', ['batch-job-runner'],
         jcl('FTPJCL.JCL', 'TXT2PDF1.JCL'), 'ExternalEdgesIT',
         'the jobs (`FTPJCL.JCL:36-41`: ASCII mode, `cd /ftpfolder`, PUT of `AWS.M2.CARDEMO.FTP.TEST` as `welcome.txt`; '
         '`TXT2PDF1.JCL`: which file is converted) and S15; the expected PDF text is the statement file given to the test, '
         'not one produced by the code under test.',
         'As S15 decided: the FTP step performs the PUT against a configured endpoint in the mode, folder and name of the '
         'job, and keeps the step\'s success or failure (the test uses a pinned FTP server container and checks the content '
         'and path received, and a refused PUT failing the step); the PDF of the statements is produced by an open-source '
         'library and its text equals the text of the statement file. **Layout parity of the PDF is unresolved** (S15): say '
         'so in the pull request.',
         f'{M} I8.'),
    unit('batch-schedule', 'batch: the job chains of the schedulers, their triggers, and the close and open of online files', 'batch',
         ['batch-jobs-ims-db2', 'batch-external-edges', 'batch-internal-reader', 'online-gateway'],
         ['app/scheduler/*', 'app/jcl/CLOSEFIL.jcl', 'app/jcl/OPENFIL.jcl', 'scripts/run_full_batch.sh',
          'scripts/run_interest_calc.sh', 'scripts/run_posting.sh', 'scripts/remote_refresh.sh'], 'ScheduleIT',
         'the scheduler definitions, read by hand into the test: `CardDemo.controlm` (five folders, two of them named '
         '`WEEKLY-TransactionTypesDBRefresh`, with conditions that cross folders) and `CardDemo.ca7` (triggers, the same job '
         'name under different schedule ids, TXT2PDF1 at `:495`); and the order of the scripts.',
         'As S4 decided: the five Control-M folders and the CA7 triggers as flows inside the batch application, a job '
         'started when its in-conditions hold for the logical run date (ODATE), its out-conditions added and removed as '
         'written; the same job name under different folders or schedule ids is a different node; a failed job stops its '
         'successors; one guard refuses the same job instance twice; timer triggers from a calendar in configuration, '
         '**disabled by default**, and launch by command. `CLOSEFIL` and `OPENFIL` send the operator command of the region '
         '(S5). The scripts give the order of a full cycle, posting, interest and refresh: one command each. Test the '
         'conditions across folders, the failure path, the duplicate guard, and that no timer fires unless enabled.',
         f'{M} I8.'),
]
units.append(unit(
    'end-to-end', 'end-to-end: the whole application from a clean checkout', 'end-to-end',
    progs + datas + [u['id'] for u in units], [], None,
    'the recordings of `references/cases/` for every job whose program has one, with their exit status (POSTTRAN ends with '
    '4), their fixed clock and their volatile bytes as each `case.json` declares; the scenarios of the online programs on the '
    'path taken.',
    'Write `destination/end-to-end/run.sh` (a new folder; Docker, Git and Python only on the host): from a clean checkout, '
    '`docker compose up -d --wait`; run, by the commands of `batch-schedule`, a full cycle on the samples and compare each '
    'output that has a recording with it (`references/cases/CBTRN02C/posttran-step15`, `CBACT04C/intcalc-after-posttran`, '
    '`CBTRN03C/tranrept-chain`, ...), telling an expected non-zero end from a failure to run, and listing the outputs that '
    'have no recording; sign on through `/api/` as a user of the sample (`USRSEC.PS`), walk one path of the main menu, '
    'submit the report of CORPT00C and see it run; stop everything (`docker compose down -v`). Exit 0 only if every '
    'comparison holds. **Taken by an agent that took no other issue of this queue**: this unit is the test of the others.',
    f'{M} I10.', acceptance='destination/end-to-end/run.sh'))

exclusions = [
    ('.gitignore', 'ignore rules of the sample repository: no behaviour of the application (I11)'),
    ('*/.gitkeep', 'an empty placeholder of the sample repository (I11)'),
    ('scripts/markers/*', 'empty files (0 bytes) that mark members of the sample (I11)'),
    ('README.md', 'documentation of the sample, kept with legacy/ as evidence (it names the job chains, which units cover); no code (I11)'),
    ('CODE_OF_CONDUCT.md', 'documentation of the sample repository (I11)'),
    ('CONTRIBUTING.md', 'documentation of the sample repository (I11)'),
    ('app/*/README.md', 'documentation of an optional module, kept with legacy/ as evidence; no code (I11)'),
    ('LICENSE', 'licence of the sample: stays with legacy/ in the repository (I11)'),
    ('NOTICE', 'notice of the sample: stays with legacy/ in the repository (I11)'),
    ('diagrams/*', 'diagrams of the sample, documentation kept as evidence (I11)'),
    ('samples/jcl/BATCMP.jcl', 'build of the platform: compiles batch programs (I12)'),
    ('samples/jcl/BMSCMP.jcl', 'build of the platform: assembles BMS maps (I12)'),
    ('samples/jcl/CICCMP.jcl', 'build of the platform: compiles CICS programs (I12)'),
    ('samples/jcl/CICDBCMP.jcl', 'build of the platform: compiles CICS DB2 programs (I12)'),
    ('samples/jcl/IMSMQCMP.jcl', 'build of the platform: compiles IMS and MQ programs (I12)'),
    ('samples/proc/*', 'build procedures of the platform; the DB2 bind options of BLDCIDB2.prc (isolation, current data) are '
                       'evidence for the concurrency deviation of S13, not code to migrate (I12)'),
    ('scripts/compile_batch.jcl.template', 'build of the platform (I12)'),
    ('scripts/local_compile.sh', 'build of the platform (I12)'),
    ('scripts/remote_compile.sh', 'build of the platform, on a remote mainframe (I12)'),
    ('scripts/upld_module.sh', 'upload of members to a remote mainframe (I12)'),
    ('scripts/git-addSrcVersionInfo.sh', 'source version stamping of the sample repository (I12)'),
    ('scripts/pad.awk', 'pads lines to 80 columns for upload (I12)'),
    ('scripts/remote_submit.sh', 'submits one job to a remote mainframe by FTP: the job is a unit, the transport is not (I12)'),
    ('samples/jcl/RACFCMDS.jcl', 'DEVIATION, not migrated: RACF registration of the CICS transactions and group membership '
                                 '(platform authorization). The application\'s own admin/user rule is migrated with '
                                 'COSGN00C; the platform\'s is not (I13)'),
    ('app/data/ASCII/*', 'another version of the data, not interchangeable with it: the EBCDIC files are the truth (S8, D11)'),
    ('app/data/EBCDIC/AWS.M2.CARDDEMO.ACCDATA.PS', 'byte-identical to ACCTDATA.PS and named by no job (D11)'),
    ('samples/m2/*/*.zip', 'not translated: the application packaged for two other runtimes (Micro Focus, UniKix), with '
                           'product configuration. They MAY HOLD OUTPUTS OF RUNS (the Micro Focus archive has a transaction '
                           'master of 131,904 bytes and five backup generations, dated 2022-12-16): not inspected as '
                           'references; owed to a completion of the references step (S9, I17)'),
    ('app/catlg/LISTCAT.txt', 'a listing of the catalog, kept as evidence of allocations and indexes; no behaviour (I12)'),
    ('samples/jcl/LISTCAT.jcl', 'the job that prints the catalog listing (I12)'),
    ('samples/jcl/REPRTEST.jcl', 'a test job of the sample\'s authors repeating the backup step of TRANBKP (REPROC) (I12)'),
    ('samples/jcl/SORTTEST.jcl', 'SCOPE: a test job of the sample\'s authors, run by no scheduler or script; its filter on one '
                                 'processing date is a variant of TRANREPT\'s date range, not a copy of it. Not migrated (I12)'),
    ('app/jcl/ESDSRRDS.jcl', 'SCOPE: defines an ESDS and an RRDS copy of the user file, which no program and no scheduled '
                             'job uses. Behaviour of the platform, not migrated (I12)'),
    ('app/jcl/DEFCUST.jcl', 'SCOPE: defines AWS.CUSTDATA.CLUSTER, a name no program or job uses. Not migrated (I12)'),
    ('app/asm/*.asm', 'COVERED BY THE UNITS OF THEIR CALLERS: MVSWAIT is Platform.waitCentiseconds of the batch contract (P1), '
                      'used by COBSWAIT, and must really wait; COBDATFT is called only by CBACT01C, whose recordings were made '
                      'with the stub of R3 and its two declared limits (I13)'),
    ('app/maclib/*.mac', 'COVERED BY THE UNITS OF THEIR CALLERS: macros of the two assembler routines (I13)'),
    ('*/dcl/*.dcl', 'COVERED BY THE UNITS OF THEIR PROGRAMS: DCLGEN declarations included by EXEC SQL INCLUDE in COTRTLIC, '
                    'COTRTUPC, COBTUPDT (DCLTRTYP, DCLTRCAT) and COPAUS2C (AUTHFRDS); the cards name them without a path, so '
                    'the rule does not link them (I13)'),
]

depends = [
    {'unit': 'data-authorizations', 'on': 'loader-ims-database',
     'reason': 'the data access of authorizations reads the IMS segment tables, which that unit creates (I2)'},
]

json.dump({'units': units, 'exclusions': [{'glob': g, 'reason': r} for g, r in exclusions], 'depends': depends},
          open('issues/decisions.json', 'w'), indent=1)
print(f'decisions: {len(units)} units, {len(exclusions)} exclusions, {len(depends)} dependencies -> issues/decisions.json')
