# Adversarial review of COBSWAIT (module no-shared-data, stratum executed, base 6620852)

- **Tried:** three breaks of `Cobswait.java`, one at a time, each judged by `tools/ci.sh --quick no-shared-data COBSWAIT`: a value (MVSWAIT-TIME truncated to 4 digits), a decision (no call to MVSWAIT above 9999 centiseconds), the data (the last SYSIN card read instead of the first).
- **Breaks: 0 caught, 3 survived.** The only recorded case, `waitstep-wait`, has the delay `00003600`: its four high-order digits are zero and SYSIN has one card, so none of the three can be seen.
- **Invented inputs, run on the legacy (reference image, MVSWAIT stub) and on the translation (parity harness):** `large-delay` 00123456, `largest-delay` 99999999, `zero-delay` 00000000, `two-cards` 00000100 + 00003600: **4 same**.
- `trailing-spaces` ('3600    '): **not comparable**. The legacy (GnuCOBOL) reads it as 3600; z/OS would convert the spaces to zero digits (36000000); the translation refuses the value on purpose (IllegalStateException, Cobswait.java:54-61).
- **The invented cases catch the breaks:** with `large-delay` and `largest-delay` present, breaks 1 and 2 fail; with `two-cards`, break 3 fails. On the unchanged translation they pass.
- **Findings (2, test holes):** COBSWAIT's tests do not check a delay with non-zero high-order digits, and they do not check SYSIN with more than one record. The four equal cases under `cases/` close both holes.
- **No defect of the translation found.** Not done: an empty-SYSIN case, the job-level test `JobRunnerIT` against the breaks (module batch is not built by the quick run), see `review.json`.
