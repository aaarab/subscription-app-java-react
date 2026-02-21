package com.carrefour.kata.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootTest
class DatabaseConfigurationTest {

    @Autowired
    private DatabaseConfiguration databaseConfiguration;

    @Test
    void shouldLoadDatabaseConfiguration() {
        assertThat(databaseConfiguration).isNotNull();

        EnableJpaAuditing annotation = DatabaseConfiguration.class.getAnnotation(EnableJpaAuditing.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.auditorAwareRef()).isEqualTo("springSecurityAuditorAware");
    }
}
