# shared-batch-helpers (issue #135): note of the work

Unit `shared-batch-helpers`, context `shared-core`: the four small helpers that the reviews of #32 and #31 owed to
the shared core (decisions CBR2, TVR2, NW9-1), and CBTRN01C moved onto the first three.

- Written: `RecordLayout.element(String)` (the private lookup made public) and `RecordLayout.field(String, Element)`;
  `FileStatus.invalidKey(String)` and `FileStatus.notInvalidKey(String)`; the new class
  `org.carddemo.sharedcore.codec.NumericDisplay` with `unsigned(long, int)`; `Text.isSpacesOrLowValues(String)`.
  Shared core main +108/-1 lines, test `SharedHelpersTest` (13 tests, 175 lines).
- Moved to it: CBTRN01C's four private helpers (`element`, `field`, `invalidKey`, `nines`) are gone (+12/-34 lines).
  The eight private `empty(String)` of online programs are left as they are, as the issue says. No test changed.
- Proof: one expected value mutated in each of the 13 test methods, the class run alone: 13 of 13 failed; file
  restored. Quick run `tools/ci.sh --quick transactions CBTRN01C`: `ci: QUICK OK`, SharedHelpersTest 13 green,
  CBTRN01C 8 of 8 in the gate. The full acceptance command was run once on the final commit (result in the pull
  request). `tools/protected_paths.py`: 6 files changed, 0 protected.
- Environment: nothing installed or downloaded.
- Decisions: in the pull request (1 to 7).
