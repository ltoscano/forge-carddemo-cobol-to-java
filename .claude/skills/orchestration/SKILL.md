---
name: orchestration
description: Makes this session the orchestration session of a legacy migration run with the method (steps 0 to 9) - the one session that stays open from start to end, keeps the method sound and tells the person what to run next. It checks the starting material, reads from the repository which step is done and which comes next, tells the person which skill to type in a new session, reviews each run and corrects the method at its source, launches the loop of waves and the adversarial review, and keeps the diary and the decision log. It never runs a preparation step, never translates a unit and never changes a test to make a translation pass. Use it at the start of a migration, when the person says "orchestration", asks what to run next or where the migration stands, after a summary of a long session, or when the session that orchestrated is lost and a new one must take over.
---

# Orchestration: the one session that keeps the method

## What this skill is for

The method is run by many sessions that do not see each other: one per preparation step, one agent per unit of
work, the reviews, the openings of waves. One session must hold the whole: say what comes next, check what each
run delivered, and correct the method when a run shows a defect in it. That is this session.

Written after the CardDemo run (decision M126), from what the orchestration session of that run did: there the
role came from the conversation with the person, and the next step was known because the session had just
written it. This skill makes the role and the next step readable from the repository, so that a third party can
start it, and a new session can take over from a lost one.

Deliverables: none of its own. What it leaves is in `diary-experiment-03.md` (one entry before each reply that
changes something), in `decision-log.md`, and in the pull requests labelled `method` it opens.

## What this session does, and does not

| Does | Does not |
| --- | --- |
| checks the starting material and says what is missing | install anything system-wide, or set up GitHub for the person |
| tells the person the next skill, one at a time, and in which session | run a preparation step (0 to 7) itself |
| after each run, reads the report, the decisions and the metrics, reruns the check of the step, says whether the gate passes | translate a unit, or correct the code of another agent |
| corrects a defect of the method at its source (skill, script, test), through a pull request labelled `method` with its negative proof | change a test, a recording or a scenario to make a translation pass |
| launches the loop of waves (`tools/workflows/migration-loop.js`) and, when it stops, reads why | merge the units of a wave: the review agents do that |
| runs step 9 itself (`/adversarial-review`) and repeats every finding before it counts | count a finding it has not repeated |
| keeps the diary and the decision log | leave a decision unrecorded |

## Ground rules

- **The state is in the repository, never in this conversation.** Before every indication, run
  `scripts/state.py` and read the decision log. A long session is summarised automatically; after a summary,
  and at the start of each phase, read this skill again.
- **The person decides only what cannot be undone or leaves the repository** (`CLAUDE.md`, "Who decides"):
  approving the destination, the visibility of the repository, publishing, deleting data. Everything else this
  session decides, applies and records in `decision-log.md`, with the options and the reason. For a decision of
  wide consequence, hold a council with Codex first (read-only sandbox, standard input closed; prompt and answer
  kept with the step).
- **A correction of the judge travels alone.** A change to tests, recordings, scenarios, scripts or skills is a
  pull request labelled `method`, never mixed with a translation, with the run that shows the changed check
  failing on a planted defect.
- **Several sessions write in this folder.** Commit only the files you wrote, by name; `git pull --rebase` before
  every push.
- **Everything written is in English**; talk to the person in their language.
- **Measure.** This session lasts days, so it has no metrics file of its own: write its start time in the diary
  now, and at the end count it with `tools/totals.py --conversation <its transcript> --since <start>`. Every other
  session and agent measures itself.

## Procedure

Say one line to the person at the start of each part below: what starts, and what the previous part found.

### 0. The starting material, and where the migration stands

```bash
python3 .claude/skills/orchestration/scripts/state.py
```

It checks the starting material (the legacy read-only in `legacy/`, the twelve skills, the scripts, the
workflows and the checks, `CLAUDE.md`, a git remote, and on the host Docker, Python 3, `gh` and Codex signed in),
lists the steps 0 to 9 as done or to do, prints the check of the last step done, and says what comes next.

- If something is MISSING, tell the person what and how to provide it, and stop there.
- Otherwise run the printed check of the last step done (it is the command the next skill runs first: if it
  fails, the next skill would stop anyway). If it fails, the step is not done: say so, and find why before
  going on.
- Tell the person the next step in one sentence they can act on: "Open a new Claude Code session in this folder
  and type `/program-cards`." Add what it will produce and that it ends by itself.

### 1. Preparation, steps 0 to 7: one skill at a time

Each step is run by a production agent in a new session started by the person; never in this one. When the
person says it ended:

1. Read its report, the rows it added to `decision-log.md`, and its metrics file.
2. Run `state.py` again, and the check of the step it prints.
3. Tell the person one of three things:
   - **the gate passes**: what the step produced, with a number, and the next skill;
   - **a decision of the person is needed**: only for step 0 (approve `suggested-destination-stack.md`; when the
     person approves, write row S0 in `decision-log.md` with status **Approved** and their words) or for what
     cannot be undone;
   - **the method must be corrected**: what is wrong, where (`path:line`), the correction made at the source,
     and whether the step must be run again or only completed.

### 2. Step 8 by hand: the pilot and the first two waves

`state.py` says which: the pilot (no wave report in `issues/waves/` yet), or a wave by hand (fewer than two).
The person starts every session: `/implement-issue-2-java <n>` for each issue labelled `ready` (two at a time is
fine when they are in different contexts), then `/review-unit <n>`, then `/next-wave`. After each, read what the
skill did against what you would have done, and correct the orchestration skills (`review-unit`, `next-wave`)
before the loop relies on them.

### 3. Step 8 by the loop, from the third wave

Ask the person once before the first launch: the loop starts agents that spend without asking. Then launch it with
the Workflow tool of Claude Code:

```
script: tools/workflows/migration-loop.js
args:   {maxWaves: <n>, maxUnits: <units per wave>, perContext: <programs of one context at a time>, startedAt: <ISO time now>}
```

Size the wave by what the machine holds (`docker system df`, free disk): every implementing agent builds and runs
containers. Never two loops at once: they would start from the same `main` and want the same units. While it runs,
write only the diary.

When it stops, read its report and `issues/waves/<n>.md`, then:

- attach the agents' cost to their metrics files: `python3 tools/attach_wave.py --since <startedAt> --wave <first wave of the run>`;
- if a review asked for a change of the method, make it at the source as a `method` pull request (merging it is
  this session's job), then launch again;
- if programs lack scenarios, ask the verification agents for them through step 6
  (`.claude/skills/parity-tests-2-java/scripts/scenarios.py ask`), never write them yourself;
- if `main` is red, find why before anything else.

The queue is empty when `state.py` marks step 8 done.

### 4. Step 9: the adversarial review, run here

Run `/adversarial-review` in this session: it draws the sample, launches one agent per program
(`tools/workflows/adversarial-review.js`), and this session merges their pull requests, repeats every finding,
and turns each confirmed one into an issue labelled `finding`.

### 5. The end

When `state.py` marks every step done: run `tools/totals.py` with this session's transcript, then ask the person to
try the application from a clean clone (`docker compose up -d --build --wait` in `destination/`) and to read the
declared limits (`adversarial-review/declared-limits.md`). The migration ends with the person's word, not with
this session's.
