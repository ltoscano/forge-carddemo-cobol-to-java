# Adversarial review: what the orchestration session repeated

Every break of every `review.json` and every invented case that differed was run again by the orchestration
session, in the clone of its review, with `tools/ci.sh --quick <module> <PROGRAM>` (2026-12-03). 31 runs.

| What | Recorded by the agent | Repeated |
| --- | --- | --- |
| 21 breaks recorded as survived | green with the break | green with the break, 21 of 21 |
| CBACT03C break 3 (alternate index order) | caught | red: `FAIL CBACT03C: readxref-step05 (recording)` |
| CODATE01 breaks 2 and 3 (date separator, reply identity) | caught, by `QueueEdgesIT` of module online only | green under `--quick no-shared-data CODATE01`; red under `--quick online CODATE01` (`QueueEdgesIT`: 5 tests, 3 failures) |
| CBACT03C case `filler-not-spaces` | different | red: differences from the recording |
| CBCUS01C case `filler-not-spaces` | different | red: differences from the recording |
| CBACT03C case `cust-id-not-numeric` | different | red: the loader refuses the record (`XREF-CUST-ID: not a number`) |
| CBCUS01C case `fico-not-numeric` | different | red: the loader refuses the record (`CUST-FICO-CREDIT-SCORE: not a number`) |

So, with the run the skill prescribes (the tests of the program's module and every parity test): **1 break of 24
is caught by a parity test, 23 survive**. Counting the full run, which also holds the tests of module online, 3 of
24 are caught; the two more are caught by a test written by the unit `online-queue-edges`, not by a test written
before the translation. `REPORT.md` counts as the agents recorded (3 caught).

Read on the code, not run: the three holes of the scenario harness
(`destination/parity-tests/src/test/java/org/carddemo/paritytests/ScenarioHarness.java`): `compareDataChanges`
loops over the listed changes only, so `"data_changes": []` asserts nothing; `output` returns `Reading.none` for a
string of an online program; `sqlEquals` compares text after `strip()`. And `cannotSetUp` rejects every scenario
that has `given.platform`.

## Defects of the review records themselves

- `CBACT03C/review.json`: the `diff` of breaks 1 and 2 is a diff of `CBTRN02C.java` (the breaks of another
  review), not of the change the entry describes. The two breaks were made again by hand from their description
  (`applResult = 16` in place of `12` after a READ status other than 00 and 10; `(long) (int) x.accountId()` in
  `cardXrefRecord`) and both survive. The file is left as the agent wrote it.
- CBCUS01C break 1: the first repetition was red on a case (`key-zero-and-leading-spaces`) that is not among the
  recorded cases and was not in the working copy afterwards; run again, it is green (survived). The cause of the
  first result was not found.

## What the sample does not show

8 programs of 44 (18%), three breaks each, chosen by an agent that looked for the thinnest place: the share of
survived breaks measures how easily a determined reader defeats the tests, not the share of the translation that
is wrong. No break was run against the full `tools/ci.sh`, except through module online for CODATE01. For the 35
programs judged by scenarios only, no new input can be judged at all: the legacy cannot be run.

## After the corrections: the same 24 breaks, run again (2026-12-03, afternoon)

Not a new sample: the same breaks, on the same programs, after what they showed was corrected. It says that
the holes found were closed, not how the tests of the other 36 programs would fare.

| Program | Judged by | Caught before | Caught after | By what |
| --- | --- | --- | --- | --- |
| COBSWAIT | recordings | 0 of 3 | 3 of 3 | cases of the review promoted to `references/cases/` (#221) |
| CBCUS01C | recordings | 0 of 3 | 3 of 3 | promoted cases; FILLER corrected (#223) |
| CBTRN02C | recordings | 0 of 3 | 3 of 3 | promoted cases; `xref-customer-differs` built for break 3 (#226) |
| CBACT03C | recordings | 1 of 3 | 2 of 3 | promoted cases; break 3 was caught already and was not run again |
| COACTUPC | scenarios | 0 of 3 | 3 of 3 | scenarios of the review round (#228), after the correction of the harness (M101) |
| COTRTLIC | scenarios | 0 of 3 | 3 of 3 | scenarios of the review round |
| CODATE01 | scenarios | 0 of 3 | 3 of 3 | scenarios of the review round (before: 2 by a test of module online only) |
| COUSR02C | scenarios | 0 of 3 | 3 of 3 | scenarios of the review round |
| **Total** | | **1 of 24** | **23 of 24** | |

- The one left: break 1 of CBACT03C, the branch taken after a READ status other than 00 and 10. No input
  makes the reference runtime return such a status: declared in `adversarial-review/declared-limits.md`.
- How: each recorded diff applied in the clone of its review brought to `main`, `tools/ci.sh --quick <module>
  <PROGRAM>`, then undone. Three recorded diffs no longer applied after #223: the two of CBCUS01C were made
  again by hand from their description on the new code.
- Runs not valid and run again: two that failed outside the tests of the program (`Failed to obtain JDBC
  Connection` in the `load` of a data-access test; seen four times in the day, once with one run alone on the
  host; cause not looked for), and the three of CODATE01 that said `QUICK OK` on the reports of an earlier
  run. That was a defect of `tools/ci.sh`, corrected in #228; every other run of the repetition was then
  checked for the line of its parity run.
- A second defect found by the repetition: the scenario harness built a row given after another scenario from
  the sample record, so "a field changed by another user" changed more than the scenario said (M101,
  corrected in #228 with its proof; no scenario of the 1216 changes outcome).
- The scenarios of the review round were written by the other model (Codex, read-only), from prompts that say
  where the review found nothing judged, not what the answer is: 73 written, 72 pass on the translations, one
  left out (M100, issue #227). Prompts, answers and logs: `tests/review-round/scenarios/`.
- Found while correcting, outside the sample: the same FILLER defect in CBACT01C and CBACT02C (#224, #225).
  CBSTM03B was read, not run: no FILLER byte reaches an output.
- Cost of the afternoon: two agents (3.32 and 3.62 USD, `adversarial-review/fixes/*.metrics.json`); the other
  model 483448 tokens in 1913 s (`tests/ask-review-round.log.metrics.json`, written afterwards: its own
  duration is of the recording, not of the round); the work of the orchestration session is in the line of
  its conversation in `totals.md`.
- Findings: 17 issues; 12 corrected, 2 declared, 3 open (#208 and #210 for the programs outside the sample,
  #227).
