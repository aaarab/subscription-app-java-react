package com.carrefour.kata.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SubscriptionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        SubscriptionDTO subscriptionDTO1 = new SubscriptionDTO(1L, null, null, null, null, null, "PLAN", null);
        SubscriptionDTO subscriptionDTO2 = new SubscriptionDTO(2L, null, null, null, null, null, "PLAN", null);
        assertThat(subscriptionDTO1).isNotEqualTo(subscriptionDTO2);

        SubscriptionDTO subscriptionDTO3 = new SubscriptionDTO(1L, null, null, null, null, null, "PLAN", null);
        assertThat(subscriptionDTO1).isEqualTo(subscriptionDTO3);
    }
}
