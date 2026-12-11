#!/usr/bin/env python3
"""The sample of translated programs the adversarial review works on (decision M75).

Two strata, because the review can do different things in each:
  executed   the program has references recorded by running the legacy (references/cases/<PROGRAM>): the review
             can invent new inputs and compare the legacy with the translation;
  read       the program is judged only by scenarios derived from the source (tests/scenarios/<PROGRAM>): the
             review can only prove that its tests are able to fail.
In each stratum: the largest program by lines of source (the most to get wrong), then programs in the order of
sha256(seed + name), skipping a context already taken while another context is left. The order depends on the
seed only, so that the sample can be drawn again and nobody chooses the easy programs.

Usage: sample.py --root . --per-stratum 4 [--seed <text>] --out adversarial-review/sample.json
Standard library only."""
import argparse, glob, hashlib, json, os

ap = argparse.ArgumentParser()
ap.add_argument('--root', default='.'); ap.add_argument('--per-stratum', type=int, default=4)
ap.add_argument('--seed', default='adversarial-review'); ap.add_argument('--out', required=True)
a = ap.parse_args()
R = a.root
units = {u['id'][5:]: u for u in json.load(open(os.path.join(R, 'issues/plan.json')))['units'] if u['kind'] == 'program'}
sources = {}
for f in glob.glob(os.path.join(R, 'legacy/**/*'), recursive=True):
    base, ext = os.path.splitext(os.path.basename(f))
    if ext.lower() == '.cbl':
        sources[base.upper()] = f
pop = {'executed': [], 'read': []}
left_out = []
for p, u in sorted(units.items()):
    if not os.path.exists(os.path.join(R, 'destination/translated', p)):
        left_out.append({'program': p, 'reason': 'not translated'}); continue
    cases = sorted(os.path.basename(os.path.dirname(c)) for c in glob.glob(os.path.join(R, 'references/cases', p, '*/case.json')))
    scen = os.path.exists(os.path.join(R, 'tests/scenarios', p, 'scenarios.json'))
    if not cases and not scen:
        left_out.append({'program': p, 'reason': 'no reference case and no scenario'}); continue
    src = sources.get(p)
    lines = sum(1 for _ in open(src, errors='replace')) if src else 0
    pop['executed' if cases else 'read'].append({
        'program': p, 'context': u['context'], 'module': u['module'], 'source': os.path.relpath(src, R) if src else None,
        'source_lines': lines, 'reference_cases': len(cases), 'scenarios': scen})
sample = []
for stratum, items in pop.items():
    if not items:
        continue
    order = sorted(items, key=lambda i: hashlib.sha256((a.seed + i['program']).encode()).hexdigest())
    largest = max(items, key=lambda i: (i['source_lines'], i['program']))
    chosen, why = [largest], {largest['program']: 'largest of its stratum'}
    while len(chosen) < min(a.per_stratum, len(items)):
        taken = {c['context'] for c in chosen}
        rest = [i for i in order if i not in chosen]
        fresh = [i for i in rest if i['context'] not in taken]
        nxt = (fresh or rest)[0]
        chosen.append(nxt); why[nxt['program']] = 'order of the seed' + ('' if fresh else ' (every context already taken)')
    for c in chosen:
        sample.append(dict(c, stratum=stratum, chosen_because=why[c['program']]))
out = {'rule': __doc__.split('\n\n')[1].strip(), 'seed': a.seed, 'per_stratum': a.per_stratum,
       'population': {k: len(v) for k, v in pop.items()}, 'left_out': left_out, 'sample': sample}
os.makedirs(os.path.dirname(os.path.join(R, a.out)) or '.', exist_ok=True)
json.dump(out, open(os.path.join(R, a.out), 'w'), indent=1); open(os.path.join(R, a.out), 'a').write('\n')
print(f"sample: {len(sample)} programs of {sum(len(v) for v in pop.values())} "
      f"({', '.join(f'{k} {len(v)}' for k, v in pop.items())}); {len(left_out)} left out -> {a.out}")
for s in sample:
    print(f"  {s['stratum']:9} {s['program']:9} {s['context']:18} {s['source_lines']:5} lines  {s['chosen_because']}")
