package org.carddemo.online;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jms.core.JmsTemplate;
import org.testcontainers.activemq.ArtemisContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** The online application reaches the real database and the real broker, started by Testcontainers. */
@Disabled
@SpringBootTest
@Testcontainers
class ExternalServicesIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(ServiceImages.postgres());

    @Container
    @ServiceConnection
    static ArtemisContainer artemis = new ArtemisContainer(ServiceImages.artemis());

    @Autowired
    JdbcClient jdbc;

    @Autowired
    JmsTemplate jms;

    @Test
    void reaches_the_real_database_postgresql_18_7() {
        String version = jdbc.sql("SELECT version()").query(String.class).single();
        assertThat(version).startsWith("PostgreSQL 18.7");
    }

    @Test
    void sends_and_receives_one_message_on_the_real_broker() {
        jms.setReceiveTimeout(10_000);
        jms.convertAndSend("foundation.probe", "ping");
        assertThat(jms.receiveAndConvert("foundation.probe")).isEqualTo("ping");
    }
}
