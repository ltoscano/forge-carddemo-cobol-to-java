# prog-COPAUS2C (#49): resumed, pull request opened

This run picks up the stop recorded in `prog-COPAUS2C.md`. PS2R1 asked for a fix to the method, and it was
merged as #153 (PS2R2, `9ec0d88`). That pull request added a `link` section to
`tests/scenarios/COPAUS2C/given-defaults.json` and filled the 221 missing commarea values into the scenarios.

Work in this run:
- Merged `origin/main` (`c77727b`) into branch `prog-COPAUS2C`. There were no conflicts.
- `COPAUS2C.java` was left as it was. Translation was marked skipped in the metrics because it was already
  done. In the metrics file the skip mark appears as the phase `--skipped` because the arguments were given
  in the wrong order.
- Added `destination/translated/COPAUS2C`.
- `tools/ci.sh --quick authorizations COPAUS2C` gave `gate: COPAUS2C: 10 tests, 7 passed, 3 cannot be set up,
  0 failed`. Overall: 33 translated programs, 673 tests passed, `ci: QUICK OK`.
- `tools/protected_paths.py --base origin/main` changed 5 files, none of them protected.

The full acceptance is run by the checks of the pull request.
