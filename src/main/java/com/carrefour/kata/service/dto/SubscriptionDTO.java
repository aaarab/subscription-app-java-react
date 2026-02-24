package com.carrefour.kata.service.dto;

import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public class SubscriptionDTO implements Serializable {

    private Long id;

    private Instant startDate;

    private Instant endDate;

    private SubscriptionStatus status;

    private String userId;

    private String userLogin;

    @NotNull
    private String planCode;

    private String planName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserLogin() {
        return userLogin;
    }

    public void setUserLogin(String userLogin) {
        this.userLogin = userLogin;
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SubscriptionDTO)) {
            return false;
        }

        SubscriptionDTO subscriptionDTO = (SubscriptionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, subscriptionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "SubscriptionDTO{" +
            "id=" +
            getId() +
            ", startDate='" +
            getStartDate() +
            "'" +
            ", endDate='" +
            getEndDate() +
            "'" +
            ", status='" +
            getStatus() +
            "'" +
            ", userId='" +
            getUserId() +
            "'" +
            ", userLogin='" +
            getUserLogin() +
            "'" +
            ", planCode='" +
            getPlanCode() +
            "'" +
            ", planName='" +
            getPlanName() +
            "'" +
            "}"
        );
    }
}
