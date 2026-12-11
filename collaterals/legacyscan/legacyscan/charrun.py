"""Characterization-test runner: compares the output of the new system with the golden fixture, field by field, with masking.
Uso  : legacyscan characterize --golden-dir <dir fixture> --actual <file output nuovo> --config ... --out ...
Fixture: manifest.json (hash), case.json {record_layout: {copybook, record, header_lines, footer_lines}, mask: [fields], ...}, expected.stdout
Comparison: first checks integrity (sha256 of the manifest), then line by line, field by field according to the copybook layout;
           fields in 'mask' do not take part in the comparison. Output: characterize-report.json. Exit code: 0 equal, 1 differences, 2 corrupted fixture."""
import json, os, sys, hashlib
from .cobolutil import field_layout

def _sha(p):
    return hashlib.sha256(open(p, 'rb').read()).hexdigest()

def compare(expected_lines, actual_lines, layout, mask, header=0, footer=0):
    diffs = []
    ex, ac = expected_lines, actual_lines
    ex_b, ac_b = ex[header:len(ex) - footer if footer else None], ac[header:len(ac) - footer if footer else None]
    if len(ex_b) != len(ac_b): diffs.append({'kind': 'record-count', 'expected': len(ex_b), 'actual': len(ac_b)})
    for i, (e, a) in enumerate(zip(ex_b, ac_b)):
        for f in layout:
            if f['name'] in mask or f['name'] == 'FILLER': continue
            ev, av = e[f['off']:f['off'] + f['len']], a[f['off']:f['off'] + f['len']]
            if ev != av: diffs.append({'kind': 'field', 'record': i + 1, 'field': f['name'], 'expected': ev, 'actual': av})
    for kind, e, a in (('header', ex[:header], ac[:header]), ('footer', ex[len(ex) - footer:] if footer else [], ac[len(ac) - footer:] if footer else [])):
        if e != a: diffs.append({'kind': kind, 'expected': e, 'actual': a})
    return diffs

def run(cfg, golden_dir, actual):
    man = json.load(open(os.path.join(golden_dir, 'manifest.json')))
    for name, h in man['outputs'].items():
        if _sha(os.path.join(golden_dir, name)) != h:
            print(f'characterize: corrupted fixture: {name} does not match the manifest'); return 2
    case = json.load(open(os.path.join(golden_dir, 'case.json')))
    deps_path = os.path.join(os.path.dirname(os.path.dirname(golden_dir)), 'deps.json')
    deps = json.load(open(deps_path)); rl = case['record_layout']
    layout, total = field_layout(deps['copybooks'][rl['copybook']]['fields'])
    exp = open(os.path.join(golden_dir, 'expected.stdout')).read().splitlines(); act = open(actual).read().splitlines()
    diffs = compare(exp, act, layout, set(case.get('mask', [])), rl.get('header_lines', 0), rl.get('footer_lines', 0))
    rep = {'golden': golden_dir, 'actual': actual, 'record_length': total, 'masked': sorted(case.get('mask', [])), 'differences': diffs, 'equal': not diffs}
    json.dump(rep, open(os.path.join(os.path.dirname(golden_dir), 'characterize-report.json'), 'w'), indent=1)
    print('characterize:', 'EQUAL' if not diffs else f'{len(diffs)} differenze'); return 0 if not diffs else 1
