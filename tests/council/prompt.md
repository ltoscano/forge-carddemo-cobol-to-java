You are asked to contest three design decisions of a COBOL-to-Java migration before they are fixed for every
agent that will translate a program. You are read-only: do not modify any file. Read the files named; argue
from them, cite `path:line`. Be brief and concrete.

Context: `legacy/` is AWS CardDemo (COBOL, CICS, VSAM, JCL; also IMS, DB2, MQ). Programs that could be run
were recorded off the mainframe with GnuCOBOL: `references/cases/<PROGRAM>/<case>/case.json` (inputs per DD
name, PARM, clock, stdin), `result.json` (exit status, outputs, `written_by_the_program`, volatile byte ranges),
`outputs/<DD>` (files in the legacy format, EBCDIC cp037), `sysout.txt` (the job log); stubs that stood in for
platform routines are in `references/stubs/` (CEE3ABD prints a line and exits 99; MVSWAIT prints a line). The
reference runner is `.claude/skills/legacy-references/scripts/reference.py` (function `run`). Programs that
could not be run (CICS online, IMS, DB2, MQ) get declarative scenarios from another model, in the format
described at the top of `.claude/skills/parity-tests-2-java/scripts/scenarios.py`; an example answer is
`.claude/skills/parity-tests-2-java/references/trial-COSGN00C/scenarios.json`. The destination is
`destination/` (Java 25, Spring Boot, PostgreSQL); keyed files become tables (`data/tables.json`), loaded and
unloaded byte for byte by `destination/loader/src/main/java/org/carddemo/loader/KeyedFileLoader.java`. The
shared core has the record-file semantics: `destination/shared-core/src/main/java/org/carddemo/sharedcore/file/`.
Earlier decisions: `decision-log.md` (in particular S9, S13, F9, R2, R3, R6, M30, M31).

The three decisions, all written as Java in
`destination/shared-core/src/main/java/org/carddemo/sharedcore/program/` (read every file there):

P1. The launch contract of a batch program: `BatchProgram.run(JobStep)` returns the RETURN-CODE;
    `JobStep` = program, PARM text, `java.time.Clock`, SYSIN reader, one `Dataset` per DD name the program
    declares (a table of tables.json or a sequential file in the legacy format, possibly not allocated, which
    is how a missing dataset gives status 35), a `JobLog` (one line per DISPLAY), a `Platform` (CEE3ABD as
    `abend`, which throws `Abend`; MVSWAIT as `waitCentiseconds`), and a `DataSource`.
    Options considered: (a) this; (b) Spring Batch `Job` beans launched by name with job parameters, the
    harness reading the database and files afterwards; (c) a process boundary (`docker compose run batch
    <PROGRAM>`) with files mounted. Chosen (a): a plain interface the harness can call in-process with its own
    database, clock and job log; the batch application can wrap it in a Spring Batch step later.
    The test harness will reproduce the stubs' lines through its `Platform` (so the job log stays comparable
    line by line), map an `Abend` to exit status 99 as the stub did, and compare outputs byte for byte after
    unloading the tables.

P2. The interaction contract of an online program: `OnlineProgram.handle(Task)` returns a `Reply`.
    `Task` = transaction id, commarea by legacy field name (empty on first entry), a stimulus (key pressed with
    map and fields by legacy name; message got from a queue; a call), a clock, a DataSource. `Reply` = last map
    sent (mapset, map, fields by name, cursor, SEND options), last text sent, transfer (XCTL/LINK/RETURN/START,
    program, transid), commarea passed, messages put. Data changes are read from the database.
    Options considered: (a) this; (b) commarea and map as raw byte arrays in the legacy layout; (c) an HTTP/JSON
    API of the future UI. Chosen (a): scenarios are written in legacy field names; bytes would force every test
    to know the copybook offsets; an HTTP API is a later design.

P3. How a test finds the implementation of a program: `java.util.ServiceLoader` over `BatchProgram` and
    `OnlineProgram`, matched on `name()`; none found -> the test fails with `<PROGRAM> is not translated yet`
    (never skipped); stand-ins used to prove the harness are passed directly, never registered.
    Options: (a) ServiceLoader; (b) Spring component scan by bean name; (c) a naming convention and
    reflection (`org.carddemo.<context>.<Program>`). Chosen (a): no Spring context needed in tests, and a
    duplicate is detected.

For each of P1, P2, P3 answer: AGREE or DISAGREE, then what is missing or wrong, with the evidence. In
particular look for: behaviour of the recorded cases or of the scenarios that the contract cannot express
(for instance a program that is called with USING parameters, a SEND with several maps in one task, READ
UPDATE held across tasks, a SYNCPOINT or ROLLBACK, a program that writes a file and abends, the variable-length
file kept `as_is`, a DD opened EXTEND, a GDG), and anything that would let a wrong translation pass. Do not
propose a general framework; keep to what the cases and scenarios need.
