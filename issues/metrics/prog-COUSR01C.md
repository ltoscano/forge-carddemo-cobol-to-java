# prog-COUSR01C (#17): work note

Outcome: **stopped, `needs-attention`**, no pull request.

- Translated: `legacy/app/cbl/COUSR01C.cbl` (299 lines) into
  `destination/users/src/main/java/org/carddemo/users/programs/Cousr01c.java`, registered as `COUSR01C`.
- `tools/ci.sh COUSR01C`: 15 of 16 scenarios green. Red: `entry-without-commarea`. The scenario harness
  (`ScenarioHarness.java:323`) passes an empty commarea map, not `Optional.empty()`, to every scenario with
  `when.link`, even when `link.commarea` is null. EIBCALEN = 0 (`COUSR01C.cbl:78`) cannot be reached. The same form
  is in 8 scenarios of 6 programs. Facts in the comment on issue #17.
- Own unit test `Cousr01cTest` (2 tests, green in the container): with `Optional.empty()` the program does what
  the scenario expects.
- `destination/translated/COUSR01C` not added: it waits for the harness fix.
- Decisions: STRING ... DELIMITED BY SPACE (`COUSR01C.cbl:255-258`) translated inline, as an overlay of
  WS-MESSAGE; no STRING helper exists in the shared core, and 6 other programs use the same form (candidate for
  a shared unit). SEC-USR-FILLER written as LOW-VALUES, since it is never assigned (`:154-158`).
