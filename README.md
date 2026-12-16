# CardDemo, from COBOL to Java: the migrated application and the FORGE method

[AWS CardDemo](https://github.com/aws-samples/aws-mainframe-modernization-carddemo) (COBOL, CICS, JCL, VSAM, with
its DB2, IMS and MQ modules: 44 programs) migrated to Java in containers by AI agents, with FORGE, a method made
of Claude Code skills that can be used again on another legacy application.

This repository is the companion of the paper *Migrare un'applicazione mainframe con agenti: costruire la
fabbrica* (preprint on Zenodo) and holds what a third party needs to repeat the experiment: the legacy, the method
(skills, tools, rules), the migrated application with the tests that judge it, and the record of the run that the
paper cites (outputs and report of every step, decision log, issues and pull requests, measures of time and
cost), with the scripts that recompute the paper's numbers. Every path the paper names is here.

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

On the host: Docker with Compose, Git, and Python 3 for `tools/ci.sh`. No JDK, Maven, Node or COBOL compiler.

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

The paper (chapter 11) walks through the screens, compares the output of the posting chain with the recording of
the COBOL program, and shows the tests catching a deliberate break. The passwords in `compose.yaml` are those of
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
| `orchestration-replay/` | Three situations of the run replayed with the skill `orchestration`, compared with what was decided (M127) | |
| `scripts/` | Scripts of the paper: `measures.py` (cost by kind of unit, concurrency), `agents.py` (agents of the workflows, from the host's logs), `screens/` (the screen captures of chapter 11) | |

Every output of a step comes with a `<output>.metrics.json` (duration, tokens, cost at API list prices: an
equivalent, not an invoice). `python3 tools/totals.py --root . --out totals.md` sums them (815.07 USD for the files;
the two further lines of `totals.md` come from the host's logs, as the paper says), and
`python3 scripts/measures.py --root .` gives the other measures of chapters 9 and 10.

## Use the method on another application

Put the application in `legacy/`, keep `.claude/skills/`, `tools/`, `collaterals/`, `.github/` and `CLAUDE.md`, and open
the **orchestration session**: `claude` in this folder, then `/orchestration`. It stays open to the end; it checks the
starting material, reads from the repository which step is done and which comes next
(`.claude/skills/orchestration/scripts/state.py`), and tells you the skill to type in a new session; after each run it
reviews the result and corrects the method where the run shows a defect. This skill was written after the run
(decision M126): in the run the role came from the conversation with the author, and was tried afterwards only on
the start of a migration and on taking one over. The steps, in order, each in a new Claude Code session:

| Step | Skill | What it produces |
| --- | --- | --- |
| 0 | `/pre-analysis-2-java` | Census of the legacy and the destination stack, component by component |
| 1 | `/program-cards` | One card per program, the dependency graph, readers and writers of every data store |
| 2 | `/bounded-contexts` | Programs grouped by data ownership, interfaces, order of parallel work |
| 3 | `/foundation-2-java` | The Java project, the containers, conformance checks proven able to fail, the shared core |
| 4 | `/data-2-java` | Record layouts, tables, a loader proven by a byte-identical round trip |
| 5 | `/legacy-references` | The batch programs run in the reference container, their outputs recorded |
| 6 | `/parity-tests-2-java` | The tests the translation must pass, written before it |
| 7 | `/issues-2-java` | The migration as a queue of GitHub issues, with a manifest that covers every file |
| 8 | `/implement-issue-2-java <n>` | One agent, one issue, one pull request (with `/next-wave` and `/review-unit` to open and merge) |
| 9 | `/adversarial-review` | Deliberate breaks on a sample of programs, and the totals of time and cost |

`CLAUDE.md` holds the rules the skills assume (one step at a time, `legacy/` never written, a metrics
file for every output, every choice in `decision-log.md` with its options, who decides). Start from an empty
`decision-log.md` and without the outputs of this run.
The labels the queue and the workflow use are created by the skills that need them (step 7 those of the queue and
`method`, step 9 `finding`); `tools/github_setup.sh OWNER/NAME` creates them all at once beforehand, if preferred. Step 6 needs the Codex
command line, signed in.

## About the record

The work was done in another repository, through issues and pull requests; this one is its publishable copy.
Where a document says "#205" or "pull request #228", the file is `evidence/github/issues/205.md` or `evidence/github/pulls/228.md`;
commit ids named in them belong to the repository of origin. `experiment-03` is the name the work had while it
was done, and the documents mention a diary of the orchestration session, which is not published. The raw
transcripts of the other model's command line (`codex-run*.log` and `pre-analysis/review/review-1.log`, 119 files, 50 MB) are not published either: what
it was asked and what it answered is kept (`prompt.md`, `codex-answer.md`, `asked.json`), and its tokens and times
are in the metrics files. Paths of the machine where the work was done appear as `<repo>`, `<workspace>`,
`<disk>`, `<home>`.

## Licence

Apache-2.0 (`LICENSE`, `NOTICE`). `legacy/` is AWS CardDemo, unmodified, under the same licence; the Java
application and the recorded data are derived from it.
