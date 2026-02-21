package com.carrefour.kata.web.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.carrefour.kata.service.PlanService;
import com.carrefour.kata.service.dto.PlanDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
public class PlanResourceTest {

    @Mock
    private PlanService planService;

    @InjectMocks
    private PlanResource planResource;

    private MockMvc restPlanMockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        restPlanMockMvc = MockMvcBuilders.standaloneSetup(planResource).build();
    }

    @Test
    void getAllPlans() throws Exception {
        PlanDTO planDTO = new PlanDTO();
        planDTO.setCode("123");
        planDTO.setName("Test Plan");
        planDTO.setPrice(BigDecimal.TEN);
        planDTO.setCurrency("USD");

        when(planService.findAll()).thenReturn(List.of(planDTO));

        restPlanMockMvc
            .perform(get("/api/plans"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].code").value("123"));
    }

    @Test
    void getPlan() throws Exception {
        PlanDTO planDTO = new PlanDTO();
        planDTO.setCode("123");
        planDTO.setName("Test Plan");
        planDTO.setPrice(BigDecimal.TEN);
        planDTO.setCurrency("USD");

        when(planService.findOne("123")).thenReturn(planDTO);

        restPlanMockMvc
            .perform(get("/api/plans/{code}", "123"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.code").value("123"));
    }
}
