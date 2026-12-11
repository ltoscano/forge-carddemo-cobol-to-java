# Review of #33 `prog-COBIL00C`: pull request #158 merged

- **Checked**: `tools/queue.py review 33`: 0 missing, 9 files, 0 outside the unit; protected-paths and tests-conformance-parity green on head `12a13fe` (run `46894377331`, 13:42-13:55 UTC), merge state CLEAN.
- **History**: held twice for the harness, not the translation: BPR1 (`then.screen.sends` not compared, corrected by #169) and BPR4 (`prefix_only` counted as an exact number of SENDs, corrected by #173, BPR5); after #173 the agent's quick run gave 30 of 30.
- **Read**: `Cobil00c.java` (695 lines, unchanged since BPR1) again whole against `COBIL00C.cbl:99-566`: paragraphs in order, payment block that does not re-test WS-ERR-FLG (`:208-242`), double SEND (`:242`), TRAN-AMT losing the tenth digit (`:224`), 9(16) wrap (`:217`), FILLER from READPREV (TX1), GREEN kept by later errors.
- **Not found**: no test, scenario or protected path touched; no scenario value in the code; `accountKey` / `notNumericKey` exist nowhere else; nothing not specific to the unit.
- **Base**: `main` gained only #177 (additions to `sharedcore.file.table`, a Jackson dependency, the loader, the lock) after the checks ran; nothing in `tools/`, `tests/`, `destination/parity-tests/`, and `TableBrowse` untouched: merged without re-running (AAR8 read narrowly, as T2R3 and AAR9).
- **Done**: merged (merge commit `a19823c`), issue #33 closed; decisions BPD1-BPD7 and review row BPR6 in `decision-log.md`.
- **Limit stated**: BPD2 (TRAN-ID not numeric read as zero) follows GnuCOBOL 3.2; z/OS would likely abend, not verified by execution.
- **Agent's runs**: 808.9 s + 383.1 s + 166.4 s (`issues/metrics/prog-COBIL00C*.md.metrics.json`); tokens and cost attached later from the transcript.
- **Owed**: nothing for this unit.
- `main` not checked here: the loop checks it after the last review of the wave.
