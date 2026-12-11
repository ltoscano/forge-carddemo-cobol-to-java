"""Tests on a minimal synthetic repository generated on the fly (no data from a real repo).
Run: python3 -m unittest discover -s tests -v   (from the root of legacy-analysis)"""
import os, sys, json, tempfile, unittest, textwrap
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from legacyscan import config as C, graph, partition, nondeterminism, testgroups, charrun
from legacyscan.cobolutil import field_layout

def w(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w').write(text if text.endswith('\n') else text + '\n')   # no dedent: the COBOL is fixed format

def cob(name, body, extra_ws=''):
    # fixed format: 7 spaces of margin
    lines = ['       IDENTIFICATION DIVISION.', f'       PROGRAM-ID. {name}.', '       ENVIRONMENT DIVISION.', '       INPUT-OUTPUT SECTION.', '       FILE-CONTROL.']
    return '\n'.join(lines) + '\n' + body

CFG = """
name: synthetic
modules:
  - {id: main, root: src, in_scope: true, dirs: {cobol: [cbl], copybook: [cpy], jcl: [jcl]}}
cobol: {extensions: [cbl], copybook_extensions: [cpy]}
datasets: {prefix: 'PRD.', canon_suffix_regex: '(\\.VSAM)?$'}
partition: {labels: {FILEA: alpha, FILEB: beta}, shell: {navigation: nav, kernel: kern, consumers: cons}, messaging: {enabled: false}}
nondeterminism: {globs: ['*.cbl'], patterns: [{cat: N1-clock, regex: 'FUNCTION CURRENT-DATE'}]}
"""
PGM = """
           SELECT F ASSIGN TO {dd}
               ORGANIZATION IS INDEXED
               ACCESS MODE IS DYNAMIC
               RECORD KEY IS K
               FILE STATUS IS ST.
       DATA DIVISION.
       FILE SECTION.
       FD  F.
       01  REC.
           05 K PIC X(4).
           05 V PIC 9(3)V99.
       WORKING-STORAGE SECTION.
       01  ST PIC XX.
       PROCEDURE DIVISION.
           OPEN I-O F.
           {stmt}
           MOVE FUNCTION CURRENT-DATE TO ST.
           GOBACK.
"""

class T(unittest.TestCase):
    def setUp(self):
        self.d = tempfile.mkdtemp(); self.repo = os.path.join(self.d, 'repo'); self.out = os.path.join(self.d, 'out'); os.makedirs(self.out)
        for n, dd, stmt in [('PGMA', 'FILEA', 'WRITE REC.'), ('PGMB', 'FILEB', 'REWRITE REC.')]:
            w(f'{self.repo}/src/cbl/{n}.cbl', cob(n, PGM.format(dd=dd, stmt=stmt)))
        for n, dd in [('JOBA', 'FILEA'), ('JOBB', 'FILEB')]:
            pg = 'PGM' + n[-1]
            w(f'{self.repo}/src/jcl/{n}.jcl', f"//{n} JOB\n//S0 EXEC PGM=IDCAMS\n//SYSIN DD *\n   DEFINE CLUSTER (NAME(PRD.{dd}.VSAM) -\n   KEYS(4 0) -\n   RECORDSIZE(80 80) -\n   INDEXED)\n/*\n//S1 EXEC PGM={pg}\n//{dd} DD DSN=PRD.{dd}.VSAM,DISP=SHR\n")
        w(f'{self.d}/c.yaml', textwrap.dedent(CFG)); self.cfg = C.load(f'{self.d}/c.yaml')

    def test_pipeline(self):
        graph.run(self.repo, self.cfg, self.out); d = json.load(open(f'{self.out}/deps.json'))
        self.assertEqual(sorted(d['programs']), ['PGMA', 'PGMB'])
        partition.run(self.cfg, self.out)
        p = json.load(open(f'{self.out}/partition.json'))
        self.assertEqual({n: v['label'] for n, v in p['assignment'].items()}, {'PGMA': 'alpha', 'PGMB': 'beta'})
        nondeterminism.run(self.repo, self.cfg, self.out); testgroups.run(self.repo, self.cfg, self.out)
        self.assertTrue(os.path.exists(f'{self.out}/test-groups.json'))

    def test_determinism(self):
        import hashlib
        hs = []
        for i in (1, 2):
            o = os.path.join(self.d, f'o{i}'); os.makedirs(o); graph.run(self.repo, self.cfg, o); partition.run(self.cfg, o)
            hs.append([hashlib.sha256(open(f'{o}/{f}', 'rb').read()).hexdigest() for f in ('deps.json', 'partition.json', 'partition-report.md')])
        self.assertEqual(hs[0], hs[1])

    def test_characterize_compare(self):
        fields = [{'level': 1, 'name': 'R', 'pic': None, 'usage': None, 'redefines': None, 'occurs': None, 'line': 1},
                  {'level': 5, 'name': 'A', 'pic': 'X(3)', 'usage': None, 'redefines': None, 'occurs': None, 'line': 2},
                  {'level': 5, 'name': 'TS', 'pic': 'X(2)', 'usage': None, 'redefines': None, 'occurs': None, 'line': 3}]
        lay, tot = field_layout(fields); self.assertEqual(tot, 5)
        self.assertEqual(charrun.compare(['abc12'], ['abc99'], lay, {'TS'}), [])           # masked field
        self.assertEqual(charrun.compare(['abc12'], ['abd12'], lay, set())[0]['field'], 'A')  # real difference

if __name__ == '__main__': unittest.main()
