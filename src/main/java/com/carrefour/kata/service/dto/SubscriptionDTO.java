package com.carrefour.kata.service.dto;

import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;

public record SubscriptionDTO(
    Long id,
    Instant startDate,
    Instant endDate,
    SubscriptionStatus status,
    String userId,
    String userLogin,
    @NotNull String planCode,
    String planName
) implements Serializable {}
