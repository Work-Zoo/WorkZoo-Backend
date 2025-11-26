package com.cdac.freelancer.dto.payment;

import jakarta.validation.constraints.NotBlank;

public class VerifyPaymentRequest {

    @NotBlank
    private String providerOrderId;

    @NotBlank
    private String providerPaymentId;

    public VerifyPaymentRequest() {
    }

    public String getProviderOrderId() {
        return providerOrderId;
    }

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public void setProviderOrderId(String providerOrderId) {
        this.providerOrderId = providerOrderId;
    }

    public void setProviderPaymentId(String providerPaymentId) {
        this.providerPaymentId = providerPaymentId;
    }
}
