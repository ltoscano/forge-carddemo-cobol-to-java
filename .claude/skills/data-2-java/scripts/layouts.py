#!/usr/bin/env python3
"""Record layouts from the COBOL data descriptions: where every field is, how long, how it is stored.

Usage:
  layouts.py --legacy <legacy dir> --out <layouts.json>
  layouts.py --legacy <legacy dir> --out <layouts.json> --compare-with-compiler <image of the COBOL compiler>

The second form does not write: it asks the compiler for the length of every record that comes from a
copybook (one small program per copybook, compiled and run in the container, `LENGTH OF`) and compares it
with the length in <layouts.json>. A second count by another means: exit 1 if a length differs. Copybooks the
compiler refuses on their own (they need other definitions around them) are listed as not compared.

Reads every copybook and the DATA DIVISION of every program under --legacy (extensions .cpy and .cbl in any
case; COPY statements are expanded). Writes one entry per record (level 01 or 77):

  key       "<COPYBOOK>:<RECORD>" when the 01 line is in a copybook, "<PROGRAM>:<RECORD>" when it is in a program
  source    "path:line" of the 01 line;  section, fd (the FD the record belongs to, in a program)
  length    bytes of the record
  fields    every item in order: name, level, offset, length, kind (group, alnum, zoned, packed, binary, comp5,
            edited, other), digits, scale, signed, sign (trailing|leading|separate-*), occurs, in_occurs,
            redefines, under_redefines, at ("path:line")
  elements  the elementary items of the first definition (items under REDEFINES left out), every occurrence
            expanded, with its own offset: what a loader, a comparator or a table is built from
  raw       [offset, length] of the bytes that are not characters (packed, binary): they must never be
            translated between code pages
  redefines every redefinition with its own elements and the raw ranges of both readings; "differs": true when one reading holds
            packed or binary bytes where the other holds characters, so the bytes of the record cannot be
            interpreted without knowing which reading applies (a decision, never a guess)
  flags     depending_on (variable length), level66, synchronized, elements not expanded (more than 2000
            occurrences): what this script does not handle, or left out

Sizes follow the IBM rules: DISPLAY one byte per digit (one more for SIGN SEPARATE), COMP-3 digits/2+1,
COMP/BINARY/COMP-4/COMP-5 2, 4 or 8 bytes for 1-4, 5-9, 10-18 digits; SYNCHRONIZED is not handled (flagged).
Tabs are expanded to 8 columns; a source whose text is pushed past column 72 by a tab is reported as a problem
and its records are flagged, because the compiler would not read it either.
The last line printed counts records, fields and flags. Standard library only.
"""
import argparse
import json
import os
import re
import sys

BIN = {'COMP', 'COMP-4', 'BINARY', 'COMPUTATIONAL', 'COMPUTATIONAL-4'}
PACK = {'COMP-3', 'PACKED-DECIMAL', 'COMPUTATIONAL-3'}
C5 = {'COMP-5', 'COMPUTATIONAL-5'}
MAX_ELEMENTS = 2000
OTHER = {'INDEX': 4, 'POINTER': 4, 'COMP-1': 4, 'COMP-2': 8, 'COMPUTATIONAL-1': 4, 'COMPUTATIONAL-2': 8}


def find(legacy, exts):
    out = {}
    for root, _, files in os.walk(legacy):
        for f in sorted(files):
            if f.rsplit('.', 1)[-1].lower() in exts:
                out.setdefault(os.path.splitext(f)[0].upper(), os.path.join(root, f))
    return out


CUT = set()          # sources where a tab pushed text past column 72: their layouts cannot be trusted


def lines_of(path):
    """(text of columns 8-72, 'path:line') for every line that is not a comment."""
    for n, l in enumerate(open(path, encoding='latin-1').read().split('\n'), 1):
        tab = '\t' in l
        l = l.rstrip('\r').expandtabs()
        if len(l) > 6 and l[6] in '*/':
            continue
        if tab and l[72:].strip() and not l[72:].strip().isdigit():
            CUT.add(path)
        yield l[7:72], f'{path}:{n}'


def sentences(lines, copybooks, flags, depth=0):
    """Data-description sentences (ending with a period), COPY expanded. Yields (text, at)."""
    buf, at = '', None
    for text, where in lines:
        # literals may hold periods: blank them, the clauses that matter never use literals
        text = re.sub(r"'[^']*'|\"[^\"]*\"", "''", text)
        for part in re.split(r'(?<=\.)(?=\s|$)', text):
            if not part.strip():
                continue
            if not buf.strip():
                at = where
            buf += ' ' + part
            if buf.rstrip().endswith('.'):
                s = ' '.join(buf.split())[:-1].strip()
                buf = ''
                m = re.match(r'COPY\s+([A-Z0-9-]+)(.*)$', s, re.I)
                if m:
                    if 'REPLACING' in m.group(2).upper():
                        flags.add(f'copy_replacing {m.group(1)} at {at}')
                    cp = copybooks.get(m.group(1).upper())
                    if cp and depth < 5:
                        yield from sentences(lines_of(cp), copybooks, flags, depth + 1)
                    elif not cp:
                        flags.add(f'copybook not found: {m.group(1).upper()}')
                elif s:
                    yield s, at


def picture(pic):
    p = re.sub(r'([A-Z9$*+,./-])\((\d+)\)', lambda m: m.group(1) * int(m.group(2)), pic.upper())
    if re.fullmatch(r'S?[9VP]+', p):
        d = p.count('9')
        return 'zoned', d, len(p.split('V', 1)[1].replace('P', '9')) if 'V' in p else 0, p.startswith('S'), d
    if re.fullmatch(r'[XA9]+', p):
        return 'alnum', 0, 0, False, len(p)
    n = len(p.replace('V', '').replace('CR', '..').replace('DB', '..'))
    return 'edited', 0, 0, False, n


def item(s, at):
    t = s.split()
    f = {'level': int(t[0]), 'name': 'FILLER', 'at': at, 'kind': 'group', 'length': 0, 'occurs': 1, 'children': []}
    rest = t[1:]
    if rest and rest[0].upper() not in {'PIC', 'PICTURE', 'REDEFINES', 'OCCURS', 'USAGE', 'VALUE'} | BIN | PACK | C5:
        f['name'] = rest[0].upper(); rest = rest[1:]
    u = ' '.join(rest).upper()
    m = re.search(r'\bREDEFINES\s+([A-Z0-9-]+)', u)
    if m:
        f['redefines'] = m.group(1)
    m = re.search(r'\bOCCURS\s+(?:(\d+)\s+TO\s+)?(\d+)', u)
    if m:
        f['occurs'] = int(m.group(2))
        if 'DEPENDING' in u:
            f['depending_on'] = True
    usage = next((w for w in re.split(r'[\s.]+', u) if w in BIN | PACK | C5 | set(OTHER)), None)
    if usage:
        f['usage'] = usage
    m = re.search(r'\bPIC(?:TURE)?\s+(?:IS\s+)?(\S+)', u)
    if m:
        f['pic'] = m.group(1)
    m = re.search(r'\bSIGN\s+(?:IS\s+)?(LEADING|TRAILING)(\s+SEPARATE)?', u)
    if m:
        f['sign'] = (('separate-' if m.group(2) else '') + m.group(1).lower())
    if re.search(r'\bSYNC', u):
        f['sync'] = True
    return f


def size(f, usage, sign):
    """Set kind and length of f and of what is below it; return the bytes one occurrence takes."""
    usage = f.get('usage', usage); sign = f.get('sign', sign)
    if f['children']:
        off = 0
        ext = 0
        for c in f['children']:
            n = size(c, usage, sign) * c['occurs']
            if 'redefines' in c:
                tgt = next((x for x in f['children'] if x['name'] == c['redefines']), None)
                c['rel'] = tgt['rel'] if tgt else off
            else:
                c['rel'] = off; off += n
            ext = max(ext, c['rel'] + n)
        f['length'] = ext
        return ext
    if 'pic' not in f:
        f['kind'] = 'other'; f['length'] = OTHER.get(usage, 0)
        return f['length']
    kind, d, sc, signed, n = picture(f['pic'])
    f.update(digits=d, scale=sc, signed=signed)
    if kind == 'zoned' and usage in PACK:
        kind, n = 'packed', d // 2 + 1
    elif kind == 'zoned' and (usage in BIN or usage in C5):
        kind, n = ('comp5' if usage in C5 else 'binary'), (2 if d <= 4 else 4 if d <= 9 else 8)
    elif kind == 'zoned' and signed:
        f['sign'] = sign or 'trailing'
        n += 1 if (sign or '').startswith('separate') else 0
    f['kind'] = kind; f['length'] = n
    return n


def flatten(f, base, mult, under, out):
    out.append({'name': f['name'], 'level': f['level'], 'offset': base, 'length': f['length'], 'kind': f['kind'],
                **{k: f[k] for k in ('digits', 'scale', 'signed', 'sign', 'redefines') if k in f},
                'occurs': f['occurs'], 'in_occurs': mult, 'under_redefines': under, 'at': f['at']})
    for c in f['children']:
        flatten(c, base + c['rel'], mult * f['occurs'], under or 'redefines' in c, out)


def expand(f, base, suffix, out, first_only=True):
    """Elementary items with every occurrence, items under REDEFINES left out (unless first_only is False)."""
    for i in range(f['occurs']):
        sfx = suffix + (f'-{i + 1}' if f['occurs'] > 1 else '')
        b = base + i * f['length']
        if not f['children']:
            out.append({'name': f['name'] + sfx, 'offset': b, 'length': f['length'], 'kind': f['kind'],
                        **{k: f[k] for k in ('digits', 'scale', 'signed', 'sign') if k in f}})
        for c in f['children']:
            if first_only and 'redefines' in c:
                continue
            expand(c, b + c['rel'], sfx, out, first_only)


def raw_of(elems):
    return [[e['offset'], e['length']] for e in elems if e['kind'] in ('packed', 'binary', 'comp5', 'other') and e['length']]


def redefinitions(f, base, out):
    for c in f['children']:
        if 'redefines' in c:
            tgt = next((x for x in f['children'] if x['name'] == c['redefines']), None)
            a, b = [], []
            expand(c, base + c['rel'], '', a, False)
            if tgt:
                expand(tgt, base + tgt['rel'], '', b, False)
            lo, hi = base + c['rel'], base + c['rel'] + c['length'] * c['occurs']
            rb = [r for r in raw_of(b) if lo <= r[0] < hi]
            out.append({'name': c['name'], 'target': c['redefines'], 'offset': lo, 'length': hi - lo,
                        'raw': raw_of(a), 'target_raw': rb, 'differs': sorted(raw_of(a)) != sorted(rb), 'at': c['at'],
                        'elements': a if len(a) <= MAX_ELEMENTS else []})
        if f['occurs'] == 1:
            redefinitions(c, base + c.get('rel', 0), out)


def records(sents, owner, is_copybook_file, path_of_owner):
    """Build the trees of the level-01 and level-77 records from the sentences."""
    recs, stack, section, fd, started = [], [], None, None, False
    for s, at in sents:
        u = s.upper()
        m = re.match(r'(FILE|WORKING-STORAGE|LOCAL-STORAGE|LINKAGE)\s+SECTION$', u)
        if m:
            section, fd = m.group(1), None; continue
        if re.match(r'PROCEDURE\s+DIVISION', u):
            break
        m = re.match(r'(FD|SD)\s+([A-Z0-9-]+)', u)
        if m:
            fd = m.group(2); stack = []; continue
        if not re.match(r'\d\d?\s', u + ' '):
            continue
        f = item(s, at)
        if f['level'] == 88:
            continue
        if f['level'] == 66:
            if recs:
                recs[-1]['flags'].add('level66')
            continue
        if f['level'] in (1, 77) or not stack:
            if f['level'] not in (1, 77):          # a copybook that starts below level 01: an implied record
                root = {'level': 1, 'name': owner, 'at': at, 'kind': 'group', 'length': 0, 'occurs': 1, 'children': [], 'implied': True}
                recs.append({'tree': root, 'section': section, 'fd': fd, 'flags': set()}); stack = [root]
            else:
                recs.append({'tree': f, 'section': section, 'fd': fd, 'flags': set()}); stack = [f]
                continue
        while len(stack) > 1 and stack[-1]['level'] >= f['level']:
            stack.pop()
        stack[-1]['children'].append(f); stack.append(f)
        if f.get('depending_on'):
            recs[-1]['flags'].add('depending_on')
        if f.get('sync'):
            recs[-1]['flags'].add('synchronized (size not adjusted)')
    return recs


def compare(a, cpy):
    import shutil, subprocess, tempfile
    recs = json.load(open(a.out))['records']
    by = {}
    for k, r in recs.items():
        if r['origin'] == 'copybook' and '@' not in k:
            by.setdefault(k.split(':')[0], []).append(r)
    with tempfile.TemporaryDirectory(dir=os.path.dirname(os.path.abspath(a.out))) as tmp:
        os.chmod(tmp, 0o777)
        os.mkdir(os.path.join(tmp, 'cpy'))
        for name, path in cpy.items():
            shutil.copy(path, os.path.join(tmp, 'cpy', name + '.cpy'))
        for name, rs in by.items():
            implied = len(rs) == 1 and rs[0]['record'] == name and rs[0]['fields'][0]['level'] == 1 and rs[0]['fields'][0]['at'] == rs[0]['fields'][1]['at'] if len(rs[0]['fields']) > 1 else False
            wrap = f'       01  {name}-W.\n' if implied else ''
            shows = ''.join(f"           DISPLAY 'LEN {name}:{r['record']} '\n              LENGTH OF {r['record'] + ('-W' if implied else '')}\n" for r in rs)
            open(os.path.join(tmp, 'ZZ-' + name + '.cbl'), 'w').write(
                f'       IDENTIFICATION DIVISION.\n       PROGRAM-ID. P.\n       DATA DIVISION.\n       WORKING-STORAGE SECTION.\n{wrap}'
                f'       COPY {name}.\n       PROCEDURE DIVISION.\n{shows}           STOP RUN.\n')
        sh = 'cd /w; for f in ZZ-*.cbl; do n=${f%.cbl}; n=${n#ZZ-}; if cobc -x -std=ibm -I /w/cpy -o /tmp/p $f >/tmp/log 2>&1; then /tmp/p; else echo "NOT COMPILED $n"; fi; done'
        p = subprocess.run(['docker', 'run', '--rm', '--network', 'none', '-v', f'{tmp}:/w', '--entrypoint', 'sh', a.compare_with_compiler, '-c', sh],
                           stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, timeout=1800)
    out = p.stdout.decode('latin-1')
    got = {m.group(1): int(m.group(2)) for m in re.finditer(r'LEN (\S+) +0*(\d+)', out)}
    notc = re.findall(r'NOT COMPILED (\S+)', out)
    diff = [(k, recs[k]['length'], v) for k, v in sorted(got.items()) if recs[k]['length'] != v]
    for k, mine, theirs in diff:
        print(f'  DIFFERENT {k}: layouts {mine} bytes, compiler {theirs}')
    print(f"compare: {len(got)} records compared with the compiler, {len(diff)} different; {len(notc)} copybooks not compiled on their own"
          + (': ' + ', '.join(sorted(notc)) if notc else ''))
    return 1 if diff or not got else 0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--legacy', required=True); ap.add_argument('--out', required=True)
    ap.add_argument('--compare-with-compiler')
    a = ap.parse_args()
    cpy, cbl = find(a.legacy, {'cpy'}), find(a.legacy, {'cbl'})
    if a.compare_with_compiler:
        return compare(a, cpy)
    out, flags_all = {}, set()
    for kind, files in (('copybook', cpy), ('program', cbl)):
        for owner, path in sorted(files.items()):
            flags = set()
            try:
                recs = records(sentences(lines_of(path), cpy, flags), owner, kind == 'copybook', path)
            except Exception as e:                      # one unreadable source must not hide the others
                flags_all.add(f'unparsed {path}: {e}'); continue
            flags_all |= flags
            for r in recs:
                t = r['tree']
                src = t['at'].rsplit(':', 1)[0]
                src_owner = os.path.splitext(os.path.basename(src))[0].upper()
                key = f"{src_owner}:{t['name']}"
                if key in out and (kind == 'program' or not t.get('implied')):
                    if out[key]['source'] == os.path.relpath(src, a.legacy) + ':' + t['at'].rsplit(':', 1)[1]:
                        if r['fd'] and kind == 'program':
                            out[key].setdefault('used_as_fd_record_in', []).append(f"{owner}:{r['fd']}")
                        continue
                    key += '@' + t['at'].rsplit(':', 1)[1]  # the same name defined twice in one source
                size(t, None, None)
                fields, elems, red = [], [], []
                flatten(t, 0, 1, False, fields); expand(t, 0, '', elems); redefinitions(t, 0, red)
                raw = raw_of(elems)
                if len(elems) > MAX_ELEMENTS:       # a large table: the fields describe it, the expansion is dropped
                    r['flags'].add(f'elements not expanded ({len(elems)} occurrences)'); elems = []
                for x in fields + red:
                    p, n = x['at'].rsplit(':', 1); x['at'] = os.path.relpath(p, a.legacy) + ':' + n
                if any(x['kind'] == 'other' for x in elems):
                    r['flags'].add('usage without picture (index, pointer or floating point)')
                out[key] = {'record': t['name'], 'source': fields[0]['at'], 'origin': 'copybook' if src_owner in cpy and src == cpy[src_owner] else 'program',
                            'section': r['section'], 'fd': r['fd'] if kind == 'program' else None, 'length': t['length'],
                            'fields': fields, 'elements': elems, 'raw': raw, 'redefines': red,
                            'flags': sorted(r['flags'])}
                if r['fd'] and kind == 'program':
                    out[key]['used_as_fd_record_in'] = [f"{owner}:{r['fd']}"]
    for p in sorted(CUT):
        flags_all.add(f'tab-indented source cut at column 72, its records are wrong: {os.path.relpath(p, a.legacy)}')
        for r in out.values():
            if any(x['at'].rsplit(':', 1)[0] == os.path.relpath(p, a.legacy) for x in r['fields']):
                r['flags'] = sorted(set(r['flags']) | {'source cut at column 72 (tabs): do not use'})
    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)
    with open(a.out, 'w') as f:
        f.write(json.dumps({'records': out, 'problems': sorted(flags_all)}, indent=1) + '\n')
    nf = sum(len(r['fields']) for r in out.values())
    flagged = sum(1 for r in out.values() if r['flags'])
    amb = sum(1 for r in out.values() if any(x['differs'] for x in r['redefines']))
    print(f"layouts: {len(out)} records ({sum(1 for r in out.values() if r['origin'] == 'copybook')} from copybooks), {nf} fields; "
          f"{amb} records with redefinitions that change how bytes are read; {flagged} records flagged; {len(flags_all)} problems -> {a.out}")
    for p in sorted(flags_all):
        print('  PROBLEM', p)
    return 0


if __name__ == '__main__':
    sys.exit(main())
