# data-transaction-types (#11): stopped

The run stopped before any code was written: the shared core has no statement on a legacy SQL table with DB2
statement atomicity and the SQLCODE the programs test, and that piece is general (data-authorizations and
COPAUS2C need it as well). Rule 4 of the issue forbids a local copy.

- Read: the issue, `CONTEXT.md`, the contracts of the program package, `TaskUnitOfWork` and `UnitOfWorkPolicy`,
  V3 of the loader, the EXEC SQL statements of COBTUPDT, COTRTLIC and COTRTUPC, the scenarios of the three
  programs (forced SQLCODEs 0, +1, +100, -204, -501, -532, -551, -803, -805, -904, -911), and decision rows D14,
  S3, S13, F9, U5 and K2.
- Ran: a probe on the pinned PostgreSQL image. After a statement fails in a transaction, every later statement is
  refused and COMMIT rolls back; a savepoint around the failing statement keeps the unit of work usable. The
  output is in the comment on issue #11.
- Dependencies #70, #92 and #74 were closed. The CI run of `main` on 452044f was in progress at the stop.
- Decision taken: stop, rather than write a SQLCODE mapping and statement savepoints in the module (rule 4; M44
  is what happened when two units each wrote their own keyed-file access).
- Written that is not specific to this unit: nothing.
