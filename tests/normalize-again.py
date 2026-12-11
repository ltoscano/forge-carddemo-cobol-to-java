#!/usr/bin/env python3
"""Second rewrite of `given` for the programs the first rewrite did not fix (completion of step 7, decision PC5).

Usage: python3 tests/normalize-again.py <tests dir> <normalize template> <PROGRAM> [<PROGRAM> ...]

For each program: the problems that `scenarios.py check` reports in `given` (read from <tests>/scenario-check.json)
are appended to the prompt of the template as "Problems found by the check in your previous answer"; the prompt,
the answer and the log of the call are kept as normalize2-*; the call and the guard are those of `scenarios.py`
(imported, not changed): the answer is accepted only if every scenario is still there, in the same order, with
everything but `given` unchanged. The file before this call is kept as scenarios.before-normalize-2.json
(scenarios.before-normalize.json keeps the file before the first rewrite).

Why this is not `scenarios.py normalize` run again: that command selects only programs with keys the format does
not name (a program whose `given` has a named key in the wrong shape is skipped), writes its prompt from the template
(the appended problems would be lost) and replaces scenarios.before-normalize.json (the original would be lost).
"""
import concurrent.futures
import importlib.util
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location(
    'scenarios', os.path.join(HERE, '..', '.claude', 'skills', 'parity-tests-2-java', 'scripts', 'scenarios.py'))
sc = importlib.util.module_from_spec(spec)
spec.loader.exec_module(sc)


def given_problems(check, prog):
    """The lines of the check about `given` (or a scenario's shape), with the ids they name."""
    out = []
    for line in check['by_program'].get(prog, []):
        sid, _, msg = line.partition(': ')
        if msg.startswith('given') or 'must be' in msg:
            out.append((sid, line))
    return out


def again(out, template, prog):
    d = os.path.join(out, 'scenarios', prog)
    f = os.path.join(d, 'scenarios.json')
    check = json.load(open(os.path.join(out, 'scenario-check.json')))
    lines = given_problems(check, prog)
    if not lines:
        return prog, 'nothing to rewrite', 0, 0
    old = json.load(open(f))
    keys = sorted({k for s in old['scenarios'] for k in set(s.get('given') or {}) - sc.GIVEN})
    prompt = (open(template).read().replace('{{PROGRAM}}', prog).replace('{{FILE}}', f)
              .replace('{{COUNT}}', str(len({s for s, _ in lines})))
              .replace('{{KEYS}}', ', '.join(keys) or 'none, but some named keys are in the wrong shape (see the last section)'))
    prompt += ('\n\n## Problems found by the check in your previous answer\n\n'
               'Your previous rewrite (or the original file) still has these problems in `given`; fix them, with the same rules:\n\n'
               + '\n'.join(f'- {x}' for _, x in lines) + '\n')
    open(os.path.join(d, 'normalize2-prompt.md'), 'w').write(prompt)
    new, msg, tokens, secs = sc.call_codex(d, None, 'normalize2-')
    if new is None:
        return prog, msg, tokens, secs
    a, b = old.get('scenarios') or [], new.get('scenarios') or []
    keep = lambda s: {k: v for k, v in s.items() if k != 'given'}
    if [s.get('id') for s in a] != [s.get('id') for s in b]:
        return prog, 'FAILED (the answer does not hold the same scenarios in the same order): nothing changed', tokens, secs
    moved = [x.get('id') for x, y in zip(a, b) if keep(x) != keep(y)]
    if moved:
        return prog, f'FAILED (the answer changes more than `given` in {len(moved)} scenarios, e.g. {moved[0]}): nothing changed', tokens, secs
    os.replace(f, os.path.join(d, 'scenarios.before-normalize-2.json'))
    with open(f, 'w') as fh:
        fh.write(json.dumps(new, indent=1) + '\n')
    return prog, f'{len({s for s, _ in lines})} scenarios asked again, {len(sc.unnamed(new))} still with unnamed keys', tokens, secs


def main():
    out, template, progs = sys.argv[1], sys.argv[2], sys.argv[3:]
    tot = secs = bad = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as ex:
        for prog, res, tokens, s in ex.map(lambda p: again(out, template, p), progs):
            print(f'normalize-again: {prog}: {res}' + (f' ({tokens} tokens, {s} s)' if s else ''), flush=True)
            tot += tokens; secs += s; bad += res.startswith('FAILED')
    print(f'normalize-again: {len(progs)} programs, {bad} failed; {tot} tokens and {secs} s in all')
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main())
