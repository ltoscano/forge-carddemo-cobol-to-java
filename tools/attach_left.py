#!/usr/bin/env python3
"""Attach tokens and cost to the metrics files that attach_wave.py left without them.

attach_wave.py maps an agent to a file by its label alone; a unit that was resumed has several agents with one
label, and the file of each run stayed "tokens to be attached". This script maps by label AND time: a file written
by step implement-issue-<N>, review-unit-<N> or next-wave-* gets the agent with that label which was active when
the step started (the nearest start before it), and whose transcript no metrics file holds yet.

Usage: attach_left.py [--since <ISO time>] [--dry-run]      (run where the session started; needs its transcripts)
A file with no such agent is reported and left as it is. Standard library only."""
import datetime, json, os, re, subprocess, sys

here = os.path.dirname(os.path.abspath(__file__))
dry = '--dry-run' in sys.argv
since = sys.argv[sys.argv.index('--since') + 1] if '--since' in sys.argv else None
ts = lambda s: datetime.datetime.fromisoformat(s)
cmd = [sys.executable, os.path.join(here, 'run_metrics.py'), 'session-agents', '--json'] + (['--since', since] if since else [])
agents = json.loads(subprocess.run(cmd, stdout=subprocess.PIPE, check=True).stdout)['agents']
files = subprocess.run(['git', 'ls-files', '*.metrics.json'], stdout=subprocess.PIPE, check=True).stdout.decode().split()
used, todo = set(), []
for f in files:
    d = json.load(open(f))
    used.update((d.get('tokens_from') or {}).get('transcripts') or [])
    if d.get('tokens_not_measured'):
        todo.append((d['duration']['started_at'], f, d['step']))
done = left = 0
total = 0.0
for started, f, step in sorted(todo):
    m = re.match(r'(implement-issue|review-unit)-(\d+)$', step)
    if m:
        want = re.compile(r'%s #%s\b' % ('implement' if m.group(1) == 'implement-issue' else 'review', m.group(2)))
    elif step.startswith('next-wave'):
        want = re.compile(r'next-wave \d+$')
    else:
        want = re.compile(re.escape(step.replace('-', ' ')), re.I)
    t = ts(started)
    cands = [g for g in agents if want.match(g['for']) and os.path.basename(g['transcript']) not in used
             and ts(g['first_at']) <= t + datetime.timedelta(seconds=30)
             and t <= ts(g['first_at']) + datetime.timedelta(seconds=g['seconds'] + 60)]
    if not cands:
        left += 1; print(f'left      {f}  (step {step}, started {started}: no agent with that label active then)'); continue
    g = max(cands, key=lambda g: g['first_at'])
    if not dry:
        r = subprocess.run([sys.executable, os.path.join(here, 'run_metrics.py'), 'attach', f, '--transcript', g['transcript']],
                           stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        if r.returncode:
            left += 1; print(f'left      {f}  ({r.stdout.decode().strip()[-100:]})'); continue
    used.add(os.path.basename(g['transcript'])); done += 1; total += g['cost_usd']
    print(f"attached  {g['cost_usd']:8.4f} USD  {g['for']} (from {g['first_at']})  ->  {f}")
print(f"attach_left: {done} files {'would be ' if dry else ''}attached ({total:.2f} USD), {left} left of {len(todo)}")
