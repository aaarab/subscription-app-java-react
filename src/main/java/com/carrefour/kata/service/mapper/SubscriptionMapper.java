package com.carrefour.kata.service.mapper;

import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.service.dto.SubscriptionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.login", target = "userLogin")
    @Mapping(source = "plan.code", target = "planCode")
    @Mapping(source = "plan.name", target = "planName")
    SubscriptionDTO toDto(Subscription s);

    @Mapping(source = "userId", target = "user.id")
    @Mapping(source = "planCode", target = "plan.code")
    Subscription toEntity(SubscriptionDTO s);
}
