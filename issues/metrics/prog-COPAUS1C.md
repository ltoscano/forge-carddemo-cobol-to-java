# prog-COPAUS1C (issue #54): stopped before translating

- Taken from `ready`. All nine dependencies are closed (#136, #128, #48, #49, #98, #108, #85, #72, #120). `main` is
  green: the last run is on `98a98be`, and the commits after it up to `07d2798` touch only `issues/` and
  `decision-log.md`.
- Read: `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl` (604 lines); `destination/authorizations/CONTEXT.md`;
  the contracts of `sharedcore/program/` (`Reply`, `Task`, `Responses`, `Programs`); `sharedcore/online/Commarea`;
  the data package of the module (`Dbpautp0`, `PsbScheduler`, `DliPcb`, `DliResult`, `DliStatus`,
  `CommandInterface`, `ForcedIoArea`); the translations of COPAUS2C and COPAUA0C; the 34 scenarios of
  `tests/scenarios/COPAUS1C/` and their lines in `tests/cannot-set-up.json`; `ScenarioHarness` (how the task is built,
  the transfer and the commarea compared); `Region` (LINK); decision rows P13, I5, LR1, CD5, AU1, AU4, AUR1, AUR3, H8,
  HR1, BPR1-BPR3, M80, M81, PDR1, ADRR1, DLR1, DLR6, DCS1, DCS4, DCSR1, AVR1, AAR1, AAR3, AAR4.
- Stopped, under the skill's rules "the source contradicts a test" and "a change in a contract or in what judges the
  unit":
  1. The harness passes a commarea field given as `{"hex": ...}` to the program as its JSON text
     (`ScenarioHarness.java:388`, `strings()` at `:554-558`). `CDEMO-CPVD-PAU-SELECTED` X(08) then holds `{"hex":"`.
     This affects 31 runnable scenarios of COPAUS1C and 22 of COPAUS0C. No rule says how a binary PIC X field is held
     in a commarea map.
  2. Four runnable PF5 scenarios state `then.transfer` LINK COPAUS2C. The task ends with RETURN TRANSID CPVD
     (`:202-205`), and the contract carries a single transfer, so a faithful translation fails them.
  3. No contract or rule says how a LINK runs inside the task (I5), or how a forced LINK answer and its
     `detail.commarea` are taken. COPAUS1C is the only program that issues EXEC CICS LINK.
- The facts and a proposed `method` pull request are in the comment on #54. The issue is labelled `needs-attention`.
- No code written; no tests run. Nothing in the module changed.
