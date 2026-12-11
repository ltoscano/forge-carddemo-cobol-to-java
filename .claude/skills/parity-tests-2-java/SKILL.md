---
name: parity-tests-2-java
description: Step 6 of the method (the steps are numbered 0 to 9) for a legacy migration to Java, after the references. Writes the tests the translation will have to pass, before any program is translated and by someone who will not translate it - for the programs that were run, one harness that replays every recorded reference case against the Java program and compares exit status, messages and output files byte for byte; for the programs that could not be run (online, database, queue programs), scenarios derived from the source by another model (Codex), checked mechanically against the legacy, measured by which paragraphs they reach, and labelled not verified by execution. Use it whenever the user asks for parity tests, acceptance tests of the migration, tests at the terminals, tests before implementation, test scenarios for the online or CICS programs, or the step that follows the references and precedes the issues.
---

# Parity tests: written before the code, by someone who will not write it

## What this step is for

The programs will be translated by agents working in parallel. Each needs a command that says, without
anyone's opinion, whether its program does what the original does. This step builds those commands **before**
the translation exists, so that the tests cannot be shaped around the code:

- for a program that was **run** (it has cases under `references/cases/`), the expected values are the
  recordings. Nothing is written by a model: one harness replays every case;
- for a program that **could not be run**, the expected values are read from the source by **another model
  than the one that will translate**, as declarative scenarios. They are a second reading, not an execution,
  and every one carries the label `not verified by execution`.

At the end every test is red, for one reason only: the program is not translated yet.

Deliverables:

| Where | What |
| --- | --- |
| `destination/parity-tests/` | the module: the two launch contracts, the harness of the reference cases, the harness of the scenarios |
| `tests/scenarios/<PROGRAM>/` | `prompt.md`, the other model's full answer and log, `scenarios.json`, `asked.json` |
| `tests/scenario-check.json` | the mechanical check of every scenario against the legacy |
| `tests/scenario-coverage.md` / `.json` | which paragraphs the scenarios reach, program by program |
| `tests/missing-scenarios.md` / `.json` | every paragraph no scenario reaches, with the reason; programs with no scenario |
| `tests/not-tested.json` | the reasons, written by you, read by the script |
| `tests/review.md` | the scenarios you checked against the source yourself, and what you found |
| `tests/REPORT.md` | four short sections (`references/report-template.md`), with `REPORT.md.metrics.json` |
| `decision-log.md` (root) | one row for every choice made in the run |

## Ground rules, and why

- **`legacy/` and the outputs of the earlier steps are read-only.** In particular `references/` is not
  touched: a recording that looks wrong is a finding for the report, not something to correct.
- **No expected value is written by you.** For reference cases they come from the files; for scenarios
  from the other model. You write harnesses, which compare. If you find a scenario wrong, you do not fix
  its values: you ask again, or you record the dispute (step 5).
- **No program is translated here**, not even "a small one to try the harness". The harness is proven with
  a stand-in that replays a recording (step 3), which is not a translation.
- **The contracts are narrow and are decisions.** The way a translated batch program is launched and the
  way an online program receives a key and answers are fixed here, for every agent that follows. Keep them
  to what the cases and scenarios need, build on the types of the shared core, record them in the log; for
  a choice with wide consequences hold a council (see `CLAUDE.md`, "Who decides").
- **The other model is read-only and gets files, not conclusions**: Codex command line, read-only sandbox,
  standard input closed, the prompt of the template. Its prompt, full answer and log are kept. Never
  paste your own reading of a program into its prompt.
- **A check must be able to fail.** Each harness is shown green on a faithful stand-in and red on a
  stand-in that differs by one byte or one field; the scenario check is shown failing on a planted error.
- **Every decision is recorded, with its options** (`decision-log.md`: question, options, choice and reason
  with evidence, status *chosen*). Never hand back a list of questions.
- **Nothing is claimed to work unless it ran, in a container.** The host needs Docker, Git, Python 3 and,
  for step 4 only, the Codex command line already signed in by the user.
- **Do not change the method's own tools** during the run: record the defect in the report.
- **Keep it light.** One harness per kind of test, driven by the files; no test class per program, no
  scenario language beyond the JSON of the script, no mocking framework.
- **Everything written is in English**; talk to the user in their language.

## Procedure

**If `tests/REPORT.md` already exists**, this is a completion run: do not start again. Go to "Completing an
earlier run" at the end of this page.

### 0. Start the clock

```bash
python3 tools/run_metrics.py start parity-tests-2-java
```

As the **first action** of each numbered step, before its work, run
`python3 tools/run_metrics.py mark parity-tests-2-java "<n>/8 <what this step does>"` (one mark per command;
a skipped step with `--skipped "<reason>"`) and say one line to the user: what starts, and what the previous
step found, with a number in it. Before a build, a download or the calls to the other model, say what will
run, roughly how long, and what it uses. Record every such command in `tests/commands.md`. Create
`tests/REPORT.md` from the template, every section `*pending*`.

### 1. Check what you are standing on

```bash
R=.claude/skills/legacy-references/scripts/reference.py
python3 $R coverage --legacy legacy --out references            # must exit 0
python3 .claude/skills/data-2-java/scripts/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json \
    --cards program-cards --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json --verify
```

If either fails, or `destination/` does not build, stop and say which step is missing. Read
`decision-log.md` (all of it), `references/REPORT.md` with its addendum (what the recordings are, their
volatile bytes, files kept as the runtime wrote them, differences from the original platform),
`data/REPORT.md` (loader, unloader, how irregular data is carried) and the `api` packages of `destination/`.
If `data/screens/` has no drawings, make them: `screens.py --legacy legacy --out data/screens.json --draw data/screens`.

### 2. The module and the two contracts

Add a module `parity-tests` to `destination/` through `foundation/stack.json` (`extra_modules`) and the
scaffold and check of the foundation's `modules.py`; refresh the vendored copy of the module check. Then
write, with the fewest types that do the job:

- **the launch contract of a batch program**: its name, the job parameter, the clock, standard input, and
  the binding of each DD name to where the destination keeps that data (a table of `data/tables.json`, or a
  sequential file); the result is the exit status, the lines written to the job log, and the state of the
  bound data afterwards;
- **the interaction contract of an online program**: what comes in (the conversation state, the key
  pressed, the map and the fields typed) and what goes out (the map and fields sent, the cursor, the
  transfer of control and what it carries, the changes to data), in the names of the legacy map, not of a
  future user interface;
- **how a test finds the implementation of a program by its legacy name**, and what it reports when there
  is none: `<PROGRAM> is not translated yet`, as a failure, never a skip.

These three are decisions with wide consequences: options, choice, log; the conformance checks of the
foundation must keep passing.

### 3. The harness of the reference cases

One test, parameterised over `references/cases/*/*/case.json`, read at run time (mount `references/` and
`legacy/` read-only). For each case: put the inputs where the launch contract binds them (keyed files
through the loader, from the same bytes the recording started from; a DD that is not among the inputs does
not exist), run the program through the contract with the case's parameter and clock, then compare with
the recording: exit status; job log, line by line; every output the recording marks as written by the
program, **byte for byte** in the legacy format (tables through the unloader), leaving out only the
`volatile` ranges of `result.json`; a file recorded `as_is` is compared as its case says (records, not
bytes), and you say how in the report.

Prove the harness before trusting it, with stand-ins kept in the test sources and never registered as
implementations: one that returns what a chosen recording holds (the test of that case is green), and the
same with one byte of one output changed, then one log line changed, then another exit status (red each
time, for that reason). Then run it for real: every case red with `not translated yet`.

### 4. Scenarios for what could not be run, from another model

```bash
T=.claude/skills/parity-tests-2-java
python3 $T/scripts/scenarios.py prompts --legacy legacy --cards program-cards --screens data/screens \
    --references references --template $T/references/prompt-template.md --out tests
python3 $T/scripts/scenarios.py ask --out tests --all            # eight programs at a time
python3 $T/scripts/scenarios.py check --legacy legacy --cards program-cards --screens-json data/screens.json \
    --stores data/stores.json --out tests
```

Tell the user first: one call to Codex per program (the first line of `prompts` says how many), about six
minutes and some tens of thousands of tokens each for a small program, more for a large one, eight in
parallel, on the user's own Codex account. Each call is a separate Codex session, so that every program
keeps its own prompt, answer and log: do not ask one session to hand the programs to agents of its own. If
calls fail for the limits of the account, run `ask` again (programs already answered are skipped) with a
lower `--parallel`, and say in the report which value held. Do not edit the template for this run; if a program needs a fact
the card lacks, add it under the facts of its `prompt.md` and say so in the report.

A program whose answer fails the check is asked again, **once**: append to its `prompt.md` a section
"Problems found by the check in your previous answer" with the lines of the check, delete its
`scenarios.json`, run `ask` for it. What still fails after the second answer is recorded (program, problem)
and the scenario concerned is listed in `tests/review.md` as unusable; do not repair it by hand. The other
model may add keys to `then` that the format does not name (attributes of a send, the bytes behind a hidden
field): keep them; whether the harness uses them is a decision of step 7. In `given` no other key is
allowed, because a starting state the harness cannot create makes the scenario useless; and `platform` is
one line of text for what no test can create, never a place for the answer of a command. The check reports
both, and the programs concerned are sent to the rewrite, in which the other model returns only the new
`given` of each scenario:

```bash
python3 $T/scripts/scenarios.py normalize --template $T/references/normalize-template.md --out tests --all
# conventions a program's scenarios state in prose (read every codex-answer.md for "omitted", "defaults to",
# "unless overridden"), on the commarea given, on the one entered with by a link and on the records of a store (`commarea`, `link` and `data` in the file):
# write each as tests/scenarios/<PROGRAM>/given-defaults.json, with the line it comes from, then
python3 $T/scripts/scenarios.py defaults --out tests --layouts data/layouts.json          # and --verify afterwards
```

Show the check failing once: in a scratch copy, change a field name and an evidence line of one scenario.

### 5. Read a sample yourself

The scenarios are one reading of the source. Take, for every program, the scenario with the most changes to
data (or, with none, the first by id), and one more for every ten: work its outcome out from the source
without looking at its `then`, and compare. Write each in `tests/review.md`: program, scenario, agrees or
not, and for a disagreement the lines that decide. A disagreement is not settled by you alone: ask the
other model again with the lines, as in step 4; if it holds its answer, the scenario stays, marked
`disputed` in `tests/review.md` with both readings, for whoever writes the issue of that program. Say in
the report how many you read and how many disagreed: that rate is what a reader will use to judge the rest.

### 6. What the scenarios do not reach

```bash
python3 $T/scripts/scenarios.py coverage --legacy legacy --cards program-cards --out tests
```

For every paragraph no scenario cites: if an outcome passes through it, ask the other model for scenarios
on those paragraphs (same rules); if none can (a paragraph that only formats a header, an abend routine
reached through a status no input causes), write the reason in `tests/not-tested.json`, by pattern on the
paragraph name, for one program or for all (`"*"`). A reason for all programs is a decision: one row in
the log. Repeat until the command exits 0. The two files are generated: never edit them.

### 7. The harness of the scenarios

One test, parameterised over `tests/scenarios/*/scenarios.json`, read at run time. For each scenario: set
up `given` (data through the loader's codec, from the legacy samples where the scenario names an existing
key; `after` by running the named scenario first through the same stand-in or program, and a row given after it changes only the fields it names of the record left there, decision M101; `screen` and `state`
through the contract; `responses` as faults injected where the contract meets the platform, which means the
contract must let a test say what a command answers: a decision, like the contracts themselves), apply `when` through the interaction contract (or the launch contract for a batch program: `when.parm` to its job parameter, `when.sysin` to its standard input, one card per line), and
compare everything `then` states, nothing it does not state. Field values are compared as the legacy holds
them (length and padding of the map field or of the copybook field); a commarea field given or expected as
`{"hex": ...}` is the bytes of the field, held as one cp037 character per byte (decision PS1R1). A LINK is never the
transfer of a reply: it happens inside the task, and a forced LINK answer is not performed (`Cics.link`, PS1R1). The name of every test carries the
label `not verified by execution`. Decide and record what is done with keys the format does not name.

Prove it as in step 3: a stand-in that answers one scenario as stated (green), then with one field
different, another target program, one data change missing (red each time). Then run it for real: every
scenario red with `not translated yet`.

### 8. From a clean state; report, metrics, hand over

Remove the build outputs and this project's containers and volumes; build, start, run the unit and
integration tests of the earlier steps (green), the conformance checks (green), and the two harnesses
(red, every test with `not translated yet` and nothing else). Put the commands and their last lines in
section 4 of the report, with the counts: cases, scenarios, tests red for the planned reason, tests red for
any other reason (must be 0).

Read the report as a sceptical reader:

- can anyone tell, for any program, which command will say that its translation is right, and whether that
  command rests on an execution or on a reading?
- is every scenario checked, and every unreached paragraph explained?
- is any expected value yours? Is any program translated? Then it does not belong here.
- is every contract and every reason for all programs a row of `decision-log.md`?

```bash
python3 tools/run_metrics.py finish parity-tests-2-java --output tests/REPORT.md \
    --external codex:<model>:<tokens>:<seconds>        # the totals printed by `ask`, both rounds
```

Tell the user, briefly: programs with tests resting on recordings and on readings; how many scenarios can
be run as written and how many depend on a condition of the platform; cases and scenarios;
how many scenarios you read yourself and how many disagreed; paragraphs reached and explained; the
contracts decided; the ids of the decisions; duration and cost, with the other model's tokens apart. Do not
start the next step.

## Completing an earlier run

When `tests/REPORT.md` exists, the scenarios and the harnesses are there; what changed since is in
`decision-log.md` and in the addendum of the report. Start the clock with the step name
`parity-tests-2-java-completion`, mark each step below, and write `tests/COMPLETION.md` (what was done,
the counts before and after, the commands) with its metrics file; if that file exists already, this is a
further completion: write `tests/COMPLETION-2.md` (then `-3`), and do only the steps that still have work
(say which were skipped and why). Leave `tests/REPORT.md` as it is, except for a last line that points to
the completions.

1. **Check** the scenarios with the current script (step 4's `check`): it now reports every `given` key the
   format does not name.
2. **Rewrite** the `given` of the programs concerned (`normalize --all`): tell the user first how many
   programs, that each is one call to the other model (two to three minutes), eight at a time. The other
   model returns only the new `given` of each scenario and the script puts it in place, so nothing else can
   change; the prompt carries the problems found. Run the check again. Run `normalize` once more for what is
   left; what still fails after that is recorded, not repaired by hand.
3. **Extend the contract and the harness** to `after`, `screen`, `state` and `responses` (step 7): options,
   choice, log, council if the consequences are wide. Prove each with a stand-in: green as stated, red when
   the injected response is ignored.
4. **Coverage** again (step 6), then the **clean-state run** (step 8), with the new count of scenarios that
   can be run, those that depend on the platform, and those still not runnable with the reason.

