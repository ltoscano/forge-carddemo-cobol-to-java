---
name: foundation-2-java
description: Step 3 of the method (the steps are numbered 0 to 9) for a legacy migration to Java, after the bounded contexts. Builds the foundation every later step works on, and nothing of the business logic - a Maven project with one module per bounded context, the containers of the approved stack (build, run and tests in containers), the conformance checks that keep the project on that stack (each proven able to fail), the shared core (field codec, comparators, record-file adapter, unit-of-work policy) with expected values produced by executing COBOL, and the interfaces between contexts as Java types. Use it whenever the user asks for the Java skeleton, the project structure, the shared core or kernel, conformance or architecture checks, the Compose stack of the destination, or the step that follows the bounded contexts, and before any reference recording, test writing or program translation.
---

# Foundation: the project every later step builds on

## What this step is for

After this step, many agents will work in parallel, one context each. They can only do that if three things
already exist and are the same for all of them: **a place for each context** (a module, with what it may
depend on), **a stack that cannot drift** (checks that fail when someone adds another database, another
framework, a floating-point amount), and **one implementation of what every program needs** (how a COBOL
field becomes a Java value, how keys compare, how a file is read and updated). Decided once here, checked by
machines afterwards.

This step writes **no business logic**: no program is translated, no table of the application is designed,
no screen is built. If the build is green and empty of behaviour, the step succeeded.

Deliverables:

| Where | What |
| --- | --- |
| `destination/` | the project: parent POM, shared module, one module per context (each with a generated `CONTEXT.md`), application modules, `ui/` shell, Dockerfiles, `compose.yaml`, `conformance/`, `tools/cobol-reference/` |
| `destination/conformance/rules.yaml` | the rules of the stack, each with its check; `fixtures/` with one planted violation or more per rule |
| `foundation/stack.json` | the coordinates and module names the scripts use |
| `foundation/REPORT.md` | four short sections (`references/report-template.md`), with `REPORT.md.metrics.json` |
| `foundation/evidence/` | commands run, installations, the proof report of the checks, the reference vectors and how they were produced |
| `decision-log.md` | one row for every choice made in the run |

## Ground rules, and why

- **`legacy/` is read-only**, and the outputs of the earlier steps (`suggested-destination-stack.md`,
  `program-cards/`, `bounded-contexts/`) are inputs: do not edit them. If one is wrong, record it.
- **The stack is decided; this step enforces it.** Versions, images and rules come from
  `suggested-destination-stack.md` (sections 5 and 8) as amended by `decision-log.md`, which prevails. Do
  not upgrade, swap or add a technology because it seems better. If a pinned version does not exist, does
  not resolve or does not work with the others, that is a decision: options, choice, row in the log.
- **Nothing is claimed to work unless it ran, in a container.** The host needs Docker, Git and Python 3
  only. No JDK, Maven, Node or COBOL compiler of the host may be used, even if present: a build that needs
  them is not replicable.
- **A check must be able to fail.** Every rule has a planted violation that its check catches, for the
  planted reason. A rule without one is reported as not enforced.
- **Expected values come from execution, not from memory.** What a COBOL field holds after a move or a
  computation is established by running COBOL in the reference container, not by recalling the manual.
  Where execution off the mainframe cannot show it, the value is written from the vendor's documentation
  and labelled `not verified by execution`.
- **Every decision is recorded, with its options.** When a choice between alternatives emerges, make it as
  an expert would, apply it, and add a row to `decision-log.md` (question, options considered, choice and
  reason with evidence, status *chosen*): see `CLAUDE.md`, including "Who decides" for a council with Codex
  on choices with wide consequences. Never hand back a bare list of questions.
- **Do not change the method's own tools** (`tools/`, the scripts of the skills) during the run: record the
  defect in the report. What is under `destination/` is the product and is yours to write.
- **Keep it light.** The project must stay small enough to be read in one sitting: no code generators, no
  abstraction for a need no program has yet, no optional tooling. What grows with the number of programs is
  done by the two scripts of this skill.
- **Everything written is in English**; talk to the user in their language.

## Procedure

### 0. Start the clock

```bash
python3 tools/run_metrics.py start foundation-2-java
```

### Keeping the user informed, and the clock honest

As the **first action** of each numbered step, before its work:

```bash
python3 tools/run_metrics.py mark foundation-2-java "<n>/9 <what this step does>"
```

and one line to the user: what starts, and what the previous step found, with a number in it. One mark per
command, never several together; a skipped step is marked with `--skipped "<reason>"`.

This step downloads and builds. **Before the first pull or build, tell the user** which images will be
downloaded (name, pinned tag, approximate size), that they go into Docker's image store and into named
volumes prefixed with the project name, why each is needed, and the commands that remove them
(`docker compose down -v`, `docker image rm ...`). Say a line before anything that takes more than about a
minute, and when it ends. Record every pull, build and installation with its exact command in
`foundation/evidence/commands.md`. Never run a global Docker command (`prune`, removing images or volumes
you did not create).

Create `foundation/REPORT.md` from `references/report-template.md` at the start of step 1, every section
`*pending*`, and fill it as the run goes.

### 1. Read what was decided

Read `suggested-destination-stack.md` (sections 4, 5, 8), `decision-log.md` (all of it), and
`bounded-contexts/contexts.json` with `interfaces.md`. If the document is not approved in the log, or the
contexts do not pass their verify command, stop and say which step is missing:

```bash
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json --verify
```

Write in section 1 of the report: the versions and images taken; the rules taken; the decisions of the log
that shape the core (collation, closing of files around batch, order of duplicates, compiler options,
unit of work, and any other that names the shared code); anything in the document that a later decision
changed. Write `foundation/stack.json` (format in the header of `scripts/modules.py`): group id and base
package are a choice, so record it; application and test modules come from the topology of the document.

### 2. One module per context

```bash
S=.claude/skills/foundation-2-java/scripts
python3 $S/modules.py scaffold --contexts bounded-contexts/contexts.json --stack foundation/stack.json --out destination
python3 $S/modules.py check    --contexts bounded-contexts/contexts.json --stack foundation/stack.json --out destination
```

The scaffold gives each context a module, a `CONTEXT.md` (its programs, the data it owns, what it uses of
other contexts and what it must offer) and an `api` package. A context may depend on another only where the
contexts say it uses its data. From here on you may add to the POMs (plugins, third-party dependencies),
but the module check must keep passing: it is one of the conformance rules.

### 3. Containers: build, run, test

Write the Dockerfiles and `destination/compose.yaml` for the topology of the document: every image by
`name:tag@sha256:digest` as pinned there, multi-stage builds, non-root users, a health check per service, a
`test` profile that runs the integration tests against the real database and broker, never an in-memory
substitute. The application modules are empty shells: an application that starts, connects, answers its
health check; a first empty migration; one integration test per external service (it reaches the real
database; it sends and receives one message on the real broker). The `ui/` folder is the framework's empty
project at the pinned version, with its lockfile, built and served by its container.

Then build and start it, from a state with no build outputs:

```bash
cd destination && docker compose build && docker compose up -d --wait && docker compose ps
```

and run the tests in their profile. Record the image digests and the resolved dependency versions in a lock
manifest under `destination/`, as the document asks. Anything of section 5 that could not be made to work
as pinned is a decision.

### 4. Conformance checks

Copy the rules of section 8 of the document into `destination/conformance/rules.yaml`, apply the amendments
of the log, and implement the check of every rule with the means the document names. All checks run with
one command, in containers, and print the id of the rule that fails:

```bash
cd destination && ./conformance/check.sh        # exit 0 only if every rule passes; a skipped check is a failure
```

Include the module check of step 2 as the check of the rule on module boundaries, and add a bytecode rule:
a context uses another context only through its `api` package. Rules about things that do not exist yet
(a manifest of everything migrated, behaviour gates) stay in the file with `check: not applicable before
<step>` and are listed in the report as not enforced yet: do not fake them.

### 5. Prove that each check can fail

For every rule write at least one fixture under `destination/conformance/fixtures/` (format in the header
of `scripts/prove_checks.py`): the violation its `negative_fixture` describes, as files to overlay on the
project, the check to run, and the text the check prints when it catches it. Then:

```bash
python3 $S/prove_checks.py --project destination --rules destination/conformance/rules.yaml \
    --fixtures destination/conformance/fixtures --baseline "./conformance/check.sh" \
    --out foundation/evidence/prove-checks.json
```

Tell the user first how long it may take (one build per fixture). The command works on copies of the
project: once a later step makes the tests read `legacy/`, run it with `LEGACY_HOST_DIR` set to the absolute
path of that folder. A fixture that is missed means the check
is too weak: strengthen the check, not the fixture. A check that fails without printing its rule is also
too weak. Rules left without a working check go in section 3 of the report by name.

### 6. The shared core

Write the shared module as `references/core-contract.md` describes: field codec, comparators, record-file
adapter, unit-of-work policy, and the profile of compiler options in one place. Nothing in it knows a
program, a record or a table of this application.

Its tests take their expected values from **reference vectors**: build the reference image of the document
(`destination/tools/cobol-reference/`), and run in it a small COBOL program, written here, that stores and
computes values in fields of each picture and usage the legacy uses (take the list from the copybooks:
which usages, signs, scales and sizes occur) and writes the bytes. The vectors and the command that
produced them are kept under `foundation/evidence/vectors/`; a test that reads them fails if the codec and
the COBOL disagree. Before trusting the image, read its compiler's own help for the options on sign
representation, truncation and collating sequence, and record the ones used: do not assume them.

### 7. The interfaces between contexts

For every row of `bounded-contexts/interfaces.md`, the provider's `api` package gets the Java type that the
consumer will call: an interface with methods named for what the legacy programs do with the data (read
one by key, browse from a key, apply a change), with parameters and results as plain records, no
implementation. A write interface is one operation with a business meaning, not a generic update: take the
meaning from the decision that created it. Put the table "interface row to Java type" in section 2 of the
report. These types are the contract the parallel work depends on: keep them few and narrow.

### 8. From a clean state

Prove the whole thing once more as a newcomer would run it: remove the build outputs and this project's
containers and volumes (`docker compose down -v`, only this project's), then build, start, wait for health,
run the tests, run the conformance checks, run the module check. Put the commands and their last lines in
section 4 of the report. This run, not the earlier partial ones, is what the report states.

### 9. Finish the report, write the metrics, hand over

Complete the four sections. Read the report as a sceptical reader:

- can every claim be reproduced with a command in section 4, on a machine with only Docker, Git and Python?
- is every rule either enforced with a caught fixture, or listed as not enforced with the reason?
- is every expected value of the core's tests traced to a vector or labelled `not verified by execution`?
- is every choice of the run a row of `decision-log.md`?
- is there any business logic, any table of the application, any screen? Then it does not belong here.

Then, as the last command:

```bash
python3 tools/run_metrics.py finish foundation-2-java --output foundation/REPORT.md
```

Tell the user, briefly: the modules, what runs in containers and how to start it, how many rules are
enforced and how many fixtures were caught, what the core covers and what is not verified by execution,
the ids of the decisions taken, what was downloaded and how to remove it, and the duration and cost. Do
not start the next step.
