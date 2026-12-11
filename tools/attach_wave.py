#!/usr/bin/env python3
"""After a run of the migration loop: attach to each metrics file on main the tokens and cost of the agent that
wrote it, from that agent's transcript (decision M68: agents of one run share a session, so they write their
metrics with RUN_METRICS_TOKENS=later).

Usage: attach_wave.py --since <ISO time of the launch> --wave <first wave number of the run>

It maps the label of each agent of the session (run_metrics.py session-agents) to a file: "implement #N <unit>" to
issues/metrics/<unit>.md.metrics.json (or <unit>-resumed), "review #N <unit>" to issues/reviews/<unit>.md.metrics.json,
"next-wave K" to issues/waves/<wave + K - 1>.md.metrics.json. A file that is not on main (an agent that stopped keeps
it on its branch) or already holds tokens is reported, not touched. Prints what was attached and the totals.
Standard library only."""
import argparse
import json
import os
import re
import subprocess
import sys

ap = argparse.ArgumentParser()
ap.add_argument('--since', required=True)
ap.add_argument('--wave', type=int, required=True)
a = ap.parse_args()
here = os.path.dirname(os.path.abspath(__file__))
d = json.loads(subprocess.run([sys.executable, os.path.join(here, 'run_metrics.py'), 'session-agents', '--json', '--since', a.since],
                              stdout=subprocess.PIPE, check=True).stdout)
done, left, total = [], [], 0.0
for g in d['agents']:
    total += g['cost_usd']
    label = g['for']
    m = re.match(r'(implement|review) #\d+ (\S+)$', label)
    w = re.match(r'next-wave (\d+)$', label)
    if m:
        folder = 'issues/metrics' if m.group(1) == 'implement' else 'issues/reviews'
        files = [f'{folder}/{m.group(2)}-resumed.md.metrics.json', f'{folder}/{m.group(2)}.md.metrics.json']
    elif w:
        files = [f'issues/waves/{a.wave + int(w.group(1)) - 1}.md.metrics.json']
    else:
        left.append((label, g['cost_usd'], 'a service step of the loop: no file')); continue
    todo = [f for f in files if os.path.exists(f) and json.load(open(f)).get('tokens_not_measured')]
    if not todo:
        why = 'no metrics file on main' if not any(os.path.exists(f) for f in files) else 'its file already holds tokens'
        left.append((label, g['cost_usd'], why)); continue
    r = subprocess.run([sys.executable, os.path.join(here, 'run_metrics.py'), 'attach', todo[0], '--transcript', g['transcript']],
                       stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    (done if r.returncode == 0 else left).append((label, g['cost_usd'], todo[0] if r.returncode == 0 else r.stdout.decode().strip()[-120:]))
for label, cost, f in done:
    print(f'attached  {cost:8.4f} USD  {label}  ->  {f}')
for label, cost, why in left:
    print(f'left      {cost:8.4f} USD  {label}  ({why})')
print(f"attach_wave: {len(done)} files attached ({sum(c for _, c, _ in done):.2f} USD), {len(left)} agents without a file "
      f"({sum(c for _, c, _ in left):.2f} USD); the run: {len(d['agents'])} agents, {total:.2f} USD, complete: {d['complete']}")
