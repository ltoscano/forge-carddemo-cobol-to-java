---
name: bounded-contexts
description: Step 2 of the method (the steps are numbered 0 to 9) for a legacy migration, after the program cards. Groups the programs of the legacy into bounded contexts by data ownership, working only on the cards in `program-cards/`, and lists the interfaces between contexts and the order in which contexts can be built in parallel. The grouping is computed by a script with fixed rules; a person decides the exceptions. Use it whenever the user asks for bounded contexts, a partition or decomposition of the legacy, functional areas, which programs belong together, what can be migrated in parallel, or the interfaces between parts of the application, once program cards exist.
---

# Bounded contexts: who owns which data, and what can proceed in parallel

## What this step is for

The migration is to be carried out by several agents at once. That only works if the application is cut
into parts that do not step on each other: each part owns its data, and uses the data of another part
through a declared interface. This step proposes that cut and shows how independent the parts are. It is a
**proposal for a person to approve or correct**: the cut drives everything that follows.

It works on the cards, not on the code. If the cards are wrong, fix the cards (previous step), not the
grouping.

Deliverables, under `bounded-contexts/` in the working directory:

| File | What it is |
| --- | --- |
| `contexts.json` | the partition, for scripts: contexts, their programs and entities with the rule that placed each, interfaces, order |
| `contexts.md` | the same for people |
| `interfaces.md` | every use of another context's data, and transfers of control between contexts |
| `decisions.json` | what a person decided: aliases, moves, owners, names, each with its reason |
| `REPORT.md` | three short sections; with `REPORT.md.metrics.json` |

## Ground rules, and why

- **The script groups; exceptions are explicit decisions.** The rules (`references/rules.md`) are fixed and
  have no parameters, so two runs give the same cut and nobody can obtain a nicer result by tuning. When the
  result is wrong for a reason the rules cannot see, the answer is an explicit decision with its reason,
  never an edited output.
- **You decide, you record, the user reviews.** When the result raises a question (a cycle, a close vote, a
  program in the wrong place, a name), do not hand it back as a question: list the options, choose as an
  expert would, apply the choice through `decisions.json` with its reason, and add a row to
  `decision-log.md` (question, options considered, choice and reason with evidence, status *chosen*; see
  `CLAUDE.md`). The user reads the log at the end and can overturn any row; nothing is lost, because the
  outputs are recomputed from the decisions. Aliases need a definition in the legacy as proof; without
  proof, record the question as *open* and say what is missing.
- **Do not change the method's own tools** (`tools/`, the scripts of the skills) during the run: record the
  defect in the report. They are fixed between runs, with a row in the log.
- **Keep it light.** No new analysis of the code, no extra files, no destination design, no Java. If the
  grouping needs a fact the cards do not have, say which, and stop there.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start bounded-contexts
```

As the **first action** of each numbered step, before its work, run
`python3 tools/run_metrics.py mark bounded-contexts "<n>/5 <what this step does>"` (one mark per command; a
skipped step with `--skipped "<reason>"`) and say one line to the user: what starts, and what the previous
step found, with a number in it.

### 1. Check what you are standing on

The cards must exist and be sound. Run the check of the previous step:

```bash
python3 .claude/skills/program-cards/scripts/check_cards.py --cards program-cards \
    --deps program-cards/evidence/facts/deps.json --inventory program-cards/evidence/inventory.json \
    --legacy legacy --accepted program-cards/accepted-differences.json
```

If `program-cards/` is missing or the check fails, stop and tell the user: grouping wrong cards wastes the
step. Read `program-cards/REPORT.md` (what remains unresolved) and `program-cards/data-stores.md`. Create
`bounded-contexts/REPORT.md` with its three sections marked `*pending*`.

### 2. Record the aliases the legacy definitions prove

Look in `data-stores.md` for the same data under two names: an alternate-index path and its base file, a DD
name the cards could not resolve to a dataset. For each, find the definition in the legacy that proves it
(the statement that defines the path over the base cluster, the job that assigns the dataset) and add it to
`bounded-contexts/decisions.json` under `aliases`, with `path:line` in the reason. Without proof, do not
alias: list the suspicion in the report instead. A program that no job runs has DD names that nothing
binds: its files would become data of their own, owned by whoever reads them. Bind them with aliases
limited to that program (`"program"`), from its SELECT and FD clauses and from the jobs of its sibling
programs, and record the binding in the log as an assumption.

### 3. Compute the partition

```bash
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json
```

Fill section 1 of the report with the table of contexts and the order, as printed in `contexts.md`.

### 4. Read the result as the person who must approve it

Never edit the result; change it only through decisions. Look for:

- **Contexts that use each other's data** (one unit in the order): which interfaces create the cycle, and
  which single program, if it were moved or its write became an interface call, would break it.
- **Write interfaces**: each is a place where two teams of agents cannot work independently. Name the
  programs and the entity.
- **Programs placed by a tie**, or that write in more than one context: the rule chose by name, a person may
  know better.
- **A context much larger than the others**, or holding programs of unrelated purpose because they read the
  same reference data.
- **The group `no-shared-data`**: menus and utilities are expected there; a program that looks like business
  logic is a sign that the cards miss its data.
- **Provisional contexts** (data not extracted) and anything the cards could not resolve that touches the
  grouping.
- **Reference data owned by a close vote**: an entity no program writes goes to the context with most
  readers; where the vote is close or the result is odd, suggest an owner.
- **Readable names**: suggest an id for each context in place of the generated one.

For each point: the fact, the options, your choice and its reason. Where options change the cut, compute
them before choosing (copy `decisions.json` to a scratch folder, add the candidate entries, run the script
with `--out` on the scratch folder) and put the comparison in the log, so the choice rests on a result and
not on an expectation. Then write the chosen entries in `decisions.json`, rerun step 3, and record every
point in `decision-log.md`, including those where the choice is to leave things as the rules gave them.
Section 2 of the report lists the decisions by id, most consequential first, with one line each.

### 5. Verify, write the metrics, hand over

```bash
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json --verify
```

The files on disk must be exactly what the cards and the decisions give. Fill section 3 of the report (the
commands, and how to change a decision and recompute). Then, as the last command:

```bash
python3 tools/run_metrics.py finish bounded-contexts --output bounded-contexts/REPORT.md
```

Tell the user, briefly: how many contexts, which can start in parallel, how many interfaces and how many of
them are writes, the decisions you took (ids in `decision-log.md`) and those left open, and the duration
and cost. Ask the user to review the decisions. Do not start the next step.

## The report

```markdown
# Bounded contexts: report

*Date. Cards used: `program-cards/` (date of its report). Decisions applied: n aliases, n moves, n owners, n names.*

## 1. The partition

*Table of contexts (programs, families, lines, entities owned, uses and is used by others), the order in
stages, the number of interfaces and how many are writes. Aliases recorded, each with its evidence.*

## 2. Decisions taken, for the user to review

*By id of `decision-log.md`, most consequential first: one line each with the choice and its status. Then:
what the cards could not say that the grouping needed, and the questions left open with what is missing.*

## 3. Commands

*The commands run; how to record a decision in `decisions.json` and recompute.*
```
