# shared core: the small helpers the reviews owed (a field of a record layout by name, INVALID KEY, DISPLAY of an unsigned PIC 9(n), SPACES OR LOW-VALUES)

*Unit `shared-batch-helpers` · context `shared-core` · module `destination/shared-core` · stage 0, place 2 in its context*

## What to do

The reviews of #32 (`prog-CBTRN01C`) and #31 accepted private helpers that carry nothing of their program and owed them to the shared core (decisions CBR2 and TVR2 in `decision-log.md`); the step that opened wave 9 made them a unit (NW9-1), so that CBTRN02C, CBTRN03C and CBACT04C, which read files by key and display numeric fields, do not copy them again. Provide them once, in the shared core, make CBTRN01C use them, and nothing else.

**What to provide**, each a public method documented in one paragraph with the source lines it mirrors:
1. in `org.carddemo.sharedcore.batch.RecordLayout` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/batch/RecordLayout.java`): a field of the layout by its copybook name (an unknown name is a programming error naming the layout and the field), and the characters of that field in a record held as a string. Today `CBTRN01C.element` and `CBTRN01C.field` (`destination/transactions/src/main/java/org/carddemo/transactions/batch/CBTRN01C.java:394-401`). `RecordLayout.values(byte[])` already gives typed values by name and stays as it is;
2. in `org.carddemo.sharedcore.batch.FileStatus`: the INVALID KEY condition of a statement with a key, a status of class 2, and NOT INVALID KEY, a successful status (`FileStatus.successful`); any other status runs neither phrase. Today `CBTRN01C.invalidKey` (`CBTRN01C.java:385-387`); the phrases as the legacy uses them: `legacy/app/cbl/CBTRN01C.cbl:229-250`, `legacy/app/cbl/CBTRN02C.cbl:383-402, 475, 555`;
3. the DISPLAY of an unsigned PIC 9(n) DISPLAY item: its n digits with leading zeros; a negative value or one with more than n digits is a programming error (the item cannot hold it). Today `CBTRN01C.nines` (`CBTRN01C.java:390-392`), used for `DISPLAY 'ACCOUNT ID : ' XREF-ACCT-ID`. Put it in `org.carddemo.sharedcore.codec` beside the other conversions and say in its documentation why there;
4. in `org.carddemo.sharedcore.codec.Text`: `isSpacesOrLowValues(String)`, the condition `field = SPACES OR LOW-VALUES` over `isSpaces` and `isLowValues`. Eight translated programs hold it as a private `empty(String)` (`git grep -n "static boolean empty(String" -- destination`); they are of contexts other agents may be working in: leave them as they are.

**Tests.** One class, `org.carddemo.sharedcore.batch.SharedHelpersTest`, covering the four, each test shown failing once: a field found and one not found, the characters of a field at the start, middle and end of a record; INVALID KEY on 23 and 22 and 21, NOT INVALID KEY on 00 and 02, neither on 10, 35, 46; DISPLAY of 0, of a value that fills n digits, of a negative value and of one too long; spaces, low-values, a mix of the two (not equal to either figurative constant: false) and an empty string. Expected values come from the COBOL semantics cited, never from what the new code answers.

**Where you may write.** In the shared core anything this needs. In `transactions`, only `batch/CBTRN01C.java`, to replace its four private helpers by the shared ones: CBTRN01C is translated and green on `main` and must stay green with no change to any test. Do not change any test of a context. Three units wait for this one (prog-CBTRN02C, prog-CBTRN03C, prog-CBACT04C): its names and behaviour are a contract for them. The acceptance command fails before the work: it requires `SharedHelpersTest` to have run green and the four private helpers of CBTRN01C to be gone.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBTRN01C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.batch\.SharedHelpersTest' .ci-test.log && ! grep -qE 'private static (String nines|boolean invalidKey|String field|RecordLayout\.Element element)\(' destination/transactions/src/main/java/org/carddemo/transactions/batch/CBTRN01C.java

## Done when

```bash
tools/ci.sh CBTRN01C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.batch\.SharedHelpersTest' .ci-test.log && ! grep -qE 'private static (String nines|boolean invalidKey|String field|RecordLayout\.Element element)\(' destination/transactions/src/main/java/org/carddemo/transactions/batch/CBTRN01C.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the reviews of #32 and #31 accepted private helpers that carry nothing of their program and owed them to the shared core; three batch programs still to translate would copy them again (decision-log.md, rows CBR2, TVR2, NW9-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-batch-helpers`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/transactions/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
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
