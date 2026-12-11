# Review of #36 `prog-CBACT04C`: merged

- **Checked**: `tools/queue.py review 36` (protected-paths and tests-conformance-parity green, 15m32s; CLEAN; 5 files, 0 outside the unit, 0 missing); the description in full; `CBACT04C.java` (584 lines) read whole against `CBACT04C.cbl:180-648`.
- **Found**: paragraphs kept one by one, quirks kept (dead `PERFORM 1050-UPDATE-ACCOUNT` at `:219-220`, the DISCGRP open message of another file at `:281`, abend on XREF status 02); INTO only on a successful READ; TRAN-RECORD kept across writes; no test file in the diff; CBR2's helpers used, none copied.
- **Verified**: IC-2 on the recording: bytes 56-131 and 330-349 of all 50 records of `intcalc-after-posttran/outputs/TRANSACT` are X'00'.
- **Shared parts**: `db2FormatTimestampZ` (Z-GET-DB2-FORMAT-TIMESTAMP) is also in CBTRN02C (#38, not started); accepted as CBR2, owed to the shared core before #38 (IC-R2).
- **Parity given up**: none unstated; the REWRITE through `AccountBalancePostings` is not announced to the test hook (IC-1, stated).
- **Contradiction found**: CB2 (CBTRN01C, spaces for a WORKING-STORAGE record without VALUE) against IC-2 (X'00' recorded); a reference case with an empty DALYTRAN owed (IC-R3).
- **Done**: pull request #157 merged (`3639fbf`), issue #36 closed, branch deleted; IC-1 to IC-6 copied; review rows IC-R1 to IC-R3.
- **Agent's run**: 720.1 s; tokens and cost attached later from its transcript (`issues/metrics/prog-CBACT04C.md.metrics.json`).
- **Owed**: IC-R2 to `next-wave` (before #38); IC-R3 to the references step. `main` not checked here: the loop checks it after the wave's last review.
