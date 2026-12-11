# Review of #25 `prog-COACCT01`: stopped, a missing shared part

- **Checked**: `tools/queue.py review 25` (no pull request; branch `prog-COACCT01` at `97fe35f` with the translation, its registration and the agent's metrics); the agent's comment on #25 in full.
- **Verified**: `MqCalls.java:193` parses a forced reason code with `Integer.parseInt` only, `compCode` accepts `MQCC-*` names; the 7 failing scenarios force `"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"`, as `COACCT01.cbl:377` tests it; CODATE01 and COPAUA0C scenarios give 2033, so the gap was not seen before. The agent is right.
- **Run**: clone of the branch with a temporary one-line patch reading that name as 2033, `tools/ci.sh --quick accounts COACCT01`: COACCT01 20/20 passed, every other program green, only "translated but not listed in translated" left. Patch not kept, not pushed; clone removed.
- **Decided**: a missing shared part (ACR1), owed to `next-wave`: `MqCalls.answer` reads `MQRC-*` names of `MqConstants` as `compCode` reads `MQCC-*`, with a `MqCallsTest` case that fails without it. Scenarios not rewritten. Not a change of the method.
- **Done**: comment on #25; label `needs-attention` kept; ACR1 in `decision-log.md`. Nothing merged, no code changed.
- **Agent's run**: 419.4 s up to the stop; tokens and cost attached later from its transcript (`issues/metrics/prog-COACCT01.md.metrics.json` on its branch).
- **Owed**: the shared unit of ACR1 (next-wave); then #25 relabelled `ready`, resumed on its branch: add `destination/translated/COACCT01`, open the pull request, carry its three translation decisions.
