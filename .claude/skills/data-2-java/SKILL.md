---
name: data-2-java
description: Step 4 of the method (the steps are numbered 0 to 9) for a legacy migration to Java, after the foundation. Turns the data of the legacy into something the destination can load, compare and give back - the record layouts of every copybook and program record (offsets, lengths, storage), the list of data stores with keys, layout and sample data, the inventory of the screens, the tables of the keyed files as a database migration, and a loader that fills the tables from the legacy files and gives the files back byte for byte. Use it whenever the user asks for record layouts, copybook parsing, the data model or schema of the destination, loading the legacy or EBCDIC data, a round trip of the data, the BMS or screen field inventory, or the step that follows the foundation and precedes recording references and writing tests.
---

# Data: layouts, stores, tables and a loader that gives the bytes back

## What this step is for

Every later step needs to read a legacy record: the reference runs to translate files without breaking
packed fields, the tests to compare a result field by field, the programs to be translated against real
tables. This step answers once, with scripts, **where every field is and how it is stored**, **which files
exist with which keys and which sample data**, and gives the destination its tables and one loader. The
proof is a round trip: legacy file, to table, back to file, identical byte for byte.

It writes **no business logic** and designs nothing: tables mirror the records by a fixed rule.

Deliverables:

| Where | What |
| --- | --- |
| `data/layouts.json` | every record of every copybook and program: fields, offsets, lengths, storage, redefinitions |
| `data/stores.json` | every data entity of the contexts: record length, keys, layout, sample data, what is open |
| `data/decisions.json` | what was decided about a store (layout, sample, discriminator, table, column), each with its reason |
| `data/data-check.json` | every sample decoded with its layout: counts, invalid values, key order |
| `data/screens.json`, `data/screens/` | every field of every screen map: position, length, attributes; and every map drawn as its screen |
| `data/tables.json` | for every table, the column of each field: what drives the loader |
| `destination/loader/` | the migration with the tables (generated), the loader and unloader, their tests |
| `data/REPORT.md` | four short sections (`references/report-template.md`), with `REPORT.md.metrics.json` |
| `decision-log.md` | one row for every choice made in the run |

## Ground rules, and why

- **`legacy/` is read-only**, and the outputs of the earlier steps are inputs: do not edit them.
- **Scripts produce, you decide the exceptions.** The four scripts do what grows with the number of records
  and files. They never guess: what they cannot derive they list as *open*. You close each open point with
  an entry in `data/decisions.json` (with `path:line` in the reason) and a row in `decision-log.md`, then
  run the script again. Never edit a generated file.
- **Every decision is recorded, with its options** (question, options considered, choice and reason with
  evidence, status *chosen*): see `CLAUDE.md`, including "Who decides". Never hand back a list of questions.
- **The legacy data is the truth, in its own code page.** The sample files are read as bytes. Nothing here
  assumes a code page except where a character becomes text in a table, and there the code page is the one
  the log decided.
- **A check must be able to fail.** The data check, the comparison with the compiler and the round trip are
  each shown failing once on a planted defect, in a scratch copy, never in `legacy/`.
- **Nothing is claimed to work unless it ran, in a container.** The host needs Docker, Git and Python 3.
- **Do not change the method's own tools** (`tools/`, the scripts of the skills) during the run: record the
  defect in the report. What is under `destination/` is the product and is yours to write.
- **Keep it light.** One loader for all files, driven by `tables.json`: no class per file, no mapping
  library, nothing for a file no program uses.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start data-2-java
```

As the **first action** of each numbered step, before its work, run
`python3 tools/run_metrics.py mark data-2-java "<n>/8 <what this step does>"` (one mark per command; a
skipped step with `--skipped "<reason>"`) and say one line to the user: what starts, and what the previous
step found, with a number in it. Before the first build or pull, say what will be downloaded or built,
where it goes and how to remove it; record every such command in `data/commands.md`. Never run a global
Docker command. Create `data/REPORT.md` from the template, every section `*pending*`, and fill it as you go.

### 1. Check what you are standing on

Read `decision-log.md` (all of it: the rows on code page, collation, order of duplicates and hierarchical
data shape this step), `foundation/REPORT.md` and `destination/shared-core` (the codec you will use). Then:

```bash
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json --verify
```

If the contexts do not verify or `destination/` does not exist, stop and say which step is missing.

### 2. Layouts

```bash
S=.claude/skills/data-2-java/scripts
python3 $S/layouts.py --legacy legacy --out data/layouts.json
python3 $S/layouts.py --legacy legacy --out data/layouts.json --compare-with-compiler <reference image>
```

The reference image is the COBOL compiler image of the foundation (build it with the Compose file of
`destination/` if it is not there; say so first). The second command is a second count by another means:
the compiler's own length of every copybook record. A difference is a defect of the script: record it, and
decide what to do about the records concerned. Read the problems and flags the first command prints
(copybooks not found, variable length, redefinitions that change how bytes are read): each is either
irrelevant to the data files, and you say why in the report, or it is handled in step 3.

### 3. Stores, and the decisions they need

```bash
python3 $S/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json --cards program-cards \
    --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json
```

The script lists what is open for each file. Close each point as an expert would, from the sources:

- **layout**: the record the programs actually move into or out of the file (follow `READ ... INTO`,
  `WRITE ... FROM` and the FD in the program named on the card). For a file of characters only (a report, a
  parameter card), the layout is `"text"`.
- **discriminator**: when a record has redefinitions that change how bytes are read, the field and the
  values that say which reading applies (find the `EVALUATE` or `IF` that the programs use).
- **sample**: a file of the legacy that holds this data, when the load jobs do not say.
- data files of the legacy that no store uses: list them in the report.

Write the entries, rerun, repeat until nothing is open or what stays open has a reason in the log. Then:

```bash
python3 $S/stores.py check --legacy legacy --stores data/stores.json --layouts data/layouts.json \
    --out data/data-check.json
```

A failure is a wrong layout, a wrong key, or data that is not what the layout says: find which, by reading
the bytes. If the data itself is irregular (a record of low values, a numeric field left blank), that is a
fact the destination must carry: decide how (options, choice, log) and do not repair the file. Fields
reported with bytes that are not text need a decision too (`"columns": {"FIELD": "bytea"}` keeps the bytes).

### 4. Screens

```bash
python3 $S/screens.py --legacy legacy --out data/screens.json --draw data/screens
```

It counts the field macros twice and fails if the counts differ. With `--draw` every map is also drawn as
its screen, with no runtime (`data/screens/<MAP>.txt`, and `index.html` to leaf through them): what a
reader, a test writer and whoever builds the user interface look at instead of the macros. Nothing else is done with screens here:
the inventory is for the steps that test and build the user interface.

### 5. Tables

```bash
python3 $S/schema.py --stores data/stores.json --layouts data/layouts.json \
    --sql destination/loader/src/main/resources/db/migration/V2__keyed_files.sql --map data/tables.json
```

(Use the next free version number, and the place where the foundation put its migrations.) The rule is
fixed and is in the header of the script. Files it does not generate are listed with the reason: close the
open point, or record why the file has no table yet. Tables the legacy already defines in SQL are copied
from its DDL into a second migration, type by type, with the source cited; for a hierarchical database
follow the decision of the log, or record that it waits for its own step. Do not edit the generated file:
anything it cannot express goes in a later migration, with a row in the log.

### 6. Loader and unloader

Write, in the loader application of `destination/`, one loader and one unloader for all tables, driven by
`tables.json` (packaged as a resource) and using the codec of the shared core:

- **load**: reads a legacy file of fixed-length records and inserts one row per record, in file order;
- **unload**: writes the rows back as records, in key order (the comparator of the core, by key type),
  bytes that have no column filled as the file had them (`no_column` in the map: say in the report what
  they held in the samples, and how the unloader reproduces them);
- text columns in the code page the log decided; a value the codec reports as invalid follows your decision
  of step 3, never a silent repair.

Mount `legacy/` read-only into the container. Tests, against the real database of the test profile:

```text
for every table with a sample:  load(sample) -> unload -> bytes identical to the sample; row count = record count
once:                           change one byte of a copy of a sample -> the test fails
```

A file that does not round-trip is not excused: either the loader is wrong, or the table cannot hold the
data and step 3 or 5 needs a decision.

### 7. From a clean state

Remove the build outputs and this project's containers and volumes, then build, start, run the tests, the
conformance checks of the foundation, and the three verify commands (`partition.py --verify`,
`stores.py build ... --verify`, `schema.py ... --verify`). Put the commands and their last lines in section
4 of the report. This run is what the report states.

### 8. Finish the report, write the metrics, hand over

Complete the four sections. Read the report as a sceptical reader:

- is every file either loaded and round-tripped, or listed with what is missing and why?
- does every open point have a decision in `data/decisions.json` and a row in the log, with a source line?
- did each check fail once on a planted defect, and is that written down?
- is there any table designed by hand, any business rule, any screen built? Then it does not belong here.

```bash
python3 tools/run_metrics.py finish data-2-java --output data/REPORT.md
```

Tell the user, briefly: how many records, stores, screens and tables; how many files round-trip and which
do not; what the data check found; the ids of the decisions taken; what was downloaded and how to remove
it; duration and cost. Do not start the next step.
