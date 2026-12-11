# prog-CBTRN02C (#38), resumed: pull request opened

**Why resumed.** The first run stopped (`issues/metrics/prog-CBTRN02C.md`): OPEN OUTPUT of an indexed file did not
empty its table (BF12). The review (T2R1, T2R2) chose to empty it in the shared core; #166 (pull request #170) did so,
and the issue was relabelled `ready` with "May go on".

**What this run did.** Merged `origin/main` into the branch (`ffec942`), added the empty marker
`destination/translated/CBTRN02C`, ran the quick run on a clean working copy, ran the protected-paths check, opened the
pull request. The translation itself (`CBTRN02C.java`, 621 lines) is the one of the first run (`9e7b4dd`), unchanged.

**Quick run** (`tools/ci.sh --quick transactions CBTRN02C`): `gate: CBTRN02C: 7 tests, 7 passed, 0 cannot be set up,
0 failed`; `gate: 44 programs, 37 translated (707 tests passed), 7 not translated; 0 problems`; `ci: QUICK OK`.
The 6 failures of the first run, all on TRANFILE, are gone with the shared-core change.

**Protected paths** (`python3 tools/protected_paths.py --base origin/main`): `5 files changed, 0 of them protected`.

**Written that is not specific to this unit.** Nothing.
