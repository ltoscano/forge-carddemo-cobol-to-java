---
name: implement-issue-2-java
description: Step 8 of the method (the steps are numbered 0 to 9) for a legacy migration to Java - take one issue of the migration queue and carry it to a pull request. Reads the issue, checks that what it depends on is merged, works on its own branch inside one module, translates the program (or implements the data access of the context) so that the parity tests that already exist turn green, without touching any test, recording or scenario, runs the acceptance command of the issue, and opens a pull request that closes it. Never merges. Use it whenever the user gives an issue number or id of the migration to implement, asks to translate a program of the legacy into the destination project, or to work the next ready issue.
---

# Implement one issue: from the queue to a pull request

## What this step is for

You are one of several agents, each on one issue. You do not see the others. What keeps the whole coherent
is not coordination between you: it is that each of you stays inside one issue and one module, and is judged
by tests none of you wrote. Your job is to make the tests of **your** issue green by translating what the
legacy does, and to stop where the issue stops.

The argument is the number of the issue on GitHub (or its unit id, as in `issues/published.json`). If none
is given, take the open issue labelled `ready` with the lowest number, and say which.

Deliverables: a branch, a pull request that says `Closes #<n>`, and `<branch>.metrics.json` at the root of
the branch (`issues/metrics/<unit id>.metrics.json`), all in the repository. Nothing else.

## Ground rules, and why

- **The legacy behaviour is the specification, oddities included.** A statement that can never run, a field
  that is never cleared, a message printed twice: the translation does the same. The decision log and the
  reports name several; the tests check them. Do not improve, do not make idempotent, do not reorder.
- **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`,
  `destination/parity-tests/`, `destination/conformance/`, `tools/`, `.claude/`, `.github/`. The checks refuse
  a pull request that touches them, and a green obtained that way is worth nothing.
- **One module.** Write only where rule 2 of the issue says: for a program or a data unit, its module and
  `destination/translated/<PROGRAM>`; not in the shared core, not in another context, not in the
  contracts. If you need something they lack, that is not yours to add: stop (see "When to stop"). A unit of
  the **shared core** is the exception the issue itself states: it writes in the shared core, and in the
  modules it names only to replace their local copies with what it moved; many units will build on it, so
  its acceptance command names translated programs that must stay green with no test changed. It provides
  what the programs use, as `issues/common.json` and the sources count it: if the issue asks for something
  no program uses, do not build it; say so in the pull request.
- **Do not write what another agent would also write.** Before writing anything that is not specific to your
  unit (a way to read a file, to fill a screen, to convert a value, that the next program would need too),
  look for it in the shared core and in your module, and use it. If it is missing, a local copy is not the
  answer: other agents are writing theirs at this moment, each with different choices. Stop (see "When to
  stop"). One exception, stated by the issue itself: a **pathfinder** is the first program of its family and
  works alone; for the pieces the issue names it writes them in its module, in classes of their own, and
  lists them, so that a shared unit can move them afterwards.
- **The rules of the stack are checked by machines**: amounts as `BigDecimal` with the scale of the picture,
  key comparisons through the shared core, another context only through its `api` package, no new
  technology. Run the conformance checks before you think you are done.
- **Expected values come from the tests, not from you.** Do not write a parity test, do not copy an expected
  value into the code to make a test pass, do not special-case a test's input. Unit tests of your own code
  are welcome; their expected values come from the source, with the line cited.
- **Nothing is claimed to work unless it ran, in a container**, on a clean checkout of your branch.
- **Every decision is recorded**: in the pull request (question, options, choice, source lines). You do not
  write in `decision-log.md`: it is a protected file; whoever merges copies your decisions into it.
- **You do not merge**, and you do not touch issues other than yours. You do not write in the diary or in
  any file of the folder where the session started: everything you write is in your clone.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock, take the issue

```bash
python3 tools/run_metrics.py start implement-issue-<n>
gh issue view <n> --json number,title,body,labels,state
```

As the **first action** of each numbered step, before its work, run
`python3 tools/run_metrics.py mark implement-issue-<n> "<k>/6 <what this step does>"` and say one line to the
user. If the issue is not open and `ready`, stop and say so. If a branch named as the unit exists already on
the remote (`git ls-remote --heads origin <unit id>`), look at the last comment of the issue: if a review says
the unit **may go on** (an agent stopped, what blocked it was corrected, the issue was relabelled `ready`),
you resume it: clone as below but `git switch <unit id>` instead of `-c`, then `git merge origin/main`, read
the comments of the issue and the note of the earlier run under `issues/metrics/`, and do only what is left;
keep the earlier metrics file and write yours as `issues/metrics/<unit id>-resumed.md`. With no such
comment, someone has the issue: stop. Otherwise take it, **in a
working copy of your own**: other agents may be working in this folder at the same time, and two agents in
one copy overwrite each other's branch and files.

```bash
gh issue edit <n> --remove-label ready --add-label in-progress
git clone --quiet "$(git remote get-url origin)" .agents/<unit id> && cd .agents/<unit id> && git switch -c <unit id>
git config user.name "$(git log -1 --format=%an origin/main)" && git config user.email "$(git log -1 --format=%ae origin/main)"
```

The last line gives your commits the author of the repository's own commits (a no-reply address): a clone
does not inherit it, and a push that carries a private address is refused. Never put any other address in a
commit.

`.agents/` is ignored by git. **From here on every command of this skill runs inside `.agents/<unit id>/`**,
and every file you write is under it. `tools/ci.sh` gives each working copy its own containers and volumes,
so your runs and another agent's do not meet. The clock commands (`run_metrics.py`) run in the folder where
the session started.

### 1. Check that you can start

Every issue under "Depends on" must be closed (`gh issue view <m> --json state`). Then check the base you
start from, without running it again yourself: the continuous integration ran the full checks on it.

```bash
gh run list --branch main --limit 1 --json status,conclusion,headSha     # completed and success
```

If the last run is still in progress, wait for it (`gh run watch`). If a dependency is open or `main` is not
green, stop (see "When to stop"): building on a broken base wastes the issue.

### 2. Read before writing

In this order: the issue; `destination/<module>/CONTEXT.md`; the contracts in
`destination/shared-core/.../program/`; the source of the program and **every copybook it copies**, whole;
its tests (`references/cases/<PROGRAM>/*/case.json` with `sysout.txt` and `result.json`, or
`tests/scenarios/<PROGRAM>/scenarios.json`); the rows of `decision-log.md` the issue lists; what earlier
translations in the same module look like, if any (follow their shape, do not invent another). For a data
unit: `data/tables.json`, `data/stores.json`, the record-file interfaces of the shared core, the `api`
package of the module, and the rows of the log on collation, key order, duplicates and units of work.

Say to the user, in a few lines, what the program does and what you expect to be hard.

### 3. Translate

One paragraph of the source at a time, keeping its names recognisable (a reader must be able to put the
COBOL and the Java side by side). Register the program by a file of its own, `src/main/resources/META-INF/carddemo/programs/<PROGRAM>` in your
module, whose one line is the name of the class (`Programs` of the shared core). Do not add a line to a
`META-INF/services` file: that file is shared by every program of the module, and another agent may be
translating a program of the same module at this moment. Data through the record-file interfaces of the shared core and the interfaces of other contexts,
never through SQL of your own on another context's tables. Where the tests rest on a reading (`not verified
by execution`), the source is still the authority: if you find a scenario wrong, see "When to stop"; do not
bend the code to it.

Build and run the tests of your program often, with the quick run: only your module and what it depends on,
then the parity tests and the gate for your program (about a minute, where the full run takes ten and grows
with every program translated):

```bash
tools/ci.sh --quick <module> <PROGRAM>
```

Read each failure as a statement about your translation first: compare with the source line by line before
suspecting the test. Scenarios the issue lists as impossible to set up stay red: they are not asked of you.

### 4. Prove it, from a clean state

Add the empty file `destination/translated/<PROGRAM>`. Commit everything; `git status` must be clean (so
that nothing uncommitted helps you). Then:

```bash
tools/ci.sh --quick <module> <PROGRAM>      # a program; it must end with "ci: QUICK OK"
python3 tools/protected_paths.py --base origin/main
```

Both must exit 0. Keep the last lines of each for the pull request. **The quick run is not the acceptance**:
it does not run the other modules, the proofs of the harnesses or the conformance checks. The acceptance
command of the issue is run in full by the checks of your pull request (step 6), and they decide; say in the
pull request that what you ran is the quick run. Run the full `tools/ci.sh` yourself only when the issue's
acceptance command is more than `tools/ci.sh <PROGRAM>` (a data unit, a shared unit, a unit added by
decision: run that command as written, once, at the end) or when the checks of the pull request fail and you
need to see why. For a **data unit** the acceptance
command is green before you start, so it proves nothing by itself: what proves your work is the integration
tests the issue asks for, against the real database, each expected value taken from the legacy definitions
or the sample data with the line cited, and each test shown failing once (change the expected value, see it
red, put it back). List them in the pull request. The unit is then judged by the first program of its
context that is translated on top of it.

### 5. Open the pull request

```bash
(cd <folder where the session started> && python3 tools/run_metrics.py finish implement-issue-<n> \
    --output .agents/<unit id>/issues/metrics/<unit id>.md)      # a short note of the work, written by you first
git add issues/metrics && git commit -m "Metrics of <unit id>" && git push -u origin <unit id>
gh pr create --title "<title of the issue>" --body-file .git/pr-body.md && gh issue edit <n> --remove-label in-progress --add-label in-review
gh pr view --json closingIssuesReferences,body      # it must close #<n> and no other, and the text must be yours
```

Write the description to `.git/pr-body.md` **inside your clone**, never to a file outside it (`/tmp`, the
folder where the session started): other agents are opening their pull requests at the same moment, and a
file with a common name outside the clones is overwritten by the last one who writes it. The same holds for
every scratch file you need: it lives in your clone.

(The metrics file is the one exception to "one module": it is the record of your own work.) The body says:
`Closes #<n>`; what was translated (files, lines of source, lines of Java); the last lines of the two
commands of step 4; tests that stay red and why (only those the issue excuses); every decision you took,
with options and source lines; **what you wrote that is not specific to your unit** (classes, with one line
each on why they could not come from the shared core), or "nothing"; what of the legacy behaviour surprised
you; duration and cost.

### 6. Hand over

Wait for the checks of the pull request (`gh pr checks --watch`): they are the full run, the one that
decides, and the first time everything outside your module is run with your change. If they fail, read the
log (`gh run view --log-failed`), fix on the same branch and wait again; if they fail for a reason outside
your module, say so in the pull request and stop. Tell the user: the issue,
the pull request, the state of the checks, what stays red and why, decisions taken, duration and cost. Do
not merge, do not take another issue.

## When to stop

Stop, comment on the issue with the facts, label it `needs-attention`, push what you have, and tell the user,
when:

- the source contradicts a test: give the lines of the source, the name of the test, and what each says;
- you are about to write something general that the shared core or your module lacks: say what, and which
  other units would need it;
- you need a change in the shared core, in a contract, in another context's `api`, or a table that does not
  exist: say what is missing and what in the source needs it;
- a dependency is not merged, or the checks are broken on `main`;
- you would have to touch a protected path to go on.

A stop with a precise comment is a result. A green obtained by going around one of these is not.
