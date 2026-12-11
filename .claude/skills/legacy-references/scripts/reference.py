#!/usr/bin/env python3
"""Record what the legacy batch programs do, by running them, and say what the runs covered.

Usage:
  reference.py plan     --legacy <dir> --cards <program-cards dir> --stores <stores.json> --layouts <layouts.json>
                        --out <references dir>
  reference.py run      --legacy <dir> --layouts <layouts.json> --out <references dir> --image <image>
                        --case <PROGRAM>/<case> [--case ...] | --all
  reference.py coverage --legacy <dir> --out <references dir>
  reference.py selftest --legacy <dir> --stores <stores.json> --layouts <layouts.json>

plan      writes <out>/plan.json: for every batch program and subprogram of the cards, whether it can be run
          off the mainframe (no EXEC CICS, SQL or DLI, no call to a database or queue interface), its files
          (DD name, organization, record length, keys as the program declares them, layout), and the programs
          it calls that are not in the tree (each needs a stub). Nothing is run.
run       runs a case in the reference container. A case is <out>/cases/<PROGRAM>/<case>/case.json:
            {"program": "<NAME>", "origin": "legacy-data" | "constructed", "purpose": "<one line>",
             "targets": ["<lines the case is meant to reach>"],             (constructed cases)
             "inputs": {"<DD>": {"legacy": "<path under legacy>"} | {"file": "<path in the case folder>"}
                                | {"case": "<PROGRAM>/<case>", "output": "<DD>"} | {"empty": true}},
             "layouts": {"<DD>": "<key in layouts.json>" | "text"},         (overrides the plan)
             "stubs": ["<COBOL source in the case folder or under <out>/stubs>"],
             "stdin": "<file>", "env": {"COB_CURRENT_DATE": "..."}, "expect_exit": 0,
             "parm": "<the PARM of the job step>",
             "as_is": {"<DD>": "<why this file is kept as the runtime writes it>"},
             "prepare": {"script": "<script in the case folder>", "after": ["<PROGRAM>/<case>", ...]},
             "volatile": {"<DD>": [{"field": "<name>", "offset": n, "length": n, "why": "..."}]}}
          A DD that is not among the inputs does not exist when the program starts. volatile names the bytes
          of an output record that legitimately change from run to run (a clock finer than the runtime can
          fix): they are left out when the two runs are compared, and listed in result.json so that whoever
          compares against this reference leaves them out too. Everything else must be identical.
          parm: for a program that receives the job's PARM (PROCEDURE DIVISION USING), a small driver is
          generated that calls it with what the platform passes: a binary halfword with the length, then
          the text. as_is: a file the plan reports as not handled (variable-length records) is refused
          unless the case accepts it; it is then copied untranslated, as the reference runtime writes it,
          and marked so in result.json: its bytes are not what the original platform writes.
          prepare: a script that makes the inputs of the case from the outputs of other cases; with --all
          it is run again, after those cases, every time, so the inputs are never stale. A case that
          takes a "file" from the folder of another case runs after that case.
          origin is "legacy-data" only if every input is taken unchanged from the legacy tree, directly or
          through the outputs of other legacy-data cases. Input files are in the code page of the legacy
          (EBCDIC); they are translated for the run and the outputs translated back, field by field: packed
          and binary bytes are never touched (ranges from the layouts). The program is compiled with tracing
          and run twice; the case fails if it does not compile, if the exit status is not the expected one,
          or if the two runs differ. Written to the case folder: outputs/<DD> (EBCDIC), sysout.txt,
          result.json (hashes, counts, compiler options, image), coverage.json (statements run, of all).
coverage  reads the coverage of every case and writes, under <out>:
            legacy-coverage.md / .json    what the cases made only of legacy data cover, program by program
            missing-coverage.md / .json   every statement those cases do not reach: covered by a constructed
                                          case (named), or not covered, with the reason given in
                                          not-covered.json: {"<PROGRAM>": [{"lines": "120-131", "reason": "..."}, {"statement": "<regex>", "reason": "..."},
                                          {"lines": "all", "reason": "<why the program has no case>"}],
                                          "*": [{"first_statement": "<regex>", "reason": "..."}]}  (a class of
                                          gaps in every program, told by the first statement of the gap,
                                          or with "statement" by each statement on its own line);
                                          and every program without a reference by execution, with the reason
          Exit 1 if a statement is neither covered nor explained, or a program has neither a case nor a reason.
selftest  translates every sample file of the stores to the run code page and back: must be byte-identical.

Statements are counted from the compiler's own list (the comments of the generated C), not from a reading of
the source by this script; a statement counts as run when the trace of a run names its line.
Standard library only; the host needs Docker.
"""
import argparse
import glob
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys

OPTS = '-std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC'
NOT_STATEMENTS = {'Entry', 'Paragraph', 'Section', 'UNTIL', 'WHEN', 'VARYING', 'AFTER', 'last'}
# cp037 <-> the single-byte page of the run (ISO 8859-1), one to one; X'FF' is kept as X'FF' on both sides so
# that HIGH-VALUES written by a program is HIGH-VALUES in the file (cp037 would give X'DF'), and the two
# characters involved are exchanged to keep the table one to one
E2N = bytearray(bytes(range(256)).decode('cp037').encode('latin-1'))
_i = E2N.index(0xFF); E2N[_i], E2N[0xFF] = E2N[0xFF], 0xFF
E2N = bytes(E2N)
N2E = bytes(E2N.index(i) for i in range(256))


def sha(b):
    return hashlib.sha256(b).hexdigest()


def raw_ranges(layout, layouts, rec=None, disc=None):
    if layout in (None, 'text'):
        return []
    L = layouts[layout]
    raw = [tuple(r) for r in L['raw']]
    if disc and rec is not None:
        f = next(x for x in L['elements'] if x['name'] == disc['field'])
        red = next((x for x in L['redefines'] if x['name'] == disc['values'].get(rec[f['offset']:f['offset'] + f['length']].decode('cp037'))), None)
        if red:
            lo, hi = red['offset'], red['offset'] + red['length']
            raw = [r for r in raw if not lo <= r[0] < hi] + [tuple(r) for r in red['raw']]
    return raw


def translate(data, n, table, layout, layouts, disc=None, to_native=True):
    """Translate fixed-length records, leaving the raw ranges of each record as they are."""
    if not n or layout in (None, 'text') or not layouts[layout]['raw'] and not disc:
        return data.translate(table)
    out = bytearray()
    for i in range(0, len(data), n):
        rec = data[i:i + n]
        t = bytearray(rec.translate(table))
        # the discriminator is read from the EBCDIC bytes: the input on the way in, the result on the way back
        for off, ln in raw_ranges(layout, layouts, rec if to_native else bytes(t), disc):
            t[off:off + ln] = rec[off:off + ln]
        out += t
    return bytes(out)


def find_dirs(legacy, exts):
    return sorted({r for r, _, fs in os.walk(legacy) for f in fs if f.rsplit('.', 1)[-1].lower() in exts})


def code(path):
    out = []
    for l in open(path, encoding='latin-1').read().split('\n'):
        l = l.rstrip('\r')
        out.append('' if len(l) > 6 and l[6] in '*/' else l[7:72])
    return '\n'.join(out)


# ---------------------------------------------------------------- plan
def plan(a):
    lay = json.load(open(a.layouts))['records']
    stores = [s for s in json.load(open(a.stores))['stores'] if s.get('kind') == 'file']
    progs = {}
    for f in sorted(glob.glob(os.path.join(a.cards, 'cards', '*.json'))):
        c = json.load(open(f))
        if not (c['family'].startswith('batch') or c['family'] == 'subprogram'):
            continue
        src = code(os.path.join(a.legacy, c['path'])).upper()
        why = []
        for k, rx in (('EXEC CICS', r'EXEC\s+CICS'), ('EXEC SQL', r'EXEC\s+SQL'), ('EXEC DLI', r'EXEC\s+DLI'),
                      ('call to a database or queue interface', r"CALL\s+'(CBLTDLI|AIBTDLI|CEETDLI|MQ[A-Z0-9]+)'")):
            if re.search(rx, src):
                why.append(k)
        fc = re.search(r'FILE-CONTROL\s*\.(.*?)(?:I-O-CONTROL|DATA\s+DIVISION)', src, re.S)
        files = []
        for m in re.finditer(r'SELECT\s+(?:OPTIONAL\s+)?(\S+)\s+ASSIGN\s+(?:TO\s+)?([^\s.]+)(.*?)\.(?=\s)', (fc.group(1) if fc else '') + ' ', re.S):
            fd, dd, body = m.group(1), m.group(2).strip("'\"").split('-')[-1], m.group(3)
            org = 'INDEXED' if re.search(r'ORGANIZATION\s+(IS\s+)?INDEXED', body) else 'RELATIVE' if 'RELATIVE' in body else 'SEQUENTIAL'
            recs = sorted(k for k, r in lay.items() if f"{c['program']}:{fd}" in r.get('used_as_fd_record_in', []))
            n = max((lay[k]['length'] for k in recs), default=None)
            f_ = {'dd': dd, 'fd': fd, 'organization': org, 'record_length': n, 'fd_records': recs, 'keys': [], 'problems': []}
            fdtxt = re.search(r'\bFD\s+' + re.escape(fd) + r'\b(.*?)\.\s', src, re.S)
            if any('depending_on' in lay[k]['flags'] for k in recs) or len({lay[k]['length'] for k in recs}) > 1 or \
                    fdtxt and re.search(r'VARYING|RECORDING\s+MODE\s+(IS\s+)?V\b', fdtxt.group(1)):
                f_['problems'].append('variable-length records')
            for kind, rx in (('primary', r'(?<!ALTERNATE\s)RECORD\s+KEY\s+(?:IS\s+)?(\S+)'), ('alternate', r'ALTERNATE\s+RECORD\s+KEY\s+(?:IS\s+)?(\S+)(\s+WITH\s+DUPLICATES)?')):
                for k in re.finditer(rx, re.sub(r'ALTERNATE\s+RECORD', 'ALTERNATE RECORD', body)):
                    if kind == 'primary' and body[max(0, k.start() - 10):k.start()].rstrip().endswith('ALTERNATE'):
                        continue
                    fld = next((x for r in recs for x in lay[r]['fields'] if x['name'] == k.group(1)), None)
                    if fld:
                        f_['keys'].append({'kind': kind, 'field': k.group(1), 'offset': fld['offset'], 'length': fld['length'] * fld['occurs'],
                                           'duplicates': kind == 'alternate' and bool(k.group(2))})
                    else:
                        f_['problems'].append(f'key {k.group(1)} not found in the records of the FD')
            st = next((s for s in stores if dd in s['names'] and c['program'] in s['writers'] + s['readers']), None)
            card = next((d for d in c['inputs']['data'] + c['outputs']['data'] if d['store'] == dd), {})
            f_.update(entity=st['entity'] if st else None, layout=st.get('layout') if st else None,
                      discriminator=st.get('discriminator') if st else None, sample=st.get('sample') if st else None,
                      open_modes=card.get('open_modes', []))
            if org == 'INDEXED' and not any(k['kind'] == 'primary' for k in f_['keys']):
                f_['problems'].append('no primary key found')
            files.append(f_)
        calls = sorted({t['target'] for t in c['control']['calls'] if not t['in_tree']})
        progs[c['program']] = {'path': c['path'], 'family': c['family'], 'jobs': c['starts']['jobs'],
                               'executable': not why, 'not_executable_because': why, 'files': files,
                               'calls_in_tree': sorted({t['target'] for t in c['control']['calls'] if t['in_tree']}),
                               'calls_needing_a_stub': calls, 'uses_parm': bool(re.search(r'PROCEDURE\s+DIVISION\s+USING', src))}
    os.makedirs(a.out, exist_ok=True)
    with open(os.path.join(a.out, 'plan.json'), 'w') as f:
        f.write(json.dumps({'compiler_options': OPTS, 'programs': progs}, indent=1) + '\n')
    ex = [p for p, v in progs.items() if v['executable']]
    print(f"plan: {len(progs)} batch programs and subprograms; {len(ex)} can be run off the mainframe, {len(progs) - len(ex)} cannot; "
          f"{sum(1 for p in ex if progs[p]['calls_needing_a_stub'])} need a stub; "
          f"{sum(1 for p in ex for f in progs[p]['files'] if f['problems'])} files with a problem -> {a.out}/plan.json")
    for p, v in progs.items():
        if not v['executable']:
            print(f"  NOT EXECUTABLE {p}: {', '.join(v['not_executable_because'])}")
        elif v['calls_needing_a_stub'] or any(f['problems'] for f in v['files']):
            print(f"  ATTENTION {p}: " + '; '.join(([f"stubs for {', '.join(v['calls_needing_a_stub'])}"] if v['calls_needing_a_stub'] else []) +
                                                [f"{f['dd']}: {', '.join(f['problems'])}" for f in v['files'] if f['problems']]))
    return 0


# ---------------------------------------------------------------- run
def utility(name, n, keys, load):
    """A COBOL program that copies a sequential file into an indexed one (load) or back, with the given keys."""
    cuts = sorted({0, n} | {k['offset'] for k in keys} | {k['offset'] + k['length'] for k in keys})
    fields = []
    for lo, hi in zip(cuts, cuts[1:]):
        k = next((i for i, x in enumerate(keys) if x['offset'] == lo and x['offset'] + x['length'] == hi), None)
        fields.append(f"           05 {'K' + str(k) if k is not None else 'FILLER'} PIC X({hi - lo}).")
    if any(not any(f'05 K{i} ' in f for f in fields) for i in range(len(keys))):
        return None                                   # overlapping keys: not handled
    alt = ''.join(f"\n                  ALTERNATE RECORD KEY IS K{i}{' WITH DUPLICATES' if k['duplicates'] else ''}"
                  for i, k in enumerate(keys) if k['kind'] == 'alternate')
    prim = next(i for i, k in enumerate(keys) if k['kind'] == 'primary')
    src, dst = ('S', 'I') if load else ('I', 'S')
    return f"""       IDENTIFICATION DIVISION.
       PROGRAM-ID. {name}.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT S-FILE ASSIGN TO SEQFILE
                  ORGANIZATION IS SEQUENTIAL FILE STATUS IS ST-S.
           SELECT I-FILE ASSIGN TO IDXFILE
                  ORGANIZATION IS INDEXED ACCESS MODE IS SEQUENTIAL
                  RECORD KEY IS K{prim}{alt}
                  FILE STATUS IS ST-I.
       DATA DIVISION.
       FILE SECTION.
       FD  S-FILE RECORD CONTAINS {n} CHARACTERS.
       01  S-REC PIC X({n}).
       FD  I-FILE.
       01  I-REC.
{chr(10).join(fields)}
       WORKING-STORAGE SECTION.
       01  ST-S PIC XX.
       01  ST-I PIC XX.
       PROCEDURE DIVISION.
           OPEN INPUT {src}-FILE OUTPUT {dst}-FILE
           IF ST-S NOT = '00' OR ST-I NOT = '00'
              DISPLAY '{name} OPEN ' ST-S ' ' ST-I
              MOVE 12 TO RETURN-CODE
              STOP RUN
           END-IF
           PERFORM UNTIL ST-{src} NOT = '00'
              READ {src}-FILE
                AT END CONTINUE
                NOT AT END
                   WRITE {dst}-REC FROM {src}-REC
                   IF ST-{dst} NOT = '00'
                      DISPLAY '{name} WRITE ' ST-{dst}
                      MOVE 12 TO RETURN-CODE
                      STOP RUN
                   END-IF
              END-READ
           END-PERFORM
           CLOSE S-FILE I-FILE
           STOP RUN.
"""


def resolve_input(spec, a, case_dir):
    if 'legacy' in spec:
        return open(os.path.join(a.legacy, spec['legacy']), 'rb').read()
    if 'file' in spec:
        return open(os.path.join(case_dir, spec['file']), 'rb').read()
    if 'case' in spec:
        p = os.path.join(a.out, 'cases', spec['case'], 'outputs', spec['output'])
        if not os.path.exists(p):
            sys.exit(f"run: input from case {spec['case']} output {spec['output']}: not there, run that case first")
        return open(p, 'rb').read()
    return b''


def only_legacy(case, a, seen=()):
    for dd, spec in case.get('inputs', {}).items():
        if 'file' in spec:
            return False
        if 'case' in spec:
            if spec['case'] in seen:
                return False
            other = json.load(open(os.path.join(a.out, 'cases', spec['case'], 'case.json')))
            if other.get('origin') != 'legacy-data' or not only_legacy(other, a, seen + (spec['case'],)):
                return False
    return True


def run_case(a, name, P, lay):
    case_dir = os.path.join(a.out, 'cases', name)
    case = json.load(open(os.path.join(case_dir, 'case.json')))
    prog = case['program']
    if prog not in P or not P[prog]['executable']:
        print(f'run: {name}: {prog} is not in the plan as executable'); return False
    if case.get('origin') == 'legacy-data' and not only_legacy(case, a):
        print(f'run: {name}: origin is legacy-data but an input is not taken unchanged from the legacy tree'); return False
    pl = P[prog]
    if case.get('prepare'):
        r = subprocess.run([sys.executable, os.path.join(case_dir, case['prepare']['script'])], stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        if r.returncode != 0:
            print(f"run: {name}: the script that prepares its inputs failed: {r.stdout.decode('utf-8', 'replace')[-300:]}"); return False
    work = os.path.join(a.out, '.work', name.replace('/', '_'))
    shutil.rmtree(work, ignore_errors=True)
    os.makedirs(os.path.join(work, 'src')); os.makedirs(os.path.join(work, 'in')); os.makedirs(os.path.join(work, 'cpy'))
    for d in find_dirs(a.legacy, {'cpy'}):
        for f in os.listdir(d):
            if f.rsplit('.', 1)[-1].lower() == 'cpy' and not os.path.exists(os.path.join(work, 'cpy', f)):
                shutil.copy(os.path.join(d, f), os.path.join(work, 'cpy', f))
    sources = [pl['path']] + [P[c]['path'] for c in pl['calls_in_tree'] if c in P]
    names = []
    for s in sources:
        shutil.copy(os.path.join(a.legacy, s), os.path.join(work, 'src', os.path.basename(s))); names.append(os.path.basename(s))
    for s in case.get('stubs', []):
        p = os.path.join(case_dir, s) if os.path.exists(os.path.join(case_dir, s)) else os.path.join(a.out, s)
        shutil.copy(p, os.path.join(work, 'src', os.path.basename(s))); names.append(os.path.basename(s))
    env, pre, post, files = dict(case.get('env', {})), [], [], {}
    for f in pl['files']:
        dd, n = f['dd'], f['record_length']
        layout = case.get('layouts', {}).get(dd, f['layout'])
        files[dd] = dict(f, layout=layout)
        spec = case.get('inputs', {}).get(dd)
        raw_file = dd in case.get('as_is', {})
        files[dd]['as_is'] = raw_file
        if (f['problems'] or not n) and not raw_file:
            print(f"run: {name}: file {dd}: {', '.join(f['problems']) or 'no record length'}: not handled, decide what to do (\"as_is\" in the case keeps it untranslated)"); return False
        if raw_file:
            if spec is not None or f['organization'] == 'INDEXED':
                print(f'run: {name}: file {dd}: as_is is for sequential outputs only'); return False
            env[dd] = f'/tmp/run/{dd}'
            post.append(f'if [ -e /tmp/run/{dd} ]; then cp /tmp/run/{dd} /w/out$R/{dd}; fi')
            continue
        if layout is None:
            print(f'run: {name}: file {dd}: no layout decided (give one in the stores decisions, or "text" in the case)'); return False
        data = None
        if spec is not None:
            raw = resolve_input(spec, a, case_dir)
            if len(raw) % n:
                print(f'run: {name}: input {dd}: {len(raw)} bytes is not a whole number of records of {n}'); return False
            data = translate(raw, n, E2N, layout, lay, f.get('discriminator'), True)
        env[dd] = f'/tmp/run/{dd}'
        if f['organization'] == 'INDEXED':
            u = utility('UTLLOAD', n, f['keys'], True), utility('UTLUNLD', n, f['keys'], False)
            if not u[0]:
                print(f'run: {name}: file {dd}: overlapping keys, not handled'); return False
            open(os.path.join(work, 'src', f'L_{dd}.cbl'), 'w').write(u[0]); open(os.path.join(work, 'src', f'U_{dd}.cbl'), 'w').write(u[1])
            pre.append(f'cobc -x {OPTS} -o L_{dd} /w/src/L_{dd}.cbl 2>>/w/compile.log && cobc -x {OPTS} -o U_{dd} /w/src/U_{dd}.cbl 2>>/w/compile.log || exit 90')
            if data is not None:                    # a file that is not among the inputs does not exist for the run
                open(os.path.join(work, 'in', dd), 'wb').write(data)
                pre.append(f'SEQFILE=/w/in/{dd} IDXFILE=/tmp/run/{dd} ./L_{dd} || exit 91')
            post.append(f'if [ -e /tmp/run/{dd} ]; then IDXFILE=/tmp/run/{dd} SEQFILE=/w/out$R/{dd} ./U_{dd} || exit 92; fi')
        else:
            if data is not None:
                open(os.path.join(work, 'in', dd), 'wb').write(data)
                pre.append(f'cp /w/in/{dd} /tmp/run/{dd}')
            post.append(f'if [ -e /tmp/run/{dd} ]; then cp /tmp/run/{dd} /w/out$R/{dd}; fi')
    if case.get('stdin'):
        shutil.copy(os.path.join(case_dir, case['stdin']), os.path.join(work, 'stdin'))
    main = names[0]
    if pl['uses_parm']:
        if 'parm' not in case:
            print(f'run: {name}: {prog} receives the PARM of its job step: give "parm" in the case (an empty string for none)'); return False
        t = case['parm']
        lit = ("'" + t.replace("'", "''") + "'") if t else 'SPACE'
        open(os.path.join(work, 'src', 'ZZDRIVER.cbl'), 'w').write(f"""       IDENTIFICATION DIVISION.
       PROGRAM-ID. ZZDRIVER.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  JOB-PARM.
           05 PARM-LEN  PIC S9(4) COMP VALUE {len(t)}.
           05 PARM-TEXT PIC X(100) VALUE
              {lit}.
       PROCEDURE DIVISION.
           CALL '{prog}' USING JOB-PARM
           STOP RUN.
""")
        names.insert(0, 'ZZDRIVER.cbl')
    exports = '\n'.join(f"export {k}='{v}'" for k, v in sorted(env.items()))
    script = f"""#!/bin/sh
# generated by reference.py for case {name}
cd /tmp && mkdir -p build && cd build
cobc --version | head -1 > /w/cobc-version.txt
cobc -x {OPTS} -ftraceall -I /w/cpy -o prog {' '.join('/w/src/' + n for n in names)} > /w/compile.log 2>&1 || exit 93
cobc -C {OPTS} -ftraceall -I /w/cpy -o prog.c /w/src/{main} >> /w/compile.log 2>&1
for s in {' '.join('/w/src/' + n for n in names)}; do
  cobc -C {OPTS} -ftraceall -I /w/cpy -o stmts.c $s 2>/dev/null && grep -o '/\\* Line: [0-9]* *: [^:]*: [^ ]* \\*/' stmts.c
done > /w/statements.txt
{exports}
for R in 1 2; do
  rm -rf /tmp/run && mkdir -p /tmp/run /w/out$R
{chr(10).join('  ' + l for p in pre for l in p.split(chr(10)))}
  COB_SET_TRACE=Y COB_TRACE_FILE=/w/trace$R.txt ./prog {'< /w/stdin' if case.get('stdin') else '< /dev/null'} > /w/sysout$R.txt 2> /w/syserr$R.txt
  echo $? > /w/exit$R.txt
{chr(10).join('  ' + l for l in post)}
done
exit 0
"""
    open(os.path.join(work, 'run.sh'), 'w').write(script)
    p = subprocess.run(['docker', 'run', '--rm', '--network', 'none', '-v', f'{os.path.abspath(work)}:/w', '--entrypoint', 'sh', a.image, '/w/run.sh'],
                       stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=1800)
    log = open(os.path.join(work, 'compile.log'), encoding='latin-1').read() if os.path.exists(os.path.join(work, 'compile.log')) else ''
    if p.returncode != 0:
        errs = [l for l in log.split('\n') if 'error' in l.lower()][:6]
        print(f"run: {name}: FAILED in the container (exit {p.returncode}: 90 utility compile, 91 load, 92 unload, 93 program compile)\n  " + '\n  '.join(errs or [p.stdout.decode('utf-8', 'replace')[-400:]]))
        return False
    rd = lambda f: open(os.path.join(work, f), 'rb').read() if os.path.exists(os.path.join(work, f)) else b''
    rc = [int(rd(f'exit{r}.txt').strip() or -1) for r in (1, 2)]
    outs = [{f: rd(os.path.join(f'out{r}', f)) for f in sorted(os.listdir(os.path.join(work, f'out{r}')))} for r in (1, 2)]
    vol = case.get('volatile', {})

    def masked(dd, data):
        b, n = bytearray(data), files[dd]['record_length'] if dd in files else 0
        for v in vol.get(dd, []):
            for i in range(0, len(b), n or len(b) or 1):
                b[i + v['offset']:i + v['offset'] + v['length']] = b'\0' * v['length']
        return bytes(b)

    differ = []
    for dd in sorted(set(outs[0]) | set(outs[1])):
        x, y = masked(dd, outs[0].get(dd, b'')), masked(dd, outs[1].get(dd, b''))
        if x != y:
            n = files[dd]['record_length'] or 1
            offs = sorted({i % n for i in range(min(len(x), len(y))) if x[i] != y[i]})
            differ.append(f"{dd} (offsets in the record: {', '.join(map(str, offs[:12]))}{' ...' if len(offs) > 12 else ''}{'; lengths differ' if len(x) != len(y) else ''})")
    if rd('sysout1.txt') != rd('sysout2.txt'):
        differ.append('sysout')
    if rc[0] != rc[1]:
        differ.append('exit status')
    same = not differ
    # statements of the compiler, and the lines the trace names
    stmts, paras = {}, {}
    for m in re.finditer(r'Line: (\d+) *: (\S+) *([^:]*?) *: (\S+) \*/', rd('statements.txt').decode('latin-1')):
        src = os.path.basename(m.group(4))
        if m.group(2) == 'Paragraph':
            paras.setdefault(src, {})[int(m.group(1))] = m.group(3).strip()
        elif m.group(2) not in NOT_STATEMENTS:
            stmts.setdefault(src, {}).setdefault(int(m.group(1)), set()).add(m.group(2))
    ran, src, verbs = {}, None, set()
    ids = {}
    for l in rd('trace1.txt').decode('latin-1').split('\n'):
        m = re.match(r"Source: +'(.*)'", l)
        if m:
            src = os.path.basename(m.group(1)); continue
        m = re.match(r'Program-Id: +(\S+)', l)
        if m and src:
            ids.setdefault(m.group(1), src)
        m = re.match(r'Program-Id: +(\S+) +(?:(Paragraph|Section|Entry): +\S+|(\S+)) +Line: +(\d+)', l)
        if m and not m.group(2):
            ran.setdefault(ids.get(m.group(1), src), set()).add(int(m.group(4))); verbs.add(m.group(3))
    legacy_src = {os.path.basename(s): s for s in sources}
    cov = {}
    for s, lines in stmts.items():
        if s in legacy_src:
            cov[legacy_src[s]] = {'statements': {str(k): sorted(v) for k, v in sorted(lines.items())},
                                  'paragraphs': {str(k): v for k, v in sorted(paras.get(s, {}).items())},
                                  'run': sorted(set(lines) & ran.get(s, set()))}
    outdir = os.path.join(case_dir, 'outputs')
    shutil.rmtree(outdir, ignore_errors=True); os.makedirs(outdir)
    hashes = {}
    for dd, data in outs[0].items():
        f = files[dd]
        e = data if f['as_is'] else translate(data, f['record_length'], N2E, f['layout'], lay, f.get('discriminator'), False)
        open(os.path.join(outdir, dd), 'wb').write(e)
        if f['as_is']:
            hashes[dd] = {'sha256': sha(e), 'bytes': len(e), 'as_written_by_the_reference_runtime': case['as_is'][dd], 'written_by_the_program': True}
            continue
        hashes[dd] = {'sha256': sha(e), 'bytes': len(e), 'records': len(e) // f['record_length'], 'layout': f['layout'],
                      'written_by_the_program': 'INPUT' not in f['open_modes'] or len(f['open_modes']) > 1}
    open(os.path.join(case_dir, 'sysout.txt'), 'wb').write(rd('sysout1.txt'))
    with open(os.path.join(case_dir, 'coverage.json'), 'w') as fh:
        fh.write(json.dumps({'case': name, 'origin': case.get('origin'), 'sources': cov, 'verbs_traced': sorted(verbs)}, indent=1) + '\n')
    ok = same and rc[0] == case.get('expect_exit', 0)
    result = {'case': name, 'program': prog, 'origin': case.get('origin'), 'parm': case.get('parm'), 'passed': ok, 'exit': rc[0], 'expected_exit': case.get('expect_exit', 0),
              'two_runs_identical': same, 'two_runs_differ_in': differ, 'volatile': vol, 'outputs': hashes, 'sysout_sha256': sha(rd('sysout1.txt')), 'sysout_lines': rd('sysout1.txt').count(b'\n'),
              'stderr_tail': rd('syserr1.txt').decode('latin-1')[-600:], 'compiler': rd('cobc-version.txt').decode().strip(),
              'compiler_options': OPTS + ' -ftraceall', 'image': a.image, 'sources': {s: sha(open(os.path.join(a.legacy, s), 'rb').read()) for s in sources},
              'compile_warnings': sum(1 for l in log.split('\n') if 'warning' in l.lower() and 'libxml' not in l)}
    with open(os.path.join(case_dir, 'result.json'), 'w') as fh:
        fh.write(json.dumps(result, indent=1) + '\n')
    tot = sum(len(v['statements']) for v in cov.values()); done = sum(len(v['run']) for v in cov.values())
    print(f"run: {name}: {'ok' if ok else 'FAILED'}: exit {rc[0]} (expected {result['expected_exit']}), two runs {'identical' if same else 'DIFFER in ' + '; '.join(differ)}, "
          f"{len(hashes)} files out, {result['sysout_lines']} lines of sysout, {done} of {tot} statements run")
    if ok:
        shutil.rmtree(work, ignore_errors=True)
    return ok


def run(a):
    P = json.load(open(os.path.join(a.out, 'plan.json')))['programs']
    lay = json.load(open(a.layouts))['records']
    names = a.case or []
    if a.all:
        names = sorted(os.path.relpath(os.path.dirname(f), os.path.join(a.out, 'cases')) for f in glob.glob(os.path.join(a.out, 'cases', '*', '*', 'case.json')))
        # a case that takes an input from another case runs after it
        done, order = set(), []
        while len(order) < len(names):
            cj = {n: json.load(open(os.path.join(a.out, 'cases', n, 'case.json'))) for n in names if n not in done}
            def uses(n, c):       # cases whose folder a "file" input of this case points into
                out = set()
                for sp in c.get('inputs', {}).values():
                    if 'file' in sp:
                        d = os.path.relpath(os.path.dirname(os.path.normpath(os.path.join(a.out, 'cases', n, sp['file']))), os.path.join(a.out, 'cases'))
                        if d != n and d in names:
                            out.add(d)
                return out
            ready = [n for n, c in cj.items() if all(s.get('case') in done or 'case' not in s for s in c.get('inputs', {}).values())
                     and all(x in done for x in c.get('prepare', {}).get('after', [])) and uses(n, c) <= done]
            if not ready:
                sys.exit('run: the cases take inputs from each other in a circle')
            order += ready; done |= set(ready)
        names = order
    bad = [n for n in names if not run_case(a, n, P, lay)]
    print(f'run: {len(names)} cases, {len(names) - len(bad)} ok, {len(bad)} failed' + (': ' + ', '.join(bad) if bad else ''))
    return 1 if bad else 0


# ---------------------------------------------------------------- coverage
def in_spec(spec, n):
    lo, _, hi = str(spec).partition('-')
    return int(lo) <= n <= int(hi or lo)


def coverage(a):
    P = json.load(open(os.path.join(a.out, 'plan.json')))['programs']
    nc_path = os.path.join(a.out, 'not-covered.json')
    reasons = json.load(open(nc_path)) if os.path.exists(nc_path) else {}
    per = {}
    for f in sorted(glob.glob(os.path.join(a.out, 'cases', '*', '*', 'coverage.json'))):
        c = json.load(open(f))
        res = json.load(open(os.path.join(os.path.dirname(f), 'result.json')))
        if not res['passed']:
            continue
        for src, v in c['sources'].items():
            x = per.setdefault(src, {'statements': {}, 'paragraphs': {}, 'legacy': {}, 'constructed': {}})
            x['statements'].update(v['statements']); x['paragraphs'].update(v['paragraphs'])
            x['legacy' if c['origin'] == 'legacy-data' else 'constructed'][c['case']] = set(v['run'])
    by_path = {v['path']: p for p, v in P.items()}
    leg, mis, unexplained = [], [], 0
    for src in sorted(per):
        x = per[src]; prog = by_path.get(src, src)
        allst = {int(k) for k in x['statements']}
        L = set().union(*x['legacy'].values()) if x['legacy'] else set()
        C = set().union(*x['constructed'].values()) if x['constructed'] else set()
        text = open(os.path.join(a.legacy, src), encoding='latin-1').read().split('\n')
        paras = sorted((int(k), v) for k, v in x['paragraphs'].items())
        para_of = lambda n: next((v for k, v in reversed(paras) if k <= n), '')
        leg.append({'program': prog, 'source': src, 'statements': len(allst), 'run_by_legacy_data': len(L & allst),
                    'paragraphs': len(paras), 'paragraphs_entered_by_legacy_data': sum(1 for i, (k, _) in enumerate(paras) if any(k <= n < (paras[i + 1][0] if i + 1 < len(paras) else 10 ** 9) for n in L)),
                    'cases': [{'case': k, 'statements_run': len(v & allst)} for k, v in sorted(x['legacy'].items())]})
        gaps = []
        ordered = sorted(allst)             # a gap is a run of consecutive statements of one paragraph
        block = []
        for n in ordered + [None]:
            if n is not None and n not in L and (not block or ordered.index(n) - ordered.index(block[-1]) == 1 and para_of(n) == para_of(block[-1])):
                block.append(n); continue
            if block:
                by = sorted(k for k, v in x['constructed'].items() if v & set(block))
                left = [m for m in block if m not in C]
                first = text[block[0] - 1][7:72].strip()
                rules = [r for r in reasons.get(prog, []) + reasons.get('*', []) if r.get('lines') not in (None, 'all') or r.get('first_statement') or r.get('statement')]
                hit = lambda r, m: (in_spec(r['lines'], m) if r.get('lines') else bool(re.search(r['statement'], text[m - 1][7:72].strip())) if r.get('statement')
                                    else bool(re.search(r['first_statement'], first)))
                why = sorted({r['reason'] for r in rules for m in left if hit(r, m)})
                unexp = [m for m in left if not any(hit(r, m) for r in rules)]
                unexplained += len(unexp)
                gaps.append({'lines': f'{block[0]}-{block[-1]}' if len(block) > 1 else str(block[0]), 'statements': len(block), 'paragraph': para_of(block[0]),
                             'first_line': first, 'constructed_cases': by, 'statements_still_not_run': len(left),
                             'reasons': why, 'unexplained_lines': unexp})
            block = [n] if n is not None and n not in L else []
        mis.append({'program': prog, 'source': src, 'statements': len(allst), 'not_run_by_legacy_data': len(allst - L),
                    'run_only_by_constructed_cases': len((allst - L) & C), 'not_run_at_all': len(allst - L - C), 'gaps': gaps})
    covered = {m['program'] for m in mis}
    noref = []
    for p, v in sorted(P.items()):
        if p in covered:
            continue
        r = sorted({x['reason'] for x in reasons.get(p, []) if x.get('lines') in (None, 'all')})
        why = r or (['cannot be run off the mainframe: ' + ', '.join(v['not_executable_because'])] if not v['executable'] else [])
        if not why:
            unexplained += 1
        noref.append({'program': p, 'source': v['path'], 'reason': '; '.join(why) or None})
    S = lambda k, rows: sum(r[k] for r in rows)
    cases = []
    for f in sorted(glob.glob(os.path.join(a.out, 'cases', '*', '*', 'case.json'))):
        c = json.load(open(f)); d = os.path.dirname(f)
        res = json.load(open(os.path.join(d, 'result.json'))) if os.path.exists(os.path.join(d, 'result.json')) else {}
        name = os.path.relpath(d, os.path.join(a.out, 'cases'))
        ins = [f"{dd} = " + (f"`{v['legacy']}`" if 'legacy' in v else f"output {v['output']} of `{v['case']}`" if 'case' in v else 'written for the case' if 'file' in v else 'empty')
               for dd, v in sorted(c.get('inputs', {}).items())]
        cases.append({'case': name, 'program': c['program'], 'origin': c.get('origin'), 'purpose': c.get('purpose', ''), 'targets': c.get('targets', []),
                      'inputs': ins, 'passed': res.get('passed'), 'exit': res.get('exit'),
                      'outputs': {k: v.get('records', f"{v['bytes']} bytes, as written by the runtime") for k, v in res.get('outputs', {}).items() if v['written_by_the_program']}})
    with open(os.path.join(a.out, 'legacy-coverage.json'), 'w') as f:
        f.write(json.dumps({'programs': leg, 'cases': [c for c in cases if c['origin'] == 'legacy-data']}, indent=1) + '\n')
    with open(os.path.join(a.out, 'missing-coverage.json'), 'w') as f:
        f.write(json.dumps({'programs': mis, 'constructed_cases': [c for c in cases if c['origin'] != 'legacy-data'],
                            'no_reference_by_execution': noref, 'unexplained': unexplained}, indent=1) + '\n')
    pct = lambda a_, b: f'{100 * a_ / b:.0f}%' if b else '-'
    A = ['# Legacy coverage', '', 'What the reference cases made **only of data that comes from the legacy tree** run, program by program.',
         'Generated by `reference.py coverage`: do not edit.', '',
         '| Program | Statements | Run by legacy data | Paragraphs entered | Cases (statements run) |', '|---|---:|---:|---:|---|']
    A += [f"| {r['program']} | {r['statements']} | {r['run_by_legacy_data']} ({pct(r['run_by_legacy_data'], r['statements'])}) | {r['paragraphs_entered_by_legacy_data']} of {r['paragraphs']} | "
          + (', '.join(f"`{c['case']}` ({c['statements_run']})" for c in r['cases']) or 'none') + ' |' for r in leg]
    A += [f"| **Total** | {S('statements', leg)} | {S('run_by_legacy_data', leg)} ({pct(S('run_by_legacy_data', leg), S('statements', leg))}) | | |"]
    row = lambda c, extra: (f"| `{c['case']}` | {c['program']} | {c['purpose']} | {extra} | {'passed' if c['passed'] else 'NOT RUN' if c['passed'] is None else 'FAILED'}, exit {c['exit']} | "
                            + (', '.join(f'{k} {v}' for k, v in sorted(c['outputs'].items())) or '-') + ' |')
    A += ['', '## The cases made of legacy data', '', '| Case | Program | Purpose | Inputs, all from the legacy tree | Result | Records written |', '|---|---|---|---|---|---|']
    A += [row(c, '; '.join(c['inputs']) or 'none') for c in cases if c['origin'] == 'legacy-data']
    B = ['# Missing coverage', '', 'Every statement that the legacy-data cases do not reach, and what was done about it: a constructed case',
         '(inputs written for it), or a reason why it is not covered. Then the programs with no reference by execution.',
         'Generated by `reference.py coverage` from the cases and `not-covered.json`: do not edit.', '',
         '| Program | Statements | Not run by legacy data | Run by constructed cases | Not run at all |', '|---|---:|---:|---:|---:|']
    B += [f"| {r['program']} | {r['statements']} | {r['not_run_by_legacy_data']} | {r['run_only_by_constructed_cases']} | {r['not_run_at_all']} |" for r in mis]
    for r in mis:
        if r['gaps']:
            B += ['', f"## {r['program']} (`{r['source']}`)", '', '| Lines | Statements | Paragraph | First statement | Constructed cases | Still not run | Why |', '|---|---:|---|---|---|---:|---|']
            B += [f"| {g['lines']} | {g['statements']} | {g['paragraph']} | `{g['first_line'][:60]}` | {', '.join('`' + c + '`' for c in g['constructed_cases']) or '-'} | {g['statements_still_not_run']} | "
                  + ('; '.join(g['reasons']) if g['reasons'] else '') + (' **NO REASON GIVEN** (lines ' + ', '.join(map(str, g['unexplained_lines'])) + ')' if g['unexplained_lines'] else '') + ' |' for g in r['gaps']]
    B += ['', '## The cases constructed for what the legacy data does not reach', '', '| Case | Program | Purpose | Meant to reach | Result | Records written |', '|---|---|---|---|---|---|']
    B += [row(c, ', '.join(c['targets']) or '-') for c in cases if c['origin'] != 'legacy-data']
    B += ['', '## Programs with no reference by execution', '', '| Program | Source | Reason |', '|---|---|---|']
    B += [f"| {n['program']} | `{n['source']}` | {n['reason'] or '**NO CASE AND NO REASON**'} |" for n in noref]
    open(os.path.join(a.out, 'legacy-coverage.md'), 'w').write('\n'.join(A) + '\n')
    open(os.path.join(a.out, 'missing-coverage.md'), 'w').write('\n'.join(B) + '\n')
    print(f"coverage: {len(leg)} sources with a reference; {S('statements', leg)} statements, {S('run_by_legacy_data', leg)} run by legacy data, "
          f"{S('run_only_by_constructed_cases', mis)} only by constructed cases, {S('not_run_at_all', mis)} not run; "
          f"{len(noref)} programs without a reference by execution; {unexplained} statements or programs with no reason given")
    return 1 if unexplained else 0


def selftest(a):
    lay = json.load(open(a.layouts))['records']
    bad = n = 0
    for s in json.load(open(a.stores))['stores']:
        if s.get('kind') != 'file' or not s.get('sample') or not s.get('record_length') or not s.get('layout'):
            continue
        d = open(os.path.join(a.legacy, s['sample']), 'rb').read()
        d = d[:len(d) - len(d) % s['record_length']]
        back = translate(translate(d, s['record_length'], E2N, s['layout'], lay, s.get('discriminator'), True), s['record_length'], N2E, s['layout'], lay, s.get('discriminator'), False)
        n += 1; bad += back != d
        print(f"selftest: {s['entity']}: {'identical' if back == d else 'DIFFERENT after the round trip'}")
    print(f'selftest: {n} samples translated to the run code page and back, {bad} different')
    return 1 if bad or sorted(E2N) != list(range(256)) else 0


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest='cmd', required=True)
    for name, opts in (('plan', ('--legacy', '--cards', '--stores', '--layouts', '--out')), ('run', ('--legacy', '--layouts', '--out', '--image')),
                       ('coverage', ('--legacy', '--out')), ('selftest', ('--legacy', '--stores', '--layouts'))):
        s = sub.add_parser(name)
        for o in opts:
            s.add_argument(o, required=True)
        if name == 'run':
            s.add_argument('--case', action='append'); s.add_argument('--all', action='store_true')
    a = ap.parse_args()
    return {'plan': plan, 'run': run, 'coverage': coverage, 'selftest': selftest}[a.cmd](a)


if __name__ == '__main__':
    sys.exit(main())
