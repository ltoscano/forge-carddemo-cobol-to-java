# Review of #50 `prog-PAUDBUNL`: merged (pull request #151)

- **Checked**: `tools/queue.py review 50` (0 missing, 8 files, 0 outside the unit); checks on head `837aa90` green (protected-paths 7s, tests-conformance-parity 10m53s); mergeable CLEAN; the description in full; the diff of `PAUDBUNL.java` read against `PAUDBUNL.CBL:157-314` and `PaudbunlIT.java` (4 tests) against the cited lines.
- **Found**: a faithful paragraph-by-paragraph translation; the status tests, the INITIALIZE of PAUT-PCB-STATUS after each GNP (`:284`) and the abend path without CLOSE match. DL/I calls go through #128's `Dbpautp0.batch` (PDR1 honoured), files through `SequentialFile`, packed field through `FieldCodec`. No code another unit would write, no test bent, no lock or scenario change.
- **Limit**: all 15 scenarios of PAUDBUNL still cannot be set up (`given.platform`; HR1, AUR3 (c)); the program is judged by its 4 integration tests on real PostgreSQL. Decisions PU-1 (numeric move re-signs) and PU-2 (no S0C7 on non-packed bytes) are stated deviations at edges no sample reaches.
- **Done**: merged (merge commit `d603aae`), branch deleted, #50 closed; decisions PU-1 to PU-6 and review row PU-R1 in `decision-log.md`.
- **Owed**: nothing for this unit. `main` not checked here: the loop checks it after the last review of the wave.
- **Agent's run**: 711.4 s for the resumed run (`issues/metrics/prog-PAUDBUNL-resumed.md.metrics.json`), 173.0 s for the stopped one; tokens and cost attached after the run, not known here.
- **Next** (`tools/queue.py next`): #28 prog-COACTUPC, #33 prog-COBIL00C, #42 prog-CBEXPORT.
