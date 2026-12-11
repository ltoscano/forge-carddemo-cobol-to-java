# Review of #24 `prog-CBACT01C`: merged

- **Checked**: `tools/queue.py review 24` (both checks green on head `1053d96`, run 46698920992; CLEAN, 8 files, 0 outside the unit, 0 missing); the description in full; `CBACT01C.java` against `CBACT01C.cbl:140-426` and `COBDATFT.java` against `COBDATFT.asm:28-62`, paragraph by paragraph.
- **Found**: the translation follows the source, including what is odd in it: INITIALIZE of ARR-ARRAY-REC and VBRC-REC1 only on a good READ, the 2525.00 MOVE only when the debit is zero, and three output files that are never closed. Both recorded cases pass byte for byte (OUTFILE, ARRYFILE), and VBRCFILE matches as records (P5).
- **Tests**: two new unit tests, which cite the copybook and the assembler. No test, scenario or protected path was touched.
- **Parity given up**: none against the oracle. Two divergences from z/OS are stated and follow the reference runtime: the FD area kept after a WRITE (RA4) and X'F0' left by INITIALIZE (RA5). One cost is stated: three handles stay open until the end of the step (RA6).
- **Shared parts**: none taken. The INITIALIZE image of a signed zoned field has one user today. It becomes a shared unit when a second program needs it (RAR1).
- **Done**: pull request #115 merged (`18b8657`), issue #24 closed, branch deleted. Decisions RA1-RA7 copied, review row RAR1.
- **Agent's run**: 631.3 s. Tokens and cost are attached later from the transcript (`issues/metrics/prog-CBACT01C.md.metrics.json`).
- **Owed**: nothing for this unit. `main` is checked by the loop after the last review of the wave.
