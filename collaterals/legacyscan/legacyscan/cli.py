"""CLI: python -m legacyscan <command> --repo R --config C --out O [--set nested.key=value ...]
Comandi: scan | partition | nondeterminism | test-groups | golden | characterize | all"""
import argparse, json, os, sys, yaml
from . import config as C

def _set(cfg, kv):
    for item in kv or []:
        k, v = item.split('=', 1); d = cfg; parts = k.split('.')
        for p in parts[:-1]: d = d.setdefault(p, {})
        d[parts[-1]] = yaml.safe_load(v)

def main(argv=None):
    ap = argparse.ArgumentParser(prog='legacyscan')
    ap.add_argument('command', choices=['scan', 'partition', 'nondeterminism', 'test-groups', 'golden', 'characterize', 'all'])
    ap.add_argument('--repo', required=True); ap.add_argument('--config', required=True); ap.add_argument('--out', required=True)
    ap.add_argument('--set', action='append', help='override config: nested.key=value (YAML)')
    ap.add_argument('--param', action='append', default=[], help='override partition parameters: NAME=value')
    ap.add_argument('--actual', help='characterize: directory/file with the output of the new system'); ap.add_argument('--golden-dir')
    a = ap.parse_args(argv)
    cfg = C.load(a.config); _set(cfg, a.set); repo = os.path.abspath(a.repo); out = os.path.abspath(a.out); os.makedirs(out, exist_ok=True)
    from . import graph, partition, nondeterminism, testgroups, golden, charrun
    if a.command in ('scan', 'all'): graph.run(repo, cfg, out); print('scan: ok ->', out)
    if a.command in ('partition', 'all'): partition.run(cfg, out, a.param)
    if a.command in ('nondeterminism', 'all'): nondeterminism.run(repo, cfg, out)
    if a.command in ('test-groups', 'all'): testgroups.run(repo, cfg, out)
    if a.command == 'golden': sys.exit(golden.run(repo, cfg, out))
    if a.command == 'characterize': sys.exit(charrun.run(cfg, a.golden_dir or out, a.actual))
if __name__ == '__main__': main()
