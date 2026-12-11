---
name: issues-2-java
description: Step 7 of the method (the steps are numbered 0 to 9) for a legacy migration to Java, after the parity tests. Turns the migration into a queue of issues that many agents can work in a coordinated way - one unit of work per program and per context's data access, each with what to translate, where, what it depends on, the tests that already exist and the single command that says when it is done; plus the units no program covers (database tables left out, user interface, job chains, an end-to-end run) and a manifest in which every file of the legacy is covered by a unit, by an earlier output, or by an exclusion with its reason. Publishes the issues on GitHub in dependency order. Use it whenever the user asks for the issues, the backlog or work breakdown of the migration, a migration manifest, what is left to migrate, or to prepare the work for parallel agents, once the parity tests exist.
---

# Issues: the migration as a queue that agents can take from

## What this step is for

From here on the work is done by many agents, each on one issue, none seeing the others. That only works if
every issue is **self-sufficient** (what to do, from what, where), **bounded** (one module, no shared file),
**ordered** (it says what must be merged first) and **closed by a command**, not by an opinion. This step
writes those issues, and proves that together they cover the whole legacy.

It translates nothing and writes no test.

Deliverables:

| Where | What |
| --- | --- |
| `issues/plan.json` | every unit of work, in the order it can be done, with stage, context, dependencies, tests, acceptance command |
| `issues/decisions.json` | units added, exclusions and extra dependencies, each with its reason |
| `issues/manifest.json` | every file of `legacy/` and what covers it |
| `issues/common.json` | what several programs of a family have in common, and the pathfinder of each family |
| `issues/<id>.md` | the text of each issue |
| `issues/published.json` | the number each unit has on GitHub |
| `issues/REPORT.md` | four short sections (`references/report-template.md`), with `REPORT.md.metrics.json` |
| `decision-log.md` (root) | one row for every choice made in the run |

## Ground rules, and why

- **Everything produced by the earlier steps is read-only.** If a card, a context or a test looks wrong,
  that is a finding for the report.
- **The script plans; exceptions are decisions.** Units for programs and for the data access of each
  context follow fixed rules. What the rules cannot see (work no program covers, a file of the legacy that
  nothing translates, an order the cards do not show) you add in `issues/decisions.json`, with the reason,
  and record in `decision-log.md` (question, options, choice, evidence, status *chosen*; see `CLAUDE.md`).
  Never edit a generated file.
- **An issue is closed by a command.** For a program it is `tools/ci.sh <PROGRAM>`, which exists already.
  For a unit you add, name the command or the observable fact; "it works" is not one. If nothing can show
  that a unit is done, say what test is missing rather than inventing a criterion.
- **Nothing of the legacy is left out silently.** Every file is covered or excluded with a reason a reader
  can check. "Not needed" is not a reason; "documentation of the sample, no behaviour" is.
- **One context, one agent at a time.** The plan orders the units of a context; contexts of the same stage
  proceed in parallel. Do not design issues that need two agents in the same module at once.
- **Publishing leaves the folder.** Creating issues on GitHub is done only on the repository the user has
  set up for this, and only after saying how many will be created. Nothing else is pushed by this step
  except the files under `issues/`.
- **No two agents are led to write the same thing.** What several units need is a unit of its own, before
  them (see step 3 and `CLAUDE.md`).
- **Keep it light.** The issue says where the facts are, it does not copy them. No estimates, no priorities,
  no boards.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start issues-2-java
```

As the **first action** of each numbered step, before its work, run
`python3 tools/run_metrics.py mark issues-2-java "<n>/6 <what this step does>"` (one mark per command; a
skipped step with `--skipped "<reason>"`) and say one line to the user: what starts, and what the previous
step found, with a number in it. Create `issues/REPORT.md` from the template, every section `*pending*`.

### 1. Check what you are standing on

```bash
tools/ci.sh
```

It must end with `ci: OK` (tests and conformance green, parity tests red only for programs not translated).
If not, stop and say what is broken. Read `decision-log.md` (all of it), `tests/REPORT.md` with its
completions, `references/REPORT.md` and `data/REPORT.md`: what they list as not there is the raw material of
the units you will add. Check that the folder is a git repository with a remote (`git remote -v`,
`gh repo view`); if not, stop: the user sets that up.

### 2. Plan

```bash
I=.claude/skills/issues-2-java
python3 $I/scripts/issues.py plan --out issues --decisions issues/decisions.json
python3 $I/scripts/issues.py manifest --out issues --decisions issues/decisions.json
```

The manifest lists the files of the legacy that nothing covers, grouped by folder and extension.

```bash
python3 $I/scripts/issues.py common --out issues
```

`issues/common.json` says, for each family of programs, what two programs or more have in common: the
copybooks they copy, the platform commands and data operations they use, the paragraphs they carry (and how
many carry the same text), each with the programs concerned; and it proposes a **pathfinder** for the family:
the tested program that uses most of those things. This is how the shared units are found **before** any
agent starts, by counting, not by noticing a repetition afterwards. For each family with more than a few
programs the plan must hold, in this order: (1) the pathfinder, translated first and alone, free to write
locally what it needs; (2) a shared unit that moves what is general into the shared core, with the inventory
as its checklist and the pathfinder as its test; (3) everything else of the family, depending on (2). The
same holds for the data units (the first one is the pathfinder of the access to data). Only (1) is opened at
first. A pathfinder is named in the decisions (`"pathfinders": [{"unit": "prog-X", "for": "<what it is the
first to need>"}]`), and its issue then says what it may write locally.

### 3. Decide what the rules did not see

Go through the open files and through what the earlier reports list as missing, and for each choose, as an
expert would, one of:

- **a unit to add** (`units` in the decisions): the tables and data access of a database the data step left
  out; the user interface for the screens of the inventory; each job chain with its utility steps (what a
  sort, a copy or an index rebuild does, taken from the job, and the trigger that starts it, as the log
  decided); the edges to queues and file transfers; an end-to-end run from a clean start. A unit names its
  context (so that it has a place in the order), what it comes after, the legacy files it covers, and how
  one sees that it is done;
- **a shared unit, placed before the units that need it**, one per family, from `issues/common.json` and from
  what its pathfinder wrote: what two units would both have to write (how a keyed file is read and browsed on a table, how a screen
  is filled and answered, how a report line is laid out, how a date or an amount is converted). Whatever the
  shared core does not hold already becomes a unit in the shared core, with the units that need it depending
  on it, and their issues naming it under "From what". Agents may not touch the shared core: if what they
  need is not there, each writes its own copy, with its own choices. No issue of a kind is opened before the
  shared units of that kind are merged. In the decisions such a unit has `"module": "shared-core"`, `"stage": 0`,
  `"needed_by": {"kinds": [...], "families": [...]}` (every matching unit then depends on it) and, when it
  moves into the shared core code that modules already hold, `"also": [<those modules>]`. Its acceptance
  command names translated programs that must stay green, so that it is judged by something. **The text of a
  shared unit takes its scope from `issues/common.json`, never from a list written from memory**: say "what
  the inventory counts for this family" and name the file; do not enumerate verbs, commands or functions
  yourself. Whatever the unit is asked for it will build, used or not: in the first run of this method a
  list written by hand made an agent implement four file operations no program uses;
- **an exclusion** (`exclusions`): a file that carries no behaviour to migrate (documentation, diagrams,
  build and install jobs of the platform, a duplicate of data), with that reason;
- **a dependency** the cards do not show (`depends`).

Prefer few, well-bounded units to many small ones; a unit that would touch several modules is a sign that
it should be split by module. Rerun the two commands until `manifest` reports nothing open. Each unit added
and each kind of exclusion is a row in the log; for the user interface and for anything that shapes several
contexts, hold a council (see `CLAUDE.md`, "Who decides").

### 4. Write the issues, and read them as the agent that will take them

```bash
python3 $I/scripts/issues.py render --out issues --template $I/references/issue-template.md
python3 $I/scripts/issues.py manifest --out issues --decisions issues/decisions.json --verify
```

Read three issues in full, of different kinds (a batch program with recordings, an online program with
scenarios, a data unit), as someone who knows nothing but the issue and the repository: can you start? Is
any file it points to missing? Is anything it asks impossible with the rules it states? Fix through the
decisions or record the defect of the template; do not edit an issue by hand.

### 5. Publish

Tell the user how many issues will be created and on which repository. Commit and push `issues/`, then:

```bash
python3 $I/scripts/issues.py publish --out issues --dry-run
python3 $I/scripts/issues.py publish --out issues --ready <id> [--ready <id> ...]
```

(`publish --update` rewrites the title and text of issues published earlier when the plan or the template changed;
labels are left alone.) Every issue is created `blocked`; only the units the user asked to open are `ready`. Unless told otherwise,
open **a pilot, not a stage**: the data unit and the smallest program with recorded cases of one context of
the first stage, and the data unit and the smallest online program of another. Record which, and why, in
the log. Commit and push `issues/published.json`.

### 6. Report, metrics, hand over

Complete the four sections. Read the report as a sceptical reader: does every program have an issue and a
command? Is every file of the legacy accounted for? Could two agents collide on a file? Then:

```bash
python3 tools/run_metrics.py finish issues-2-java --output issues/REPORT.md
```

Tell the user, briefly: units by kind and by stage; what was added and what was excluded; which issues are
open for the pilot, with their numbers; what an agent must be told to take one (`/implement-issue-2-java
<number>`); the ids of the decisions; duration and cost. Do not start the next step.
