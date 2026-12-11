# prog-PAUDBUNL (issue #50): stopped before translating

- Taken from `ready`; dependencies #48 (`data-authorizations`) and #71 (`shared-batch-files`) closed; `main` green
  at `28496fa` (run of the merge of #118; the later commits up to `cd143ea` touch only `issues/`, `decision-log.md`
  and the diary, which the checks ignore).
- Read: `legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL` and its four copybooks (CIPAUSMY, CIPAUDTY,
  IMSFUNCS, PAUTBPCB), `destination/authorizations/CONTEXT.md`, the data package of the module (`Dbpautp0`,
  `BatchPsb`, `DliPcb`, `DliResult`, `DliStatus`, `PsbScheduler`), the contracts of `sharedcore/program/`,
  `sharedcore/batch/` (`BatchFile`, `SequentialFile`, `RecordLayout`, `BatchParagraphs`), the 15 scenarios of
  `tests/scenarios/PAUDBUNL/` and their reasons in `tests/cannot-set-up.json`, the harness (`ScenarioHarness`,
  `ScriptedResponses`), decision rows D5, PC1, PC10, CW4, IMS1, IMS2, IMS3, AU1 to AU8, AUR1, AUR2, NW7-4.
- Stopped (skill rule "something general that the shared core or the module lacks"): the DL/I calls of `DliPcb`
  are not announced to the test hook (`JobStep.responses()` / `Task.responses()`, decision PC1), and nothing says
  how a forced DL/I answer is taken (a status, and in `detail` the PCB fields such as `PAUT-KEYFB` or the segment
  of the I/O area such as `PENDING-AUTH-SUMMARY` in hex). PAUDBUNL tests PAUT-PCB-STATUS after each of its two calls
  (`PAUDBUNL.CBL:216-243`, `:260-284`). The frozen scenarios of seven programs force DL/I calls (COPAUS0C 104,
  COPAUS1C 80, COPAUA0C 66, PAUDBUNL 34, DBUNLDGS 25, PAUDBLOD 22, CBPAUP0C 10 entries), and DBUNLDGS (#51, same
  module, in progress at the same time) has two runnable scenarios that force `GN PAUTSUM0`. Writing the hook here
  would be the second copy of what the agent of #51 must write now. Facts and a suggested piece are in the comment
  on #50.
- No code written; no tests run. Nothing of the module changed.
