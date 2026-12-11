# prog-COBIL00C, second resumed run (issue #33): checks of pull request #158 on the new head

Resumed on the "May go on" comment of 2026-12-02 13:04 UTC (BPR5, pull request #173: under
`then.screen.prefix_only` the listed sends are the first ones). The branch was brought up to date with `main`
(`07d2798`, merge without conflict). Build output of the clone removed first (stale `target/`, as in the first
resumed run). `tools/ci.sh --quick transactions COBIL00C`: COBIL00C 30 tests, 30 passed, 0 cannot be set up,
0 failed; `ci: QUICK OK`. `tools/protected_paths.py --base origin/main`: 7 files changed, 0 protected.

No change to the translation in this run: `Cobil00c.java` is the one reviewed under BPR1 and BPR4. The branch
was pushed so that the checks of pull request #158 run in full on the new head.
