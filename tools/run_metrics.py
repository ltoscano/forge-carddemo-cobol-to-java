#!/usr/bin/env python3
"""Duration and cost of one step of the method, written next to what the step produced.

  run_metrics.py start  <step>
  run_metrics.py mark   <step> "<phase label>" [--skipped "<reason>"]
  run_metrics.py finish <step> --output <file-produced> [--external NAME:MODEL:TOKENS[:SECONDS]]...
  run_metrics.py attach <file.metrics.json> --transcript <agent transcript .jsonl> [--transcript ...]
  run_metrics.py session-agents [--since <ISO time>] [--json]

`session-agents` lists every agent this session started (its transcripts, found from CLAUDE_CODE_SESSION_ID):
what it was started for, its model, when it was active, its requests and its cost; and their total. It is how a
loop of agents knows what it has spent, and how each agent's transcript is found for `attach`.

An agent started by a workflow shares its session with the session that launched it and with the other agents
of the run: counting "the session" between its start and its finish would count them all. Such an agent runs
`start`, `mark` and `finish` with RUN_METRICS_TOKENS=later in the environment: the file then holds its duration
and phases, and says that the tokens are still to be attached. After the run, whoever launched it runs `attach`
with the transcript of that agent alone: tokens and cost are computed from it and written into the file.

`mark` records that a phase of the step begins, and prints one progress line (elapsed time, phase). The
phases and how long each took end up in the metrics file, and in `.metrics/<step>.progress.log`, which can be
followed from another terminal with `tail -f`.

`start` records the time. `finish` writes `<file-produced>.metrics.json` with:
  - duration: start, end, seconds of wall-clock time (includes the time the user took to answer questions);
  - tokens per model, read from the Claude Code session transcript (main conversation and subagents)
    between start and finish: input, output, cache read, cache write (5 minutes and 1 hour), requests;
  - cost per model and total, in USD, computed with tools/pricing.json (API list prices: an equivalent, not
    an invoice); a component whose price is unknown is null and listed, never counted as zero;
  - external agents (for example a reviewer run with another CLI), as declared with --external: their
    tokens are reported, their cost is null unless their model is in pricing.json.

Limits, also written in the file: what happens after `finish` (the closing message) is not counted; tokens
come from the transcript the tool can find for this session, and if it finds none they are null with the
reason. Standard library only.
"""
import datetime
import glob
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
STATE = os.path.join(os.path.dirname(HERE), '.metrics')
MIN_PHASE_SECONDS = 5   # a phase shorter than this, not declared skipped, was almost certainly marked after the fact


def now():
    return datetime.datetime.now(datetime.timezone.utc)


def parse_ts(s):
    try:
        return datetime.datetime.fromisoformat(s.replace('Z', '+00:00'))
    except (ValueError, AttributeError):
        return None


def transcripts(session_id):
    base = os.path.expanduser('~/.claude/projects')
    main = sorted(glob.glob(os.path.join(base, '*', session_id + '.jsonl')))
    subs = sorted(glob.glob(os.path.join(base, '*', session_id, 'subagents', '*.jsonl')))
    return main, subs


def usage_between(files, t0, t1):
    """One entry per API message id (a message is written several times while it streams: keep the last)."""
    last = {}
    for f in files:
        try:
            fh = open(f, encoding='utf-8', errors='replace')
        except OSError:
            continue
        with fh:
            for line in fh:
                if '"usage"' not in line:
                    continue
                try:
                    d = json.loads(line)
                except ValueError:
                    continue
                m = d.get('message') or {}
                u = m.get('usage')
                ts = parse_ts(d.get('timestamp'))
                if d.get('type') != 'assistant' or not u or ts is None or not (t0 <= ts <= t1):
                    continue
                last[m.get('id') or d.get('uuid')] = (m.get('model') or 'unknown', u)
    per = {}
    for model, u in last.values():
        p = per.setdefault(model, {'requests': 0, 'input': 0, 'output': 0, 'cache_read': 0, 'cache_write_5m': 0, 'cache_write_1h': 0})
        cc = u.get('cache_creation') or {}
        w5, w1 = cc.get('ephemeral_5m_input_tokens'), cc.get('ephemeral_1h_input_tokens')
        if w5 is None and w1 is None:
            w5, w1 = u.get('cache_creation_input_tokens') or 0, 0
        p['requests'] += 1
        p['input'] += u.get('input_tokens') or 0
        p['output'] += u.get('output_tokens') or 0
        p['cache_read'] += u.get('cache_read_input_tokens') or 0
        p['cache_write_5m'] += w5 or 0
        p['cache_write_1h'] += w1 or 0
    return per


def cost_of(tokens, prices):
    """USD, or None with the list of components that have no price."""
    if prices is None:
        return None, ['model not in pricing.json']
    total, missing = 0.0, []
    for k in ('input', 'output', 'cache_read', 'cache_write_5m', 'cache_write_1h'):
        n = tokens.get(k, 0)
        if not n:
            continue
        if prices.get(k) is None:
            missing.append(k); continue
        total += n * prices[k] / 1e6
    return (None if missing else round(total, 4)), missing


def priced(models, pricing):
    total, unpriced = 0.0, []
    for model in sorted(models):
        prices = pricing['models'].get(model)
        c, missing = cost_of(models[model]['tokens'], prices)
        models[model]['cost_usd'] = c
        if prices and prices.get('cache_write_assumed'):
            models[model]['cache_write_price_assumed'] = True
        if c is None:
            unpriced.append(f'{model}: {", ".join(missing)}')
        else:
            total += c
    return total, unpriced


def attach(argv):
    """Tokens and cost of one agent, from its own transcript, into a metrics file written with RUN_METRICS_TOKENS=later."""
    dst = argv[2]
    files = [argv[i + 1] for i in range(len(argv) - 1) if argv[i] == '--transcript']
    res = json.load(open(dst))
    if not files or any(not os.path.exists(f) for f in files):
        sys.exit('attach: give --transcript <existing file> at least once')
    if res.get('models') and not res.get('tokens_not_measured'):
        sys.exit(f'attach: {dst} already holds measured tokens: not overwritten')
    far = datetime.timedelta(days=36500)
    tok = usage_between(files, now() - far, now() + far)
    if not tok:
        sys.exit(f'attach: no usage found in {files}')
    models = {m: {'tokens': t, 'by_scope': {'agent': t}} for m, t in tok.items()}
    pricing = json.load(open(os.path.join(HERE, 'pricing.json')))
    total, unpriced = priced(models, pricing)
    stamps = sorted(t for f in files for t in (parse_ts(json.loads(l).get('timestamp')) for l in open(f, errors='replace') if l.startswith('{') and '"timestamp"' in l) if t)
    res['models'] = {k: models[k] for k in sorted(models)}
    res['tokens_not_measured'] = None
    res['tokens_from'] = {'transcripts': [os.path.basename(f) for f in files], 'whole_agent': True,
                          'first_at': stamps[0].isoformat(timespec='seconds') if stamps else None,
                          'last_at': stamps[-1].isoformat(timespec='seconds') if stamps else None,
                          'seconds': round((stamps[-1] - stamps[0]).total_seconds(), 1) if stamps else None}
    res['cost'] = {'currency': 'USD', 'total_priced': round(total, 4), 'complete': not unpriced, 'not_priced': unpriced,
                   'pricing_checked_on': pricing.get('source_checked_on')}
    res.setdefault('limits', []).append('tokens are those of the whole transcript of the agent (attached after the run), not only those between start and finish; the duration is the one between start and finish')
    with open(dst, 'w') as f:
        f.write(json.dumps(res, indent=1) + '\n')
    print(f"metrics: attached to {dst}: cost {res['cost']['total_priced']} USD, {sum(t['requests'] for t in tok.values())} requests, agent active {res['tokens_from']['seconds']} s")
    return 0


def session_agents(argv):
    sid = os.environ.get('CLAUDE_CODE_SESSION_ID')
    if not sid:
        sys.exit('session-agents: CLAUDE_CODE_SESSION_ID is not set')
    since = parse_ts(argv[argv.index('--since') + 1]) if '--since' in argv else None
    pricing = json.load(open(os.path.join(HERE, 'pricing.json')))
    far = datetime.timedelta(days=36500)
    rows, total, unpriced_any = [], 0.0, False
    for f in sorted(glob.glob(os.path.join(os.path.expanduser('~/.claude/projects'), '*', sid, '**', 'agent-*.jsonl'), recursive=True)):
        stamps = sorted(t for t in (parse_ts(json.loads(l).get('timestamp')) for l in open(f, errors='replace') if l.startswith('{') and '"timestamp"' in l) if t)
        if not stamps or (since and stamps[0] < since):
            continue
        tok = usage_between([f], now() - far, now() + far)
        models = {m: {'tokens': t} for m, t in tok.items()}
        cost, unpriced = priced(models, pricing)
        meta = {}
        try:
            meta = json.load(open(f[:-len('.jsonl')] + '.meta.json'))
        except (OSError, ValueError):
            pass
        total += cost; unpriced_any = unpriced_any or bool(unpriced)
        rows.append({'transcript': f, 'for': meta.get('description') or meta.get('label') or '', 'models': sorted(tok),
                     'first_at': stamps[0].isoformat(timespec='seconds'), 'seconds': round((stamps[-1] - stamps[0]).total_seconds(), 1),
                     'requests': sum(t['requests'] for t in tok.values()), 'cost_usd': round(cost, 4), 'not_priced': unpriced})
    out = {'session_id': sid, 'since': since.isoformat(timespec='seconds') if since else None, 'agents': rows,
           'total_cost_usd': round(total, 4), 'complete': not unpriced_any}
    if '--json' in argv:
        print(json.dumps(out, indent=1))
    else:
        for r in rows:
            print(f"{r['first_at']}  {r['seconds']:8.1f} s  {r['cost_usd']:8.4f} USD  {','.join(r['models']):22}  {r['for'][:70]}")
        print(f"session-agents: {len(rows)} agents, {out['total_cost_usd']} USD" + ('' if out['complete'] else ' (some tokens have no price: the total is a lower bound)'))
    return 0


def main(argv):
    if len(argv) > 2 and argv[1] == 'attach':
        return attach(argv)
    if len(argv) > 1 and argv[1] == 'session-agents':
        return session_agents(argv)
    if len(argv) < 3 or argv[1] not in ('start', 'mark', 'finish'):
        print(__doc__); return 2
    cmd, step = argv[1], argv[2]
    os.makedirs(STATE, exist_ok=True)
    mark = os.path.join(STATE, step + '.start.json')
    sid = os.environ.get('CLAUDE_CODE_SESSION_ID')
    if cmd == 'start':
        json.dump({'step': step, 'started_at': now().isoformat(timespec='seconds'), 'session_id': sid}, open(mark, 'w'))
        open(os.path.join(STATE, step + '.progress.log'), 'w').close()
        print(f'metrics: {step} started'); return 0
    plog = os.path.join(STATE, step + '.progress.log')
    if cmd == 'mark':
        if len(argv) < 4 or not os.path.exists(mark):
            print('metrics: mark needs a label, after `start`', file=sys.stderr); return 1
        skipped = argv[argv.index('--skipped') + 1] if '--skipped' in argv and argv.index('--skipped') + 1 < len(argv) else None
        t0 = parse_ts(json.load(open(mark))['started_at']); t = now()
        el = int((t - t0).total_seconds())
        rows = [json.loads(l) for l in open(plog) if l.strip()] if os.path.exists(plog) else []
        row = {'at': t.isoformat(timespec='seconds'), 'phase': argv[3]}
        if skipped:
            row['skipped'] = skipped
        with open(plog, 'a') as f:
            f.write(json.dumps(row) + '\n')
        print(f'[{step}] +{el // 60:02d}:{el % 60:02d}  {argv[3]}' + (f'  (skipped: {skipped})' if skipped else ''))
        if rows and not rows[-1].get('skipped'):
            prev = (t - parse_ts(rows[-1]['at'])).total_seconds()
            if prev < MIN_PHASE_SECONDS:
                print(f'metrics: WARNING the previous phase "{rows[-1]["phase"]}" lasted {prev:.0f} s. A step is marked when it '
                      f'starts, before its work; marks added afterwards make the durations wrong. If that step was '
                      f'skipped, mark skipped steps with --skipped "<reason>".', file=sys.stderr)
        return 0
    if '--output' not in argv:
        print('metrics: finish needs --output <file-produced>', file=sys.stderr); return 2
    out = argv[argv.index('--output') + 1]
    if not os.path.exists(out):
        print(f'metrics: {out} does not exist: metrics accompany something that was produced', file=sys.stderr); return 1
    if not os.path.exists(mark):
        print(f'metrics: no start recorded for {step} (run `start` at the beginning of the step)', file=sys.stderr); return 1
    st = json.load(open(mark))
    t0, t1 = parse_ts(st['started_at']), now()
    pricing = json.load(open(os.path.join(HERE, 'pricing.json')))
    limits = ['wall-clock duration includes the time spent waiting for the user',
              'tokens spent after the finish command (the closing message) are not counted',
              'cost is an equivalent at API list prices (tools/pricing.json), not an invoice']
    models, tokens_note = {}, None
    sid = st.get('session_id') or sid
    if os.environ.get('RUN_METRICS_TOKENS') == 'later':
        tokens_note = 'run by an agent of a workflow: tokens and cost to be attached from its own transcript (run_metrics.py attach)'
    elif not sid:
        tokens_note = 'no session id available (CLAUDE_CODE_SESSION_ID not set): tokens not measured'
    else:
        mainf, subs = transcripts(sid)
        if not mainf:
            tokens_note = 'session transcript not found: tokens not measured'
        else:
            for scope, files in (('main', mainf), ('subagents', subs)):
                for model, tok in usage_between(files, t0, t1).items():
                    e = models.setdefault(model, {'tokens': {}, 'by_scope': {}})
                    e['by_scope'][scope] = tok
                    for k, v in tok.items():
                        e['tokens'][k] = e['tokens'].get(k, 0) + v
    total, unpriced = 0.0, []
    for model in sorted(models):
        prices = pricing['models'].get(model)
        c, missing = cost_of(models[model]['tokens'], prices)
        models[model]['cost_usd'] = c
        if prices and prices.get('cache_write_assumed'):
            models[model]['cache_write_price_assumed'] = True
        if c is None:
            unpriced.append(f'{model}: {", ".join(missing)}')
        else:
            total += c
    external = []
    i = 0
    while i < len(argv):
        if argv[i] == '--external' and i + 1 < len(argv):
            parts = argv[i + 1].split(':')
            name, model = parts[0], parts[1] if len(parts) > 1 else 'unknown'
            tok = int(parts[2]) if len(parts) > 2 and parts[2].isdigit() else None
            sec = float(parts[3]) if len(parts) > 3 else None
            external.append({'name': name, 'model': model, 'tokens_total': tok, 'seconds': sec, 'cost_usd': None,
                             'note': 'tokens as reported by the external tool; no price available: cost not computed'})
            unpriced.append(f'external {name} ({model})')
            i += 1
        i += 1
    if any(m.get('cache_write_price_assumed') for m in models.values()):
        limits.append('cache-write prices are assumed multipliers of the input price (see tools/pricing.json): verify before publishing')
    phases = []
    if os.path.exists(plog):
        rows = [json.loads(l) for l in open(plog) if l.strip()]
        for i, r in enumerate(rows):
            end = parse_ts(rows[i + 1]['at']) if i + 1 < len(rows) else t1
            sec = round((end - parse_ts(r['at'])).total_seconds(), 1)
            ph = {'phase': r['phase'], 'started_at': r['at'], 'seconds': sec}
            if r.get('skipped'):
                ph['skipped'] = r['skipped']
            elif sec < MIN_PHASE_SECONDS:
                ph['duration_unreliable'] = True
            phases.append(ph)
    if any(p.get('duration_unreliable') for p in phases):
        limits.append('some phases lasted under %d s without being declared skipped: they were probably marked after the work, so the per-phase durations are not reliable (the total is)' % MIN_PHASE_SECONDS)
    res = {
        'step': step, 'output': os.path.relpath(out),
        'duration': {'started_at': st['started_at'], 'finished_at': t1.isoformat(timespec='seconds'),
                     'seconds': round((t1 - t0).total_seconds(), 1)},
        'phases': phases,
        'session_id': sid,
        'models': {k: models[k] for k in sorted(models)},
        'tokens_not_measured': tokens_note,
        'external_agents': external,
        'cost': {'currency': 'USD', 'total_priced': round(total, 4) if models else None,
                 'complete': bool(models) and not unpriced, 'not_priced': unpriced,
                 'pricing_checked_on': pricing.get('source_checked_on')},
        'limits': limits,
    }
    dst = out + '.metrics.json'
    with open(dst, 'w') as f:
        f.write(json.dumps(res, indent=1) + '\n')
    c = res['cost']
    print(f"metrics: {step} {res['duration']['seconds']} s; cost {c['total_priced']} USD"
          f"{'' if c['complete'] else ' (incomplete: ' + '; '.join(unpriced or [tokens_note or '']) + ')'} -> {dst}")
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
