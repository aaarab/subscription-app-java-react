package com.carrefour.kata.web.rest;

import com.carrefour.kata.service.PlanService;
import com.carrefour.kata.service.dto.PlanDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plans")
public class PlanResource {

    private final PlanService planService;

    public PlanResource(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<PlanDTO> getAllPlans() {
        return planService.findAll();
    }

    @GetMapping("/{code}")
    public ResponseEntity<PlanDTO> getPlan(@PathVariable String code) {
        PlanDTO planDTO = planService.findOne(code);
        return ResponseEntity.ok(planDTO);
    }
}
