# shared core: STARTBR at HIGH-VALUES, WRITE of a NULL column, a scale guard and one in-memory file barrier for tests

*Unit `shared-keyed-table-gaps` · context `shared-core` · module `destination/shared-core` · stage 0, place 9 in its context*

## What to do

The integration of the first data units of the transactions and accounts contexts (pull requests #89, #90) found two gaps of the shared keyed table, one test helper written five times and one missing guard. Provide them once, in the shared core, and nothing else.

(1) **STARTBR with a key of HIGH-VALUES.** `TableBrowse` answers NOT_FOUND when no record has a key greater than or equal to the start key (`destination/shared-core/src/main/java/org/carddemo/sharedcore/file/table/TableBrowse.java:93`). Four online programs move HIGH-VALUES to the key before a STARTBR in order to read backwards from the end with READPREV: `legacy/app/cbl/COBIL00C.cbl:212`, `COTRN00C.cbl:260`, `COTRN02C.cbl:444` and `:475`, `COUSR00C.cbl:263`. On a VSAM KSDS, CICS takes a RIDFLD of all X'FF' as a request to position at the end of the file, so that READPREV gives the last record (as the review of #29 read it; not verified by execution, and what STARTBR answers on an empty file is not known). Check it, do not assume it: read the CICS Application Programming Reference for STARTBR and READPREV (RIDFLD of X'FF's) and write in the pull request the passage and its address; then implement exactly what it says for STARTBR, the READPREV that follows (the last record) and a READNEXT that follows (ENDFILE), on an empty and a non-empty file, for the base key and for an alternate index. This cannot be verified by execution (no CICS here): label those tests `not verified by execution` as the scenarios do, and compare with what the scenarios of the four programs force or expect (`tests/scenarios/COBIL00C/`, `COTRN00C/`, `COTRN02C/`, `COUSR00C/` `scenarios.json`): say in the pull request every scenario whose expectation your reading contradicts, and stop with `needs-attention` if one does.

(2) **WRITE of a NULL column.** `KeyedTable.write` builds its arguments with `List.of(values(record))` (`KeyedTable.java:181`), which throws on a null value; the loader stores LOW-VALUES numerics as NULL (decision D15, TX3 in `decision-log.md`). A WRITE of such a record must store NULL, and a READ must give the same record back. Check REWRITE and every other place of `sharedcore.file.table` that builds arguments the same way.

(3) **A scale guard.** `KeyedTable` passes a `BigDecimal` with more decimals than its column to PostgreSQL, which rounds it half-up, where a COBOL MOVE truncates (decision AR3): a translation that forgot `Store.move` drifts silently. Make WRITE and REWRITE refuse, with an exception that names the column, a value its column would change (more decimals than its scale, more integer digits than its precision); a value that fits passes untouched. Take precision and scale from the table layout, not from a list written by hand.

(4) **One in-memory `FileBarrier` for tests.** CEMT SET FILE CLOSED / OPEN in memory (decision S5) is written as test code five times: `destination/accounts/src/test/java/org/carddemo/accounts/data/TestDatabase.java` (`Barrier`), the same class in `cards` and `transactions`, an anonymous class in `destination/shared-core/src/test/java/org/carddemo/sharedcore/file/table/KeyedTableIT.java` and in `destination/users/src/test/java/org/carddemo/users/data/UserSecurityFileIT.java`. Write it once as `InMemoryFileBarrier` in the test-jar of the shared core (`org.carddemo.sharedcore.testing`, beside `ProductDatabase`), make the five use it and delete their copies (decision AR1).

**Where you may write.** In the shared core, anything (1)-(4) need. In `accounts`, `cards`, `transactions` and `users`, only the four test files named in (4): other agents may be translating programs of those contexts at the same time (decision NW2-3), and their units do not touch those files. If a test of a context turns red because of (1)-(3), that is a finding: stop and comment, do not change what the test asserts.

Other agents will build on this without seeing you: keep names close to the legacy vocabulary, document each public type or method you add in one paragraph with the source lines it mirrors, and add unit or integration tests in the shared core whose expected values come from the legacy sources (line cited) or from the CICS reference (passage cited), each shown failing once. Seven units wait for this one (prog-COBIL00C, prog-COTRN00C, prog-COTRN02C, prog-COUSR00C for (1); data-transaction-types, data-export-import, data-authorizations for (4)): its names and behaviour are a contract for them. Do not change behaviour beyond (1)-(3): the programs named in the acceptance command are translated and green on `main`, and must stay green with no change to any test except the removal of the barrier copies. When you are done the copies are gone: the acceptance command counts the test files that implement `FileBarrier` (today five; at most one).

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBACT02C CBACT03C COSGN00C COUSR01C COCRDSLC && test "$(grep -rlE 'implements FileBarrier|new FileBarrier\(' destination/*/src/test | wc -l | tr -d ' ')" -le 1

## Done when

```bash
tools/ci.sh CBACT02C CBACT03C COSGN00C COUSR01C COCRDSLC && test "$(grep -rlE 'implements FileBarrier|new FileBarrier\(' destination/*/src/test | wc -l | tr -d ' ')" -le 1
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the review of the data units #21 and #29 found two gaps of the shared keyed table needed by four online programs and a test helper written five times (decision-log.md, rows TR1, AR1, AR3; NW2-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-keyed-table-gaps`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/accounts/` (only to replace the local copies), `destination/cards/` (only to replace the local copies), `destination/transactions/` (only to replace the local copies), `destination/users/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any module but those named in rule 2. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
