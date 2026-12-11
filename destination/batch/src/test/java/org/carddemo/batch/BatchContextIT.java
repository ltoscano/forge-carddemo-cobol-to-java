package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The batch application starts Spring Batch against the real database. No job exists yet. */
@SpringBootTest
@Testcontainers
class BatchContextIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(ServiceImages.postgres());

    @Autowired
    JobRepository jobRepository;

    @Autowired
    JdbcClient jdbc;

    @Test
    void starts_spring_batch_on_the_real_database() {
        assertThat(jobRepository).isNotNull();
        assertThat(jdbc.sql("SELECT version()").query(String.class).single()).startsWith("PostgreSQL 18.7");
    }
}
