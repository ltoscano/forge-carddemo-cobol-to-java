#!/usr/bin/env python3
"""The totals of time and cost of the migration: every metrics file of the repository, added up by step.

Usage: totals.py --root . --out totals.md [--agents <file>] [--conversation <transcript.jsonl> --since <ISO time>]

Reads every tracked *.metrics.json (git ls-files) and groups it by where it lies. It adds; it estimates nothing:
a file without tokens is counted as such, a cost that is not complete is said so, and time is given twice, as the
sum of the durations (work, with agents in parallel counted each) and as the calendar span.
  --agents        the output of "run_metrics.py session-agents --json [--since ...]": the agents of the session whose
                  transcript no metrics file holds are added as one line (service steps, agents that left no file).
  --conversation  the transcript of the orchestration session itself: its own requests since --since, less what
                  the metrics files of that session already count in scope "main", are added as one line.
Both need the transcripts of the host the migration ran on; without them the two lines say "not measured".
Writes <out> and <out minus .md>.json. Standard library only."""
import argparse, datetime, json, os, subprocess, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import run_metrics as rm

ap = argparse.ArgumentParser()
ap.add_argument('--root', default='.'); ap.add_argument('--out', required=True)
ap.add_argument('--agents'); ap.add_argument('--conversation'); ap.add_argument('--since')
a = ap.parse_args()
KEYS = ('requests', 'input', 'output', 'cache_read', 'cache_write_5m', 'cache_write_1h')


def group(path):
    parts = path.split('/')
    if len(parts) == 1:
        return 'pre-analysis'
    if parts[0] == 'issues' and len(parts) > 2:
        if parts[1] == 'metrics':
            return 'implementation: corrections of the method' if parts[2].startswith('method-') else 'implementation: units'
        return {'reviews': 'implementation: reviews', 'waves': 'implementation: opening the waves'}.get(parts[1], 'issues/' + parts[1])
    return parts[0]


files = subprocess.run(['git', '-C', a.root, 'ls-files', '*.metrics.json'], stdout=subprocess.PIPE, check=True).stdout.decode().split()
G, held, main_by_session, first, last = {}, set(), {}, None, None
for f in files:
    d = json.load(open(os.path.join(a.root, f)))
    g = G.setdefault(group(f), {'files': 0, 'without_tokens': 0, 'cost_incomplete': 0, 'seconds': 0.0, 'cost_usd': 0.0,
                                 'tokens': dict.fromkeys(KEYS, 0), 'external': {}, 'first': None})
    g['files'] += 1
    g['seconds'] += d['duration']['seconds']
    s, e = d['duration']['started_at'], d['duration']['finished_at']
    g['first'] = min(g['first'] or s, s); first = min(first or s, s); last = max(last or e, e)
    held.update((d.get('tokens_from') or {}).get('transcripts') or [])
    if d.get('tokens_not_measured') or not d.get('models'):
        g['without_tokens'] += 1
    for m in (d.get('models') or {}).values():
        for k in KEYS:
            g['tokens'][k] += m['tokens'].get(k, 0)
        mt = (m.get('by_scope') or {}).get('main')
        if mt:
            main_by_session.setdefault(d.get('session_id'), []).append((s, e))
    c = d.get('cost') or {}
    g['cost_usd'] += c.get('total_priced') or 0
    if d.get('models') and not c.get('complete'):
        g['cost_incomplete'] += 1
    for x in d.get('external_agents') or []:
        ex = g['external'].setdefault(f"{x.get('name')} ({x.get('model')})", {'tokens': 0, 'seconds': 0})
        ex['tokens'] += x.get('tokens_total') or x.get('tokens') or 0; ex['seconds'] += x.get('seconds') or 0

extra = {}
if a.agents:
    ag = [g for g in json.load(open(a.agents))['agents'] if os.path.basename(g['transcript']) not in held]
    extra['agents of the session with no metrics file'] = {
        'agents': len(ag), 'seconds': round(sum(g['seconds'] for g in ag), 1), 'cost_usd': round(sum(g['cost_usd'] for g in ag), 4)}
if a.conversation and a.since:
    pricing = json.load(open(os.path.join(rm.HERE, 'pricing.json')))
    t0, far = rm.parse_ts(a.since), rm.now() + datetime.timedelta(days=1)
    sid = os.path.splitext(os.path.basename(a.conversation))[0]

    def cost(t_from, t_to):
        tok = rm.usage_between([a.conversation], t_from, t_to)
        models = {m: {'tokens': t} for m, t in tok.items()}
        total, unpriced = rm.priced(models, pricing)
        return total, sum(t['requests'] for t in tok.values()), unpriced
    whole, req, unpriced = cost(t0, far)
    inside = sum(cost(rm.parse_ts(s), rm.parse_ts(e))[0] for s, e in main_by_session.get(sid, []) if rm.parse_ts(e) >= t0)
    extra['conversation of the orchestration session, outside the measured steps'] = {
        'since': a.since, 'requests': req, 'cost_usd': round(whole - inside, 4), 'already_in_steps_usd': round(inside, 4), 'not_priced': unpriced}

order = sorted(G, key=lambda k: G[k]['first'])
tot = {'files': sum(g['files'] for g in G.values()), 'without_tokens': sum(g['without_tokens'] for g in G.values()),
       'seconds': round(sum(g['seconds'] for g in G.values()), 1), 'cost_usd': round(sum(g['cost_usd'] for g in G.values()), 4)}
grand = tot['cost_usd'] + sum(x['cost_usd'] for x in extra.values())
span = (rm.parse_ts(last) - rm.parse_ts(first)).total_seconds()
h = lambda s: f'{s / 3600:.1f} h'
out = ['# Totals of time and cost', '',
       f"From {len(files)} metrics files, in the order the steps started. Costs are API list prices (`tools/pricing.json`): an equivalent, not an invoice.", '',
       '| Step (where its metrics lie) | Files | Without tokens | Sum of durations | Requests | Output tokens | Cost USD |',
       '| --- | --- | --- | --- | --- | --- | --- |']
for k in order:
    g = G[k]
    note = f" ({g['cost_incomplete']} incomplete)" if g['cost_incomplete'] else ''
    out.append(f"| {k} | {g['files']} | {g['without_tokens']} | {h(g['seconds'])} | {g['tokens']['requests']} | {g['tokens']['output']} | {g['cost_usd']:.2f}{note} |")
out += [f"| **All metrics files** | {tot['files']} | {tot['without_tokens']} | {h(tot['seconds'])} | | | **{tot['cost_usd']:.2f}** |", '']
for k in ('agents of the session with no metrics file', 'conversation of the orchestration session, outside the measured steps'):
    x = extra.get(k)
    out.append(f"- {k[0].upper() + k[1:]}: " + (f"{x['cost_usd']:.2f} USD ({x.get('agents', x.get('requests'))} {'agents' if 'agents' in x else 'requests'})" if x else 'not measured'))
out += [f"- **Everything measured: {grand:.2f} USD.**",
        f"- Calendar: from {first} to {last}, {h(span)} ({span / 86400:.1f} days). The sum of the durations counts agents that worked at the same time once each, and includes waiting for checks and for the user.", '']
ext = {n: v for g in G.values() for n, v in g['external'].items()}
if ext:
    out += ['External agents (their tokens are reported by the steps; cost not priced):', '']
    agg = {}
    for g in G.values():
        for n, v in g['external'].items():
            e = agg.setdefault(n, {'tokens': 0, 'seconds': 0}); e['tokens'] += v['tokens']; e['seconds'] += v['seconds']
    out += [f"- {n}: {str(v['tokens']) + ' tokens' if v['tokens'] else 'tokens not reported'}, {h(v['seconds'])}" for n, v in sorted(agg.items())] + ['']
out += ['Not in these totals: what was done before the first step started its clock; the time of the person; the checks run by the continuous integration (minutes of hosted runners).', '']
open(os.path.join(a.root, a.out), 'w').write('\n'.join(out))
json.dump({'groups': {k: G[k] for k in order}, 'all_files': tot, 'extra': extra, 'everything_measured_usd': round(grand, 4),
           'calendar': {'first': first, 'last': last, 'seconds': span}}, open(os.path.join(a.root, a.out[:-3] + '.json'), 'w'), indent=1)
print('\n'.join(out))
