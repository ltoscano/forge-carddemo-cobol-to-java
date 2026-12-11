# shared core: one reading of a numeric commarea field that holds non-digits (comparison, condition name, numeric MOVE)

*Unit `shared-commarea-numeric` · context `shared-core` · module `destination/shared-core` · stage 0, place 3 in its context*

## What to do

The review of #5 (COCRDLIC) found two translations of `cards` reading a PIC 9 field of the commarea that holds non-digits in two different ways, and settled which one is right by running it (decision-log.md, rows LR2 and LR3). Put that reading once in the shared core, beside `Commarea`, and make both programs use it. Nothing else.

**What is known.** In the reference image (`carddemo-cobol-reference:local`, GnuCOBOL 3.2.0, the options of `destination/tools/cobol-reference/vectors.sh` without `-free`), `issues/reviews/prog-COCRDLIC-pic9.cbl` prints: LOW-VALUES in a 9(11) `= 0` TRUE; SPACES in a 9(11) `= 0` TRUE; LOW-VALUES in a 9(1) `= 0` TRUE; LOW-VALUES in a 9(1) `NUMERIC` FALSE (command in `issues/reviews/prog-COCRDLIC-merged.md`). It is also what PACK gives under NUMPROC(NOPFD) of the compiler profile (S12). z/OS is not executed. Today: `COCRDLIC.numericValue` (`destination/cards/src/main/java/org/carddemo/cards/online/COCRDLIC.java:1026`) reads each byte's low half, so LOW-VALUES and spaces are 0, which is right; `COCRDSLC.numericZero` (`destination/cards/src/main/java/org/carddemo/cards/online/COCRDSLC.java:574`) answers "not numeric, so not zero", a latent defect that no scenario reaches; `Commarea.is` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/online/Commarea.java:121`) compares a condition name (88) of a numeric field as text, so `CDEMO-PGM-ENTER` (VALUE 0 of `CDEMO-PGM-CONTEXT` 9(01), `legacy/app/cpy/COCOM01Y.cpy`) is FALSE on LOW-VALUES where COBOL says TRUE.

**What to provide, in `org.carddemo.sharedcore.online`.** (1) The value of a numeric DISPLAY field of a commarea as a comparison (`IF field = 0`, `WHEN field = 0`) reads it when it holds non-digits. (2) A condition name of a numeric field (an 88 with a numeric VALUE) tested through that value, so that `Commarea.is` on `CDEMO-PGM-CONTEXT` agrees with COBOL; a PIC X field keeps its comparison as text. (3) What a numeric MOVE of such a field gives a PIC 9(n) DISPLAY field, an S9(n) COMP-3 field and a PIC X(n) field (`COCRDSLC.displayDigits`, `COCRDSLC.java:582`, is the one copy today; the waiting programs move `CDEMO-ACCT-ID`, `CDEMO-CARD-NUM`, `CDEMO-CUST-ID` to such fields, e.g. `legacy/app/cbl/COCRDUPC.cbl:490`, `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:971`, `COPAUS1C.cbl:231`). Expected values come from execution, not from reading: extend the program of the review into a small COBOL program under `destination/shared-core/src/test/resources/commarea/`, covering digits, LOW-VALUES, spaces and a mix of digits and spaces, for (1) to (3), run it in the reference image with the options of `vectors.sh`, keep its output beside it, write the command in the pull request (decision NW1-3), and make the tests of the shared core read their expected values from that output. Each test shown failing once. If a result of the run contradicts LR3, stop and comment with `needs-attention`.

**Then use it.** COCRDLIC and COCRDSLC use (1) to (3) and lose their local copies (`numericValue`, `numericZero`, and `displayDigits` if (3) replaces it); COCRDSLC's reading changes only where the field holds non-digits, which no scenario of its 28 reaches. The other translated programs that call `Commarea.is` (COADM01C, COMEN01C, COUSR01C) test only `CDEMO-PGM-REENTER` (VALUE 1): their result does not change, and they stay green with no change to any test.

**Where you may write.** In the shared core, anything (1) to (3) need. In `cards`, only `COCRDLIC.java` and `COCRDSLC.java` and their tests where a call changes: other agents may be translating programs of other contexts at the same time, and the program of `cards` that waits for this unit (COCRDUPC) is not opened until it is merged (decision NW3-2).

Other agents will build on this without seeing you: seven programs wait for it (prog-COACTUPC, prog-COACTVWC, prog-COCRDUPC, prog-COTRTLIC, prog-COTRTUPC, prog-COPAUS0C, prog-COPAUS1C, decision NW3-2). Keep names close to the legacy vocabulary and document each public method in one paragraph with the source lines it mirrors and the line of the run that gives its value. When you are done the local copies are gone: the acceptance command fails while `cards` still defines `numericValue` or `numericZero`.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh COCRDLIC COCRDSLC COADM01C COMEN01C COUSR01C COSGN00C && ! grep -rqE 'static long numericValue\(|boolean numericZero\(' destination/cards/src/main

## Done when

```bash
tools/ci.sh COCRDLIC COCRDSLC COADM01C COMEN01C COUSR01C COSGN00C && ! grep -rqE 'static long numericValue\(|boolean numericZero\(' destination/cards/src/main
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the review of #5 settled by execution how a PIC 9 commarea field holding LOW-VALUES or spaces compares, and found two different readings in two programs of cards and a third, as text, in Commarea.is; seven waiting online programs compare or move such fields (decision-log.md, rows LR2, LR3; NW3-1, NW3-2)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-commarea-numeric`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
