# prog-CBTRN03C (#34): note of the work

- Translated `legacy/app/cbl/CBTRN03C.cbl` (649 lines, batch, the transaction detail report) into
  `destination/transactions/src/main/java/org/carddemo/transactions/batch/CBTRN03C.java` (612 lines), registered by
  `META-INF/carddemo/programs/CBTRN03C`, marked by `destination/translated/CBTRN03C`.
- Dependencies #1, #29, #119, #71, #135 closed; `main` green (run on 19810ee; the two later commits touch only
  `issues/` and `decision-log.md`).
- Quick run `tools/ci.sh --quick transactions CBTRN03C`: first run 11 of 11 tests of CBTRN03C passed, failing only
  because `destination/translated/CBTRN03C` was missing; second run, on a clean committed tree, `ci: QUICK OK`.
  `tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected.
- Nothing written that is not specific to the unit. No test, recording or scenario touched.
- Duration and cost: in `prog-CBTRN03C.md.metrics.json` (tokens attached after the run).
