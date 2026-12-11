# authorizations-dli-responses (#128): stopped before writing code

The issue asks for one rule for a forced DL/I answer, starting from DB3/DB4 (`DBUNLDGS.java:241`): a forced status of
spaces is performed, the database's answer kept, an I/O area given in `detail` not applied; and to stop if a runnable
scenario of the seven programs contradicts it.

Twelve runnable scenarios do, in COPAUS0C (5) and COPAUS1C (7): they force a normal GNP on an empty hierarchical
database (no segment in `given.data`) and give the segment only as `detail.fields`; the screen and commarea they
expect come from that segment (`COPAUS0C.cbl:461-464, 531-533`, `COPAUS1C.cbl:495-498, 286, 295`). Under the rule as
written no translation can turn them green. The scenarios, the counts and the two options (amend the rule for get
calls, overturning DB4; or keep it and make the twelve not runnable) are in the comment on issue #128.

Read: the issue, `destination/authorizations/CONTEXT.md`, `Responses`, `JobStep`, `Task`, the whole data package
(`Dbpautp0`, `DliPcb`, `BatchPsb`, `PsbScheduler`, `DliResult`, `DliStatus`), `DBUNLDGS.java`, the forced-answer
handling of `SequentialFile`/`BatchFile` and `Cics.area`, rows PC1, PDR1, NW8-1, DB1-DB8, and `given.responses` of the
seven programs against `tests/cannot-set-up.json`.

Written: nothing but this note. Not run: no build, no test (nothing to build).
