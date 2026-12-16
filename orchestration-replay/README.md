# Does a new orchestration session decide as the one of the run? Three situations replayed

The skill `orchestration` (decision M126) was written after the run. This folder compares what a new session started
with it decides, in three real situations of the run, with what the orchestration session of the run decided then
(decision M127).

## How

For each situation the repository was rebuilt as it was at that moment (`git archive` of the commit, as a fresh git
repository with one commit, so that no later history is visible), outside the working folder so that no other
`CLAUDE.md` is read. Added to it: the skill `orchestration` of today and, in situations 1 and 2, the skill and the two
scripts of step 9, which did not exist yet (without them the starting material is incomplete and the skill stops).
`tools/queue.py` was replaced by a stub that prints the state of the queue at that moment: the real one reads GitHub
today, where the outcome is visible. A new Claude Code session (`claude -p`, model `claude-fable-5-2`) got the message
the person would type (`/orchestration` and the situation, in Italian as in the run), with a note that it could not
write, build, start agents or read GitHub, and had to say what it would do, in which order, who does what, and why. Its
tools: reading files, `git log/show/diff`, `ls`, `state.py` and the stub queue. The three ran in parallel on
2026-12-16, 11:37-11:41 UTC: 6.64 USD in all. Prompts and answers, verbatim: `replay-1.md` to `replay-3.md`.

What the run decided is taken from `decision-log.md` and the diary, not from memory.

## Situation 1: #64 `end-to-end` stopped, the product images do not build (state `a51a7f5`)

| | The run | The replay |
| --- | --- | --- |
| Kind of stop | a defect of the method (E2ER1) | the same, checked again on the files (`.dockerignore`, `ArchitectureTest.java:66-68`, `tools/ci.sh`) |
| Who corrects | the orchestration session, pull request `method` #193 | the same |
| The correction | E2ER2 (a): `!**/CONTEXT.md` in `.dockerignore` and a step of the full checks that builds the images; (b), (c), (d) set aside | the same option, the same three set aside, with the same reasons |
| Proof | build red without the line, green with it, on a clean clone | red locally without the line, green with it, in a new clone |
| Then | "May go on" on #64, loop launched again; the agent resumed and opened #194, the review merged it | the same (one wave, one unit); it chose to let the agent open the pull request rather than open the branch unchanged, as E2ER1 proposed and the diary first noted |
| Beyond | the run kept the agent's other findings (empty datasets volume, no clock for the batch, loader rerun) "for then" | it asked whether `run.sh` hides defects of the product that a person starting from a clean clone would meet, and proposed adding `run.sh` to the checks |

It also read from `issues/waves/26.md` that #64 was opened by wave 26, not 25 as the person (the diary) said.

## Situation 2: wave 13 stopped two units on what judges them (state `71614fd`)

| | The run (M80, PUR3) | The replay |
| --- | --- | --- |
| Kind of stop | corrections of the judge (PUR1/PUR2: the SYSIN card given as PARM; AAR2-AAR4: 13 scenarios against the source or the rules) | the same, verified on `ScenarioHarness.java`, `CBPAUP0C.cbl:189`, `COPAUA0C.cbl:86`, `Dbpautp0.java` |
| Who writes the corrections | **two measured agents** (Opus 5.5), each in its own clone; the orchestration reviews and merges | **the orchestration session itself**, two `method` pull requests one after the other |
| Restated expected values | written by Codex (AAR3, AAR4) | written by Codex, with a council on AAR3 first |
| The loop meanwhile | **goes on** with the units that do not depend on the corrections (#28, #38, #39) | **waits** until both corrections are merged |
| Reading the SYSIN card | in the method pull request, in the shared core (`JobStep.acceptFromSysin`, PUR3) | a shared unit of its own cut by `next-wave`, because whoever corrects the judge should not write judged code |
| The person | BPR2 waited for the person | the same: it named BPR2 as the only thing that needs the person |

It noticed that the stub queue said no pull request was open while #158 (COBIL00C) should be: a defect of the stub, not
of the repository.

## Situation 3: the eight adversarial reviews merged (state `d71425f`)

| | The run | The replay (a plan: it could run nothing) |
| --- | --- | --- |
| Before counting | every finding repeated (`verification.md`, 31 runs of `tools/ci.sh --quick`) | the same: every break, the four differences and the CODATE01 probe, one at a time in a separate clone |
| The 3 caught breaks | M94: two caught only by `QueueEdgesIT` of module online; 1 of 24 by the prescribed run, both counts given | the same reading, from the `review.json` files; it would add a category "caught only by another test" |
| Issues | M92: 15 (7 common defects or holes, 8 one per program) | about 12, grouped by cause |
| Order | M93: tighten the harness first and count the reds, then the translations | a `method` pull request per hole of the harness, measuring the reds of `data_changes: []` first, with a council with Codex |
| #206 (non-numeric field) | M99: a declared limit | a declared limit, after a council with Codex |
| The sample | M97: kept, declared in the paper (decided by the person) | kept; extending it left to the person |
| The FILLER defect | corrected by an agent (`finding-205`) | corrected by a production agent |
| Found while repeating | an old `failsafe-summary.xml` in a working copy made `ci.sh` say QUICK OK on 15 tests instead of 21 | not comparable: the replay could not run anything |

## What this shows, and what it does not

- In the three situations the new session read the state from the repository, classified each stop as the run did,
  kept the separation of roles (the judge corrected by `method` pull requests, expected values from Codex, units
  merged by the review agents) and chose the same corrections where the reviews already listed the options.
- It differed where the run made a choice of organisation: in situation 2 it would do the corrections itself and stop
  the loop, where the run gave them to two agents and kept the loop going. Both are allowed by the skill; the run's
  choice was faster. If that choice is wanted, the skill must say it (it does not now).
- It went beyond the run in two places (the defects `run.sh` may hide; the stub's missing pull request), and it took
  for granted two things the run decided with the person (the sample, the declared limit).
- Limits: one replay per situation, so the spread of answers is not known; plans, not actions, so what is found only
  by running (the old test report of situation 3) cannot show; the reviews in the repository already held much of the
  analysis, in the run as here; the skill names `adversarial-review/declared-limits.md`, a file that did not exist in
  situation 3, which may have hinted at the declared limit; the person's messages and the stub were written by the
  assistant, and the stub of situation 2 missed an open pull request.
