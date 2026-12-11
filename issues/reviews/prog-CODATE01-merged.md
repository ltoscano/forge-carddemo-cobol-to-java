# Review of #10 prog-CODATE01: merged (pull request #107)

- Run by `next-wave` 5 before opening the wave (loop step): #107 was opened by the orchestration session after the
  method correction M71 (CD1, CD2), not by an agent of this run.
- Mechanical (`tools/queue.py review 10`): 0 missing; 12 files, 0 outside the unit; checks green on head `d4c8a49`
  (protected-paths, tests-conformance-parity 11m59s); mergeable, CLEAN.
- Full run: gate `CODATE01: 15 tests, 10 passed, 5 cannot be set up, 0 failed`; 12 programs, 205 parity tests, 0 problems.
- Read: `Codate01.java` against `CODATE01.cbl` (paragraphs 1000 to 9000); oddities of the source kept and stated
  (`:151` RESP2 moved to itself, `:194`/`:228` swapped flags, `:496` input queue name, close failure re-terminating);
  no scenario value or test input in the code; no test or scenario changed.
- Not specific (pathfinder product, NW4-2): the MQ classes in `org.carddemo.noshareddata.mq`; owed to next-wave as a
  shared unit before COACCT01 or COPAUA0C opens. DISPLAY to standard output and ASKTIME/FORMATTIME owed to the next
  online shared unit (CDR1).
- Merged with `gh pr merge 107 --merge --delete-branch`: merge commit `7a27844`; issue #10 closed.
- Decisions copied: CD3, CD4, CD5, CD6, CD7 (agent's translation choices); review row CDR1.
- Cost of the agent's run: 3.78 USD (attached from its transcript, M68; `issues/metrics/prog-CODATE01.md.metrics.json`).
