package com.carrefour.kata.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;

class ConstantsTest {

    @Test
    void testConstants() {
        assertThat(Constants.SYSTEM).isEqualTo("system");
    }

    @Test
    void testPrivateConstructor() {
        assertThatCode(() -> {
            Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            constructor.newInstance();
        }).doesNotThrowAnyException();
    }
}
