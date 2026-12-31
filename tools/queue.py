#!/usr/bin/env python3
"""The queue of the migration, as the orchestration needs to see it: what is done, what is being worked, what
stopped, what can be opened next, and whether a pull request stays inside its unit. It reads the plan
(issues/plan.json, issues/published.json) and GitHub (through `gh`); it decides nothing that needs judgement.

Usage:
  queue.py status                    every unit by state; the pull requests open and their checks; the stops
  queue.py next [--max N] [--per-context K]
                                     the units that can be opened now: dependencies closed, not on hold, in the order of
                                     the plan. At most K programs of one context at a time (default 1; programs write
                                     only their own files, decision M72); a unit that is not a program (data, shared,
                                     added) has its context to itself
  queue.py open <unit id>...         label them `ready` (refused for a unit `next` would not offer, unless --force)
  queue.py review <issue number>     the mechanical part of a review: branch, pull request, checks, mergeable, files
                                     outside the unit, what the description must contain, the metrics file.
                                     Exit 0 only if nothing is missing. What it cannot judge is left to the reviewer.

A unit is: done (issue closed), working (ready, in-progress or in-review), stopped (needs-attention), waiting
(blocked). `hold` in the plan (from issues/decisions.json) keeps a unit out of `next`, with its reason.
Standard library only."""
import argparse
import json
import re
import subprocess
import sys
import time

# `gh` cuts a list at --limit without saying so (its default is 30). A list as long as the limit may be cut: stop.
LIMIT = 100000
WORKING = ('ready', 'in-progress', 'in-review')
MUST_SAY = (('Closes #', 'the line that closes the issue'), ('not specific', 'what was written that is not specific to the unit'),
            ('ecision', 'the decisions taken'), (('USD', 'attached'), 'duration and cost (or that the cost is attached later, for an agent of the loop: M68)'))


def gh(*args):
    r = subprocess.run(['gh', *args], stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if r.returncode != 0:
        sys.exit(f"queue: gh {' '.join(args[:3])} failed: {r.stderr.decode()[-300:]}")
    return r.stdout.decode()


def gh_list(kind, *args):
    out = json.loads(gh(kind, 'list', *args, '--limit', str(LIMIT)))
    if len(out) >= LIMIT:
        sys.exit(f'queue: GitHub returned {len(out)} items for "{kind} list", the limit asked for: the list may be cut; raise LIMIT in tools/queue.py')
    return out


def load():
    units = json.load(open('issues/plan.json'))['units']
    number = json.load(open('issues/published.json'))
    issues = {i['number']: i for i in gh_list('issue', '--state', 'all', '--json', 'number,state,labels')}
    lost = [i for i, n in number.items() if n not in issues]
    if lost:
        sys.exit(f"queue: {len(lost)} published units have no issue in the answer of GitHub (first: {lost[0]}, #{number[lost[0]]}): "
                 'wrong repository, issues deleted, or an incomplete list')
    for u in units:
        u['number'] = number.get(u['id'])
        i = issues.get(u['number'])
        labels = [l['name'] for l in i['labels']] if i else []
        u['state'] = ('unpublished' if not i else 'done' if i['state'] == 'CLOSED' else 'stopped' if 'needs-attention' in labels
                      else next((l for l in WORKING if l in labels), 'waiting'))
    return units


def candidates(units, per=1):
    by = {u['id']: u for u in units}
    active = [u for u in units if u['state'] in WORKING or u['state'] == 'stopped']
    programs = {}                                             # programs being worked, by context
    closed = {u['context'] for u in active if u['kind'] != 'program'}   # a unit that is not a program has its context to itself
    for u in active:
        if u['kind'] == 'program':
            programs[u['context']] = programs.get(u['context'], 0) + 1
    out, why_not = [], []
    for u in sorted(units, key=lambda u: u['order']):
        if u['state'] != 'waiting':
            continue
        open_deps = [d for d in u['depends_on'] if by[d]['state'] != 'done']
        if u.get('hold'):
            why_not.append((u, 'on hold: ' + u['hold']))
        elif open_deps:
            why_not.append((u, 'waits for ' + ', '.join(open_deps)))
        elif u['context'] in closed or (u['kind'] != 'program' and programs.get(u['context'])) \
                or (u['kind'] == 'program' and programs.get(u['context'], 0) >= per):
            why_not.append((u, f"context {u['context']} is being worked"))
        elif u['kind'] == 'program':
            out.append(u); programs[u['context']] = programs.get(u['context'], 0) + 1
        else:
            out.append(u); closed.add(u['context'])
    return out, why_not


def line(u):
    return f"  #{u['number']:<3} {u['id']:<28} {u['kind']:<8} stage {u['stage']} {u['context'] or '':<18} {u.get('lines') or '':>5}"


def status(a):
    units = load()
    count = {}
    for u in units:
        count[u['state']] = count.get(u['state'], 0) + 1
    print('queue: ' + ', '.join(f"{count.get(s, 0)} {s}" for s in ('done', 'in-review', 'in-progress', 'ready', 'stopped', 'waiting', 'unpublished') if count.get(s))
          + f"; {len(units)} units, {sum(1 for u in units if u['kind'] == 'program' and u['state'] == 'done')} of "
          f"{sum(1 for u in units if u['kind'] == 'program')} programs translated")
    prs = {p['headRefName']: p for p in gh_list('pr', '--state', 'open', '--json', 'number,headRefName,mergeable,statusCheckRollup')}
    for s in ('stopped', 'in-review', 'in-progress', 'ready'):
        for u in (u for u in units if u['state'] == s):
            p = prs.get(u['id'])
            checks = ', '.join(f"{c['name']}: {(c.get('conclusion') or c.get('status') or '').lower()}" for c in p['statusCheckRollup']) if p else ''
            print(f"{s:<12}" + line(u) + (f"  pull request #{p['number']} ({checks}; {p['mergeable'].lower()})" if p else ''))
    for b, p in prs.items():
        if b not in {u['id'] for u in units}:
            print(f"other       pull request #{p['number']} from branch {b} (not a unit of the plan)")
    return 0


def next_(a):
    units = load()
    out, why_not = candidates(units, a.per_context)
    print(f"next: {len(out)} units can be opened now" + (f", showing {a.max}" if a.max and len(out) > a.max else '') + ':')
    for u in out[:a.max or len(out)]:
        print(line(u))
    held = [(u, w) for u, w in why_not if w.startswith('on hold')]
    if held:
        print(f"on hold ({len(held)}):")
        for u, w in held:
            print(line(u) + '  ' + w[9:])
    print(f"waiting for something else: {len(why_not) - len(held)}")
    return 0


def open_(a):
    units = load()
    by = {u['id']: u for u in units}
    ok = {u['id'] for u in candidates(units, a.per_context)[0]}
    for i in a.units:
        if i not in by:
            sys.exit(f'queue: {i} is not a unit of the plan')
        if i not in ok and not a.force:
            sys.exit(f"queue: {i} cannot be opened now (state {by[i]['state']}; see `queue.py next`); --force to open it anyway")
    for i in a.units:
        gh('issue', 'edit', str(by[i]['number']), '--remove-label', 'blocked', '--add-label', 'ready')
        print(f"open: #{by[i]['number']} {i} is ready: /implement-issue-2-java {by[i]['number']}")
    return 0


def review(a):
    units = load()
    u = next((u for u in units if u['number'] == a.issue), None)
    if not u:
        sys.exit(f'queue: no unit of the plan has issue #{a.issue}')
    missing, notes = [], []
    print(f"review: #{a.issue} {u['id']} ({u['kind']}, module {u['module']}), state {u['state']}")
    branch = subprocess.run(['git', 'ls-remote', '--heads', 'origin', u['id']], stdout=subprocess.PIPE).stdout.decode().strip()
    if not branch:
        print('  no branch on the remote: nothing to review'); return 1
    prs = json.loads(gh('pr', 'list', '--state', 'open', '--head', u['id'], '--json', 'number,body,mergeable,statusCheckRollup,closingIssuesReferences'))
    if not prs:
        print(f"  branch {u['id']} exists and no pull request is open: the agent stopped (read its comment on the issue), or did not finish")
        return 1
    p = prs[0]
    for _ in range(5):                        # GitHub answers UNKNOWN while it recomputes after a push to main
        if p['mergeable'] != 'UNKNOWN':
            break
        time.sleep(4)
        p = json.loads(gh('pr', 'list', '--state', 'open', '--head', u['id'], '--json', 'number,body,mergeable,statusCheckRollup,closingIssuesReferences'))[0]
    print(f"  pull request #{p['number']}")
    checks = {c['name']: (c.get('conclusion') or c.get('status') or '').lower() for c in p['statusCheckRollup']}
    for name, c in checks.items():
        print(f"  check {name}: {c}")
        if c not in ('success', 'skipped'):
            missing.append(f'check {name} is {c}')
    if not checks:
        missing.append('no check has run')
    if p['mergeable'] != 'MERGEABLE':
        missing.append(f"not mergeable as it is ({p['mergeable'].lower()}): bring the branch up to date with main")
    # the description must be this unit's own: it closes this issue and no other (seen: two agents of one run wrote
    # their description to the same file outside their clones, and one pull request carried the other's text)
    closes = sorted(c['number'] for c in p.get('closingIssuesReferences') or [])
    if closes != [a.issue]:
        missing.append(f"the pull request closes {closes or 'no issue'}, not #{a.issue} alone: its description is not this unit's")
    files = [f for f in gh('pr', 'diff', str(p['number']), '--name-only').split('\n') if f]
    allowed = [f"destination/{u['module']}/", 'issues/metrics/', 'destination/lock/'] + [f"destination/{m}/" for m in u.get('also') or []]
    if u['kind'] == 'program':
        allowed.append(f"destination/translated/{u['program']}")
    outside = [f for f in files if not f.startswith(tuple(allowed))]
    print(f"  {len(files)} files changed, {len(outside)} outside the unit ({', '.join(allowed)})")
    for f in outside[:20]:
        print('    OUTSIDE', f)
    if outside:
        missing.append(f'{len(outside)} files outside the unit')
    if any(f.startswith('destination/lock/') for f in files):
        notes.append('the dependency lock changed: read why, and expect a conflict with another pull request that changes it')
    if u['kind'] == 'program' and f"destination/translated/{u['program']}" not in files:
        missing.append(f"destination/translated/{u['program']} is not added: the program is not listed as translated")
    for needle, what in MUST_SAY:
        if not any(n in p['body'] for n in ((needle,) if isinstance(needle, str) else needle)):
            missing.append('the description does not say ' + what)
    if f"issues/metrics/{u['id']}.md.metrics.json" not in files:
        missing.append('no metrics file of the run')
    # the section whose heading says "not specific" (to the next heading); failing that, the first line that says it
    m = re.search(r'^#+[^\n]*not specific[^\n]*\n(.*?)(?=^#+ |\Z)', p['body'], re.S | re.M | re.I) or re.search(r'not specific[^\n]*\n+([^\n]*)', p['body'], re.I)
    said = ' '.join(m.group(1).split())[:300] if m else ''
    print(f"  not specific to the unit, as the agent says: {said or '(not found)'}")
    if said and not re.match(r'\W*(nothing|none)\b', said, re.I):
        notes.append('the agent lists code that is not specific to its unit: read it; a repetition means a shared unit is missing')
    for n in notes:
        print('  NOTE', n)
    for x in missing:
        print('  MISSING', x)
    print(f"review: {len(missing)} missing, {len(notes)} to read" + ('' if missing else '; the mechanical part is in order'))
    return 1 if missing else 0


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest='cmd', required=True)
    sub.add_parser('status')
    s = sub.add_parser('next'); s.add_argument('--max', type=int); s.add_argument('--per-context', type=int, default=1)
    s = sub.add_parser('open'); s.add_argument('units', nargs='+'); s.add_argument('--force', action='store_true')
    s.add_argument('--per-context', type=int, default=1)
    s = sub.add_parser('review'); s.add_argument('issue', type=int)
    a = ap.parse_args()
    return {'status': status, 'next': next_, 'open': open_, 'review': review}[a.cmd](a)


if __name__ == '__main__':
    sys.exit(main())
