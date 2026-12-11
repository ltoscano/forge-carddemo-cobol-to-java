"""Interface of the extractors (plugin).

An extractor turns source files of a given type into 'facts' (JSON-serializable dicts) with a stable schema.
To add a language or a repo structure:
  1. create a class that inherits from Extractor and implements extract_all(repo, cfg, ctx) -> dict
  2. declare it in the config:   extractors: [{kind: program, module: my_package.my_module, class: MyExtractor}]
The built-in extractors are registered below. The 'kind' field decides where the facts end up:
  program   -> deps['programs'][NAME]      (schema: schemas/deps.md  section programs)
  jcl       -> deps['jcl'][NAME]
  cics_def  -> deps['csd_*']
  scheduler -> deps['scheduler']
"""
import importlib

class Extractor:
    kind = None                      # program | jcl | cics_def | scheduler | copybook
    name = 'base'
    def extract_all(self, repo, cfg, ctx):
        raise NotImplementedError

def load_extractors(cfg):
    from .extractors import cobol, jcl, cics_csd, controlm, copybooks
    builtin = [copybooks.CopybookExtractor(), cics_csd.CsdExtractor(), cobol.CobolExtractor(), jcl.JclExtractor(), controlm.ControlMExtractor()]
    byname = {e.name: e for e in builtin}
    for spec in cfg.get('extractors') or []:
        mod = importlib.import_module(spec['module'])
        inst = getattr(mod, spec['class'])()
        if spec.get('replace'): byname[spec['replace']] = inst
        else: byname[inst.name] = inst
    return list(byname.values())
