package com.cdac.freelancer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "escrow_accounts")
public class EscrowAccount {

    @Id
    private String id;

    private String name = "MAIN_ESCROW";

    private BigDecimal balance = BigDecimal.ZERO;

    private Instant createdAt = Instant.now();

    public EscrowAccount() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
