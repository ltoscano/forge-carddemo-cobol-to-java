#!/usr/bin/env python3
"""Classify the failures of a JUnit XML report of the parity tests: how many tests fail with
'<PROGRAM> is not translated yet' and how many for any other reason. Usage: classify-failures.py <report.xml>..."""
import collections, re, sys, xml.etree.ElementTree as ET
tot, kinds, other = 0, collections.Counter(), []
for path in sys.argv[1:]:
    for tc in ET.parse(path).getroot().iter('testcase'):
        tot += 1
        f = tc.find('failure')
        if f is None:
            f = tc.find('error')
        if tc.find('skipped') is not None:
            kinds['skipped'] += 1; other.append(tc.get('name')); continue
        msg = '' if f is None else (f.get('message') or '').strip().split('\n')[0]
        if f is None:
            kinds['passed'] += 1; other.append(tc.get('name'))
        elif re.fullmatch(r'[A-Z0-9]+ is not translated yet', msg):
            kinds['red: not translated yet'] += 1
        else:
            kinds['red: other reason'] += 1; other.append(f"{tc.get('name')}: {msg[:200]}")
print(f"tests {tot}; " + '; '.join(f'{k} {v}' for k, v in sorted(kinds.items())))
for o in other[:20]:
    print('  NOT AS PLANNED', o)
sys.exit(0 if kinds['red: not translated yet'] == tot else 1)
