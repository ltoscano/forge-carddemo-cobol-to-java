package org.carddemo.loader;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.SpringBatchVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * The metadata tables of Spring Batch are created by the migrations of the loader, in schema {@value #SCHEMA}
 * (decisions F17 and I4).
 *
 * <p>Oracle: {@value #ORACLE}, the PostgreSQL schema script inside the locked spring-batch-core jar. Before each test
 * that script is run, unchanged, in a scratch schema ({@value #ORACLE_SCHEMA}) of the same database; the catalogue
 * of the migrated schema must then equal the catalogue the script produced: tables, columns with their types,
 * sequences, constraints and indexes. Line numbers in the comments are lines of that script.
 */
@SpringBootTest
@Testcontainers
class BatchMetadataIT {

    static final String SCHEMA = "batch_metadata";
    static final String ORACLE_SCHEMA = "oracle_batch_metadata";
    static final String ORACLE = "org/springframework/batch/core/schema-postgresql.sql";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(ServiceImages.postgres());

    @Autowired
    JdbcClient jdbc;

    @Autowired
    DataSource dataSource;

    /** The oracle script, unchanged, run with the scratch schema as the only schema of the search path. */
    @BeforeEach
    void runTheOracleInAScratchSchema() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("DROP SCHEMA IF EXISTS " + ORACLE_SCHEMA + " CASCADE");
            s.execute("CREATE SCHEMA " + ORACLE_SCHEMA);
            s.execute("SET search_path TO " + ORACLE_SCHEMA);
            try {
                ScriptUtils.executeSqlScript(c, new ClassPathResource(ORACLE));
            } finally {
                s.execute("RESET search_path");
            }
        }
    }

    @Test
    void the_oracle_is_the_script_of_the_locked_spring_batch_version() {
        // destination/conformance/rules.yaml, rule spring-batch: version "6.1.0"; lock/maven-dependencies.txt
        assertThat(SpringBatchVersion.getVersion()).isEqualTo("6.1.0");
    }

    @Test
    void the_schema_has_the_tables_and_sequences_of_the_script() {
        // CREATE TABLE at lines 3, 11, 26, 36, 60, 68; CREATE SEQUENCE at lines 76, 77, 78
        List<String> tables = List.of("batch_job_execution", "batch_job_execution_context", "batch_job_execution_params",
                "batch_job_instance", "batch_step_execution", "batch_step_execution_context");
        List<String> sequences = List.of("batch_job_execution_seq", "batch_job_instance_seq", "batch_step_execution_seq");
        assertThat(tables(ORACLE_SCHEMA)).isEqualTo(tables);
        assertThat(tables(SCHEMA)).isEqualTo(tables);
        assertThat(sequenceNames(ORACLE_SCHEMA)).isEqualTo(sequences);
        assertThat(sequenceNames(SCHEMA)).isEqualTo(sequences);
    }

    @Test
    void every_column_has_the_type_nullability_and_default_of_the_script() {
        List<String> expected = columns(ORACLE_SCHEMA);
        // 4 + 10 + 5 + 19 + 3 + 3 columns (lines 4-7, 12-21, 27-31, 37-55, 61-63, 69-71)
        assertThat(expected).hasSize(44);
        assertThat(columns(SCHEMA)).containsExactlyElementsOf(expected);
        // three columns of the script read by hand, so that a wrong oracle run would also be seen
        assertThat(expected).contains(
                "batch_job_instance.job_key #4 character varying(32) null=NO default=null",   // line 7
                "batch_job_execution_params.identifying #5 character(1) null=NO default=null", // line 31
                "batch_step_execution_context.serialized_context #3 text null=YES default=null"); // line 63
    }

    @Test
    void every_sequence_has_the_bounds_of_the_script() {
        List<String> expected = sequences(ORACLE_SCHEMA);
        assertThat(expected).hasSize(3);
        assertThat(sequences(SCHEMA)).containsExactlyElementsOf(expected);
        // lines 76-78: MAXVALUE 9223372036854775807 NO CYCLE
        assertThat(expected).allMatch(s -> s.contains(" max=9223372036854775807 ") && s.endsWith(" cycle=false"));
    }

    @Test
    void every_constraint_and_index_is_the_one_of_the_script() {
        List<String> expected = constraints(ORACLE_SCHEMA);
        // 5 primary keys (lines 4, 12, 37, 61, 69), 1 unique (line 8), 5 foreign keys (lines 22, 32, 56, 64, 72)
        assertThat(expected).filteredOn(c -> c.contains(" p ")).hasSize(5);
        assertThat(expected).filteredOn(c -> c.contains(" u ")).hasSize(1);
        assertThat(expected).filteredOn(c -> c.contains(" f ")).hasSize(5);
        assertThat(constraints(SCHEMA)).containsExactlyElementsOf(expected);
        List<String> indexes = indexes(ORACLE_SCHEMA);
        assertThat(indexes).hasSize(6);
        assertThat(indexes(SCHEMA)).containsExactlyElementsOf(indexes);
    }

    @Test
    void no_batch_table_exists_outside_its_schema() {
        // F17: the schema has one source; nothing creates these tables elsewhere (in public, for instance)
        assertThat(jdbc.sql("""
                SELECT table_schema || '.' || table_name FROM information_schema.tables
                WHERE table_name LIKE 'batch\\_%' AND table_schema NOT IN (:schema, :oracle)""")
                .param("schema", SCHEMA).param("oracle", ORACLE_SCHEMA).query(String.class).list()).isEmpty();
    }

    private List<String> tables(String schema) {
        return jdbc.sql("""
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = :s AND table_type = 'BASE TABLE' ORDER BY table_name COLLATE \"C\"""")
                .param("s", schema).query(String.class).list();
    }

    private List<String> sequenceNames(String schema) {
        return jdbc.sql("SELECT sequencename FROM pg_sequences WHERE schemaname = :s ORDER BY sequencename COLLATE \"C\"")
                .param("s", schema).query(String.class).list();
    }

    /** table.column #position type(length|precision,scale) null=... default=..., in table and column order. */
    private List<String> columns(String schema) {
        return jdbc.sql("""
                SELECT table_name || '.' || column_name || ' #' || ordinal_position || ' ' || data_type
                       || COALESCE('(' || character_maximum_length || ')', '')
                       || CASE WHEN data_type = 'numeric' THEN '(' || numeric_precision || ',' || numeric_scale || ')' ELSE '' END
                       || CASE WHEN datetime_precision IS NOT NULL THEN ' p' || datetime_precision ELSE '' END
                       || ' null=' || is_nullable || ' default=' || COALESCE(column_default, 'null')
                FROM information_schema.columns WHERE table_schema = :s ORDER BY table_name COLLATE \"C\", ordinal_position""")
                .param("s", schema).query(String.class).list();
    }

    private List<String> sequences(String schema) {
        return jdbc.sql("""
                SELECT sequencename || ' ' || data_type || ' start=' || start_value || ' min=' || min_value
                       || ' max=' || max_value || ' increment=' || increment_by || ' cache=' || cache_size
                       || ' cycle=' || cycle
                FROM pg_sequences WHERE schemaname = :s ORDER BY sequencename COLLATE \"C\"""")
                .param("s", schema).query(String.class).list();
    }

    /** table name, constraint name, kind and definition, with the schema name taken out of the definition. */
    private List<String> constraints(String schema) {
        return jdbc.sql("""
                SELECT cl.relname || ' ' || con.conname || ' ' || con.contype::text || ' '
                       || replace(pg_get_constraintdef(con.oid), :prefix, '')
                FROM pg_constraint con JOIN pg_class cl ON cl.oid = con.conrelid
                JOIN pg_namespace n ON n.oid = cl.relnamespace
                WHERE n.nspname = :s ORDER BY cl.relname COLLATE \"C\", con.conname COLLATE \"C\"""")
                .param("s", schema).param("prefix", schema + ".").query(String.class).list();
    }

    private List<String> indexes(String schema) {
        return jdbc.sql("""
                SELECT indexname || ' ' || replace(indexdef, :prefix, '')
                FROM pg_indexes WHERE schemaname = :s ORDER BY indexname COLLATE \"C\"""")
                .param("s", schema).param("prefix", schema + ".").query(String.class).list();
    }
}
