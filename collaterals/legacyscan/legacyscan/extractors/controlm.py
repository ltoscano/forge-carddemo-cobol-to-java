"""Control-M scheduler extractor (XML): one entry per job instance, keyed '<folder>/<job>' because the same job
(for example a utility job) can be scheduled in several folders. Kept per instance: job name, member, folder,
input conditions, conditions added (SIGN="+") and deleted (SIGN="-") on completion, days, rerun limit."""
import re
from ..plugins import Extractor
from .. import config as C

def _attr(tag, name):
    m = re.search(r'\b' + name + r'="([^"]*)"', tag)
    return m.group(1) if m else None

class ControlMExtractor(Extractor):
    kind = 'scheduler'; name = 'controlm'
    def extract_all(self, repo, cfg, ctx):
        jobs = {}
        for mod in cfg['modules']:
            for p in C.list_files(cfg, repo, mod, 'scheduler'):
                if not p.endswith(tuple(cfg.get('scheduler', {}).get('controlm_extensions', ['controlm', 'xml']))): continue
                t = C.read(cfg, p)
                for m in re.finditer(r'(<JOB [^>]*>)(.*?)</JOB>', t, re.S):
                    tag, body = m.group(1), m.group(2)
                    job, folder = _attr(tag, 'JOBNAME'), _attr(tag, 'PARENT_FOLDER') or ''
                    jobs[f'{folder}/{job}'] = {'job': job, 'member': _attr(tag, 'MEMNAME'), 'folder': folder,
                                               'in': re.findall(r'<INCOND NAME="([^"]+)"', body),
                                               'out': re.findall(r'<OUTCOND NAME="([^"]+)"[^>]*SIGN="\+"', body),
                                               'out_deleted': re.findall(r'<OUTCOND NAME="([^"]+)"[^>]*SIGN="-"', body),
                                               'days': _attr(tag, 'DAYS'), 'max_rerun': _attr(tag, 'MAXRERUN')}
        return {'scheduler_jobs': jobs}
