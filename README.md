*[Leggi questa pagina in italiano](README.it.md)*

# CardDemo, from COBOL to Java: the migrated application and the FORGE method

[AWS CardDemo](https://github.com/aws-samples/aws-mainframe-modernization-carddemo) (COBOL, CICS, JCL, VSAM, with
its DB2, IMS and MQ modules: 44 programs) migrated to Java in containers by AI agents, with FORGE, a method made
of Claude Code skills that can be used again on another legacy application.

This repository is the companion of the paper [*Migrating a mainframe application with an agentic factory. Method,
evidence, time and cost of a complete case from COBOL to Java*](https://zenodo.org/records/25789245) (L. Toscano,
version 1.0, December 2026; also available [in Italian](https://zenodo.org/records/25687773)) and
holds what a third party needs to repeat the experiment: the legacy, the method
(skills, tools, rules), the migrated application with the tests that judge it, and the record of the run that the
paper cites (outputs and report of every step, decision log, issues and pull requests, measures of time and
cost), with the scripts that recompute the measures of the run. The commands in the paper refer to commit `6db57e9`;
later commits change documentation and message texts
only, not the application, the tests or the skills.

This is research and demonstration material, provided without warranties: see "Disclaimer" below before using any part of
it in production.

Two ways to start:

- **Try the migrated application**: see "Run the application" below, and section 4.1 of the paper.
- **Migrate another application with FORGE**: prepare a new repository, open Claude Code in it and type
  `/orchestration`. See "Use the method on another application" below, and sections 2.5 and 4.4 of the paper.

## The stack

Every version below is pinned in the files named; the images are pinned by digest as well.

| Component | Version | Where it is pinned |
| --- | --- | --- |
| Java | 25 (Eclipse Temurin 25.0.5.1, JDK to build, JRE to run) | `destination/pom.xml`, `destination/Dockerfile` |
| Build | Maven 3.10.2 | `destination/Dockerfile` |
| Framework | Spring Boot 4.2.0 (Spring Batch, Spring Web and the rest from its dependency management) | `destination/pom.xml` |
| Database | PostgreSQL 18.7, JDBC driver 42.7.15, schema by Flyway | `destination/compose.yaml`, `destination/pom.xml` |
| Message broker | Apache ActiveMQ Artemis 2.57.0 | `destination/compose.yaml` |
| User interface | 3270 terminal in the browser: Angular 22.3.0, built with Node 26.13.1, served by nginx-unprivileged 1.30.6 | `destination/ui/package.json`, `destination/ui/Dockerfile` |
| Reference compiler (tests only) | GnuCOBOL 3.2 on Debian trixie | `destination/tools/cobol-reference/Dockerfile` |
| End-to-end script | Python 3.15.2 | `destination/compose.yaml` |

On the host: Docker with Compose, Git, and Python 3.10 or later for `tools/ci.sh`. No JDK, Maven, Node or COBOL compiler.
To use the method on another application, see the further tools listed in its section below.

## Run the application

```bash
git clone https://github.com/ltoscano/forge-carddemo-cobol-to-java.git
cd forge-carddemo-cobol-to-java/destination
docker compose up -d --build --wait    # database, broker, loader of the sample data, online services, terminal UI
```

Open http://localhost:8080, type `CC00` and press Enter, then sign on as `USER0001` (or `ADMIN001`) with password
`PASSWORD`, the users of CardDemo's sample data. Enter is ENTER, Esc is CLEAR, F1 to F12 are PF1 to PF12.

The batch jobs run on demand, one at a time, as on the mainframe. Copy the sample files into the shared volume,
then run a job or a chain of the legacy scheduler:

```bash
docker compose run --rm --no-deps -v "$PWD/../legacy/app/data/EBCDIC:/samples:ro" --entrypoint sh batch \
  -c 'cp /samples/AWS.M2.CARDDEMO.* /data/datasets/'
docker compose run --rm --no-deps batch --job=DEFGDGB
docker compose run --rm --no-deps batch --schedule=posting --odate=20220610
```

The paper walks through the screens and compares the output of the posting chain with the recording of the COBOL
program (section 4.1), then shows the tests catching a deliberate break (section 4.2). The passwords in `compose.yaml` are those of
a demonstration. To stop and remove everything: `docker compose down -v`.

## Check it

```bash
tools/ci.sh                                    # every test, the conformance checks, the parity tests and their judge, the images
tools/ci.sh --quick <module> <PROGRAM>         # the tests of one module and the parity tests of one program
```

The workflow in `.github/workflows/checks.yml` runs `tools/ci.sh` on every pull request.

## What is where

| Path | Content | Step |
| --- | --- | --- |
| `legacy/` | The application to migrate: AWS CardDemo at commit `59cc6c2fd7ebd7ef7925cad552a01a4b8b6e4d5e` (Apache-2.0), unmodified and read-only | |
| `.claude/skills/` | The method: one skill per step, with its scripts and templates | |
| `CLAUDE.md` | The rules every session of the method reads | |
| `tools/`, `tools/workflows/` | The scripts the skills share (metrics, census, queue, checks, judge of the parity tests, totals) and the two workflows | |
| `collaterals/` | Extractors and tools of earlier attempts, reused by step 1 | |
| `suggested-destination-stack.md`, `pre-analysis/` | Census of the legacy and destination stack | 0 |
| `program-cards/` | One card per program, the dependency graph, readers and writers of every data store | 1 |
| `bounded-contexts/` | Contexts, interfaces, decided exceptions | 2 |
| `foundation/` | Report and evidence of the foundation | 3 |
| `destination/` | The Java project: modules, shared core, loader, batch runner, online services, UI, containers, conformance checks, parity tests, end-to-end run | 3, 4, 8 |
| `data/` | Record layouts, data stores, tables, screen inventory | 4 |
| `references/` | Recordings of the COBOL batch programs, replayed byte for byte, and what they cover | 5 |
| `tests/` | Scenarios of the programs that cannot be run off the mainframe, with the prompts and answers of the other model | 6 |
| `issues/` | Plan, manifest, reports of the waves and reviews, metrics of every unit | 7, 8 |
| `adversarial-review/` | Sample, deliberate breaks (`<PROGRAM>/review.json`), invented cases, verification | 9 |
| `evidence/github/` | Every issue and pull request of the repository where the work was done, one file each, with `index.json` | |
| `decision-log.md`, `totals.md` | Every decision with its options; totals of time and cost | all |
| `orchestration-replay/` | Three situations of the run replayed with the skill `orchestration`, compared with what was decided (M127); the transcripts are in Italian | |
| `scripts/` | Scripts of the paper: `measures.py` (cost by kind of unit, concurrency), `agents.py` (agents of the workflows, from the host's logs), `screens/` (the screen captures of section 4.1) | |

Every output of a step comes with a `<output>.metrics.json` (duration, tokens, cost at API list prices: an
equivalent, not an invoice). `python3 tools/totals.py --root . --out totals.md` sums them (815.07 USD for the files;
the two further lines of `totals.md` come from the host's logs, as the paper says), and
`python3 scripts/measures.py --root .` gives the cost by kind of unit and the agents active at the same time (sections
3.5 and 4.2).

## Use the method on another application

**1. Prepare a new repository.** Do not start from a full copy of this one: it holds the results of the CardDemo run, so
`/orchestration` would report the steps as already done. Section 4.4 of the paper gives the commands. In short, the new
repository holds your application in `legacy/`, read-only, with `.claude/`, `tools/`, `collaterals/`, `.github/` and
`CLAUDE.md` copied from here, an empty `decision-log.md` (its heading only) and a GitHub remote. On the host, besides the
tools above: Claude Code and the Codex command line, both signed in; the GitHub command line (`gh`), signed in; PyYAML
(`pip install pyyaml`) and ripgrep (`rg`) for the extractors.

**2. Start the orchestration session.** In the folder of the new repository:

```bash
claude
```

then, at the prompt of Claude Code:

```
/orchestration
```

This is the only skill to remember. The session stays open to the end of the migration. It checks the starting material,
reads from the repository which step is done and which comes next (`.claude/skills/orchestration/scripts/state.py`), and
tells you the skill to type.

**3. Follow what it says.** For each preparation step, open a *new* Claude Code session in the same folder and type the skill
it named, for example `/program-cards`. When that session ends, go back to the orchestration session and say so: it
reviews the result, corrects the method where the run shows a defect, and names the next skill. If the orchestration
session is lost, open a new one and type `/orchestration` again: the state is in the repository, not in the conversation.

Once the issues are published, the pilot and the first waves are started by hand, one skill at a time. From the third wave
the orchestration session can launch the loop that starts the agents by itself. It asks you once before the first launch,
because the loop has no spending limit: agree on one and check the cost after every wave.

Where the paper explains it: section 2.2 (the six phases), section 2.5 and Figure 7 (how a migration is conducted and who
does what), section 4.3 (how to estimate time and cost before starting), section 4.4 (preparing the repository, the first
units, resuming after a stop).

The skill `orchestration` was written after the run (decision M126): in the run the role came from the conversation with
the author, and was tried afterwards only on the start of a migration and on taking one over.

The steps, in order, each in a new Claude Code session:

| Phase in the paper | Step | Skill | What it produces |
| --- | --- | --- | --- |
| A | 0 | `/pre-analysis-2-java` | Census of the legacy and the destination stack, component by component |
| A | 1 | `/program-cards` | One card per program, the dependency graph, readers and writers of every data store |
| A | 2 | `/bounded-contexts` | Programs grouped by data ownership, interfaces, order of parallel work |
| B | 3 | `/foundation-2-java` | The Java project, the containers, conformance checks proven able to fail, the shared core |
| B | 4 | `/data-2-java` | Record layouts, tables, a loader proven by a byte-identical round trip |
| C | 5 | `/legacy-references` | The batch programs run in the reference container, their outputs recorded |
| C | 6 | `/parity-tests-2-java` | The tests the translation must pass, written before it |
| D | 7 | `/issues-2-java` | The migration as a queue of GitHub issues, with a manifest that covers every file |
| E | 8 | `/implement-issue-2-java <n>` | One agent, one issue, one pull request (with `/next-wave` and `/review-unit` to open and merge) |
| F | 9 | `/adversarial-review` | Deliberate breaks on a sample of programs, and the totals of time and cost |

`CLAUDE.md` holds the rules the skills assume (one step at a time, `legacy/` never written, a metrics file for every
output, every choice in `decision-log.md` with its options, who decides). The labels the queue and the workflow use are
created by the skills that need them (step 7 those of the queue and `method`, step 9 `finding`);
`tools/github_setup.sh OWNER/NAME` creates them all at once beforehand, if preferred. Step 6 needs the Codex command line,
signed in.

## About the record

The work was done in another repository, through issues and pull requests; this one is its publishable copy.
Where a document says "#205" or "pull request #228", the file is `evidence/github/issues/205.md` or `evidence/github/pulls/228.md`;
commit ids named in them belong to the repository of origin. `experiment-03` is the name the work had while it
was done, and the documents mention a diary of the orchestration session, which is not published. The raw
transcripts of the other model's command line (`codex-run*.log` and `pre-analysis/review/review-1.log`, 119 files, 50 MB) are not published either: what
it was asked and what it answered is kept (`prompt.md`, `codex-answer.md`, `asked.json`), and its tokens and times
are in the metrics files. Paths of the machine where the work was done appear as `<repo>`, `<workspace>`,
`<disk>`, `<home>`.

## Disclaimer

This repository is research and demonstration material. The application, the skills and the tools are provided "as is",
without warranties of any kind, and the authors are not liable for damages arising from their use, to the extent and
within the limits stated in sections 7 and 8 of the Apache License 2.0 (`LICENSE`).

The migrated application has not been validated for production. Its data, users and passwords are those of a
demonstration, and the known differences from the original are listed in `adversarial-review/declared-limits.md`. Anyone
who intends to use any part of this repository in production must verify it first, under their own responsibility.

## Licence

Everything in this repository is under the Apache License 2.0 (`LICENSE`, `NOTICE`). `legacy/` is AWS CardDemo,
unmodified, copyright Amazon.com, Inc. or its affiliates, under the same licence (`legacy/LICENSE`, `legacy/NOTICE`);
the Java application and the recorded data are derived from it. Screenshots of the migrated application show layouts,
text, programs and sample data derived from AWS CardDemo and remain subject to Apache-2.0 for that underlying material.
The text of the paper is not in this repository and is distributed separately under CC BY-NC 4.0, except for third-party
material and trademarks. Third-party trademarks, trade names and logos remain the property of their respective owners,
are not licensed under Apache-2.0 or CC BY-NC 4.0, and are mentioned only to identify the technologies used, without
implying sponsorship or endorsement.
