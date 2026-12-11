# prog-COUSR03C (issue #18): stopped

Translation of COUSR03C (`legacy/app/cbl/COUSR03C.cbl`, 359 lines) into
`destination/users/src/main/java/org/carddemo/users/programs/Cousr03c.java`, registered by
`destination/users/src/main/resources/META-INF/carddemo/programs/COUSR03C`. Pushed on branch `prog-COUSR03C`;
`destination/translated/COUSR03C` is **not** added and no pull request is opened.

Quick run (`tools/ci.sh --quick users COUSR03C`, on the working copy before commit): module tests green,
`gate: COUSR03C: 21 tests, 20 passed, 0 cannot be set up, 1 failed`.

Why it stopped: scenario `no-commarea-sign-on` (`tests/scenarios/COUSR03C/scenarios.json`) gives
`"when": {"link": {"commarea": {}}}`. The harness (`destination/parity-tests/.../ScenarioHarness.java:327-331`)
treats only a null or missing link commarea as EIBCALEN = 0, so the program receives a commarea (with
CDEMO-PGM-CONTEXT at LOW-VALUES) and, as `COUSR03C.cbl:88-105` says, sends the first screen and returns; the
scenario expects the EIBCALEN = 0 path (`COUSR03C.cbl:88-90`: XCTL to COSGN00C). Both the scenario and the
harness are protected paths; the program follows the source and the `Task` contract (`Task.java:17`: empty on
EIBCALEN = 0). Details in the comment on issue #18.

What is left when resumed: once the scenario (or the harness) is corrected, run the quick run, add
`destination/translated/COUSR03C`, and open the pull request (decisions and surprises are listed in the issue
comment).
