#!/usr/bin/env python3
"""Check the program cards against the legacy sources and against an independent census.

Usage:
  check_cards.py --cards <dir> --deps <deps.json> --inventory <inventory.json> --legacy <legacy-dir>
                 [--accepted <accepted-differences.json>] [--out <reconciliation.json>]

Exit 0 only if every check passes. Checks:

  coverage        every COBOL program of the census has a card, and no card is without a program
  evidence        every `path:line` quoted in a card exists in the legacy, and when the card says what should
                  be there (`expect`), that text is found on the line or just after it (a statement may
                  continue on following lines)
  content         every card is exactly what build_cards.py produces from the facts: a card edited by hand,
                  or not rebuilt after the facts changed, fails
  graph           every edge of graph.json joins two existing nodes; every card is a node
  reconciliation  the extracted facts agree with counts obtained independently:
                    programs            number of programs: facts vs census
                    cics-commands       per program, number of EXEC CICS commands: facts vs census
                    cics-verbs          per program and verb (first word): facts vs census
                    static-calls        per program, set of CALL 'literal' targets: facts vs census
                    copybooks           per program, set of COPY members: facts vs census
                    sql-statements      per program, number of EXEC SQL blocks: facts vs census
                    mq-calls            per program, number of MQ API calls: facts vs census
                    transactions        DEFINE TRANSACTION in resource-definition files (plain text count) vs facts
                    job-members         JCL members of the census vs jobs and procedures in the facts

A difference that is understood and legitimate is not silenced by editing this script: it is written in the
accepted-differences file as {"check": ..., "key": ..., "reason": ...}. Accepted differences are listed in the
report with their reason, so a reviewer can contest them. `key` is the program name, or "*" for a whole check.
Standard library only.
"""
import argparse
import collections
import glob
import json
import os
import re
import sys

WINDOW = 15   # lines after the quoted one in which the expected text may appear (multi-line statements)


def base(p):
    return os.path.basename(p).rsplit('.', 1)[0].upper()


def walk_evidence(x, acc):
    if isinstance(x, dict):
        if 'at' in x and isinstance(x['at'], str):
            acc.append(x)
        for v in x.values():
            walk_evidence(v, acc)
    elif isinstance(x, list):
        for v in x:
            walk_evidence(v, acc)


def main():
    ap = argparse.ArgumentParser()
    for o in ('--cards', '--deps', '--inventory', '--legacy'):
        ap.add_argument(o, required=True)
    ap.add_argument('--accepted'); ap.add_argument('--out')
    a = ap.parse_args()
    deps = json.load(open(a.deps)); inv = json.load(open(a.inventory))
    accepted = json.load(open(a.accepted)) if a.accepted and os.path.exists(a.accepted) else []
    acc = {(x['check'], x['key']): x['reason'] for x in accepted}
    cards = {}
    for f in sorted(glob.glob(os.path.join(a.cards, 'cards', '*.json'))):
        c = json.load(open(f)); cards[c['program']] = c
    failures, accepted_used, counts = [], [], collections.Counter()

    def differ(check, key, expected, actual, detail=''):
        counts[check] += 1
        reason = acc.get((check, key)) or acc.get((check, '*'))
        item = {'check': check, 'key': key, 'census': expected, 'facts': actual}
        if detail:
            item['detail'] = detail
        if reason:
            item['accepted_because'] = reason; accepted_used.append(item)
        else:
            failures.append(item)

    def fail(check, key, detail):
        counts[check] += 1
        failures.append({'check': check, 'key': key, 'detail': detail})

    census = {base(p): v for p, v in inv['cobol'].items()}
    # ---- coverage
    for n in sorted(set(census) - set(cards)):
        fail('coverage', n, 'program in the census without a card')
    for n in sorted(set(cards) - set(census)):
        fail('coverage', n, 'card without a program in the census')
    # ---- evidence
    cache = {}
    n_ev = 0
    for name, c in sorted(cards.items()):
        evs = []
        walk_evidence(c, evs)
        for e in evs:
            n_ev += 1
            m = re.match(r'(.+):(\d+|None)$', e['at'])
            if not m or m.group(2) == 'None':
                fail('evidence', name, f'evidence without a line number: {e["at"]}'); continue
            path, line = m.group(1), int(m.group(2))
            full = os.path.join(a.legacy, path)
            if full not in cache:
                cache[full] = open(full, encoding='latin-1').read().splitlines() if os.path.exists(full) else None
            src = cache[full]
            if src is None:
                fail('evidence', name, f'file not in the legacy: {path}'); continue
            if not 1 <= line <= len(src):
                fail('evidence', name, f'{e["at"]}: the file has {len(src)} lines'); continue
            exp = e.get('expect')
            if exp:
                window = ' '.join(src[line - 1:line - 1 + WINDOW]).upper()
                if exp.upper() not in window:
                    fail('evidence', name, f'{e["at"]}: expected "{exp}" on that line or the {WINDOW - 1} after it')
    # ---- content: a card must be exactly what the builder produces from the facts (no hand edits, no stale cards)
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import build_cards
    rebuilt = build_cards.build(deps, inv)
    for name in sorted(set(rebuilt) & set(cards)):
        got = dict(cards[name]); want = dict(rebuilt[name]); got.pop('notes', None); want.pop('notes', None)
        if got != want:
            keys = sorted(k for k in set(got) | set(want) if got.get(k) != want.get(k))
            fail('content', name, 'card differs from what the builder produces from the facts, in: ' + ', '.join(keys) + ' (edited by hand, or not rebuilt after the facts changed)')
    # ---- graph
    gpath = os.path.join(a.cards, 'graph.json')
    if not os.path.exists(gpath):
        fail('graph', '*', 'graph.json missing')
    else:
        g = json.load(open(gpath)); ids = {n['id'] for n in g['nodes']}
        for e in g['edges']:
            if e['from'] not in ids or e['to'] not in ids:
                fail('graph', e['from'], f'edge to {e["to"]} joins a missing node')
        for n in cards:
            if 'PGM:' + n not in ids:
                fail('graph', n, 'card without a node in the graph')
    # ---- reconciliation with the independent census
    progs = deps['programs']
    if len(progs) != len(census):
        differ('programs', '*', len(census), len(progs))
    for n in sorted(set(census) & set(progs)):
        cz, p = census[n], progs[n]
        cics_c = sum(cz['exec_cics'].values()); cics_f = len(p.get('cics', []))
        if cics_c != cics_f:
            differ('cics-commands', n, cics_c, cics_f)
        vc = collections.Counter(); vf = collections.Counter()
        for v, k in cz['exec_cics'].items():
            vc[v.split()[0]] += k
        for x in p.get('cics', []):
            vf[x['verb'].split()[0]] += 1
        for v in sorted(set(vc) | set(vf)):
            if vc[v] != vf[v]:
                differ('cics-verbs', n, vc[v], vf[v], v)
        sc, sf = set(cz['call_static']), set(p.get('calls', []))
        if sc != sf:
            differ('static-calls', n, sorted(sc), sorted(sf))
        cc, cf = set(cz['copy']), set(p.get('copies', []))
        if cc != cf:
            differ('copybooks', n, sorted(cc - cf), sorted(cf - cc), 'only in census / only in facts')
        qc, qf = cz['markers'].get('exec_sql', 0), len(p.get('sql_stmts', []))
        if qc != qf:
            differ('sql-statements', n, qc, qf)
        mc, mf = cz['markers'].get('mq_call', 0), len((p.get('mq_facts') or {}).get('api_calls', []))
        if mc != mf:
            differ('mq-calls', n, mc, mf)
    plain = 0
    for root, _, files in os.walk(a.legacy):
        for f in files:
            if f.lower().endswith('.csd'):
                txt = open(os.path.join(root, f), encoding='latin-1').read()
                plain += len(re.findall(r'^\s*DEFINE\s+TRANSACTION\s*\(', txt, re.M | re.I))
    tf = len(deps.get('csd_transactions', {}))
    if plain != tf:
        differ('transactions', '*', plain, tf)
    jc, jf = len(inv.get('jcl', {})), len(deps.get('jcl', {}))
    if jc != jf:
        differ('job-members', '*', jc, jf)
    unused = sorted(k for k in acc if not any((x['check'], x['key']) == k or (x['check'], '*') == k for x in accepted_used))
    report = {'cards': len(cards), 'evidence_checked': n_ev, 'failures': failures, 'accepted': accepted_used,
              'accepted_but_no_longer_needed': [{'check': c, 'key': k} for c, k in unused],
              'differences_by_check': dict(sorted(counts.items()))}
    if a.out:
        with open(a.out, 'w') as f:
            f.write(json.dumps(report, indent=1) + '\n')
    by = collections.Counter(x['check'] for x in failures)
    print(f"check: {len(cards)} cards, {n_ev} evidence references checked; failures {len(failures)} "
          f"{dict(sorted(by.items())) if by else ''}; accepted differences {len(accepted_used)}"
          + (f"; {len(unused)} accepted entries no longer needed" if unused else ''))
    for x in failures[:25]:
        print('  FAIL', json.dumps(x))
    if len(failures) > 25:
        print(f'  ... {len(failures) - 25} more in the report')
    return 1 if failures or unused else 0


if __name__ == '__main__':
    sys.exit(main())
