package org.carddemo.sharedcore.testing;

import java.nio.file.Files;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * The one real PostgreSQL of the integration tests of every module, with the schema of the product. It is started
 * once per test JVM (one per module, as failsafe runs a module's integration tests in one JVM), on first use, and
 * stopped when the JVM exits; the schema is built by the migrations of the loader, read from {@code ../loader} at
 * test time (the loader depends on the contexts, so no context can depend on it, and the shared module depends on
 * no module of ours). The image comes from the test service of compose.yaml ({@code POSTGRES_IMAGE}, the
 * digest-pinned reference the product uses): there is no default image. The tables are shared by the test classes
 * of the module: a test empties the tables it uses before it runs.
 *
 * <p>How to use it from a module other than the shared core: see {@code package-info.java} of this package.
 */
public final class ProductDatabase {

    private static DataSource dataSource;

    private ProductDatabase() {
    }

    /** The database, started and migrated on the first call. */
    public static synchronized DataSource dataSource() {
        if (dataSource == null) {
            PostgreSQLContainer container = new PostgreSQLContainer(
                    DockerImageName.parse(digestOnly(required("POSTGRES_IMAGE"))).asCompatibleSubstituteFor("postgres"));
            container.start();
            Runtime.getRuntime().addShutdownHook(new Thread(container::stop));
            PGSimpleDataSource ds = new PGSimpleDataSource();
            ds.setUrl(container.getJdbcUrl());
            ds.setUser(container.getUsername());
            ds.setPassword(container.getPassword());
            Path migrations = Path.of("../loader/src/main/resources/db/migration").toAbsolutePath().normalize();
            if (!Files.isDirectory(migrations)) {
                throw new IllegalStateException("migrations of the loader not found at " + migrations);
            }
            Flyway.configure().dataSource(ds).locations("filesystem:" + migrations).load().migrate();
            dataSource = ds;
        }
        return dataSource;
    }

    public static JdbcTemplate jdbc() {
        return new JdbcTemplate(dataSource());
    }

    /** The legacy tree (its sample data), mounted read-only by the test service of compose.yaml. */
    public static Path legacy() {
        return Path.of(required("LEGACY_DIR"));
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " is not set: run the tests with 'docker compose --profile test run --rm test'");
        }
        return value;
    }

    /** {@code name:tag@sha256:d} becomes {@code name@sha256:d}: Testcontainers does not parse a tag and a digest together. */
    private static String digestOnly(String reference) {
        int at = reference.indexOf("@sha256:");
        if (at < 0) {
            throw new IllegalStateException("image reference without digest: " + reference);
        }
        String name = reference.substring(0, at);
        int colon = name.lastIndexOf(':');
        if (colon > name.lastIndexOf('/')) {
            name = name.substring(0, colon);
        }
        return name + reference.substring(at);
    }
}
