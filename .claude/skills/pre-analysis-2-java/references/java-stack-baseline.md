# Java stack baseline

The default piece for each need, when to include it, and the traps already met when moving COBOL to this
stack. It is a starting point for the component map, not the answer: a piece enters the proposal only when
the census shows the need, and the user's constraints (step 2) override any default.

No version numbers are given here on purpose. Look up the current long-term-support releases (step 6).

## 1. Default piece per need

| Need (as found in the legacy) | Default piece | Include when | Usual alternatives |
| --- | --- | --- | --- |
| Language and runtime | Java, current LTS release, on a slim JRE base image | always | none inside this method |
| Application framework | Spring Boot | always | Quarkus, Micronaut (only if the user asks) |
| Build | Maven, multi-module, run inside a build container | always | Gradle |
| Batch programs and job steps | Spring Batch: one job per legacy job, one step per program step | the legacy has batch programs or JCL | plain command-line runners for trivial utilities |
| Job ordering and scheduling | the order encoded in the job definitions plus a documented launcher; an external scheduler only if calendars or cross-job dependencies exist | scheduler definitions exist in the legacy | Quartz, a workflow engine, the platform's scheduler |
| Indexed and sequential data files | PostgreSQL, one table per file, primary key = file key, an index per alternate index | the legacy has data files | another relational database required by the user |
| Schema versioning | Flyway migrations | a database is used | Liquibase |
| Data access | Spring JDBC or Spring Data JDBC, with explicit SQL where order matters | a database is used | JPA (hides ordering and flush timing: justify it) |
| Relational database already in the legacy (DB2) | the same PostgreSQL instance, separate schema, DDL translated | `EXEC SQL` or DDL found | |
| Hierarchical database (IMS) | relational model in PostgreSQL derived from the segment hierarchy | DBD/PSB or DL/I calls found and in scope | JSONB documents; leave out of scope by user decision |
| Online transactions | Spring MVC REST controllers, one use case per legacy program, state of the conversation kept server-side | `EXEC CICS` programs found | server-rendered pages |
| Screens | a web front end reproducing the maps (framework chosen by the user; Angular is a common default), served as its own container | maps found and UI in scope | API only, if the user says so |
| Messaging | Apache ActiveMQ Artemis with Spring JMS | MQ calls found | RabbitMQ, Kafka (different semantics: justify) |
| Unit of work across database and broker | first check whether the legacy really needs it; if so, JTA with a transaction manager, or a transactional outbox | a legacy unit of work commits a message and a data change together | |
| Authentication and roles | Spring Security, users loaded from the legacy user file | a user or security file exists | external identity provider |
| File transfer, printing, operator commands, other utilities used as job steps | decided one by one: reimplement, replace by a platform feature, or exclude | found among JCL programs | |
| Assembler routines and system services | small Java equivalents in a shared module, each with its own parity test | found among call targets | |
| Integration tests | real PostgreSQL and broker in containers (Testcontainers or Compose) | always | never an in-memory database |
| Quality gates | coverage, static analysis, architecture rules, a compiled-code check for floating point | always | |
| Local and CI runtime | Docker Compose: database, broker if any, online service, UI if any, batch runner, data loader | always | Kubernetes manifests in addition, if the user deploys there |

Shape of the Java code base, to keep the later steps simple: a shared module (record codecs, field types,
conversation state, shared texts) that every other module depends on; modules for online and batch; a loader
for the legacy data; a module for parity tests that depends on the others and on nothing in production.

## 2. Traps already met on this stack

Each of these made a translation look right while behaving differently. Mention the relevant ones in the
"must preserve" column, so that the next steps write a test for them.

**Numbers**
- Amounts are `BigDecimal` with the scale of the picture clause and the rounding of the original statement;
  `double` and `float` are never acceptable, not even in intermediate results.
- COBOL truncates silently on overflow unless `ON SIZE ERROR` is coded; Java throws or keeps the digits.
- Zoned decimals carry the sign overpunched on the last digit; the same field prints differently when
  displayed. Signed and unsigned zeros have different bytes.

**Records and text**
- Fixed-length records must be rebuilt byte for byte when a program writes or displays them: padding,
  filler, and bytes the source never sets (decide a convention and declare it; do not copy what one compiler
  happens to leave there).
- `char(n)` columns pad with spaces and comparisons may ignore them; decide `char` versus `varchar` knowing
  that keys in the legacy are fixed length.
- Collation: the legacy orders by EBCDIC code points. A default database collation orders text differently.
  Keys that mix letters, digits and case need an explicit collation or a binary ordering.

**Reading data**
- An indexed file read sequentially returns records in key order. A table returns rows in no guaranteed
  order: every such read needs an explicit `ORDER BY`, even when the primary-key index seems to make it work.
- Browsing with a start key and next/previous is positional; paging by offset is not equivalent when rows
  change between requests.

**Transactions and state**
- A CICS task commits at its end or at `SYNCPOINT`; map each unit of work to a transaction boundary on
  purpose rather than one `@Transactional` per controller by habit.
- Read for update holds a lock until rewrite or task end.
- Pseudo-conversational state lives in a communication area passed from one interaction to the next; a
  stateless REST call has nowhere to keep it unless designed.

**Batch**
- Spring Batch refuses to rerun a completed job with the same parameters; a JCL job simply runs again. Decide
  how reruns are identified so that the original rerun behaviour is kept.
- Output datasets created with "new, delete on abnormal end" disappear when a step fails; Java leaves partial
  files unless the job removes them.
- The process exit code is a contract: a failed job must not exit with 0. Declaring a custom exit-code
  generator in Spring Boot can switch off the default one that reports failed jobs: test the exit code of a
  failing job as a process, not only inside the JVM.
- Program output on the console must not be mixed with framework logs: send logs to standard error or to a
  file, and keep standard output for what the original program displayed.
- A JCL `PARM` and in-stream control cards are inputs: map them to job parameters explicitly.
- `SORT` steps and utilities between programs are part of the behaviour, including the collating sequence.

**Messaging**
- Get and put under syncpoint commit with the unit of work; an auto-acknowledged listener does not.
- Messages are fixed-length byte layouts with a code page, not JSON; the queue names may come from a
  trigger message or from configuration rather than from the code.

**The reference itself**
- Reference outputs obtained by compiling the legacy with an open-source COBOL compiler are not the original
  platform's outputs: they can differ in display formats of signed numbers, in initialization of signed
  fields, in variable-length record formats, and in bytes the source leaves undetermined. The plan needs a
  step that checks a reference before it is used as an oracle.
