# prog-COACCT01 (issue #25): resumed, pull request opened

**Outcome: pull request** (skill `implement-issue-2-java`, resumed after the comment "May go on" on #25).

## What was done

- The earlier run stopped on a missing shared part (decision ACR1): `MqCalls.answer` could not read a reason code
  forced by its `MQRC-*` name. Pull request #145 (#141, `shared-functions-mq-reasons`) added it.
- Dependencies #21, #141, #108, #72, #120 closed; last CI run on `main` green (`98e5857`).
- `origin/main` merged into `prog-COACCT01` (`97fe35f`) without conflict. The translation was not changed.
- `tools/ci.sh --quick accounts COACCT01` after the merge: `gate: COACCT01: 20 tests, 20 passed, 0 cannot be set
  up, 0 failed`; the 7 scenarios that failed with `NumberFormatException` now pass. The one problem left was
  "translated but not listed in translated".
- Added the empty file `destination/translated/COACCT01`, committed, ran again from a clean state:
  `ci: QUICK OK`, and `python3 tools/protected_paths.py --base origin/main`: `5 files changed, 0 of them protected`.

## Decisions

The three translation decisions of the earlier run (`prog-COACCT01.md`) are carried to the pull request unchanged.
No new decision in this run.

## Written that is not specific to this unit

Nothing.
