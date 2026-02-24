package com.carrefour.kata.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;

class SchedulingConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner().withUserConfiguration(
        SchedulingConfiguration.class
    );

    @Test
    void shouldRegisterScheduledAnnotationBeanPostProcessor() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SchedulingConfiguration.class);
            assertThat(context).hasSingleBean(ScheduledAnnotationBeanPostProcessor.class);
        });
    }
}
