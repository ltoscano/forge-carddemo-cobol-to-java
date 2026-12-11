# prog-COPAUS0C (issue #56): stopped, needs attention

Translation complete on branch `prog-COPAUS0C`: `COPAUS0C.java` (976 lines, `COPAUS0C.cbl:178-1031`), registration file,
`destination/translated/COPAUS0C`. Quick run: 41 tests, 29 passed, 7 cannot be set up (`given.platform`), 5 failed.

The five failures give a CUSTDAT row `000000001` or an ACCTDAT row `00000000001` with only the key and expect blank
names, addresses and zero limits; the harness fills those rows from the legacy sample (P10), and the source shows what it
reads (`COPAUS0C.cbl:757-783`). The author's prose says unspecified fields take their COBOL defaults
(`tests/scenarios/COPAUS0C/codex-answer.md:1`): the same defect as AVR1 (COACTVWC), corrected by a `given-defaults.json`
in a `method` pull request (AVR2). Details and decisions D1-D5 in the comment on issue #56.

To resume: after the scenarios are corrected and the issue relabelled `ready`, merge `origin/main`, run the quick run,
then open the pull request.
