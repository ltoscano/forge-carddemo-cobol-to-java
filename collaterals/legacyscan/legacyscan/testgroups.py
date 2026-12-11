"""Test-group generator: integration components between contexts, pairs of linked contexts, critical end-to-end flows.
Input : deps.json, partition.json (+ config test_groups.entry_program / max_path)
Output: test-groups.json (schema: schemas/test-groups.md)"""
import json, collections

def run(repo, cfg, out):
    D = json.load(open(f'{out}/deps.json')); Pt = json.load(open(f'{out}/partition.json'))
    A = Pt['assignment']; lab = lambda n: A[n]['label']
    sh = cfg['partition'].get('shell', {})
    SHELL = {sh.get('navigation', 'navigation'), sh.get('kernel', 'kernel')}
    tg = cfg.get('test_groups', {}); MAX_PATH = tg.get('max_path', 4); entry = tg.get('entry_program')
    anchor2lab = {v['anchor']: k for k, v in Pt['contexts'].items()}
    edges = collections.defaultdict(list)
    for kind, fp, fc, to, tc, evd in Pt['cross_edges']:
        a, b = anchor2lab.get(fc), anchor2lab.get(tc)
        if b is None or a is None or a == b: continue
        edges[tuple(sorted((a, b)))].append({'kind': kind, 'from': fp, 'to': to, 'evidence': evd, 'direction': f'{a}->{b}'})
    dom = {k: v for k, v in edges.items() if not (set(k) & SHELL)}
    parent = {c: c for c in Pt['contexts'] if c not in SHELL}
    def find(x):
        while parent[x] != x: parent[x] = parent[parent[x]]; x = parent[x]
        return x
    for a, b in dom: parent[find(a)] = find(b)
    comps = collections.defaultdict(list)
    for c in sorted(parent): comps[find(c)].append(c)
    pair_groups = [{'contexts': list(k), 'edges': v, 'edge_count': len(v), 'programs_to_start': sorted({e['from'] for e in v} | {e['to'] for e in v if e['to'] in A})} for k, v in sorted(dom.items())]
    shell_pairs = [{'contexts': list(k), 'edge_count': len(v)} for k, v in sorted(edges.items()) if set(k) & SHELL]
    xctl = {n: [t for t in v if t in A] for n, v in D['xctl'].items() if n in A}
    def bfs(src, dst):
        q = collections.deque([[src]]); seen = {src}
        while q:
            p = q.popleft()
            if p[-1] == dst: return p
            for t in sorted(xctl.get(p[-1], [])):
                if t not in seen: seen.add(t); q.append(p + [t])
        return None
    trans_of = {v['program']: k for k, v in D['csd_transactions'].items()}
    online = []
    if entry:
        writers = sorted({w for e, ws in Pt['entity_writers'].items() for w in ws if D['programs'][w]['is_cics']})
        for w in writers:
            p = bfs(entry, w); ents = sorted(e for e, ws in Pt['entity_writers'].items() if w in ws)
            online.append({'id': f'ONLINE-{trans_of.get(w, w)}', 'entry': entry, 'path': p, 'path_len_ok': bool(p) and len(p) <= MAX_PATH,
                           'transactions': [trans_of.get(x) for x in (p or [])], 'contexts': sorted({lab(x) for x in (p or [])}), 'writes': ents,
                           'owner_contexts_written': sorted({Pt['entity_owner'].get(e) for e in ents} - {None}), 'why_critical': 'writes persistent entities; path from the entry point via XCTL'})
    jobs = D.get('scheduler_jobs', {})
    prod = {c: j for j, v in jobs.items() for c in v['out']}
    nxt = collections.defaultdict(list)
    for j, v in sorted(jobs.items()):
        for c in v['in']:
            if c in prod and prod[c] != j: nxt[prod[c]].append(j)
    roots = sorted(j for j in jobs if not any(c in prod and prod[c] != j for c in jobs[j]['in']))
    def chains(j, path=()):
        path = path + (j,); ns = sorted(set(nxt.get(j, [])))
        if not ns: yield list(path); return
        for n in ns:
            if n not in path: yield from chains(n, path)
    jcl_pgm = {}
    for jn, jj in D['jcl'].items():
        for s in jj['steps']:
            if s['pgm']: jcl_pgm.setdefault(jn.replace(cfg.get('jcl', {}).get('proc_suffix', '(proc)'), ''), []).append(s['pgm'])
    batch = []
    for r in roots:
        for ch in chains(r):
            if len(ch) < 2: continue
            mem = [jobs[j].get('member') or jobs[j].get('job') or j for j in ch]   # keys are '<folder>/<job>'; the JCL member runs
            pgms = [[p for p in jcl_pgm.get(m, []) if p in A] for m in mem]
            batch.append({'id': 'BATCH-' + '>'.join(ch), 'folder': jobs[ch[0]]['folder'], 'jobs': ch, 'members': mem, 'cobol_programs': pgms,
                          'contexts': sorted({lab(p) for ps in pgms for p in ps}), 'source': 'scheduler (INCOND/OUTCOND)'})
    single = [{'id': 'BATCH-' + jn, 'jobs': [jn], 'cobol_programs': [[p for p in jcl_pgm.get(jn, []) if p in A]], 'contexts': sorted({lab(p) for p in jcl_pgm.get(jn, []) if p in A})}
              for jn in sorted(jcl_pgm) if any(p in A for p in jcl_pgm[jn]) and jn not in {m for b in batch for m in b['members']}]
    cross = []
    for e, ws in sorted(Pt['entity_writers'].items()):
        for w in ws:
            for r in Pt['entity_readers'].get(e, []):
                if w in A and r in A and lab(w) != lab(r) and r not in ws:
                    cross.append({'id': f'DATA-{e}-{w}->{r}', 'entity': e, 'writer': w, 'reader': r, 'writer_ctx': lab(w), 'reader_ctx': lab(r),
                                  'runtime': ('online' if D['programs'][w]['is_cics'] else 'batch') + '->' + ('online' if D['programs'][r]['is_cics'] else 'batch')})
    res = {'params': {'MAX_PATH': MAX_PATH, 'SHELL_CONTEXTS': sorted(SHELL), 'entry_program': entry}, 'unit_groups': {k: v['programs'] for k, v in sorted(Pt['contexts'].items())},
           'integration_components': sorted(sorted(v) for v in comps.values()), 'integration_pairs': pair_groups, 'shell_pairs': shell_pairs,
           'critical_flows': {'online_xctl': online, 'batch_scheduler': batch, 'batch_standalone': single, 'cross_context_data': cross},
           'scheduler_jobs': {j: jobs[j] for j in sorted(jobs)}}
    json.dump(res, open(f'{out}/test-groups.json', 'w'), indent=1, ensure_ascii=False, sort_keys=True)
    print('test-groups: components', res['integration_components'])
