package com.cdac.freelancer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "disputes")
@CompoundIndex(name = "idx_dispute_project", def = "{'projectId': 1}")
public class Dispute {

    public enum Status {
        OPEN,
        UNDER_REVIEW,
        RESOLVED,
        REJECTED
    }

    @Id
    private String id;

    private String projectId;

    private String raisedByUserId;

    private Status status = Status.OPEN;

    private String reason;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public Dispute() {
    }

    public String getId() {
        return id;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
        this.updatedAt = Instant.now();
    }

    public String getRaisedByUserId() {
        return raisedByUserId;
    }

    public void setRaisedByUserId(String raisedByUserId) {
        this.raisedByUserId = raisedByUserId;
        this.updatedAt = Instant.now();
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
        this.updatedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
