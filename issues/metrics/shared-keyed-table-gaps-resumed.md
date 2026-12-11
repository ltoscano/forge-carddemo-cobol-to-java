# shared-keyed-table-gaps (#92): resumed run of the implementing agent

**Outcome: pull request opened.** The first run stopped (`needs-attention`) on a test of `users` that asserted STARTBR
at HIGH-VALUES = NOT_FOUND; the review of the stop (decision KR1) let this unit correct that one expectation. The
first run's note and metrics stay in `shared-keyed-table-gaps.md` and `shared-keyed-table-gaps.md.metrics.json`.

## What this run did

- Merged `origin/main` into the branch (no conflict).
- `UserSecurityFileIT.start_after_the_last_key_is_not_found` became
  `start_at_high_values_positions_at_the_end_not_verified_by_execution`: STARTBR at HIGH-VALUES = NORMAL, READNEXT
  right after = NOT_FOUND (unchanged), a READPREV on a new browse gives `USER0001`; the comment cites the CICS TS 6.x
  API reference (STARTBR RIDFLD, READNEXT NOTFND RESP2 80). Nothing else of that file changed in this run.
- Red on `main`'s code: the shared-core sources (main and test) put back to `origin/main` except
  `InMemoryFileBarrier`, `mvn clean verify -pl users -am -Dit.test=UserSecurityFileIT` in the test container:
  `start_at_high_values_positions_at_the_end_not_verified_by_execution:177 expected: NORMAL but was: NOT_FOUND`,
  17 run, 1 failure. Then the branch restored (`git status` clean).
- The acceptance command of the issue, in full, on the committed branch (see the pull request for its last lines).

## Found on the way

- A first try of the red run failed in `shared-core` for an unrelated reason: a `failsafe-summary.xml` left in the
  bind-mounted `target/` by the mutation run of the first session (7 failures) was read by a run that selected no
  test of that module. `clean` fixed it. Worth knowing for any run that selects tests with `-Dit.test`.

## Acceptance, on the committed branch (`tools/ci.sh CBACT02C CBACT03C COSGN00C COUSR01C COCRDSLC` and the count)

Every module green (`BUILD SUCCESS`); conformance 21 rules, 0 failed; gate: 8 translated programs, 107 parity tests
passed, 0 problems; `ci: OK`; count of test files implementing `FileBarrier`: 1; `acceptance exit=0`.
`tools/protected_paths.py --base origin/main`: 13 files changed, 0 protected.
