# Mapping guide

Two checklists. Neither is a list of answers: the destination technology depends on what the user asked for
and on what the legacy really does. They say **what to look at** so that nothing is forgotten.

## 1. Semantics the destination must preserve

For each legacy technology that the census found, check these points on the sources and write in the
"must preserve" column the ones that apply, with evidence.

**Online transaction monitor (CICS and similar)**
- Pseudo-conversation: the program ends at every screen and is restarted; state travels in a communication
  area. Where is the state kept in the destination, and what happens with two browser tabs?
- Transfer of control between programs (XCTL, LINK, RETURN TRANSID): navigation is part of the behaviour.
- Units of work: what is committed when (SYNCPOINT, implicit commit at task end, rollback on abend).
- File browse (STARTBR, READNEXT, READPREV): paging depends on key order and on the position kept between
  calls.
- Read for update and locking; temporary storage and transient data queues; started tasks; error handling
  by condition (HANDLE CONDITION, RESP codes).
- System values the program reads (terminal, user, date and time, application id).

**Screens (BMS maps and similar)**
- Fields, positions, lengths, protection, numeric and hidden attributes, initial cursor, colours and
  highlighting if behaviour depends on them.
- Function keys and their effect; the message line; what is sent as data-only versus full screen.
- How faithful the new UI must be is a user decision (step 2): record it.

**Batch (programs + JCL)**
- Step order, condition codes and what a non-zero return code does to the following steps.
- Dataset dispositions: created, replaced, appended, deleted on failure; generation groups (GDG).
- Utilities used as steps (sort, copy, file definition, FTP, database utilities): each needs a counterpart.
- Sort order and collating sequence: EBCDIC and ASCII order letters, digits and case differently.
- Restart and rerun behaviour: no invented idempotency.
- Parameters (PARM, control cards, in-stream data).

**Data files (VSAM, sequential, GDG)**
- Key, alternate indexes with or without duplicates, access by key order.
- Record layouts from copybooks: REDEFINES, OCCURS, filler; several record types in one file.
- Fixed versus variable length records.

**Data types**
- Packed decimal, zoned decimal with overpunched sign, binary fields, implied decimal point: scale and
  rounding must be explicit in the destination; binary floating point is never a counterpart for money.
- Truncation on MOVE and on arithmetic (ON SIZE ERROR or silent).
- Character set: EBCDIC code page, and whether data files are provided in EBCDIC, ASCII or both.

**Relational database (DB2)**
- DDL, cursors, isolation, SQLCODE handling in the program logic, static SQL bound in packages.

**Hierarchical database (IMS)**
- Segment hierarchy (DBD), program views (PSB), DL/I calls and status codes, position within the database.
  There is no drop-in open equivalent: say what model is proposed and what is lost.

**Messaging (MQ)**
- Queue names and where they come from (code, trigger message, configuration); get and put under syncpoint
  or not; message format and length; code page conversion; reply-to and correlation; triggering; poison
  messages.

**Assembler and system services**
- Each routine called from the application: what it does, whether its behaviour can be read from the source,
  what replaces it. Language-environment services (abend, date) included.

**Scheduling and operations**
- Scheduler definitions (order, calendars, dependencies), operator commands issued from jobs (closing and
  opening files for the online system during batch), security definitions.

## 2. Analysis capabilities the migration will need

For each, section "Tools to build" says: covered, partly covered, external candidate, or to build.

| Capability | Why later steps need it |
| --- | --- |
| File and program inventory against an explicit manifest | nothing is silently lost (case of extensions, optional modules) |
| COPY and INCLUDE resolution, with REPLACING | logic and layouts hidden in copybooks |
| Program-to-program graph (CALL static and dynamic, XCTL, LINK, START, transaction to program) | navigation, units of work, order of migration |
| Program-to-data read/write matrix (files, tables, segments, queues) | data ownership, which is what bounded contexts are cut on |
| Job graph (job, step, program, datasets, utilities, condition codes) and scheduler graph | batch order and dependencies |
| Record layouts from copybooks, machine-readable (offset, length, type, scale, sign) | schema, loaders, comparators |
| Screen field inventory from maps | UI parity |
| Inventory of transaction-monitor commands per program | scope of the runtime to emulate or replace |
| Database schema extraction (DDL, DBD, PSB) | destination data model |
| Sources of non-determinism (clock, sequence numbers, uninitialized fields) | masks in the comparisons |
| Executable reference for batch programs (compile and run the legacy, record outputs) | the oracle for parity tests |
| Executable reference for online programs (run them with the monitor replaced by recording stubs, or an emulator) | the oracle for screen behaviour; usually the missing piece |
| Executable reference for messaging programs | same, for queues |
| Check of the reference against the real platform's rules (bytes the source does not determine, compiler divergences) | a wrong oracle approves wrong translations |
| Comparator and masks (byte-exact, record-aware) | the acceptance command |
| Data loaders and round-trip checks | legacy data into the destination store and back |
| Conformance checks on the destination stack | only approved technologies are used |

A capability that depends on running legacy code needs a statement of **what runs it** (compiler, version,
dialect options) and of what that runtime is known not to reproduce.
