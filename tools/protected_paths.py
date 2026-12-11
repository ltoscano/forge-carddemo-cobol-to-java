#!/usr/bin/env python3
"""A change that translates a program may not touch what judges it. Fails if the files changed since a base
commit include the legacy, the recordings, the scenarios, the harnesses, the checks or the method's tools.

Usage:  protected_paths.py --base <commit or branch>

Protected: legacy/, references/, tests/, data/, program-cards/, bounded-contexts/, pre-analysis/, foundation/,
destination/parity-tests/, destination/conformance/, destination/tools/, tools/, .claude/, .github/, issues/
(except issues/metrics/, where an agent leaves the record of its own work), and the documents of the method at
the root. A change to any of them is a change of the method: it goes in its own
pull request, labelled `method`, which the continuous integration lets through this check and a person or the
orchestration session reviews. Standard library only."""
import argparse
import subprocess
import sys

PROTECTED = ('legacy/', 'references/', 'tests/', 'data/', 'program-cards/', 'bounded-contexts/', 'pre-analysis/', 'foundation/',
             'destination/parity-tests/', 'destination/conformance/', 'destination/tools/', 'tools/', '.claude/', '.github/',
             'CLAUDE.md', 'decision-log.md', 'suggested-destination-stack.md')


def main():
    ap = argparse.ArgumentParser(); ap.add_argument('--base', required=True)
    a = ap.parse_args()
    out = subprocess.run(['git', 'diff', '--name-only', f'{a.base}...HEAD'], stdout=subprocess.PIPE, check=True).stdout.decode().split('\n')
    bad = sorted(f for f in out if f and (f.startswith(PROTECTED) or f.startswith('issues/') and not f.startswith('issues/metrics/')))
    for f in bad[:30]:
        print('  PROTECTED', f)
    print(f"protected: {len([f for f in out if f])} files changed, {len(bad)} of them protected"
          + (' (a translation may not change what judges it; a change of the method goes in a pull request labelled `method`)' if bad else ''))
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main())
