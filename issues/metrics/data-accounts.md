# data-accounts (issue #21): note of the work

Unit `data-accounts`, context `accounts`: data access of AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS,
AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS and AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS on the tables of the loader, through the
keyed table of the shared core (#70), and the interfaces of `org.carddemo.accounts.api`.

- Written: `destination/accounts/src/main/java/org/carddemo/accounts/data/` (AccountFiles, AccountsOffered,
  TrnxRecord), static factories `inBatch` / `online` in `api/Accounts`, `api/Customers`,
  `api/AccountBalancePostings`, the POM of the module (test dependencies), `destination/lock/maven-dependencies.txt`
  rewritten by `./conformance/check.sh --write-lock` (32 test-scope lines, no new compile dependency).
- Proof: 25 integration tests against PostgreSQL of the product (`ProductDatabase`, #74): `AccountFilesIT` (13),
  `OfferedInterfacesIT` (12), all green; with one expected value changed in each, 25 of 25 failed (mutation run,
  then restored). `tools/ci.sh` ends with `ci: OK` on the final commit; `tools/protected_paths.py` exits 0.
- The sequential outputs the context owns (ARRYPS, PSCOMP, VBPS, STATEMNT.HTML, STATEMNT.PS) are datasets of the
  batch runtime, not tables: nothing was written for them here.
- Not done by this unit: a guard against numbers a picture would change on write (it would be general: proposed for
  the shared core in the pull request); the low-values record of the transaction master in TRXFL (a migration
  outside this module, reported in the pull request).
- Environment: the drafts were written outside the working copy while the baseline run was going, so that the
  running build did not see half-written files. No installation.
- Decisions: in the pull request (A1 to A7).
