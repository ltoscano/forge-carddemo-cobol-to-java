#!/usr/bin/env python3
"""Decisions PUR5 and AAR7, applied by script (no expected value is chosen by judgement):
  CBPAUP0C: every signed eight-digit counter in `then` becomes the reference runtime's form of PIC S9(8) COMP
            (SMT4: sign, ten digits), the value unchanged; the forced GN PAUTSUM0 occurrence 3 of
            `debug-processing-across-two-summaries`, never reached since AUR4, is dropped.
  COPAUA0C: `then.messages[0].MQMD-CORRELID` of two scenarios is cut to the 24 characters the field holds.
`apply.py` rewrites the two files; `apply.py --check <git ref>` compares them with that ref and fails on any other change."""
import json, re, subprocess, sys

CB, CO = 'tests/scenarios/CBPAUP0C/scenarios.json', 'tests/scenarios/COPAUA0C/scenarios.json'
COUNTER = re.compile(r'(?<![0-9+-])([+-])(\d{8})(?!\d)')
CORREL = ('approve-account-boundary-and-insert-new-summary', 'summary-insufficient-adds-previous-detail-amount')


def widen(x, n):
    if isinstance(x, str):
        y, k = COUNTER.subn(r'\g<1>00\2', x); n[0] += k; return y
    if isinstance(x, list):
        return [widen(v, n) for v in x]
    if isinstance(x, dict):
        return {k: widen(v, n) for k, v in x.items()}
    return x


def corrected(cb, co):
    n = [0]; dropped = cut = 0
    for s in cb['scenarios']:
        s['then'] = widen(s['then'], n)
        if s['id'] == 'debug-processing-across-two-summaries':
            r = s['given']['responses']
            keep = [x for x in r if not (x.get('command') == 'GN' and x.get('resource') == 'PAUTSUM0' and x.get('occurrence') == 3)]
            dropped += len(r) - len(keep); s['given']['responses'] = keep
    for s in co['scenarios']:
        if s['id'] in CORREL:
            m = s['then']['messages'][0]
            if len(m['MQMD-CORRELID']) > 24:
                m['MQMD-CORRELID'] = m['MQMD-CORRELID'][:24]; cut += 1
    return n[0], dropped, cut


def dump(d):
    return json.dumps(d, indent=1, ensure_ascii=False) + '\n'


if '--check' in sys.argv:
    ref = sys.argv[sys.argv.index('--check') + 1]
    old = [json.loads(subprocess.check_output(['git', 'show', f'{ref}:{p}'])) for p in (CB, CO)]
    counts = corrected(*old)
    bad = [p for p, o in zip((CB, CO), old) if dump(o) != open(p).read()]
    print(f'check against {ref}: {counts[0]} counters widened, {counts[1]} response dropped, {counts[2]} correlation ids cut; '
          + (f'OTHER CHANGES in {bad}' if bad else 'nothing else changed'))
    sys.exit(1 if bad or counts != (54, 1, 2) else 0)
cb, co = json.load(open(CB)), json.load(open(CO))
print('applied: %d counters, %d response, %d correlation ids' % corrected(cb, co))
open(CB, 'w').write(dump(cb)); open(CO, 'w').write(dump(co))
