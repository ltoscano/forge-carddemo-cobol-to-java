# Review of #50 `prog-PAUDBUNL`: stopped, a missing shared part

- **Checked**: `tools/queue.py review 50` (no pull request; branch `prog-PAUDBUNL` holds only the metrics note); the agent's comment in full; `PAUDBUNL.CBL:216-243`; `DliPcb.java` (no `Responses` anywhere in the `data` package); PC1 in `decision-log.md`; forced DL/I answers counted over `tests/scenarios/*/scenarios.json`; `tests/cannot-set-up.json` (15 of 15 PAUDBUNL scenarios excused); pull request #123 (DBUNLDGS, decisions DB3, DB4 and its "not specific" list).
- **Found**: the stop is right. PC1 asks a program to announce every DL/I call whose answer it tests, and nothing does it for DL/I; seven programs force 341 DL/I answers (COPAUS0C 104, COPAUS1C 80, COPAUA0C 66, PAUDBUNL 34, DBUNLDGS 25, PAUDBLOD 22, CBPAUP0C 10). #123 has already written a local copy (`DBUNLDGS.Run.dli`).
- **Kind**: a missing shared part, in the authorizations data (`DliPcb`), not in the shared core. Not a change of the method.
- **Decided**: PDR1. A shared unit: `DliPcb` takes the `Responses` of the step or task, announces (function, segment), one rule for a forced answer starting from DB3/DB4; it replaces DBUNLDGS's copy if #123 merges with it.
- **Done**: comment on #50 (what is owed); #50 stays `needs-attention`.
- **Owed**: the shared unit (to `next-wave`), with #50, PAUDBLOD, CBPAUP0C, COPAUA0C, COPAUS0C, COPAUS1C depending on it; then "May go on" on #50, resuming on its branch with the agent's notes (OUTFIL2 layout open, D5; `IMSUNLOD` abend path).
- **Agent's run**: 173.0 s; cost attached after the run (`RUN_METRICS_TOKENS=later`), not known here.
