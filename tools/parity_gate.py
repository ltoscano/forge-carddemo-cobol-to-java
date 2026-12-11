#!/usr/bin/env python3
"""Say whether the parity tests are in the state they must be in: the command that closes an issue.

Usage:
  parity_gate.py --reports <dir with the JUnit XML reports of the two parity harnesses>
                 --cannot-set-up <tests/cannot-set-up.json> --translated <file listing the translated programs>
                 [--program <NAME> ...]

The parity tests are red until a program is translated, so "all green" cannot be the rule. The rule is, program
by program (the program is the first part of a test's name, `<PROGRAM>/<case or scenario>`):

  not translated   every one of its tests fails with `<PROGRAM> is not translated yet`. Allowed, unless the
                   program is listed in --translated.
  translated       (at least one of its tests does not fail that way) every recorded case passes, and every
                   scenario passes except those that <cannot-set-up.json> lists with a reason, which no
                   translation can make pass. The program must be listed in --translated: that file is the
                   record of what is done, and once a program is in it, it has to stay green.

Without --program the whole project is judged (what the continuous integration runs on every change): exit 0
only if no program is in a state the rule forbids. With --program, exit 0 only if, in addition, each named
program is translated and passes: the acceptance command of the issue of that program.

--translated is a folder holding one file per translated program, named as the program (so that two pull requests
never edit the same file), or a file with one program name per line (# starts a comment). Standard library only.
"""
import argparse
import collections
import glob
import json
import os
import re
import sys
import xml.etree.ElementTree as ET


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--reports', required=True); ap.add_argument('--cannot-set-up', required=True)
    ap.add_argument('--translated', required=True); ap.add_argument('--program', action='append', default=[])
    a = ap.parse_args()
    files = sorted(glob.glob(os.path.join(a.reports, 'TEST-*Parity.xml')))
    if not files:
        print(f'gate: no report of the parity tests under {a.reports}: run them first'); return 2
    excused = {(x['program'], x['id']) for x in json.load(open(a.cannot_set_up)) if x.get('reasons')}
    if os.path.isdir(a.translated):     # one empty file per program: two pull requests never edit the same file
        listed = sorted(f for f in os.listdir(a.translated) if '.' not in f)
    else:
        listed = [l.strip() for l in open(a.translated).read().split('\n') if l.strip() and not l.startswith('#')] if os.path.exists(a.translated) else []
    progs = collections.defaultdict(lambda: {'tests': 0, 'not_translated': 0, 'passed': 0, 'excused': 0, 'bad': []})
    for path in files:
        for tc in ET.parse(path).getroot().iter('testcase'):
            m = re.search(r'\) ([A-Z0-9#@$]+)/(\S+) \((recording|not verified by execution)\)\s*$', tc.get('name') or '')
            if not m:
                progs['?']['bad'].append(f"a test whose name is not `<PROGRAM>/<name> (kind)`: {tc.get('name')}"); continue
            p, name, kind = m.groups()
            f = tc.find('failure') if tc.find('failure') is not None else tc.find('error')
            msg = '' if f is None else (f.get('message') or (f.text or '')).strip().split('\n')[0]
            x = progs[p]; x['tests'] += 1
            if tc.find('skipped') is not None:
                x['bad'].append(f'{name}: skipped (a parity test is never skipped)')
            elif f is None:
                x['passed'] += 1
            elif msg == f'{p} is not translated yet':
                x['not_translated'] += 1
            elif kind != 'recording' and (p, name) in excused:
                x['excused'] += 1
            else:
                x['bad'].append(f'{name} ({kind}): {msg[:160]}')
    problems, rows = [], []
    for p in sorted(progs):
        x = progs[p]
        translated = x['not_translated'] < x['tests']
        state = 'translated' if translated else 'not translated'
        if p == '?':
            problems += x['bad']; continue
        if translated and x['not_translated']:
            problems.append(f"{p}: {x['not_translated']} of its tests say it is not translated and {x['tests'] - x['not_translated']} do not")
        if translated:
            problems += [f'{p}: {b}' for b in x['bad']]
            if p not in listed:
                problems.append(f'{p}: translated but not listed in {a.translated}')
        elif p in listed:
            problems.append(f'{p}: listed in {a.translated} but its tests say it is not translated')
        rows.append((p, state, x['tests'], x['passed'], x['excused'], len(x['bad'])))
    for p in listed:
        if p not in progs:
            problems.append(f'{p}: listed in {a.translated} but has no parity test')
    for p in a.program:
        if p not in progs:
            problems.append(f'{p}: has no parity test')
        elif progs[p]['not_translated'] == progs[p]['tests']:
            problems.append(f'{p}: not translated yet')
    done = [r for r in rows if r[1] == 'translated']
    for r in done:
        print(f"gate: {r[0]}: {r[2]} tests, {r[3]} passed, {r[4]} cannot be set up, {r[5]} failed")
    for x in problems:
        print('  FAIL', x)
    print(f"gate: {len(rows)} programs, {len(done)} translated ({sum(r[3] for r in done)} tests passed), {len(rows) - len(done)} not translated; "
          f"{len(problems)} problems" + (f"; asked for: {', '.join(a.program)}" if a.program else ''))
    return 1 if problems else 0


if __name__ == '__main__':
    sys.exit(main())
