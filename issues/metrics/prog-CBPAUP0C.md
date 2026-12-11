# prog-CBPAUP0C (issue #53): stopped before translating

- Taken from `ready`; dependencies #136, #128, #48 and #71 closed; `main` green at `3639fbf` (run of the merge of
  #157; the later commits up to `0f1c0f3` touch only paths the checks ignore).
- Read: `legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl` whole, `CIPAUSMY.cpy`, `CIPAUDTY.cpy`,
  `jcl/CBPAUP0J.jcl`, `destination/authorizations/CONTEXT.md`, `Dbpautp0`, `BatchPsb`, `DliPcb` (public calls),
  `DliResult`, `DliStatus`, `JobStep`, the 26 scenarios of `tests/scenarios/CBPAUP0C/` and the batch part of
  `ScenarioHarness`, decision rows S2, F9, CW1, CW4, NW4-3, IMS6, AU2, AU3, AUR1 to AUR4, H4, HR1, PDR1, DLR1, DLR7,
  DCS5, DCSR1, NW13-1 to NW13-3.
- Stopped, two facts, both on SYSIN (details in the comment on #53):
  1. The source contradicts how its tests are run. CBPAUP0C reads its control card with `ACCEPT PRM-INFO FROM
     SYSIN` (`CBPAUP0C.cbl:189`); the job passes it in-stream (`CBPAUP0J.jcl:36-37`), and the only PARM of the step
     is the region controller's (`CBPAUP0J.jcl:24-25`). The scenarios carry the card as `when.parm`, and the harness
     puts that in `JobStep.parm()` with an empty SYSIN (`ScenarioHarness.java:344-345`). A faithful translation reads
     no card and prints `CBPAUP0C PARM RECEIVED :` and 17 spaces; every runnable scenario expects the card back.
     Reading `JobStep.parm()` instead would bend the code to the harness.
  2. Nothing in the shared core reads SYSIN (`JobStep` gives only the reader); the one reading is the private
     `Cobswait.acceptFromSysin` in `no-shared-data`. CW4 asked for a shared reading before #53 opened, or for this
     agent to stop; NW4-3 asked the wave that opens #53 to check again, and wave 13 (NW13-3) does not mention it.
- No code written; no tests run. Nothing of the module changed.
