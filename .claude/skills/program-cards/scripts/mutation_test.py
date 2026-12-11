#!/usr/bin/env python3
"""Prove that check_cards.py fails when the cards are wrong. A check that never fails proves nothing.

Usage: mutation_test.py --cards <dir> --deps <deps.json> --inventory <inventory.json> --legacy <dir>
                        [--accepted <file>]

Precondition: check_cards.py passes on the cards as they are. The script copies the cards to a temporary
directory, applies one alteration at a time, and requires the check to fail each time with the expected
kind of failure. Exit 0 only if the unaltered cards pass and every alteration is caught.
"""
import glob
import json
import os
import shutil
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))


def run(cards, args):
    r = subprocess.run([sys.executable, os.path.join(HERE, 'check_cards.py'), '--cards', cards] + args,
                       capture_output=True, text=True)
    return r.returncode, r.stdout


def main(argv):
    args = argv[1:]
    cards = args[args.index('--cards') + 1]
    rest = [x for i, x in enumerate(args) if x != '--cards' and (i == 0 or args[i - 1] != '--cards')]
    rc, out = run(cards, rest)
    if rc != 0:
        print('mutation test: the unaltered cards do not pass the check; fix that first'); print(out); return 1
    files = sorted(glob.glob(os.path.join(cards, 'cards', '*.json')))
    with_ev = next(f for f in files if json.load(open(f))['copybooks'])

    def m_delete(d):
        os.remove(os.path.join(d, 'cards', os.path.basename(files[0])))

    def m_extra(d):
        c = json.load(open(os.path.join(d, 'cards', os.path.basename(files[0])))); c['program'] = 'ZZNOSUCH'
        json.dump(c, open(os.path.join(d, 'cards', 'ZZNOSUCH.json'), 'w'))

    def edit(d, fn):
        p = os.path.join(d, 'cards', os.path.basename(with_ev)); c = json.load(open(p)); fn(c); json.dump(c, open(p, 'w'))

    def m_line(d):
        def f(c):
            e = c['copybooks'][0]['evidence']; path = e['at'].rsplit(':', 1)[0]; e['at'] = f'{path}:1'
        edit(d, f)

    def m_beyond(d):
        def f(c):
            e = c['copybooks'][0]['evidence']; path = e['at'].rsplit(':', 1)[0]; e['at'] = f'{path}:9999999'
        edit(d, f)

    def m_file(d):
        edit(d, lambda c: c['copybooks'][0]['evidence'].__setitem__('at', 'no/such/file.cbl:1'))

    def m_content(d):
        # remove what a program writes and add a statement it does not contain: the card stays well formed
        f = next(x for x in files if json.load(open(x))['outputs']['data'])
        p = os.path.join(d, 'cards', os.path.basename(f)); c = json.load(open(p))
        c['outputs']['data'] = []
        c['outputs']['sql'].append({'verb': 'DELETE', 'table': 'NO.SUCH_TABLE', 'evidence': c['copybooks'][0]['evidence'] if c['copybooks'] else {'at': c['path'] + ':1'}})
        json.dump(c, open(p, 'w'))

    def m_graph(d):
        p = os.path.join(d, 'graph.json'); g = json.load(open(p)); g['edges'][0]['to'] = 'PGM:ZZNOSUCH'; json.dump(g, open(p, 'w'))

    cases = [('a card deleted', m_delete, 'coverage'), ('a card for a program that does not exist', m_extra, 'coverage'),
             ('evidence moved to line 1', m_line, 'evidence'), ('evidence beyond the end of the file', m_beyond, 'evidence'),
             ('evidence in a file that does not exist', m_file, 'evidence'), ('graph edge to a missing node', m_graph, 'graph'),
             ('writes removed and a false SQL statement added', m_content, 'content')]
    bad = 0
    for label, fn, kind in cases:
        tmp = tempfile.mkdtemp(prefix='cards-mutation-')
        try:
            d = os.path.join(tmp, 'c'); shutil.copytree(cards, d); fn(d)
            rc, out = run(d, rest)
            ok = rc != 0 and f"'{kind}'" in out
            print(f"  {'caught ' if ok else 'MISSED '} {label} (expected a {kind} failure; exit {rc})")
            bad += 0 if ok else 1
        finally:
            shutil.rmtree(tmp, ignore_errors=True)
    print(f'mutation test: {len(cases) - bad} of {len(cases)} alterations caught')
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
