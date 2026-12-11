# prog-CSUTLDTC (issue #30)

Translation of CSUTLDTC (`legacy/app/cbl/CSUTLDTC.cbl`, 157 lines), the subprogram that checks a date with the
Language Environment service CEEDAYS, into `destination/transactions` (package `org.carddemo.transactions.programs`).

- `Csutldtc.java` (215 lines): the program, registered as an `OnlineProgram` called with USING parameters.
- `Ceedays.java` (116 lines): CEEDAYS for the pictures the callers pass (`YYYY`, `MM`, `DD` and separators).
  Only CSUTLDTC calls CEEDAYS in the whole legacy, so it lives next to it.
- `CsutldtcTest.java` (12 unit tests): the real CEEDAYS path, which the scenarios (all forced) never take.

Result: `tools/ci.sh CSUTLDTC` exits 0; gate `CSUTLDTC: 13 tests, 13 passed, 0 cannot be set up, 0 failed`.
All 13 scenarios passed at the first run of the translation; no rework.

Not verified by execution: the behaviour of the real CEEDAYS (decision R4: no reference for CSUTLDTC). The
feedback codes, their order and the Lilian day follow IBM's description of the service.
