# Review of #22 `prog-CBCUS01C`: merged

- **Checked**: `tools/queue.py review 22` (protected-paths and tests-conformance-parity green, 13m20s; CLEAN; 6 files, 0 outside the unit, 0 missing); the description in full; the whole diff (`CBCUS01C.java`, the new services file of `accounts`, `CBCUS01CTest.java`, the marker, the metrics note); each paragraph against `legacy/app/cbl/CBCUS01C.cbl:70-174`.
- **Found**: a faithful translation: the double DISPLAY of every record (`:78`, `:96`), APPL-RESULT 8/0/12/16 as written, the three error texts kept with their different file names, Z-DISPLAY-IO-STATUS and Z-ABEND-PROGRAM through `BatchParagraphs`. Gate: 2 of 2 recorded cases (`readcust-step05`, `no-custfile`). No test changed; the one new unit test states offsets from `CVCUS01Y.cpy:4-23`.
- **Shared parts**: the agent says none, and the review agrees: `customerRecord` (the 500-character image) serves only this DISPLAY; CBIMPORT writes CUSTOMER-RECORD field by field through the data layer (`CBIMPORT.cbl:288-312`), as `cardXrefRecord` of CBACT03C stayed in its program.
- **Parity given up, stated**: a stored FILLER that is not spaces would show as spaces (CU3); no record of the legacy data has one (A3, K4).
- **Done**: pull request #109 merged (`7c694d6`), issue #22 closed, branch deleted; CU1-CU4 copied to `decision-log.md`, CUR1 added by the review.
- **Agent's run**: 269 s (`issues/metrics/prog-CBCUS01C.md.metrics.json`), green at the first run; tokens and cost to be attached from its transcript.
- **Owed**: nothing for this unit. The new services file of `accounts` will take a line from each other batch program of the module (CBACT01C first): expect a textual conflict if two run in parallel.
