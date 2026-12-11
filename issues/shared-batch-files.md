# shared core: a file as a batch program sees it (FILE STATUS, forced answers, record image)

*Unit `shared-batch-files` · context `shared-core` · module `destination/shared-core` · stage 0, place 8 in its context*

## What to do

`destination/cards/src/main/java/org/carddemo/cards/batch/CBACT02C.java` holds, as private code, pieces that are not specific to it: (1) OPEN, READ and CLOSE of a file answering the two-character FILE STATUS, each announced to `JobStep.responses()` before it takes effect and a forced answer taken as the status, status 35 for a dataset that is not there; (2) the image of a typed record as the characters of its layout, FILLER included (`cardRecord`, `unsigned`); (3) paragraphs the batch programs repeat (`9910-DISPLAY-IO-STATUS`, `9999-ABEND-PROGRAM`). Write them once in the shared core and make CBACT02C use them. For (1), cover what the other batch programs do, not only CBACT02C: sequential and indexed files, INPUT / OUTPUT / I-O / EXTEND, READ next and by key, WRITE, REWRITE, DELETE, START, with the statuses the programs test (list them from the sources: `grep -n "STATUS" legacy/app/cbl/CB*.cbl` and the program cards). For (2), derive the image from `data/layouts.json` rather than writing one method per record. For (3), compare the paragraphs across `legacy/app/cbl/CB*` first and provide once only those that are the same; say in the pull request which programs differ. The recordings of nine batch programs under `references/cases/` show the exact job-log lines expected. Other agents will build on this without seeing you: keep names close to the legacy vocabulary, document each public type in one paragraph with the source lines it mirrors, and add unit tests in the shared core whose expected values come from the legacy sources (line cited), each shown failing once. Do not change behaviour: the programs named in the acceptance command are translated and green on `main`, and must stay green with no change to any test. When you are done the local copies are gone: `grep` must find each of these pieces in one place only.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- `shared-keyed-table`: shared core: one keyed file on a table, for every context

Do not start before these are merged.

## Tests

tools/ci.sh CBACT02C

## Done when

```bash
tools/ci.sh CBACT02C
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the translation of CBACT02C had to write locally what every batch program needs (M48); 16 more batch programs would each write it again
- 17 units depend on this one and will use what it writes: its names and behaviour are a contract for them.

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-batch-files`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/cards/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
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
