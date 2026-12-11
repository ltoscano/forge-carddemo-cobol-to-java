# Adversarial review of CBACT03C (cards, stratum executed)

Base `66208528`; base check `tools/ci.sh --quick cards CBACT03C`: QUICK OK. Each break was run alone with the same command and undone.

- **Breaks: 1 caught, 2 survived.** Caught: reading XREFFILE through the alternate index (account id order), by `readxref-step05`. Survived: (decision) a failed READ treated as end of file, so the step ends 0 instead of abending 999. No test reaches `CBACT03C.cbl:100-101, 109-113`. (value) XREF-ACCT-ID 9(11) narrowed to `int`: the shipped ids run from 1 to 50.
- **Invented inputs: 2 same, 2 different, 1 not comparable.** Same: empty file; one record with the largest customer and account ids. This case is the test that break 2 lacked.
- **Different 1:** a FILLER that is not spaces. The legacy displays its bytes; `CBACT03C.cardXrefRecord` writes spaces (translation defect, `CBACT03C.java:170-182`).
- **Different 2:** XREF-CUST-ID holding spaces. The legacy displays it; the destination's loader refuses the record (`numeric(9)` column). This is a limit of the data layer, not of the program.
- **Not comparable:** keys that mix letters and digits. The reference runtime orders the indexed file in ASCII (and cannot load one in EBCDIC order, status 21); the translation uses EBCDIC order (S3), which is what z/OS does.
- One data break was discarded (insertion order instead of key order): no state the source can reach tells the two apart.
- Findings: 2 translation defects, 2 test holes, 1 reference doubt. The cases are under `cases/`, with their scripts and the legacy's outputs.
