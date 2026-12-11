---
name: program-cards
description: Step 1 of the method (the steps are numbered 0 to 9) for a legacy migration, after the pre-analysis. Analyses the legacy code in `legacy/` program by program and produces one card per program (how it starts, what it receives, what it produces, what it calls, which copybooks it includes, each fact with file and line), the dependency graph derived from the cards, and a table of data stores with their readers and writers. Extraction is done by scripts and reconciled against an independent census; a model only explains what extraction cannot resolve. Use it whenever the user asks for program cards, a program inventory with inputs and outputs, a dependency or call graph, a read/write matrix, "who uses which data", or the analysis step that follows `suggested-destination-stack.md`, and before any grouping of programs into bounded contexts.
---

# Program cards: one card per program, and the graph that follows

## What this step is for

Every later step works on programs: grouping them into contexts by the data they own, writing tests at
their terminals, writing the issue that says what to implement. All of them need the same facts about each
program: how it is started, what it reads, what it writes, whom it calls. This step collects those facts
once, in a card per program, so that the later steps read cards instead of rereading code.

The cards are **facts with evidence**, not descriptions. Grouping programs is a later step: do not propose
contexts here.

Deliverables, under `program-cards/` in the working directory:

| File | What it is |
| --- | --- |
| `cards/<PROGRAM>.json` and `.md` | the card, for scripts and for people (format: `references/card-format.md`) |
| `graph.json` | nodes and edges derived from the cards |
| `data-stores.md` | per data store: which programs write it, which only read it |
| `index.md` | one line per program |
| `REPORT.md` | four short sections: what was done, differences and how they were closed, what remains, commands; with `REPORT.md.metrics.json` |
| `reconciliation.json`, `accepted-differences.json` | the comparison with the independent census |
| `evidence/` | census, extracted facts, commands run |
| `notes/<PROGRAM>.md` | what a model added, kept apart from what was extracted |

## Ground rules, and why

- **`legacy/` is read-only.** It is what is being measured.
- **Scripts extract, models explain.** Everything a script can read (files, calls, commands, copybooks) comes
  from a script, so that a second run gives the same cards. A model writes only what no script sees: what a
  program is for, and what a variable-named target resolves to. Those texts live in `notes/` and are labelled
  in the card, so nobody mistakes an opinion for an extraction.
- **Two independent counts, or it is not known.** An extractor that reports 22 transactions is believed only
  if a different, simpler count also gives 22. The first run of this method found errors on both sides this
  way. Never make the two agree by editing a number: find which side is wrong, on the source.
- **A check must be able to fail.** Before trusting a green check, alter the cards and see it turn red.
- **Do not change the method's own tools.** `tools/` and the skills belong to the method. If one of them is
  wrong, record the defect in the report; the fix is made outside the run. The extractors in `collaterals/`
  are different: improving them is part of this step.
- **Everything written is in English**; talk to the user in their language.
- **Every decision is recorded, with its options.** When a choice between alternatives emerges, make it as
  an expert would, apply it, and add a row to `decision-log.md` (question, options considered, choice and
  reason with evidence, status *chosen*): see `CLAUDE.md`. Never leave a choice implicit, and never hand back
  a bare list of questions. The hand-over lists the ids of the decisions taken in the run.
- **Stay in this step.** No bounded contexts, no destination design, no Java.
- **Keep it light.** The cost of this step must grow with the number of programs only through scripts.
  Prefer one more rule in the extractor to a hundred notes; prefer the facts the next step needs to the
  facts that would be nice to have; do not add files, formats or checks beyond those listed here.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start program-cards
```

### Keeping the user informed, and the clock honest

As the **first action** of each numbered step, before its work:

```bash
python3 tools/run_metrics.py mark program-cards "<n>/9 <what this step does>"
```

and one line to the user: what starts, and what the previous step found, with a number in it. One mark per
command, never several together; a skipped step is marked with `--skipped "<reason>"`. The time between
marks becomes the duration of each step in the metrics file, so a mark placed after the work makes the
measurement wrong.

Also say a line before anything that takes more than about a minute, and before installing or downloading
anything (what, where, why). Python packages go in `.venv/`, never system-wide; anything else runs in a
container.

Create `program-cards/REPORT.md` at the start of step 1 from `references/report-template.md`, with every
section `*pending*`, and fill it as the run goes (section 1 from steps 1 to 4 and 6, section 2 in step 5,
section 3 in steps 7 and 8). The file on disk always shows how far the run has got.

### 1. Read what the previous step decided

Read `suggested-destination-stack.md`. If it does not exist, stop and tell the user to run the pre-analysis
first: this step depends on its decisions. Take from it:

- the **scope** (which modules are in), from its section on choices;
- the **extractors available** and their known defects, from its sections on collaterals and on tools to
  build: this is your list of things to fix;
- any open question that touches the analysis.

Write in section 1 of the report what you took, and anything in the document that the sources contradict.

### 2. Take the independent census

```bash
python3 tools/inventory.py legacy --out program-cards/evidence/inventory.json
```

This is the simple, separate count the extractor will be compared with. Do not reuse an older copy: the
script may have been corrected since.

### 3. Extract the facts

Use the extractor in `collaterals/` (the previous document says which one ran). Set it up so that it covers
the **whole scope**: write a configuration for this legacy under `program-cards/evidence/` rather than
editing a configuration shipped with the tool, and include every in-scope module and every directory that
holds sources. Run it and keep its output as `program-cards/evidence/facts/`.

The builder reads the facts in the schema described in `references/facts-schema.md`. If you use a different
extractor, write a small adapter that produces that schema, and keep the adapter under
`program-cards/evidence/`.

### 4. Build the cards and run the first check

```bash
S=.claude/skills/program-cards/scripts
python3 $S/build_cards.py --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --out program-cards --notes program-cards/notes
python3 $S/check_cards.py --cards program-cards --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --legacy legacy \
    --accepted program-cards/accepted-differences.json --out program-cards/reconciliation.json
```

The first check is expected to fail. Its failures are the work list of the next step: tell the user how many
there are, by kind.

### 5. Close the differences, one cause at a time

Group the failures by cause before touching anything: twenty differences on copybooks are usually one
extractor rule. For each cause, open the source at the lines involved and decide which side is wrong:

- **The extractor is wrong or incomplete** (it misses quoted `COPY` members, cuts a parameter, overwrites
  entries that share a name): fix it in `collaterals/`, add a test for the fix to the tool's own tests using
  a small synthetic input, not this application's files, so that the fix is carried to the next legacy, and
  rerun extraction, build and check. Also apply the known defects listed in the previous document, even if
  no check flags them.
- **The census is wrong**: do not edit `tools/`. Add the difference to
  `program-cards/accepted-differences.json` with a reason that names the defect and the source line that
  proves it, and list it in section 2 of the report as a defect of the method's tools.
- **Both are right and count different things** (the census counts files under a directory that is out of
  scope): accept the difference with the reason.

`accepted-differences.json` is a list of `{"check": ..., "key": ..., "reason": ...}`; `key` is a program name
or `"*"`. It is evidence that a reviewer will read: a reason such as "known difference" is not a reason. The
check also fails on accepted entries that are no longer needed, so remove them as fixes land.

Repeat until the check exits 0. Proportion matters: a cause that needs a new extractor (a hierarchical
database, for instance) is not fixed here; record on each affected card what is missing, accept the
difference with that reason, and list it in section 3 of the report. Never reach a green check by
accepting differences you have not understood.

### 6. Prove the check can fail

```bash
python3 $S/mutation_test.py --cards program-cards --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --legacy legacy \
    --accepted program-cards/accepted-differences.json
```

It deletes a card, adds a false one, moves and breaks evidence, breaks a graph edge, removes what a program
writes and adds a statement it does not contain, and requires the check to catch each. Put its last line in section 1 of the report. If an alteration is missed, say so: it is a
defect of the method's check, recorded in section 2, not something to work around.

### 7. Explain what extraction could not resolve

Model time is the part of this step that grows with the size of the legacy, so spend it only where a script
cannot do the work. Do **not** write a note for every program: write one only for a program whose card has
items in `unresolved`. A legacy with thousands of programs must not cost thousands of model readings.

For each such item, read the part of the source involved (not the whole program) and find the answer: the
literal a variable holds, the program a launcher starts from its parameter, the job that defines a dataset.
Write it in `program-cards/notes/<PROGRAM>.md`, with `path:line` for every statement:

```markdown
## Resolved by reading the source
- <the unresolved item, quoted>: <what it resolves to>, because <evidence path:line>.

## Still unknown
- <item>: what was looked for and not found.
```

If the same kind of item recurs in many programs, that is an extractor rule, not a note: go back to step 5,
fix it once, and let the script resolve all of them. Notes are for the exceptions that remain. With many
programs still to explain, split them into batches for subagents and check a sample of what comes back.
Then rebuild (the notes are merged into the cards) and rerun the check.

### 8. Look at the whole

Read `data-stores.md` and `index.md` as a reader who has to group these programs next. Note in section 3 of
the report, without proposing groups:

- data stores written by more than one program, and those written by programs of different families (online
  and batch);
- stores that appear under two names because a dataset was not resolved;
- programs that nothing starts, and programs that start nothing and touch no data;
- anything the cards cannot say yet that the grouping will need.

### 9. Finish the report, write the metrics, hand over

Complete the four sections. Before handing over, read the report as a sceptical reader:

- can every number be reproduced with a command in `evidence/commands.md`?
- is every accepted difference explained by something a reader can verify on the source?
- does every extractor fix have a test, and did the tool's tests pass after it?
- is everything a model wrote in `notes/`, and nothing a model wrote presented as extracted?
- are the cards rebuilt after the last change, and does the check pass on them as they are on disk?

There is no adversarial review in this step: the cards are checked mechanically against the sources and
against the independent census, and the steps that follow will read them critically.

Then, as the last command:

```bash
python3 tools/run_metrics.py finish program-cards --output program-cards/REPORT.md
```

Tell the user, briefly: how many cards, how many differences were found and how they were closed, what was
fixed in the extractors, what is still unresolved, and the duration and cost. Do not start the next step.
