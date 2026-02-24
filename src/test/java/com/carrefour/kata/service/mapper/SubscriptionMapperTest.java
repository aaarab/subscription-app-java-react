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
import org.mapstruct.factory.Mappers;

class SubscriptionMapperTest {

    private SubscriptionMapper subscriptionMapper;

    @BeforeEach
    public void setUp() {
        subscriptionMapper = Mappers.getMapper(SubscriptionMapper.class);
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

        assertThat(dto.id()).isEqualTo(subscription.getId());
        assertThat(dto.startDate()).isEqualTo(subscription.getStartDate());
        assertThat(dto.endDate()).isEqualTo(subscription.getEndDate());
        assertThat(dto.status()).isEqualTo(subscription.getStatus());
        assertThat(dto.userId()).isEqualTo(user.getId());
        assertThat(dto.userLogin()).isEqualTo(user.getLogin());
        assertThat(dto.planCode()).isEqualTo(plan.getCode());
        assertThat(dto.planName()).isEqualTo(plan.getName());
    }

    @Test
    void shouldMapDtoToEntity() {
        Instant now = Instant.now();
        Instant later = now.plusSeconds(3600);
        SubscriptionDTO dto = new SubscriptionDTO(
            1L,
            now,
            later,
            SubscriptionStatus.PENDING,
            "user1",
            null,
            "PLAN1",
            null
        );

        Subscription subscription = subscriptionMapper.toEntity(dto);

        assertThat(subscription.getId()).isEqualTo(dto.id());
        assertThat(subscription.getStartDate()).isEqualTo(dto.startDate());
        assertThat(subscription.getEndDate()).isEqualTo(dto.endDate());
        assertThat(subscription.getStatus()).isEqualTo(dto.status());
        assertThat(subscription.getUser().getId()).isEqualTo(dto.userId());
        assertThat(subscription.getPlan().getCode()).isEqualTo(dto.planCode());
    }

    @Test
    void shouldReturnNullForNullInput() {
        assertThat(subscriptionMapper.toDto((Subscription) null)).isNull();
        assertThat(subscriptionMapper.toEntity((SubscriptionDTO) null)).isNull();
    }
}
