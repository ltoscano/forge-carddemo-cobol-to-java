# Council on two scenarios of COTRN00C (decision HO8)

- `prompt.md`: the question as given to Codex; `codex-answer.md`: its full answer; `codex-run.log`: the run (Codex
  CLI, read-only sandbox, standard input closed; 35,054 tokens). Local paths in the log were shortened.

When the harness began to compare `then.screen.send_count`, `pf8-error-on-discard-keeps-old-page` and
`pf7-endfile-on-discard-preserves-old-page` failed: 2 sends stated, 3 made. Their author's correction: the
scenarios meant a TRANSACT file with a record at the browse key, and `given.data` lacked it, so the STARTBR
answered NOTFND and the program sent once more. One record added to the `given.data` of each; no `then` changes.
