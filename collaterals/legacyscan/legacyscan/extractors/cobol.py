"""COBOL/CICS/SQL/MQ extractor (regex on normalized text, fixed format).

Facts per program (schema: schemas/deps.md#programs): module, path, loc, program_id, copies(+_line), calls(+_line), calls_dynamic,
sql, dli, mq (CALL 'MQxxx'), submits_proc(+_line) (literal 'EXEC PROC=' in the code), cics[] (verb, line, file/program/transid/map/queue/into/from con
resolution of variable names -> literal: *_resolved), selects[] (SELECT..ASSIGN, org, access, keys), file_io (verb->line), file_recs, fd_records, is_cics.
"""
import os, re, collections
from ..plugins import Extractor
from .. import config as C
from ..cobolutil import cobol_lines, norm, norm_pos, line_of, values_in, opt, parse_data_items, blank_literals

class CobolExtractor(Extractor):
    kind = 'program'; name = 'cobol'
    def extract_all(self, repo, cfg, ctx):
        fc = cfg['cobol']['fixed_format']; cpy_path = ctx['cpy_path']
        sysprefix = tuple(p.upper() for p in cfg['cobol'].get('system_copybook_prefixes', [])) or ('\0',)
        dyn = cfg['cobol'].get('dynamic_target_tables', {}); dyn_tables = set(dyn.get('table_copybooks', [])); dyn_re = dyn.get('variable_regex')
        exts = set(cfg['cobol'].get('extensions', ['cbl']))
        exts |= {e.upper() for e in exts} | {e.lower() for e in exts}
        progs = {}
        for mod in cfg['modules']:
            for path in C.list_files(cfg, repo, mod, 'cobol', exts):
                name = os.path.splitext(os.path.basename(path))[0].upper()
                p = self._one(repo, cfg, path, mod, name, fc, cpy_path, sysprefix, dyn_tables, dyn_re)
                progs[name] = p
        return {'programs': progs}

    def _one(self, repo, cfg, path, mod, name, fc, cpy_path, sysprefix, dyn_tables, dyn_re):
        lines = cobol_lines(C.read(cfg, path), fc['indicator_col'], fc['text_end_col'])
        txt, STARTS = norm_pos(lines)
        LN = lambda pos: line_of(STARTS, pos)
        p = {'module': mod['id'], 'path': os.path.relpath(path, repo), 'loc': len(lines)}
        m = re.search(r'PROGRAM-ID\.\s*([A-Z0-9-]+)', txt); p['program_id'] = m.group(1) if m else None
        # COPY member, also written as a literal (COPY 'NAME' / COPY "NAME"), and EXEC SQL INCLUDE member,
        # which the precompiler expands like a COPY
        COPY_RE = r'''(?<![A-Z0-9-])(?:COPY|EXEC SQL INCLUDE)\s+['"]?([A-Z0-9-]+)['"]?'''
        p['copies'] = sorted(set(re.findall(COPY_RE, txt)))
        p['copies_line'] = {}
        for m in re.finditer(COPY_RE, txt): p['copies_line'].setdefault(m.group(1), LN(m.start()))
        # static CALL: the target is a literal in single or double quotes
        CALL_RE = r'''(?<![A-Z0-9-])CALL\s+['"]([A-Z0-9]+)['"]'''
        p['calls_line'] = {}
        for m in re.finditer(CALL_RE, txt): p['calls_line'].setdefault(m.group(1), LN(m.start()))
        p['submits_proc'] = sorted(set(re.findall(r'EXEC PROC=([A-Z0-9]+)', txt)))
        p['submits_line'] = {m.group(1): LN(m.start()) for m in re.finditer(r'EXEC PROC=([A-Z0-9]+)', txt)}
        p['calls'] = sorted(set(re.findall(CALL_RE, txt)))
        # dynamic CALL: searched on the text with literals blanked, so that DISPLAY 'GU CALL FAILED' is not a call
        p['calls_dynamic'] = sorted(set(re.findall(r"(?<![A-Z0-9-])CALL\s+([A-Z][A-Z0-9-]+)\s", blank_literals(txt))))
        p['sql_stmts'] = []
        for m in re.finditer(r'EXEC SQL (.*?) END-EXEC', txt):
            st = m.group(1); v = re.match(r'(SELECT|INSERT|UPDATE|DELETE|DECLARE|OPEN|FETCH|CLOSE|INCLUDE|COMMIT|ROLLBACK|WHENEVER|SET)\b', st)
            t = re.search(r'\b(?:FROM|INTO|UPDATE)\s+([A-Z][A-Z0-9_.]*)', st)
            p['sql_stmts'].append({'verb': v.group(1) if v else st.split()[0], 'table': t.group(1) if t else None, 'line': LN(m.start())})
        p['sql'] = bool(re.search(r'EXEC SQL', txt)); p['dli'] = bool(re.search(r'EXEC DLI|CBLTDLI', txt))
        p['mq'] = sorted(set(re.findall(r'''CALL\s+['"](MQ\w+)['"]''', txt)))
        # WS values (also from the included copybooks)
        vals = values_in(txt)
        for c in p['copies']:
            cp = cpy_path.get(c.upper())
            if cp and not c.upper().startswith(sysprefix):
                vals.update({k: v for k, v in values_in(norm(cobol_lines(C.read(cfg, cp), fc['indicator_col'], fc['text_end_col']))).items() if k not in vals})
        moves = collections.defaultdict(set)
        for m in re.finditer(r"(?<![A-Z0-9-])MOVE\s+'([A-Z0-9]+)'\s+TO\s+([A-Z0-9-]+)", txt):
            moves[m.group(2)].add(m.group(1))
        for m in re.finditer(r"(?<![A-Z0-9-])MOVE\s+([A-Z][A-Z0-9-]+)\s+TO\s+([A-Z0-9-]+)", txt):
            if m.group(1) in vals: moves[m.group(2)].add(vals[m.group(1)])
        menu_lits = set()
        for c in p['copies']:
            if c in dyn_tables:
                menu_lits |= set(re.findall(r"PIC X\(0?8\)\s+VALUE\s+'([A-Z0-9]{8})'", norm(cobol_lines(C.read(cfg, cpy_path[c]), fc['indicator_col'], fc['text_end_col']))))
        def resolve(v):
            if v is None: return []
            v = v.strip()
            if v.startswith("'") : return [v.strip("' ")]
            base = re.sub(r'\(.*', '', v)
            if dyn_re and re.search(dyn_re, base): return sorted(menu_lits)
            r = set(moves.get(base, set()))
            if base in vals: r.add(vals[base])
            return sorted(r) or ['?' + v]
        cics = []
        for m in re.finditer(r'EXEC CICS (.*?) END-EXEC', txt):
            s = m.group(1); cline = LN(m.start()); verb = s.split()[0]
            if verb in ('SEND','RECEIVE') and len(s.split())>1 and s.split()[1] in ('MAP','TEXT','CONTROL'):
                verb = verb+' '+s.split()[1]
            if verb == 'WRITEQ' or verb == 'READQ' or verb == 'DELETEQ':
                verb += ' ' + s.split()[1]
            rec = {'verb': verb, 'line': cline}
            for k, key in [('file','FILE|DATASET'),('program','PROGRAM'),('transid','TRANSID'),('map','MAP'),('mapset','MAPSET'),('queue','QUEUE'),('into','INTO'),('from','FROM')]:
                v = opt(s, key)
                if v: rec[k] = v
            if 'file' in rec:
                rec['file_resolved'] = resolve(rec['file'])
            if 'program' in rec:
                rec['program_resolved'] = resolve(rec['program'])
            if 'transid' in rec:
                rec['transid_resolved'] = resolve(rec['transid'])
            if 'queue' in rec: rec['queue_resolved'] = resolve(rec['queue'])
            rec['update'] = bool(re.search(r'\bUPDATE\b', s))
            cics.append(rec)
        p['cics'] = cics
        # --- batch SELECT / FD / OPEN / verbs ---
        sels = []
        for m in re.finditer(r'SELECT\s+(?:OPTIONAL\s+)?([A-Z0-9-]+)\s+ASSIGN\s+TO\s+([A-Z0-9-]+)(.*?)(?=\bSELECT\b|\bDATA DIVISION\b|$)', txt):
            body = m.group(3)
            org = re.search(r'ORGANIZATION IS (\w+)', body); acc = re.search(r'ACCESS MODE IS (\w+)', body)
            rk = re.search(r'RECORD KEY IS ([A-Z0-9-]+)', body); ak = re.search(r'ALTERNATE RECORD KEY IS ([A-Z0-9-]+)', body)
            sels.append({'line': LN(m.start()), 'file': m.group(1), 'ddname': m.group(2), 'org': org.group(1) if org else None, 'access': acc.group(1) if acc else None,
                         'record_key': rk.group(1) if rk else None, 'alt_key': ak.group(1) if ak else None})
        p['selects'] = sels
        fd2rec = {}
        for m in re.finditer(r'(?<![A-Z0-9-])FD\s+([A-Z0-9-]+)\s*\.?(.*?)(?=(?<![A-Z0-9-])FD\s|\bWORKING-STORAGE\b|\bLINKAGE\b|$)', txt):
            fd2rec[m.group(1)] = re.findall(r'(?<![0-9])01\s+([A-Z0-9-]+)', m.group(2))
            # a record defined by COPY inside the FD: its 01 levels are in the copybook
            for cm in re.finditer(r"(?<![A-Z0-9-])COPY\s+'?([A-Z0-9#$@-]+)", m.group(2)):
                cp = cpy_path.get(cm.group(1).upper())
                if cp:
                    fd2rec[m.group(1)] += [r for r in re.findall(r'(?<![0-9])01\s+([A-Z0-9-]+)', norm(cobol_lines(C.read(cfg, cp), fc['indicator_col'], fc['text_end_col']))) if r not in fd2rec[m.group(1)]]
        rec2fd = {r: f for f, rs in fd2rec.items() for r in rs}
        bio = collections.defaultdict(dict)
        for m in re.finditer(r'(?<![A-Z0-9-])OPEN\s+(INPUT|OUTPUT|I-O|EXTEND)\s+([A-Z0-9-]+)', txt):
            bio[m.group(2)].setdefault('open:' + m.group(1), LN(m.start()))
        fnames = {s['file'] for s in sels}
        for m in re.finditer(r'(?<![A-Z0-9-])READ\s+([A-Z0-9-]+)', txt):
            if m.group(1) in fnames: bio[m.group(1)].setdefault('READ', LN(m.start()))
        for m in re.finditer(r'(?<![A-Z0-9-])REWRITE\s+([A-Z0-9-]+)', txt):
            f = rec2fd.get(m.group(1)); 
            if f: bio[f].setdefault('REWRITE', LN(m.start()))
        for m in re.finditer(r'(?<![A-Z0-9-])WRITE\s+([A-Z0-9-]+)', txt):
            f = rec2fd.get(m.group(1)) or (m.group(1) if m.group(1) in fnames else None)
            if f: bio[f].setdefault('WRITE', LN(m.start()))
        for m in re.finditer(r'(?<![A-Z0-9-])DELETE\s+([A-Z0-9-]+)', txt):
            if m.group(1) in fnames: bio[m.group(1)].setdefault('DELETE', LN(m.start()))
        frec = collections.defaultdict(lambda: collections.defaultdict(list))
        for m in re.finditer(r'(?<![A-Z0-9-])READ\s+([A-Z0-9-]+)(?:\s+NEXT)?\s+INTO\s+([A-Z0-9-]+)', txt):
            frec[m.group(1)]['READ'].append(m.group(2))
        for m in re.finditer(r'(?<![A-Z0-9-])(WRITE|REWRITE)\s+([A-Z0-9-]+)\s+FROM\s+([A-Z0-9-]+)', txt):
            f = rec2fd.get(m.group(2)) or m.group(2)
            frec[f][m.group(1)].append(m.group(3))
        p['file_recs'] = {f: {v: sorted(set(r)) for v, r in d.items()} for f, d in frec.items()}
        p['fd_records'] = fd2rec
        p['file_io'] = {k: dict(sorted(v.items())) for k, v in bio.items()}
        p['is_cics'] = bool(cics)
        # --- messaging (API MQ): queues (literals assigned to *QUEUE* variables), options, trigger, message layouts ---
        mqf = {'api_calls': [{'name': m.group(1), 'line': LN(m.start())} for m in re.finditer(r'''CALL\s+['"](MQ[A-Z0-9]+)['"]''', txt)],
               'queue_literals': [{'target': m.group(2), 'literal': m.group(1), 'line': LN(m.start())} for m in re.finditer(r"MOVE '([A-Z0-9._]+)' TO ([A-Z0-9-]*QUEUE[A-Z0-9-]*)", txt)],
               'options': [{'stmt': m.group(1), 'flags': re.findall(r'(MQ(?:GMO|PMO|OO)-[A-Z-]+)', m.group(2)), 'line': LN(m.start())}
                           for m in re.finditer(r'COMPUTE (MQ[A-Z]*-OPTIONS|MQ[A-Z]+-OPTIONS) = (.*?)(?= CALL | PERFORM | MOVE | IF | EVALUATE |\.)', txt)],
               'trigger_retrieve': [LN(m.start()) for m in re.finditer(r'EXEC CICS RETRIEVE INTO\(MQTM\)', txt)],
               'syncpoint': [LN(m.start()) for m in re.finditer(r'EXEC CICS SYNCPOINT', txt)],
               'wait_interval': [{'value': m.group(1), 'line': LN(m.start())} for m in re.finditer(r'MOVE (\d+) TO MQGMO-WAITINTERVAL', txt)]}
        p['mq_facts'] = mqf if (mqf['api_calls'] or mqf['trigger_retrieve']) else None
        lre = cfg['cobol'].get('layout_regex')
        p['layouts'] = {}
        if lre:
            _, items = parse_data_items(lines)
            cur = None
            for it in items:
                if it['level'] == 1:
                    cur = it['name'] if re.search(lre, it['name']) else None
                    if cur: p['layouts'][cur] = []
                elif cur: p['layouts'][cur].append({k: it[k] for k in ('level', 'name', 'pic', 'usage', 'value', 'line')})

        return p
