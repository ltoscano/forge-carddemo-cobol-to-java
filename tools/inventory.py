#!/usr/bin/env python3
"""Deterministic census of a legacy source tree (mainframe-oriented, but harmless on anything).

Usage:  inventory.py <legacy-dir> [--out inventory.json]

It only counts and classifies what is literally in the files. It decides nothing: mapping a
technology to a destination is the job of whoever reads the output. Standard library only,
no timestamps, sorted keys: two runs on the same tree give byte-identical output.

What it reports
  files        per kind and per extension: files, lines, bytes (extensions compared case-insensitively,
               because .CBL and .cbl coexist in real repositories and a case-sensitive glob loses files)
  unknown      extensions it could not classify, with one example each (never silently dropped)
  cobol        per program: lines, code lines, family (online = has EXEC CICS; batch = run by a JCL step;
               subprogram = only reached by CALL; otherwise reported as unreferenced), and markers:
               EXEC CICS verbs (blocks continued over several lines are joined up to END-EXEC),
               EXEC SQL, IMS (EXEC DLI, CBLTDLI), MQ calls, static CALL targets,
               dynamic CALLs, COPY names, file organizations, SORT/MERGE, packed and binary fields,
               clock reads
  jcl          per job: EXEC PGM= targets and procedures
  totals       the same markers summed, plus every distinct value with its count
  evidence     for every marker, up to three `path:line` occurrences
"""
import collections
import json
import os
import re
import sys

KINDS = {
    'cbl': 'cobol', 'cob': 'cobol', 'cobol': 'cobol', 'pco': 'cobol', 'sqb': 'cobol',
    'cpy': 'copybook', 'copy': 'copybook',
    'bms': 'bms-map',
    'jcl': 'jcl', 'prc': 'jcl-proc', 'proc': 'jcl-proc',
    'asm': 'assembler', 'mac': 'assembler-macro', 'mlc': 'assembler',
    'ddl': 'sql-ddl', 'sql': 'sql', 'dcl': 'db2-dclgen',
    'dbd': 'ims-dbd', 'psb': 'ims-psb',
    'csd': 'cics-csd',
    'ctl': 'control-card',
    'ca7': 'scheduler', 'controlm': 'scheduler',
    'rexx': 'rexx', 'rex': 'rexx', 'clist': 'clist',
    'pli': 'pl1', 'pl1': 'pl1', 'eas': 'easytrieve', 'ezt': 'easytrieve', 'nat': 'natural', 'rpg': 'rpg',
    'xml': 'xml', 'json': 'json', 'yaml': 'yaml', 'yml': 'yaml',
    'md': 'doc', 'txt': 'text', 'pdf': 'doc', 'png': 'image', 'jpg': 'image', 'svg': 'image', 'drawio': 'image',
    'sh': 'shell', 'py': 'python', 'java': 'java', 'js': 'javascript', 'ts': 'typescript',
    'ps': 'data', 'dat': 'data', 'vsam': 'data', 'ebcdic': 'data',
}
SKIP_DIRS = {'.git', 'node_modules', 'target', '__pycache__'}

RE = {
    'exec_cics': re.compile(r'\bEXEC\s+CICS\s+([A-Z0-9-]+)(?:\s+(MAP|TEXT|CONTROL|TRANSID|UPDATE)\b)?'),
    'exec_open': re.compile(r'\bEXEC\s+(CICS|SQL|DLI)\b'),
    'exec_sql': re.compile(r'\bEXEC\s+SQL\b'),
    'exec_dli': re.compile(r'\bEXEC\s+DLI\b'),
    'call_static': re.compile(r"(?<![A-Z0-9-])CALL\s+['\"]([A-Z0-9#@$_-]+)['\"]"),
    'call_dynamic': re.compile(r'(?<![A-Z0-9-])CALL\s+([A-Z][A-Z0-9-]*)\b'),
    # COPY as a statement, not as the tail of a data name such as REQUEST-MSG-COPY
    'copy': re.compile(r'(?<![A-Z0-9-])COPY\s+[\'"]?([A-Z0-9#@$_-]+)'),
    'sql_include': re.compile(r'\bEXEC\s+SQL\s+INCLUDE\s+([A-Z0-9#@$_-]+)'),
    'organization': re.compile(r'\bORGANIZATION\s+(?:IS\s+)?(INDEXED|SEQUENTIAL|RELATIVE|LINE\s+SEQUENTIAL)'),
    'sort': re.compile(r'^\s*(SORT|MERGE)\s+[A-Z0-9-]+\s+(?:ON\s+)?(?:ASCENDING|DESCENDING)'),
    'literal': re.compile(r"'[^']*'|\"[^\"]*\""),
    # programs started through a launcher: named in a PARM value or in a RUN PROGRAM(...) control statement
    'jcl_parm': re.compile(r"\bPARM=\(?'?([^'\s)]+)"),
    'jcl_run_program': re.compile(r'\bPROGRAM\s*\(\s*([A-Z0-9#@$]+)\s*\)'),
    'comp3': re.compile(r'\b(COMP-3|PACKED-DECIMAL)\b'),
    'binary': re.compile(r'\b(COMP|COMP-4|COMP-5|BINARY)\b(?!-)'),
    'signed_decimal': re.compile(r'\bPIC(?:TURE)?\s+(?:IS\s+)?S9[0-9()]*V9'),
    'clock': re.compile(r'\b(ACCEPT\s+[A-Z0-9-]+\s+FROM\s+(?:DATE|TIME|DAY)|FUNCTION\s+CURRENT-DATE|ASKTIME|FORMATTIME)\b'),
    'linkage': re.compile(r'^\s*LINKAGE\s+SECTION'),
    'using': re.compile(r'^\s*PROCEDURE\s+DIVISION\s+USING\b'),
    'jcl_pgm': re.compile(r'^//\S*\s+EXEC\s+(?:PGM=)([A-Z0-9#@$]+)'),
    'jcl_proc': re.compile(r'^//\S*\s+EXEC\s+(?:PROC=)?([A-Z0-9#@$]+)\s*(?:,|$)'),
}
COBOL_VERBS_NOT_CALL_TARGETS = {'USING', 'BY', 'ON', 'END-CALL', 'RETURNING'}


def code_of(line):
    """Fixed-format COBOL: column 7 is the indicator, 8-72 the code. Comment lines give ''."""
    if len(line) < 7:
        return ''
    if line[6] in '*/':
        return ''
    return line[7:72].upper()


def read(path):
    with open(path, 'rb') as f:
        raw = f.read()
    return raw, raw.decode('latin-1').splitlines()


def scan_cobol(rel, lines, ev):
    m = collections.Counter(); cics = collections.Counter(); calls = collections.Counter()
    copies = collections.Counter(); orgs = collections.Counter(); dyn = collections.Counter()
    code_lines = 0; has_linkage = has_using = False

    def note(key, n):
        if len(ev[key]) < 3:
            ev[key].append(f'{rel}:{n}')

    codes = [code_of(l) for l in lines]
    for i, c in enumerate(codes):
        n = i + 1
        if not c.strip():
            continue
        code_lines += 1
        # An EXEC block often continues on the following lines ("EXEC CICS" alone, the verb on the next
        # line). Join the block up to END-EXEC before looking for the verb, or the command is missed.
        if RE['exec_open'].search(c):
            j, block = i, c
            while 'END-EXEC' not in block and j + 1 < len(codes) and j - i < 80:
                j += 1
                block += ' ' + codes[j]
            block = ' '.join(block.split())
            for x in RE['exec_cics'].finditer(block):
                verb = x.group(1) + (' ' + x.group(2) if x.group(2) else '')
                cics[verb] += 1; note('EXEC CICS ' + verb, n)
            if RE['exec_sql'].search(block):
                m['exec_sql'] += 1; note('EXEC SQL', n)
                for x in RE['sql_include'].finditer(block):
                    copies[x.group(1)] += 1
            if RE['exec_dli'].search(block):
                m['exec_dli'] += 1; note('EXEC DLI', n)
        for x in RE['call_static'].finditer(c):
            t = x.group(1); calls[t] += 1
            if t.startswith('MQ'):
                m['mq_call'] += 1; note('MQ call', n)
            if t in ('CBLTDLI', 'AIBTDLI'):
                m['ims_call'] += 1; note('IMS call', n)
        nolit = RE['literal'].sub("''", c)   # a CALL inside a DISPLAY literal is text, not a statement
        if RE['call_static'].search(c) is None:
            for x in RE['call_dynamic'].finditer(nolit):
                if x.group(1) not in COBOL_VERBS_NOT_CALL_TARGETS:
                    dyn[x.group(1)] += 1; note('dynamic CALL', n)
        for x in RE['copy'].finditer(c):
            copies[x.group(1)] += 1
        for x in RE['organization'].finditer(c):
            orgs[re.sub(r'\s+', ' ', x.group(1))] += 1; note('file ORGANIZATION ' + re.sub(r'\s+', ' ', x.group(1)), n)
        if RE['sort'].search(c):
            m['sort_verb'] += 1; note('SORT/MERGE verb', n)
        if RE['comp3'].search(c):
            m['packed_decimal_fields'] += 1
        if RE['binary'].search(c):
            m['binary_fields'] += 1
        if RE['signed_decimal'].search(c):
            m['signed_decimal_fields'] += 1
        if RE['clock'].search(c):
            m['clock_reads'] += 1; note('clock read', n)
        has_linkage = has_linkage or bool(RE['linkage'].search(c))
        has_using = has_using or bool(RE['using'].search(c))
    return {'lines': len(lines), 'code_lines': code_lines, 'family': None, 'procedure_division_using': has_using, 'exec_cics': dict(sorted(cics.items())),
            'markers': dict(sorted(m.items())), 'call_static': dict(sorted(calls.items())),
            'call_dynamic': dict(sorted(dyn.items())), 'copy': sorted(copies), 'organizations': dict(sorted(orgs.items()))}


def scan_jcl(rel, lines, ev):
    pg = collections.Counter(); pr = collections.Counter(); named = set()
    for n, line in enumerate(lines, 1):
        if line.startswith('//*'):
            continue
        u = line[:72].upper()
        for x in RE['jcl_parm'].finditer(u):
            named.update(t for t in x.group(1).split(',') if t)
        for x in RE['jcl_run_program'].finditer(u):
            named.add(x.group(1))
        x = RE['jcl_pgm'].match(u)
        if x:
            pg[x.group(1)] += 1
            if len(ev['JCL PGM=' + x.group(1)]) < 3:
                ev['JCL PGM=' + x.group(1)].append(f'{rel}:{n}')
            continue
        x = RE['jcl_proc'].match(u)
        if x and '=' not in x.group(1):
            pr[x.group(1)] += 1
    return {'lines': len(lines), 'exec_pgm': dict(sorted(pg.items())), 'exec_proc': dict(sorted(pr.items())),
            'names_in_parm_or_run': sorted(named)}


def main(argv):
    if len(argv) < 2 or argv[1] in ('-h', '--help'):
        print(__doc__); return 2
    root = argv[1].rstrip('/')
    out = argv[argv.index('--out') + 1] if '--out' in argv else None
    if not os.path.isdir(root):
        print(f'inventory: not a directory: {root}', file=sys.stderr); return 2
    kinds = collections.defaultdict(lambda: {'files': 0, 'lines': 0, 'bytes': 0})
    exts = collections.defaultdict(lambda: {'files': 0, 'lines': 0, 'bytes': 0, 'kind': None})
    unknown = {}; cobol = {}; jcl = {}; ev = collections.defaultdict(list); dirs = collections.Counter()
    unreadable = []
    for base, ds, fs in os.walk(root):
        ds[:] = sorted(d for d in ds if d not in SKIP_DIRS)
        for f in sorted(fs):
            p = os.path.join(base, f); rel = os.path.relpath(p, root)
            ext = f.rsplit('.', 1)[1].lower() if '.' in f else ''
            kind = KINDS.get(ext, 'unknown')
            try:
                raw, lines = read(p)
            except OSError as e:
                unreadable.append(f'{rel}: {e.strerror}'); continue
            binary = b'\x00' in raw[:4096]
            nl = 0 if binary else len(lines)
            for d, key in ((kinds, kind), (exts, ext or '(none)')):
                d[key]['files'] += 1; d[key]['lines'] += nl; d[key]['bytes'] += len(raw)
            exts[ext or '(none)']['kind'] = kind
            if kind == 'unknown':
                unknown.setdefault(ext or '(none)', rel)
            dirs[(os.path.dirname(rel) or '.', kind)] += 1
            if binary:
                continue
            if kind == 'cobol':
                cobol[rel] = scan_cobol(rel, lines, ev)
            elif kind in ('jcl', 'jcl-proc'):
                jcl[rel] = scan_jcl(rel, lines, ev)
    # Family, decided once everything is known: a program with EXEC CICS is online; a program a JCL step
    # executes is batch (even with PROCEDURE DIVISION USING: that is how a JCL PARM arrives); a program only
    # reached by CALL is a subprogram; what nothing references is reported as such, not guessed. A program
    # named in a JCL PARM value or in a RUN PROGRAM(...) statement is run by a job through a launcher.
    jcl_pgms = {p for j in jcl.values() for p in j['exec_pgm']}
    launched = {t for j in jcl.values() for t in j['names_in_parm_or_run']}
    call_targets = {t for c in cobol.values() for t in c['call_static']}
    for r, c in cobol.items():
        name = os.path.basename(r).rsplit('.', 1)[0].upper()
        if c['exec_cics']:
            c['family'] = 'online'
        elif name in jcl_pgms:
            c['family'] = 'batch'
        elif name in launched:
            c['family'] = 'batch'   # started through a launcher (region controller, RUN PROGRAM): named in a JCL parameter
            c['started_through_launcher'] = True
        elif name in call_targets:
            c['family'] = 'subprogram'
        else:
            c['family'] = 'batch-not-run-by-any-jcl' if not c['procedure_division_using'] else 'subprogram-not-called-in-tree'
    tot = collections.Counter(); cics = collections.Counter(); called = collections.Counter(); fam = collections.Counter()
    orgs = collections.Counter(); pgms = collections.Counter(); copied = collections.Counter()
    for r, c in cobol.items():
        fam[c['family']] += 1
        tot.update(c['markers']); cics.update(c['exec_cics']); called.update(c['call_static']); orgs.update(c['organizations'])
        copied.update(c['copy'])
        if c['call_dynamic']:
            tot['programs_with_dynamic_call'] += 1
    for r, j in jcl.items():
        pgms.update(j['exec_pgm'])
    names = {os.path.basename(r).rsplit('.', 1)[0].upper() for r in cobol}
    res = {
        'root': os.path.basename(os.path.abspath(root)),
        'files_by_kind': {k: kinds[k] for k in sorted(kinds)},
        'files_by_extension': {k: exts[k] for k in sorted(exts)},
        'unknown_extensions': dict(sorted(unknown.items())),
        'unreadable': sorted(unreadable),
        'directories': [{'dir': d, 'kind': k, 'files': n} for (d, k), n in sorted(dirs.items())],
        'totals': {
            'cobol_programs': len(cobol), 'cobol_by_family': dict(sorted(fam.items())),
            'markers': dict(sorted(tot.items())),
            'exec_cics_by_verb': dict(sorted(cics.items(), key=lambda kv: (-kv[1], kv[0]))),
            'file_organizations': dict(sorted(orgs.items())),
            'call_targets_in_tree': dict(sorted((k, v) for k, v in called.items() if k in names)),
            'call_targets_not_in_tree': dict(sorted((k, v) for k, v in called.items() if k not in names)),
            'copy_members': len(copied),
            'jcl_jobs': len(jcl), 'jcl_exec_pgm': dict(sorted(pgms.items(), key=lambda kv: (-kv[1], kv[0]))),
            'jcl_pgm_not_cobol_in_tree': sorted(k for k in pgms if k not in names),
        },
        'cobol': {k: cobol[k] for k in sorted(cobol)},
        'jcl': {k: jcl[k] for k in sorted(jcl)},
        'evidence': {k: ev[k] for k in sorted(ev)},
    }
    txt = json.dumps(res, indent=1, sort_keys=False) + '\n'
    if out:
        os.makedirs(os.path.dirname(os.path.abspath(out)), exist_ok=True)
        with open(out, 'w') as f:
            f.write(txt)
        t = res['totals']
        print(f"inventory: {sum(v['files'] for v in kinds.values())} files; COBOL programs {t['cobol_programs']} {t['cobol_by_family']}; "
              f"JCL {t['jcl_jobs']}; unknown extensions {len(unknown)}; unreadable {len(unreadable)} -> {out}")
    else:
        sys.stdout.write(txt)
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
