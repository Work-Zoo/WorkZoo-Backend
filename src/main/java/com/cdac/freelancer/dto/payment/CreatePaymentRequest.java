package com.cdac.freelancer.dto.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreatePaymentRequest {

    @NotBlank
    private String projectId;

    @NotBlank
    private String freelancerId;

    @NotNull
    private BigDecimal amount;

    public CreatePaymentRequest() {
    }

    public String getProjectId() {
        return projectId;
    }

    public String getFreelancerId() {
        return freelancerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public void setFreelancerId(String freelancerId) {
        this.freelancerId = freelancerId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
