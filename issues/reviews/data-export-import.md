# Review of #40 `data-export-import`: merged

- **Checked**: `tools/queue.py review 40` (both checks green on head `4255efb`, MERGEABLE, 7 files, 0 outside the unit, 1 missing: cost); the description in full; the diff of `ExportRecord`, `ExportFiles`, `ExportFilesIT`, `pom.xml`, `destination/lock/maven-dependencies.txt`; the legacy lines cited (`CBEXPORT.cbl:65-69, 301`, `CBIMPORT.cbl:37-41, 261`, EXPFILE absent from `CARDDEMO.CSD`).
- **Found**: data access only, on `KeyedTable` of the shared core; EXPORT-RECORD-DATA kept as its 460 bytes (D7). Nine integration tests on the real database, expected values from the EBCDIC sample loaded with plain SQL, each shown failing once by a changed expected value. The lock change adds only `export-import` test-scope lines.
- **Shared parts**: none written; nothing another unit would write again.
- **Parity given up**: none. Left to prog-CBEXPORT (X5): VSAM status 21 on an out-of-order sequential WRITE, which `KeyedTable.write` does not answer; the sample's missing keys 451-459 for the references of CBEXPORT and CBIMPORT.
- **MISSING cost**: the same false report as CN10 (M68, cost attached after the run); accepted, X5. Still owed: `MUST_SAY` in `tools/queue.py` should accept "attached later".
- **Done**: pull request #101 merged, issue #40 closed, branch deleted; X1-X4 copied to `decision-log.md`, X5 added by the review.
- **Agent's run**: 944.9 s (`issues/metrics/data-export-import.md.metrics.json`); tokens and cost to be attached from its transcript.
- **Owed**: nothing for this unit. prog-CBEXPORT and prog-CBIMPORT no longer wait for it.
