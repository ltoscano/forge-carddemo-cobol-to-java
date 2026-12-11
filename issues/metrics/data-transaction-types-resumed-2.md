# data-transaction-types (#11): second resume, description of pull request #110

The review of pull request #110 (TTR2, TTR3) sent it back because its body was the description of #111 and closed
#108. This run changed no code. It did four things:

- it merged `main` (`c5bf5bc`, 21 commits, no conflict, nothing in `org.carddemo.sharedcore.sql` changed);
- it ran `tools/ci.sh --quick transaction-types` on the clean, merged head (QUICK OK, `TransactionTypeTableIT`
  20 of 20) and `tools/protected_paths.py --base origin/main` (0 protected);
- it wrote this unit's own description to `.git/pr-body.md` inside the clone and set it with `gh pr edit 110`;
- it checked that the pull request closes #11 alone, and relabelled the issue `in-review`.

The text of decisions TT1-TT8 that the first resume wrote is not kept anywhere: it went with the overwritten
body. The description gives them again, from the code of the branch. The numbering follows the two references
the code makes to them (`TransactionTypeTable` cites TT1-TT5, `DclTransactionType.receive` cites TT2).

The mutation runs that showed each integration test failing were not run again here. The description reports
them as the first resume recorded them (`data-transaction-types-resumed.md`).

Written that is not specific to this unit: nothing.
