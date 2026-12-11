# prog-DBUNLDGS (#51): note of the run

- What was written: `DBUNLDGS` in module `authorizations`, package `batch` (329 lines of Java for 366 lines of COBOL),
  registered by `META-INF/carddemo/programs/DBUNLDGS`; `destination/translated/DBUNLDGS`; one integration test class,
  `DbunldgsIT` (2 tests, real database, sample unload of DBPAUTP0).
- Parity: 8 scenarios; the 2 that can run (root GN answers GE, root GN answers FW) are green; 6 cannot be set up
  (IMS segments in `given.data`, and a PCB condition before the first call). The quick run ended `ci: QUICK OK`.
- Decisions DB1-DB8 are in the pull request. The main one, DB1: the GSAM inserts are translated in the program, over
  the shared core's `SequentialFile` on the DD2 of each GSAM DBD (PASFILOP, PADFILOP). Only DBUNLDGS uses GSAM in the
  whole legacy, so this code is specific to the unit. The job unit `batch-jobs-ims-db2` binds the DDs.
- Not specific to the unit: the announcement of each DL/I call to `JobStep.responses()`, with a forced status and key
  feedback applied to the PCB fields the program reads (`Run.dli`, about 20 lines). `DliPcb` does not announce, so every
  program that calls DL/I needs the same thing. PAUDBUNL (#50) is translated at the same time.
- Not done: the two integration tests were not run red once with a changed expected value. The full `tools/ci.sh` was
  not run here; the checks of the pull request run it.
