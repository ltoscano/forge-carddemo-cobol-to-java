"""Common utilities for fixed-format COBOL sources."""
import re, bisect

def cobol_lines(text, indicator_col=7, text_end_col=72):
    """[(physical_line_number, text of columns 7..72)] ignoring comments (indicator '*' or '/')."""
    out = []
    ic = indicator_col - 1
    for i, ln in enumerate(text.splitlines()):
        if len(ln) < indicator_col: continue
        if ln[ic] in '*/': continue
        out.append((i + 1, ln[ic:text_end_col].rstrip()))
    return out

def norm_pos(lines):
    """normalized text (collapsed spaces) + [(offset, physical_line)]"""
    parts, starts, pos = [], [], 0
    for n, t in lines:
        t = re.sub(r'\s+', ' ', t).strip()
        if not t: continue
        starts.append((pos, n)); parts.append(t); pos += len(t) + 1
    return ' '.join(parts), starts

def norm(lines): return norm_pos(lines)[0]

def blank_literals(text):
    """the same text with the content of every quoted literal replaced by blanks (same length, same offsets)"""
    return re.sub(r"'[^']*'|\"[^\"]*\"", lambda m: m.group(0)[0] + ' ' * (len(m.group(0)) - 2) + m.group(0)[-1], text)

def line_of(starts, pos):
    i = bisect.bisect_right([a for a, _ in starts], pos) - 1
    return starts[max(i, 0)][1]

def values_in(text):
    """VALUE literals of PIC X fields: {variable: literal}"""
    d = {}
    for m in re.finditer(r"\b\d\d\s+([A-Z0-9][A-Z0-9-]*)\s+PIC\s+X\(\d+\)\s*(?:VALUE|VALUES)\s+(?:IS\s+)?'([^']*)'", text):
        d[m.group(1)] = m.group(2).strip()
    return d

def opt(stmt, key):
    """value of an EXEC CICS option: KEY(value), with one nested parenthesis"""
    m = re.search(r"\b(?:" + key + r")\s*\(\s*((?:[^()]|\([^()]*\))*)\)", stmt)
    return m.group(1).strip() if m else None

B = r'(?<![A-Z0-9-])'   # COBOL word boundary ('-' is part of names)

def parse_data_items(lines):
    """[(line, text)] -> (records01, fields). fields: level,name,pic,usage,redefines,occurs,value,line; only statements terminated by '.'"""
    recs, fields, stmt, sl = [], [], '', None
    for n, t in lines:
        if sl is None: sl = n
        stmt += ' ' + t.strip()
        if stmt.rstrip().endswith('.'):
            st = re.sub(r'\s+', ' ', stmt).strip(); stmt, ln0, sl = '', sl, None
            m = re.match(r'(\d\d) ([A-Z0-9-]+)(.*)\.$', st)
            if not m: continue
            lvl, nm, rest = m.groups()
            pic = re.search(r'PIC(?:TURE)? (?:IS )?(\S+)', rest); us = re.search(r'\b(COMP-3|COMP-5|COMP|BINARY|PACKED-DECIMAL)\b', rest)
            rd_ = re.search(r'REDEFINES ([A-Z0-9-]+)', rest); oc = re.search(r'OCCURS (\d+)', rest)
            va = re.search(r"VALUE(?:S)? (?:IS )?('[^']*'|\S+)", rest)
            fields.append({'level': int(lvl), 'name': nm, 'pic': pic.group(1).rstrip('.') if pic else None, 'usage': us.group(1) if us else None,
                           'redefines': rd_.group(1) if rd_ else None, 'occurs': int(oc.group(1)) if oc else None,
                           'value': va.group(1).strip("'") if va else None, 'line': ln0})
            if lvl == '01': recs.append(nm)
    return recs, fields

def pic_length(f):
    """length in bytes of an elementary field (display, COMP, COMP-3)"""
    pic, us = f['pic'], f['usage']
    if not pic: return 0
    n = 0
    for ch, cnt in re.findall(r'([XA9])(?:\((\d+)\))?|V', pic.replace('S', '')):
        if ch: n += int(cnt) if cnt else 1
    if us in ('COMP-3', 'PACKED-DECIMAL'): return n // 2 + 1
    if us in ('COMP', 'BINARY', 'COMP-5'): return 2 if n <= 4 else 4 if n <= 9 else 8
    return n

def field_layout(fields):
    """positional layout of the elements with PIC (ignores REDEFINES): [{name,pic,usage,off,len,line}], total length"""
    off, out = 0, []
    for f in fields:
        if f['level'] == 1 or f['pic'] is None or f['redefines']: continue
        ln = pic_length(f) * (f['occurs'] or 1)
        out.append({'name': f['name'], 'pic': f['pic'], 'usage': f['usage'], 'off': off, 'len': ln, 'line': f['line']}); off += ln
    return out, off
