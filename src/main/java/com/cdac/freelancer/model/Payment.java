package com.cdac.freelancer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "payments")
@CompoundIndexes({
        @CompoundIndex(name = "idx_payment_project", def = "{'projectId': 1}"),
        @CompoundIndex(name = "idx_payment_order", def = "{'providerOrderId': 1}"),
        @CompoundIndex(name = "idx_payment_payer_payee", def = "{'payerId': 1, 'payeeId': 1}")
})
public class Payment {

    public enum Status {
        CREATED,
        SUCCESS,
        RELEASED,
        REFUNDED,
        FAILED
    }

    @Id
    private String id;

    private String providerOrderId;
    private String providerPaymentId;

    private String payerId;
    private String payeeId;
    private String projectId;

    private Status status = Status.CREATED;

    private BigDecimal amount;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public Payment() {
    }

    public String getId() {
        return id;
    }

    public String getProviderOrderId() {
        return providerOrderId;
    }

    public void setProviderOrderId(String providerOrderId) {
        this.providerOrderId = providerOrderId;
        this.updatedAt = Instant.now();
    }

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public void setProviderPaymentId(String providerPaymentId) {
        this.providerPaymentId = providerPaymentId;
        this.updatedAt = Instant.now();
    }

    public String getPayerId() {
        return payerId;
    }

    public void setPayerId(String payerId) {
        this.payerId = payerId;
        this.updatedAt = Instant.now();
    }

    public String getPayeeId() {
        return payeeId;
    }

    public void setPayeeId(String payeeId) {
        this.payeeId = payeeId;
        this.updatedAt = Instant.now();
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
        this.updatedAt = Instant.now();
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
        this.updatedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
