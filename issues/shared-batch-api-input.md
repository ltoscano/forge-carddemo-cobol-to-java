# shared core: an indexed INPUT file of a batch program read through another context's api (SEQUENTIAL from a browse, RANDOM by key)

*Unit `shared-batch-api-input` · context `shared-core` · module `destination/shared-core` · stage 0, place 1 in its context*

## What to do

The agent of #23 (`prog-CBSTM03B`) stopped before writing code, and the review confirmed the stop (decision SBR1 in `decision-log.md`): a batch program cannot declare, as a file answering FILE STATUS, an indexed file that belongs to another context. Provide it once, in the shared core, and nothing else.

**What is known.** `org.carddemo.sharedcore.batch.IndexedFile` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/batch/IndexedFile.java`) gives a batch program the statements of an INDEXED SELECT with the FILE STATUS each answers, announced to `JobStep.responses()` with forced answers (`BatchFile.java`, decision PC1). It is built only from a `KeyedFile` (`sharedcore/file/KeyedFile.java:16-49`, nine operations), which a context builds over its own table. Another context's file is reachable only through that context's `api` (rule `context-api-only`, `destination/architecture-tests/src/test/java/org/carddemo/architecture/ArchitectureTest.java:107-122`), and an `api` offers browses and reads, not a `KeyedFile`: `CardCrossReferences.browseByCardNumber()`, `readByCardNumber(String)`, `readFirstByAccountId(long)`; `Cards.browseByCardNumber()`; `Accounts.browseByAccountId()`, `readByAccountId(long)`; `Customers.browseByCustomerId()`, `readByCustomerId(long)`; `Transactions.browseByTransactionId()`. Every such file the legacy batch programs declare is opened INPUT (scan of every INDEXED SELECT of `legacy/app/**/cbl` made by the step that opened wave 7):
- ACCESS SEQUENTIAL, OPEN INPUT / READ / CLOSE: CBSTM03B XREFFILE (`legacy/app/cbl/CBSTM03B.CBL:37-41, 159-179`); CBEXPORT CUSTFILE, ACCTFILE, XREFFILE, TRANSACT, CARDFILE (`legacy/app/cbl/CBEXPORT.cbl:35-63`);
- ACCESS RANDOM, OPEN INPUT / READ by key / CLOSE: CBTRN01C XREFFILE and ACCTFILE (`legacy/app/cbl/CBTRN01C.cbl:40-54, 229, 243`), and CUSTFILE and CARDFILE, which it only opens and closes (`:273, 309, 381, 417`); CBTRN02C XREFFILE (`CBTRN02C.cbl:383`); CBACT04C XREFFILE by its alternate key (`CBACT04C.cbl:394`, READ ... KEY IS FD-XREF-ACCT-ID); CBTRN03C CARDXREF, and TRANTYPE and TRANCATG, whose `api` (context transaction-types) offers nothing yet: not part of this unit.

**What to provide**, in `org.carddemo.sharedcore.batch`: a way to declare such a file from the DD name and what the `api` offers, with exactly the statuses, forced answers and announcements of `IndexedFile` for OPEN INPUT, READ, READ by key and CLOSE: (1) SEQUENTIAL, from a `Supplier<Browse<R>>` called at OPEN: 00; 10 at the end, and at once on an empty file; 46 after the end; 35 when the dataset of the DD is not there; 41, 42, 47 as `IndexedFile`; (2) RANDOM, from a `Function<K, FileResult<R>>`: 00, 23, 02 on an alternate path with more records of the key; or with no reader, for a file the program only opens and closes; (3) any other statement (WRITE, REWRITE, DELETE, START, OPEN OUTPUT, I-O or EXTEND) refused as a programming error naming the DD: no legacy program does it on another context's file (the updates across contexts, CBTRN02C and CBACT04C on ACCTFILE, go through `accounts.api.AccountBalancePostings` and are not part of this unit). Write the statuses in one place: prefer factories of `IndexedFile` (for instance `IndexedFile.input(step, ddName, ...)` over a small read-only `KeyedFile` of the shared core that refuses what it does not offer) to a second class repeating its status logic. `recordRead()` works as for `IndexedFile`.

**Tests.** Unit tests in the shared core, class `org.carddemo.sharedcore.batch.ApiInputFileTest`, over an in-memory browse and reader: each status above, a forced answer of class 0 and one of another class (as `destination/shared-core/src/test/java/org/carddemo/sharedcore/file/IndexedFileTest.java` does), an empty file, OPEN of a dataset that is not there, a refused statement. Expected statuses come from the legacy sources and the documented behaviour of `IndexedFile` (line cited), never from what the new code answers; each test shown failing once.

**Where you may write.** In the shared core only. Do not change `KeyedFile`, the `api` of any context, or any test of a context. The translated programs over `IndexedFile` (CBACT01C, CBACT02C, CBACT03C, CBCUS01C) must stay green with no change to any test. The units that wait for this one (prog-CBSTM03B #23, which resumes on its branch; prog-CBEXPORT, prog-CBTRN01C, prog-CBTRN02C, prog-CBTRN03C, prog-CBACT04C) are not opened until it is merged: its names and behaviour are a contract for them. Other agents will build on this without seeing you: document each public method in one paragraph with the source lines it mirrors, and say in the class documentation how a program declares a file of another context. The acceptance command fails before the work: it requires `ApiInputFileTest` to have run green.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CBACT01C CBACT02C CBACT03C CBCUS01C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.batch\.ApiInputFileTest' .ci-test.log

## Done when

```bash
tools/ci.sh CBACT01C CBACT02C CBACT03C CBCUS01C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.batch\.ApiInputFileTest' .ci-test.log
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agent of #23 stopped before writing code: IndexedFile takes only a KeyedFile, and another context's file is reachable only through its api; six batch programs of three contexts read such files INPUT (decision-log.md, rows SBR1, NW7-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-batch-api-input`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
