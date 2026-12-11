#!/usr/bin/env python3
"""Prove that every conformance check can fail: plant each violation in a copy of the project and run the check.

Usage:
  prove_checks.py --project <destination dir> --rules <rules.yaml> --fixtures <fixtures dir>
                  --baseline "<command that runs all checks>" [--out <report.json>] [--only <rule id>]
                  [--timeout <seconds per command, default 1200>]

A check that never fails proves nothing. For every rule (`- id: <name>` in the rules file) there must be at
least one fixture, a directory `<fixtures>/<any name>/` with:

  fixture.json   {"rule": "<rule id>", "what": "<the violation planted, one line>",
                  "command": "<the check to run, from the project root>",
                  "expect_in_output": "<text the check prints when it catches this violation>",
                  "delete": ["<relative path>", ...]}            (delete is optional)
  overlay/       files copied over the copy of the project (same relative paths)

For each fixture the project is copied to a temporary directory (build outputs and dependency folders are
not copied), the overlay is applied, and the command is run there. The fixture passes only if the command
exits non-zero AND its output contains `expect_in_output`: a project that no longer builds fails every check,
so the text is what shows that the check failed for the planted reason. The baseline command is run first on
an unmodified copy and must exit 0.

A rule whose check cannot exist yet says so in the rules file: `check: "not applicable before <step> ..."`.
Such a rule needs no fixture; it is listed in the output and in the report as NOT ENFORCED YET, so it stays
visible until its step gives it a check. If it has a fixture all the same, that is a problem: one of the two
is wrong.

Exit 0 only if the baseline passes, every enforced rule has a fixture, every fixture names a known rule, and
every fixture is caught. Standard library only.
"""
import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time

SKIP = shutil.ignore_patterns('target', 'node_modules', '.git', 'dist', '.angular', 'fixtures')


def run(cmd, cwd, timeout):
    t = time.time()
    try:
        p = subprocess.run(cmd, shell=True, cwd=cwd, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=timeout)
        return p.returncode, p.stdout.decode('utf-8', 'replace'), round(time.time() - t, 1)
    except subprocess.TimeoutExpired as e:
        return None, (e.stdout or b'').decode('utf-8', 'replace') + '\n[timeout]', round(time.time() - t, 1)


def main():
    ap = argparse.ArgumentParser()
    for o in ('--project', '--rules', '--fixtures', '--baseline'):
        ap.add_argument(o, required=True)
    ap.add_argument('--out'); ap.add_argument('--only'); ap.add_argument('--timeout', type=int, default=1200)
    a = ap.parse_args()
    text = open(a.rules).read()
    rules = re.findall(r'^\s*-\s+id:\s*([A-Za-z0-9_.-]+)', text, re.M)
    blocks = re.split(r'^\s*-\s+id:\s*', text, flags=re.M)[1:]
    not_yet = {}
    for b in blocks:
        m = re.search(r'^\s*check:\s*"?(not applicable before[^"\n]*)', b, re.M)
        if m:
            not_yet[b.split()[0]] = m.group(1).strip()
    fixtures, problems = [], []
    for d in sorted(os.listdir(a.fixtures)) if os.path.isdir(a.fixtures) else []:
        f = os.path.join(a.fixtures, d, 'fixture.json')
        if not os.path.exists(f):
            continue
        try:
            x = json.load(open(f))
            missing = [k for k in ('rule', 'what', 'command', 'expect_in_output') if not x.get(k)]
        except ValueError as e:
            problems.append(f'fixture {d}: fixture.json is not valid JSON ({e})'); continue
        if missing:
            problems.append(f'fixture {d}: missing {", ".join(missing)}'); continue
        if x['rule'] not in rules:
            problems.append(f'fixture {d}: rule `{x["rule"]}` is not in the rules file'); continue
        fixtures.append((d, x))
    for r in rules:
        has = any(x['rule'] == r for _, x in fixtures)
        if r in not_yet and has:
            problems.append(f'rule `{r}` is declared not applicable yet but has a fixture: one of the two is wrong')
        elif r not in not_yet and not has:
            problems.append(f'rule `{r}` has no fixture: nothing shows that its check can fail')
    if a.only:
        fixtures = [(d, x) for d, x in fixtures if x['rule'] == a.only]
    results = []
    with tempfile.TemporaryDirectory() as tmp:
        base = os.path.join(tmp, 'baseline')
        shutil.copytree(a.project, base, ignore=SKIP, symlinks=True)
        print(f'prove: baseline on an unmodified copy: {a.baseline}', flush=True)
        rc, out, secs = run(a.baseline, base, a.timeout)
        print(f'prove: baseline exit {rc} in {secs} s', flush=True)
        if rc != 0:
            problems.append(f'the baseline command exits {rc} on the unmodified project: the checks do not pass, so no fixture means anything')
            tail_base = out[-2000:]
        else:
            tail_base = ''
            for i, (d, x) in enumerate(fixtures, 1):
                work = os.path.join(tmp, 'f')
                shutil.rmtree(work, ignore_errors=True)
                shutil.copytree(a.project, work, ignore=SKIP, symlinks=True)
                ov = os.path.join(a.fixtures, d, 'overlay')
                if os.path.isdir(ov):
                    shutil.copytree(ov, work, dirs_exist_ok=True)
                for rel in x.get('delete', []):
                    p = os.path.normpath(os.path.join(work, rel))
                    if p.startswith(work + os.sep) and os.path.exists(p):
                        shutil.rmtree(p) if os.path.isdir(p) else os.remove(p)
                rc, out, secs = run(x['command'], work, a.timeout)
                caught = rc not in (0, None) and x['expect_in_output'] in out
                why = '' if caught else ('the check passed on the violation' if rc == 0 else 'timeout' if rc is None else
                                         f'the check failed (exit {rc}) but its output does not contain the expected text: it may have failed for another reason')
                results.append({'fixture': d, 'rule': x['rule'], 'what': x['what'], 'exit': rc, 'seconds': secs, 'caught': caught, 'why_not': why,
                                'output_tail': '' if caught else out[-1500:]})
                print(f"prove: [{i}/{len(fixtures)}] {x['rule']}: {d}: {'caught' if caught else 'MISSED - ' + why} ({secs} s)", flush=True)
    missed = [r for r in results if not r['caught']]
    report = {'rules': len(rules), 'not_enforced_yet': not_yet, 'fixtures_run': len(results), 'caught': len(results) - len(missed), 'missed': len(missed),
              'problems': problems, 'baseline_output_tail': tail_base, 'results': results}
    if a.out:
        with open(a.out, 'w') as f:
            f.write(json.dumps(report, indent=1) + '\n')
    for r, why in sorted(not_yet.items()):
        print(f'  NOT ENFORCED YET rule `{r}`: {why[:120]}')
    for p in problems:
        print('  FAIL', p)
    print(f"prove: {len(rules)} rules ({len(not_yet)} not enforced yet), {len(results)} fixtures run, {len(results) - len(missed)} caught, "
          f"{len(missed)} missed, {len(problems)} other problems")
    return 1 if missed or problems else 0


if __name__ == '__main__':
    sys.exit(main())
