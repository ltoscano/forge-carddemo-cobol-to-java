# Review of #160 `shared-date-routines`: merged

- **Checked**: `tools/queue.py review 160` (protected-paths and tests-conformance-parity green on `9a820d7`; CLEAN; 14 files, 0 outside the unit, 0 missing); the description in full; the whole diff.
- **Found (1)**: `Csutldtc.java`, `Ceedays.java` and `CsutldtcTest.java` moved to `org.carddemo.sharedcore.subprogram` with only the package line changed; one registration (`META-INF/carddemo/programs/CSUTLDTC`), the `transactions` services file deleted; `Corpt00c.java` gains one import and nothing else.
- **Found (2)**: `BatchParagraphs.db2FormatTimestamp(JobStep)` is CBACT04C's accepted private body, moved; checked against `CBACT04C.cbl:613-626`; CBACT04C calls it. `Db2FormatTimestampTest`: five tests, expected values from the layout (`:141-165`), shown failing once (5 of 5).
- **Tests changed**: none, except `CsutldtcTest` moving with its package line. Acceptance run by the agent on the committed branch: CSUTLDTC 13, CORPT00C 30, CBACT04C 8 tests passed.
- **Shared parts**: the whole unit is the shared part; nothing local written twice. Both items have users (CSUTLDTC: CORPT00C, COTRN02C, COACTUPC; the paragraph: CBACT04C, CBTRN02C).
- **Parity given up**: none (SDR-2 keeps the characters of the numeric MOVE, the same with CURRENT-DATE as input).
- **Done**: pull request #162 merged (`3cf9496`), issue #160 closed, branch deleted; SDR-1 to SDR-5 copied; review row SDR-R1.
- **Agent's run**: 820.9 s; tokens and cost attached later from its transcript (`issues/metrics/shared-date-routines.md.metrics.json`).
- **Owed**: nothing. Unblocked: prog-COACTUPC (#28, resumes on its branch), prog-COTRN02C (#39), prog-CBTRN02C (#38). `main` not checked here: the loop checks it after the wave's last review.
