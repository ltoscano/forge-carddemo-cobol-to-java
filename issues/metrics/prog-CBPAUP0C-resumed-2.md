# prog-CBPAUP0C (issue #53), resumed a second time after "May go on": pull request opened

- Resumed on branch `prog-CBPAUP0C` after #171 (PUR5/PUR6: the counters of the scenarios in the reference runtime's
  ten-digit form, the unreached forced `GN PAUTSUM0` dropped). Dependencies #136, #128, #48, #71 closed; last run
  on `main` green (`486db88`).
- `git merge origin/main` (`213d34f`) went through without conflicts. The translation of the earlier run was not
  changed. Added: `destination/translated/CBPAUP0C`.
- Quick run (`tools/ci.sh --quick authorizations CBPAUP0C`), on a clean tree: `gate: CBPAUP0C: 26 tests, 22 passed,
  4 cannot be set up, 0 failed`; `ci: QUICK OK`. `tools/protected_paths.py --base origin/main`: 7 files changed, 0
  protected.
- The full run (acceptance `tools/ci.sh CBPAUP0C`) is left to the checks of the pull request, as the skill says.
