/**
 * Test support shared by every module, published as the test-jar of the shared core (only this package is in it).
 *
 * <p><b>How the integration test of a context obtains its database.</b> Add to the module's {@code pom.xml}, in test
 * scope, {@code org.carddemo:shared-core:${project.version}} with {@code <type>test-jar</type>}, and the libraries
 * this package uses at run time, which a test-jar does not bring with it: {@code org.postgresql:postgresql},
 * {@code org.flywaydb:flyway-database-postgresql} and {@code org.testcontainers:testcontainers-postgresql} (versions
 * from the parent; then rewrite the lock with {@code ./conformance/check.sh --write-lock}). In an {@code *IT} class
 * call {@link org.carddemo.sharedcore.testing.ProductDatabase#dataSource()} (or {@code jdbc()}) and pass the
 * {@code DataSource} to the data access under test; empty the tables the test uses in a {@code @BeforeEach}
 * ({@code TRUNCATE <schema>.<table>}), because the database is shared by every test class of the module and is not
 * recreated. Do not start a database container of your own and do not apply migrations of your own: the
 * schema is the one of the product, from the loader's migrations, so that a test holds for the tables the
 * application uses. Sample records come from {@code ProductDatabase.legacy()}. The tests run only in the test
 * service of compose.yaml, which sets {@code POSTGRES_IMAGE} and {@code LEGACY_DIR} (decision M51, issue #74).
 */
package org.carddemo.sharedcore.testing;
