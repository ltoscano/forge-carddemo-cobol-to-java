# Review of #45 `batch-external-edges`: merged

- **Checked**: `tools/queue.py review 45` (checks green on the head `230bb3f`: `protected-paths`, `tests-conformance-parity` 15m14s; CLEAN; 18 files, 0 outside the unit, 0 missing); the description in full; the whole main diff (`Ftp`, `Tso`, `FtpEndpoint`, `Jobs`, `JobRunner`, `Utility`, `BatchConfiguration`, `application.yaml`, the Maven lock) and the whole `ExternalEdgesIT`, plus the one-line change to `JobRunnerIT`.
- **Found**: expected values come from the records the test writes (80-byte padding and CR LF for the ASCII PUT; the statement lines for the PDF text); the received file is read from the FTP container, not through FTP; no expected value in the code, no branch on a test's input. `JobRunnerIT` gains the two new job names only (EE8). Three mutations named by the agent, four tests red (not re-run here).
- **Verified on the legacy**: `FTPJCL.JCL:1, 30-41` and `TXT2PDF1.JCL:1, 24-39`, as the pull request cites them.
- **Lock**: commons-net 3.13.0 and pdfbox/fontbox/pdfbox-io 3.0.8 as EER2; commons-io moves from 2.20.0 test to 2.21.0 compile (pulled by PDFBox), modules batch and architecture-tests only.
- **Shared parts**: `utility/Tso.java` (IKJEFT1B) is kept for #60 (DB2 jobs with DSN commands), which comes after this unit in the same module (I8): no repetition, no shared unit. `Jobs.attributes` stays in the module.
- **Parity given up, stated**: PDF layout unresolved (S15, EE5); a failed FTP step ends with RC 8 although z/OS without `EXIT` may give RC 0, unverified (EE4, kept by EER4).
- **Done**: pull request #186 merged (`0cde8ae`), branch deleted, #45 closed by its keyword; EE1-EE8 copied; review rows EER3 and EER4.
- **Agent's runs**: stopped run 121.4 s, resumed run 1780.4 s (`issues/metrics/batch-external-edges.md.metrics.json`, `batch-external-edges-resumed.md.metrics.json`); tokens and cost to be attached from the agents' transcripts, not measured here.
- **Owed**: nothing for this unit. `main` not checked here: the loop checks it after the last review of the wave.
