# Review of #11 `data-transaction-types`: merged (second review)

The first review (TTR2) sent pull request #110 back because its description was another unit's. This is the second.

- **Checked**: `tools/queue.py review 11` (both checks green on head `10a6de3`, run 46697510074, `ci: OK`; mergeable; 11 files, 0 outside the unit, 0 missing); `gh pr view 110 --json closingIssuesReferences` gives 11 alone; the description in full; the diff of `TransactionTypeTable`, `DclTransactionType`, `pom.xml`, the lock, and the first 200 lines of `TransactionTypeTableIT` (20 tests on PostgreSQL through `ProductDatabase`).
- **Found**: nothing written twice: only the shared core is used for SQL, order, column text, sequential file and test database. No test special-cased; expected values cite `DB2LTTYP.ctl`, `DB2LTCAT.ctl` and the source lines. The choices TT1-TT5 are stated and follow DB2; none gives up parity. The lock gained 68 lines, all `test` scope, written with `--write-lock`.
- **Not re-run**: the failing proofs of the tests, which are in the first resume's note (`issues/metrics/data-transaction-types-resumed.md`). DB2's codes and order are from references, not executed (no DB2), as the pull request says.
- **Left**: a Javadoc line reference two lines early (TT6), cosmetic.
- **Done**: merged (merge commit `042f806`), branch deleted, issue #11 closed, label `in-review` removed.
- **Decisions**: TT1-TT8 copied (agent of #11), TTR4 (this review).
- **Agent's runs**: first resume 1104.9 s (implementation and proofs); second resume 236 s (description only, `issues/metrics/data-transaction-types-resumed-2.md.metrics.json`); tokens and cost attached from the transcripts after the run.
- **Owed**: other open pull requests that change `destination/lock/` (#116 `data-authorizations` at least) may now conflict: bring up to date with `./conformance/check.sh --write-lock`. `main` not checked here: the loop checks it after the wave.
