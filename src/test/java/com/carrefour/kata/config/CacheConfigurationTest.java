package com.carrefour.kata.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.cache.JCacheManagerCustomizer;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
class CacheConfigurationTest {

    @Autowired(required = false)
    private JCacheManagerCustomizer jCacheManagerCustomizer;

    @Autowired(required = false)
    private HibernatePropertiesCustomizer hibernatePropertiesCustomizer;

    @Test
    void testCacheBeansAreCreated() {
        assertThat(jCacheManagerCustomizer).isNotNull();
        assertThat(hibernatePropertiesCustomizer).isNotNull();
    }
}
