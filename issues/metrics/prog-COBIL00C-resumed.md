# prog-COBIL00C, resumed run (issue #33): stopped

Resumed on the "May go on" comment of 2026-12-02 (after BPR3, pull request #169). The branch was brought up to
date with `main` (`d354550`, merge without conflict). `tools/ci.sh --quick transactions COBIL00C`: COBIL00C 30
tests, 28 passed, 0 cannot be set up, 2 failed, both on the number of SENDs (`initial-selection-account-not-found`
1 listed / 2 made, `readprev-other-error-before-invalid-id-conversion` 1 listed / 3 made); every other program of
the run green. A first quick run was red everywhere because of a stale `target/` of this clone that still
registered `transactions.programs.Csutldtc` (moved to the shared core on `main`); cleaning the build output fixed it.

The source makes those SENDs (`COBIL00C.cbl:122`, `:364`; `:495`, `:532`, `:242`), and so does the translation.
Both scenarios state `then.screen.prefix_only: true` and leave the later SENDs out on purpose (runtime-dependent
conversions); the harness (`ScenarioHarness.java:629-632`, `listedSendCount` `:708-716`) compares the number of
listed sends as the total and ignores `prefix_only`. Stopped with the issue labelled `needs-attention`; a
`method` pull request on the harness is owed. No change to the translation in this run.
