#!/usr/bin/env python3
"""The data stores of the legacy, one entry each: record layout, keys, sample data. And a check of the data.

Usage:
  stores.py build --legacy <dir> --contexts <contexts.json> --cards <program-cards dir> --layouts <layouts.json>
                  --out <stores.json> [--decisions <decisions.json>] [--verify]
  stores.py check --legacy <dir> --stores <stores.json> --layouts <layouts.json> [--out <data-check.json>]

build: one entry per data entity of the bounded contexts (files; tables and hierarchical databases are listed
with kind only). For each file:
  record_length, key, alternate keys   from the definitions in the job control (DEFINE CLUSTER / ALTERNATEINDEX)
  sample                               the file under --legacy that a load step copies into it (REPRO), by name
  layout                               the copybook record of that length that the programs read or write on the
                                       file; set only when exactly one is named, otherwise candidates are listed.
                                       A decision may give "text" for records that hold characters only (a
                                       report, a parameter card): no field layout is needed to carry them
  open                                 what could not be derived: a person or a model decides
Nothing is guessed. What is decided goes in the decisions file, each entry with a reason, and prevails:
  {"stores": {"<entity>": {"layout": "<key in layouts.json>", "sample": "<path under legacy>",
                           "record_length": n, "key": {"offset": n, "length": n},
                           "discriminator": {"field": "<name>", "values": {"<value>": "<redefinition>"}},
                           "table": "<name>", "columns": {"<FIELD>": "bytea" | "skip"},      (read by schema.py)
                           "irregular_data_accepted": "<why numeric fields that are not numbers are a fact
                                                        of this file, and how the destination carries them>",
                           "reason": "..."}}}
With --verify nothing is written: the result must equal the file on disk (exit 1 otherwise).

check: decodes every sample with its layout. Fails (exit 1) when a file is not a whole number of records, a
numeric field holds bytes that are not a number, or a key is repeated or out of order (EBCDIC byte order).
Reports, without failing, the character fields that hold bytes below X'40' (they cannot become text as they
are), and the invalid numbers of a store whose decision accepts them (irregular_data_accepted). The code page is never assumed here: only digits, signs and byte order are looked at.
Standard library only.
"""
import argparse
import glob
import json
import os
import re
import sys


def jcl_text(path):
    out = []
    for l in open(path, encoding='latin-1').read().split('\n'):
        l = l.rstrip('\r')[:72]
        if not l.startswith('//*'):
            out.append(l)
    return out


def definitions(legacy):
    """From every JCL member: clusters, alternate indexes, and which dataset is copied into which."""
    clusters, aix, loads = {}, [], {}
    files = [p for p in glob.glob(os.path.join(legacy, '**', '*'), recursive=True) if p.lower().endswith(('.jcl', '.prc', '.proc'))]
    for path in sorted(files):
        lines = jcl_text(path)
        text = ' '.join(l.rstrip(' -') if not l.startswith('//') else l for l in lines)
        for m in re.finditer(r'DEFINE\s+(CLUSTER|ALTERNATEINDEX|AIX)\s*\(\s*NAME\(\s*([A-Z0-9.$#@]+)\s*\)(.*?)(?=DEFINE\s|/\*|$)', text, re.S):
            body = m.group(3)
            k = re.search(r'KEYS\(\s*(\d+)[ ,]+(\d+)\s*\)', body)
            r = re.search(r'RECORDSIZE\(\s*(\d+)[ ,]+(\d+)\s*\)', body)
            d = {'name': m.group(2), 'key': {'offset': int(k.group(2)), 'length': int(k.group(1))} if k else None,
                 'record_length': int(r.group(2)) if r else None, 'variable': bool(r and r.group(1) != r.group(2)),
                 'organization': 'INDEXED' if k else ('NONINDEXED' if 'NONINDEXED' in body else 'NUMBERED' if 'NUMBERED' in body else None),
                 'at': os.path.relpath(path, legacy)}
            if m.group(1) == 'CLUSTER':
                clusters.setdefault(d['name'], d)
            else:
                rel = re.search(r'RELATE\(\s*([A-Z0-9.$#@]+)\s*\)', body)
                aix.append(dict(d, base=rel.group(1) if rel else None, unique='NONUNIQUEKEY' not in body))
        dd, cur = {}, None
        for i, l in enumerate(lines):
            if re.match(r'//\S*\s+EXEC\s', l):
                dd = {}
            m = re.match(r'//(\S+)\s+DD\s+(.*)', l)
            if m:
                cur = m.group(1)
                dd[cur] = '*' if m.group(2).strip().startswith('*') else None
            m = re.search(r'DSN(?:AME)?=([A-Z0-9.$#@]+(?:\([^)]*\))?)', l)
            if m and cur and l.startswith('//') and not dd.get(cur):
                dd[cur] = m.group(1)
            m = re.search(r'REPRO\s+I(?:N)?FILE\((\S+?)\)\s+O(?:UT)?FILE\((\S+?)\)', l)
            if m and dd.get(m.group(2)) and dd.get(m.group(1)):
                loads.setdefault(dd[m.group(2)], []).append({'from': dd[m.group(1)], 'at': f'{os.path.relpath(path, legacy)}:{i + 1}'})
    return clusters, aix, loads


def build(a):
    ctx = json.load(open(a.contexts))
    lay = json.load(open(a.layouts))['records']
    dec = (json.load(open(a.decisions)) if a.decisions and os.path.exists(a.decisions) else {}).get('stores', {})
    cards = {}
    for f in sorted(glob.glob(os.path.join(a.cards, 'cards', '*.json'))):
        c = json.load(open(f)); cards[c['program']] = c
    clusters, aix, loads = definitions(a.legacy)
    by_name = {}
    for root, _, files in os.walk(a.legacy):
        for f in files:
            by_name.setdefault(f.upper(), os.path.relpath(os.path.join(root, f), a.legacy))
    unknown = sorted(set(dec) - {e['entity'] for c in ctx['contexts'] for e in c['entities']})
    if unknown:
        sys.exit(f'stores: decisions name entities that are not in the contexts: {", ".join(unknown)}')
    stores = []
    for c in ctx['contexts']:
        for e in c['entities']:
            ent = e['entity']
            s = {'entity': ent, 'context': c['id'], 'names': e['names'], 'writers': e['writers'], 'readers': e['readers']}
            if ent.startswith('table ') or ent.startswith('hierarchical'):
                s['kind'] = 'table' if ent.startswith('table ') else 'hierarchical'
                stores.append(s); continue
            s['kind'] = 'file'
            progs = sorted(set(e['writers']) | set(e['readers']))
            uses, org = [], set()
            for p in progs:
                for d in cards[p]['inputs']['data'] + cards[p]['outputs']['data']:
                    if d['store'] in e['names']:
                        org.add(d.get('organization') or ('INDEXED' if d['access'] == 'cics' else None))
                        uses.append((p, d.get('file'), tuple(d.get('records', []))))
            cl = clusters.get(ent)
            s['organization'] = (cl or {}).get('organization') or (sorted(o for o in org if o) or [None])[0]
            s['record_length'] = (cl or {}).get('record_length')
            s['variable_length'] = (cl or {}).get('variable', False)
            s['key'] = (cl or {}).get('key')
            s['defined_at'] = (cl or {}).get('at')
            s['alternate_keys'] = list({x['name']: {'name': x['name'], 'key': x['key'], 'unique': x['unique'], 'at': x['at']}
                                        for x in reversed(aix) if x['base'] == ent}.values())[::-1]
            s['loaded_from'] = loads.get(ent, [])
            s['sample'] = next((by_name[x['from'].upper()] for x in s['loaded_from'] if x['from'].upper() in by_name), by_name.get(ent.upper()))
            # layouts: the records of the FDs the programs bind to this file, and the copybook records they name
            fd_recs = sorted(k for k, r in lay.items() for p, fd, _ in uses if f'{p}:{fd}' in r.get('used_as_fd_record_in', []))
            if s['record_length'] is None and fd_recs:
                s['record_length'] = max(lay[k]['length'] for k in fd_recs)
            named = {n for _, _, rs in uses for n in rs}
            copied = {cb['name'] for p in progs for cb in cards[p]['copybooks']}
            cand = sorted(k for k, r in lay.items() if r['origin'] == 'copybook' and k.split(':')[0] in copied
                          and r['length'] == s['record_length'] and (r['record'] in named or not named))
            exact = [k for k in cand if lay[k]['record'] in named]
            s['layout'] = exact[0] if len(exact) == 1 else None     # never by length alone
            s['layout_candidates'] = cand
            s['fd_records'] = fd_recs
            d = dec.get(ent, {})
            for k in ('layout', 'sample', 'record_length', 'key', 'discriminator', 'table', 'columns', 'irregular_data_accepted'):
                if k in d:
                    s[k] = d[k]
            if d:
                s['decided'] = d.get('reason', '')
            if s['layout'] and s['layout'] != 'text' and s['layout'] not in lay:
                sys.exit(f"stores: {ent}: layout {s['layout']} is not in the layouts")
            s['open'] = [w for w, bad in (('layout', not s['layout']), ('record_length', not s['record_length']),
                                         ('key', s['organization'] == 'INDEXED' and not s['key']),
                                         ('discriminator', s['layout'] in lay and any(x['differs'] for x in lay[s['layout']]['redefines']) and 'discriminator' not in s),
                                         ('variable length', s['layout'] in lay and 'depending_on' in lay[s['layout']]['flags'])) if bad]
            stores.append(s)
    txt = json.dumps({'stores': stores, 'decisions_applied': dec}, indent=1) + '\n'
    if a.verify:
        ok = os.path.exists(a.out) and open(a.out).read() == txt
        print('verify: stores.json ' + ('matches the inputs and the decisions' if ok else 'DIFFERS from what the inputs and the decisions give (edited by hand, or stale)'))
        return 0 if ok else 1
    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)
    open(a.out, 'w').write(txt)
    files = [s for s in stores if s['kind'] == 'file']
    print(f"stores: {len(stores)} entities, {len(files)} files: {sum(1 for s in files if s['layout'])} with a layout, "
          f"{sum(1 for s in files if s['sample'])} with sample data, {sum(1 for s in files if s['open'])} with something open -> {a.out}")
    for s in files:
        if s['open']:
            print(f"  OPEN {s['entity']}: {', '.join(s['open'])}" + (f" (candidates: {', '.join(s['layout_candidates'])})" if 'layout' in s['open'] and s['layout_candidates'] else ''))
    return 0


def zoned_ok(b, f):
    body = b
    if f.get('sign', '').startswith('separate'):
        sg = b[0] if f['sign'].endswith('leading') else b[-1]
        body = b[1:] if f['sign'].endswith('leading') else b[:-1]
        return sg in (0x4E, 0x60) and all(0xF0 <= x <= 0xF9 for x in body)
    if not body:
        return True
    i = 0 if f.get('sign') == 'leading' else len(b) - 1
    for n, x in enumerate(b):
        if n == i and f.get('signed'):
            if (x >> 4) not in (0xC, 0xD, 0xF) or (x & 0xF) > 9:
                return False
        elif not 0xF0 <= x <= 0xF9:
            return False
    return True


def packed_ok(b):
    nib = [n for x in b for n in (x >> 4, x & 0xF)]
    return all(n <= 9 for n in nib[:-1]) and nib[-1] in (0xC, 0xD, 0xF)


def elements_for(layout, store, rec):
    els = list(layout['elements'])
    d = store.get('discriminator')
    if d:
        f = next(x for x in layout['elements'] if x['name'] == d['field'])
        val = rec[f['offset']:f['offset'] + f['length']].decode('cp037')
        red = next((x for x in layout['redefines'] if x['name'] == d['values'].get(val)), None)
        if red:
            lo, hi = red['offset'], red['offset'] + red['length']
            els = [x for x in els if not lo <= x['offset'] < hi] + red['elements']
    return els


def check(a):
    st = json.load(open(a.stores))['stores']
    lay = json.load(open(a.layouts))['records']
    report, failed = [], 0
    for s in st:
        if s.get('kind') != 'file' or not s.get('sample'):
            continue
        r = {'entity': s['entity'], 'sample': s['sample'], 'failures': [], 'non_text_fields': {}, 'invalid_numeric': {}}
        data = open(os.path.join(a.legacy, s['sample']), 'rb').read()
        n = s.get('record_length')
        if not n or not s.get('layout'):
            r['failures'].append('no record length or no layout: nothing checked'); report.append(r); failed += 1; continue
        if s['layout'] == 'text':
            r['records'] = len(data) // n
            if len(data) % n:
                r['failures'].append(f'{len(data)} bytes is not a whole number of records of {n}')
            failed += bool(r['failures']); report.append(r); continue
        L = lay[s['layout']]
        if L['length'] != n:
            r['failures'].append(f"layout {s['layout']} is {L['length']} bytes, the file's records are {n}")
        if len(data) % n:
            r['failures'].append(f'{len(data)} bytes is not a whole number of records of {n}')
        recs = [data[i:i + n] for i in range(0, len(data) - len(data) % n, n)]
        r['records'] = len(recs)
        skip_redef = any(x['differs'] for x in L['redefines']) and not s.get('discriminator')
        if skip_redef:
            r['failures'].append('the layout has redefinitions that change how bytes are read and no discriminator is decided: fields not checked')
        for rec in ([] if skip_redef else recs):
            for f in elements_for(L, s, rec):
                b = rec[f['offset']:f['offset'] + f['length']]
                if f['kind'] == 'zoned' and not zoned_ok(b, f) or f['kind'] == 'packed' and not packed_ok(b):
                    x = r['invalid_numeric'].setdefault(f['name'], {'records': 0, 'example': b.hex()}); x['records'] += 1
                elif f['kind'] in ('alnum', 'edited') and any(x < 0x40 for x in b):
                    x = r['non_text_fields'].setdefault(f['name'], {'records': 0, 'example': b.hex()[:40]}); x['records'] += 1
        if r['invalid_numeric'] and s.get('irregular_data_accepted'):
            r['accepted'] = s['irregular_data_accepted']
        elif r['invalid_numeric']:
            r['failures'].append(f"numeric fields with bytes that are not a number: {', '.join(sorted(r['invalid_numeric']))}")
        k = s.get('key')
        if k and s.get('organization') == 'INDEXED':
            keys = [x[k['offset']:k['offset'] + k['length']] for x in recs]
            if len(set(keys)) != len(keys):
                r['failures'].append('repeated keys')
            if keys != sorted(keys):
                r['failures'].append('keys are not in ascending EBCDIC byte order')
            r['key_order_same_in_ascii'] = sorted(keys, key=lambda x: x.decode('cp037').encode('latin-1', 'replace')) == sorted(keys)
        failed += bool(r['failures'])
        report.append(r)
        print(f"check: {s['entity']}: {r.get('records', 0)} records" + (f"; non-text bytes in {len(r['non_text_fields'])} character fields" if r['non_text_fields'] else '')
              + (f"; numeric fields that are not a number in {len(r['invalid_numeric'])} fields, accepted by decision" if r.get('accepted') else '')
              + ('; FAIL ' + '; '.join(r['failures']) if r['failures'] else '; ok'))
    if a.out:
        with open(a.out, 'w') as f:
            f.write(json.dumps({'checked': len(report), 'failed': failed, 'results': report}, indent=1) + '\n')
    without = [s['entity'] for s in st if s.get('kind') == 'file' and not s.get('sample')]
    print(f"check: {len(report)} samples checked, {failed} failed; {len(without)} files have no sample data in the legacy")
    return 1 if failed else 0


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest='cmd', required=True)
    b = sub.add_parser('build')
    for o in ('--legacy', '--contexts', '--cards', '--layouts', '--out'):
        b.add_argument(o, required=True)
    b.add_argument('--decisions'); b.add_argument('--verify', action='store_true')
    c = sub.add_parser('check')
    for o in ('--legacy', '--stores', '--layouts'):
        c.add_argument(o, required=True)
    c.add_argument('--out')
    a = ap.parse_args()
    return build(a) if a.cmd == 'build' else check(a)


if __name__ == '__main__':
    sys.exit(main())
