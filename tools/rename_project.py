#!/usr/bin/env python3
"""Replace the names of the CardDemo project in the files copied to a new migration project.

Run it once, in the main folder of the NEW project, before the first agent session:

    python3 tools/rename_project.py NAME

NAME is a short name for the new system: lower-case letters and digits, starting with a letter. It becomes part of
Java package names. The script changes only names that would enter the new project:

    org/carddemo, org.carddemo, META-INF/carddemo   ->  the same with NAME
    diary-experiment-03                             ->  diary

It looks only at CLAUDE.md, .claude/ and tools/. It leaves every other mention of CardDemo: licences, worked examples
and historical notes are true only with their original name. It refuses to run in a CardDemo repository.
"""
import os
import re
import sys

ROOTS = ('CLAUDE.md', '.claude', 'tools')
RULES = ((re.compile(rb'\b(org[/.]|META-INF/)carddemo\b'), lambda n: rb'\g<1>' + n),
         (re.compile(rb'\bdiary-experiment-03\b'), lambda n: b'diary'))
JAVA_WORDS = set('abstract assert boolean break byte case catch char class const continue default do double else enum '
                 'extends false final finally float for goto if implements import instanceof int interface long native '
                 'new null package private protected public return short static strictfp super switch synchronized this '
                 'throw throws transient true try void volatile while'.split())


def files():
    for root in ROOTS:
        if os.path.isfile(root):
            yield root
        for base, dirs, names in os.walk(root):
            dirs[:] = sorted(d for d in dirs if d != '__pycache__')
            for n in sorted(names):
                yield os.path.join(base, n)


def main(argv):
    if len(argv) != 2 or argv[1] in ('-h', '--help'):
        print(__doc__); return 2
    name = argv[1]
    if not re.fullmatch(r'[a-z][a-z0-9]*', name) or name in JAVA_WORDS:
        print(f'rename_project: not a valid name: {name} (lower-case letters and digits, not a Java word)', file=sys.stderr)
        return 2
    if not os.path.isfile('CLAUDE.md') or not os.path.isdir('.claude'):
        print('rename_project: run it in the main folder of the new project', file=sys.stderr); return 2
    if os.path.exists('diary-experiment-03.md') or os.path.isdir('destination/shared-core/src/main/java/org/carddemo'):
        print('rename_project: this is the CardDemo project, not a new one: nothing changed', file=sys.stderr); return 1
    me = os.path.abspath(__file__); changed = 0
    for path in files():
        if os.path.abspath(path) == me or os.path.islink(path):
            continue
        with open(path, 'rb') as f:
            old = f.read()
        new = old; count = 0
        for rx, to in RULES:
            new, n = rx.subn(to(name.encode()), new); count += n
        if count:
            with open(path, 'wb') as f:
                f.write(new)
            changed += 1; print(f'{path}: {count}')
    print(f'rename_project: {changed} files changed')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
