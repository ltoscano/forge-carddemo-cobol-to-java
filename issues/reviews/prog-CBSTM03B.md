# Review of #23 `prog-CBSTM03B`: stopped, a missing shared part

- **Checked**: `tools/queue.py review 23` (no pull request; branch `prog-CBSTM03B` at `1816593` holds only the metrics note); the agent's comment in full; `CBSTM03B.CBL:31-53, 159-179`; `cards/api/CardCrossReferences.java:33`; `sharedcore/batch/IndexedFile.java:67-127`; `sharedcore/file/KeyedFile.java:16-49`; the rule `context-api-only` (`ArchitectureTest.java:107-122`); every INDEXED SELECT with SEQUENTIAL or DYNAMIC access in `legacy/app`.
- **Found**: the stop is right. XREFFILE belongs to `cards` and `accounts` may read it only as an `api` browse; `IndexedFile` (FILE STATUS, forced answers) takes only a `KeyedFile` of nine operations, of which a sequential input file uses two. Nothing in the shared core bridges them.
- **Kind**: a missing shared part. Two units need it: #23 (XREFFILE) and CBEXPORT #42 (five files of three contexts); the other ten sequential indexed reads of the legacy are of the program's own context. Not a change of the method.
- **Decided**: SBR1. A small shared unit in the shared core (a SEQUENTIAL `IndexedFile` built from a DD name and an `api` browse), opened by `next-wave`; #23 and #42 wait on it by dependency.
- **Done**: comment on #23 (what is owed), note on #42; #23 stays `needs-attention`.
- **Owed**: the shared unit (to `next-wave`); then #23 relabelled `ready`, resumes on its branch with the agent's notes (Task-to-JobStep bridge specific to the unit, `RecordLayout` for the record images).
- **Agent's run**: 193.1 s; cost attached after the run (`RUN_METRICS_TOKENS=later`), not known here.

# Review of #23 `prog-CBSTM03B`, pull request #130: merged

- **Checked**: `tools/queue.py review 23` (both checks green, CLEAN; 8 files, none outside the unit, nothing missing); the description in full; the whole diff of `CBSTM03B.java` (318 lines) and `CBSTM03BIT.java` (134 lines) against `CBSTM03B.CBL` (230 lines).
- **Found**: a faithful translation; the oddities are kept (an unhandled operation still copies the file's last status, an unknown DD leaves LK-M03B-RC untouched). Five decisions stated (SB1-SB5); the use of `randomInput` on own-context files is stated (SB2). The expected values of the integration tests check by hand (offsets of COSTM01, sign overpunch).
- **Not sent back**: (1) FILLER of CARD-XREF-RECORD built as spaces from the `cards` api: no difference on the delivered data, unused by CBSTM03A (SBR2). (2) `numericKey` is the TLR3 piece already owed. (3) No scenario reads a record back: 8 of them name CBSTM03B's FD fields, absent from the store layouts; the agent's 5 integration tests cover that path (SBR3).
- **Done**: merged (`d6085e3`), #23 closed; rows SB1-SB5, SBR2, SBR3 in `decision-log.md`; comment on #23.
- **Owed**: SBR3, a correction of the 8 scenarios of `tests/scenarios/CBSTM03B` (copybook fields, expected values from the typed record); TLR3 should also replace `CBSTM03B.numericKey`.
- **Agent's run**: 1233.6 s (`issues/metrics/prog-CBSTM03B-resumed.md.metrics.json`); tokens and cost attached later. This review: cost reported as 0 (`RUN_METRICS_TOKENS=later`).
