I would **amend the proposed decision**. AU2 identifies an invalid delete, but its claimed observable ending misses EXEC DLI’s automatic error handling. AU3’s checkpoint-position reading is correct. The disputed conclusions are recorded in [decision-log.md:580–581][decisions].

I consulted IBM’s indexed online documentation; several direct page/PDF requests returned HTTP 403 or timed out. The quotations below come from retrieved IBM documentation, not recollection. I made no repository changes and did not execute IMS.

**Q1: the underlying delete fails with DJ, but this EXEC DLI BMP should abend U1041 before executing its COBOL error branch.**

The absence of separate hold spellings does not invalidate the successful child deletes. IBM’s *IMS Application Programming APIs*, topic **“Comparing EXEC DLI commands and DL/I calls,”** states:

> “Get commands are just like Get Hold calls, and the performance of Get commands and Get calls is the same.”

Thus EXEC DLI `GN`/`GNP` can supply the retrieval needed for an update. [IBM publication and topic](https://www.ibm.com/docs/en/ims/15.5.0?topic=programs-comparing-exec-dli-commands-dli-calls)

However, *IMS Application Programming APIs*, topic **“DLET command,”** prohibits intervening commands on the same PCB between retrieval and deletion:

> “You cannot issue any commands using the same PCB between the retrieval command and the DLET command, […]”

The retained summary buffer does not substitute for a fresh retrieval. [IBM publication and topic](https://www.ibm.com/docs/en/ims/15.5.0?topic=commands-dlet-command)

Here, the root retrieval is followed by child `GNP` commands before the root `DLET`; the unsuccessful final `GNP` is an intervening command too. These are separate single-segment retrievals, not one command retrieving the root and child together. [CBPAUP0C.cbl:144–157][main], [CBPAUP0C.cbl:223][gn], [CBPAUP0C.cbl:255][gnp], [CBPAUP0C.cbl:335][rootdelete]

IBM’s *IMS Messages and Codes, Volume 4: IMS Component Codes*, topic **“DJ,”** explains:

> “The program issued a DLET or REPL call that was rejected because the segment was not currently in hold status.”

That supports the underlying DJ diagnosis. [IBM publication and topic, PDF p.158](https://www.ibm.com/docs/en/SSEPH2_15.2.0/pdf/IMS_15.2_Messages_and_Codes_Volume_4_IMS_Component_Codes.pdf#page=158)

The crucial additional rule is in *IMS Application Programming*, topic **“Specifying the DL/I interface block (DIB).”** DJ is absent from its exhaustive list of returnable statuses. Other error statuses terminate a command-level program automatically; IBM expressly says:

> “Batch BMP programs abend with abend 1041.”

Consequently, a low-level DJ must not simply become an ordinary return to this COBOL program. [IBM returnable-status list](https://www.ibm.com/docs/en/ims/15.5.0?topic=elements-specifying-dli-interface-block-dib), [IBM automatic-abend rule](https://www.ibm.com/docs/en/ims/15.4.0?topic=elements-specifying-dli-interface-block-dib)

Applying those rules to the command sequences in [CBPAUP0C.cbl:144–157][main]:

| Commands preceding the root delete on that PCB | Result |
|---|---|
| Successful child `GNP`, then another child `GNP` returning GE | Root delete fails the hold requirement; EXEC DLI abends U1041. |
| Successful child `GNP`, successful child `DLET`, then child `GNP` returning GE | Same result. Deleting the child does not restore eligibility to delete the root. |
| Root `GN`, then the first child `GNP` returning GE because there are no children | Same result. The failed child command intervened after the root retrieval. |

Therefore, the statements after the root `DLET` are not reached: neither failure DISPLAY in `6000`, nor `9999-ABEND`, nor its assignment of return code 16 and `GOBACK`. The optional debug DISPLAY **before** the delete remains reachable. Final checkpoint and totals are also not reached. [CBPAUP0C.cbl:331–345][rootdebug], [CBPAUP0C.cbl:377–383][abend], [CBPAUP0C.cbl:169–180][finish]

The earlier child deletion is **backed out**, assuming normal recovery completes. IBM’s *IMS Application Programming*, topic **“Backing out database changes,”** says for BMP programs:

> “If your program terminates abnormally, the changes the program has made since the last commit point are backed out.”

Previously committed changes remain committed. [IBM publication and topic](https://www.ibm.com/docs/en/ims/15.4.0?topic=programs-backing-out-database-changes)

For the three deletion fixtures, the corrected expectations should therefore be:

| Scenario | Expected database state after U1041 backout |
|---|---|
| `delete-nonapproved-detail-and-zero-approved-summary` | Summary retained; earlier child deletion restored. [Fixture:278][sdelete] |
| `delete-summary-despite-unexpired-declined-child` | Summary and unexpired child retained. [Fixture:410][sretain] |
| `debug-processing-across-two-summaries` | Stop at the first summary’s root-delete attempt; first child restored; second summary never processed. [Fixture:522][sdebug] |

All three should expect **U1041, no final checkpoint or totals, and no DISPLAY/GOBACK sequence from `9999-ABEND`**, by the IBM command-interface rule and the source locations above.

The Java implementation correctly clears its held segment before the unsuccessful child lookup and returns DJ when deletion lacks a held segment. That establishes the low-level result, but command-level parity additionally requires the U1041 behavior and backout boundary. [DliPcb.java:204–225][nextchild], [DliPcb.java:264–270][javadelete], [DliPcb.java:384–392][refuse]

**Q2: successful CHKP loses this full-function PCB’s position; the next root GN starts again.**

IBM’s *IMS Application Programming APIs*, topic **“CHKP command,”** covers basic and symbolic checkpoints and states:

> “Both commands cause a loss of database position at the time the command is issued.”

It requires position to be reestablished explicitly. [IBM publication and topic](https://www.ibm.com/docs/en/ims/15.6.0?topic=commands-chkp-command)

*IMS Application Programming*, topic **“Issuing checkpoints,”** identifies database-organization exceptions, including GSAM and particular DEDB processing. It provides no general BMP exemption for full-function databases. [IBM publication and topic](https://www.ibm.com/docs/en/ims/15.4.0?topic=integrity-issuing-checkpoints)

The supplied configuration selects BMP, uses a DB PCB with `PROCOPT=AP`, defines HIDAM/VSAM storage, and issues basic `CHKP ID(...)`. [CBPAUP0J.jcl:24–25][jcl], [PSBPAUTB.psb:17–20][psb], [DBPAUTP0.dbd:18][dbd], [CBPAUP0C.cbl:355][checkpoint]

`A` permits the update operations; `P` permits path calls. Neither means “preserve position across checkpoint.” See IBM’s *IMS System Utilities*, topic **“Full-function or Fast Path database PCB statement,” PROCOPT**. [IBM publication and topic](https://www.ibm.com/docs/en/ims/15.4.0?topic=statements-full-function-fast-path-database-pcb-statement)

IBM’s *IMS Application Programming APIs*, topic **“GN/GHN call,”** supplies the next step:

> “If no position has been established in the hierarchy, GN retrieves the first segment in the database.”

Together with the command-level GN search rules, that means the next `GN SEGMENT(PAUTSUM0)` returns the first available root. [IBM “GN/GHN call”](https://www.ibm.com/docs/en/ims/15.4.0?topic=management-gnghn-call), [IBM “GN command”](https://www.ibm.com/docs/en/ims/15.6.0?topic=commands-gn-command)

The source resets its processing counter and immediately issues that GN; it performs no repositioning GU. [CBPAUP0C.cbl:160–165][periodic] The Java checkpoint implementation likewise commits and clears PCB position. [BatchPsb.java:31–35][batchcheckpoint]

For the unchanged fixtures, with successful calls and no concurrent database changes, this produces repetition instead of reaching end of database. Their roots have positive approved counts and no supplied children, so summary deletion is skipped. [Scenarios:1504][sfrequency], [Scenarios:1604][sreset], [Scenarios:1697][sdisplay]

**Use bounded traces, but make them actual harness assertions.**

The following are proposed observation limits, calculated from those fixtures and the loop above—not IMS execution recordings. Count every completed DL/I command, including CHKP, and stop before command `N+1`.

| Scenario | Limit | Required observations |
|---|---:|---|
| `checkpoint-frequency-is-an-alphanumeric-comparison` | **2,002** | Calls 1–2,000 process roots 1–1,000 as GN/GNP pairs. Call 2,001 is CHKP. Call 2,002 is successful GN returning **root 1**. |
| `checkpoint-processing-counter-resets` | **4,003** | Checkpoints at calls 2,001 and 4,002. Both follow processing root **1,000**. Call 4,003 returns root **1** again. The second checkpoint displays total read count 2,000 and application ID 1,000. |
| `checkpoint-display-frequency-and-counter-reset` | **6,001** | The first 6,000 calls repeat GN(root **1**), GNP(GE), CHKP, 2,000 times. Success displays occur at checkpoint counts 1,000 and 2,000, both with application ID **1**. Call 6,001 returns root 1 again. |

These deductions use the existing parameters and datasets cited above, counter increments at [CBPAUP0C.cbl:228–233][increment], and checkpoint display/reset logic at [CBPAUP0C.cbl:358–364][checkpointdisplay].

Assert returned keys and statuses as well as command names. Record the limit as **harness observation stopped**, without inventing a legacy GOBACK, return code, or final totals.

This requires harness work: the current batch execution waits synchronously for program completion, and its message comparator ignores operation-only objects such as the DL/I entries presently used here. Merely adding a limit field and expected calls to JSON would not establish a working test. [ScenarioHarness.java:297–303][harnessrun], [ScenarioHarness.java:678–702][harnessmessages]

There is sufficient documentary evidence to specify these prefixes; lack of IMS access is not a reason to leave their expected behavior unknown. Keep them labelled “not verified by execution,” and, until supported, identify the concrete harness limitation.

Finally, the affected set extends beyond six: `nonnumeric-frequencies-are-not-validated` also expects termination after a successful periodic checkpoint. `final-checkpoint-failure-suppresses-totals` similarly assumes that the GN following a successful periodic checkpoint reaches the end. Both need review under the same reset rule. [Scenarios:1423–1491][sextra], [Scenarios:2405–2475][sfinal]

[decisions]: <repo>/.agents/method-aur2/decision-log.md:580
[main]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144
[gn]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223
[gnp]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255
[rootdelete]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:335
[rootdebug]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:331
[abend]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377
[finish]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:169
[sdelete]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:278
[sretain]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:410
[sdebug]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:522
[nextchild]: <repo>/.agents/method-aur2/destination/authorizations/src/main/java/org/carddemo/authorizations/data/DliPcb.java:204
[javadelete]: <repo>/.agents/method-aur2/destination/authorizations/src/main/java/org/carddemo/authorizations/data/DliPcb.java:264
[refuse]: <repo>/.agents/method-aur2/destination/authorizations/src/main/java/org/carddemo/authorizations/data/DliPcb.java:384
[jcl]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/jcl/CBPAUP0J.jcl:24
[psb]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/ims/PSBPAUTB.psb:17
[dbd]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:18
[checkpoint]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355
[periodic]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160
[batchcheckpoint]: <repo>/.agents/method-aur2/destination/authorizations/src/main/java/org/carddemo/authorizations/data/BatchPsb.java:31
[sfrequency]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:1504
[sreset]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:1604
[sdisplay]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:1697
[increment]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:228
[checkpointdisplay]: <repo>/.agents/method-aur2/legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:358
[harnessrun]: <repo>/.agents/method-aur2/destination/parity-tests/src/test/java/org/carddemo/paritytests/ScenarioHarness.java:297
[harnessmessages]: <repo>/.agents/method-aur2/destination/parity-tests/src/test/java/org/carddemo/paritytests/ScenarioHarness.java:678
[sextra]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:1423
[sfinal]: <repo>/.agents/method-aur2/tests/scenarios/CBPAUP0C/scenarios.json:2405