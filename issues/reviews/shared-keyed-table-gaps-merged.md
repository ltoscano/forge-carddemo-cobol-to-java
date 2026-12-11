# Review of #92 `shared-keyed-table-gaps`: merged

- **Checked**: `tools/queue.py review 92` (checks green, CLEAN, 15 files, 0 outside the unit, 0 missing); the description in full; the diff of `KeyedTable`, `TableBrowse`, `TableKey`, `Text`, `InMemoryFileBarrier`, the three `TestDatabase` and `UserSecurityFileIT`.
- **Found**: the four pieces as the issue asks. STARTBR at HIGH-VALUES positions at the end (primary key and alternate path), with the CICS passages and their addresses in the code and the pull request; tests labelled `not_verified_by_execution`; no scenario of the four programs contradicted. WRITE stores NULL (`Arrays.asList`). Scale guard from `information_schema.columns`, refusing only what the column would change. One `FileBarrier` implementation left in the tests (acceptance count 1).
- **Tests changed**: only the one KR1 authorized (`UserSecurityFileIT`), shown red on `main`'s code and green on the branch; the other test files only lose their barrier copy.
- **Shared parts**: the unit is the shared core. New contract for seven waiting units: `Text.HIGH_VALUE`, `Text.highValues`, `Text.isHighValues`, `sharedcore.testing.InMemoryFileBarrier`.
- **Parity given up**: none. Stated and not verified by execution: KG1-KG3 (CICS behaviour read from the manual).
- **Done**: pull request #96 merged, issue #92 closed, branch deleted; KG1-KG6 copied to `decision-log.md` (KR1 was already there).
- **Agent's runs**: 1357.4 s, 5.616 USD (stopped) + 489.3 s, 1.0675 USD (resumed), claude-opus-5-5; `issues/metrics/shared-keyed-table-gaps*.md.metrics.json`.
- **Owed**: nothing for this unit. The units held by it (NW2-2) can now be offered by `tools/queue.py next`.
