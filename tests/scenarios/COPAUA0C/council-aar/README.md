# Thirteen scenarios of COPAUA0C, COPAUS0C, COPAUS1C and CBPAUP0C restated (decisions AAR2, AAR3, AAR4)

The translation of COPAUA0C (#55) stopped on five runnable scenarios that contradict the source or the rules of the
data access; the review of the stop (`issues/reviews/prog-COPAUA0C.md`, rows AAR1-AAR4 of `decision-log.md`) found
the same defects in scenarios of three more programs and decided how to restate them. One council for the four
programs; the expected values are written by the model that wrote the scenarios (Codex), not by the session that
maintains the method.

- `apply.py aar2`: AAR2, by script and without Codex: in three scenarios of COPAUA0C
  (`approve-account-boundary-and-insert-new-summary`, `missing-customer-still-approves`,
  `negative-amount-is-approved`) the expected PAUTSUM0 INSERT loses `PA-AUTH-STATUS` and `PA-ACCOUNT-STATUS`, which
  the program never writes (`COPAUA0C.cbl:192-193, 802-803`); every other value is unchanged.
- `rewrite-prompt.md`, `rewrite-codex-answer.md`, `rewrite-codex-run.log`: AAR3 and AAR4, thirteen scenarios
  (Codex CLI 0.172.0, read-only sandbox, standard input closed; 641 s, 119,015 tokens). Applied with
  `apply.py answer rewrite-codex-answer.md`.
- `rewrite-2-prompt.md`, `rewrite-2-codex-answer.md`, `rewrite-2-codex-run.log`: the reviewer questioned one value
  (COPAUS1C `pf8-continues-after-selected-detail-not-found`: with FW kept on the unqualified GNP, the program displays
  a detail area it never wrote, whose packed amount is undefined); Codex accepted the objection and moved FW to the GU
  (118 s, 52,258 tokens). Applied with `apply.py answer rewrite-2-codex-answer.md`.
- `rewrite-3-prompt.md`, `rewrite-3-codex-answer.md`, `rewrite-3-codex-run.log`: run against the translation of
  COPAUA0C (branch `prog-COPAUA0C` merged on top, locally), `existing-summary-wins-and-tc-is-rescheduled` failed on
  the reply's correlation id: the `body: null` Codex added makes the harness check the identity of the reply, and the
  expected `MQMD-CORRELID` had 25 characters where the program keeps 24 (`WS-SAVE-CORRELID PIC X(24)`,
  `COPAUA0C.cbl:45, 411-412, 745`). Codex restated it to the 24 characters the program puts (69 s, 36,393 tokens).
- `check.py <base>`: the proof that only the named scenarios changed, and only in what the decisions name.

The answers were applied before pull request #163 renamed `when.parm` to `when.sysin` (PUR2), and the branch was
then rebased on it: `rewrite-codex-answer.md` still says `parm` for CBPAUP0C
`summary-delete-fails-after-count-becomes-negative`, so `apply.py answer` run again today would bring `parm` back
in that one scenario.

What changed:

- **AAR3, a forced FW** (the harness does not perform a forced status other than spaces, `Dbpautp0.java` "Forced
  answers" (1)): where the call must take effect the forced status is now spaces, and FW stays on one call the program
  accepts as OK. COPAUA0C `existing-summary-wins-and-tc-is-rescheduled`: FW on the ISRT of PAUTDTL1, summary updated,
  no detail insert, no error logged (`body: null` makes the harness check that only the reply is put, and its
  correlation id). COPAUS0C
  `caller-entry-with-five-rows-and-lookahead`: FW on the second GNP, so rows 1 and 2 show the first authorization and
  the page ends at key 4. COPAUS0C `pf8-incoming-no-flag-despite-reposition-success` and
  `schedule-tc-terminates-and-retries`: FW on the reposition GNP (`then` unchanged). COPAUS1C
  `pf8-continues-after-selected-detail-not-found`: FW on the GU, the next GNP performed with the stated detail.
- **AAR4, a status the EXEC DLI command interface does not return** (`CommandInterface.java`): CBPAUP0C
  `summary-delete-fails-after-count-becomes-negative` ends with abend U1041, the child delete backed out, no error
  lines; COPAUS1C (six scenarios, GP) and COPAUA0C `summary-replace-fails-after-reply` (DA) end with abend `DHGP` or
  `DHDA`: no map sent after the failing command (`"screen": null`, or the one map sent before it), no transfer or
  commarea, no error log, and the forced responses the program no longer reaches are removed from `given.responses`.
  The reply COPAUA0C put before the REPL stays (`MQPMO-NO-SYNCPOINT`, `COPAUA0C.cbl:753`).

Limits stated by Codex and kept: under the harness a forced FW changes nothing, where IMS completes the call (AAR3);
in the two COPAUS0C PF8 scenarios the bottom-of-page screen is the same whether FW is accepted or not (the harness
compares only the last map sent), so they do not judge the FW alternative; in COPAUA0C and COPAUS1C
`pf8-continues-...` the non-performance of the FW call is not itself asserted (`data_changes` cannot state that a
segment was not inserted; no summary is displayed). The rollback of an online abend is visible only in what
`data_changes` lists. Not verified by execution, on either side: no IMS is available.
