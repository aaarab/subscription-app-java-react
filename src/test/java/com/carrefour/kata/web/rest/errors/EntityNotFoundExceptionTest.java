package com.carrefour.kata.web.rest.errors;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EntityNotFoundExceptionTest {

    @Test
    void testException() {
        EntityNotFoundException exception = new EntityNotFoundException("Entity", "1");
        assertThat(exception.getMessage()).isEqualTo("Entity not found with identifier: 1");
    }
}
