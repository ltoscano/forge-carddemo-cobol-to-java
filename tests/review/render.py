#!/usr/bin/env python3
"""Writes tests/review.md from the sample (review/sample.json), the comparison of the blind readings with the
scenarios (review/comparison.json, by compare-readings.py) and this session's verdict on every reading that differs
(review/classification.json, written by hand after reading the source), plus the scenarios found unusable."""
import json, os, collections
T = 'tests'
sample = json.load(open(f'{T}/review/sample.json'))['sample']
comp = {(x['program'], x['id']): x for x in json.load(open(f'{T}/review/comparison.json'))}
cls = json.load(open(f'{T}/review/classification.json'))
unusable = json.load(open(f'{T}/review/unusable.json'))
rows, cnt = [], collections.Counter()
for s in sample:
    k = (s['program'], s['id']); c = comp.get(k, {})
    v = cls.get(f'{k[0]}/{k[1]}')
    verdict = 'agrees' if c.get('status') == 'agrees' else (v['verdict'] if v else 'NOT CLASSIFIED')
    cnt[verdict] += 1
    note = '' if c.get('status') == 'agrees' else f"{v['why']}" + (f" ({v['lines']})" if v and v.get('lines') else '') if v else ''
    rows.append(f"| {k[0]} | {k[1]} | {s['data_changes']} | {c.get('items_compared', 0)} | {verdict} | {note} |")
A = ['# Review of the scenarios by this session', '',
     'The scenarios are one reading of the source by another model (Codex). This file is a second reading of a sample,',
     'by this session, made blind: per program the scenario with the most data changes (with none, the first by id) and one',
     'more for every ten (`tests/sample.py`); readers of this session (Claude subagents) got only `given` and `when`',
     '(`tests/review/blind/`), the source and the prompt `tests/review/reader-prompt.md`, and wrote their own outcome',
     '(`tests/review/readings/`). `tests/compare-readings.py` compared the two outcomes on every item both state',
     '(`tests/review/comparison.json`); every reading that differs was then judged by this session on the source',
     '(`tests/review/classification.json`). An item a reader could not decide is not compared.', '',
     f"**Result: {len(sample)} scenarios read; " + '; '.join(f'{v} {k}' for k, v in sorted(cnt.items())) + '.**', '',
     'A disagreement settled by the source for the scenario leaves the scenario as it is. A disagreement for the reader',
     'would go back to the other model (step 5 of the skill) and, if held, be marked disputed: there is none.', '',
     '| Program | Scenario | Data changes | Items compared | Verdict | What decides |', '|---|---|---:|---:|---|---|'] + rows
A += ['', '## Disputed scenarios', '', 'None.', '', '## Scenarios unusable after the second answer', '',
      'They still fail the check (`tests/scenario-check.json`) after the other model was asked again with the lines of the check;',
      'not repaired by hand. Their tests stay, red, and must not be used as acceptance until the hierarchical database has',
      'its stores (D13).', '', '| Program | Scenario | Problem |', '|---|---|---|']
A += [f"| {u['program']} | {u['id']} | {u['problem']} |" for u in unusable]
open(f'{T}/review.md', 'w').write('\n'.join(A) + '\n')
print('review:', dict(cnt), len(unusable), 'unusable')
