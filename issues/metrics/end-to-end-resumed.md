# end-to-end (#64): resumed after E2ER2

- The earlier run stopped (see `end-to-end.md`): the product images could not be built from a clean checkout.
  The method change owed by the review E2ER1 is on `main` (PR #193, row E2ER2): `destination/.dockerignore`
  keeps `CONTEXT.md`, and the full `tools/ci.sh` builds the product images.
- This run: branch `end-to-end` brought up to date with `main` (`aef2aac`) by a merge; no file of the unit
  changed. `destination/end-to-end/run.sh` on the clean working copy: `end-to-end: OK`, 223 s of cycle, exit 0.
  Full `tools/ci.sh`: `ci: OK` (44 programs translated, 1061 parity tests passed, gate 0 problems; product images build).
- Nothing else written.
