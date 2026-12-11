# prog-CBTRN02C (#38): stopped, a change in the shared core is needed

**Outcome.** CBTRN02C is translated (`destination/transactions/src/main/java/org/carddemo/transactions/batch/CBTRN02C.java`,
621 lines, from `legacy/app/cbl/CBTRN02C.cbl`, 731 lines) and registered
(`src/main/resources/META-INF/carddemo/programs/CBTRN02C`). There is no `destination/translated/CBTRN02C` and no pull
request, because 6 of the 7 recorded cases stay red for a reason outside the module.

**What blocks.** The program runs `OPEN OUTPUT TRANSACT-FILE` (`CBTRN02C.cbl:256`), an indexed file. Every case loads
the one record of `AWS.M2.CARDDEMO.DALYTRAN.PS.INIT` (key all X'00') into TRANFILE, as the job does (R11). The reference
runtime recreates the file on OPEN OUTPUT, so the recordings have TRANFILE without that record: 262 records in
`posttran-step15`, 0 in `no-acctfile`, `no-tcatbalf` and `no-xreffile`, 1 in `duplicate-tran-id` and `validation-rejects`.
`IndexedFile.open(OUTPUT)` of the shared core only allocates the table and does not empty it (decision BF12, pull request #77):
the INIT record stays, and the comparison fails on TRANFILE record 1 (or on 1 record against 0).

**Quick run, as committed (`9e7b4dd`).** `tools/ci.sh --quick transactions CBTRN02C`: 6 failures, all on TRANFILE only. Exit
status, job log, ACCTFILE, TCATBALF and DALYREJS agree in every case, and `no-dalytran` passes.

**A throwaway check, not committed.** With TRANFILE emptied just before its OPEN OUTPUT, the quick run gave
`gate: CBTRN02C: 7 tests, 7 passed, 0 cannot be set up, 0 failed`. The only other problem it reported is the missing
`translated` marker, which was left out on purpose.

**What is needed.** A decision on BF12 for an indexed file opened OUTPUT while it holds records: either empty it, as the
reference runtime and the recordings do, or fail as R11 expects z/OS to. The change goes in the shared core
(`IndexedFile.open`) or in the harness, not in this module. Emptying the table from the program would be a local copy of
file semantics that CBEXPORT's EXPFILE (also OPEN OUTPUT, indexed) shares.

**Resuming.** On branch `prog-CBTRN02C`: merge `origin/main`, add `destination/translated/CBTRN02C`, run the quick run,
and open the pull request. The decisions taken so far are in the comment on #38.
