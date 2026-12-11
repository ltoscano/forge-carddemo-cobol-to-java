# authorizations-dli-command-statuses (#136): the EXEC DLI command interface

Written, in `destination/authorizations/` only: `CommandInterface` (new, public) holds IBM's list of the statuses
returned in DIBSTAT (15, read from the topic "Specifying the DL/I interface block (DIB)" on 2026-12-02; it says what
the council of AUR3 quoted) and the rule for the others: rollback of the unit of work, then `Abend` U1041 in batch, DH
and the status online. EXEC DLI callers take it through two new factories, `Dbpautp0.batchCommands` and
`Dbpautp0.onlineCommands`; `DliPcb` (every get and update call), `BatchPsb.checkpoint` and `PsbScheduler.terminate`
pass their final status through it; SCHD is not checked (all six SCHD of the online programs say NODHABEND).
`DliStatus` names the eleven listed statuses it lacked. The CBLTDLI access (`Dbpautp0.batch`, `Dbpautp0.online`) and
its signatures are unchanged.

EXEC DLI commands counted in the sources: CBPAUP0C 5, COPAUA0C 8, COPAUS0C 6, COPAUS1C 7 (as AUR3 counted).

Tests: `DliCommandStatusesIT`, 5 tests on the real database, green. Each shown failing once: one expected value
altered in each test, in one run: 5 failures, then restored. The backout is checked inside the unit of work, before
whoever runs the program abandons it: with the rollback removed from `CommandInterface`, 3 of 5 failed (the three
abend tests), then restored. Existing tests of the context unchanged and green (Dbpautp0IT 14, DliResponsesIT 7,
DbunldgsIT 2, AuthFraudTableIT 5); DBUNLDGS parity 4 passed, 4 cannot be set up.

One false start: the online test first ran with a step unit of work open on the same thread; the task's unit of work
joined it and its rollback undid nothing (test red). The step's unit of work is now begun only by the batch tests.

Not verified by execution: there is no IMS here. Eight scenarios of the waiting programs force a status that is not
in the list (GP: CBPAUP0C 1, COPAUS1C 6; DA: COPAUA0C 1) and expect the program's own error path; all eight are
in `tests/cannot-set-up.json` today, so nothing runnable contradicts the rule; they will when the harness learns the
hierarchical store (AUR3 part c).
