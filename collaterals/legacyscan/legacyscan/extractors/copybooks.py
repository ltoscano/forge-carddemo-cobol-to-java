"""Copybook extractor: name->path index and fields (level, PIC, usage, redefines, occurs, line)."""
import os, re
from ..plugins import Extractor
from .. import config as C
from ..cobolutil import cobol_lines, parse_data_items

class CopybookExtractor(Extractor):
    kind = 'copybook'; name = 'copybook'
    def extract_all(self, repo, cfg, ctx):
        exts = set(cfg['cobol'].get('copybook_extensions', ['cpy']))
        cpy_path = {}
        for mod in cfg['modules']:
            for kind in ('copybook',):
                for p in C.list_files(cfg, repo, mod, kind, exts | {e.lower() for e in exts} | {e.upper() for e in exts}):
                    cpy_path.setdefault(os.path.splitext(os.path.basename(p))[0].upper(), p)
        fc = cfg['cobol']['fixed_format']
        books = {}
        for name, path in sorted(cpy_path.items()):
            lines = cobol_lines(C.read(cfg, path), fc['indicator_col'], fc['text_end_col'])
            recs, fields = parse_data_items(lines)
            for f_ in fields: f_.pop('value', None)
            books[name] = {'path': os.path.relpath(path, repo), 'records': recs, 'fields': fields}
        rec2cpy = {}
        for cname, cb in sorted(books.items()):
            for r in cb['records']: rec2cpy.setdefault(r, cname)
        ctx['cpy_path'] = cpy_path
        return {'copybooks': books, 'record_to_copybook': rec2cpy}
