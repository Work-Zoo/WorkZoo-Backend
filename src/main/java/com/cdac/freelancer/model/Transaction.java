package com.cdac.freelancer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "transactions")
public class Transaction {

    public enum Type {
        CREDIT,
        DEBIT
    }

    @Id
    private String id;

    private String escrowAccountId;
    private String paymentId;

    private Type type;

    private BigDecimal amount;

    private Instant createdAt = Instant.now();

    public Transaction() {
    }

    public String getId() {
        return id;
    }

    public String getEscrowAccountId() {
        return escrowAccountId;
    }

    public void setEscrowAccountId(String escrowAccountId) {
        this.escrowAccountId = escrowAccountId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
