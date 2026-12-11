# prog-CBACT04C (issue #36): work note

- Translated `legacy/app/cbl/CBACT04C.cbl` (652 lines, batch, interest calculation of job INTCALC step STEP15) into
  `destination/transactions/src/main/java/org/carddemo/transactions/batch/CBACT04C.java` (584 lines), registered by
  `META-INF/carddemo/programs/CBACT04C`; marker `destination/translated/CBACT04C` added.
- Dependencies #21, #1, #29, #119, #71, #135, #120 closed; last CI run on `main` green (9ec0d88; the later commit
  c77727b changes documents of `issues/` and the log only).
- Quick run `tools/ci.sh --quick transactions CBACT04C`: CBACT04C 8 tests, 8 passed, at the first run; the only
  problem of the first run was the missing marker. Second run, on a clean committed tree: `ci: QUICK OK`.
  `tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected.
- Not run here: the full `tools/ci.sh CBACT04C` and the conformance checks; the checks of the pull request run them.
- Decisions (in the pull request): ACCTFILE opened from the `api` of accounts and rewritten by
  `AccountBalancePostings.postInterestAndCloseCycle`; TRAN-RECORD initial bytes X'00'; PARM-DATE as the PARM text
  moved to X(10); interest as exact quotient truncated (F10); status 02 of the XREF read abends as in the source.
- Written that is not specific to the unit: nothing.
