# prog-COBSWAIT (issue #7)

COBSWAIT translated as `destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Cobswait.java`,
registered as a `BatchProgram`, marked in `destination/translated/COBSWAIT`.

- Source: `legacy/app/cbl/COBSWAIT.cbl`, 41 lines (4 statements, lines 36-40); no copybook.
- Java: one class, 78 lines; one service registration line.
- Quick run `tools/ci.sh --quick no-shared-data COBSWAIT`: `ci: QUICK OK`; gate `COBSWAIT: 1 tests, 1 passed`.
- `tools/protected_paths.py --base origin/main`: 3 files changed, 0 protected.
- Base: `main` at 452044f, its checks completed with success (waited for them before opening the pull request).
- Shared core used: `FieldCodec`, `Store`, `Text`, `Platform.waitCentiseconds`. Nothing written that is not
  specific to this unit.
- Decisions (in the pull request): ACCEPT at end of SYSIN gives spaces; MOVE of PARM-VALUE to MVSWAIT-TIME refuses
  content that is not eight digits.
- Evidence outside the references: GnuCOBOL 3.2.0 on the host, run in a scratch folder (not the reference image),
  on a copy of the four statements with several SYSIN values; output quoted in the pull request.
- Tokens and cost: attached after the run from this agent's transcript (RUN_METRICS_TOKENS=later).
