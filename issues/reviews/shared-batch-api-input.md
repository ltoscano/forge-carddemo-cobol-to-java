# Review of #119 `shared-batch-api-input`: merged

- **Checked**: `tools/queue.py review 119` (both checks green on head `e359179`, CLEAN, 4 files, 0 outside the unit, 0 missing); the description in full; the whole diff (`IndexedFile.java` +170/-2, `ApiInputFileTest.java`, 10 tests).
- **Read for**: `of(...)` and every existing behaviour unchanged (the constructor only gains `inputOnly=false`); refused statements throw before `statement(...)`, so they are neither announced nor change the status; a RANDOM file never asks for a browse at OPEN, so a file with no supplier opens; 02 comes from the reader's `DUPLICATE_ALTERNATE_KEY`, as for `of`.
- **Tests**: expected statuses cite the legacy lines and the file-status probe, not the new code; each shown failing once (10 of 10), the refusal shown load-bearing (guard off: 2 red); no existing test touched; CBACT01C, CBACT02C, CBACT03C, CBCUS01C green unchanged in the checks.
- **Shared parts**: the unit is the shared part, for the six units waiting on it (NW7-1); nothing built that no program uses. Parity given up: none.
- **Done**: pull request #124 merged (`5a96aa0`), issue #119 closed, branch deleted; AI1-AI5 copied to `decision-log.md`, AIR1 for the review.
- **Agent's run**: 1072.2 s, 757 s of it the full acceptance run; cost attached later from the transcript (`issues/metrics/shared-batch-api-input.md.metrics.json`).
- **Owed**: #23 prog-CBSTM03B, `needs-attention`, gets "May go on" and `ready` (NW7-1); prog-CBEXPORT, CBTRN01C, CBTRN02C, CBTRN03C, CBACT04C are unblocked; CBTRN03C still lacks a read of TRANTYPE and TRANCATG in the `api` of transaction-types (NW7-1).
