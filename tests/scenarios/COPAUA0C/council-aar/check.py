#!/usr/bin/env python3
"""Check that only what decisions AAR2-AAR4 name has changed in the scenarios, against a base commit.

  check.py <base-ref>        (run from the root of the repository; exit 1 with the list of what is out of place)

- Every scenario of COPAUA0C, COPAUS0C, COPAUS1C and CBPAUP0C that the decisions do not name is unchanged, and the
  scenarios are the same ids in the same order. The scenario files of the other programs are unchanged.
- AAR2: the three named scenarios differ from the base only by PA-AUTH-STATUS and PA-ACCOUNT-STATUS removed from
  their expected PAUTSUM0 INSERT.
- AAR3 and AAR4: `id`, `label`, `when` and every key of `given` but `responses` are unchanged; only `purpose`, `then`,
  `evidence` and `given.responses` may differ. In `given.responses`, AAR3 may only exchange a forced FW and a forced
  spaces (and keeps at least one FW); AAR4 may only drop entries (the program no longer reaches them) and keeps the
  forced GP or DA.
- AAR4: the expected exit is the abend of the command interface: U1041 in batch, DH and the forced status online.
"""
import json
import subprocess
import sys

AAR2 = {"COPAUA0C": ["approve-account-boundary-and-insert-new-summary", "missing-customer-still-approves",
                     "negative-amount-is-approved"]}
AAR3 = {"COPAUA0C": ["existing-summary-wins-and-tc-is-rescheduled"],
        "COPAUS0C": ["caller-entry-with-five-rows-and-lookahead", "pf8-incoming-no-flag-despite-reposition-success",
                     "schedule-tc-terminates-and-retries"],
        "COPAUS1C": ["pf8-continues-after-selected-detail-not-found"]}
AAR4 = {"CBPAUP0C": ["summary-delete-fails-after-count-becomes-negative"],
        "COPAUS1C": ["unhandled-key-overwrites-read-error", "selected-detail-error-sends-twice",
                     "next-detail-error-sends-twice", "pf5-replacement-failure-rolls-back",
                     "pf5-read-errors-do-not-prevent-link", "pf8-shorter-error-retains-previous-suffix"],
        "COPAUA0C": ["summary-replace-fails-after-reply"]}
PROGRAMS = ("COPAUA0C", "COPAUS0C", "COPAUS1C", "CBPAUP0C")
FREE = ("purpose", "then", "evidence")


def named(table, program):
    return table.get(program, [])


def git(*args):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


def main(base):
    problems = []
    changed = git("diff", "--name-only", base, "--", "tests/scenarios").split()
    for f in changed:
        if f.endswith("/scenarios.json") and f.split("/")[2] not in PROGRAMS:
            problems.append(f"{f}: changed, and no decision names that program")
    counts = {"AAR2": 0, "AAR3": 0, "AAR4": 0}
    for p in PROGRAMS:
        f = f"tests/scenarios/{p}/scenarios.json"
        old = {s["id"]: s for s in json.loads(git("show", f"{base}:{f}"))["scenarios"]}
        new_list = json.load(open(f, encoding="utf-8"))["scenarios"]
        new = {s["id"]: s for s in new_list}
        if list(old) != [s["id"] for s in new_list]:
            problems.append(f"{p}: the ids or their order changed")
            continue
        for sid, n in new.items():
            o = old[sid]
            if sid in named(AAR2, p):
                want = json.loads(json.dumps(o))
                for c in want["then"]["data_changes"]:
                    if c.get("segment") == "PAUTSUM0" and c.get("operation") == "INSERT":
                        c["fields"].pop("PA-AUTH-STATUS", None)
                        c["fields"].pop("PA-ACCOUNT-STATUS", None)
                if n != want:
                    problems.append(f"{p} {sid}: AAR2 allows only the two fields removed from the PAUTSUM0 INSERT")
                counts["AAR2"] += n != o
            elif sid in named(AAR3, p) or sid in named(AAR4, p):
                rule = "AAR3" if sid in named(AAR3, p) else "AAR4"
                fixed = [k for k in n if k not in FREE + ("given",)] + [k for k in o if k not in n]
                for k in sorted(set(fixed)):
                    if n.get(k) != o.get(k):
                        problems.append(f"{p} {sid}: {k} changed, {rule} does not allow it")
                for k in set(n["given"]) | set(o["given"]):
                    if k != "responses" and n["given"].get(k) != o["given"].get(k):
                        problems.append(f"{p} {sid}: given.{k} changed, {rule} does not allow it")
                nr, orr = n["given"].get("responses", []), o["given"].get("responses", [])
                if rule == "AAR3":
                    same_shape = len(nr) == len(orr) and all(
                        a == b or ({**a, "response": None} == {**b, "response": None}
                                   and {a["response"], b["response"]} == {"FW", "  "}) for a, b in zip(nr, orr))
                    if not same_shape:
                        problems.append(f"{p} {sid}: given.responses: AAR3 allows only forced FW and spaces exchanged")
                    if not any(r.get("response") == "FW" for r in nr):
                        problems.append(f"{p} {sid}: given.responses: AAR3 keeps FW on one call, none left")
                else:
                    it = iter(orr)
                    if not all(any(a == b for b in it) for a in nr):
                        problems.append(f"{p} {sid}: given.responses: AAR4 allows only entries dropped")
                    forced = [r["response"] for r in nr if r.get("response") in ("GP", "DA")]
                    if len(forced) != 1:
                        problems.append(f"{p} {sid}: given.responses: the one forced GP or DA must stay")
                    else:
                        want = "U1041" if p == "CBPAUP0C" else "DH" + forced[0]
                        exit_ = n["then"].get("exit") or {}
                        if not (isinstance(exit_, dict) and exit_.get("kind") == "ABEND" and exit_.get("ABCODE") == want):
                            problems.append(f"{p} {sid}: then.exit: abend {want} expected, got {exit_}")
                counts[rule] += n != o
            elif n != o:
                problems.append(f"{p} {sid}: changed, and no decision names it")
    for p in problems:
        print("check: PROBLEM", p)
    print(f"check: changed against {base}: AAR2 {counts['AAR2']} of 3, AAR3 {counts['AAR3']} of 5, "
          f"AAR4 {counts['AAR4']} of 8; {len(problems)} problems")
    return 1 if problems or counts != {"AAR2": 3, "AAR3": 5, "AAR4": 8} else 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    sys.exit(main(sys.argv[1]))
