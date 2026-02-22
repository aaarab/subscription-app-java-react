package com.carrefour.kata.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AuthorityTest {

    @Test
    void equalsVerifier() throws Exception {
        Authority authority1 = new Authority();
        authority1.setName("ROLE_USER");

        Authority authority2 = new Authority();
        authority2.setName(authority1.getName());

        assertThat(authority1).isEqualTo(authority2);

        authority2.setName("ROLE_ADMIN");
        assertThat(authority1).isNotEqualTo(authority2);

        authority1.setName(null);
        assertThat(authority1).isNotEqualTo(authority2);
    }
}
