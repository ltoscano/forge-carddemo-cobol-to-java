#!/usr/bin/env python3
"""Scenarios for the programs that cannot be run here: asked of another model, checked, and measured.

Usage:
  scenarios.py prompts  --legacy <dir> --cards <program-cards dir> --screens <dir of drawn maps>
                        --references <references dir> --template <prompt template> --out <tests dir>
  scenarios.py ask      --out <tests dir> --program <NAME> [--program ...] | --all  [--parallel 8] [--model <m>]
  scenarios.py check    --legacy <dir> --cards <program-cards dir> --screens-json <screens.json>
                        --stores <stores.json> --out <tests dir>
  scenarios.py coverage --legacy <dir> --cards <program-cards dir> --out <tests dir>
  scenarios.py normalize --template <normalize template> --out <tests dir> --program <NAME> ... | --all [--parallel 8]

prompts   one folder per program that has no reference by execution (every program of the cards without a
          case under <references>/cases): <out>/scenarios/<PROGRAM>/prompt.md, the template with the facts of
          the card filled in (source, copybooks, maps and their drawings, data used, how it starts, where it
          transfers). Files are named, not pasted: the other model reads them itself.
ask       runs the Codex command line on a prompt, read-only sandbox, standard input closed, and keeps
          prompt, full answer and log in the folder; the last JSON block of the answer becomes scenarios.json.
          A program that already has scenarios.json is skipped (delete the file to ask again), so after
          calls that failed for the limits of the account the command is simply run again, with a lower
          --parallel if they keep failing.
check     every scenarios.json against the legacy: the format below, the maps and fields named exist in the
          map, the stores exist, the programs transferred to exist, every evidence line exists, and every
          scenario cites the program's own source. Writes <out>/scenario-check.json; exit 1 on any problem.
coverage  which paragraphs of each program the evidence of its scenarios touches. Writes
            <out>/scenario-coverage.md / .json   paragraphs cited, program by program, and the scenarios
            <out>/missing-scenarios.md / .json   every paragraph no scenario cites, with the reason given in
                                                 <out>/not-tested.json: {"<PROGRAM>": [{"paragraph": "<regex>",
                                                 "reason": "..."}], "*": [...]}; programs with no scenario
          Exit 1 if a paragraph is neither cited nor explained. A cited paragraph is one a scenario claims
          to pass through: a claim read from the source, not an execution.

normalize asks the other model for a new `given` for the scenarios whose `given` has a problem of shape (a key the
          format does not name, a response without command, a platform condition that is not one line of
          text, an unknown key in a data row), and for nothing else: the answer holds only the new `given` of
          each scenario by id, and the script puts it into the file. `when`, `then`, `evidence`, `purpose`
          and `label` are never sent back, so the expected values cannot move. Each call keeps its prompt
          (with the problems found), answer and log as normalize<n>-*, and the file before it as
          scenarios.before-normalize<n>.json.

scenarios.json:
  {"program": "<NAME>", "scenarios": [
    {"id": "<lower-case-with-hyphens>", "purpose": "<one line>",
     "label": "not verified by execution",
     "given": {"commarea": {"<FIELD>": "<value>"} | null,          (null: first entry, no commarea)
               "data": [{"store": "<DD name, dataset or table>", "key": "<value>", "fields": {"<FIELD>": "<value>"},
                         "absent": false}],
               "clock": "<date and time, when the outcome depends on it>",
               "after": "<id of a scenario of this program>",          (starts from the state that one leaves:
                                                                        conversation state, data, screen)
               "screen": {"map": "<MAP>", "fields": {"<FIELD>": "<value>"}},   (what the terminal holds before the
                                                                        key, for fields the user does not retype)
               "state": {"<FIELD>": "<value>"},                        (working storage a called program keeps
                                                                        from an earlier call)
               "responses": [{"command": "<READ, STARTBR, REWRITE, OPEN, SELECT, GU, CALL, ...>",
                              "resource": "<DD or file, table, segment, program>", "occurrence": 1,
                              "response": "<condition or status: NOTFND, 19, '35', -803, 'GE'>",
                              "detail": {...}}],                       (what the platform answers at that command
                                                                        whatever the data: a fault to inject)
               "platform": "<a condition of the platform that cannot be created in a test>"},
              a data row of a hierarchical database is {"store": "IMS", "segment": "<name>", "key", "fields", "parent"};
              no other key is allowed in `given`: a scenario with `platform` is kept, counted, and cannot be run
     "when":  {"aid": "ENTER|CLEAR|PA1|PA2|PF1..PF24", "map": "<MAP>", "fields": {"<FIELD>": "<typed value>"}}
              | {"run": true, "parm": "<text>", "sysin": "<cards>"} (a batch program: parm is the PARM of its
                                                                     step, sysin its in-stream SYSIN cards, one per
                                                                     line, read by ACCEPT ... FROM SYSIN)
              | {"message": {"queue": "<name>", "body": "<text>"}}  (a program started by a message)
              | {"link": {"commarea": {...}}},                      (a program called with a commarea)
     "then":  {"screen": {"map": "<MAP>", "fields": {"<FIELD>": "<value shown>"}, "cursor": "<FIELD>"} | null,
               "transfer": {"kind": "XCTL|LINK|RETURN|START", "program": "<NAME>", "transid": "<id>"} | null,
               "commarea": {"<FIELD>": "<value>"},
               "data_changes": [{"store": "<...>", "operation": "WRITE|REWRITE|DELETE|INSERT|UPDATE", "key": "<value>",
                                 "fields": {"<FIELD>": "<value>"}}],
               "messages": [{"queue": "<name>", "body": "<text>"}],
               "exit": 0, "output_contains": ["<text>"]},
     "evidence": ["<path under legacy>:<line>[-<line>]", ...]}]}
Standard library only; `ask` needs the Codex command line on the host.
"""
import argparse
import concurrent.futures
import glob
import json
import os
import re
import subprocess
import sys
import time

AIDS = {'ENTER', 'CLEAR', 'PA1', 'PA2', 'PA3'} | {f'PF{i}' for i in range(1, 25)}
NOT_PARAGRAPHS = {'EXIT', 'GOBACK', 'CONTINUE', 'END-EXEC', 'END-IF', 'END-EVALUATE', 'END-PERFORM', 'EJECT', 'SKIP1', 'SKIP2', 'SKIP3'}
LABEL = 'not verified by execution'
GIVEN = {'commarea', 'data', 'clock', 'after', 'screen', 'state', 'responses', 'platform'}


def cards_of(d):
    out = {}
    for f in sorted(glob.glob(os.path.join(d, 'cards', '*.json'))):
        c = json.load(open(f)); out[c['program']] = c
    return out


def paragraphs(path):
    """[(line, name, last line)] of the paragraphs and sections of the PROCEDURE DIVISION."""
    out, inside, header, pending, lines = [], False, False, None, open(path, encoding='latin-1').read().split('\n')
    for n, l in enumerate(lines, 1):
        l = l.rstrip('\r').expandtabs()
        if len(l) > 6 and l[6] in '*/-':
            continue
        t = l[7:72]
        if re.match(r'\s*PROCEDURE\s+DIVISION', t, re.I):
            inside = True; header = '.' not in t; continue
        if inside and header:                       # the header (USING ...) goes on until its period
            header = '.' not in t; continue
        if pending and t.strip() == '.':            # a paragraph name whose period is on the next line
            out.append([pending[0], pending[1], pending[0]]); pending = None; continue
        pending = None
        m = re.match(r'([A-Z0-9][A-Z0-9-]*)(\s+SECTION)?\s*(\.)?\s*$', t, re.I)
        if inside and m and m.group(1).upper() not in NOT_PARAGRAPHS and re.search(r'[A-Z]', m.group(1), re.I):
            if m.group(3):
                out.append([n, m.group(1).upper(), n])
            elif t[:4].strip():                      # starts in area A
                pending = (n, m.group(1).upper())
    for i, p in enumerate(out):
        p[2] = (out[i + 1][0] - 1) if i + 1 < len(out) else len(lines)
    # a paragraph with no statement of its own (a bare EXIT, or nothing) is not something to test
    def empty(p):
        body = [x.rstrip('\r').expandtabs()[7:72].strip().rstrip('.').strip().upper() for x in lines[p[0]:p[2]]
                if not (len(x) > 6 and x.expandtabs()[6] in '*/')]
        # a COPY brings code of a copybook: it is that copybook's, and is not measured here
        return all(b in ('', 'EXIT', 'CONTINUE') or b.startswith('COPY ') for b in body)
    return [tuple(p) for p in out if not empty(p)]


def prompts(a):
    cards = cards_of(a.cards)
    have = {os.path.basename(os.path.dirname(os.path.dirname(f))) for f in glob.glob(os.path.join(a.references, 'cases', '*', '*', 'result.json'))}
    tpl = open(a.template).read()
    n = 0
    for p, c in sorted(cards.items()):
        if p in have:
            continue
        maps = [s['map'] for s in c['inputs'].get('screens', [])] + [s['map'] for s in c['outputs'].get('screens', []) if 'map' in s]
        maps = sorted(set(maps))
        data = sorted({f"{d['store']}" + (f" ({d['dataset']})" if d.get('dataset') else '') + ': ' + ', '.join(d['operations'])
                       for d in c['inputs']['data'] + c['outputs']['data']})
        sql = sorted({f"table {s['table']}: {s['verb']}" for s in c['inputs']['sql'] + c['outputs']['sql'] if s.get('table')})
        st, ct = c['starts'], c['control']
        facts = [f"- Source: `legacy/{c['path']}` ({c['lines']} lines), family: {c['family']}",
                 '- Copybooks: ' + (', '.join(f"`legacy/{x['path']}`" for x in c['copybooks'] if x.get('path')) or 'none'),
                 '- Maps: ' + (', '.join(f"{m} (drawn in `{a.screens}/{m}.txt`)" for m in maps) or 'none'),
                 '- Data: ' + ('; '.join(data + sql) or 'none') + ('; hierarchical database calls' if c['inputs'].get('ims') else ''),
                 '- Started by: ' + ('; '.join(([f"transactions {', '.join(st['transactions'])}"] if st['transactions'] else [])
                                               + ([f"jobs {', '.join(j['job'] for j in st['jobs'])}"] if st['jobs'] else [])
                                               + ([f"called by {', '.join(st['called_by'])}"] if st['called_by'] else [])
                                               + ([f"control from {', '.join(sorted({x['program'] for x in st['control_from']}))}"] if st['control_from'] else [])) or 'nothing found'),
                 '- Transfers to: ' + (', '.join(sorted(set(ct['xctl']) | set(ct['link']))) or 'none')
                 + (f"; returns with transaction {', '.join(ct['return_transid'])}" if ct.get('return_transid') else '')]
        d = os.path.join(a.out, 'scenarios', p)
        os.makedirs(d, exist_ok=True)
        open(os.path.join(d, 'prompt.md'), 'w').write(tpl.replace('{{PROGRAM}}', p).replace('{{FACTS}}', '\n'.join(facts)))
        n += 1
    print(f"prompts: {n} programs without a reference by execution ({sum(1 for p in cards if p not in have and cards[p]['family'] == 'online')} online) -> {a.out}/scenarios/<PROGRAM>/prompt.md; "
          f"{len(have)} programs have reference cases and get none")
    return 0


def call_codex(d, model, stem):
    """Run Codex on <d>/<stem>prompt.md; returns (parsed JSON or None, message, tokens, seconds)."""
    prompt = open(os.path.join(d, stem + 'prompt.md')).read()
    ans = os.path.join(d, stem + 'codex-answer.md')
    cmd = ['codex', 'exec', '-s', 'read-only', '--skip-git-repo-check', '-o', ans] + (['-m', model] if model else []) + [prompt]
    t = time.time()
    with open(os.path.join(d, stem + 'codex-run.log'), 'w') as log:
        r = subprocess.run(cmd, stdin=subprocess.DEVNULL, stdout=log, stderr=subprocess.STDOUT)
    secs = round(time.time() - t)
    logtxt = open(os.path.join(d, stem + 'codex-run.log'), encoding='utf-8', errors='replace').read()
    m = re.findall(r'tokens used\D*([\d,.]+)', logtxt)
    tokens = int(re.sub(r'\D', '', m[-1])) if m else 0
    if r.returncode != 0 or not os.path.exists(ans):
        return None, f'FAILED (exit {r.returncode}, see {stem}codex-run.log)', tokens, secs
    blocks = re.findall(r'```json\s*\n(.*?)\n```', open(ans).read(), re.S)
    try:
        return (json.loads(blocks[-1]) if blocks else json.loads(open(ans).read())), '', tokens, secs
    except ValueError as e:
        return None, f'FAILED (the answer holds no valid JSON: {e})', tokens, secs


ROW = {'store', 'key', 'fields', 'absent', 'segment', 'parent', 'records', 'dataset'}


def given_problems(s, all_ids):
    """What is wrong with the shape of the `given` of one scenario (the legacy is not consulted here)."""
    g, out = s.get('given') or {}, []
    if not isinstance(g, dict):
        return ['given must be an object']
    extra = sorted(set(g) - GIVEN)
    if extra:
        out.append(f"given: keys the format does not name: {', '.join(extra)} (use after, screen, state, responses, or platform)")
    if 'platform' in g and not (isinstance(g['platform'], str) and g['platform'].strip()):
        out.append('given.platform must be one line of text, for a condition no test can create; an answer of a command, a status or a '
                   'code belongs in given.responses')
    if g.get('after') is not None and (g['after'] not in all_ids or g['after'] == s.get('id')):
        out.append(f"given.after: {g['after']!r} is not another scenario of this program")
    for k, kind in (('data', list), ('responses', list), ('screen', dict), ('state', dict)):
        if g.get(k) is not None and not isinstance(g[k], kind):
            out.append(f'given.{k} must be {"an object" if kind is dict else "a list"}')
    if isinstance(g.get('responses'), list) and any(not isinstance(r, dict) or not r.get('command') or 'response' not in r for r in g['responses']):
        out.append('given.responses: every entry needs "command" and "response"')
    if g.get('state') and 'link' not in (s.get('when') or {}):
        out.append('given.state is only for a program called by another (when.link): for the others the state between two keys is the commarea, or `after`')
    if isinstance(g.get('screen'), dict) and not g['screen'].get('map'):
        out.append('given.screen: no map named')
    for r in g.get('data') if isinstance(g.get('data'), list) else []:
        if not isinstance(r, dict):
            out.append('given.data: a row is not an object'); break
        if set(r) - ROW:
            out.append(f"given.data: a row has keys the format does not name: {', '.join(sorted(set(r) - ROW))}"); break
    return out


def to_rewrite(j):
    """{id: problems} of the scenarios whose `given` has a problem of shape."""
    sc = [x for x in j.get('scenarios') or [] if isinstance(x, dict)]
    ids = {x.get('id') for x in sc}
    return {x.get('id'): pr for x in sc for pr in [given_problems(x, ids)] if pr}


def normalize_one(d, model, template):
    prog = os.path.basename(d)
    f = os.path.join(d, 'scenarios.json')
    old = json.load(open(f))
    todo = to_rewrite(old)
    if not todo:
        return prog, 'nothing to rewrite', 0, 0
    n = len(glob.glob(os.path.join(d, 'normalize*prompt.md'))) + 1      # after every earlier call, however named
    while os.path.exists(os.path.join(d, f'normalize{n}-prompt.md')) or os.path.exists(os.path.join(d, f'scenarios.before-normalize{n}.json')):
        n += 1
    stem = f'normalize{n}-'
    lines = '\n'.join(f'- `{i}`: ' + '; '.join(pr) for i, pr in todo.items())
    open(os.path.join(d, stem + 'prompt.md'), 'w').write(open(template).read().replace('{{PROGRAM}}', prog)
        .replace('{{FILE}}', f).replace('{{COUNT}}', str(len(todo))).replace('{{PROBLEMS}}', lines))
    new, msg, tokens, secs = call_codex(d, model, stem)
    if new is None:
        return prog, msg, tokens, secs
    given = new.get('given') if isinstance(new, dict) else None
    if not isinstance(given, dict) or not all(isinstance(v, dict) for v in given.values()):
        return prog, 'FAILED (the answer is not {"program", "given": {"<id>": {...}}}): nothing changed', tokens, secs
    stray = sorted(set(given) - set(todo))
    if stray:
        return prog, f'FAILED (the answer rewrites scenarios that were not asked for or do not exist, e.g. {stray[0]}): nothing changed', tokens, secs
    # only `given` can change, by construction: everything else is taken from the file on disk
    out = json.loads(json.dumps(old))
    for sc in out['scenarios']:
        if isinstance(sc, dict) and sc.get('id') in given:
            sc['given'] = given[sc['id']]
    os.replace(f, os.path.join(d, f'scenarios.before-normalize{n}.json'))
    with open(f, 'w') as fh:
        fh.write(json.dumps(out, indent=1) + '\n')
    left = to_rewrite(out)
    return prog, (f'{len(given)} of {len(todo)} scenarios rewritten, {len(left)} still with a problem in `given`, '
                  f'{sum(1 for x in out["scenarios"] if "platform" in (x.get("given") or {}))} with a platform condition'), tokens, secs


def normalize(a):
    base = os.path.join(a.out, 'scenarios')
    names = sorted(os.listdir(base)) if a.all else (a.program or [])
    dirs = [os.path.join(base, n) for n in names if os.path.exists(os.path.join(base, n, 'scenarios.json'))]
    tot = secs = bad = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=a.parallel) as ex:
        for prog, res, tokens, s in ex.map(lambda d: normalize_one(d, a.model, a.template), dirs):
            print(f'normalize: {prog}: {res}' + (f' ({tokens} tokens, {s} s)' if s else ''), flush=True)
            tot += tokens; secs += s; bad += res.startswith('FAILED')
    print(f'normalize: {len(dirs)} programs, {bad} failed; {tot} tokens and {secs} s in all (for the metrics: --external codex:<model>:{tot}:{secs})')
    return 1 if bad else 0


def defaults(a):
    """What a program's scenarios take for granted, written into them. The author of the scenarios sometimes states
    in prose what a field holds when a scenario does not give it (codex-answer.md: "omitted commarea fields have
    INITIALIZE values, except ..."). Nothing reads prose: this command reads tests/scenarios/<PROGRAM>/given-defaults.json
    (written from that prose, with its line as `source`) and adds to the `given.commarea` of every scenario that has
    one each field it does not give: the INITIALIZE value of every elementary field of the layouts named under
    `initialize` (spaces, zeros; fields inside an OCCURS, redefinitions, FILLER and the names under `leave` are not
    touched), then the `values` stated. A section `link`, of the same shape, does the same for the commarea a scenario
    enters with by a link (`when.link.commarea`): it is a section of its own because a convention stated for one of
    the two areas does not hold for the other. The same for records: under `data`, a list of {store, values}, each
    value added to every record of that store a scenario gives (not to one stated absent) that lacks the field. A
    field a scenario gives is never changed. --verify changes nothing and fails if a scenario lacks a field."""
    lay = json.load(open(a.layouts))['records']
    changed = lacking = programs = 0
    for f in sorted(glob.glob(os.path.join(a.out, 'scenarios', '*', 'given-defaults.json'))):
        d = json.load(open(f)); prog = f.split(os.sep)[-2]
        stores = d.get('data') or []
        extra = set(d) - {'source', 'commarea', 'link', 'data'} \
            | {k for sec in ('commarea', 'link') for k in set(d.get(sec) or {}) - {'initialize', 'leave', 'values'}} \
            | {k for st in stores for k in set(st) - {'store', 'values'}}
        if extra or not d.get('source') or any(not st.get('store') or not st.get('values') for st in stores):
            sys.exit(f"defaults: {f}: keys are source, commarea and link {{initialize, leave, values}}, and data [{{store, values}}]; found {sorted(extra) or 'no source, or a data entry without store or values'}")

        def wanted(c):
            want = {}
            for rec in c.get('initialize', []):
                if rec not in lay:
                    sys.exit(f'defaults: {f}: {rec} is not a record of {a.layouts}')
                for x in lay[rec]['fields']:
                    if x['kind'] == 'group' or x['name'] == 'FILLER' or x.get('redefines') or x['occurs'] != 1 or x['in_occurs'] != 1 or x['name'] in c.get('leave', []):
                        continue
                    want[x['name']] = ' ' * x['length'] if x['kind'] == 'alnum' else '0' * x['digits'] if x['kind'] == 'zoned' else '0'
            want.update(c.get('values', {}))
            return want
        want, link = wanted(d.get('commarea') or {}), wanted(d.get('link') or {})
        path = os.path.join(os.path.dirname(f), 'scenarios.json'); doc = json.load(open(path)); n = 0
        for sc in doc.get('scenarios', []):
            w = sc.get('when')
            areas = [((sc.get('given') or {}).get('commarea'), want)] + [(((x or {}).get('link') or {}).get('commarea'), link)
                     for x in (w if isinstance(w, list) else [w]) if isinstance(x, dict)]
            for g, fields in areas:
                if isinstance(g, dict):
                    for k, v in fields.items():
                        if k not in g:
                            n += 1
                            if not a.verify:
                                g[k] = v
            for e in (sc.get('given') or {}).get('data') or []:
                for st in stores:
                    if isinstance(e, dict) and e.get('store') == st['store'] and not e.get('absent'):
                        for k, v in st['values'].items():
                            if k not in (e.get('fields') or {}):
                                n += 1
                                if not a.verify:
                                    e.setdefault('fields', {})[k] = v
        programs += 1
        if a.verify:
            lacking += n
        elif n:
            changed += n
            with open(path, 'w') as fh:
                fh.write(json.dumps(doc, indent=1, ensure_ascii=False) + '\n')
        print(f"defaults: {prog}: {len(want) + len(link) + sum(len(st['values']) for st in stores)} fields taken for granted ({d['source']}); {n} values {'missing' if a.verify else 'added'}")
    print(f"defaults: {programs} programs state a convention; " + (f'{lacking} values missing' if a.verify else f'{changed} values added'))
    return 1 if a.verify and lacking else 0


def ask_one(d, model):
    prog = os.path.basename(d)
    if os.path.exists(os.path.join(d, 'scenarios.json')):
        return prog, 'skipped (scenarios.json exists)', 0, 0
    j, msg, tokens, secs = call_codex(d, model, '')
    if j is None:
        return prog, msg, tokens, secs
    logtxt = open(os.path.join(d, 'codex-run.log'), encoding='utf-8', errors='replace').read()
    with open(os.path.join(d, 'scenarios.json'), 'w') as f:
        f.write(json.dumps(j, indent=1) + '\n')
    with open(os.path.join(d, 'asked.json'), 'w') as f:
        f.write(json.dumps({'program': prog, 'tool': 'codex exec', 'sandbox': 'read-only', 'model': re.findall(r'^model: (.*)$', logtxt, re.M)[:1],
                            'tokens': tokens, 'seconds': secs}, indent=1) + '\n')
    return prog, f"{len(j.get('scenarios', []))} scenarios", tokens, secs


def ask(a):
    base = os.path.join(a.out, 'scenarios')
    names = sorted(os.listdir(base)) if a.all else (a.program or [])
    dirs = [os.path.join(base, n) for n in names if os.path.exists(os.path.join(base, n, 'prompt.md'))]
    tot = secs = bad = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=a.parallel) as ex:
        for prog, res, tokens, s in ex.map(lambda d: ask_one(d, a.model), dirs):
            print(f'ask: {prog}: {res}' + (f' ({tokens} tokens, {s} s)' if s else ''), flush=True)
            tot += tokens; secs += s; bad += res.startswith('FAILED')
    print(f'ask: {len(dirs)} programs, {bad} failed; {tot} tokens and {secs} s in all (for the metrics: --external codex:<model>:{tot}:{secs})')
    return 1 if bad else 0


def load_all(out):
    res = {}
    for f in sorted(glob.glob(os.path.join(out, 'scenarios', '*', 'scenarios.json'))):
        try:
            res[os.path.basename(os.path.dirname(f))] = json.load(open(f))
        except ValueError as e:
            res[os.path.basename(os.path.dirname(f))] = {'_invalid': str(e)}
    return res


def evidence_ok(legacy, e):
    m = re.match(r'(?:legacy/)?(.+?):(\d+)(?:-(\d+))?$', str(e))
    if not m or not os.path.isfile(os.path.join(legacy, m.group(1))):
        return None
    n = len(open(os.path.join(legacy, m.group(1)), encoding='latin-1').read().split('\n'))
    lo, hi = int(m.group(2)), int(m.group(3) or m.group(2))
    return (m.group(1), lo, hi) if 1 <= lo <= hi <= n else None


def check(a):
    cards = cards_of(a.cards)
    maps = {m['map']: {f['name'] for f in m['fields'] if f['name']} for s in json.load(open(a.screens_json))['mapsets'] for m in s['maps']}
    stores = set()
    for s in json.load(open(a.stores))['stores']:
        stores |= {s['entity'], s['entity'].replace('table ', '')} | set(s.get('names', []))
    for c in cards.values():
        stores |= {d['store'] for d in c['inputs']['data'] + c['outputs']['data']} | {s['table'] for s in c['inputs']['sql'] + c['outputs']['sql'] if s.get('table')}
        stores |= {s['table'].split('.')[-1] for s in c['inputs']['sql'] + c['outputs']['sql'] if s.get('table')}
    segments = set()
    for root, _, fs in os.walk(a.legacy):
        for f in fs:
            if f.lower().endswith('.dbd'):
                segments |= set(re.findall(r'SEGM\s+NAME=([A-Z0-9#@$]+)', open(os.path.join(root, f), encoding='latin-1').read()))
    report, total, platform, odd = {}, 0, 0, 0
    for prog, j in load_all(a.out).items():
        pr = []
        if '_invalid' in j:
            report[prog] = [f"scenarios.json is not valid JSON: {j['_invalid']}"]; continue
        if prog not in cards:
            pr.append('no card for this program')
        if j.get('program') != prog:
            pr.append(f"\"program\" is {j.get('program')!r}, the folder is {prog}")
        own = cards.get(prog, {}).get('path')
        seen = set()
        all_ids = {x.get('id') for x in j.get('scenarios') or [] if isinstance(x, dict)}
        for i, s in enumerate(j.get('scenarios') or []):
            if not isinstance(s, dict):
                pr.append(f'#{i + 1}: a scenario is not an object'); continue
            sid = s.get('id') or f'#{i + 1}'
            P = lambda msg: pr.append(f'{sid}: {msg}')
            # the shapes first: a value of the wrong kind is a problem to report, never a reason to stop
            g, w, t = s.get('given') or {}, s.get('when') or {}, s.get('then') or {}
            shapes = [('given', g, dict), ('when', w, dict), ('then', t, dict), ('given.data', g.get('data') if isinstance(g, dict) else None, list),
                      ('given.responses', g.get('responses') if isinstance(g, dict) else None, list), ('given.screen', g.get('screen') if isinstance(g, dict) else None, dict),
                      ('then.screen', t.get('screen') if isinstance(t, dict) else None, dict), ('then.transfer', t.get('transfer') if isinstance(t, dict) else None, dict),
                      ('then.data_changes', t.get('data_changes') if isinstance(t, dict) else None, list),
                      ('evidence', s.get('evidence'), list)]
            wrong = [f'{n} must be {"an object" if k is dict else "a list"}' for n, v, k in shapes if v is not None and not isinstance(v, k)]
            oc = t.get('output_contains') if isinstance(t, dict) else None
            if oc is not None and not (isinstance(oc, list) and all(isinstance(x, str) for x in oc)):
                odd += 1          # an expectation in a shape the format does not define: kept, counted, not a problem
            if wrong:
                for x in wrong:
                    P(x)
                continue
            for x in given_problems(s, all_ids):
                P(x)
            if isinstance(g.get('platform'), str) and g['platform'].strip():
                platform += 1
            if not re.fullmatch(r'[a-z0-9]+(-[a-z0-9]+)*', str(s.get('id', ''))) or sid in seen:
                P('id missing, not lower-case-with-hyphens, or repeated')
            seen.add(sid)
            if s.get('label') != LABEL:
                P(f'label must be "{LABEL}"')
            if not s.get('purpose'):
                P('no purpose')
            if not any(k in w for k in ('aid', 'run', 'message', 'link')):
                P('"when" has none of aid, run, message, link')
            if 'sysin' in w and ('run' not in w or not isinstance(w['sysin'], str)):
                P('when.sysin is the text of the SYSIN cards (one per line) of a batch program (when.run)')
            if 'aid' in w and w['aid'] not in AIDS:
                P(f"unknown key {w['aid']!r}")
            for where, scr in (('when', w if 'map' in w else None), ('then.screen', t.get('screen')), ('given.screen', g.get('screen'))):
                if scr:
                    if scr.get('map') not in maps:
                        P(f"{where}: map {scr.get('map')!r} is not in the screen inventory")
                    else:
                        for f in list(scr.get('fields') or {}) + ([scr['cursor']] if scr.get('cursor') else []):
                            if f not in maps[scr['map']]:
                                P(f"{where}: field {f!r} is not in map {scr['map']}")
            for where, rows in (('given.data', (s.get('given') or {}).get('data') or []), ('then.data_changes', t.get('data_changes') or [])):
                for r in rows:
                    if not isinstance(r, dict):
                        P(f'{where}: a row is not an object'); continue
                    if r.get('store') == 'IMS':
                        if r.get('segment') not in segments:
                            P(f"{where}: segment {r.get('segment')!r} is not a segment of the database definitions of the legacy")
                    elif r.get('store') not in stores:
                        P(f"{where}: store {r.get('store')!r} is not a store or DD name of the legacy")
            tr = t.get('transfer')
            if tr and tr.get('kind') in ('XCTL', 'LINK') and tr.get('program') not in cards:
                P(f"then.transfer: program {tr.get('program')!r} has no card")
            if not any(k in t and t[k] not in (None, [], {}) for k in ('screen', 'transfer', 'data_changes', 'messages', 'exit', 'output_contains', 'commarea')):
                P('"then" expects nothing')
            ev = [evidence_ok(a.legacy, e) for e in s.get('evidence') or []]
            if None in ev:
                P('an evidence entry is not "<path under legacy>:<line>[-<line>]" of an existing file and line: '
                  + ', '.join(str(e) for e, ok in zip(s.get('evidence') or [], ev) if ok is None))
            if own and not any(e and e[0] == own for e in ev):
                P(f'no evidence in the source of the program itself ({own})')
        if not j.get('scenarios'):
            pr.append('no scenarios')
        report[prog] = pr; total += len(pr)
    with open(os.path.join(a.out, 'scenario-check.json'), 'w') as f:
        f.write(json.dumps({'programs': len(report), 'problems': total, 'scenarios_with_a_platform_condition': platform, 'expected_output_in_an_undefined_shape': odd, 'by_program': report}, indent=1) + '\n')
    for p, pr in report.items():
        for x in pr[:8]:
            print(f'  PROBLEM {p}: {x}')
        if len(pr) > 8:
            print(f'  PROBLEM {p}: ... and {len(pr) - 8} more (scenario-check.json)')
    print(f"check: {len(report)} programs, {sum(len(j.get('scenarios') or []) for j in load_all(a.out).values() if '_invalid' not in j)} scenarios, {total} problems; "
          f"{platform} scenarios depend on a condition of the platform and cannot be run; "
          f"{odd} state an expected output in a shape the format does not define (what a harness does with it is a decision)")
    return 1 if total else 0


def coverage(a):
    cards = cards_of(a.cards)
    nt = os.path.join(a.out, 'not-tested.json')
    reasons = json.load(open(nt)) if os.path.exists(nt) else {}
    allsc = load_all(a.out)
    rows, miss, unexplained = [], [], 0
    for prog, j in sorted(allsc.items()):
        if prog not in cards or '_invalid' in j:
            continue
        src = cards[prog]['path']
        paras = paragraphs(os.path.join(a.legacy, src))
        cited = {}
        for s in j.get('scenarios') or []:
            for e in s.get('evidence') or []:
                ok = evidence_ok(a.legacy, e)
                if ok and ok[0] == src:
                    for line, name, last in paras:
                        if ok[1] <= last and ok[2] >= line:
                            cited.setdefault(name, set()).add(s.get('id'))
        gaps = []
        for line, name, last in paras:
            if name in cited:
                continue
            why = sorted({r['reason'] for r in reasons.get(prog, []) + reasons.get('*', []) if re.search(r['paragraph'], name)})
            unexplained += not why
            gaps.append({'paragraph': name, 'lines': f'{line}-{last}', 'reasons': why})
        rows.append({'program': prog, 'source': src, 'family': cards[prog]['family'], 'scenarios': len(j.get('scenarios') or []),
                     'paragraphs': len(paras), 'cited': len(paras) - len(gaps)})
        miss.append({'program': prog, 'source': src, 'paragraphs': len(paras), 'not_cited': len(gaps), 'gaps': gaps})
    none = []
    for d in sorted(glob.glob(os.path.join(a.out, 'scenarios', '*'))):
        p = os.path.basename(d)
        if p not in allsc or '_invalid' in allsc[p] or not allsc[p].get('scenarios'):
            why = sorted({r['reason'] for r in reasons.get(p, []) if r.get('paragraph') in ('all', '.*')})
            unexplained += not why
            none.append({'program': p, 'reason': '; '.join(why) or None})
    with open(os.path.join(a.out, 'scenario-coverage.json'), 'w') as f:
        f.write(json.dumps({'programs': rows}, indent=1) + '\n')
    with open(os.path.join(a.out, 'missing-scenarios.json'), 'w') as f:
        f.write(json.dumps({'programs': miss, 'no_scenarios': none, 'unexplained': unexplained}, indent=1) + '\n')
    pct = lambda x, y: f'{100 * x / y:.0f}%' if y else '-'
    A = ['# Scenario coverage', '', f'Programs with no reference by execution: which of their paragraphs the scenarios pass through, **as claimed by',
         f'the evidence of each scenario, read from the source: {LABEL}**. Generated by `scenarios.py coverage`: do not edit.', '',
         '| Program | Family | Scenarios | Paragraphs | Cited by a scenario |', '|---|---|---:|---:|---:|']
    A += [f"| {r['program']} | {r['family']} | {r['scenarios']} | {r['paragraphs']} | {r['cited']} ({pct(r['cited'], r['paragraphs'])}) |" for r in rows]
    A += [f"| **Total** | | {sum(r['scenarios'] for r in rows)} | {sum(r['paragraphs'] for r in rows)} | {sum(r['cited'] for r in rows)} ({pct(sum(r['cited'] for r in rows), sum(r['paragraphs'] for r in rows))}) |"]
    B = ['# Missing scenarios', '', 'Every paragraph that no scenario cites, with the reason, and the programs that have no scenario at all.',
         'Generated by `scenarios.py coverage` from the scenarios and `not-tested.json`: do not edit.']
    for m in miss:
        if m['gaps']:
            B += ['', f"## {m['program']} (`{m['source']}`): {m['not_cited']} of {m['paragraphs']} paragraphs", '', '| Paragraph | Lines | Why no scenario |', '|---|---|---|']
            B += [f"| {g['paragraph']} | {g['lines']} | {'; '.join(g['reasons']) or '**NO REASON GIVEN**'} |" for g in m['gaps']]
    B += ['', '## Programs with no scenario', '', '| Program | Reason |', '|---|---|'] + [f"| {n['program']} | {n['reason'] or '**NO SCENARIO AND NO REASON**'} |" for n in none]
    open(os.path.join(a.out, 'scenario-coverage.md'), 'w').write('\n'.join(A) + '\n')
    open(os.path.join(a.out, 'missing-scenarios.md'), 'w').write('\n'.join(B) + '\n')
    print(f"coverage: {len(rows)} programs with scenarios, {sum(r['scenarios'] for r in rows)} scenarios; {sum(r['cited'] for r in rows)} of "
          f"{sum(r['paragraphs'] for r in rows)} paragraphs cited; {len(none)} programs with no scenario; {unexplained} paragraphs or programs with no reason given")
    return 1 if unexplained else 0


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest='cmd', required=True)
    for name, opts in (('prompts', ('--legacy', '--cards', '--screens', '--references', '--template', '--out')), ('ask', ('--out',)),
                       ('check', ('--legacy', '--cards', '--screens-json', '--stores', '--out')), ('coverage', ('--legacy', '--cards', '--out')),
                       ('normalize', ('--template', '--out')), ('defaults', ('--out', '--layouts'))):
        s = sub.add_parser(name)
        for o in opts:
            s.add_argument(o, required=True)
        if name in ('ask', 'normalize'):
            s.add_argument('--program', action='append'); s.add_argument('--all', action='store_true')
            s.add_argument('--parallel', type=int, default=8); s.add_argument('--model')
        if name == 'defaults':
            s.add_argument('--verify', action='store_true')
    a = ap.parse_args()
    return {'defaults': defaults, 'prompts': prompts, 'ask': ask, 'check': check, 'coverage': coverage, 'normalize': normalize}[a.cmd](a)


if __name__ == '__main__':
    sys.exit(main())
