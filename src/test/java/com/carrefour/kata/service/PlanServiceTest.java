package com.carrefour.kata.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.carrefour.kata.domain.Plan;
import com.carrefour.kata.repository.PlanRepository;
import com.carrefour.kata.service.dto.PlanDTO;
import com.carrefour.kata.service.mapper.PlanMapper;
import com.carrefour.kata.web.rest.errors.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock
    private PlanRepository planRepository;

    @Mock
    private PlanMapper planMapper;

    @InjectMocks
    private PlanService planService;

    private Plan plan;
    private PlanDTO planDTO;
    private String planCode;

    @BeforeEach
    void setUp() {
        planCode = "123e4567-e89b-12d3-a456-426614174000";
        plan = new Plan();
        plan.setCode(planCode);

        planDTO = new PlanDTO();
        planDTO.setCode(planCode);
    }

    @Test
    void findAll_ShouldReturnList() {
        List<Plan> plans = List.of(plan);
        List<PlanDTO> dtos = List.of(planDTO);

        when(planRepository.findAll()).thenReturn(plans);
        when(planMapper.toDto(plans)).thenReturn(dtos);

        List<PlanDTO> result = planService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCode()).isEqualTo("123e4567-e89b-12d3-a456-426614174000");
        verify(planRepository, times(1)).findAll();
    }

    @Test
    void findOne_WhenPlanExists_ShouldReturnDto() {
        when(planRepository.findById(planCode)).thenReturn(Optional.of(plan));
        when(planMapper.toDto(plan)).thenReturn(planDTO);

        PlanDTO result = planService.findOne(planCode);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(planCode);
    }

    @Test
    void findOne_WhenPlanDoesNotExist_ShouldThrowException() {
        when(planRepository.findById(planCode)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> planService.findOne(planCode))
            .isInstanceOf(EntityNotFoundException.class)
            .hasMessageContaining("plan not found with identifier: " + planCode);

        verify(planMapper, never()).toDto(any(Plan.class));
    }
}
