# Review of #47 loader-ims-database (pull request #112)

- Checked: `tools/queue.py review 47` (both checks green on head `8ae7efd`, run 46682234488, CLEAN, 12 files, 0 outside the unit, nothing missing); the description, the migration, `ImsDatabaseLoader`, `SegmentCodec`, `ImsRoundTripIT` and `IMS.md` read in full.
- Oracle checked by hand with a separate Python decode of `AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat`: 12 offsets stated by the test hold the stated bytes; 226 records (22 roots, 202 children); roots and children in byte order (IMS2). DBD sequence fields and the PSB PROCOPTs in `IMS.md` match the sources.
- Tests: written by the agent (I16); every expected value sits next to a `fileHolds` check on the oracle; failing shown for opaque storage and for reader and writer wrong the same way (not re-run here).
- Not specific code: `SegmentCodec` (row to segment bytes). Not a missing shared part: contexts write their own file adapters over the shared codec (`CardFiles`, `AccountFiles`); rules for `data-authorizations` in `destination/loader/IMS.md`.
- Parity: IMS3 (NULL plus raw bytes for non-values) and IMS4 (unload bytes kept, trailer not recomputed) stated with their cost; IMS1 corrects the issue (the sample is DFSURGU0's, not UNLDPADB's).
- Branch was behind `main` by #111 (shared-core mq/online), disjoint from the loader; merged without a new run.
- Done: merged (merge commit `d42edf6`), issue closed; decisions IMS1-IMS8 copied, IMSR1 for the review, in `decision-log.md`.
- Agent run: 1688.8 s wall-clock (`issues/metrics/loader-ims-database.md.metrics.json`); tokens and cost attached later.
- Owed: nothing for this unit. `main` not checked here: the loop checks it after the last review of the wave.
- Next offered by `tools/queue.py next`: #18, #31, #41, #48 (data-authorizations, now free of this dependency).
