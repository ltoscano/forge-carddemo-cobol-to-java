# prog-COUSR02C (#19): work note

Outcome: **pull request opened**, labelled `in-review`.

- Translated: `legacy/app/cbl/COUSR02C.cbl` (414 lines) into
  `destination/users/src/main/java/org/carddemo/users/programs/Cousr02c.java` (450 lines), registered by
  `destination/users/src/main/resources/META-INF/carddemo/programs/COUSR02C`; marker `destination/translated/COUSR02C`.
- `tools/ci.sh --quick users COUSR02C` on a clean commit: `gate: COUSR02C: 33 tests, 33 passed, 0 cannot be set up,
  0 failed`, `ci: QUICK OK`. The full acceptance run is the one of the pull request checks.
- `tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected.
- Shaped on `Cousr01c` (same module, same family): one `Run` per task, paragraphs as methods, RETURN/XCTL ending the
  task with an exception.
- Decisions (recorded in the pull request): one `UserSecurityFile` per task, so that the REWRITE finds the hold of the
  READ UPDATE (U6); a READ that fails leaves SEC-USER-DATA as it was, except the fields the test states with
  `into_after`; the commarea layout extended with CDEMO-CU02-INFO (`:50-58`); DISPLAY through the shared `Display`
  (CD5).
- Nothing written that is not specific to this unit.
