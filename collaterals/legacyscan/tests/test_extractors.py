"""Tests of extractor rules on small synthetic inputs (no file of a real application).
Each test fails on the extractor as it was before the rule was added.
Run: python3 -m unittest discover -s tests -v   (from the root of legacyscan)"""
import os, sys, json, tempfile, textwrap, unittest, subprocess
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from legacyscan import config as C, graph

CFG = """
name: synthetic-rules
modules:
  - {id: main, root: src, in_scope: true, dirs: {cobol: [cbl], copybook: [cpy], jcl: [jcl], csd: [csd], scheduler: [sched]}}
cobol: {extensions: [cbl], copybook_extensions: [cpy]}
"""

def w(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w').write(text if text.endswith('\n') else text + '\n')

def cob(name, proc_lines, ws_lines=()):
    head = ['       IDENTIFICATION DIVISION.', f'       PROGRAM-ID. {name}.', '       DATA DIVISION.', '       WORKING-STORAGE SECTION.']
    return '\n'.join(head + list(ws_lines) + ['       PROCEDURE DIVISION.'] + list(proc_lines) + ['           GOBACK.'])

class Rules(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        d = tempfile.mkdtemp(); cls.repo = os.path.join(d, 'repo')
        w(f'{cls.repo}/src/cpy/QUOTED.cpy', '       01  Q-REC PIC X(4).')
        w(f'{cls.repo}/src/cpy/PLAIN.cpy', '       01  P-REC PIC X(4).')
        w(f'{cls.repo}/src/cpy/TABDCL.cpy', '       01  T-REC PIC X(4).')
        w(f'{cls.repo}/src/cbl/PGMQ.cbl', cob('PGMQ', [
            "           DISPLAY 'STEP CALL FAILED'.",
            "           DISPLAY 'GU CALL TO ROOT OK'.",
            '           CALL "DATESVC" USING Q-REC.',
            "           CALL 'SUBPGM' USING P-REC.",
            '           CALL WS-TARGET USING P-REC.'],
            ["           COPY 'QUOTED'.", '           COPY PLAIN.', '           EXEC SQL', '                INCLUDE TABDCL', '           END-EXEC.',
             '           EXEC SQL INCLUDE SQLCA END-EXEC.', "       01  WS-TARGET PIC X(8)."]))
        w(f'{cls.repo}/src/cbl/FDCOPY.cbl', '\n'.join([
            '       IDENTIFICATION DIVISION.', '       PROGRAM-ID. FDCOPY.', '       ENVIRONMENT DIVISION.', '       INPUT-OUTPUT SECTION.',
            '       FILE-CONTROL.', '           SELECT OUT-FILE ASSIGN TO OUTDD', '                  ORGANIZATION IS SEQUENTIAL.',
            '       DATA DIVISION.', '       FILE SECTION.', '       FD  OUT-FILE.', '       COPY PLAIN.',
            '       WORKING-STORAGE SECTION.', '       01  WS-X PIC X.', '       PROCEDURE DIVISION.',
            '           OPEN OUTPUT OUT-FILE.', '           WRITE P-REC.', '           GOBACK.']))
        w(f'{cls.repo}/src/cbl/IMSPGM.cbl', cob('IMSPGM', ['           DISPLAY "X".']))
        w(f'{cls.repo}/src/cbl/DB2PGM.cbl', cob('DB2PGM', ['           DISPLAY "X".']))
        w(f'{cls.repo}/src/jcl/RUNIMS.jcl', textwrap.dedent("""\
            //RUNIMS   JOB
            //STEP1    EXEC PGM=DFSRRC00,
            //             PARM='BMP,IMSPGM,PSBX,,,N'
            //INFILE   DD DSN=PRD.IN.FILE,DISP=SHR
            //LONGF    DD DSNAME=PRD.LONG.FORM,DISP=SHR
            //STEP2    EXEC PGM=UTIL,PARM=(A,B,C),COND=(4,LT)
            //OUTF     DD DISP=(NEW,CATLG,DELETE),
            //         SPACE=(CYL,(1,1),RLSE), COMMENT,TEXT=(X), AFTER.THE.BLANK
            //         DSN=PRD.OUT.FILE
            //SYSIN    DD *
              SORT FIELDS=(1,4,CH,A)
            /*
            """))
        w(f'{cls.repo}/src/jcl/RUNDB2.jcl', textwrap.dedent("""\
            //RUNDB2   JOB
            //STEP1    EXEC PGM=IKJEFT01
            //SYSTSIN  DD *
              DSN SYSTEM(DBX)
                   RUN PROGRAM(DB2PGM) PLAN(PLX)
            /*
            //INPFILE  DD DSN=PRD.DB2.INPUT,DISP=SHR
            """))
        w(f'{cls.repo}/src/csd/DEFS.csd', textwrap.dedent("""\
             DEFINE TRANSACTION(TRA1) GROUP(G)
                    PROGRAM(PGMQ) TWASIZE(0)
            DEFINE TRANSACTION(TRA2) GROUP(G)
                   PROGRAM(IMSPGM) TWASIZE(0)
            DEFINE TRANSACTION(TRA3) GROUP(G)
                   PROGRAM(DB2PGM) TWASIZE(0)
            DEFINE FILE(FILEB) GROUP(G)
                   DSNAME(PRD.FILE.B)
            """))
        w(f'{cls.repo}/src/sched/S.controlm', textwrap.dedent("""\
            <DEFTABLE>
            <JOB JOBNAME="UTILJOB" MEMNAME="UTILJOB" PARENT_FOLDER="DAILY" DAYS="ALL" MAXRERUN="5">
              <OUTCOND NAME="DAILY-UTILJOB" ODATE="ODAT" SIGN="+" />
            </JOB>
            <JOB JOBNAME="UTILJOB" MEMNAME="UTILJOB" PARENT_FOLDER="WEEKLY" MAXRERUN="5">
              <INCOND NAME="WEEKLY-START" ODATE="ODAT" AND_OR="A" />
              <OUTCOND NAME="WEEKLY-START" ODATE="ODAT" SIGN="-" />
            </JOB>
            </DEFTABLE>
            """))
        cfgp = os.path.join(d, 'c.yaml'); w(cfgp, textwrap.dedent(CFG))
        cls.deps = graph.build(cls.repo, C.load(cfgp))

    def test_copy_quoted_and_sql_include(self):
        p = self.deps['programs']['PGMQ']
        self.assertEqual(p['copies'], ['PLAIN', 'QUOTED', 'SQLCA', 'TABDCL'])

    def test_call_double_quoted(self):
        self.assertEqual(self.deps['programs']['PGMQ']['calls'], ['DATESVC', 'SUBPGM'])

    def test_dynamic_call_not_inside_literals(self):
        self.assertEqual(self.deps['programs']['PGMQ']['calls_dynamic'], ['WS-TARGET'])

    def test_csd_definitions_in_column_one(self):
        self.assertEqual({t: v['program'] for t, v in self.deps['csd_transactions'].items()}, {'TRA1': 'PGMQ', 'TRA2': 'IMSPGM', 'TRA3': 'DB2PGM'})
        self.assertEqual(self.deps['csd_files'], {'FILEB': 'PRD.FILE.B'})

    def test_parm_whole_and_ims_program(self):
        s1, s2 = self.deps['jcl']['RUNIMS']['steps']
        self.assertEqual((s1['pgm'], s1['exec_pgm'], s1['parm'], s1['runs_via']), ('IMSPGM', 'DFSRRC00', 'BMP,IMSPGM,PSBX,,,N', 'DFSRRC00 PARM'))
        self.assertEqual([d['dsn'] for d in s1['dds']], ['PRD.IN.FILE', 'PRD.LONG.FORM'])   # DSNAME= is the long form of DSN=
        self.assertEqual((s2['pgm'], s2['parm'], s2['cond']), ('UTIL', '(A,B,C)', '(4,LT)'))

    def test_jcl_comment_after_continuation_comma(self):
        s2 = self.deps['jcl']['RUNIMS']['steps'][1]
        self.assertEqual([(d['dd'], d['dsn']) for d in s2['dds']], [('OUTF', 'PRD.OUT.FILE'), ('SYSIN', '*inline*')])
        self.assertEqual(s2['dds'][1]['inline'], ['  SORT FIELDS=(1,4,CH,A)'])

    def test_dsn_run_program_and_instream(self):
        st = self.deps['jcl']['RUNDB2']['steps'][0]
        self.assertEqual((st['pgm'], st['exec_pgm']), ('DB2PGM', 'IKJEFT01'))
        self.assertEqual([d['dd'] for d in st['dds']], ['SYSTSIN', 'INPFILE'])
        self.assertIn('RUN PROGRAM(DB2PGM)', ' '.join(st['dds'][0]['inline']))

    def test_controlm_instances_by_folder(self):
        j = self.deps['scheduler_jobs']
        self.assertEqual(sorted(j), ['DAILY/UTILJOB', 'WEEKLY/UTILJOB'])
        self.assertEqual(j['WEEKLY/UTILJOB']['out_deleted'], ['WEEKLY-START'])

    def test_write_of_record_defined_by_copy_in_fd(self):
        p = self.deps['programs']['FDCOPY']
        self.assertEqual(p['fd_records']['OUT-FILE'], ['P-REC'])
        self.assertIn('WRITE', p['file_io']['OUT-FILE'])

    def test_commit_not_taken_from_enclosing_repo(self):
        outer = tempfile.mkdtemp(); inner = os.path.join(outer, 'legacy'); os.makedirs(inner)
        subprocess.run(['git', 'init', '-q', outer], check=True)
        w(os.path.join(outer, 'f.txt'), 'x')
        subprocess.run(['git', '-C', outer, '-c', 'user.name=t', '-c', 'user.email=t@t', 'add', '.'], check=True)
        subprocess.run(['git', '-C', outer, '-c', 'user.name=t', '-c', 'user.email=t@t', 'commit', '-qm', 'x'], check=True)
        cfgp = os.path.join(outer, 'c.yaml'); w(cfgp, 'name: x\nmodules: [{id: m, root: ., in_scope: true, dirs: {}}]\n')
        self.assertEqual(graph.build(inner, C.load(cfgp))['commit'], '')

if __name__ == '__main__': unittest.main()
