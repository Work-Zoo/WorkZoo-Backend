package com.cdac.freelancer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "bids")
@CompoundIndexes({
        @CompoundIndex(name = "idx_bid_project", def = "{'projectId': 1}"),
        @CompoundIndex(name = "idx_bid_freelancer", def = "{'freelancerId': 1}")
})
public class Bid {

    public String getAcceptedBidId() {
        return acceptedBidId;
    }

    public void setAcceptedBidId(String acceptedBidId) {
        this.acceptedBidId = acceptedBidId;
    }

    public enum Status {
        PENDING,
        ACCEPTED,
        REJECTED
    }

    @Id
    private String id;

    private String projectId;

    private String freelancerId;

    private String acceptedBidId;

    private BigDecimal amount;

    private Status status = Status.PENDING;

    private String proposalText;

    private Instant createdAt = Instant.now();

    public Bid() {
    }

    public String getId() {
        return id;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getFreelancerId() {
        return freelancerId;
    }

    public void setFreelancerId(String freelancerId) {
        this.freelancerId = freelancerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getProposalText() {
        return proposalText;
    }

    public void setProposalText(String proposalText) {
        this.proposalText = proposalText;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
