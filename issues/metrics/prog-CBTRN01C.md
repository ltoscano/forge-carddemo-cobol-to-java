# prog-CBTRN01C (issue #32): note of the work

Unit `prog-CBTRN01C`, context `transactions`: translation of `legacy/app/cbl/CBTRN01C.cbl` (494 lines), a batch
program run by no job (launch contract of decision S6).

- Written: `destination/transactions/src/main/java/org/carddemo/transactions/batch/CBTRN01C.java` (402 lines),
  its registration `destination/transactions/src/main/resources/META-INF/carddemo/programs/CBTRN01C`, and the empty
  marker `destination/translated/CBTRN01C`. Nothing in the shared core or in another module.
- Built only on what was there: `SequentialFile.fixed` for DALYTRAN, `IndexedFile.randomInput` (#119) for XREFFILE and
  ACCTFILE (with the readers of the `api` of cards and accounts) and for CUSTFILE and CARDFILE (opened and closed
  only), `IndexedFile.of` over `TransactionFiles.transact` for TRANFILE, `BatchParagraphs` for Z-DISPLAY-IO-STATUS
  and Z-ABEND-PROGRAM, `RecordLayout` for the offsets of DALYTRAN-RECORD.
- Proof: `tools/ci.sh --quick transactions CBTRN01C` on the clean commit: 8 of 8 recorded cases pass on the first run,
  `ci: QUICK OK`; `tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected. The full run is the
  checks of the pull request.
- `./conformance/check.sh` run once locally: the rules on the code pass (context-api-only, module-boundaries,
  collation-in-core, ...); postgres, flyway and testcontainers failed on a connection timeout to PostgreSQL in
  `Dbpautp0IT` (authorizations), after which the other integration tests did not run: an effect of the load of the
  host, not of this change. Left to the checks of the pull request.
- Decisions: in the pull request (CB1 to CB4). No installation.
