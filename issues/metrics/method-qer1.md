# method-qer1: note of the work

Method change owed by QER1 (review of the stop of #62, `online-queue-edges`): MQ work joins the task's unit of work.
No program translated, no scenario, no expected value changed. Choices inside the design: QER2.

- Written, shared core only:
  - `UnitOfWork.put(Reply.Message, boolean underSyncpoint)` and `UnitOfWork.got(Task.MessageArrived, boolean)`,
    default methods that do nothing.
  - `TaskUnitOfWork.Delivery` (put; consumed; backed out), with `Delivery.NONE`, and a constructor
    `TaskUnitOfWork(transactions, delivery)`. Outside syncpoint, the delivery is told at once. Under syncpoint, the work
    is held: after the database commit of `commit()`/`end()` the get is consumed and the puts are delivered in order;
    on `rollback()`/`abandon()` the puts are dropped and the get is backed out.
  - `MqCalls` hands each successful put (MQPUT, MQPUT1) and the get to `task.unitOfWork()` as the call is made. It reads
    only the NO-SYNCPOINT bit of MQPMO/MQGMO; neither bit set counts as under syncpoint (z/OS default).
  - Javadoc of `Mqgmo` and `Mqpmo` updated.
- Shared, not specific to a unit: all of the above (users: CODATE01, COACCT01, COPAUA0C through `MqCalls`; the region
  when #62 gives it a delivery).
- Not changed: `Reply.messages()`, the scenario harness, `Region` (it still builds `TaskUnitOfWork(transactions)`, which
  delivers nothing, and still puts `Reply.messages()` after the commit). Left to #62, as QER1 says: a delivery in
  `Region` (and then not putting `Reply.messages()` a second time), the messages of `Abend.before()`, the descriptors in
  `RegionConfiguration.queues`, `CRDDEMOM.csd`, the request queue names.
- Proofs: `MqUnitOfWorkTest` (10 tests; a transaction manager stand-in, no database). Each one failed at least once:
  - With `MqCalls` as on `main` (nothing handed over): 8 of 10 red. For example,
    `a_put_outside_syncpoint_reaches_the_queue_even_if_the_task_then_fails` expected `["put CARDDEMO.REPLY.QUEUE REPLY"]`
    and got `[]`.
  - With the options ignored (every put and get treated as NO-SYNCPOINT): 5 of 10 red. For example,
    `a_put_under_syncpoint_not_committed_is_dropped_when_the_task_fails` expected empty and got
    `["put CARDDEMO.REPLY.QUEUE REPLY"]`.
  - With a put no longer kept in `Reply.messages()`: 2 of 10 red. `without_a_delivery_the_messages_are_given_back_as_before`
    expected `[REPLY, REPLY]` and got `[]`.
  - Green: 10 of 10, and `MqCallsTest` 13 of 13.
- `tools/ci.sh` (full run): `ci: OK`, 44 programs, 42 translated (994 tests passed), 0 problems. CODATE01 10 passed and 5
  cannot be set up; COACCT01 20/20; COPAUA0C 19 passed and 11 cannot be set up. Conformance: 21 rules, 0 failed.
  `tests/cannot-set-up.json` was regenerated identical.
- Not verified: the same counts on `main` in a run of this session (the gate reports 0 problems against the committed
  `tests/cannot-set-up.json`, which did not change).
