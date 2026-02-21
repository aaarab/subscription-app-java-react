package com.carrefour.kata.service.dto;

import com.carrefour.kata.domain.PlanType;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class PlanDTO implements Serializable {

    private String code;

    @NotNull
    private String name;

    @NotNull
    private BigDecimal price;

    @NotNull
    private String currency;

    @NotNull
    private PlanType type;

    private List<String> features;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PlanType getType() {
        return type;
    }

    public void setType(PlanType type) {
        this.type = type;
    }

    public List<String> getFeatures() {
        return features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlanDTO)) {
            return false;
        }

        PlanDTO planDTO = (PlanDTO) o;
        if (this.code == null) {
            return false;
        }
        return Objects.equals(this.code, planDTO.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.code);
    }
}
