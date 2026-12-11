# Adversarial review of CODATE01 (stratum: read, base 9f79029)

- **Tried:** three breaks in `Codate01.java`, one at a time, each run with `tools/ci.sh --quick no-shared-data CODATE01`, then again with `--quick online`, which runs the module's integration tests.
- **Decision (survived):** an MQGET warning (CC 1) is treated as "no more messages". The source logs `INP MQGET ERR:` to CARD.DEMO.ERROR and terminates (`CODATE01.cbl:346-357`). Both runs stay green.
- **Value (caught by the full run only):** the reply date uses `/` instead of `-` (`DATESEP('-')`, `:347-360`). The program's scenarios stay green. `QueueEdgesIT` (online module) fails.
- **Data (caught by the full run only):** the reply's MSGID and CORRELID are swapped (`:373-374`). Same result: the scenarios stay green, 3 `QueueEdgesIT` tests fail.
- **Finding 1, test hole:** no parity scenario that runs reaches 4000-PROCESS-REQUEST-REPLY or 4100-PUT-REPLY. A probe that throws at the start of the reply paragraph keeps CODATE01 green (15 tests, 10 passed, 5 cannot be set up, 0 failed).
- **Why:** 4 of the 5 reply scenarios are rejected for `given.platform` about MQ-MSG-COUNT, a field that is only incremented and never read. The fifth is rejected for an object body.
- **What still covers the reply:** only `QueueEdgesIT` in the online module. The reply-put failure path (`:396-402`) is run by no test.
- **Finding 2, test hole:** nothing tests an MQGET warning. Break 1 survives even the online module's tests.
- **Not done:** invented inputs (the legacy cannot be run: CICS and MQ). The full CI was not run on the breaks; the online module was run instead.
- **Held:** with the full run, 2 of 3 breaks are caught. On the program's own parity scenarios, 0 of 3 are.
