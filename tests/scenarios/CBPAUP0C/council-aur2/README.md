# Council on two behaviours of IMS in CBPAUP0C (decision AUR2, closed by AUR3)

- `prompt.md`: the questions and the proposed decision, as given to Codex.
- `codex-answer.md`: its full answer. `codex-run.log`: the run (Codex CLI 0.172.0, read-only sandbox, standard input
  closed, web search allowed; 333 s, 205,961 tokens).

What the council changed (row AUR3 of `decision-log.md`): AU3 stands (the position is lost after CHKP); AU2 is
amended (the delete of the root is refused, but a program that uses EXEC DLI commands does not receive DJ: it is
abended with U1041 and its changes since the last commit point are backed out); eight scenarios are concerned, not
six; none of the eight can be set up by the harness today, so no expected value is rewritten here.
