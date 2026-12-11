# Adversarial review of COACTUPC (accounts, stratum read)

Base 9f79029, green (`tools/ci.sh --quick accounts COACTUPC`: 166 tests, 164 passed, 2 cannot be set up). COACTUPC is the account update screen, judged by 166 scenarios derived from the source. Those scenarios cover the screen thoroughly: every edit message, the cursor and the red fields.

Three breaks, one at a time, each undone after its run. **All three survived: 0 caught, 3 survived.**

1. **Decision.** I removed the ACCT-CURR-CYC-DEBIT comparison from 9700-CHECK-CHANGE-IN-REC (COACTUPC.cbl:4125). After that, PF5 overwrites a change another user made to that field. Only ACCT-CURR-BAL and CUST-FICO-CREDIT-SCORE have a conflict scenario. The other 28 comparisons are untested in that direction.
2. **Value.** I changed the edit picture +ZZZ,ZZZ,ZZZ.99 (:371) to +ZZZZZZZ,ZZZ.99. No scenario shows an amount of 1,000,000.00 or more, so the millions and billions separators are never checked.
3. **Data.** I removed the exit after a failed account REWRITE (:4076-4081), so the customer record is rewritten anyway. Scenario account-rewrite-fails states `"data_changes": []`, but the harness treats an empty list as nothing to compare. 164 of the 166 scenarios state `[]`, and that harness judges every program tested only by scenarios.

Invented inputs: skipped, because the legacy cannot be run (CICS online program).

Findings: three test holes, no translation defect. Each has the command that repeats it, in review.json.
