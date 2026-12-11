# Review of #12 `prog-COBTUPDT`: merged

- **Checked**: `tools/queue.py review 12` (both checks green on head `fd1eb2c`, CLEAN, 6 files, 0 outside the unit); the description in full; the whole of `COBTUPDT.java` and `COBTUPDTIT.java` against `legacy/app/app-transaction-type-db2/cbl/COBTUPDT.cbl`.
- **Verified**: every paragraph as the source (fall-through from 0001-OPEN-FILES, no +100 branch on INSERT, positive SQLCODEs silent, 9999-ABEND that does not abend, RETURN-CODE never reset, `----9` editing, WS-RETURN-MSG never cleared); message tails in the tests recomputed by hand.
- **Found**: the one MISSING (duration and cost) is the false report of CN10, X5, CW4: the description says tokens and cost are added from the transcript (M68), in a word `MUST_SAY` does not match.
- **Shared parts**: none written; only the shared core and `TransactionTypeTable`.
- **Parity given up**: none; the endless loop after a failed OPEN is kept, as the legacy's (TU3).
- **Done**: pull request #137 merged (`1d42e44`), issue #12 closed, branch deleted; TU1-TU6 copied to `decision-log.md`, TUR1-TUR2 for the review.
- **Agent's run**: 489 s up to the pull request; cost attached later from the transcript (`issues/metrics/prog-COBTUPDT.md.metrics.json`).
- **Owed** (TUR2): the 21 scenarios cannot be set up (INPFILE text layout, D8), so only the agent's 12 integration tests judge it; a harness decision for text-layout inputs; `data/stores.json` INPFILE `record_length` 54 against the 53-byte FD; the `MUST_SAY` wording.
