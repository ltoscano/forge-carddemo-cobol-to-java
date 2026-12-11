# prog-COACTUPC (#28): fourth run, resumed after AUPR5, pull request #167 corrected

Pull request #167 was sent back (AUPR5): `CsLkpCdyTest` read `legacy/app/cpy/CSLKPCDY.cpy` under `$LEGACY_DIR` from a
unit test; the conformance build (`build-tools`, no legacy mounted) failed at `accounts` and the rules after it with it.
The agent resumed on branch `prog-COACTUPC` after "Sent back, may go on". It wrote no translation code.

**What it did.**

- Merged `origin/main` (`d354550`; CI green on `f804c52`, the commits after it touch only records). No conflict.
- Moved the comparison with the copybook to `CsLkpCdyIT` (failsafe, run by the test service, which sets
  `LEGACY_DIR`); a blank `LEGACY_DIR` throws, a missing copybook throws `NoSuchFileException`: a failure, not a skip.
  `CsLkpCdyTest` keeps only the values read by hand, and needs no legacy.
- Proofs, each under the test service, `mvn verify -pl accounts -am -Dit.test=CsLkpCdyIT`:
  `VT58` removed from `CsLkpCdy`: 1 failure (`expected: "VT58"`); put back: 1 test, 0 failures;
  `-e LEGACY_DIR=/nonexistent`: 1 error, `NoSuchFileException: /nonexistent/app/cpy/CSLKPCDY.cpy`.
- Ran the full `tools/ci.sh COACTUPC` (with the conformance checks) before pushing, as AUPR5 asked.

Earlier notes: `prog-COACTUPC.md` (AUPR1), `prog-COACTUPC-resumed.md` (AUPR3), `prog-COACTUPC-resumed-2.md` (pull
request opened).
