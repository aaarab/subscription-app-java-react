package com.carrefour.kata.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.carrefour.kata.domain.Plan;
import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import com.carrefour.kata.service.dto.SubscriptionDTO;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SubscriptionMapperTest {

    private SubscriptionMapper subscriptionMapper;

    @BeforeEach
    public void setUp() {
        subscriptionMapper = new SubscriptionMapper();
    }

    @Test
    void shouldMapEntityToDto() {
        User user = new User();
        user.setId("user1");
        user.setLogin("login1");

        Plan plan = new Plan();
        plan.setCode("PLAN1");
        plan.setName("Plan 1");

        Subscription subscription = new Subscription();
        subscription.setId(1L);
        subscription.setStartDate(Instant.now());
        subscription.setEndDate(Instant.now().plusSeconds(3600));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setUser(user);
        subscription.setPlan(plan);

        SubscriptionDTO dto = subscriptionMapper.toDto(subscription);

        assertThat(dto.getId()).isEqualTo(subscription.getId());
        assertThat(dto.getStartDate()).isEqualTo(subscription.getStartDate());
        assertThat(dto.getEndDate()).isEqualTo(subscription.getEndDate());
        assertThat(dto.getStatus()).isEqualTo(subscription.getStatus());
        assertThat(dto.getUserId()).isEqualTo(user.getId());
        assertThat(dto.getUserLogin()).isEqualTo(user.getLogin());
        assertThat(dto.getPlanCode()).isEqualTo(plan.getCode());
        assertThat(dto.getPlanName()).isEqualTo(plan.getName());
    }

    @Test
    void shouldMapDtoToEntity() {
        SubscriptionDTO dto = new SubscriptionDTO();
        dto.setId(1L);
        dto.setStartDate(Instant.now());
        dto.setEndDate(Instant.now().plusSeconds(3600));
        dto.setStatus(SubscriptionStatus.PENDING);
        dto.setUserId("user1");
        dto.setPlanCode("PLAN1");

        Subscription subscription = subscriptionMapper.toEntity(dto);

        assertThat(subscription.getId()).isEqualTo(dto.getId());
        assertThat(subscription.getStartDate()).isEqualTo(dto.getStartDate());
        assertThat(subscription.getEndDate()).isEqualTo(dto.getEndDate());
        assertThat(subscription.getStatus()).isEqualTo(dto.getStatus());
        assertThat(subscription.getUser().getId()).isEqualTo(dto.getUserId());
        assertThat(subscription.getPlan().getCode()).isEqualTo(dto.getPlanCode());
    }

    @Test
    void shouldMapEntityListToDtoList() {
        Subscription s1 = new Subscription();
        s1.setId(1L);
        Subscription s2 = new Subscription();
        s2.setId(2L);

        List<SubscriptionDTO> dtos = subscriptionMapper.toDto(List.of(s1, s2));

        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getId()).isEqualTo(1L);
        assertThat(dtos.get(1).getId()).isEqualTo(2L);
    }

    @Test
    void shouldReturnNullForNullInput() {
        assertThat(subscriptionMapper.toDto((Subscription) null)).isNull();
        assertThat(subscriptionMapper.toEntity((SubscriptionDTO) null)).isNull();
        assertThat(subscriptionMapper.toDto((List<Subscription>) null)).isNull();
    }
}
