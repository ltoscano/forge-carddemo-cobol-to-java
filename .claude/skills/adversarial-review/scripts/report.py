#!/usr/bin/env python3
"""The report of the adversarial review, from the review.json of each sampled program.

Usage: report.py --root . --out adversarial-review/REPORT.md
It counts and lists; it judges nothing. A program of the sample with no review.json is listed as not reviewed.
Standard library only."""
import argparse, json, os

ap = argparse.ArgumentParser(); ap.add_argument('--root', default='.'); ap.add_argument('--out', required=True)
a = ap.parse_args()
D = os.path.join(a.root, 'adversarial-review')
S = json.load(open(os.path.join(D, 'sample.json')))
rows, findings, missing, not_done = [], [], [], []
T = dict(caught=0, survived=0, unit=0, same=0, different=0, nc=0)
for s in S['sample']:
    f = os.path.join(D, s['program'], 'review.json')
    if not os.path.exists(f):
        missing.append(s['program']); continue
    r = json.load(open(f))
    b = [x.get('result') for x in r.get('breaks', [])]; v = [x.get('result') for x in r.get('invented', [])]
    c = dict(caught=b.count('caught'), survived=b.count('survived'), unit=b.count('caught_by_unit_test_only'),
             same=v.count('same'), different=v.count('different'), nc=v.count('not_comparable'))
    for k in T: T[k] += c[k]
    inv = f"{c['same']} / {c['different']} / {c['nc']}" if s['stratum'] == 'executed' else 'legacy cannot be run'
    rows.append(f"| {s['program']} | {s['stratum']} | {s['source_lines']} | {c['caught']} / {c['survived']} / {c['unit']} | {inv} | {len(r.get('findings', []))} |")
    for x in r.get('findings', []):
        findings.append(f"- **{s['program']}**, {x.get('kind')}: {x.get('summary')} Repeat: `{x.get('repeat')}`")
    for x in r.get('not_done', []):
        if x: not_done.append(f"- {s['program']}: {x}")
pop = S['population']; n = sum(pop.values()); breaks = T['caught'] + T['survived'] + T['unit']
out = [
    '# Adversarial review on a sample', '',
    f"Sample: {len(S['sample'])} of {n} translated programs ({', '.join(f'{k} {v}' for k, v in pop.items())} in the population), "
    f"seed `{S['seed']}`, {S['per_stratum']} per stratum. Reviewed: {len(rows)}." + (f" **Not reviewed: {', '.join(missing)}.**" if missing else ''), '',
    f"- Deliberate breaks: {breaks}; caught by a parity test {T['caught']}, survived {T['survived']}, caught only by a unit test of the translator {T['unit']}.",
    f"- Invented inputs, legacy against translation: {T['same'] + T['different'] + T['nc']}; same {T['same']}, **different {T['different']}**, not comparable {T['nc']}.",
    f"- Findings as the agents wrote them: {len(findings)} (each is read and repeated before it becomes an issue; see below).", '',
    '| Program | Stratum | Source lines | Breaks: caught / survived / unit test only | Invented: same / different / not comparable | Findings |',
    '| --- | --- | --- | --- | --- | --- |', *rows, '',
    '## Findings', '', *(findings or ['None.']), '',
    '## Not done', '', *(not_done or ['Nothing declared.']), '',
]
open(os.path.join(a.root, a.out), 'w').write('\n'.join(out))
print(f"report: {len(rows)} programs reviewed, {len(missing)} missing; breaks {T['caught']} caught, {T['survived']} survived, {T['unit']} unit only; "
      f"cases {T['same']} same, {T['different']} different, {T['nc']} not comparable; {len(findings)} findings -> {a.out}")
