# shared-keyed-table-gaps (#92): run of the implementing agent

**Outcome: stopped, `needs-attention`.** The four pieces are written and committed on branch
`shared-keyed-table-gaps`; no pull request. A test of context `users`,
`UserSecurityFileIT.start_after_the_last_key_is_not_found`
(`destination/users/src/test/java/org/carddemo/users/data/UserSecurityFileIT.java:162-169`), asserts that STARTBR
with a key of HIGH-VALUES on a non-empty file answers NOT_FOUND; piece (1), following the CICS reference, answers
NORMAL. The issue says that a test of a context turned red by (1)-(3) is a finding: stop, comment, do not change what
the test asserts. The comment on #92 gives the facts and the passages.

## What was done

- (1) STARTBR at HIGH-VALUES: `TableBrowse.Origin.END`, `TableKey.isHighValues`, `Text.highValues` /
  `isHighValues` / `HIGH_VALUE`; primary key and alternate index path.
- (2) WRITE of NULL: `Arrays.asList` in place of `List.of` (`KeyedTable.write`); REWRITE already accepted nulls.
- (3) Scale guard: `KeyedTable.values` checks each number against `numeric(p,s)` read from
  `information_schema.columns`, cached per table.
- (4) `org.carddemo.sharedcore.testing.InMemoryFileBarrier` in the test-jar; the five copies removed (the three
  `TestDatabase.Barrier` kept as empty subclasses, because other test files of those modules, which this unit may not
  touch, name `TestDatabase.Barrier`). Count of the acceptance command: 1.

## What ran (all in containers, on the committed branch)

- `tools/ci.sh` on the untouched branch before any change: `ci: FAILED` in the conformance phase (integration tests;
  the log was overwritten by a later invalid run, so the cause is not known). A fresh clone of `main` run again later:
  `ci: OK` (21 rules, 0 failed; gate 7 translated, 94 tests passed). The first failure was transient and not
  reproduced.
- `tools/ci.sh CBACT02C CBACT03C COSGN00C COUSR01C COCRDSLC` with the change: `ci: FAILED`, because of the one test of
  `users`; the build stops there, so the conformance integration phase and the parity tests did not run.
- `mvn -fae verify` in the test service: every module before `users` green (shared-core with `KeyedTableIT` 21/21, of
  which 6 new; accounts, cards, transactions green with the shared barrier); `users` 16/17; `online`, `batch`,
  `loader`, `parity-tests`, `architecture-tests` skipped (they depend on `users`).
- Mutation run (four mutations at once, one per piece, then reverted): the 8 targeted tests of `KeyedTableIT` red.

## Not done

- The parity tests of the five programs of the acceptance command did not run with the change (blocked by `users`).
- The phase marks 4/6 and 5/6 were written at the stop, not when the work of phase 3/6 ended: phase 3 includes the
  proofs.
- Model and token counts of this session are what `run_metrics.py` reports; nothing estimated here.
