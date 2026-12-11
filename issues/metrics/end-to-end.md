# end-to-end (#64): stopped

- Wrote `destination/end-to-end/run.sh`, `e2e.py`, `clock.xml` (commit 83e82cd): build, up, upload of the
  samples, CA7 page 2, INTCALC on the samples, posting, online sign-on/menu/CORPT00C report run by the internal
  reader, interest; every recorded output compared; down -v.
- On a clean clone of the branch the images cannot be built: `destination/.dockerignore` drops `CONTEXT.md`, so
  `ArchitectureTest` fails inside `mvn package` of the image build (366 violations). Change asked of the
  orchestration (I15): `!**/CONTEXT.md` in `destination/.dockerignore`.
- With that line added locally: `end-to-end: OK`, 0 failures, 222 s. Mutation run (posting clock +1 day, report
  end date 2022-07-05): FAILED with 5 differences, as expected.
- Decisions E2E1-E2E8: in the comment on #64.
