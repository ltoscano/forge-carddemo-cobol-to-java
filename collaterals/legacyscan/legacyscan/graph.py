"""Builder of the dependency graph and of the R/W matrix.
Input : repo + config  -> runs the extractors (plugins.load_extractors)
Output: deps.json (schema: schemas/deps.md), call-graph.txt, rw-matrix.md, jcl-steps.md, inventory.txt, copybook-usage.md
"""
import os, json, collections, subprocess
from . import config as C
from .plugins import load_extractors

CICS_FILE_VERBS = ('READ', 'WRITE', 'REWRITE', 'DELETE', 'STARTBR', 'READNEXT', 'READPREV', 'ENDBR', 'RESETBR', 'UNLOCK')

def build(repo, cfg):
    ctx = {}; deps = {}
    for ex in load_extractors(cfg):
        deps.update(ex.extract_all(repo, cfg, ctx))
    progs, jcls = deps['programs'], deps['jcl']
    inv = {}
    for mod in cfg['modules']:
        for kind, subs in sorted(mod['dirs'].items()):
            for sub in subs:
                d = os.path.join(repo, mod['root'], sub)
                if os.path.isdir(d):
                    fs = sorted(f for f in os.listdir(d) if os.path.isfile(os.path.join(d, f)))
                    if fs: inv[f"{mod['id']}:{sub}"] = fs
    xctl = collections.defaultdict(set); link = collections.defaultdict(set); starts = collections.defaultdict(set); returns = collections.defaultdict(set)
    RW = collections.defaultdict(lambda: collections.defaultdict(set)); RWL = collections.defaultdict(lambda: collections.defaultdict(dict))
    for n, p in progs.items():
        for c in p['cics']:
            v = c['verb']
            if v == 'XCTL': xctl[n].update(c.get('program_resolved', []))
            elif v == 'LINK': link[n].update(c.get('program_resolved', []))
            elif v == 'START': starts[n].update(c.get('transid_resolved', []))
            elif v == 'RETURN' and c.get('transid'): returns[n].update(c.get('transid_resolved', []))
            if v in CICS_FILE_VERBS and 'file' in c:
                for f in c['file_resolved']:
                    RW[f][n].add(v); RWL[f][n].setdefault(v, c['line'])
    cpy_users = collections.defaultdict(list)
    for n, p in progs.items():
        for c in p['copies']: cpy_users[c].append(n)
    bms = {}
    for mod in cfg['modules']:
        for p in C.list_files(cfg, repo, mod, 'bms'):
            bms[os.path.splitext(os.path.basename(p))[0].upper()] = os.path.relpath(p, repo)
    commit = ''   # only when the analysed folder is itself the root of a git work tree: never the enclosing repository's commit
    try:
        top = subprocess.run(['git', '-C', repo, 'rev-parse', '--show-toplevel'], capture_output=True, text=True).stdout.strip()
        if top and os.path.realpath(top) == os.path.realpath(repo):
            commit = subprocess.run(['git', '-C', repo, 'rev-parse', 'HEAD'], capture_output=True, text=True).stdout.strip()
    except Exception: pass
    deps.update({'commit': commit, 'config_name': cfg['name'], 'inventory': inv,
        'xctl': {k: sorted(v) for k, v in xctl.items()}, 'link': {k: sorted(v) for k, v in link.items()},
        'start': {k: sorted(v) for k, v in starts.items()}, 'return_transid': {k: sorted(v) for k, v in returns.items()},
        'cics_file_rw': {f: {n: sorted(v) for n, v in d.items()} for f, d in RW.items()},
        'cics_file_rw_lines': {f: {n: dict(sorted(v.items())) for n, v in sorted(d.items())} for f, d in sorted(RWL.items())},
        'copybook_users': {k: sorted(v) for k, v in sorted(cpy_users.items())}, 'bms_maps': bms,
        'scope_modules': [m['id'] for m in cfg['modules'] if m['in_scope']]})
    return deps

def _cat(vs):
    s = ''
    if vs & {'READ', 'STARTBR', 'READNEXT', 'READPREV'}: s += 'R'
    if vs & {'WRITE'}: s += 'W'
    if vs & {'REWRITE'}: s += 'U'
    if vs & {'DELETE'}: s += 'D'
    return s or '-'

def write_reports(deps, cfg, out):
    progs, jcls = deps['programs'], deps['jcl']; scope = set(deps['scope_modules'])
    sysp = tuple(p.upper() for p in cfg['cobol'].get('system_copybook_prefixes', [])) or ('\0',)
    xctl = {k: set(v) for k, v in deps['xctl'].items()}; link = {k: set(v) for k, v in deps['link'].items()}; starts = {k: set(v) for k, v in deps['start'].items()}
    csd_trans, csd_files = deps['csd_transactions'], deps['csd_files']
    base_progs = sorted(n for n, p in progs.items() if p['module'] in scope)
    pgm2jcl = collections.defaultdict(list); dd_dsn = collections.defaultdict(dict)
    for jn, j in jcls.items():
        for s in j['steps']:
            if s['pgm']:
                pgm2jcl[s['pgm']].append((jn, s['step']))
                if s['pgm'] in progs:
                    for d in s['dds']: dd_dsn[s['pgm']].setdefault(d['dd'], set()).add(d['dsn'])
    RW = {f: {n: set(v) for n, v in d.items()} for f, d in deps['cics_file_rw'].items()}
    cm = deps['commit'][:7] or 'unknown: the analysed folder is not the root of a git work tree'
    with open(f'{out}/inventory.txt', 'w') as f:
        for k, v in sorted(deps['inventory'].items()): f.write(f'## {k} ({len(v)})\n' + '\n'.join('  ' + x for x in v) + '\n')
    with open(f'{out}/call-graph.txt', 'w') as f:
        f.write(f'# Call graph from the real sources (commit {cm})\n# Static XCTL/LINK/START/CALL; "?x" = unresolved dynamic target\n\n## CICS transactions (CSD)  TRANSID -> PROGRAM\n')
        for t, v in sorted(csd_trans.items()): f.write(f'  {t:5} -> {v["program"]}  {v.get("description") or ""} {("["+v["module"]+"]") if v.get("module") else ""}\n')
        f.write('\n## XCTL (program -> destinations)\n')
        for n in sorted(xctl): f.write(f'  {n:9} -> {", ".join(sorted(xctl[n]))}\n')
        f.write('\n## LINK\n')
        for n in sorted(link): f.write(f'  {n:9} -> {", ".join(sorted(link[n]))}\n')
        if not link: f.write('  (none)\n')
        f.write('\n## EXEC CICS START TRANSID\n')
        for n in sorted(starts): f.write(f'  {n:9} -> {", ".join(sorted(starts[n]))}\n')
        if not starts: f.write('  (none)\n')
        f.write('\n## EXEC CICS RETURN TRANSID (pseudo-conversational)\n')
        for n in sorted(deps['return_transid']): f.write(f'  {n:9} -> {", ".join(deps["return_transid"][n])}\n')
        f.write('\n## Static CALLs\n')
        for n in sorted(progs):
            if progs[n]['calls'] or progs[n]['calls_dynamic']:
                f.write(f'  {n:9} -> {", ".join(progs[n]["calls"])}   dynamic: {", ".join(progs[n]["calls_dynamic"]) or "-"}\n')
        f.write('\n## Programs that send to a TD queue (EXEC CICS WRITEQ TD)\n')
        for n, p in sorted(progs.items()):
            for c in p['cics']:
                if c['verb'] == 'WRITEQ TD': f.write(f'  {n}: queue {c.get("queue")} -> {c.get("queue_resolved")}\n')
        f.write('\n## In-scope programs without XCTL/CALL/START callers and without a CSD transaction\n')
        callees = set(x for v in xctl.values() for x in v) | set(x for v in progs.values() for x in v['calls']) | set(x for v in starts.values() for x in v)
        trprog = {v['program'] for v in csd_trans.values()}
        for n in base_progs:
            if n not in callees and n not in trprog: f.write(f'  {n}  (job: {[j for j, _ in pgm2jcl.get(n, [])] or "none"})\n')
        f.write('\n## XCTL destinations not present as source\n')
        for t in sorted({x for v in xctl.values() for x in v if not x.startswith('?')} - set(progs)): f.write(f'  {t}\n')
    files = sorted(RW)
    with open(f'{out}/rw-matrix.md', 'w') as f:
        f.write(f'# R/W matrix of the VSAM files (commit {cm})\n\nExtracted from `EXEC CICS READ/WRITE/REWRITE/DELETE/STARTBR/READNEXT/READPREV` with FILE/DATASET resolved on the VALUE of the working-storage variable.\nLegend: R=read/browse, W=write(insert), U=rewrite, D=delete.\n\n')
        f.write('## CICS logical files -> dataset (CSD)\n\n| CICS file | DSNAME (CSD) |\n|---|---|\n')
        for k, v in sorted(csd_files.items()): f.write(f'| {k} | {v} |\n')
        f.write('\n## Online (CICS) - in-scope programs\n\n| Program | ' + ' | '.join(files) + ' |\n|---|' + '---|' * len(files) + '\n')
        for n in [n for n in base_progs if progs[n]['is_cics']]:
            f.write(f'| {n} | ' + ' | '.join(_cat(RW[x][n]) if n in RW[x] else '' for x in files) + ' |\n')
        f.write('\n### Writers (W/U/D) per CICS file\n\n| File | Writers | Read-only readers |\n|---|---|---|\n')
        for x in files:
            w = sorted(n for n, v in RW[x].items() if v & {'WRITE', 'REWRITE', 'DELETE'}); r = sorted(n for n in RW[x] if n not in w)
            f.write(f'| {x} | {", ".join(w) or "-"} | {", ".join(r) or "-"} |\n')
        f.write('\n## Batch: SELECT ... ASSIGN TO (ddname) and actual I/O\n\n| Program | COBOL file | DD | Org/access | Key | Operations | JCL that launches it (step) |\n|---|---|---|---|---|---|---|\n')
        for n in sorted(progs):
            p = progs[n]
            if p['module'] not in scope or p['is_cics'] or not p['selects']: continue
            jj = ', '.join(f'{j}:{s}' for j, s in pgm2jcl.get(n, [])) or '**no JCL**'
            for s in p['selects']:
                ops = ', '.join(f'{k}@{v}' for k, v in p['file_io'].get(s['file'], {}).items())
                f.write(f'| {n} | {s["file"]} | {s["ddname"]} | {s["org"]}/{s["access"]} | {s["record_key"] or ""}{(" alt:"+s["alt_key"]) if s["alt_key"] else ""} | {ops} | {jj} |\n')
        f.write('\n## Batch: actual DDs in the JCL per program (EXEC PGM=)\n\n')
        for n in sorted(progs):
            if progs[n]['module'] in scope and n in dd_dsn and not progs[n]['is_cics']:
                f.write(f'### {n}\n')
                for dd, ds in sorted(dd_dsn[n].items()): f.write(f'- `{dd}` -> {", ".join(sorted(ds))}\n')
        f.write('\n## In-scope batch programs without JCL\n\n' + '\n'.join(f'- {n}' for n in base_progs if not progs[n]['is_cics'] and n not in pgm2jcl) + '\n')
    with open(f'{out}/jcl-steps.md', 'w') as f:
        f.write('# JCL: job, step, EXEC PGM=, DD/DSN\n\n')
        for jn, j in sorted(jcls.items()):
            f.write(f'## {jn}  (`{j["path"]}`, job {j["job"]})\n')
            for s in j['steps']:
                f.write(f'- step `{s["step"]}` PGM={s["pgm"]} PROC={s["proc"]} PARM={s["parm"]}\n')
                for d in s['dds']:
                    if d['dsn'] not in ('SYSOUT',): f.write(f'    - {d["dd"]}: {d["dsn"]} {d["disp"] or ""}\n')
            for d in j['idcams_defs']: f.write(f'  - IDCAMS {d["kind"]} {d["name"]} KEYS({d["keys"]}) RECORDSIZE({d["recordsize"]}) {("RELATE("+d["relate"]+")") if d["relate"] else ""}\n')
            f.write('\n')
    with open(f'{out}/copybook-usage.md', 'w') as f:
        f.write('# Copybook -> programs that include them (COPY)\n\n')
        for c, u in sorted(deps['copybook_users'].items()):
            if c.startswith(sysp): continue
            f.write(f'- **{c}** ({len(u)}): {", ".join(u)}\n')

def run(repo, cfg, out):
    os.makedirs(out, exist_ok=True)
    deps = build(repo, cfg)
    json.dump(deps, open(f'{out}/deps.json', 'w'), indent=1, ensure_ascii=False, default=sorted, sort_keys=True)
    write_reports(deps, cfg, out)
    return deps
