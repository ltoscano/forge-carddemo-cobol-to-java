# prog-CBSTM03B (issue #23): resumed and translated

- Resumed on branch `prog-CBSTM03B` after "May go on" (#119 merged, decision AIR1); `main` merged in; dependencies
  #21, #1, #119 closed; `main` green at `e842d20` (a run on the merge of #127 was still in progress at the start).
- Read: `legacy/app/cbl/CBSTM03B.CBL` (230 lines, no copybooks), the calls in `CBSTM03A.CBL:347-412, 731-771`,
  `IndexedFile` (with `sequentialInput` / `randomInput`), `AccountFiles`, `CardCrossReferences`, the 50 scenarios,
  the harness, rows D4, R4, P1, PC1, PC4, A7, M74, SBR1, AIR1, TLR1 (and TLR3).
- Wrote `destination/accounts/.../batch/CBSTM03B.java` (318 lines), its registration file, `CBSTM03BIT.java` (5
  integration tests, each shown failing once), `destination/translated/CBSTM03B`.
- Quick run on a clean checkout: `ci: QUICK OK`; CBSTM03B 50 tests, 41 passed, 9 cannot be set up, 0 failed.
  `protected_paths.py`: 6 files changed, 0 protected.
- The 9 not runnable: 8 whose data rows name CBSTM03B's FD fields (FD-TRNX-CARD, FD-XREF-DATA, FD-CUST-ID,
  FD-ACCT-ID...), which the copybook layouts of the stores do not have (trnxfile- and xreffile-read-first and
  -read-next, custfile- and acctfile-keyed-read-found, custfile-short-key-padded, custfile-long-key-truncated),
  and 1 platform condition. So no scenario reads a record back: `CBSTM03BIT` covers that path.
- One run of the quick check failed on a JDBC connection error in `AccountFilesIT` (not this unit), passed on rerun.
