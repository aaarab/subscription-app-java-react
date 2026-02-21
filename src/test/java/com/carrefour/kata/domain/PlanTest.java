package com.carrefour.kata.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PlanTest {

    @Test
    void equalsVerifier() throws Exception {
        String id1 = "123e4567-e89b-12d3-a456-426614174000";
        String id2 = "123e4567-e89b-12d3-a456-426614174001";

        Plan plan1 = new Plan();
        plan1.setCode(id1);

        Plan plan2 = new Plan();
        plan2.setCode(plan1.getCode());

        assertThat(plan1).isEqualTo(plan2);

        plan2.setCode(id2);
        assertThat(plan1).isNotEqualTo(plan2);

        plan1.setCode(null);
        assertThat(plan1).isNotEqualTo(plan2);
    }
}
