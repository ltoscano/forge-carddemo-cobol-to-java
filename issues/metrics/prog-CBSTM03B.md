# prog-CBSTM03B (issue #23): stopped before translating

- Taken from `ready`; dependencies #21 and #1 closed; `main` green at `ebcba11` (later commits are documents only).
- Read: `legacy/app/cbl/CBSTM03B.CBL` (no copybooks), `destination/accounts/CONTEXT.md`, the contracts of
  `sharedcore/program/`, `sharedcore/batch/IndexedFile`, `AccountFiles`, `cards.api.CardCrossReferences`,
  the 50 scenarios of `tests/scenarios/CBSTM03B/`, the harness (`ScenarioHarness`), decision rows D4, R4, P1, PC1,
  PC4, A7.
- Stopped (skill rule "something general that the shared core lacks"): XREFFILE is an INDEXED SEQUENTIAL file
  (`CBSTM03B.CBL:37-41`, `:159-179`) of context `cards`, reachable only as `CardCrossReferences.browseByCardNumber()`;
  the batch-file statements with FILE STATUS (`IndexedFile`) need a `KeyedFile`, and nothing in the shared core
  builds one from an `api` browse. CBEXPORT (#42) needs the same for five files. Facts and a suggested shared piece
  are in the comment on #23.
- No code written; no tests run. Nothing of the module changed.
