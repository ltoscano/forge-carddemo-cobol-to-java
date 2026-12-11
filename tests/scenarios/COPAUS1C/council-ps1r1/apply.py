#!/usr/bin/env python3
"""Decision PS1R1, part 2: the five PF5 scenarios of COPAUS1C restated by their author (Codex), applied by script
(run from the root of the repository).

  apply.py answer <file.md>   put back the scenarios of Codex's answer (its one fenced json block): each replaces the
                              scenario of the same id, in its place; "program" is dropped
  apply.py --check <git ref>  compare tests/scenarios/COPAUS1C/scenarios.json with that ref, and fail on any change
                              other than the restatement: in the five scenarios only `purpose`, `then.transfer` (now
                              RETURN TRANSID CPVD) and one item appended to `then.output_contains` (the LINK announced
                              once); every other scenario, and every other key, byte for byte the same

The file is written in the form it has (indent 1, UTF-8, final newline), so that the diff shows only what changed.
"""
import json
import re
import subprocess
import sys

FILE = "tests/scenarios/COPAUS1C/scenarios.json"
FIVE = ("pf5-report-fraud-commits-returned-record", "pf5-remove-confirmed-fraud", "pf5-rereports-removed-fraud-and-accepts-fw",
        "pf5-linked-application-failure", "pf5-link-platform-failure")
TRANSFER = {"kind": "RETURN", "transid": "CPVD"}
LINK = {"command": "LINK", "store": "COPAUS2C", "count": 1}


def dump(d):
    return json.dumps(d, indent=1, ensure_ascii=False) + "\n"


def answer(md):
    blocks = re.findall(r"```json\s*\n(.*?)\n```", open(md, encoding="utf-8").read(), re.S)
    if len(blocks) != 1:
        sys.exit(f"apply: {md}: {len(blocks)} fenced json blocks, one expected")
    restated = {s["id"]: {k: v for k, v in s.items() if k != "program"} for s in json.loads(blocks[0])["scenarios"]}
    if sorted(restated) != sorted(FIVE):
        sys.exit(f"apply: the answer restates {sorted(restated)}, not the five PF5 scenarios")
    data = json.load(open(FILE, encoding="utf-8"))
    data["scenarios"] = [restated.get(s["id"], s) for s in data["scenarios"]]
    open(FILE, "w", encoding="utf-8").write(dump(data))
    print(f"apply: {len(restated)} scenarios of COPAUS1C replaced")


def problems(old, new):
    out = []
    o = {s["id"]: s for s in old["scenarios"]}
    n = {s["id"]: s for s in new["scenarios"]}
    if list(o) != list(n):
        return ["the scenarios are not the same ids in the same order"]
    if {k: v for k, v in old.items() if k != "scenarios"} != {k: v for k, v in new.items() if k != "scenarios"}:
        out.append("a key of the file other than scenarios changed")
    for i, s in o.items():
        t = n[i]
        if i not in FIVE:
            if s != t:
                out.append(f"{i}: changed, and it is not one of the five")
            continue
        if list(s) != list(t):
            out.append(f"{i}: keys {list(s)} became {list(t)}")
        for k in s:
            if k not in ("purpose", "then") and s[k] != t.get(k):
                out.append(f"{i}: {k} changed")
        a, b = s["then"], t["then"]
        if b.get("transfer") != TRANSFER:
            out.append(f"{i}: then.transfer is {b.get('transfer')}, not {TRANSFER}")
        if b.get("output_contains") != (a.get("output_contains") or []) + [LINK]:
            out.append(f"{i}: then.output_contains is not the old list with {LINK} appended")
        for k in set(a) | set(b):
            if k not in ("transfer", "output_contains") and a.get(k) != b.get(k):
                out.append(f"{i}: then.{k} changed")
    return out


if __name__ == "__main__":
    if sys.argv[1:2] == ["answer"] and len(sys.argv) == 3:
        answer(sys.argv[2])
    elif sys.argv[1:2] == ["--check"] and len(sys.argv) == 3:
        old = json.loads(subprocess.check_output(["git", "show", f"{sys.argv[2]}:{FILE}"]))
        new = json.load(open(FILE, encoding="utf-8"))
        p = problems(old, new)
        changed = sum(1 for a, b in zip(old["scenarios"], new["scenarios"]) if a != b)
        print(f"check against {sys.argv[2]}: {changed} scenarios changed; " + ("; ".join(p) if p else "only the restatement of PS1R1"))
        sys.exit(1 if p or changed != len(FIVE) else 0)
    else:
        sys.exit(__doc__)
