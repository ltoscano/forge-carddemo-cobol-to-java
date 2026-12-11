You are an adversarial reviewer in a council on migration decisions. Read-only: do not modify anything.

Context. `legacy/` holds a mainframe application (COBOL, CICS, JCL, VSAM, plus optional DB2, IMS and MQ
modules) to be migrated completely to Java 25, Spring Boot, Spring Batch, PostgreSQL, Apache Artemis and an
Angular front end, in containers. The goal is the same artefacts and the same behaviour, with a method that
must stay light enough for systems with thousands of programs. `suggested-destination-stack.md` (section 9)
lists 16 open questions; `program-cards/` has one card of facts per program; `bounded-contexts/` has the
contexts. Below is the choice proposed for each question, with the options considered.

Your task: contest each choice **on the sources**. For each of the 16: say AGREE or DISAGREE; if you
disagree, give the option you would choose and the evidence (`path:line` in `legacy/` or in the documents)
or the concrete failure the proposed choice leads to. Look in particular for: a choice that contradicts
what the legacy code actually does; a choice that silently gives up observable behaviour; two choices that
contradict each other; a choice that is heavier than needed; an option nobody listed. Do not be polite and
do not restate the choices. End with the three choices you consider most dangerous. Answer in English, at
most about 900 words.

Principle used: observable behaviour on the normal paths is kept exactly. A deviation is accepted only where
the legacy behaviour is an artefact of the platform's configuration rather than of the program's logic, and
every deviation is recorded.

| # | Question | Options | Proposed choice and reason |
|---|---|---|---|
| S1 | Row-level counterparts of section 4 marked "not confirmed" and conformance rules with status `proposed` | approve as written / revise one by one | Approve as written (the user approved the document); each can be reopened by a later step with evidence |
| S2 | IMS data model | segment tables with a DL/I-like repository API / JSONB document per root | Segment tables, one per segment type, parent key plus sequence, and a repository that reproduces GU/GN/GNP/ISRT/REPL/DLET including position; JSONB would hide the order and make segment-level comparison impossible |
| S3 | Collating order that is the truth for parity | EBCDIC / ASCII accepted as deviation | EBCDIC (cp037). One shared comparator in the destination for every key comparison, browse and sort; the reference is produced so that it orders in EBCDIC (how: to be verified in the reference step); where the data present make both orders equal the test says so |
| S4 | Scheduling of job chains | Spring Batch flows triggered by: a separate scheduler container / CI / host cron / configuration-driven triggers inside the batch application | Chains as Spring Batch flows; triggers inside the batch application from a calendar in configuration, disabled by default, plus launch by command; no extra component and no new credentials |
| S5 | CEMT close/open of the online files around batch | drop / reproduce with a maintenance flag | Drop, recorded deviation: the close exists because VSAM files cannot be shared with batch; PostgreSQL does not need it. Online users are no longer blocked during batch |
| S6 | CBTRN01C, started by no job | migrate as a job without schedule / treat as dead code | Migrate (scope is everything), in context `transactions`, with the DD names bound as POSTTRAN binds the same names for CBTRN02C, recorded as an assumption |
| S7 | COCRDSEC (transaction CDV1) not in the tree | nothing to migrate / stub | Nothing to migrate; the transaction id is not carried over; recorded |
| S8 | Code page of the EBCDIC data files | assume cp037 / ask the data owner | Assume cp037 and verify with a round trip against the ASCII copies before any load; the load fails on a mismatch |
| S9 | Executable reference for online (CICS), IMS, MQ and DB2 programs | build a CICS/DL/I/MQ stub runtime to execute the COBOL / source-derived cases | No emulator. File-only batch: executable reference with GnuCOBOL, with small stubs for the assembler routines and CEE3ABD. Online, IMS, MQ, DB2: test cases derived from the source by a model different from the one that implements, reviewed adversarially; the limit is declared in every report |
| S10 | Sign-on: passwords in plain text, compared upper-cased, no lockout | keep / hash / hash and lockout | Keep for parity now (the user-maintenance screens read and show the stored value); hashing is a recorded change to make after parity is proven |
| S11 | Order of duplicates on the 3 non-unique alternate indexes | primary-key order / order of insertion | Order of insertion: a monotonically increasing sequence column, initial load in primary-key order (what BLDINDEX gives), later inserts appended |
| S12 | Compiler options of the original build, not in the tree | ask / assume IBM defaults | Assume the Enterprise COBOL defaults TRUNC(STD), ARITH(COMPAT), NUMPROC(NOPFD), as a documented assumption |
| S13 | Online files are RECOVERY(NONE): a rollback does not undo writes already made | reproduce the non-atomic behaviour / atomic transactions | Atomic, recorded deviation: the programs issue the rollback intending atomicity and the file definition defeats it; differences appear only on failure paths, whose tests assert the destination behaviour |
| S14 | IBM MQ developer image (IBM licence) as a reference for MQ semantics in tests | allow / do not use | Do not use; MQ behaviour comes from the source-derived cases of S9 |
| S15 | External effects: FTP, TXT2PDF | perform / hand to the platform / text only | FTP: the job writes the file to an outbound volume and does not transfer it. TXT2PDF: a PDF is produced with an open-source library and parity is checked on the extracted text |
| S16 | Evidence of the user's confirmation of the stack | sufficient / confirm again | Sufficient: the user approved the document again on 2026-11-28, recorded in the decision log |
