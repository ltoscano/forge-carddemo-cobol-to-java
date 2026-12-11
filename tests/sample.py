#!/usr/bin/env python3
"""The sample of scenarios this session reads itself (step 5 of parity-tests-2-java, decision M32).

For every program: the scenario with the most data changes (with none, the first by id), and one more for every
ten scenarios of the program (the next ones by number of data changes, then by id). For each, a blind file with
only `given` and `when` (no purpose, no evidence, no `then`), so that the reader works the outcome out from the
source. Usage: sample.py <tests dir>   ->  <tests>/review/sample.json and <tests>/review/blind/<PROGRAM>.json
"""
import glob, json, os, sys

out = sys.argv[1]
sample, blind = [], {}
for f in sorted(glob.glob(os.path.join(out, 'scenarios', '*', 'scenarios.json'))):
    prog = os.path.basename(os.path.dirname(f))
    try:
        sc = json.load(open(f))['scenarios']
    except (ValueError, KeyError):
        continue
    if not sc:
        continue
    ranked = sorted(sc, key=lambda s: (-len((s.get('then') or {}).get('data_changes') or []), s['id']))
    n = 1 + len(sc) // 10
    for s in ranked[:n]:
        sample.append({'program': prog, 'id': s['id'], 'data_changes': len((s.get('then') or {}).get('data_changes') or [])})
        blind.setdefault(prog, []).append({'id': s['id'], 'given': s.get('given'), 'when': s.get('when')})
os.makedirs(os.path.join(out, 'review', 'blind'), exist_ok=True)
for p, items in blind.items():
    json.dump({'program': p, 'scenarios': items}, open(os.path.join(out, 'review', 'blind', p + '.json'), 'w'), indent=1)
json.dump({'rule': 'per program: most data changes (else first by id), plus one per ten scenarios', 'sample': sample},
          open(os.path.join(out, 'review', 'sample.json'), 'w'), indent=1)
print(f"sample: {len(sample)} scenarios of {len(blind)} programs -> {out}/review/sample.json, blind inputs in {out}/review/blind/")
