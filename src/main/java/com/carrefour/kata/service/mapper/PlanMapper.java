package com.carrefour.kata.service.mapper;

import com.carrefour.kata.domain.Plan;
import com.carrefour.kata.service.dto.PlanDTO;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PlanMapper {

    public PlanDTO toDto(Plan plan) {
        if (plan == null) {
            return null;
        }
        PlanDTO planDTO = new PlanDTO();
        planDTO.setCode(plan.getCode());
        planDTO.setName(plan.getName());
        planDTO.setPrice(plan.getPrice());
        planDTO.setCurrency(plan.getCurrency());
        planDTO.setType(plan.getType());
        planDTO.setFeatures(plan.getFeatures());
        return planDTO;
    }

    public Plan toEntity(PlanDTO planDTO) {
        if (planDTO == null) {
            return null;
        }
        Plan plan = new Plan();
        plan.setCode(planDTO.getCode());
        plan.setName(planDTO.getName());
        plan.setPrice(planDTO.getPrice());
        plan.setCurrency(planDTO.getCurrency());
        plan.setType(planDTO.getType());
        plan.setFeatures(planDTO.getFeatures());
        return plan;
    }

    public List<PlanDTO> toDto(List<Plan> planList) {
        if (planList == null) {
            return null;
        }
        return planList.stream().filter(Objects::nonNull).map(this::toDto).collect(Collectors.toList());
    }
}
