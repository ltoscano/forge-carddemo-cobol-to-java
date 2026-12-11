# prog-COPAUA0C (issue #55): note of the second resumed run

Review of pull request #168 (AAR6-AAR8) found one scenario wrong and the translation right; pull request #171
(PUR6) set the two correlation ids to 24 characters, and #55 was released with "May go on". What was left: bring
#168 up to date with `main` and wait for its checks on the new head (AAR8). This run did only that.

- Fast-forwarded the clone to the reviewer's merge `3da3673`, then merged `origin/main` (`213d34f`, which holds
  #171): no conflict; the translation (`COPAUA0C.java`, 943 lines) and its registration are unchanged.
- `tools/ci.sh --quick authorizations COPAUA0C`: `COPAUA0C: 30 tests, 19 passed, 11 cannot be set up, 0 failed`;
  `44 programs, 39 translated (890 tests passed), 5 not translated; 0 problems`; `ci: QUICK OK`.
- `python3 tools/protected_paths.py --base origin/main`: `7 files changed, 0 of them protected`.
- No new decision: C1-C6 of the first run stand.
