# Council on two scenarios of COACTUPC (decision AUPR3, applied by AUPR4)

- `prompt.md`: the question, as given to Codex. `codex-answer.md`: its full answer. `codex-run.log`: the run
  (Codex CLI, read-only sandbox, standard input closed; 82 s, 56,961 tokens). Local paths in the two files were
  shortened to paths of the repository.

What it changed: `first-entry` expects ACTSSN1, ACTSSN2, ACTSSN3 = `999`, `99`, `9999`, and
`ssn-first-invalid-skips-rest` expects ACTSSN2, ACTSSN3 = `99`, `9999`. The program sends those fields as nulls with
a full SEND MAP and ERASE, so the terminal shows the INITIAL of the physical map (`app/bms/COACTUP.bms:264-284`).
Five values, and that line added to the evidence of both scenarios. No other expected value changes.
