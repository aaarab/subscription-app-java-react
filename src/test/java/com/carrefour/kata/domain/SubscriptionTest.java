package com.carrefour.kata.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SubscriptionTest {

    @Test
    void equalsVerifier() throws Exception {
        Subscription subscription1 = new Subscription();
        subscription1.setId(1L);
        Subscription subscription2 = new Subscription();
        subscription2.setId(subscription1.getId());
        assertThat(subscription1).isNotEqualTo(subscription2);
        subscription2.setId(2L);
        assertThat(subscription1).isNotEqualTo(subscription2);
        subscription1.setId(null);
        assertThat(subscription1).isNotEqualTo(subscription2);
    }
}
