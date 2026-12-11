# shared core: the abend routine, the key handling and the text and number functions of the online programs

*Unit `shared-online-abend-keys` · context `shared-core` · module `destination/shared-core` · stage 0, place 11 in its context*

## What to do

The pathfinder COCRDSLC (pull request #83) wrote, in classes of their own under `destination/cards/src/main/java/org/carddemo/cards/online/pathfinder/` (310 lines, 9 tests in `PathfinderPiecesTest`), what other online programs copy: `CcWorkArea` (`CC-WORK-AREA` of `legacy/app/cpy/CVCRD01Y.cpy` with the paragraph `YYYY-STORE-PFKEY` of `CSSTRPFY.cpy` and the REDEFINES views), `AbendData` (ABEND-DATA of `CSMSG02Y.cpy`) and `AbendRoutine` (HANDLE ABEND LABEL, the paragraph ABEND-ROUTINE, its SEND options a parameter because COCRDUPC and COACTUPC add ERASE). Move them into the shared core (package `org.carddemo.sharedcore.online`, beside `CardDemoCommarea` and `Cics`), make COCRDSLC use them and delete the pathfinder package. Make them fit every program that copies them, not only COCRDSLC: CSMSG02Y is copied by COACTUPC, COACTVWC, COCRDSLC, COCRDUPC, COPAUS0C, COPAUS1C, COTRTUPC; CSSTRPFY and CVCRD01Y by COACTUPC, COACTVWC, COCRDLIC, COCRDSLC, COCRDUPC, COTRTLIC, COTRTUPC (`issues/common.json`); compare the ABEND-ROUTINE paragraphs of those programs and say in the pull request which differ and how the shared piece covers them.

Also provide, once, what nothing provides and several of those programs need: (1) the intrinsic functions `TRIM` (with LEADING / TRAILING), `LENGTH`, `NUMVAL` and `NUMVAL-C`, in `org.carddemo.sharedcore.codec.Functions` beside `upperCase` and `currentDate` (TRIM and LENGTH: COACTUPC, COCRDUPC, COTRTLIC, COTRTUPC; NUMVAL: COACTUPC, COPAUA0C, COTRN02C, COTRTUPC; NUMVAL-C: COACTUPC, CORPT00C, COTRN02C; list the exact uses with `grep -n -i 'FUNCTION' ` on those sources and cover the argument shapes they pass: blanks, signs, decimal point, currency sign, invalid text); (2) the attribute setting of `CSSETATY.cpy` (a `COPY ... REPLACING` template used 40 times by COACTUPC and by COTRTUPC: on an error or blank flag at reenter, the field turns red and a blank one shows `*`), as one method over `SymbolicMap`. Not here: `TEST-NUMVAL-C`, `LOWER-CASE` (COACTUPC only), `INTEGER-OF-DATE`, `DATE-OF-INTEGER` (CORPT00C only), `CSUTLDPY` and `CSUTLDWY` (date edits: only COACTUPC performs them; COTRTUPC copies CSUTLDWY and uses none of its fields): each is written by the one program that uses it.

**Expected values of the functions come from executing COBOL**, not from the Java: write a small COBOL program under `destination/shared-core/src/test/resources/functions/` that applies each function to the inputs of your tests, compile and run it in the reference image with the options of `destination/tools/cobol-reference/vectors.sh` (`docker compose --profile tools run --rm cobol-reference ...`, same `cobc` options), keep its output beside it, and have the tests read it; put the command in the pull request. `destination/tools/` is protected: do not change it. Other agents will build on this without seeing you: keep names close to the legacy vocabulary, document each public type in one paragraph with the source lines it mirrors, and add unit tests in the shared core whose expected values come from the legacy sources (line cited) or from the COBOL run, each shown failing once. Eleven units wait for this one (prog-COACTUPC, prog-COACTVWC, prog-COCRDLIC, prog-COCRDUPC, prog-COPAUS0C, prog-COPAUS1C, prog-COTRTUPC, prog-COTRTLIC, prog-COTRN02C, prog-CORPT00C, prog-COPAUA0C): its names and behaviour are a contract for them. Do not change behaviour: COCRDSLC is translated and green on `main` and must stay green with no change to any test. When you are done the local copies are gone: `grep` must find each of these pieces in one place only.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh COCRDSLC && test -z "$(ls destination/cards/src/main/java/org/carddemo/cards/online/pathfinder 2>/dev/null)"

## Done when

```bash
tools/ci.sh COCRDSLC && test -z "$(ls destination/cards/src/main/java/org/carddemo/cards/online/pathfinder 2>/dev/null)"
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the pathfinder COCRDSLC (#4, pull request #83) wrote locally the abend routine and the key handling that six more online programs copy (M59); four intrinsic functions are used by three to four online programs of different contexts and nothing provides them (NW1-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-online-abend-keys`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
