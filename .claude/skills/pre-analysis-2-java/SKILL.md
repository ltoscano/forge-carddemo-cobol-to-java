---
name: pre-analysis-2-java
description: Step 0 of the method (the steps are numbered 0 to 9) for migrating a legacy application (COBOL/CICS/JCL/VSAM/DB2/IMS/MQ or similar) to a modern Java stack that runs in containers (Spring Boot, Spring Batch, PostgreSQL, Artemis and whatever else the legacy turns out to need). Surveys the legacy code in `legacy/`, tries the reusable tools in `collaterals/`, preselects the stack as an expert for the user to confirm, and writes `suggested-destination-stack.md`, with the Java destination proposed component by component with pinned container images, plus the list of analysis and dependency-graph tools that still have to be built. Use it whenever the user asks for a pre-analysis, a destination or target stack, "what should this legacy become in Java", a COBOL-to-Java or mainframe-to-Java plan, or which analysis tools such a migration needs, and before any partitioning, issue writing or translation work on a legacy codebase.
---

# Pre-analysis to Java: from a legacy tree to a suggested Java destination stack

## What this step is for

A migration that starts by translating code discovers its target stack one surprise at a time. This step
fixes the stack **before** anything else: for every technology that is actually present in the legacy, it
proposes its counterpart in a modern Java stack, says what that counterpart must preserve, and says which
tools are missing to analyse the legacy properly. The direction is fixed (Java, in containers); what this step
decides is **which pieces of that stack this legacy actually needs**, in which versions, and where Java does
not behave like the original unless told to. Later steps (conformance tests on the stack, bounded contexts, tests, issues)
are built on this document, so an error here is paid many times over.

The output is a **suggestion for a human to approve**, not a decision. Write it so that someone who was not
in the session can check every claim.

One deliverable: `suggested-destination-stack.md` in the working directory, with its
`suggested-destination-stack.md.metrics.json` (duration and cost of this run). Evidence goes in `pre-analysis/`,
including the full output of the adversarial review when the user asks for one.

## Ground rules, and why

- **`legacy/` is read-only.** It is the thing being measured; a changed file invalidates every count. Never
  write, format or "fix" anything in it. Tools that need a scratch copy get one under `pre-analysis/`.
- **Evidence over memory.** You know what mainframes usually contain; this one may differ. A technology goes
  in the document only if the inventory or a command shows it, with `path:line`. A number goes in only if a
  command produced it. What you could not verify is written as "not verified", never smoothed over.
- **Nothing is claimed to work unless it ran.** For a collateral tool or an external tool, "works" means you
  ran it here and looked at its output. Otherwise it is a candidate.
- **Every decision is recorded, with its options.** When a choice between alternatives emerges, make it as
  an expert would, apply it, and add a row to `decision-log.md` (question, options considered, choice and
  reason with evidence, status *chosen*): see `CLAUDE.md`. Never leave a choice implicit, and never hand back
  a bare list of questions. The hand-over lists the ids of the decisions taken in the run.
- **Stay in this step.** No bounded contexts, no issues, no Java, no test code. If you notice something useful
  for a later step, put it in the "Notes for the next steps" section and move on.
- **Write everything in English**: the document, the evidence files, scripts and their comments, the prompt
  for the reviewer. This holds whatever language the user speaks; talk to the user in their language.
  Identifiers, file names and quotations from the sources stay exactly as they are.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start pre-analysis-2-java
```

Every step of this method reports how long it took and what it cost, in a JSON file next to what it
produced, so that the method can be compared across runs and across models. Run this before anything else,
including the confirmation asked of the user: the time they take to answer is part of the real duration.

### Keeping the user informed, and the clock honest

The run takes a while and the user should never wonder where it is. **As the first action of each numbered
step below, before doing any of its work**, run

```bash
python3 tools/run_metrics.py mark pre-analysis-2-java "<n>/11 <what this step does>"
```

and say one line to the user: what you are starting and, for the step just finished, the result in a few
words with a number in it ("1/11 census done: 329 files, 44 COBOL programs, 7 file types not recognised";
"3/11 collaterals: 2 of 5 ran, 3 need path changes"). One line, not a paragraph: the detail belongs in the
document.

The marks are also the measurement: the time between one mark and the next is recorded as the duration of
the step. A mark placed after the work, or several marks placed together at the end, records durations of
zero and makes the metrics wrong, which is worse than having none. So:

- one mark per command, never several marks chained in one command;
- do the work of a step between its mark and the next one. Do not work ahead on later steps and mark them
  afterwards;
- if a step is skipped, mark it with `--skipped "<reason>"` so that a short duration is explained;
- the tool warns when a mark follows the previous one by a few seconds. If you see the warning and the step
  was not skipped, say so in the hand-over: the durations of those steps are not reliable.

**Write the document as you go.** At the start of step 1 create `suggested-destination-stack.md` from the
template with every section present and marked `*pending*`. Each step ends by filling the sections it owns,
so that the file on disk always shows how far the run has got, and so that each step has real work between
its mark and the next:

| Step | Sections it fills |
| --- | --- |
| 1 census | 3 |
| 2 preselection | 2 |
| 3 collaterals | 6 |
| 4 component map | 4 |
| 5 containers | 5.2, 5.3, 5.4 |
| 6 versions | 5.1 |
| 7 tools | 7 |
| 8 conformance rules | 8 |
| 9 finish and check | 1, 9, 10, appendix |
| 10 review | 11 |

Inside a step, also say a line before anything that takes more than about a minute (what is running), and
before installing or downloading anything: what it is, where it goes, why it is needed. Then report how it
went. Silence followed by a finished document is not acceptable, even when everything went well.

### 1. Take the census

```bash
python3 tools/inventory.py legacy --out pre-analysis/inventory.json
```

The script is deterministic (same tree, same bytes out) and only counts: file kinds, COBOL programs with
their family (online, batch, subprogram, or unreferenced), `EXEC CICS` verbs, SQL, IMS, MQ, static and dynamic
calls, file organizations, packed and binary fields, clock reads, JCL programs, and `path:line` evidence.
Read `totals` first, then look at what the script could **not** settle, because that is where surprises live:

- `unknown_extensions`: open one example of each and say what it is;
- programs whose family is `...-not-run-by-any-jcl` or `...-not-called-in-tree`: find how they are started
  (a JCL `PARM`, a region controller, a transaction definition, nothing at all);
- `call_targets_not_in_tree` and `jcl_pgm_not_cobol_in_tree`: each is a system service or utility that the
  destination has to replace (sort, file utilities, abend services, date services, assembler routines);
- anything the legacy contains that the script has no marker for. The script is a floor, not a ceiling: read
  the repository's own documentation and directory layout, and add what it missed, with evidence.

If the legacy is not mainframe COBOL, the script still gives the file census; say so and do the marker survey
by hand with `rg`, recording every command you used in `pre-analysis/commands.md`.

### 2. Preselect the choices as an expert, then let the user confirm once

Do not make the user design the stack by answering a questionnaire: they asked an expert. With the census in
hand, **you choose** every point below, the way a migration architect would, and then show the choices for a
single confirmation. Questions with many options get skipped or answered ambiguously, and then the document
rests on choices nobody made.

Preselect, using `references/java-stack-baseline.md` and what the census found:

| Point | How to preselect |
| --- | --- |
| Java side | current Java LTS, Spring Boot with Spring Batch, Maven |
| Data | PostgreSQL for every data store found (files, relational, hierarchical) |
| Messaging | Artemis if, and only if, the census found messaging calls in scope |
| User interface | if screens exist: a web front end faithful to the maps (same fields, order, lengths, keys); Angular unless the tree or the user points elsewhere. No screens: API only |
| Where it runs | Docker Compose. Kubernetes or a cloud only if the user asks |
| Scope | **everything in the legacy tree**, optional and secondary modules included, because the goal is a complete migration. A module whose technology has no open equivalent stays in scope and is flagged as the highest risk, with what is proposed for it; leaving it out is a decision for the user, not a default |
| Exclusions | none beyond what the baseline already forbids (in-memory databases, floating point for amounts) |
| Adversarial review | yes, one round. Reviewer: an external coding agent if one is installed (check, for example `command -v codex`), because another provider shares fewer blind spots with the author; otherwise a Claude model different from the one running this session |

Then show the user the preselection as a short list, each line with its one-line reason from the census
("Artemis: 22 MQ calls in 2 programs"), and ask **one** question with two choices: proceed with this
preselection, or change something (free text). No multi-select lists, no question per point.

How to read the answer:

- "proceed" or no objection: every choice is recorded as **preselected, confirmed by the user**;
- a change: apply it, check it against the census (if it cannot preserve something the legacy does, say so
  next to the row rather than quietly choosing otherwise), and record that point as **required by the user**;
- an answer that is partial, contradictory or missing: apply what is unambiguous, keep the preselection for
  the rest, record those points as **preselected, not confirmed**, and list them first among the open
  questions. Do not ask again and do not guess what the user meant.

Record the user's answer verbatim in the document. Then continue without further questions.

### 3. Try the collaterals

`collaterals/README.md` indexes tools written in earlier work (parsers, dependency-graph builders, golden
generators, comparators). They were written for other directory layouts, so expect some to need a path or a
config change. For each one:

1. read its entry and its own README;
2. run its smallest meaningful command against `legacy/`, writing output under `pre-analysis/collaterals/<tool>/`;
3. record: the exact command, whether it ran, what it produced, the first error if it failed, and what it
   would take to make it work (a config value, a path, a missing dependency).

If a tool does not start only because a dependency is missing (a Python package, for example), install the
dependency so that the tool can be judged on what it does, not on the state of this machine. Tell the user
before doing it (what, where, why), never install system-wide, and record the command in
`pre-analysis/commands.md`:

```bash
python3 -m venv .venv && .venv/bin/pip install <package>     # then run the tool with .venv/bin/python
```

Anything that is not a Python package runs in a container instead. If a dependency can only be installed
system-wide, do not install it: record it as what the tool needs.

Do not repair the tools themselves here: a tool that needs code or configuration changes is a finding for
section "Tools to build". Writing a configuration file for this legacy from the tool's own commented
template is allowed (put it under `pre-analysis/collaterals/<tool>/`), because without it the tool cannot be
tried at all. Spend effort in proportion: a couple of attempts per tool, then write down what happened. If
`collaterals/` is empty or missing, say so and continue.

### 4. Map every legacy component to its Java counterpart

One row per technology that the census found, including the uncomfortable ones (assembler, IMS, schedulers,
FTP steps, operator commands). A technology with no row is a hole in the plan.

For each row give: what it is in the legacy (with counts and evidence); the proposed counterpart; the
alternatives considered and why they lose; **what the counterpart must preserve that it does not do by
itself**; confidence (high, medium, low) and what would change the choice. The "must preserve" column is the
valuable one: a relational table does not return rows in key order unless asked, a REST call has no
pseudo-conversational state, a Java `double` is not a packed decimal. Read two references when you fill this table:
`references/mapping-guide.md` (the semantics to check for each family of mainframe technology) and
`references/java-stack-baseline.md` (the default Java piece for each need, when to add or leave out a piece,
and the traps already met when translating COBOL to this stack).

Add a piece only if the census shows a need for it: a broker only if the legacy sends or receives messages, a
distributed transaction manager only if a unit of work really spans two resources, a web UI only if there are
screens in scope. A smaller stack is easier to keep conformant. Say which baseline pieces you left out and
why.

Where the user changed a choice in step 2, use theirs and check it against the legacy: if it cannot preserve
something, say so plainly next to the row instead of quietly choosing something else.

### 5. Put the Java stack in containers

The destination stack is delivered as containers; this is a requirement of the method, not an option to
weigh. The reason is replicability: the only prerequisites on any machine should be a container runtime and
Git, so that another person or another agent gets the same build, the same tests and the same running system.
In the document:

- every destination component is a service with a named image and a **pinned version** (no `latest`);
- a topology section shows the services, what talks to what, ports, volumes, health checks, and how the data
  is loaded;
- builds and tests run in containers too: multi-stage builds, so that no JDK or build tool is needed on the
  host; integration tests against the real database and broker as containers (for example Testcontainers),
  never an in-memory substitute such as H2, because the differences that matter here (ordering, padding of
  fixed-length columns, numeric types, transactions) are exactly the ones a substitute hides;
- application images run as a non-root user and have a health check;
- the same applies to the **tooling**: the analysis tools and whatever executes the legacy code to record
  reference outputs (for example a COBOL compiler image) are proposed as containers, with the image they
  would be built from.

Say what cannot be containerized or has no open equivalent (a transaction monitor, a hierarchical database)
and what is proposed instead.

### 6. Check versions against current documentation

Framework and image versions change faster than training data. For every version you write, look it up in
the official documentation or release notes (documentation tools or web search, if available) and note
source and date. Prefer versions with long-term support. If you cannot check one, write the version you
believe is current and mark it "version not verified". Check compatibility between the pieces you put
together: framework and Java release, framework and batch library, framework and broker client, driver and
database, base image and Java release. Version numbers found in `collaterals/` are what an earlier attempt
used, not what is current: treat them as hints.

### 7. Hypothesize the tools to build

Later steps need to know, deterministically: what exists, who calls whom, who reads and writes which data,
what the records look like, what the screens contain, in which order the jobs run, and what the legacy
actually outputs for given inputs. List each capability the migration will need and, for each, one of:

- **covered** by a collateral that ran in step 3 (name it, with the command);
- **partly covered** (what is missing);
- **external candidate**: an existing open-source tool worth evaluating, marked as not yet tried unless you
  tried it. Prefer reusing over building; note licence limits you are aware of;
- **to build**: inputs, outputs and their format, how one would know its output is right (a check that fails
  when the output is altered), and a rough size (small, medium, large).

`references/mapping-guide.md` has the checklist of capabilities to consider. Include the tools for
**dependency graphs** explicitly (program to program, program to data, job to program, copybook usage), and
the tools needed to obtain an **executable reference** for each family: batch programs, online programs,
messaging programs. If a family has no way to be executed today, that is the most important line in the
section.

### 8. Write the conformance rules

The next step will turn the approved stack into deterministic tests ("only approved technologies are used").
Prepare that: a list of approved and forbidden technologies, each with the way it could be checked by a
command. For a Java stack the usual checks are: a dependency allow-list on the build (resolved dependency tree
against approved coordinates), a base-image allow-list on the Dockerfiles and compose file, banned
dependencies (in-memory databases, a second web or persistence framework), banned types in compiled code
(`float` and `double` where amounts are handled), and module-dependency rules. Put the rules in a fenced `yaml`
block so they can be read by a script, and name the tool that would run each check; the tools themselves are
written in the next step.

### 9. Finish the document, then check it

By now sections 2 to 8 are filled. Write the ones that depend on the whole: the summary (section 1), risks
and open questions (9), notes for the next steps (10) and the appendix of commands. Keep the sections and the
order of `references/document-template.md`, because the next steps look for them, and make sure no section is
still marked `*pending*`.

Before you hand it over, go through it once as a sceptical reader:

- can every number be found in `pre-analysis/inventory.json` or reproduced with a command written nearby?
- does every technology in the inventory have a row, or an explicit "out of scope, by decision of the user"?
- is anything described as working that was not run?
- can the reader tell, for every choice, whether the user required it, confirmed your preselection, or never
  confirmed it?
- does every destination component have an image and a pinned version, verified or marked unverified?
- is every baseline piece either used with a reason from the census, or listed as left out?
- are the unknowns and unreferenced programs listed rather than dropped?

### 10. Adversarial review, if the user asked for it

Skip this step only if the user said no review in step 2. Otherwise read `references/adversarial-review.md` and follow
it: a reviewer with a clean context (the Claude model or the external agent the user chose) tries to falsify
the document against the sources; its full output is saved under `pre-analysis/review/`; every finding gets
a written disposition; the document gains section "11. Adversarial review". If the chosen reviewer is not
available, say so and ask what to use instead rather than reviewing your own work.

### 11. Write the metrics, then hand over

```bash
python3 tools/run_metrics.py finish pre-analysis-2-java --output suggested-destination-stack.md
```

This writes `suggested-destination-stack.md.metrics.json`: duration, tokens per model (this session and its
subagents), the cost at API list prices, and the duration of each marked step. If an external agent reviewed the document, add
`--external NAME:MODEL:TOKENS:SECONDS` with the figures that agent reported (its log usually ends with the
tokens used), because its work is outside this session's transcript. Run it as the last command, after the
document and the review are final. If the command fails, say so in the hand-over rather than writing the
file by hand: a metrics file nobody measured is worse than none.


Tell the user, briefly: what the stack is, the three or four choices that most deserve their attention,
which tools are missing, the open questions, if a review ran its verdict and what changed because of it,
and the duration and cost from the metrics file (naming anything it could not price). Do not start the next
step.
