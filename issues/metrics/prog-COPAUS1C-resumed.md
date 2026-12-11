# prog-COPAUS1C (issue #54): resumed after PS1R1/PS1R2, translated

- Resumed on the existing branch after the review's "May go on" (PS1R1 made by pull request #180, PS1R2). `main` merged
  in; all nine dependencies closed; the last run on `main` (`1afcc0a`, merge of #180) completed with success.
- Translated `COPAUS1C.cbl` (604 lines) into `destination/authorizations/.../online/COPAUS1C.java` (768 lines), with its
  registration file and `destination/translated/COPAUS1C`.
- Quick run `tools/ci.sh --quick authorizations COPAUS1C` on a clean commit: COPAUS1C 34 tests, 33 passed, 1 cannot be
  set up (`pf5-rereports-removed-fraud-and-accepts-fw`, H8), 0 failed; `ci: QUICK OK`. All 33 runnable scenarios
  passed at the first run of the translation; the only failure of that run was the missing `translated` marker.
- `tools/protected_paths.py --base origin/main`: 5 files changed, 0 protected.
- Not specific to the unit: one MOVE of an invalid packed field to an edited field (`approvedAmt`, reading as GnuCOBOL
  3.2 does, probe on the host); see the pull request.
