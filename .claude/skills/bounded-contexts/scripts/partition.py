#!/usr/bin/env python3
"""Group programs into bounded contexts by data ownership, from the program cards. Deterministic.

Usage:
  partition.py --cards <program-cards dir> --out <dir> [--decisions <decisions.json>]
  partition.py --cards <program-cards dir> --out <dir> [--decisions ...] --verify

Reads only the cards (cards/*.json). Writes contexts.json, contexts.md and interfaces.md under --out.
With --verify nothing is written: the partition is recomputed and must equal contexts.json on disk (exit 1
otherwise), so a result edited by hand, or left behind after the cards changed, is detected.

The rules are in references/rules.md; this file applies them in order and records, for every program and
every data entity, which rule placed it. Nothing is tuned by parameters. What a person decides goes in the
decisions file, each entry with a reason:
  {"aliases": [{"store": "<name on the cards>", "entity": "<entity it belongs to>", "reason": "...",
                "program": "<NAME>"}],      (program is optional: the alias then holds for that program only)
   "moves":   [{"program": "<NAME>", "context": "<context id>", "reason": "..."}],
   "owners":  [{"entity": "<entity no program writes>", "context": "<context id>", "reason": "..."}],
   "names":   [{"context": "<generated id>", "name": "<new id>", "reason": "..."}]}
Standard library only.
"""
import argparse
import glob
import json
import os
import sys

WRITE = {'WRITE', 'REWRITE', 'DELETE'}
SQL_WRITE = {'INSERT', 'UPDATE', 'DELETE', 'MERGE'}
HIER = 'hierarchical database (segments not extracted)'


def load_cards(d):
    cards = {}
    for f in sorted(glob.glob(os.path.join(d, 'cards', '*.json'))):
        c = json.load(open(f)); cards[c['program']] = c
    return cards


def accesses(card, alias):
    """Yield (entity, 'read'|'write', weight, store name, evidence) for one program."""
    seen = {}
    own = {k[1]: v for k, v in alias.items() if isinstance(k, tuple) and k[0] == card['program']}
    for side in (card['inputs']['data'], card['outputs']['data']):
        for d in side:
            name = d['dataset'] or d['store']
            ent = own.get(name, own.get(d['store'], alias.get(name, alias.get(d['store'], name))))
            for op, e in zip(d['operations'], d['evidence']):
                kind = 'write' if op in WRITE or (op == 'OPEN' and side is card['outputs']['data']) else 'read'
                seen[(ent, kind, e['at'])] = d['store']
    for s in card['inputs']['sql'] + card['outputs']['sql']:
        if s['table']:
            ent = alias.get('table ' + s['table'], 'table ' + s['table'])
            seen[(ent, 'write' if s['verb'] in SQL_WRITE else 'read', s['evidence']['at'])] = s['table']
    if card['inputs'].get('ims'):
        seen[(HIER, 'write', card['path'])] = 'IMS'
    for (ent, kind, at), store in sorted(seen.items()):
        yield ent, kind, store, at


def partition(cards, decisions):
    alias = {((a['program'], a['store']) if a.get('program') else a['store']): a['entity'] for a in decisions.get('aliases', [])}
    for a in decisions.get('aliases', []):
        if a.get('program') and a['program'] not in cards:
            sys.exit(f"partition: decisions alias {a['store']} for unknown program {a['program']}")
    acc = {p: list(accesses(c, alias)) for p, c in cards.items()}
    writers, readers, names = {}, {}, {}
    for p, items in acc.items():
        for ent, kind, store, _ in items:
            (writers if kind == 'write' else readers).setdefault(ent, set()).add(p)
            names.setdefault(ent, set()).add(store)
    entities = sorted(set(writers) | set(readers))
    ent_rule, owner_of = {}, {}
    # E1 private outputs: written by exactly one program and read by no other program
    private = {e for e in entities if len(writers.get(e, ())) == 1 and not (readers.get(e, set()) - writers[e])}
    anchors = [e for e in entities if e in writers and e not in private]
    # E2 subsumption: an anchor whose writers are a subset of another anchor's writers joins it
    group_of = {e: e for e in anchors}
    for e in sorted(anchors, key=lambda x: (len(writers[x]), x)):
        best = None
        for f in anchors:
            if f == e or not writers[e] <= writers[f] or (writers[e] == writers[f] and f > e):
                continue
            jac = len(writers[e] & writers[f]) / len(writers[e] | writers[f])
            if best is None or (jac, f) > (best[0], best[1]) and jac != best[0] or (jac == best[0] and f < best[1]):
                best = (jac, f)
        if best:
            group_of[e] = best[1]

    def root(e):
        while group_of[e] != e:
            e = group_of[e]
        return e

    groups = {}
    for e in anchors:
        groups.setdefault(root(e), []).append(e)
        ent_rule[e] = 'E3 anchor' if root(e) == e else f'E2 writers are a subset of the writers of {root(e)}'
        owner_of[e] = root(e)
    for e in private:
        ent_rule[e] = 'E1 private output of its only writer'
    # ---- context ids: shortest name the programs use for the anchor
    ids = {}
    for g in sorted(groups):
        label = sorted(names[g], key=lambda n: (len(n), n))[0].lower().replace(' ', '-').split('.')[-1]
        ids[g] = 'hierarchical-db' if g == HIER else label
    ids['(no data)'] = 'no-shared-data'
    for n in decisions.get('names', []):
        for k, v in list(ids.items()):
            if v == n['context']:
                ids[k] = n['name']
    # owners decided by a person, only for data that no program writes: there the rule (E4) is a vote among
    # readers, and a close vote is not a reason
    for o in decisions.get('owners', []):
        e = alias.get(o['entity'], o['entity'])
        tgt = [k for k, v in ids.items() if v == o['context']]
        if e not in entities or e in writers or not tgt:
            sys.exit(f"partition: decisions give {o['entity']} to {o['context']}: unknown entity or context, or the entity is written by a program")
        owner_of[e] = tgt[0]
        ent_rule[e] = f"owner fixed by decision: {o['reason']}"
    # ---- programs
    prog_ctx, prog_rule = {}, {}
    # moves decided by a person are applied first, so that the data a moved program owns privately or reads
    # alone (rules E1, E4, E5) and the programs that follow it (P4) are placed with it
    for m in decisions.get('moves', []):
        if m['program'] in cards:
            tgt = [k for k, v in ids.items() if v == m['context']]
            if not tgt:
                sys.exit(f"partition: decisions move {m['program']} to unknown context {m['context']}")
            prog_ctx[m['program']] = tgt[0]
            prog_rule[m['program']] = f"moved by decision: {m['reason']}"

    def score(p, kinds):
        s = {}
        for ent, kind, _, _ in acc[p]:
            if kind in kinds and ent in owner_of:
                s[owner_of[ent]] = s.get(owner_of[ent], 0) + 1
        return s

    def pick(p, s, tie):
        top = max(s.values())
        cands = sorted(k for k, v in s.items() if v == top)
        if len(cands) > 1 and tie:
            t = {k: tie.get(k, 0) for k in cands}
            cands = sorted(k for k in cands if t[k] == max(t.values()))
        return cands[0], len(cands) > 1

    for p in sorted(cards):                      # P1 writers of anchors
        s = score(p, {'write'})
        if s and p not in prog_ctx:
            ctx, tied = pick(p, s, score(p, {'read'}))
            prog_ctx[p] = ctx
            prog_rule[p] = 'P1 writes most in this context' + (' (tie broken by name)' if tied else '') + \
                           (f'; also writes in {", ".join(sorted(k for k in s if k != ctx))}' if len(s) > 1 else '')
    for p in sorted(cards):                      # P2 readers of anchors
        if p not in prog_ctx:
            s = score(p, {'read'})
            if s:
                ctx, tied = pick(p, s, None)
                prog_ctx[p] = ctx
                prog_rule[p] = 'P2 reads most in this context' + (' (tie broken by name)' if tied else '')
    def e4():
        for e in entities:                       # E4 entities nobody writes: owner = context with most readers
            if e in owner_of or e in private:
                continue
            s = {}
            for p in readers.get(e, ()):
                if p in prog_ctx:
                    s[prog_ctx[p]] = s.get(prog_ctx[p], 0) + 1
            if s:
                top = max(s.values()); cands = sorted(k for k, v in s.items() if v == top)
                owner_of[e] = cands[0]
                ent_rule[e] = 'E4 written by no program; owner is the context with most reader programs' + (' (tie broken by name)' if len(cands) > 1 else '')

    e4()
    for p in sorted(cards):                      # P3 readers of entities nobody writes
        if p not in prog_ctx:
            s = score(p, {'read'})
            if s:
                prog_ctx[p], tied = pick(p, s, None)
                prog_rule[p] = 'P3 reads only data that no program writes; placed with the data it reads most'
    e4()                                         # entities read only by the programs P3 has just placed
    for e in entities:                           # E5 leftovers: read only by still unplaced programs
        if e not in owner_of and e not in private:
            ent_rule[e] = 'E5 read only by programs that no rule placed'
    changed = True
    while changed:                               # P4 no data: follow the programs that call or link to it
        changed = False
        for p in sorted(cards):
            if p in prog_ctx:
                continue
            st = cards[p]['starts']
            callers = set(st['called_by']) | {x['program'] for x in st['control_from'] if x['kind'] == 'LINK'}
            ctxs = {prog_ctx[c] for c in callers if c in prog_ctx}
            if callers and len(ctxs) == 1 and all(c in prog_ctx for c in callers):
                prog_ctx[p] = ctxs.pop(); prog_rule[p] = 'P4 touches no shared data; follows the programs that call it'
                changed = True
                continue
            callees = {t['target'] for t in cards[p]['control']['calls'] if t['in_tree']} | set(cards[p]['control']['link'])
            ctxs = {prog_ctx[c] for c in callees if c in prog_ctx}
            if callees and len(ctxs) == 1 and all(c in prog_ctx for c in callees):
                prog_ctx[p] = ctxs.pop(); prog_rule[p] = 'P4 touches no shared data itself; follows the programs it calls'
                changed = True
    for p in sorted(cards):                      # P5 the rest: no shared data, no single caller context
        if p not in prog_ctx:
            prog_ctx[p] = '(no data)'
            prog_rule[p] = 'P5 touches no shared data and is not called from a single context'
    for e in private:                            # private outputs follow their writer
        owner_of[e] = prog_ctx[next(iter(writers[e]))]
    for e in entities:
        owner_of.setdefault(e, '(no data)')
    # ---- interfaces: access to an entity owned by another context
    inter = {}
    for p in sorted(cards):
        for ent, kind, store, at in acc[p]:
            a, b = prog_ctx[p], owner_of[ent]
            if a != b:
                k = (ids[a], ids[b], ent, kind)
                x = inter.setdefault(k, {'consumer': ids[a], 'provider': ids[b], 'entity': ent, 'kind': kind, 'programs': set(), 'evidence': []})
                x['programs'].add(p); x['evidence'].append(at)
    interfaces = [dict(v, programs=sorted(v['programs']), evidence=sorted(set(v['evidence']))) for _, v in sorted(inter.items())]
    control = {}
    for p, c in cards.items():
        for kind in ('xctl', 'link'):
            for t in c['control'][kind]:
                if t in prog_ctx and prog_ctx[t] != prog_ctx[p]:
                    k = (ids[prog_ctx[p]], ids[prog_ctx[t]]); control[k] = control.get(k, 0) + 1
        for t in c['control']['calls']:
            if t['target'] in prog_ctx and prog_ctx[t['target']] != prog_ctx[p]:
                k = (ids[prog_ctx[p]], ids[prog_ctx[t['target']]]); control[k] = control.get(k, 0) + 1
    contexts = []
    for g in sorted(set(prog_ctx.values()) | set(groups), key=lambda x: ids[x]):
        progs = sorted(p for p, c in prog_ctx.items() if c == g)
        fam = {}
        for p in progs:
            fam[cards[p]['family']] = fam.get(cards[p]['family'], 0) + 1
        ents = sorted(e for e, o in owner_of.items() if o == g)
        out_r = sum(1 for i in interfaces if i['consumer'] == ids[g] and i['kind'] == 'read')
        out_w = sum(1 for i in interfaces if i['consumer'] == ids[g] and i['kind'] == 'write')
        in_r = sum(1 for i in interfaces if i['provider'] == ids[g] and i['kind'] == 'read')
        in_w = sum(1 for i in interfaces if i['provider'] == ids[g] and i['kind'] == 'write')
        contexts.append({'id': ids[g], 'anchor': None if g == '(no data)' else g,
                         'provisional': g == HIER,
                         'programs': [{'program': p, 'family': cards[p]['family'], 'rule': prog_rule[p]} for p in progs],
                         'families': dict(sorted(fam.items())), 'lines': sum(cards[p]['lines'] or 0 for p in progs),
                         'entities': [{'entity': e, 'names': sorted(names.get(e, [])), 'rule': ent_rule.get(e, ''),
                                       'writers': sorted(writers.get(e, [])), 'readers': sorted(readers.get(e, set()) - writers.get(e, set()))} for e in ents],
                         'uses_other_contexts': {'reads': out_r, 'writes': out_w},
                         'used_by_other_contexts': {'reads': in_r, 'writes': in_w}})
    # ---- order: a context comes after the contexts it uses; contexts in a cycle are listed together
    dep = {c['id']: set() for c in contexts}
    for i in interfaces:
        dep[i['consumer']].add(i['provider'])
    order = stages(dep)
    return {'contexts': contexts, 'interfaces': interfaces,
            'control_transfers_between_contexts': [{'from': a, 'to': b, 'count': n} for (a, b), n in sorted(control.items())],
            'order': order, 'decisions_applied': decisions}


def stages(dep):
    """Contexts in the order they can be built: a context after those it uses. Contexts that use each other
    (a cycle) form one unit. Stages hold the units that can proceed in parallel."""
    index, low, stack, on, comps, n = {}, {}, [], set(), [], [0]

    def visit(v):
        index[v] = low[v] = n[0]; n[0] += 1; stack.append(v); on.add(v)
        for w in sorted(dep[v]):
            if w not in index:
                visit(w); low[v] = min(low[v], low[w])
            elif w in on:
                low[v] = min(low[v], index[w])
        if low[v] == index[v]:
            comp = []
            while True:
                w = stack.pop(); on.discard(w); comp.append(w)
                if w == v:
                    break
            comps.append(sorted(comp))

    for v in sorted(dep):
        if v not in index:
            visit(v)
    of = {v: i for i, c in enumerate(comps) for v in c}
    cdep = {i: {of[w] for v in c for w in dep[v]} - {i} for i, c in enumerate(comps)}
    out, done = [], set()
    while len(done) < len(comps):
        ready = sorted((i for i in cdep if i not in done and cdep[i] <= done), key=lambda i: comps[i])
        out.append([{'contexts': comps[i], 'cycle': len(comps[i]) > 1} for i in ready])
        done |= set(ready)
    return out


def render(r):
    C = ['# Bounded contexts', '', '| Context | Programs | Families | Lines | Entities owned | Uses others (R/W) | Used by others (R/W) |', '|---|---:|---|---:|---:|---|---|']
    for c in r['contexts']:
        C.append(f"| `{c['id']}`{' (provisional)' if c['provisional'] else ''} | {len(c['programs'])} | "
                 f"{', '.join(f'{k} {v}' for k, v in c['families'].items())} | {c['lines']} | {len(c['entities'])} | "
                 f"{c['uses_other_contexts']['reads']}/{c['uses_other_contexts']['writes']} | "
                 f"{c['used_by_other_contexts']['reads']}/{c['used_by_other_contexts']['writes']} |")
    C += ['', '## Order', '']
    for n, stage in enumerate(r['order'], 1):
        parts = [(' + '.join(f'`{x}`' for x in u['contexts']) + (' (use each other: one unit)' if u['cycle'] else '')) for u in stage]
        C.append(f"{n}. " + '; '.join(parts))
    for c in r['contexts']:
        C += ['', f"## `{c['id']}`", '', f"Anchor: {c['anchor'] or 'none'}", '', '| Program | Family | Why here |', '|---|---|---|']
        C += [f"| {p['program']} | {p['family']} | {p['rule']} |" for p in c['programs']]
        C += ['', '| Entity | Names used | Writers | Readers only | Why here |', '|---|---|---|---|---|']
        C += [f"| {e['entity']} | {', '.join(e['names'])} | {', '.join(e['writers']) or '-'} | {', '.join(e['readers']) or '-'} | {e['rule']} |" for e in c['entities']]
    I = ['# Interfaces between contexts', '',
         'Each row is a place where programs of one context use data owned by another: in the destination, a call',
         'to an interface of the provider instead of direct access.', '',
         '| Consumer | Provider | Entity | Kind | Programs | Evidence |', '|---|---|---|---|---|---|']
    I += [f"| `{i['consumer']}` | `{i['provider']}` | {i['entity']} | {i['kind']} | {', '.join(i['programs'])} | {', '.join(i['evidence'][:3])}{' ...' if len(i['evidence']) > 3 else ''} |" for i in r['interfaces']]
    I += ['', '## Transfers of control between contexts', '', '| From | To | Count |', '|---|---|---:|']
    I += [f"| `{x['from']}` | `{x['to']}` | {x['count']} |" for x in r['control_transfers_between_contexts']]
    return '\n'.join(C) + '\n', '\n'.join(I) + '\n'


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--cards', required=True); ap.add_argument('--out', required=True)
    ap.add_argument('--decisions'); ap.add_argument('--verify', action='store_true')
    a = ap.parse_args()
    cards = load_cards(a.cards)
    if not cards:
        sys.exit('partition: no cards found')
    dec = json.load(open(a.decisions)) if a.decisions and os.path.exists(a.decisions) else {}
    r = partition(cards, dec)
    placed = [p['program'] for c in r['contexts'] for p in c['programs']]
    assert sorted(placed) == sorted(cards), 'every program must be in exactly one context'
    txt = json.dumps(r, indent=1) + '\n'
    path = os.path.join(a.out, 'contexts.json')
    if a.verify:
        ok = os.path.exists(path) and open(path).read() == txt
        print('verify: contexts.json ' + ('matches the cards and the decisions' if ok else 'DIFFERS from what the cards and the decisions give (edited by hand, or stale)'))
        return 0 if ok else 1
    os.makedirs(a.out, exist_ok=True)
    open(path, 'w').write(txt)
    c_md, i_md = render(r)
    open(os.path.join(a.out, 'contexts.md'), 'w').write(c_md)
    open(os.path.join(a.out, 'interfaces.md'), 'w').write(i_md)
    print(f"partition: {len(cards)} programs in {len(r['contexts'])} contexts; {len(r['interfaces'])} interfaces "
          f"({sum(1 for i in r['interfaces'] if i['kind'] == 'write')} writes); order in {len(r['order'])} stages -> {a.out}")
    return 0


if __name__ == '__main__':
    sys.exit(main())
