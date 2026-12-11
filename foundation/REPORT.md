# Foundation: report

*2026-11-28/29. Inputs: `suggested-destination-stack.md` (approved: `decision-log.md` S0, open questions S1-S16),
`bounded-contexts/` (verify passed: `contexts.json matches the cards and the decisions`), `decision-log.md` (read up
to C10, S16, M14). Decisions taken in this run: F1-F18. Host: Docker Desktop 29.9.2 (linux/arm64), Compose v5.6.1;
no JDK, Maven, Node or COBOL compiler of the host was used.*

## 1. What was taken and what was built

**Taken from the document (5.1), as pinned**: Java 25.0.5.1+2 (Temurin JRE and JDK images), Spring Boot 4.2.0
(Spring Batch 6.1.0, Flyway 12.11.0, Artemis client 2.57.0, Testcontainers 2.0.5, all as managed by the Boot BOM),
pgjdbc 42.7.15 (the one override), PostgreSQL 18.7, Apache Artemis 2.57.0, Node 26.13.1, nginx-unprivileged 1.30.6,
Angular 22.3.0, GnuCOBOL 3.2 (Debian `gnucobol3=3.2-3` on the pinned `debian:trixie-slim`), Python 3.15.2 (scan
image). Every image by `name:tag@sha256` (`destination/lock/images.txt`).
**Changed**: the Maven image has no arm64 variant, so the build stage is the pinned JDK image plus Maven 3.10.2
downloaded and checksummed (F3). **Chosen here** where the document left it open: extra-enforcer-rules 1.13.0,
ArchUnit 1.5.1 (F4).

**Rules taken**: the 19 rules of section 8, plus three added (F8), plus the gate `manifest-completeness`.
**Decisions of the log that shape the core**: collation by field type, EBCDIC cp037 for character data (S3); cp037
is the code page of the data and the EBCDIC files are the truth (S8); online files closed around batch become a
barrier per file answering NOT_OPEN (S5); duplicates of the three alternate indexes in insertion order since the
last BLDINDEX (S11); provisional compiler profile TRUNC(STD), ARITH(COMPAT), NUMPROC(NOPFD) (S12); atomic online
unit of work, a recorded deviation from RECOVERY(NONE) and READINTEG(UNCOMMITTED) (S13); references by execution,
otherwise labelled `not verified by execution` (S9, M13). **Changed by a later decision**: section 4 row "CICS units
of work" (atomic is now decided, S13); row "SDSF CEMT" (no counterpart → barrier, S5); row "FTP" (performed, S15).

| Module | Kind | Depends on (modules of ours) |
|---|---|---|
| `shared-core` | shared | none |
| `cards`, `no-shared-data`, `transaction-types`, `users` | context | shared-core |
| `accounts` | context | shared-core, cards |
| `authorizations` | context | shared-core, cards, accounts |
| `transactions` | context | shared-core, cards, accounts |
| `export-import` | context | shared-core, cards, accounts, transactions |
| `online`, `batch`, `loader` | application | shared-core and every context |
| `architecture-tests` | tests (extra) | every module (classes read from each `target/classes`) |

Each context module has a generated `CONTEXT.md` (its programs, the data it owns, what it uses and offers) and an
`api` package. The module check passes: `modules: 13 modules, 55 dependencies between them checked; failures 0`.

**What runs in containers** (`destination/compose.yaml`, project name `carddemo`): `postgres`, `artemis`, `loader`
(one-shot: Flyway, first migration `V1__foundation_baseline.sql`, empty), `online` (Spring MVC + Actuator, JDBC,
JMS; health UP includes db and jms), `ui` (Angular shell served by nginx on host port 8080, `/api/` proxied to
online); profile `batch`: `batch` (Spring Batch on PostgreSQL, no job yet, exits 0); profile `test`: Maven with the
Docker socket, Testcontainers starting real PostgreSQL and Artemis; profile `tools`: `build-tools`, `scan`,
`cobol-reference`. Non-root users (10001; nginx 101), a health check per long-running service (F16). Start
everything: `cd destination && docker compose up -d --wait`.

## 2. Checks, core and interfaces

**Rules** (`destination/conformance/rules.yaml`; one command: `./conformance/check.sh`; enforcer executions are
named after the rule, ArchUnit failures start with `RULE <id>:`, `scan.py` prints `FAIL <id>:`).

| Rule | How it is checked | Fixtures caught / written |
|---|---|---|
| java-lts | enforcer (Java [25,26), release 25 per module); class-file version 69; no toolchains; temurin FROM pinned | 2 / 2 |
| spring-boot | resolved list: Boot 4.2.0; no version or `*.version` outside `version-overrides.allow`; no BOM import | 1 / 1 |
| spring-batch | resolved list: 6.1.0, present in batch | 1 / 1 |
| postgres | Compose image and test `POSTGRES_IMAGE` = locked 18.7; pgjdbc 42.7.15; IT `SELECT version()` 18.7 | 2 / 2 |
| flyway | both artifacts 12.11.0 in loader; no `spring.flyway.enabled=false`; IT on `flyway_schema_history` | 2 / 2 |
| spring-jdbc | resolved list without other access libraries; ArchUnit | 1 / 1 |
| artemis | Compose image and `ARTEMIS_IMAGE` locked; client 2.57.0; no `org.apache.activemq` | 1 / 1 |
| angular | lockfile and package.json: every `@angular/*` exactly 22.3.0 | 1 / 1 |
| testcontainers | 2.0.5 test scope; test command skips nothing; ITs > 0, none skipped or failed, every `*IT` reported | 2 / 2 |
| base-images | every reference (Compose all profiles, Dockerfile FROM after ARG, `*_IMAGE`, test literals) in the lock | 2 / 2 |
| in-memory-db | enforcer; packaged-class scan; no `jdbc:h2/hsqldb/derby` | 2 / 2 |
| embedded-broker-substitute | enforcer; ArchUnit; `spring.artemis.mode` native; packaged-class scan | 1 / 1 |
| floating-point-amounts | ASM scan of every production class (types, locals, constants, opcodes, calls) | 2 / 2 |
| second-persistence-framework | enforcer; packaged-class scan | 1 / 1 |
| second-web-framework | enforcer; UI lockfile; vendored-code markers; packaged-class scan | 2 / 2 |
| other-brokers | enforcer; packaged-class scan | 1 / 1 |
| unpinned-images | every reference `name:tag@sha256:<64 hex>` | 1 / 1 |
| module-boundaries | `modules.py check` (vendored copy, F7); ArchUnit in bytecode, including uses reached only transitively; banCircularDependencies | 2 / 2 |
| context-api-only | ArchUnit: another context only through its `api` package | 1 / 1 |
| collation-in-core | ArchUnit: no `String.compareTo`/`compareToIgnoreCase`/`CASE_INSENSITIVE_ORDER`/`Collator` outside `sharedcore.compare` | 1 / 1 |
| lock-manifest | resolved lists per module and scope equal `lock/maven-dependencies.txt` | 1 / 1 |
| manifest-completeness | not applicable before step 4 | 0 / 0 |

Last line of `prove_checks.py` on the final project (`foundation/evidence/prove-checks.json`): `prove: 22 rules, 30 fixtures run, 30 caught, 0 missed, 1 other problems` (baseline exit 0 in 35.7 s; the one problem is `rule manifest-completeness has no fixture`, the gate not applicable yet, so the script exits 1 by design while it stays so)

The first proof (on a frozen copy, before the core existed) caught 29 of 30: `lock-manifest` missed a dependency
added to one module because another module already resolved it; the check was strengthened (per-module lock, F18),
not the fixture. Two checks were wrong on the first full run and corrected before any proof: `java.version`
compared with the JVM's own system property, and the broker-class scan matched interfaces that the Artemis client
jars carry in `core.server`.

**Core** (`shared-core`, 1022 lines; nothing in it names a program, record or table):

| Part | Covers | Evidence |
|---|---|---|
| Codec (`codec`) | pictures `X(n)` (with `JUST RIGHT`), `[S]9(n)[V9(m)]`; usages DISPLAY (zoned), COMP, COMP-3, COMP-5; MOVE and ROUNDED as named operations (`Store`: decimals truncated or rounded half away from zero, high-order digits lost, sign dropped for unsigned, binary capacity for COMP-5/TRUNC(BIN)); invalid data reported as `Decoded.Invalid`; `CodePage` cp037 bijective; `NumericEdit` for the 15 edited pictures | 107 vectors produced by COBOL (75 MOVE/ROUNDED/COMPUTE, 32 edited) |
| Comparators (`compare`) | character data in cp037 byte order, padded with spaces; numeric by value; `KeyLayout` per part | 256 pair comparisons by COBOL with an EBCDIC collating sequence |
| Record-file adapter (`file`) | `KeyedFile` (read, read for update, rewrite, delete, write, browse with `StartMode`, alternate paths), `FileCondition` one to one with the CICS responses and file statuses the programs test (cited in the enum), `FileBarrier` (S5), `SequentialFile`, `GenerationGroup`; in-memory double in the test sources only | conditions cited by `path:line`; S5, S11, CICS manual: not verified by execution |
| Unit of work (`uow`) | `UnitOfWorkPolicy`: online interaction (S13), batch on files: every write durable (F9), batch on recoverable data: checkpoint and step end | decisions; not verified by execution |
| Compiler profile (`profile`) | TRUNC, ARITH, NUMPROC as one record; `PROVISIONAL`; unsupported values refused | S12 |

The census behind the codec (copybooks and programs of `legacy/`, 106 files): alphanumeric 7871 fields; zoned
unsigned 9(1)-9(16), signed S9(4), S9(4)V99, S9(9)V99, S9(10)V99 (embedded trailing sign, no SIGN SEPARATE); binary
signed and unsigned of 3 to 16 digits (scale 2 once); packed signed up to S9(15) and S9(10)V99, unsigned 9(3), 9(9);
one COMP-5 S9(5); 15 edited pictures using only 9 Z , . + -. **Vectors**: `destination/tools/cobol-reference/`
`VECTORS.cbl` compiled with `-std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC` (options read from
`cobc --help` and the dialect files, F10) by `vectors.sh`; copies and hashes in `foundation/evidence/vectors/`.
Tests: shared-core 125 (all pass), architecture-tests 8, integration 4. **One byte changed** in vector `p-s9-1`
(X'34' to X'35'): `ReferenceVectorsTest` failed (`expected "123556789c" but was "123456789c"`); file restored,
sha256 `386ab6e9...` unchanged.

**Labelled `not verified by execution`**: COMP-5 byte order (big-endian per IBM; GnuCOBOL writes host order, F12);
the unused half-byte of an even-digit packed field after truncation (`02345C` per IBM, GnuCOBOL leaves `12345C`,
F13); cp037 X'15' as U+0085 (F13); invalid-data detection, NUMPROC(NOPFD) sign acceptance, TRUNC(BIN) (CodecRulesTest);
every file-adapter semantic (KeyedFileSemanticsTest); the unit-of-work policy; the EBCDIC zoned bytes are the
executed GnuCOBOL characters translated with the cp037 table, so the table itself is vendor data.

**Interfaces** (`bounded-contexts/interfaces.md` → Java types in the provider's `api` package; results carry the
`FileCondition` the program tests; records hold the copybook fields without FILLER):

| # | Consumer ← provider, entity, kind | Java type and methods |
|---|---|---|
| 1 | accounts ← cards, CARDXREF, read | `cards.api.CardCrossReferences`: `readFirstByAccountId` (COACTUPC, COACTVWC), `browseByCardNumber` (CBSTM03B) |
| 2 | authorizations ← accounts, ACCTDATA, read | `accounts.api.Accounts.readByAccountId` |
| 3 | authorizations ← accounts, CUSTDATA, read | `accounts.api.Customers.readByCustomerId` |
| 4 | authorizations ← cards, CARDXREF, read | `CardCrossReferences.readByCardNumber` (COPAUA0C), `readFirstByAccountId` (COPAUS0C) |
| 5 | export-import ← accounts, ACCTDATA, read | `Accounts.browseByAccountId` |
| 6 | export-import ← accounts, CUSTDATA, read | `Customers.browseByCustomerId` |
| 7 | export-import ← cards, CARDDATA, read | `cards.api.Cards.browseByCardNumber` |
| 8 | export-import ← cards, CARDXREF, read | `CardCrossReferences.browseByCardNumber` |
| 9 | export-import ← transactions, TRANSACT, read | `transactions.api.Transactions.browseByTransactionId` |
| 10 | transactions ← accounts, ACCTDATA, read | `Accounts.readByAccountId` |
| 11 | transactions ← accounts, ACCTDATA, **write** | `accounts.api.AccountBalancePostings`: `postTransaction` (CBTRN02C), `postInterestAndCloseCycle` (CBACT04C), `postPayment` (COBIL00C) (F14, refines C3) |
| 12 | transactions ← cards, CARDXREF, read | `CardCrossReferences.readByCardNumber` (CBTRN02C, CBTRN03C, COTRN02C), `readFirstByAccountId` (CBACT04C, COBIL00C, COTRN02C) |

Six interfaces, nine read methods and three write operations; records `Account`, `Customer`, `Card`,
`CardCrossReference`, `Transaction`. No implementation.

## 3. What is not there

- **Rules not enforced yet**: `manifest-completeness` (no migration map before step 4); the UI part of
  `floating-point-amounts` (no amount field in `ui/` yet). `prove_checks.py` reports the gate as a rule without a
  fixture, so it exits 1 while the gate stays not applicable: the method's tool cannot tell "not enforced yet" from
  "missing" (recorded, tool not changed).
- **Topology not built**: the `debug` profile publishing ports; the calendar triggers inside batch (S4) and the
  duplicate-run guard; the read-only mount of the legacy data into `loader`; the FTP server for tests (S15); the IBM
  MQ probe (S14); SonarQube (optional). The `datasets` volume is mounted but unused. The GnuCOBOL image is built on
  demand (`vectors.sh`), it is not a product service.
- **Core left out** (nothing needs it yet, or it needs facts of later steps): record layouts with REDEFINES and
  OCCURS DEPENDING ON (M10); intermediate precision of division (ARITH): the four interest vectors agree with exact
  arithmetic and truncation, other expressions are not covered; edit symbols CR, DB, *, $, B, 0, /; SIGN SEPARATE;
  POINTER and INDEX (5 and 4 occurrences, platform code); the PostgreSQL implementation of `KeyedFile`, and
  implementations of `SequentialFile`, `GenerationGroup`, `FileBarrier`, `UnitOfWork`; ESDS and RRDS (no reader).
- **Defects in the inputs**: `bounded-contexts/contexts.json` gives `transactions` ownership of `ACCTFILE`,
  `CARDFILE`, `CUSTFILE`, `XREFFILE` (DD names of CBTRN01C, bound by no job, S6) instead of interfaces to accounts
  and cards, and `export-import` owns `CARDOUT` (unbound DD of CBIMPORT): no `api` method serves CBTRN01C's reads
  yet. `suggested-destination-stack.md:67` says STARTBR without GTEQ searches for an equal key; the CICS default
  may be GTEQ (not verified, F15). The pinned Maven image of 5.1 has no arm64 variant (F3).
- **Not verified on another host**: the Testcontainers host override on a Linux Docker engine (F6); file ownership
  of `target/` written by root-run containers on Linux.
- **What the next step needs and this one could not give**: the code page of files written by the destination
  (the codec takes it as a parameter); the Spring Batch metadata migration (F17); the per-program reference runner
  and the record layouts (M10); a decision on the CICS STARTBR default before COBIL00C is translated.

## 4. Commands

The clean-state run of step 8 (`foundation/evidence/clean-run.log`), after `docker compose --profile '*' down -v
--rmi local` and removal of every `target/`, `node_modules/`, `dist/`, `.angular/` (0 volumes `carddemo_*` left):

| Command (in `destination/`) | Last line | Time |
|---|---|---|
| `docker compose build --no-cache` | `Image carddemo-ui:local Built` (online, loader too) | 20 s |
| `docker compose up -d --wait` | exit 0; `ps`: artemis, postgres, online, ui `healthy`, loader `Exited (0)` | 24 s |
| `docker compose --profile test run --rm test` | `BUILD SUCCESS` (unit, architecture, 4 integration tests) | 42 s |
| `./conformance/check.sh` | `conformance: 21 rules checked, 0 failed, 1 not applicable yet` | 38 s |
| `python3 .claude/skills/foundation-2-java/scripts/modules.py check ...` (from `experiment-03/`) | `modules: 13 modules, 55 dependencies between them checked; failures 0` | 0 s |
| `docker compose run --rm batch` | exit 0 (no job yet) | 5 s |
| `curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/` | `200` | 0 s |

The `--no-cache` build still reuses BuildKit cache mounts (Maven and npm downloads); only a global
`docker builder prune` clears them, which this step does not run.

**Downloaded** (Docker image store; sizes as reported by `docker image inspect`): postgres 18.7 695 MB, artemis
2.57.0 649 MB, temurin JDK 610 MB, temurin JRE 483 MB, node 375 MB, python 207 MB, debian 140 MB, nginx 90 MB;
Maven 3.10.2 archive (9 MB, inside the build image); Maven dependencies in volume `carddemo_m2` and in the BuildKit
cache; npm packages (455) in the BuildKit cache; Debian package `gnucobol3` inside image
`carddemo-cobol-reference:local`. Exact commands: `foundation/evidence/commands.md`. **Remove**:

```bash
cd destination && docker compose --profile '*' down -v --rmi local     # containers, volumes carddemo_*, images carddemo-*:local
docker image rm postgres:18.7-trixie@sha256:64c8b0d3... apache/artemis:2.57.0@sha256:e9e3b52c... \
  eclipse-temurin:25.0.5.1_2-jre-noble@sha256:2ec98aa5... eclipse-temurin:25.0.5.1_2-jdk-noble@sha256:c7eef3df... \
  node:26.13.1-trixie-slim@sha256:abe7e5a8... nginxinc/nginx-unprivileged:1.30.6-alpine@sha256:f5116ed4... \
  debian:trixie-slim@sha256:8aa5a7bf... python:3.15.2-slim-trixie@sha256:08a4c22c...   # full digests in destination/lock/images.txt
```

**Rerun**: the module check as in the table; the proof of the checks (about 6 minutes, one build per fixture):

```bash
python3 .claude/skills/foundation-2-java/scripts/prove_checks.py --project destination \
  --rules destination/conformance/rules.yaml --fixtures destination/conformance/fixtures \
  --baseline "./conformance/check.sh" --out foundation/evidence/prove-checks.json
```

the vectors: `destination/tools/cobol-reference/vectors.sh`; the dependency lock after a reviewed change:
`./conformance/check.sh --write-lock`. The vendored module check equals the skill's script and inputs (sha256
`93f6dbae...` modules.py, `29b73489...` contexts.json, `322fb63d...` stack.json). The fixtures were generated by
`foundation/evidence/make_fixtures.py` from the files as they were.

## Addendum, 2026-11-29 (after the run, by the assistant)

The contexts were recomputed after decision M15 (`decision-log.md`): the files of CBTRN01C are now uses of
the masters of `accounts` and `cards`. `bounded-contexts/interfaces.md` has 14 rows; the two new ones
(`transactions` reads the customer master and the card master, CBTRN01C only, files opened and never read)
need no method. The `CONTEXT.md` pages and `destination/conformance/modules/contexts.json` were regenerated
(the hash of `contexts.json` above no longer holds); the module check passes (13 modules, 55 dependencies).
`prove_checks.py` now reports the gate as not enforced yet instead of failing (M16); the gate waits for the
issues step (M23). The default of STARTBR is settled (M17). The body of the report is left as the run wrote it.
