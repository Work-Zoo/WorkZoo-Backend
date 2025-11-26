package com.cdac.freelancer.dto.payment;

import java.math.BigDecimal;

public class PaymentOrderResponse {

    private String providerOrderId;
    private BigDecimal amount;
    private String currency = "INR";

    public PaymentOrderResponse() {
    }

    public PaymentOrderResponse(String providerOrderId, BigDecimal amount) {
        this.providerOrderId = providerOrderId;
        this.amount = amount;
    }

    public String getProviderOrderId() {
        return providerOrderId;
    }

    public void setProviderOrderId(String providerOrderId) {
        this.providerOrderId = providerOrderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }
}
