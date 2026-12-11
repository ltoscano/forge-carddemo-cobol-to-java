# Adversarial review of CBTRN02C (module transactions, stratum executed)

Base reviewed: 6620852 (`tools/ci.sh --quick transactions CBTRN02C`: QUICK OK, 7 parity cases green).

**Breaks: 3 made, 0 caught, 3 survived.** (1) decision: the expiration test `>=` made `>` (a transaction dated on the expiration day is rejected); (2) value: WS-TEMP-BAL S9(09)V99 kept exact instead of truncated to nine integer digits; (3) data: the account looked up by XREF-CUST-ID instead of XREF-ACCT-ID. All three pass the 7 recorded cases: every shipped transaction is dated 2022-06-10 and every expiration is 2023 or later, every shipped cycle credit and debit is 0, and in all 50 shipped cross-reference records the customer id equals the account id.

**Invented inputs: 5 run on the legacy and on the translation, 5 same, 0 different.** WS-TEMP-BAL overflow; ADD overflow of TRAN-CAT-BAL, ACCT-CURR-BAL and ACCT-CURR-CYC-CREDIT (the legacy truncates, and so does the translation); the equality limits of both tests plus a transaction failing both (103 wins); an empty DALYTRAN; a category balance created and then updated in the same run. The `boundaries` case catches break 1, and the two overflow cases catch break 2 (checked with both breaks applied: 3 cases red). No case was built for break 3.

**Findings: 3 test holes, no translation defect.** These inputs are missing from the recordings: a transaction date equal to the expiration date, a cycle balance over nine digits, and a cross-reference whose customer and account ids differ.

Not done: a DALYTRAN that ends inside a record (`reference.py run` refuses such an input, so the legacy's read status there is unknown); the full CI run.
