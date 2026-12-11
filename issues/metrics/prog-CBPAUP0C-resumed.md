# prog-CBPAUP0C (issue #53), resumed after "May go on": stopped on two defects of the scenarios

- Resumed on branch `prog-CBPAUP0C` after #163 (PUR2, `when.sysin`, `JobStep.acceptFromSysin`) and #165 (AAR2-AAR4).
  Dependencies #136, #128, #48, #71 closed; `main` green at `33dd8e6` (merge of #165).
- Translated: `destination/authorizations/src/main/java/org/carddemo/authorizations/batch/CBPAUP0C.java` (whole
  program, 386 lines of COBOL), registered by `META-INF/carddemo/programs/CBPAUP0C`. Uses only what exists:
  `Dbpautp0.batchCommands`, `BatchPsb.checkpoint(id)`, `JobStep.acceptFromSysin(17)`, `RecordLayout` of CIPAUSMY and
  CIPAUDTY, `FieldCodec`, `Store`, `Comparators.characters()`, `NumericDisplay.unsigned`, `online.Display.numeric`
  (as CBIMPORT does). `destination/translated/CBPAUP0C` not added: the unit is not done.
- Quick run (`tools/ci.sh --quick authorizations CBPAUP0C`): 26 scenarios, 8 passed, 4 cannot be set up, 14 failed.
  - 13 fail only on the width of a `PIC S9(8) COMP` counter in a DISPLAY: the scenarios expect `+00000001` (8 digits),
    the shared form of the reference runtime gives `+0000000001` (10 digits; measured,
    `destination/shared-core/src/test/resources/display/output.txt`, lines `S9(08) COMP`; decision SMT4).
  - 1 (`debug-processing-across-two-summaries`) fails only because it forces `GN PAUTSUM0` occurrence 3, which the
    program never reaches since the scenario was restated to end with U1041 at the first summary DLET (AUR4); the
    harness fails on an unused forced response.
  - Diagnostic, not committed: with the counters shown in 8 digits, 21 passed, 4 cannot be set up, 1 failed (the
    unused forced response only). So nothing else in the translation differs from the scenarios.
- Stopped (skill: "the source contradicts a test"; do not bend the code to the test). Comment on #53 with the facts.
