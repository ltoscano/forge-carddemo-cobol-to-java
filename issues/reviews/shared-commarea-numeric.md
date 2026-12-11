# Review of #98 `shared-commarea-numeric`: merged

- **Checked**: `tools/queue.py review 98` (checks green on the head, CLEAN, 10 files, 0 outside the unit, 1 missing: cost); the description in full; the diff of `Commarea`, `COCRDLIC`, `COCRDSLC`, `CommareaNumericReferenceTest`, `commarea/PIC9.cbl`; `commarea/output.txt` line by line against LR3.
- **Found**: one reading in the shared core, six public methods (`comparisonValue`, `equalsNumber`, `is` on a numeric field, `moveToDisplay`, `moveToPacked`, `moveToAlphanumeric`), each with its legacy lines and its column of the run. The run agrees with LR3: LOW-VALUES and spaces give `= 0` TRUE and NUMERIC FALSE in 9(01), 9(09), 9(11), 9(16). Expected values read from the COBOL output, not copied into the code; five mutations, each failing one test. `numericValue`, `numericZero`, `displayDigits` gone; the tests of `cards` unchanged.
- **Behaviour changed, toward parity**: `Commarea.is(CDEMO-PGM-CONTEXT, CDEMO-PGM-ENTER)` is now TRUE on LOW-VALUES or a space, as the run says (it was FALSE as text). No translated scenario reaches it; REENTER answers as before.
- **Shared parts**: the unit is the shared core; every method is used by COCRDLIC or COCRDSLC and by the seven units of NW3-2 (`moveToPacked` by COPAUS0C:971). Nothing built for no program.
- **Parity given up**: none. Left out and stated: COMPUTE on such a field (CN2); bytes other than digit, LOW-VALUE, space are refused (CN3-CN5). z/OS not executed.
- **MISSING cost**: a false report of `queue.py` under M68 (the agent cannot know its cost in the loop); accepted, CN10. Owed: `MUST_SAY` should accept "attached later".
- **Done**: pull request #100 merged, issue #98 closed, branch deleted; CN1-CN9 copied to `decision-log.md`, CN10 added by the review.
- **Agent's run**: 939.4 s, claude-opus-5-5; tokens and cost to be attached from its transcript (`issues/metrics/shared-commarea-numeric.md.metrics.json`).
- **Owed**: nothing for this unit. The seven units of NW3-2 can now be offered by `tools/queue.py next`.
