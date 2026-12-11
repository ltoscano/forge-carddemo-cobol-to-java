# prog-CBACT02C (issue #2): metrics note

Outcome: **stopped**, label `needs-attention`. The translation is done and its two recorded cases pass, but
`tools/ci.sh CBACT02C` cannot exit 0 without changing a protected test.

- Translated: `legacy/app/cbl/CBACT02C.cbl` (178 lines) and `CVACT02Y.cpy` into
  `destination/cards/src/main/java/org/carddemo/cards/batch/CBACT02C.java` (279 lines), registered in
  `destination/cards/src/main/resources/META-INF/services/org.carddemo.sharedcore.program.BatchProgram`;
  unit tests `CBACT02CTest.java` (98 lines, 3 tests) for what the recordings do not reach.
- Gate: `CBACT02C: 2 tests, 2 passed, 0 cannot be set up, 0 failed`.
- Blocking: `ReferenceHarnessProofIT.no_stand_in_is_registered_as_an_implementation`
  (`destination/parity-tests/src/test/java/org/carddemo/paritytests/ReferenceHarnessProofIT.java:113-116`) asserts
  that no program with recorded cases has any implementation; `ScenarioHarnessProofIT:180-185` asserts the same for
  programs with scenarios (batch and online). Both hold only while nothing is translated.
- Runs of `tools/ci.sh`: one on the untouched base (`ci: OK`, 3 min 34 s), one with the translation (`ci: FAILED`
  on that test only; conformance fails for the same reason, through its `testcontainers` rule that runs the
  integration tests).
