---
name: review-unit
description: Orchestration step of a migration worked by many agents - review what an agent did on one issue of the migration queue and bring it to an end. For a pull request - check that the checks are green, that it stays inside its unit, that it says what it must, read what it wrote that is not specific to the unit, merge it, copy its decisions into the decision log. For an agent that stopped (issue labelled needs-attention) - read its comment, decide whether it found a defect of the method, a missing shared part or a wrong test, and say what must be done before the unit can go on. Use it whenever the user says an agent has finished or stopped, asks to check, review or merge a pull request or an issue of the migration, or says "check" while agents are working.
---

# Review one unit: from a pull request, or a stop, to a closed issue

## What this step is for

Agents work one issue each and never merge. Someone has to look at what each did, and that someone must do
the same thing every time, or the queue drifts. This step is that look: mechanical where it can be, a
judgement only where a script cannot make it. It writes no code of the product.

The argument is an issue number, or nothing: then review every unit `tools/queue.py status` shows as
`in-review` or `stopped`, pull requests first, in the order of the plan.

Deliverables: the pull request merged and the issue closed, or a comment on the issue saying what is owed;
rows in `decision-log.md`; `issues/reviews/<unit id>.md` (ten lines: what was checked, what was found, what
was done) with its `.metrics.json`.

## Ground rules, and why

- **The checks of the pull request are the only full run.** An agent works with the quick run of its module
  (`tools/ci.sh --quick`); nothing else has run the other modules, the proofs of the harnesses and the
  conformance checks with its change. Never merge on the agent's word or on a quick run.
- **Green checks are necessary, not sufficient.** The checks cannot see code written twice, a decision that
  gives up parity, or a test bent to pass. Those are what you read for.
- **Never fix an agent's code in the review.** If the pull request is wrong, say what and send it back
  (comment, label `needs-attention`). The one thing you may add to a branch is what a correction of the
  method made necessary (bring it up to date with `main`, add the file that lists the program as translated).
- **A stop is a finding.** An agent that stopped with a precise comment did its job. Do not look for a way
  around what it found; decide what the finding is.
- **A correction of the method goes through its own pull request**, labelled `method`, with a proof that can
  fail, and through `decision-log.md`. Do not make it here: describe it, and stop (see "When a stop needs a
  change of the method").
- **Merging cannot be undone cheaply.** Merge only what passed everything below. Never force, never delete a
  branch that is not merged.
- **Several sessions share this folder.** Commit only the files you wrote, by name (`git add <file> ...`,
  never `git add -A` or `git commit -a`), and `git pull --rebase` before every push: another session may have
  uncommitted work here, and a sweeping commit takes it under your message.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start review-unit-<n>
python3 tools/queue.py status
```

As the first action of each step: `python3 tools/run_metrics.py mark review-unit-<n> "<k>/5 <what>"` and one
line to the user.

### 1. The mechanical part

```bash
python3 tools/queue.py review <n>
```

It says whether there is a pull request, the state of its checks, whether it can be merged as it is, the
files outside the unit, what the description lacks, and what the agent says it wrote that is not specific.
If checks are still running, wait for them (`gh pr checks <pr> --watch`). If it reports no pull request and
the issue is `needs-attention`, go to step 4.

Anything `MISSING` that the agent can supply (a section of the description, the metrics file, a file outside
the unit to take out) goes back to the agent: comment on the pull request with the list, label the issue
`needs-attention`, stop. Do not supply it yourself.

### 2. What a script cannot see

Read the description of the pull request in full, and the diff where the description points. Look for:

- **Code that another unit would write too.** The agent's own list first; then the diff: a helper with
  nothing of the program in it, a conversion, a way to answer a screen or read a file. If it is there and
  the unit is not a pathfinder or a shared unit: it is a missing shared part (step 4, second case). If the
  unit *is* a pathfinder, that list is its product: keep it for the shared unit that follows.
- **Decisions that give up parity** (the legacy does X, the translation does Y) without saying so and
  saying what it costs. A stated one is a row for the log; an unstated one goes back.
- **Tests changed or special-cased**: an expected value copied into the code, a branch on a test's input.
- **A shared unit that builds what no program uses** (compare with `issues/common.json`).
- For a data or shared unit: the tests it added, each shown failing once, expected values with their source.

One doubt you cannot settle by reading is settled by running: clone the branch under `.agents/review-<unit>`,
`tools/ci.sh <PROGRAM>`.

### 3. Merge, and record

```bash
gh pr merge <pr> --merge --delete-branch
git pull && gh issue view <n> --json state
```

If another pull request was merged meanwhile and this one no longer merges: bring its branch up to date in a
clone (`git merge origin/main`; for `destination/lock/` regenerate with `./conformance/check.sh
--write-lock`, never by hand), push, wait for the checks again.

Copy **every decision** of the pull request into `decision-log.md`, in the section of the implementation
step, one row each with an id of the unit's own series, the options, the choice with its evidence, "agent of
#<n>, pull request #<pr>", status *chosen*. Add a row of your own for anything you decided in the review.
After the last pull request of a session, check `main`: `gh run list --branch main --limit 1`.

### 4. An agent that stopped

Read its comment on the issue and the branch it pushed. Verify the facts it gives (the lines of the source,
the test, the file of the harness): an agent can be wrong. Then decide which it is:

- **A defect of what judges it** (a test, a scenario, the harness, a check): count how many other units the
  same defect touches (`grep` the scenarios, the cases) before choosing between correcting one item and a
  rule for all of them.
- **A missing shared part**: something general the shared core lacks. Count the units that need it
  (`issues/common.json`). It becomes a shared unit, and the units that need it are put on hold until it is
  merged (`hold` and `needed_by` in `issues/decisions.json`; see the skill `next-wave`).
- **A dependency not merged, or `main` broken**: nothing to decide; say what to wait for.
- **The agent is wrong**: say why on the issue, with the evidence, relabel `ready`.

### When a stop needs a change of the method

Write on the issue what will change and why (the decision, with its options), record the row in
`decision-log.md`, and tell the user that a pull request labelled `method` is owed, with the proof it must
contain. If you are the session that maintains the method, make it: in a clone, with a test that fails
without the correction, tried with the stopped branch on top (`tools/ci.sh <PROGRAM>`), merged before the
unit is taken up again. Then, one of two: if nothing is left for the agent to do (the correction alone makes
its branch green), bring the branch up to date and open it as a pull request as it is; if work is left that
the correction made possible, comment on the issue "**May go on**: <what was corrected, what is left>",
relabel it `ready` (`gh issue edit <n> --remove-label needs-attention --add-label ready`), and the user starts
`/implement-issue-2-java <n>` again: the skill resumes on the existing branch.

### 5. Report

Write `issues/reviews/<unit id>.md`, then:

```bash
python3 tools/run_metrics.py finish review-unit-<n> --output issues/reviews/<unit id>.md
```

Tell the user: what was merged or why not; duration and cost of the agent's run (from its metrics file);
decisions copied (ids); what is owed; what `tools/queue.py next` now offers. Do not open the next units:
that is the skill `next-wave`.
