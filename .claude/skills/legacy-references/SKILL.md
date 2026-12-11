---
name: legacy-references
description: Step 5 of the method (the steps are numbered 0 to 9) for a legacy migration, after the data step. Records what the legacy batch programs actually do by running them - each program compiled and executed in the reference container on the data of the legacy, its output files, messages and exit status kept as the reference that tests and translations will be compared with - and measures what those runs cover. Writes legacy-coverage (what the cases made only of legacy data exercise) and missing-coverage (every statement they do not reach, with the test case constructed for it or the reason it is not covered, and every program that has no reference by execution). Use it whenever the user asks for references, golden outputs, an oracle, expected results recorded from the legacy, running the COBOL off the mainframe, coverage of the legacy by its sample data, or the step that precedes writing the tests.
---

# References: what the legacy does, recorded by running it

## What this step is for

A translated program is right when it does what the original does. This step establishes **what the
original does** without reading it as a specification: it runs each batch program on known inputs and keeps
what comes out. Later, tests are written against these recordings by someone who will not write the code.

Two kinds of case, kept apart on purpose:

- **legacy-data** cases use only data that comes from the legacy tree, unchanged: they show what the
  application does with the data its owners shipped;
- **constructed** cases use inputs written here, to reach what that data never reaches: a rejected
  transaction of a kind the samples do not contain, an empty file, a missing account.

What neither reaches is written down with its reason. Nothing is silently left out.

Deliverables, under `references/`:

| File | What it is |
| --- | --- |
| `plan.json` | every batch program: can it run off the mainframe, its files, what it needs |
| `cases/<PROGRAM>/<case>/` | `case.json`, inputs written for it (with the script that made them), `outputs/` in the legacy code page, `sysout.txt`, `result.json`, `coverage.json` |
| `stubs/` | stand-ins for routines that do not exist off the mainframe, each with its source and its limits |
| `legacy-coverage.md` / `.json` | what the legacy-data cases run, program by program, and the cases themselves |
| `missing-coverage.md` / `.json` | every statement they do not run: the constructed case that does, or the reason; programs with no reference by execution |
| `not-covered.json` | the reasons, written by you, read by the script |
| `REPORT.md` | four short sections (`references/report-template.md`), with `REPORT.md.metrics.json` |
| `decision-log.md` (root) | one row for every choice made in the run |

## Ground rules, and why

- **`legacy/` is read-only**; the outputs of the earlier steps are inputs. Programs are run as they are:
  never edit a source to make it compile or run. What stands in for the platform is a stub, a separate file.
- **A reference is an execution, or it is not a reference.** Expected values are never written from a
  reading of the code. Where a program cannot be run here, say so in `not-covered.json`: the later steps
  will label its tests `not verified by execution`.
- **The reference compiler is not the original platform.** Read the decisions of the log on compiler
  options, collation and code page before the first run, and name in the report every place where the run
  here may differ from the mainframe (order of keys that mix letters and digits, clock, abend codes, sort).
- **Legacy data first, constructed inputs second, reasons last.** A constructed case is preferred to a
  reason. A reason is for what no input can provoke (a device error, a status the runtime never returns).
- **Constructed inputs are reproducible.** They are made from legacy records by a small script kept in the
  case folder (which record, which fields changed, to what), never typed as bytes.
- **Every decision is recorded, with its options**: a stub, a clock, a volatile field, a program left
  without a reference. Row in `decision-log.md` (question, options, choice and reason with evidence, status
  *chosen*); see `CLAUDE.md`, including "Who decides". Never hand back a list of questions.
- **A check must be able to fail.** Show once that a changed input changes the recorded output.
- **Do not change the method's own tools** during the run: record the defect in the report.
- **Keep it light.** One case per job step for the legacy data, then only the cases the gaps ask for. No
  test framework, no Java: this step produces recordings.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start legacy-references
```

As the **first action** of each numbered step, before its work, run
`python3 tools/run_metrics.py mark legacy-references "<n>/7 <what this step does>"` (one mark per command; a
skipped step with `--skipped "<reason>"`) and say one line to the user: what starts, and what the previous
step found, with a number in it. Before building or pulling an image say what, where it goes and how to
remove it; record every such command in `references/commands.md`. Say a line before a long batch of runs,
with the number of cases. Create `references/REPORT.md` from the template, every section `*pending*`.

### 1. Check what you are standing on

```bash
python3 .claude/skills/data-2-java/scripts/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json \
    --cards program-cards --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json --verify
```

If it does not verify, or `data/` is missing, stop and say which step is missing. Read `decision-log.md`
(all of it) and `data/data-check.json`: note the files whose `key_order_same_in_ascii` is false. Build the
reference compiler image of `destination/` if it is not there, and note its name (`<image>` below).

### 2. Plan

```bash
R=.claude/skills/legacy-references/scripts/reference.py
python3 $R selftest --legacy legacy --stores data/stores.json --layouts data/layouts.json
python3 $R plan --legacy legacy --cards program-cards --stores data/stores.json --layouts data/layouts.json --out references
```

The self-test proves that translating the data for the run and back loses nothing. The plan says which
programs can run, and what each needs.

### 3. What stands between the programs and a run

For every point the plan prints, decide and record:

- **a routine that is not in the tree** (a language-environment service, a system routine): write a stub in
  `references/stubs/`, from the assembler source if the legacy has it, otherwise from the vendor's
  documentation, cited. A stub does the minimum the callers rely on and says in its header what it does not
  do. A routine that ends the program abnormally becomes a stub that prints the code and stops with a
  non-zero status: that status is then the expected one of the cases that reach it.
- **a file the script does not handle**: for variable-length records written by the program, the case may
  keep the file as the runtime writes it (`"as_is"`, with the reason: its bytes are not the platform's);
  for overlapping keys or anything else, decide whether a stub makes the run faithful; if not, the program
  has no reference and the reason goes in `not-covered.json` (`"lines": "all"`).
- **a program that cannot run here**: its reason is already in the plan; add nothing.
- **a keyed file whose order differs** between the legacy code page and the run (step 1), read in key order
  by a program: the run would see the records in another order. Decide per program: no reference, or a
  reference limited to data where the order is the same, stated in the case.

### 4. The cases made of legacy data

For every job step of the cards that runs an executable program, one case
`references/cases/<PROGRAM>/<name>/case.json` (format in the header of the script) with `"origin":
"legacy-data"`: each DD bound as the job binds it, to the sample of that dataset (`sample` in the plan) or
to the output of the case that produces it in the job chain (`{"case": ..., "output": ...}`). A dataset
with no sample and no producer is not invented: the case is not written and the program goes to step 5
with that reason. A program that receives the job's PARM gets it in the case (`"parm"`). **Feed a program
that computes as the job chain feeds it**: where the shipped sample of an input is empty of values (all
balances zero, no transactions), a case on it runs the statements and computes nothing; add the case that
takes that input from the output of the job that normally runs before (still legacy data), and say in the
report what each of the two shows. Fix the clock (`"env": {"COB_CURRENT_DATE": ...}`) for programs that read it, and say in
the report which date and why. Then:

```bash
python3 $R run --legacy legacy --layouts data/layouts.json --out references --image <image> --all
```

A case fails if it does not compile, ends with another status than expected, or two runs differ. Read each
failure before touching `case.json`: an unexpected status is a finding about the program or the stub, not
a number to copy. Bytes that legitimately change between runs are declared as `volatile` with the reason
(and a row in the log); everything else must be identical. Read the sysout of every case once: a run that
"passes" while printing an error is not a reference.

### 5. Coverage: what the legacy data does not reach

```bash
python3 $R coverage --legacy legacy --out references
```

Read `references/missing-coverage.md`. For each program, go through the gaps:

1. read the statements of the gap and what leads to them;
2. if an input can lead there, **construct the case**: `"origin": "constructed"`, a `purpose`, the `targets`
   (`path:lines`), inputs made by a script in the case folder from legacy records (`data/layouts.json`
   gives the offsets; keep the bytes of the other fields). One case may serve several gaps; a gap may need
   a chain of files. A script that starts from the outputs of another case is named in the case
   (`"prepare"`, with the cases it comes after), so that it is run again whenever they are. Run the case,
   read its sysout, check that it reached the target;
3. if no input can, write the reason in `references/not-covered.json`: by lines for one place, or once for
   a class of gaps that recurs in every program (`"*"` with a pattern on the first statement of the gap,
   for instance the handling of a failed read). A class reason is a decision: one row in the log.

Run `coverage` again. Repeat until it exits 0: every statement is run by legacy data, run by a constructed
case, or explained. The two files are generated: never edit them.

### 6. Prove that the recordings mean something

- change one byte of an input of one legacy-data case in a scratch copy, run it, and show that an output
  hash changes; say which case and which byte;
- for **every** program that computes, take one record and work the expected result out by hand from the
  source, then find it in the recorded output: an independent check that the run did what the code says,
  and that the case computes something (a result of zero from zero inputs proves nothing);
- list the verbs that appear in the compiler's list of statements but in no trace of any case (compare the
  `statements` and `verbs_traced` of the `coverage.json` files): if one is never traced anywhere, the gaps
  made of it are a limit of the measurement, and the report says so.

### 7. Finish the report, write the metrics, hand over

Complete the four sections. Read the report as a sceptical reader:

- is every batch program either recorded, or listed with the reason it is not?
- can a reader tell, for any statement, whether legacy data runs it, a constructed case runs it, or why not?
- is every stub, clock, volatile field and class reason a row of `decision-log.md`?
- is any expected value written by hand rather than recorded? Then it does not belong here.

Run all the cases once more with `--all`, then `coverage`, and put their last lines in the report. Then:

```bash
python3 tools/run_metrics.py finish legacy-references --output references/REPORT.md
```

Tell the user, briefly: programs recorded and not; cases of each kind; the share of statements run by
legacy data, by constructed cases, and explained; the differences from the mainframe to keep in mind; the
ids of the decisions taken; duration and cost. Do not start the next step.
