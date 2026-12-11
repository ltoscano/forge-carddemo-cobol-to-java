# Review of #7 `prog-COBSWAIT`: merged

- **Checked**: `tools/queue.py review 7` (both checks green on head `870234b`, CLEAN, 5 files, 0 outside the unit, 1 missing: cost); the description in full; the whole diff (`Cobswait.java`, the service registration, `destination/translated/COBSWAIT`, the metrics note); each statement against `legacy/app/cbl/COBSWAIT.cbl:36-40`; `Text.move` and `Text.encode` of the shared core.
- **Found**: four statements followed one by one; MVSWAIT through `Platform.waitCentiseconds` (I13); its one recorded case passes. No test touched, no lock change.
- **Shared parts**: the agent says none; the review found one: `acceptFromSysin` (next SYSIN card, spaces at the end), needed again by CBPAUP0C (#53, `CBPAUP0C.cbl:189`). Merged and owed to next-wave (CW4, as AR1).
- **Parity given up, stated**: a SYSIN card whose first eight columns are not digits fails the step, where the legacy waits for some value (CW2, as CN3/CN4); the only legacy input, `00003600`, passes.
- **MISSING cost**: the same false report as CN10 and X5 (M68); accepted, CW4. Still owed: `MUST_SAY` in `tools/queue.py` should accept "attached later".
- **Done**: pull request #99 merged, issue #7 closed, branch deleted; CW1-CW3 copied to `decision-log.md`, CW4 added by the review.
- **Agent's run**: 753.7 s, of which about 9 minutes waiting for the checks of `main` (`issues/metrics/prog-COBSWAIT.md.metrics.json`); tokens and cost to be attached from its transcript.
- **Owed**: before #53 opens, one shared ACCEPT-FROM-SYSIN reading (or #53's issue names CW1 and `Cobswait.acceptFromSysin`); nothing else for this unit.
