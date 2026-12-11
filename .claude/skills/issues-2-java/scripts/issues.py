#!/usr/bin/env python3
"""The issues of the migration: one unit of work each, with the command that says when it is done.

Usage (from the root of the experiment):
  issues.py plan     --out <issues dir> [--decisions <issues/decisions.json>]
  issues.py manifest --out <issues dir> [--decisions ...] [--verify]
  issues.py render   --out <issues dir> --template <issue template>
  issues.py publish  --out <issues dir> [--ready <id> ...] [--dry-run]

Inputs are read from their usual places: program-cards/, bounded-contexts/contexts.json, references/,
tests/, data/, legacy/, decision-log.md, destination/.

plan      writes <out>/plan.json. Units derived by rule:
            data-<context>     the data access of a context and the interfaces it offers to the others
                               (first unit of every context that owns data)
            prog-<PROGRAM>     one per program of the cards
          and the units a person or a model adds in the decisions file (tables of a database the earlier
          steps left out, the user interface, job chains, an end-to-end run). Each unit has: context, module,
          stage (the stage of its context in the order of the contexts), its place in the context (data
          first, then called programs before their callers, then smaller programs first), what it depends
          on (the data unit of its context and of every context whose data it uses, the programs it calls,
          what the decisions add), its tests and its acceptance command. A context is worked by one agent
          at a time, in the order of the plan: contexts of the same stage proceed in parallel.
manifest  writes <out>/manifest.json: every file under legacy/ with what covers it: the unit that translates
          it, an output of an earlier step (layouts, screens, stores and loader, stubs), a unit of the
          decisions that names it, or an exclusion with its reason. A file covered by nothing is open. With
          --verify nothing is written and the exit is 1 if a file is open or the file on disk is stale.
render    writes <out>/<id>.md for every unit, from the template and the facts of the plan.
publish   creates on GitHub (command line `gh`, repository of the current folder) the labels, then one
          issue per unit in the order of the plan, each naming the issues it depends on by number, and
          records the numbers in <out>/published.json. Units already published are skipped. Every issue is
          labelled `blocked` except those named with --ready, which get `ready`. With --dry-run it prints
          what it would do and creates nothing.

Decisions file, each entry with a reason:
  {"units": [{"id": "<lower-case-with-hyphens>", "title": "...", "context": "<context id>", "after": ["<unit id>", ...],
              "covers": ["<glob under legacy>", ...], "acceptance": "<command or what shows it is done>",
              "body": "<markdown: what to build and from what>", "reason": "..."}],
   "exclusions": [{"glob": "<glob under legacy>", "reason": "..."}],
   "depends": [{"unit": "<id>", "on": "<id>", "reason": "..."}]}
Standard library only; `publish` needs `gh` signed in.
"""
import argparse, collections, hashlib
import fnmatch
import glob
import json
import os
import re
import subprocess
import sys

LABELS = {'ready': ('0e8a16', 'may be taken by an agent'), 'in-progress': ('fbca04', 'taken'), 'in-review': ('1d76db', 'pull request open'),
          'blocked': ('b60205', 'waits for the issues it depends on'), 'needs-attention': ('d93f0b', 'the source contradicts the tests, or the agent stopped'),
          'method': ('5319e7', 'a change of the method itself: may touch protected paths')}


def load(a):
    cards = {}
    for f in sorted(glob.glob('program-cards/cards/*.json')):
        c = json.load(open(f)); cards[c['program']] = c
    ctx = json.load(open('bounded-contexts/contexts.json'))
    dec = json.load(open(a.decisions)) if getattr(a, 'decisions', None) and os.path.exists(a.decisions) else {}
    return cards, ctx, dec


def plan(a):
    cards, ctx, dec = load(a)
    stage_of = {c: n for n, st in enumerate(ctx['order'], 1) for u in st for c in u['contexts']}
    ctx_of = {p['program']: c['id'] for c in ctx['contexts'] for p in c['programs']}
    cases, scen, runnable = {}, {}, {}
    for f in glob.glob('references/cases/*/*/result.json'):
        cases.setdefault(f.split('/')[2], []).append(f.split('/')[3])
    blocked = {(x['program'], x['id']): x['reasons'] for x in json.load(open('tests/cannot-set-up.json')) if x.get('reasons')} if os.path.exists('tests/cannot-set-up.json') else {}
    for f in glob.glob('tests/scenarios/*/scenarios.json'):
        p = f.split('/')[2]; ids = [s.get('id') for s in json.load(open(f)).get('scenarios', [])]
        scen[p] = len(ids); runnable[p] = sum(1 for i in ids if (p, i) not in blocked)
    log = open('decision-log.md').read() if os.path.exists('decision-log.md') else ''
    rows = re.findall(r'^\| ([A-Z]+\d+) \|(.*)$', log, re.M)
    units = []
    for c in ctx['contexts']:
        owns = [e for e in c['entities']]
        if owns:
            used_by = sorted({i['consumer'] for i in ctx['interfaces'] if i['provider'] == c['id']})
            units.append({'id': f"data-{c['id']}", 'kind': 'data', 'title': f"{c['id']}: data access and the interfaces offered to other contexts",
                          'context': c['id'], 'module': c['id'], 'stage': stage_of[c['id']], 'entities': [e['entity'] for e in owns],
                          'offers_to': used_by, 'interfaces': [i for i in ctx['interfaces'] if i['provider'] == c['id']],
                          'depends_on': [], 'programs': [], 'acceptance': 'tools/ci.sh', 'place': 0})
    have_data = {u['context'] for u in units}
    for p, c in sorted(cards.items()):
        cx = ctx_of[p]
        callees = sorted({t['target'] for t in c['control']['calls'] if t['in_tree']} | {x for x in c['control']['link'] if x in cards})
        uses = sorted({i['provider'] for i in ctx['interfaces'] if p in i['programs']})
        dep = ([f'data-{cx}'] if cx in have_data else []) + [f'data-{u}' for u in uses if u in have_data] + [f'prog-{x}' for x in callees if x != p]
        units.append({'id': f'prog-{p}', 'kind': 'program', 'title': f'{p}: translate ({c["family"]}, {c["lines"]} lines)', 'program': p,
                      'context': cx, 'module': cx, 'stage': stage_of[cx], 'source': c['path'], 'lines': c['lines'], 'family': c['family'],
                      'copybooks': [x['path'] for x in c['copybooks'] if x.get('path')], 'calls': callees, 'uses_contexts': uses,
                      'transactions': c['starts']['transactions'], 'jobs': [f"{j['job']} ({j['path']})" for j in c['starts']['jobs']],
                      'maps': sorted({s['map'] for s in c['inputs'].get('screens', [])}),
                      'tests': {'recorded_cases': sorted(cases.get(p, [])), 'scenarios': scen.get(p, 0), 'scenarios_runnable': runnable.get(p, 0),
                                'cannot_set_up': sorted({r for (pp, _), rs in blocked.items() if pp == p for r in rs})[:6],
                                'rest_on': 'recordings of the legacy program' if cases.get(p) else 'scenarios read from the source by another model: not verified by execution'},
                      'decisions': [i for i, t in rows if re.search(r'\b' + re.escape(p) + r'\b', t)],
                      'depends_on': dep, 'acceptance': f'tools/ci.sh {p}', 'place': 0})
    ids = {u['id'] for u in units}
    for x in dec.get('units', []):
        if x['id'] in ids:
            sys.exit(f"issues: decisions add a unit whose id exists already: {x['id']}")
        cx = x.get('context')
        units.append({'id': x['id'], 'kind': 'added', 'title': x['title'], 'context': cx, 'module': x.get('module', cx),
                      'stage': x.get('stage', stage_of.get(cx, len(ctx['order']))), 'needed_by': x.get('needed_by'), 'also': x.get('also', []),
                      'covers': x.get('covers', []), 'body': x.get('body', ''), 'acceptance': x.get('acceptance', 'tools/ci.sh'),
                      'depends_on': list(x.get('after', [])), 'reason': x.get('reason', ''), 'place': 0})
        ids.add(x['id'])
    by = {u['id']: u for u in units}
    # a shared unit comes before every unit of the kinds that need it: no agent writes its own copy of it
    for x in [u for u in units if u.get('needed_by')]:
        n = x['needed_by']
        hit = [u for u in units if u['id'] != x['id'] and u['kind'] in n.get('kinds', [u['kind']]) and (not n.get('families') or u.get('family') in n['families'])]
        if not hit:
            sys.exit(f"issues: {x['id']} says it is needed by {n}, and no unit matches")
        for u in hit:
            u['depends_on'].append(x['id'])
    # a pathfinder goes first and alone in its family, and may write locally what the family will share
    for x in dec.get('pathfinders', []):
        if x['unit'] not in by:
            sys.exit(f"issues: decisions name {x['unit']} a pathfinder, and it is not a unit")
        by[x['unit']]['pathfinder'] = x['for']
    # a unit on hold is not offered by tools/queue.py until the reason is removed from the decisions
    for x in dec.get('hold', []):
        for i in x['units']:
            if i not in by:
                sys.exit(f"issues: decisions hold {i}, and it is not a unit")
            by[i]['hold'] = x['reason']
    for d in dec.get('depends', []):
        if d['unit'] not in by or d['on'] not in by:
            sys.exit(f"issues: decisions make {d['unit']} depend on {d['on']}: one of them is not a unit")
        by[d['unit']]['depends_on'].append(d['on'])
    for u in units:
        u['depends_on'] = sorted(set(x for x in u['depends_on'] if x != u['id']))
        missing = [x for x in u['depends_on'] if x not in by]
        if missing:
            sys.exit(f"issues: {u['id']} depends on {', '.join(missing)}, which is not a unit")
    # order: a unit after everything it depends on; among the ready ones: stage, context, data first, smaller first
    order, done = [], set()
    key = lambda u: (u['stage'], u['context'] or '', {'data': 0, 'added': 1, 'program': 2}[u['kind']], u.get('lines', 0), u['id'])
    while len(order) < len(units):
        ready = sorted((u for u in units if u['id'] not in done and set(u['depends_on']) <= done), key=key)
        if not ready:
            sys.exit('issues: the units depend on each other in a circle: ' + ', '.join(sorted(u['id'] for u in units if u['id'] not in done)))
        order.append(ready[0]); done.add(ready[0]['id'])
    seq = {}
    for n, u in enumerate(order, 1):
        u['order'] = n; seq[u['context']] = seq.get(u['context'], 0) + 1; u['place'] = seq[u['context']]
    os.makedirs(a.out, exist_ok=True)
    with open(os.path.join(a.out, 'plan.json'), 'w') as f:
        f.write(json.dumps({'units': order, 'decisions_applied': dec}, indent=1) + '\n')
    st = {}
    for u in order:
        st.setdefault(u['stage'], set()).add(u['context'])
    print(f"plan: {len(order)} units ({sum(1 for u in order if u['kind'] == 'program')} programs, {sum(1 for u in order if u['kind'] == 'data')} data, "
          f"{sum(1 for u in order if u['kind'] == 'added')} added by decision) in {len(st)} stages: "
          + '; '.join(f"stage {k}: {', '.join(sorted(x for x in v if x))}" for k, v in sorted(st.items())) + f" -> {a.out}/plan.json")
    return 0


def common(a):
    """What several programs need: the raw material of the shared units, found before any agent starts.
    Counts, per family, the programs that copy each copybook, use each platform command and each kind of data
    operation, and the paragraphs that several programs carry (with how many bodies are the same text)."""
    cards, ctx, dec = load(a)
    fam = {}
    for p, c in cards.items():
        fam.setdefault(c['family'], []).append(p)
    def add(d, k, p):
        d.setdefault(k, set()).add(p)
    out = {'families': {}, 'note': 'a thing used by two programs or more is written once, in a shared unit, before them'}
    for f, progs in sorted(fam.items()):
        cpy, cmd, ops, par = {}, {}, {}, {}
        for p in progs:
            c = cards[p]
            for x in c['copybooks']:
                add(cpy, x['name'], p)
            for k in c['control'].get('other_cics_commands', {}):
                add(cmd, k, p)
            for k in ('xctl', 'link', 'start', 'calls', 'calls_dynamic'):
                if c['control'].get(k):
                    add(cmd, k.upper(), p)
            for side in ('inputs', 'outputs'):
                for x in c[side].get('screens', []):
                    add(cmd, x['evidence']['expect'] + ' MAP', p)
                for x in c[side].get('data', []):
                    for o in x.get('operations', []):
                        add(ops, f"{x.get('access')}: {o}", p)
                for k in ('sql', 'messages'):
                    if c[side].get(k):
                        add(ops, k, p)
            if c['inputs'].get('ims'):
                add(ops, 'ims', p)
            name, body = None, []
            src = open(os.path.join('legacy', c['path']), errors='replace').read().split('\n') + ['       END-OF-SOURCE.']
            for line in src:
                t = line[6:72]
                if not t.strip() or t[:1] in '*/':
                    continue
                m = re.match(r' ([A-Z0-9][A-Z0-9-]*)\.\s*$', t)
                if m and t[1:2] != ' ':
                    if name and not name.endswith(('DIVISION', 'SECTION')):
                        par.setdefault(name, {})[p] = hashlib.sha1(' '.join(' '.join(body).split()).encode()).hexdigest()[:10]
                    name, body = m.group(1), []
                else:
                    body.append(t)
        shared = lambda d: {k: sorted(v) for k, v in sorted(d.items(), key=lambda kv: (-len(kv[1]), kv[0])) if len(v) > 1}
        pars = {}
        for n, by_prog in par.items():
            if len(by_prog) > 1:
                same = max(collections.Counter(by_prog.values()).values())
                pars[n] = {'programs': len(by_prog), 'same_text': same}
        # the pathfinder of a family: the tested program that uses most of what is shared, the smaller at equal use
        uses = lambda p: sum(1 for d in (cpy, cmd, ops) for v in d.values() if len(v) > 1 and p in v) + sum(1 for n, bp in par.items() if len(bp) > 1 and p in bp)
        tested = sorted((-uses(p), cards[p]['lines'], p) for p in progs if glob.glob(f'references/cases/{p}/*/result.json') or os.path.exists(f'tests/scenarios/{p}/scenarios.json'))
        out['families'][f] = {'programs': len(progs), 'pathfinder': tested[0][2] if tested else None,
                              'pathfinder_candidates': [{'program': p, 'shared_things_used': -u, 'lines': l} for u, l, p in tested[:5]],
                              'copybooks': shared(cpy), 'commands': shared(cmd), 'data_operations': shared(ops),
                              'paragraphs': dict(sorted(pars.items(), key=lambda kv: (-kv[1]['programs'], kv[0])))}
    with open(os.path.join(a.out, 'common.json'), 'w') as fh:
        fh.write(json.dumps(out, indent=1) + '\n')
    for f, x in out['families'].items():
        print(f"common: {f}: {x['programs']} programs, pathfinder {x['pathfinder']}; shared by two or more: {len(x['copybooks'])} copybooks, "
              f"{len(x['commands'])} commands, {len(x['data_operations'])} data operations, {len(x['paragraphs'])} paragraphs "
              f"({sum(1 for v in x['paragraphs'].values() if v['same_text'] > 1)} with the same text in several programs)")
    print(f"common: -> {a.out}/common.json")
    return 0


def manifest(a):
    cards, ctx, dec = load(a)
    P = json.load(open(os.path.join(a.out, 'plan.json')))['units']
    by_source = {u['source']: u['id'] for u in P if u['kind'] == 'program'}
    lay = json.load(open('data/layouts.json'))['records'] if os.path.exists('data/layouts.json') else {}
    laid = {r['source'].rsplit(':', 1)[0] for r in lay.values()} | {f['at'].rsplit(':', 1)[0] for r in lay.values() for f in r['fields'][:1]}
    screens = {s['source'].rsplit(':', 1)[0] for s in json.load(open('data/screens.json'))['mapsets']} if os.path.exists('data/screens.json') else set()
    stores = json.load(open('data/stores.json'))['stores'] if os.path.exists('data/stores.json') else []
    samples = {s['sample'] for s in stores if s.get('sample')}
    copied = {x['path'] for c in cards.values() for x in c['copybooks'] if x.get('path')}
    stubs = {os.path.splitext(f)[0].upper() for f in os.listdir('references/stubs')} if os.path.isdir('references/stubs') else set()
    rows, open_ = [], 0
    for root, _, files in os.walk('legacy'):
        for f in sorted(files):
            rel = os.path.relpath(os.path.join(root, f), 'legacy')
            cov = None
            if rel in by_source:
                cov = f'unit {by_source[rel]}'
            elif rel in copied or rel in laid:
                cov = 'data/layouts.json (record layouts); translated with the programs that copy it'
            elif rel in screens:
                cov = 'data/screens.json (screen inventory)'
            elif rel in samples:
                cov = 'data/stores.json (sample data, loaded by the loader)'
            for u in P:
                if cov is None and u['kind'] == 'added' and any(fnmatch.fnmatch(rel, g) for g in u.get('covers', [])):
                    cov = f"unit {u['id']}"
            for x in dec.get('exclusions', []):
                if cov is None and fnmatch.fnmatch(rel, x['glob']):
                    cov = f"excluded: {x['reason']}"
            open_ += cov is None
            rows.append({'file': rel, 'covered_by': cov})
    rows.sort(key=lambda r: r['file'])
    txt = json.dumps({'files': len(rows), 'open': open_, 'manifest': rows}, indent=1) + '\n'
    path = os.path.join(a.out, 'manifest.json')
    if a.verify:
        ok = os.path.exists(path) and open(path).read() == txt
        print(f"manifest: {len(rows)} files of the legacy, {open_} covered by nothing; the file on disk " + ('is current' if ok else 'is STALE or missing'))
        return 0 if ok and not open_ else 1
    open(path, 'w').write(txt)
    kinds = {}
    for r in rows:
        if r['covered_by'] is None:
            k = os.path.dirname(r['file']) + '/*' + os.path.splitext(r['file'])[1]
            kinds[k] = kinds.get(k, 0) + 1
    print(f"manifest: {len(rows)} files of the legacy; {len(rows) - open_} covered, {open_} open -> {path}")
    for k, n in sorted(kinds.items()):
        print(f'  OPEN {n:>3}  {k}')
    return 0


def render(a):
    P = json.load(open(os.path.join(a.out, 'plan.json')))['units']
    by = {u['id']: u for u in P}
    tpl = open(a.template).read()
    for u in P:
        dep = '\n'.join(f"- `{d}`: {by[d]['title']}" for d in u['depends_on']) or '- nothing'
        if u['kind'] == 'program':
            t = u['tests']
            what = (f"Translate the legacy program **{u['program']}** (`legacy/{u['source']}`, {u['lines']} lines, {u['family']}) into the module "
                    f"`destination/{u['module']}`, so that it does what the original does. Nothing else: no improvement, no refactoring of other code.")
            facts = [f"- Source: `legacy/{u['source']}`", '- Copybooks: ' + (', '.join(f'`legacy/{c}`' for c in u['copybooks']) or 'none'),
                     '- Started by: ' + ('; '.join(([f"transactions {', '.join(u['transactions'])}"] if u['transactions'] else []) + ([f"jobs {', '.join(u['jobs'])}"] if u['jobs'] else [])) or 'another program'),
                     '- Screens: ' + (', '.join(f'{m} (`data/screens/{m}.txt`)' for m in u['maps']) or 'none'),
                     '- Calls: ' + (', '.join(u['calls']) or 'no program of the application'),
                     '- Uses data of other contexts: ' + (', '.join(f"`{c}` (through its `api` package, see `destination/{u['module']}/CONTEXT.md`)" for c in u['uses_contexts']) or 'none'),
                     f"- Program card: `program-cards/cards/{u['program']}.json`"]
            tests = [f"The tests exist already and are red with `{u['program']} is not translated yet`. They rest on **{t['rest_on']}**.",
                     f"- Recorded cases: {len(t['recorded_cases'])}" + (f" (`references/cases/{u['program']}/`: {', '.join(t['recorded_cases'])})" if t['recorded_cases'] else ''),
                     f"- Scenarios: {t['scenarios']}" + (f" (`tests/scenarios/{u['program']}/scenarios.json`), of which {t['scenarios_runnable']} can be run; the others cannot be set up and are not asked of you"
                                                       + (': ' + '; '.join(t['cannot_set_up'][:3]) if t['cannot_set_up'] else '') if t['scenarios'] else '')]
            known = '- Decisions that name this program (`decision-log.md`): ' + (', '.join(u['decisions']) or 'none')
            if u.get('pathfinder'):
                known += (f"\n- **This unit is a pathfinder**: the first program translated that needs {u['pathfinder']}. Nothing in the shared core "
                          "provides those yet, and for them alone rule 4 does not ask you to stop: write them in your module, as simply as this program "
                          "needs, keep them apart from the program's own code (classes of their own), and list them in the pull request with the other "
                          "programs that will need each (`issues/common.json`). A shared unit will move them to the shared core, with this program as its test. "
                          "For anything else that is general and missing, rule 4 holds.")
        elif u['kind'] == 'data':
            what = (f"Implement, in the module `destination/{u['module']}`, the access to the data this context owns, on the tables of the loader, behind the "
                    f"record-file interfaces of the shared core, and the interfaces of its `api` package that other contexts call. No program is translated here.")
            facts = ['- Data owned: ' + ', '.join(f'`{e}`' for e in u['entities']), f"- Tables and columns: `data/tables.json`; layouts: `data/layouts.json`; stores: `data/stores.json`",
                     '- Interfaces offered: ' + ('; '.join(f"to `{i['consumer']}`: {i['entity']} ({i['kind']})" for i in u['interfaces']) or 'none'),
                     f"- Context page: `destination/{u['module']}/CONTEXT.md`"]
            tests = ['No parity test names this unit: it is judged by the programs that use it. Write integration tests against the real database for every operation '
                     'you implement (found, not found, duplicate, browse in key order, the order of equal alternate keys), and keep everything else green.']
            known = '- Read in `decision-log.md` the rows on collation, key order, duplicates and units of work (S3, S5, S11, S13, F9, D15, D16, D18) before writing.'
        else:
            what, facts, tests = u.get('body') or u['title'], ['- Legacy files covered: ' + (', '.join(f'`{g}`' for g in u.get('covers', [])) or 'none named')], [u['acceptance']]
            if u['module'] == 'shared-core':
                facts.append('- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.')
            known = f"- Why this unit exists: {u.get('reason', '')}"
            if u.get('needed_by'):
                known += f"\n- {sum(1 for o in P if u['id'] in o['depends_on'])} units depend on this one and will use what it writes: its names and behaviour are a contract for them."
        body = (tpl.replace('{{TITLE}}', u['title']).replace('{{ID}}', u['id']).replace('{{WHAT}}', what).replace('{{FACTS}}', '\n'.join(facts))
                .replace('{{DEPENDS}}', dep).replace('{{TESTS}}', '\n'.join(tests)).replace('{{ACCEPTANCE}}', u['acceptance'])
                .replace('{{KNOWN}}', known).replace('{{CONTEXT}}', str(u['context'])).replace('{{MODULE}}', str(u['module']))
                .replace('{{STAGE}}', str(u['stage'])).replace('{{PLACE}}', str(u['place'])))
        if u['module'] == 'shared-core':      # this unit is the shared part: the rule that keeps others out of it does not apply to it
            body = body.replace("Do not change `destination/shared-core/` or another context's module.",
                                "Do not change any module but those named in rule 2." if u.get('also') else "Do not change any context's module.")
        if u.get('also'):                     # a unit that moves into its module what others wrote locally also edits where it was
            body = body.replace(f"Write only under `destination/{u['module']}/`", f"Write only under `destination/{u['module']}/`, " + ', '.join(f"`destination/{m}/` (only to replace the local copies)" for m in u['also']))
        open(os.path.join(a.out, u['id'] + '.md'), 'w').write(body)
    print(f"render: {len(P)} issues written -> {a.out}/<id>.md")
    return 0


def gh(args, dry, capture=True):
    if dry:
        print('  would run: gh ' + ' '.join(x if len(x) < 60 else x[:57] + '...' for x in args)); return ''
    r = subprocess.run(['gh'] + args, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if r.returncode != 0:
        sys.exit(f"publish: gh {' '.join(args[:3])} failed: {r.stderr.decode()[-300:]}")
    return r.stdout.decode().strip()


def publish(a):
    P = json.load(open(os.path.join(a.out, 'plan.json')))['units']
    pub_path = os.path.join(a.out, 'published.json')
    pub = json.load(open(pub_path)) if os.path.exists(pub_path) else {}
    ready = set(a.ready or [])
    unknown = ready - {u['id'] for u in P}
    if unknown:
        sys.exit(f"publish: --ready names units that are not in the plan: {', '.join(sorted(unknown))}")
    labels = dict(LABELS)
    for u in P:
        labels[f"stage-{u['stage']}"] = ('c5def5', 'stage of the order of the contexts'); labels[f"context-{u['context']}"] = ('bfdadc', 'bounded context')
    for name, (color, desc) in sorted(labels.items()):
        gh(['label', 'create', name, '--color', color, '--description', desc, '--force'], a.dry_run)
    made = updated = 0
    for u in P:
        if u['id'] in pub and not a.update:
            continue
        body = open(os.path.join(a.out, u['id'] + '.md')).read()
        title = body.split('\n', 1)[0].lstrip('# ').strip()
        body = body.split('\n', 1)[1]
        for d in u['depends_on']:
            body = body.replace(f'`{d}`', f"#{pub.get(d, '?')} (`{d}`)")
        if u['id'] in pub:                    # --update: the text of an issue published earlier follows the plan; its labels are left alone
            gh(['issue', 'edit', str(pub[u['id']]), '--title', title, '--body', body], a.dry_run); updated += 1
            continue
        state = 'ready' if u['id'] in ready else 'blocked'
        url = gh(['issue', 'create', '--title', title, '--body', body, '--label', f"{state},stage-{u['stage']},context-{u['context']}"], a.dry_run)
        if not a.dry_run:
            pub[u['id']] = int(url.rstrip('/').rsplit('/', 1)[1])
            with open(pub_path, 'w') as f:
                f.write(json.dumps(pub, indent=1) + '\n')
        made += 1
    print(f"publish: {made} issues {'would be ' if a.dry_run else ''}created, {updated} updated, {len(P) - made - updated} left as published; ready: {', '.join(sorted(ready)) or 'none'}")
    return 0


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest='cmd', required=True)
    for name in ('plan', 'common', 'manifest', 'render', 'publish'):
        s = sub.add_parser(name); s.add_argument('--out', required=True)
        if name in ('plan', 'common', 'manifest'):
            s.add_argument('--decisions')
        if name == 'manifest':
            s.add_argument('--verify', action='store_true')
        if name == 'render':
            s.add_argument('--template', required=True)
        if name == 'publish':
            s.add_argument('--ready', action='append'); s.add_argument('--dry-run', action='store_true'); s.add_argument('--update', action='store_true')
    a = ap.parse_args()
    return {'plan': plan, 'common': common, 'manifest': manifest, 'render': render, 'publish': publish}[a.cmd](a)


if __name__ == '__main__':
    sys.exit(main())
