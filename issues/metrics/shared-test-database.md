# shared-test-database (issue #74): note of the work

Unit `shared-test-database`, context `shared-core`: one test database for the integration tests of every module
(decision M51). No program translated.

- Written: `ProductDatabase` moved from `shared-core/.../file/table` (package-private) to the public package
  `org.carddemo.sharedcore.testing`, published as the test-jar of the shared core (`maven-jar-plugin` goal
  `test-jar`, only that package in the jar: 2 classes). `package-info.java` of that package is the paragraph that
  tells a new context how its integration test obtains its database. `cards` and `users` declare the test-jar in test
  scope; `cards/TestDatabase` keeps its loaders of the context and delegates `dataSource()`, `jdbc()`, `legacy()`;
  `users/ServiceImages` deleted and `UserSecurityFileIT` takes the shared database (its per-class container and the
  `@AfterAll` that stopped it are gone). 9 files, +83 / -134 lines. No dependency added outside the reactor: the lock
  (`destination/lock/maven-dependencies.txt`) leaves out `org.carddemo:*` and is unchanged.
- Nothing asserted changed: the integration tests of the three modules run as before, 55 of 55 green (KeyedTableIT 15,
  CardDataFileIT 17, OfferedInterfacesIT 6, UserSecurityFileIT 17), and so do CBACT02C (2 of 2) and COSGN00C (14 of 14).
- Proof that the three modules use the shared database: with the migrations folder of `ProductDatabase` set to a
  folder that does not exist (not committed), every one of the four classes errors (15, 17, 6, and the `@BeforeAll` of
  UserSecurityFileIT); restored.
- Acceptance command: exit 0 on the committed branch; one file names `PostgreSQLContainer` under the three test
  trees (was three). `tools/protected_paths.py --base origin/main`: 9 files changed, 0 protected.
- Not done by this unit: `loader`, `batch`, `online` and `parity-tests` keep their own containers (out of scope by the
  issue). `users/pom.xml` still declares `testcontainers-junit-jupiter`, which no test of the module uses now; left
  as it was (the issue asks to change how tests obtain the database, not the dependencies; removing it would rewrite
  the lock).
- Decisions: in the pull request.
