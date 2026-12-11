#!/usr/bin/env python3
"""Apply decisions AAR2-AAR4 to the scenario files (run from the root of the repository).

  apply.py aar2               remove PA-AUTH-STATUS and PA-ACCOUNT-STATUS from the expected PAUTSUM0 INSERT of the
                              three COPAUA0C scenarios AAR2 names, and nothing else
  apply.py answer <file.md>   put back in their files the scenarios of Codex's answer (the fenced json block of
                              <file.md>): each replaces the scenario of the same id, in its place; "program" is dropped

The files are written in the form they have (indent 1, UTF-8, final newline), so that the diff shows only what changed.
"""
import json
import re
import sys

PROGRAMS = ("COPAUA0C", "COPAUS0C", "COPAUS1C", "CBPAUP0C")
AAR2 = ("approve-account-boundary-and-insert-new-summary", "missing-customer-still-approves", "negative-amount-is-approved")
AAR2_FIELDS = ("PA-AUTH-STATUS", "PA-ACCOUNT-STATUS")


def path(program):
    return f"tests/scenarios/{program}/scenarios.json"


def load(program):
    with open(path(program), encoding="utf-8") as f:
        return json.load(f)


def save(program, data):
    with open(path(program), "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=1, ensure_ascii=False) + "\n")


def aar2():
    data = load("COPAUA0C")
    done = 0
    for s in data["scenarios"]:
        if s["id"] not in AAR2:
            continue
        inserts = [c for c in s["then"]["data_changes"]
                   if c.get("segment") == "PAUTSUM0" and c.get("operation") == "INSERT"]
        if len(inserts) != 1 or not all(f in inserts[0]["fields"] for f in AAR2_FIELDS):
            sys.exit(f"apply: {s['id']}: one PAUTSUM0 INSERT with both fields expected")
        for f in AAR2_FIELDS:
            del inserts[0]["fields"][f]
        done += 1
    if done != len(AAR2):
        sys.exit(f"apply: {done} of {len(AAR2)} AAR2 scenarios found")
    save("COPAUA0C", data)
    print(f"apply: AAR2: {done} scenarios of COPAUA0C, two fields removed from each")


def answer(md):
    text = open(md, encoding="utf-8").read()
    blocks = re.findall(r"```json\s*\n(.*?)\n```", text, re.S)
    if len(blocks) != 1:
        sys.exit(f"apply: {md}: {len(blocks)} fenced json blocks, one expected")
    restated = json.loads(blocks[0])["scenarios"]
    files = {p: load(p) for p in PROGRAMS}
    for r in restated:
        program = r.pop("program")
        sc = files[program]["scenarios"]
        at = [i for i, s in enumerate(sc) if s["id"] == r["id"]]
        if len(at) != 1:
            sys.exit(f"apply: {program} {r['id']}: {len(at)} scenarios with that id")
        sc[at[0]] = r
    for p, data in files.items():
        save(p, data)
    print(f"apply: {len(restated)} scenarios put back from {md}")


if __name__ == "__main__":
    if sys.argv[1:2] == ["aar2"]:
        aar2()
    elif sys.argv[1:2] == ["answer"] and len(sys.argv) == 3:
        answer(sys.argv[2])
    else:
        sys.exit(__doc__)
