# Rules of the method

This repository holds a method for migrating a legacy application, and one run of it. Do not write outside
this folder: what a step may use is in `legacy/` and `collaterals/`.

- `legacy/` is read-only. Never modify it.
- The method is run one step at a time; each step is a skill under `.claude/skills/`. Do the step that was
  asked and stop: the user reviews the result before the next one.
- **Everything written to disk is in English**: documents, skills, scripts and their comments, file names,
  commit messages, prompts for other agents, metrics and logs. This holds whatever language the user speaks in
  the session; reply to the user in their language, write in English. Quotations from the legacy sources
  stay as they are.
- Report what was actually run and observed; mark anything unverified as such.

## Every step reports its duration and cost

Whatever a skill of this method produces is accompanied by a JSON file with the duration of the work and
its cost: `<output>.metrics.json`, written by `tools/run_metrics.py`.

- First command of every skill: `python3 tools/run_metrics.py start <skill-name>`.
- Last command, once the output is final: `python3 tools/run_metrics.py finish <skill-name> --output <file>`
  (add `--external NAME:MODEL:TOKENS:SECONDS` for work done by an agent outside this session).
- As the **first action** of each key phase, before its work (never afterwards, never several marks together;
  a skipped phase is marked with `--skipped "<reason>"`): `python3 tools/run_metrics.py mark <skill-name> "<n>/<total> <phase>"`, and one
  line to the user saying what starts and what the previous phase found. The phases and their durations go
  into the metrics file; `.metrics/<skill-name>.progress.log` can be followed with `tail -f`.
- A skill that produces several files names its main deliverable as `--output` and lists the others in its
  hand-over.
- The file is produced by the tool, never written or edited by hand. If the tool cannot measure something
  it says so in the file; report that, do not fill the gap with an estimate.
- When writing a new skill for this method, include these two commands and say in its description of the
  outputs that the metrics file is one of them.

Prices are in `tools/pricing.json` (API list prices: an equivalent, not an invoice).

## Every skill says what it is doing, as it does it

A skill of this method never works in silence. The user must be able to tell at any moment what is
happening.

- At the start of each key phase: the `mark` command above and one line to the user (what starts, what the
  previous phase found, with a number in it).
- During a long phase (more than about a minute: a build, a download, a long run), a short line when it
  starts saying what is running and roughly how long it may take, and a line when it ends.
- **Before installing or downloading anything** (a package, a container image, a tool), say so first: what,
  where it goes, why it is needed, and how to remove it. Then do it, and report the outcome.
- Installations are never system-wide. A Python dependency goes into a virtual environment inside this
  folder (`.venv/`, git-ignored); anything else runs in a container. The host keeps needing only Docker, Git
  and Python 3. If something can only be installed system-wide, do not install it: report it and ask.
- Every installation is recorded with its exact command in the evidence of the step, so that the run can be
  repeated.
- When writing a new skill for this method, build these messages into its steps.

## Every decision is recorded, with its options

Nothing is decided silently. Whenever a choice between alternatives emerges, in a skill or between runs
(which tool, which rule, where a program belongs, what to do about a defect, what to leave out), it goes into
`decision-log.md` in this folder, as one row:

- the question, and **the options that were considered** (at least the one chosen and the one rejected);
- **the choice**, made by whoever is running the step: a skill does not hand back a list of open questions,
  it chooses as an expert would, applies the choice, and says why, citing evidence a reader can check
  (`path:line`, a command, a file of the step);
- who chose and the status: *chosen* (applied, waiting for the user's review), *approved*, *overturned by
  <id>*, or *open* when it truly cannot be chosen yet, saying what is missing.

The user reviews the choices at the end of the step and can overturn any of them; an overturned row is kept
and a new row is added. Where a step has its own decision file read by a script (for instance
`bounded-contexts/decisions.json`), the choice is written there too and the log names the file. Only what
cannot be undone or leaves this folder is asked before acting. Every hand-over lists the ids of the
decisions taken in the run.

### Who decides (instruction of the user, 2026-11-28)

The user has delegated the decisions: **the assistant, or the skill that is running, takes them**, and does
not send open questions back. This includes the questions a step leaves open for "the user" in its documents.
For a decision with wide consequences (it shapes several later steps, or it gives up part of the parity with
the legacy), it may first hold a **council with Codex**: Codex CLI, read-only sandbox, standard input closed,
given the question, the options and the proposed choice, and asked to contest them on the sources. The
prompt and Codex's full answer are kept in the folder of the step, and the row of the log says what Codex
objected and what was done about it. The council advises; the choice stays with the assistant, with its
reason. What matters is the trace: a decision that is not in `decision-log.md` has not been taken.

The user still decides what cannot be undone or leaves this folder, and can overturn any row at any time.

## The diary is always up to date

`diary-experiment-03.md` tells what happened, in the order it happened: every skill written or changed,
every run and its review, every fix to a tool, every piece of advice that changes what is run next, and what
is owed and not done yet. It is kept by the **orchestration session** only: a session that runs a skill
writes its own report, and a session that implements an issue writes only inside its clone (its record is
the pull request and its metrics note). An entry is written **before the reply is given**, not at the end of the day
(instruction of the user, 2026-11-29). Decisions go in `decision-log.md` and the diary names their ids; the
diary also says what was tried and what was not, and what was not measured.

## No two agents are led to write the same thing

When work is given to several agents that do not see each other, whatever two of them would need is written
**once, before them**, in a place both can use, and the issue of each says where it is. This is a property of
how the work is cut, not something agents are asked to coordinate.

- The step that cuts the work (the issues) looks for what several units need in common (an access pattern, a
  conversion, a way to answer a screen) and makes it a unit of its own, in the shared part, that the others
  depend on. A rule that forbids an agent to touch the shared part, without the shared part holding what it
  needs, forces every agent to write its own copy.
- An agent that is about to write something not specific to its unit looks for it first; if it is missing, it
  stops and says what is missing. It does not write a local copy.
- Every pull request lists what it wrote that is not specific to its unit, so that a repetition is seen at
  the first merge, not at the tenth.

## Several sessions write in this folder

The orchestration session, a review and the opening of a wave may run at the same time in this working copy
(agents that implement an issue work in their own clone). Each commits only the files it wrote, by name, never
with `git add -A` or `git commit -a`, and rebases on the remote before pushing.

## Keep the method light

The method has to work on systems with thousands of programs. Before adding a step, a file, a format or a
check, ask what it costs per program and who needs its output. Scripts do what grows with the size of the
legacy; a model is used for what a script cannot do, on the exceptions, not on every program. A skill that
needs more than a page of explanation to say what it produces is probably doing too much.
