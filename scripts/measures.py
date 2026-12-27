#!/usr/bin/env python3
"""Measures of the paper that tools/totals.py does not give. Reads only files of the repository.

  python3 scripts/measures.py --root .

1. Cost by kind of unit (paper, section 3.5): the metrics files under issues/metrics/, each attributed to its unit of
   issues/plan.json (a file "<unit>-resumed*.md.metrics.json" belongs to <unit>), summed by kind.
2. Concurrency (paper, section 4.2): from started_at and finished_at of every metrics file of the implementation (units,
   reviews, openings of the waves), the hours in which exactly k of them were open, inside the window that goes
   from the first start to the last end of a unit.
It estimates nothing; a file without a cost counts 0 and is listed.
"""
import argparse, collections, datetime, glob, json, os, re, statistics

ap = argparse.ArgumentParser(); ap.add_argument('--root', default='.')
ap.add_argument('--until', help='end of the window, ISO time (the paper uses the closing of the queue, 2026-12-03T05:35:00+00:00)')
A = ap.parse_args()
R = A.root
units = {u['id']: u for u in json.load(open(os.path.join(R, 'issues/plan.json')))['units']}
ts = lambda s: datetime.datetime.fromisoformat(s)

def cost(d):
    c = d.get('cost') or {}
    for k in ('total_priced',):
        if isinstance(c.get(k), (int, float)): return c[k]
    return 0.0

per_unit, no_cost, spans, other = collections.defaultdict(lambda: [0.0, 0.0, 0]), [], [], []
for f in sorted(glob.glob(os.path.join(R, 'issues/metrics/*.metrics.json'))):
    d = json.load(open(f)); name = os.path.basename(f)[:-len('.md.metrics.json')]
    uid = name if name in units else re.sub(r'-resumed.*$', '', name)
    spans.append((ts(d['duration']['started_at']), ts(d['duration']['finished_at'])))
    if uid not in units: other.append(name); continue      # corrections of the method: in the intervals, not in the kinds
    c = cost(d)
    if not c: no_cost.append(name)
    per_unit[uid][0] += c; per_unit[uid][1] += d['duration']['seconds']; per_unit[uid][2] += 1

print('1. Cost by kind of unit')
for kind in ('program', 'data', 'added'):
    rows = [v for u, v in per_unit.items() if units[u]['kind'] == kind]
    cs = [r[0] for r in rows]
    print(f"  {kind:8} units {len(rows):3}  cost {sum(cs):7.2f}  mean {statistics.mean(cs):5.2f}  min {min(cs):5.2f}  max {max(cs):5.2f}"
          f"  median minutes {statistics.median(r[1] for r in rows) / 60:5.1f}")
print(f"  files {sum(v[2] for v in per_unit.values())}, units resumed {sum(1 for v in per_unit.values() if v[2] > 1)},"
      f" files without a cost: {len(no_cost)} {no_cost}; files that are not units of the plan: {len(other)}")

for pat in ('issues/reviews/*.metrics.json', 'issues/waves/*.metrics.json'):
    for f in glob.glob(os.path.join(R, pat)):
        d = json.load(open(f))['duration']
        if d.get('started_at') and d.get('finished_at'): spans.append((ts(d['started_at']), ts(d['finished_at'])))
t0, t1 = min(s for s, _ in spans), max(e for _, e in spans)
if A.until: t1 = max(t1, ts(A.until))
ev = sorted([(s, 1) for s, _ in spans] + [(e, -1) for _, e in spans])
hours, k, prev = collections.Counter(), 0, t0
for t, dlt in ev:
    hours[k] += (t - prev).total_seconds() / 3600; k += dlt; prev = t
hours[0] += (t1 - prev).total_seconds() / 3600
busy = sum(h for n, h in hours.items() if n)
print('2. Concurrency')
print(f"  window {t0.isoformat()} to {t1.isoformat()}: {(t1 - t0).total_seconds() / 3600:.2f} h; covered by at least one interval {busy:.2f} h; outside {hours[0]:.2f} h")
print('  hours with exactly k intervals open:', {n: round(h, 1) for n, h in sorted(hours.items()) if n})
print(f"  mean while at least one is open: {sum(n * h for n, h in hours.items()) / busy:.2f}")
