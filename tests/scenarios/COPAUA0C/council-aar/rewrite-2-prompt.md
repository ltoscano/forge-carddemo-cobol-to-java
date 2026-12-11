# One restated scenario questioned: COPAUS1C `pf8-continues-after-selected-detail-not-found`

You are in a read-only copy of a repository that migrates AWS CardDemo (COBOL) to Java. Do not modify anything.
In your previous answer (`tests/scenarios/COPAUA0C/council-aar/rewrite-codex-answer.md`, read it; the task was
`tests/scenarios/COPAUA0C/council-aar/rewrite-prompt.md`) you restated thirteen scenarios. The reviewer checked every
value against the source and the harness and questions one of them. Answer the objection on the source: either
restate the scenario, or keep it and say why the objection does not hold.

## The objection

Your restatement keeps FW on GNP PAUTDTL1 occurrence 2 (READ-NEXT-AUTH-RECORD), which the harness does not perform,
and expects a normal end: an erased COPAU1A sent with a blank ERRMSG, RETURN with TRANSID CPVD, the selected key
unchanged. It omits the detail fields "that depend on uninitialized storage". The objection is that the **outcome**,
not only those fields, then depends on storage the program never wrote in this task:

- `legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:145-146`: `01 PENDING-AUTH-DETAILS. COPY CIPAUDTY.`, no
  VALUE. In this task the only write to it is `MOVE WS-AUTH-KEY TO PA-AUTHORIZATION-KEY` (`:437`): the qualified GNP
  of `:465` is forced GE and the unqualified GNP of `:495` forced FW, so neither fills it, and `given.data` holds no
  segment.
- After the FW, AUTHS-NOT-EOF holds, so PROCESS-PF8-KEY performs POPULATE-AUTH-DETAILS (`:281-288`), whose
  `MOVE PA-APPROVED-AMT TO WS-AUTH-AMT` (`:308`) reads `PA-APPROVED-AMT PIC S9(10)V99 COMP-3`
  (`legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:35`) from that unwritten area.
- On z/OS the contents of WORKING-STORAGE without VALUE are not defined by the program; if they are binary zeros the
  sign half-byte of the packed field is invalid, and a data exception (ASRA) is a likely outcome, not a sent map. The
  translations model such storage as LOW-VALUES (decision RA3), and the translation of COPAUA0C on the same layout
  treats a packed field of a segment area never written as a program check (its decision C3,
  `issues/reviews/prog-COPAUA0C.md` and the comments of the issue). Decision AAR2 dropped two expected fields for the
  same reason: what the legacy leaves undefined cannot be judged by a parity test.
- So, as restated, the scenario expects a normal end that the legacy does not guarantee and that a faithful
  translation is not expected to give.

## What is asked

The two rules of the previous prompt still hold and are not reopened (Rule A: keep FW on one call whose
non-performance is visible in what the scenario states and that the program accepts as OK; a forced spaces is
performed, and for a get call its `detail.fields` states the I/O area). Restate this one scenario so that its expected
outcome does not depend on storage the program never wrote, still judging the FW alternative of STATUS-OK (a
translation that dropped FW must fail it). Change only the forced statuses in `given.responses` (FW to spaces, or
spaces to FW), `purpose`, `then` and `evidence`; `given` and `when` otherwise stay byte for byte. If no call of this
scenario can keep FW under those constraints, say so and keep FW where the outcome is defined, explaining which part
of Rule A cannot be met.

If you hold your previous answer, explain on the source why the outcome is defined.

Answer with **one JSON object and nothing else**, in a fenced `json` block:
`{"scenarios": [ the one scenario object, complete, with "program": "COPAUS1C" as its first key ], "notes": ["what
changed and why, or why the previous answer holds"]}`.
