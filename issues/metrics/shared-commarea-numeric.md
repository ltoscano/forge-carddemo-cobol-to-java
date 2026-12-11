# shared-commarea-numeric (issue #98): metrics note

What was done: one reading of a PIC 9 DISPLAY commarea field that holds non-digits is now in the shared core,
`org.carddemo.sharedcore.online.Commarea`. It gives the value a comparison reads (`comparisonValue`, `equalsNumber`),
a condition name of a numeric field read numerically (`is`), and what a MOVE of such a field gives a PIC 9(n), an
S9(n) COMP-3 and a PIC X(n) field (`moveToDisplay`, `moveToPacked`, `moveToAlphanumeric`). COCRDLIC and COCRDSLC use
it and no longer have their own `numericValue`, `numericZero` and `displayDigits`. Their tests are unchanged and green.

Evidence: a COBOL probe, `destination/shared-core/src/test/resources/commarea/PIC9.cbl`, with 27 inputs (digits,
LOW-VALUES, spaces, mixes, for 9(01), 9(09), 9(11) and 9(16)). It was run in the local reference image
`carddemo-cobol-reference:local` (nothing was downloaded), and its output is kept beside it. The run agrees with LR3.
There are 5 new tests in `CommareaNumericReferenceTest`, and each was shown failing once under its own mutation (four
on expected values in `output.txt`, one on the code), then restored. Acceptance: the issue's command, run in full, and
`tools/protected_paths.py --base origin/main` (the pull request has their last lines).

Duration and cost: `shared-commarea-numeric.md.metrics.json`. Tokens and cost are attached from the transcript after
the run (the session is shared with the other agents of the run). Not measured: the hand-over after the finish
command.
