---
name: next-wave
description: Orchestration step of a migration worked by many agents - choose and open the next units of the migration queue. Reads the state of the queue, takes the units whose dependencies are merged (one per context), puts first what a family still lacks (a pathfinder, then the shared unit that follows it), keeps on hold what cannot be done yet with its reason, opens the issues, and tells the user which sessions to start. Use it whenever the user asks what to run next, to open more issues, to start the next wave or stage of the migration, or after a review has merged the units of the previous wave.
---

# Next wave: what the agents can take now

## What this step is for

Between two waves someone decides what is opened. If that is done by feel, two agents end up in the same
module, or ten agents write the same helper. This step applies the same rules every time, and leaves a
trace of what was opened and why.

Deliverables: issues labelled `ready`; `issues/decisions.json` and the regenerated plan when a shared unit, a
pathfinder or a hold was added; a row in `decision-log.md` for each such choice; `issues/waves/<n>.md` (what
was opened, what was held back and why) with its `.metrics.json`.

## Ground rules, and why

- **No two agents are led to write the same thing** (`CLAUDE.md`). For every family of units the order is
  fixed: a pathfinder alone, then the shared unit that moves into the shared core what it wrote, then the
  rest. A wave never opens two units of a family whose shared unit is not merged.
- **A context is not crowded.** Programs of one context may be worked at the same time, up to the number the
  run was given (`tools/queue.py next --per-context K`, default 1): each writes only files of its own, its
  registration included. A unit that is not a program (data access, a shared unit, an added unit) has its
  context to itself. `tools/queue.py` enforces both; do not force around it.
- **The size of a wave is a decision**, bounded by what the machine holds (each agent builds and runs
  containers; check `docker system df` and the free disk) and by what a review can absorb. Start small after
  any change of the method: the first wave after a change is a trial of that change.
- **Nothing is opened on a red `main`.**
- **Several sessions share this folder.** Commit only the files you wrote, by name (`git add <file> ...`,
  never `git add -A` or `git commit -a`), and `git pull --rebase` before every push: another session may have
  uncommitted work here, and a sweeping commit takes it under your message.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock, look at the queue

```bash
python3 tools/run_metrics.py start next-wave-<n>
python3 tools/queue.py status
gh run list --branch main --limit 1
```

If a unit is `in-review` or `stopped`, review it first (skill `review-unit`): what it found may change what
can be opened. If the last run of `main` is still in progress, wait for it (`gh run watch`): a colour not yet
known is not green. If `main` is not green, stop.

### 1. What the last wave taught

First the units that are `stopped`: for each, read the review of its stop (`issues/reviews/<unit id>.md`). If
what it waited for is merged since (a shared unit, a change of the method), comment "**May go on**: <what is
merged, what is left>" on its issue and relabel it `ready`: it counts among the units of this wave, and its
agent resumes on its branch. If it still waits, leave it and say for what.

Read the reviews of the last wave (`issues/reviews/`) and the pull requests of its pathfinders. For each
thing an agent reported as general and missing, or wrote locally as a pathfinder:

```bash
I=.claude/skills/issues-2-java
python3 $I/scripts/issues.py common --out issues        # who else needs it
```

- two units or more need it → a **shared unit** in `issues/decisions.json` (`module: shared-core`,
  `stage: 0`, `needed_by` or an explicit dependency for the units concerned, `also` for the modules whose
  local copies it replaces, an acceptance command naming the translated programs that must stay green; its
  scope taken from the inventory, never from a list written by hand). The units that need it wait through a
  **dependency** on it (`depends`), not a hold: the merge lifts a dependency by itself and the issue shows
  it, while a hold needs someone to remember it;
- a family that has no translated program yet → a **pathfinder** (`pathfinders`), chosen among the
  candidates of `issues/common.json` whose dependencies are closed: the one that uses most of what the family
  shares and is small enough for one run;
- an open question that blocks units, with nothing yet to depend on → a **hold** with the question, and the decision taken or put to a
  council as `CLAUDE.md` says.

Then regenerate, and update the issues that changed:

```bash
python3 $I/scripts/issues.py plan --out issues --decisions issues/decisions.json
python3 $I/scripts/issues.py render --out issues --template $I/references/issue-template.md
python3 $I/scripts/issues.py manifest --out issues --decisions issues/decisions.json --verify
python3 $I/scripts/issues.py publish --out issues --update
```

### 2. Choose

```bash
python3 tools/queue.py next
```

From what it offers take, in this order: shared units; pathfinders; units that others wait for (data units,
what a running application needs); then the rest in the order of the plan. Leave out a unit when its family
has an open pathfinder or shared unit. Decide the size of the wave and say why.

### 3. Open

```bash
python3 tools/queue.py open <unit id> ...
```

Commit and push `issues/` and `decision-log.md`.

### 4. Report

Write `issues/waves/<n>.md`: the units opened with their numbers, what stays on hold and why, what was added
to the decisions. Then:

```bash
python3 tools/run_metrics.py finish next-wave-<n> --output issues/waves/<n>.md
```

Tell the user the commands to start, one session per unit (`/implement-issue-2-java <number>`), and what
you expect to learn from this wave. Do not start the agents.
