---
name: adversarial-review
description: Step 9 of the method (the steps are numbered 0 to 9), the last, for a legacy migration to Java - after the queue is empty, attack a sample of the translated programs. For each sampled program an agent that did not translate it makes deliberate breaks in the translation, one at a time, and checks that the tests of the program turn red; where the legacy can be run, it also invents inputs nobody thought of, runs them on the legacy and on the translation, and compares. Says how much the green of the migration is worth, on a sample, and lists what it found. Then draws the totals of time and cost of the whole migration. Use it whenever the user asks for the adversarial review, the final review, mutation testing of the translation, new inputs against the legacy, "step 9", or the totals of the migration.
---

# Adversarial review on a sample, and the totals

## What this step is for

Every program was translated until tests written **before** it turned green. That leaves two things unproven
(decision M75): the harnesses were shown able to fail, the tests of each program were not; and the tests say
nothing on inputs nobody thought of. This step measures both on a sample, by trying to defeat the tests. It
corrects nothing: what it finds becomes an issue.

It has two roles. The **run** (sections A to D) is done by the orchestration session. The **review of one
program** (sections 0 to 4) is done by one agent per sampled program, each in its own clone; an agent never
reviews a program it translated.

Deliverables: `adversarial-review/sample.json`, one folder `adversarial-review/<PROGRAM>/` per program
(`review.json`, `review.md`, its metrics file, the invented cases), `adversarial-review/REPORT.md` with its
metrics file, and `totals.md` with `totals.json`.

## Ground rules

- **A break is never committed.** It lives in the working copy for one run of the tests and is undone with
  `git checkout`. Before the last commit, `git status` shows only files under `adversarial-review/<PROGRAM>/`.
- **Nothing that judges is changed**, and nothing is corrected: not the translation, not a test, not a
  recording. A hole in the tests or a defect of the translation is a finding, with the evidence to repeat it.
- **You are trying to win.** A break the tests catch at once teaches little: put each break where you think
  the tests are thinnest, after reading what they cover.
- **A break must matter.** It changes what the program does on some input the source allows; say which
  input. A change in dead code, or one that cannot be told apart from the original, is not a break: discard
  it and make another.
- **The legacy decides, by execution, and only where it can run.** For a program that cannot be run off the
  mainframe no new input can be judged: that part is marked skipped, never replaced by a reading.
- Everything written is in English. Report what ran; what did not run is listed under `not_done`.

## The run

### A. Draw the sample

```bash
python3 tools/run_metrics.py start adversarial-review
python3 .claude/skills/adversarial-review/scripts/sample.py --root . --per-stratum 4 --out adversarial-review/sample.json
```

Two strata: programs with recordings (new inputs can be judged) and programs judged by scenarios only. In
each, the largest program and then the order of a seed, one context at a time. The size is a decision: record
it, with the share of the programs it covers. Commit the sample before any agent starts.

### B. One agent per program

`tools/workflows/adversarial-review.js`, with the programs of the sample: at most two agents at a time (each
builds and runs containers; with four, runs failed for want of database connections), on the model the translations were made with. Each follows sections 0 to 4 and
ends with a pull request it does not merge.

### C. Merge and report

For each pull request: the checks are green, it touches only `adversarial-review/<PROGRAM>/`, its
`review.json` is complete. Merge, attach the tokens of each agent to its metrics file (`run_metrics.py
attach`), then:

```bash
python3 .claude/skills/adversarial-review/scripts/report.py --root . --out adversarial-review/REPORT.md
```

The report gives, per program and in total: breaks caught and breaks that survived; invented cases equal and
different; the findings. Read every finding yourself before it counts: repeat a survived break or a
difference from its evidence. Each confirmed finding becomes an issue (label `finding`), with the evidence
and the command that shows it; create the label first, once (step 7 creates the labels of the queue, not this one):

```bash
gh label create finding --color b60205 --description "Found by the adversarial review: test hole, translation defect or reference doubt" --force
```

A difference between legacy and translation is a defect of the migration and is said so in the report's
first lines. Say what the sample does not show: it is a sample.

### D. The totals

```bash
python3 tools/totals.py --root . --out totals.md
python3 tools/run_metrics.py finish adversarial-review --output adversarial-review/REPORT.md
```

`totals.py` adds up every metrics file of the repository by step: duration, tokens, cost; and lists what has
no measure. It estimates nothing.

## The review of one program

### 0. Start the clock, take the program

```bash
python3 tools/run_metrics.py start adversarial-<PROGRAM>
git clone --quiet "$(git remote get-url origin)" .agents/adversarial-<PROGRAM> && cd .agents/adversarial-<PROGRAM> && git switch -c adversarial-<PROGRAM>
git config user.name "$(git log -1 --format=%an origin/main)" && git config user.email "$(git log -1 --format=%ae origin/main)"
```

From here on every command runs inside the clone, except the clock (`run_metrics.py`, in the folder where the
session started). As the first action of each numbered step: `python3 tools/run_metrics.py mark
adversarial-<PROGRAM> "<k>/4 <what>"`. Your row of `adversarial-review/sample.json` gives the module, the
source and the stratum.

### 1. Read, looking for where the tests are thin

The source and every copybook it copies; the translation (`destination/<module>`, the class named in
`src/main/resources/META-INF/carddemo/programs/<PROGRAM>`); its tests: `references/cases/<PROGRAM>/*/case.json`
with `coverage.json`, or `tests/scenarios/<PROGRAM>/scenarios.json` with `tests/scenario-coverage.json`;
`references/missing-coverage.md` and `tests/not-tested.json` for what is declared not covered. Write down
three places where a wrong translation would most likely pass.

Check the base once: `tools/ci.sh --quick <module> <PROGRAM>` must end with `ci: QUICK OK`. If it does not,
stop and say so.

### 2. Three breaks, one at a time

One of each kind, each where you expect to survive:

- **a decision**: a condition, a branch taken, the end of a loop, which paragraph runs next;
- **a value**: an arithmetic result, a rounding or truncation, a sign, the format or text of what is written
  or shown;
- **the data**: a key, an order, which record is read, written, rewritten or deleted, a status that is
  tested. For a program with no data of its own, a second value or decision in another paragraph.

For each: make the change, run `tools/ci.sh --quick <module> <PROGRAM>`, then `git checkout -- destination`.
**Caught** if the run fails and a test of this program is among the failures (name it). **Survived** if the
run is green: describe the test that is missing (the input, and what the source says must happen, with its
lines). A break that does not compile, or that fails only a unit test written by the translator and no parity
test, is recorded as such (`caught_by: unit test only`). Keep the diff of each break in `review.json`: the
output of `git diff -- destination` taken while the break is in place, which must touch the file the entry names.
A run that fails outside the tests of the program (a connection refused, a container that did not start) is not
a result: run it again.

### 3. Invented inputs (stratum `executed` only)

Otherwise mark the step with `--skipped "the legacy cannot be run"`.

Three to five cases that the recorded ones do not hold: the limits of a field (largest, zero, negative, a
sum that overflows its picture), an empty file and a file of one record, a key that is missing or repeated,
records out of order, a value the program does not expect. Build each as the constructed cases of
`references/` are built (a `make_inputs.py` that says which records and fields it changes, and a
`case.json`), in a copy of `references/` under `.scratch/` of your clone; record what the legacy does with
the command of `references/commands.md` (`reference.py run`, `--out` your copy; the image is on the host,
build nothing new). Then give the same case to the translation through the parity harness (it reads
`references/cases/` at run time: put the case there in your working copy, run `tools/ci.sh --quick <module>
<PROGRAM>`, take it away again).

**Same** if exit status, messages and every output file are equal outside the bytes the case declares
volatile. **Different**: first ask whether the legacy did something only this compiler does (a field never
initialised, a behaviour the standard leaves open, an abend the stub replaces): if so, `not_comparable`,
with the reason. Otherwise it is a defect of the translation: give the source lines, the bytes that differ
and the command that repeats it. Keep every case, equal or not, under
`adversarial-review/<PROGRAM>/cases/<case>/`: the script, `case.json`, the result and outputs of the legacy.

### 4. Write, and open the pull request

`adversarial-review/<PROGRAM>/review.json`:

```json
{"program": "", "stratum": "executed|read", "base": "<commit reviewed>",
 "breaks": [{"kind": "decision|value|data", "file": "", "line": 0, "what": "", "input_that_shows_it": "",
             "diff": "", "result": "caught|survived|caught_by_unit_test_only", "failed_test": "", "missing_test": ""}],
 "invented": [{"case": "", "what": "", "result": "same|different|not_comparable", "difference": "", "reason": ""}],
 "findings": [{"kind": "translation_defect|test_hole|reference_doubt", "summary": "", "evidence": "", "repeat": ""}],
 "not_done": [""]}
```

and `review.md`: ten lines a person reads (what was tried, what held, what did not).

```bash
git status --short            # only adversarial-review/<PROGRAM>/
(cd <folder where the session started> && python3 tools/run_metrics.py finish adversarial-<PROGRAM> \
    --output .agents/adversarial-<PROGRAM>/adversarial-review/<PROGRAM>/review.md)
git add adversarial-review/<PROGRAM> && git commit -m "Adversarial review of <PROGRAM>" && git push -u origin adversarial-<PROGRAM>
gh pr create --title "Adversarial review of <PROGRAM>" --body-file .git/pr-body.md
```

The body (written to `.git/pr-body.md` inside the clone) repeats `review.md` and closes no issue. Wait for
the checks (`gh pr checks --watch`; if after two minutes no check exists for the commit, say so instead of
waiting). Do not merge. Tell the user: breaks caught and survived, cases same and different, findings,
duration.
