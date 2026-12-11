# prog-CORPT00C (issue #35)

CORPT00C (`legacy/app/cbl/CORPT00C.cbl`, 649 lines, online, transaction CR00) translated into
`destination/transactions` as `org.carddemo.transactions.programs.Corpt00c` (605 lines of Java), registered by
`META-INF/carddemo/programs/CORPT00C`, marked in `destination/translated/CORPT00C`.

- Dependencies #29, #30, #72, #85, #108, #120, #141: all closed; `main` green at the start
  (run on `98e5857`).
- Quick run `tools/ci.sh --quick transactions CORPT00C` on the clean committed branch: `ci: QUICK OK`;
  gate `CORPT00C: 30 tests, 30 passed, 0 cannot be set up, 0 failed`. The first run failed only because the
  program was not yet listed in `destination/translated/`.
- `python3 tools/protected_paths.py --base origin/main`: 3 files changed, 0 of them protected.
- Nothing written outside the module; nothing not specific to the unit (shared core used: `SymbolicMap`,
  `WsDateTime`, `StringStatement`, `Functions.numvalC/integerOfDate/dateOfInteger`, `CcWorkArea.isNumeric`,
  `Display`, `Cics`; CSUTLDTC called through its translation in the same module).
- Decisions are in the pull request (CR-1 to CR-4). GR3 (catching a broker failure in `Region.run`) is owed to
  the `online` module and was not done here: it is outside the perimeter of this issue.
- Duration: see `prog-CORPT00C.md.metrics.json`; tokens and cost are attached after the run from the transcript.
