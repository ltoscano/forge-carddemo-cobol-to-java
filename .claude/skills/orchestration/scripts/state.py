#!/usr/bin/env python3
"""Where the migration stands, read from the repository alone: is the starting material there, which steps of the
method are done, and which one comes next, with the command the person types in a new session.

Usage: state.py [--root .] [--json] [--no-tools] [--no-queue]

A step is done when its deliverable and the metrics file of the deliverable are on disk (step 0 also needs the
approval of the person, row S0 of decision-log.md, status Approved). The first step that is not done is the next
one. This script only looks at files: the check of the last step done, the same command the next skill runs first,
is printed for the orchestration session to run. Step 8 is read from the queue on GitHub (tools/queue.py status);
--no-queue skips it. --no-tools skips the commands of the host (docker, gh, codex). Standard library only."""
import argparse, json, os, re, shutil, stat, subprocess, sys

SKILLS = ('pre-analysis-2-java', 'program-cards', 'bounded-contexts', 'foundation-2-java', 'data-2-java', 'legacy-references',
          'parity-tests-2-java', 'issues-2-java', 'implement-issue-2-java', 'adversarial-review', 'next-wave', 'review-unit')
TOOLS = ('tools/ci.sh', 'tools/queue.py', 'tools/run_metrics.py', 'tools/protected_paths.py', 'tools/parity_gate.py',
         'tools/totals.py', 'tools/workflows/migration-loop.js', 'tools/workflows/adversarial-review.js', '.github/workflows/checks.yml')
CARDS = ('python3 .claude/skills/program-cards/scripts/check_cards.py --cards program-cards --deps program-cards/evidence/facts/deps.json '
         '--inventory program-cards/evidence/inventory.json --legacy legacy --accepted program-cards/accepted-differences.json')
PARTITION = ('python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards --out bounded-contexts '
             '--decisions bounded-contexts/decisions.json --verify')
STORES = ('python3 .claude/skills/data-2-java/scripts/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json '
          '--cards program-cards --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json --verify')
# step, skill, deliverable, how the step is started, the check of the step once done (what the next skill runs first)
STEPS = (
    (0, 'pre-analysis-2-java', 'suggested-destination-stack.md', 'person', None),
    (1, 'program-cards', 'program-cards/REPORT.md', 'person', CARDS),
    (2, 'bounded-contexts', 'bounded-contexts/REPORT.md', 'person', PARTITION),
    (3, 'foundation-2-java', 'foundation/REPORT.md', 'person', PARTITION),
    (4, 'data-2-java', 'data/REPORT.md', 'person', STORES),
    (5, 'legacy-references', 'references/REPORT.md', 'person',
     'python3 .claude/skills/legacy-references/scripts/reference.py coverage --legacy legacy --out references'),
    (6, 'parity-tests-2-java', 'tests/REPORT.md', 'person', 'tools/ci.sh'),
    (7, 'issues-2-java', 'issues/REPORT.md', 'person', 'python3 .claude/skills/issues-2-java/scripts/issues.py manifest --out issues --decisions issues/decisions.json --verify'),
    (8, 'implement-issue-2-java', None, 'queue', 'python3 tools/queue.py status'),
    (9, 'adversarial-review', 'adversarial-review/REPORT.md', 'orchestration', None),
)


def material(root, host_tools):
    """What must be there before step 0. Each entry: (what, ok, detail)."""
    out = []
    leg = os.path.join(root, 'legacy')
    files = [os.path.join(d, f) for d, _, fs in os.walk(leg) for f in fs] if os.path.isdir(leg) else []
    writable = [f for f in files if os.stat(f).st_mode & (stat.S_IWUSR | stat.S_IWGRP | stat.S_IWOTH)]
    out.append(('legacy/ with the application to migrate', bool(files), f'{len(files)} files'))
    out.append(('legacy/ read-only', bool(files) and not writable, f'{len(writable)} files writable' if writable else 'no file writable'))
    missing = [s for s in SKILLS if not os.path.isfile(os.path.join(root, '.claude/skills', s, 'SKILL.md'))]
    out.append(('the twelve skills in .claude/skills/', not missing, 'missing: ' + ', '.join(missing) if missing else 'all present'))
    missing = [t for t in TOOLS if not os.path.isfile(os.path.join(root, t))]
    out.append(('scripts, workflows and checks', not missing, 'missing: ' + ', '.join(missing) if missing else 'all present'))
    out.append(('CLAUDE.md (rules read by every session)', os.path.isfile(os.path.join(root, 'CLAUDE.md')), ''))
    r = subprocess.run(['git', '-C', root, 'remote', 'get-url', 'origin'], stdin=subprocess.DEVNULL, capture_output=True, text=True)
    out.append(('a git repository with a remote', r.returncode == 0, r.stdout.strip() or 'no remote "origin"'))
    if host_tools:
        for name, cmd in (('docker running', ['docker', 'info', '--format', '{{.ServerVersion}}']), ('python3', ['python3', '--version']),
                          ('gh signed in', ['gh', 'auth', 'status']), ('codex signed in', ['codex', 'login', 'status'])):
            if not shutil.which(cmd[0]):
                out.append((name, False, f'{cmd[0]} not found'))
                continue
            try:
                r = subprocess.run(cmd, stdin=subprocess.DEVNULL, capture_output=True, text=True, timeout=60)
                out.append((name, r.returncode == 0, (r.stdout or r.stderr).strip().splitlines()[0] if (r.stdout or r.stderr).strip() else ''))
            except subprocess.TimeoutExpired:
                out.append((name, False, 'no answer in 60 s'))
        # step 7 publishes the issues on the remote: it must exist on GitHub, not only be configured
        url = subprocess.run(['git', '-C', root, 'remote', 'get-url', 'origin'], stdin=subprocess.DEVNULL, capture_output=True, text=True).stdout.strip()
        if url and shutil.which('gh'):
            r = subprocess.run(['gh', 'repo', 'view', url, '--json', 'nameWithOwner', '-q', '.nameWithOwner'], stdin=subprocess.DEVNULL,
                               capture_output=True, text=True)
            detail = r.stdout.strip() if r.returncode == 0 else (r.stderr.strip().splitlines() or [''])[-1][:120]
            out.append(('the remote exists on GitHub', r.returncode == 0, detail))
    return out


def approved(root):
    log = os.path.join(root, 'decision-log.md')
    if not os.path.isfile(log):
        return False
    # the status is the last column; the word may stand elsewhere in the row without being the status
    return any(re.match(r'\|\s*S0\s*\|', l) and l.rstrip().rstrip('|').rsplit('|', 1)[-1].strip(' *').lower() == 'approved'
               for l in open(log, encoding='utf-8'))


def queue(root):
    """(done, units, line) from tools/queue.py status, or None if it cannot be read."""
    r = subprocess.run([sys.executable, 'tools/queue.py', 'status'], cwd=root, stdin=subprocess.DEVNULL, capture_output=True, text=True)
    # the line names only the states that hold a unit: "queue: 10 done, 2 ready, 88 waiting; 100 units"
    m = re.search(r'^queue: ((?:\d+ [a-z-]+(?:, )?)+); (\d+) units', r.stdout, re.M) if r.returncode == 0 else None
    done = re.search(r'\b(\d+) done\b', m.group(1)) if m else None
    return (int(done.group(1)) if done else 0, int(m.group(2)), m.group(0)) if m else None


def where(root, read_queue):
    steps, nxt = [], None
    for n, skill, deliverable, how, check in STEPS:
        if n == 8:
            if not read_queue:
                done, note = None, 'queue not read (--no-queue)'
            else:
                q = queue(root)
                done, note = (q[0] == q[1], q[2]) if q else (None, 'the queue could not be read (tools/queue.py status gave no count)')
        else:
            path = os.path.join(root, deliverable)
            done = os.path.isfile(path) and os.path.isfile(path + '.metrics.json')
            note = deliverable + ('' if done else ' (or its metrics file) missing')
            if n == 0 and done and not approved(root):
                done, note = False, 'document written, not approved yet (row S0 of decision-log.md)'
        steps.append({'step': n, 'skill': skill, 'done': done, 'note': note, 'check': check})
        if nxt is None and done is not True:
            nxt = steps[-1]
    return steps, nxt


def advice(root, nxt):
    if nxt is None:
        return 'Every step is done. Last: the totals (tools/totals.py) and the proof from a clean clone (docker compose up).'
    n, skill = nxt['step'], nxt['skill']
    if n == 0 and 'not approved' in nxt['note']:
        return 'Step 0 is written: the person reads suggested-destination-stack.md and approves it or asks for changes.'
    if n <= 7:
        return f'Next: step {n}. The person opens a new Claude Code session in this folder and types /{skill}'
    if n == 8:
        if nxt['done'] is None:
            return ('Step 8: the queue could not be read, so where step 8 stands is not known. Run tools/queue.py status and '
                    'fix what it reports (gh signed in, the issues on this repository) before deciding anything.')
        waves = [f for f in os.listdir(os.path.join(root, 'issues/waves'))] if os.path.isdir(os.path.join(root, 'issues/waves')) else []
        waves = [f for f in waves if re.fullmatch(r'\d+\.md', f)]
        if not waves:
            return ('Step 8, pilot: for each issue labelled ready, the person opens a new session and types '
                    '/implement-issue-2-java <number>; when it ends, /review-unit <number> in a new session.')
        if len(waves) < 2:
            return (f'Step 8, by hand ({len(waves)} wave(s) so far): /review-unit for what is in review or stopped, then '
                    '/next-wave, then one /implement-issue-2-java per opened issue, each in a new session.')
        return f'Step 8, the loop ({len(waves)} waves so far): the orchestration session launches tools/workflows/migration-loop.js.'
    return 'Step 9: the orchestration session runs /adversarial-review itself.'


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--root', default='.'); ap.add_argument('--json', action='store_true')
    ap.add_argument('--no-tools', action='store_true'); ap.add_argument('--no-queue', action='store_true')
    a = ap.parse_args()
    root = os.path.abspath(a.root)
    mat = material(root, not a.no_tools)
    steps, nxt = where(root, not a.no_queue)
    last = next((s for s in reversed(steps) if s['done'] is True and s['check']), None)
    res = {'material_ok': all(ok for _, ok, _ in mat), 'material': [{'what': w, 'ok': ok, 'detail': d} for w, ok, d in mat],
           'steps': steps, 'next': nxt and {'step': nxt['step'], 'skill': nxt['skill']},
           'check_of_last_step_done': last and last['check'], 'advice': advice(root, nxt)}
    if not res['material_ok']:
        res['advice'] = 'The starting material is not complete: fix what is marked MISSING before step 0.'
    if a.json:
        print(json.dumps(res, indent=2))
        return
    print('Starting material')
    for w, ok, d in mat:
        print(f"  {'ok     ' if ok else 'MISSING'}  {w}" + (f'  ({d})' if d else ''))
    print('Steps of the method')
    for s in steps:
        mark = 'done' if s['done'] is True else ('?' if s['done'] is None else 'to do')
        print(f"  {s['step']}  {mark:6} {s['skill']:24} {s['note']}")
    if res['check_of_last_step_done']:
        print('Check of the last step done (run it before going on):\n  ' + res['check_of_last_step_done'])
    print(res['advice'])


if __name__ == '__main__':
    main()
