"""CICS definitions extractor (DFHCSDUP LIST format): DEFINE FILE / TRANSACTION / PROGRAM / TDQUEUE.
A definition ends where the next DEFINE starts, whether that DEFINE is indented or in column 1."""
import os, re
from ..plugins import Extractor
from .. import config as C

class CsdExtractor(Extractor):
    kind = 'cics_def'; name = 'cics_csd'
    def extract_all(self, repo, cfg, ctx):
        files, trans, progs, tdq = {}, {}, [], []
        for mod in cfg['modules']:
            for p in C.list_files(cfg, repo, mod, 'csd'):
                t = C.read(cfg, p); primary = mod.get('in_scope', False)
                for m in re.finditer(r'DEFINE FILE\((\w+)\)(.*?)(?=\n[ \t]*DEFINE |\Z)', t, re.S):
                    d = re.search(r'DSNAME\(([^)]+)\)', m.group(2))
                    if primary: files.setdefault(m.group(1), d.group(1) if d else None)
                for m in re.finditer(r'DEFINE TRANSACTION\((\w+)\)(.*?)(?=\n[ \t]*DEFINE |\Z)', t, re.S):
                    pg = re.search(r'PROGRAM\((\w+)\)', m.group(2)); de = re.search(r'DESCRIPTION\(([^)]*)\)', m.group(2))
                    rec = {'program': pg.group(1) if pg else None}
                    if primary: rec['description'] = de.group(1) if de else None
                    else: rec['module'] = mod['id']
                    trans[m.group(1)] = rec
                if primary:
                    progs += re.findall(r'DEFINE PROGRAM\((\w+)\)', t); tdq += re.findall(r'DEFINE TDQUEUE\((\w+)\)', t)
        return {'csd_files': files, 'csd_transactions': trans, 'csd_programs': progs, 'csd_tdqueues': tdq}
