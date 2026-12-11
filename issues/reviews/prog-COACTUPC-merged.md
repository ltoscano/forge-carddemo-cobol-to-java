# Review of #28 `prog-COACTUPC`: merged

- **Checked**: `tools/queue.py review 28` (both checks green on head `df27f70`, run 46876117134, 17m6s, CLEAN, 20 files, 0 outside the unit, 0 missing); the description in full; the diff since AUPR5's head `bfb09a6` in `destination/accounts`.
- **AUPR5 answered**: the copybook comparison moved unchanged from `CsLkpCdyTest` to `CsLkpCdyIT`, failing (not skipping) without `LEGACY_DIR` or the copybook; conformance now 21 rules, 0 failed.
- **Gate**: COACTUPC 166 tests, 164 passed, 2 cannot be set up (excused by the issue), 0 failed; 44 programs, 0 problems.
- **Found**: nothing to send back. No scenario id of the 166 in `COACTUPC.java`; nothing under `tests/`; no lock change; parity given up stated (AUD1 unverified on z/OS, AUD5 keeps the legacy's misalignment).
- **Shared parts**: `LocalFunctions` and `CsLkpCdy` have one user, kept. The letters-to-spaces conversion has now two short copies (COCRDUPC, COACTUPC) and no third user in `legacy/`: owed, not blocking, to the next shared-core unit of the online side (AUPR6).
- **Base**: `main` gained #171 and #172 after the checks ran (CBTRN02C in `transactions`, scenarios of two untranslated programs): merged without re-running, as T2R3.
- **Done**: pull request #167 merged (`486db88`), issue #28 closed, branch deleted; AUD1-AUD10 copied to `decision-log.md`, AUPR6 for the review.
- **Agent's runs**: 227.3 s (stopped, AUPR1), 1726.9 s (translated, stopped, AUPR3), 175.8 s (pull request), 583.9 s (correction after AUPR5); cost attached later from the transcripts (`issues/metrics/prog-COACTUPC*.md.metrics.json`).
- **Owed**: the shared letters-to-spaces conversion (AUPR6, to next-wave); `main` is checked by the loop after the last review of the wave.
