package com.carrefour.kata.web.rest.vm;

import com.carrefour.kata.service.dto.UserDTO;
import jakarta.validation.constraints.NotBlank;

public class ManagedUserVM extends UserDTO {

    @NotBlank(message = "Plan code is required for subscription plan")
    private String planCode;

    public ManagedUserVM() {
        // Empty constructor needed for Jackson
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    @Override
    public String toString() {
        return "ManagedUserVM{" + super.toString() + ", planCode='" + planCode + '\'' + "}";
    }
}
