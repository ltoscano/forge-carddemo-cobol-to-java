#!/usr/bin/env python3
"""Build one card per program, and the dependency graph, from extracted facts. Deterministic.

Usage:
  build_cards.py --deps <deps.json> --inventory <inventory.json> --out <dir> [--notes <dir>]

Inputs
  deps.json       facts extracted from the legacy, in the schema documented in references/facts-schema.md
                  (the schema of the `legacyscan scan` output; another extractor needs an adapter to it)
  inventory.json  the independent census written by tools/inventory.py (used for the program family)
  notes dir       optional: <PROGRAM>.md files written by a model (purpose, explanation of what the
                  extraction could not resolve). They are copied into the card and labelled as such.

Outputs under --out
  cards/<PROGRAM>.json   the card (format in references/card-format.md)
  cards/<PROGRAM>.md     the same card, readable
  graph.json             nodes and edges derived from the cards
  index.md               one line per program
  data-stores.md         per data store: the programs that write it and those that only read it

Nothing here is guessed: a fact the extraction does not give is absent or listed under `unresolved`.
Standard library only; sorted output; two runs on the same inputs give identical files.
"""
import argparse
import json
import os
import re

READ_VERBS = {'READ', 'STARTBR', 'READNEXT', 'READPREV', 'ENDBR', 'RESETBR'}
WRITE_VERBS = {'WRITE', 'REWRITE', 'DELETE'}
SQL_READ = {'SELECT', 'DECLARE', 'OPEN', 'FETCH', 'CLOSE'}
SQL_WRITE = {'INSERT', 'UPDATE', 'DELETE', 'MERGE'}
SYSTEM_DSN = {'SYSOUT', '*inline*', None}


def ev(path, line, expect=None):
    e = {'at': f'{path}:{line}'}
    if expect:
        e['expect'] = expect
    return e


def strip_quotes(s):
    return s.strip("'\"") if isinstance(s, str) else s


def build(deps, inv):
    progs = deps['programs']
    fam = {os.path.basename(p).rsplit('.', 1)[0].upper(): v for p, v in inv.get('cobol', {}).items()}
    in_tree = set(progs)
    tx_of, callers, ctl_from, jobs_of = {}, {}, {}, {}
    for tx, t in sorted(deps.get('csd_transactions', {}).items()):
        tx_of.setdefault(t.get('program'), []).append(tx)
    for src, p in progs.items():
        for tgt in p.get('calls', []):
            callers.setdefault(tgt, []).append(src)
    for kind in ('xctl', 'link', 'start'):
        for src, tgts in deps.get(kind, {}).items():
            for tgt in tgts:
                ctl_from.setdefault(tgt, []).append({'program': src, 'kind': kind.upper()})
    for job, j in sorted(deps.get('jcl', {}).items()):
        for st in j.get('steps', []):
            if st.get('pgm') in in_tree:
                jobs_of.setdefault(st['pgm'], []).append({'job': job, 'step': st.get('step'), 'path': j.get('path'),
                                                         'parm': st.get('parm'), 'dds': st.get('dds', [])})
    cards = {}
    for name in sorted(progs):
        p = progs[name]
        path = p['path']
        unresolved = []
        f = fam.get(name, {})
        card = {'program': name, 'path': path, 'module': p.get('module'), 'lines': f.get('lines'),
                'code_lines': p.get('loc'), 'family': f.get('family')}
        # ---- how it starts
        jobs = [{'job': j['job'], 'step': j['step'], 'path': j['path'], 'parm': j['parm']} for j in jobs_of.get(name, [])]
        starts = {'transactions': sorted(tx_of.get(name, [])), 'jobs': jobs,
                  'called_by': sorted(set(callers.get(name, []))),
                  'control_from': sorted(ctl_from.get(name, []), key=lambda x: (x['program'], x['kind']))}
        if not any(starts.values()):
            unresolved.append('nothing in the extracted facts starts this program (no transaction, job step, CALL or '
                              'transfer of control): find how it is started, or record it as unreferenced')
        card['starts'] = starts
        # ---- data, screens, messages
        data = {}

        def store(key, **kw):
            d = data.setdefault(key, {'store': key, 'dataset': None, 'access': None, 'operations': [], 'records': [], 'evidence': []})
            for k, v in kw.items():
                if isinstance(d[k], list):
                    for x in (v if isinstance(v, list) else [v]):
                        if x is not None and x not in d[k]:
                            d[k].append(x)
                elif v is not None:
                    d[k] = v
            return d

        screens_in, screens_out, xctl_ev, other_cics = [], [], [], {}
        for c in p.get('cics', []):
            verb, line = c['verb'], c['line']
            files = c.get('file_resolved') or ([strip_quotes(c['file'])] if c.get('file') else [])
            if files and verb.split()[0] in READ_VERBS | WRITE_VERBS:
                for fl in files:
                    store(fl, access='cics', dataset=deps.get('csd_files', {}).get(fl), operations=verb.split()[0],
                          records=c.get('into') or c.get('from'), evidence=ev(path, line, verb.split()[0]))
                    if fl not in deps.get('csd_files', {}):
                        unresolved.append(f'CICS file {fl} (line {line}) has no file definition in the extracted resource definitions')
                if not c.get('file_resolved'):
                    unresolved.append(f'file name of {verb} at line {line} is the variable {c.get("file")}: not resolved to a literal')
            elif verb.split()[0] == 'RECEIVE' and c.get('map'):
                screens_in.append({'map': strip_quotes(c['map']), 'mapset': strip_quotes(c.get('mapset')), 'evidence': ev(path, line, 'RECEIVE')})
            elif verb.split()[0] == 'SEND' and c.get('map'):
                screens_out.append({'map': strip_quotes(c['map']), 'mapset': strip_quotes(c.get('mapset')), 'evidence': ev(path, line, 'SEND')})
            else:
                other_cics[verb] = other_cics.get(verb, 0) + 1
        selects = {s['file']: s for s in p.get('selects', [])}
        for fl, io in sorted(p.get('file_io', {}).items()):
            s = selects.get(fl, {})
            dd = s.get('ddname')
            dsns = sorted({d.get('dsn') for j in jobs_of.get(name, []) for d in j['dds'] if d.get('dd') == dd and d.get('dsn') not in SYSTEM_DSN})
            via = None
            if not dsns and not jobs_of.get(name):
                # a subprogram runs inside the job step of its caller: its DD names are defined there
                for caller in sorted(set(callers.get(name, []))):
                    found = sorted({d.get('dsn') for j in jobs_of.get(caller, []) for d in j['dds'] if d.get('dd') == dd and d.get('dsn') not in SYSTEM_DSN})
                    if found:
                        dsns, via = found, caller
                        break
            key = dd or fl
            for verb, line in sorted(io.items()):
                if verb.startswith('open:'):
                    continue
                store(key, access='batch', dataset=', '.join(dsns) if dsns else None, operations=verb,
                      records=p.get('file_recs', {}).get(fl, {}).get(verb, []), evidence=ev(path, line, verb))
            if all(v.startswith('open:') for v in io):
                # a file the program opens and never reads or writes is still data it needs to run
                verb, line = sorted(io.items())[0]
                store(key, access='batch', dataset=', '.join(dsns) if dsns else None, operations='OPEN', evidence=ev(path, line, 'OPEN'))
            if key in data:
                data[key]['file'] = fl
                data[key]['organization'] = s.get('org')
                data[key]['open_modes'] = sorted(v.split(':', 1)[1] for v in io if v.startswith('open:'))
                if via:
                    data[key]['dataset_from_job_of_caller'] = via
                if not dsns:
                    unresolved.append(f'DD name {key} is not resolved to a dataset: no job step that runs this program defines it')
        def opened(d, modes):
            return 'OPEN' in d['operations'] and set(d.get('open_modes', [])) & modes
        inputs_data = sorted((d for d in data.values() if set(d['operations']) & READ_VERBS or opened(d, {'INPUT', 'I-O'})), key=lambda d: d['store'])
        outputs_data = sorted((d for d in data.values() if set(d['operations']) & WRITE_VERBS or opened(d, {'OUTPUT', 'EXTEND', 'I-O'})), key=lambda d: d['store'])
        sql_in, sql_out = [], []
        for s in p.get('sql_stmts', []):
            item = {'verb': s['verb'], 'table': s.get('table'), 'evidence': ev(path, s['line'], s['verb'])}
            if s['verb'] in SQL_WRITE:
                sql_out.append(item)
            elif s['verb'] in SQL_READ:
                sql_in.append(item)
        mq_in, mq_out = [], []
        for a in (p.get('mq_facts') or {}).get('api_calls', []):
            item = {'api': a['name'], 'evidence': ev(path, a['line'], a['name'])}
            if a['name'] == 'MQGET':
                mq_in.append(item)
            elif a['name'].startswith('MQPUT'):
                mq_out.append(item)
        if p.get('dli'):
            unresolved.append('uses IMS (DL/I): segments read and written are not extracted')
        card['inputs'] = {'linkage_parameters': f.get('procedure_division_using'), 'screens': screens_in, 'data': inputs_data,
                          'sql': sql_in, 'messages': mq_in, 'ims': bool(p.get('dli'))}
        card['outputs'] = {'screens': screens_out, 'data': outputs_data, 'sql': sql_out, 'messages': mq_out,
                           'jobs_submitted': [{'job': j, 'evidence': ev(path, p.get('submits_line', {}).get(j))} for j in sorted(p.get('submits_proc', []))]}
        # ---- control
        calls = [{'target': t, 'in_tree': t in in_tree, 'evidence': ev(path, p.get('calls_line', {}).get(t), t)} for t in sorted(p.get('calls', []))]
        dyn = sorted(p.get('calls_dynamic', []))
        for t in dyn:
            unresolved.append(f'dynamic CALL through {t}: target not known statically')
        xc = sorted(deps.get('xctl', {}).get(name, []))
        for t in xc:
            if str(t).startswith('?'):
                unresolved.append(f'transfer of control to {t}: target not resolved')
        card['control'] = {'calls': calls, 'calls_dynamic': dyn, 'xctl': xc, 'link': sorted(deps.get('link', {}).get(name, [])),
                           'start': sorted(deps.get('start', {}).get(name, [])),
                           'return_transid': sorted(deps.get('return_transid', {}).get(name, [])),
                           'other_cics_commands': dict(sorted(other_cics.items()))}
        cps = deps.get('copybooks', {})
        card['copybooks'] = [{'name': c, 'path': cps.get(c, {}).get('path'), 'evidence': ev(path, p.get('copies_line', {}).get(c), c)}
                             for c in sorted(p.get('copies', []))]
        for c in card['copybooks']:
            if c['path'] is None:
                c['in_tree'] = False
        card['unresolved'] = sorted(set(unresolved))
        card['notes'] = None
        cards[name] = card
    return cards


def graph(cards, deps):
    nodes, edges = {}, []

    def node(i, t):
        nodes.setdefault(i, {'id': i, 'type': t})
        return i

    def edge(a, b, kind, e=None):
        x = {'from': a, 'to': b, 'kind': kind}
        if e:
            x['evidence'] = e['at']
        edges.append(x)

    for name, c in cards.items():
        me = node('PGM:' + name, 'program')
        for tx in c['starts']['transactions']:
            edge(node('TRN:' + tx, 'transaction'), me, 'STARTS')
        for j in c['starts']['jobs']:
            edge(node('JOB:' + j['job'], 'job'), me, 'EXEC')
        for k in c['control']['calls']:
            edge(me, node('PGM:' + k['target'], 'program' if k['in_tree'] else 'external-program'), 'CALL', k['evidence'])
        for kind in ('xctl', 'link', 'start'):
            for t in c['control'][kind]:
                edge(me, node('PGM:' + t, 'program' if t in cards else 'unresolved-program'), kind.upper())
        for d in c['inputs']['data']:
            edge(me, node('DATA:' + (d['dataset'] or d['store']), 'data'), 'READ', d['evidence'][0])
        for d in c['outputs']['data']:
            edge(me, node('DATA:' + (d['dataset'] or d['store']), 'data'), 'WRITE', d['evidence'][0])
        for s in c['inputs']['sql'] + c['outputs']['sql']:
            if s['table']:
                edge(me, node('TABLE:' + s['table'], 'table'), 'SQL-' + s['verb'], s['evidence'])
        for s in c['inputs']['screens']:
            edge(node('MAP:' + s['map'], 'screen'), me, 'RECEIVE', s['evidence'])
        for s in c['outputs']['screens']:
            edge(me, node('MAP:' + s['map'], 'screen'), 'SEND', s['evidence'])
        for m in c['inputs']['messages']:
            edge(node('QUEUE:in', 'queue'), me, m['api'], m['evidence'])
        for m in c['outputs']['messages']:
            edge(me, node('QUEUE:out', 'queue'), m['api'], m['evidence'])
        for j in c['outputs']['jobs_submitted']:
            edge(me, node('JOB:' + j['job'], 'job'), 'SUBMIT', j['evidence'])
        for cp in c['copybooks']:
            edge(me, node('CPY:' + cp['name'], 'copybook'), 'COPY', cp['evidence'])
    edges.sort(key=lambda e: (e['from'], e['to'], e['kind'], e.get('evidence', '')))
    return {'nodes': [nodes[k] for k in sorted(nodes)], 'edges': edges}


def render(c):
    L = [f"# {c['program']}", '', f"`{c['path']}` · module `{c['module']}` · {c['lines']} lines · family: **{c['family']}**", '']
    s = c['starts']
    L += ['## How it starts', '',
          '- transactions: ' + (', '.join(f'`{t}`' for t in s['transactions']) or 'none'),
          '- job steps: ' + ('; '.join(f"`{j['job']}`/{j['step']}" + (f" PARM=`{j['parm']}`" if j['parm'] else '') for j in s['jobs']) or 'none'),
          '- called by: ' + (', '.join(f'`{t}`' for t in s['called_by']) or 'nobody'),
          '- control received from: ' + (', '.join(f"`{t['program']}` ({t['kind']})" for t in s['control_from']) or 'nobody'), '']

    def data_rows(ds):
        if not ds:
            return ['none', '']
        R = ['| Store | Dataset | Access | Operations | Records | Evidence |', '|---|---|---|---|---|---|']
        for d in ds:
            R.append(f"| `{d['store']}` | {d['dataset'] or 'not resolved'} | {d['access']} | {', '.join(d['operations'])} | "
                     f"{', '.join(d['records']) or '-'} | {', '.join(e['at'] for e in d['evidence'][:4])} |")
        return R + ['']

    for title, side in (('What it receives', c['inputs']), ('What it produces', c['outputs'])):
        L += [f'## {title}', '']
        if side is c['inputs']:
            L += [f"- parameters through LINKAGE: {'yes' if side['linkage_parameters'] else 'no'}", f"- IMS: {'yes (segments not extracted)' if side['ims'] else 'no'}"]
        L += ['- screens: ' + (', '.join(f"`{x['map']}` ({x['evidence']['at']})" for x in side['screens']) or 'none'),
              '- messages: ' + (', '.join(f"{x['api']} ({x['evidence']['at']})" for x in side['messages']) or 'none'),
              '- SQL: ' + (', '.join(f"{x['verb']} {x['table'] or ''} ({x['evidence']['at']})".replace('  ', ' ') for x in side['sql']) or 'none')]
        if side is c['outputs']:
            L += ['- jobs submitted: ' + (', '.join(f"`{x['job']}`" for x in side['jobs_submitted']) or 'none')]
        L += ['', '**Data**', ''] + data_rows(side['data'])
    k = c['control']
    L += ['## Control', '',
          '- calls: ' + (', '.join(f"`{x['target']}`" + ('' if x['in_tree'] else ' (not in the tree)') for x in k['calls']) or 'none'),
          '- dynamic calls: ' + (', '.join(f'`{x}`' for x in k['calls_dynamic']) or 'none'),
          '- XCTL: ' + (', '.join(f'`{x}`' for x in k['xctl']) or 'none'),
          '- LINK: ' + (', '.join(f'`{x}`' for x in k['link']) or 'none'),
          '- RETURN TRANSID: ' + (', '.join(f'`{x}`' for x in k['return_transid']) or 'none'),
          '- other CICS commands: ' + (', '.join(f'{v}×{n}' for v, n in k['other_cics_commands'].items()) or 'none'), '',
          '## Copybooks', '', ', '.join(f"`{x['name']}`" + ('' if x['path'] else ' (not in the tree)') for x in c['copybooks']) or 'none', '',
          '## Not resolved by the extraction', ''] + ([f'- {u}' for u in c['unresolved']] or ['nothing']) + ['']
    if c['notes']:
        L += ['## Notes written by a model (not extracted)', '', c['notes']['text'].rstrip(), '']
    return '\n'.join(L)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--deps', required=True); ap.add_argument('--inventory', required=True)
    ap.add_argument('--out', required=True); ap.add_argument('--notes')
    a = ap.parse_args()
    deps = json.load(open(a.deps)); inv = json.load(open(a.inventory))
    cards = build(deps, inv)
    os.makedirs(os.path.join(a.out, 'cards'), exist_ok=True)
    for name, c in cards.items():
        if a.notes and os.path.exists(os.path.join(a.notes, name + '.md')):
            c['notes'] = {'source': 'written by a model, not extracted', 'text': open(os.path.join(a.notes, name + '.md'), encoding='utf-8').read()}
        with open(os.path.join(a.out, 'cards', name + '.json'), 'w') as f:
            f.write(json.dumps(c, indent=1) + '\n')
        with open(os.path.join(a.out, 'cards', name + '.md'), 'w') as f:
            f.write(render(c))
    g = graph(cards, deps)
    with open(os.path.join(a.out, 'graph.json'), 'w') as f:
        f.write(json.dumps(g, indent=1) + '\n')
    rows = ['# Program cards', '', '| Program | Family | Module | Starts | Reads | Writes | Unresolved |', '|---|---|---|---|---|---|---:|']
    for n, c in cards.items():
        st = ', '.join(c['starts']['transactions'] + [j['job'] for j in c['starts']['jobs']]) or ('called' if c['starts']['called_by'] or c['starts']['control_from'] else '-')
        rd = ', '.join(d['store'] for d in c['inputs']['data']) or '-'
        wr = ', '.join(d['store'] for d in c['outputs']['data']) or '-'
        rows.append(f"| [{n}](cards/{n}.md) | {c['family']} | {c['module']} | {st} | {rd} | {wr} | {len(c['unresolved'])} |")
    with open(os.path.join(a.out, 'index.md'), 'w') as f:
        f.write('\n'.join(rows) + '\n')
    stores = {}
    for n, c in cards.items():
        for side, key in ((c['inputs']['data'], 'readers'), (c['outputs']['data'], 'writers')):
            for d in side:
                e = stores.setdefault(d['dataset'] or d['store'], {'readers': set(), 'writers': set(), 'names': set()})
                e[key].add(n); e['names'].add(d['store'])
        for side, key in ((c['inputs']['sql'], 'readers'), (c['outputs']['sql'], 'writers')):
            for q in side:
                if q['table']:
                    e = stores.setdefault('table ' + q['table'], {'readers': set(), 'writers': set(), 'names': set()})
                    e[key].add(n)
    rows = ['# Data stores: who reads and who writes', '',
            'Derived from the cards. A store is named by its dataset when the extraction resolved it, otherwise by the',
            'name the program uses (DD name or CICS file), which may hide that two names are the same data.', '',
            '| Store | Names used by programs | Writers | Readers only |', '|---|---|---|---|']
    for k in sorted(stores):
        e = stores[k]
        rows.append(f"| {k} | {', '.join(sorted(e['names'])) or '-'} | {', '.join(sorted(e['writers'])) or '-'} | "
                    f"{', '.join(sorted(e['readers'] - e['writers'])) or '-'} |")
    with open(os.path.join(a.out, 'data-stores.md'), 'w') as f:
        f.write('\n'.join(rows) + '\n')
    un = sum(len(c['unresolved']) for c in cards.values())
    print(f"cards: {len(cards)} programs; graph {len(g['nodes'])} nodes, {len(g['edges'])} edges; {un} unresolved items -> {a.out}")


if __name__ == '__main__':
    main()
