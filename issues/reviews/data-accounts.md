# Review of #21 `data-accounts`: merged

- **Checked**: `tools/queue.py review 21` (checks green, CLEAN, 13 files, 0 outside the unit, 0 missing; the dependency lock changed: test-scope lines only, same dependencies as `cards`); the description in full; the diff of `AccountsOffered` and `TestDatabase`.
- **Found**: the three postings follow `CBTRN02C.cbl:545-552`, `CBACT04C.cbl:350-354`, `COBIL00C.cbl:234`, stored with `Store.move` into S9(10)V99 (high-order truncation tested). Sample loading in the tests decodes with `RecordLayout`, not with the code under test. 25 integration tests, each shown failing once (one run, 25 failures; not re-run here).
- **Shared parts**: the in-memory `FileBarrier` of the tests is the second copy (and #90 brings a third): owed as one class in the shared test-jar (AR1). Proposed by the agent: a guard in `KeyedTable` against a value its column would round (AR3, owed).
- **Parity given up**: none stated or found.
- **Legacy findings passed on**: TRXFL NOT NULL vs the low-values record (D15), CREASTMT OUTREC 2 bytes short: comments on #26 and #44 (AR2).
- **Done**: pull request #89 merged, issue #21 closed, branch deleted; A1-A7 copied to `decision-log.md`; review rows AR1-AR3.
- **Agent's run**: 1486.3 s, 5.81 USD (claude-opus-5-5; `issues/metrics/data-accounts.md.metrics.json`).
- **Owed**: AR1 and AR3, before the next data unit is opened.
