# References: report

*Date. Inputs: `data/` (verify passed), `program-cards/`, `decision-log.md` (rows read up to id). Reference
image and compiler options. Decisions taken in this run: ids.*

## 1. What was recorded

*One table: program, cases made of legacy data, constructed cases, exit status, files written, statements
(all / run by legacy data / run by constructed cases / explained). The last line of `run --all` and of
`coverage`. The clock used and why.*

## 2. What had to be decided

*Stubs (routine, written from which source, what it does not do, log id). Volatile fields. Files the script
could not handle and what was done. Class reasons of `not-covered.json`. Unexpected statuses or messages
found in the runs, and what they turned out to be.*

## 3. What has no reference by execution, and the limits of what has

*Programs with no case, with the reason (from `missing-coverage.md`), and the online programs, which this
step does not run: counts by family. Where the run here may differ from the original platform (key order,
clock, abend codes, sorts done by utilities, arithmetic options), with the decisions that cover each. The
proofs of step 6: the changed byte, the value worked out by hand, verbs never traced. Defects found in the
inputs or in the method's tools.*

## 4. Commands

*How to rerun everything, command by command, with the last line of each. What was built or downloaded and
how to remove it.*
