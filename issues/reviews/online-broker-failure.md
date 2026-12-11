# Review of #154 `online-broker-failure`: merged

- **Checked**: `tools/queue.py review 154` (checks green, protected-paths 7 s, tests-conformance-parity 15m00s; CLEAN; 4 files, 0 outside the unit, 0 missing; lock unchanged); the description in full; the whole diff of `Region.java` and `BrokerFailureIT.java`; rows G8, GR3, CR-R2, NW12-2; the `Region.Queues` bean (`RegionConfiguration.java:35-41`).
- **Found**: `Region.run` now catches a `RuntimeException` of `queues.put` after the commit, logs transaction, count and queues, and returns the outcome of the committed task; nothing else changes (no retry, no outbox, abend and non-RETURN paths as before). The application's put is one transacted JMS session, so a refusal loses all the messages of a task, never a part.
- **Test**: `BrokerFailureIT`, 2 tests, shown red before the change (`UncategorizedJmsException` at `Region.java:144`); expected values traced to `CORPT00C.cbl` (17 JCL records `:81-125`, dates `:217-236`, ERRMSG `:449-452`, RETURN `:585-591`) and to G8/GR3. The test program installed as COSGN00C lives only in a region the test builds.
- **Shared parts**: none written. **Parity given up**: none (G8's lost messages were already stated).
- **Done**: pull request #159 merged (`4979688`), issue #154 closed, branch deleted; OB-1 to OB-5 copied; review row OB-R1; GR3, CR-R2 and NW12-2 paid.
- **Agent's run**: 1353.8 s (`issues/metrics/online-broker-failure.md.metrics.json`); tokens and cost attached from its transcript after the run, not measured here.
- **Owed**: nothing for this unit. `main` not checked here: the loop checks it once after the last review of the wave.
