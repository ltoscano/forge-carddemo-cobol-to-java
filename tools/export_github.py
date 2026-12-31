#!/usr/bin/env python3
"""Export the issues and pull requests of a GitHub repository as files, so that the record of the work can be
archived with the code (an archive keeps files, not issues).

  export_github.py --repo OWNER/NAME --out evidence/github

Needs the GitHub CLI (`gh`), authenticated. Writes one Markdown file per issue (`issues/<n>.md`) and per pull
request (`pulls/<n>.md`): title, state, labels, dates, body, comments; for a pull request also its branch, the
commit it was merged as, the result of its checks and the files it changed. `index.json` lists them all.
"""
import argparse, json, os, subprocess

ap = argparse.ArgumentParser()
ap.add_argument('--repo', required=True); ap.add_argument('--out', required=True)
a = ap.parse_args()


def gh(*args):
    return json.loads(subprocess.run(['gh', *args, '--repo', a.repo], stdout=subprocess.PIPE, check=True).stdout)


def head(d, kind):
    rows = [('State', d['state']), ('Labels', ', '.join(l['name'] for l in d['labels']) or '-'),
            ('Opened', d['createdAt']), ('Closed', d.get('closedAt') or '-')]
    if kind == 'pull':
        checks = sorted({f"{c.get('name') or c.get('context')}: {(c.get('conclusion') or c.get('state') or '').lower()}"
                         for c in d.get('statusCheckRollup') or []})
        rows += [('Branch', d['headRefName']), ('Merged', d.get('mergedAt') or '-'),
                 ('Merge commit (in the repository of origin)', (d.get('mergeCommit') or {}).get('oid') or '-'),
                 ('Checks at the last commit', '; '.join(checks) or '-'),
                 ('Changes', f"{d['changedFiles']} files, +{d['additions']} -{d['deletions']}")]
    return [f"# #{d['number']} {d['title']}", ''] + [f"- {k}: {v}" for k, v in rows] + ['']


def write(kind, d):
    out = head(d, kind) + [(d['body'] or '').replace('\r\n', '\n').rstrip(), '']
    if kind == 'pull' and d.get('files'):
        out += ['## Files changed', ''] + [f"- `{f['path']}` (+{f['additions']} -{f['deletions']})" for f in d['files']] + ['']
    for c in d.get('comments') or []:
        out += [f"## Comment, {c['createdAt']}", '', (c['body'] or '').replace('\r\n', '\n').rstrip(), '']
    os.makedirs(os.path.join(a.out, kind + 's'), exist_ok=True)
    open(os.path.join(a.out, kind + 's', f"{d['number']}.md"), 'w').write('\n'.join(out))
    return {'number': d['number'], 'kind': kind, 'title': d['title'], 'state': d['state'],
            'labels': [l['name'] for l in d['labels']], 'opened': d['createdAt'], 'closed': d.get('closedAt'),
            'merged': d.get('mergedAt')}


F_ISSUE = 'number,title,state,labels,createdAt,closedAt,body,comments'
F_PULL = F_ISSUE + ',headRefName,mergedAt,mergeCommit,statusCheckRollup,changedFiles,additions,deletions,files'
index = []
for n in sorted(x['number'] for x in gh('issue', 'list', '--state', 'all', '--limit', '100000', '--json', 'number')):
    index.append(write('issue', gh('issue', 'view', str(n), '--json', F_ISSUE)))
for n in sorted(x['number'] for x in gh('pr', 'list', '--state', 'all', '--limit', '100000', '--json', 'number')):
    index.append(write('pull', gh('pr', 'view', str(n), '--json', F_PULL)))
index.sort(key=lambda x: x['number'])
json.dump({'repository': a.repo, 'items': index}, open(os.path.join(a.out, 'index.json'), 'w'), indent=1)
print(f"export: {sum(1 for x in index if x['kind'] == 'issue')} issues, {sum(1 for x in index if x['kind'] == 'pull')} pull requests -> {a.out}")
