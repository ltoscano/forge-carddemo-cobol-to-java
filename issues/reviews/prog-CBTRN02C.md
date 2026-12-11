# Review of #38 `prog-CBTRN02C`: stopped, a defect of the shared core

- **Checked**: `tools/queue.py review 38` (no pull request; branch `prog-CBTRN02C` at `b85aac1`: translation, its registration, the agent's metrics; 4 files, none protected); the agent's comment on #38 in full.
- **Verified**: `CBTRN02C.cbl:34-38, 254-256` (indexed TRANFILE opened OUTPUT); `TRANFILE.jcl` STEP10/STEP15 load the INIT record into the cluster, so BF12's premise fails here; recorded TRANFILE sizes in the 7 cases match the agent's counts (262, 1, 1, 0, 0, 0 records; INIT kept in `no-dalytran`); `IndexedFile.java:162-163`, `Dataset.java:74-76` only mark a table allocated. The agent is right.
- **Reach**: indexed files opened OUTPUT are CBTRN02C TRANFILE and CBEXPORT EXPFILE (merged, no scenario plants an EXPFILE record); `IndexedFileTest.output_writes` checks only the written key. No merged result changes, by reading.
- **Not run**: the agent's 6 failures and its throwaway 7/7 with the table emptied were not repeated.
- **Decided**: T2R1, a defect of the shared core (as ACR1), not a change of the method; T2R2, option (a): OPEN OUTPUT of an indexed file empties the table, BF12 overturned, cost stated (POSTTRAN step 15 starts TRANSACT empty, as the reference runtime does).
- **Done**: comment on #38; label `needs-attention` kept; T2R1, T2R2 in `decision-log.md`. Nothing merged, no code changed.
- **Agent's run**: 602.6 s up to the stop; tokens and cost attached later from its transcript (`issues/metrics/prog-CBTRN02C.md.metrics.json` on its branch).
- **Owed**: the shared-core unit of T2R2 (next-wave), with its failing-first test and the run of CBTRN02C on top; then #38 "May go on": bring the branch up to date, add `destination/translated/CBTRN02C`, open the pull request, carry its five translation decisions.
