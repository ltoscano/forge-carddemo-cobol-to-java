"""JCL/PROC extractor: job, step (EXEC PGM=/PROC=, PARM, COND), DD (DSN, DISP, in-stream data), IDCAMS definitions
(DEFINE CLUSTER/ALTERNATEINDEX with KEYS/RECORDSIZE/RELATE).

`pgm` of a step is the program the step runs. For a step that runs a launcher rather than the application program
it is the program the launcher starts, and `exec_pgm` keeps the literal EXEC PGM= value:
  - IMS region controller DFSRRC00 with PARM='<region type>,<program>,<psb>,...' -> the second positional value;
  - TSO batch (IKJEFT01/IKJEFT1A/IKJEFT1B) whose in-stream SYSTSIN holds one DSN 'RUN PROGRAM(<program>)'.
Schema: schemas/deps.md#jcl"""
import os, re
from ..plugins import Extractor
from .. import config as C

IMS_REGION_TYPES = {'BMP', 'DLI', 'DBB', 'MPP', 'IFP', 'JBP', 'JMP'}
TSO_BATCH = {'IKJEFT01', 'IKJEFT1A', 'IKJEFT1B'}


def parm_of(body):
    """full PARM value: quoted (quotes removed), parenthesised (kept), or a single word"""
    m = re.search(r"PARM=('(?:[^']|'')*'|\([^)]*\)|[^,\s]+)", body)
    if not m: return None
    v = m.group(1)
    return v[1:-1].replace("''", "'") if v.startswith("'") else v


def _operands(text):
    """the operand field of a JCL statement: up to the first blank outside apostrophes"""
    q = False
    for i, ch in enumerate(text):
        if ch == "'": q = not q
        elif ch == ' ' and not q: return text[:i]
    return text


def launched_program(step):
    """(program, how) when the step's program is a launcher that starts another program, else (None, None)"""
    if step['exec_pgm'] == 'DFSRRC00' and step['parm']:
        vals = [x.strip() for x in step['parm'].strip('()').split(',')]
        if len(vals) > 1 and vals[0] in IMS_REGION_TYPES and re.fullmatch(r'[A-Z0-9#@$]{1,8}', vals[1]):
            return vals[1], 'DFSRRC00 PARM'
    if step['exec_pgm'] in TSO_BATCH:
        runs = sorted({r for d in step['dds'] if d['dd'] == 'SYSTSIN' for l in d.get('inline', []) for r in re.findall(r'\bRUN\s+PROGRAM\(([A-Z0-9#@$]+)\)', l)})
        if len(runs) == 1:
            return runs[0], 'DSN RUN PROGRAM in SYSTSIN'
    return None, None


class JclExtractor(Extractor):
    kind = 'jcl'; name = 'jcl'
    def extract_all(self, repo, cfg, ctx):
        suffix = cfg.get('jcl', {}).get('proc_suffix', '(proc)')
        jcls = {}
        for mod in cfg['modules']:
            files = [(p, '') for p in C.list_files(cfg, repo, mod, 'jcl')] + [(p, suffix) for p in C.list_files(cfg, repo, mod, 'proc')]
            for path, suf in files:
                name = os.path.splitext(os.path.basename(path))[0].upper() + suf
                jcls[name] = self._one(repo, cfg, path, mod)
        return {'jcl': jcls}

    def _one(self, repo, cfg, path, mod):
        raw0 = [l[:72] for l in C.read(cfg, path).splitlines()]
        raw = []; cont = False
        # Statements are joined across continuation lines. The operand field ends at the first blank outside quotes:
        # what follows is a comment, so a statement continues when its operands end with ',' whatever the comment says.
        for l in raw0:
            if l.startswith('//*'): raw.append(l); continue
            if not l.startswith('//'): raw.append(l); cont = False; continue
            if cont and l[2:3] == ' ':
                ops = _operands(l[2:].lstrip()); raw[-1] += ops; cont = ops.endswith(','); continue
            m = re.match(r'(//\S*)\s+(\S+)\s*(.*)', l)
            if not m: raw.append(l); cont = False; continue
            ops = _operands(m.group(3)); raw.append(f'{m.group(1)} {m.group(2)} {ops}'.rstrip()); cont = ops.endswith(',')
        steps = []; cur = None; job = None; instream = None
        for ln in raw:
            if instream is not None:   # in-stream data of a DD * / DD DATA, up to /* or the next statement
                if ln.startswith('/*') or ln.startswith('//'):
                    instream = None
                    if ln.startswith('/*'): continue
                else:
                    instream.append(ln.rstrip()); continue
            if ln.startswith('//*'): continue
            m = re.match(r'//(\S*)\s+JOB\b', ln)
            if m: job = m.group(1); continue
            m = re.match(r'//(\S*)\s+EXEC\s+(.*)', ln)
            if m:
                body = m.group(2)
                pg = re.search(r'PGM=([A-Z0-9#@$]+)', body); pc = re.match(r'(?:PROC=)?([A-Z0-9]+)', body)
                cd = re.search(r'COND=(\((?:[^()]|\([^()]*\))*\)|[^,\s]+)', body)
                cur = {'step': m.group(1), 'pgm': pg.group(1) if pg else None, 'exec_pgm': pg.group(1) if pg else None,
                       'proc': (pc.group(1) if (not pg and pc) else None), 'parm': parm_of(body), 'cond': cd.group(1) if cd else None, 'dds': []}
                steps.append(cur); continue
            if cur is None: continue
            m = re.match(r'//([A-Z0-9#@$]*)\s+DD\s+(.*)', ln)
            if m:
                dd = m.group(1) or '(cont)'; body = m.group(2)   # DSN= and its long form DSNAME= name the dataset
                dsn = re.search(r'\bDSN(?:AME)?=([^,\s]+)', body); disp = re.search(r'DISP=(\([^)]*\)|[A-Z]+)', body)
                d = {'dd': dd, 'dsn': dsn.group(1) if dsn else ('*inline*' if re.match(r'(\*|DATA\b)', body) else ('SYSOUT' if 'SYSOUT' in body else ('DUMMY' if body.startswith('DUMMY') else body[:50]))),
                     'disp': disp.group(1) if disp else None}
                if d['dsn'] == '*inline*':
                    d['inline'] = instream = []
                cur['dds'].append(d)
        full = re.sub(r'\s+', ' ', ' '.join(l[2:] if l.startswith('//') else l for l in raw))
        defs = []
        for m in re.finditer(r'DEFINE (CLUSTER|ALTERNATEINDEX) \( ?NAME\(([^)]+)\)(.*?)(?=DEFINE |REPRO |LISTCAT|BLDINDEX|/\*|$)', full):
            k = re.search(r'KEYS\(([^)]+)\)', m.group(3)); rs = re.search(r'RECORDSIZE\(([^)]+)\)', m.group(3)); rl = re.search(r'RELATE\(([^)]+)\)', m.group(3))
            defs.append({'kind': m.group(1), 'name': m.group(2).strip(), 'keys': k.group(1) if k else None, 'recordsize': rs.group(1) if rs else None,
                         'relate': rl.group(1).strip() if rl else None})
        for st in steps:
            prog, how = launched_program(st)
            if prog:
                st['pgm'], st['runs_via'] = prog, how
        return {'module': mod['id'], 'path': os.path.relpath(path, repo), 'job': job, 'steps': steps, 'idcams_defs': defs}
