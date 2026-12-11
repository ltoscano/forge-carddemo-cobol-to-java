"""Loading and validation of the YAML configuration. See README.md (section 'Configuration schema')."""
import os, copy, yaml

DEFAULTS = {
    'name': 'unnamed', 'encoding': 'latin-1',
    'cobol': {'fixed_format': {'indicator_col': 7, 'text_end_col': 72}, 'system_copybook_prefixes': [],
              'dynamic_target_tables': {'variable_regex': None, 'table_copybooks': []}},
    'datasets': {'prefix': '', 'canon_suffix_regex': '', 'vsam_name_regex': ''},
    'partition': {'params': {}, 'labels': {}, 'shell_contexts': {}, 'messaging': {'enabled': False}},
    'nondeterminism': {'patterns': []},
    'test_groups': {'entry_program': None, 'max_path': 4},
    'golden': {}, 'extractors': [],
}

def _merge(a, b):
    r = copy.deepcopy(a)
    for k, v in (b or {}).items():
        r[k] = _merge(r[k], v) if isinstance(v, dict) and isinstance(r.get(k), dict) else v
    return r

def load(path):
    with open(path) as f: raw = yaml.safe_load(f)
    cfg = _merge(DEFAULTS, raw)
    cfg['_path'] = os.path.abspath(path)
    for k in ('modules',):
        if k not in cfg: raise ValueError(f'config: required key missing: {k}')
    seen = set()
    for m in cfg['modules']:
        for k in ('id', 'root', 'in_scope'):
            if k not in m: raise ValueError(f"config: module without '{k}': {m}")
        if m['id'] in seen: raise ValueError('config: duplicate module id ' + m['id'])
        seen.add(m['id']); m.setdefault('dirs', {})
    return cfg

def module_dirs(cfg, repo, mod, kind):
    """absolute directories (existing, sorted) of a type ('cobol','copybook','jcl','proc','bms','asm','csd','scheduler','data','ctl','ddl','dcl','ims')"""
    out = []
    for d in mod['dirs'].get(kind, []):
        p = os.path.join(repo, mod['root'], d)
        if os.path.isdir(p): out.append(p)
    return out

def list_files(cfg, repo, mod, kind, exts=None):
    fs = []
    for d in module_dirs(cfg, repo, mod, kind):
        for f in sorted(os.listdir(d)):
            p = os.path.join(d, f)
            if os.path.isfile(p) and (exts is None or os.path.splitext(f)[1].lstrip('.') in exts): fs.append(p)
    return fs

def read(cfg, path):
    with open(path, encoding=cfg['encoding']) as f: return f.read()
