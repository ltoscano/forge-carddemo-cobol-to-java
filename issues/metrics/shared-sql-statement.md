# shared-sql-statement (#102): note of the work

Package `org.carddemo.sharedcore.sql` in the shared core (`ExecSql`, `SqlCursor`, `Sqlca`, `SqlCodes`) and
`uow/StepUnitOfWork` (the unit of work of a batch step on DB2 data, policy BATCH_STEP_RECOVERABLE, F9, which had no
implementation). 679 lines of main code, 445 of tests (`ExecSqlIT`, 18 tests on the real database; `SqlcaTest`, 4).

What happened, in order:

1. Read the issue, decisions TTR1 and NW4-1, the agent's comment on #11, the SQL paragraphs of COTRTUPC, COTRTLIC,
   COBTUPDT, COPAUS2C, and the forced SQL answers of their scenarios (codes -180, -204, -501, -532, -551, -803,
   -805, -904, -911, +1, +100; resources are tables as the source names them, and cursor names).
2. Read the IBM Db2 13 for z/OS pages for +100, -532, -803, -911, -913 and the SQLCA fields (addresses in the pull
   request).
3. First quick run hung for about ten minutes: a test that failed left its unit of work bound to the thread, the next
   test's `TRUNCATE` ran inside it, and the deadlock test then waited on that lock forever. Fixed in the tests
   (every unit of work released in `finally`, a check after each test, `@Timeout(60)`); the run was stopped by hand.
4. Second run: the DELETE refused by `ON DELETE RESTRICT` answers PostgreSQL SQLSTATE 23001 (restrict_violation),
   not 23503 as the issue and the comment on #11 assumed (23503 is NO ACTION). Mapped both to -532 on DELETE.
5. Third run green (22 tests). Two mutation runs showed every test failing at least once (17 + 4 mutations of the
   implementation, logs `.ci-mutations.log`, `.ci-mutations-2.log`, not committed).
6. Acceptance command run in full on the committed branch.

Not measured: the token use and cost of this session (attached after the run by the loop, `RUN_METRICS_TOKENS=later`).
