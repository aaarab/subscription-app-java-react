package com.carrefour.kata.web.rest.vm;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ManagedUserVMTest {

    @Test
    void testGettersAndSetters() {
        ManagedUserVM managedUserVM = new ManagedUserVM();
        managedUserVM.setLogin("user");
        managedUserVM.setEmail("user@example.com");
        managedUserVM.setFirstName("John");
        managedUserVM.setLastName("Doe");
        managedUserVM.setPlanCode("MONTHLY");

        assertThat(managedUserVM.getLogin()).isEqualTo("user");
        assertThat(managedUserVM.getEmail()).isEqualTo("user@example.com");
        assertThat(managedUserVM.getFirstName()).isEqualTo("John");
        assertThat(managedUserVM.getLastName()).isEqualTo("Doe");
        assertThat(managedUserVM.getPlanCode()).isEqualTo("MONTHLY");
        assertThat(managedUserVM.toString()).isNotNull();
    }
}
