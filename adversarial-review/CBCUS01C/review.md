# Adversarial review of CBCUS01C (accounts, stratum executed, base 6620852)

- Tried: three breaks in `CBCUS01C.java`, one at a time, each judged by `tools/ci.sh --quick accounts CBCUS01C`; five invented inputs run on the legacy (reference container) and on the translation (parity harness).
- Breaks: **0 caught, 3 survived**. An abend on an empty file (decision), a first name shown without its leading spaces (value), a record with key 000000000 skipped (data): all stay green, because the two recorded cases hold only the 50 shipped records (keys 1-50, no blank or padded fields) and a missing file.
- Each survived break is real: with it applied, an invented case fails (empty-file: exit 0 recorded, 99 got; key-zero-and-leading-spaces: job log line 2 differs).
- Invented inputs: **3 same, 2 different**. Empty file, field limits (key 999999999, FICO 999, SSN 0) and key zero with leading spaces are displayed alike.
- Different 1, a defect of the translation: the FILLER X(168) of CUSTOMER-RECORD is always displayed as spaces; the legacy shows the stored bytes (`filler-not-spaces`). The unit test `CBCUS01CTest` asserts the spaces.
- Different 2, a limit of the data model: a record with spaces in CUST-FICO-CREDIT-SCORE cannot be loaded (`not a number`), while the legacy displays it (`fico-not-numeric`).
- Findings: 2 defects (FILLER, non-numeric field), 2 test holes (empty file; values the shipped data lacks).
- Not done: READ and CLOSE error branches (no input causes them), high-values in text fields, out-of-order or repeated keys (the reference loader refuses them).
- Every case, with its script, case.json and the legacy's result, is under `cases/`; each finding in `review.json` has the command that repeats it.
