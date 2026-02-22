package com.carrefour.kata.service;

import com.carrefour.kata.repository.PlanRepository;
import com.carrefour.kata.service.dto.PlanDTO;
import com.carrefour.kata.service.mapper.PlanMapper;
import com.carrefour.kata.web.rest.errors.EntityNotFoundException;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanService {

    private final PlanRepository planRepository;
    private final PlanMapper planMapper;

    PlanService(PlanRepository planRepository, PlanMapper planMapper) {
        this.planRepository = planRepository;
        this.planMapper = planMapper;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "plans", key = "'all'")
    public List<PlanDTO> findAll() {
        return planMapper.toDto(planRepository.findAll());
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "plans", key = "#code")
    public PlanDTO findOne(String code) {
        return planRepository
            .findById(code)
            .map(planMapper::toDto)
            .orElseThrow(() -> new EntityNotFoundException("plan", code));
    }
}
