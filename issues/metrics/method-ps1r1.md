# method-ps1r1: note of the work

Method change owed by PS1R1 (review of the stop of #54, prog-COPAUS1C), in three parts; what was made and why is row
PS1R2 of `decision-log.md`. No program translated.

- Written:
  - harness: a commarea field `{"hex": ...}` in `given.commarea`, `when.link.commarea` and `then.commarea` is the bytes
    of the field, one cp037 character per byte (`ScenarioHarness.commareaFields`); any other object in a commarea given
    cannot be set up; the stand-in `StatedAnswer` replies the same form and checks that the commarea given arrives;
  - COPAUS1C: the five PF5 scenarios restated by their author (council in `tests/scenarios/COPAUS1C/council-ps1r1/`:
    prompt, answer, run log, `apply.py`): `then.transfer` RETURN TRANSID CPVD, the LINK counted in `output_contains`,
    the description of the area passed dropped;
  - LINK: `Cics.link` in the shared core, the rule in `Responses` and `Task.Called`; `ForcedIoArea` public with
    `linkArea` and `overSegment`, FILLER accepted when the copybook has one;
  - the form of a binary field in a commarea map, in `Commarea`, `Task` and step 7 of `parity-tests-2-java/SKILL.md`.
- Shared, not specific to a unit: `Cics.link` (shared core; one caller today, COPAUS1C); `ForcedIoArea.linkArea` and
  `overSegment` (authorizations, for the programs of the context).
- Proofs, each shown failing once:
  - `ScenarioHarnessProofIT`: `a_commarea_field_given_in_hex_reaches_the_program_as_its_bytes`,
    `a_commarea_field_expected_in_hex_is_compared_as_its_bytes`,
    `a_task_that_links_is_judged_on_the_link_it_asks_for_and_on_how_it_ends`: red 3/3 on the harness and scenarios as
    they were, green after (the whole class: 1,058 tests, 0 failed);
  - `CicsLinkTest` (5): red 2/5 with the forced LINK performed; `ForcedIoAreaTest` (2): red with FILLER refused; green;
  - `council-ps1r1/apply.py --check origin/main`: OK; FAILED before applying and with one expected value altered.
- `scenarios.py check`: 20 problems before and after; undefined-shape count 109 to 114 (the five LINK items).
- `tools/ci.sh` (full, on `58f095a`): `ci: OK`, 42 of 44 programs translated, 994 tests passed, 0 problems.
  `tests/cannot-set-up.json` regenerated and committed: no reason changed, 103 `not_compared` entries gone.
- `origin/prog-COPAUS0C` merged on top (throw-away branch `probe`, deleted): `tools/ci.sh --quick authorizations
  COPAUS0C`: 41 tests, 29 passed, 7 cannot be set up, 5 failed (the five of PS0R1, screen fields from the sample).
- Not verified: COPAUS1C with a translation (none exists; its scenarios stay red with `not translated yet`); the
  unforced LINK path against COPAUS2C itself (no scenario reaches it; covered by `CicsLinkTest` with a stand-in).
