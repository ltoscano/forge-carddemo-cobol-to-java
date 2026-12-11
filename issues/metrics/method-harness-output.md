# method-harness-output: note of the work

- **What**: the scenario harness (`destination/parity-tests/`) no longer skips in silence what `then` states. Counted
  first, with a script, over the 44 `tests/scenarios/*/scenarios.json`: every form of item of `then.messages` and
  `then.output_contains`, and every key of `then.screen`, `transfer`, `exit`, `commarea` and `data_changes`.
- **Compared now** (decisions HO1 to HO4 of the pull request): `{text, length}` lines of the job log; the SENDs an
  online scenario counts or lists (`{"command": "SEND", "count"}`, `{"command": "SEND", "ordinal", "fields"}`,
  `screen.send_count`, `screen.sends`, `screen.earlier_sends`); the commands it counts through the hook of the contract
  (`{"command", "store", "count"}`); `screen.free_keyboard`; message bodies described as one text padded to a length;
  messages put stated by prefix, length or records; the text of an area sent with SEND FROM, from its fields. One
  proof that can fail per form in `ScenarioHarnessProofIT` (9 new tests).
- **Not compared, and said** (HO5): every other part, with its reason, per scenario, in the new `not_compared` field of
  `tests/cannot-set-up.json` (758 runnable scenarios have at least one such part). DL/I call records wait for issue #128.
- **Refused** (HO6): a scenario that states nothing the harness compares cannot be set up (1: COMEN01C).
- **Uncovered**: 2 scenarios of COTRN00C go red (`screen send_count: 2 sends expected, 3 made`). Reading of the source:
  the scenarios are wrong (their `given` has no TRANSACT record, so STARTBR answers NOTFND and sends a third time,
  `legacy/app/cbl/COTRN00C.cbl:591-611`); the translation does what the source does. Neither was touched.
- **Full `tools/ci.sh`**: step 1 (tests and proofs) and step 2 (conformance) green; step 3, the gate, fails on the two
  COTRN00C scenarios only (after the regenerated list is in place).
- **Not done**: the gate (`tools/parity_gate.py`) does not print the parts not compared: it is outside the perimeter of
  this work; the change is proposed in the pull request. Not measured: the time of each proof on its own.
