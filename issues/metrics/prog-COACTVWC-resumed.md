# prog-COACTVWC (issue #27): resumed, pull request opened

**Why resumed.** The earlier run stopped (`prog-COACTVWC.md`): three scenarios expected blank account details for an
ACCTDAT row the harness builds from the legacy sample. The review (AVR1) found the stop right; pull request #147
(AVR2, merge `98e5857`) wrote the PIC defaults of the other ACCOUNT-RECORD fields into those three rows. The issue was
relabelled `ready` with "may go on" (NW11-1).

**Done in this run.** Dependencies #21, #1, #98, #85, #72 and #120 were closed; the last CI run on `main` (`98e5857`)
was a success. Branch `prog-COACTVWC` was merged with `origin/main` (`05446fc`) without conflicts. No change to the
translation. The empty file `destination/translated/COACTVWC` was added.

**Result of `tools/ci.sh --quick accounts COACTVWC`** on a clean tree: module tests BUILD SUCCESS; gate
`COACTVWC: 34 tests, 30 passed, 4 cannot be set up, 0 failed`; `ci: QUICK OK`. `tools/protected_paths.py --base
origin/main`: 5 files changed, 0 of them protected.

**Not specific to this unit.** Nothing was written.
