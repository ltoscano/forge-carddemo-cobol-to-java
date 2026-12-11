# data-authorizations (#48): note of the run

- What was written: the DL/I access to the IMS database DBPAUTP0 in module `authorizations`, package `data`
  (`Dbpautp0`, `DliPcb`, `BatchPsb`, `PsbScheduler`, `DliResult`, `DliStatus`, `SegmentTable`). It answers the calls the
  eight programs make: GU, GN, GNP (unqualified and qualified), REPL, DLET, ISRT (root, child under the current root,
  child under a qualified root), CHKP, SCHD and TERM. Also the two statements of COPAUS2C on CARDDEMO.AUTHFRDS
  (`AuthFraudTable`, `DclAuthfrds`), run through `ExecSql`.
- Tests: 19 integration tests against the real database (`Dbpautp0IT` 14, `AuthFraudTableIT` 5), on the sample unload
  of DBPAUTP0. All green at the first quick run. Each was shown red once by one changed expected value (19 of 19 red),
  then put back.
- Decisions A1-A11 are in the pull request. A2 (DJ after a GE) and A3 (CHKP loses the position) contradict five
  scenarios of CBPAUP0C (#53), which are "not verified by execution". These must be settled before that unit is
  opened.
- Not specific to the unit: `SegmentTable` repeats the mapping rule of the loader's `SegmentCodec`. The loader cannot be
  a dependency of a context.
- Not done: no program was translated (none is part of this unit); nothing of GSAM (unit `batch-jobs-ims-db2`).
