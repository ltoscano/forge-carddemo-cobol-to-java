# authorizations-dli-responses (#128), resumed: the hook written

Resumed after the review of the first stop (issue comment of 2026-12-02, decision ADRR1: the rule amended for get
calls; relabelled `ready`). The earlier note of this unit, `authorizations-dli-responses.md`, is kept.

Written, in `destination/authorizations/` only: the data package announces every DL/I call to the step's or task's
`Responses` (`DliPcb` get and update calls, `BatchPsb.checkpoint(String)`, `PsbScheduler.schedule`/`terminate`),
through new overloads `Dbpautp0.batch(..., Responses)` and `Dbpautp0.online(..., Responses)`; the old signatures
answer nothing. `ForcedIoArea` (new, package-private) builds the I/O area a forced normal get states in its detail
(`fields` or the whole area in hex). The rule is documented once, in `Dbpautp0` ("Forced answers"). DBUNLDGS uses the
hook; its local `dli` method is gone; its GSAM inserts stay where they were.

Tests: `DliResponsesIT`, 7 tests against the real database, all green; each was shown failing once (all seven
expected values altered in one run: 7 failures on the altered lines, then restored). Existing tests of the context
unchanged and green (Dbpautp0IT 14, DbunldgsIT 2, AuthFraudTableIT 5); DBUNLDGS parity 4 passed, 4 cannot be set up.

Run: `tools/ci.sh --quick authorizations DBUNLDGS` (QUICK OK), the acceptance command of the issue in full once
(`ci: OK`, exit 0; conformance 21 rules, 0 failed), `tools/protected_paths.py --base origin/main` (0 protected).

Not verified: no program other than DBUNLDGS uses the hook yet, so the rule against the scenarios of COPAUS0C,
COPAUS1C, COPAUA0C, CBPAUP0C, PAUDBUNL and PAUDBLOD is checked only statically (every detail form those scenarios
use is read by `ForcedIoArea` or named in the rule); it is judged when each of them is translated.
