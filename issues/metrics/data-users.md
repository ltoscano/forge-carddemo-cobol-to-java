# data-users (issue #15): work note

Unit `data-users`, context `users`, module `destination/users`. No program translated.

- Written: `org.carddemo.users.data.SecUserData` (record of `CSUSR01Y.cpy:17-23`, 49 lines) and
  `org.carddemo.users.data.UserSecurityFile` (`KeyedFile<String, SecUserData>` on `users.usrsec`, 295 lines);
  `UserSecurityFileIT`, 17 integration tests against PostgreSQL 18.7 in Testcontainers, schema from the loader's
  migrations (361 lines); `ServiceImages` copied from the loader's tests.
- Dependencies added to `users` (lock rewritten with `./conformance/check.sh --write-lock`): `spring-jdbc` (compile),
  and for tests `postgresql`, `flyway-database-postgresql`, `spring-boot-starter-test`, `testcontainers-junit-jupiter`,
  `testcontainers-postgresql`, all with versions managed by the parent.
- Proof that the tests can fail: one expected value changed in each of the 17 tests, all at once: 17 of 17 failed;
  file restored (byte compare against the saved copy).
- Commands run: `tools/ci.sh` on the untouched branch (ci: OK), `mvn -pl users -am verify` in the test container
  (17/17 green; then 17/17 red with the mutations), `tools/ci.sh` and `tools/protected_paths.py --base origin/main`
  on the committed branch.
- Decisions: in the pull request (U1-U7), to be copied into `decision-log.md` by whoever merges.
- Not done here: the diary entry (`diary-experiment-03.md` is outside the unit's perimeter).
