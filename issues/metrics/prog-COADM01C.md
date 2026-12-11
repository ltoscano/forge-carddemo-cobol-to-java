# prog-COADM01C (issue #8): stopped, needs attention

COADM01C (`legacy/app/cbl/COADM01C.cbl`, 288 lines) translated into
`destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Coadm01c.java`, registered as an
`OnlineProgram`. `tools/ci.sh COADM01C`: 18 scenarios, 11 passed, 2 cannot be set up (excused by the issue), 5 failed.

The 5 failures (`option-two-user-add` to `option-six-transaction-type-maintenance`) have one cause: each expects
`CDEMO-TO-PROGRAM` = eight spaces in the commarea passed with the XCTL, gives no `CDEMO-TO-PROGRAM` in
`given.commarea`, and COADM01C never writes that field on this path (`COADM01C.cbl:139-145`). The value is what the task
received; the shared core keeps LOW-VALUES in a commarea field the task did not receive (decision OP4,
`Commarea.receive`). The conflict is between the scenarios and the shared core, not in the program: stopped as the
skill says, no code bent to the test. `destination/translated/COADM01C` not added. Details in the comment on issue #8.

Written that is not specific to this unit: nothing.
