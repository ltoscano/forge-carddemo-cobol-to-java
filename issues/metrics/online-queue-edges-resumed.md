# online-queue-edges (#62), resumed after QER1/QER2: the request queues start CDRD, CDRA and CP00

The earlier run stopped before writing (note `online-queue-edges.md`); the method change it asked for was merged as
#179 (QER2). This run merged `main` into the branch and did what the review left to the unit.

Written, all in `destination/online`: `Region.started` (a task started by a message) and the MQ work of every task in
`TaskUnitOfWork(transactions, delivery)`, with a thin unit of work that notes the messages the MQ calls hand over so
that none is put twice; `QueueListeners` (one transacted JMS listener per request queue, `queue-triggers.tsv`);
`MqMessages` (the message descriptor and the MQGMO-CONVERT conversion on JMS); `RegionConfiguration.queues` keeps the
descriptor; CDRA and CDRD in the CSD table (`CRDDEMOM.csd`); `TerminalGatewayIT` reads that CSD too; `QueueEdgesIT`
(5 tests: CDRD identity, order of queued requests, CDRD failing at its SYNCPOINT, CDRA in EBCDIC, CP00 declined then
program check).

Run, in the test container: `QueueEdgesIT` 5/5; seven mutations of the implementation, each red on at least one test
and every test red at least once; `tools/ci.sh --quick online`: `ci: QUICK OK` (online 58 integration tests, gate 44
programs, 42 translated, 994 tests passed, 0 problems); `tools/protected_paths.py`: 0 protected files.

Corrected on the way: a first version also put, after an abend, the transient-data messages a task wrote before it;
`TerminalGatewayIT` (two tests of the gateway unit) expects none, so the gateway's behaviour was kept.

Decisions QE1-QE8 in the pull request. Not run: the full `tools/ci.sh` (the checks of the pull request run it).
