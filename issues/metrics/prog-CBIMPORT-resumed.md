# prog-CBIMPORT (#41): resumed, pull request opened

Resumed after "May go on" (the harness correction CBIR1 asked for was merged in #133, decision CBIR2). The branch
`prog-CBIMPORT` (`2296800`, the earlier run, note in `prog-CBIMPORT.md`) was merged with `origin/main`.

Done in this run:
- `CBIMPORT.java`: the private lookup of a field of an FD record by name was replaced by
  `RecordLayout.element(String)`, which `shared-batch-helpers` made public on `main` after the earlier run (one
  local helper fewer; no behaviour change).
- `destination/translated/CBIMPORT` added.

Quick run (`tools/ci.sh --quick export-import CBIMPORT`), on a clean commit: `gate: CBIMPORT: 24 tests, 22 passed,
2 cannot be set up, 0 failed`, `ci: QUICK OK`. `python3 tools/protected_paths.py --base origin/main`: `7 files
changed, 0 of them protected`.

The translation itself and the decisions CBI1-CBI5 are those of the earlier run (comment on #41); they are restated
in the pull request.
