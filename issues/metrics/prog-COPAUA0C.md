# prog-COPAUA0C (issue #55): metrics note

Outcome: **stopped** (`needs-attention`), no pull request. The translation is written and pushed on branch
`prog-COPAUA0C`; 14 of the 19 runnable scenarios pass, 5 fail on what the scenarios state, not on a defect found in
the translation. The empty marker `destination/translated/COPAUA0C` is **not** committed: whoever resumes adds it.

- Translated: `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl` (1026 lines) and its copybooks CCPAURQY,
  CCPAURLY, CCPAUERY, CIPAUSMY, CIPAUDTY, CVACT01Y, CVACT03Y, CVCUS01Y, into
  `destination/authorizations/src/main/java/org/carddemo/authorizations/online/COPAUA0C.java`, registered by
  `destination/authorizations/src/main/resources/META-INF/carddemo/programs/COPAUA0C`.
- Built only on what was there: `MqCalls`, `Mqtm`, `Mqod`, `Mqmd`, `Mqgmo`, `Mqpmo`, `MqConstants`, `CicsTime`,
  `StringStatement` (WITH POINTER), `Functions.numval`, `NumericEdit`, `Store`, `RecordLayout`
  (`COPAUA0C:PENDING-AUTH-SUMMARY`, `COPAUA0C:PENDING-AUTH-DETAILS`), `Cics`, `Dfhresp` of the shared core;
  `Dbpautp0.onlineCommands`, `PsbScheduler`, `DliPcb` of the module; `CardCrossReferences` (cards api), `Accounts`,
  `Customers` (accounts api). Written in the program and specific to it: the UNSTRING of `:354-374` (only COPAUA0C
  uses UNSTRING in the legacy: `grep -rli UNSTRING legacy/app`), WRITEQ TD CSSL as a `Reply.Message` (the shape of
  CORPT00C's WRITEQ TD JOBS).
- One run of `tools/ci.sh --quick authorizations COPAUA0C` (3 min 29 s): `COPAUA0C: 30 tests, 14 passed, 11 cannot be
  set up, 5 failed`; every other program green (36 translated, 698 tests passed).
- The 5 failures, in three groups (details in the comment on #55):
  1. `approve-account-boundary-and-insert-new-summary`, `missing-customer-still-approves`,
     `negative-amount-is-approved`: PA-AUTH-STATUS and PA-ACCOUNT-STATUS expected as spaces in a new summary; the
     source never writes them (INITIALIZE ... REPLACING NUMERIC DATA BY ZERO, `:802-803`; area without VALUE,
     `:192-193`), so they hold what the storage held at the start of the task: LOW-VALUES by the model of the
     translations (RA3, TL5, AV1, IC-2), spaces by the reading of the scenarios (and CB2, SB5). Open question IC-R3.
  2. `existing-summary-wins-and-tc-is-rescheduled`: forces FW on GU, REPL and ISRT and expects their effects; by
     the rule of the data access (Dbpautp0, "Forced answers" (1), decisions PC1, ADRR1) a forced status other than
     spaces is not performed, so the GU fills nothing (program check on the empty I/O area) and nothing is written.
  3. `summary-replace-fails-after-reply`: forces DA on REPL and expects the I003 error path; under the EXEC DLI
     command interface (AUR3, DCS1-DCS7) DA is not returned and the task abends DHDA. DCSR1 deferred exactly this
     scenario, believing it not runnable; `tests/cannot-set-up.json` gives it no reason, so it is runnable.
- The full `tools/ci.sh` was not run (no pull request).
