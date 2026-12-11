#!/usr/bin/env python3
"""Inventory of the screens: every field of every BMS map, with its position, length and attributes.

Usage:
  screens.py --legacy <legacy dir> --out <screens.json> [--draw <dir>]

With --draw every map is also drawn as its screen, with no runtime: <dir>/<MAP>.txt (the grid, then the list of
the named fields) and <dir>/index.html (all maps on one page, input fields highlighted). A field starts one
column after its position, which is the attribute byte. Constants show their initial text; a named field shows
its initial text, or `_` for every position of an input field and `.` for every position of an output field.
What a program writes into the fields when it runs is not shown: this is the map, not the conversation.

Reads every .bms member under --legacy. One entry per map set, with its maps and, for each map, its fields in
source order: name (null for a constant), row, col, length, attributes (ATTRB), colour, highlight, initial
text, input and output pictures, and "path:line". A named field without PROT or ASKIP is an input field.

The script counts the field macros twice: by parsing the statements (continuation lines joined) and by
counting the lines that hold the macro name. If the two counts differ for a member it says so and exits 1:
a field was lost or split. Standard library only.
"""
import argparse
import json
import os
import re
import sys


def statements(path):
    """Assembler statements with continuation lines joined: (label, macro, operands, line)."""
    buf, start = '', 0
    for n, l in enumerate(open(path, encoding='latin-1').read().split('\n'), 1):
        l = l.rstrip('\r').expandtabs()
        if l.startswith('*') or not l.strip():
            continue
        cont = len(l) > 71 and l[71] != ' '
        body = l[:71]
        if buf:
            buf += body[15:].strip() if len(body) > 15 else body.strip()
        else:
            buf, start = body.rstrip(), n
        if not cont:
            m = re.match(r'(\S*)\s+(\S+)\s*(.*)$', buf)
            if m:
                yield m.group(1), m.group(2).upper(), m.group(3).strip(), start
            buf = ''


def operands(s):
    out, depth, quote, cur = {}, 0, False, ''
    parts = []
    i = 0
    while i < len(s):
        c = s[i]
        if c == "'":
            if quote and s[i + 1:i + 2] == "'":
                cur += "''"; i += 2; continue
            quote = not quote
        elif not quote and c == '(':
            depth += 1
        elif not quote and c == ')':
            depth -= 1
        elif not quote and c == ' ' and depth == 0:
            break                                   # what follows the operands is a remark
        if c == ',' and depth == 0 and not quote:
            parts.append(cur); cur = ''
        else:
            cur += c
        i += 1
    parts.append(cur)
    for p in parts:
        if '=' in p:
            k, v = p.split('=', 1)
            out[k.strip().upper()] = v.strip()
    return out


def lst(v):
    return [x.strip() for x in v.strip('()').split(',') if x.strip()] if v else []


def text(v):
    return v[1:-1].replace("''", "'") if v and v.startswith("'") else v


def draw(sets, outdir):
    import html
    os.makedirs(outdir, exist_ok=True)
    page = ['<!doctype html><meta charset="utf-8"><title>Screens</title>',
            '<style>body{font-family:sans-serif;margin:2em}pre{background:#111;color:#9f9;padding:1em;display:inline-block;line-height:1.15}'
            'pre b{color:#fff;background:#355}pre i{color:#fc6;font-style:normal}h2{margin-top:2em}td,th{padding:0 .8em;text-align:left;font-size:.85em}</style>',
            '<h1>Screens of the legacy, drawn from the maps</h1><p>Constants as written in the map; <b style="background:#355;color:#fff">input fields</b>; '
            '<i style="color:#b70">output fields</i>. What the programs write at run time is not shown.</p>']
    n = 0
    for s in sets:
        for m in s['maps']:
            rows, cols = m['rows'] or 24, m['cols'] or 80
            grid = [[' '] * cols for _ in range(rows)]
            kind = [[None] * cols for _ in range(rows)]
            for f in m['fields']:
                if f['row'] is None or f['length'] is None:
                    continue
                txt = (f['initial'] or '')[:f['length']]
                fill = '_' if f['input'] else '.' if f['name'] else ' '
                txt = txt.ljust(f['length'], fill) if f['name'] else txt
                pos = (f['row'] - 1) * cols + f['col']          # one after the attribute byte
                for i, ch in enumerate(txt):
                    r, c = divmod(pos + i, cols)
                    if r < rows:
                        grid[r][c] = ch if ch.isprintable() else '?'
                        kind[r][c] = 'in' if f['input'] else 'out' if f['name'] else None
            text = [''.join(r).rstrip() for r in grid]
            named = [f for f in m['fields'] if f['name']]
            legend = [f"{f['name']:<10} row {f['row']:>2} col {f['col'] + 1:>2} len {f['length']:>3}  {'input ' if f['input'] else 'output'}  "
                      f"{','.join(f['attributes'])}{'  ' + f['color'] if f['color'] else ''}  ({f['at']})" for f in named]
            with open(os.path.join(outdir, m['map'] + '.txt'), 'w') as fh:
                fh.write(f"{m['map']} (map set {s['mapset']}, {m['at']}), {rows}x{cols}\n+{'-' * cols}+\n" + ''.join(f'|{l:<{cols}}|\n' for l in text)
                         + f"+{'-' * cols}+\n\nNamed fields ({len(named)}):\n" + '\n'.join(legend) + '\n')
            out = []
            for r in range(rows):
                line, cur = '', None
                for c in range(cols):
                    k = kind[r][c]
                    if k != cur:
                        line += {'in': '</b>', 'out': '</i>'}.get(cur, '') + {'in': '<b>', 'out': '<i>'}.get(k, ''); cur = k
                    line += html.escape(grid[r][c])
                out.append(line + {'in': '</b>', 'out': '</i>'}.get(cur, ''))
            page += [f"<h2 id='{m['map']}'>{m['map']} <small>(map set {s['mapset']}, {html.escape(m['at'])})</small></h2>", '<pre>' + '\n'.join(out) + '</pre>',
                     '<table><tr><th>Field</th><th>Row</th><th>Col</th><th>Len</th><th>Kind</th><th>Attributes</th></tr>'
                     + ''.join(f"<tr><td>{f['name']}</td><td>{f['row']}</td><td>{f['col'] + 1}</td><td>{f['length']}</td><td>{'input' if f['input'] else 'output'}</td><td>{','.join(f['attributes'])}</td></tr>" for f in named)
                     + '</table>']
            n += 1
    open(os.path.join(outdir, 'index.html'), 'w').write('\n'.join(page) + '\n')
    return n


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--legacy', required=True); ap.add_argument('--out', required=True)
    ap.add_argument('--draw')
    a = ap.parse_args()
    sets, bad = [], 0
    files = sorted(os.path.join(r, f) for r, _, fs in os.walk(a.legacy) for f in fs if f.lower().endswith('.bms'))
    for path in files:
        rel = os.path.relpath(path, a.legacy)
        ms, cur, n = None, None, 0
        for label, macro, ops, line in statements(path):
            o = operands(ops)
            if macro == 'DFHMSD' and o.get('TYPE', '').upper() != 'FINAL':
                ms = {'mapset': label, 'source': f'{rel}:{line}', 'maps': [], 'options': o}
            elif macro == 'DFHMDI' and ms is not None:
                size = lst(o.get('SIZE'))
                cur = {'map': label, 'at': f'{rel}:{line}', 'rows': int(size[0]) if size else None,
                       'cols': int(size[1]) if len(size) > 1 else None, 'fields': []}
                ms['maps'].append(cur)
            elif macro == 'DFHMDF' and cur is not None:
                n += 1
                pos = lst(o.get('POS'))
                attrs = [x.upper() for x in lst(o.get('ATTRB'))]
                cur['fields'].append({'name': label or None, 'row': int(pos[0]) if pos else None, 'col': int(pos[1]) if len(pos) > 1 else None,
                                      'length': int(o['LENGTH']) if o.get('LENGTH', '').isdigit() else None, 'attributes': attrs,
                                      'input': bool(label) and not ({'PROT', 'ASKIP'} & set(attrs)),
                                      'color': o.get('COLOR'), 'highlight': o.get('HILIGHT'), 'initial': text(o.get('INITIAL')),
                                      'picin': text(o.get('PICIN')), 'picout': text(o.get('PICOUT')), 'justify': o.get('JUSTIFY'),
                                      'at': f'{rel}:{line}'})
        raw = sum(1 for l in open(path, encoding='latin-1') if not l.startswith('*') and re.search(r'\sDFHMDF(\s|$)', l[:71]))
        if ms is None:
            print(f'screens: {rel}: no map set found'); bad += 1; continue
        ms['fields_parsed'], ms['field_macros_counted'] = n, raw
        if n != raw:
            print(f'screens: {rel}: {n} fields parsed but {raw} lines hold the field macro'); bad += 1
        sets.append(ms)
    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)
    with open(a.out, 'w') as f:
        f.write(json.dumps({'mapsets': sets}, indent=1) + '\n')
    fields = [x for s in sets for m in s['maps'] for x in m['fields']]
    print(f"screens: {len(files)} members, {len(sets)} map sets, {sum(len(s['maps']) for s in sets)} maps, {len(fields)} fields "
          f"({sum(1 for x in fields if x['name'])} named, {sum(1 for x in fields if x['input'])} input); {bad} members with a problem -> {a.out}")
    if a.draw:
        print(f'screens: {draw(sets, a.draw)} maps drawn -> {a.draw}/<MAP>.txt and {a.draw}/index.html')
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main())
