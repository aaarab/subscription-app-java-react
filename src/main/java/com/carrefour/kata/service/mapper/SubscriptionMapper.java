package com.carrefour.kata.service.mapper;

import com.carrefour.kata.domain.Plan;
import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.service.dto.SubscriptionDTO;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionMapper {

    public SubscriptionDTO toDto(Subscription s) {
        if (s == null) {
            return null;
        }
        SubscriptionDTO dto = new SubscriptionDTO();
        dto.setId(s.getId());
        dto.setStartDate(s.getStartDate());
        dto.setEndDate(s.getEndDate());
        dto.setStatus(s.getStatus());

        if (s.getUser() != null) {
            dto.setUserId(s.getUser().getId());
            dto.setUserLogin(s.getUser().getLogin());
        }

        if (s.getPlan() != null) {
            dto.setPlanCode(s.getPlan().getCode());
            dto.setPlanName(s.getPlan().getName());
        }

        return dto;
    }

    public Subscription toEntity(SubscriptionDTO s) {
        if (s == null) {
            return null;
        }
        Subscription entity = new Subscription();
        entity.setId(s.getId());
        entity.setStartDate(s.getStartDate());
        entity.setEndDate(s.getEndDate());
        entity.setStatus(s.getStatus());

        if (s.getUserId() != null) {
            User user = new User();
            user.setId(s.getUserId());
            entity.setUser(user);
        }

        if (s.getPlanCode() != null) {
            Plan plan = new Plan();
            plan.setCode(s.getPlanCode());
            entity.setPlan(plan);
        }

        return entity;
    }

    public List<SubscriptionDTO> toDto(List<Subscription> entityList) {
        if (entityList == null) {
            return null;
        }
        return entityList.stream().filter(Objects::nonNull).map(this::toDto).toList();
    }
}
