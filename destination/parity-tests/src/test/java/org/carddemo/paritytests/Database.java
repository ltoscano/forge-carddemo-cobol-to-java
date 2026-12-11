package org.carddemo.paritytests;

import javax.sql.DataSource;
import org.carddemo.loader.KeyedFileLoader;
import org.carddemo.loader.TableMap;
import org.flywaydb.core.Flyway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * One real PostgreSQL for all the tests of this module, migrated with the migrations of the loader (the schema of
 * the product). Started on first use, stopped by the JVM (Ryuk is disabled, decision F5).
 */
final class Database {

    static final TableMap TABLES = TableMap.fromResource();

    private static PostgreSQLContainer container;
    private static DataSource dataSource;

    private Database() {
    }

    static synchronized DataSource dataSource() {
        if (dataSource == null) {
            container = new PostgreSQLContainer(ServiceImages.postgres());
            container.start();
            Runtime.getRuntime().addShutdownHook(new Thread(container::stop));
            // a pool: thousands of short operations each opening a connection through the Docker host's port mapping
            // failed now and then to get one (clean-state run of step 8, two proofs with "Failed to obtain JDBC Connection")
            com.zaxxer.hikari.HikariDataSource ds = new com.zaxxer.hikari.HikariDataSource();
            ds.setJdbcUrl(container.getJdbcUrl());
            ds.setUsername(container.getUsername());
            ds.setPassword(container.getPassword());
            ds.setMaximumPoolSize(4);
            Flyway.configure().dataSource(ds).locations("classpath:db/migration").load().migrate();
            dataSource = ds;
        }
        return dataSource;
    }

    static JdbcTemplate jdbc() {
        return new JdbcTemplate(dataSource());
    }

    static KeyedFileLoader loader() {
        return new KeyedFileLoader(jdbc());
    }

    /** The segment tables of the hierarchical database DBPAUTP0 (migration V6). */
    static final java.util.List<String> SEGMENT_TABLES = java.util.List.of("authorizations.pautdtl1", "authorizations.pautsum0");

    private static String digestQuery;

    /**
     * A digest of the rows of every table of the product (all schemas, the history of the migrations left out), by
     * qualified name: two calls give the same digest for a table whose rows are the same, whatever their order.
     */
    static java.util.Map<String, String> digests() {
        JdbcTemplate jdbc = jdbc();
        if (digestQuery == null) {
            digestQuery = String.join(" UNION ALL ", jdbc.queryForList("SELECT table_schema || '.' || table_name FROM information_schema.tables "
                    + "WHERE table_type = 'BASE TABLE' AND table_schema NOT IN ('pg_catalog', 'information_schema') "
                    + "AND table_name <> 'flyway_schema_history' ORDER BY 1", String.class).stream()
                    .map(t -> "SELECT '" + t + "' AS name, md5(coalesce(string_agg(md5(x::text), '' ORDER BY md5(x::text)), '')) AS digest FROM " + t + " x")
                    .toList());
        }
        java.util.Map<String, String> out = new java.util.TreeMap<>();
        jdbc.query(digestQuery, rs -> {
            out.put(rs.getString("name"), rs.getString("digest"));
        });
        return out;
    }

    /** The tables the legacy defined in SQL (migration V3), emptied. */
    static void emptySqlTables() {
        JdbcTemplate jdbc = jdbc();
        jdbc.queryForList("SELECT table_schema || '.' || table_name FROM information_schema.tables WHERE table_name IN "
                + "('authfrds', 'transaction_type', 'transaction_type_category')", String.class)
                .forEach(t -> jdbc.execute("TRUNCATE " + t + " CASCADE"));
    }

    /**
     * Every table of the keyed files, and the segment tables of the hierarchical database DBPAUTP0 (migration V6),
     * emptied: each test starts from nothing but what it loads.
     */
    static void emptyAllTables() {
        JdbcTemplate jdbc = jdbc();
        TABLES.tables().forEach(t -> jdbc.execute("TRUNCATE " + t.qualifiedName()));
        jdbc.execute("TRUNCATE authorizations.pautdtl1, authorizations.pautsum0");
    }
}
