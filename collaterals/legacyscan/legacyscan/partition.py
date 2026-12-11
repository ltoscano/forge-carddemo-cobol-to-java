"""Deterministic bounded-context partitioner (rules R0..R15, see README 'Partition rules').
Input : deps.json (output of graph) + config.   Output: partition.json, partition-report.md   (schema: schemas/partition.md)
"""
import json, re, sys, os, collections

DEFAULT_PARAMS = {'W_WRITE': 3, 'W_DELETE': 3, 'W_REWRITE': 1, 'THETA_READ_SHARE': 0.60, 'NAV_MIN_FANOUT': 5, 'KERNEL_COPYBOOK_MIN_CONTEXTS': 3}

def run(cfg, out, overrides=()):
    D = json.load(open(f'{out}/deps.json'))
    params = dict(DEFAULT_PARAMS); params.update(cfg['partition'].get('params', {}))
    for a in overrides:
        k, v = a.split('='); params[k] = type(params[k])(v)
    _compute(D, cfg, out, params)
    print('partition: ok ->', out)

def _compute(D, cfg, out, PARAMS, sens=False):
    PREFIX = cfg['datasets'].get('prefix', ''); SUFFIX_RX = cfg['datasets'].get('canon_suffix_regex') or ''
    SYSP = tuple(p.upper() for p in cfg['cobol'].get('system_copybook_prefixes', [])) or ('\0',)
    P = D['programs']
    SCOPEMODS = set(D['scope_modules'])
    MSG = 'messaging'
    MSGC = cfg['partition'].get('messaging', {})
    PROMOTED = set()
    if MSGC.get('enabled'):                                                    # R0b: programs that call the MQ API
        _rx = re.compile(MSGC['call_regex']); _om = set(MSGC.get('only_modules') or [])
        PROMOTED = {n for n, p in P.items() if any(_rx.match(c) for c in p['mq']) and (p['module'] in SCOPEMODS or p['module'] in _om)}
    SCOPE = sorted({n for n, p in P.items() if p['module'] in SCOPEMODS} | PROMOTED)                                   # R0 (+R0b)
    SCOPE_SET = set(SCOPE)
    OPTIONAL = sorted(n for n, p in P.items() if p['module'] not in SCOPEMODS and n not in PROMOTED)
    EV = collections.defaultdict(list)   # evidence per program: strings "file:line ..."
    def ev(prog, msg): EV[prog].append(msg)
    def loc(prog, line): return f"{P[prog]['path']}:{line}"

    # ---------------------------------------------------------------- R1 VSAM entities
    def canon(dsn):
        d = re.sub(r'\(.*?\)$', '', dsn)
        d = d[len(PREFIX):] if PREFIX and d.startswith(PREFIX) else d
        d = re.sub(SUFFIX_RX, '', d) if SUFFIX_RX else d
        return d
    VSAM = {}
    for f, dsn in sorted(D['csd_files'].items()):
        if dsn: VSAM.setdefault(canon(dsn), []).append(f'CSD:{f}={dsn}')
    for jn, j in sorted(D['jcl'].items()):
        for df in j['idcams_defs']:
            if df['name'] and df['name'].startswith(PREFIX):
                VSAM.setdefault(canon(df['name']), []).append(f"{j['path']}:{df['kind']} {df['name']} KEYS({df['keys']})")
    KEYS = {}   # entity -> (kind, keys 'len off')
    for jn, j in sorted(D['jcl'].items()):
        for df in j['idcams_defs']:
            if df['name'] and df['keys'] and df['name'].startswith(PREFIX):
                e = canon(df['name']); k = tuple(int(x) for x in re.findall(r'\d+', df['keys']))
                KEYS.setdefault(e, {})['aix' if df['kind'] == 'ALTERNATEINDEX' else 'primary'] = {'len': k[0], 'off': k[1], 'src': f"{j['path']} {df['kind']} {df['name']}"}

    # ---------------------------------------------------------------- R2 accesses -> entities
    callers = collections.defaultdict(set)
    for n in SCOPE:
        for c in P[n]['calls']:
            if c in P: callers[c].add(n)
    def anc(n, seen=None):
        seen = seen if seen is not None else set()
        for c in sorted(callers[n]):
            if c not in seen: seen.add(c); anc(c, seen)
        return seen
    step_dd = collections.defaultdict(dict)          # prog -> dd -> (dsn, jcl path)
    for jn, j in sorted(D['jcl'].items()):
        for s in j['steps']:
            if s['pgm']:
                for dd in s['dds']:
                    step_dd[s['pgm']].setdefault(dd['dd'], (dd['dsn'], j['path']))
    glob_dd = collections.defaultdict(set)
    for pg, m in step_dd.items():
        for dd, (dsn, _) in m.items():
            if canon(dsn) in VSAM: glob_dd[dd].add(canon(dsn))
    ACC = []   # access record
    for n in SCOPE:
        p = P[n]
        for c in p['cics']:
            if 'file' in c and c['verb'] in ('READ','WRITE','REWRITE','DELETE','STARTBR','READNEXT','READPREV'):
                for fname in c['file_resolved']:
                    dsn = D['csd_files'].get(fname)
                    if not dsn: continue
                    ACC.append({'prog': n, 'entity': canon(dsn), 'verb': c['verb'], 'line': c['line'], 'via': f'CICS FILE({fname})', 'rec': c.get('into') or c.get('from'), 'how': 'csd'})
        ddsrc = [n] + sorted(anc(n))
        for s in p['selects']:
            dd = s['ddname']; dsn = None; how = None
            for q in ddsrc:
                if dd in step_dd.get(q, {}): dsn = step_dd[q][dd][0]; how = 'jcl:' + step_dd[q][dd][1] + (' (via caller ' + q + ')' if q != n else ''); break
            if dsn is None and len(glob_dd.get(dd, ())) == 1:
                ent = sorted(glob_dd[dd])[0]; dsn = PREFIX + ent; how = 'inferred:unique-ddname-in-all-JCL'
            if dsn is None or canon(dsn) not in VSAM: continue
            io = p['file_io'].get(s['file'], {})
            recs = p['file_recs'].get(s['file'], {})
            for verb, line in sorted(io.items()):
                if verb.startswith('open:'):
                    if verb in ('open:INPUT', 'open:I-O') and 'READ' not in io: ACC.append({'prog': n, 'entity': canon(dsn), 'verb': 'READ', 'line': line, 'via': f"SELECT {s['file']} ASSIGN {dd}", 'rec': None, 'how': how + ' [OPEN only]'})
                    continue
                rr = (recs.get(verb) or [None])[0]
                ACC.append({'prog': n, 'entity': canon(dsn), 'verb': verb, 'line': line, 'via': f"SELECT {s['file']} ASSIGN {dd}", 'rec': rr, 'how': how})
    # effective accesses of a program = its own + those of its static CALLs (R2b)
    def eff(n):
        r = [a for a in ACC if a['prog'] == n]
        for c in sorted(P[n]['calls']):
            if c in P and c in SCOPE_SET: r += [dict(a, via=a['via'] + f' [da CALL {c}]') for a in ACC if a['prog'] == c]
        return r
    WV = {'WRITE', 'REWRITE', 'DELETE'}
    # ---------------------------------------------------------------- R3 writers
    writers = collections.defaultdict(set); readers = collections.defaultdict(set)
    for a in ACC:
        (writers if a['verb'] in WV else readers)[a['entity']].add(a['prog'])
    entities = sorted(e for e in VSAM if any(a['entity'] == e for a in ACC))
    # ---------------------------------------------------------------- R4 subsumption
    absorbed = {}
    def jac(a, b): return len(a & b) / len(a | b)
    wents = sorted(e for e in entities if writers[e])
    for e in sorted(wents, key=lambda x: (len(writers[x]), x)):
        cands = [f for f in wents if f != e and writers[e] <= writers[f]]
        if cands:
            # tightest superset (max Jaccard), then name; if the sets are equal the lower name wins
            cands.sort(key=lambda f: (-jac(writers[e], writers[f]), f))
            f = cands[0]
            if writers[e] == writers[f] and e < f: continue   # equal sets: the greater is absorbed into the lesser
            absorbed[e] = f
    def root(e):
        seen = set()
        while e in absorbed and e not in seen: seen.add(e); e = absorbed[e]
        return e
    ctx_of_entity = {e: root(e) for e in wents}
    # ---------------------------------------------------------------- R5 writer programs
    def wscore(n):
        sc = collections.Counter(); first = {}
        for a in eff(n):
            if a['verb'] in WV:
                c = ctx_of_entity[a['entity']]
                w = PARAMS['W_WRITE'] if a['verb'] == 'WRITE' else PARAMS['W_DELETE'] if a['verb'] == 'DELETE' else PARAMS['W_REWRITE']
                sc[c] += w; first[c] = min(first.get(c, 10**9), a['line'])
        return sc, first
    assign = {}; rule = {}
    for n in sorted(PROMOTED):                                                  # R0b messaging: precedes every other rule
        assign[n] = MSG; rule[n] = 'R0b'
        ev(n, f"R0b calls the MQ API ({', '.join(P[n]['mq'])}; e.g. {loc(n, P[n]['calls_line'][P[n]['mq'][0]])}) -> context {MSG}")
    for n in SCOPE:
        sc, first = wscore(n)
        if sc:
            best = sorted(sc, key=lambda c: (-sc[c], first[c], c))[0]
            assign[n] = best; rule[n] = 'R5'
            ev(n, f"R5 writes {dict(sorted(sc.items()))} -> context {best}; " + '; '.join(f"{a['verb']} {a['entity']} @{loc(a['prog'], a['line'])}" for a in eff(n) if a['verb'] in WV and a['prog'] == n))
    # ---------------------------------------------------------------- R6 reference entities (no writer)
    owner = dict(ctx_of_entity)
    def vote(e, voters):
        c = collections.Counter(assign[n] for n in voters if n in assign and rule.get(n) in ('R5', 'R8'))
        if not c: return None, c
        return sorted(c, key=lambda k: (-c[k], k))[0], c
    ref_votes = {}
    for e in entities:
        if e in owner: continue
        rd = sorted({a['prog'] for a in ACC if a['entity'] == e})
        o, c = vote(e, rd)
        if o: owner[e] = o; ref_votes[e] = ('R6', dict(sorted(c.items())))
    # ---------------------------------------------------------------- R12 callee follows the caller
    for n in SCOPE:
        if n in assign: continue
        cs = sorted(c for c in callers[n] if c in assign)
        if len(callers[n]) == 1 and cs and any(a['prog'] == n for a in ACC):
            assign[n] = assign[cs[0]]; rule[n] = 'R12'; ev(n, f"R12 single caller {cs[0]} ({loc(cs[0], P[cs[0]]['calls_line'][n])}) -> context {assign[n]}")
    # R12 runs before R8 because the caller may not be assigned yet: iterate after R8
    # ---------------------------------------------------------------- R7 navigazione
    def xctl_targets(n):
        return sorted({t for t in D['xctl'].get(n, []) if not t.startswith('?')})
    NAV = 'navigation'; KERN = 'kernel'; CONS = 'cross-context-consumers'
    for n in SCOPE:
        if n in assign: continue
        if not eff(n) and len(xctl_targets(n)) >= PARAMS['NAV_MIN_FANOUT']:
            assign[n] = NAV; rule[n] = 'R7'; ev(n, f"R7 no VSAM access, XCTL to {len(xctl_targets(n))} distinct programs: {', '.join(xctl_targets(n))}")
    # ---------------------------------------------------------------- R8 read-only -> share
    def read_share(n, own):
        ents = sorted({a['entity'] for a in eff(n)})
        cnt = collections.Counter(own[e] for e in ents if e in own)
        tot = sum(cnt.values())
        return ents, cnt, tot
    shares = {}
    def do_r8(own):
        changed = False
        for n in SCOPE:
            if n in assign: continue
            if len(callers[n]) == 1 and any(a['prog'] == n for a in ACC): continue   # R12: callee with a single caller follows the caller
            ents, cnt, tot = read_share(n, own)
            if tot == 0: continue
            top = sorted(cnt, key=lambda k: (-cnt[k], k))
            sh = {k: round(cnt[k] / tot, 3) for k in top}
            shares[n] = sh
            if sh[top[0]] >= PARAMS['THETA_READ_SHARE'] and (len(top) == 1 or sh[top[0]] > sh[top[1]]):
                assign[n] = top[0]; rule[n] = 'R8'
                ev(n, f"R8 read-only; entities read {ents}; shares {sh} >= {PARAMS['THETA_READ_SHARE']} -> {top[0]}; " + '; '.join(f"{a['verb']} {a['entity']} @{loc(a['prog'], a['line'])}" for a in eff(n) if a['prog'] == n)[:300])
            else:
                assign[n] = CONS; rule[n] = 'R8x'
                ev(n, f"R8x read-only; entities read {ents}; shares {sh}: no context with share >= {PARAMS['THETA_READ_SHARE']} and strictly dominant -> {CONS}")
            changed = True
        return changed
    do_r8(owner)
    # R12 after R8 (callee without own assigned accesses): CBSTM03B
    for n in SCOPE:
        if n in assign: continue
        cs = sorted(c for c in callers[n] if c in assign)
        if cs and any(a['prog'] == n for a in ACC):
            assign[n] = assign[cs[0]]; rule[n] = 'R12'; ev(n, f"R12 callee with its own VSAM accesses follows the caller {cs[0]} ({loc(cs[0], P[cs[0]]['calls_line'][n])}) -> {assign[n]}")
    # entities still without an owner: assigned readers
    for e in entities:
        if e in owner: continue
        rd = sorted({a['prog'] for a in ACC if a['entity'] == e})
        o, c = vote(e, rd)
        if o and o not in (NAV, KERN, CONS): owner[e] = o; ref_votes[e] = ('R6b', dict(sorted(c.items())))
    # ---------------------------------------------------------------- R9 job trigger
    JOBPGMS = {}
    for jn, j in D['jcl'].items():
        JOBPGMS[jn.replace(cfg.get('jcl', {}).get('proc_suffix', '(proc)'), '')] = sorted({s['pgm'] for s in j['steps'] if s['pgm']} - {'IDCAMS', 'SORT', 'IEBGENER'})
    for n in SCOPE:
        if n in assign or eff(n): continue
        subs = P[n].get('submits_proc') or []
        tg = [q for s_ in subs for q in JOBPGMS.get(s_, []) if q in assign]
        if tg:
            c = collections.Counter(assign[q] for q in tg); best = sorted(c, key=lambda k: (-c[k], k))[0]
            assign[n] = best; rule[n] = 'R9'
            ev(n, f"R9 sottomette PROC={subs} ({loc(n, P[n]['submits_line'][subs[0]])}) che esegue {tg} -> {best}")
    # ---------------------------------------------------------------- R10 utility tecniche -> nucleo
    for n in SCOPE:
        if n in assign: continue
        p = P[n]
        maps = [c for c in p['cics'] if c['verb'] in ('SEND MAP', 'RECEIVE MAP')]
        if not eff(n) and not maps and not xctl_targets(n):
            assign[n] = KERN; rule[n] = 'R10'
            ev(n, f"R10 no VSAM access, no BMS map, no XCTL -> technical utility; callers={sorted(callers[n])}, JCL={[j for j,jj in D['jcl'].items() if any(s['pgm']==n for s in jj['steps'])]}")
    for n in SCOPE:
        if n not in assign: assign[n] = CONS; rule[n] = 'R11'; ev(n, 'R11 unclassified remainder -> ' + CONS)
    # ---------------------------------------------------------------- contexts, labels
    LABEL = dict(cfg['partition'].get('labels', {}))   # cosmetic labels (key = anchor)
    _sh = cfg['partition'].get('shell', {})
    LABEL.update({NAV: _sh.get('navigation', 'navigation'), KERN: _sh.get('kernel', 'kernel'), CONS: _sh.get('consumers', 'consumers'), MSG: MSGC.get('label', 'messaging')})
    def lab(c): return LABEL.get(c, c.lower())
    ctxs = collections.defaultdict(list)
    for n in SCOPE: ctxs[assign[n]].append(n)
    ctx_ids = sorted(ctxs, key=lambda c: (c in (NAV, KERN, CONS), lab(c)))
    SHELL = {NAV, KERN}
    # orphans: no JCL, no CSD transaction, no XCTL/CALL caller
    tr_progs = {v['program'] for v in D['csd_transactions'].values()}
    callee_all = {x for v in D['xctl'].values() for x in v} | {c for q in P.values() for c in q['calls']}
    jcl_progs = {s['pgm'] for j in D['jcl'].values() for s in j['steps'] if s['pgm']}
    orphans = sorted(n for n in SCOPE if n not in tr_progs and n not in callee_all and n not in jcl_progs)
    # ---------------------------------------------------------------- edges between contexts
    edges = []   # (kind, from_prog, from_ctx, to, to_ctx, evidence)
    for n in SCOPE:
        for t in xctl_targets(n):
            if t in P and t in SCOPE_SET:
                edges.append(('XCTL', n, assign[n], t, assign[t], loc(n, next((c['line'] for c in P[n]['cics'] if c['verb'] == 'XCTL'), 0))))
        for c, l in sorted(P[n]['calls_line'].items()):
            if c in P and c in SCOPE_SET: edges.append(('CALL', n, assign[n], c, assign[c], loc(n, l)))
        for a in eff(n):
            if a['prog'] != n and False: pass
        seen = set()
        for a in ACC:
            if a['prog'] != n: continue
            o = owner.get(a['entity'])
            key = (a['entity'], 'W' if a['verb'] in WV else 'R')
            if key in seen: continue
            seen.add(key)
            edges.append(('DATA-' + key[1], n, assign[n], a['entity'], o, loc(n, a['line'])))
    cross = [e for e in edges if e[2] != e[4] and e[4] is not None]
    def metric(c):
        progs = len(ctxs[c])
        dom_out = {(e[0], e[1], e[3]) for e in cross if e[2] == c and e[4] not in SHELL and not e[0].startswith('XCTL')}
        # XCTL to domain contexts count, XCTL to nav/kernel do not
        dom_out |= {(e[0], e[1], e[3]) for e in cross if e[2] == c and e[0] == 'XCTL' and e[4] not in SHELL}
        dom_in = {(e[0], e[1], e[3]) for e in cross if e[4] == c and e[2] not in SHELL}
        all_out = {(e[0], e[1], e[3]) for e in cross if e[2] == c}
        all_in = {(e[0], e[1], e[3]) for e in cross if e[4] == c}
        return {'programs': progs, 'out_domain': len(dom_out), 'in_domain': len(dom_in), 'M_domain': progs + len(dom_out) + len(dom_in),
                'out_all': len(all_out), 'in_all': len(all_in), 'M_total': progs + len(all_out) + len(all_in)}
    owned = collections.defaultdict(list)
    for e, c in sorted(owner.items()): owned[c].append(e)
    cand = [c for c in ctx_ids if c not in SHELL and owned[c]]            # R15: eligible = non-shell and with >=1 owned entity
    M = {c: metric(c) for c in ctx_ids}
    chosen = sorted(cand, key=lambda c: (M[c]['M_domain'], M[c]['programs'], lab(c)))[0]
    # ---------------------------------------------------------------- copybook (R13)
    cpy_ctx = collections.defaultdict(set)
    for n in SCOPE:
        for c in P[n]['copies']: cpy_ctx[c].add(assign[n])
    cpy_class = {}
    for c, s in sorted(cpy_ctx.items()):
        if c.startswith(SYSP): cpy_class[c] = ('external-CICS', sorted(s)); continue
        k = len(s)
        cpy_class[c] = ('kernel' if k >= PARAMS['KERNEL_COPYBOOK_MIN_CONTEXTS'] else 'boundary' if k == 2 else 'private', sorted(s))
    # record -> entity -> copybook (R14)
    ent_cpy = collections.defaultdict(collections.Counter)
    for a in ACC:
        r = a.get('rec')
        if r and r in D['record_to_copybook']: ent_cpy[a['entity']][D['record_to_copybook'][r]] += 1
    ent_copybook = {e: sorted(c, key=lambda k: (-c[k], k))[0] for e, c in ent_cpy.items()}
    # key field via IDCAMS KEYS offset
    def plen(f):
        pic, us = f['pic'], f['usage']
        if not pic: return 0
        m = re.findall(r'([XA9SV]|\(\d+\))', pic.replace('S', ''))
        n = 0; toks = re.findall(r'([XA9])(?:\((\d+)\))?|V', pic.replace('S',''))
        for ch, cnt in toks:
            if ch: n += int(cnt) if cnt else 1
        if us in ('COMP-3', 'PACKED-DECIMAL'): return n // 2 + 1
        if us in ('COMP', 'BINARY', 'COMP-5'): return 2 if n <= 4 else 4 if n <= 9 else 8
        return n
    def layout(cname, rec=None):
        fs = D['copybooks'][cname]['fields']; off = 0; out = []
        stack = []
        for f in fs:
            if f['level'] == 1: continue
            if f['pic'] is None: continue
            if f['redefines']: continue
            ln = plen(f) * (f['occurs'] or 1)
            out.append({'name': f['name'], 'pic': f['pic'], 'usage': f['usage'], 'off': off, 'len': ln, 'line': f['line']}); off += ln
        return out, off
    def field_at(cname, off, ln):
        lay, _ = layout(cname)
        for f in lay:
            if f['off'] == off and f['len'] == ln: return f['name']
        return None
    keyfields = {}
    for e in sorted(ent_copybook):
        cn = ent_copybook[e]
        for kind, k in sorted(KEYS.get(e, {}).items()):
            keyfields.setdefault(e, {})[kind] = {'field': field_at(cn, k['off'], k['len']), 'len': k['len'], 'off': k['off'], 'src': k['src'], 'copybook': f"{D['copybooks'][cn]['path']}"}
    # ---------------------------------------------------------------- foreign sections
    def slug(rec): return re.sub(r'-(RECORD|DATA)$', '', rec).lower()
    contracts = {}
    for c in ctx_ids:
        own_e = owned[c]
        pub = []
        for e in own_e:
            cn = ent_copybook.get(e)
            rec = D['copybooks'][cn]['records'][0] if cn else None
            verbs = sorted({a['verb'] for a in ACC if a['entity'] == e and a['verb'] in WV and assign[a['prog']] == c})
            foreign_r = sorted({(a['prog'], assign[a['prog']]) for a in ACC if a['entity'] == e and a['verb'] not in WV and assign[a['prog']] != c})
            foreign_w = sorted({(a['prog'], assign[a['prog']], a['verb'], loc(a['prog'], a['line'])) for a in ACC if a['entity'] == e and a['verb'] in WV and assign[a['prog']] != c})
            pub.append({'entity': e, 'copybook': cn, 'record': rec, 'slug': slug(rec) if rec else None, 'keys': keyfields.get(e, {}),
                        'events_from_own_writers': [{'WRITE': 'Created', 'REWRITE': 'Updated', 'DELETE': 'Deleted'}[v] for v in verbs],
                        'read_by_foreign': [list(x) for x in foreign_r], 'written_by_foreign': [list(x) for x in foreign_w],
                        'fields': [f['name'] + ' PIC ' + (f['pic'] or '') + (' ' + f['usage'] if f['usage'] else '') for f in layout(cn)[0]] if cn else []})
        consumed = sorted({(a['entity'], owner.get(a['entity']), a['verb'] in WV) for a in ACC if assign[a['prog']] == c and owner.get(a['entity']) not in (c, None)}, key=lambda x: (str(x[1]), x[0], x[2]))
        contracts[c] = {'publishes': pub, 'consumes': [{'entity': e, 'owner': o, 'write': w} for e, o, w in consumed]}
    if sens:
        return {n: lab(assign[n]) for n in SCOPE}
    # ---------------------------------------------------------------- output JSON
    partition = {'params': PARAMS, 'scope_programs': SCOPE, 'optional_module_programs_out_of_scope': OPTIONAL,
                 'vsam_entities': {e: VSAM[e] for e in sorted(VSAM)}, 'entity_writers': {e: sorted(writers[e]) for e in entities},
                 'entity_readers': {e: sorted(readers[e]) for e in entities}, 'absorbed': dict(sorted(absorbed.items())),
                 'entity_owner': dict(sorted(owner.items())), 'ref_votes': {k: v for k, v in sorted(ref_votes.items())},
                 'assignment': {n: {'context': assign[n], 'label': lab(assign[n]), 'rule': rule[n]} for n in SCOPE},
                 'contexts': {lab(c): {'anchor': c, 'programs': sorted(ctxs[c]), 'owned_entities': owned[c]} for c in ctx_ids},
                 'orphans': orphans, 'metrics': {lab(c): M[c] for c in ctx_ids}, 'chosen_for_skeleton': lab(chosen), 'chosen_anchor': chosen,
                 'copybook_class': {k: {'class': v[0], 'contexts': [lab(x) for x in v[1]]} for k, v in cpy_class.items()},
                 'entity_copybook': ent_copybook, 'key_fields': keyfields, 'contracts': {lab(c): v for c, v in contracts.items()},
                 'cross_edges': [list(e) for e in sorted(cross, key=lambda e: (e[0], e[1], str(e[3])))], 'shares': shares}
    json.dump(partition, open(f'{out}/partition.json', 'w'), indent=1, ensure_ascii=False, sort_keys=True)

    SENS = []
    base_assign = {n: lab(assign[n]) for n in SCOPE}
    for k, vals in [('THETA_READ_SHARE', ['0.5', '0.7', '0.8']), ('NAV_MIN_FANOUT', ['2', '8', '13']), ('W_REWRITE', ['2', '3', '4']), ('KERNEL_COPYBOOK_MIN_CONTEXTS', ['2', '4'])]:
        for v in vals:
            if k not in PARAMS: continue
            a_ = _compute(D, cfg, out, dict(PARAMS, **{k: type(PARAMS[k])(v)}), sens=True)
            diff = {n: (base_assign[n], a_[n]) for n in SCOPE if a_[n] != base_assign[n]}
            SENS.append((k, v, diff))
    partition['sensitivity'] = [{'param': k, 'value': v, 'changes': d} for k, v, d in SENS]
    json.dump(partition, open(f'{out}/partition.json', 'w'), indent=1, ensure_ascii=False, sort_keys=True)
    # ---------------------------------------------------------------- report
    L = []
    w = L.append
    w('## Generated output: partition (from `partition.py`)\n')
    w(f"> Generated by `partition.py` reading `deps.json` (commit `{D['commit'][:7] or 'unknown'}`). Parameters: `{json.dumps(PARAMS)}`. Do not edit by hand: regenerate with `python3 -m legacyscan partition`.\n")
    w('### VSAM data entities and owners (R1-R4, R6)\n')
    w('| Entity (R1) | Dataset (evidence) | Writers (R3) | Readers | Absorbed into (R4) | Owner | How |\n|---|---|---|---|---|---|---|')
    for e in entities:
        how = 'R3/R4: context of the writers' if e in ctx_of_entity else (ref_votes[e][0] + ' votes ' + json.dumps(ref_votes[e][1]) if e in ref_votes else '—')
        w(f"| {e} | {VSAM[e][0]} | {', '.join(sorted(writers[e])) or '—'} | {', '.join(sorted(readers[e] - writers[e])) or '—'} | {absorbed.get(e, '')} | {lab(owner[e]) if e in owner else '—'} | {how} |")
    w('\n### Partition of the 31 COBOL programs (base)\n')
    w('| Context | Programs | Rule | Main evidence (file:line) |\n|---|---|---|---|')
    for c in ctx_ids:
        for n in sorted(ctxs[c]):
            w(f"| **{lab(c)}** | {n} | {rule[n]} | {EV[n][0].replace('|', '/')[:330] if EV[n] else ''} |")
    w('\n### Isolation metric (R15) and choice of the context for the skeleton\n')
    w('`M_domain = #programs + #outgoing edges + #incoming edges`, only edges to/from domain contexts (navigation and kernel excluded). `M_total` includes them.\n')
    w('| Context | Programs | Edges out (domain) | Edges in (domain) | **M_domain** | M_total | Eligible |\n|---|---|---|---|---|---|---|')
    for c in sorted(ctx_ids, key=lambda c: (M[c]['M_domain'], lab(c))):
        m = M[c]
        w(f"| {lab(c)} | {m['programs']} | {m['out_domain']} | {m['in_domain']} | **{m['M_domain']}** | {m['M_total']} | {'yes' if c in cand else 'no'} |")
    w(f"\n**Chosen: `{lab(chosen)}`** (minimum M_domain among the eligible ones; tie-break: fewer programs, then name).\n")
    w('### Copybook condivisi (R13)\n')
    w('| Copybook | Class | Contexts that include it |\n|---|---|---|')
    for k, v in sorted(cpy_class.items()):
        if v[0] in ('kernel', 'boundary', 'external-CICS') or True: w(f"| {k} | {v[0]} | {', '.join(lab(x) for x in v[1])} |")
    w('\n### Edges between contexts (XCTL / CALL / data access to an entity of another owner)\n')
    w('| Type | From (program, context) | To | Target context | Evidence |\n|---|---|---|---|---|')
    for e in sorted(cross, key=lambda e: (e[2], e[0], e[1], str(e[3]))):
        if e[0] == 'XCTL' and e[4] in SHELL and e[2] not in SHELL: continue   # listed only in aggregate
        w(f"| {e[0]} | {e[1]} ({lab(e[2])}) | {e[3]} | {lab(e[4])} | {e[5]} |")
    nx = collections.Counter(lab(e[2]) for e in cross if e[0] == 'XCTL' and e[4] in SHELL and e[2] not in SHELL)
    w(f"\nXCTL from domain contexts to navigation/kernel (return to menu / signon), not listed one by one: {json.dumps(dict(sorted(nx.items())))}.\n")
    w('### Minimal contract per context (from the copybooks)\n')
    w('Naming conventions **derived from a template** (not present in the code): `GET /{slug}/{key-field}` for reads, `POST|PUT|DELETE /{slug}` for writes, event `{Slug}Created|Updated|Deleted`; `slug` = name of the copybook 01 record without `-RECORD`/`-DATA`, lower case. Field names, PICs, keys and offsets come from copybooks and IDCAMS.\n')
    for c in ctx_ids:
        k = contracts[c]; w(f"#### {lab(c)}\n")
        w(f"- Programs: {', '.join(sorted(ctxs[c]))}")
        if not k['publishes']: w('- Owned entities: none')
        for p_ in k['publishes']:
            kf = p_['keys'].get('primary', {})
            w(f"- Entity **{p_['entity']}** — copybook `{p_['copybook']}` record `{p_['record']}`, primary key `{kf.get('field')}` (KEYS len {kf.get('len')} off {kf.get('off')}; {kf.get('src')})" + (f", AIX `{p_['keys']['aix'].get('field')}`" if 'aix' in p_['keys'] else ''))
            if p_['slug']: w(f"  - Read API: `GET /{p_['slug']}/{{{(kf.get('field') or '').lower()}}}`" + (f"; by alternate key `GET /{p_['slug']}?{(p_['keys']['aix'].get('field') or '').lower()}=`" if 'aix' in p_['keys'] else ''))
            if p_['events_from_own_writers']: w(f"  - Events published: " + ', '.join(f"`{(p_['slug'] or '').title().replace('-', '')}{x}`" for x in p_['events_from_own_writers']))
            if p_['read_by_foreign']: w(f"  - Read by other contexts: {', '.join(f'{a} ({lab(b)})' for a, b in p_['read_by_foreign'])}")
            if p_['written_by_foreign']: w(f"  - **Written by other contexts (command to expose)**: {'; '.join(f'{a} ({lab(b)}) {v} @{l}' for a, b, v, l in p_['written_by_foreign'])}")
        if k['consumes']: w('- Consumes: ' + '; '.join(f"{x['entity']} ({'write' if x['write'] else 'read'}) from {lab(x['owner'])}" for x in k['consumes']))
        w('')
    mq_progs = sorted(n for n in SCOPE if assign[n] == MSG)
    if mq_progs:
        w('### Messaging contract (from `mq_facts` and `layouts`, rule R0b)\n')
        w('| Program | Transaction (CSD) | Role | Queue | Evidence |\n|---|---|---|---|---|')
        for n in mq_progs:
            mf = P[n]['mq_facts'] or {}
            tr = ','.join(sorted(t for t, v in D['csd_transactions'].items() if v['program'] == n)) or '-'
            if mf.get('trigger_retrieve'): w(f"| {n} | {tr} | INPUT (consumes request) | not fixed: name from the trigger message `MQTM-QNAME` (EXEC CICS RETRIEVE INTO(MQTM)) | {loc(n, mf['trigger_retrieve'][0])} |")
            for q in mf.get('queue_literals', []):
                w(f"| {n} | {tr} | {'ERRORS (publishes)' if 'ERROR' in q['target'] else 'REPLY (publishes reply)' if 'REPLY' in q['target'] else 'QUEUE'} | `{q['literal']}` (variable {q['target']}) | {loc(n, q['line'])} |")
        w('')
        w('| Program | MQ options (flag) | Line |\n|---|---|---|')
        for n in mq_progs:
            for o in (P[n]['mq_facts'] or {}).get('options', []):
                if o['flags']: w(f"| {n} | {o['stmt']}: {' + '.join(o['flags'])} | {loc(n, o['line'])} |")
            for wi in (P[n]['mq_facts'] or {}).get('wait_interval', []): w(f"| {n} | MQGMO-WAITINTERVAL = {wi['value']} ms | {loc(n, wi['line'])} |")
            for sp in (P[n]['mq_facts'] or {}).get('syncpoint', []): w(f"| {n} | EXEC CICS SYNCPOINT | {loc(n, sp)} |")
        w('')
        for n in mq_progs:
            for ln_, fl in sorted(P[n].get('layouts', {}).items()):
                if not fl: continue
                w(f"- Layout `{ln_}` in {n} ({loc(n, fl[0]['line'])}): " + ', '.join(f"`{f['name']}` PIC {f['pic']}" + (f" VALUE {f['value']}" if f['value'] is not None else '') for f in fl if f['pic']))
        w('')
    w('### Sensitivity to the parameters (full recomputation, one parameter at a time)\n')
    w('| Parameter | Value | Programs that change context |\n|---|---|---|')
    for k, v, d in SENS:
        w(f"| {k} | {v} (base {PARAMS[k]}) | " + ('none' if not d else '; '.join(f'{n}: {a}->{b}' for n, (a, b) in sorted(d.items()))) + ' |')
    w('')
    w('### Elements not resolved by the rules (input for "Open points")\n')
    w('- VSAM entities accessed by programs but without an assigned owner: ' + (', '.join(e for e in entities if e not in owner) or 'none'))
    w('- Programs assigned by R8x (no dominant context): ' + (', '.join(n for n in SCOPE if rule[n] == 'R8x') or 'none'))
    w('- Programs assigned by R12 (callee following its caller): ' + (', '.join(n for n in SCOPE if rule[n] == 'R12') or 'none'))
    w('- Programs with a dominant share within 0.10 of the THETA threshold: ' + (', '.join(f"{n} ({max(v.values())})" for n, v in sorted(shares.items()) if abs(max(v.values()) - PARAMS['THETA_READ_SHARE']) < 0.10 and rule.get(n) in ('R8',)) or 'none'))
    w('- Entities assigned by vote (R6/R6b), hence not by write: ' + '; '.join(f"{e} -> {lab(owner[e]) if e in owner else '—'} {json.dumps(v[1])}" for e, v in sorted(ref_votes.items())))
    w('')
    w('### Orphan programs / without entry point\n')
    w(', '.join(orphans) or 'none')
    w(f"\n(criterion: no CSD transaction, no JCL with `EXEC PGM=`, no incoming XCTL/CALL)\n")
    w('### Programs of the optional modules (outside the R0 perimeter)\n')
    w(', '.join(OPTIONAL))
    open(f'{out}/partition-report.md', 'w').write('\n'.join(L) + '\n')
    print('chosen:', lab(chosen)); 
    for c in ctx_ids: print(f'{lab(c):24} {sorted(ctxs[c])}  M={M[c]["M_domain"]}')

