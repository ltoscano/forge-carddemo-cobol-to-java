# prog-COUSR00C (issue #20): pull request opened

Translation of COUSR00C (`legacy/app/cbl/COUSR00C.cbl`, 695 lines, online, transaction CU00, map COUSR0A) into
`destination/users/src/main/java/org/carddemo/users/programs/Cousr00c.java` (650 lines), registered by
`destination/users/src/main/resources/META-INF/carddemo/programs/COUSR00C`; `destination/translated/COUSR00C` added.

Quick run on the committed branch (`tools/ci.sh --quick users COUSR00C`): module tests green,
`gate: COUSR00C: 43 tests, 43 passed, 0 cannot be set up, 0 failed`, `ci: QUICK OK`.
`python3 tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected. The full run is the checks of
the pull request.

One red run on the way: `pf8-at-bottom-ignores-receive-mapfail` (RECEIVE forced MAPFAIL) states the input area in
the detail itself (`PAGENUMI`, `USRIDINI`, `USRID01I`), not under `COUSR0AI`; the RECEIVE now takes either.

Not run here: `destination/ui/check.sh` (decision UR2 leaves it to the review of this unit).
