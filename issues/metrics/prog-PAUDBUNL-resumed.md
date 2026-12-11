# prog-PAUDBUNL (issue #50): resumed and translated

- Resumed on branch `prog-PAUDBUNL` after the "May go on" comment of the issue: what stopped the earlier run (no
  DL/I test hook, PDR1) is now #128 (`authorizations-dli-responses`), merged. Dependencies #128, #48, #71 closed;
  `main` green at `98e5857` (the one later commit, `05446fc`, touches only `issues/` and the decision log). Merged
  `origin/main` into the branch.
- Translated `PAUDBUNL.CBL` (317 lines) into `destination/authorizations/.../batch/PAUDBUNL.java`, on the shape of
  DBUNLDGS: DL/I calls through `Dbpautp0.batch(..., Psb.PAUTBUNL, ..., step.responses())`, which announces them
  (the hook of #128); OPFILE1 and OPFILE2 as `SequentialFile`s on DD OUTFIL1 (100 bytes) and OUTFIL2 (206 bytes).
- Added `PaudbunlIT` (4 tests, real database, sample unload): full unload in key order, failed GNP, failed root GN,
  failed OPEN of OPFILE2. Expected values from the sample bytes and the source lines.
- Quick run `tools/ci.sh --quick authorizations PAUDBUNL`: QUICK OK on a clean commit; gate PAUDBUNL 15 tests, all
  15 excused (`tests/cannot-set-up.json`). `tools/protected_paths.py --base origin/main`: 0 protected.
- Nothing written outside the unit; no shared piece needed.
