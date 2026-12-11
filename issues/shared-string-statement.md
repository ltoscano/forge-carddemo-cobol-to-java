# shared core: the COBOL STRING statement (DELIMITED BY SIZE, SPACE or a literal; WITH POINTER) once, for every program

*Unit `shared-string-statement` · context `shared-core` · module `destination/shared-core` · stage 0, place 14 in its context*

## What to do

The review of #19 found the COBOL `STRING` statement written inline for the third time and left to the step that opens the next wave whether it becomes a shared unit (decision UUR2 in `decision-log.md`); that step made it one (NW7-2). 23 legacy programs use STRING, about 120 statements; 7 are translated and each has its own copy: `Comen01c.delimitedBy` (`destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Comen01c.java:255`), `Codate01.string` (`.../noshareddata/programs/Codate01.java:461`), inline code in `Coadm01c` (`.../noshareddata/programs/Coadm01c.java:184, 282, 295`), `Cousr01c` (`destination/users/src/main/java/org/carddemo/users/programs/Cousr01c.java:260`), `Cousr02c` (`:377`), `Cousr03c` (`:349`) and `COCRDUPC` (`destination/cards/src/main/java/org/carddemo/cards/online/COCRDUPC.java:1041`). Sixteen programs still to translate use it: COACTUPC, CBSTM03A, COPAUS0C, COTRTUPC, COBTUPDT, COPAUS1C, COTRTLIC, COACTVWC, COACCT01, CORPT00C, CBACT04C, CBEXPORT, COPAUS2C, COPAUA0C, COBIL00C, COTRN02C. Provide STRING once, in the shared core, make the seven use it and delete their copies, and nothing else.

**What the legacy uses** (scan of every STRING of `legacy/app/**/cbl` made by the step that opened wave 7; list the statements again with `grep -n -i -A8 'STRING ' ` on the sources): sending items that are literals or identifiers (alphanumeric, numeric DISPLAY, reference-modified), each phrase `DELIMITED BY SIZE` (the large majority), `SPACE` or `SPACES`, or a literal (`'*'`, `','` and others), one phrase often shared by several sending items; the receiving field written from its first position, what is not written keeping what it held; one `WITH POINTER` (`legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:722-731`); no `ON OVERFLOW`. Cover exactly that, including: a sending item that starts with the delimiter or does not hold it; a text longer than the receiving field (the statement stops: say what is written); with POINTER, its starting value, its value after the statement, and the overflow condition when the text does not fit. A numeric DISPLAY sending item is taken as its characters; the receiving field is alphanumeric.

**Expected values come from executing COBOL**, not from the Java: as for `Functions` (`destination/shared-core/src/test/resources/functions/`: `FUNCS.cbl`, `inputs.txt`, `output.txt`), write a small COBOL program under `destination/shared-core/src/test/resources/string/` that applies STRING to the inputs of your tests, compile and run it in the reference image with the options of `destination/tools/cobol-reference/vectors.sh` (`docker compose --profile tools run --rm cobol-reference ...`), keep its output beside it, and have the tests read it; put the command in the pull request. `destination/tools/` is protected: do not change it.

**What to provide**: one public type in `org.carddemo.sharedcore.codec`, beside `Functions` (suggested name `StringStatement`), its names close to the COBOL vocabulary, documented in one paragraph with the source lines it mirrors; its tests in class `org.carddemo.sharedcore.codec.StringStatementTest`, each shown failing once. Then the seven translated programs use it, and their copies are gone.

**Where you may write.** In the shared core anything this needs. In `no-shared-data`, `users` and `cards`, only the files of the seven programs named above: other agents may be translating programs of those contexts at the same time, and their units do not touch those files. Do not change any test of a context: the seven programs are translated and green on `main` and must stay green with no change to any test. Sixteen units wait for this one: its names and behaviour are a contract for them. The acceptance command fails before the work: it requires `StringStatementTest` to have run green and the two private helpers of `Comen01c` and `Codate01` to be gone.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh COADM01C CODATE01 COMEN01C COUSR01C COUSR02C COUSR03C COCRDUPC && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.codec\.StringStatementTest' .ci-test.log && ! grep -q 'String delimitedBy(' destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Comen01c.java && ! grep -q 'static String string(' destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Codate01.java

## Done when

```bash
tools/ci.sh COADM01C CODATE01 COMEN01C COUSR01C COUSR02C COUSR03C COCRDUPC && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.codec\.StringStatementTest' .ci-test.log && ! grep -q 'String delimitedBy(' destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Comen01c.java && ! grep -q 'static String string(' destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Codate01.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the review of #19 found STRING written inline for the third time; seven translated programs hold a copy and sixteen programs still to translate use it (decision-log.md, rows UUR2, NW7-2)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-string-statement`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/no-shared-data/` (only to replace the local copies), `destination/users/` (only to replace the local copies), `destination/cards/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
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
