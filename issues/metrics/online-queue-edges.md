# online-queue-edges (#62): stopped before writing, a gap in the program contract

Nothing written in `destination/`. The branch carries only this note and its metrics.

Read: the issue; decisions I7, I14, I15, I16, M64, S1, S13, S14, P2, G8, GR3, CD1, CD3, CD4, CDR1, AAD1-AAD6, AAR9;
`destination/online` (Region, RegionConfiguration, pom, application.yaml, the CSD tables); the contracts `Task`,
`Reply`, `OnlineProgram`, `Abend`; the shared MQ side (`MqCalls`, `Mqmd`, `Mqtm`, `MqConstants`); the translations
`Codate01`, `COPAUA0C`; the sources CODATE01, COACCT01 (its MQ calls), COPAUA0C (1000, 2000, 3100, 5000, 6000-7100,
8400, 9000-9990); the two READMEs of the MQ extensions; the CSD of CDRD and CDRA.

Why it stopped (rule "you need a change in the shared core, in a contract"): the deliverer of the messages must apply
the unit of work each program asks for its MQGET and MQPUT, and the contract does not tell it.

1. Whether the request was got, and each message put, under syncpoint is not carried. CODATE01 and COACCT01 get and
   put under syncpoint (`CODATE01.cbl:296-299`, `:379-381`; `COACCT01.cbl:347-350`, `:475-477`): a failed task backs
   out its get, so the request returns to the queue, and its puts. COPAUA0C gets and puts with NO-SYNCPOINT
   (`COPAUA0C.cbl:389-391`, `:753-754`): a failed task has consumed its request and its reply is delivered.
   `MqCalls` receives `Mqgmo` and `Mqpmo` and keeps neither; `Task.MessageArrived` and `Reply.Message` carry the
   descriptor only (M64).
2. A message put outside syncpoint by a task that then fails with a program check is lost. COPAUA0C puts its reply
   (MQPUT1, NO-SYNCPOINT, 7100, `:753-766`) before 8000-WRITE-AUTH-TO-DB (`:460-464`); on a decline of a card found in
   the cross-reference 8400 adds the PA-TRANSACTION-AMT of a detail area never written (`:821`), a program check in
   the translation (AAD3: `COPAUA0C.number`, `Decoded.orThrow`, IllegalStateException). With one message per task
   (CD3) this is the first request of every task, so every such decline ends ASRA. In the legacy the requester has
   its decline; in the destination `Region` turns the exception into ASRA and the messages of `MqCalls` go with the
   program's working storage: the requester gets nothing. `COPAUA0C.handle` gives its reply back only for `Abend`.

Found on the way, in this module and to be done when the unit resumes: `Region` ignores the messages of
`Abend.before()` (it keeps only the sends), and the scenario `COPAUA0C/summary-replace-fails-after-reply` expects the
reply put before the ABEND DHDA to be delivered; `RegionConfiguration.queues` drops the descriptor of the messages it
puts (identity, persistence, expiry of COPAUA0C's reply, `:744-751`); the CSD table of the region has no CDRD and
CDRA (`CRDDEMOM.csd` is not among its three CSDs); the request queues that trigger CDRD, CDRA and CP00 are not under
`legacy/` (the READMEs name `CARDDEMO.REQUEST.QUEUE` and `AWS.M2.CARDDEMO.PAUTH.REQUEST`).

Not run: no build, no test (nothing was written).
