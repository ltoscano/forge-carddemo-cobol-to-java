"""Golden-fixture generator for a COBOL batch program (GnuCOBOL `cobc`). It is run ONCE, on the legacy, and the output is versioned.
Input : config.golden.demo {program, source_glob, copybook_dirs, input_dd:{DD:{source,record_len,key_offset,key_len}}}
Output: <out>/golden/<program>/{expected.stdout, case.json, manifest.json, loader.cbl} + <out>/golden/work (binaries, do not commit)
manifest.json: sha256 of source, input, included copybooks, expected.stdout, cobc version, commands run.
If `cobc` is not installed: exits with code 2 and a message (no invented fixture)."""
import os, sys, json, glob, hashlib, shutil, subprocess

def sha(path):
    h = hashlib.sha256()
    with open(path, 'rb') as f:
        for ch in iter(lambda: f.read(1 << 16), b''): h.update(ch)
    return h.hexdigest()

LOADER = '''       IDENTIFICATION DIVISION.
       PROGRAM-ID. LOADER.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT IN-FILE ASSIGN TO INFILE
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT OUT-FILE ASSIGN TO OUTFILE
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS OUT-KEY
               FILE STATUS IS ST.
       DATA DIVISION.
       FILE SECTION.
       FD  IN-FILE.
       01  IN-REC PIC X({rl}).
       FD  OUT-FILE.
       01  OUT-REC.
{pre}           05 OUT-KEY PIC X({kl}).
           05 OUT-REST PIC X({rest}).
       WORKING-STORAGE SECTION.
       01  ST PIC XX.
       01  EOF-FLAG PIC X VALUE 'N'.
       PROCEDURE DIVISION.
           OPEN INPUT IN-FILE OUTPUT OUT-FILE
           PERFORM UNTIL EOF-FLAG = 'Y'
               READ IN-FILE AT END MOVE 'Y' TO EOF-FLAG
               NOT AT END
                   MOVE IN-REC TO OUT-REC
                   WRITE OUT-REC
                   IF ST NOT = '00' DISPLAY 'LOAD ERROR ' ST STOP RUN
               END-READ
           END-PERFORM
           CLOSE IN-FILE OUT-FILE
           STOP RUN.
'''

def run(repo, cfg, out):
    g = cfg.get('golden', {}); demo = g.get('demo')
    if not demo: print('golden: no golden.demo section in config'); return 1
    cobc = shutil.which('cobc')
    if not cobc: print('golden: cobc (GnuCOBOL) not found: install gnucobol, e.g. apt-get install gnucobol'); return 2
    ver = subprocess.run([cobc, '--version'], capture_output=True, text=True).stdout.splitlines()[0]
    base = os.path.join(out, 'golden'); case = os.path.join(base, demo['program']); work = os.path.join(base, 'work')
    os.makedirs(case, exist_ok=True); os.makedirs(work, exist_ok=True)
    src = glob.glob(os.path.join(repo, demo['source_glob']))[0]
    incs = sum([['-I', os.path.join(repo, d)] for d in demo.get('copybook_dirs', [])], [])
    cmds = []; env = dict(os.environ, LC_ALL='C')
    def sh(cmd, **kw):
        cmds.append(' '.join(cmd).replace(out, '$OUT').replace(repo, '$REPO')); r = subprocess.run(cmd, capture_output=True, text=True, env=kw.pop('env', env), **kw)
        if r.returncode != 0 and not kw.get('ok'): print(r.stdout, r.stderr)
        return r
    exe = os.path.join(work, demo['program'])
    r = sh([cobc, '-x', '-o', exe] + incs + [src]);
    if r.returncode: return 3
    inputs = {}; rundd = {}
    for dd, spec in demo['input_dd'].items():
        rl, ko, kl = spec['record_len'], spec['key_offset'], spec['key_len']
        lsrc = os.path.join(case, f'loader_{dd}.cbl')
        open(lsrc, 'w').write(LOADER.format(rl=rl, kl=kl, rest=rl - ko - kl, pre=(f'           05 OUT-PRE PIC X({ko}).\n' if ko else '')))
        lexe = os.path.join(work, f'loader_{dd}')
        if sh([cobc, '-x', '-o', lexe, lsrc]).returncode: return 3
        flat = os.path.join(repo, spec['source']); ind = os.path.join(work, f'{dd}.idx')
        for f_ in glob.glob(ind + '*'): os.remove(f_)
        e2 = dict(env, DD_INFILE=flat, DD_OUTFILE=ind)
        r = sh([lexe], env=e2)
        if r.returncode or 'LOAD ERROR' in r.stdout: print(r.stdout, r.stderr); return 4
        rundd['DD_' + dd] = ind; inputs[dd] = {'source': spec['source'], 'sha256': sha(flat), 'loader': os.path.relpath(lsrc, out)}
    r = sh([exe], env=dict(env, **rundd))
    open(os.path.join(case, 'expected.stdout'), 'w').write(r.stdout)
    incl = {}
    for d in demo.get('copybook_dirs', []):
        for f_ in sorted(glob.glob(os.path.join(repo, d, '*'))):
            if os.path.basename(f_).split('.')[0].upper() in open(src, encoding='latin-1').read().upper(): incl[os.path.relpath(f_, repo)] = sha(f_)
    case_json = dict(demo.get('case', {}), program=demo['program'], exit_code=r.returncode, stdout_lines=len(r.stdout.splitlines()))
    json.dump(case_json, open(os.path.join(case, 'case.json'), 'w'), indent=1, sort_keys=True)
    man = {'tool': 'legacyscan.golden', 'cobc': ver, 'program': demo['program'], 'source': {os.path.relpath(src, repo): sha(src)}, 'copybooks_candidates': incl, 'inputs': inputs,
           'outputs': {'expected.stdout': sha(os.path.join(case, 'expected.stdout')), 'case.json': sha(os.path.join(case, 'case.json'))},
           'commands': cmds, 'env': {'LC_ALL': 'C', **{k: os.path.basename(v) for k, v in rundd.items()}}, 'program_exit_code': r.returncode}
    json.dump(man, open(os.path.join(case, 'manifest.json'), 'w'), indent=1, sort_keys=True)
    print(f'golden: {demo["program"]} exit={r.returncode} lines={len(r.stdout.splitlines())} -> {case}')
    return 0
