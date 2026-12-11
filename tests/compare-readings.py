#!/usr/bin/env python3
"""Compare the blind readings of this session (tests/review/readings/*.json) with the `then` of the other model's
scenarios, item by item, on what both state. An item a reading marks undecidable is not compared. Output:
tests/review/comparison.json, one entry per sampled scenario with the differences found. Usage: compare-readings.py <tests>"""
import glob, json, os, re, sys

out = sys.argv[1]
norm = lambda v: re.sub(r'\s+$', '', str(v)) if v is not None else None
def num(v):
    try:
        return float(re.sub(r'[^0-9.+-]', '', str(v)).replace('+', '') or 'x')
    except ValueError:
        return None
def same(a, b):
    if norm(a) == norm(b):
        return True
    x, y = num(a), num(b)
    return x is not None and y is not None and abs(x - y) < 1e-9 and re.fullmatch(r'[\s0-9.,+-]+', str(a)) and re.fullmatch(r'[\s0-9.,+-]+', str(b))
def undecidable(v):
    return isinstance(v, dict) and 'undecidable' in v or isinstance(v, str) and v.startswith('undecidable')

scen = {}
for f in glob.glob(os.path.join(out, 'scenarios', '*', 'scenarios.json')):
    for s in json.load(open(f))['scenarios']:
        scen[(os.path.basename(os.path.dirname(f)), s['id'])] = s
res = []
for f in sorted(glob.glob(os.path.join(out, 'review', 'readings', '*.json'))):
    for r in json.load(open(f))['readings']:
        key = (r['program'], r['id'])
        s = scen.get(key)
        if s is None:
            res.append({'program': key[0], 'id': key[1], 'status': 'scenario not found (asked again since?)'}); continue
        a, b = r.get('then') or {}, s.get('then') or {}
        diffs, compared = [], 0
        sa, sb = a.get('screen'), b.get('screen')
        if isinstance(sa, dict) and isinstance(sb, dict) and not undecidable(sa):
            if sa.get('map') and sb.get('map') and sa['map'] != sb['map']:
                diffs.append(f"screen map: reading {sa['map']}, scenario {sb['map']}")
            fa, fb = sa.get('fields') or {}, sb.get('fields') or {}
            for k in set(fa) & set(fb):
                if undecidable(fa[k]): continue
                compared += 1
                if not same(fa[k], fb[k]):
                    diffs.append(f"screen {k}: reading {fa[k]!r}, scenario {fb[k]!r}")
            if sa.get('cursor') and sb.get('cursor'):
                compared += 1
                if sa['cursor'] != sb['cursor']:
                    diffs.append(f"cursor: reading {sa['cursor']}, scenario {sb['cursor']}")
        elif (sa is None) != (sb is None) and 'screen' in a and 'screen' in b:
            diffs.append(f"screen: reading {'none' if sa is None else sa.get('map')}, scenario {'none' if sb is None else sb.get('map')}")
        ta, tb = a.get('transfer'), b.get('transfer')
        if isinstance(ta, dict) and isinstance(tb, dict) and not undecidable(ta):
            for k in ('kind', 'program', 'transid'):
                if ta.get(k) and tb.get(k):
                    compared += 1
                    if str(ta[k]) != str(tb[k]):
                        diffs.append(f"transfer {k}: reading {ta[k]}, scenario {tb[k]}")
        ca, cb = a.get('commarea') or {}, b.get('commarea') or {}
        if isinstance(ca, dict) and isinstance(cb, dict):
            for k in set(ca) & set(cb):
                if undecidable(ca[k]) or isinstance(cb[k], (dict, list)): continue
                compared += 1
                if not same(ca[k], cb[k]):
                    diffs.append(f"commarea {k}: reading {ca[k]!r}, scenario {cb[k]!r}")
        da, db = a.get('data_changes') or [], b.get('data_changes') or []
        if isinstance(da, list) and isinstance(db, list):
            sig = lambda c: (str(c.get('store')), str(c.get('operation', '')).upper(), norm(c.get('key')))
            ia = {sig(c): c for c in da if isinstance(c, dict)}
            ib = {sig(c): c for c in db if isinstance(c, dict)}
            if len(da) != len(db):
                diffs.append(f"data changes: reading {len(da)}, scenario {len(db)}: reading {sorted(map(str, ia))}, scenario {sorted(map(str, ib))}")
            for k in set(ia) & set(ib):
                fa, fb = ia[k].get('fields') or {}, ib[k].get('fields') or {}
                for f in set(fa) & set(fb) if isinstance(fa, dict) and isinstance(fb, dict) else []:
                    if undecidable(fa[f]): continue
                    compared += 1
                    if not same(fa[f], fb[f]):
                        diffs.append(f"{k[0]} {k[2]} {f}: reading {fa[f]!r}, scenario {fb[f]!r}")
        ea, eb = a.get('exit'), b.get('exit')
        if ea is not None and eb is not None and not undecidable(ea):
            compared += 1
            ab = lambda e: 'ABEND' in json.dumps(e).upper() or 'CEE3ABD' in json.dumps(e).upper()
            if ab(ea) != ab(eb):
                diffs.append(f"exit: reading {json.dumps(ea)}, scenario {json.dumps(eb)}")
        ma, mb = a.get('messages'), b.get('messages')
        if isinstance(ma, list) and isinstance(mb, list) and all(isinstance(x, str) for x in ma + mb):
            compared += 1
            if [norm(x) for x in ma] != [norm(x) for x in mb]:
                diffs.append(f"messages: reading {ma}, scenario {mb}")
        res.append({'program': key[0], 'id': key[1], 'items_compared': compared, 'differences': diffs,
                    'status': 'agrees' if not diffs else 'differs', 'reader_notes': r.get('notes'), 'reader_lines': r.get('deciding_lines')})
json.dump(res, open(os.path.join(out, 'review', 'comparison.json'), 'w'), indent=1)
n = len(res); d = sum(1 for x in res if x['status'] == 'differs')
print(f"compare: {n} readings, {n - d} agree on every item both state, {d} differ; {sum(x.get('items_compared', 0) for x in res)} items compared")
