#!/usr/bin/env python3
"""Agents started by the workflows of the orchestration session, by kind and by launch (paper, section 3.5).
Source: the meta.json files Claude Code keeps on the host under the session's subagents/workflows/wf_*/ folders.
They are NOT in the repository. Usage: python3 agents.py <folder "subagents" of the orchestration session>
"""
import json,glob,os,sys,collections,re
base=sys.argv[1]
def span(f):
    a=b=None
    for l in open(f):
        m=re.search(r'"timestamp":"([^"]+)"',l)
        if m:
            a=a or m.group(1); b=m.group(1)
    return a,b
runs=[]
tot=collections.Counter(); depth=collections.Counter()
for w in sorted(glob.glob(base+'/workflows/wf_*')):
    kinds=collections.Counter(); t0=t1=None
    for m in glob.glob(w+'/*.meta.json'):
        d=json.load(open(m)); desc=d.get('description','')
        k=desc.split()[0] if desc else '?'
        if k=='main' or k=='cost': k='service'
        kinds[k]+=1; depth[d.get('spawnDepth')]+=1
        a,b=span(m.replace('.meta.json','.jsonl'))
        if a: t0=min(t0,a) if t0 else a; t1=max(t1,b) if t1 else b
    runs.append((t0,os.path.basename(w),sum(kinds.values()),dict(kinds),t1))
    tot.update(kinds)
for r in sorted(runs): print(r[0][:16],r[4][11:16],r[1],r[2],r[3])
print('total',sum(tot.values()),dict(tot),'depth',dict(depth))
top=collections.Counter()
for m in glob.glob(base+'/*.meta.json'):
    d=json.load(open(m)); top[(d.get('agentType'),d.get('description','')[:40])]+=1
print('direct subagents of the orchestration session:',sum(top.values()))
for k,v in sorted(top.items(),key=lambda x:str(x)): print(' ',v,k)
